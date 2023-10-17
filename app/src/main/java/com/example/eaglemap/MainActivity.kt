package com.example.eaglemap

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.eaglemap.ui.theme.EagleMapTheme
import com.example.eaglemap.ui.theme.blacky
import com.example.eaglemap.ui.theme.whity
import com.example.eaglemap.ui.theme.yellow
import com.example.eaglemap.util.supportWideScreen
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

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
                    MapScreen()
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

//@Preview(showBackground = true, widthDp = 340)
//@Composable
//fun SplashPreview(){
//    EagleMapTheme {
//        SplashScreen()
//    }
//}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(){
    val mContext = LocalContext.current;
    var usernameText by remember { mutableStateOf(TextFieldValue("")) }
    var passwordText by remember { mutableStateOf(TextFieldValue("")) }
    Surface(modifier = Modifier.supportWideScreen()) {
        Column(modifier = Modifier
            .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
            ){

            Spacer(modifier = Modifier.height(60.dp))
            Text(text = "Welcome To", style = MaterialTheme.typography.headlineMedium)
            Text(text = "Eagle Map", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(30.dp))

            Box(modifier = Modifier.padding(start = 20.dp, bottom = 60.dp)) {
                Text(
                    text = "Login or Register", Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(value = usernameText,
                onValueChange = { it -> usernameText = it },
                label = ({ Text(text = "Username") }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            )
            OutlinedTextField(value = passwordText,
                onValueChange = { it -> passwordText = it },
                label = ({ Text(text = "Password") }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            )


            Column(
                Modifier
                    .fillMaxSize()
                    .padding(bottom = 40.dp, start = 20.dp, end = 20.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Button(
                    onClick = {

                        if (usernameText.text.isNotBlank() && passwordText.text.isNotBlank() ) {
//                            sharedPreferences.edit().putString("userName", usernameText.text).apply()
                            Toast.makeText(mContext, "Registration successful", Toast.LENGTH_SHORT)
                                .show()
//                            navController.navigate(Home.route) {
//                                popUpTo(0)
//                            }


                        } else {
                            Toast.makeText(
                                mContext,
                                "Registration unsuccessful. Please enter all data",
                                Toast.LENGTH_SHORT
                            ).show()
                        }


                    },
                    colors = ButtonDefaults.buttonColors(yellow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Login", color = blacky)
                }

            }




        }
    }
}


//@Preview(showBackground = true, widthDp = 340)
//@Composable
//fun LoginScreenPreview(){
//    EagleMapTheme{
//        LoginScreen()
//    }
//}




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectionSpaceScreen(){
    Surface(modifier = Modifier.supportWideScreen()) {
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement =  Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally

        ) {
            Icon(Icons.Rounded.Search, contentDescription = "asdasd", Modifier.size(100.dp), tint = yellow)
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
                              },
                    colors = ButtonDefaults.buttonColors(blacky),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Join space", color = whity)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                    },
                    colors = ButtonDefaults.buttonColors(yellow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Create Space as host", color = blacky)
                }

            }
    }
}



@Composable
fun  MapScreen(){


//    val markers = mutableListOf<Marker>()
//    @Composable
//    fun myMarker(position : LatLng,title:String?,snippet:String?) {
//        Marker(
//            state = MarkerState(position=position),
//            title =title,
//            snippet = snippet
//        )
//    }
    val singapore = LatLng(30.2514, 57.0655)
    val singapore3 = LatLng(30.2414, 57.0655)

    val markers = remember {
        mutableStateListOf(MarkerState(singapore), MarkerState(singapore3))
    }



    Surface(modifier = Modifier.supportWideScreen()) {
        val singapore = LatLng(30.2514, 57.0655)
        val cameraPositionState = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(singapore, 10f)
        }
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            onMapClick = {
                markers.add(
                    MarkerState(
                        position = it,

                    )
                )
            }
        ) {
            for (marker in markers) {
                Marker(
                    state = marker,
                    title = "Marker in Singapore"
                )
            }
        }
    }
}





@Preview(showBackground = true)
@Composable
fun ConnectionPreview(){
    ConnectionSpaceScreen()
}





@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

//@Preview(showBackground = true)
//@Composable
//fun GreetingPreview() {
//    EagleMapTheme {
//        Greeting("Android")
//    }
//}