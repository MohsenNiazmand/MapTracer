package com.example.eaglemap.ui.pages

import android.Manifest
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.sharp.Place
import androidx.compose.material.icons.sharp.Share
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.eaglemap.service.BgLocationWorker
import com.example.eaglemap.util.PermissionBox
import com.example.eaglemap.util.getCurrentLocation
import com.example.eaglemap.util.supportWideScreen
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
fun  MapScreen(navController: NavController){
  PermissionBox(
        permissions = listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ),
        requiredPermissions = listOf(Manifest.permission.ACCESS_COARSE_LOCATION),
        onGranted = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                PermissionBox(permissions = listOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION)) {
                    MapContent(navController = navController)
                }
            } else {
                MapContent(navController = navController)
            }
        },
    )



}
@Composable
fun MapContent(navController:NavController){

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val markers = remember {
        mutableStateListOf<MarkerState>()
    }

    val workManager = WorkManager.getInstance(context)
//    data class ControlsState(val text: String, val action: String, val onClick: () -> Unit)
//    val workerState by workManager.getWorkInfosForUniqueWorkLiveData(BgLocationWorker.workName)
//        .observeAsState()
//    val controlsState = remember(workerState) {
//        // Find if there is any enqueued or running worker and provide UI state
//        val enqueued = workerState?.find { !it.state.isFinished } != null
//        if (enqueued) {
//            ControlsState(
//                text = "Check the logcat for location updates every 15 min",
//                action = "Disable updates",
//                onClick = {
//                    workManager.cancelUniqueWork(BgLocationWorker.workName)
//                },
//            )
//        } else {
//            ControlsState(
//                text = "Enable location updates and bring the app in the background.",
//                action = "Enable updates",
//                onClick = {
//                    // Schedule a periodic worker to check for location every 15 min
//                    workManager.enqueueUniquePeriodicWork(
//                        BgLocationWorker.workName,
//                        ExistingPeriodicWorkPolicy.KEEP,
//                        PeriodicWorkRequestBuilder<BgLocationWorker>(
//                            15,
//                            TimeUnit.SECONDS,
//                        ).build(),
//                    )
//                },
//            )
//        }
//    }




    Surface(modifier = Modifier.supportWideScreen()) {
        val kerman = LatLng(30.2514, 57.0655)
        val cameraPositionState = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(kerman, 10f)
        }




        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            googleMapOptionsFactory = { GoogleMapOptions() },
            onMapLoaded = {
                getCurrentLocation(context){
                    coroutineScope.launch {
                        cameraPositionState.animate(update = CameraUpdateFactory.newCameraPosition(
                            CameraPosition(it,14f,0f,0f)
                        ),2000)
                    }

                }
            },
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


            FloatingActionButton(onClick ={
                //                navController.navigate(ConnectionSpace.route)
                workManager.enqueueUniquePeriodicWork(
                    BgLocationWorker.workName,
                    ExistingPeriodicWorkPolicy.KEEP,
                    PeriodicWorkRequestBuilder<BgLocationWorker>(
                        1,
                        TimeUnit.SECONDS
                    ).build(),
                )
            }

            ) {
                Icon(Icons.Sharp.Share, contentDescription = "asdasd")
            }
        }
    }

}

