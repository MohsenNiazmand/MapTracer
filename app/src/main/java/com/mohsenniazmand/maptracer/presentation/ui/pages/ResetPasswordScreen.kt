package com.mohsenniazmand.maptracer.presentation.ui.pages


import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.mohsenniazmand.maptracer.util.PasswordValidationHelper
import com.mohsenniazmand.maptracer.util.ResultBody

@Composable
fun ResetPasswordScreen(
    onConfirmClicked: () -> Unit = {},
    authViewModel: AuthViewModel

) {
    val resetPasswordState by authViewModel.resetPasswordState.collectAsState()
    val scrollState = rememberScrollState()

    val mContext = LocalContext.current
    var passwordText by remember { mutableStateOf(TextFieldValue("")) }
    var confirmPasswordText by remember { mutableStateOf(TextFieldValue("")) }
    var emailConfirmationCodeText by remember { mutableStateOf(TextFieldValue("")) }

    var passwordVisible by remember { mutableStateOf(false) } // State for password visibility
    var confirmPasswordVisible by remember { mutableStateOf(false) } // State for confirm password visibility
    var passwordsMismatch by remember { mutableStateOf(false) } // State for password mismatch error
    var isCodeError by remember { mutableStateOf(false) } // State for confirmation code error (if needed)

    // Add validation state variables
    var passwordError by remember { mutableStateOf("") }
    var confirmPasswordError by remember { mutableStateOf("") }
    var confirmationCodeError by remember { mutableStateOf("") }

    val focusManager = LocalFocusManager.current
    val fPasswordFocusRequester = remember { FocusRequester() }
    val sPasswordFocusRequester = remember { FocusRequester() }

    // Get string resources for validation
    val passwordLabelText = stringResource(id = R.string.new_password)
    val confirmPasswordLabelText = stringResource(id = R.string.retype_new_password)
    val confirmationCodeLabelText = stringResource(id = R.string.email_confirmation_code)
    val isRequiredText = stringResource(id = R.string.is_required)
    val mustBeAtLeast8CharactersText = stringResource(id = R.string.must_be_at_least_8_characters)
    val mustBeAtLeast6DigitsText = stringResource(id = R.string.must_be_at_least_6_digits)
    val mustContainUppercaseLowercaseText = stringResource(id = R.string.must_contain_uppercase_lowercase)
    val passwordsNotEqualText = stringResource(id = R.string.passwords_are_not_equal)

    // Password strength validation
    val passwordRequirements = PasswordValidationHelper.checkPasswordRequirements(passwordText.text)
    val passwordMinLengthMet = passwordRequirements.minLengthMet
    val passwordHasUppercase = passwordRequirements.hasUppercase
    val passwordHasLowercase = passwordRequirements.hasLowercase
    val passwordRequirementsMet = passwordRequirements.allMet

    // Validation function
    fun validateFields(): Boolean {
        var isValid = true
        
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
        // UX Enhancement: Auto-focus New Password field when 6 digits are entered
        if (emailConfirmationCodeText.text.length == 6) {
            fPasswordFocusRequester.requestFocus()
        }
    }


    AppPage(appBarTitle = stringResource(R.string.new_password)) {
        DisposableEffect(Unit) {
            onDispose {
                authViewModel.clearStates()
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when (resetPasswordState) {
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
                            mContext.getString(R.string.password_reset_successful),
                            Toast.LENGTH_SHORT
                        ).show()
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

                null -> { /* Do nothing */ }
            }

            // --- SCROLLABLE CONTENT (Instructions and Input Fields) ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp) // Consistent horizontal padding
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(48.dp)) // Top padding

                // Instructional Text (UX Improvement)
                Text(
                    text = stringResource(R.string.enter_code_and_new_password_instruction), // New string resource needed
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                Spacer(modifier = Modifier.height(32.dp))

                // Email Confirmation Code Field
                OutlinedTextField(
                    singleLine = true,
                    value = emailConfirmationCodeText,
                    onValueChange = { newValue ->
                        val filteredValue = newValue.text.replace(" ", "")
                        emailConfirmationCodeText = newValue.copy(text = filteredValue)
                    },
                    label = { Text(text = stringResource(id = R.string.email_confirmation_code)) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.key),
                            contentDescription = "Confirmation Code Icon",
                            modifier = Modifier.size(24.dp).padding(start = 8.dp)
                        )
                    },
                    isError = confirmationCodeError.isNotEmpty(),
                    placeholder = { Text(text = "123456") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { fPasswordFocusRequester.requestFocus() }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr),
                    supportingText = if (confirmationCodeError.isNotEmpty()) {
                        { Text(text = confirmationCodeError, color = MaterialTheme.colorScheme.error) }
                    } else null
                )

                // New Password Field with Live Strength Indicator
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
                    label = { Text(text = stringResource(id = R.string.new_password)) },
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
                                painter = painterResource(id = image),
                                contentDescription = description,
                                modifier = Modifier.size(24.dp)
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

                // Re-type New Password Field
                OutlinedTextField(
                    singleLine = true,
                    value = confirmPasswordText,
                    onValueChange = { newValue ->
                        val filteredValue = newValue.text.replace(" ", "")
                        val updatedValue = newValue.copy(text = filteredValue)
                        confirmPasswordText = updatedValue
                        passwordsMismatch = passwordText.text != filteredValue
                    },
                    label = { Text(text = stringResource(R.string.retype_new_password)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = "Lock Icon",
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    },
                    trailingIcon = {
                        val image = if (confirmPasswordVisible) R.drawable.visibility else R.drawable.visibility_off
                        val description = if (confirmPasswordVisible) "Hide password" else "Show password"
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(
                                painter = painterResource(id = image),
                                contentDescription = description,
                                modifier = Modifier.size(24.dp)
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
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }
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

                Spacer(modifier = Modifier.height(32.dp)) // Placeholder to push content up
            }


            // --- FIXED BOTTOM CTA AREA (Sticky Footer) ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp)
                    .imePadding()
                    .background(MaterialTheme.colorScheme.surface), // Use surface color for continuity
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = {
                        if (validateFields()) {
                            authViewModel.resetPassword(
                                confirmationCode = emailConfirmationCodeText.text,
                                password = passwordText.text
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(primaryBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp) // Consistent button height
                        .padding(horizontal = 8.dp), // Consistent horizontal padding
                    shape = RoundedCornerShape(12.dp), // Consistent rounded corners
                    enabled = emailConfirmationCodeText.text.isNotBlank() &&
                            passwordText.text.isNotBlank() && confirmPasswordText.text.isNotBlank() &&
                            passwordText.text == confirmPasswordText.text &&
                            (IS_DEVELOPMENT_MODE || passwordRequirementsMet) &&
                            resetPasswordState !is ResultBody.Loading
                ) {
                    Text(
                        text = stringResource(R.string.confirm),
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Spacer(modifier = Modifier.height(24.dp)) // Bottom padding
            }
        }
    }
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