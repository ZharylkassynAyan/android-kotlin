package com.example.gamevault.domain.usecase

enum class CredentialsError { EmailEmpty, EmailInvalid, PasswordTooShort }

class ValidateCredentialsUseCase {

    /** Returns the first problem found, or null when both fields are fine. */
    operator fun invoke(email: String, password: String): CredentialsError? = when {
        email.isBlank() -> CredentialsError.EmailEmpty
        !EMAIL.matches(email.trim()) -> CredentialsError.EmailInvalid
        password.length < MIN_PASSWORD -> CredentialsError.PasswordTooShort
        else -> null
    }

    companion object {
        const val MIN_PASSWORD = 6
        private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}
