package com.techvisiondz.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.techvisiondz.app.core.auth.GoogleSignInException
import com.techvisiondz.app.core.auth.GoogleSignInProvider
import com.techvisiondz.app.core.auth.PasskeySignInException
import com.techvisiondz.app.core.auth.PasskeySignInProvider
import com.techvisiondz.app.core.data.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI state for the Sign In screen.
 *
 * @property email The raw email the user is typing.
 * @property password The raw password the user is typing.
 * @property emailError Field validation error for the email, or null.
 * @property passwordError Field validation error for the password, or null.
 * @property authError Authentication failure to surface, or null.
 * @property isLoading True while an email/password sign-in request is in flight.
 * @property signedIn True once the repository confirmed a session; the
 *   navigation host reacts to [com.techvisiondz.app.core.data.AuthState.Authenticated].
 * @property googleSignInAvailable True when a native Google provider is
 *   configured, which is also when the Google button is shown.
 * @property isGoogleSigningIn True while the Credential Manager picker and the
 *   subsequent Supabase token exchange are in flight.
 * @property passkeySignInAvailable True when passkey authentication is supported,
 *   which is also when the Passkey button is shown.
 * @property isPasskeySigningIn True while the Credential Manager passkey selector and
 *   assertion exchange are in flight.
 */
data class SignInUiState(
    val email: String = "",
    val password: String = "",
    val emailError: FieldError? = null,
    val passwordError: FieldError? = null,
    val authError: AuthError? = null,
    val isLoading: Boolean = false,
    val signedIn: Boolean = false,
    val googleSignInAvailable: Boolean = false,
    val isGoogleSigningIn: Boolean = false,
    val passkeySignInAvailable: Boolean = false,
    val isPasskeySigningIn: Boolean = false,
)

/**
 * Sign In state holder. Validates locally before calling the repository so
 * obviously invalid input never reaches Supabase, then reports auth failures
 * through [SignInUiState.authError] as a user-facing [AuthError].
 */
class SignInViewModel(
    private val repository: AuthRepository,
    private val googleSignInProvider: GoogleSignInProvider? = null,
    private val passkeySignInProvider: PasskeySignInProvider? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SignInUiState(
            googleSignInAvailable = googleSignInProvider != null,
            passkeySignInAvailable = passkeySignInProvider != null,
        ),
    )
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, authError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, authError = null) }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun signIn() {
        val state = _uiState.value
        if (state.isLoading || state.isGoogleSigningIn || state.isPasskeySigningIn) return

        val emailError = validateEmail(state.email)
        val passwordError = validateRequired(state.password)
        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(emailError = emailError, passwordError = passwordError, authError = null)
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, authError = null) }
        viewModelScope.launch {
            try {
                repository.signInWithEmail(state.email, state.password)
                _uiState.update { it.copy(isLoading = false, signedIn = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, authError = e.toAuthError()) }
            }
        }
    }

    /**
     * Starts native Google sign-in: the Credential Manager picker produces an
     * ID token that Supabase exchanges for a session. A user cancellation is
     * silent; every other failure is surfaced as a localized [AuthError].
     */
    fun signInWithGoogle() {
        val provider = googleSignInProvider ?: return
        val state = _uiState.value
        if (state.isLoading || state.isGoogleSigningIn || state.isPasskeySigningIn) return

        _uiState.update {
            it.copy(
                isGoogleSigningIn = true,
                authError = null,
                emailError = null,
                passwordError = null,
            )
        }
        viewModelScope.launch {
            try {
                val idToken = provider.getIdToken()
                repository.signInWithGoogleIdToken(idToken)
                _uiState.update { it.copy(isGoogleSigningIn = false, signedIn = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: GoogleSignInException.Cancelled) {
                _uiState.update { it.copy(isGoogleSigningIn = false) }
            } catch (e: GoogleSignInException.NoCredential) {
                _uiState.update {
                    it.copy(isGoogleSigningIn = false, authError = AuthError.GoogleNoAccount)
                }
            } catch (e: GoogleSignInException.Unavailable) {
                _uiState.update {
                    it.copy(isGoogleSigningIn = false, authError = AuthError.GoogleUnavailable)
                }
            } catch (e: GoogleSignInException.Failed) {
                _uiState.update {
                    it.copy(isGoogleSigningIn = false, authError = AuthError.GoogleFailed)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isGoogleSigningIn = false, authError = e.toAuthError())
                }
            }
        }
    }

    /**
     * Starts native Passkey sign-in: Credential Manager prompts for a passkey
     * and produces a WebAuthn assertion response. A user cancellation is silent;
     * every other failure is surfaced as a localized [AuthError].
     */
    fun signInWithPasskey() {
        val provider = passkeySignInProvider ?: return
        val state = _uiState.value
        if (state.isLoading || state.isGoogleSigningIn || state.isPasskeySigningIn) return

        _uiState.update {
            it.copy(
                isPasskeySigningIn = true,
                authError = null,
                emailError = null,
                passwordError = null,
            )
        }
        viewModelScope.launch {
            try {
                val challenge = repository.getPasskeyAuthenticationChallenge()
                val responseJson = provider.getPasskeyResponse(challenge.optionsJson)
                repository.signInWithPasskeyResponse(challenge.challengeId, responseJson)
                _uiState.update { it.copy(isPasskeySigningIn = false, signedIn = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: PasskeySignInException.Cancelled) {
                _uiState.update { it.copy(isPasskeySigningIn = false) }
            } catch (e: PasskeySignInException.NoCredential) {
                _uiState.update {
                    it.copy(isPasskeySigningIn = false, authError = AuthError.PasskeyNoAccount)
                }
            } catch (e: PasskeySignInException.Unavailable) {
                _uiState.update {
                    it.copy(isPasskeySigningIn = false, authError = AuthError.PasskeyUnavailable)
                }
            } catch (e: PasskeySignInException.Failed) {
                _uiState.update {
                    it.copy(isPasskeySigningIn = false, authError = AuthError.PasskeyFailed)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isPasskeySigningIn = false, authError = e.toAuthError())
                }
            }
        }
    }

    companion object {
        fun factory(
            repository: AuthRepository,
            googleSignInProvider: GoogleSignInProvider? = null,
            passkeySignInProvider: PasskeySignInProvider? = null,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { SignInViewModel(repository, googleSignInProvider, passkeySignInProvider) }
        }
    }
}
