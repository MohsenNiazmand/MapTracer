package com.mohsenniazmand.maptracer.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mohsenniazmand.maptracer.di.AppModule.SecureStorageEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlin.jvm.java

class LocationBroadCastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val secureStorage = EntryPointAccessors.fromApplication(
            context.applicationContext,
            SecureStorageEntryPoint::class.java
        ).secureStorage()

        val isLoggedIn = secureStorage.getToken() != null
        val isInSpace = secureStorage.getSpaceId() != -1

        if (!isLoggedIn || !isInSpace) return  // Don't start service if not logged in or not in a space

        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED ,
            Intent.ACTION_USER_PRESENT -> {
                // Ensure service stays alive when user unlocks phone
                ForegroundService.startService(context)
            }
        }
    }
}