package solitar.backend.common.error

import org.springframework.http.HttpStatus

enum class ErrorCode(val status: HttpStatus, val message: String) {
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "One or more fields are invalid."),
    MALFORMED_REQUEST(HttpStatus.BAD_REQUEST, "The request could not be read."),
    PASSWORD_PROTECTED(HttpStatus.UNAUTHORIZED, "This URL requires a password."),
    INCORRECT_PASSWORD(HttpStatus.UNAUTHORIZED, "The provided password is incorrect."),
    URL_NOT_FOUND(HttpStatus.NOT_FOUND, "URL not found."),
    URL_DISABLED(HttpStatus.NOT_FOUND, "This URL has been disabled."),
    ROUTE_NOT_FOUND(HttpStatus.NOT_FOUND, "Route not found."),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "This method is not allowed."),
    NOT_ACCEPTABLE(HttpStatus.NOT_ACCEPTABLE, "The requested response format is unavailable."),
    ALIAS_ALREADY_EXISTS(HttpStatus.CONFLICT, "This alias already exists."),
    URL_EXPIRED(HttpStatus.GONE, "This URL has expired."),
    UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported media type."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred."),
    SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "The service is temporarily unavailable."),
}
