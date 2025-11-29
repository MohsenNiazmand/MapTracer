package com.mohsenniazmand.maptracer.presentation.ui.dialogs


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.window.Dialog
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.IS_DEVELOPMENT_MODE
import com.mohsenniazmand.maptracer.presentation.ui.theme.primaryBlue
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JoinSpaceDialog(spaceViewModel: SpaceViewModel, onDismiss: () -> Unit, joinSpaceName: String?) {
    rememberModalBottomSheetState()
    
    val isSpaceNameRequired = joinSpaceName == null
    
    var spaceNameText by remember { mutableStateOf(TextFieldValue(joinSpaceName ?: "")) }
    var spacePasswordText by remember { mutableStateOf(TextFieldValue("")) }
    var spaceNameError by remember { mutableStateOf("") }
    var spacePasswordError by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    
    val focusManager = LocalFocusManager.current
    val spaceNameFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }

    LaunchedEffect(spacePasswordText.text) {
        if (spacePasswordError.isNotEmpty() && spacePasswordText.text.isNotBlank()) {
            spacePasswordError = ""
        }
    }

    LaunchedEffect(Unit) {
        if (isSpaceNameRequired) {
            spaceNameFocusRequester.requestFocus()
        } else {
            passwordFocusRequester.requestFocus()
        }
    }

    val spaceNameLabel = stringResource(R.string.space_name)
    val spacePasswordLabel = stringResource(R.string.space_password)
    val isRequiredText = stringResource(R.string.is_required)
    val mustBeAtLeast3CharactersText = stringResource(R.string.must_be_at_least_3_characters)
    val mustBeAtLeast4CharactersText = stringResource(R.string.must_be_at_least_4_characters)

    fun validateFields(): Boolean {
        var isValid = true
        
        if (isSpaceNameRequired) {
            if (spaceNameText.text.isBlank()) {
                spaceNameError = "$spaceNameLabel $isRequiredText"
                isValid = false
            } else if (!IS_DEVELOPMENT_MODE && spaceNameText.text.length < 3) {
                spaceNameError = "$spaceNameLabel $mustBeAtLeast3CharactersText"
                isValid = false
            } else {
                spaceNameError = ""
            }
        }
        
        if (spacePasswordText.text.isBlank()) {
            spacePasswordError = "$spacePasswordLabel $isRequiredText"
            isValid = false
        } else if (!IS_DEVELOPMENT_MODE && spacePasswordText.text.length < 4) {
            spacePasswordError = "$spacePasswordLabel $mustBeAtLeast4CharactersText"
            isValid = false
        } else {
            spacePasswordError = ""
        }
        
        return isValid
    }

    val finalSpaceName = if (isSpaceNameRequired) spaceNameText.text else joinSpaceName!!

    Dialog(
        onDismissRequest = {
            spaceNameText = TextFieldValue("")
            spacePasswordText = TextFieldValue("")
            onDismiss()
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(all = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            Text(
                text = stringResource(R.string.join_space_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

            // Subtitle
            Text(
                text = stringResource(R.string.join_space_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            )

            // Space Name Field (if required)
            if (isSpaceNameRequired) {
                OutlinedTextField(
                    value = spaceNameText,
                    onValueChange = { newValue ->
                        val filteredValue = newValue.text.replace(" ", "")
                        if (IS_DEVELOPMENT_MODE || filteredValue.length <= 30) {
                            spaceNameText = newValue.copy(text = filteredValue)
                        }
                    },
                    label = { Text(text = spaceNameLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .focusRequester(spaceNameFocusRequester),
                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(
                        onNext = { passwordFocusRequester.requestFocus() }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr),
                    isError = spaceNameError.isNotEmpty(),
                    supportingText = if (spaceNameError.isNotEmpty()) {
                        { Text(text = spaceNameError, color = MaterialTheme.colorScheme.error) }
                    } else null
                )
            } else {
                // Space Name Field (prefilled and disabled)
                OutlinedTextField(
                    value = spaceNameText,
                    onValueChange = {},
                    label = { Text(text = spaceNameLabel) },
                    singleLine = true,
                    enabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)
                )
            }

            // Password Field with visibility toggle
            OutlinedTextField(
                value = spacePasswordText,
                onValueChange = { newValue ->
                    val filteredValue = newValue.text.replace(" ", "")
                    if (IS_DEVELOPMENT_MODE || filteredValue.length <= 20) {
                        spacePasswordText = newValue.copy(text = filteredValue)
                    }
                },
                label = { Text(text = spacePasswordLabel) },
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
                    val description = if (passwordVisible) "Hide password" else "Show password"
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            painter = painterResource(id = image),
                            contentDescription = description,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(passwordFocusRequester)
                    .padding(bottom = 32.dp),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (validateFields()) {
                            spaceViewModel.joinSpace(finalSpaceName, spacePasswordText.text)
                            spaceNameText = TextFieldValue("")
                            spacePasswordText = TextFieldValue("")
                            spaceViewModel.listenAdmissionEvents()
                            onDismiss()
                        }
                    }
                ),
                shape = RoundedCornerShape(12.dp),
                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr),
                isError = spacePasswordError.isNotEmpty(),
                supportingText = if (spacePasswordError.isNotEmpty()) {
                    { Text(text = spacePasswordError, color = MaterialTheme.colorScheme.error) }
                } else null
            )

            // Action Buttons
            Row(modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = {
                        spaceNameText = TextFieldValue("")
                        spacePasswordText = TextFieldValue("")
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.cancel),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Button(
                    onClick = {
                        if (validateFields()) {
                            spaceViewModel.joinSpace(finalSpaceName, spacePasswordText.text)
                            spaceNameText = TextFieldValue("")
                            spacePasswordText = TextFieldValue("")
                            spaceViewModel.listenAdmissionEvents()
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(primaryBlue),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = if (isSpaceNameRequired) {
                        spaceNameText.text.isNotBlank() && spacePasswordText.text.isNotBlank() &&
                                (IS_DEVELOPMENT_MODE || (spaceNameText.text.length >= 3 && spacePasswordText.text.length >= 4))
                    } else {
                        spacePasswordText.text.isNotBlank() &&
                                (IS_DEVELOPMENT_MODE || spacePasswordText.text.length >= 4)
                    }
                ) {
                    Text(text = stringResource(R.string.join), color = Color.White)
                }
            }
        }
    }
}
