package com.mohsenniazmand.maptracer.presentation.ui.pages

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.APP_VERSION
import com.mohsenniazmand.maptracer.data.model.User
import com.mohsenniazmand.maptracer.presentation.ui.theme.darkAccent
import com.mohsenniazmand.maptracer.presentation.viewmodel.AuthViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.ResultBody
import com.mohsenniazmand.maptracer.util.supportWideScreen
import kotlinx.coroutines.delay

@Composable
fun SplashPage(
    onSplashToSelectLanguage: () -> Unit = {},
    onSplashToMainScreen: () -> Unit = {},
    authViewModel: AuthViewModel = hiltViewModel(),
    userViewModel: UserViewModel,
    spaceViewModel: SpaceViewModel

) {

    val tokenState by authViewModel.token.collectAsState()
    val userState by userViewModel.user.collectAsState()
    val errorState by userViewModel.errorState.collectAsState()
    val mContext = LocalContext.current;
    var errorHappen by remember { mutableStateOf(false) }

    when (errorState) {
        is Throwable -> {
            LaunchedEffect(Unit) {
                errorHappen=true
                Toast.makeText(
                    mContext,
                    "Error: ${errorState?.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        null -> { /* Default or empty state */
        }
    }

    LaunchedEffect(Unit) {
        delay(1000)
        if (tokenState?.isNotBlank() == true) {
            userViewModel.fetchUserFromServer()
        } else {
            onSplashToSelectLanguage()

        }
    }

    when (userState) {
        is ResultBody.Loading -> {
//                    LinearProgressIndicator(Modifier.fillMaxWidth())

        }

        is ResultBody.Success -> {
//                    Text()
            LaunchedEffect(key1 = userState) {
                val spaceId=(userState as ResultBody.Success<User>).data.spaceId
                if(spaceId!=null){
                    spaceViewModel.setSpaceId(spaceId)
                    spaceViewModel.getLastLocations()
                    spaceViewModel.connectSocket()
                }else{
                    spaceViewModel.stopLocationService(mContext)
                }

                onSplashToMainScreen()
            }
        }

        is ResultBody.Error -> {
            LaunchedEffect(Unit) {
                Toast.makeText(
                    mContext,
                    (userState as ResultBody.Error).message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        null -> {
            // No state yet, do nothing or show default UI
        }
    }

    Surface(modifier = Modifier
        .semantics { contentDescription = "Splash Screen" }
        .supportWideScreen()
        .clickable {

        }) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {


            Column(modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .fillMaxHeight(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Image(painter = painterResource(id = R.drawable.ic_new), contentDescription = null)
                Spacer(modifier = Modifier.height(100.dp))
                if(!errorHappen){
                    Box(Modifier.size(18.dp)) {
                        CircularProgressIndicator(strokeWidth = 2.dp)
                    }
                }else{
                    Button(
                        onClick = {
                            userViewModel.clearUserState()
                            userViewModel.clearErrorState()
                            errorHappen=false
                            userViewModel.fetchUserFromServer()
                        },
                        colors = ButtonDefaults.buttonColors(darkAccent),
//                        modifier = Modifier

                    ) {
                        Row {
                            Text(
                                text = stringResource(R.string.retry),
                                color = MaterialTheme.colorScheme.background
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Filled.Refresh, contentDescription = "item")
                        }
                    }
                }


            }


            Text(text= APP_VERSION, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(32.dp))


        }

    }
}