package com.code.sample.storage.db.core.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary

@Configuration
internal class CoreDataSourceConfig {

    @Bean
    @ConfigurationProperties(prefix = "sample.datasource.primary")
    fun primaryHikariConfig(): HikariConfig {
        return HikariConfig()
    }

    @Bean
    @Primary
    fun primaryDataSource(@Qualifier("primaryHikariConfig") config: HikariConfig): HikariDataSource {
        return HikariDataSource(config)
    }

    @Bean
    @ConfigurationProperties(prefix = "sample.datasource.replica")
    fun replicaHikariConfig(): HikariConfig {
        return HikariConfig()
    }

    @Bean
    fun replicaDataSource(@Qualifier("replicaHikariConfig") config: HikariConfig): HikariDataSource {
        return HikariDataSource(config)
    }
}
