package com.code.sample.storage.db.core.repository.primary

import com.code.sample.storage.db.core.entity.DocumentEntity
import com.linecorp.kotlinjdsl.support.spring.data.jpa.repository.KotlinJdslJpqlExecutor
import org.springframework.data.jpa.repository.JpaRepository

internal interface PrimaryDocumentJpaRepository : JpaRepository<DocumentEntity, Long>, KotlinJdslJpqlExecutor
