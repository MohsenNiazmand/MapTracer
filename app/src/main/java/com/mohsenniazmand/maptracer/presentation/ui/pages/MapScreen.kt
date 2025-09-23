package com.mohsenniazmand.maptracer.presentation.ui.pages

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.location.Location
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.model.ReceivedLocationResponse
import com.mohsenniazmand.maptracer.data.model.User
import com.mohsenniazmand.maptracer.presentation.ui.state.LocationState
import com.mohsenniazmand.maptracer.presentation.ui.theme.successGreen
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.ImageCache
import com.mohsenniazmand.maptracer.util.ResultBody
import com.mohsenniazmand.maptracer.util.getCurrentLocation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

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
    var polylinePoints by remember { mutableStateOf<List<LatLng>>(emptyList()) }
    var profilePictures by remember { mutableStateOf<Map<Int, Bitmap?>>(emptyMap()) }
    var profilePictureUrls by remember { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var retryCount by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var isGettingUser by remember { mutableStateOf(false) }
    var lastGetUserTime by remember { mutableStateOf(0L) }

    val currentUser by userViewModel.user.collectAsState()
    val spaceId by spaceViewModel.spaceId.collectAsState()

    // Handle polyline display based on selected user
    LaunchedEffect(selectedUserId, locationUpdates, currentUser) {
        val userId = selectedUserId
        if (userId == null) {
            polylinePoints = emptyList()
        } else {
            when (currentUser) {
                is ResultBody.Success -> {
                    val user = (currentUser as ResultBody.Success<User?>).data
                    if (user?.id == userId) {
                        // Show current user's polyline from user.points
                        val newPoints = user.points?.let { encodedPolyline ->
                            if (encodedPolyline.isNotBlank()) {
                                try {
                                    PolyUtil.decode(encodedPolyline)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    emptyList()
                                }
                            } else {
                                emptyList()
                            }
                        } ?: emptyList()
                        polylinePoints = newPoints
                    } else {
                        // Show other users' polyline from locationUpdates
                        val selectedUpdate = locationUpdates.find { it.userId == userId }
                        val newPoints = selectedUpdate?.points?.let { encodedPolyline ->
                            if (encodedPolyline.isNotBlank()) {
                                try {
                                    PolyUtil.decode(encodedPolyline)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    emptyList()
                                }
                            } else {
                                emptyList()
                            }
                        } ?: emptyList()
                        polylinePoints = newPoints
                    }
                }
                else -> {
                    // Show other users' polyline from locationUpdates
                    val selectedUpdate = locationUpdates.find { it.userId == userId }
                    val newPoints = selectedUpdate?.points?.let { encodedPolyline ->
                        if (encodedPolyline.isNotBlank()) {
                            try {
                                PolyUtil.decode(encodedPolyline)
                            } catch (e: Exception) {
                                e.printStackTrace()
                                emptyList()
                            }
                        } else {
                            emptyList()
                        }
                    } ?: emptyList()
                    polylinePoints = newPoints
                }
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
            (currentBitmap != null && !isProfilePictureSame(currentProfilePictureUrl, userId, newProfilePictureUrls))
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
                        e.printStackTrace()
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
                            cameraPositionState.animate(
                                update = CameraUpdateFactory.newCameraPosition(
                                    CameraPosition(location, 14f, 0f, 0f)
                                ), 2000
                            )
                        }
                    }
                },
                onMapClick = {
                    selectedUserId = null
                }
            ) {
                // Display markers for other users
                locationUpdates.forEach { update ->
                    if (update.userId != userViewModel.userId) {
                        val position = LatLng(update.latitude ?: 0.0, update.longitude ?: 0.0)
                        val userBitmap = profilePictures[update.userId ?: 0]

                        Marker(
                            state = MarkerState(position = position),
                            icon = if (userBitmap != null) {
                                BitmapDescriptorFactory.fromBitmap(userBitmap)
                            } else {
                                BitmapDescriptorFactory.fromResource(R.drawable.gps)
                            },
                            onClick = {
                                selectedUserId = update.userId
                                false
                            }
                        )
                    }
                }

                // Display polyline for selected user
                if (polylinePoints.isNotEmpty()) {
                    Polyline(
                        points = polylinePoints,
                        color = successGreen,
                        width = 8f
                    )
                }
            }

            // Show CustomInfoWindow for selected user (outside GoogleMap)
            if (selectedUserId != null) {
                when (currentUser) {
                    is ResultBody.Success -> {
                        val user = (currentUser as ResultBody.Success<User?>).data
                        if (user?.id == selectedUserId) {
                            user?.let { userData ->
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CustomInfoWindowForCurrentUser(user = userData)
                                }
                            }
                        } else {
                            val selectedUpdate = locationUpdates.find { it.userId == selectedUserId }
                            if(selectedUpdate != null){
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CustomInfoWindow(update = selectedUpdate)
                                }
                            }
                        }
                    }
                    else -> {
                        val selectedUpdate = locationUpdates.find { it.userId == selectedUserId }
                        if(selectedUpdate != null){
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CustomInfoWindow(update = selectedUpdate)
                            }
                        }
                    }
                }
            }

            if(spaceId!=-1)
            // My Info button - shows current user's information
                FloatingActionButton(
                    onClick = {
                        val currentTime = System.currentTimeMillis()
                        val timeSinceLastCall = currentTime - lastGetUserTime
                        selectedUserId = userViewModel.userId
                        getCurrentLocation(mContext) { location ->
                            coroutineScope.launch {
                                cameraPositionState.animate(
                                    update = CameraUpdateFactory.newCameraPosition(
                                        CameraPosition(location, 16f, 0f, 0f)
                                    ), 500
                                )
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
                        contentDescription = "My Info",
                        modifier = Modifier.size(24.dp)
                    )
                }

            // Current location button - zooms to user's current location
            FloatingActionButton(
                onClick = {
                    getCurrentLocation(mContext) { location ->
                        coroutineScope.launch {
                            cameraPositionState.animate(
                                update = CameraUpdateFactory.newCameraPosition(
                                    CameraPosition(location, 16f, 0f, 0f)
                                ), 1500
                            )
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
                    contentDescription = "Current Location",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}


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


fun calculatePolylineLength(encodedPolyline: String): Float {
    val points: List<LatLng> = try {
        PolyUtil.decode(encodedPolyline)
    } catch (e: Exception) {
        e.printStackTrace()
        emptyList()
    }

    if (points.size < 2) {
        return 0f
    }

    var totalDistance = 0f

    for (i in 0 until points.size - 1) {
        val startPoint = points[i]
        val endPoint = points[i + 1]

        val startLocation = Location("startPoint").apply {
            latitude = startPoint.latitude
            longitude = startPoint.longitude
        }

        val endLocation = Location("endPoint").apply {
            latitude = endPoint.latitude
            longitude = endPoint.longitude
        }

        totalDistance += startLocation.distanceTo(endLocation)
    }

    return totalDistance
}

private fun isProfilePictureSame(newUrl: String, userId: Int, profilePictureUrls: Map<Int, String>): Boolean {
    val currentUrl = profilePictureUrls[userId]
    return currentUrl == newUrl
}