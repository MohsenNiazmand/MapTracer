package com.example.eaglemap.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.eaglemap.ui.theme.blacky
import com.example.eaglemap.ui.theme.whity
import com.example.eaglemap.ui.theme.yellow
import com.example.eaglemap.util.PreferencesManager
import com.example.eaglemap.util.supportWideScreen

@Composable
fun ProfileScreen(navController: NavController,){
    val mContext = LocalContext.current;
    val preferencesManager = remember { PreferencesManager(mContext) }

    var usernameText by remember { mutableStateOf(("")) }
    var emailText by remember { mutableStateOf(("")) }
    usernameText= preferencesManager.getData("userName", "")
    emailText= preferencesManager.getData("password", "")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .supportWideScreen()
            .padding(16.dp)) {
            Text(text = "Profile", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth().padding(bottom = 48.dp))



        OutlinedTextField(
            readOnly = true,
            value = usernameText,
            onValueChange = { it -> usernameText = it },
            label = ({ Text(text = "Username") }),
            modifier = Modifier
                .fillMaxWidth()
        )



        OutlinedTextField(
            readOnly = true,
            value = emailText,
            onValueChange = { it -> emailText = it },
            label = ({ Text(text = "Email") }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )
        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {
//                showCreateModalSheet=true
            },
            colors = ButtonDefaults.buttonColors(blacky),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(top = 10.dp),
            shape = RoundedCornerShape(20),

        ) {
            Text(text = "Log out", color = whity)
            Spacer(modifier = Modifier.width(16.dp))
            Icon( Icons.Rounded.ExitToApp, contentDescription ="Exit Icon" )
        }
    }

}


@Composable
@Preview(showBackground = true, heightDp = 600)
fun  ProfilePreview(){
    val navController = rememberNavController()

    ProfileScreen(navController =navController )
}