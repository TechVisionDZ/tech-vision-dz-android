package com.techvisiondz.app.core.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CancellationException

/**
 * [GoogleSignInProvider] backed by Android Credential Manager.
 *
 * `serverClientId` must be the *web* OAuth client ID registered in the same
 * Google Cloud project as the Supabase Google provider, because Supabase
 * validates the token audience against that client. The app also needs an
 * Android OAuth client for `com.techvisiondz.app` and each signing certificate
 * (debug and release); without it Google returns a developer-error and no
 * credential can be issued. See the project documentation for the exact
 * external configuration.
 */
class CredentialManagerGoogleSignInProvider(
    private val context: Context,
    private val serverClientId: String,
) : GoogleSignInProvider {

    override suspend fun getIdToken(): String {
        if (serverClientId.isBlank()) throw GoogleSignInException.Unavailable

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(
                GetGoogleIdOption.Builder()
                    .setServerClientId(serverClientId)
                    // Show every Google account on the device, not only the
                    // ones already authorized for this app.
                    .setFilterByAuthorizedAccounts(false)
                    .setAutoSelectEnabled(false)
                    .build(),
            )
            .build()

        val response = try {
            CredentialManager.create(context).getCredential(
                context = context,
                request = request,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            throw GoogleSignInException.Cancelled
        } catch (e: NoCredentialException) {
            throw GoogleSignInException.NoCredential
        } catch (e: androidx.credentials.exceptions.GetCredentialProviderConfigurationException) {
            throw GoogleSignInException.Unavailable
        } catch (e: GetCredentialException) {
            throw GoogleSignInException.Failed(e)
        }

        val credential = response.credential
        if (credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            throw GoogleSignInException.Unavailable
        }
        return try {
            GoogleIdTokenCredential.createFrom(credential.data).idToken
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw GoogleSignInException.Failed(e)
        }
    }
}
