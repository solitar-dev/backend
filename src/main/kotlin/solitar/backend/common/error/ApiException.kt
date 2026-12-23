package solitar.backend.common.error

data class FieldViolation(val code: String, val message: String)

class ApiException(val code: ErrorCode) : RuntimeException(code.message)
