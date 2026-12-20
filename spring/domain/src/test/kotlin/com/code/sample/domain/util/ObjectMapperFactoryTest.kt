package com.code.sample.domain.util

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.exc.MismatchedInputException
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class ObjectMapperFactoryTest {
    private val objectMapperFactory = ObjectMapperFactory()
    private val document = JsonDocument(Long.MAX_VALUE, "문서")
    private val json = """{"id":9223372036854775807,"title":"문서"}"""

    @Test
    fun `uses the reference mapper defaults for values and bytes`() {
        assertEquals(json, objectMapperFactory.toJson(document))
        assertEquals("""[9223372036854775807]""", objectMapperFactory.toJson(listOf(Long.MAX_VALUE)))
        assertEquals(document, objectMapperFactory.fromJson(json, JsonDocument::class.java))
        assertEquals(json, objectMapperFactory.toByteArray(document).toString(Charsets.UTF_8))
        assertThrows(UnrecognizedPropertyException::class.java) {
            objectMapperFactory.fromJson<JsonDocument>("""{"id":1,"title":"문서","extra":true}""")
        }
    }

    @Test
    fun `requires JSON strings for String properties`() {
        for (value in listOf("42", "1.5", "true", "false")) {
            assertThrows(MismatchedInputException::class.java) {
                objectMapperFactory.fromJson<JsonDocument>("""{"id":1,"title":$value}""")
            }
            assertEquals(
                JsonDocument(1, value),
                objectMapperFactory.fromJson<JsonDocument>("""{"id":1,"title":"$value"}"""),
            )
        }
    }

    @Test
    fun `preserves nested generic types with TypeReference and reified helpers`() {
        val nestedJson = """{"documents":[$json]}"""
        val expected = mapOf("documents" to listOf(document))
        val typeReference = object : TypeReference<Map<String, List<JsonDocument>>>() {}

        assertEquals(expected, objectMapperFactory.fromJson(nestedJson, typeReference))
        assertEquals(expected, objectMapperFactory.fromJson<Map<String, List<JsonDocument>>>(nestedJson))
    }

    @Test
    fun `reads typed arrays and rejects an object as array input`() {
        assertEquals(listOf(document), objectMapperFactory.fromJsonArray("[$json]", JsonDocument::class.java))
        assertEquals(emptyList<JsonDocument>(), objectMapperFactory.fromJsonArray("[]", JsonDocument::class.java))
        assertThrows(MismatchedInputException::class.java) {
            objectMapperFactory.fromJsonArray(json, JsonDocument::class.java)
        }
    }

    @Test
    fun `serializes zoned times as instants and restores them in UTC`() {
        val localTime = ZonedDateTime.parse("2026-11-26T12:34:56.123+09:00[Asia/Seoul]")
        val timeJson = """{"createdAt":"2026-11-26T03:34:56.123Z"}"""

        assertEquals(timeJson, objectMapperFactory.toJson(JsonTimestamp(localTime)))
        val restored = objectMapperFactory.fromJson<JsonTimestamp>(timeJson)
        assertEquals(localTime.toInstant(), restored.createdAt.toInstant())
        assertEquals(ZoneId.of("UTC"), restored.createdAt.zone)
    }

    @Test
    fun `restores the item type of root and nested paging values`() {
        val pageMeta = PageMeta(itemCount = 1, itemsPerPage = 10, totalItems = 21, currentPage = 2)
        val paging = Paging(items = listOf(document), pageMeta = pageMeta)
        val pagingJson = """{"items":[$json],"pageMeta":{"itemCount":1,"itemsPerPage":10,"totalItems":21,"totalPages":3,"currentPage":2}}"""

        assertEquals(pagingJson, objectMapperFactory.toJson(paging))
        assertEquals(paging, objectMapperFactory.fromJson(pagingJson, object : TypeReference<Paging<JsonDocument>>() {}))
        assertEquals(paging, objectMapperFactory.fromJson<Paging<JsonDocument>>(pagingJson))
        assertEquals(
            mapOf("documents" to paging),
            objectMapperFactory.fromJson<Map<String, Paging<JsonDocument>>>("""{"documents":$pagingJson}"""),
        )
        assertEquals(Paging(emptyList<JsonDocument>(), pageMeta), objectMapperFactory.fromJson<Paging<JsonDocument>>(
            """{"items":[],"pageMeta":{"itemCount":1,"itemsPerPage":10,"totalItems":21,"totalPages":3,"currentPage":2}}""",
        ))
        assertThrows(MismatchedInputException::class.java) {
            objectMapperFactory.fromJson<Paging<JsonDocument>>("[]")
        }
    }

    data class JsonDocument(val id: Long, val title: String)

    data class JsonTimestamp(val createdAt: ZonedDateTime)
}
