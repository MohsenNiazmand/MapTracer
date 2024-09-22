package com.example.eaglemap.presentation.ui.pages

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.navigation.compose.rememberNavController
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.transform.CircleCropTransformation
import com.example.eaglemap.R
import com.example.eaglemap.data.model.User
import com.example.eaglemap.presentation.viewmodel.SpaceViewModel
import com.example.eaglemap.presentation.viewmodel.UserViewModel
import com.example.eaglemap.util.ResultBody
import com.example.eaglemap.util.getCurrentLocation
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
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MapScreen(
    spaceViewModel: SpaceViewModel,
    userViewModel: UserViewModel
) {
    val mContext = LocalContext.current;

    val kerman = LatLng(30.2514, 57.0655)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(kerman, 10f)
    }


    val markers = remember {
        mutableStateListOf<MarkerState>()
    }

    val locationUpdates by spaceViewModel.locationUpdates.collectAsState()
    val leaveSpaceStateSocket by spaceViewModel.leaveSpaceResponse.collectAsState()

    suspend fun loadImageAsBitmap(imageUrl: String?, size: Int, context: Context): Bitmap? {
        if (imageUrl.isNullOrEmpty()) return null

        val loader = ImageLoader(context)
        val request = ImageRequest.Builder(context)
            .data(imageUrl)
            .size(size)
            .transformations(CircleCropTransformation())
            .build()

        return (loader.execute(request) as? SuccessResult)?.drawable?.toBitmap()
    }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current


    fun convertTimestampToString(timestamp: Long): String {
        // Convert timestamp to Date
        val date = Date(timestamp)

        // Define the format
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

        // Return formatted date string
        return format.format(date)
    }

    LaunchedEffect(key1 = leaveSpaceStateSocket?.timestamp) {
        leaveSpaceStateSocket?.let {
           spaceViewModel.removeLocationUpdateByUserId(leaveSpaceStateSocket!!.userId?:0)
        }
    }

    LaunchedEffect(Unit) {
        if (spaceViewModel.spaceId.value != null) {
            spaceViewModel.connectSocket()
            spaceViewModel.getLocationsFromSocket()
            spaceViewModel.startLocationService(mContext.applicationContext)
        }
    }


    Surface(
        modifier = Modifier.fillMaxSize()
    ) {


        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            googleMapOptionsFactory = { GoogleMapOptions() },
            onMapLoaded = {



                getCurrentLocation(context) { location ->
                    coroutineScope.launch {

                        cameraPositionState.animate(
                            update = CameraUpdateFactory.newCameraPosition(
                                CameraPosition(location, 14f, 0f, 0f)
                            ), 2000

                        )

                    }

                }

            },
            properties = MapProperties(isMyLocationEnabled = true),
            uiSettings = MapUiSettings(
                myLocationButtonEnabled = false,
                zoomControlsEnabled = false
            ),
//            onMapClick = {
//                markers.add(
//                    MarkerState(
//                        position = it,
//
//                        )
//                )
//            }
        ) {

            locationUpdates.forEach { update ->
                val position = LatLng(update.latitude ?: 0.0, update.longitude ?: 0.0)

                var bitmap by remember { mutableStateOf<Bitmap?>(null) }
                if (update.userId != userViewModel.userId) {
                    LaunchedEffect(update.profilePicture) {

                        bitmap = loadImageAsBitmap(update.profilePicture, size = 80, context)
                    }
                    var time= convertTimestampToString(update.timestamp?:0)
                    if (bitmap != null) {
                        Marker(
                            state = MarkerState(position = position),
                            snippet = time,
                            title = update.userName,
                            icon = BitmapDescriptorFactory.fromBitmap(bitmap!!)// Custom marker icon
                        )
                    } else {
                        Marker(
                            state = MarkerState(position = position),
                            snippet = time,
                            title = update.userName, // Use the username as the marker title
                            icon = BitmapDescriptorFactory.fromResource(R.drawable.gps) // Custom marker icon
                        )
                    }

                }
            }

            // Add markers for local user interactions
            for (marker in markers) {
                Marker(
                    state = marker,
                    title = stringResource(R.string.marker, markers.indexOf(marker) + 1)
                )
            }
        }

        Column(
            Modifier
                .fillMaxSize()
                .fillMaxWidth()
                .padding(bottom = 16.dp, end = 16.dp), verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {


            FloatingActionButton(
                modifier = Modifier.padding(bottom = 52.dp),
                onClick = {
                    getCurrentLocation(context) {
                        coroutineScope.launch {
                            cameraPositionState.animate(
                                update = CameraUpdateFactory.newCameraPosition(
                                    CameraPosition(it, 16f, 0f, 0f)
                                ), 1500
                            )
                        }
                    }
                }

            ) {
                Icon(Icons.Rounded.LocationOn, contentDescription = "asdasd")
            }
        }

    }


}


@Composable
@Preview()
fun MapScreenPreview() {
    val navController = rememberNavController()

//    MainScreen(parentNav = navController )
}