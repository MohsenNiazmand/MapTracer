package com.mohsenniazmand.maptracer.presentation.ui.pages

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat.getSystemService
import androidx.core.content.edit
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.model.JoinRequest
import com.mohsenniazmand.maptracer.data.model.ManageUserSpaceResponse
import com.mohsenniazmand.maptracer.data.model.User
import com.mohsenniazmand.maptracer.presentation.ui.dialogs.NewJoinRequestDialog
import com.mohsenniazmand.maptracer.presentation.ui.dialogs.PendingJoinRequestsDialog
import com.mohsenniazmand.maptracer.presentation.ui.navigation.ConnectedSpace
import com.mohsenniazmand.maptracer.presentation.ui.navigation.ConnectionSpace
import com.mohsenniazmand.maptracer.presentation.ui.navigation.HomeNavigationComposable
import com.mohsenniazmand.maptracer.presentation.ui.navigation.Login
import com.mohsenniazmand.maptracer.presentation.ui.navigation.MapPage
import com.mohsenniazmand.maptracer.presentation.ui.navigation.Profile
import com.mohsenniazmand.maptracer.presentation.ui.theme.cyanAccent
import com.mohsenniazmand.maptracer.presentation.ui.theme.darkBlue
import com.mohsenniazmand.maptracer.presentation.ui.theme.softBlue
import com.mohsenniazmand.maptracer.presentation.viewmodel.AuthViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.LocationServiceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.service.ForegroundService.Companion.NOTIFICATION_ID_NEW_JOIN_REQUEST
import com.mohsenniazmand.maptracer.util.LocationServicesChecker
import com.mohsenniazmand.maptracer.util.LocationServicesWarningDialog
import com.mohsenniazmand.maptracer.util.PermissionBox
import com.mohsenniazmand.maptracer.util.PowerManagementUtil
import com.mohsenniazmand.maptracer.util.ResultBody
import com.mohsenniazmand.maptracer.util.getCurrentLocation

@Composable
fun MainScreen(
    parentNav: NavHostController,
    spaceViewModel: SpaceViewModel,
    userViewModel: UserViewModel,
    authViewModel: AuthViewModel,
    locationServicesViewModel: LocationServiceViewModel
) {
    val mContext = LocalContext.current
    var showPowerManagementDialog by remember { mutableStateOf(false) }
    val sharedPref = mContext.getSharedPreferences("MapTracer", Context.MODE_PRIVATE)
    val hasShownPowerDialog = sharedPref.getBoolean("hasShownPowerDialog", false)

    // Show dialog only once after login
    LaunchedEffect(Unit) {
        if (!hasShownPowerDialog && PowerManagementUtil.isAutoStartRequired(mContext)) {
            showPowerManagementDialog = true
        }
    }

    val spaceId by spaceViewModel.spaceId.collectAsState()

    if (showPowerManagementDialog) {
        AlertDialog(
            onDismissRequest = {
                sharedPref.edit() { putBoolean("hasShownPowerDialog", true) }

                showPowerManagementDialog = false
            },
            title = { Text(stringResource(R.string.power_management_title)) },
            text = { Text(stringResource(R.string.power_management_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        sharedPref.edit() { putBoolean("hasShownPowerDialog", true) }

                        PowerManagementUtil.requestIgnoreBatteryOptimization(mContext)
                        PowerManagementUtil.openAutostartSettings(mContext)
                        showPowerManagementDialog = false
                    }) {
                    Text(stringResource(R.string.power_management_positive))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        sharedPref.edit() { putBoolean("hasShownPowerDialog", true) }

                        showPowerManagementDialog = false
                    }) {
                    Text(stringResource(R.string.power_management_negative))
                }
            })
    }

    val highApiPermission = if (spaceId != -1) listOf(
        Manifest.permission.POST_NOTIFICATIONS,
        Manifest.permission.FOREGROUND_SERVICE,
        Manifest.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
    ) else listOf(
        Manifest.permission.POST_NOTIFICATIONS,
    )

    PermissionBox(
        permissions = (if (spaceId != -1) listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
        ) else listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
        )) + (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) highApiPermission else listOf()),
        requiredPermissions = (if (spaceId != -1) listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
        ) else listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
        )) + (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) highApiPermission else listOf()),
        onGranted = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                PermissionBox(permissions = if (spaceId != -1) listOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION) else listOf()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        PermissionBox(permissions = if (spaceId != -1) listOf(Manifest.permission.FOREGROUND_SERVICE_LOCATION) else listOf()) {
                            MaterialPage(
                                parentNav = parentNav,
                                spaceViewModel = spaceViewModel,
                                userViewModel = userViewModel,
                                authViewModel = authViewModel,
                                locationServicesViewModel = locationServicesViewModel // Pass a new instance
                            )
                        }
                    } else {
                        MaterialPage(
                            parentNav = parentNav,
                            spaceViewModel = spaceViewModel,
                            userViewModel = userViewModel,
                            authViewModel = authViewModel,
                            locationServicesViewModel = locationServicesViewModel // Pass a new instance
                        )
                    }
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    PermissionBox(permissions = if (spaceId != -1) listOf(Manifest.permission.FOREGROUND_SERVICE_LOCATION) else listOf()) {
                        MaterialPage(
                            parentNav = parentNav,
                            spaceViewModel = spaceViewModel,
                            userViewModel = userViewModel,
                            authViewModel = authViewModel,
                            locationServicesViewModel = locationServicesViewModel // Pass a new instance
                        )
                    }
                } else {
                    MaterialPage(
                        parentNav = parentNav,
                        spaceViewModel = spaceViewModel,
                        userViewModel = userViewModel,
                        authViewModel = authViewModel,
                        locationServicesViewModel = locationServicesViewModel // Pass a new instance
                    )
                }
            }
        },
    )


}


@Composable
fun MaterialPage(
    parentNav: NavHostController,
    spaceViewModel: SpaceViewModel,
    userViewModel: UserViewModel,
    authViewModel: AuthViewModel,
    locationServicesViewModel: LocationServiceViewModel
) {
    val mContext = LocalContext.current
    val sharedPref = mContext.getSharedPreferences("NotificationPreferences", Context.MODE_PRIVATE)

    // Location service status from ViewModel (continuously monitored)
    val isLocationEnabled by locationServicesViewModel.isLocationEnabled.collectAsState()
    var showLocationWarningDialog by remember { mutableStateOf(false) }

    // Show location warning dialog when location service is disabled
    LaunchedEffect(isLocationEnabled) {
        if (!isLocationEnabled) {
            showLocationWarningDialog = true
        } else {
            showLocationWarningDialog = false
        }
    }

    // Read stored data
    val storedUserId = sharedPref.getInt("newJoinRequestUserId", -1)
    val storedUsername = sharedPref.getString("newJoinRequestUsername", "") ?: ""

    // Clear acceptMemberState when app starts
    LaunchedEffect(Unit) {
        spaceViewModel.clearSocketData()
    }

    // Location Service Warning Dialog
    if (showLocationWarningDialog) {
        LocationServicesWarningDialog(onDismiss = {
            showLocationWarningDialog = false
        }, onOpenSettings = {
            LocationServicesChecker.openLocationSettings(mContext)
            showLocationWarningDialog = false
        })
    }


    fun cancelNewJoinRequestNotification() {
        val notificationManager = getSystemService(mContext, NotificationManager::class.java)
        notificationManager?.cancel(NOTIFICATION_ID_NEW_JOIN_REQUEST)
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    LaunchedEffect(Unit) {
        if (userViewModel.isLogin) {
            spaceViewModel.connectSocket()
        }
    }

    val (ownerResponseDialog, setOwnerResponseDialogVisible) = remember { mutableStateOf(false) }
    val (pendingRequestsDialog, setPendingRequestsDialogVisible) = remember { mutableStateOf(false) }
    val (processingRequests, setProcessingRequests) = remember { mutableStateOf(setOf<Int>()) }

    val userState by userViewModel.user.collectAsState()
    val leaveSpaceStateSocket by spaceViewModel.leaveSpaceResponse.collectAsState()
    val newJoinRequest by spaceViewModel.newJoinRequest.collectAsState()
    val removeMemberSpaceStateSocket by spaceViewModel.removeMemberResponse.collectAsState()
    val deleteSpaceStateSocket by spaceViewModel.deleteSpaceResponse.collectAsState()
    val manageStateApi by spaceViewModel.manageState.collectAsState()
    val acceptMemberState by spaceViewModel.acceptMemberResponse.collectAsState()
    val pendingJoinRequestsState by spaceViewModel.pendingJoinRequestsState.collectAsState()

    val performForceLogout by spaceViewModel.performForceLogout.collectAsState()

    fun clearStoredData() {
        with(sharedPref.edit()) {
            remove("newJoinRequestUserId")
            remove("newJoinRequestUsername")
            apply()
        }
    }

    fun navigateToConnectionSpace() {
        if (currentDestination?.hierarchy?.any { it.route == ConnectionSpace.route || it.route == ConnectedSpace.route } == true) {
            navController.navigate(ConnectionSpace.route) {
                popUpTo(ConnectedSpace.route) {
                    inclusive = true
                }
            }


        }
    }

    // Show Toast when new data is received
    LaunchedEffect(acceptMemberState?.timestamp) {
        acceptMemberState?.let { response ->
            if (userViewModel.userId != response.userId) {
                Toast.makeText(
                    mContext,
                    response.userName + " " + mContext.getString(R.string.joined_the_space),
                    Toast.LENGTH_SHORT
                ).show()
                spaceViewModel.getSpaceInfo()
            } else {
                spaceViewModel.setSpaceId(response.spaceId ?: 0)
                spaceViewModel.listenSpaceEvents()
                spaceViewModel.startLocationService(mContext.applicationContext)
                spaceViewModel.getLastLocations()
                spaceViewModel.clearConnectionStates()
                spaceViewModel.getLocationsFromSocket()
                if (acceptMemberState!!.userId == userViewModel.userId) {
                    spaceViewModel.getSpaceInfo()
                }
                getCurrentLocation(mContext){}

            }
        }
    }

    LaunchedEffect(storedUserId, storedUsername) {
        if (storedUserId != -1 && storedUsername.isNotBlank()) {
            if ((userState as? ResultBody.Success<User?>)?.data?.role == "owner") {
//                setOwnerResponseDialogVisible(true)
                cancelNewJoinRequestNotification()
            }
            // Clear stored data
            spaceViewModel.clearSocketData()
        }
    }


    LaunchedEffect(key1 = newJoinRequest?.timestamp) {
        val userRole = (userState as? ResultBody.Success<User?>)?.data?.role
        if (newJoinRequest?.username != null && newJoinRequest?.userId != null) {
            if (userRole == "owner") {
                setOwnerResponseDialogVisible(true)
            }
        }
    }

    // Check for pending join requests when user is owner and app starts
    LaunchedEffect(Unit) {
        val userRole = (userState as? ResultBody.Success<User?>)?.data?.role
        if (userRole == "owner" && spaceViewModel.spaceId.value != -1) {
            spaceViewModel.getPendingJoinRequests()
        }
    }

    // Show pending requests dialog when data is loaded
    LaunchedEffect(pendingJoinRequestsState) {
        when (pendingJoinRequestsState) {
            is ResultBody.Success -> {
                val requests =
                    (pendingJoinRequestsState as ResultBody.Success<List<JoinRequest>>).data
                if (requests.isNotEmpty()) {
                    setPendingRequestsDialogVisible(true)
                }
            }

            is ResultBody.Error -> {
                // Handle error if needed
            }

            else -> {}
        }
    }

    LaunchedEffect(performForceLogout) {
        performForceLogout?.let { forceLogoutEvent ->
            val message = when (forceLogoutEvent.reason) {
                "new_login" -> mContext.getString(R.string.new_login_force_logout_message)
                "admin_deletion" -> mContext.getString(R.string.admin_deletion_force_logout_message)
                else -> mContext.getString(R.string.force_logout_message)
            }

            Toast.makeText(
                mContext, message, Toast.LENGTH_LONG
            ).show()
            userViewModel.userId?.let { userViewModel.deleteUserFromDb(it) }
            userViewModel.clearUserState()
            spaceViewModel.setSpaceId(-1)
            spaceViewModel.disconnectSocket()
            spaceViewModel.clearSocketData()
            spaceViewModel.clearConnectionStates()
            spaceViewModel.stopLocationService(mContext)
            authViewModel.clearStates() // Clear auth states to prevent old credentials from being sent
            parentNav.navigate(Login.route) {
                popUpTo(0)
            }
            spaceViewModel.acknowledgeForceLogout() // Reset the ViewModel's flag
        }
    }

    when (manageStateApi) {
        is ResultBody.Loading -> {
            LaunchedEffect(key1 = manageStateApi) {}
        }

        is ResultBody.Success -> {
            LaunchedEffect(key1 = manageStateApi) {
                val userRole = (userState as? ResultBody.Success<User?>)?.data?.role
                val action =
                    (manageStateApi as ResultBody.Success<ManageUserSpaceResponse>).data.action
                val userId =
                    (manageStateApi as ResultBody.Success<ManageUserSpaceResponse>).data.userId

                // Remove from processing requests
                setProcessingRequests(processingRequests - (userId ?: 0))

                // Handle owner response dialog
                setOwnerResponseDialogVisible(false)

                // Handle pending requests dialog
                if (pendingRequestsDialog) {
                    // Refresh the pending requests list
                    spaceViewModel.getPendingJoinRequests()

                    // Check if this was the last request
                    val currentRequests = when (pendingJoinRequestsState) {
                        is ResultBody.Success -> (pendingJoinRequestsState as ResultBody.Success<List<JoinRequest>>).data
                        else -> emptyList()
                    }

                    // If only one request was left and it was processed, close dialog
                    if (currentRequests.size == 1 && currentRequests.firstOrNull()?.userId == (userId
                            ?: 0)
                    ) {
                        setPendingRequestsDialogVisible(false)
                    }
                }

                if (userRole == "owner" && action == "accept") {
                    spaceViewModel.getSpaceInfo()
                }
                spaceViewModel.clearSocketData()
            }
        }

        is ResultBody.Error -> {
            LaunchedEffect(key1 = manageStateApi) {
                // Remove from processing requests on error
                val errorMessage = (manageStateApi as ResultBody.Error).message
                setProcessingRequests(emptySet()) // Clear all processing requests on error

                setOwnerResponseDialogVisible(false)
                Toast.makeText(
                    mContext, "Error: $errorMessage", Toast.LENGTH_SHORT
                ).show()
            }
        }

        null -> { /* Default or empty state */
        }
    }


    LaunchedEffect(key1 = removeMemberSpaceStateSocket?.timestamp) {
        removeMemberSpaceStateSocket?.let { response ->
            Toast.makeText(
                mContext,
                if (userViewModel.userId != response.userId) response.userName + " " + mContext.getString(
                    R.string.removed
                ) else mContext.getString(
                    R.string.the_owner_of
                ) + " ${response.spaceName} " + mContext.getString(R.string.removed_you_from_the_space),
                Toast.LENGTH_SHORT
            ).show()
            if ((response.userId != userViewModel.userId)) {
//                if(userRole!="owner"){
//                    spaceViewModel.getSpaceInfo()
//                }
                spaceViewModel.clearSocketData()
                spaceViewModel.removeLocationUpdateByUserId(
                    response.userId ?: 0
                )

            } else {
                spaceViewModel.stopListenSpaceEvents(mContext)
                navigateToConnectionSpace()
                spaceViewModel.fetchSpaces()

            }
        }
    }

    LaunchedEffect(key1 = deleteSpaceStateSocket?.timestamp) {
        val userRole = (userState as? ResultBody.Success<User?>)?.data?.role
        deleteSpaceStateSocket?.let {
            if (userRole == "member") {
                Toast.makeText(
                    mContext,
                    mContext.getString(R.string.the_owner_of_space_removed_that),
                    Toast.LENGTH_SHORT
                ).show()
            }

            spaceViewModel.stopListenSpaceEvents(mContext)
            if (userRole != "owner") {
                navigateToConnectionSpace()
            }
            spaceViewModel.fetchSpaces()
        }

    }

    LaunchedEffect(key1 = leaveSpaceStateSocket?.timestamp) {
        leaveSpaceStateSocket?.let { response ->
            if (userViewModel.userId != leaveSpaceStateSocket?.userId) {
                Toast.makeText(
                    mContext,
                    response.username + " " + mContext.getString(R.string.left_the_space),
                    Toast.LENGTH_SHORT
                ).show()
            }
            spaceViewModel.clearSocketData()
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val packageName = mContext.packageName
            val intent = Intent().apply {
                action = android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
                data = Uri.parse("package:$packageName")
            }

            // Check if battery optimization permission is not already granted
            val powerManager = mContext.getSystemService(Context.POWER_SERVICE) as PowerManager
            if (!powerManager.isIgnoringBatteryOptimizations(mContext.packageName)) {
                mContext.startActivity(intent)
            }
        }
    }

    val navItemColors = NavigationBarItemColors(
        selectedIconColor = darkBlue,             // Color for the selected icon
        unselectedIconColor = Color.Black,           // Color for the unselected icon
        selectedIndicatorColor = softBlue,        // Color for the indicator under the selected item
        selectedTextColor = Color.Black,             // Color for the selected text label
        unselectedTextColor = Color.Black,           // Color for the unselected text label
        disabledIconColor = Color.Black,        // Color for the disabled icon (optional)
        disabledTextColor = Color.Black         // Color for the disabled text label (optional)
    )

    Scaffold(
        bottomBar = {
            Box(
                modifier = Modifier
                    .height(72.dp)
                    .shadow(
                        elevation = 20.dp, // Adjust the elevation for a stronger shadow
                        shape = RectangleShape, // You can use different shapes if needed
                        clip = false // Ensure the shadow extends beyond the component
                    )
            ) {
                NavigationBar(
                    containerColor = Color.White,
                    contentColor = cyanAccent,
                ) {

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
                            if (currentDestination?.hierarchy?.any { it.route == MapPage.route } != true) {
                                navController.navigate(MapPage.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true

                                }
                            }


                        },
                        colors = navItemColors

                    )
                    NavigationBarItem(
                        icon = {
                            Icon(
                                Icons.Filled.Share,
                                contentDescription = "item"
                            )
                        },
                        label = { Text(stringResource(R.string.spaces)) },
                        selected = currentDestination?.hierarchy?.any { it.route == ConnectionSpace.route || it.route == ConnectedSpace.route } == true,
                        onClick = {
                            // Update spaceId from storage before checking
                            spaceViewModel.setSpaceId(spaceViewModel.secureStorage.getSpaceId())

                            if (spaceViewModel.spaceId.value == -1) {
                                spaceViewModel.fetchSpaces()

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

                        },
                        colors = navItemColors

                    )
                    NavigationBarItem(
                        icon = {
                            Icon(
                                Icons.Rounded.Settings,
                                contentDescription = "item"
                            )
                        },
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
                        },
                        colors = navItemColors

                    )

                }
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

    if (ownerResponseDialog) NewJoinRequestDialog(
        onDismiss = {
            setOwnerResponseDialogVisible(false)
            clearStoredData()
            spaceViewModel.clearConnectionStates()
            spaceViewModel.clearSocketData()


        }, onDecline = {
            setOwnerResponseDialogVisible(false)
            spaceViewModel.manageSpace(
                action = "decline", userId = newJoinRequest?.userId ?: storedUserId
            )
            clearStoredData()
            spaceViewModel.clearSocketData()


        }, onAccept = {
            setOwnerResponseDialogVisible(false)
            spaceViewModel.manageSpace(
                action = "accept", userId = newJoinRequest?.userId ?: storedUserId
            )
            spaceViewModel.clearSocketData()
            spaceViewModel.getLocationsFromSocket()
            clearStoredData()


        }, userName = newJoinRequest?.username ?: storedUsername
    )

    // Pending Join Requests Dialog
    if (pendingRequestsDialog) {
        val requests = when (pendingJoinRequestsState) {
            is ResultBody.Success -> (pendingJoinRequestsState as ResultBody.Success<List<JoinRequest>>).data
            else -> emptyList()
        }

        PendingJoinRequestsDialog(
            joinRequests = requests,
            processingRequests = processingRequests,
            onDismiss = {
                setPendingRequestsDialogVisible(false)
                setProcessingRequests(emptySet()) // Clear processing state when dialog is dismissed
            },
            onAccept = { request ->
                setProcessingRequests(processingRequests + (request.userId ?: 0))
                spaceViewModel.manageSpace(
                    action = "accept", userId = request.userId ?: 0
                )
                // Don't close dialog here, let the API response handle it
            },
            onDecline = { request ->
                setProcessingRequests(processingRequests + (request.userId ?: 0))
                spaceViewModel.manageSpace(
                    action = "decline", userId = request.userId ?: 0
                )
                // Don't close dialog here, let the API response handle it
            })
    }

}



