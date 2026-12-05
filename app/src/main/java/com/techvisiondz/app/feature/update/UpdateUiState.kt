package com.techvisiondz.app.feature.update

import android.content.Intent
import com.techvisiondz.app.BuildConfig
import com.techvisiondz.app.core.update.InstallPermissionState
import com.techvisiondz.app.core.update.UpdateError
import com.techvisiondz.app.core.update.UpdatePolicy
import com.techvisiondz.app.core.update.UpdateRelease
import java.time.Instant

/** High-level phase of the update flow. */
enum class UpdateStage {
    IDLE,
    CHECKING,
    UP_TO_DATE,
    AVAILABLE,
    DOWNLOADING,
    VERIFYING,
    READY,
    INSTALLING,
    PERMISSION_REQUIRED,
    FAILED,
}

/** APK verification phase, separate from download progress. */
enum class VerificationStatus {
    NOT_STARTED,
    VERIFYING,
    VERIFIED,
    FAILED,
}

enum class UpdateStartupGate {
    CHECKING,
    BLOCKING,
    RELEASED,
}

data class UpdateUiState(
    val stage: UpdateStage = UpdateStage.IDLE,
    val installedVersionName: String = BuildConfig.VERSION_NAME,
    val installedVersionCode: Int = BuildConfig.VERSION_CODE,
    val release: UpdateRelease? = null,
    val policy: UpdatePolicy? = null,
    val degraded: Boolean = false,
    val progress: Float? = null,
    val verification: VerificationStatus = VerificationStatus.NOT_STARTED,
    val error: UpdateError? = null,
    val lastCheckedAt: Instant? = null,
    val permission: InstallPermissionState = InstallPermissionState.Allowed,
    val permissionSettingsIntent: Intent? = null,
    val mandatoryConfirmed: Boolean = false,
    val startupGateResolved: Boolean = false,
) {
    val isMandatory: Boolean = mandatoryConfirmed && policy?.isMandatory == true
    val isChecking: Boolean = stage == UpdateStage.CHECKING
    val isDownloading: Boolean = stage == UpdateStage.DOWNLOADING
    val isBusy: Boolean =
        stage == UpdateStage.CHECKING ||
            stage == UpdateStage.DOWNLOADING ||
            stage == UpdateStage.VERIFYING ||
            stage == UpdateStage.INSTALLING
    val hasUpdate: Boolean = release != null && stage != UpdateStage.UP_TO_DATE
    val canDefer: Boolean = !isMandatory

    val startupGate: UpdateStartupGate
        get() = when {
            !startupGateResolved -> UpdateStartupGate.CHECKING
            isMandatory && release != null && stage != UpdateStage.UP_TO_DATE -> UpdateStartupGate.BLOCKING
            else -> UpdateStartupGate.RELEASED
        }
}
