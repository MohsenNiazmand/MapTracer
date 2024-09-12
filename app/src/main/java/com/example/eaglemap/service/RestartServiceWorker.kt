package com.example.eaglemap.service

import android.content.Context
import android.content.Intent
import androidx.work.Worker
import androidx.work.WorkerParameters

class RestartServiceWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        // Start the ForegroundService when the Worker is triggered
        ForegroundService.startService(applicationContext)
        return Result.success()
    }
}