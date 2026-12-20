package com.code.sample.domain.document

interface DocumentReadRepository {
    fun read(documentId: Long): Document?
}
