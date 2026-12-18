package com.code.sample.document

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class UpdateDocumentTitleRequestTest {
    @Test
    fun `공백으로만 이루어진 제목과 널 문자를 거부한다`() {
        for (title in listOf("", " \t", "\u00A0\uFEFF", "a\u0000b")) {
            assertThrows(IllegalArgumentException::class.java) { UpdateDocumentTitleRequest(title) }
        }
    }

    @Test
    fun `이모지를 포함한 제목을 유니코드 문자 기준으로 검증한다`() {
        val title = "💡".repeat(255)
        assertEquals(title, UpdateDocumentTitleRequest(title).title)
        assertThrows(IllegalArgumentException::class.java) { UpdateDocumentTitleRequest(title + "a") }
    }
}
