package com.example.eaglemap.ui.pages

import android.Manifest
import android.content.pm.PackageManager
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import com.example.eaglemap.ui.navigation.ConnectionSpace
import com.example.eaglemap.ui.navigation.Destinations
import com.example.eaglemap.ui.navigation.HomeNavigationComposable
import com.example.eaglemap.ui.navigation.Login
import com.example.eaglemap.ui.navigation.MapPage
import com.example.eaglemap.ui.navigation.Profile
import com.example.eaglemap.util.PermissionBox
import com.example.eaglemap.util.getCurrentLocation
import com.example.eaglemap.util.supportWideScreen
import com.example.eaglemap.worker.BgLocationWorker
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

@Composable
fun MainScreen() {
    val highApiPermission = listOf<String>(
        Manifest.permission.POST_NOTIFICATIONS,
        Manifest.permission.FOREGROUND_SERVICE,
        Manifest.permission.FOREGROUND_SERVICE_LOCATION,
    )
    PermissionBox(
        permissions = listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) + (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) highApiPermission else listOf()),
        requiredPermissions = listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) + (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) highApiPermission else listOf()),
        onGranted = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                PermissionBox(permissions = listOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION) + highApiPermission) {
                    MaterialPage()

                }
            } else {

                MaterialPage()

            }
        },
    )


}




@Composable
fun MaterialPage() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Home, contentDescription = "item") },
                    label = { Text("Map") },
                    selected =currentDestination?.hierarchy?.any { it.route == MapPage.route } == true,
                    onClick = {
                        navController.navigate(MapPage.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = false

                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Share, contentDescription = "item") },
                    label = { Text("Connections") },
                    selected = currentDestination?.hierarchy?.any { it.route == ConnectionSpace.route } == true,
                    onClick = {
                        navController.navigate(ConnectionSpace.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true

                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Rounded.Person, contentDescription = "item") },
                    label = { Text("Profile") },
                    selected = currentDestination?.hierarchy?.any { it.route == Profile.route } == true,
                    onClick = {
                        navController.navigate(Profile.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true

                        }
                    }
                )

            }
        },

        ) { paddingValues ->
        HomeNavigationComposable(navController = navController, paddingValues = paddingValues )
    }
}



