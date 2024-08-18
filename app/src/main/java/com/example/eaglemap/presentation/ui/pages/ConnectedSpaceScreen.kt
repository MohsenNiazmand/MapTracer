package com.example.eaglemap.presentation.ui.pages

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
import androidx.compose.material.Button
import androidx.compose.material.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.example.eaglemap.R
import com.example.eaglemap.data.model.Space
import com.example.eaglemap.data.model.User
import com.example.eaglemap.presentation.ui.modal.EagleWarningDialog
import com.example.eaglemap.presentation.ui.modal.NewJoinRequestDialog
import com.example.eaglemap.presentation.ui.theme.yellow
import com.example.eaglemap.presentation.viewmodel.SpaceViewModel
import com.example.eaglemap.presentation.viewmodel.UserViewModel
import com.example.eaglemap.util.ResultBody
import com.example.eaglemap.util.supportWideScreen

@SuppressLint("SuspiciousIndentation")
@Composable
fun ConnectedSpaceScreen(
    onLeaveSpace: () -> Unit = {},
    spaceViewModel: SpaceViewModel, userViewModel: UserViewModel

) {
    val mContext = LocalContext.current
    var members by rememberSaveable { mutableStateOf(emptyList<User>()) }


//    var stateLoading by remember { mutableStateOf(false) }
    val (ownerResponseDialog, setOwnerResponseDialogVisible) = remember { mutableStateOf(false) }
    val (leaveDialog, setLeaveDialogVisible) = remember { mutableStateOf(false) }
    val (removeDialog, setRemoveDialogVisible) = remember { mutableStateOf(false) }
    var selectedMember by remember { mutableStateOf<User?>(null) }
    var spaceName by remember { mutableStateOf("") }


    val currentSpaceState by spaceViewModel.viewState.collectAsState()
    val userState by userViewModel.user.collectAsState()
    val connectionStatus by spaceViewModel.connectionStatus.collectAsState()
    val newJoinRequest by spaceViewModel.newJoinRequest.collectAsState()
    val userLeftResponse by spaceViewModel.userLeftResponse.collectAsState()
    val leaveSpaceState by spaceViewModel.leaveState.collectAsState()
    val deleteSpaceState by spaceViewModel.deleteState.collectAsState()
    val manageState by spaceViewModel.manageState.collectAsState()
    val manageSpaceResponse by spaceViewModel.manageSpaceResponse.collectAsState()


    LaunchedEffect(key1 = manageSpaceResponse?.action) {
        manageSpaceResponse?.let { response ->
            if (!response.message.isNullOrBlank()){
                Toast.makeText(
                    mContext,
                    response.message,
                    Toast.LENGTH_SHORT
                ).show()
            }

            if (response.action == "remove" && response.userId == userViewModel.userId) {
                spaceViewModel.setSpaceId(null)
                onLeaveSpace()
            }
            if (response.action == "delete") {
                spaceViewModel.setSpaceId(null)
                onLeaveSpace()

            }
            if ((response.action == "remove" && (response.userId != userViewModel.userId)) || response.action == "accept" || response.action == "leave") {
                spaceViewModel.viewSpace()

            }


        }
    }

    Surface(modifier = Modifier.supportWideScreen()) {
        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 40.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {



            LaunchedEffect(key1 = newJoinRequest) {
                newJoinRequest?.let {
                    if ((userState as ResultBody.Success<User>).data.role == "owner")
                        setOwnerResponseDialogVisible(true)
                }
            }

            LaunchedEffect(key1 =  userLeftResponse) {
                userLeftResponse?.let {
                    Toast.makeText(
                        mContext,
                        "${userLeftResponse?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    spaceViewModel.viewSpace()
                }
            }


            if (ownerResponseDialog && newJoinRequest?.username != null && newJoinRequest?.userId != null) NewJoinRequestDialog(
                onDismiss = { setOwnerResponseDialogVisible(false) },
                onDecline = {
                    spaceViewModel.manageSpace(
                        action = "decline", userId = newJoinRequest?.userId ?: 0
                    )

                },
                onAccept = {
                    spaceViewModel.manageSpace(
                        action = "accept",
                        userId = newJoinRequest?.userId ?: 0,
                    )
                },
                userName = newJoinRequest?.username ?: ""
            )

            if (leaveDialog) EagleWarningDialog(
                onDismiss = { setLeaveDialogVisible(false) },
                onAccept = {
                    if ((userState as ResultBody.Success<User>).data.role == "owner") {
                        spaceViewModel.deleteSpace()
                    } else {
                        spaceViewModel.leaveSpace()
                    }
                },
                onDecline = { setLeaveDialogVisible(false) },
                text = if ((userState as ResultBody.Success<User>).data.role == "owner")
                    "Are you sure to remove the space and leave?"
                else "Are you sure to leave this space?"
            )

            if (removeDialog) EagleWarningDialog(
                onDismiss = { setRemoveDialogVisible(false) },
                onAccept = {
                    spaceViewModel.manageSpace("remove", selectedMember?.id ?: 0)
                },
                onDecline = { setRemoveDialogVisible(false) },
                text = "Are you sure to Remove this user?",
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

            when (deleteSpaceState) {
                is ResultBody.Loading -> {
//                    LaunchedEffect(key1 = deleteSpaceState) {
//                        stateLoading = true
//                    }
                }

                is ResultBody.Success -> {
                    LaunchedEffect(key1 = deleteSpaceState) {
//                        stateLoading = false
                        spaceViewModel.setSpaceId(null)
                        onLeaveSpace()
                    }

                }

                is ResultBody.Error -> {
                    LaunchedEffect(key1 = deleteSpaceState) {
//                        stateLoading = false
                        Toast.makeText(
                            mContext,
                            "Error: ${(deleteSpaceState as ResultBody.Error).message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                null -> { /* Default or empty state */
                }
            }

            when (leaveSpaceState) {
                is ResultBody.Loading -> {
//                    LaunchedEffect(key1 = leaveSpaceState) {
//                        stateLoading = true
//                    }
                }

                is ResultBody.Success -> {
                    LaunchedEffect(key1 = leaveSpaceState) {
//                        stateLoading = false
                        spaceViewModel.setSpaceId(null)
                        onLeaveSpace()
                    }

                }

                is ResultBody.Error -> {
                    LaunchedEffect(key1 = leaveSpaceState) {
//                        stateLoading = false
                        Toast.makeText(
                            mContext,
                            "Error: ${(leaveSpaceState as ResultBody.Error).message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                null -> { /* Default or empty state */
                }
            }


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.End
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


            Text(text = "Connection Status: $connectionStatus")

            Button(onClick = {
                spaceViewModel.connectSocket()
            }) {
                Text(text = "Connect")
            }

            Button(onClick = {
                spaceViewModel.disconnectSocket()
            }) {
                Text(text = "DisConnect")
            }

            when (manageState) {
                is ResultBody.Loading -> {
                    LaunchedEffect(key1 =  manageState) {
//                        stateLoading = true
                    }
                }

                is ResultBody.Success -> {
                    LaunchedEffect(key1 =  manageState) {
//                        stateLoading = false
                        setOwnerResponseDialogVisible(false)
                        setRemoveDialogVisible(false)
                        spaceViewModel.viewSpace()

                    }

                }

                is ResultBody.Error -> {
                    LaunchedEffect(key1 = manageState) {
//                        stateLoading = false
                        setOwnerResponseDialogVisible(false)
                        setRemoveDialogVisible(false)
                        Toast.makeText(
                            mContext,
                            "Error: ${(manageState as ResultBody.Error).message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                null -> { /* Default or empty state */
                }
            }




            when (currentSpaceState) {
                is ResultBody.Loading -> {
//                    LaunchedEffect(key1 = currentSpaceState) {
//                        stateLoading = true
//                    }
                }

                is ResultBody.Success -> {
                    LaunchedEffect(key1 = currentSpaceState) {
//                        stateLoading = false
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
//                        stateLoading = false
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
//            if (stateLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(48.dp))


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(id = R.string.space_name) + " : ",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(text = spaceName, style = MaterialTheme.typography.titleLarge)
            }

            Spacer(modifier = Modifier.height(32.dp))


            LazyColumn(
                modifier = Modifier.padding(16.dp, 80.dp, 16.dp, 16.dp)
            ) {
                items(members) { member ->
                    MemberRow(member, onClick = {}, onLongClick = {
                        if ((userState as ResultBody.Success<User>).data.role == "owner" && member.role != "owner") {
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MemberRow(
    member: User, onClick: () -> Unit = {}, onLongClick: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(16.dp), // 16dp corner radius
        colors = CardDefaults.cardColors(containerColor = Color.White), // White background
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp), // Add elevation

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
                    .weight(1f)
                    .padding(8.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "Name: ${member.username}")
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Role: ${member.role}")
            }
            UserPicture(imageUrl = member.profilePicture)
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
                .size(140.dp), color = yellow
        )
    }
}