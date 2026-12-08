package com.techvisiondz.app.feature.auth

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.techvisiondz.app.core.data.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SignUpUiState(
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val gender: String = "Male",
    val country: String = "Algeria",
    val dateOfBirth: String = "",
    val avatarUri: Uri? = null,
    val avatarBytes: ByteArray? = null,
    val avatarFileName: String? = null,
    val displayNameError: FieldError? = null,
    val emailError: FieldError? = null,
    val passwordError: FieldError? = null,
    val confirmPasswordError: FieldError? = null,
    val genderError: FieldError? = null,
    val countryError: FieldError? = null,
    val dateOfBirthError: FieldError? = null,
    val avatarError: FieldError? = null,
    val authError: AuthError? = null,
    val isLoading: Boolean = false,
    val signUpSucceeded: Boolean = false,
    val signedUpEmail: String = "",
)

class SignUpViewModel(
    private val repository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun onDisplayNameChange(value: String) {
        _uiState.update { it.copy(displayName = value, displayNameError = null, authError = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, authError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(password = value, passwordError = null, confirmPasswordError = null, authError = null)
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null, authError = null) }
    }

    fun onGenderChange(value: String) {
        _uiState.update { it.copy(gender = value, genderError = null, authError = null) }
    }

    fun onCountryChange(value: String) {
        _uiState.update { it.copy(country = value, countryError = null, authError = null) }
    }

    fun onDateOfBirthChange(value: String) {
        _uiState.update { it.copy(dateOfBirth = value, dateOfBirthError = null, authError = null) }
    }

    fun onAvatarSelected(uri: Uri, bytes: ByteArray, fileName: String) {
        _uiState.update {
            it.copy(
                avatarUri = uri,
                avatarBytes = bytes,
                avatarFileName = fileName,
                avatarError = null,
                authError = null,
            )
        }
    }

    fun onAvatarRemoved() {
        _uiState.update {
            it.copy(
                avatarUri = null,
                avatarBytes = null,
                avatarFileName = null,
                avatarError = null,
                authError = null,
            )
        }
    }

    fun onAvatarError(error: FieldError) {
        _uiState.update { it.copy(avatarError = error, authError = null) }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun signUp() {
        val state = _uiState.value
        if (state.isLoading) return

        val displayNameError = validateDisplayName(state.displayName)
        val emailError = validateEmail(state.email)
        val passwordError = validatePassword(state.password)
        val confirmPasswordError = validateConfirmPassword(state.password, state.confirmPassword)
        val genderError = validateGender(state.gender)
        val countryError = validateCountry(state.country)
        val dateOfBirthError = validateDateOfBirth(state.dateOfBirth)
        if (displayNameError != null || emailError != null || passwordError != null || confirmPasswordError != null || genderError != null || countryError != null || dateOfBirthError != null) {
            _uiState.update {
                it.copy(
                    displayNameError = displayNameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError,
                    genderError = genderError,
                    countryError = countryError,
                    dateOfBirthError = dateOfBirthError,
                    authError = null,
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, authError = null) }
        viewModelScope.launch {
            try {
                val signedUpEmail = state.email.trim()
                repository.signUpWithEmail(
                    email = signedUpEmail,
                    password = state.password,
                    displayName = state.displayName.trim(),
                    gender = state.gender.trim(),
                    country = state.country.trim(),
                    dateOfBirth = state.dateOfBirth.trim(),
                    avatarBytes = state.avatarBytes,
                    avatarFileName = state.avatarFileName,
                )
                _uiState.update {
                    it.copy(isLoading = false, signUpSucceeded = true, signedUpEmail = signedUpEmail)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, authError = e.toAuthError()) }
            }
        }
    }

    companion object {
        fun factory(repository: AuthRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { SignUpViewModel(repository) }
        }
    }
}
