package com.mohsenniazmand.maptracer.presentation.ui.dialogs

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mohsenniazmand.maptracer.R

@Composable
fun NewJoinRequestDialog(onDismiss: () -> Unit, onAccept: () -> Unit, onDecline: () -> Unit, userName:String){

    AlertDialog(
        shape = RoundedCornerShape(16.dp),  // Set the corner radius here

        onDismissRequest =onDismiss,
        confirmButton = {
            Button(
                modifier = Modifier.padding(end = 8.dp, bottom = 8.dp, start = 8.dp)
                ,onClick = {
                    onAccept()
            }) {
                Text(stringResource(id = R.string.accept))
            }
        },
        dismissButton = {
            Button(
                modifier = Modifier.padding(),
                onClick = {
                    onDecline()
            }) {
                Text(stringResource(id = R.string.decline))
            }
        },
        title = {
            Text(text = stringResource(id = R.string.new_join_request))
        },
        text = {
            Text("$userName " + stringResource(id = R.string.requested_to_join_your_space))
        }
    )
}