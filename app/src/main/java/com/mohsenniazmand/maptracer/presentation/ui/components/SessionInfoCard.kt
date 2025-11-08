package com.mohsenniazmand.maptracer.presentation.ui.components

import android.annotation.SuppressLint
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.LatLng
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.model.MovementSession
import com.mohsenniazmand.maptracer.presentation.ui.theme.MapTracerTheme
import com.mohsenniazmand.maptracer.presentation.ui.theme.darkAccent
import com.mohsenniazmand.maptracer.presentation.ui.theme.neutral50
import com.mohsenniazmand.maptracer.util.SessionUtils
import kotlin.math.abs

@SuppressLint("DefaultLocale")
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
        (session.endTime - session.startTime) / 1000.0
    } else {
        (System.currentTimeMillis() - session.startTime) / 1000.0
    }
    val averageSpeed = if (duration > 0) {
        (distance / 1000.0) / (duration / 3600.0)
    } else 0.0
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val swipeThresholdPx = with(density) { 80.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(currentSessionIndex, sessionsCount, isRtl) {
                detectHorizontalDragGestures { _, dragAmount ->
                    if (abs(dragAmount) > swipeThresholdPx / 10) {
                        // Handle swipe gestures respecting layout direction
                        val shouldGoNext = if (isRtl) dragAmount > 0 else dragAmount < 0
                        val shouldGoPrevious = if (isRtl) dragAmount < 0 else dragAmount > 0

                        if (shouldGoNext) {
                            if (currentSessionIndex < sessionsCount - 1) onNextSession()
                        } else if (shouldGoPrevious) {
                            if (currentSessionIndex > 0) onPreviousSession()
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(horizontal = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.95f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 16.dp, horizontal = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // ---- Session Title (Centered) ----
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${stringResource(R.string.session)} ${currentSessionIndex + 1}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.Black,
                        textAlign = TextAlign.Center
                    )
                }



                Spacer(modifier = Modifier.height(8.dp))

                Row (

                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Column(Modifier.weight(1.5f)) {
                        // ---- Start ----
                        InfoText(
                            label = stringResource(R.string.start),
                            value = SessionUtils.convertTimestampToString(session.startTime)
                        )

                        // ---- End ----
                        if (session.endTime != null) {
                            InfoText(
                                label = stringResource(R.string.end),
                                value = SessionUtils.convertTimestampToString(session.endTime)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // ---- Distance ----
                        InfoText(
                            label = stringResource(R.string.distance),
                            value = String.format("%.2f", distance / 1000.0) + " " + stringResource(R.string.km)
                        )

                        // ---- Duration & Avg Speed ----
                        if (duration > 0) {
                            val durationText = when {
                                duration < 60 -> "${duration.toInt()}s"
                                duration < 3600 -> "${(duration / 60).toInt()}m ${(duration % 60).toInt()}s"
                                else -> "${(duration / 3600).toInt()}h ${((duration % 3600) / 60).toInt()}m"
                            }

                            InfoText(
                                label = stringResource(R.string.duration),
                                value = durationText
                            )

                            InfoText(
                                label = stringResource(R.string.avg_speed),
                                value = String.format("%.2f", averageSpeed) + " " + stringResource(R.string.km_h)
                            )
                    }
                }



                    val iconRes = getMovementIconRes(averageSpeed)
                    Box(
                        modifier = Modifier
                            .size(72.dp) // overall container size
                            .background(
                                color = neutral50, // light gray
                                shape = RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = "Movement Type",
                            tint = Color.Unspecified, // keeps original icon colors
                            modifier = Modifier.size(48.dp)
                        )
                    }

                }
            }
        }

        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-24).dp, y = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.close),
                modifier = Modifier.size(24.dp),
                tint = Color.Black,
            )
        }

        // ---- Navigation Buttons ----
        Button(
            onClick = onPreviousSession,
            enabled = currentSessionIndex > 0,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(darkAccent),
            contentPadding = PaddingValues(0.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x =  (-5).dp)
                .size(48.dp)
        ) {
            Icon(
                imageVector = if (isRtl) Icons.Rounded.ArrowForward else Icons.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.previous_session),
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        Button(
            onClick = onNextSession,
            enabled = currentSessionIndex < sessionsCount - 1,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(darkAccent),
            contentPadding = PaddingValues(0.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x =  (5).dp)
                .size(48.dp)
        ) {
            Icon(
                imageVector = if (isRtl) Icons.Rounded.ArrowBack else Icons.Rounded.ArrowForward,
                contentDescription = stringResource(R.string.next_session),
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@DrawableRes
fun getMovementIconRes(averageSpeed: Double): Int {
    return when {
        averageSpeed < 1 -> R.drawable.walking          // almost stationary or slow walking
        averageSpeed < 6 -> R.drawable.walking          // normal walking
        averageSpeed < 12 -> R.drawable.running         // running
        averageSpeed < 30 -> R.drawable.bicycle         // cycling
        averageSpeed < 130 -> R.drawable.driving        // normal driving
        averageSpeed < 300 -> R.drawable.fast_driving   // high-speed driving (train or highway)
        else -> R.drawable.flying                       // airplane
    }
}



@Preview(showBackground = true)
@Composable
fun SessionInfoCardPreview() {
    val dummySession = MovementSession(
        id = "1",
        startTime = System.currentTimeMillis() - (1000000),
        endTime = System.currentTimeMillis(),
        points = "gfaq@_@_@{CaD_A_Ay@_@a@",
    )

    val dummyPolylinePoints = listOf(
        LatLng(35.699717, 51.337724),
        LatLng(35.699000, 51.340000),
        LatLng(35.700000, 51.342000)
    )

    val currentSessionIndex = 1
    val sessionsCount = 5

    MapTracerTheme {
        SessionInfoCard(
            session = dummySession,
            polylinePoints = dummyPolylinePoints,
            currentSessionIndex = currentSessionIndex,
            sessionsCount = sessionsCount,
            onPreviousSession = { /* No-op for preview */ },
            onNextSession = { /* No-op for preview */ },
            onClose = { /* No-op for preview */ }
        )
    }
}