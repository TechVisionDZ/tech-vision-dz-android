package com.techvisiondz.app.core.update

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The validated manifest plus the GitHub release identity it was read from.
 * Stored locally so a confirmed mandatory policy survives a temporary network
 * failure (within [UpdateRepository.OFFLINE_GRACE_MILLIS]).
 */
@Serializable
data class CachedUpdate(
    val rawManifest: String,
    val releaseId: Long? = null,
    val releaseTag: String? = null,
    val fetchedAtMillis: Long,
)

/**
 * Persistent, updater-only state. Kept behind an interface so the check
 * policy stays JVM-testable with an in-memory fake.
 */
interface UpdatePreferences {

    fun cachedUpdate(): CachedUpdate?
    fun saveCachedUpdate(update: CachedUpdate)
    fun clearCachedUpdate()

    fun lastCheckAtMillis(): Long?
    fun markChecked(timestampMillis: Long)

    fun rateLimitResetAtMillis(): Long?
    fun markRateLimited(resetAtMillis: Long)
    fun clearRateLimit()

    /** Version code of the last release a notification was shown for. */
    fun notifiedVersionCode(): Int?
    fun markNotified(versionCode: Int)

    /** Version code whose optional prompt the user deferred. */
    fun deferredVersionCode(): Int?
    fun markDeferred(versionCode: Int)

    /** Version code of the verified APK currently staged in the updater dir. */
    fun stagedVersionCode(): Int?
    fun markStaged(versionCode: Int)
    fun clearStaged()

    /**
     * Installed version at the last check. When the app is updated, the
     * notification/deferral markers are cleared so a later release notifies
     * again. Returns true when the stored version changed.
     */
    fun syncInstalledVersion(installedVersionCode: Int): Boolean
}

/**
 * SharedPreferences-backed implementation using a dedicated, private
 * preferences file scoped to the updater.
 */
class SharedPrefsUpdatePreferences(context: Context) : UpdatePreferences {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)

    private val json = Json { ignoreUnknownKeys = true }

    override fun cachedUpdate(): CachedUpdate? {
        val raw = prefs.getString(KEY_CACHED_UPDATE, null) ?: return null
        return runCatching { json.decodeFromString<CachedUpdate>(raw) }.getOrNull()
    }

    override fun saveCachedUpdate(update: CachedUpdate) {
        prefs.edit { putString(KEY_CACHED_UPDATE, json.encodeToString(update)) }
    }

    override fun clearCachedUpdate() {
        prefs.edit { remove(KEY_CACHED_UPDATE) }
    }

    override fun lastCheckAtMillis(): Long? =
        prefs.getLong(KEY_LAST_CHECK_AT, -1L).takeIf { it >= 0 }

    override fun markChecked(timestampMillis: Long) {
        prefs.edit { putLong(KEY_LAST_CHECK_AT, timestampMillis) }
    }

    override fun rateLimitResetAtMillis(): Long? =
        prefs.getLong(KEY_RATE_LIMIT_RESET_AT, -1L).takeIf { it >= 0 }

    override fun markRateLimited(resetAtMillis: Long) {
        prefs.edit { putLong(KEY_RATE_LIMIT_RESET_AT, resetAtMillis) }
    }

    override fun clearRateLimit() {
        prefs.edit { remove(KEY_RATE_LIMIT_RESET_AT) }
    }

    override fun notifiedVersionCode(): Int? =
        prefs.getInt(KEY_NOTIFIED_VERSION, -1).takeIf { it >= 0 }

    override fun markNotified(versionCode: Int) {
        prefs.edit { putInt(KEY_NOTIFIED_VERSION, versionCode) }
    }

    override fun deferredVersionCode(): Int? =
        prefs.getInt(KEY_DEFERRED_VERSION, -1).takeIf { it >= 0 }

    override fun markDeferred(versionCode: Int) {
        prefs.edit { putInt(KEY_DEFERRED_VERSION, versionCode) }
    }

    override fun stagedVersionCode(): Int? =
        prefs.getInt(KEY_STAGED_VERSION, -1).takeIf { it >= 0 }

    override fun markStaged(versionCode: Int) {
        prefs.edit { putInt(KEY_STAGED_VERSION, versionCode) }
    }

    override fun clearStaged() {
        prefs.edit { remove(KEY_STAGED_VERSION) }
    }

    override fun syncInstalledVersion(installedVersionCode: Int): Boolean {
        val previous = prefs.getInt(KEY_INSTALLED_VERSION, -1)
        if (previous == installedVersionCode) return false
        prefs.edit {
            putInt(KEY_INSTALLED_VERSION, installedVersionCode)
            remove(KEY_NOTIFIED_VERSION)
            remove(KEY_DEFERRED_VERSION)
            remove(KEY_STAGED_VERSION)
        }
        return true
    }

    companion object {
        const val PREFS_FILE = "techvision_update_prefs"
        private const val KEY_CACHED_UPDATE = "cached_update"
        private const val KEY_LAST_CHECK_AT = "last_check_at_epoch_millis"
        private const val KEY_RATE_LIMIT_RESET_AT = "rate_limit_reset_at_epoch_millis"
        private const val KEY_NOTIFIED_VERSION = "notified_version_code"
        private const val KEY_DEFERRED_VERSION = "deferred_version_code"
        private const val KEY_STAGED_VERSION = "staged_version_code"
        private const val KEY_INSTALLED_VERSION = "installed_version_code"
    }
}
