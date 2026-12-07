package com.techvisiondz.app.core.auth

/**
 * Supplies a Google ID token obtained through Android Credential Manager.
 *
 * The token is handed to Supabase Auth (`signInWith(IDToken)`) and is never
 * logged or persisted by the app: the SDK owns the resulting session.
 */
fun interface GoogleSignInProvider {
    /**
     * Shows the system Google account picker and returns the ID token.
     *
     * @throws GoogleSignInException when the user cancels, no Google account is
     *   available, or the app/device cannot satisfy the request.
     */
    suspend fun getIdToken(): String
}

/**
 * Domain failure of the native Google sign-in step, before Supabase is
 * involved. Keeping these separate from [com.techvisiondz.app.core.data.AuthException]
 * lets the UI react to a user cancellation without showing an error.
 */
sealed class GoogleSignInException(message: String, cause: Throwable? = null) :
    Exception(message, cause) {

    /** The user dismissed the Google account picker. */
    data object Cancelled : GoogleSignInException("Google sign-in cancelled")

    /** No usable Google account exists on the device. */
    data object NoCredential : GoogleSignInException("No Google account available")

    /**
     * Credential Manager is unavailable, the returned credential had an
     * unexpected type, or the Android OAuth client is misconfigured.
     */
    data object Unavailable : GoogleSignInException("Google sign-in is unavailable")

    /** The credential could not be parsed into an ID token. */
    data class Failed(override val cause: Throwable) :
        GoogleSignInException("Google sign-in failed", cause)
}
