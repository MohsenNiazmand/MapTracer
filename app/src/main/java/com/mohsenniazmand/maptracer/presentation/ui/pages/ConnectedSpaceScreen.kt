package com.mohsenniazmand.maptracer.presentation.ui.pages

import android.annotation.SuppressLint
import android.app.Activity
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.TopAppBar
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.model.ManageUserSpaceResponse
import com.mohsenniazmand.maptracer.data.model.Space
import com.mohsenniazmand.maptracer.data.model.UploadSpaceImageResponse
import com.mohsenniazmand.maptracer.data.model.User
import com.mohsenniazmand.maptracer.presentation.ui.dialogs.MapTracerWarningDialog
import com.mohsenniazmand.maptracer.presentation.ui.modal.SpacePictureModal
import com.mohsenniazmand.maptracer.presentation.ui.theme.cyanAccent
import com.mohsenniazmand.maptracer.presentation.ui.theme.offWhite
import com.mohsenniazmand.maptracer.presentation.ui.theme.successGreen
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.ResultBody
import com.mohsenniazmand.maptracer.util.supportWideScreen
import com.yalantis.ucrop.UCrop
import java.util.Locale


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
    var currentSpace by remember { mutableStateOf<Space?>(null) }


    val currentSpaceState by spaceViewModel.spaceInfoState.collectAsState()
    val userState by userViewModel.user.collectAsState()
    val leaveSpaceStateSocket by spaceViewModel.leaveSpaceResponse.collectAsState()
    val removeMemberSpaceStateSocket by spaceViewModel.removeMemberResponse.collectAsState()
    val leaveSpaceStateApi by spaceViewModel.leaveState.collectAsState()
    val deleteSpaceStateApi by spaceViewModel.deleteState.collectAsState()
    val manageStateApi by spaceViewModel.manageState.collectAsState()
    val activeUsersList by spaceViewModel.activeUsers.collectAsState(initial = emptyList())

    var showSpacePictureModalSheet by remember { mutableStateOf(false) }
    if (showSpacePictureModalSheet) {
        SpacePictureModal(
            spaceViewModel = spaceViewModel,
            hasImage = (currentSpace?.imageUrl != null)
        ) {
            showSpacePictureModalSheet = false
        }
    }

    val activity = mContext as Activity

    // Launchers for space image selection and cropping
    val pickImageLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                spaceViewModel.onCropImage(it, activity)
            }
        }

    val takePictureLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
            if (success) {
                spaceViewModel.pickedImageUri.value?.let {
                    spaceViewModel.onCropImage(it, activity)
                }
            }
        }

    val uCropResultLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.let { intent ->
                val resultUri = UCrop.getOutput(intent)
                resultUri?.let { uri ->
                    spaceViewModel.uploadSpaceImage(uri, mContext)
                }
            }
        } else if (result.resultCode == UCrop.RESULT_ERROR) {
            val cropError = UCrop.getError(result.data!!)
            cropError?.printStackTrace()
        }
    }

    // Initialize launchers in ViewModel
    LaunchedEffect(Unit) {
        spaceViewModel.initLaunchers(pickImageLauncher, takePictureLauncher, uCropResultLauncher)
    }

    // Observe upload and delete results
    val uploadSpaceImageResult by spaceViewModel.uploadSpaceImageResult.collectAsState()
    val deleteSpaceImageResult by spaceViewModel.deleteSpaceImageResult.collectAsState()

    // Handle upload result
    when (uploadSpaceImageResult) {
        is ResultBody.Loading -> {
            LaunchedEffect(Unit) {
                stateLoading = true
            }
        }

        is ResultBody.Success -> {
            LaunchedEffect(key1 = uploadSpaceImageResult) {
                stateLoading = false
                val result = uploadSpaceImageResult as ResultBody.Success<UploadSpaceImageResponse>
                currentSpace = currentSpace?.copy(imageUrl = result.data.imageUrl)
            }
        }

        is ResultBody.Error -> {
            LaunchedEffect(key1 = uploadSpaceImageResult) {
                stateLoading = false
                Toast.makeText(
                    mContext,
                    "Error: ${(uploadSpaceImageResult as ResultBody.Error).message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        null -> {}
    }

    // Handle delete result
    when (deleteSpaceImageResult) {
        is ResultBody.Loading -> {
            LaunchedEffect(Unit) {
                stateLoading = true
            }
        }

        is ResultBody.Success -> {
            LaunchedEffect(key1 = deleteSpaceImageResult) {
                stateLoading = false
                // Update current space to remove image URL
                currentSpace = currentSpace?.copy(imageUrl = null)
            }
        }

        is ResultBody.Error -> {
            LaunchedEffect(key1 = deleteSpaceImageResult) {
                stateLoading = false
                Toast.makeText(
                    mContext,
                    "Error: ${(deleteSpaceImageResult as ResultBody.Error).message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        null -> {}
    }

    LaunchedEffect(key1 = leaveSpaceStateSocket?.timestamp) {
        leaveSpaceStateSocket?.let {
            if ((leaveSpaceStateSocket?.userId != userViewModel.userId))
                spaceViewModel.getSpaceInfo()
        }
    }
    LaunchedEffect(key1 = removeMemberSpaceStateSocket?.timestamp) {
        val userRole = (userState as? ResultBody.Success<User?>)?.data?.role

        removeMemberSpaceStateSocket?.let {
            if ((removeMemberSpaceStateSocket?.userId != userViewModel.userId) && userRole != "owner") {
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

                spaceViewModel.stopListenSpaceEvents(mContext);
                onLeaveSpace()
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
                spaceViewModel.stopListenSpaceEvents(mContext)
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
                currentSpace =
                    (currentSpaceState as ResultBody.Success<Space>).data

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
                modifier = Modifier.height(56.dp),
                title = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SpacePicture(imageUrl = currentSpace?.imageUrl, onClick = {
                                if ((userViewModel.userId == spaceViewModel.ownerId)) {
                                    showSpacePictureModalSheet = true
                                }
                            })
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = spaceName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable {
                                        spaceViewModel.getSpaceInfo()
                                        val userRole =
                                            (userState as? ResultBody.Success<User?>)?.data?.role
                                        if (userRole == "owner") {
                                            spaceViewModel.getPendingJoinRequests()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.sync),
                                    contentDescription = "Refresh space",
                                    modifier = Modifier.size(24.dp),
                                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
                                )
                            }

                            Spacer(Modifier.width(4.dp))

                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable { setLeaveDialogVisible(true) },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.exit),
                                    contentDescription = stringResource(R.string.item),
                                    modifier = Modifier.size(24.dp),
                                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
                                )
                            }

                        }


                    }
                },
                backgroundColor = offWhite,
                contentColor = MaterialTheme.colorScheme.onSurface,
                elevation = 1.dp,
            )
        },
        content = { paddingValues ->
            Surface(
                modifier = Modifier
                    .supportWideScreen()
                    .padding(paddingValues)
            ) {
                Column(

                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (stateLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) else Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                    )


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






                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(members.sortedByDescending { it.id == userViewModel.userId }) { member ->
                            MemberGridItem(
                                member = member,
                                onClick = { /* TODO: Handle click for grid item */ },
                                isOnline = activeUsersList?.contains(member.id) ?: false,
                                isCurrentUser = member.id == userViewModel.userId,
                                onLongClick = {
                                    if ((userViewModel.userId == spaceViewModel.ownerId) && member.role != "owner" && member.role != "admin") {
                                        selectedMember = member
                                        setRemoveDialogVisible(true)
                                    } else
                                        null
                                }
                            )
                        }
                    }

                }


            }

        }
    )

}

@Composable
fun MemberGridItem(
    member: User,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    isOnline: Boolean,
    isCurrentUser: Boolean = false
) {
    Box(

        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(60.dp)
            ) {
                UserPicture(imageUrl = member.profilePicture, isOnline = isOnline)
            }

            Spacer(modifier = Modifier.height(8.dp))



            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (member.role == "owner")
                    Image(
                        painter = painterResource(R.drawable.admin),
                        contentDescription = "Owner",
                        modifier = Modifier.size(16.dp),
                    )
                Text(
                    text = (member.username ?: "")
                        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }, // --- MODIFIED LINE ---
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = if (isCurrentUser) successGreen else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

        }
    }
}

@Composable
fun UserPicture(imageUrl: String?, isOnline: Boolean) {
    val painter = rememberAsyncImagePainter(
        ImageRequest.Builder(LocalContext.current).data(data = imageUrl)
            .apply(block = fun ImageRequest.Builder.() {
                transformations(CircleCropTransformation())
                placeholder(R.drawable.profile_place_holder)
                error(R.drawable.profile_place_holder)
                diskCachePolicy(CachePolicy.ENABLED)
                memoryCachePolicy(CachePolicy.ENABLED)
            }).build()
    )

    val painterState = painter.state

    Box(
        modifier = Modifier
            .size(60.dp)
            .clip(CircleShape)
            .background(Color.White)
            .then(if (isOnline) Modifier.border(2.dp, successGreen, CircleShape) else Modifier)
    ) {
        Image(
            painter = painter,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize() // Image fills its parent Box
        )

        if ((painterState is AsyncImagePainter.State.Loading)) CircularProgressIndicator(
            modifier = Modifier
                .align(Alignment.Center)
                .size(40.dp),
            color = cyanAccent,
            strokeWidth = 2.dp
        )
    }
}