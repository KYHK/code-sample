package com.code.sample.storage.db.core

import com.code.sample.storage.db.core.config.CoreDataSourceConfig
import com.code.sample.storage.db.core.config.PrimaryJpaConfig
import com.code.sample.storage.db.core.config.ReplicaJpaConfig
import com.code.sample.storage.db.core.entity.DocumentEntity
import com.code.sample.storage.db.core.repository.primary.PrimaryDocumentEntityRepository
import com.code.sample.storage.db.core.repository.replica.ReplicaDocumentEntityRepository
import com.code.sample.storage.db.core.repository.replica.ReplicaJdslQueries
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import

@Configuration
@EntityScan(basePackageClasses = [DocumentEntity::class])
@Import(
    CoreDataSourceConfig::class,
    PrimaryJpaConfig::class,
    ReplicaJpaConfig::class,
    PrimaryDocumentEntityRepository::class,
    ReplicaDocumentEntityRepository::class,
    ReplicaJdslQueries::class,
)
internal class JpaDbTestConfiguration
