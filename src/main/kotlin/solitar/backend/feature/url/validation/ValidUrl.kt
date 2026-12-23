package solitar.backend.feature.url.validation

import jakarta.validation.Constraint
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import jakarta.validation.Payload
import java.net.URI
import java.net.URISyntaxException
import kotlin.reflect.KClass

@Target(AnnotationTarget.FIELD)
@Constraint(validatedBy = [UrlValidator::class])
annotation class ValidUrl(
    val message: String = "{INVALID_URL}",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
)

class UrlValidator : ConstraintValidator<ValidUrl, String> {
    override fun isValid(value: String?, context: ConstraintValidatorContext): Boolean {
        if (value.isNullOrBlank()) return true
        return try {
            val uri = URI(value)
            uri.host != null &&
                (uri.scheme.equals("http", true) || uri.scheme.equals("https", true))
        } catch (_: URISyntaxException) {
            false
        }
    }
}
