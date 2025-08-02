package com.mohsen.niazmand.maptracer.presentation.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mohsen.niazmand.maptracer.R
import com.mohsen.niazmand.maptracer.data.model.AppVersion
import com.mohsen.niazmand.maptracer.presentation.ui.theme.darkAccent
import com.mohsen.niazmand.maptracer.presentation.ui.theme.primaryBlue

@Composable
fun UpdateDialog(
    appVersion: AppVersion,
    onUpdateClick: () -> Unit,
    onDismiss: () -> Unit = {}
) {
    AlertDialog(
        onDismissRequest = {
            if (!appVersion.force) {
                onDismiss()
            }
        },
        containerColor =  MaterialTheme.colorScheme.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.update),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = appVersion.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = {
            Column {
                Text(
                    text = appVersion.description ?: stringResource(R.string.update_available_message),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Start,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.version_info, appVersion.version),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                appVersion.fileSize?.let { fileSize ->
                    Text(
                        text = stringResource(R.string.file_size, fileSize),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onUpdateClick,
                colors = ButtonDefaults.buttonColors(primaryBlue),
                modifier = Modifier
                    .height(56.dp), // Consistent button height
                shape = RoundedCornerShape(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.download),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(color = Color.White),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = stringResource(R.string.update_now), color = Color.White)
            }
        },
        dismissButton = {
            if (!appVersion.force) {
                Button(onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(darkAccent),
                    modifier = Modifier
                        .height(56.dp).padding(horizontal = 8.dp),
                    shape = RoundedCornerShape(12.dp) // Consistent rounded corners

                    ) {
                    Text(text = stringResource(R.string.later), color = Color.White )
                }
            }
        }
    )
}