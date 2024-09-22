package com.mohsenniazmand.maptracer.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class LocationBroadCastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                // Restart the service after boot
                ForegroundService.startService(context)
            }
            Intent.ACTION_USER_PRESENT -> {
                // Ensure service stays alive when user unlocks phone
                ForegroundService.startService(context)
            }
        }
    }
}