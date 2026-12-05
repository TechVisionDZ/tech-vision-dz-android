package com.techvisiondz.app.core.update

import java.net.URL

/**
 * Centralized host trust policy for the updater.
 *
 * Only HTTPS URLs on hosts owned by GitHub's release/API infrastructure are
 * trusted:
 *  - `api.github.com` — release discovery (GitHub REST API);
 *  - `github.com` — release asset `browser_download_url`s and the pinned
 *    `releases/latest/download/...` endpoint;
 *  - `objects.githubusercontent.com` / `release-assets.githubusercontent.com`
 *    — the hosts GitHub redirects asset downloads to.
 *
 * URLs are parsed and compared by exact host, never by string prefix, so
 * look-alike hosts (`github.com.evil.example`) are rejected. Userinfo,
 * non-default ports and plain HTTP are rejected as well.
 */
object UpdateHostPolicy {

    val trustedHosts: Set<String> = setOf(
        "api.github.com",
        "github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com",
    )

    /** Only the REST API host; used to keep API and asset traffic separate. */
    const val API_HOST = "api.github.com"

    fun isTrustedUrl(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        val url = runCatching { URL(rawUrl) }.getOrNull() ?: return false
        if (!url.protocol.equals("https", ignoreCase = true)) return false
        if (url.host.lowercase() !in trustedHosts) return false
        if (!url.userInfo.isNullOrEmpty()) return false
        if (url.port != -1 && url.port != 443) return false
        return true
    }

    /** True only for an HTTPS URL on [API_HOST]. */
    fun isTrustedApiUrl(rawUrl: String?): Boolean =
        isTrustedUrl(rawUrl) &&
            runCatching { URL(rawUrl).host.lowercase() }.getOrNull() == API_HOST
}
