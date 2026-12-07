package com.techvisiondz.app.feature.account

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.techvisiondz.app.R
import com.techvisiondz.app.core.data.DataException
import com.techvisiondz.app.core.data.model.AccountDeletionStatus
import com.techvisiondz.app.core.data.model.UserProfile
import com.techvisiondz.app.core.data.repository.AuthRepository
import com.techvisiondz.app.core.data.repository.ProfileRepository
import com.techvisiondz.app.core.data.repository.SupabaseProfileRepository
import com.techvisiondz.app.feature.auth.AuthError
import com.techvisiondz.app.feature.auth.toAuthError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Account-level action failures that are not sign-in/sign-out failures. */
enum class AccountActionError(@StringRes val messageRes: Int) {
    /** The server refused the action, e.g. an administrator account. */
    NotAllowed(R.string.account_deletion_admin_blocked),
    Network(R.string.auth_error_network),
    Unknown(R.string.account_deletion_error),
}

/** Positive account-level outcome to confirm to the user. */
enum class AccountDeletionNotice(@StringRes val messageRes: Int) {
    Scheduled(R.string.account_deletion_success),
    Cancelled(R.string.account_deletion_cancelled),
    PasswordResetSent(R.string.account_change_password_sent),
}

/**
 * UI state for the Account / Profile screen.
 *
 * @property profile The loaded profile to display, or null while not loaded.
 * @property isLoading True while the profile (or a retry) is being loaded.
 * @property isLoggingOut True while a sign-out request is in flight.
 * @property error The last account-level failure to surface (profile load or
 *   sign-out), or null.
 * @property isAdmin True when the server identified the user as an
 *   administrator; the deletion section is hidden in that case.
 * @property isDeletionBusy True while a deletion request or cancellation is in
 *   flight.
 * @property deletionError The last deletion failure, or null.
 * @property deletionNotice The last successful deletion outcome, or null.
 * @property showDeletionConfirmation True while the explicit confirmation
 *   dialog is open.
 */
data class AccountUiState(
    val profile: UserProfile? = null,
    val isLoading: Boolean = false,
    val isLoggingOut: Boolean = false,
    val error: AuthError? = null,
    val isAdmin: Boolean = false,
    val isDeletionBusy: Boolean = false,
    val deletionError: AccountActionError? = null,
    val deletionNotice: AccountDeletionNotice? = null,
    val showDeletionConfirmation: Boolean = false,
) {
    /** True when the server has this account scheduled for deletion. */
    val isPendingDeletion: Boolean get() = profile?.isPendingDeletion == true

    /** ISO timestamp of the scheduled permanent deletion, when pending. */
    val deletionScheduledFor: String? get() = profile?.deletionScheduledFor
}

/**
 * Account / Profile state holder.
 *
 * Loads the signed-in user's profile from the existing `profiles` table and
 * exposes it as an immutable [StateFlow]. If that query fails, it falls back to
 * the authenticated identity so the user still sees their account details.
 * Sign-out reuses [AuthRepository.signOut]; the navigation host reacts to the
 * resulting [com.techvisiondz.app.core.data.AuthState.Unauthenticated].
 *
 * Account deletion only ever calls the server-side RPCs through
 * [ProfileRepository]: the app never deletes the Auth user and never shortens
 * the 15-day grace period. The administrator check mirrors the server rule so
 * the option is hidden, while the backend remains the authority.
 */
class AccountViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountUiState())
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    /** (Re)loads the own profile row and administrator flag, falling back to the auth identity. */
    fun loadProfile() {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val profile = profileRepository.getOwnProfile()
                val isAdmin = loadAdminFlag()
                _uiState.update {
                    it.copy(profile = profile, isLoading = false, isAdmin = isAdmin)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // The auth identity alone is enough to render the account screen;
                // a missing/rejected profiles row must not lock the user out.
                val fallback = authRepository.currentUserOrNull()?.let { user ->
                    UserProfile(
                        id = user.id,
                        email = user.email,
                        displayName = user.displayName,
                    )
                }
                val isAdmin = loadAdminFlag()
                _uiState.update {
                    it.copy(profile = fallback, isLoading = false, isAdmin = isAdmin)
                }
            }
        }
    }

    /**
     * Signs the current user out. Duplicate taps while a sign-out is already
     * in flight are ignored. The navigation host observes the auth flow.
     */
    fun signOut() {
        if (_uiState.value.isLoggingOut) return
        _uiState.update { it.copy(isLoggingOut = true, error = null) }
        viewModelScope.launch {
            try {
                authRepository.signOut()
                _uiState.update { it.copy(isLoggingOut = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoggingOut = false, error = e.toAuthError()) }
            }
        }
    }

    /** Opens the explicit warning dialog without contacting the server. */
    fun requestDeletionConfirmation() {
        if (_uiState.value.isDeletionBusy || _uiState.value.isAdmin) return
        _uiState.update {
            it.copy(
                showDeletionConfirmation = true,
                deletionError = null,
                deletionNotice = null,
            )
        }
    }

    /** Closes the confirmation dialog without requesting deletion. */
    fun dismissDeletionConfirmation() {
        if (_uiState.value.isDeletionBusy) return
        _uiState.update { it.copy(showDeletionConfirmation = false) }
    }

    /**
     * Requests deletion after the user confirmed the warning. The server
     * schedules permanent deletion 15 days out and remains the authority on
     * the grace period and the administrator exclusion.
     */
    fun confirmDeletionRequest() {
        if (_uiState.value.isDeletionBusy) return
        _uiState.update {
            it.copy(
                isDeletionBusy = true,
                showDeletionConfirmation = false,
                deletionError = null,
                deletionNotice = null,
            )
        }
        viewModelScope.launch {
            try {
                val status = profileRepository.requestAccountDeletion()
                _uiState.update { current ->
                    current.copy(
                        isDeletionBusy = false,
                        deletionNotice = AccountDeletionNotice.Scheduled,
                        profile = current.profile?.withDeletionStatus(status),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isDeletionBusy = false,
                        deletionError = e.toAccountActionError(),
                    )
                }
            }
        }
    }

    /** Cancels a pending deletion request and returns the account to active. */
    fun cancelDeletionRequest() {
        if (_uiState.value.isDeletionBusy) return
        _uiState.update {
            it.copy(
                isDeletionBusy = true,
                deletionError = null,
                deletionNotice = null,
            )
        }
        viewModelScope.launch {
            try {
                profileRepository.cancelAccountDeletion()
                _uiState.update { current ->
                    current.copy(
                        isDeletionBusy = false,
                        deletionNotice = AccountDeletionNotice.Cancelled,
                        profile = current.profile?.copy(
                            accountStatus = AccountDeletionStatus.ACTIVE,
                            deletionRequestedAt = null,
                            deletionScheduledFor = null,
                        ),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isDeletionBusy = false,
                        deletionError = e.toAccountActionError(),
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun clearDeletionFeedback() {
        _uiState.update { it.copy(deletionError = null, deletionNotice = null) }
    }

    /** Requests a password reset email for the current account email address. */
    fun requestPasswordReset() {
        val email = _uiState.value.profile?.email ?: authRepository.currentUserOrNull()?.email
        if (email.isNullOrBlank()) return
        viewModelScope.launch {
            try {
                authRepository.resetPassword(email)
                _uiState.update {
                    it.copy(
                        deletionNotice = AccountDeletionNotice.PasswordResetSent,
                        deletionError = null,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(deletionError = AccountActionError.Unknown)
                }
            }
        }
    }

    /** Reads the admin flag; a failure simply leaves the section visible. */
    private suspend fun loadAdminFlag(): Boolean = try {
        profileRepository.isAdmin()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        false
    }

    private fun UserProfile.withDeletionStatus(status: AccountDeletionStatus): UserProfile = copy(
        accountStatus = if (status.isPendingDeletion) {
            AccountDeletionStatus.PENDING_DELETION
        } else {
            AccountDeletionStatus.ACTIVE
        },
        deletionRequestedAt = status.deletionRequestedAt,
        deletionScheduledFor = status.deletionScheduledFor,
    )

    private fun Throwable.toAccountActionError(): AccountActionError = when (this) {
        is DataException.Authorization, is DataException.Authentication -> {
            AccountActionError.NotAllowed
        }
        is DataException.Network -> AccountActionError.Network
        else -> AccountActionError.Unknown
    }

    companion object {
        fun factory(
            authRepository: AuthRepository,
            profileRepository: ProfileRepository = SupabaseProfileRepository(),
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { AccountViewModel(authRepository, profileRepository) }
        }
    }
}
