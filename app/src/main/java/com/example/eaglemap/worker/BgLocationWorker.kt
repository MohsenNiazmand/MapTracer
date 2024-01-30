package com.example.eaglemap.worker


import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
import android.location.Location
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.sharp.Close
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.eaglemap.MainActivity
import com.example.eaglemap.R
import com.example.eaglemap.data.ARG_PROGRESS
import com.example.eaglemap.data.CHANNEL_ID
import com.example.eaglemap.data.NOTIFICATION_ID
import com.example.eaglemap.data.TAG
import com.google.android.gms.location.LocationListener
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.delay


class BgLocationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params){

    private val locationClient = LocationServices.getFusedLocationProviderClient(appContext)
    private val intent = Intent(appContext, MainActivity::class.java)
    private val activity: PendingIntent =
        PendingIntent.getActivity(appContext, 0, intent, PendingIntent.FLAG_MUTABLE)

    @RequiresApi(Build.VERSION_CODES.M)
    private val notificationManager =
        applicationContext.getSystemService(NotificationManager::class.java)

    private val notificationBuilder = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
        .setSmallIcon(R.drawable.eagle_ic)
        .setContentTitle("Important background job")
        .addAction(
            1,
            "close service",
            WorkManager.getInstance(applicationContext).createCancelPendingIntent(id)
        )

    override suspend fun doWork(): Result {


        var locationText = ""

        createNotificationChannel()
        val notification = notificationBuilder.build()
        val foregroundInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) ForegroundInfo(
            NOTIFICATION_ID,
            notification,
            FOREGROUND_SERVICE_TYPE_LOCATION
        ) else ForegroundInfo(
            NOTIFICATION_ID, notification
        )
        setForeground(foregroundInfo)

        if (ActivityCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED
        ) {


            while (true) {

                locationClient.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY, CancellationTokenSource().token,
                ).addOnSuccessListener { location ->
                    location?.let {
                        locationText = "lat : ${location.latitude}, lng : ${location.longitude}"
                    }
                }

                //we should send/get location to/from server here

                // update the notification progress
                showContent(locationText)
                delay(DELAY_DURATION)
            }


            return Result.success()
        } else {

            return Result.failure();
        }

    }


    private suspend fun showContent(content: String) {
        val notification = notificationBuilder
            .setContentTitle("Current Location")
            .setContentText(content)

            .build()
        val foregroundInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) ForegroundInfo(
            NOTIFICATION_ID,
            notification,
            FOREGROUND_SERVICE_TYPE_LOCATION
        ) else ForegroundInfo(
            NOTIFICATION_ID, notification
        )
        setForeground(foregroundInfo)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = notificationManager?.getNotificationChannel(CHANNEL_ID)
            if (notificationChannel == null) {
                notificationManager?.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID, TAG, NotificationManager.IMPORTANCE_LOW
                    )
                )
            }
        }
    }

    companion object {
        private const val DELAY_DURATION = 5000L // ms
    }


}