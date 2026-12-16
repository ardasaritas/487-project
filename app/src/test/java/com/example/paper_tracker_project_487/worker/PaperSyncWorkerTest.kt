package com.example.paper_tracker_project_487.worker

import androidx.work.ListenableWorker
import com.google.gson.JsonParseException
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException

// Checks which WorkManager result the worker returns for each refresh outcome
class PaperSyncWorkerTest {

    @Test
    fun successfulRefresh_returnsSuccess() {
        val result = PaperSyncWorker.toWorkResult(Result.success(42))
        assertEquals(ListenableWorker.Result.success(), result)
    }

    @Test
    fun noInternet_returnsRetry() {
        val result = PaperSyncWorker.toWorkResult(Result.failure(IOException("offline")))
        assertEquals(ListenableWorker.Result.retry(), result)
    }

    @Test
    fun timeout_returnsRetry() {
        // SocketTimeoutException is a kind of IOException
        val result = PaperSyncWorker.toWorkResult(Result.failure(SocketTimeoutException()))
        assertEquals(ListenableWorker.Result.retry(), result)
    }

    @Test
    fun badJson_returnsFailure() {
        val result = PaperSyncWorker.toWorkResult(Result.failure(JsonParseException("bad file")))
        assertEquals(ListenableWorker.Result.failure(), result)
    }
}
