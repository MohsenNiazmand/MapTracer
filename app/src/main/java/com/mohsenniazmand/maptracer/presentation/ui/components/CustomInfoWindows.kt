package com.mohsenniazmand.maptracer.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.maps.android.PolyUtil
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.model.ReceivedLocationResponse
import com.mohsenniazmand.maptracer.data.model.User
import com.mohsenniazmand.maptracer.util.Logger
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun CustomInfoWindowForCurrentUser(user: User) {
    val time = user.lastLocation?.timestamp?.let { convertTimestampToString(it) } ?: ""
    val speedKmh = (user.averageSpeed ?: 0.0).roundToInt()

    val encodedPolyline = user.points ?: ""
    val distanceInMeters = calculatePolylineLength(encodedPolyline)
    val distanceInKm = distanceInMeters / 1000f

    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Black.copy(alpha = 0.65f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.your_info),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))

            if(time.isEmpty() && speedKmh==0 && distanceInKm<=0.01){
                Text(
                    text = stringResource(R.string.nothing_recorded_yet),
                    fontSize = 14.sp,
                    color = Color.LightGray
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (time.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.last_update) + ": $time",
                    fontSize = 14.sp,
                    color = Color.LightGray
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            if (speedKmh != 0) {
                Text(
                    text = stringResource(R.string.avg_speed) + ": $speedKmh " + stringResource(
                        R.string.km_h
                    ),
                    fontSize = 14.sp,
                    color = Color.LightGray
                )
            }

            if (distanceInKm > 0.01) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.distance_traveled) + ": ${
                        "%.1f".format(
                            distanceInKm
                        )
                    } " + stringResource(R.string.km),
                    fontSize = 14.sp,
                    color = Color.LightGray
                )
            }
        }
    }
}

@Composable
fun CustomInfoWindow(update: ReceivedLocationResponse) {
    val time = convertTimestampToString(update.timestamp ?: 0)
    val speedKmh = (update.averageSpeed ?: 0.0).roundToInt()

    val encodedPolyline = update.points ?: ""
    val distanceInMeters = calculatePolylineLength(encodedPolyline)
    val distanceInKm = distanceInMeters / 1000f

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Black.copy(alpha = 0.65f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = (update.userName ?: "")
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.last_update) + ": $time",
                fontSize = 14.sp,
                color = Color.LightGray
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (speedKmh != 0) {
                Text(
                    text = stringResource(R.string.avg_speed) + ": $speedKmh " + stringResource(
                        R.string.km_h
                    ),
                    fontSize = 14.sp,
                    color = Color.LightGray
                )
            }

            if (distanceInKm > 0.01) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.distance_traveled) + ": ${
                        "%.1f".format(
                            distanceInKm
                        )
                    } " + stringResource(R.string.km),
                    fontSize = 14.sp,
                    color = Color.LightGray
                )
            }
        }
    }
}

private fun convertTimestampToString(timestamp: Long): String {
    val date = Date(timestamp)
    val format = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
    return format.format(date)
}

private fun calculatePolylineLength(encodedPolyline: String): Float {
    val points: List<com.google.android.gms.maps.model.LatLng> = try {
        PolyUtil.decode(encodedPolyline)
    } catch (e: Exception) {
        Logger.error(tag = "CustomInfoWindows", message = "Failed to decode polyline for distance calculation: ${e.message}", throwable = e)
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
