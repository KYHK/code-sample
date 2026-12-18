package com.code.sample.application.document

import com.code.sample.domain.document.Document
import com.code.sample.domain.document.DocumentWriteRepository
import com.code.sample.domain.exception.NotFoundException
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
@Transactional(transactionManager = "primaryTransactionManager")
class DocumentWriter(
    private val documentWriteRepository: DocumentWriteRepository,
) {

    fun updateTitle(documentId: Long, title: String): Document {
        return documentWriteRepository.updateTitle(documentId = documentId, title = title)
            ?: throw NotFoundException()
    }
}
