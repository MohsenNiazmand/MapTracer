package com.example.eaglemap.presentation.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.AlertDialog
import androidx.compose.material.OutlinedButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.eaglemap.R
import com.example.eaglemap.presentation.ui.theme.errorRed
import com.example.eaglemap.presentation.ui.theme.offWhite

@Composable
fun EagleWarningDialog(
    onDismiss: () -> Unit,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    text: String,
    icon: @Composable () -> Unit = {
        Icon(
            Icons.Filled.Warning,
            tint = errorRed,
            modifier = Modifier.size(120.dp),
            contentDescription = "Warning Icon"
        )
    }
) {
    AlertDialog(
        shape = RoundedCornerShape(16.dp),  // Set the corner radius here
        onDismissRequest = onDismiss,
        buttons = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedButton(
                    modifier = Modifier.width(140.dp),
//                    colors = ButtonDefaults.buttonColors(yellow),
                    shape = RoundedCornerShape(40.dp),
                    onClick = {
                        onDecline()
                    }) {
                    Text(stringResource(id = R.string.decline))
                }

                Spacer(modifier = Modifier.width(32.dp))
                Button(
                    modifier = Modifier.width(140.dp),

                    colors = ButtonDefaults.buttonColors(errorRed),

                    onClick = {
                        onAccept()
                    }) {
                    Text(stringResource(id = R.string.accept), color = offWhite)
                }

            }
        },

        title = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
               icon()
            }
        },
        text = {
            Text(
                text,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp)
            )
        }
    )
}