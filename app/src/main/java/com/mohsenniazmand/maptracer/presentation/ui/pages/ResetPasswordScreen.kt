package com.mohsenniazmand.maptracer.presentation.ui.pages



import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.LocalTextStyle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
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


@Composable
fun ResetPasswordScreen(
    token: String?,
    onConfirmClicked: () -> Unit = {},
    authViewModel: AuthViewModel = hiltViewModel()

) {
    val resetPasswordState by authViewModel.resetPasswordState.collectAsState()
    val scrollState = rememberScrollState()

    val mContext = LocalContext.current;
    var passwordText by remember { mutableStateOf(TextFieldValue("")) }
    var confirmPasswordText by remember { mutableStateOf(TextFieldValue("")) }

    val focusManager = LocalFocusManager.current
    val sPasswordFocusRequester = FocusRequester()


    AppPage(appBarTitle = stringResource(R.string.new_password) ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize()
                .verticalScroll(scrollState)

            ,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (resetPasswordState) {
                is ResultBody.Loading -> {
                    LinearProgressIndicator(Modifier.fillMaxWidth())

                }

                is ResultBody.Success -> {
//                    Text("Login Successful: ${(loginState as ResultBody.Success<LoginResponse>).data.token}")
                    LaunchedEffect(Unit) {
                        onConfirmClicked()
                    }
                }

                is ResultBody.Error -> {
                    LaunchedEffect(Unit) {
                        Toast.makeText(
                            mContext,
                            (resetPasswordState as ResultBody.Error).message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                null -> {
                    // No state yet, do nothing or show default UI
                }
            }
            Spacer(modifier = Modifier.height(32.dp))


//            Text(
//                text = stringResource(R.string.new_password),
//                style = MaterialTheme.typography.bodyMedium,
//                textAlign = TextAlign.Start
//            )
            Spacer(modifier = Modifier.height(172.dp))

            Row (modifier = Modifier
                .fillMaxWidth()
                .padding(start = 32.dp)){
                Text(
                    text = stringResource(R.string.enter_new_password),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }


            OutlinedTextField(
                singleLine = true,
                value = passwordText,
                shape = RoundedCornerShape(50.dp),
                onValueChange = { it -> passwordText = it },
                placeholder =({ Text(text = stringResource(R.string.at_least_8_digits)) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 10.dp),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(
                    onNext = { sPasswordFocusRequester.requestFocus() }
                ),
                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row (modifier = Modifier
                .fillMaxWidth()
                .padding(start = 32.dp)){
                Text(
                    text = stringResource(R.string.confirm_password),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }


            OutlinedTextField(
                singleLine = true,
                value = confirmPasswordText,
                shape = RoundedCornerShape(50.dp),
                onValueChange = { it -> confirmPasswordText = it },
                placeholder =({ Text(text = "********") }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 10.dp)
                    .focusRequester(sPasswordFocusRequester),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(
                    onNext = {
                        focusManager.clearFocus()
                        if(passwordText.text != confirmPasswordText.text){
                            Toast.makeText(
                                mContext,
                                mContext.getString(R.string.passwords_are_not_the_same),
                                Toast.LENGTH_SHORT
                            ).show()
                            return@KeyboardActions
                        }
                        if(passwordText.text.isNotBlank() && confirmPasswordText.text.isNotBlank()){
                            if (token != null) {
                                authViewModel.resetPassword(token = token, password = passwordText.text)
                            }
                        }

                    }
                ),
                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)
            )

            Spacer(modifier = Modifier.height(56.dp))

            Button(
                onClick = {
                    if(passwordText.text != confirmPasswordText.text){
                        Toast.makeText(
                            mContext,
                            mContext.getString(R.string.passwords_are_not_the_same),
                            Toast.LENGTH_SHORT
                        ).show()
                        return@Button
                    }
                    if(passwordText.text.isNotBlank() && confirmPasswordText.text.isNotBlank()){
                        if (token != null) {
                            authViewModel.resetPassword(token = token, password = passwordText.text)
                        }
                    }else{
                        Toast.makeText(
                            mContext,
                            mContext.getString(R.string.please_enter_your_email),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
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




}


@Composable
@Preview(showBackground = true, device = "id:pixel_5", heightDp = 700)
fun ResetPasswordScreenPreview() {
    ResetPasswordScreen(token = "")
}
