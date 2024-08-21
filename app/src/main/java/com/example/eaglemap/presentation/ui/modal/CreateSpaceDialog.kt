package com.example.eaglemap.presentation.ui.modal

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.eaglemap.R
import com.example.eaglemap.presentation.ui.theme.blacky
import com.example.eaglemap.presentation.ui.theme.yellow
import com.example.eaglemap.presentation.viewmodel.SpaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSpaceDialog(spaceViewModel: SpaceViewModel, onDismiss: () -> Unit,) {
    var spaceNameText by remember { mutableStateOf(TextFieldValue("")) }
    var spacePasswordText by remember { mutableStateOf(TextFieldValue("")) }
    val mContext = LocalContext.current;

    val passwordFocusRequester = FocusRequester()
//    val view = LocalView.current
//    var imeHeight by remember { mutableStateOf(0) }
//    LaunchedEffect(view) {
//        ViewCompat.setOnApplyWindowInsetsListener(view) { _, insets ->
//            imeHeight = insets.getInsets(Type.ime()).bottom
//            insets
//        }
//    }


    Dialog(
        onDismissRequest = { onDismiss() },
    ) {

        Box (
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp)  // Apply rounded corners here
                )
        ){
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp,),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    modifier = Modifier.padding(vertical = 16.dp),
                    text = stringResource(R.string.enter_the_desired_information),
                    style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.primary, fontSize = 20.sp)
                )



                OutlinedTextField(
                    value = spaceNameText,
                    onValueChange = { it -> spaceNameText = it },
                    label = ({ Text(text = stringResource(R.string.space_name)) }),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(
                        onNext = { passwordFocusRequester.requestFocus() }
                    )
                )
                OutlinedTextField(
                    value = spacePasswordText,
                    onValueChange = { it -> spacePasswordText = it },
                    label = ({ Text(text = stringResource(R.string.space_password)) }),
                    singleLine = true,

                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(passwordFocusRequester)
                        .padding(top = 10.dp, bottom = 30.dp),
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
                                    "Both name and password are required to create a Space!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(blacky),
                        modifier = Modifier
                            .weight(1f)

                    ) {
                        Text(
                            text = stringResource(R.string.cancel),
                            color = MaterialTheme.colorScheme.background
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (spaceNameText.text.isNotBlank() && spacePasswordText.text.isNotBlank()) {
                                spaceViewModel.createSpace(spaceNameText.text, spacePasswordText.text)
                            } else {
                                Toast.makeText(
                                    mContext,
                                    "Both name and password are required to create a Space!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(yellow),
                        modifier = Modifier
                            .weight(1f)

                    ) {
                        Text(text = stringResource(R.string.create), color = blacky)
                    }
                }

            }
        }

    }
}

@Preview
@Composable
fun ModalPreview() {
//    CreateSpaceAsHostModal() {}
}