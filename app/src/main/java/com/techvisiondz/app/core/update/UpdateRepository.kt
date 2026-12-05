package com.techvisiondz.app.core.update

import com.techvisiondz.app.BuildConfig
import com.techvisiondz.app.core.config.AppConfig
import java.time.Instant
import kotlinx.coroutines.CancellationException

/** Internal failure used to stop scanning when no usable release exists. */
internal class NoCompatibleReleaseException : Exception("No release with a valid update manifest")

/** Internal failure carrying an already classified metadata error. */
internal class MetadataException(val error: UpdateError) : Exception("Invalid update metadata")

/**
 * Fetches release metadata from GitHub Releases and decides whether an update
 * is available.
 *
 * Rules enforced here (all pure and unit-tested separately where possible):
 *  - GitHub Releases are authoritative; APK URL/SHA-256/policy come from the
 *    release's `update-manifest.json` asset, never from the app binary;
 *  - only a strictly newer versionCode is offered (no downgrades);
 *  - a network failure is never treated as "mandatory" — only a validated
 *    remote manifest or the cached verified policy (within the offline grace
 *    window) can do that;
 *  - GitHub API rate limits are respected and persisted so the app backs off;
 *  - automatic checks are throttled; manual checks can force a refresh.
 */
class UpdateRepository(
    private val repository: String = BuildConfig.GITHUB_REPOSITORY,
    private val apiBaseUrl: String = BuildConfig.GITHUB_API_BASE_URL,
    private val manifestFallbackUrl: String = AppConfig.UPDATE_MANIFEST_URL,
    private val currentVersionCode: Int = BuildConfig.VERSION_CODE,
    private val enabled: Boolean = AppConfig.UPDATER_ENABLED,
    private val preferences: UpdatePreferences,
    private val api: UpdateReleaseSource = GitHubReleasesApi(
        apiBaseUrl = apiBaseUrl,
        repository = repository,
        userAgent = "TechVisionDZ-Android/${BuildConfig.VERSION_NAME}",
    ),
    private val now: () -> Instant = Instant::now,
) {

    suspend fun checkForUpdate(force: Boolean = false): UpdateCheckResult {
        if (!enabled) return UpdateCheckResult.Disabled

        val current = now()
        preferences.syncInstalledVersion(currentVersionCode)

        val cached = cachedRelease()
        val lastCheck = preferences.lastCheckAtMillis()
        if (!force && cached != null && lastCheck != null &&
            current.toEpochMilli() - lastCheck < MIN_AUTOMATIC_CHECK_INTERVAL_MILLIS
        ) {
            return resultFor(cached, current, degraded = false)
        }

        val rateLimitReset = preferences.rateLimitResetAtMillis()
        if (!force && cached != null && rateLimitReset != null &&
            current.toEpochMilli() < rateLimitReset
        ) {
            return cachedOrFailure(UpdateError.RateLimited(retrySeconds(rateLimitReset, current)))
        }

        return try {
            val remote = fetchFromGitHubApi()
            preferences.markChecked(current.toEpochMilli())
            preferences.clearRateLimit()
            preferences.saveCachedUpdate(
                CachedUpdate(
                    rawManifest = remote.rawManifest,
                    releaseId = remote.release.releaseId,
                    releaseTag = remote.release.releaseTag,
                    fetchedAtMillis = current.toEpochMilli(),
                ),
            )
            resultFor(remote.release, current, degraded = false)
        } catch (e: CancellationException) {
            throw e
        } catch (e: RateLimitUpdateException) {
            val resetAt = current.plusSeconds(e.retryAfterSeconds ?: DEFAULT_RATE_LIMIT_BACKOFF_SECONDS)
            preferences.markRateLimited(resetAt.toEpochMilli())
            // The pinned latest-manifest asset is served by github.com, not the
            // rate-limited API, so it remains a safe fallback.
            try {
                val fallback = fetchPinnedManifest()
                preferences.saveCachedUpdate(
                    CachedUpdate(
                        rawManifest = fallback.rawManifest,
                        fetchedAtMillis = current.toEpochMilli(),
                    ),
                )
                resultFor(fallback.release, current, degraded = false)
            } catch (fallbackError: Exception) {
                cachedOrFailure(UpdateError.RateLimited(e.retryAfterSeconds))
            }
        } catch (e: UntrustedUpdateUrlException) {
            cachedOrFailure(UpdateError.UntrustedUrl)
        } catch (e: UnsuccessfulUpdateResponse) {
            cachedOrFailure(UpdateError.Http)
        } catch (e: UpdateTransportException) {
            cachedOrFailure(UpdateError.Network)
        } catch (e: NoCompatibleReleaseException) {
            cachedOrFailure(UpdateError.NoCompatibleRelease)
        } catch (e: MetadataException) {
            cachedOrFailure(e.error)
        } catch (e: Exception) {
            cachedOrFailure(UpdateError.Unknown)
        }
    }

    /** True when [release] is a strictly newer version than the installed app. */
    fun isNewer(release: UpdateRelease): Boolean = release.versionCode > currentVersionCode

    private fun resultFor(
        release: UpdateRelease,
        current: Instant,
        degraded: Boolean,
    ): UpdateCheckResult {
        if (!isNewer(release)) return UpdateCheckResult.UpToDate(current, degraded)
        return UpdateCheckResult.Available(
            release = release,
            policy = UpdatePolicy.of(release, currentVersionCode),
            degraded = degraded,
        )
    }

    private fun cachedRelease(): UpdateRelease? {
        val cached = preferences.cachedUpdate() ?: return null
        val validation = UpdateManifestValidator.parse(cached.rawManifest)
        val manifest = (validation as? UpdateManifestValidator.Validation.Valid)?.manifest
            ?: return null
        val built = UpdateManifestValidator.buildRelease(
            manifest = manifest,
            githubRelease = null,
            source = UpdateSource.CACHE,
            fetchedAt = Instant.ofEpochMilli(cached.fetchedAtMillis),
        )
        return (built as? UpdateManifestValidator.ReleaseBuild.Built)?.release
    }

    /**
     * Returns a cached result only while it is inside the offline grace window;
     * outside it, mandatory status can no longer be trusted and the failure is
     * surfaced instead.
     */
    private fun cachedOrFailure(error: UpdateError): UpdateCheckResult {
        val cached = cachedRelease()
        if (cached != null) {
            val age = now().toEpochMilli() - cached.fetchedAt.toEpochMilli()
            if (age in 0..OFFLINE_GRACE_MILLIS) {
                return resultFor(cached, now(), degraded = true)
            }
        }
        return UpdateCheckResult.Failed(error, cachedRelease = cached)
    }

    private data class RemoteRelease(
        val release: UpdateRelease,
        val rawManifest: String,
    )

    private suspend fun fetchFromGitHubApi(): RemoteRelease {
        val releases = api.listReleases()
            .filter { !it.draft && !it.prerelease }

        // The newest release that actually publishes an update manifest is the
        // authoritative one. If that manifest is present but invalid we stop
        // with a precise error instead of silently falling back to an older
        // (potentially less safe) release.
        for (release in releases.take(MAX_RELEASES_TO_SCAN)) {
            val manifestAsset = GitHubReleasesApi.manifestAsset(release) ?: continue
            val raw = api.fetchText(manifestAsset.browserDownloadUrl).body
            return validateAndBuild(raw, release)
        }
        throw NoCompatibleReleaseException()
    }

    private suspend fun fetchPinnedManifest(): RemoteRelease {
        val raw = api.fetchText(manifestFallbackUrl).body
        return validateAndBuild(raw, githubRelease = null)
    }

    private fun validateAndBuild(
        rawManifest: String,
        githubRelease: GitHubRelease?,
    ): RemoteRelease {
        val manifest = when (val validation = UpdateManifestValidator.parse(rawManifest)) {
            UpdateManifestValidator.Validation.Malformed ->
                throw MetadataException(UpdateError.MalformedMetadata)
            UpdateManifestValidator.Validation.InvalidHash ->
                throw MetadataException(UpdateError.InvalidHash)
            UpdateManifestValidator.Validation.UntrustedUrl ->
                throw MetadataException(UpdateError.UntrustedUrl)
            is UpdateManifestValidator.Validation.Valid -> validation.manifest
        }

        return when (
            val built = UpdateManifestValidator.buildRelease(
                manifest = manifest,
                githubRelease = githubRelease,
                source = if (githubRelease == null) {
                    UpdateSource.RELEASE_ASSET
                } else {
                    UpdateSource.GITHUB_API
                },
                fetchedAt = now(),
            )
        ) {
            UpdateManifestValidator.ReleaseBuild.Malformed ->
                throw MetadataException(UpdateError.MalformedMetadata)
            UpdateManifestValidator.ReleaseBuild.UntrustedUrl ->
                throw MetadataException(UpdateError.UntrustedUrl)
            is UpdateManifestValidator.ReleaseBuild.VersionMismatch ->
                throw MetadataException(UpdateError.MalformedMetadata)
            is UpdateManifestValidator.ReleaseBuild.Built ->
                RemoteRelease(built.release, rawManifest)
        }
    }

    companion object {
        /** Automatic checks are throttled to six hours; manual checks bypass it. */
        const val MIN_AUTOMATIC_CHECK_INTERVAL_MILLIS = 6L * 60L * 60L * 1000L

        /** Cached verified metadata remains actionable for 30 days offline. */
        const val OFFLINE_GRACE_MILLIS = 30L * 24L * 60L * 60L * 1000L

        private const val MAX_RELEASES_TO_SCAN = 8
        private const val DEFAULT_RATE_LIMIT_BACKOFF_SECONDS = 15L * 60L

        fun retrySeconds(resetAtMillis: Long, now: Instant): Long =
            ((resetAtMillis - now.toEpochMilli()) / 1000L).coerceAtLeast(0L)
    }
}
