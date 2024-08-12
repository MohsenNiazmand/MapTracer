package com.example.eaglemap.presentation.ui.pages

import android.Manifest
import android.content.pm.PackageManager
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import com.example.eaglemap.R
import com.example.eaglemap.util.getCurrentLocation
import com.example.eaglemap.util.supportWideScreen
import com.example.eaglemap.worker.BgLocationWorker
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

@Composable
fun MapScreen(
    navController: NavController,
    modifier: Modifier?,
) {
    val kerman = LatLng(30.2514, 57.0655)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(kerman, 10f)
    }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val markers = remember {
        mutableStateListOf<MarkerState>()
    }




    Surface(modifier = Modifier.supportWideScreen()) {


        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            googleMapOptionsFactory = { GoogleMapOptions() },
            onMapLoaded = {
                if (ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    val uploadWorkRequest: WorkRequest =
                        OneTimeWorkRequestBuilder<BgLocationWorker>()
                            .setInitialDelay(10, TimeUnit.SECONDS)
                            .build()
                    WorkManager
                        .getInstance(context)
                        .enqueue(uploadWorkRequest)

                }

                getCurrentLocation(context) {
                    coroutineScope.launch {
                        cameraPositionState.animate(
                            update = CameraUpdateFactory.newCameraPosition(
                                CameraPosition(it, 14f, 0f, 0f)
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


            FloatingActionButton(onClick = {
                getCurrentLocation(context){
                    coroutineScope.launch {
                        cameraPositionState.animate(update = CameraUpdateFactory.newCameraPosition(
                            CameraPosition(it,16f,0f,0f)
                        ),1500)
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
fun MapScreenPreview(){
    val navController = rememberNavController()

//    MainScreen(parentNav = navController )
}