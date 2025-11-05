package com.mohsenniazmand.maptracer.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.model.LatLng
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.model.MovementSession
import com.mohsenniazmand.maptracer.util.SessionUtils

@Composable
fun SessionInfoCard(
    session: MovementSession,
    polylinePoints: List<LatLng>,
    currentSessionIndex: Int,
    sessionsCount: Int,
    onPreviousSession: () -> Unit,
    onNextSession: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val distance = SessionUtils.calculatePolylineDistance(polylinePoints)
    val duration = if (session.endTime != null) {
        (session.endTime - session.startTime) / 1000.0 // seconds
    } else {
        (System.currentTimeMillis() - session.startTime) / 1000.0 // seconds
    }
    val averageSpeed = if (duration > 0) {
        (distance / 1000.0) / (duration / 3600.0) // km/h
    } else {
        0.0
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.95f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header: Session number in center
            Text(
                text = stringResource(R.string.session) + " ${if (currentSessionIndex >= 0) currentSessionIndex + 1 else ""}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.Black,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Session info content
            Column(
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "${stringResource(R.string.start)}: ${SessionUtils.convertTimestampToString(session.startTime)}",
                    fontSize = 12.sp,
                    color = Color.Black
                )
                if (session.endTime != null) {
                    Text(
                        text = "${stringResource(R.string.end)}: ${SessionUtils.convertTimestampToString(session.endTime)}",
                        fontSize = 12.sp,
                        color = Color.Black
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${stringResource(R.string.distance)}: ${String.format("%.2f", distance / 1000.0)} ${stringResource(R.string.km)}",
                    fontSize = 12.sp,
                    color = Color.Black
                )
                if (duration > 0) {
                    val durationText = if (duration < 60) {
                        "${duration.toInt()}s"
                    } else if (duration < 3600) {
                        "${(duration / 60).toInt()}m ${(duration % 60).toInt()}s"
                    } else {
                        "${(duration / 3600).toInt()}h ${((duration % 3600) / 60).toInt()}m"
                    }
                    Text(
                        text = "${stringResource(R.string.duration)}: $durationText",
                        fontSize = 12.sp,
                        color = Color.Black
                    )
                    Text(
                        text = "${stringResource(R.string.avg_speed)}: ${String.format("%.2f", averageSpeed)} ${stringResource(R.string.km_h)}",
                        fontSize = 12.sp,
                        color = Color.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer: Navigation buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Previous session button
                Button(
                    onClick = onPreviousSession,
                    enabled = currentSessionIndex > 0
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.previous_session),
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Close button (center)
                OutlinedButton(
                    onClick = onClose,
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.close)
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close_icon),
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Next session button
                Button(
                    onClick = onNextSession,
                    enabled = currentSessionIndex >= 0 && currentSessionIndex < sessionsCount - 1
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowForward,
                        contentDescription = stringResource(R.string.next_session),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

