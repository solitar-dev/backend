package solitar.backend.feature.url.dto

import jakarta.validation.constraints.Future
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.Instant
import org.hibernate.validator.constraints.CodePointLength
import solitar.backend.common.constants.PasswordConstants
import solitar.backend.common.constants.UrlConstants
import solitar.backend.feature.url.validation.ValidUrl

class CreateUrlRequest(
    url: String?,
    @field:Future(message = "{NOT_FUTURE}") val expireTime: Instant?,
    alias: String?,
    password: String?,
) {
    @field:NotBlank(message = "{REQUIRED}") @field:ValidUrl val url = url.orEmpty().trim()

    @field:Size(min = UrlConstants.ALIAS_MIN_LENGTH, message = "{TOO_SHORT}")
    @field:Size(max = UrlConstants.ALIAS_MAX_LENGTH, message = "{TOO_LONG}")
    @field:Pattern(regexp = UrlConstants.ALIAS_PATTERN, message = "{INVALID_FORMAT}")
    val alias = alias?.takeUnless { it.isBlank() }

    @field:CodePointLength(min = PasswordConstants.MIN_LENGTH, message = "{TOO_SHORT}")
    @field:CodePointLength(max = PasswordConstants.MAX_LENGTH, message = "{TOO_LONG}")
    val password = password?.takeUnless { it.isEmpty() }
}

data class CreateUrlResponse(val originalUrl: String, val shortCode: String)

data class ForwardUrlRequest(val shortCode: String, val password: String?)

class ForwardPasswordRequest(password: String?) {
    @field:CodePointLength(min = PasswordConstants.MIN_LENGTH, message = "{TOO_SHORT}")
    @field:CodePointLength(max = PasswordConstants.MAX_LENGTH, message = "{TOO_LONG}")
    val password = password?.takeUnless { it.isEmpty() }
}

data class ForwardUrlResponse(val originalUrl: String)
