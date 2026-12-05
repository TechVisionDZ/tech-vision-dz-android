package com.techvisiondz.app.feature.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.techvisiondz.app.BuildConfig
import com.techvisiondz.app.core.update.ApkVerificationResult
import com.techvisiondz.app.core.update.AndroidUpdateApkInstaller
import com.techvisiondz.app.core.update.AndroidUpdateApkVerifier
import com.techvisiondz.app.core.update.InstallLaunchResult
import com.techvisiondz.app.core.update.InstallPermissionState
import com.techvisiondz.app.core.update.OkHttpUpdateApkDownloader
import com.techvisiondz.app.core.update.SharedPrefsUpdatePreferences
import com.techvisiondz.app.core.update.UntrustedUpdateUrlException
import com.techvisiondz.app.core.update.UnsuccessfulUpdateResponse
import com.techvisiondz.app.core.update.UpdateApkDownloader
import com.techvisiondz.app.core.update.UpdateApkInstaller
import com.techvisiondz.app.core.update.UpdateApkVerifier
import com.techvisiondz.app.core.update.UpdateCheckResult
import com.techvisiondz.app.core.update.UpdateError
import com.techvisiondz.app.core.update.UpdatePolicy
import com.techvisiondz.app.core.update.UpdatePreferences
import com.techvisiondz.app.core.update.UpdateRelease
import com.techvisiondz.app.core.update.UpdateRepository
import com.techvisiondz.app.core.update.UpdateStash
import com.techvisiondz.app.core.update.UpdateTransportException
import com.techvisiondz.app.core.update.updateRepository
import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Drives the Update Center and the mandatory-update gate.
 *
 * One instance is shared at the app root so the startup check, the Update
 * Center screen and the mandatory screen always agree. All heavy work (network,
 * hashing, signature verification) runs off the main thread.
 */
class UpdateViewModel(
    appContext: Context,
    private val repository: UpdateRepository = updateRepository(appContext),
    private val preferences: UpdatePreferences = SharedPrefsUpdatePreferences(appContext),
    private val downloader: UpdateApkDownloader = OkHttpUpdateApkDownloader(),
    private val verifier: UpdateApkVerifier = AndroidUpdateApkVerifier(appContext),
    private val installer: UpdateApkInstaller = AndroidUpdateApkInstaller(appContext),
) : ViewModel() {

    private val appContext: Context = appContext.applicationContext

    private val initialPermission: InstallPermissionState = installer.installPermissionState()

    private val _uiState = kotlinx.coroutines.flow.MutableStateFlow(
        UpdateUiState(
            permission = initialPermission,
            // Populated up front so the permission card works even before the
            // first check/download (e.g. the user opens Settings → App updates
            // while "Install unknown apps" is already denied).
            permissionSettingsIntent = if (initialPermission == InstallPermissionState.Allowed) {
                null
            } else {
                installer.unknownAppSourcesSettingsIntent()
            },
        ),
    )
    val uiState: kotlinx.coroutines.flow.StateFlow<UpdateUiState> =
        _uiState.asStateFlowCompat()

    private var checkJob: Job? = null
    private var downloadJob: Job? = null

    init {
        // A verified APK for a *newer* version is kept across restarts so the
        // user can still install it. Anything else — a partial download, a
        // stale staged version at or below the running build — is transient and
        // must not accumulate in the cache directory.
        val staged = preferences.stagedVersionCode()
        if (staged == null || staged <= BuildConfig.VERSION_CODE) {
            preferences.clearStaged()
            UpdateStash.cleanup(appContext)
        }
    }

    /** Checks GitHub Releases. Manual checks pass `force = true`. */
    fun checkForUpdates(force: Boolean = true) {
        if (_uiState.value.isBusy) return
        checkJob?.cancel()
        checkJob = viewModelScope.launch {
            _uiState.updateState {
                it.copy(stage = UpdateStage.CHECKING, error = null, progress = null, startupGateResolved = false)
            }
            when (val result = repository.checkForUpdate(force = force)) {
                UpdateCheckResult.Disabled -> _uiState.updateState {
                    it.copy(stage = UpdateStage.FAILED, error = UpdateError.Disabled, startupGateResolved = true)
                }

                is UpdateCheckResult.UpToDate -> _uiState.updateState {
                    it.copy(
                        stage = UpdateStage.UP_TO_DATE,
                        release = null,
                        policy = null,
                        degraded = result.degraded,
                        progress = null,
                        verification = VerificationStatus.NOT_STARTED,
                        error = null,
                        lastCheckedAt = result.checkedAt,
                        mandatoryConfirmed = false,
                        startupGateResolved = true,
                    )
                }

                is UpdateCheckResult.Available -> {
                    val release = result.release
                    _uiState.updateState {
                        it.copy(
                            stage = UpdateStage.AVAILABLE,
                            release = release,
                            policy = result.policy,
                            degraded = result.degraded,
                            progress = null,
                            verification = VerificationStatus.NOT_STARTED,
                            error = null,
                            lastCheckedAt = Instant.now(),
                            permission = installer.installPermissionState(),
                            permissionSettingsIntent = permissionIntentIfNeeded(),
                            mandatoryConfirmed = result.policy.isMandatory,
                            startupGateResolved = true,
                        )
                    }
                    verifyStagedIfPresent(release)
                }

                is UpdateCheckResult.Failed -> {
                    val cached = result.cachedRelease
                    _uiState.updateState { state ->
                        // A failed refresh never *creates* a mandatory state.
                        // If a mandatory policy was already confirmed from
                        // validated metadata, keep that same release and gate
                        // instead of letting a network/parse failure (or a
                        // background cache write) silently revoke it.
                        val keepConfirmed = state.mandatoryConfirmed && state.release != null
                        val resolvedCached = if (keepConfirmed) state.release else cached ?: state.release
                        val resolvedPolicy = if (keepConfirmed) {
                            state.policy
                        } else {
                            resolvedCached?.let { r ->
                                UpdatePolicy.of(r, state.installedVersionCode)
                            }
                        }
                        val resolvedMandatory = keepConfirmed ||
                            (resolvedPolicy?.isMandatory == true && resolvedCached != null)
                        state.copy(
                            stage = UpdateStage.FAILED,
                            release = resolvedCached,
                            policy = resolvedPolicy,
                            degraded = if (keepConfirmed) state.degraded else cached != null,
                            progress = null,
                            error = result.error,
                            lastCheckedAt = Instant.now(),
                            permission = installer.installPermissionState(),
                            mandatoryConfirmed = resolvedMandatory,
                            startupGateResolved = true,
                        )
                    }
                }
            }
        }
    }

    /** Downloads and verifies the available release, then marks it installable. */
    fun downloadAndVerify() {
        val release = _uiState.value.release ?: return
        if (_uiState.value.stage == UpdateStage.DOWNLOADING ||
            _uiState.value.stage == UpdateStage.VERIFYING
        ) {
            return
        }
        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            _uiState.updateState {
                it.copy(
                    stage = UpdateStage.DOWNLOADING,
                    progress = 0f,
                    verification = VerificationStatus.NOT_STARTED,
                    error = null,
                )
            }
            try {
                withContext(Dispatchers.IO) {
                    // A previously *verified* APK for a different release must
                    // go, but an unverified partial download is kept so the
                    // downloader can resume it with an HTTP Range request.
                    val staged = preferences.stagedVersionCode()
                    if (staged != null && staged != release.versionCode) {
                        UpdateStash.deleteApk(appContext)
                        preferences.clearStaged()
                    }
                    UpdateStash.cleanup(appContext, keep = UpdateStash.apk(appContext))
                    downloader.download(
                        url = release.apkUrl,
                        dest = UpdateStash.apk(appContext),
                        onProgress = { progress ->
                            _uiState.updateState { it.copy(progress = progress) }
                        },
                    )
                }

                _uiState.updateState {
                    it.copy(stage = UpdateStage.VERIFYING, verification = VerificationStatus.VERIFYING)
                }
                val result = verifier.verify(UpdateStash.apk(appContext), release)
                if (result == ApkVerificationResult.Success) {
                    preferences.markStaged(release.versionCode)
                    _uiState.updateState {
                        it.copy(
                            stage = UpdateStage.READY,
                            progress = 1f,
                            verification = VerificationStatus.VERIFIED,
                            permission = installer.installPermissionState(),
                            permissionSettingsIntent = permissionIntentIfNeeded(),
                        )
                    }
                } else {
                    UpdateStash.deleteApk(appContext)
                    preferences.clearStaged()
                    _uiState.updateState {
                        it.copy(
                            stage = UpdateStage.AVAILABLE,
                            progress = null,
                            verification = VerificationStatus.FAILED,
                            error = UpdateError.VerificationFailed,
                        )
                    }
                }
            } catch (e: CancellationException) {
                _uiState.updateState {
                    it.copy(
                        stage = if (it.release != null) UpdateStage.AVAILABLE else UpdateStage.IDLE,
                        progress = null,
                        verification = VerificationStatus.NOT_STARTED,
                    )
                }
                throw e
            } catch (e: UntrustedUpdateUrlException) {
                failDownload(UpdateError.UntrustedUrl)
            } catch (e: UnsuccessfulUpdateResponse) {
                failDownload(UpdateError.Http)
            } catch (e: UpdateTransportException) {
                failDownload(UpdateError.Network)
            } catch (e: Exception) {
                failDownload(UpdateError.Unknown)
            }
        }
    }

    /** Cancels an in-flight download; the partial file is kept for resume. */
    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
        _uiState.updateState {
            it.copy(
                stage = if (it.release != null) UpdateStage.AVAILABLE else UpdateStage.IDLE,
                progress = null,
                verification = VerificationStatus.NOT_STARTED,
            )
        }
    }

    /**
     * Launches the official Android installer for the verified APK. Never
     * claims success: the state becomes [UpdateStage.INSTALLING] only after the
     * installer activity actually started.
     */
    fun install() {
        val state = _uiState.value
        if (state.release == null) return
        if (state.verification != VerificationStatus.VERIFIED) {
            _uiState.updateState { it.copy(error = UpdateError.VerificationFailed) }
            return
        }
        val apk = UpdateStash.apk(appContext)
        if (!apk.isFile) {
            preferences.clearStaged()
            _uiState.updateState {
                it.copy(stage = UpdateStage.FAILED, error = UpdateError.ApkMissing)
            }
            return
        }

        val permission = installer.installPermissionState()
        if (permission != InstallPermissionState.Allowed) {
            _uiState.updateState {
                it.copy(
                    stage = UpdateStage.PERMISSION_REQUIRED,
                    permission = permission,
                    permissionSettingsIntent = installer.unknownAppSourcesSettingsIntent(),
                    error = when (permission) {
                        InstallPermissionState.Denied -> UpdateError.PermissionRequired
                        InstallPermissionState.NotDeclared -> UpdateError.PermissionNotDeclared
                        InstallPermissionState.Allowed -> null
                    },
                )
            }
            return
        }

        when (installer.launchInstaller(apk)) {
            InstallLaunchResult.Launched -> _uiState.updateState {
                it.copy(stage = UpdateStage.INSTALLING, error = null)
            }

            InstallLaunchResult.PermissionRequired -> _uiState.updateState {
                it.copy(
                    stage = UpdateStage.PERMISSION_REQUIRED,
                    permission = InstallPermissionState.Denied,
                    permissionSettingsIntent = installer.unknownAppSourcesSettingsIntent(),
                    error = UpdateError.PermissionRequired,
                )
            }

            InstallLaunchResult.PermissionNotDeclared -> _uiState.updateState {
                it.copy(stage = UpdateStage.FAILED, error = UpdateError.PermissionNotDeclared)
            }

            InstallLaunchResult.InstallerUnavailable -> _uiState.updateState {
                it.copy(stage = UpdateStage.FAILED, error = UpdateError.InstallerUnavailable)
            }

            InstallLaunchResult.LaunchFailed -> _uiState.updateState {
                it.copy(stage = UpdateStage.FAILED, error = UpdateError.InstallFailed)
            }
        }
    }

    /** Refreshes the permission probe after the user returns from settings. */
    fun refreshInstallPermission() {
        val permission = installer.installPermissionState()
        _uiState.updateState {
            it.copy(
                permission = permission,
                permissionSettingsIntent = permissionIntentIfNeeded(),
                stage = when {
                    permission == InstallPermissionState.Allowed &&
                        it.stage == UpdateStage.PERMISSION_REQUIRED &&
                        it.verification == VerificationStatus.VERIFIED -> UpdateStage.READY
                    else -> it.stage
                },
                error = when {
                    permission == InstallPermissionState.Allowed &&
                        it.error == UpdateError.PermissionRequired -> null
                    else -> it.error
                },
            )
        }
    }

    /**
     * Called when the app returns to the foreground after the installer flow.
     * Re-reads the *actually installed* package before changing any success
     * state; if the version did not change, the update is not reported done.
     */
    fun onReturnedFromInstaller() {
        refreshInstallPermission()
        val installed = readInstalledPackage() ?: return
        val release = _uiState.value.release
        val installedNew = release != null && installed.first >= release.versionCode
        if (installedNew) {
            preferences.clearStaged()
            UpdateStash.deleteApk(appContext)
            _uiState.updateState {
                it.copy(
                    stage = UpdateStage.UP_TO_DATE,
                    installedVersionCode = installed.first,
                    installedVersionName = installed.second,
                    verification = VerificationStatus.VERIFIED,
                    progress = null,
                    mandatoryConfirmed = false,
                )
            }
        } else {
            _uiState.updateState {
                it.copy(
                    installedVersionCode = installed.first,
                    installedVersionName = installed.second,
                    stage = if (it.stage == UpdateStage.INSTALLING) {
                        UpdateStage.READY
                    } else {
                        it.stage
                    },
                )
            }
        }
    }

    /** Records that the user postponed an optional update. */
    fun deferOptionalUpdate() {
        val state = _uiState.value
        val release = state.release ?: return
        if (!state.isMandatory) {
            preferences.markDeferred(release.versionCode)
        }
    }

    fun permissionSettingsIntent(): Intent? = _uiState.value.permissionSettingsIntent

    private suspend fun verifyStagedIfPresent(release: UpdateRelease) {
        if (preferences.stagedVersionCode() != release.versionCode) return
        val apk = UpdateStash.apk(appContext)
        if (!apk.isFile) {
            preferences.clearStaged()
            return
        }
        _uiState.updateState {
            it.copy(stage = UpdateStage.VERIFYING, verification = VerificationStatus.VERIFYING)
        }
        val result = withContext(Dispatchers.IO) { verifier.verify(apk, release) }
        if (result == ApkVerificationResult.Success) {
            _uiState.updateState {
                it.copy(
                    stage = UpdateStage.READY,
                    verification = VerificationStatus.VERIFIED,
                    progress = 1f,
                    permission = installer.installPermissionState(),
                    permissionSettingsIntent = permissionIntentIfNeeded(),
                )
            }
        } else {
            UpdateStash.deleteApk(appContext)
            preferences.clearStaged()
            _uiState.updateState {
                it.copy(
                    stage = UpdateStage.AVAILABLE,
                    verification = VerificationStatus.NOT_STARTED,
                    progress = null,
                    error = UpdateError.VerificationFailed,
                )
            }
        }
    }

    private fun permissionIntentIfNeeded(): Intent? =
        if (installer.installPermissionState() == InstallPermissionState.Allowed) {
            null
        } else {
            installer.unknownAppSourcesSettingsIntent()
        }

    private fun failDownload(error: UpdateError) {
        _uiState.updateState {
            it.copy(
                stage = UpdateStage.FAILED,
                progress = null,
                verification = VerificationStatus.NOT_STARTED,
                error = error,
            )
        }
    }

    /** Reads the installed package's real versionCode/versionName. */
    private fun readInstalledPackage(): Pair<Int, String>? = runCatching {
        val context = appContext
        val info: PackageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(0L),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode.toInt()
        } else {
            @Suppress("DEPRECATION")
            info.versionCode
        }
        code to (info.versionName ?: _uiState.value.installedVersionName)
    }.getOrNull()

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY],
                )
                UpdateViewModel(application)
            }
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Small helpers kept in this file so the public state surface stays tiny.   */
/* ------------------------------------------------------------------------- */

private fun kotlinx.coroutines.flow.MutableStateFlow<UpdateUiState>.updateState(
    transform: (UpdateUiState) -> UpdateUiState,
) {
    value = transform(value)
}

private fun kotlinx.coroutines.flow.MutableStateFlow<UpdateUiState>.asStateFlowCompat():
    kotlinx.coroutines.flow.StateFlow<UpdateUiState> = this
