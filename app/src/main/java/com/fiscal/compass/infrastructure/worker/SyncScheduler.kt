package com.fiscal.compass.infrastructure.worker

import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.fiscal.compass.domain.sync.SyncTriggerProvider
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

private const val SYNC_WORK_NAME = "global_app_sync_work"
private const val PERIODIC_SYNC_WORK_NAME = "global_app_sync_work_periodic"

/**
 * Orchestrates the scheduling of synchronization work using Jetpack WorkManager.
 */
@Singleton
class SyncScheduler @Inject constructor(
    private val workManager: WorkManager
) : SyncTriggerProvider {

    private val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    /**
     * Triggers an immediate one-time synchronization.
     * Replaces any existing pending manual sync work.
     */
    override fun triggerManualSync() {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniqueWork(
            SYNC_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    /**
     * Schedules a periodic synchronization to run at a fixed interval.
     * Keeps the existing periodic work if it is already scheduled.
     */
    override fun schedulePeriodicSync(intervalHours: Long) {
        val request = PeriodicWorkRequestBuilder<SyncWorker>(intervalHours, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniquePeriodicWork(
            PERIODIC_SYNC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    /**
     * Triggers a synchronization in response to local data changes.
     * Includes a short initial delay to debounce rapid successive edits.
     */
    override fun triggerDataChangeSync() {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .setInitialDelay(5, TimeUnit.SECONDS)
            .build()

        // Using REPLACE for debouncing: a new request cancels the pending one and starts the 5s timer again
        workManager.enqueueUniqueWork(
            SYNC_WORK_NAME + "_data_change",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    /**
     * Cancels all scheduled synchronization work.
     */
    fun cancelAllSync() {
        workManager.cancelUniqueWork(SYNC_WORK_NAME)
        workManager.cancelUniqueWork(PERIODIC_SYNC_WORK_NAME)
        workManager.cancelUniqueWork(SYNC_WORK_NAME + "_data_change")
    }
}
