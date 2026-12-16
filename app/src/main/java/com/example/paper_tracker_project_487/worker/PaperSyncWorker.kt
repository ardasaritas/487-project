package com.example.paper_tracker_project_487.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.paper_tracker_project_487.data.repository.PaperRepository
import java.io.IOException

// The background job that downloads the paper list again (FR-06).
// CoroutineWorker: doWork() is a suspend function and runs on a background thread,
// so the network and Room work never touch the main thread.
class PaperSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Same refresh as pull to refresh: one code path, so the worker also keeps
        // bookmarks, read state and downloads (only the metadata columns are written)
        val refreshResult = PaperRepository(applicationContext).refresh()
        refreshResult
            .onSuccess { count -> Log.i(TAG, "Sync finished: $count papers updated") }
            .onFailure { error -> Log.w(TAG, "Sync failed (attempt ${runAttemptCount + 1})", error) }
        return toWorkResult(refreshResult)
    }

    companion object {
        private const val TAG = "PaperSyncWorker"

        // success: done until the next period.
        // retry: no internet or timeout (IOException). WorkManager tries again later, with backoff.
        // failure: anything else (bad JSON, server error). Trying again would fail the same way.
        fun toWorkResult(refreshResult: kotlin.Result<Int>): Result {
            val error = refreshResult.exceptionOrNull()
            return when (error) {
                null -> Result.success()
                is IOException -> Result.retry()
                else -> Result.failure()
            }
        }
    }
}
