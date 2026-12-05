package com.techvisiondz.app.core.update

import java.io.IOException
import java.time.Instant
import java.util.concurrent.TimeUnit
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response

/** Transport-level update failure (DNS, connect, read, timeout). */
internal open class UpdateTransportException(
    message: String,
    cause: Throwable? = null,
) : IOException(message, cause)

/** A URL — original request or redirect hop — failed [UpdateHostPolicy]. */
internal class UntrustedUpdateUrlException(message: String) : UpdateTransportException(message)

/** The server answered with a non-success HTTP status code. */
internal class UnsuccessfulUpdateResponse(
    val statusCode: Int,
    message: String,
) : UpdateTransportException(message)

/**
 * GitHub's REST API rate limit was exhausted. [retryAfterSeconds] is derived
 * from the `X-RateLimit-Reset` header when present, so the app can back off
 * instead of hammering the API.
 */
internal class RateLimitUpdateException(
    val retryAfterSeconds: Long?,
) : UpdateTransportException("GitHub API rate limit exhausted")

/**
 * Shared HTTP plumbing for the updater.
 *
 * All updater traffic is HTTPS-only. Redirects (GitHub's release asset redirect
 * to `release-assets.githubusercontent.com`) are allowed only because a network
 * interceptor validates the scheme and host of every request OkHttp performs —
 * including each redirect target — against [UpdateHostPolicy].
 */
internal object UpdateHttpClient {

    private const val CONNECT_TIMEOUT_SECONDS = 20L
    private const val READ_TIMEOUT_SECONDS = 60L
    private const val CALL_TIMEOUT_SECONDS = 300L

    fun newClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .callTimeout(CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(false)
        .addNetworkInterceptor(TrustedHostEnforcement)
        .build()

    /**
     * Maps an unsuccessful GitHub response to the most precise typed failure.
     * Reads rate-limit headers before the body is consumed.
     */
    fun throwForResponse(response: Response, context: String): Nothing {
        val remaining = response.header("X-RateLimit-Remaining")?.toIntOrNull()
        val resetEpochSeconds = response.header("X-RateLimit-Reset")?.toLongOrNull()
        if (response.code == 429 || (response.code == 403 && remaining == 0)) {
            val retryAfter = resetEpochSeconds?.let {
                (it - Instant.now().epochSecond).coerceAtLeast(0L)
            }
            throw RateLimitUpdateException(retryAfter)
        }
        throw UnsuccessfulUpdateResponse(response.code, "$context HTTP ${response.code}")
    }

    private object TrustedHostEnforcement : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val url = chain.request().url.toString()
            if (!UpdateHostPolicy.isTrustedUrl(url)) {
                throw UntrustedUpdateUrlException("Updater refused untrusted URL: $url")
            }
            return chain.proceed(chain.request())
        }
    }
}
