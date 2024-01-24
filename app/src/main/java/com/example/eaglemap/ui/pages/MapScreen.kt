package com.example.eaglemap.ui.pages

import android.Manifest
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.sharp.Place
import androidx.compose.material.icons.sharp.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.example.eaglemap.ui.navigation.ConnectionSpace
import com.example.eaglemap.ui.navigation.Login
import com.example.eaglemap.ui.navigation.MapPage
import com.example.eaglemap.util.PermissionBox
import com.example.eaglemap.util.getCurrentLocation
import com.example.eaglemap.util.supportWideScreen
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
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
//                    MapContent(navController = navController)
                    NavBar(navController=navController)

                }
            } else {

//                MapContent(navController = navController)
                NavBar(navController=navController)

            }
        },
    )



}



@Composable
fun MapContent(navController:NavController,modifier: Modifier,cameraPositionState:CameraPositionState){

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val markers = remember {
        mutableStateListOf<MarkerState>()
    }




    Surface(modifier = Modifier.supportWideScreen()) {





//        GoogleMap(
//            modifier = Modifier.fillMaxSize(),
//            cameraPositionState = cameraPositionState,
//            googleMapOptionsFactory = { GoogleMapOptions() },
//            onMapLoaded = {
//                getCurrentLocation(context){
//                    coroutineScope.launch {
//                        cameraPositionState.animate(update = CameraUpdateFactory.newCameraPosition(
//                            CameraPosition(it,14f,0f,0f)
//                        ),2000)
//                    }
//
//                }
//                if (ContextCompat.checkSelfPermission(
//                        context,
//                        Manifest.permission.POST_NOTIFICATIONS
//                    ) == PackageManager.PERMISSION_GRANTED) {
//                    val uploadWorkRequest: WorkRequest =
//                        OneTimeWorkRequestBuilder<BgLocationWorker>()
//                            .build()
//                    WorkManager
//                        .getInstance(context)
//                        .enqueue(uploadWorkRequest)
//                }
////                else{
////                    Toast.makeText(context,"accept permissions", Toast.LENGTH_SHORT).show()
////                }
//            },
//            properties = MapProperties(isMyLocationEnabled = true),
//            uiSettings = MapUiSettings(myLocationButtonEnabled = false, zoomControlsEnabled = false),
//            onMapClick = {
//                markers.add(
//                    MarkerState(
//                        position = it,
//
//                        )
//                )
//            }
//        ) {
//            for (marker in  markers) {
//                Marker(
//                    state = marker,
//                    title = "Marker ${markers.indexOf(marker)+1}"
//                )
//            }
//        }

        Column(
            Modifier
                .fillMaxSize()
                .fillMaxWidth()
                .padding(bottom =120.dp, start = 32.dp), verticalArrangement = Arrangement.Bottom) {




            FloatingActionButton(onClick ={
                                navController.navigate(ConnectionSpace.route)




            }

            ) {
                Icon(Icons.Sharp.Share, contentDescription = "asdasd")
            }
        }
    }

}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavBar(navController:NavController){
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    var presses by remember { mutableIntStateOf(0) }
    var selectedItem by remember { mutableIntStateOf(0) }
    val items = listOf("Songs", "Artists", "Playlists")
    val kerman = LatLng(30.2514, 57.0655)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(kerman, 10f)
    }
    Scaffold(
        floatingActionButton = {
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
        },
        bottomBar = {
            NavigationBar {

                    NavigationBarItem(
                        icon = { Icon(Icons.Filled.Home, contentDescription = "item") },
                        label = { Text("Home") },
                        selected = navController.currentDestination.toString()=="Map",
                        onClick = {      navController.navigate(MapPage.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        
                        } }
                    )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Share, contentDescription = "item") },
                    label = { Text("Connections") },
                    selected = navController.currentDestination.toString()=="ConnectionSpace",
                    onClick ={      navController.navigate(ConnectionSpace.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true

                    } }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Rounded.Person, contentDescription = "item") },
                    label = { Text("Profile") },
                    selected = navController.currentDestination.toString()=="Login",
                    onClick = {      navController.navigate(Login.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true

                    } }
                )

            }
        },

    ) { innerPadding ->
       MapContent(navController = navController, modifier = Modifier.padding(innerPadding),cameraPositionState=cameraPositionState)
    }




}

