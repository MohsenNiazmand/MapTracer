package com.example.eaglemap.presentation.ui.modal


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.eaglemap.R
import com.example.eaglemap.presentation.ui.theme.blacky
import com.example.eaglemap.presentation.ui.theme.yellow
import com.example.eaglemap.presentation.viewmodel.SpaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JoinSpaceModal(spaceViewModel: SpaceViewModel, onDismiss: () -> Unit) {
    val modalBottomSheetState = rememberModalBottomSheetState()
    var spaceNameText by remember { mutableStateOf(TextFieldValue("")) }
    var spacePasswordText by remember { mutableStateOf(TextFieldValue("")) }

    LaunchedEffect(Unit) {
        modalBottomSheetState.show()
    }

    ModalBottomSheet(
        onDismissRequest = {
            spaceNameText = TextFieldValue("") // Optionally reset text fields
            spacePasswordText = TextFieldValue("")
            onDismiss()
                           },
        sheetState = modalBottomSheetState,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp, 16.dp, 16.dp, 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                modifier = Modifier.padding(bottom = 30.dp),
                text = stringResource(R.string.enter_the_specifications_of_the_desired_space),
                style = MaterialTheme.typography.titleMedium,
            )

            OutlinedTextField(
                value = spaceNameText,
                onValueChange = { it -> spaceNameText = it },
                label = ({ Text(text = stringResource(id = R.string.space_name)) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
            )
            OutlinedTextField(
                value = spacePasswordText,
                onValueChange = { it -> spacePasswordText = it },
                label = ({ Text(text = stringResource(id = R.string.space_password)) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 30.dp)
            )

            Button(
                onClick = {
                    spaceNameText = TextFieldValue("")
                    spacePasswordText = TextFieldValue("")
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(blacky),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding( vertical = 10.dp)

            ) {
                Text(
                    text = stringResource(id = R.string.cancel),
                    color = MaterialTheme.colorScheme.background
                )
            }
            Button(
                onClick = {
                    if(spaceNameText.text.isNotBlank() && spacePasswordText.text.isNotBlank()){
                        spaceViewModel.joinSpace(spaceNameText.text,spacePasswordText.text)
                        spaceNameText = TextFieldValue("")
                        spacePasswordText = TextFieldValue("")
                        onDismiss()
                    }

                },
                colors = ButtonDefaults.buttonColors(yellow),
                modifier = Modifier
                    .fillMaxWidth()

            ) {
                Text(text = stringResource(R.string.request_to_join), color = blacky)
            }
        }

    }
}
