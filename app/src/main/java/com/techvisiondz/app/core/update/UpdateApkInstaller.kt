package com.techvisiondz.app.core.update

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import java.io.File

/**
 * Result of asking the OS to install the verified APK.
 *
 * The updater never attempts a silent/root install. Launching the system
 * package installer is the only supported path: on Android 8.0+ that requires
 * the "Install unknown apps" permission, surfaced via
 * [UpdateApkInstaller.unknownAppSourcesSettingsIntent].
 */
sealed interface InstallLaunchResult {
    data object Launched : InstallLaunchResult
    data object PermissionRequired : InstallLaunchResult
    data object PermissionNotDeclared : InstallLaunchResult
    data object InstallerUnavailable : InstallLaunchResult
    data object LaunchFailed : InstallLaunchResult
}

/** Typed outcome of the install-unknown-apps permission probe. */
sealed interface InstallPermissionState {
    data object Allowed : InstallPermissionState
    data object Denied : InstallPermissionState
    data object NotDeclared : InstallPermissionState
}

/**
 * Fully-decided outcome of preparing the install flow for a verified APK.
 * Callers can re-resolve without starting the installer — e.g. after returning
 * from the settings detour.
 */
sealed interface InstallerResolution {
    data class Ready(val launchIntent: Intent) : InstallerResolution
    data object PermissionRequired : InstallerResolution
    data object PermissionNotDeclared : InstallerResolution
    data object InstallerUnavailable : InstallerResolution
}

interface UpdateApkInstaller {
    fun installPermissionState(): InstallPermissionState
    fun resolveInstaller(apk: File): InstallerResolution
    fun launchInstaller(apk: File): InstallLaunchResult
    fun unknownAppSourcesSettingsIntent(): Intent
}

/** FileProvider authority suffix shared with the manifest's android:authorities. */
const val FILE_PROVIDER_AUTHORITY_SUFFIX = ".fileprovider"

fun updateFileProviderAuthority(packageName: String): String =
    "$packageName$FILE_PROVIDER_AUTHORITY_SUFFIX"

/**
 * System-installer-backed implementation. The APK is exposed through the
 * FileProvider configured in the manifest (authority from
 * [updateFileProviderAuthority], narrowed to `<cache-path>/updater`), and the
 * grant is read-only and scoped to the single launch.
 */
class AndroidUpdateApkInstaller(context: Context) : UpdateApkInstaller {

    private val appContext: Context = context.applicationContext

    override fun installPermissionState(): InstallPermissionState =
        permissionOutcome { canRequestPackageInstalls() }

    override fun resolveInstaller(apk: File): InstallerResolution {
        val permission = installPermissionState()
        if (permission != InstallPermissionState.Allowed) {
            return installerResolutionFor(
                permission = permission,
                activityResolvable = false,
                launchIntent = null,
            )
        }
        // FileProvider throws when the authority/path configuration is wrong;
        // classify that as "installer unavailable" instead of letting it crash
        // the Update Center.
        val intent = runCatching { installIntent(packageUriFor(apk)) }.getOrNull()
        val activityResolvable = intent != null &&
            runCatching {
                appContext.packageManager.resolveActivity(intent, 0) != null
            }.getOrDefault(false)
        return installerResolutionFor(
            permission = permission,
            activityResolvable = activityResolvable,
            launchIntent = intent,
        )
    }

    override fun launchInstaller(apk: File): InstallLaunchResult =
        when (val resolution = resolveInstaller(apk)) {
            is InstallerResolution.Ready ->
                installLaunchOutcome { appContext.startActivity(resolution.launchIntent) }
            InstallerResolution.PermissionRequired -> InstallLaunchResult.PermissionRequired
            InstallerResolution.PermissionNotDeclared -> InstallLaunchResult.PermissionNotDeclared
            InstallerResolution.InstallerUnavailable -> InstallLaunchResult.InstallerUnavailable
        }

    override fun unknownAppSourcesSettingsIntent(): Intent =
        Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            "package:${appContext.packageName}".toUri(),
        )

    private fun packageUriFor(apk: File): android.net.Uri = FileProvider.getUriForFile(
        appContext,
        updateFileProviderAuthority(appContext.packageName),
        apk,
    )

    private fun installIntent(packageUri: android.net.Uri): Intent =
        Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(packageUri, ANDROID_PACKAGE_MIME)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    private fun canRequestPackageInstalls(): Boolean =
        appContext.packageManager.canRequestPackageInstalls()

    private companion object {
        const val ANDROID_PACKAGE_MIME = "application/vnd.android.package-archive"
    }
}

internal fun permissionOutcome(canRequest: () -> Boolean): InstallPermissionState = try {
    if (canRequest()) {
        InstallPermissionState.Allowed
    } else {
        InstallPermissionState.Denied
    }
} catch (e: SecurityException) {
    InstallPermissionState.NotDeclared
}

internal fun installerResolutionFor(
    permission: InstallPermissionState,
    activityResolvable: Boolean,
    launchIntent: Intent?,
): InstallerResolution = when (permission) {
    InstallPermissionState.Denied -> InstallerResolution.PermissionRequired
    InstallPermissionState.NotDeclared -> InstallerResolution.PermissionNotDeclared
    InstallPermissionState.Allowed ->
        if (activityResolvable && launchIntent != null) {
            InstallerResolution.Ready(launchIntent)
        } else {
            InstallerResolution.InstallerUnavailable
        }
}

internal fun installLaunchOutcome(startActivity: () -> Unit): InstallLaunchResult = try {
    startActivity()
    InstallLaunchResult.Launched
} catch (e: ActivityNotFoundException) {
    InstallLaunchResult.LaunchFailed
} catch (e: RuntimeException) {
    InstallLaunchResult.LaunchFailed
}
