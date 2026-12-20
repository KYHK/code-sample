package com.code.sample.storage.db.core.entity

import com.code.sample.storage.db.core.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "documents")
internal class DocumentEntity(
    id: Long,

    @Column(nullable = false)
    val title: String,
) : BaseEntity(id)
