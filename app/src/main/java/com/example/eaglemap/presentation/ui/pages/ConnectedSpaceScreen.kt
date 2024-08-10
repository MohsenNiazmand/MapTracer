package com.example.eaglemap.presentation.ui.pages

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.eaglemap.data.model.Space
import com.example.eaglemap.data.model.SpaceMember
import com.example.eaglemap.presentation.viewmodel.SpaceViewModel
import com.example.eaglemap.util.ResultBody
import com.example.eaglemap.util.supportWideScreen

@Composable
fun ConnectedSpaceScreen(
    spaceViewModel: SpaceViewModel = hiltViewModel(),

    ) {
    val mContext = LocalContext.current
    var members by rememberSaveable { mutableStateOf(emptyList<SpaceMember>()) }
    var stateLoading by remember { mutableStateOf(false) }
    var spaceName by remember { mutableStateOf("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAA") }
    val currentSpaceState by spaceViewModel.viewState.collectAsState()



    Surface(modifier = Modifier.supportWideScreen()) {
        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 40.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

        }
        when (currentSpaceState) {
            is ResultBody.Loading -> {
                LaunchedEffect(Unit) {
                    stateLoading = true
                }
            }

            is ResultBody.Success -> {
                LaunchedEffect(Unit) {
                    stateLoading = false

                    spaceName= (currentSpaceState as ResultBody.Success<Space>).data.name.toString()
                    (currentSpaceState as ResultBody.Success<Space>).data.members.let {
                        if (it != null) {
                            members=it
                        }
                    }
                }

            }

            is ResultBody.Error -> {
                LaunchedEffect(Unit) {
                    stateLoading = false
                    Toast.makeText(
                        mContext,
                        "Error: ${(currentSpaceState as ResultBody.Error).message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            null -> { /* Default or empty state */
            }
        }
        if(stateLoading)
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(48.dp))


        Text(text = spaceName, style = MaterialTheme.typography.bodyLarge)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            items(members) { member ->
                MemberRow(member)
            }
        }

    }
}

@Composable
fun MemberRow(member: SpaceMember) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Text(text = "Name: ${member.username}")
        Text(text = "Role: ${member.userSpace?.role}")
    }
}