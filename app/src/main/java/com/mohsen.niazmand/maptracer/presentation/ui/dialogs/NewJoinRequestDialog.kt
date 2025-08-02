package com.mohsen.niazmand.maptracer.presentation.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.mohsen.niazmand.maptracer.R
import com.mohsen.niazmand.maptracer.presentation.ui.theme.darkAccent
import com.mohsen.niazmand.maptracer.presentation.ui.theme.primaryBlue

@Composable
fun NewJoinRequestDialog(onDismiss: () -> Unit, onAccept: () -> Unit, onDecline: () -> Unit, userName: String) {
    Dialog(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(all = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                modifier = Modifier.padding(bottom = 24.dp),
                text = stringResource(R.string.new_join_request),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )

            Text(
                text = "$userName " + stringResource(id = R.string.requested_to_join_your_space),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)
            )

            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onDecline,
                    colors = ButtonDefaults.buttonColors(darkAccent),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.decline),
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Button(
                    onClick = onAccept,
                    colors = ButtonDefaults.buttonColors(primaryBlue),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = stringResource(id = R.string.accept), color = Color.White)
                }
            }
        }
    }
}