package com.example.eaglemap.presentation.ui.pages

import android.Manifest
import android.os.Build
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.eaglemap.R
import com.example.eaglemap.presentation.ui.navigation.ConnectedSpace
import com.example.eaglemap.presentation.ui.navigation.ConnectionSpace
import com.example.eaglemap.presentation.ui.navigation.HomeNavigationComposable
import com.example.eaglemap.presentation.ui.navigation.MapPage
import com.example.eaglemap.presentation.ui.navigation.Profile
import com.example.eaglemap.presentation.viewmodel.SpaceViewModel
import com.example.eaglemap.presentation.viewmodel.UserViewModel
import com.example.eaglemap.util.PermissionBox

@Composable
fun MainScreen(parentNav: NavHostController,spaceViewModel: SpaceViewModel,userViewModel: UserViewModel) {
    val highApiPermission = listOf<String>(
        Manifest.permission.POST_NOTIFICATIONS,
        Manifest.permission.FOREGROUND_SERVICE,
        Manifest.permission.FOREGROUND_SERVICE_LOCATION,
        Manifest.permission.CAMERA,
    )
    PermissionBox(
        permissions =
        listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) +
                (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) highApiPermission else listOf()),
        requiredPermissions = listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) + (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) highApiPermission else listOf()),
        onGranted = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                PermissionBox(permissions = listOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION) ) {
                    MaterialPage(parentNav=parentNav,spaceViewModel=spaceViewModel, userViewModel = userViewModel)

                }
            } else {

                MaterialPage(parentNav=parentNav,spaceViewModel=spaceViewModel, userViewModel = userViewModel)

            }
        },
    )


}


//@Composable
//fun MainScreen(
//    parentNav: NavHostController,
//    spaceViewModel: SpaceViewModel,
//    userViewModel: UserViewModel
//) {
//    MaterialPage(parentNav = parentNav, spaceViewModel, userViewModel)
//}


@Composable
fun MaterialPage(
    parentNav: NavHostController,
    spaceViewModel: SpaceViewModel,
    userViewModel: UserViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    LaunchedEffect(Unit) {
        spaceViewModel.connectSocket()
    }
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = {
                        Icon(
                            Icons.Filled.Home,
                            contentDescription = stringResource(R.string.item)
                        )
                    },
                    label = { Text(stringResource(R.string.map)) },
                    selected = currentDestination?.hierarchy?.any { it.route == MapPage.route } == true,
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
                    label = { Text(stringResource(R.string.connections)) },
                    selected = currentDestination?.hierarchy?.any { it.route == ConnectionSpace.route } == true,
                    onClick = {
                        if (spaceViewModel.spaceId.value == null) {
                            navController.navigate(ConnectionSpace.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true

                            }
                        } else {
                            spaceViewModel.getSpaceInfo()
                            navController.navigate(ConnectedSpace.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true

                            }
                        }

                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Rounded.Person, contentDescription = "item") },
                    label = { Text(stringResource(R.string.profile)) },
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
        HomeNavigationComposable(
            parentNav = parentNav,
            navController = navController,
            paddingValues = paddingValues,
            spaceViewModel = spaceViewModel,
            userViewModel = userViewModel
        )
    }
}



