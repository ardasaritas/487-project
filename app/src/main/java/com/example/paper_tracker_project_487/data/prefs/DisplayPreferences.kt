package com.example.paper_tracker_project_487.data.prefs

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.paper_tracker_project_487.data.model.ViewMode
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// Remembers the list / grid choice across app restarts.
// It is a setting, not paper data, so it lives in SharedPreferences and not in Room.
class DisplayPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getViewMode(): ViewMode = ViewMode.fromName(prefs.getString(KEY_VIEW_MODE, null))

    fun setViewMode(mode: ViewMode) {
        prefs.edit { putString(KEY_VIEW_MODE, mode.name) }   // apply(): saved in the background
    }

    // Sends the current mode, then every change. Discover and Library both listen,
    // so toggling on one screen also changes the other.
    fun observeViewMode(): Flow<ViewMode> = callbackFlow {
        trySend(getViewMode())
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == KEY_VIEW_MODE) trySend(getViewMode())
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    private companion object {
        const val PREFS_NAME = "display_prefs"
        const val KEY_VIEW_MODE = "view_mode"
    }
}
