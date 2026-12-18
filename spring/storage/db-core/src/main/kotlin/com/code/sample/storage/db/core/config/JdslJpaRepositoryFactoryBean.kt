package com.code.sample.storage.db.core.config

import com.linecorp.kotlinjdsl.render.jpql.JpqlRenderContext
import com.linecorp.kotlinjdsl.support.spring.data.jpa.repository.KotlinJdslJpqlExecutorImpl
import jakarta.persistence.EntityManager
import org.springframework.data.jpa.repository.support.JpaRepositoryFactoryBean
import org.springframework.data.repository.Repository
import org.springframework.data.repository.core.support.RepositoryFactorySupport

internal class JdslJpaRepositoryFactoryBean<R : Repository<T, ID>, T : Any, ID : Any>(
    repositoryInterface: Class<out R>,
) : JpaRepositoryFactoryBean<R, T, ID>(repositoryInterface) {

    override fun createRepositoryFactory(entityManager: EntityManager): RepositoryFactorySupport {
        // JDSL's auto-configuration shares one executor. Here each repository gets its own persistence unit.
        setCustomImplementation(KotlinJdslJpqlExecutorImpl(entityManager, JpqlRenderContext()))
        return super.createRepositoryFactory(entityManager)
    }
}
