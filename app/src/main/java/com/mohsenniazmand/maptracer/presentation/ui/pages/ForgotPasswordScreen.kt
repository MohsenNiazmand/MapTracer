package com.mohsenniazmand.maptracer.presentation.ui.pages


import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.LinearProgressIndicator
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.presentation.ui.AppPage
import com.mohsenniazmand.maptracer.presentation.ui.theme.primaryBlue
import com.mohsenniazmand.maptracer.presentation.viewmodel.AuthViewModel
import com.mohsenniazmand.maptracer.util.ResultBody
import androidx.compose.runtime.DisposableEffect

@Composable
fun ForgotPasswordScreen(
    onSendClicked: () -> Unit = {},
    onBackClicked: () -> Unit = {},
    authViewModel: AuthViewModel ,
) {
    val forgotPasswordState by authViewModel.forgotPasswordState.collectAsState()
    val scrollState = rememberScrollState()

    val mContext = LocalContext.current;

    var emailText by remember { mutableStateOf(TextFieldValue("")) }
    var isError by remember { mutableStateOf(false) }
    val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")

    val focusManager = LocalFocusManager.current

    AppPage(appBarTitle = stringResource(R.string.forgot_password)) {
        DisposableEffect(Unit) {
            onDispose {
                authViewModel.clearStates()
            }
        }
        
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (forgotPasswordState) {
                is ResultBody.Loading -> {
                    LinearProgressIndicator(Modifier.fillMaxWidth())

                }

                is ResultBody.Success -> {
                    LaunchedEffect(Unit) {
                        Toast.makeText(
                            mContext,
                            mContext.getString(R.string.a_password_reset_link_has_been_sent_to_your_email),
                            Toast.LENGTH_SHORT
                        ).show()
                        println("Email Text : "+ emailText.text)
                        authViewModel.setResetEmail(emailText.text)
                        onSendClicked()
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

            Spacer(modifier = Modifier.height(80.dp))

            Icon(
                modifier = Modifier.size(120.dp),
                imageVector = Icons.Outlined.Info,
                contentDescription = "Email Icon"
            )
            Spacer(modifier = Modifier.height(80.dp))

            Text(
                text = stringResource(R.string.enter_email_address),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )

            OutlinedTextField(
                singleLine = true,
                value = emailText,
                shape = RoundedCornerShape(50.dp),
                onValueChange = { newText ->
                    emailText = newText
                    isError = !emailRegex.matches(newText.text) && newText.text.isNotEmpty()

                },
                leadingIcon = {
                    Box(Modifier.padding(start = 8.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = "Email Icon"
                        )
                    }

                },
                isError = isError,
                label = ({ Text(text = stringResource(R.string.email)) }),
                placeholder = ({ Text(text = stringResource(R.string.email_hint)) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 10.dp),
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (emailRegex.matches(emailText.text)) {
                            authViewModel.forgotPassword(emailText.text)
                            focusManager.clearFocus()
                        } else {
                            isError = true
                        }
                    }
                ),
                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)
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
                    if (emailRegex.matches(emailText.text)) {
                        authViewModel.forgotPassword(emailText.text)
                    } else {
                        Toast.makeText(
                            mContext,
                            "Please enter correct email",
                            Toast.LENGTH_SHORT
                        ).show()
                    }


                },
                colors = ButtonDefaults.buttonColors(primaryBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
            ) {
                Text(text = stringResource(R.string.send), color = Color.White)


            }
            Spacer(modifier = Modifier.height(48.dp))

        }
    }


}


//@Composable
//@Preview(showBackground = true, device = "id:pixel_5", heightDp = 700)
//fun ForgotPasswordScreenPreview() {
//    ForgotPasswordScreen()
//}
//
//
