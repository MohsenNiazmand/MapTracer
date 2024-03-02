package com.example.eaglemap.ui.pages


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.eaglemap.R
import com.example.eaglemap.ui.navigation.MainScreen
import com.example.eaglemap.ui.theme.blacky
import com.example.eaglemap.ui.theme.yellow
import com.example.eaglemap.util.supportWideScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SingInScreen(navController: NavController){
    val mContext = LocalContext.current;
    var usernameText by remember { mutableStateOf(TextFieldValue("")) }
    var emailText by remember { mutableStateOf(TextFieldValue("")) }
    var emailConfirmationCodeText by remember { mutableStateOf(TextFieldValue("")) }
    var passwordText by remember { mutableStateOf(TextFieldValue("")) }
    var confirmPasswordText by remember { mutableStateOf(TextFieldValue("")) }
    var emailConfirmed by remember { mutableStateOf(false) }


    Surface(modifier = Modifier.supportWideScreen()) {
        Column(modifier = Modifier
            .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ){

            Text(text = stringResource(R.string.create_account), style = MaterialTheme.typography.headlineMedium)
            Text(text = stringResource(R.string.please_enter_valid_information_to_access_your_dashboard), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(48.dp))

//            Box(modifier = Modifier.padding(start = 20.dp, bottom = 60.dp)) {
//                Text(
//                    text = "Login or Register", Modifier.fillMaxWidth()
//                )
//            }
            if(emailConfirmed)
            Column {
                OutlinedTextField(value = emailConfirmationCodeText,
                    onValueChange = { it -> emailConfirmationCodeText = it },
                    label = ({ Text(text = stringResource(R.string.email_confirmation_code)) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )
                OutlinedTextField(value = usernameText,
                    onValueChange = { it -> usernameText = it },
                    label = ({ Text(text = stringResource(id = R.string.username)) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )

                OutlinedTextField(value = passwordText,
                    onValueChange = { it -> passwordText = it },
                    label = ({ Text(text = stringResource(id = R.string.password)) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )
                OutlinedTextField(value = confirmPasswordText,
                    onValueChange = { it -> confirmPasswordText = it },
                    label = ({ Text(text = stringResource(R.string.confirm_password)) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }else
                OutlinedTextField(value = emailText,
                    onValueChange = { it -> emailText = it },
                    label = ({ Text(text = stringResource(id = R.string.email)) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )



            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = {
                            if(!emailConfirmed){
                                emailConfirmed=!emailConfirmed
                            }else{
                                navController.navigate(MainScreen.route) {
                        popUpTo(0)
                    }
                            }
//                        if (usernameText.text.isNotBlank() && passwordText.text.isNotBlank() ) {
//                            sharedPreferences.edit().putString("userName", usernameText.text).apply()

//


//                        } else {
//                            Toast.makeText(
//                                mContext,
//                                "Registration unsuccessful. Please enter all data",
//                                Toast.LENGTH_SHORT
//                            ).show()
//                        }


                },
                colors = ButtonDefaults.buttonColors(yellow),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
            ) {
                Text(text = stringResource(R.string.confirm), color = blacky)
            }






        }
    }
}



@Composable
@Preview(showBackground = true, device = "id:pixel_5", heightDp = 700)
fun  SingInScreenPreview(){
    val mContext = LocalContext.current
    val navController:NavController=NavController(mContext)
    SingInScreen(navController = navController)
}
