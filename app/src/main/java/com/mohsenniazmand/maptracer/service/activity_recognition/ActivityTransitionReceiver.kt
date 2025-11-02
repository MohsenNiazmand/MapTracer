package com.mohsenniazmand.maptracer.service.activity_recognition

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.android.gms.location.ActivityRecognitionResult
import com.google.android.gms.location.ActivityTransitionResult
import com.google.android.gms.location.DetectedActivity

class ActivityTransitionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (ActivityTransitionResult.hasResult(intent)) {
            val result = ActivityTransitionResult.extractResult(intent) ?: return
            result.transitionEvents.forEach { event ->
                val activity = when (event.activityType) {
                    DetectedActivity.STILL -> "STILL"
                    DetectedActivity.WALKING -> "WALKING"
                    DetectedActivity.RUNNING -> "RUNNING"
                    DetectedActivity.IN_VEHICLE -> "IN_VEHICLE"
                    DetectedActivity.ON_BICYCLE -> "ON_BICYCLE"
                    DetectedActivity.ON_FOOT -> "ON_FOOT"
                    DetectedActivity.TILTING -> "TILTING"
                    else -> "UNKNOWN"
                }
                val label = ActivityMapper.map(activity)
                FusionManager.onActivity(System.currentTimeMillis(), label)
            }
            return
        }

        if (ActivityRecognitionResult.hasResult(intent)) {
            val res = ActivityRecognitionResult.extractResult(intent) ?: return
            val probable = res.mostProbableActivity
            val activity = when (probable.type) {
                DetectedActivity.STILL -> "STILL"
                DetectedActivity.WALKING -> "WALKING"
                DetectedActivity.RUNNING -> "RUNNING"
                DetectedActivity.IN_VEHICLE -> "IN_VEHICLE"
                DetectedActivity.ON_BICYCLE -> "ON_BICYCLE"
                DetectedActivity.ON_FOOT -> "ON_FOOT"
                DetectedActivity.TILTING -> "TILTING"
                else -> "UNKNOWN"
            }
            val label = ActivityMapper.map(activity)
            FusionManager.onActivity(System.currentTimeMillis(), label)
        }
    }
}


