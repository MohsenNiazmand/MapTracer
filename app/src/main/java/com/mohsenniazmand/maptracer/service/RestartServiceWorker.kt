package com.mohsenniazmand.maptracer.service

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class RestartServiceWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        return try {
            // Attempt to start the ForegroundService
            ForegroundService.startService(applicationContext)
            Result.success()
        } catch (e: Exception) {
            // Handle any exceptions and consider retry logic if necessary
            Result.retry()  // or Result.failure() based on your requirements
        }
    }
//    override fun doWork(): Result {
//        // Start the ForegroundService when the Worker is triggered
//        ForegroundService.startService(applicationContext)
//        return Result.success()
//    }
}