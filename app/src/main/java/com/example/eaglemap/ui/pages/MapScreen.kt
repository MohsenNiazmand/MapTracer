package com.example.eaglemap.ui.pages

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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.eaglemap.ui.navigation.ConnectionSpace
import com.example.eaglemap.util.supportWideScreen
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun  MapScreen(navController: NavController){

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

        Column(Modifier.fillMaxSize().fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.Bottom) {
            FloatingActionButton(onClick = { /*TODO*/
                navController.navigate(ConnectionSpace.route)

            }) {
                Icon(Icons.Rounded.Person, contentDescription = "asdasd")
            }
        }
    }
}

