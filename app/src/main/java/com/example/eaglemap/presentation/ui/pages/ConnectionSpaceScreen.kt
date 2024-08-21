package com.example.eaglemap.presentation.ui.pages

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.eaglemap.R
import com.example.eaglemap.data.model.Space
import com.example.eaglemap.presentation.ui.dialogs.CreateSpaceDialog
import com.example.eaglemap.presentation.ui.dialogs.JoinSpaceDialog
import com.example.eaglemap.presentation.ui.theme.blacky
import com.example.eaglemap.presentation.ui.theme.whity
import com.example.eaglemap.presentation.ui.theme.yellow
import com.example.eaglemap.presentation.viewmodel.SpaceViewModel
import com.example.eaglemap.presentation.viewmodel.UserViewModel
import com.example.eaglemap.util.ResultBody
import com.example.eaglemap.util.supportWideScreen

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


    var stateLoading by remember { mutableStateOf(false) }

    val createSpaceState by spaceViewModel.createState.collectAsState()
    val currentSpaceState by spaceViewModel.spaceInfoState.collectAsState()
    val acceptMemberState by spaceViewModel.acceptMemberResponse.collectAsState()
    val declineMemberState by spaceViewModel.declineMemberResponse.collectAsState()
    val joinSpaceState by spaceViewModel.joinState.collectAsState()


    LaunchedEffect(Unit) {
        if(spaceViewModel.spaceId.value!=null)
        spaceViewModel.getSpaceInfo()
    }

    when (currentSpaceState) {
        is ResultBody.Loading -> {
            LaunchedEffect(key1=currentSpaceState) {
                    stateLoading = true
            }
        }

        is ResultBody.Success -> {
            LaunchedEffect(key1=currentSpaceState) {
                onJoinDone()
                stateLoading=false
            }

        }

        is ResultBody.Error -> {
            LaunchedEffect(key1=currentSpaceState) {
                stateLoading=false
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
            spaceViewModel.startLocationService(mContext.applicationContext)
            spaceViewModel.setSpaceId(response.spaceId ?: 0)
            spaceViewModel.getSpaceInfo()

        }

    }

    LaunchedEffect(declineMemberState?.timestamp) {
        declineMemberState?.let { response ->
            Toast.makeText(
                mContext,
                response.message,
                Toast.LENGTH_SHORT
            ).show()
        }

    }



    if (createDialog) {
        CreateSpaceDialog(spaceViewModel=spaceViewModel, onDismiss = {
            setCreateDialogVisible(false)
        })
    }
    if (joinDialog) {
        JoinSpaceDialog(spaceViewModel = spaceViewModel, onDismiss = {
            setJoinDialogVisible(false)

        })
    }


    when (joinSpaceState) {
        is ResultBody.Loading -> {
            LaunchedEffect(key1 =  joinSpaceState) {
                    stateLoading = true
            }
        }

        is ResultBody.Success -> {
            setJoinDialogVisible(false)
            LaunchedEffect(key1 =  joinSpaceState) {
                stateLoading = false
                Toast.makeText(
                    mContext,
                    "Request Sent Successfully",
                    Toast.LENGTH_SHORT
                ).show()

            }

        }

        is ResultBody.Error -> {
            LaunchedEffect(key1 =  joinSpaceState) {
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
            LaunchedEffect(key1=createSpaceState) {
                    stateLoading = true
            }
        }

        is ResultBody.Success -> {
            setCreateDialogVisible(false)
            stateLoading = false

            LaunchedEffect(key1=createSpaceState) {
//                    Toast.makeText(
//                        mContext,
//                        "Successfully",
//                        Toast.LENGTH_SHORT
//                    ).show()
                (createSpaceState as ResultBody.Success<Space>).data.id?.let { spaceViewModel.setSpaceId(id = it) }
                spaceViewModel.getSpaceInfo()
                spaceViewModel.startLocationService(mContext.applicationContext)
            }

        }

        is ResultBody.Error -> {
            LaunchedEffect(key1=createSpaceState) {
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




    Surface(modifier = Modifier.supportWideScreen()) {



        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally

            ) {
                if (stateLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(120.dp))
                Icon(
                    Icons.Rounded.Search,
                    contentDescription = "asdasd",
                    Modifier.size(100.dp),
                    tint = yellow
                )
            }
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(bottom = 40.dp, start = 20.dp, end = 20.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Button(
                onClick = {
                    spaceViewModel.clearConnectionStates()
                    setJoinDialogVisible(true)
                },
                colors = ButtonDefaults.buttonColors(blacky),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.join_space), color = whity)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    spaceViewModel.clearConnectionStates()
                    setCreateDialogVisible(true)
                },
                colors = ButtonDefaults.buttonColors(yellow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.create_space_as_host), color = blacky)
            }

        }

        if (createSpaceState is ResultBody.Loading )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .zIndex(1f),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(50.dp),
                color = Color.White,
                strokeWidth = 4.dp
            )
        }
    }

}