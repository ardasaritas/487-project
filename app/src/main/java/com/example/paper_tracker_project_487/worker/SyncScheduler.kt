package com.example.paper_tracker_project_487.worker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

// Puts the sync jobs into WorkManager. WorkManager saves them in its own database,
// so they still run after the app is closed or the phone restarts.
object SyncScheduler {

    // Unique names: WorkManager keeps at most one job with each name
    const val PERIODIC_WORK_NAME = "paper_sync"
    const val SYNC_NOW_WORK_NAME = "paper_sync_now"

    private const val SYNC_INTERVAL_HOURS = 6L          // the minimum WorkManager allows is 15 minutes
    private const val BACKOFF_DELAY_MINUTES = 1L        // first retry after 1 min, then 2, 4, 8 …

    // Only run with internet, and not when the battery is low
    private val constraints = Constraints(
        requiredNetworkType = NetworkType.CONNECTED,
        requiresBatteryNotLow = true
    )

    // Called once per app start from PaperTrackerApp.
    // KEEP: if the job is already scheduled, leave it alone, so it is not duplicated
    // and its 6-hour timer does not start again on every launch.
    fun schedulePeriodicSync(context: Context) {
        val request = PeriodicWorkRequestBuilder<PaperSyncWorker>(SYNC_INTERVAL_HOURS, TimeUnit.HOURS)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_DELAY_MINUTES, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(PERIODIC_WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    // "Sync now" (debug menu): the same worker, but once and as soon as there is internet.
    // REPLACE: tapping again while one is waiting starts a fresh one instead of queueing many.
    fun syncNow(context: Context) {
        val request = OneTimeWorkRequestBuilder<PaperSyncWorker>()
            .setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_DELAY_MINUTES, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(SYNC_NOW_WORK_NAME, ExistingWorkPolicy.REPLACE, request)
    }
}
