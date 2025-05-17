package com.mohsenniazmand.maptracer.presentation.ui.pages


import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.presentation.ui.AppPage
import com.mohsenniazmand.maptracer.presentation.ui.theme.primaryBlue
import com.mohsenniazmand.maptracer.presentation.viewmodel.AuthViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.ResultBody

@Composable
fun SignUpScreen(
    onBackClick: () -> Unit = {},
    onSignInConfirmClicked: () -> Unit = {},
    authViewModel: AuthViewModel = hiltViewModel(),
    userViewModel: UserViewModel,


) {
    val signUpState by authViewModel.signUpState.collectAsState()
    val confirmationCodeState by authViewModel.confirmationCodeState.collectAsState()
    val loginState by authViewModel.loginState.collectAsState()
    val scrollState = rememberScrollState()

    val mContext = LocalContext.current;
    var usernameText by remember { mutableStateOf(TextFieldValue("")) }
    var emailText by remember { mutableStateOf(TextFieldValue("")) }
    var isError by remember { mutableStateOf(false) }
    val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")
    var emailConfirmationCodeText by remember { mutableStateOf(TextFieldValue("")) }
    var passwordText by remember { mutableStateOf(TextFieldValue("")) }
    var confirmPasswordText by remember { mutableStateOf(TextFieldValue("")) }
    var emailConfirmed by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val confirmationCodeFocusRequester = FocusRequester()
    val fPasswordFocusRequester = FocusRequester()
    val sPasswordFocusRequester = FocusRequester()



    AppPage(
        onBackClick = onBackClick, appBarTitle = stringResource(R.string.create_account),
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (confirmationCodeState) {
                    is ResultBody.Loading -> {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }

                    is ResultBody.Success -> {
//                    Text("Login Successful: ${(loginState as ResultBody.Success<LoginResponse>).data.token}")
                        LaunchedEffect(Unit) {
                            emailConfirmed = true
                        }
                    }

                    is ResultBody.Error -> {
                        LaunchedEffect(Unit) {
                            Toast.makeText(
                                mContext,
                                "${(confirmationCodeState as ResultBody.Error).exception.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    null -> {
                        // No state yet, do nothing or show default UI
                    }
                }

                when (signUpState) {
                    is ResultBody.Loading -> {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }

                    is ResultBody.Success -> {
//
                        LaunchedEffect(Unit) {
                            Toast.makeText(
                                mContext,
                                mContext.getString(R.string.successfully_registered),
                                Toast.LENGTH_SHORT
                            ).show()
                            authViewModel.login(identifier = usernameText.text, passwordText.text,"")

                        }
                    }

                    is ResultBody.Error -> {
                        LaunchedEffect(Unit) {
                            Toast.makeText(
                                mContext,
                                "${(signUpState as ResultBody.Error).exception.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    null -> {
                        // No state yet, do nothing or show default UI
                    }
                }

                when (loginState) {
                    is ResultBody.Loading -> {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }

                    is ResultBody.Success -> {
                        LaunchedEffect(Unit) {
                            userViewModel.fetchUserFromServer()
                            onSignInConfirmClicked()

                        }
                    }

                    is ResultBody.Error -> {
                        LaunchedEffect(Unit) {
                            Toast.makeText(
                                mContext,
                                "${(loginState as ResultBody.Error).exception.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    null -> {
                        // No state yet, do nothing or show default UI
                    }
                }

                Column(
                    Modifier
                        .fillMaxWidth()
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center

                ) {

                    Text(
                        modifier = Modifier.padding(horizontal = 32.dp),
                        text = stringResource(R.string.please_enter_valid_information_to_access_your_dashboard),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(48.dp))

                    if (emailConfirmed)
                        Column {

                            OutlinedTextField(
                                singleLine = true,
                                value = usernameText,
                                onValueChange = { it -> usernameText = it },
                                label = ({ Text(text = stringResource(id = R.string.username)) }),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(
                                    onNext = { fPasswordFocusRequester.requestFocus() }
                                ),
                                shape = RoundedCornerShape(50.dp),
                                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)

                            )

                            OutlinedTextField(
                                singleLine = true,
                                value = passwordText,
                                onValueChange = { it -> passwordText = it },
                                label = ({ Text(text = stringResource(id = R.string.password)) }),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 10.dp)
                                    .focusRequester(fPasswordFocusRequester),
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(
                                    onNext = { sPasswordFocusRequester.requestFocus() }
                                ),
                                shape = RoundedCornerShape(50.dp),
                                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)

                            )
                            OutlinedTextField(
                                singleLine = true,
                                value = confirmPasswordText,
                                onValueChange = { it -> confirmPasswordText = it },
                                label = ({ Text(text = stringResource(R.string.confirm_password)) }),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 10.dp)
                                    .focusRequester(sPasswordFocusRequester),
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(
                                    onNext = { confirmationCodeFocusRequester.requestFocus() }

//                                    onNext = {
//                                        focusManager.clearFocus()
//                                        if (passwordText.text != confirmPasswordText.text) {
//                                            Toast.makeText(
//                                                mContext,
//                                                mContext.getString(R.string.passwords_are_not_equal),
//                                                Toast.LENGTH_SHORT
//                                            ).show()
//                                            return@KeyboardActions
//                                        }
//                                        if (emailText.text.isNotBlank() && passwordText.text.isNotBlank() && usernameText.text.isNotBlank() && emailConfirmationCodeText.text.isNotBlank()) {
//                                            authViewModel.signUp(
//                                                emailText.text,
//                                                passwordText.text,
//                                                usernameText.text,
//                                                emailConfirmationCodeText.text
//                                            )
//                                        }
//                                    }
                                ),
                                shape = RoundedCornerShape(50.dp),
                                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)


                            )
                            OutlinedTextField(
                                singleLine = true,
                                value = emailConfirmationCodeText,
                                onValueChange = { it -> emailConfirmationCodeText = it },
                                label = ({ Text(text = stringResource(R.string.email_confirmation_code)) }),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(confirmationCodeFocusRequester)
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(
                                    onNext = {
                                        focusManager.clearFocus()
                                        if (passwordText.text != confirmPasswordText.text) {
                                            Toast.makeText(
                                                mContext,
                                                mContext.getString(R.string.passwords_are_not_equal),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            return@KeyboardActions
                                        }
                                        if (emailText.text.isNotBlank() && passwordText.text.isNotBlank() && usernameText.text.isNotBlank() && emailConfirmationCodeText.text.isNotBlank()) {
                                            authViewModel.signUp(
                                                emailText.text,
                                                passwordText.text,
                                                usernameText.text,
                                                emailConfirmationCodeText.text
                                            )
                                        }
                                    }
                                ),
                                shape = RoundedCornerShape(50.dp),
                                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)


                            )
                        } else
                        OutlinedTextField(
                            singleLine = true,
                            value = emailText,
                            isError = isError,
                            onValueChange = { it ->
                                emailText = it
                                isError = !emailRegex.matches(it.text) && it.text.isNotEmpty()

                            },
                            leadingIcon = {
                                Box(Modifier.padding(start = 8.dp)) {
                                    Icon(
                                        imageVector = Icons.Outlined.Email,
                                        contentDescription = "Email Icon"
                                    )
                                }
                            },
                            label = ({ Text(text = stringResource(id = R.string.email)) }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 32.dp, vertical = 10.dp),
                            keyboardOptions = KeyboardOptions.Default.copy(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (!emailConfirmed && emailRegex.matches(emailText.text)) {
                                        authViewModel.sendConfirmationCode(emailText.text)
                                        focusManager.clearFocus()
                                    } else {
                                        isError = true
                                    }
                                }
                            ),
                            shape = RoundedCornerShape(50.dp),
                            textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)


                        )




                    Spacer(modifier = Modifier.height(30.dp))

                    Button(
                        onClick = {
                            if (!emailConfirmed && emailRegex.matches(emailText.text)) {
                                authViewModel.sendConfirmationCode(emailText.text)
                            } else {
                                if (passwordText.text != confirmPasswordText.text) {
                                    Toast.makeText(
                                        mContext,
                                        mContext.getString(R.string.passwords_are_not_equal),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@Button
                                }
                                if (emailText.text.isNotBlank() && passwordText.text.isNotBlank() && usernameText.text.isNotBlank() && emailConfirmationCodeText.text.isNotBlank()) {
                                    authViewModel.signUp(
                                        emailText.text,
                                        passwordText.text,
                                        usernameText.text,
                                        emailConfirmationCodeText.text
                                    )
                                } else {
                                    Toast.makeText(
                                        mContext,
                                        mContext.getString(R.string.please_enter_correct_info),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
//                            sharedPreferences.edit().putString("userName", usernameText.text).apply()


                        },
                        colors = ButtonDefaults.buttonColors(primaryBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp)
                    ) {
                        Text(text = stringResource(R.string.confirm), color = Color.White)
                    }
                }


            }
        },
    )


}

//
//@Composable
//@Preview(showBackground = true, device = "id:pixel_5", heightDp = 700)
//fun SingInScreenPreview() {
//    SignUpScreen()
//}
