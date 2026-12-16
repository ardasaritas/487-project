package com.example.paper_tracker_project_487.worker

import android.app.Application

// Custom Application class (registered in AndroidManifest.xml with android:name).
// onCreate runs once when the app process starts, before any screen.
// It lives in the worker package because its only job is to schedule the sync.
class PaperTrackerApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Safe to call on every start: unique work with KEEP never makes a second job
        SyncScheduler.schedulePeriodicSync(this)
    }
}
