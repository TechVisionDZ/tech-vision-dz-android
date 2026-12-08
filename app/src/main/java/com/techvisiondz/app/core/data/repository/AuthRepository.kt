package com.techvisiondz.app.core.data.repository

import com.techvisiondz.app.core.data.AuthenticatedUserInfo
import com.techvisiondz.app.core.data.AuthException
import com.techvisiondz.app.core.data.AuthState
import kotlinx.coroutines.flow.Flow

/**
 * Encapsulated challenge options for Passkey authentication, containing the
 * server-issued [challengeId] and WebAuthn options JSON required by Credential Manager.
 */
data class PasskeyAuthenticationChallenge(
    val challengeId: String,
    val optionsJson: String,
    val expiresAt: Long? = null,
)

/**
 * Abstraction over the Supabase Auth (GoTrue) session for the TECH VISION DZ app.
 *
 * Exposes session observation, the current identity, email/password sign-in,
 * sign-up, password recovery and sign-out. Authentication failures are reported
 * as [AuthException] so the UI never sees SDK-specific types or raw server
 * messages.
 *
 * Credentials are consumed here and never retained, logged or exposed; tokens
 * remain owned by the backing implementation.
 */
interface AuthRepository {

    /** Continuously emits the current [AuthState]. Starts at [AuthState.Loading]. */
    val authState: Flow<AuthState>

    /** The current [AuthState] at the moment it is queried. */
    fun currentAuthState(): AuthState

    /** Identity of the signed-in user, or null when signed out / still loading. */
    fun currentUserOrNull(): AuthenticatedUserInfo?

    /**
     * Signs the user in with email + password. On success the session becomes
     * active and [authState] emits [AuthState.Authenticated]. Throws
     * [AuthException] on invalid credentials, unconfirmed email, rate limiting,
     * network or backend failure.
     */
    suspend fun signInWithEmail(email: String, password: String)

    /**
     * Signs the user in with a Google ID token obtained from Android Credential
     * Manager. Supabase verifies the token, then either links the Google
     * identity to an existing account with the same verified email or creates a
     * new user — it never creates a duplicate for an email that already exists.
     * Throws [AuthException] on an invalid token, cancellation, network or
     * backend failure.
     */
    suspend fun signInWithGoogleIdToken(idToken: String)

    /**
     * Fetches WebAuthn authentication challenge options from Supabase Auth
     * (`POST /auth/v1/passkeys/authentication/options`) before prompting Credential Manager.
     */
    suspend fun getPasskeyAuthenticationChallenge(): PasskeyAuthenticationChallenge

    /**
     * Verifies the WebAuthn passkey assertion with Supabase Auth
     * (`POST /auth/v1/passkeys/authentication/verify`) using [challengeId] and [credentialJson].
     * Throws [AuthException] on an invalid assertion, cancellation, network or
     * backend failure.
     */
    suspend fun signInWithPasskeyResponse(challengeId: String, credentialJson: String)

    /**
     * Registers a new account with email + password. When email confirmation is
     * enabled the user stays unauthenticated until they confirm the email. Throws
     * [AuthException] on already-registered email, weak password, invalid email,
     * rate limiting, network or backend failure.
     */
    suspend fun signUpWithEmail(
        email: String,
        password: String,
        displayName: String,
        gender: String,
        country: String,
        dateOfBirth: String,
        avatarBytes: ByteArray?,
        avatarFileName: String?,
    )

    /**
     * Requests a password-reset email. To avoid account enumeration the backend
     * responds successfully for unknown addresses too; failures are only reported
     * for malformed/invalid emails, rate limiting, network or backend errors.
     *
     * @throws AuthException on failure.
     */
    suspend fun resetPassword(email: String)

    /**
     * Signs the current user out and clears the persisted session. Succeeds even
     * when there is no active session. Throws on network/backend failure.
     */
    suspend fun signOut()
}
