package com.techvisiondz.app.core.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPublicKeyCredentialOption
import androidx.credentials.PublicKeyCredential
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import kotlinx.coroutines.CancellationException

/**
 * [PasskeySignInProvider] backed by Android Credential Manager.
 *
 * Prompts the user to select a passkey using WebAuthn assertion challenge options
 * [requestJson] from Supabase Auth for Relying Party ID `techvisiondz.com`.
 * Digital Asset Links (`assetlinks.json`) on the host must associate
 * `com.techvisiondz.app` and its production release signing certificate.
 */
class CredentialManagerPasskeySignInProvider(
    private val context: Context,
    private val defaultRpId: String = DEFAULT_RP_ID,
) : PasskeySignInProvider {

    override suspend fun getPasskeyResponse(requestJson: String): String {
        val effectiveRequestJson = requestJson.ifBlank {
            buildFallbackWebAuthnAssertionRequestJson(defaultRpId)
        }
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetPublicKeyCredentialOption(effectiveRequestJson))
            .build()

        val response = try {
            CredentialManager.create(context).getCredential(
                context = context,
                request = request,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            throw PasskeySignInException.Cancelled
        } catch (e: NoCredentialException) {
            throw PasskeySignInException.NoCredential
        } catch (e: GetCredentialException) {
            throw PasskeySignInException.Unavailable
        }

        val credential = response.credential
        if (credential !is PublicKeyCredential) {
            throw PasskeySignInException.Unavailable
        }
        return credential.authenticationResponseJson
    }

    companion object {
        const val DEFAULT_RP_ID = "techvisiondz.com"

        /**
         * Builds a minimal fallback WebAuthn assertion request JSON string for [rpId].
         */
        fun buildFallbackWebAuthnAssertionRequestJson(rpId: String): String =
            """{"rpId":"$rpId","challenge":"techvision-passkey-challenge"}"""
    }
}
