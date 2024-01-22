package com.example.eaglemap.ui.pages

import android.Manifest
import android.content.pm.PackageManager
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
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import com.example.eaglemap.ui.navigation.ConnectionSpace
import com.example.eaglemap.util.PermissionBox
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

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun  MapScreen(navController: NavController){
  PermissionBox(
        permissions = listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.POST_NOTIFICATIONS,
        ),
        requiredPermissions = listOf(Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.POST_NOTIFICATIONS,),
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
                if (ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED) {
                    val uploadWorkRequest: WorkRequest =
                        OneTimeWorkRequestBuilder<BgLocationWorker>()
                            .build()
                    WorkManager
                        .getInstance(context)
                        .enqueue(uploadWorkRequest)
                }
//                else{
//                    Toast.makeText(context,"accept permissions", Toast.LENGTH_SHORT).show()
//                }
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
                                navController.navigate(ConnectionSpace.route)
//                            if (ContextCompat.checkSelfPermission(
//                                    context,
//                                    Manifest.permission.POST_NOTIFICATIONS
//                                ) == PackageManager.PERMISSION_GRANTED) {
//                                val uploadWorkRequest: WorkRequest =
//                                    OneTimeWorkRequestBuilder<BgLocationWorker>()
//                                        .build()
//                                WorkManager
//                                    .getInstance(context)
//                                    .enqueue(uploadWorkRequest)
//                            }else{
//                                Toast.makeText(context,"accept permissions",Toast.LENGTH_SHORT).show()
//                            }



            }

            ) {
                Icon(Icons.Sharp.Share, contentDescription = "asdasd")
            }
        }
    }

}

