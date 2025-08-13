package com.mohsenniazmand.maptracer.util
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.mohsenniazmand.maptracer.R

@Composable
fun rememberPermissionRequester(
    permission: String,
    rationaleText: String,
    onPermissionGranted: () -> Unit
): () -> Unit {
    val context = LocalContext.current
    val activity = context as? Activity

    var showPermissionDialog by remember { mutableStateOf(false) }

    var isPermanentlyDenied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            onPermissionGranted()
        } else {
            isPermanentlyDenied = !ActivityCompat.shouldShowRequestPermissionRationale(activity!!, permission)
            showPermissionDialog = true
        }
    }

    if (showPermissionDialog && activity != null) {
        val title = if (isPermanentlyDenied) stringResource(R.string.permission_permanently_denied) else stringResource(R.string.permission_required)
        val dialogText = if (isPermanentlyDenied) {
            stringResource(R.string.permission_permanently_denied_message)
        } else {
            rationaleText
        }

        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    color = if (isPermanentlyDenied) Color.Red else MaterialTheme.colorScheme.onSurface
                )
            },
            text = { Text(text = dialogText, color = if (isPermanentlyDenied) Color.Red else MaterialTheme.colorScheme.onSurface) },
            confirmButton = {
                if (isPermanentlyDenied) {
                    TextButton(onClick = {
                        showPermissionDialog = false
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    }) {
                        Text(stringResource(R.string.go_to_settings))
                    }
                } else {
                    TextButton(onClick = {
                        showPermissionDialog = false
                        permissionLauncher.launch(permission)
                    }) {
                        Text(stringResource(R.string.allow))
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDialog = false }) {
                    Text(if (isPermanentlyDenied) stringResource(R.string.cancel) else stringResource(R.string.deny))
                }
            }
        )
    }

    return {
        if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
            onPermissionGranted()
        } else {
            if (ActivityCompat.shouldShowRequestPermissionRationale(activity!!, permission)) {
                isPermanentlyDenied = false
                showPermissionDialog = true
            } else {
                permissionLauncher.launch(permission)
            }
        }
    }
}