package com.mohsenniazmand.maptracer.presentation.ui.pages

import android.Manifest
import android.annotation.SuppressLint
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.TabRowDefaults.Divider
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.model.Space
import com.mohsenniazmand.maptracer.presentation.ui.dialogs.CreateSpaceDialog
import com.mohsenniazmand.maptracer.presentation.ui.dialogs.JoinSpaceDialog
import com.mohsenniazmand.maptracer.presentation.ui.modal.SpaceOperationsModal
import com.mohsenniazmand.maptracer.presentation.ui.theme.errorRed
import com.mohsenniazmand.maptracer.presentation.ui.theme.neutral100
import com.mohsenniazmand.maptracer.presentation.ui.theme.offWhite
import com.mohsenniazmand.maptracer.presentation.ui.theme.primaryBlue
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.PermissionBox
import com.mohsenniazmand.maptracer.util.ResultBody
import com.mohsenniazmand.maptracer.util.getCurrentLocation
import com.mohsenniazmand.maptracer.util.supportWideScreen


@Composable
fun ConnectionSpaceScreen(
    onJoinDone: () -> Unit = {},
    spaceViewModel: SpaceViewModel = hiltViewModel(),
    userViewModel: UserViewModel
) {
    val highApiPermission = listOf(
        Manifest.permission.POST_NOTIFICATIONS,
        Manifest.permission.FOREGROUND_SERVICE,
        Manifest.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,

        )

    PermissionBox(
        permissions =
            (
                    listOf(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    )) +
                    (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) highApiPermission else listOf()),
        requiredPermissions =
            (
                    listOf(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,

                        )) + (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) highApiPermission else listOf()),
        onGranted = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                PermissionBox(permissions = listOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION)) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        PermissionBox(permissions = listOf(Manifest.permission.FOREGROUND_SERVICE_LOCATION)) {
                            ConnectionSpaceUi(
                                onJoinDone = onJoinDone,
                                spaceViewModel = spaceViewModel,
                                userViewModel = userViewModel,
                            )
                        }
                    } else {
                        ConnectionSpaceUi(
                            onJoinDone = onJoinDone,
                            spaceViewModel = spaceViewModel,
                            userViewModel = userViewModel,
                        )
                    }
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    PermissionBox(permissions = listOf(Manifest.permission.FOREGROUND_SERVICE_LOCATION)) {
                        ConnectionSpaceUi(
                            onJoinDone = onJoinDone,
                            spaceViewModel = spaceViewModel,
                            userViewModel = userViewModel,
                        )
                    }
                } else {
                    ConnectionSpaceUi(
                        onJoinDone = onJoinDone,
                        spaceViewModel = spaceViewModel,
                        userViewModel = userViewModel,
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
    val lazyGridState = rememberLazyGridState()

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

            null -> {}
        }
    }


    LaunchedEffect(lazyGridState) {
        snapshotFlow { lazyGridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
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

        null -> {}
    }



    LaunchedEffect(declineMemberState?.timestamp) {
        declineMemberState?.let { response ->
            if (userViewModel.userId == response.userId) {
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
        JoinSpaceDialog(
            spaceViewModel = spaceViewModel, onDismiss = {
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

        null -> {}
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
                getCurrentLocation(mContext) {}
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

        null -> {}
    }



    Scaffold(
        topBar = {
            if (spacesList.isNotEmpty())
                TopAppBar(
                    modifier = Modifier.height(56.dp),
                    title = {
                        Box(
                            modifier = Modifier.fillMaxSize(), // Removed height, let TopAppBar handle it
                            contentAlignment = Alignment.CenterStart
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

        content = { paddingValues ->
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
                    }else{
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                        )
                    }

                    if (spacesList.isNotEmpty()) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            itemsIndexed(spacesList) {index, space ->
                                SpaceItem(space, onSpaceClick = {
                                    spaceViewModel.clearConnectionStates()
                                    spaceName = space.name
                                    setJoinDialogVisible(true)
                                })
                                if (index < spacesList.lastIndex) {
                                    Divider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        thickness = 1.dp
                                    )
                                }
                            }

                            item {
                                if (spacesState is ResultBody.Loading) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.align(
                                                Alignment.Center
                                            )
                                        )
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
                            spaceName = null
                            setSpaceOperationsModalVisible(true)
                        }
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = "Add Icon"
                        ) // Hardcoded contentDescription
                    }
                }

                if (spaceOperationsModal)
                    SpaceOperationsModal(
                        onDismiss = {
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
fun SpaceItem(space: Space, onSpaceClick: () -> Unit) {

    val isFull = (space.membersCount ?: 0) >= 10
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable(
                enabled = !isFull,
                onClick = onSpaceClick,
                indication = ripple(
                    bounded = true,
                    color = primaryBlue
                ),
                interactionSource = remember { MutableInteractionSource() }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical =  12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
       ){
                SpacePicture(
                    imageUrl = space.imageUrl ?: "",
                    size = 48.dp,
                )

                Spacer(Modifier.width(8.dp))

                Column(verticalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = "${space.name}",
                        style = MaterialTheme.typography.titleMedium, // Slightly larger font for name
                        textAlign = TextAlign.Start,
                        maxLines = 1 // Ensure name stays on one line
                    )
                    Spacer(Modifier.height(4.dp))


                    Text(
                        text = if (isFull) stringResource(R.string.full_capacity) else "${space.membersCount} " + if (space.membersCount == 1) stringResource(
                            id = R.string.member
                        ) else stringResource(id = R.string.members),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (isFull) errorRed else MaterialTheme.colorScheme.onSurfaceVariant // Use errorRed if full
                        ),
                        textAlign = TextAlign.Start,
                    )
                }
            }

            Image(
                painter = painterResource(id = R.drawable.encrypted),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )


        }
    }
}


@Composable
fun SpacePicture(
    imageUrl: String?,
    onClick: (() -> Unit)? = null,
    size: Dp? = null
) {
    val actualSize = size ?: 40.dp
    val context = LocalContext.current
    val paddingForPlaceholder = 8.dp

    val painter = rememberAsyncImagePainter(
        ImageRequest.Builder(context)
            .data(imageUrl)
            .transformations(CircleCropTransformation())
            .placeholder(R.drawable.group)
            .error(R.drawable.group)
            .diskCachePolicy(CachePolicy.ENABLED)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .build()
    )

    val isPlaceholderVisible = painter.state is AsyncImagePainter.State.Loading ||
            painter.state is AsyncImagePainter.State.Error

    var modifier = Modifier
        .size(actualSize)
        .clip(CircleShape)
        .background(neutral100)

    if (onClick != null) {
        modifier = modifier.clickable(
            onClick = onClick,
            indication = ripple(bounded = false),
            interactionSource = remember { MutableInteractionSource() }
        )
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val imageModifier = if (isPlaceholderVisible) {
            Modifier
                .fillMaxSize()
                .padding(paddingForPlaceholder)
        } else {
            Modifier.fillMaxSize()
        }

        Image(
            painter = painter,
            contentDescription = "profile_picture_content_desc",
            contentScale = ContentScale.Crop,
            modifier = imageModifier
        )
    }
}
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ConnectionSpacePreview() {
    // Mock data
    val fakeSpaces = listOf(
        Space(
            id = 1,
            name = "Design Team",
            imageUrl = "Design Team",
            password = "",
            membersCount = 4,
            ownerId = 1,
            members = emptyList(),
            updatedAt = "",
            createdAt = ""
        ),
        Space(
            id = 2,
            name = "Developers Hub",
            imageUrl = "Design Team",
            password = "",
            membersCount = 10,
            ownerId = 2,
            members = emptyList(),
            updatedAt = "",
            createdAt = ""
        ),
        Space(
            id = 3,
            name = "Marketing",
            imageUrl = "Design Team",
            password = "",
            membersCount = 6,
            ownerId = 2,
            members = emptyList(),
            updatedAt = "",
            createdAt = ""
        ),
    )

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Recently Created",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    textAlign = TextAlign.Center
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    itemsIndexed(fakeSpaces) { index,space ->
                        SpaceItem(space = space, onSpaceClick = {})
                        if (index < fakeSpaces.lastIndex) {
                            Divider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = Color.LightGray,
                                thickness = 1.dp
                            )
                        }
                    }
                }
            }
        }
    }
}