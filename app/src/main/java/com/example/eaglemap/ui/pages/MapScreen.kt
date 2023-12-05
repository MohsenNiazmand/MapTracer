package com.example.eaglemap.ui.pages

import android.location.Location
import android.os.Build
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.eaglemap.MainActivityVM
import com.example.eaglemap.ui.navigation.ConnectionSpace
import com.example.eaglemap.util.supportWideScreen
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.LocationSource
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import androidx.activity.viewModels


@RequiresApi(Build.VERSION_CODES.S)
@Composable

fun MapScreen(navController: NavController) {
    val locationViewModel: MainActivityVM by viewModels()

    val viewState by locationViewModel.viewState.collectAsStateWithLifecycle()


    val currentLoc =
        LatLng(
            this.location?.latitude ?: 0.0,
            this.location?.longitude ?: 0.0
        )
    val cameraState = rememberCameraPositionState()

    LaunchedEffect(key1 = currentLoc) {
        cameraState.centerOnLocation(currentLoc)
    }


    val markers = remember {
        mutableStateListOf<MarkerState>()
    }

    Surface(modifier = Modifier.supportWideScreen()) {
        val kerman = LatLng(30.2514, 57.0655)
        val cameraPositionState = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(kerman, 10f)
        }


        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
//            properties = MapProperties(
//                isMyLocationEnabled = true,
//            ),
            onMapClick = {
                markers.add(
                    MarkerState(
                        position = it,

                        )
                )
            }
        ) {
            for (marker in markers) {
                Marker(
                    state = marker,
                    title = "Marker ${markers.indexOf(marker) + 1}"
                )
            }
        }

        Column(
            Modifier
                .fillMaxSize()
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            FloatingActionButton(onClick = { /*TODO*/
                navController.navigate(ConnectionSpace.route)

            }) {
                Icon(Icons.Rounded.Person, contentDescription = "asdasd")
            }
        }
    }
}


private suspend fun CameraPositionState.centerOnLocation(
    location: LatLng
) = animate(
    update = CameraUpdateFactory.newLatLngZoom(
        location,
        15f
    ),
    durationMs = 1500
)

private class MyLocationSource : LocationSource {

    private var listener: LocationSource.OnLocationChangedListener? = null

    override fun activate(listener: LocationSource.OnLocationChangedListener) {
        this.listener = listener
    }

    override fun deactivate() {
        listener = null
    }

    fun onLocationChanged(location: Location) {
        listener?.onLocationChanged(location)
    }
}


//private fun newLocation(): Location {
//    val location = Location("MyLocationProvider")
//    location.apply {
//        latitude = singapore.latitude + Random.nextFloat()
//        longitude = singapore.longitude + Random.nextFloat()
//    }
//    return location
//}

