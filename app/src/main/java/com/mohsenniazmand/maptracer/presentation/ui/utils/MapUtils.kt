package com.mohsenniazmand.maptracer.presentation.ui.utils

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
import com.mohsenniazmand.maptracer.util.Logger

fun calculatePolylineLength(encodedPolyline: String): Float {
    val points: List<LatLng> = try {
        PolyUtil.decode(encodedPolyline)
    } catch (e: Exception) {
        Logger.error(tag = "MapUtils", message = "Failed to decode polyline for distance calculation: ${e.message}", throwable = e)
        emptyList()
    }

    if (points.size < 2) {
        return 0f
    }

    var totalDistance = 0f

    for (i in 0 until points.size - 1) {
        val startPoint = points[i]
        val endPoint = points[i + 1]

        val startLocation = android.location.Location("startPoint").apply {
            latitude = startPoint.latitude
            longitude = startPoint.longitude
        }

        val endLocation = android.location.Location("endPoint").apply {
            latitude = endPoint.latitude
            longitude = endPoint.longitude
        }

        totalDistance += startLocation.distanceTo(endLocation)
    }

    return totalDistance
}

fun convertTimestampToString(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val format = java.text.SimpleDateFormat("MM-dd HH:mm", java.util.Locale.getDefault())
    return format.format(date)
}

fun isProfilePictureSame(newUrl: String, userId: Int, profilePictureUrls: Map<Int, String>): Boolean {
    val currentUrl = profilePictureUrls[userId]
    return currentUrl == newUrl
}
