package com.profilediscovery.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.profilediscovery.common.Resource
import com.profilediscovery.common.Validators
import com.profilediscovery.data.local.entity.ProfileEntity
import com.profilediscovery.data.repository.AuthRepository
import com.profilediscovery.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileFormState(
    val fullName: String = "",
    val age: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val occupation: String = "",
    val location: String = "",
    val aboutMe: String = "",
    val profileImageUri: String? = null,
    val fullNameError: String? = null,
    val ageError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val hasExistingProfile: Boolean = false,
    val errorMessage: String? = null,
    val saveSuccess: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileFormState())
    val uiState: StateFlow<ProfileFormState> = _uiState.asStateFlow()

    private var userId: Long = -1L

    init {
        viewModelScope.launch {
            userId = authRepository.currentUserId.first()
            loadProfile()
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val existing = profileRepository.getProfile(userId)
            if (existing != null) {
                _uiState.update {
                    it.copy(
                        fullName = existing.fullName,
                        age = existing.age.toString(),
                        email = existing.email,
                        phoneNumber = existing.phoneNumber,
                        occupation = existing.occupation,
                        location = existing.location,
                        aboutMe = existing.aboutMe,
                        profileImageUri = existing.profileImageUri,
                        hasExistingProfile = true,
                        isLoading = false
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onFullNameChange(v: String) = _uiState.update { it.copy(fullName = v, fullNameError = null) }
    fun onAgeChange(v: String) = _uiState.update { it.copy(age = v, ageError = null) }
    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, emailError = null) }
    fun onPhoneChange(v: String) = _uiState.update { it.copy(phoneNumber = v, phoneError = null) }
    fun onOccupationChange(v: String) = _uiState.update { it.copy(occupation = v) }
    fun onLocationChange(v: String) = _uiState.update { it.copy(location = v) }
    fun onAboutMeChange(v: String) = _uiState.update { it.copy(aboutMe = v) }
    fun onProfileImageSelected(uri: String) = _uiState.update { it.copy(profileImageUri = uri) }

    fun saveProfile() {
        val s = _uiState.value
        val fullNameError = if (!Validators.isValidName(s.fullName)) "Enter your full name" else null
        val ageError = if (!Validators.isValidAge(s.age)) "Enter a valid age" else null
        val emailError = if (!Validators.isValidEmail(s.email)) "Enter a valid email address" else null
        val phoneError = if (!Validators.isValidPhone(s.phoneNumber)) "Enter a valid phone number" else null

        if (fullNameError != null || ageError != null || emailError != null || phoneError != null) {
            _uiState.update {
                it.copy(
                    fullNameError = fullNameError,
                    ageError = ageError,
                    emailError = emailError,
                    phoneError = phoneError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val entity = ProfileEntity(
                userId = userId,
                fullName = s.fullName.trim(),
                age = s.age.toInt(),
                email = s.email.trim(),
                phoneNumber = s.phoneNumber.trim(),
                occupation = s.occupation.trim(),
                location = s.location.trim(),
                aboutMe = s.aboutMe.trim(),
                profileImageUri = s.profileImageUri
            )
            val result = profileRepository.saveProfile(entity)
            when (result) {
                is Resource.Success -> _uiState.update { it.copy(isSaving = false, saveSuccess = true, hasExistingProfile = true) }
                is Resource.Error -> _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
                Resource.Loading -> Unit
            }
        }
    }

    fun consumeSaveSuccess() = _uiState.update { it.copy(saveSuccess = false) }
}
