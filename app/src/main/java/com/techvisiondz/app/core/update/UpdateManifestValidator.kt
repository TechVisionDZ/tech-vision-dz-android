package com.techvisiondz.app.core.update

import java.time.Instant
import java.time.format.DateTimeParseException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * Parses and validates `update-manifest.json`.
 *
 * A manifest only becomes an [UpdateRelease] after every security-relevant
 * field is verified: well-formed schema, positive versionCode, valid 64-hex
 * SHA-256, trusted HTTPS APK URL, sane minimumVersionCode, and — when the
 * release came from the GitHub API — an APK URL that exactly matches an asset
 * of that same release and a tag/versionName match. Nothing is trusted merely
 * because it appears inside valid JSON.
 */
internal object UpdateManifestValidator {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = false
    }

    sealed interface Validation {
        data object Malformed : Validation
        data object InvalidHash : Validation
        data object UntrustedUrl : Validation
        data class Valid(val manifest: UpdateManifest) : Validation
    }

    sealed interface ReleaseBuild {
        data object Malformed : ReleaseBuild
        data object UntrustedUrl : ReleaseBuild
        data class VersionMismatch(val reason: String) : ReleaseBuild
        data class Built(val release: UpdateRelease) : ReleaseBuild
    }

    fun parse(rawJson: String): Validation {
        val manifest = try {
            json.decodeFromString<UpdateManifest>(rawJson)
        } catch (e: SerializationException) {
            return Validation.Malformed
        } catch (e: IllegalArgumentException) {
            return Validation.Malformed
        }

        if (manifest.schemaVersion < 1) return Validation.Malformed
        if (manifest.versionCode <= 0) return Validation.Malformed
        if (manifest.versionName.isBlank()) return Validation.Malformed
        if (!UpdateSha256.isValidHex(manifest.sha256)) return Validation.InvalidHash
        if (manifest.minimumVersionCode < 0 || manifest.minimumVersionCode > manifest.versionCode) {
            return Validation.Malformed
        }
        if (!UpdateHostPolicy.isTrustedUrl(manifest.downloadUrl)) return Validation.UntrustedUrl
        return Validation.Valid(manifest)
    }

    /**
     * Builds an [UpdateRelease] from a validated manifest.
     *
     * @param githubRelease the release the manifest asset came from, or null
     *   for cached/fallback data where the manifest is self-contained.
     */
    fun buildRelease(
        manifest: UpdateManifest,
        githubRelease: GitHubRelease?,
        source: UpdateSource,
        fetchedAt: Instant,
    ): ReleaseBuild {
        val downloadUrl = manifest.downloadUrl ?: return ReleaseBuild.Malformed

        if (githubRelease != null) {
            val apkAsset = GitHubReleasesApi.apkAsset(githubRelease)
                ?: return ReleaseBuild.Malformed
            // The manifest must describe an asset of the release it was found
            // in — otherwise a compromised manifest asset could point at a
            // different (older/downgrade) APK.
            if (apkAsset.browserDownloadUrl != downloadUrl) {
                return ReleaseBuild.UntrustedUrl
            }
            if (!manifest.apkAssetName.isNullOrBlank() &&
                manifest.apkAssetName != apkAsset.name
            ) {
                return ReleaseBuild.VersionMismatch("apkAssetName does not match release asset")
            }
            val tagVersion = githubRelease.tagName.removePrefix("v")
            if (tagVersion != manifest.versionName && githubRelease.tagName != manifest.versionName) {
                return ReleaseBuild.VersionMismatch("tag ${githubRelease.tagName} != versionName ${manifest.versionName}")
            }
        }

        val releaseDate = manifest.releaseDate?.let { raw ->
            try {
                Instant.parse(raw)
            } catch (e: DateTimeParseException) {
                null
            }
        }

        return ReleaseBuild.Built(
            UpdateRelease(
                versionCode = manifest.versionCode,
                versionName = manifest.versionName,
                title = manifest.title?.takeIf { it.isNotBlank() }
                    ?: githubRelease?.name?.takeIf { it.isNotBlank() }
                    ?: "TECH VISION DZ ${manifest.versionName}",
                releaseNotes = manifest.releaseNotes?.takeIf { it.isNotBlank() }
                    ?: githubRelease?.body?.takeIf { it.isNotBlank() },
                releaseDate = releaseDate ?: githubRelease?.publishedAtOrCreatedAt(),
                apkUrl = downloadUrl,
                apkSha256 = manifest.sha256.lowercase(),
                minimumVersionCode = manifest.minimumVersionCode,
                mandatory = manifest.mandatory,
                releaseId = githubRelease?.id,
                releaseTag = githubRelease?.tagName,
                source = source,
                fetchedAt = fetchedAt,
            ),
        )
    }

    private fun GitHubRelease.publishedAtOrCreatedAt(): Instant? =
        (publishedAt ?: createdAt)?.let { raw ->
            try {
                Instant.parse(raw)
            } catch (e: DateTimeParseException) {
                null
            }
        }
}
