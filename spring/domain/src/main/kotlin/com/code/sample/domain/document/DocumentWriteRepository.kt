package com.code.sample.domain.document

interface DocumentWriteRepository {
    fun updateTitle(documentId: Long, title: String): Document?
}
