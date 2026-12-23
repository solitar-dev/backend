package solitar.backend.feature.url.model

import java.time.Instant

data class ShortLink(
    val id: Long,
    val shortCode: String,
    val originalUrl: String,
    val passwordHash: String?,
    val expiresAt: Instant?,
    val isDisabled: Boolean,
) {
    val isExpired: Boolean
        get() = expiresAt?.isAfter(Instant.now()) == false
}
