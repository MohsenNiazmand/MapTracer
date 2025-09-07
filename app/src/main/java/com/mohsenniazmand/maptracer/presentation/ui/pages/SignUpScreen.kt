package com.mohsenniazmand.maptracer.presentation.ui.pages

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.mohsenniazmand.maptracer.presentation.ui.theme.primaryBlue
import com.mohsenniazmand.maptracer.presentation.viewmodel.AuthViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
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
    val usernameFocusRequester = remember { FocusRequester() } // Initialized using remember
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

        // Password validation
        if (passwordText.text.isBlank()) {
            passwordError = "$passwordLabelText $isRequiredText"
            isValid = false
        } else if (!IS_DEVELOPMENT_MODE) {
            if (passwordText.text.length < 8) {
                passwordError = "$passwordLabelText $mustBeAtLeast8CharactersText"
                isValid = false
            } else if (!passwordText.text.any { it.isUpperCase() } || !passwordText.text.any { it.isLowerCase() }) {
                passwordError = "$passwordLabelText $mustContainUppercaseLowercaseText"
                isValid = false
            } else {
                passwordError = ""
            }
        } else {
            passwordError = ""
        }

        // Confirm password validation
        if (confirmPasswordText.text.isBlank()) {
            confirmPasswordError = "$confirmPasswordLabelText $isRequiredText"
            isValid = false
        } else if (passwordText.text != confirmPasswordText.text) {
            confirmPasswordError = passwordsNotEqualText
            isValid = false
        } else {
            confirmPasswordError = ""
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

            Box(modifier = Modifier.fillMaxSize()) { // Use a Box for the LinearProgressIndicator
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
                            // No direct focus request here. Handled by separate LaunchedEffect.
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

                // LaunchedEffect to request focus to username field when emailConfirmed becomes true
                LaunchedEffect(emailConfirmed) {
                    if (emailConfirmed) {
                        // Add a small delay to allow UI to recompose and attach FocusRequester
                        delay(100) // Adjust delay if needed, 100ms is usually sufficient
                        usernameFocusRequester.requestFocus()
                    }
                }


                Column(
                    modifier = Modifier
                        .fillMaxSize() // Fill max size to allow SpaceBetween
                        .padding(horizontal = 24.dp) // Consistent horizontal padding
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween // Distribute content vertically
                ) {
                    Column( // Group top content
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(48.dp)) // Top padding

                        Text(
                            modifier = Modifier.padding(horizontal = 8.dp), // Adjust padding for text
                            text = stringResource(R.string.please_enter_valid_information_to_access_your_dashboard),
                            style = MaterialTheme.typography.bodyLarge, // Slightly larger for readability
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(32.dp)) // Space after intro text

                        if (emailConfirmed) {
                            // Full registration form
                            OutlinedTextField(
                                singleLine = true,
                                value = usernameText,
                                onValueChange = { newValue ->
                                    // Remove spaces from input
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
                                    .padding(bottom = 16.dp) // Consistent vertical padding
                                    .focusRequester(usernameFocusRequester),
                                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(
                                    onNext = { fPasswordFocusRequester.requestFocus() }
                                ),
                                shape = RoundedCornerShape(12.dp), // Consistent rounded corners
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

                            OutlinedTextField(
                                singleLine = true,
                                value = passwordText,
                                onValueChange = { newValue ->
                                    // Remove spaces from input
                                    val filteredValue = newValue.text.replace(" ", "")
                                    val updatedValue = newValue.copy(text = filteredValue)
                                    passwordText = updatedValue
                                    // Update passwordsMismatch only if confirmPasswordText is not blank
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
                                    .padding(bottom = 16.dp) // Consistent vertical padding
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
                                isError = passwordError.isNotEmpty(),
                                supportingText = if (passwordError.isNotEmpty()) {
                                    {
                                        Text(
                                            text = passwordError,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                } else null
                            )

                            OutlinedTextField(
                                singleLine = true,
                                value = confirmPasswordText,
                                onValueChange = { newValue ->
                                    // Remove spaces from input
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
                                isError = confirmPasswordError.isNotEmpty() || passwordsMismatch,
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
                                supportingText = if (confirmPasswordError.isNotEmpty()) {
                                    {
                                        Text(
                                            text = confirmPasswordError,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                } else null
                            )

                            OutlinedTextField(
                                singleLine = true,
                                value = emailConfirmationCodeText,
                                onValueChange = { newValue ->
                                    // Remove spaces from input
                                    val filteredValue = newValue.text.replace(" ", "")
                                    if (filteredValue.length <= 6) {
                                        emailConfirmationCodeText = newValue.copy(text = filteredValue)
                                    }
                                },
                                label = { Text(text = confirmationCodeLabelText) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(id = R.drawable.key), // New icon for key
                                        contentDescription = "Confirmation Code Icon",
                                        modifier = Modifier
                                            .size(24.dp)
                                            .padding(start = 8.dp)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(confirmationCodeFocusRequester), // Removed vertical padding here
                                keyboardOptions = KeyboardOptions.Default.copy(
                                    keyboardType = KeyboardType.Number, // Suggest numeric keyboard
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        // Moved validation and signup call to the button click for single source of truth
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
                        } else {
                            // Email confirmation form
                            OutlinedTextField(
                                singleLine = true,
                                value = emailText,
                                isError = isEmailError,
                                onValueChange = { newValue ->
                                    // Remove spaces from input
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
                                modifier = Modifier
                                    .fillMaxWidth(), // Removed vertical padding here, using Spacer below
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
                                            isEmailError = true
                                            Toast.makeText(
                                                mContext,
                                                mContext.getString(R.string.please_enter_a_valid_email),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                ),
                                shape = RoundedCornerShape(12.dp), // Consistent rounded corners
                                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)
                            )
                            if (isEmailError && emailText.text.isNotEmpty()) { // Show error message only if error and not empty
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
                        }

                        Spacer(modifier = Modifier.height(32.dp)) // Space before button
                    }

                    Button(
                        onClick = {
                            if (!emailConfirmed) { // First stage: Confirm Email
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
                            } else { // Second stage: Sign Up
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
                        colors = ButtonDefaults.buttonColors(primaryBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp) // Consistent button height
                            .padding(horizontal = 8.dp), // Padding inside the column for button
                        shape = RoundedCornerShape(12.dp), // Consistent rounded corners
                        enabled = if (!emailConfirmed) {
                            emailRegex.matches(emailText.text) && emailText.text.isNotBlank() && sendConfirmationCodeState !is ResultBody.Loading // Enable only if email is valid and not loading
                        } else {
                            usernameText.text.isNotBlank() && passwordText.text.isNotBlank() &&
                                    confirmPasswordText.text.isNotBlank() && emailConfirmationCodeText.text.isNotBlank() &&
                                    passwordText.text == confirmPasswordText.text &&
                                    signUpState !is ResultBody.Loading // Enable only if all fields are filled, passwords match, and not loading
                        }
                    ) {
                        Text(
                            text = if (!emailConfirmed) stringResource(R.string.confirm) else stringResource(
                                R.string.sign_up_button_text
                            ),
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp)) // Bottom padding
                }
            }
        },
    )
}