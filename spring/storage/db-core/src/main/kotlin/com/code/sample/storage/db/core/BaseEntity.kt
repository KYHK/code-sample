package com.code.sample.storage.db.core

import jakarta.persistence.Column
import jakarta.persistence.Id
import jakarta.persistence.MappedSuperclass
import org.hibernate.proxy.HibernateProxy
import java.time.LocalDateTime

@MappedSuperclass
internal abstract class BaseEntity(
    @Id
    val id: Long,
) {

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    val createdAt: LocalDateTime? = null

    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    val updatedAt: LocalDateTime? = null

    final override fun equals(other: Any?): Boolean {
        return this === other ||
            (other is BaseEntity && mappedClass() == other.mappedClass() && id == other.id)
    }

    final override fun hashCode(): Int = 31 * mappedClass().hashCode() + id.hashCode()

    private fun mappedClass(): Class<*> {
        return HibernateProxy.extractLazyInitializer(this)?.persistentClass ?: javaClass
    }
}
