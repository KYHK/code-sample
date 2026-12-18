package com.code.sample.storage.db.core.repository.replica

import com.linecorp.kotlinjdsl.querymodel.jpql.select.SelectQuery
import com.linecorp.kotlinjdsl.render.jpql.JpqlRenderContext
import com.linecorp.kotlinjdsl.support.spring.data.jpa.extension.createQuery
import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import org.springframework.stereotype.Component

@Component
internal class ReplicaJdslQueries {

    @PersistenceContext(unitName = "replica")
    private lateinit var entityManager: EntityManager

    private val renderContext = JpqlRenderContext()

    fun <T : Any> select(query: SelectQuery<T>): List<T?> {
        return entityManager.createQuery(query, renderContext).resultList
    }
}
