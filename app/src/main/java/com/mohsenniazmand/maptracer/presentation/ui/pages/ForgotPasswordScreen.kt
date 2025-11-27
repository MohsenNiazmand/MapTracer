package com.mohsenniazmand.maptracer.presentation.ui.pages


import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.presentation.ui.AppPage
import com.mohsenniazmand.maptracer.presentation.ui.theme.primaryBlue
import com.mohsenniazmand.maptracer.presentation.viewmodel.AuthViewModel
import com.mohsenniazmand.maptracer.util.ResultBody

@Composable
fun ForgotPasswordScreen(
    onSendClicked: () -> Unit = {},
    onBackClicked: () -> Unit = {},
    authViewModel: AuthViewModel,
) {
    val forgotPasswordState by authViewModel.forgotPasswordState.collectAsState()
    val scrollState = rememberScrollState()

    val mContext = LocalContext.current

    var emailText by remember { mutableStateOf(TextFieldValue("")) }
    var isEmailError by remember { mutableStateOf(false) } // Renamed for clarity
    val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    val focusManager = LocalFocusManager.current

    AppPage(
        onBackClick = onBackClicked,
        appBarTitle = stringResource(R.string.forgot_password)
    ) {
        DisposableEffect(Unit) {
            onDispose {
                authViewModel.clearStates()
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // --- [Loading, Success, Error State Handling (remains the same)] ---
            when (forgotPasswordState) {
                is ResultBody.Loading -> {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .align(Alignment.TopCenter)
                    )
                }
                is ResultBody.Success -> {
                    LaunchedEffect(Unit) {
                        Toast.makeText(
                            mContext,
                            mContext.getString(R.string.a_password_reset_link_has_been_sent_to_your_email),
                            Toast.LENGTH_SHORT
                        ).show()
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
                null -> { /* Do nothing */ }
            }

            // --- SCROLLABLE CONTENT (Icon, Text, Input Field) ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(64.dp)) // Increased top spacing for visual balance

                Image(
                    modifier = Modifier.size(72.dp), // Consistent icon size
                    painter = painterResource(id = R.drawable.lock_reset),
                    contentDescription = ("forgot_password_icon_desc")
                )
                Spacer(modifier = Modifier.height(40.dp)) // Space after icon

                Text(
                    text = stringResource(R.string.enter_email_for_reset),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Spacer(modifier = Modifier.height(32.dp)) // Increased space before field


                OutlinedTextField(
                    singleLine = true,
                    value = emailText,
                    shape = RoundedCornerShape(12.dp),
                    onValueChange = { newValue ->
                        val filteredValue = newValue.text.replace(" ", "")
                        val updatedValue = newValue.copy(text = filteredValue)
                        emailText = updatedValue
                        isEmailError = !emailRegex.matches(filteredValue) && filteredValue.isNotEmpty()
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = "Email Icon",
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    },
                    isError = isEmailError,
                    label = { Text(text = stringResource(R.string.email)) },
                    placeholder = { Text(text = stringResource(R.string.email_hint)) },
                    modifier = Modifier.fillMaxWidth(),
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
                                isEmailError = true
                                Toast.makeText(
                                    mContext,
                                    mContext.getString(R.string.please_enter_a_valid_email),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    ),
                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)
                )

                if (isEmailError && emailText.text.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.please_enter_a_valid_email),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .padding(top = 4.dp)
                    )
                }

                // Placeholder to ensure content is pushed up when scrolling
                Spacer(modifier = Modifier.height(100.dp))
            }


            // --- FIXED BOTTOM CTA AREA (Sticky Footer) ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp)
                    .imePadding()
                    .background(MaterialTheme.colorScheme.surface),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Back to Sign In Link (moved to footer)
                TextButton(
                    onClick = { onBackClicked() },
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp) // Added padding
                ) {
                    Text(
                        text = stringResource(R.string.back_to_sign_in),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }

                // Send Button
                Button(
                    onClick = {
                        if (emailRegex.matches(emailText.text)) {
                            authViewModel.forgotPassword(emailText.text)
                        } else {
                            Toast.makeText(
                                mContext,
                                mContext.getString(R.string.please_enter_a_valid_email), // Use existing string resource
                                Toast.LENGTH_SHORT
                            ).show()
                            isEmailError = true // Set error state for visual feedback
                        }
                    },
                    colors = ButtonDefaults.buttonColors(primaryBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp) // Consistent button height
                        .padding(horizontal = 8.dp), // Consistent horizontal padding
                    shape = RoundedCornerShape(12.dp), // Consistent rounded corners
                    enabled = emailRegex.matches(emailText.text) && emailText.text.isNotBlank() && forgotPasswordState !is ResultBody.Loading // Enable only if email is valid and not loading
                ) {
                    Text(text = stringResource(R.string.send), color = Color.White, style = MaterialTheme.typography.labelLarge) // Use a defined typography style
                }
                Spacer(modifier = Modifier.height(24.dp)) // Bottom padding
            }
        }
    }
}