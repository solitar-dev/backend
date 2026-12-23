package solitar.backend.feature.url.service

import java.time.Instant
import java.time.temporal.ChronoUnit
import org.springframework.dao.CannotAcquireLockException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import solitar.backend.common.constants.UrlConstants
import solitar.backend.common.error.ApiException
import solitar.backend.common.error.ErrorCode
import solitar.backend.feature.url.dto.CreateUrlRequest
import solitar.backend.feature.url.dto.CreateUrlResponse
import solitar.backend.feature.url.repository.UrlRepository

@Service
class UrlCreationService(
    private val repository: UrlRepository,
    private val encoder: PasswordEncoder,
) {
    fun create(input: CreateUrlRequest): CreateUrlResponse {
        val expiration = input.expireTime?.truncatedTo(ChronoUnit.MICROS)
        val code =
            input.alias?.let { createAlias(input.url, expiration, input.password, it) }
                ?: createGenerated(input.url, expiration, input.password)
        return CreateUrlResponse(input.url, code)
    }

    private fun createAlias(
        url: String,
        expiration: Instant?,
        password: String?,
        alias: String,
    ): String {
        var existing = repository.find(alias)
        if (existing == null) {
            val inserted =
                repository.createAlias(url, expiration, password?.let(encoder::encode), alias)
            if (inserted != null) return inserted
            existing = repository.find(alias)
        }
        if (
            existing == null ||
                existing.isDisabled ||
                existing.isExpired ||
                existing.originalUrl != url ||
                existing.expiresAt != expiration ||
                !matches(password, existing.passwordHash)
        ) {
            throw ApiException(ErrorCode.ALIAS_ALREADY_EXISTS)
        }
        return alias
    }

    private fun createGenerated(url: String, expiration: Instant?, password: String?): String {
        val hash by lazy { password?.let(encoder::encode) }
        repeat(UrlConstants.CREATION_ATTEMPTS) {
            val candidates = repository.candidates(url, expiration)
            val match = candidates.firstOrNull { matches(password, it.passwordHash) }
            val code =
                try {
                    repository.createGenerated(
                        url,
                        expiration,
                        candidates,
                        match,
                        if (match == null) hash else null,
                    )
                } catch (_: CannotAcquireLockException) {
                    null
                }
            if (code != null) return code
        }
        throw ApiException(ErrorCode.SERVICE_UNAVAILABLE)
    }

    private fun matches(password: String?, hash: String?): Boolean =
        if (password == null || hash == null) password == hash else encoder.matches(password, hash)
}
