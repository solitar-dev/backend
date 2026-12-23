package solitar.backend.feature.url.repository

import java.sql.SQLException
import java.time.Instant
import java.time.ZoneOffset
import org.jetbrains.exposed.v1.core.TextColumnType
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.nextLongVal
import org.jetbrains.exposed.v1.core.plus
import org.jetbrains.exposed.v1.jdbc.insertIgnore
import org.jetbrains.exposed.v1.jdbc.selectValue
import org.jetbrains.exposed.v1.jdbc.transactions.TransactionManager
import org.jetbrains.exposed.v1.jdbc.updateReturning
import org.springframework.dao.CannotAcquireLockException
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Isolation
import org.springframework.transaction.annotation.Transactional
import org.sqids.Sqids
import solitar.backend.common.constants.UrlConstants
import solitar.backend.common.error.ApiException
import solitar.backend.common.error.ErrorCode
import solitar.backend.feature.url.model.ShortLink
import solitar.backend.feature.url.persistence.UrlEntity
import solitar.backend.feature.url.persistence.UrlsTable

@Repository
@Transactional(isolation = Isolation.READ_COMMITTED)
class UrlRepository {
    private val sqids = Sqids(minLength = UrlConstants.SHORT_CODE_MIN_LENGTH)

    fun find(shortCode: String): ShortLink? =
        UrlEntity.find { UrlsTable.shortCode eq shortCode }.singleOrNull()?.toLink()

    fun candidates(url: String, expiration: Instant?): List<ShortLink> =
        UrlEntity.find {
                (UrlsTable.originalUrl eq url) and
                    (UrlsTable.expiresAt eq expiration?.atOffset(ZoneOffset.UTC)) and
                    (UrlsTable.hasAlias eq false) and
                    (UrlsTable.isDisabled eq false)
            }
            .map { it.toLink() }
            .filterNot { it.isExpired }
            .sortedBy { it.id }

    fun createGenerated(
        url: String,
        expiration: Instant?,
        candidatesBeforeLock: List<ShortLink>,
        match: ShortLink?,
        passwordHash: String?,
    ): String? {
        lockDestination(url, expiration)
        if (candidates(url, expiration) != candidatesBeforeLock) return null
        if (match != null) return match.shortCode
        repeat(UrlConstants.CODE_INSERT_ATTEMPTS) {
            insert(url, expiration, passwordHash, null)?.let {
                return it
            }
        }
        throw ApiException(ErrorCode.SERVICE_UNAVAILABLE)
    }

    private fun lockDestination(url: String, expiration: Instant?) {
        val transaction = TransactionManager.current()
        transaction.exec("SET LOCAL lock_timeout = '${UrlConstants.LOCK_TIMEOUT_SECONDS}s'")
        try {
            transaction.exec(
                "SELECT pg_advisory_xact_lock(hashtextextended(?, 0))",
                listOf(TextColumnType() to "$expiration:$url"),
            )
        } catch (error: SQLException) {
            if (error.sqlState != "55P03") throw error
            throw CannotAcquireLockException("Timed out waiting for link creation", error)
        }
    }

    fun createAlias(
        url: String,
        expiration: Instant?,
        passwordHash: String?,
        alias: String,
    ): String? = insert(url, expiration, passwordHash, alias)

    private fun insert(
        url: String,
        expiration: Instant?,
        passwordHash: String?,
        alias: String?,
    ): String? {
        val id = selectValue(UrlsTable.idSequence.nextLongVal())
        val code = alias ?: sqids.encode(listOf(id))
        val result = UrlsTable.insertIgnore {
            it[UrlsTable.id] = id
            it[shortCode] = code
            it[hasAlias] = alias != null
            it[originalUrl] = url
            it[password] = passwordHash
            it[expiresAt] = expiration?.atOffset(ZoneOffset.UTC)
        }
        return code.takeIf { result.insertedCount == 1 }
    }

    fun recordClick(code: String, url: String, hash: String?): Boolean {
        val updated =
            UrlsTable.updateReturning(
                    listOf(UrlsTable.expiresAt),
                    {
                        (UrlsTable.shortCode eq code) and
                            (UrlsTable.originalUrl eq url) and
                            (UrlsTable.password eq hash) and
                            (UrlsTable.isDisabled eq false)
                    },
                ) {
                    it[clickCount] = clickCount + 1L
                }
                .singleOrNull() ?: return false
        if (updated[UrlsTable.expiresAt]?.toInstant()?.isAfter(Instant.now()) == false) {
            throw ApiException(ErrorCode.URL_EXPIRED)
        }
        return true
    }

    private fun UrlEntity.toLink() =
        ShortLink(id.value, shortCode, originalUrl, password, expiresAt?.toInstant(), isDisabled)
}
