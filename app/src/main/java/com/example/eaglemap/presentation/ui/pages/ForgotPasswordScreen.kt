package com.example.eaglemap.presentation.ui.pages



import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.eaglemap.R
import com.example.eaglemap.presentation.ui.theme.blacky
import com.example.eaglemap.presentation.ui.theme.yellow
import com.example.eaglemap.presentation.viewmodel.AuthViewModel
import com.example.eaglemap.util.ResultBody
import com.example.eaglemap.util.supportWideScreen

@Composable
fun ForgotPasswordScreen(
    onSendClicked: () -> Unit = {},
    onBackClicked: () -> Unit = {},
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val forgotPasswordState by authViewModel.forgotPasswordState.collectAsState()

    val mContext = LocalContext.current;

    var emailText by remember { mutableStateOf(TextFieldValue("")) }



    Surface(modifier = Modifier.supportWideScreen()) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (forgotPasswordState) {
                is ResultBody.Loading -> {
                    LinearProgressIndicator(Modifier.fillMaxWidth())

                }

                is ResultBody.Success -> {
//                    Text("Login Successful: ${(loginState as ResultBody.Success<LoginResponse>).data.token}")
                    LaunchedEffect(Unit) {
                        Toast.makeText(
                            mContext,
                            "Reset password Email sent to you",
                            Toast.LENGTH_SHORT
                        ).show()
                        onSendClicked()
//                        emailConfirmed = true
                    }
                }

                is ResultBody.Error -> {
                    LaunchedEffect(Unit) {
                        Toast.makeText(
                            mContext,
                            (forgotPasswordState as ResultBody.Error).message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                null -> {
                    // No state yet, do nothing or show default UI
                }
            }
            Spacer(modifier = Modifier.height(32.dp))


            Text(
                text = stringResource(R.string.forgot_password),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(172.dp))

            Text(
                text = stringResource(R.string.enter_email_address),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )

//            Box(modifier = Modifier.padding(start = 20.dp, bottom = 60.dp)) {
//                Text(
//                    text = "Login or Register", Modifier.fillMaxWidth()
//                )
//            }
            OutlinedTextField(
                value = emailText,
                onValueChange = { it -> emailText = it },
                label = ({ Text(text = stringResource(R.string.email)) }),
                placeholder =({ Text(text = stringResource(R.string.email_hint)) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 10.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            TextButton(onClick = {
                onBackClicked()
            }) {
                Text(
                    text = stringResource(R.string.back_to_sign_in),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }









            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = {
                    if(emailText.text.isNotBlank()){
                        authViewModel.forgotPassword(emailText.text)
                    }else{
                    Toast.makeText(
                        mContext,
                        "Please enter your email",
                        Toast.LENGTH_SHORT
                    ).show()
                }
//            if (!emailConfirmed) {
//                authViewModel.sendConfirmationCode(emailText.text)
//            } else {
//                if(emailText.text.isNotBlank()&&passwordText.text.isNotBlank()&&usernameText.text.isNotBlank()&&emailText.text.isNotBlank()){
//                    authViewModel.signUp(emailText.text,passwordText.text,usernameText.text,emailText.text)
//                }else{
//                    Toast.makeText(
//                        mContext,
//                        "Please enter all required info",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                }
//            }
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
                Text(text = stringResource(R.string.send), color = blacky)


            }
        }
    }
}



@Composable
@Preview(showBackground = true, device = "id:pixel_5", heightDp = 700)
fun ForgotPasswordScreenPreview() {
    ForgotPasswordScreen()
}


