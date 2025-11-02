package com.mohsenniazmand.maptracer.service.activity_recognition

enum class ActivityLabel { IDLE, WALKING, BICYCLE, DRIVING, UNKNOWN }

object ActivityMapper {
    fun map(activityName: String): ActivityLabel = when (activityName.uppercase()) {
        "STILL" -> ActivityLabel.IDLE
        "WALKING", "RUNNING", "ON_FOOT" -> ActivityLabel.WALKING
        "ON_BICYCLE" -> ActivityLabel.BICYCLE
        "IN_VEHICLE" -> ActivityLabel.DRIVING
        else -> ActivityLabel.UNKNOWN
    }
}


