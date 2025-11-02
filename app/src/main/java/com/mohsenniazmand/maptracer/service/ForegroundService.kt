package com.mohsenniazmand.maptracer.service

import android.Manifest
import android.annotation.SuppressLint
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
import android.view.View
import androidx.core.app.NotificationCompat
import androidx.core.text.layoutDirection
import androidx.work.BackoffPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.location.ActivityRecognition
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.mohsenniazmand.maptracer.MyApp
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.remote.SocketManager
import com.mohsenniazmand.maptracer.presentation.MainActivity
import com.mohsenniazmand.maptracer.service.activity_recognition.ActivityLabel
import com.mohsenniazmand.maptracer.service.activity_recognition.ActivityTransitionReceiver
import com.mohsenniazmand.maptracer.service.activity_recognition.ActivityTransitionsUtil
import com.mohsenniazmand.maptracer.service.activity_recognition.FusionManager
import com.mohsenniazmand.maptracer.service.activity_recognition.SpeedBus
import com.mohsenniazmand.maptracer.util.Logger
import com.mohsenniazmand.maptracer.util.SecureStorage
import com.mohsenniazmand.maptracer.util.ServiceError
import com.mohsenniazmand.maptracer.util.logError
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.isActive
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
    private var activityRecognitionPendingIntent: PendingIntent? = null
    private var activityNotificationJob: Job? = null
    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)

    companion object {
        const val NOTIFICATION_ID = 1
        const val NOTIFICATION_ID_NEW_JOIN_REQUEST = 2
        const val REQUEST_CODE_INTENT_ACTIVITY_TRANSITION = 122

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
        Logger.info(message = "ForegroundService created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Logger.info(message = "ForegroundService started")
        
        try {
            // Start foreground immediately
            startForeground(NOTIFICATION_ID, createLocationServiceNotification())
            Logger.info(message = "Service started in foreground")

            // Check if user is in a space
            if (secureStorage.getSpaceId() == -1) {
                Logger.info(message = "User is not in any space, stopping service")
                stopSelf()
                return START_NOT_STICKY
            }

            // Initialize service components
            initializeService()
            
            return START_STICKY
        } catch (e: Exception) {
            Logger.error(
                message = "Failed to start service",
                throwable = e
            )
            ServiceError.UnknownError(
                message = "Failed to start service",
                cause = e
            ).logError()
            stopSelf()
            return START_NOT_STICKY
        }
    }

    private fun initializeService() {
        try {
            // Acquire wake lock to prevent CPU from sleeping
            val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MyApp::WakelockTag")
            if (!wakeLock.isHeld) {
                wakeLock.acquire(2*60*1000L /*2 minutes*/)
            }
            Logger.info(message = "WakeLock acquired")

            // Acquire Wi-Fi lock to maintain network connectivity
            val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            wifiLock = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                wifiManager.createWifiLock(WifiManager.WIFI_MODE_FULL_LOW_LATENCY, "MyApp::WifiLockTag")
            } else {
                wifiManager.createWifiLock(WifiManager.WIFI_MODE_FULL, "MyApp::WifiLockTag")
            }
            wifiLock.acquire()
            Logger.info(message = "WifiLock acquired")

            fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
            setupLocationUpdates()
            setupActivityRecognition()
            observeActivityAndSpeed()
            socketManager.listenLocationUpdates()
            Logger.info(message = "Location updates and socket listening started")

            // Start periodic socket connection check
            startPeriodicSocketCheck()

            MyApp.appVisibility.observeForever { state ->
                handleAppStateChange(state)
            }
        } catch (e: Exception) {
            Logger.error(
                message = "Failed to initialize service components",
                throwable = e
            )
            ServiceError.UnknownError(
                message = "Failed to initialize service components",
                cause = e
            ).logError()
            throw e
        }
    }

    private fun startPeriodicSocketCheck() {
        serviceScope.launch {
            try {
                while (isActive) {
                    try {
                        if (!socketManager.isSocketConnected()) {
                            Logger.warning(message = "Socket disconnected, attempting to reconnect")
                            socketManager.connectSocket()
                        }
                        delay(30000) // Check every 30 seconds
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) {
                            Logger.info(message = "Socket check cancelled")
                            break
                        }
                        Logger.error(
                            message = "Failed to check socket connection",
                            throwable = e
                        )
                        ServiceError.SocketError(
                            message = "Failed to check socket connection",
                            cause = e
                        ).logError()
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                Logger.info(message = "Periodic socket check cancelled")
            } catch (e: Exception) {
                Logger.error(
                    message = "Periodic socket check failed",
                    throwable = e
                )
                ServiceError.SocketError(
                    message = "Periodic socket check failed",
                    cause = e
                ).logError()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Logger.info(message = "ForegroundService destroyed")

        try {
            if (::fusedLocationClient.isInitialized && ::locationCallback.isInitialized) {
                fusedLocationClient.removeLocationUpdates(locationCallback)
                Logger.info(message = "Location updates removed")
            }
        } catch (e: Exception) {
            Logger.error(
                message = "Failed to remove location updates",
                throwable = e
            )
            ServiceError.LocationError(
                message = "Failed to remove location updates",
                cause = e
            ).logError()
        }

        // Cancel activity notification observation
        activityNotificationJob?.cancel()
        activityNotificationJob = null

        // Cancel all coroutines
        serviceJob.cancel()
        MyApp.appVisibility.removeObserver { handleAppStateChange(it) }

        try {
            if (::wakeLock.isInitialized && wakeLock.isHeld) {
                wakeLock.release()
                Logger.info(message = "WakeLock released")
            }
        } catch (e: Exception) {
            Logger.error(
                message = "Failed to release WakeLock",
                throwable = e
            )
            ServiceError.WakeLockError(
                message = "Failed to release WakeLock",
                cause = e
            ).logError()
        }

        try {
            if (::wifiLock.isInitialized) {
                wifiLock.release()
                Logger.info(message = "WifiLock released")
            }
        } catch (e: Exception) {
            Logger.error(
                message = "Failed to release WifiLock",
                throwable = e
            )
            ServiceError.UnknownError(
                message = "Failed to release WifiLock",
                cause = e
            ).logError()
        }

        // Cleanup Activity Recognition
        try {
            activityRecognitionPendingIntent?.let { pendingIntent ->
                // Check permission before removing updates
                val hasPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED
                } else {
                    true // Permission not required for API < 29
                }
                
                if (hasPermission) {
                    val client = ActivityRecognition.getClient(this)
                    try {
                        client.removeActivityTransitionUpdates(pendingIntent)
                            .addOnSuccessListener {
                                pendingIntent.cancel()
                                Logger.info(message = "Activity Recognition updates removed")
                            }
                            .addOnFailureListener { e ->
                                Logger.error(
                                    message = "Failed to remove Activity Recognition updates",
                                    throwable = e
                                )
                            }
                        // Also remove continuous updates if any
                        try {
                            client.removeActivityUpdates(pendingIntent)
                        } catch (se: SecurityException) {
                            Logger.warning(message = "Security exception while removing activity updates")
                        }
                    } catch (se: SecurityException) {
                        Logger.warning(message = "Security exception while removing activity transition updates")
                    }
                } else {
                    Logger.warning(message = "Activity Recognition permission not granted, skipping cleanup")
                }
            }
        } catch (e: Exception) {
            Logger.error(
                message = "Failed to cleanup Activity Recognition",
                throwable = e
            )
            ServiceError.UnknownError(
                message = "Failed to cleanup Activity Recognition",
                cause = e
            ).logError()
        }
    }

    @SuppressLint("ScheduleExactAlarm")
    override fun onTaskRemoved(rootIntent: Intent?) {
        Logger.info(message = "Task removed, scheduling service restart")

        try {
            // Use WorkManager to reschedule the service
            val workRequest = OneTimeWorkRequestBuilder<RestartServiceWorker>()
                .setInitialDelay(15, TimeUnit.MINUTES)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
                .addTag("ForegroundServiceRestart")
                .build()

            WorkManager.getInstance(applicationContext).enqueue(workRequest)
            Logger.info(message = "WorkManager task scheduled")

            socketManager.connectSocket()
            Logger.info(message = "Socket reconnection attempted")
        } catch (e: Exception) {
            Logger.error(
                message = "Failed to schedule service restart",
                throwable = e
            )
            ServiceError.UnknownError(
                message = "Failed to schedule service restart",
                cause = e
            ).logError()
        }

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
                    // Update speed for Activity Recognition
                    if (location.hasSpeed()) {
                        val speedKmh = location.speed * 3.6
                        SpeedBus.update(speedKmh)
                        FusionManager.onSpeedKmh(System.currentTimeMillis(), speedKmh)
                    }
                    
                    serviceScope.launch {
                        try {
                            sendLocationToServer(location.latitude, location.longitude)
                            Logger.debug(message = "Location sent: ${location.latitude}, ${location.longitude}")
                        } catch (e: Exception) {
                            Logger.error(
                                message = "Failed to send location",
                                throwable = e
                            )
                            ServiceError.LocationError(
                                message = "Failed to send location",
                                cause = e
                            ).logError()
                        }
                    }
                }
            }
        }

        try {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null)
                Logger.info(message = "Location updates requested")
            } else {
                Logger.warning(message = "Location permission not granted")
                ServiceError.PermissionError(
                    message = "Location permission not granted"
                ).logError()
                stopSelf()
            }
        } catch (e: SecurityException) {
            Logger.error(
                message = "Security exception in location updates",
                throwable = e
            )
            ServiceError.PermissionError(
                message = "Security exception in location updates",
                cause = e
            ).logError()
            stopSelf()
        } catch (e: Exception) {
            Logger.error(
                message = "Failed to setup location updates",
                throwable = e
            )
            ServiceError.UnknownError(
                message = "Failed to setup location updates",
                cause = e
            ).logError()
            stopSelf()
        }
    }

    private fun sendLocationToServer(lat: Double, lng: Double) {
        try {
            // Check if socket is connected, if not try to reconnect
            if (!socketManager.isSocketConnected()) {
                Logger.info(message = "Socket not connected, attempting to reconnect")
                socketManager.connectSocket()
            }
            
            socketManager.sendLocation(latitude = lat, longitude = lng)
        } catch (e: Exception) {
            Logger.error(
                message = "Failed to send location to server",
                throwable = e
            )
            ServiceError.SocketError(
                message = "Failed to send location to server",
                cause = e
            ).logError()
            throw e
        }
    }

    private fun createLocationServiceNotification(contentText: String? = null): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, MyApp.CHANNEL_ID_LOCATION_SERVICE)
            .setContentTitle(getString(R.string.tracer_service))
            .setSmallIcon(R.drawable.ic_new)
            .setContentIntent(pendingIntent)
            .setOngoing(true) // Keep notification persistent
            .setOnlyAlertOnce(true) // Only alert on first notification, silent updates afterward
            .setPriority(NotificationCompat.PRIORITY_LOW) // Low priority to prevent jumping to top
            .setShowWhen(false) // Don't show timestamp
        
        contentText?.let {
            builder.setContentText(it)
        }
        
        return builder.build()
    }

    private fun updateLocationServiceNotification(contentText: String) {
        val notification = createLocationServiceNotification(contentText)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun observeActivityAndSpeed() {
        activityNotificationJob?.cancel()
        activityNotificationJob = serviceScope.launch(Dispatchers.Main) {
            try {
                combine(
                    FusionManager.finalLabel,
                    SpeedBus.speedKmh
                ) { activityLabel, speedKmh ->
                    Pair(activityLabel, speedKmh)
                }.collectLatest { (activityLabel, speedKmh) ->
                    val activityText = getActivityLabelText(activityLabel)
                    val contentText = if (activityText != null && speedKmh > 0) {
                        "$activityText | ${String.format("%.1f", speedKmh)} km/h"
                    } else activityText
                        ?:
                        ""
                    updateLocationServiceNotification(contentText)
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) {
                    Logger.info(message = "Activity notification observation cancelled")
                } else {
                    Logger.error(
                        message = "Failed to observe activity and speed",
                        throwable = e
                    )
                }
            }
        }
    }

    private fun getActivityLabelText(activityLabel: ActivityLabel): String? {
        return when (activityLabel) {
            ActivityLabel.DRIVING -> getString(R.string.activity_driving)
            ActivityLabel.WALKING -> getString(R.string.activity_walking)
            ActivityLabel.BICYCLE -> getString(R.string.activity_bicycle)
            ActivityLabel.IDLE,
            ActivityLabel.UNKNOWN -> null
        }
    }

    private fun handleAppStateChange(visible: Boolean) {
        if (visible) {
            Logger.info(message = "App became visible")
        } else {
            Logger.info(message = "App went to background")
            observeNewJoinRequest()
            observeDeleteSpaceEvent()
            observeRemoveMemberEvent()
            observeForceLogoutEvent()
        }
    }

    private fun observeNewJoinRequest() {
        serviceScope.launch {
            try {
                socketManager.newJoinRequest.collect { newJoinRequest ->
                    newJoinRequest?.let {
                        notifyNewJoinRequest(it.username ?: "null", it.userId ?: 0)
                        Logger.info(message = "New join request received from ${it.username}")
                    }
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) {
                    Logger.info(message = "New join request observation cancelled")
                } else {
                    Logger.error(
                        message = "Failed to observe new join request",
                        throwable = e
                    )
                    ServiceError.SocketError(
                        message = "Failed to observe new join request",
                        cause = e
                    ).logError()
                }
            }
        }
    }

    private fun observeDeleteSpaceEvent() {
        serviceScope.launch {
            try {
                socketManager.deleteSpaceResponse.collect { deleteSpace ->
                    deleteSpace?.let {
                        Logger.info(message = "Space deleted, stopping service")
                        secureStorage.saveSpaceId(-1)
                        stopSelf()
                    }
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) {
                    Logger.info(message = "Delete space event observation cancelled")
                } else {
                    Logger.error(
                        message = "Failed to observe delete space event",
                        throwable = e
                    )
                    ServiceError.SocketError(
                        message = "Failed to observe delete space event",
                        cause = e
                    ).logError()
                }
            }
        }
    }

    private fun observeRemoveMemberEvent() {
        serviceScope.launch {
            try {
                socketManager.removeMemberResponse.collect { removeMember ->
                    if(removeMember?.userId == secureStorage.getUserId()) {
                        Logger.info(message = "User removed from space, stopping service")
                        secureStorage.saveSpaceId(-1)
                        stopSelf()
                    }
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) {
                    Logger.info(message = "Remove member event observation cancelled")
                } else {
                    Logger.error(
                        message = "Failed to observe remove member event",
                        throwable = e
                    )
                    ServiceError.SocketError(
                        message = "Failed to observe remove member event",
                        cause = e
                    ).logError()
                }
            }
        }
    }

    private fun observeForceLogoutEvent() {
        serviceScope.launch {
            try {
                socketManager.forceLogoutEvent.collect { forceLogoutEvent ->
                    forceLogoutEvent?.let {
                        Logger.info(message = "Force logout received, stopping service. Reason: ${it.reason}")
                        secureStorage.saveSpaceId(-1)
                        // Optionally, you can show a notification or log different messages based on reason
                        stopSelf()
                    }
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) {
                    Logger.info(message = "Force logout event observation cancelled")
                } else {
                    Logger.error(
                        message = "Failed to observe force logout event",
                        throwable = e
                    )
                    ServiceError.SocketError(
                        message = "Failed to observe force logout event",
                        cause = e
                    ).logError()
                }
            }
        }
    }

    private fun notifyNewJoinRequest(username: String, userId: Int) {
        try {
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
            Logger.info(message = "Join request notification sent for user: $username")
        } catch (e: Exception) {
            Logger.error(
                message = "Failed to send join request notification",
                throwable = e
            )
            ServiceError.UnknownError(
                message = "Failed to send join request notification",
                cause = e
            ).logError()
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level == ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            try {
                socketManager.ensureSocketInitialized()
                Logger.info(message = "Socket reinitialized during memory pressure")
            } catch (e: Exception) {
                Logger.error(
                    message = "Failed to reinitialize socket during memory pressure",
                    throwable = e
                )
                ServiceError.SocketError(
                    message = "Failed to reinitialize socket during memory pressure",
                    cause = e
                ).logError()
            }
        }
    }

    private fun setupActivityRecognition() {
        try {
            val client = ActivityRecognition.getClient(this)
            
            // Check Google Play Services availability
            val gmsStatus = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(this)
            if (gmsStatus != ConnectionResult.SUCCESS) {
                Logger.warning(message = "Google Play Services not available: ${GoogleApiAvailability.getInstance().getErrorString(gmsStatus)}")
                return
            }

            val pendingIntent = getActivityRecognitionPendingIntent()
            activityRecognitionPendingIntent = pendingIntent

            client.requestActivityTransitionUpdates(
                ActivityTransitionsUtil.getActivityTransitionRequest(),
                pendingIntent
            ).addOnSuccessListener {
                Logger.info(message = "Activity Recognition transition updates requested successfully")
            }.addOnFailureListener { e ->
                Logger.error(
                    message = "Failed to request Activity Recognition transition updates",
                    throwable = e
                )
                // Fallback: use continuous activity updates
                try {
                    client.requestActivityUpdates(
                        5000,
                        pendingIntent
                    ).addOnSuccessListener {
                        Logger.info(message = "Activity Recognition continuous updates requested successfully (fallback)")
                    }.addOnFailureListener { fallbackError ->
                        Logger.error(
                            message = "Failed to request Activity Recognition continuous updates (fallback)",
                            throwable = fallbackError
                        )
                    }
                } catch (se: SecurityException) {
                    Logger.error(
                        message = "Security exception in Activity Recognition fallback",
                        throwable = se
                    )
                }
            }
        } catch (se: SecurityException) {
            Logger.error(
                message = "Security exception in Activity Recognition setup",
                throwable = se
            )
            ServiceError.PermissionError(
                message = "Security exception in Activity Recognition setup",
                cause = se
            ).logError()
        } catch (e: Exception) {
            Logger.error(
                message = "Failed to setup Activity Recognition",
                throwable = e
            )
            ServiceError.UnknownError(
                message = "Failed to setup Activity Recognition",
                cause = e
            ).logError()
        }
    }

    private fun getActivityRecognitionPendingIntent(): PendingIntent {
        val intent = Intent(this, ActivityTransitionReceiver::class.java)
            .setAction("action.TRANSITIONS_DATA")
        
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or (
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_MUTABLE
            } else {
                0
            }
        )
        
        return PendingIntent.getBroadcast(
            this,
            REQUEST_CODE_INTENT_ACTIVITY_TRANSITION,
            intent,
            flags
        )
    }
}