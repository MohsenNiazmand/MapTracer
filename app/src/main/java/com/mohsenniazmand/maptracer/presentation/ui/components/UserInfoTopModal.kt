package com.mohsenniazmand.maptracer.presentation.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.accompanist.placeholder.PlaceholderHighlight
import com.google.accompanist.placeholder.material.placeholder
import com.google.accompanist.placeholder.material.shimmer
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.model.MovementSession
import com.mohsenniazmand.maptracer.data.model.ReceivedLocationResponse
import com.mohsenniazmand.maptracer.data.model.User
import com.mohsenniazmand.maptracer.presentation.ui.theme.softBlue
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel
import com.mohsenniazmand.maptracer.util.ResultBody
import com.mohsenniazmand.maptracer.util.SessionUtils
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun UserInfoTopModal(
    user: User? = null,
    socketData: ReceivedLocationResponse? = null,
    spaceViewModel: SpaceViewModel,
    selectedSession: MovementSession? = null,
    onDismiss: () -> Unit = {},
    onSessionSelected: (MovementSession) -> Unit = {}
) {
    // Determine which data source to use
    val userName: String? = user?.username ?: socketData?.userName
    val userId: Int? = user?.id ?: socketData?.userId
    val time = if (user != null) {
        user.lastLocation?.timestamp?.let { SessionUtils.convertTimestampToString(it) } ?: ""
    } else {
        socketData?.timestamp?.let { SessionUtils.convertTimestampToString(it) } ?: ""
    }
    val speedKmh = if (user != null) {
        (user.lastLocation?.currentSpeed ?: 0.0).roundToInt()
    } else {
        ((socketData?.currentSpeed ?: socketData?.lastLocation?.currentSpeed) ?: 0.0).roundToInt()
    }
    val isCurrentUser = user != null

    // Get sessions state
    val mySessionsState by spaceViewModel.mySessionsState.collectAsState()
    val userSessionsState by spaceViewModel.userSessionsState.collectAsState()

    val sessionsState = if (isCurrentUser) mySessionsState else userSessionsState
    val sessions = when (sessionsState) {
        is ResultBody.Success -> sessionsState.data.sessions
        else -> emptyList()
    }

    // Load sessions when modal opens
    LaunchedEffect(userId) {
        if (userId != null) {
            if (isCurrentUser) {
                spaceViewModel.getMySessions()
            } else {
                spaceViewModel.getUserSessions(userId)
            }
        }
    }

    BackHandler(onBack = onDismiss)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .clickable(onClick = onDismiss)
        ) {
            AnimatedVisibility(
                visible = true,
                enter = slideInVertically(
                    initialOffsetY = { -it },
                    animationSpec = tween(durationMillis = 300)
                ),
                exit = slideOutVertically(
                    targetOffsetY = { -it },
                    animationSpec = tween(durationMillis = 300)
                )
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .align(Alignment.TopStart)
                        .clickable(enabled = false, onClick = {}), // Prevent click through
                    shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Drag handle indicator at top
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(4.dp)
                                    .background(
                                        Color.Black.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(2.dp)
                                    )
                            )
                        }

                        // Header: Title and Load Sessions Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Title - show username for other users, "Your Info" for current user
                            Text(
                                text = if (isCurrentUser) {
                                    stringResource(R.string.your_info)
                                } else {
                                    (userName ?: "")
                                        .replaceFirstChar {
                                            if (it.isLowerCase()) it.titlecase(
                                                Locale.getDefault()
                                            ) else it.toString()
                                        }
                                },
                                style = MaterialTheme.typography.titleLarge,
                            )

                            // Load Sessions Button
                            IconButton(
                                onClick = {
                                    if (userId != null) {
                                        if (isCurrentUser) {
                                            spaceViewModel.getMySessions()
                                        } else {
                                            spaceViewModel.getUserSessions(userId)
                                        }
                                    }
                                }
                            ) {
                                // Show download icon if sessions list is empty, sync icon if it has items
                                Image(
                                    painter = painterResource(
                                        id = if (sessions.isEmpty()) {
                                            R.drawable.download
                                        } else {
                                            R.drawable.sync
                                        }
                                    ),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        // Last update time
                        if (time.isNotEmpty()) {
                            InfoText(stringResource(R.string.last_update), time)

                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        // Current Speed
                        if (speedKmh > 0) {
                            Text(
                                text = stringResource(R.string.avg_speed) + ": $speedKmh " + stringResource(
                                    R.string.km_h
                                ),
                                fontSize = 14.sp,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Sessions List
                        when (sessionsState) {
                            is ResultBody.Loading -> {
                                ShimmerSessionsGrid()
                            }

                            is ResultBody.Success -> {
                                if (sessions.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.no_sessions_found),
                                        fontSize = 14.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(vertical = 16.dp)
                                    )
                                } else {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(6),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp),
                                        contentPadding = PaddingValues(8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        itemsIndexed(sessions) { index, session ->
                                            SessionItem(
                                                sessionNumber = index + 1,
                                                isSelected = session.id == selectedSession?.id,
                                                onClick = {
                                                    onSessionSelected(session)
                                                    // Modal will be closed by onSessionSelected callback in MapScreen
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            is ResultBody.Error -> {
                                Text(
                                    text = stringResource(
                                        R.string.error_loading_sessions,
                                        sessionsState.message
                                    ),
                                    fontSize = 14.sp,
                                    color = Color.Red,
                                    modifier = Modifier.padding(vertical = 16.dp)
                                )
                            }

                            else -> {}
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SessionItem(
    sessionNumber: Int,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                softBlue
            } else {
                Color.LightGray.copy(alpha = 0.2f)
            }
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = sessionNumber.toString(),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
    }
}


@Composable
fun ShimmerSessionsGrid() {
    val shimmerItems = List(20) { it } // 20 placeholder items

    LazyVerticalGrid(
        columns = GridCells.Fixed(6),
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(shimmerItems) { _ ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .placeholder(
                        visible = true,
                        highlight = PlaceholderHighlight.shimmer(),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                    )
            )
        }
    }
}