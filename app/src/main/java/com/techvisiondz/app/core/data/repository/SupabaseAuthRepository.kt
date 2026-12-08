package com.techvisiondz.app.core.data.repository

import com.techvisiondz.app.core.config.AppConfig
import com.techvisiondz.app.core.data.AuthenticatedUserInfo
import com.techvisiondz.app.core.data.AuthException
import com.techvisiondz.app.core.data.AuthState
import com.techvisiondz.app.core.data.toDataException
import com.techvisiondz.app.core.network.SupabaseClientProvider
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.auth.user.UserSession
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

/**
 * Supabase-backed [AuthRepository] for the existing TECH VISION DZ project.
 *
 * Wraps the GoTrue [Auth] plugin:
 *  - the session status [Flow] is mapped to [AuthState] — Loading / Unauth / Auth / Error;
 *  - the current user identity is read from the SDK's current session;
 *  - sign-in/sign-up/password recovery call GoTrue directly;
 *  - sign-out revokes and clears the session.
 *
 * Tokens and credentials are never exposed or logged: they remain owned by the
 * SDK and are attached to requests automatically. The session itself is
 * persisted by the SDK's default `SettingsSessionManager` (SharedPreferences on
 * Android) and reloaded on process restart, so no custom token storage exists.
 *
 * SDK failures are converted to [AuthException] so the UI maps them to
 * localized messages instead of raw server errors.
 */
class SupabaseAuthRepository(
    private val auth: Auth = SupabaseClientProvider.auth,
) : AuthRepository {

    override val authState: Flow<AuthState> = auth.sessionStatus.map { it.toAuthState() }

    override fun currentAuthState(): AuthState = auth.sessionStatus.value.toAuthState()

    override fun currentUserOrNull(): AuthenticatedUserInfo? =
        auth.currentUserOrNull()?.toAuthenticatedUserInfo()

    override suspend fun signInWithEmail(email: String, password: String) {
        runAuth {
            auth.signInWith(Email) {
                this.email = email.trim()
                this.password = password
            }
        }
    }

    override suspend fun signInWithGoogleIdToken(idToken: String) {
        runAuth {
            auth.signInWith(IDToken) {
                this.idToken = idToken
                provider = Google
            }
        }
    }

    override suspend fun getPasskeyAuthenticationChallenge(): PasskeyAuthenticationChallenge {
        return try {
            val url = AppConfig.SUPABASE_URL.trim()
            val key = AppConfig.SUPABASE_ANON_KEY.trim()
            if (url.isBlank() || key.isBlank()) {
                throw AuthException.Unknown(IllegalStateException("Supabase configuration is missing"))
            }
            val response = SupabaseClientProvider.client.httpClient.post("$url/auth/v1/passkeys/authentication/options") {
                headers {
                    append("apikey", key)
                    append("Content-Type", "application/json")
                }
            }
            if (response.status.value in 200..299) {
                val responseBody = response.bodyAsText()
                val jsonElement = Json.parseToJsonElement(responseBody)
                val jsonObject = jsonElement.jsonObject
                val challengeId = jsonObject["challenge_id"]?.jsonPrimitive?.content
                    ?: throw AuthException.Unknown(IllegalStateException("Missing challenge_id"))
                val optionsElement = jsonObject["options"]
                    ?: throw AuthException.Unknown(IllegalStateException("Missing passkey options"))
                val optionsJson = when {
                    optionsElement is JsonObject -> optionsElement.toString()
                    optionsElement is JsonPrimitive -> optionsElement.content
                    else -> optionsElement.toString()
                }
                val expiresAt = jsonObject["expires_at"]?.jsonPrimitive?.longOrNull
                PasskeyAuthenticationChallenge(
                    challengeId = challengeId,
                    optionsJson = optionsJson,
                    expiresAt = expiresAt,
                )
            } else {
                throw AuthException.Server()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: AuthException) {
            throw e
        } catch (e: Exception) {
            throw e.toAuthException()
        }
    }

    override suspend fun signInWithPasskeyResponse(challengeId: String, credentialJson: String) {
        runAuth {
            if (challengeId.isBlank() || credentialJson.isBlank()) {
                throw AuthException.InvalidCredentials()
            }
            try {
                val url = AppConfig.SUPABASE_URL.trim()
                val key = AppConfig.SUPABASE_ANON_KEY.trim()
                val credentialElement = Json.parseToJsonElement(credentialJson)
                val requestBody = buildJsonObject {
                    put("challenge_id", challengeId)
                    put("credential", credentialElement)
                }
                val response = SupabaseClientProvider.client.httpClient.post("$url/auth/v1/passkeys/authentication/verify") {
                    headers {
                        append("apikey", key)
                        append("Content-Type", "application/json")
                    }
                    setBody(requestBody.toString())
                }
                if (response.status.value in 200..299) {
                    val sessionJson = response.bodyAsText()
                    val json = Json { ignoreUnknownKeys = true }
                    val session = json.decodeFromString<UserSession>(sessionJson)
                    auth.importSession(session)
                } else {
                    throw AuthException.InvalidCredentials()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: AuthException) {
                throw e
            } catch (e: Exception) {
                throw e.toAuthException()
            }
        }
    }

    override suspend fun signUpWithEmail(
        email: String,
        password: String,
        displayName: String,
        gender: String,
        country: String,
        dateOfBirth: String,
        avatarBytes: ByteArray?,
        avatarFileName: String?,
    ) {
        runAuth {
            var avatarUrl: String? = null
            if (avatarBytes != null) {
                val fileName = avatarFileName.takeIf { !it.isNullOrBlank() } ?: "avatar.png"
                val storagePath = "avatars/${System.currentTimeMillis()}_${fileName}"
                try {
                    SupabaseClientProvider.storage.from("avatars").upload(storagePath, avatarBytes) {
                        upsert = true
                    }
                    avatarUrl = SupabaseClientProvider.publicMediaUrl("avatars", storagePath)
                } catch (e: Exception) {
                    // Storage upload might require auth session; if unauthenticated due to pending email confirmation,
                    // we catch and proceed with metadata.
                }
            }

            auth.signUpWith(Email) {
                this.email = email.trim()
                this.password = password
                data = buildJsonObject {
                    put("display_name", displayName.trim())
                    put("gender", gender.trim())
                    put("country", country.trim())
                    put("date_of_birth", dateOfBirth.trim())
                    if (!avatarUrl.isNullOrBlank()) {
                        put("avatar_url", avatarUrl.trim())
                    }
                }
            }

            try {
                SupabaseClientProvider.postgrest.rpc(
                    "complete_user_registration",
                    buildJsonObject {
                        put("p_display_name", displayName.trim())
                        put("p_gender", gender.trim())
                        put("p_country", country.trim())
                        put("p_date_of_birth", dateOfBirth.trim())
                        put("p_avatar_url", avatarUrl?.trim() ?: "")
                    }
                )
            } catch (e: Exception) {
                // Safe to ignore if session is pending email confirmation; backend trigger will process raw_user_meta_data
            }
        }
    }

    override suspend fun resetPassword(email: String) {
        runAuth {
            auth.resetPasswordForEmail(email.trim())
        }
    }

    override suspend fun signOut() {
        try {
            auth.signOut()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw e.toDataException()
        }
    }
}

/** Runs an auth call, rethrowing cancellation and converting failures to [AuthException]. */
private suspend fun runAuth(block: suspend () -> Unit) {
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        throw e.toAuthException()
    }
}

/**
 * Maps a raw Supabase/Ktor auth failure into an [AuthException].
 *
 * `internal` and deliberately independent of the SDK response objects where
 * possible: the classification of an [AuthErrorCode] + HTTP status is a pure
 * decision so the contract can be unit-tested with synthetic inputs.
 */
internal fun Throwable.toAuthException(): AuthException {
    if (this is CancellationException) throw this
    val rest = this as? RestException
    val errorCode = (this as? AuthRestException)?.errorCode
    if (rest != null) {
        return mapAuthFailure(errorCode, rest.statusCode)
    }
    return when (this) {
        is HttpRequestTimeoutException, is HttpRequestException, is IOException ->
            AuthException.Network(this)
        else -> AuthException.Unknown(this)
    }
}

/**
 * Classifies a GoTrue [AuthErrorCode] (+ HTTP status) into an [AuthException].
 * `internal` and pure so synthetic codes/statuses are unit-testable.
 */
internal fun mapAuthFailure(errorCode: AuthErrorCode?, statusCode: Int?): AuthException {
    val classified = when (errorCode) {
        AuthErrorCode.InvalidCredentials,
        AuthErrorCode.UserNotFound,
        AuthErrorCode.EmailAddressNotAuthorized,
        -> AuthException.InvalidCredentials()

        AuthErrorCode.EmailNotConfirmed -> AuthException.EmailNotConfirmed()

        AuthErrorCode.EmailExists,
        AuthErrorCode.UserAlreadyExists,
        -> AuthException.EmailAlreadyRegistered()

        AuthErrorCode.WeakPassword -> AuthException.WeakPassword()

        AuthErrorCode.OverRequestRateLimit,
        AuthErrorCode.OverEmailSendRateLimit,
        AuthErrorCode.OverSmsSendRateLimit,
        -> AuthException.RateLimited()

        AuthErrorCode.ValidationFailed,
        AuthErrorCode.EmailAddressInvalid,
        -> AuthException.InvalidEmail()

        null -> null
        else -> null
    }
    if (classified != null) return classified

    return when (statusCode) {
        400 -> AuthException.InvalidEmail()
        401, 403, 404 -> AuthException.InvalidCredentials()
        429 -> AuthException.RateLimited()
        500, 502, 503, 504 -> AuthException.Server()
        else -> AuthException.Unknown()
    }
}

/**
 * Maps a raw [SessionStatus] into the app's [AuthState].
 *
 * `internal` and pure on purpose so the mapping contract can be unit-tested
 * with synthetic statuses, without any network or Supabase client.
 */
internal fun SessionStatus.toAuthState(): AuthState = when (this) {
    is SessionStatus.Initializing -> AuthState.Loading

    is SessionStatus.Authenticated -> session.user?.toAuthenticatedUserInfo().let { user ->
        if (user != null) {
            AuthState.Authenticated(user)
        } else {
            AuthState.Error("An authenticated session is missing the user identity")
        }
    }

    is SessionStatus.NotAuthenticated -> AuthState.Unauthenticated

    // Session expired and refresh failed. The SDK keeps the stored session and
    // retries; surface a transient error instead of logging anyone out.
    is SessionStatus.RefreshFailure -> AuthState.Error("Your session could not be refreshed")
}

/** Maps the SDK's [UserInfo] into the minimal identity the app exposes. */
internal fun UserInfo.toAuthenticatedUserInfo(): AuthenticatedUserInfo = AuthenticatedUserInfo(
    id = id,
    email = email,
    displayName = userMetadata?.get(DISPLAY_NAME_KEY)?.stringOrNull()
        ?: userMetadata?.get(CAMEL_DISPLAY_NAME_KEY)?.stringOrNull(),
)

/** Reads a [JsonPrimitive] string safely; non-string values yield null. */
internal fun JsonElement?.stringOrNull(): String? {
    val primitive = this as? JsonPrimitive ?: return null
    return if (primitive.isString) primitive.content else null
}

private const val DISPLAY_NAME_KEY = "display_name"
private const val CAMEL_DISPLAY_NAME_KEY = "displayName"
