package com.mohsen.niazmand.maptracer.service

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mohsen.niazmand.maptracer.di.AppModule.SecureStorageEntryPoint
import com.mohsen.niazmand.maptracer.util.Logger
import dagger.hilt.android.EntryPointAccessors

class LocationBroadCastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Logger.info(message = "LocationBroadCastReceiver received action: ${intent.action}")
        
        val secureStorage = EntryPointAccessors.fromApplication(
            context.applicationContext,
            SecureStorageEntryPoint::class.java
        ).secureStorage()

        val isLoggedIn = secureStorage.getToken() != null
        val spaceId = secureStorage.getSpaceId()
        val isInSpace = spaceId != -1

        Logger.info(message = "User login status: $isLoggedIn, Space ID: $spaceId")

        if (!isLoggedIn || !isInSpace) {
            Logger.info(message = "Not starting service: User not logged in or not in a space")
            return
        }

        // Check if service is already running
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val isServiceRunning = activityManager.getRunningServices(Integer.MAX_VALUE)
            .any { it.service.className == ForegroundService::class.java.name }

        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_USER_PRESENT -> {
                if (!isServiceRunning) {
                    Logger.info(message = "Starting service after ${intent.action}")
                    // Ensure service stays alive when user unlocks phone
                    ForegroundService.startService(context)
                } else {
                    Logger.info(message = "Service is already running, skipping start")
                }
            }
        }
    }
}