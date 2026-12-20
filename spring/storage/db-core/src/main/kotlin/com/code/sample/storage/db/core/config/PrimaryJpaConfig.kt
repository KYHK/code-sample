package com.code.sample.storage.db.core.config

import com.code.sample.storage.db.core.entity.DocumentEntity
import com.code.sample.storage.db.core.repository.primary.PrimaryDocumentJpaRepository
import jakarta.persistence.EntityManagerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.orm.jpa.JpaTransactionManager
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean
import org.springframework.transaction.annotation.EnableTransactionManagement
import javax.sql.DataSource

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
    basePackageClasses = [PrimaryDocumentJpaRepository::class],
    entityManagerFactoryRef = "primaryEntityManagerFactory",
    transactionManagerRef = "primaryTransactionManager",
    repositoryFactoryBeanClass = JdslJpaRepositoryFactoryBean::class,
    enableDefaultTransactions = false,
)
internal class PrimaryJpaConfig {
    @Bean
    @Primary
    fun primaryEntityManagerFactory(
        builder: EntityManagerFactoryBuilder,
        @Qualifier("primaryDataSource") dataSource: DataSource,
    ): LocalContainerEntityManagerFactoryBean {
        return builder.dataSource(dataSource)
            .packages(DocumentEntity::class.java)
            .persistenceUnit("primary")
            .build()
    }

    @Bean
    @Primary
    fun primaryTransactionManager(
        @Qualifier("primaryEntityManagerFactory") entityManagerFactory: EntityManagerFactory,
    ): JpaTransactionManager {
        return JpaTransactionManager(entityManagerFactory)
    }
}
