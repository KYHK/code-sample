package com.code.sample.application.document

import com.code.sample.domain.document.Document
import org.springframework.stereotype.Service

@Service
class DocumentService(
    private val documentReader: DocumentReader,
    private val documentWriter: DocumentWriter,
) {

    fun read(documentId: Long): Document {
        return documentReader.read(documentId = documentId)
    }

    fun updateTitle(documentId: Long, title: String): Document {
        return documentWriter.updateTitle(documentId = documentId, title = title)
    }
}
