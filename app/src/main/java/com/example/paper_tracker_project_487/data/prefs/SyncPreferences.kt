package com.example.paper_tracker_project_487.data.prefs

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// Remembers when the paper list was last downloaded successfully.
// One small value, so SharedPreferences is enough: Room is for the papers themselves.
class SyncPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // Called after every successful refresh (pull to refresh, app start or the worker)
    fun saveLastSyncedAt(timeMillis: Long) {
        prefs.edit { putLong(KEY_LAST_SYNCED_AT, timeMillis) }
    }

    // The time of the last successful sync, or null if the app never synced.
    // callbackFlow turns the SharedPreferences listener into a Flow, so the Discover
    // screen updates by itself when the worker saves a new time in the background.
    fun observeLastSyncedAt(): Flow<Long?> = callbackFlow {
        trySend(readLastSyncedAt())   // send the current value first
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == KEY_LAST_SYNCED_AT) trySend(readLastSyncedAt())
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        // Runs when the collector stops (screen closed): remove the listener so it does not leak
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    private fun readLastSyncedAt(): Long? =
        if (prefs.contains(KEY_LAST_SYNCED_AT)) prefs.getLong(KEY_LAST_SYNCED_AT, 0L) else null

    private companion object {
        const val PREFS_NAME = "sync_prefs"
        const val KEY_LAST_SYNCED_AT = "last_synced_at"
    }
}
