package com.code.sample.storage.db.core.config

import com.code.sample.storage.db.core.entity.DocumentEntity
import jakarta.persistence.EntityManagerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.orm.jpa.JpaTransactionManager
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean
import javax.sql.DataSource

@Configuration
internal class ReplicaJpaConfig {

    @Bean
    fun replicaEntityManagerFactory(
        builder: EntityManagerFactoryBuilder,
        @Qualifier("replicaDataSource") dataSource: DataSource,
    ): LocalContainerEntityManagerFactoryBean {
        return builder.dataSource(dataSource)
            .packages(DocumentEntity::class.java)
            .persistenceUnit("replica")
            .build()
    }

    @Bean
    fun replicaTransactionManager(
        @Qualifier("replicaEntityManagerFactory") entityManagerFactory: EntityManagerFactory,
    ): JpaTransactionManager {
        return JpaTransactionManager(entityManagerFactory)
    }
}
