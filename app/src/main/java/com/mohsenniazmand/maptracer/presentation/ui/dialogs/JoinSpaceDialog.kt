package com.mohsenniazmand.maptracer.presentation.ui.dialogs


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.LocalTextStyle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.IS_DEVELOPMENT_MODE
import com.mohsenniazmand.maptracer.presentation.ui.theme.darkAccent
import com.mohsenniazmand.maptracer.presentation.ui.theme.primaryBlue
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JoinSpaceDialog(spaceViewModel: SpaceViewModel, onDismiss: () -> Unit,joinSpaceName:String?) {
    rememberModalBottomSheetState()
    var spaceNameText by remember { mutableStateOf(TextFieldValue("")) }
    var spacePasswordText by remember { mutableStateOf(TextFieldValue("")) }
    var spaceNameError by remember { mutableStateOf("") }
    var spacePasswordError by remember { mutableStateOf("") }
    LocalFocusManager.current
    val passwordFocusRequester = remember { FocusRequester() }

    LaunchedEffect(spaceNameText.text) {
        if (spaceNameError.isNotEmpty() && spaceNameText.text.isNotBlank()) {
            spaceNameError = ""
        }
    }
    
    LaunchedEffect(spacePasswordText.text) {
        if (spacePasswordError.isNotEmpty() && spacePasswordText.text.isNotBlank()) {
            spacePasswordError = ""
        }
    }

    val spaceNameLabel = stringResource(R.string.space_name)
    val spacePasswordLabel = stringResource(R.string.space_password)
    val isRequiredText = stringResource(R.string.is_required)
    val mustBeAtLeast3CharactersText = stringResource(R.string.must_be_at_least_3_characters)
    val mustBeAtLeast4CharactersText = stringResource(R.string.must_be_at_least_4_characters)

    fun validateFields(): Boolean {
        var isValid = true
        
        if (spaceNameText.text.isBlank()) {
            spaceNameError = "$spaceNameLabel $isRequiredText"
            isValid = false
        } else if (!IS_DEVELOPMENT_MODE && spaceNameText.text.length < 3) {
            spaceNameError = "$spaceNameLabel $mustBeAtLeast3CharactersText"
            isValid = false
        } else {
            spaceNameError = ""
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

    LaunchedEffect(joinSpaceName) {
        if(joinSpaceName!=null){
            spaceNameText=TextFieldValue(joinSpaceName)
        }
    }

    Dialog(
        onDismissRequest = {
            spaceNameText = TextFieldValue("")
            spacePasswordText = TextFieldValue("")
            onDismiss()
        },
    ) {
        Column( // Column directly inside Dialog, handling padding and shape
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(all = 24.dp), // Consistent padding for dialog content
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                modifier = Modifier.padding(bottom = 24.dp), // Adjusted padding for spacing
                text = stringResource(R.string.enter_the_specifications_of_the_desired_space),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )

            OutlinedTextField(
                value = spaceNameText,
                onValueChange = { newValue ->
                    // Remove spaces from input
                    val filteredValue = newValue.text.replace(" ", "")
                    if (IS_DEVELOPMENT_MODE || filteredValue.length <= 30) {
                        spaceNameText = newValue.copy(text = filteredValue)
                    }
                },
                label = { Text(text = stringResource(id = R.string.space_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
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
            OutlinedTextField(
                value = spacePasswordText,
                onValueChange = { newValue ->
                    // Remove spaces from input
                    val filteredValue = newValue.text.replace(" ", "")
                    if (IS_DEVELOPMENT_MODE || filteredValue.length <= 20) {
                        spacePasswordText = newValue.copy(text = filteredValue)
                    }
                },
                label = { Text(text = stringResource(id = R.string.space_password)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(passwordFocusRequester)
                    .padding(bottom = 32.dp),
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (validateFields()) {
                            spaceViewModel.joinSpace(spaceNameText.text, spacePasswordText.text)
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

            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        spaceNameText = TextFieldValue("")
                        spacePasswordText = TextFieldValue("")
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(darkAccent),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp), // Consistent button height
                    shape = RoundedCornerShape(12.dp) // Consistent rounded corners
                ) {
                    Text(
                        text = stringResource(id = R.string.cancel),
                        color = Color.White // Changed to Color.White for better contrast
                    )
                }
                Spacer(modifier = Modifier.width(16.dp)) // Increased spacing between buttons
                Button(
                    onClick = {
                        if (validateFields()) {
                            spaceViewModel.joinSpace(spaceNameText.text, spacePasswordText.text)
                            spaceNameText = TextFieldValue("")
                            spacePasswordText = TextFieldValue("")
                            spaceViewModel.listenAdmissionEvents()
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(primaryBlue),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp), // Consistent button height
                    shape = RoundedCornerShape(12.dp) // Consistent rounded corners
                ) {
                    Text(text = stringResource(R.string.join), color = Color.White)
                }
            }
        }
    }
}