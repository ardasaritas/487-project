package com.example.paper_tracker_project_487.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper

// Tells when the phone goes online or offline. Call start() in onStart and stop() in onStop.
class NetworkMonitor(
    context: Context,
    private val onChange: (isOnline: Boolean) -> Unit
) {
    private val connectivityManager = context.getSystemService(ConnectivityManager::class.java)

    // Android calls these functions when the connection changes
    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = onChange(true)
        override fun onLost(network: Network) = onChange(false)
    }

    fun start() {
        // Android sends nothing if there is no connection at the start, so check it here
        if (connectivityManager.activeNetwork == null) onChange(false)
        // The Handler makes the callback run on the main thread, where views can be changed
        connectivityManager.registerDefaultNetworkCallback(callback, Handler(Looper.getMainLooper()))
    }

    fun stop() {
        connectivityManager.unregisterNetworkCallback(callback)
    }

    companion object {
        // One-time check (no callback): is there a network with internet right now?
        fun isOnline(context: Context): Boolean {
            val manager = context.getSystemService(ConnectivityManager::class.java)
            val capabilities = manager.getNetworkCapabilities(manager.activeNetwork) ?: return false
            return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }
    }
}
