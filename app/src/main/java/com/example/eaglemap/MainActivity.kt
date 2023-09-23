package com.example.eaglemap

import android.content.res.Resources.Theme
import android.os.Bundle
import android.window.SplashScreen
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.eaglemap.ui.theme.EagleMapTheme
import com.example.eaglemap.util.supportWideScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EagleMapTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SplashScreen()
                }
            }
        }
    }
}


@Composable
fun SplashScreen(){
    Surface(modifier = Modifier.supportWideScreen()) {
        Column(modifier = Modifier
            .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
            ) {
            Image(painter = painterResource(id = R.drawable.eagle_ic), contentDescription = null)
            Spacer(modifier = Modifier.height(100.dp))
            Box (Modifier.size(18.dp)){
                CircularProgressIndicator(strokeWidth = 2.dp)
            }
        }
        
    }
}

@Preview(showBackground = true, widthDp = 340)
@Composable
fun SplashPreview(){
    EagleMapTheme {
        SplashScreen()
    }
}

@Composable
fun LoginScreen(){
    Surface(modifier = Modifier.supportWideScreen()) {
        Column(modifier = Modifier
            .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
            ){
            
            Spacer(modifier = Modifier.height(60.dp))
            Text(text = "Welcome To", style = MaterialTheme.typography.headlineMedium)
            Text(text = "Eagle Map", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)

            
            
            
        }
    }
}
@Preview(showBackground = true, widthDp = 340)
@Composable
fun LoginScreenPreview(){
    EagleMapTheme{
        LoginScreen()
    }
}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    EagleMapTheme {
        Greeting("Android")
    }
}