package com.code.sample.storage.db.core.repository.replica

import com.code.sample.domain.document.Document
import com.code.sample.domain.document.DocumentReadRepository
import com.code.sample.storage.db.core.entity.DocumentEntity
import com.linecorp.kotlinjdsl.dsl.jpql.jpql
import org.springframework.stereotype.Repository

@Repository
internal class ReplicaDocumentEntityRepository(
    private val replicaJdslQueries: ReplicaJdslQueries,
) : DocumentReadRepository {
    override fun read(documentId: Long): Document? {
        val query = jpql {
            selectNew<Document>(path(DocumentEntity::id), path(DocumentEntity::title))
                .from(entity(DocumentEntity::class))
                .where(path(DocumentEntity::id).eq(documentId))
        }
        return replicaJdslQueries.select(query).singleOrNull()
    }
}
