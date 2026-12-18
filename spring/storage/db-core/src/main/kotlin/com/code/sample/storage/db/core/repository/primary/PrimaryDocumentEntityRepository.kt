package com.code.sample.storage.db.core.repository.primary

import com.code.sample.domain.document.Document
import com.code.sample.domain.document.DocumentWriteRepository
import com.code.sample.storage.db.core.entity.DocumentEntity
import org.springframework.stereotype.Repository

@Repository
internal class PrimaryDocumentEntityRepository(
    private val documentJpaRepository: PrimaryDocumentJpaRepository,
) : DocumentWriteRepository {
    override fun updateTitle(documentId: Long, title: String): Document? {
        val updated = documentJpaRepository.update {
            update(entity(DocumentEntity::class))
                .set(path(DocumentEntity::title), title)
                .where(path(DocumentEntity::id).eq(documentId))
        }
        if (updated == 0) {
            return null
        }

        // The projection reads the write from the database even if the persistence context already holds the entity.
        return checkNotNull(
            documentJpaRepository.findAll {
                selectNew<Document>(path(DocumentEntity::id), path(DocumentEntity::title))
                    .from(entity(DocumentEntity::class))
                    .where(path(DocumentEntity::id).eq(documentId))
            }.single()
        )
    }
}
