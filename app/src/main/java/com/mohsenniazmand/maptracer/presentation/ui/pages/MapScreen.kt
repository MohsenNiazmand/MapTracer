package com.mohsenniazmand.maptracer.presentation.ui.pages

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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
import com.mohsenniazmand.maptracer.presentation.ui.state.LocationState
import com.mohsenniazmand.maptracer.presentation.ui.theme.successGreen
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.ImageCache
import com.mohsenniazmand.maptracer.util.getCurrentLocation
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MapScreen(
    spaceViewModel: SpaceViewModel,
    userViewModel: UserViewModel
) {
    val mContext = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val imageCache = remember { ImageCache.getInstance(mContext) }

    var locationState by remember { mutableStateOf<LocationState>(LocationState.Loading) }

    val iran = LatLng(32.00, 53.00)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(iran, 10f)
    }

    val locationUpdates by spaceViewModel.locationUpdates.collectAsState()
    val leaveSpaceStateSocket by spaceViewModel.leaveSpaceResponse.collectAsState()

    // State to store the selected user's ID. This is the most robust approach.
    var selectedUserId by remember { mutableStateOf<Int?>(null) }

    // State to hold the final list of points. Using `mutableStateOf<List>` for atomic updates.
    var polylinePoints by remember { mutableStateOf<List<LatLng>>(emptyList()) }

    // This effect atomically updates the polyline points when the selection changes.
    LaunchedEffect(selectedUserId, locationUpdates) {
        val userId = selectedUserId
        if (userId == null) {
            // If no user is selected, the list of points must be empty.
            polylinePoints = emptyList()
        } else {
            // Find the location update corresponding to the selected user.
            val selectedUpdate = locationUpdates.find { it.userId == userId }

            // Create the new list of points from the decoded string.
            val newPoints = selectedUpdate?.points?.let { encodedPolyline ->
                if (encodedPolyline.isNotBlank()) {
                    try {
                        PolyUtil.decode(encodedPolyline)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        emptyList<LatLng>() // Return an empty list on decoding error.
                    }
                } else {
                    emptyList<LatLng>() // Return an empty list if the string is blank.
                }
            } ?: emptyList() // Return an empty list if the update or points are null.

            // This triggers a single, correct recomposition.
            polylinePoints = newPoints
        }
    }

    LaunchedEffect(leaveSpaceStateSocket?.timestamp) {
        leaveSpaceStateSocket?.let {
            spaceViewModel.removeLocationUpdateByUserId(leaveSpaceStateSocket!!.userId ?: 0)
        }
    }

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
                val profilePictures = remember { mutableStateOf<Map<Int, Bitmap?>>(emptyMap()) }

                LaunchedEffect(locationUpdates) {
                    val newProfilePictures = mutableMapOf<Int, Bitmap?>().apply {
                        putAll(profilePictures.value)
                    }
                    val currentUserIds = locationUpdates.map { it.userId ?: 0 }.toSet()
                    newProfilePictures.keys.toList().forEach { userId ->
                        if (!currentUserIds.contains(userId)) {
                            newProfilePictures.remove(userId)
                        }
                    }
                    locationUpdates.forEach { update ->
                        if (update.userId != userViewModel.userId &&
                            !update.profilePicture.isNullOrEmpty() &&
                            !newProfilePictures.containsKey(update.userId)
                        ) {
                            try {
                                val bitmap = imageCache.getBitmap(update.profilePicture, 80)
                                newProfilePictures[update.userId ?: 0] = bitmap
                            } catch (e: Exception) {
                                newProfilePictures[update.userId ?: 0] = null
                            }
                        }
                    }
                    profilePictures.value = newProfilePictures
                }

                locationUpdates.forEach { update ->
                    if (update.userId != userViewModel.userId) {
                        val position = LatLng(update.latitude ?: 0.0, update.longitude ?: 0.0)
                        val time = convertTimestampToString(update.timestamp ?: 0)
                        val userBitmap = profilePictures.value[update.userId ?: 0]

                        Marker(
                            state = MarkerState(position = position),
                            snippet = time,
                            title = update.userName,
                            icon = if (userBitmap != null) {
                                BitmapDescriptorFactory.fromBitmap(userBitmap)
                            } else {
                                BitmapDescriptorFactory.fromResource(R.drawable.gps)
                            },
                            onClick = {
                                selectedUserId = if (selectedUserId == update.userId) {
                                    null // Deselect if clicking the same marker.
                                } else {
                                    update.userId // Select the new marker.
                                }
                                false // Return false to also show the info window.
                            }
                        )
                    }
                }

                if (polylinePoints.isNotEmpty()) {
                    Polyline(
                        points = polylinePoints,
                        color = successGreen,
                        width = 8f
                    )
                }
            }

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
                    .padding(end = 16.dp, bottom = 64.dp)
            ) {
                Icon(Icons.Rounded.LocationOn, contentDescription = "Current Location")
            }
        }
    }
}

private fun convertTimestampToString(timestamp: Long): String {
    val date = Date(timestamp)
    val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    return format.format(date)
}