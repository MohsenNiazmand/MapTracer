package com.mohsen.niazmand.maptracer.presentation.ui.modal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mohsen.niazmand.maptracer.R
import com.mohsen.niazmand.maptracer.presentation.ui.theme.darkAccent
import com.mohsen.niazmand.maptracer.presentation.ui.theme.primaryBlue


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpaceOperationsModal(
    onDismiss: () -> Unit,
    onJoinClick: () -> Unit,
    onCreateClick: () -> Unit
) {
    val modalBottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true) // Consistent with others
    val mContext = LocalContext.current


    ModalBottomSheet(
        onDismissRequest = {
            onDismiss()
        },
        sheetState = modalBottomSheetState,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Column(
            // Adjusted padding for consistency and better bottom spacing
            modifier = Modifier.padding(
                start = 24.dp,
                end = 24.dp,
                bottom = 24.dp // Consistent bottom padding
            ),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            Text(
                text = stringResource(R.string.you_can_create_a_new_space_or_join_existing_spaces),
                style = MaterialTheme.typography.bodyLarge, // Adjusted style for better readability
                color = MaterialTheme.colorScheme.onSurfaceVariant // Use a softer text color for explanation
            )
            Spacer(modifier = Modifier.height(32.dp)) // Consistent spacing

            Button(
                onClick = { onJoinClick() },
                colors = ButtonDefaults.buttonColors(darkAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp), // Consistent button height
                shape = MaterialTheme.shapes.medium // Consistent rounded corners (or RoundedCornerShape(12.dp))
            ) {
                Text(text = stringResource(R.string.join_space), color = Color.White) // Changed to Color.White for better contrast
            }

            Spacer(modifier = Modifier.height(16.dp)) // Consistent spacing between buttons

            Button(
                onClick = { onCreateClick() },
                colors = ButtonDefaults.buttonColors(primaryBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp), // Consistent button height
                shape = MaterialTheme.shapes.medium // Consistent rounded corners (or RoundedCornerShape(12.dp))
            ) {
                Text(text = stringResource(R.string.create_space_as_host), color = Color.White)
            }
        }
    }
}