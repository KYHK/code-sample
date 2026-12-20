package com.code.sample.document

import jakarta.validation.Validation
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class UpdateDocumentTitleRequestTest {
    private val factory = Validation.buildDefaultValidatorFactory()
    private val validator = factory.validator

    @AfterEach
    fun close() {
        factory.close()
    }

    @Test
    fun `빈 제목과 공백으로만 이루어진 제목을 거부한다`() {
        for (title in listOf("", "  ", "\t\n")) {
            val violation = validator.validate(UpdateDocumentTitleRequest(title)).single()
            assertEquals("title", violation.propertyPath.toString())
        }
    }

    @Test
    fun `제목 길이는 UTF-16 기준으로 255까지 허용한다`() {
        val title = "💡".repeat(127) + "a"
        assertTrue(validator.validate(UpdateDocumentTitleRequest(title)).isEmpty())
        val violation = validator.validate(UpdateDocumentTitleRequest(title + "b")).single()
        assertEquals("title", violation.propertyPath.toString())
    }
}
