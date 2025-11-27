package com.mohsenniazmand.maptracer.presentation.ui.pages

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.IS_DEVELOPMENT_MODE
import com.mohsenniazmand.maptracer.presentation.ui.AppPage
import com.mohsenniazmand.maptracer.presentation.viewmodel.AuthViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.PasswordValidationHelper
import com.mohsenniazmand.maptracer.util.ResultBody
import kotlinx.coroutines.delay

@SuppressLint("SuspiciousIndentation")
@Composable
fun SignUpScreen(
    onBackClick: () -> Unit = {},
    onSignInConfirmClicked: () -> Unit = {},
    authViewModel: AuthViewModel,
    userViewModel: UserViewModel,
) {
    val signUpState by authViewModel.signUpState.collectAsState()
    val sendConfirmationCodeState by authViewModel.sendConfirmationCodeState.collectAsState()
    val resendTimerSeconds by authViewModel.resendTimerSeconds.collectAsState()
    val scrollState = rememberScrollState()

    val mContext = LocalContext.current
    var usernameText by remember { mutableStateOf(TextFieldValue("")) }
    var emailText by remember { mutableStateOf(TextFieldValue("")) }
    var isEmailError by remember { mutableStateOf(false) }
    val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    var emailConfirmed by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var passwordsMismatch by remember { mutableStateOf(false) }
    var emailConfirmationCodeText by remember { mutableStateOf(TextFieldValue("")) }
    var passwordText by remember { mutableStateOf(TextFieldValue("")) }
    var confirmPasswordText by remember { mutableStateOf(TextFieldValue("")) }

    // Add validation state variables
    var usernameError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var confirmPasswordError by remember { mutableStateOf("") }
    var confirmationCodeError by remember { mutableStateOf("") }

    val focusManager = LocalFocusManager.current
    val usernameFocusRequester = remember { FocusRequester() }
    val fPasswordFocusRequester = remember { FocusRequester() }
    val sPasswordFocusRequester = remember { FocusRequester() }
    val confirmationCodeFocusRequester = remember { FocusRequester() }

    // Get string resources for validation
    val usernameLabelText = stringResource(id = R.string.username)
    val passwordLabelText = stringResource(id = R.string.password)
    val confirmPasswordLabelText = stringResource(id = R.string.confirm_password)
    val confirmationCodeLabelText = stringResource(id = R.string.email_confirmation_code)
    val isRequiredText = stringResource(id = R.string.is_required)
    val mustBeAtLeast3CharactersText = stringResource(id = R.string.must_be_at_least_3_characters)
    val mustBeAtLeast8CharactersText = stringResource(id = R.string.must_be_at_least_8_characters)
    val mustBeAtLeast6DigitsText = stringResource(id = R.string.must_be_at_least_6_digits)
    val mustContainUppercaseLowercaseText =
        stringResource(id = R.string.must_contain_uppercase_lowercase)
    val passwordsNotEqualText = stringResource(id = R.string.passwords_are_not_equal)

    // Password strength validation using helper
    val passwordRequirements = PasswordValidationHelper.checkPasswordRequirements(passwordText.text)
    val passwordMinLengthMet = passwordRequirements.minLengthMet
    val passwordHasUppercase = passwordRequirements.hasUppercase
    val passwordHasLowercase = passwordRequirements.hasLowercase
    val passwordRequirementsMet = passwordRequirements.allMet

    // Validation function
    fun validateFields(): Boolean {
        var isValid = true

        // Username validation
        if (usernameText.text.isBlank()) {
            usernameError = "$usernameLabelText $isRequiredText"
            isValid = false
        } else if (!IS_DEVELOPMENT_MODE && usernameText.text.length < 3) {
            usernameError = "$usernameLabelText $mustBeAtLeast3CharactersText"
            isValid = false
        } else {
            usernameError = ""
        }

        // Password validation using helper
        passwordError = PasswordValidationHelper.validatePassword(
            password = passwordText.text,
            passwordLabel = passwordLabelText,
            isRequiredText = isRequiredText,
            mustBeAtLeast8CharactersText = mustBeAtLeast8CharactersText,
            mustContainUppercaseLowercaseText = mustContainUppercaseLowercaseText
        )
        if (passwordError.isNotEmpty()) {
            isValid = false
        }

        // Confirm password validation using helper
        confirmPasswordError = PasswordValidationHelper.validateConfirmPassword(
            password = passwordText.text,
            confirmPassword = confirmPasswordText.text,
            confirmPasswordLabel = confirmPasswordLabelText,
            isRequiredText = isRequiredText,
            passwordsNotEqualText = passwordsNotEqualText
        )
        if (confirmPasswordError.isNotEmpty()) {
            isValid = false
        }

        // Confirmation code validation
        if (emailConfirmationCodeText.text.isBlank()) {
            confirmationCodeError = "$confirmationCodeLabelText $isRequiredText"
            isValid = false
        } else if (!IS_DEVELOPMENT_MODE && emailConfirmationCodeText.text.length != 6) {
            confirmationCodeError = "$confirmationCodeLabelText $mustBeAtLeast6DigitsText"
            isValid = false
        } else {
            confirmationCodeError = ""
        }

        return isValid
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

    LaunchedEffect(confirmPasswordText.text) {
        if (confirmPasswordError.isNotEmpty() && confirmPasswordText.text.isNotBlank()) {
            confirmPasswordError = ""
        }
    }

    LaunchedEffect(emailConfirmationCodeText.text) {
        if (confirmationCodeError.isNotEmpty() && emailConfirmationCodeText.text.isNotBlank()) {
            confirmationCodeError = ""
        }
    }

    AppPage(
        onBackClick = onBackClick,
        appBarTitle = stringResource(R.string.create_account),
        content = {
            DisposableEffect(Unit) {
                onDispose {
                    authViewModel.clearStates()
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                // Handle sending confirmation code state
                when (sendConfirmationCodeState) {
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
                            emailConfirmed = true
                            Toast.makeText(
                                mContext,
                                mContext.getString(R.string.confirmation_code_sent),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    is ResultBody.Error -> {
                        LaunchedEffect(Unit) {
                            Toast.makeText(
                                mContext,
                                (sendConfirmationCodeState as ResultBody.Error).message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    null -> {
                        // Do nothing
                    }
                }

                // Handle signup state
                when (signUpState) {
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
                                mContext.getString(R.string.successfully_registered),
                                Toast.LENGTH_SHORT
                            ).show()
                            onSignInConfirmClicked()
                        }
                    }

                    is ResultBody.Error -> {
                        LaunchedEffect(Unit) {
                            Toast.makeText(
                                mContext,
                                (signUpState as ResultBody.Error).message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    null -> {
                        // Do nothing
                    }
                }

                // Auto-focus username field when transitioning to step 2
                LaunchedEffect(emailConfirmed) {
                    if (emailConfirmed) {
                        delay(300) // Wait for animation to complete
                        usernameFocusRequester.requestFocus()
                    }
                }

                // Main content with sticky footer
                Box(modifier = Modifier.fillMaxSize()) {
                    // Scrollable content
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp)
                            .verticalScroll(scrollState),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(48.dp))

                        // Step 1: Email Input
                        if (!emailConfirmed) {
                            Text(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                text = stringResource(R.string.enter_email_to_continue),
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedTextField(
                                singleLine = true,
                                value = emailText,
                                isError = isEmailError,
                                onValueChange = { newValue ->
                                    val filteredValue = newValue.text.replace(" ", "")
                                    val updatedValue = newValue.copy(text = filteredValue)
                                    emailText = updatedValue
                                    isEmailError =
                                        !emailRegex.matches(filteredValue) && filteredValue.isNotEmpty()
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Email,
                                        contentDescription = "Email Icon",
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                },
                                label = { Text(text = stringResource(id = R.string.email)) },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions.Default.copy(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (emailRegex.matches(emailText.text)) {
                                            authViewModel.sendConfirmationCode(emailText.text)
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
                                shape = RoundedCornerShape(12.dp),
                                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)
                            )
                            if (isEmailError && emailText.text.isNotEmpty()) {
                                Text(
                                    text = stringResource(R.string.please_enter_a_valid_email),
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .padding(top = 4.dp)
                                )
                            }
                        }

                        // Step 2: Confirmation Message & Form Fields (Animated)
                        AnimatedVisibility(
                            visible = emailConfirmed,
                            enter = slideInVertically(
                                initialOffsetY = { -it },
                                animationSpec = tween(durationMillis = 400)
                            ) + fadeIn(animationSpec = tween(durationMillis = 400)),
                            exit = slideOutVertically(
                                targetOffsetY = { -it },
                                animationSpec = tween(durationMillis = 300)
                            ) + fadeOut(animationSpec = tween(durationMillis = 300))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Info/Alert Box for confirmation message
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp)
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.confirmation_code_sent_to_email,
                                                emailText.text
                                            ),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (resendTimerSeconds > 0) {
                                                    "${stringResource(R.string.resend)} (${resendTimerSeconds}s)"
                                                } else {
                                                    stringResource(R.string.resend)
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (resendTimerSeconds > 0) {
                                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                                } else {
                                                    MaterialTheme.colorScheme.primary
                                                },
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.clickable(enabled = resendTimerSeconds == 0) {
                                                    if (resendTimerSeconds == 0) {
                                                        authViewModel.sendConfirmationCode(emailText.text)
                                                    }
                                                }
                                            )
                                            Text(
                                                text = stringResource(R.string.change_email),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.clickable {
                                                    emailConfirmed = false
                                                    emailConfirmationCodeText = TextFieldValue("")
                                                    usernameText = TextFieldValue("")
                                                    passwordText = TextFieldValue("")
                                                    confirmPasswordText = TextFieldValue("")
                                                    authViewModel.clearStates()
                                                }
                                            )
                                        }
                                    }
                                }

                                // Username Field
                                OutlinedTextField(
                                    singleLine = true,
                                    value = usernameText,
                                    onValueChange = { newValue ->
                                        val filteredValue = newValue.text.replace(" ", "")
                                        usernameText = newValue.copy(text = filteredValue)
                                    },
                                    label = { Text(text = usernameLabelText) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Person,
                                            contentDescription = "Username Icon",
                                            modifier = Modifier.padding(start = 8.dp)
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp)
                                        .focusRequester(usernameFocusRequester),
                                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                                    keyboardActions = KeyboardActions(
                                        onNext = { fPasswordFocusRequester.requestFocus() }
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr),
                                    isError = usernameError.isNotEmpty(),
                                    supportingText = if (usernameError.isNotEmpty()) {
                                        {
                                            Text(
                                                text = usernameError,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    } else null
                                )

                                // Password Field with Live Strength Indicator
                                OutlinedTextField(
                                    singleLine = true,
                                    value = passwordText,
                                    onValueChange = { newValue ->
                                        val filteredValue = newValue.text.replace(" ", "")
                                        val updatedValue = newValue.copy(text = filteredValue)
                                        passwordText = updatedValue
                                        passwordsMismatch =
                                            filteredValue != confirmPasswordText.text && confirmPasswordText.text.isNotBlank()
                                    },
                                    label = { Text(text = passwordLabelText) },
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
                                                painter = painterResource(id = image),
                                                contentDescription = description,
                                                modifier = Modifier.size(24.dp),
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp)
                                        .focusRequester(fPasswordFocusRequester),
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions.Default.copy(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { sPasswordFocusRequester.requestFocus() }
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr),
                                    isError = passwordError.isNotEmpty() && passwordText.text.isNotBlank(),
                                    supportingText = if (passwordError.isNotEmpty() && passwordText.text.isNotBlank()) {
                                        {
                                            Text(
                                                text = passwordError,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    } else null
                                )

                                // Live Password Requirements
                                if (passwordText.text.isNotEmpty()) {
                                    Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .padding(bottom = 16.dp)
                                    ) {
                                        PasswordRequirementItem(
                                            text = stringResource(R.string.password_requirement_min_length),
                                            met = passwordMinLengthMet
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        PasswordRequirementItem(
                                            text = stringResource(R.string.password_requirement_uppercase_lowercase),
                                            met = passwordHasUppercase && passwordHasLowercase
                                        )
                                    }
                                }

                                // Confirm Password Field
                                OutlinedTextField(
                                    singleLine = true,
                                    value = confirmPasswordText,
                                    onValueChange = { newValue ->
                                        val filteredValue = newValue.text.replace(" ", "")
                                        val updatedValue = newValue.copy(text = filteredValue)
                                        confirmPasswordText = updatedValue
                                        passwordsMismatch = passwordText.text != filteredValue
                                    },
                                    label = { Text(text = confirmPasswordLabelText) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Lock,
                                            contentDescription = "Lock Icon",
                                            modifier = Modifier.padding(start = 8.dp)
                                        )
                                    },
                                    trailingIcon = {
                                        val image = if (confirmPasswordVisible)
                                            R.drawable.visibility
                                        else R.drawable.visibility_off
                                        val description =
                                            if (confirmPasswordVisible) "Hide password" else "Show password"
                                        IconButton(onClick = {
                                            confirmPasswordVisible = !confirmPasswordVisible
                                        }) {
                                            Icon(
                                                painter = painterResource(id = image),
                                                contentDescription = description,
                                                modifier = Modifier.size(24.dp),
                                            )
                                        }
                                    },
                                    isError = confirmPasswordError.isNotEmpty() || (IS_DEVELOPMENT_MODE && passwordsMismatch),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp)
                                        .focusRequester(sPasswordFocusRequester),
                                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions.Default.copy(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { confirmationCodeFocusRequester.requestFocus() }
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr),
                                    supportingText = if (confirmPasswordError.isNotEmpty() || (IS_DEVELOPMENT_MODE && passwordsMismatch)) {
                                        {
                                            Text(
                                                text = if (IS_DEVELOPMENT_MODE && passwordsMismatch) passwordsNotEqualText else confirmPasswordError,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    } else null
                                )

                                // Confirmation Code Field
                                OutlinedTextField(
                                    singleLine = true,
                                    value = emailConfirmationCodeText,
                                    onValueChange = { newValue ->
                                        val filteredValue = newValue.text.replace(" ", "")
                                        if (filteredValue.length <= 6) {
                                            emailConfirmationCodeText = newValue.copy(text = filteredValue)
                                        }
                                    },
                                    label = { Text(text = confirmationCodeLabelText) },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(id = R.drawable.key),
                                            contentDescription = "Confirmation Code Icon",
                                            modifier = Modifier
                                                .size(24.dp)
                                                .padding(start = 8.dp)
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp)
                                        .focusRequester(confirmationCodeFocusRequester),
                                    keyboardOptions = KeyboardOptions.Default.copy(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            focusManager.clearFocus()
                                        }
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr),
                                    isError = confirmationCodeError.isNotEmpty(),
                                    supportingText = if (confirmationCodeError.isNotEmpty()) {
                                        {
                                            Text(
                                                text = confirmationCodeError,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    } else null
                                )
                            }
                        }

                        // Bottom padding to prevent content from being hidden behind sticky button
                        Spacer(modifier = Modifier.height(100.dp))
                    }

                    // Sticky Footer Button
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .imePadding()
                            .padding(horizontal = 24.dp)
                            .padding(bottom = 24.dp)
                    ) {
                        Button(
                            onClick = {
                                if (!emailConfirmed) {
                                    // Step 1: Send Confirmation Code
                                    if (emailRegex.matches(emailText.text)) {
                                        authViewModel.sendConfirmationCode(emailText.text)
                                    } else {
                                        isEmailError = true
                                        Toast.makeText(
                                            mContext,
                                            mContext.getString(R.string.please_enter_a_valid_email),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                } else {
                                    // Step 2: Sign Up
                                    if (validateFields()) {
                                        authViewModel.signUp(
                                            emailText.text,
                                            passwordText.text,
                                            usernameText.text,
                                            emailConfirmationCodeText.text
                                        )
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            enabled = if (!emailConfirmed) {
                                emailRegex.matches(emailText.text) && emailText.text.isNotBlank() && sendConfirmationCodeState !is ResultBody.Loading
                            } else {
                                usernameText.text.isNotBlank() && passwordText.text.isNotBlank() &&
                                        confirmPasswordText.text.isNotBlank() && emailConfirmationCodeText.text.isNotBlank() &&
                                        passwordText.text == confirmPasswordText.text &&
                                        (IS_DEVELOPMENT_MODE || passwordRequirementsMet) &&
                                        signUpState !is ResultBody.Loading
                            }
                        ) {
                            Text(
                                text = if (!emailConfirmed) {
                                    stringResource(R.string.send_confirmation_code)
                                } else {
                                    stringResource(R.string.sign_up_button_text)
                                },
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun PasswordRequirementItem(
    text: String,
    met: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "• $text",
            style = MaterialTheme.typography.bodySmall,
            color = if (met) {
                Color(0xFF4CAF50) // Green when met
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) // Gray when not met
            }
        )
    }
}
