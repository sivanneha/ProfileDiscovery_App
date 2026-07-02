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

data class ForgotPasswordUiState(
    val email: String = "",
    val securityAnswer: String = "",
    val newPassword: String = "",
    val emailError: String? = null,
    val securityAnswerError: String? = null,
    val newPasswordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, emailError = null, errorMessage = null) }
    fun onSecurityAnswerChange(v: String) = _uiState.update { it.copy(securityAnswer = v, securityAnswerError = null, errorMessage = null) }
    fun onNewPasswordChange(v: String) = _uiState.update { it.copy(newPassword = v, newPasswordError = null, errorMessage = null) }

    fun resetPassword() {
        val s = _uiState.value
        val emailError = if (!Validators.isValidEmail(s.email)) "Enter a valid email address" else null
        val answerError = if (s.securityAnswer.isBlank()) "Security answer is required" else null
        val passwordError = if (!Validators.isValidPassword(s.newPassword)) "Password must be at least 6 characters" else null

        if (emailError != null || answerError != null || passwordError != null) {
            _uiState.update {
                it.copy(emailError = emailError, securityAnswerError = answerError, newPasswordError = passwordError)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.resetPassword(s.email.trim(), s.securityAnswer, s.newPassword)
            when (result) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, successMessage = "Password reset successfully. Please log in.")
                }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
