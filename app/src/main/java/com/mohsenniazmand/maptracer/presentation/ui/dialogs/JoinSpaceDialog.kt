package com.mohsenniazmand.maptracer.presentation.ui.dialogs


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
import com.mohsenniazmand.maptracer.presentation.ui.theme.darkAccent
import com.mohsenniazmand.maptracer.presentation.ui.theme.primaryBlue
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JoinSpaceDialog(spaceViewModel: SpaceViewModel, onDismiss: () -> Unit,joinSpaceName:String?) {
    val modalBottomSheetState = rememberModalBottomSheetState()
    var spaceNameText by remember { mutableStateOf(TextFieldValue("")) }
    var spacePasswordText by remember { mutableStateOf(TextFieldValue("")) }
    val focusManager = LocalFocusManager.current
    val passwordFocusRequester = FocusRequester()
    LaunchedEffect(Unit) {
        modalBottomSheetState.show()
    }

    LaunchedEffect(joinSpaceName) {
        if(joinSpaceName!=null){
            spaceNameText=TextFieldValue(joinSpaceName)
        }
    }

    Dialog(
        onDismissRequest = {
            spaceNameText = TextFieldValue("") // Optionally reset text fields
            spacePasswordText = TextFieldValue("")
            onDismiss()
        },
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
                    modifier = Modifier.padding(bottom = 30.dp),
                    text = stringResource(R.string.enter_the_specifications_of_the_desired_space),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = spaceNameText,
                    onValueChange = { it -> spaceNameText = it },
                    label = ({ Text(text = stringResource(id = R.string.space_name)) }),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(
                        onNext = { passwordFocusRequester.requestFocus() }
                    ),
                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)
                )
                OutlinedTextField(
                    value = spacePasswordText,
                    onValueChange = { it -> spacePasswordText = it },
                    label = ({ Text(text = stringResource(id = R.string.space_password)) }),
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
                                spaceViewModel.joinSpace(spaceNameText.text, spacePasswordText.text)
                                spaceNameText = TextFieldValue("")
                                spacePasswordText = TextFieldValue("")
                                onDismiss()
                            }
                        }
                    ),
                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)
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


              ) {
                  Text(
                      text = stringResource(id = R.string.cancel),
                      color = MaterialTheme.colorScheme.background
                  )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Button(
                  onClick = {
                      if (spaceNameText.text.isNotBlank() && spacePasswordText.text.isNotBlank()) {
                          spaceViewModel.joinSpace(spaceNameText.text, spacePasswordText.text)
                          spaceNameText = TextFieldValue("")
                          spacePasswordText = TextFieldValue("")
                          onDismiss()
                      }

                  },
                  colors = ButtonDefaults.buttonColors(primaryBlue),
                  modifier = Modifier
                      .weight(1f)

              ) {
                  Text(text = stringResource(R.string.join), color = Color.White)
              }
          }
            }
        }

    }
}
