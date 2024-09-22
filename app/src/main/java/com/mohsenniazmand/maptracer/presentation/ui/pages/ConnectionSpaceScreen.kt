package com.mohsenniazmand.maptracer.presentation.ui.pages

import android.annotation.SuppressLint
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
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.model.Space
import com.mohsenniazmand.maptracer.presentation.ui.dialogs.CreateSpaceDialog
import com.mohsenniazmand.maptracer.presentation.ui.dialogs.JoinSpaceDialog
import com.mohsenniazmand.maptracer.presentation.ui.modal.SpaceOperationsModal
import com.mohsenniazmand.maptracer.presentation.ui.theme.offWhite
import com.mohsenniazmand.maptracer.presentation.ui.theme.primaryBlue
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.ResultBody
import com.mohsenniazmand.maptracer.util.supportWideScreen


@SuppressLint("SuspiciousIndentation")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectionSpaceScreen(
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
    val acceptMemberState by spaceViewModel.acceptMemberResponse.collectAsState()
    val declineMemberState by spaceViewModel.declineMemberResponse.collectAsState()
    val joinSpaceState by spaceViewModel.joinState.collectAsState()


    val spacesState by spaceViewModel.spacesListState.collectAsState()
    val spacesList = remember { mutableStateListOf<Space>() }
    val lazyListState = rememberLazyListState()
    LaunchedEffect(spacesState) {
        when (val result = spacesState) {
            is ResultBody.Success -> {
                result.data.let { data ->
                    if (data.currentPage == 1) {
                        spacesList.clear() // Clear list on initial load
                    }
                    spacesList.addAll(data.items)
                    spaceViewModel.currentPage = data.currentPage
                }
            }

            is ResultBody.Error -> {
                // Handle the error
            }

            is ResultBody.Loading -> {
                // Show loading indicator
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
        if (spaceViewModel.spaceId.value != null)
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
//                LaunchedEffect(Unit) {
//                    Toast.makeText(
//                        mContext,
//                        "Error: ${(currentSpaceState as ResultBody.Error).message}",
//                        Toast.LENGTH_LONG
//                    ).show()
//                }
        }

        null -> { /* Default or empty state */
        }
    }

    // Show Toast when new data is received
    LaunchedEffect(acceptMemberState?.timestamp) {
        acceptMemberState?.let { response ->
            Toast.makeText(
                mContext,
                response.message,
                Toast.LENGTH_SHORT
            ).show()
            spaceViewModel.disconnectSocket()
            spaceViewModel.connectSocket()
            spaceViewModel.startLocationService(mContext.applicationContext)
            spaceViewModel.setSpaceId(response.spaceId ?: 0)
            spaceViewModel.getSpaceInfo()
            spaceViewModel.getLastLocations()
            spaceViewModel.clearConnectionStates()
            spaceViewModel.getLocationsFromSocket()



        }

    }

    LaunchedEffect(declineMemberState?.timestamp) {
        declineMemberState?.let { response ->
            Toast.makeText(
                mContext,
                response.message,
                Toast.LENGTH_SHORT
            ).show()
            spaceViewModel.clearConnectionStates()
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
                    "Error: ${(joinSpaceState as ResultBody.Error).message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        null -> { /* Default or empty state */
        }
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

                (createSpaceState as ResultBody.Success<Space>).data.id?.let {
                    spaceViewModel.setSpaceId(
                        id = it
                    )
                }
                spaceViewModel.getSpaceInfo()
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

        null -> { /* Default or empty state */
        }
    }



    Scaffold (
        topBar = {
            if(spacesList.isNotEmpty())
            TopAppBar(
                modifier = Modifier.height(72.dp),

                title = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .height(90.dp),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center

                        ) {
                            Text(
                                text = stringResource(id = R.string.recently_created),
                                style = MaterialTheme.typography.titleLarge,

                                )

                        }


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
                Modifier
                    .fillMaxSize(),
//                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally

            ) {
                if (stateLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())


                if (spacesList.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(state = lazyListState) {
                        item {
                            Spacer(modifier = Modifier.height(32.dp))
                        }
                        items(spacesList) { space ->
                            Column {
                                SpaceItem(space, onSpaceClick = {
                                    spaceViewModel.clearConnectionStates()
                                    spaceName=space.name
                                    setJoinDialogVisible(true)
                                })
                                Spacer(modifier = Modifier.height(8.dp))
                            }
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
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = "asdasd",
                            Modifier.size(100.dp),
                            tint = primaryBlue
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                FloatingActionButton(
                    modifier = Modifier
                        .padding(32.dp),
                    onClick = {
                        spaceName=null
                        setSpaceOperationsModalVisible(true)
                    }

                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "asdasd")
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
    // Implement your item UI here
    Card(
        shape = RoundedCornerShape(16.dp), // 16dp corner radius
        colors = CardDefaults.cardColors(containerColor = Color.White), // White background
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp), // Add elevation
        onClick = onSpaceClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(horizontal = 16.dp)
//            .padding(16.dp) // Padding around the card

    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.space)+" : ${space.name}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 0.dp)
            )

            Text(
                text =stringResource(id = R.string.members_count)+ " : ${space.membersCount}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 0.dp)
            )


        }
    }
}