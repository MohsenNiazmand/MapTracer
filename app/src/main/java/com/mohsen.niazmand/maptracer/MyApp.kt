package com.mohsen.niazmand.maptracer

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.media.RingtoneManager
import android.os.Build
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ProcessLifecycleOwner
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MyApp : Application(), DefaultLifecycleObserver {
    companion object {
        val appVisibility = MutableLiveData<Boolean>()
        const val CHANNEL_ID_LOCATION_SERVICE = "LocationServiceChannel"
        const val CHANNEL_ID_JOIN_REQUEST = "JoinRequestChannel"
    }

    override fun onCreate() {
        super<Application>.onCreate()

        createNotificationChannels()

        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val locationServiceChannel = NotificationChannel(
                CHANNEL_ID_LOCATION_SERVICE,
                "Location Service Channel",
                NotificationManager.IMPORTANCE_HIGH
            )

            val joinRequestChannel = NotificationChannel(
                CHANNEL_ID_JOIN_REQUEST,
                "Join Request Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 100, 500)
                setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), null)
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(locationServiceChannel)
            manager.createNotificationChannel(joinRequestChannel)
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        // App goes to background
        appVisibility.postValue(false)
    }

    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        // App comes to foreground
        appVisibility.postValue(true)

    }
}