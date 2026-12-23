package solitar.backend.common.constants

object UrlConstants {
    const val SHORT_CODE_MIN_LENGTH = 7
    const val SHORT_CODE_MAX_LENGTH = 255
    const val ALIAS_MIN_LENGTH = 7
    const val ALIAS_MAX_LENGTH = SHORT_CODE_MAX_LENGTH
    const val ALIAS_PATTERN = "[A-Za-z0-9_-]+"
    const val CODE_INSERT_ATTEMPTS = 5
    const val CREATION_ATTEMPTS = 3
    const val FORWARD_ATTEMPTS = 3
    const val LOCK_TIMEOUT_SECONDS = 2
}

object PasswordConstants {
    const val MIN_LENGTH = 3
    const val MAX_LENGTH = 255
}
