package com.example.eaglemap.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.location.Criteria
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.eaglemap.MainActivity
import com.example.eaglemap.R
import com.example.eaglemap.data.CHANNEL_ID
import com.example.eaglemap.data.TAG
class LocationService : Service(), LocationListener {
  private var coordinates : String=""
    private lateinit var notification : NotificationCompat.Builder

    companion object {

        private const val minTimeLocationUpdateInMillisecond = 5000L
        private const val minDistanceLocationUpdateInMeter = 1F
    }

    override fun onCreate() {
        notificationService()
        super.onCreate()
    }



    private fun createNotificationChannel() {
         val notificationManager = this@LocationService.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = notificationManager?.getNotificationChannel(CHANNEL_ID)
            if (notificationChannel == null) {
                notificationManager?.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID, TAG, NotificationManager.IMPORTANCE_HIGH
                    )
                )
            }
        }
    }
    /**
     * The Notification is mandatory for background services
     * */
    private fun notificationService() {
         val intent = Intent(applicationContext, MainActivity::class.java)
         val activity: PendingIntent = PendingIntent.getActivity(applicationContext, 0, intent, PendingIntent.FLAG_MUTABLE)
        createNotificationChannel()
        notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID).apply {
            setContentTitle("Eagle Service")
            setOngoing(true)
            .addAction(1,"open app", activity)
            setSmallIcon(R.drawable.eagle_ic)
        }
        ServiceCompat.startForeground(
            this@LocationService, 1, notification.build(),
           if(Build.VERSION.SDK_INT>Build.VERSION_CODES.Q) ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION else 0
        )
    }

    /**
     * Main process for the service - find the background location and print it with Toast Message
     * */
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!checkIfLocationPermissionIsGrande()) return START_NOT_STICKY

        val locationManager = getSystemService(LOCATION_SERVICE) as LocationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            findTheLocationForSdkBiggerThan30(locationManager = locationManager)
        } else {
            findTheLocationForSdkLowerThan31(locationManager = locationManager)
        }
        return START_REDELIVER_INTENT
    }

    private fun findTheLocationForSdkBiggerThan30(locationManager: LocationManager) {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return
        }
        locationManager.requestLocationUpdates(
            LocationManager.FUSED_PROVIDER,
            minTimeLocationUpdateInMillisecond,
            minDistanceLocationUpdateInMeter,
            this@LocationService
        )
    }

    private fun findTheLocationForSdkLowerThan31(locationManager: LocationManager) {
        /**
         * this code is deprecated from the SDK 34 but we need it for lower than SDK 34
         * */
        Criteria().apply {
            accuracy = Criteria.ACCURACY_COARSE
            powerRequirement =
                Criteria.POWER_LOW

            val provider = locationManager.getBestProvider(
                this,
                false
            )
            if (provider != null) {
                if (ActivityCompat.checkSelfPermission(
                        this@LocationService,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                        this@LocationService,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    return
                }
                locationManager.requestLocationUpdates(
                    provider,
                    minTimeLocationUpdateInMillisecond,
                    minDistanceLocationUpdateInMeter,
                    this@LocationService
                )
            }
        }
    }

    /**
     * Mandatory override when extend the Service()
     * */
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    /**
     * Call back to get the update coordination
     * */
    override fun onLocationChanged(location: Location) {
        coordinates="${location.latitude} and ${location.longitude}"
//        Toast.makeText(
//            this,
//            "${location.latitude} and ${location.longitude}",
//            Toast.LENGTH_LONG
//        ).show()
    }

    private fun checkIfLocationPermissionIsGrande() = ActivityCompat.checkSelfPermission(
        this,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
        this,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
}