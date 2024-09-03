package com.example.eaglemap.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.eaglemap.MyApp
import com.example.eaglemap.R
import com.example.eaglemap.data.remote.SocketManager
import com.example.eaglemap.presentation.MainActivity
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ForegroundService : Service() {

    @Inject
    lateinit var socketManager: SocketManager

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback

    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)

    companion object {
        const val CHANNEL_ID = "LocationServiceChannel"
        const val NOTIFICATION_ID = 1
        const val NOTIFICATION_ID_NEW_JOIN_REQUEST = 2

        fun startService(context: Context) {
            val startIntent = Intent(context, ForegroundService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(startIntent)
            } else {
                context.startService(startIntent)
            }
        }

        fun stopService(context: Context) {
            val stopIntent = Intent(context, ForegroundService::class.java)
            context.stopService(stopIntent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        setupLocationUpdates()
        startForeground(NOTIFICATION_ID, createNotification("Waiting for location..."))
        socketManager.listenForLocationUpdates()
        MyApp.appVisibility.observeForever { state ->
            handleAppStateChange(state)
        }


    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Restart if the service is killed by the system

        return START_STICKY
    }


    override fun onDestroy() {
        super.onDestroy()
        fusedLocationClient.removeLocationUpdates(locationCallback)
        serviceJob.cancel()
        MyApp.appVisibility.removeObserver { handleAppStateChange(it) }

    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun setupLocationUpdates() {
        val locationRequest = LocationRequest.create().apply {
            interval = 10000L // Update interval in milliseconds
            fastestInterval = 5000L
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        }

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(p0: LocationResult) {
                p0 ?: return
                for (location in p0.locations) {
                    serviceScope.launch {
                        // Send location updates to ViewModel or directly through Socket.IO
                        sendLocationToServer(location.latitude, location.longitude)
                        updateNotification("Location: ${location.latitude}, ${location.longitude}")
                    }
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null)
        }
    }

    private fun sendLocationToServer(lat: Double, lng: Double) {
        CoroutineScope(Dispatchers.IO).launch{
            socketManager.sendLocation(latitude = lat, longitude = lng)
        }
    }

    private fun createNotification(contentText: String): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Location Service Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Location Service")
//            .setContentText(contentText)
            .setSmallIcon(R.drawable.eagle_ic) // Replace with your app's icon
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun updateNotification(contentText: String) {
        val notification = createNotification(contentText)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun handleAppStateChange(visible: Boolean) {
        when (visible) {
            true -> {
                // Stop listening to socket events when the app is in the foreground
//                socketManager.stopListeningToEvents()
            }
            false -> {

                socketManager.listenNewJoinRequest()
                observeNewJoinRequest()

            }
        }
    }

    private fun observeNewJoinRequest() {
        serviceScope.launch {
            socketManager.newJoinRequest.collect { newJoinRequest ->
                newJoinRequest?.let {
                    notifyNewJoinRequest(it.username?:"null", it.userId?:0)
                }
            }
        }
    }

    private fun notifyNewJoinRequest(username: String, userId: Int) {
        val sharedPreferences = getSharedPreferences("NotificationPreferences", Context.MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putInt("newJoinRequestUserId", userId)
            putString("newJoinRequestUsername", username)
            apply()
        }
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create an Intent to open the MainActivity when the notification is tapped
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("userId", userId)
            putExtra("username", username)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Define a vibration pattern
        val vibrationPattern = longArrayOf(0, 500, 100, 500)

        // Get the default notification sound
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)


        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("New Join Request from $username")
            .setSmallIcon(R.drawable.eagle_ic) // Your app's icon
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)  // Set the PendingIntent
            .setAutoCancel(true)
            .setVibrate(vibrationPattern)  // Add vibration
            .setSound(soundUri)  // Add sound
            .build()

        notificationManager.notify(NOTIFICATION_ID_NEW_JOIN_REQUEST, notification)
    }
}