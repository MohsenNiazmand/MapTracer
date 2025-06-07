package com.mohsenniazmand.maptracer.service

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.mohsenniazmand.maptracer.di.AppModule.SecureStorageEntryPoint
import dagger.hilt.android.EntryPointAccessors

class RestartServiceWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        return try {
            val secureStorage = EntryPointAccessors.fromApplication(
                applicationContext,
                SecureStorageEntryPoint::class.java
            ).secureStorage()

            // Only restart service if user is in a space
            if (secureStorage.getSpaceId() != -1) {
                ForegroundService.startService(applicationContext)
                Result.success()
            } else {
                Result.success() // Return success but don't start service
            }
        } catch (e: Exception) {
            // Handle any exceptions and consider retry logic if necessary
            Result.retry()  // or Result.failure() based on your requirements
        }
    }

}