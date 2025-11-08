package com.mohsenniazmand.maptracer.util

import android.location.Location
import com.google.android.gms.maps.model.LatLng
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object SessionUtils {
    /**
     * Converts timestamp to formatted string based on user's timezone
     * @param timestamp timestamp in milliseconds
     * @return formatted string in "MM-dd HH:mm" format in user's local timezone
     */
    fun convertTimestampToString(timestamp: Long): String {
        val date = Date(timestamp)
        val format = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).apply {
            timeZone = TimeZone.getDefault() // استفاده از timezone کاربر
        }
        return format.format(date)
    }

    /**
     * Calculates total distance of a polyline from list of points
     * @param points list of LatLng points
     * @return total distance in meters
     */
    fun calculatePolylineDistance(points: List<LatLng>): Float {
        if (points.size < 2) {
            return 0f
        }

        var totalDistance = 0f
        for (i in 0 until points.size - 1) {
            val startLocation = Location("startPoint").apply {
                latitude = points[i].latitude
                longitude = points[i].longitude
            }
            val endLocation = Location("endPoint").apply {
                latitude = points[i + 1].latitude
                longitude = points[i + 1].longitude
            }
            totalDistance += startLocation.distanceTo(endLocation)
        }

        return totalDistance
    }

    /**
     * Calculates total distance of a polyline from encoded polyline string
     * @param encodedPolyline encoded polyline string
     * @return total distance in meters
     */
    fun calculatePolylineLength(encodedPolyline: String): Float {
        val points: List<LatLng> = try {
            com.google.maps.android.PolyUtil.decode(encodedPolyline)
        } catch (e: Exception) {
            Logger.error(
                tag = "SessionUtils",
                message = "Failed to decode polyline for distance calculation: ${e.message}",
                throwable = e
            )
            emptyList()
        }

        return calculatePolylineDistance(points)
    }
}

