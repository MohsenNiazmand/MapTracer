package com.mohsen.niazmand.maptracer.service

import android.content.Context
import android.app.ActivityManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.mohsen.niazmand.maptracer.di.AppModule.SecureStorageEntryPoint
import com.mohsen.niazmand.maptracer.util.Logger
import dagger.hilt.android.EntryPointAccessors

class RestartServiceWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        return try {
            Logger.info(message = "RestartServiceWorker started")
            val secureStorage = EntryPointAccessors.fromApplication(
                applicationContext,
                SecureStorageEntryPoint::class.java
            ).secureStorage()

            val spaceId = secureStorage.getSpaceId()
            Logger.info(message = "Current space ID: $spaceId")

            // Check if service is already running
            val activityManager = applicationContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val isServiceRunning = activityManager.getRunningServices(Integer.MAX_VALUE)
                .any { it.service.className == ForegroundService::class.java.name }

            // Only restart service if user is in a space and service is not running
            if (spaceId != -1 && !isServiceRunning) {
                Logger.info(message = "User is in space and service is not running, restarting service")
                ForegroundService.startService(applicationContext)
                Result.success()
            } else {
                Logger.info(message = "Skipping service restart: User not in space or service already running")
                Result.success()
            }
        } catch (e: Exception) {
            Logger.error(
                message = "Failed to restart service",
                throwable = e
            )
            // Handle any exceptions and consider retry logic if necessary
            Result.retry()  // or Result.failure() based on your requirements
        }
    }
}