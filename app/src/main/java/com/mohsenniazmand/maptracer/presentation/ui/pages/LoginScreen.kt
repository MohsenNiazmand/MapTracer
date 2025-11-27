package com.mohsenniazmand.maptracer.presentation.ui.pages

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.IS_DEVELOPMENT_MODE
import com.mohsenniazmand.maptracer.data.model.LoginResponse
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
    val scrollState = rememberScrollState()
    val mContext = LocalContext.current

    var usernameText by remember { mutableStateOf(TextFieldValue("")) }
    var passwordText by remember { mutableStateOf(TextFieldValue("")) }

    // Add validation state variables
    var usernameError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }

    val passwordFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    var showTermsAndConditions by remember { mutableStateOf(false) }
    var showPrivacyPolicy by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    // Clear text fields when LoginScreen is displayed
    LaunchedEffect(Unit) {
        usernameText = TextFieldValue("")
        passwordText = TextFieldValue("")
        authViewModel.clearStates() // Clear any previous login states
    }

    // Clear errors when user starts typing
    LaunchedEffect(usernameText.text) {
        if (usernameError.isNotEmpty() && usernameText.text.isNotBlank()) {
            usernameError = ""
        }
    }
    
    LaunchedEffect(passwordText.text) {
        if (passwordError.isNotEmpty() && passwordText.text.isNotBlank()) {
            passwordError = ""
        }
    }

    // Get string resources for validation
    val usernameOrEmailText = stringResource(id = R.string.username_or_email)
    val passwordLabelText = stringResource(id = R.string.password)
    val isRequiredText = stringResource(id = R.string.is_required)
    val mustBeAtLeast3CharactersText = stringResource(id = R.string.must_be_at_least_3_characters)
    val mustBeAtLeast8CharactersText = stringResource(id = R.string.must_be_at_least_8_characters)

    // Validation function
    fun validateFields(): Boolean {
        var isValid = true
        
        if (usernameText.text.isBlank()) {
            usernameError = "$usernameOrEmailText $isRequiredText"
            isValid = false
        } else if (!IS_DEVELOPMENT_MODE && usernameText.text.length < 3) {
            usernameError = "$usernameOrEmailText $mustBeAtLeast3CharactersText"
            isValid = false
        } else {
            usernameError = ""
        }
        
        if (passwordText.text.isBlank()) {
            passwordError = "$passwordLabelText $isRequiredText"
            isValid = false
        } else if (!IS_DEVELOPMENT_MODE && passwordText.text.length < 8) {
            passwordError = "$passwordLabelText $mustBeAtLeast8CharactersText"
            isValid = false
        } else {
            passwordError = ""
        }
        
        return isValid
    }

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
        withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary)) {
            pushStringAnnotation(tag = tnc, annotation = tnc)
            append(tnc)
        }
        append(stringResource(id = R.string.and))
        withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary)) {
            pushStringAnnotation(tag = privacyPolicy, annotation = privacyPolicy)
            append(privacyPolicy)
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
                        val userSpaceId =
                            (loginState as ResultBody.Success<LoginResponse?>).data?.user?.spaceId
                        userViewModel.userId =
                            (loginState as ResultBody.Success<LoginResponse?>).data?.user?.id
                        if (userSpaceId != null) {
                            spaceViewModel.setSpaceId(userSpaceId)
                            spaceViewModel.getLastLocations()
                        }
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


            // --- SCROLLABLE CONTENT (Titles and Input Fields) ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp) // Apply horizontal padding
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(80.dp)) // Initial top spacing

                Text(
                    text = stringResource(id = R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium, // Retain standard size for better hierarchy
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(12.dp)) // Space between app name and title

                Text(
                    text = stringResource(R.string.sign_in_to_your_account),
                    style = MaterialTheme.typography.headlineSmall, // Adjusted for clearer hierarchy (headlineSmall is usually 24sp)
                    modifier = Modifier.padding(bottom = 40.dp) // Space after title, slightly reduced
                )

                // --- Input Fields Block ---
                OutlinedTextField(
                    singleLine = true,
                    value = usernameText,
                    onValueChange = { newValue ->
                        val filteredValue = newValue.text.replace(" ", "")
                        usernameText = newValue.copy(text = filteredValue)
                    },
                    label = { Text(text = stringResource(id = R.string.username_or_email)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = "Email Icon",
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth(),
                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(
                        onNext = { passwordFocusRequester.requestFocus() }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr),
                    isError = usernameError.isNotEmpty(),
                    supportingText = if (usernameError.isNotEmpty()) {
                        { Text(text = usernameError, color = MaterialTheme.colorScheme.error) }
                    } else null
                )

                Spacer(modifier = Modifier.height(16.dp)) // Consistent vertical space between fields

                OutlinedTextField(
                    singleLine = true,
                    value = passwordText,
                    onValueChange = { newValue ->
                        val filteredValue = newValue.text.replace(" ", "")
                        passwordText = newValue.copy(text = filteredValue)
                    },
                    label = { Text(text = stringResource(id = R.string.password)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = "Lock Icon",
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    },
                    trailingIcon = {
                        val image = if (passwordVisible) R.drawable.visibility else R.drawable.visibility_off
                        val description = if (passwordVisible) "Hide password" else "Show password"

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
                        .focusRequester(passwordFocusRequester),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (validateFields()) {
                                authViewModel.login(
                                    usernameText.text,
                                    passwordText.text,
                                    mContext.getString(R.string.admin_users_are_not_allowed_to_log_in)
                                )
                            }
                            focusManager.clearFocus()
                        }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr),
                    isError = passwordError.isNotEmpty(),
                    supportingText = if (passwordError.isNotEmpty()) {
                        { Text(text = passwordError, color = MaterialTheme.colorScheme.error) }
                    } else null
                )

                // Forgot Password Link (Immediately after password field)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 40.dp), // Padding to separate from fields and button
                    contentAlignment = Alignment.CenterEnd
                ) {
                    TextButton(onClick = {
                        onForgotClicked()
                    }) {
                        Text(
                            text = stringResource(R.string.forgot_password),
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.primary)
                        )
                    }
                }

                // Placeholder to push content up if needed (ensures bottom links aren't too low on tall screens)
                Spacer(modifier = Modifier.height(40.dp))
            }


            // --- FIXED BOTTOM CTA AREA (Sticky Footer) ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp) // Horizontal padding for the content
                    .imePadding() // Ensures content moves up when keyboard appears
                    .background(MaterialTheme.colorScheme.surface), // Use surface color for continuity
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = {
                        if (validateFields()) {
                            authViewModel.login(
                                usernameText.text,
                                passwordText.text,
                                mContext.getString(R.string.admin_users_are_not_allowed_to_log_in)
                            )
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

                // Sign Up Link (Next action after Login)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.don_t_have_an_account),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    TextButton(onClick = { onSignUpClicked() }) {
                        Text(
                            text = stringResource(R.string.sign_up),
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.primary)
                        )
                    }
                }

                // Terms and Conditions / Privacy Policy (Legal text at the very bottom)
                ClickableText(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 8.dp),
                    style = TextStyle(
                        lineHeight = 18.sp,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center, // Center align legal text
                        color = MaterialTheme.colorScheme.onSurface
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
            }
        }
    }
}
