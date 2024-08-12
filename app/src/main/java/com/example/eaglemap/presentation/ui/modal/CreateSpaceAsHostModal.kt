package com.example.eaglemap.presentation.ui.modal

import android.widget.Toast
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.eaglemap.R
import com.example.eaglemap.presentation.ui.theme.blacky
import com.example.eaglemap.presentation.ui.theme.yellow
import com.example.eaglemap.presentation.viewmodel.SpaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSpaceAsHostModal( spaceViewModel: SpaceViewModel,onDismiss: () -> Unit,) {
    val modalBottomSheetState = rememberModalBottomSheetState()
    var spaceNameText by remember { mutableStateOf(TextFieldValue("")) }
    var spacePasswordText by remember { mutableStateOf(TextFieldValue("")) }
    val mContext = LocalContext.current;


    ModalBottomSheet(
        onDismissRequest = { onDismiss() },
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
                text = stringResource(R.string.enter_the_desired_information),
                style = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.primary)
            )

            OutlinedTextField(
                value = spaceNameText,
                onValueChange = { it -> spaceNameText = it },
                label = ({ Text(text = stringResource(R.string.space_name)) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
            )
            OutlinedTextField(
                value = spacePasswordText,
                onValueChange = { it -> spacePasswordText = it },
                label = ({ Text(text = stringResource(R.string.space_password)) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 30.dp)
            )
            Button(
                onClick = {
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(blacky),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)

            ) {
                Text(
                    text = stringResource(R.string.cancel),
                    color = MaterialTheme.colorScheme.background
                )
            }
            Button(
                onClick = {
                    if(spaceNameText.text.isNotBlank() && spacePasswordText.text.isNotBlank()){
                        spaceViewModel.createSpace(spaceNameText.text,spacePasswordText.text)
                    }else{
                        Toast.makeText(
                            mContext,
                            "Both name and password are required to create a Space!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(yellow),
                modifier = Modifier
                    .fillMaxWidth()

            ) {
                Text(text = stringResource(R.string.create), color = blacky)
            }
        }

    }
}

@Preview
@Composable
fun ModalPreview() {
//    CreateSpaceAsHostModal() {}
}