package com.techvisiondz.app.core.auth

/**
 * Supplies a WebAuthn passkey assertion response obtained through Android Credential Manager.
 */
fun interface PasskeySignInProvider {
    /**
     * Shows the system passkey picker with [requestJson] (obtained from Supabase Auth
     * or fallback options) and returns the authentication response JSON.
     *
     * @throws PasskeySignInException when the user cancels, no passkey is available,
     *   or the app/device cannot satisfy the request.
     */
    suspend fun getPasskeyResponse(requestJson: String): String
}

/**
 * Domain failure of the native Passkey sign-in step, before Supabase is involved.
 */
sealed class PasskeySignInException(message: String, cause: Throwable? = null) :
    Exception(message, cause) {

    /** The user dismissed the passkey selector. */
    data object Cancelled : PasskeySignInException("Passkey sign-in cancelled")

    /** No usable passkey exists on the device for this relying party. */
    data object NoCredential : PasskeySignInException("No passkey available")

    /** Credential Manager passkey support is unavailable or misconfigured. */
    data object Unavailable : PasskeySignInException("Passkey sign-in is unavailable")

    /** The passkey credential assertion could not be completed. */
    data class Failed(override val cause: Throwable) :
        PasskeySignInException("Passkey sign-in failed", cause)
}
