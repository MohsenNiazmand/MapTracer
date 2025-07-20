package com.mohsenniazmand.maptracer.presentation.ui.pages

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.IconButton
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.model.ManageUserSpaceResponse
import com.mohsenniazmand.maptracer.data.model.Space
import com.mohsenniazmand.maptracer.data.model.User
import com.mohsenniazmand.maptracer.presentation.ui.dialogs.MapTracerWarningDialog
import com.mohsenniazmand.maptracer.presentation.ui.theme.cyanAccent
import com.mohsenniazmand.maptracer.presentation.ui.theme.offWhite
import com.mohsenniazmand.maptracer.presentation.ui.theme.softBlue
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.ResultBody
import com.mohsenniazmand.maptracer.util.supportWideScreen

@SuppressLint("SuspiciousIndentation")
@Composable
fun ConnectedSpaceScreen(
    onLeaveSpace: () -> Unit = {},
    spaceViewModel: SpaceViewModel, userViewModel: UserViewModel

) {
    val mContext = LocalContext.current
    var members by rememberSaveable { mutableStateOf(emptyList<User>()) }


    var stateLoading by remember { mutableStateOf(false) }
    val (leaveDialog, setLeaveDialogVisible) = remember { mutableStateOf(false) }
    val (removeDialog, setRemoveDialogVisible) = remember { mutableStateOf(false) }
    var selectedMember by remember { mutableStateOf<User?>(null) }
    var spaceName by remember { mutableStateOf("") }


    val currentSpaceState by spaceViewModel.spaceInfoState.collectAsState()
    val userState by userViewModel.user.collectAsState()
    val leaveSpaceStateSocket by spaceViewModel.leaveSpaceResponse.collectAsState()
    val removeMemberSpaceStateSocket by spaceViewModel.removeMemberResponse.collectAsState()
    val leaveSpaceStateApi by spaceViewModel.leaveState.collectAsState()
    val deleteSpaceStateApi by spaceViewModel.deleteState.collectAsState()
    val manageStateApi by spaceViewModel.manageState.collectAsState()
    val activeUsersList by spaceViewModel.activeUsers.collectAsState(initial = emptyList())



    LaunchedEffect(key1 = leaveSpaceStateSocket?.timestamp) {
        leaveSpaceStateSocket?.let {
            if ((leaveSpaceStateSocket?.userId != userViewModel.userId))
                spaceViewModel.getSpaceInfo()
        }
    }
    LaunchedEffect(key1 = removeMemberSpaceStateSocket?.timestamp) {
        val userRole=(userState as? ResultBody.Success<User>)?.data?.role

        removeMemberSpaceStateSocket?.let {
            if ((removeMemberSpaceStateSocket?.userId != userViewModel.userId) && userRole!="owner") {
                spaceViewModel.getSpaceInfo()
                spaceViewModel.clearSocketData()
            }
        }
    }

    when (deleteSpaceStateApi) {
        is ResultBody.Loading -> {
            LaunchedEffect(Unit) {
                stateLoading = true
            }
        }

        is ResultBody.Success -> {
            LaunchedEffect(key1 = deleteSpaceStateApi) {
                spaceViewModel.clearConnectionStates()
                spaceViewModel.clearSocketData()
                spaceViewModel.setSpaceId(-1)
                spaceViewModel.stopListenLocation();
                spaceViewModel.stopLocationService(mContext.applicationContext)
                stateLoading = false
            }

        }

        is ResultBody.Error -> {
            LaunchedEffect(key1 = deleteSpaceStateApi) {
                stateLoading = false
                Toast.makeText(
                    mContext,
                    "Error: ${(deleteSpaceStateApi as ResultBody.Error).message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        null -> { /* Default or empty state */
        }
    }


    when (leaveSpaceStateApi) {
        is ResultBody.Loading -> {
            LaunchedEffect(Unit) {
                stateLoading = true
            }
        }

        is ResultBody.Success -> {
            LaunchedEffect(key1 = leaveSpaceStateApi) {
                spaceViewModel.clearConnectionStates()
                spaceViewModel.setSpaceId(-1)
                spaceViewModel.clearSocketData()
                spaceViewModel.stopListenLocation()
                spaceViewModel.stopLocationService(mContext.applicationContext)
                stateLoading = false
                onLeaveSpace()
                spaceViewModel.fetchSpaces()
            }

        }

        is ResultBody.Error -> {
            LaunchedEffect(key1 = leaveSpaceStateApi) {
                stateLoading = false
                Toast.makeText(
                    mContext,
                    "Error: ${(leaveSpaceStateApi as ResultBody.Error).message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        null -> { /* Default or empty state */
        }
    }

    when (manageStateApi) {
        is ResultBody.Loading -> {
            LaunchedEffect(Unit) {
                stateLoading = true
            }
        }

        is ResultBody.Success -> {
            LaunchedEffect(key1 = manageStateApi) {
                setRemoveDialogVisible(false)
                spaceViewModel.clearSocketData()
                stateLoading = false
                if ((manageStateApi as ResultBody.Success<ManageUserSpaceResponse>).data.action == "remove") {
                    spaceViewModel.getSpaceInfo()
                    spaceViewModel.removeLocationUpdateByUserId(
                        (manageStateApi as ResultBody.Success<ManageUserSpaceResponse>).data.userId
                            ?: 0
                    )
                }

            }

        }

        is ResultBody.Error -> {
            LaunchedEffect(key1 = manageStateApi) {
                stateLoading = false
                setRemoveDialogVisible(false)
                Toast.makeText(
                    mContext,
                    "Error: ${(manageStateApi as ResultBody.Error).message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        null -> { /* Default or empty state */
        }
    }




    when (currentSpaceState) {
        is ResultBody.Loading -> {
            LaunchedEffect(Unit) {
                stateLoading = true
            }
        }

        is ResultBody.Success -> {
            LaunchedEffect(key1 = currentSpaceState) {
                stateLoading = false
                spaceName =
                    (currentSpaceState as ResultBody.Success<Space>).data.name.toString()
                (currentSpaceState as ResultBody.Success<Space>).data.members.let {
                    if (it != null) {
                        members = it
                    }
                }
            }

        }

        is ResultBody.Error -> {
            LaunchedEffect(key1 = currentSpaceState) {
                stateLoading = false
                spaceViewModel.stopLocationService(mContext.applicationContext)
                onLeaveSpace()
                Toast.makeText(
                    mContext,
                    "Error: ${(currentSpaceState as ResultBody.Error).message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        null -> { /* Default or empty state */
        }
    }

    LaunchedEffect(Unit) {
        spaceViewModel.connectSocket()
    }
    Scaffold(
        topBar = {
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
                                Row(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = stringResource(id = R.string.space_name) + " : ",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Text(text = spaceName, style = MaterialTheme.typography.titleLarge)
                                }

                            }
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    IconButton(onClick = {
                                        setLeaveDialogVisible(true)
                                    }) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ExitToApp,
                                            contentDescription = stringResource(R.string.item)
                                        )
                                    }
                                }


                        }


                    },
                    backgroundColor = offWhite,
                    elevation = 1.dp
                )
        },
        content = { paddingValues ->
            Surface(modifier = Modifier
                .supportWideScreen()
                .padding(paddingValues)) {
                Column(

                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (stateLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())


                    if (leaveDialog) MapTracerWarningDialog(
                        onDismiss = { setLeaveDialogVisible(false) },
                        onAccept = {
                            if (userViewModel.userId == spaceViewModel.ownerId) {
                                setLeaveDialogVisible(false)
                                spaceViewModel.deleteSpace()
                            } else {
                                setLeaveDialogVisible(false)
                                spaceViewModel.leaveSpace()
                            }
                        },
                        onDecline = { setLeaveDialogVisible(false) },
                        text = if (userViewModel.userId == spaceViewModel.ownerId)
                            stringResource(R.string.are_you_sure_to_remove_the_space_and_leave)
                        else stringResource(R.string.are_you_sure_to_leave_this_space)
                    )

                    if (removeDialog) MapTracerWarningDialog(
                        onDismiss = { setRemoveDialogVisible(false) },
                        onAccept = {
                            spaceViewModel.manageSpace("remove", selectedMember?.id ?: 0)
                        },
                        onDecline = { setRemoveDialogVisible(false) },
                        text = stringResource(R.string.are_you_sure_to_remove_this_user),
                        icon = {
                            Image(
                                modifier = Modifier.size(90.dp),
                                imageVector = ImageVector.vectorResource(id = R.drawable.trash),
                                colorFilter = ColorFilter.tint(
                                    color = Color.Red,
                                    blendMode = BlendMode.SrcIn
                                ),
                                contentDescription = "delete"
                            )
                        }
                    )







//            Button(onClick = {
//                spaceViewModel.connectSocket()
//            }) {
//                Text(text = "Connect")
//            }
//
//            Button(onClick = {
//                spaceViewModel.disconnectSocket()
//            }) {
//                Text(text = "DisConnect")
//            }


                    Spacer(modifier = Modifier.height(8.dp))


                    LazyColumn(
                        modifier = Modifier.padding(16.dp, 16.dp, 16.dp, 16.dp).fillMaxSize()
                    ) {
                        items(members.sortedByDescending { it.id == userViewModel.userId }) { member ->
                            MemberRow(member, onClick = {}, isOnline = activeUsersList?.contains(member.id) ?: false, isCurrentUser = member.id == userViewModel.userId, onLongClick = {
                                if ((userViewModel.userId == spaceViewModel.ownerId) && member.role != "owner" && member.role!="admin") {
                                    selectedMember = member
                                    setRemoveDialogVisible(true)
                                } else
                                    null

                            })
                        }
                    }

                }


            }

        }
    )

}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MemberRow(
    member: User, onClick: () -> Unit = {}, onLongClick: () -> Unit = {} , isOnline : Boolean, isCurrentUser: Boolean = false
) {
    Card(
        shape = RoundedCornerShape(16.dp), // 16dp corner radius
        colors = CardDefaults.cardColors(containerColor = if (isCurrentUser) softBlue else Color.White), // Blue background for current user
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), // Add elevation

        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp) // Padding around the card
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Column(
                modifier = Modifier
                    .weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "${stringResource(R.string.name)} : ${member.username}",)
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "${stringResource(R.string.role)} : ${member.role}", )

            }
            Box {
                UserPicture(imageUrl = member.profilePicture)
                if(!isOnline)
                Image(
                    painter = painterResource(id = R.drawable.no_wifi),
                    contentDescription = null,
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.BottomEnd),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}


@Composable
fun UserPicture(imageUrl: String?) {
    val painter = rememberAsyncImagePainter(
        ImageRequest.Builder(LocalContext.current).data(data = imageUrl)
            .apply(block = fun ImageRequest.Builder.() {
                transformations(CircleCropTransformation())
                placeholder(R.drawable.profile_place_holder)
                error(R.drawable.profile_place_holder)
                diskCachePolicy(CachePolicy.ENABLED)  // Enable disk caching
                memoryCachePolicy(CachePolicy.ENABLED)  // Enable memory caching
            }).build()
    )

    val painterState = painter.state

    Box(
        modifier = Modifier.size(80.dp)

    ) {
        Image(
            painter = painter,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
        )

        if ((painterState is AsyncImagePainter.State.Loading)) CircularProgressIndicator(
            modifier = Modifier
                .align(Alignment.Center)
                .size(140.dp), color = cyanAccent
        )
    }
}