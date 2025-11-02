package com.mohsenniazmand.maptracer.presentation.ui.pages

import android.Manifest
import android.annotation.SuppressLint
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.model.Space
import com.mohsenniazmand.maptracer.presentation.ui.dialogs.CreateSpaceDialog
import com.mohsenniazmand.maptracer.presentation.ui.dialogs.JoinSpaceDialog
import com.mohsenniazmand.maptracer.presentation.ui.modal.SpaceOperationsModal
import com.mohsenniazmand.maptracer.presentation.ui.theme.errorRed
import com.mohsenniazmand.maptracer.presentation.ui.theme.offWhite
import com.mohsenniazmand.maptracer.presentation.ui.theme.primaryBlue
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.PermissionBox
import com.mohsenniazmand.maptracer.util.ResultBody
import com.mohsenniazmand.maptracer.util.supportWideScreen


@Composable
fun ConnectionSpaceScreen(
    onJoinDone: () -> Unit = {},
    spaceViewModel: SpaceViewModel = hiltViewModel(),
    userViewModel: UserViewModel
){
    val highApiPermission = listOf(
        Manifest.permission.POST_NOTIFICATIONS,
        Manifest.permission.FOREGROUND_SERVICE,
        Manifest.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
        Manifest.permission.ACTIVITY_RECOGNITION,

    )

    PermissionBox(
        permissions =
            (
                    listOf(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    ) ) +
                    (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) highApiPermission else listOf()),
        requiredPermissions =
            (
                    listOf(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        Manifest.permission.ACTIVITY_RECOGNITION,

                    ) ) + (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) highApiPermission else listOf()),
        onGranted = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                PermissionBox(permissions =listOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION)) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        PermissionBox(permissions =  listOf(Manifest.permission.FOREGROUND_SERVICE_LOCATION)) {
                            ConnectionSpaceUi(
                                onJoinDone = onJoinDone,
                                spaceViewModel = spaceViewModel,
                                userViewModel= userViewModel,
                            )
                        }
                    } else {
                        ConnectionSpaceUi(
                            onJoinDone = onJoinDone,
                            spaceViewModel = spaceViewModel,
                            userViewModel= userViewModel,
                        )
                    }
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    PermissionBox(permissions =  listOf(Manifest.permission.FOREGROUND_SERVICE_LOCATION) ) {
                        ConnectionSpaceUi(
                            onJoinDone = onJoinDone,
                            spaceViewModel = spaceViewModel,
                            userViewModel= userViewModel,
                        )
                    }
                } else {
                    ConnectionSpaceUi(
                        onJoinDone = onJoinDone,
                        spaceViewModel = spaceViewModel,
                        userViewModel= userViewModel,
                    )
                }
            }
        },
    )
}

@SuppressLint("SuspiciousIndentation")
@Composable
fun ConnectionSpaceUi(
    onJoinDone: () -> Unit = {},
    spaceViewModel: SpaceViewModel = hiltViewModel(),
    userViewModel: UserViewModel
) {
    val mContext = LocalContext.current

    var (createDialog, setCreateDialogVisible) = remember { mutableStateOf(false) }
    var (joinDialog, setJoinDialogVisible) = remember { mutableStateOf(false) }
    var (spaceOperationsModal, setSpaceOperationsModalVisible) = remember { mutableStateOf(false) }


    var spaceName by remember { mutableStateOf<String?>(null) }


    var stateLoading by remember { mutableStateOf(false) }

    val createSpaceState by spaceViewModel.createState.collectAsState()
    val currentSpaceState by spaceViewModel.spaceInfoState.collectAsState()
    val declineMemberState by spaceViewModel.declineMemberResponse.collectAsState()
    val joinSpaceState by spaceViewModel.joinState.collectAsState()


    val spacesState by spaceViewModel.spacesListState.collectAsState()
    val spacesList = remember { mutableStateListOf<Space>() }
    val lazyListState = rememberLazyListState()
    LaunchedEffect(spacesState) {
        when (val result = spacesState) {
            is ResultBody.Success -> {
                stateLoading = false

                result.data.let { data ->
                    if (data.currentPage == 1) {
                        spacesList.clear()
                    }
                    spacesList.addAll(data.items)
                    spaceViewModel.currentPage = data.currentPage
                }
            }

            is ResultBody.Error -> {
                stateLoading = false
            }

            is ResultBody.Loading -> {
                stateLoading = true
            }

            null ->{}
        }
    }


    LaunchedEffect(lazyListState) {
        snapshotFlow { lazyListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastVisibleItemIndex ->
                if (spacesState is ResultBody.Success<*>) {
                    if (lastVisibleItemIndex != null && lastVisibleItemIndex >= spacesList.size - 1 && (spacesState !is ResultBody.Loading)) {
                        spaceViewModel.fetchMoreSpaces()
                    }
                }
            }
    }




    LaunchedEffect(Unit) {
        if (spaceViewModel.spaceId.value != -1)
            spaceViewModel.getSpaceInfo()
    }

    when (currentSpaceState) {
        is ResultBody.Loading -> {
            LaunchedEffect(key1 = currentSpaceState) {
                stateLoading = true
            }
        }

        is ResultBody.Success -> {
            LaunchedEffect(key1 = currentSpaceState) {
                onJoinDone()
                stateLoading = false
            }
        }

        is ResultBody.Error -> {
            LaunchedEffect(key1 = currentSpaceState) {
                stateLoading = false
            }
        }

        null -> { }
    }



    LaunchedEffect(declineMemberState?.timestamp) {
        declineMemberState?.let { response ->
            if(userViewModel.userId==response.userId){
                Toast.makeText(
                    mContext,
                    mContext.getString(R.string.your_join_request_declined),
                    Toast.LENGTH_SHORT
                ).show()
                //not important for now !!
//                spaceViewModel.stopListenAcceptionEvents()
            }
            spaceViewModel.clearConnectionStates()
            spaceViewModel.clearSocketData()
        }
    }



    if (createDialog) {
        CreateSpaceDialog(spaceViewModel = spaceViewModel, onDismiss = {
            setCreateDialogVisible(false)
        })
    }
    if (joinDialog) {
        JoinSpaceDialog(spaceViewModel = spaceViewModel, onDismiss = {
            setJoinDialogVisible(false)

        },
            joinSpaceName = spaceName
        )
    }


    when (joinSpaceState) {
        is ResultBody.Loading -> {
            LaunchedEffect(key1 = joinSpaceState) {
                stateLoading = true
            }
        }

        is ResultBody.Success -> {
            setJoinDialogVisible(false)
            LaunchedEffect(key1 = joinSpaceState) {
                stateLoading = false
                Toast.makeText(
                    mContext,
                    mContext.getString(R.string.request_sent_successfully),
                    Toast.LENGTH_SHORT
                ).show()

            }
        }

        is ResultBody.Error -> {
            LaunchedEffect(key1 = joinSpaceState) {
                stateLoading = false
                Toast.makeText(
                    mContext,
                    (joinSpaceState as ResultBody.Error).message,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        null -> { }
    }


    when (createSpaceState) {
        is ResultBody.Loading -> {
            LaunchedEffect(key1 = createSpaceState) {
                stateLoading = true
            }
        }

        is ResultBody.Success -> {
            setCreateDialogVisible(false)
            stateLoading = false

            LaunchedEffect(key1 = createSpaceState) {
                spaceViewModel.clearConnectionStates()
                (createSpaceState as ResultBody.Success<Space>).data.id?.let {
                    spaceViewModel.setSpaceId(
                        id = it
                    )
                }
                userViewModel.fetchUserFromServer()
                spaceViewModel.getSpaceInfo()
                spaceViewModel.listenSpaceEvents()
                spaceViewModel.startLocationService(mContext.applicationContext)
            }
        }

        is ResultBody.Error -> {
            LaunchedEffect(key1 = createSpaceState) {
                stateLoading = false
                Toast.makeText(
                    mContext,
                    "Error: ${(createSpaceState as ResultBody.Error).message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        null -> { }
    }



    Scaffold (
        topBar = {
            if (spacesList.isNotEmpty())
            TopAppBar(
                modifier = Modifier.height(56.dp),
                title = {
                    Box(
                        modifier = Modifier.fillMaxSize(), // Removed height, let TopAppBar handle it
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (spacesList.isNotEmpty()) stringResource(id = R.string.recently_created) else "", // Show title only if list is not empty
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                },
                backgroundColor = offWhite,
                elevation = 1.dp
            )
        },

        content = {paddingValues ->
            Surface(
                modifier = Modifier
                    .supportWideScreen()
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (stateLoading) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }

                    if (spacesList.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp)) // Initial spacing before list items
                        LazyColumn(state = lazyListState, modifier = Modifier.fillMaxSize()) { // Make LazyColumn fill remaining space
                            items(spacesList) { space ->
                                SpaceItem(space, onSpaceClick = {
                                    spaceViewModel.clearConnectionStates()
                                    spaceName=space.name
                                    setJoinDialogVisible(true)
                                })
                                Spacer(modifier = Modifier.height(16.dp)) // Consistent spacing between items
                            }

                            item {
                                if (spacesState is ResultBody.Loading) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp)
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                                    }
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = "Search Icon", // Hardcoded contentDescription
                                modifier = Modifier.size(100.dp),
                                tint = primaryBlue
                            )
                        }
                    }
                }

                Column( // Column for FAB - positioned over content
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 16.dp, end = 16.dp), // Adjusted padding for FAB
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.End
                ) {
                    FloatingActionButton(
                        onClick = {
                            spaceName=null
                            setSpaceOperationsModalVisible(true)
                        }
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Icon") // Hardcoded contentDescription
                    }
                }

                if (spaceOperationsModal)
                    SpaceOperationsModal(onDismiss = {
                        setSpaceOperationsModalVisible(false)
                    },
                        onJoinClick = {
                            spaceViewModel.clearConnectionStates()
                            setSpaceOperationsModalVisible(false)
                            setJoinDialogVisible(true)
                        },
                        onCreateClick = {
                            spaceViewModel.clearConnectionStates()
                            setSpaceOperationsModalVisible(false)
                            setCreateDialogVisible(true)
                        }
                    )
            }
        })
}

@Composable
fun SpaceItem(space: Space,onSpaceClick: () -> Unit) {

    val isFull = (space.membersCount ?: 0) >= 10
    Card(
        shape = RoundedCornerShape(12.dp), // Consistent 12dp corner radius
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), // Use theme surface color
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), // Consistent elevation
        onClick = if (isFull) { {} } else onSpaceClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp) // Consistent height
            .padding(horizontal = 24.dp) // Consistent horizontal padding
            .padding(vertical = 4.dp) // Small vertical padding to visually separate cards
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp), // Padding inside the card
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.space) + " : ${space.name}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface // Consistent text color
            )

            Text(
                text = if(isFull) stringResource(R.string.full_capacity) else stringResource(id = R.string.members_count) + " : ${space.membersCount}",
                style = MaterialTheme.typography.bodyLarge.copy(color = if(isFull) errorRed else MaterialTheme.colorScheme.onSurfaceVariant), // Use onSurfaceVariant for members count color
            )
        }
    }
}