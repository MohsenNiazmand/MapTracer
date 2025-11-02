package com.mohsenniazmand.maptracer.service.activity_recognition

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object FusionManager {
    // Final fused label exposed to UI/Notification
    private val _finalLabel: MutableStateFlow<ActivityLabel> = MutableStateFlow(ActivityLabel.UNKNOWN)
    val finalLabel: StateFlow<ActivityLabel> = _finalLabel

    // Simple thresholds (seconds)
    private const val ENTER_DRIVING_SPEED_KMH: Double = 10.0
    private const val ENTER_DRIVING_WINDOW_SEC: Long = 20
    private const val EXIT_DRIVING_SPEED_KMH: Double = 5.0
    private const val EXIT_DRIVING_WINDOW_SEC: Long = 60

    private var lastSpeedKmh: Double = 0.0
    private var speedAboveSinceMs: Long? = null
    private var speedBelowSinceMs: Long? = null
    private var lastActivityLabel: ActivityLabel = ActivityLabel.UNKNOWN

    fun onSpeedKmh(nowMs: Long, speedKmh: Double) {
        lastSpeedKmh = speedKmh
        if (speedKmh >= ENTER_DRIVING_SPEED_KMH) {
            if (speedAboveSinceMs == null) speedAboveSinceMs = nowMs
            speedBelowSinceMs = null
        } else if (speedKmh <= EXIT_DRIVING_SPEED_KMH) {
            if (speedBelowSinceMs == null) speedBelowSinceMs = nowMs
            speedAboveSinceMs = null
        } else {
            // middle band resets timers
            speedAboveSinceMs = null
            speedBelowSinceMs = null
        }
        evaluate(nowMs)
    }

    fun onActivity(nowMs: Long, label: ActivityLabel) {
        lastActivityLabel = label
        evaluate(nowMs)
    }

    private fun evaluate(nowMs: Long) {
        val current = _finalLabel.value

        // Enter DRIVING early using speed window or strong IN_VEHICLE mapping
        val canEnterDrivingBySpeed = speedAboveSinceMs?.let { (nowMs - it) / 1000 >= ENTER_DRIVING_WINDOW_SEC } == true
        val activitySuggestsDriving = lastActivityLabel == ActivityLabel.DRIVING

        if (current != ActivityLabel.DRIVING) {
            if (canEnterDrivingBySpeed || activitySuggestsDriving) {
                _finalLabel.value = ActivityLabel.DRIVING
                return
            }
            // Otherwise follow activity for WALKING/BICYCLE/IDLE if not DRIVING
            if (lastActivityLabel == ActivityLabel.WALKING || lastActivityLabel == ActivityLabel.BICYCLE || lastActivityLabel == ActivityLabel.IDLE) {
                _finalLabel.value = lastActivityLabel
                return
            }
        } else {
            // Exit DRIVING only after long dwell at low speed and no IN_VEHICLE
            val shouldExitBySpeed = speedBelowSinceMs?.let { (nowMs - it) / 1000 >= EXIT_DRIVING_WINDOW_SEC } == true
            if (shouldExitBySpeed && lastActivityLabel != ActivityLabel.DRIVING) {
                // Prefer to go UNKNOWN first to avoid flapping; next activity update will set final
                _finalLabel.value = ActivityLabel.UNKNOWN
                return
            }
        }

        // Fallback when unknown: if very low speed, idle; if walking activity, walking
        if (current == ActivityLabel.UNKNOWN) {
            _finalLabel.value = when {
                lastActivityLabel == ActivityLabel.WALKING -> ActivityLabel.WALKING
                lastSpeedKmh <= 3.0 -> ActivityLabel.IDLE
                else -> ActivityLabel.UNKNOWN
            }
        }
    }
}


