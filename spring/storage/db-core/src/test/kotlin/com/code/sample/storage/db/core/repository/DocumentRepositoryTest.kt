package com.code.sample.storage.db.core.repository

import com.code.sample.domain.document.Document
import com.code.sample.storage.db.core.JpaDbTest
import com.code.sample.storage.db.core.entity.DocumentEntity
import com.code.sample.storage.db.core.repository.primary.PrimaryDocumentEntityRepository
import com.code.sample.storage.db.core.repository.primary.PrimaryDocumentJpaRepository
import com.code.sample.storage.db.core.repository.replica.ReplicaDocumentEntityRepository
import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionTemplate
import java.sql.SQLException
import java.util.UUID
import javax.sql.DataSource

@JpaDbTest
class DocumentRepositoryTest {

    @Autowired
    private lateinit var primaryDocumentRepository: PrimaryDocumentEntityRepository

    @Autowired
    private lateinit var primaryJpaRepository: PrimaryDocumentJpaRepository

    @Autowired
    private lateinit var replicaDocumentRepository: ReplicaDocumentEntityRepository

    @Autowired
    @Qualifier("primaryDataSource")
    private lateinit var primaryDataSource: DataSource

    @Autowired
    @Qualifier("replicaDataSource")
    private lateinit var replicaDataSource: DataSource

    @Autowired
    @Qualifier("primaryTransactionManager")
    private lateinit var primaryTransactionManager: PlatformTransactionManager

    @PersistenceContext(unitName = "primary")
    private lateinit var primaryEntityManager: EntityManager

    @Test
    @Transactional(transactionManager = "primaryTransactionManager")
    fun `영속성 컨텍스트에 기존 엔티티가 있어도 JDSL 수정 결과를 최신 값으로 반환한다`() {
        val entity = primaryJpaRepository.findById(1L).orElseThrow()
        val originalTitle = entity.title
        val title = "저장소 수정 ${UUID.randomUUID()}"

        val updated = primaryDocumentRepository.updateTitle(documentId = 1L, title = title)

        assertEquals(Document(id = 1L, title = title), updated)
        assertEquals(originalTitle, entity.title)
    }

    @Test
    @Transactional(transactionManager = "primaryTransactionManager")
    fun `같은 제목을 수정해도 문서를 반환하고 없는 문서는 null을 반환한다`() {
        val entity = primaryJpaRepository.findById(1L).orElseThrow()

        assertEquals(
            Document(id = entity.id, title = entity.title),
            primaryDocumentRepository.updateTitle(documentId = entity.id, title = entity.title),
        )
        assertNull(primaryDocumentRepository.updateTitle(documentId = 2L, title = "없는 문서"))
    }

    @Test
    @Transactional(transactionManager = "replicaTransactionManager", readOnly = true)
    fun `Replica에서 BIGINT 경계값을 도메인 값으로 조회한다`() {
        for (id in listOf(Long.MIN_VALUE, Long.MAX_VALUE - 1, Long.MAX_VALUE)) {
            val document = replicaDocumentRepository.read(documentId = id)

            assertNotNull(document)
            assertEquals(id, document?.id)
        }
        assertNull(replicaDocumentRepository.read(documentId = 2L))
    }

    @Test
    @Transactional(transactionManager = "primaryTransactionManager", propagation = Propagation.NOT_SUPPORTED)
    fun `Primary 트랜잭션에서 예외가 발생하면 JDSL 수정도 롤백한다`() {
        val transaction = TransactionTemplate(primaryTransactionManager)
        val originalTitle = transaction.execute { primaryJpaRepository.findById(1L).orElseThrow().title }
        val title = "롤백 확인 ${UUID.randomUUID()}"
        val failure = IllegalStateException("Rollback repository update")

        assertSame(
            failure,
            assertThrows(IllegalStateException::class.java) {
                transaction.executeWithoutResult {
                    assertEquals(
                        Document(id = 1L, title = title),
                        primaryDocumentRepository.updateTitle(documentId = 1L, title = title),
                    )
                    throw failure
                }
            },
        )

        val actualTitle = transaction.execute { primaryJpaRepository.findById(1L).orElseThrow().title }
        assertEquals(originalTitle, actualTitle)
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    fun `서로 다른 MySQL 역할로 연결하고 Replica DB에서 쓰기를 거부한다`() {
        assertConnectionRole(primaryDataSource, serverId = 1, user = "sample_writer@%")
        assertConnectionRole(replicaDataSource, serverId = 2, user = "sample_reader@%")

        replicaDataSource.connection.use { connection ->
            connection.isReadOnly = false
            assertThrows(SQLException::class.java) {
                connection.createStatement().use { statement ->
                    statement.executeUpdate("UPDATE documents SET title = title WHERE id = 2")
                }
            }
        }
    }

    @Test
    @Transactional(transactionManager = "primaryTransactionManager")
    fun `엔티티와 JPA 프록시는 같은 ID의 동등성과 해시를 공유한다`() {
        val proxy = primaryEntityManager.getReference(DocumentEntity::class.java, 1L)
        val sameIdentity = DocumentEntity(id = 1L, title = "다른 제목")

        assertEquals(sameIdentity, proxy)
        assertEquals(proxy, sameIdentity)
        assertEquals(sameIdentity.hashCode(), proxy.hashCode())
        assertNotEquals(DocumentEntity(id = 2L, title = "다른 문서"), proxy)
    }

    private fun assertConnectionRole(dataSource: DataSource, serverId: Int, user: String) {
        dataSource.connection.use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT @@server_id, CURRENT_USER()").use { result ->
                    check(result.next())
                    assertEquals(serverId, result.getInt(1))
                    assertEquals(user, result.getString(2))
                }
            }
        }
    }
}
