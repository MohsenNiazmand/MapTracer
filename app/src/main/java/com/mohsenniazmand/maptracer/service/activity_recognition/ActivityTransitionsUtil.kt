package com.mohsenniazmand.maptracer.service.activity_recognition

import com.google.android.gms.location.ActivityTransition
import com.google.android.gms.location.ActivityTransitionRequest
import com.google.android.gms.location.DetectedActivity

object ActivityTransitionsUtil {

    fun getActivityTransitionRequest(): ActivityTransitionRequest {
        val transitions: MutableList<ActivityTransition> = mutableListOf()

        fun addActivityTransitions(activityType: Int) {
            transitions += ActivityTransition.Builder()
                .setActivityType(activityType)
                .setActivityTransition(ActivityTransition.ACTIVITY_TRANSITION_ENTER)
                .build()
            transitions += ActivityTransition.Builder()
                .setActivityType(activityType)
                .setActivityTransition(ActivityTransition.ACTIVITY_TRANSITION_EXIT)
                .build()
        }

        addActivityTransitions(DetectedActivity.STILL)
        addActivityTransitions(DetectedActivity.WALKING)
        addActivityTransitions(DetectedActivity.RUNNING)
        addActivityTransitions(DetectedActivity.IN_VEHICLE)
        addActivityTransitions(DetectedActivity.ON_BICYCLE)
        addActivityTransitions(DetectedActivity.ON_FOOT)
        addActivityTransitions(DetectedActivity.TILTING)
        addActivityTransitions(DetectedActivity.UNKNOWN)

        return ActivityTransitionRequest(transitions)
    }
}


