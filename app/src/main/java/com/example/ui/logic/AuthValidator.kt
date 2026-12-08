package com.example.ui.logic

import com.example.core.TextNormalizer

data class RegistrationValidation(
    val normalizedUsername: String,
    val usernameError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null
) {
    val isValid: Boolean
        get() = usernameError == null && passwordError == null && confirmError == null
}

object AuthValidator {
    private val usernameRegex = Regex("^[A-Za-z0-9_.-]{3,32}$")
    private const val MIN_PASSWORD_LENGTH = 8
    private const val MAX_PASSWORD_LENGTH = 128

    fun validateLogin(username: String, password: String): String? {
        val trimmed = TextNormalizer.normalizeText(username)
        return when {
            trimmed.isEmpty() -> "Vui lòng nhập tên đăng nhập."
            password.isEmpty() -> "Vui lòng nhập mật khẩu."
            else -> null
        }
    }

    fun validateRegistration(
        username: String,
        password: String,
        confirmPassword: String
    ): RegistrationValidation {
        val normalizedUsername = TextNormalizer.normalizeText(username)
        val usernameError = when {
            normalizedUsername.isEmpty() -> "Vui lòng nhập tên đăng nhập."
            !usernameRegex.matches(normalizedUsername) -> "3–32 ký tự: chỉ gồm chữ, số, _, . hoặc -."
            else -> null
        }
        val passwordError = when {
            password.length < MIN_PASSWORD_LENGTH || password.length > MAX_PASSWORD_LENGTH ->
                "Mật khẩu phải từ $MIN_PASSWORD_LENGTH đến $MAX_PASSWORD_LENGTH ký tự."
            else -> null
        }
        val confirmError = when {
            confirmPassword.isEmpty() -> "Vui lòng nhập lại mật khẩu."
            confirmPassword != password -> "Mật khẩu nhập lại không khớp."
            else -> null
        }
        return RegistrationValidation(
            normalizedUsername = normalizedUsername,
            usernameError = usernameError,
            passwordError = passwordError,
            confirmError = confirmError
        )
    }
}
