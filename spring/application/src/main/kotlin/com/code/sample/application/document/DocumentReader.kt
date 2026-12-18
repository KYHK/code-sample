package com.code.sample.application.document

import com.code.sample.domain.document.Document
import com.code.sample.domain.document.DocumentReadRepository
import com.code.sample.domain.exception.NotFoundException
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
@Transactional(transactionManager = "replicaTransactionManager", readOnly = true)
class DocumentReader(
    private val documentReadRepository: DocumentReadRepository,
) {

    fun read(documentId: Long): Document {
        return documentReadRepository.read(documentId = documentId)
            ?: throw NotFoundException()
    }
}
