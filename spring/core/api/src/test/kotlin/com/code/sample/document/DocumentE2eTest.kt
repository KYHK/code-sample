package com.code.sample.document

import com.code.sample.BaseTestTool
import com.code.sample.http.response.ResponseDto
import com.fasterxml.jackson.core.type.TypeReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter
import org.springframework.test.web.servlet.MvcResult
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.UUID
import java.util.concurrent.TimeUnit

class DocumentE2eTest : BaseTestTool() {

    @Autowired
    private lateinit var handlerAdapter: RequestMappingHandlerAdapter

    @Test
    fun `공통 매퍼와 응답 형식으로 BIGINT 경계값을 조회한다`() {
        val requestConverter = handlerAdapter.messageConverters.first {
            it.canRead(UpdateDocumentTitleRequest::class.java, MediaType.APPLICATION_JSON)
        }
        val responseConverter = handlerAdapter.messageConverters.first {
            it.canWrite(ResponseDto::class.java, MediaType.APPLICATION_JSON)
        }
        assertSame(
            mapper.mapper,
            assertInstanceOf(MappingJackson2HttpMessageConverter::class.java, requestConverter).objectMapper,
        )
        assertSame(
            mapper.mapper,
            assertInstanceOf(MappingJackson2HttpMessageConverter::class.java, responseConverter).objectMapper,
        )

        waitForReplica()
        for (id in listOf(Long.MAX_VALUE, Long.MAX_VALUE - 1, Long.MIN_VALUE)) {
            val result = get(id.toString())
            assertEquals(id, successBody(result).id)
            val jsonId = mapper.mapper.readTree(body(result)).path("data").path("id")
            assertTrue(jsonId.isTextual, "API document IDs must retain their decimal string representation")
            assertEquals(id.toString(), jsonId.textValue())
        }
        assertEquals(1L, successBody(get("+01")).id)

        val result = mockMvc
            .perform(
                MockMvcRequestBuilders.get("/documents/{documentId}", maxId)
                    .queryParam("key", "value")
                    .contentType(MediaType.APPLICATION_JSON)
            )
            .andReturn()
        assertEquals(Long.MAX_VALUE, successBody(result).id)
        assertEquals(listOf("value"), response(result).meta.query?.get("key"))
    }

    @Test
    fun `잘못된 입력과 없는 문서는 공통 오류 응답을 반환한다`() {
        for (id in listOf("document", "1.5", "9223372036854775808", "-9223372036854775809")) {
            assertError(400, get(id))
            assertError(400, patch(id, mapOf("title" to "Invalid ID")))
        }

        val invalidBodies = listOf<Map<String, Any?>>(
            emptyMap(),
            mapOf("title" to null),
            mapOf("title" to 42),
            mapOf("title" to 1.5),
            mapOf("title" to true),
            mapOf("title" to false),
            mapOf("title" to listOf("Title")),
            mapOf("title" to mapOf("value" to "Title")),
            mapOf("title" to ""),
            mapOf("title" to "  "),
            mapOf("title" to "a".repeat(256)),
            mapOf("title" to "💡".repeat(128)),
            mapOf("title" to "Unknown field", "unexpected" to true),
        )
        for (body in invalidBodies) {
            assertError(400, patch(maxId, body))
        }
        assertError(
            400,
            mockMvc.perform(
                MockMvcRequestBuilders.patch("/documents/{documentId}", maxId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{"),
            ).andReturn(),
        )

        assertError(404, get("2"))
        assertError(404, patch("2", mapOf("title" to "Missing")))

        val unsupportedMethod = mockMvc.perform(
            MockMvcRequestBuilders.post("/documents/{documentId}", maxId),
        ).andReturn()
        assertError(405, unsupportedMethod)
        assertTrue(unsupportedMethod.response.getHeader("Allow")?.contains("GET") == true)
        assertTrue(unsupportedMethod.response.getHeader("Allow")?.contains("PATCH") == true)
        assertError(
            415,
            mockMvc.perform(
                MockMvcRequestBuilders.patch("/documents/{documentId}", maxId)
                    .contentType(MediaType.TEXT_PLAIN)
                    .content("title"),
            ).andReturn(),
        )
    }

    @Test
    fun `숫자와 불리언 형태의 문자열 제목을 그대로 저장한다`() {
        for (title in listOf("42", "1.5", "true", "false")) {
            assertEquals(
                DocumentResponse(Long.MAX_VALUE, title),
                successBody(patch(maxId, mapOf("title" to title))),
            )
        }
    }

    @Test
    fun `Primary 수정 결과와 복제 지연 중 Replica 조회를 구분한다`() {
        assertEquals("1", mysql("replica", "SELECT @@GLOBAL.super_read_only"))
        waitForReplica()
        val before = timestamps("primary", Long.MAX_VALUE)
        assertTrue(before.updatedAt >= before.createdAt, "Initial timestamps are out of order: $before")
        val adjacent = successBody(get(adjacentId))
        val title = "라우팅 테스트 ${UUID.randomUUID()}"
        val expected = DocumentResponse(Long.MAX_VALUE, title)
        val after = try {
            mysql("replica", "STOP REPLICA SQL_THREAD")
            val original = successBody(get(maxId))

            val longestTitle = "💡".repeat(127) + "a"
            assertEquals(
                DocumentResponse(Long.MAX_VALUE, longestTitle),
                successBody(patch(maxId, mapOf("title" to longestTitle))),
            )
            assertEquals(expected, successBody(patch(maxId, mapOf("title" to title))))

            val updated = timestamps("primary", Long.MAX_VALUE)
            assertEquals(before.createdAt, updated.createdAt)
            assertTrue(updated.updatedAt > before.updatedAt, "updated_at did not advance: $before -> $updated")
            assertEquals(expected, successBody(patch(maxId, mapOf("title" to title))))
            assertEquals(updated, timestamps("primary", Long.MAX_VALUE))
            assertEquals(original, successBody(get(maxId)))
            assertEquals(before, timestamps("replica", Long.MAX_VALUE))
            assertEquals(adjacent, successBody(get(adjacentId)))
            updated
        } finally {
            mysql("replica", "START REPLICA SQL_THREAD")
        }

        waitForReplica()
        assertEquals(expected, successBody(get(maxId)))
        assertEquals(adjacent, successBody(get(adjacentId)))
        assertEquals(after, timestamps("replica", Long.MAX_VALUE))
    }

    private fun get(id: String): MvcResult {
        return mockMvc
            .perform(
                MockMvcRequestBuilders.get("/documents/{documentId}", id)
                    .contentType(MediaType.APPLICATION_JSON)
            )
            .andReturn()
    }

    private fun patch(id: String, body: Map<String, Any?>): MvcResult {
        return mockMvc
            .perform(
                MockMvcRequestBuilders.patch("/documents/{documentId}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.toJson(body))
            )
            .andReturn()
    }

    private fun successBody(result: MvcResult): DocumentResponse {
        assertStatus(200, result)
        val response = response(result)
        assertTrue(response.success)
        assertTrue(response.errors.isEmpty())
        assertMeta(result, response)
        return requireNotNull(response.data)
    }

    private fun assertError(expected: Int, result: MvcResult) {
        assertStatus(expected, result)
        val response = response(result)
        assertFalse(response.success)
        assertNull(response.data)
        assertTrue(response.errors.isNotEmpty())
        assertEquals(expected, response.errors.first().statusCode)
        assertMeta(result, response)
    }

    private fun assertMeta(result: MvcResult, response: ResponseDto<DocumentResponse>) {
        val createdAt = mapper.mapper.readTree(body(result)).path("meta").path("createdAt").textValue()
        assertTrue(createdAt.endsWith("Z"), "Response timestamps must use ISO_INSTANT in UTC: $createdAt")
        assertEquals(Instant.parse(createdAt), response.meta.createdAt.toInstant())
        assertEquals(ZoneOffset.UTC, response.meta.createdAt.offset)
    }

    private fun assertStatus(expected: Int, result: MvcResult) {
        assertEquals(
            expected,
            result.response.status,
            "${result.request.method} ${result.request.requestURI}: ${body(result)}",
        )
    }

    private fun response(result: MvcResult): ResponseDto<DocumentResponse> {
        return mapper.fromJson(
            body(result),
            object : TypeReference<ResponseDto<DocumentResponse>>() {},
        )
    }

    private fun body(result: MvcResult): String {
        return result.response.getContentAsString(StandardCharsets.UTF_8)
    }

    private fun waitForReplica() {
        val gtids = mysql("primary", "SELECT @@GLOBAL.gtid_executed")
        assertEquals("0", mysql("replica", "SELECT WAIT_FOR_EXECUTED_GTID_SET('$gtids', 20)"), "Replica did not catch up")
    }

    private fun timestamps(service: String, id: Long): Timestamps {
        val (createdAt, updatedAt) = mysql(service, "SELECT created_at, updated_at FROM documents.documents WHERE id = $id")
            .split('\t')
        return Timestamps(LocalDateTime.parse(createdAt.replace(' ', 'T')), LocalDateTime.parse(updatedAt.replace(' ', 'T')))
    }

    private fun mysql(service: String, sql: String): String {
        val process = ProcessBuilder(
            "docker", "compose", "--env-file", "/dev/null", "-p", "code-sample-mysql", "-f", "compose.test.yaml",
            "exec", "-T", service, "sh", "-c",
            "MYSQL_PWD=\"\$MYSQL_ROOT_PASSWORD\" exec mysql --user=root -Nse \"\$1\"", "sh", sql,
        ).redirectErrorStream(true).start()
        try {
            assertTrue(process.waitFor(30, TimeUnit.SECONDS), "Timed out running MySQL on $service: $sql")
            val output = process.inputStream.bufferedReader().use { it.readText() }.trim()
            assertEquals(0, process.exitValue(), "MySQL failed on $service: $sql\n$output")
            return output
        } finally {
            if (process.isAlive) {
                process.destroyForcibly()
            }
        }
    }

    private data class Timestamps(val createdAt: LocalDateTime, val updatedAt: LocalDateTime)

    private companion object {
        val maxId = Long.MAX_VALUE.toString()
        val adjacentId = (Long.MAX_VALUE - 1).toString()
    }
}
