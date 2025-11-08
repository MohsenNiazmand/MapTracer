package com.mohsenniazmand.maptracer.presentation.ui.pages

import android.annotation.SuppressLint
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.model.GetSessionsResponse
import com.mohsenniazmand.maptracer.data.model.PendingSession
import com.mohsenniazmand.maptracer.data.model.User
import com.mohsenniazmand.maptracer.di.PendingSessionDaoEntryPoint
import com.mohsenniazmand.maptracer.presentation.ui.components.SessionInfoCard
import com.mohsenniazmand.maptracer.presentation.ui.components.UserInfoTopModal
import com.mohsenniazmand.maptracer.presentation.ui.state.LocationState
import com.mohsenniazmand.maptracer.presentation.ui.theme.cyanAccent
import com.mohsenniazmand.maptracer.presentation.ui.utils.isProfilePictureSame
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.ImageCache
import com.mohsenniazmand.maptracer.util.Logger
import com.mohsenniazmand.maptracer.util.ResultBody
import com.mohsenniazmand.maptracer.util.getCurrentLocation
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("SuspiciousIndentation")
@Composable
fun MapScreen(
    spaceViewModel: SpaceViewModel,
    userViewModel: UserViewModel
) {
    val mContext = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val imageCache = remember { ImageCache.getInstance(mContext) }

    var locationState by remember { mutableStateOf<LocationState>(LocationState.Loading) }

    val azadiSquare = LatLng(35.699717, 51.337724)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(azadiSquare, 10f)
    }

    val locationUpdates by spaceViewModel.locationUpdates.collectAsState()
    val leaveSpaceStateSocket by spaceViewModel.leaveSpaceResponse.collectAsState()

    var selectedUserId by remember { mutableStateOf<Int?>(null) }
    var selectedSessionUserId by remember { mutableStateOf<Int?>(null) } // Track which user's sessions we're viewing
    var selectedSession by remember {
        mutableStateOf<com.mohsenniazmand.maptracer.data.model.MovementSession?>(
            null
        )
    }
    var polylinePoints by remember { mutableStateOf<List<LatLng>>(emptyList()) }
    var profilePictures by remember { mutableStateOf<Map<Int, Bitmap?>>(emptyMap()) }
    var profilePictureUrls by remember { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var retryCount by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var isGettingUser by remember { mutableStateOf(false) }
    var lastGetUserTime by remember { mutableLongStateOf(0L) }

    val currentUser by userViewModel.user.collectAsState()
    val spaceId by spaceViewModel.spaceId.collectAsState()
    var showPendingSessionsDialog by remember { mutableStateOf(false) }
    var pendingSessions by remember { mutableStateOf<List<PendingSession>>(emptyList()) }
    val clipboardManager = LocalClipboardManager.current

    // Get sessions for navigation - use appropriate state based on selected user
    val mySessionsState by spaceViewModel.mySessionsState.collectAsState()
    val userSessionsState by spaceViewModel.userSessionsState.collectAsState()
    
    // Determine which sessions to use based on selectedSessionUserId
    val isViewingCurrentUserSessions = selectedSessionUserId == userViewModel.userId || selectedSessionUserId == null
    
    val sessions = if (isViewingCurrentUserSessions) {
        when (mySessionsState) {
            is ResultBody.Success -> (mySessionsState as ResultBody.Success<GetSessionsResponse>).data?.sessions ?: emptyList()
            else -> emptyList()
        }
    } else {
        when (userSessionsState) {
            is ResultBody.Success -> (userSessionsState as ResultBody.Success<GetSessionsResponse>).data?.sessions ?: emptyList()
            else -> emptyList()
        }
    }

    // Find current session index
    val currentSessionIndex = selectedSession?.let { session ->
        sessions.indexOfFirst { it.id == session.id }
    } ?: -1

    // Handle polyline display and load sessions when a session is selected
    LaunchedEffect(selectedSession, selectedSessionUserId) {
        if (selectedSession != null) {
            // Load sessions if empty - use appropriate method based on selectedSessionUserId
            if (sessions.isEmpty()) {
                if (selectedSessionUserId == userViewModel.userId || selectedSessionUserId == null) {
                    spaceViewModel.getMySessions()
                } else {
                    selectedSessionUserId?.let { spaceViewModel.getUserSessions(it) }
                }
            }

            // Handle polyline display
            val session = selectedSession
            if (session?.points?.isNotEmpty() ?: false) {
                try {
                    val decodedPoints = com.google.maps.android.PolyUtil.decode(session.points)
                    polylinePoints = decodedPoints.map {
                        LatLng(it.latitude, it.longitude)
                    }

                    // Animate camera to show the polyline
                    if (decodedPoints.isNotEmpty()) {
                        val firstPoint = decodedPoints.first()
                        try {
                            cameraPositionState.animate(
                                update = CameraUpdateFactory.newCameraPosition(
                                    CameraPosition(
                                        LatLng(firstPoint.latitude, firstPoint.longitude),
                                        14f, 0f, 0f
                                    )
                                ), 1000
                            )
                        } catch (e: CancellationException) {
                            // Animation was cancelled (e.g., user switched sessions quickly)
                            // This is expected behavior, no need to log as error
                        } catch (e: Exception) {
                            Logger.error(
                                tag = "MapScreen",
                                message = "Failed to animate camera to session: ${e.message}",
                                throwable = e
                            )
                        }
                    }
                } catch (e: Exception) {
                    Logger.error(
                        tag = "MapScreen",
                        message = "Failed to decode session points: ${e.message}",
                        throwable = e
                    )
                    polylinePoints = emptyList()
                }
            } else {
                polylinePoints = emptyList()
            }
        }
    }

    // Load and cache profile pictures for other users with debounce
    LaunchedEffect(locationUpdates) {
        // Debounce: wait 500ms before processing to avoid excessive calls
        delay(500)
        val currentUserIds = locationUpdates.map { it.userId ?: 0 }.toSet()
        val newProfilePictures = profilePictures.toMutableMap()
        val newProfilePictureUrls = profilePictureUrls.toMutableMap()

        // Remove users who are no longer in location updates
        val usersToRemove = newProfilePictures.keys.filter { userId ->
            !currentUserIds.contains(userId)
        }
        usersToRemove.forEach { userId ->
            newProfilePictures.remove(userId)
            newProfilePictureUrls.remove(userId)
            retryCount = retryCount.toMutableMap().apply { remove(userId) }
        }

        // Process new users or users with updated profile pictures
        val usersToProcess = locationUpdates.filter { update ->
            update.userId != userViewModel.userId &&
                    !update.profilePicture.isNullOrEmpty()
        }.filter { update ->
            val userId = update.userId ?: 0
            val currentBitmap = newProfilePictures[userId]
            val currentProfilePictureUrl = update.profilePicture ?: ""

            // Check if user is new or profile picture has changed
            currentBitmap == null ||
                    (currentBitmap != null && !isProfilePictureSame(
                        currentProfilePictureUrl,
                        userId,
                        newProfilePictureUrls
                    ))
        }

        // Process users in batches to avoid overwhelming the system
        usersToProcess.chunked(3).forEach { batch ->
            batch.forEach { update ->
                val userId = update.userId ?: 0
                val currentRetryCount = retryCount[userId] ?: 0

                // Only load if retry count is less than 3
                if (currentRetryCount < 3) {
                    // Add delay for retries to avoid overwhelming the server
                    if (currentRetryCount > 0) {
                        delay(1000L * currentRetryCount) // 1s, 2s, 3s delays
                    }

                    try {
                        val bitmap = imageCache.getBitmap(update.profilePicture, 80)
                        newProfilePictures[userId] = bitmap
                        newProfilePictureUrls[userId] = update.profilePicture ?: ""
                        // Reset retry count on success
                        retryCount = retryCount.toMutableMap().apply { remove(userId) }
                    } catch (e: Exception) {
                        Logger.warning(
                            tag = "MapScreen",
                            message = "Failed to load profile picture for user $userId (attempt ${currentRetryCount + 1}): ${e.message}",
                            throwable = e
                        )
                        // Increment retry count on failure
                        retryCount = retryCount.toMutableMap().apply {
                            put(userId, currentRetryCount + 1)
                        }
                        newProfilePictures[userId] = null
                    }
                }
            }
            // Small delay between batches
            delay(100)
        }

        profilePictures = newProfilePictures
        profilePictureUrls = newProfilePictureUrls
    }

    // Remove user from location updates when they leave space
    LaunchedEffect(leaveSpaceStateSocket?.timestamp) {
        leaveSpaceStateSocket?.let {
            spaceViewModel.removeLocationUpdateByUserId(leaveSpaceStateSocket!!.userId ?: 0)
        }
    }

    // Clear profile pictures cache when space changes
    LaunchedEffect(spaceId) {
        if (spaceId == -1) {
            profilePictures = emptyMap()
            profilePictureUrls = emptyMap()
            retryCount = emptyMap()
        }
    }

    // Initialize socket connection and location service
    LaunchedEffect(Unit) {
        if (spaceViewModel.spaceId.value != -1) {
            spaceViewModel.connectSocket()
            spaceViewModel.getLocationsFromSocket()
            if (!spaceViewModel.isServiceRunning()) {
                spaceViewModel.startLocationService(mContext.applicationContext)
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                googleMapOptionsFactory = { GoogleMapOptions() },
                properties = MapProperties(isMyLocationEnabled = true),
                uiSettings = MapUiSettings(
                    myLocationButtonEnabled = false,
                    zoomControlsEnabled = false
                ),
                onMapLoaded = {
                    getCurrentLocation(mContext) { location ->
                        locationState = LocationState.Success(location.latitude, location.longitude)
                        coroutineScope.launch {
                            try {
                                cameraPositionState.animate(
                                    update = CameraUpdateFactory.newCameraPosition(
                                        CameraPosition(location, 14f, 0f, 0f)
                                    ), 2000
                                )
                            } catch (e: Exception) {
                                Logger.error(
                                    tag = "MapScreen",
                                    message = "Failed to animate camera to current location: ${e.message}",
                                    throwable = e
                                )
                            }
                        }
                    }
                },
                onMapClick = {
                    selectedUserId = null
                    selectedSession = null
                    selectedSessionUserId = null
                }
            ) {
                // Display markers for other users
                locationUpdates.forEach { update ->
                    if (update.userId != userViewModel.userId) {
                        val position = LatLng(
                            update.lastLocation?.latitude ?: 0.0,
                            update.lastLocation?.longitude ?: 0.0
                        )
                        val userBitmap = profilePictures[update.userId ?: 0]

                        Marker(
                            state = MarkerState(position = position),
                            icon = if (userBitmap != null) {
                                BitmapDescriptorFactory.fromBitmap(userBitmap)
                            } else {
                                BitmapDescriptorFactory.fromResource(R.drawable.gps)
                            },
                            onClick = {
                                selectedSession = null
                                selectedSessionUserId = null
                                selectedUserId = update.userId
                                false
                            }
                        )
                    }
                }

                // Display polyline for selected session
                if (polylinePoints.isNotEmpty()) {
                    Polyline(
                        points = polylinePoints,
                        color = cyanAccent,
                        width = 10f
                    )
                }
            }

            // Display session info card when a session is selected
            selectedSession?.let { session ->
                if (session.points.isNotEmpty() && polylinePoints.isNotEmpty()) {
                    SessionInfoCard(
                        session = session,
                        polylinePoints = polylinePoints,
                        currentSessionIndex = currentSessionIndex,
                        sessionsCount = sessions.size,
                        onPreviousSession = {
                            if (currentSessionIndex > 0) {
                                selectedSession = sessions[currentSessionIndex - 1]
                            }
                        },
                        onNextSession = {
                            if (currentSessionIndex >= 0 && currentSessionIndex < sessions.size - 1) {
                                selectedSession = sessions[currentSessionIndex + 1]
                            }
                        },
                        onClose = { 
                            selectedSession = null
                            selectedSessionUserId = null
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                            .fillMaxWidth()
                    )
                }
            }

            // Show UserInfoTopModal for selected user (outside GoogleMap)
            if (selectedUserId != null) {
                when (currentUser) {
                    is ResultBody.Success -> {
                        val user = (currentUser as ResultBody.Success<User?>).data
                        if (user?.id == selectedUserId) {
                            // Show current user's info
                            user?.let { userData ->
                                UserInfoTopModal(
                                    user = userData,
                                    socketData = null,
                                    spaceViewModel = spaceViewModel,
                                    selectedSession = selectedSession,
                                    onDismiss = {
                                        selectedUserId = null
                                        // Don't clear selectedSession here - keep it for session info card
                                    },
                                    onSessionSelected = { session ->
                                        selectedSession = session
                                        selectedSessionUserId = userViewModel.userId // Track that we're viewing current user's sessions
                                        selectedUserId = null // Close modal after session selection
                                    }
                                )
                            }
                        } else {
                            // Show other user's info from socket data
                            val selectedUpdate =
                                locationUpdates.find { it.userId == selectedUserId }
                            if (selectedUpdate != null) {
                                UserInfoTopModal(
                                    user = null,
                                    socketData = selectedUpdate,
                                    spaceViewModel = spaceViewModel,
                                    selectedSession = selectedSession,
                                    onDismiss = {
                                        selectedUserId = null
                                        // Don't clear selectedSession here - keep it for session info card
                                    },
                                    onSessionSelected = { session ->
                                        selectedSession = session
                                        selectedSessionUserId = selectedUserId // Track which user's sessions we're viewing
                                        selectedUserId = null // Close modal after session selection
                                    }
                                )
                            }
                        }
                    }

                    else -> {
                        // Show other user's info from socket data
                        val selectedUpdate = locationUpdates.find { it.userId == selectedUserId }
                        if (selectedUpdate != null) {
                            UserInfoTopModal(
                                user = null,
                                socketData = selectedUpdate,
                                spaceViewModel = spaceViewModel,
                                selectedSession = selectedSession,
                                onDismiss = {
                                    selectedUserId = null
                                    selectedSession = null
                                },
                                onSessionSelected = { session ->
                                    selectedSession = session
                                    selectedSessionUserId = selectedUserId // Track which user's sessions we're viewing
                                    selectedUserId = null // Close modal after session selection
                                }
                            )
                        }
                    }
                }
            }

            if (spaceId != -1 && selectedSession == null) {
                // My Info button - shows current user's information
                FloatingActionButton(
                    onClick = {
                        val currentTime = System.currentTimeMillis()
                        val timeSinceLastCall = currentTime - lastGetUserTime
                        selectedUserId = userViewModel.userId
                        getCurrentLocation(mContext) { location ->
                            coroutineScope.launch {
                                try {
                                    cameraPositionState.animate(
                                        update = CameraUpdateFactory.newCameraPosition(
                                            CameraPosition(location, 16f, 0f, 0f)
                                        ), 500
                                    )
                                } catch (e: Exception) {
                                    Logger.error(
                                        tag = "MapScreen",
                                        message = "Failed to animate camera to my location: ${e.message}",
                                        throwable = e
                                    )
                                }
                            }
                        }
                        // Check if not currently loading and 5 seconds have passed since last call
                        if (!isGettingUser && timeSinceLastCall >= 5000) {
                            isGettingUser = true
                            lastGetUserTime = currentTime
                            userViewModel.getUser()
                            coroutineScope.launch {
                                delay(1000)
                                isGettingUser = false
                            }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 128.dp),
                    containerColor = Color.White,
                    contentColor = Color.Black,
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = stringResource(R.string.my_info),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Pending sessions button
//            if (selectedSession == null) {
//                FloatingActionButton(
//                    onClick = {
//                        showPendingSessionsDialog = true
//                    },
//                    modifier = Modifier
//                        .align(Alignment.BottomEnd)
//                        .padding(end = 16.dp, bottom = 200.dp),
//                    containerColor = Color.White,
//                    contentColor = Color.Black,
//                    shape = CircleShape
//                ) {
//                    Icon(
//                        painter = painterResource(id = R.drawable.gps),
//                        contentDescription = stringResource(R.string.pending_sessions),
//                        modifier = Modifier.size(24.dp)
//                    )
//                }
//            }

            // Pending sessions dialog
            if (showPendingSessionsDialog) {
                // Load sessions once when dialog opens
                LaunchedEffect(Unit) {
                    try {


                        val entryPoint = EntryPointAccessors.fromApplication(
                            mContext,
                            PendingSessionDaoEntryPoint::class.java
                        )
                        val dao = entryPoint.pendingSessionDao()
                        pendingSessions = dao.getAllPendingSessions()
                    } catch (e: Exception) {
                        Logger.error(
                            tag = "MapScreen",
                            message = "Failed to load pending sessions: ${e.message}",
                            throwable = e
                        )
                        pendingSessions = emptyList()
                    }
                }

                AlertDialog(
                    onDismissRequest = { showPendingSessionsDialog = false },
                    confirmButton = {
                        TextButton(onClick = { showPendingSessionsDialog = false }) {
                            Text(text = stringResource(R.string.close))
                        }
                    },
                    title = { Text(text = stringResource(R.string.pending_sessions_count, pendingSessions.size)) },
                    text = {
                        if (pendingSessions.isEmpty()) {
                            Text(text = stringResource(R.string.no_pending_sessions))
                        } else {
                            LazyColumn(modifier = Modifier.padding(8.dp)) {
                                items(pendingSessions) { pending ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(8.dp)
                                    ) {
                                        Text(
                                            text = pending.session.points,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(onClick = {
                                            clipboardManager.setText(AnnotatedString(pending.session.points))
                                        }) {
                                            Text(text = stringResource(R.string.copy))
                                        }
                                    }
                                }
                            }
                        }
                    }
                )
            }

            // Current location button - zooms to user's current location
            if (selectedSession == null) {
                FloatingActionButton(
                    onClick = {
                        getCurrentLocation(mContext) { location ->
                            coroutineScope.launch {
                                try {
                                    cameraPositionState.animate(
                                        update = CameraUpdateFactory.newCameraPosition(
                                            CameraPosition(location, 16f, 0f, 0f)
                                        ), 1500
                                    )
                                } catch (e: Exception) {
                                    Logger.error(
                                        tag = "MapScreen",
                                        message = "Failed to animate camera to current location: ${e.message}",
                                        throwable = e
                                    )
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 64.dp),
                    containerColor = Color.White,
                    contentColor = Color.Black,
                    shape = CircleShape
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.my_location),
                        contentDescription = stringResource(R.string.current_location),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

