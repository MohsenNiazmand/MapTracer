package com.example.eaglemap.presentation.ui.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.eaglemap.R
import com.example.eaglemap.presentation.viewmodel.AuthViewModel
import com.example.eaglemap.presentation.viewmodel.UserViewModel
import com.example.eaglemap.util.supportWideScreen
import kotlinx.coroutines.delay

@Composable
fun SplashPage(
    onSplashToLogin: () -> Unit = {},
    onSplashToMainScreen: () -> Unit = {},
    authViewModel: AuthViewModel = hiltViewModel(),
    userViewModel: UserViewModel = hiltViewModel()


) {

    val tokenState by authViewModel.token.collectAsState()
    val userState by userViewModel.user.collectAsState()

    LaunchedEffect(Unit) {
        delay(2000)
        if (tokenState?.isNotBlank() == true) {
            onSplashToMainScreen()
            userViewModel.ggetUser()

        } else {
            onSplashToLogin()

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
            Image(painter = painterResource(id = R.drawable.eagle_ic), contentDescription = null)
            Button(onClick = {
                userViewModel.fetchUserFromServer()
            }) {
                Text(text ="ASDASDASD")
            }
            Spacer(modifier = Modifier.height(100.dp))
            Box(Modifier.size(18.dp)) {
                CircularProgressIndicator(strokeWidth = 2.dp)
            }
        }

    }
}