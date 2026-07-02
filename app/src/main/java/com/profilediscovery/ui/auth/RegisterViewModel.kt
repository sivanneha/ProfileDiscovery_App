package com.profilediscovery.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k2l.profilediscovery.common.Resource
import com.k2l.profilediscovery.common.Validators
import com.k2l.profilediscovery.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val securityAnswer: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val securityAnswerError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registerSuccess: Boolean = false
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, emailError = null, errorMessage = null) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, passwordError = null, errorMessage = null) }
    fun onConfirmPasswordChange(v: String) = _uiState.update { it.copy(confirmPassword = v, confirmPasswordError = null, errorMessage = null) }
    fun onSecurityAnswerChange(v: String) = _uiState.update { it.copy(securityAnswer = v, securityAnswerError = null, errorMessage = null) }

    fun register() {
        val s = _uiState.value
        val emailError = if (!Validators.isValidEmail(s.email)) "Enter a valid email address" else null
        val passwordError = if (!Validators.isValidPassword(s.password)) "Password must be at least 6 characters" else null
        val confirmError = if (!Validators.passwordsMatch(s.password, s.confirmPassword)) "Passwords do not match" else null
        val securityError = if (s.securityAnswer.isBlank()) "Required for password recovery" else null

        if (emailError != null || passwordError != null || confirmError != null || securityError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmError,
                    securityAnswerError = securityError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.register(s.email.trim(), s.password, s.securityAnswer)
            when (result) {
                is Resource.Success -> _uiState.update { it.copy(isLoading = false, registerSuccess = true) }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
