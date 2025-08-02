package com.mohsen.niazmand.maptracer.presentation.ui.dialogs

import android.widget.Toast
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.mohsen.niazmand.maptracer.R
import com.mohsen.niazmand.maptracer.presentation.ui.theme.darkAccent
import com.mohsen.niazmand.maptracer.presentation.ui.theme.primaryBlue
import com.mohsen.niazmand.maptracer.presentation.viewmodel.SpaceViewModel

@Composable
fun CreateSpaceDialog(spaceViewModel: SpaceViewModel, onDismiss: () -> Unit,) {
    var spaceNameText by remember { mutableStateOf(TextFieldValue("")) }
    var spacePasswordText by remember { mutableStateOf(TextFieldValue("")) }
    val mContext = LocalContext.current

    val passwordFocusRequester = remember { FocusRequester() }


    Dialog(
        onDismissRequest = { onDismiss() },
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
                text = stringResource(R.string.enter_the_desired_information),
                style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.primary, fontSize = 20.sp)
            )

            OutlinedTextField(
                value = spaceNameText,
                onValueChange = { spaceNameText = it },
                label = { Text(text = stringResource(R.string.space_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp), // Consistent vertical padding
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(
                    onNext = { passwordFocusRequester.requestFocus() }
                ),
                shape = RoundedCornerShape(12.dp), // Consistent rounded corners
                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)
            )
            OutlinedTextField(
                value = spacePasswordText,
                onValueChange = { spacePasswordText = it },
                label = { Text(text = stringResource(R.string.space_password)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(passwordFocusRequester)
                    .padding(bottom = 32.dp), // Adjusted padding for spacing before buttons
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (spaceNameText.text.isNotBlank() && spacePasswordText.text.isNotBlank()) {
                            spaceViewModel.createSpace(
                                spaceNameText.text,
                                spacePasswordText.text
                            )
                        } else {
                            Toast.makeText(
                                mContext,
                                mContext.getString(R.string.both_name_and_password_are_required_to_create_a_space),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                ),
                shape = RoundedCornerShape(12.dp), // Consistent rounded corners
                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)
            )

            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onDismiss() },
                    colors = ButtonDefaults.buttonColors(darkAccent),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp), // Consistent button height
                    shape = RoundedCornerShape(12.dp) // Consistent rounded corners
                ) {
                    Text(
                        text = stringResource(R.string.cancel),
                        color = Color.White // Changed to Color.White for better contrast
                    )
                }
                Spacer(modifier = Modifier.width(16.dp)) // Increased spacing between buttons
                Button(
                    onClick = {
                        if (spaceNameText.text.isNotBlank() && spacePasswordText.text.isNotBlank()) {
                            spaceViewModel.createSpace(spaceNameText.text, spacePasswordText.text)
                        } else {
                            Toast.makeText(
                                mContext,
                                mContext.getString(R.string.both_name_and_password_are_required_to_create_a_space),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(primaryBlue),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp), // Consistent button height
                    shape = RoundedCornerShape(12.dp) // Consistent rounded corners
                ) {
                    Text(text = stringResource(R.string.create), color = Color.White)
                }
            }
        }
    }
}

@Preview
@Composable
fun ModalPreview() {
    // Preview logic
}