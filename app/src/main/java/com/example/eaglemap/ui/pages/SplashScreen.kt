package com.example.eaglemap.ui.pages

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.eaglemap.R
import com.example.eaglemap.ui.navigation.Login
import com.example.eaglemap.util.supportWideScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.Timer
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.concurrent.schedule

@Composable
fun SplashPage(
    onSplashDone: () -> Unit = {},


) {


    Handler(Looper.getMainLooper()).postDelayed({
       onSplashDone()
    }, 2000)


//    Executors.newSingleThreadScheduledExecutor().schedule({
//        navController.navigate(Login.route){
//            popUpTo(0)
//        }
//    }, 2, TimeUnit.SECONDS)
//    runBlocking(Dispatchers.Default){
//        launch(Dispatchers.Main) {
//            delay(2000)
//            navController.navigate(Login.route)
//        }
//    }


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
            Spacer(modifier = Modifier.height(100.dp))
            Box(Modifier.size(18.dp)) {
                CircularProgressIndicator(strokeWidth = 2.dp)
            }
        }

    }
}