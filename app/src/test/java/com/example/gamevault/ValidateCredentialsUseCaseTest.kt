package com.example.gamevault

import com.example.gamevault.domain.usecase.CredentialsError
import com.example.gamevault.domain.usecase.ValidateCredentialsUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidateCredentialsUseCaseTest {

    private val validate = ValidateCredentialsUseCase()

    @Test
    fun `valid email and password pass`() {
        assertNull(validate("ali@mail.com", "123456"))
    }

    @Test
    fun `blank email is reported first`() {
        assertEquals(CredentialsError.EmailEmpty, validate("  ", ""))
    }

    @Test
    fun `email without domain is invalid`() {
        assertEquals(CredentialsError.EmailInvalid, validate("ali@mail", "123456"))
    }

    @Test
    fun `password shorter than six characters is rejected`() {
        assertEquals(CredentialsError.PasswordTooShort, validate("ali@mail.com", "12345"))
    }
}
