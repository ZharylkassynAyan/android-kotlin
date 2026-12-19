package com.example.gamevault.presentation

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.R
import com.example.gamevault.domain.repository.AuthRepository
import com.example.gamevault.domain.usecase.CredentialsError
import com.example.gamevault.domain.usecase.ValidateCredentialsUseCase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    @StringRes val emailError: Int? = null,
    @StringRes val passwordError: Int? = null,
    @StringRes val errorMessage: Int? = null,
    val isLoading: Boolean = false,
    val isSignedIn: Boolean = false
)

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val validateCredentials: ValidateCredentialsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null, errorMessage = null) }
    }

    fun onSignInClick() = authenticate(isSignUp = false)

    fun onCreateAccountClick() = authenticate(isSignUp = true)

    private fun authenticate(isSignUp: Boolean) {
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password

        when (validateCredentials(email, password)) {
            CredentialsError.EmailEmpty ->
                return showFieldError(email = R.string.error_email_empty)
            CredentialsError.EmailInvalid ->
                return showFieldError(email = R.string.error_email_invalid)
            CredentialsError.PasswordTooShort ->
                return showFieldError(password = R.string.error_password_short)
            null -> Unit
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                if (isSignUp) authRepository.signUp(email, password)
                else authRepository.signIn(email, password)
                _uiState.update { it.copy(isLoading = false, isSignedIn = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("GameVault", "Authentication failed: ${e.message}", e)
                _uiState.update { it.copy(isLoading = false, errorMessage = e.toMessageRes()) }
            }
        }
    }

    private fun showFieldError(@StringRes email: Int? = null, @StringRes password: Int? = null) {
        _uiState.update { it.copy(emailError = email, passwordError = password) }
    }
}

@StringRes
fun Throwable.toMessageRes(): Int = when (this) {
    is FirebaseAuthWeakPasswordException -> R.string.error_password_short   // must come first
    is FirebaseAuthInvalidCredentialsException -> R.string.error_wrong_credentials
    is FirebaseAuthUserCollisionException -> R.string.error_email_taken
    is FirebaseNetworkException -> R.string.error_no_connection
    else -> R.string.error_generic
}
