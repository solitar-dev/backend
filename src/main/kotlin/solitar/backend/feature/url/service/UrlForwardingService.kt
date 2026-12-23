package solitar.backend.feature.url.service

import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import solitar.backend.common.constants.UrlConstants
import solitar.backend.common.error.ApiException
import solitar.backend.common.error.ErrorCode
import solitar.backend.feature.url.dto.ForwardUrlRequest
import solitar.backend.feature.url.dto.ForwardUrlResponse
import solitar.backend.feature.url.model.ShortLink
import solitar.backend.feature.url.repository.UrlRepository

@Service
class UrlForwardingService(
    private val repository: UrlRepository,
    private val encoder: PasswordEncoder,
) {
    fun forward(input: ForwardUrlRequest): ForwardUrlResponse {
        val code = input.shortCode
        repeat(UrlConstants.FORWARD_ATTEMPTS) {
            val link = repository.find(code) ?: throw ApiException(ErrorCode.URL_NOT_FOUND)
            checkAccess(link, input.password)
            if (repository.recordClick(code, link.originalUrl, link.passwordHash)) {
                return ForwardUrlResponse(link.originalUrl)
            }
        }
        throw ApiException(ErrorCode.SERVICE_UNAVAILABLE)
    }

    private fun checkAccess(link: ShortLink, password: String?) {
        if (link.isDisabled) throw ApiException(ErrorCode.URL_DISABLED)
        if (link.isExpired) throw ApiException(ErrorCode.URL_EXPIRED)
        val hash = link.passwordHash ?: return
        if (password == null) throw ApiException(ErrorCode.PASSWORD_PROTECTED)
        if (!encoder.matches(password, hash)) throw ApiException(ErrorCode.INCORRECT_PASSWORD)
    }
}
