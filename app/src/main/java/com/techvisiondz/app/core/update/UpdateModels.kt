package com.techvisiondz.app.core.update

import java.time.Instant

/**
 * Raw `update-manifest.json` contract published as a GitHub Release asset.
 *
 * The manifest is the only place the app learns the APK URL, SHA-256 and the
 * mandatory policy. [schemaVersion] allows the contract to evolve; unknown
 * fields are ignored by the parser so a newer manifest never breaks an older
 * client (it is still validated before use).
 */
@kotlinx.serialization.Serializable
data class UpdateManifest(
    val schemaVersion: Int = 1,
    val versionCode: Int,
    val versionName: String,
    val title: String? = null,
    val releaseDate: String? = null,
    val releaseNotes: String? = null,
    val downloadUrl: String? = null,
    val apkAssetName: String? = null,
    val sha256: String,
    val minimumVersionCode: Int = 0,
    val mandatory: Boolean = false,
)

/**
 * A fully validated release the app may offer.
 *
 * Instances are only produced after the manifest passed URL/hash/version
 * validation and, for API-sourced releases, after the manifest's APK URL was
 * matched to an asset of the same GitHub Release.
 */
data class UpdateRelease(
    val versionCode: Int,
    val versionName: String,
    val title: String,
    val releaseNotes: String?,
    val releaseDate: Instant?,
    val apkUrl: String,
    val apkSha256: String,
    val minimumVersionCode: Int,
    val mandatory: Boolean,
    val releaseId: Long?,
    val releaseTag: String?,
    val source: UpdateSource,
    val fetchedAt: Instant,
)

/** Where the currently displayed metadata came from. */
enum class UpdateSource {
    /** GitHub Releases API + release manifest asset (authoritative). */
    GITHUB_API,

    /** Pinned `releases/latest/download/update-manifest.json` asset. */
    RELEASE_ASSET,

    /** Last validated metadata stored on the device. */
    CACHE,
}

/**
 * Mandatory policy evaluated for the *currently installed* version.
 *
 * Two independent rules can make an update mandatory:
 *  - the release itself is flagged [mandatory] (e.g. a security fix), or
 *  - the installed version is below the release's minimum supported version.
 *
 * Both are explicit release metadata; nothing is inferred from dates.
 */
data class UpdatePolicy(
    val isMandatory: Boolean,
    val mandatoryByRelease: Boolean,
    val mandatoryByMinimum: Boolean,
    val minimumVersionCode: Int,
) {
    companion object {
        fun of(release: UpdateRelease, installedVersionCode: Int): UpdatePolicy {
            val belowMinimum = installedVersionCode < release.minimumVersionCode
            return UpdatePolicy(
                isMandatory = release.mandatory || belowMinimum,
                mandatoryByRelease = release.mandatory,
                mandatoryByMinimum = belowMinimum,
                minimumVersionCode = release.minimumVersionCode,
            )
        }
    }
}

/** Outcome of a version check. */
sealed interface UpdateCheckResult {
    /** The updater is switched off at build time. */
    data object Disabled : UpdateCheckResult

    /** No strictly newer release exists. */
    data class UpToDate(
        val checkedAt: Instant,
        val degraded: Boolean = false,
    ) : UpdateCheckResult

    /**
     * A newer release is available. [degraded] is true when the check could not
     * reach GitHub and the data came from the verified cache instead; the UI
     * must say so, and mandatory enforcement is only allowed for cached data
     * within the documented offline grace window.
     */
    data class Available(
        val release: UpdateRelease,
        val policy: UpdatePolicy,
        val degraded: Boolean = false,
    ) : UpdateCheckResult

    /** The check failed. [cachedRelease] carries a still-valid cached policy. */
    data class Failed(
        val error: UpdateError,
        val cachedRelease: UpdateRelease? = null,
    ) : UpdateCheckResult
}

/**
 * Structured failures surfaced by the updater. The UI maps each case to a
 * precise localized message; raw exceptions never reach the UI.
 */
sealed interface UpdateError {
    data object Disabled : UpdateError
    data object Network : UpdateError
    data object Http : UpdateError
    data class RateLimited(val retryAfterSeconds: Long?) : UpdateError
    data object MalformedMetadata : UpdateError
    data object InvalidHash : UpdateError
    data object UntrustedUrl : UpdateError
    data object NoCompatibleRelease : UpdateError
    data object BelowMinimum : UpdateError

    /** The downloaded APK failed hash/package/version/signature verification. */
    data object VerificationFailed : UpdateError

    /** The staged APK disappeared before installation. */
    data object ApkMissing : UpdateError

    /** Android requires the install-unknown-apps permission. */
    data object PermissionRequired : UpdateError

    /** This binary does not declare REQUEST_INSTALL_PACKAGES. */
    data object PermissionNotDeclared : UpdateError

    /** No activity on the device can open the APK installer. */
    data object InstallerUnavailable : UpdateError

    /** The installer activity failed to start. */
    data object InstallFailed : UpdateError

    data object Unknown : UpdateError
}

/** The updater is currently incapable of self-installing (installed < floor). */
fun UpdateRelease.requiresManualInstall(installedVersionCode: Int): Boolean =
    installedVersionCode < minimumVersionCode
