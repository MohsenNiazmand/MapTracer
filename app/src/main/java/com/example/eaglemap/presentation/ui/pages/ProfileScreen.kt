package com.example.eaglemap.presentation.ui.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.eaglemap.R
import com.example.eaglemap.presentation.ui.navigation.Login
import com.example.eaglemap.presentation.ui.theme.blacky
import com.example.eaglemap.presentation.ui.theme.whity
import com.example.eaglemap.presentation.viewmodel.AuthViewModel
import com.example.eaglemap.presentation.viewmodel.UserViewModel
import com.example.eaglemap.util.PreferencesManager
import com.example.eaglemap.util.supportWideScreen

@Composable
fun ProfileScreen(
    parentNav: NavController,
    authViewModel: AuthViewModel = hiltViewModel(),
    userViewModel: UserViewModel = hiltViewModel()


) {
    val mContext = LocalContext.current;
    val preferencesManager = remember { PreferencesManager(mContext) }

    var usernameText by remember { mutableStateOf(("")) }
    var emailText by remember { mutableStateOf(("")) }
    usernameText = preferencesManager.getData("userName", "")
    emailText = preferencesManager.getData("password", "")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .supportWideScreen()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(id = R.string.profile),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Start,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 48.dp)
        )



        OutlinedTextField(
            readOnly = true,
            value = usernameText,
            onValueChange = { it -> usernameText = it },
            label = ({ Text(text = stringResource(id = R.string.username)) }),
            modifier = Modifier
                .fillMaxWidth()
        )



        OutlinedTextField(
            readOnly = true,
            value = emailText,
            onValueChange = { it -> emailText = it },
            label = ({ Text(text = stringResource(R.string.email)) }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )
        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {
//                authViewModel.logout()
//                parentNav.navigate(Login.route) {
//                    popUpTo(0)
//                }
                userViewModel.getUser()
            },
            colors = ButtonDefaults.buttonColors(blacky),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(top = 10.dp),
            shape = RoundedCornerShape(20),

            ) {
            Text(text = stringResource(R.string.log_out), color = whity)
            Spacer(modifier = Modifier.width(16.dp))
            Icon(Icons.Rounded.ExitToApp, contentDescription = "Exit Icon")
        }
    }

}


@Composable
@Preview(showBackground = true, heightDp = 600)
fun ProfilePreview() {
    val navController = rememberNavController()

    ProfileScreen(parentNav = navController)
}