package com.mohsenniazmand.maptracer.presentation.ui.pages

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.model.User
import com.mohsenniazmand.maptracer.presentation.ui.modal.PrivacyPolicyModal
import com.mohsenniazmand.maptracer.presentation.ui.modal.TermsAndConditionsModal
import com.mohsenniazmand.maptracer.presentation.ui.theme.primaryBlue
import com.mohsenniazmand.maptracer.presentation.viewmodel.AuthViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.ResultBody
import com.mohsenniazmand.maptracer.util.supportWideScreen

@SuppressLint("SuspiciousIndentation")
@Composable
fun LoginScreen(
    onSingInClicked: () -> Unit = {},
    onSignUpClicked: () -> Unit = {},
    onForgotClicked: () -> Unit = {},
    authViewModel: AuthViewModel,
    userViewModel: UserViewModel,
    spaceViewModel: SpaceViewModel

) {
    val loginState by authViewModel.loginState.collectAsState()
    val userState by userViewModel.user.collectAsState()
    val scrollState = rememberScrollState()
    val mContext = LocalContext.current

    var usernameText by remember { mutableStateOf(TextFieldValue("")) }
    var passwordText by remember { mutableStateOf(TextFieldValue("")) }

    val passwordFocusRequester = FocusRequester()
    val focusManager = LocalFocusManager.current

    var showTermsAndConditions by remember { mutableStateOf(false) }
    var showPrivacyPolicy by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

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
        append(stringResource(id = R.string.by_joining_you_agree_to_the))
        withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary)) { // Use theme primary color for links
            pushStringAnnotation(tag = tnc, annotation = tnc)
            append(tnc)
        }
        append(stringResource(id = R.string.and))
        withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary)) { // Use theme primary color for links
            pushStringAnnotation(tag = privacyPolicy, annotation = privacyPolicy)
            append(privacyPolicy)
        }
    }

    when (userState) {
        is ResultBody.Loading -> {
            // Already handled by LinearProgressIndicator, so nothing specific here
        }

        is ResultBody.Success -> {
            LaunchedEffect(Unit) {
                val userSpaceId = (userState as ResultBody.Success<User?>).data?.spaceId
                if (userSpaceId != null) {
                    spaceViewModel.setSpaceId(userSpaceId)
                    spaceViewModel.getLastLocations()
                }
            }
        }

        is ResultBody.Error -> {
            LaunchedEffect(Unit) {
                Toast.makeText(
                    mContext,
                    (userState as ResultBody.Error).message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        null -> {
            // No state yet, do nothing or show default UI
        }
    }

    Surface(
        modifier = Modifier
            .supportWideScreen()
            .semantics { contentDescription = "Login Screen" }
    ) {
        DisposableEffect(Unit) {
            onDispose {
                authViewModel.clearStates()
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when (loginState) {
                is ResultBody.Loading -> {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .height(4.dp)
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                    )
                }

                is ResultBody.Success -> {
                    LaunchedEffect(Unit) {
                        userViewModel.getUser()
                        onSingInClicked()
                    }
                }

                is ResultBody.Error -> {
                    LaunchedEffect(Unit) {
                        Toast.makeText(
                            mContext,
                            (loginState as ResultBody.Error).message,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                null -> {
                    // Do nothing or hide the indicator
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize() // Use fillMaxSize for the column to allow SpaceBetween to work
                    .padding(horizontal = 24.dp) // Apply horizontal padding to the column
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween // Distribute content vertically
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(80.dp)) // Initial top spacing

                    Text(
                        text = stringResource(id = R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 32.sp), // Slightly larger and more prominent
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(16.dp)) // Space between app name and title

                    Text(
                        text = stringResource(R.string.sign_in_to_your_account),
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 24.sp), // Adjusted size for better hierarchy
                        modifier = Modifier.padding(bottom = 48.dp) // Space after title
                    )

                    OutlinedTextField(
                        singleLine = true,
                        value = usernameText,
                        onValueChange = { usernameText = it },
                        label = { Text(text = stringResource(id = R.string.username_or_email)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Email,
                                contentDescription = "Email Icon",
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp), // Consistent vertical padding
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(
                            onNext = { passwordFocusRequester.requestFocus() }
                        ),
                        shape = RoundedCornerShape(12.dp), // Slightly more rounded corners
                        textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)
                    )

                    OutlinedTextField(
                        singleLine = true,
                        value = passwordText,
                        onValueChange = { passwordText = it },
                        label = { Text(text = stringResource(id = R.string.password)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = "Lock Icon",
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        },
                        trailingIcon = {
                            val image = if (passwordVisible)
                                R.drawable.visibility
                            else R.drawable.visibility_off
                            val description =
                                if (passwordVisible) "Hide password" else "Show password"

                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    modifier = Modifier.size(24.dp),
                                    painter = painterResource(id = image),
                                    contentDescription = description
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(passwordFocusRequester), // Removed vertical padding here, using Spacer below
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (usernameText.text.isNotBlank() && passwordText.text.isNotBlank()) {
                                    authViewModel.login(
                                        usernameText.text,
                                        passwordText.text,
                                        mContext.getString(R.string.admin_users_are_not_allowed_to_log_in)
                                    )
                                } else {
                                    Toast.makeText(
                                        mContext,
                                        mContext.getString(R.string.registration_unsuccessful_please_fill_all_fields),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                focusManager.clearFocus()
                            }
                        ),
                        shape = RoundedCornerShape(12.dp), // Slightly more rounded corners
                        textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)
                    )

                    Spacer(modifier = Modifier.height(32.dp)) // Space after password field
                }

                // Buttons and Links (can be grouped in another Column if needed, but current setup is fine)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = {
                            if (usernameText.text.isNotBlank() && passwordText.text.isNotBlank()) {
                                authViewModel.login(
                                    usernameText.text,
                                    passwordText.text,
                                    mContext.getString(R.string.admin_users_are_not_allowed_to_log_in)
                                )
                            } else {
                                Toast.makeText(
                                    mContext,
                                    mContext.getString(R.string.registration_unsuccessful_please_fill_all_fields),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(primaryBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp) // Consistent button height
                            .padding(horizontal = 8.dp), // Padding inside the column for button
                        shape = RoundedCornerShape(12.dp) // Consistent rounded corners
                    ) {
                        Text(
                            text = stringResource(R.string.login),
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge
                        ) // Use a defined typography style
                    }

                    Spacer(modifier = Modifier.height(16.dp)) // Space after login button

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.don_t_have_an_account),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        TextButton(onClick = {
                            onSignUpClicked()
                        }) {
                            Text(
                                text = stringResource(R.string.sign_up),
                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.primary) // Use theme primary color
                            )
                        }
                    }

                    TextButton(onClick = {
                        onForgotClicked()
                    }) {
                        Text(
                            text = stringResource(R.string.forgot_password),
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.primary) // Use theme primary color
                        )
                    }

                    Spacer(modifier = Modifier.height(48.dp)) // Space before terms and conditions

                    ClickableText(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp), // Padding inside the column for text
                        style = TextStyle(
                            lineHeight = 20.sp, // Reduced line height for better readability of a paragraph
                            fontSize = 12.sp, // Slightly smaller font size for legal text
                            color = MaterialTheme.colorScheme.onSurface // Use onSurface for better contrast
                        ),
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
                        }
                    )

                    Spacer(modifier = Modifier.height(24.dp)) // Bottom padding
                }
            }
        }
    }
}