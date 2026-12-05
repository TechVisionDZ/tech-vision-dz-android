package com.techvisiondz.app.core.update

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException

/**
 * Runs the same repository check the in-app Update Center uses, then posts at
 * most one notification per release.
 *
 * The worker is only a *checker*: it never downloads or installs. Installation
 * always requires the visible Update Center / mandatory screen and the user's
 * confirmation through the system installer.
 */
class UpdateCheckWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val result = try {
            updateRepository(applicationContext).checkForUpdate(force = false)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return if (runAttemptCount < MAX_RETRIES) Result.retry() else Result.success()
        }

        UpdateNotifier.notifyIfNeeded(applicationContext, result)

        return when (result) {
            is UpdateCheckResult.Failed ->
                if (runAttemptCount < MAX_RETRIES) Result.retry() else Result.success()
            else -> Result.success()
        }
    }

    companion object {
        private const val MAX_RETRIES = 3

        fun repository(context: Context): UpdateRepository = updateRepository(context)
    }
}

internal fun updateRepository(context: Context): UpdateRepository =
    UpdateRepository(preferences = SharedPrefsUpdatePreferences(context))

/**
 * Schedules a constraint-aware periodic check. WorkManager guarantees the
 * minimum 15-minute interval; 12 hours keeps background traffic negligible
 * while still catching releases the same day.
 */
object UpdateWorkScheduler {

    const val UNIQUE_PERIODIC_WORK = "techvision_update_periodic_check"
    private const val PERIOD_HOURS = 12L

    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<UpdateCheckWorker>(
            PERIOD_HOURS,
            TimeUnit.HOURS,
        )
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            )
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                30,
                TimeUnit.MINUTES,
            )
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            UNIQUE_PERIODIC_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }
}
