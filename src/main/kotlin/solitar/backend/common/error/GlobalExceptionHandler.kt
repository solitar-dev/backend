package solitar.backend.common.error

import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.ConstraintViolation
import java.net.URI
import java.time.Instant
import org.slf4j.LoggerFactory
import org.springframework.context.MessageSource
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.http.CacheControl
import org.springframework.http.MediaType
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.ErrorResponse
import org.springframework.web.HttpMediaTypeNotAcceptableException
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.HandlerMethodValidationException
import org.springframework.web.servlet.NoHandlerFoundException
import org.springframework.web.servlet.resource.NoResourceFoundException
import tools.jackson.databind.exc.MismatchedInputException

@RestControllerAdvice
class GlobalExceptionHandler(private val messages: MessageSource) {
    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(Exception::class)
    fun handle(error: Exception, request: HttpServletRequest): ResponseEntity<ProblemDetail> {
        val errors = fieldErrors(error)
        val code =
            when {
                errors.isNotEmpty() -> ErrorCode.VALIDATION_ERROR
                error is ApiException -> error.code
                error is HttpMessageNotReadableException -> ErrorCode.MALFORMED_REQUEST
                error is NoHandlerFoundException || error is NoResourceFoundException ->
                    ErrorCode.ROUTE_NOT_FOUND
                error is HttpRequestMethodNotSupportedException -> ErrorCode.METHOD_NOT_ALLOWED
                error is HttpMediaTypeNotAcceptableException -> ErrorCode.NOT_ACCEPTABLE
                error is HttpMediaTypeNotSupportedException -> ErrorCode.UNSUPPORTED_MEDIA_TYPE
                else -> {
                    logger.error(
                        "Unexpected {} at {}",
                        error.javaClass.name,
                        error.stackTrace.firstOrNull(),
                    )
                    ErrorCode.INTERNAL_SERVER_ERROR
                }
            }
        val problem = ProblemDetail.forStatusAndDetail(code.status, code.message)
        problem.type = URI.create("about:blank")
        problem.instance = URI.create(request.requestURI)
        problem.setProperty("code", code.name)
        problem.setProperty("errors", errors)
        return ResponseEntity.status(code.status)
            .headers { if (error is ErrorResponse) it.putAll(error.headers) }
            .cacheControl(CacheControl.noStore())
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem)
    }

    private fun fieldErrors(error: Exception): Map<String, List<FieldViolation>> =
        when (error) {
            is MethodArgumentNotValidException ->
                error.fieldErrors.groupBy(
                    { it.field },
                    { it.unwrap(ConstraintViolation::class.java).toFieldViolation() },
                )
            is HandlerMethodValidationException ->
                error.parameterValidationResults.associate { result ->
                    val field = result.methodParameter.parameterName.orEmpty()
                    field to
                        result.resolvableErrors.map {
                            result.unwrap(it, ConstraintViolation::class.java).toFieldViolation()
                        }
                }
            is HttpMessageNotReadableException -> bindingErrors(error)
            else -> emptyMap()
        }

    private fun bindingErrors(
        error: HttpMessageNotReadableException,
    ): Map<String, List<FieldViolation>> {
        val cause = error.cause as? MismatchedInputException ?: return emptyMap()
        if (cause.targetType != Instant::class.java) return emptyMap()
        val field = cause.path.lastOrNull()?.propertyName ?: return emptyMap()
        val code = "INVALID_INSTANT"
        val message = messages.getMessage(code, null, LocaleContextHolder.getLocale())
        return mapOf(field to listOf(FieldViolation(code, message)))
    }

    private fun ConstraintViolation<*>.toFieldViolation() =
        FieldViolation(messageTemplate.removeSurrounding("{", "}"), message)
}
