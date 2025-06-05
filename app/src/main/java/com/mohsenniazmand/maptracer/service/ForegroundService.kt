package com.mohsenniazmand.maptracer.service

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.view.View
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.text.layoutDirection
import androidx.work.BackoffPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.mohsenniazmand.maptracer.MyApp
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.remote.SocketManager
import com.mohsenniazmand.maptracer.presentation.MainActivity
import com.mohsenniazmand.maptracer.util.SecureStorage
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class ForegroundService : Service() {

    @Inject
    lateinit var socketManager: SocketManager
    @Inject
    lateinit var secureStorage: SecureStorage

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private lateinit var wakeLock: PowerManager.WakeLock
    private lateinit var wifiLock: WifiManager.WifiLock
    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)

    companion object {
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

        // Acquire wake lock to prevent CPU from sleeping
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MyApp::WakelockTag")
        if (!wakeLock.isHeld) {
            wakeLock.acquire(2*60*1000L /*10 minutes*/)
        }

        // Acquire Wi-Fi lock to maintain network connectivity
        val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
//        wifiLock = wifiManager.createWifiLock(WifiManager.WIFI_MODE_FULL, "MyApp::WifiLockTag")
        wifiLock = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) { // API 29+
            wifiManager.createWifiLock(WifiManager.WIFI_MODE_FULL_LOW_LATENCY, "MyApp::WifiLockTag")
        } else {
            wifiManager.createWifiLock(WifiManager.WIFI_MODE_FULL, "MyApp::WifiLockTag")
        }
        wifiLock.acquire()

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        setupLocationUpdates()
        startForeground(NOTIFICATION_ID, createLocationServiceNotification())
        socketManager.listenForLocationUpdates()

        MyApp.appVisibility.observeForever { state ->
            handleAppStateChange(state)
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        fusedLocationClient.removeLocationUpdates(locationCallback)
        serviceJob.cancel()
        MyApp.appVisibility.removeObserver { handleAppStateChange(it) }

        if (wakeLock.isHeld) {
            wakeLock.release()
        }
        wifiLock.release()
    }


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    @SuppressLint("ScheduleExactAlarm")
    override fun onTaskRemoved(rootIntent: Intent?) {

        // Use WorkManager to reschedule the service
        val workRequest = OneTimeWorkRequestBuilder<RestartServiceWorker>()
            .setInitialDelay(5, TimeUnit.MINUTES)  // Adjust the delay as needed
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.MINUTES)
            .addTag("ForegroundServiceRestart")
            .build()

        WorkManager.getInstance(applicationContext).enqueue(workRequest)
        val restartServiceIntent = Intent(applicationContext, ForegroundService::class.java)
        val restartServicePendingIntent = PendingIntent.getService(
            this, 1, restartServiceIntent, PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmService = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmService.setExactAndAllowWhileIdle(
            AlarmManager.ELAPSED_REALTIME_WAKEUP,
            SystemClock.elapsedRealtime() + 60 * 1000, // 1 minute delay
            restartServicePendingIntent
        )
        socketManager.connectSocket()

        super.onTaskRemoved(rootIntent)
    }



    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun setupLocationUpdates() {
        val locationRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            LocationRequest.Builder(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                30000L
            ).apply {
                setMinUpdateIntervalMillis(20000L)
                setWaitForAccurateLocation(false)
            }.build()
        } else {
            @Suppress("DEPRECATION")
            LocationRequest.create().apply {
                priority = LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY
                interval = 30000
                fastestInterval = 20000
            }
        }

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(p0: LocationResult) {
                for (location in p0.locations) {
                    serviceScope.launch {
                        sendLocationToServer(location.latitude, location.longitude)
                    }
                }
            }
        }

        try {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null)
            } else {
                stopSelf()
            }
        } catch (e: SecurityException) {
            stopSelf()
        }
    }

    private fun sendLocationToServer(lat: Double, lng: Double) {
        CoroutineScope(Dispatchers.IO).launch {
            socketManager.sendLocation(latitude = lat, longitude = lng)
        }
    }

    private fun createLocationServiceNotification(): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, MyApp.CHANNEL_ID_LOCATION_SERVICE)
            .setContentTitle(getString(R.string.tracer_service))
            .setSmallIcon(R.drawable.ic_new)
            .setContentIntent(pendingIntent)
//            .setContentText(contentText)
            .build()
    }

//    private fun updateLocationServiceNotification(contentText: String) {
//        val notification = createLocationServiceNotification(contentText)
//        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
//        notificationManager.notify(NOTIFICATION_ID, notification)
//    }

    private fun handleAppStateChange(visible: Boolean) {
        if (visible) {
            // Stop listening to socket events when the app is in the foreground
            // socketManager.stopListeningToEvents()
        } else {
            observeNewJoinRequest()
            observeDeleteSpaceEvent()
            observeRemoveMemberEvent()
        }
    }

    private fun observeNewJoinRequest() {
        serviceScope.launch {
            socketManager.newJoinRequest.collect { newJoinRequest ->
                newJoinRequest?.let {
                    notifyNewJoinRequest(it.username ?: "null", it.userId ?: 0)
                }
            }
        }
    }
    private fun observeDeleteSpaceEvent() {
        serviceScope.launch {
            socketManager.deleteSpaceResponse.collect { deleteSpace ->
                deleteSpace?.let {
                    stopSelf()
                }
            }
        }
    }
    private fun observeRemoveMemberEvent() {
        serviceScope.launch {
            socketManager.removeMemberResponse.collect { removeMember ->
                if(removeMember?.userId==secureStorage.getUserId()){
                    stopSelf()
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

        // Retrieve the device's current locale
        val currentLocale: Locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            resources.configuration.locales[0] // For API 24 and above
        } else {
            Locale.getDefault()  // For lower API levels
        }
        // Optionally, check if the current locale is RTL
        val isRTL = currentLocale.layoutDirection == View.LAYOUT_DIRECTION_RTL

        // Adjust the text for RTL if necessary
        val userName = if (isRTL) "\u200F$username" else username


        val notification = NotificationCompat.Builder(this, MyApp.CHANNEL_ID_JOIN_REQUEST)
            .setContentTitle("$userName "+getString(R.string.wants_to_join_the_space))
            .setSmallIcon(R.drawable.ic_new)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(vibrationPattern)
            .setSound(soundUri)
            .build()

        notificationManager.notify(NOTIFICATION_ID_NEW_JOIN_REQUEST, notification)
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
//        if (level == TRIM_MEMORY_RUNNING_CRITICAL || level == TRIM_MEMORY_RUNNING_LOW) {
        if (level == ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            // Ensure socket stays connected during memory pressure
            socketManager.ensureSocketInitialized()
        }
    }
}