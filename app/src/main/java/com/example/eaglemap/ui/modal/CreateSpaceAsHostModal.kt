package com.example.eaglemap.ui.modal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.eaglemap.ui.navigation.Map
import com.example.eaglemap.ui.theme.blacky
import com.example.eaglemap.ui.theme.yellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSpaceAsHostModal(onDismiss:()->Unit) {
    val modalBottomSheetState = rememberModalBottomSheetState()
    var spaceNameText by remember { mutableStateOf(TextFieldValue("")) }
    var spacePasswordText by remember { mutableStateOf(TextFieldValue("")) }


    ModalBottomSheet(
        onDismissRequest = { onDismiss() },
        sheetState = modalBottomSheetState,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Column(modifier = Modifier
            .fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                modifier = Modifier.padding(bottom = 30.dp),
                text = "Enter the desired information",
                style = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.primary)
            )

            OutlinedTextField(value = spaceNameText,
                onValueChange = { it -> spaceNameText = it },
                label = ({ Text(text = "Space Name") }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            )
            OutlinedTextField(value = spacePasswordText,
                onValueChange = { it -> spacePasswordText = it },
                label = ({ Text(text = "Space Password") }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp,top=10.dp, bottom = 30.dp)
            )
            Button(
                onClick = {
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(blacky),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)

            ) {
                Text(text = "cancel", color = MaterialTheme.colorScheme.background)
            }
            Button(
                onClick = {
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(yellow),
                modifier = Modifier.fillMaxWidth().padding(end = 20.dp, start = 20.dp, bottom = 20.dp)

            ) {
                Text(text = "Create", color = blacky)
            }
           }
       
    }
}
@Preview
@Composable
fun ModalPreview(){
    CreateSpaceAsHostModal() {}
}