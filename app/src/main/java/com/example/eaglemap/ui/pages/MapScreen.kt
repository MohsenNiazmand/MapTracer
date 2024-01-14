package com.example.eaglemap.ui.pages

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.sharp.Place
import androidx.compose.material.icons.sharp.Share
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.eaglemap.ui.navigation.ConnectionSpace
import com.example.eaglemap.util.checkForPermission
import com.example.eaglemap.util.getCurrentLocation
import com.example.eaglemap.util.supportWideScreen
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.launch

@Composable
fun  MapScreen(context: Context,navController: NavController){
    val coroutineScope = rememberCoroutineScope()

    var hasLocationPermission by remember {
        mutableStateOf(checkForPermission(context))
    }

    val markers = remember {
        mutableStateListOf<MarkerState>()
    }

    if(hasLocationPermission){
        Surface(modifier = Modifier.supportWideScreen()) {
            val kerman = LatLng(30.2514, 57.0655)
            val cameraPositionState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(kerman, 10f)
            }


            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                googleMapOptionsFactory = { GoogleMapOptions() },
                properties = MapProperties(isMyLocationEnabled = true),
                uiSettings = MapUiSettings(myLocationButtonEnabled = false, zoomControlsEnabled = false),
                onMapClick = {
                    markers.add(
                        MarkerState(
                            position = it,

                            )
                    )
                }
            ) {
                for (marker in  markers) {
                    Marker(
                        state = marker,
                        title = "Marker ${markers.indexOf(marker)+1}"
                    )
                }
            }

            Column(
                Modifier
                    .fillMaxSize()
                    .fillMaxWidth()
                    .padding(35.dp), verticalArrangement = Arrangement.Bottom) {
                FloatingActionButton(onClick = { /*TODO*/
                    getCurrentLocation(context){
                        coroutineScope.launch {
                            cameraPositionState.animate(update = CameraUpdateFactory.newCameraPosition(
                                CameraPosition(it,16f,0f,0f)
                            ),1500)
                        }

                    }

                }) {
                    Icon(Icons.Sharp.Place, contentDescription = "asdasd")
                }
                
                Spacer(modifier = Modifier.height(16.dp))


                FloatingActionButton(onClick = { /*TODO*/
                    navController.navigate(ConnectionSpace.route)

                }) {
                    Icon(Icons.Sharp.Share, contentDescription = "asdasd")
                }
            }
        }
    }else{
        LocationPermissionScreen {
            hasLocationPermission = true
        }
    }
}

