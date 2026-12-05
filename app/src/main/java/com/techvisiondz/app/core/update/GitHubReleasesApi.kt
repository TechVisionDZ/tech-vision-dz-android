package com.techvisiondz.app.core.update

import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

/** Minimal GitHub Release JSON surface used by the updater. */
@Serializable
data class GitHubRelease(
    val id: Long = 0,
    @SerialName("tag_name") val tagName: String = "",
    val name: String? = null,
    val body: String? = null,
    val draft: Boolean = false,
    val prerelease: Boolean = false,
    @SerialName("published_at") val publishedAt: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    val assets: List<GitHubAsset> = emptyList(),
    @SerialName("html_url") val htmlUrl: String? = null,
)

@Serializable
data class GitHubAsset(
    val name: String = "",
    @SerialName("browser_download_url") val browserDownloadUrl: String = "",
    val size: Long = 0,
    @SerialName("content_type") val contentType: String? = null,
)

/** Text payload plus the ETag GitHub returns for conditional requests. */
data class HttpText(
    val body: String,
    val etag: String?,
)

/** Test seam for the two GitHub reads the updater performs. */
interface UpdateReleaseSource {
    suspend fun listReleases(): List<GitHubRelease>
    suspend fun fetchText(url: String): HttpText
}

/**
 * GitHub Releases API client.
 *
 * This is the authoritative source for release metadata. It reads the public
 * repository's releases list (no credential is embedded in the app), picks the
 * newest stable release, then downloads that release's `update-manifest.json`
 * asset. The pinned `releases/latest/download/update-manifest.json` endpoint is
 * kept as a rate-limit fallback; both are GitHub Release assets.
 */
class GitHubReleasesApi(
    private val apiBaseUrl: String,
    private val repository: String,
    private val userAgent: String,
    private val client: OkHttpClient = UpdateHttpClient.newClient(),
    private val json: Json = Json { ignoreUnknownKeys = true },
) : UpdateReleaseSource {

    private val releasesUrl = "$apiBaseUrl/repos/$repository/releases?per_page=20"

    override suspend fun listReleases(): List<GitHubRelease> = withContext(Dispatchers.IO) {
        if (!UpdateHostPolicy.isTrustedApiUrl(releasesUrl)) {
            throw UntrustedUpdateUrlException("Releases API URL rejected: $releasesUrl")
        }
        val request = Request.Builder()
            .url(releasesUrl)
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", GITHUB_API_VERSION)
            .header("User-Agent", userAgent)
            .build()
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    UpdateHttpClient.throwForResponse(response, "Releases API")
                }
                val body = response.body?.string()
                    ?: throw UpdateTransportException("Releases API returned no body")
                json.decodeFromString<List<GitHubRelease>>(body)
            }
        } catch (e: UpdateTransportException) {
            throw e
        } catch (e: IOException) {
            throw UpdateTransportException("Releases API request failed", e)
        } catch (e: IllegalArgumentException) {
            throw UpdateTransportException("Releases API returned malformed JSON", e)
        }
    }

    override suspend fun fetchText(url: String): HttpText = withContext(Dispatchers.IO) {
        if (!UpdateHostPolicy.isTrustedUrl(url)) {
            throw UntrustedUpdateUrlException("Asset URL rejected: $url")
        }
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json, application/octet-stream")
            .header("User-Agent", userAgent)
            .build()
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    UpdateHttpClient.throwForResponse(response, "Release asset")
                }
                val body = response.body?.string()
                    ?: throw UpdateTransportException("Release asset returned no body")
                HttpText(body = body, etag = response.header("ETag"))
            }
        } catch (e: UpdateTransportException) {
            throw e
        } catch (e: IOException) {
            throw UpdateTransportException("Release asset request failed", e)
        }
    }

    companion object {
        const val GITHUB_API_VERSION = "2022-11-28"
        const val MANIFEST_ASSET_NAME = "update-manifest.json"

        /** Release assets that can carry the installable APK. */
        fun apkAsset(release: GitHubRelease): GitHubAsset? =
            release.assets.firstOrNull { asset ->
                asset.name.endsWith(".apk", ignoreCase = true) ||
                    asset.contentType == "application/vnd.android.package-archive"
            }

        fun manifestAsset(release: GitHubRelease): GitHubAsset? =
            release.assets.firstOrNull { it.name == MANIFEST_ASSET_NAME }
    }
}
