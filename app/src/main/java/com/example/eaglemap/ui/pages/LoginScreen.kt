package com.example.eaglemap.ui.pages

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.ClickableText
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.eaglemap.R
import com.example.eaglemap.ui.modal.PrivacyPolicyModal
import com.example.eaglemap.ui.modal.TermsAndConditionsModal
import com.example.eaglemap.ui.navigation.MainScreen
import com.example.eaglemap.ui.navigation.SignIn
import com.example.eaglemap.ui.theme.blacky
import com.example.eaglemap.ui.theme.whity
import com.example.eaglemap.ui.theme.yellow
import com.example.eaglemap.util.PreferencesManager
import com.example.eaglemap.util.supportWideScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavController) {
    val mContext = LocalContext.current;
    val preferencesManager = remember { PreferencesManager(mContext) }

    var usernameText by remember { mutableStateOf(TextFieldValue("")) }
    var passwordText by remember { mutableStateOf(TextFieldValue("")) }

    var showTermsAndConditions by remember { mutableStateOf(false) }
    var showPrivacyPolicy by remember { mutableStateOf(false) }

    if (showTermsAndConditions) {
        TermsAndConditionsModal() {
            showTermsAndConditions = false
        }
    }
    if (showPrivacyPolicy) {
        PrivacyPolicyModal() {
            showPrivacyPolicy = false
        }
    }

    val tnc = stringResource(id = R.string.terms_and_conditions)
    val privacyPolicy = stringResource(id = R.string.privacy_policy)
    val annotatedString = buildAnnotatedString {
        append(stringResource(R.string.by_joining_you_agree_to_the))
        withStyle(style = SpanStyle(color = Color.Blue)) {
            pushStringAnnotation(tag = tnc, annotation = tnc)
            append(tnc)
        }
        append(stringResource(R.string.and))
        withStyle(style = SpanStyle(color = Color.Blue)) {
            pushStringAnnotation(tag = privacyPolicy, annotation = privacyPolicy)
            append(privacyPolicy)
        }
    }
    Surface(modifier = Modifier.supportWideScreen()) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(text = stringResource(R.string.welcome_to), style = MaterialTheme.typography.headlineMedium)
            Text(
                text = stringResource(R.string.eagle_map),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(48.dp))

//            Box(modifier = Modifier.padding(start = 20.dp, bottom = 60.dp)) {
//                Text(
//                    text = "Login or Register", Modifier.fillMaxWidth()
//                )
//            }

            OutlinedTextField(
                value = usernameText,
                onValueChange = { it -> usernameText = it },
                label = ({ Text(text = stringResource(R.string.username)) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            )
            OutlinedTextField(
                value = passwordText,
                onValueChange = { it -> passwordText = it },
                label = ({ Text(text = stringResource(R.string.password)) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            )
            Spacer(modifier = Modifier.height(30.dp))


            Button(
                onClick = {

                    if (usernameText.text.isNotBlank() && passwordText.text.isNotBlank()) {
                        preferencesManager.saveData("userName", usernameText.text)
                        preferencesManager.saveData("password", passwordText.text)

                        navController.navigate(MainScreen.route) {
                            popUpTo(0)
                        }
                    }

//                        }
                    else {
                        Toast.makeText(
                            mContext,
                            "Registration unsuccessful. Please enter all data",
                            Toast.LENGTH_SHORT
                        ).show()
                    }


                },
                colors = ButtonDefaults.buttonColors(yellow),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
            ) {
                Text(text = stringResource(R.string.login), color = blacky)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {

//                        if (usernameText.text.isNotBlank() && passwordText.text.isNotBlank() ) {
//                            sharedPreferences.edit().putString("userName", usernameText.text).apply()

                    navController.navigate(SignIn.route)


//                        } else {
//                            Toast.makeText(
//                                mContext,
//                                "Registration unsuccessful. Please enter all data",
//                                Toast.LENGTH_SHORT
//                            ).show()
//                        }


                },
                colors = ButtonDefaults.buttonColors(blacky),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
            ) {
                Text(text = stringResource(R.string.sing_in), color = whity)
            }
            Spacer(modifier = Modifier.height(72.dp))
            ClickableText(modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
                style = TextStyle(lineHeight = 30.sp),
                text = annotatedString,
                onClick = { offset ->
                    annotatedString.getStringAnnotations(offset, offset)
                        .firstOrNull()?.let { span ->
                            if (span.item == tnc) {
                                showTermsAndConditions = true
                            } else {
                                showPrivacyPolicy = true
                            }
                        }
                })


        }
    }
}


@Composable
@Preview(showBackground = true, device = "id:pixel_5", heightDp = 700)
fun LoginScreenPreview() {
    val mContext = LocalContext.current
    val navController: NavController = NavController(mContext)
    LoginScreen(navController = navController)
}
