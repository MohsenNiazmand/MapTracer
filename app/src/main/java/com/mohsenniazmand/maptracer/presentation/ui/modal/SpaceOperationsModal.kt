package com.mohsenniazmand.maptracer.presentation.ui.modal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.presentation.ui.theme.primaryBlue


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpaceOperationsModal(
    onDismiss: () -> Unit,
    onJoinClick: () -> Unit,
    onCreateClick: () -> Unit
) {
    val modalBottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modalBottomSheetState,
        containerColor = MaterialTheme.colorScheme.surface, // Use surface for better appearance
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Column(
            modifier = Modifier.padding(
                start = 24.dp,
                end = 24.dp,
                bottom = 48.dp // Increased bottom padding for aesthetic finish
            ),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            // 1. Title/Subtitle - Improved Clarity
            Text(
                // Assuming R.string.space_operations_title is "Space Options" or similar
                text = stringResource(R.string.space_operations_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // 2. Subtitle - More focused explanation
            Text(
                text = stringResource(R.string.select_action_create_or_join), // New string for clarity: "Select an action to continue."
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // 3. Primary Action: Create New Space
            Button(
                onClick = onCreateClick,
                colors = ButtonDefaults.buttonColors(primaryBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp) // Consistent shape
            ) {
                // Simplified text: "Create New Space"
                Text(text = stringResource(R.string.create_new_space), color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Secondary Action: Join Space (Reduced Visual Weight)
            OutlinedButton( // Changed to OutlinedButton
                onClick = onJoinClick,
                // Using MaterialTheme.colorScheme.primary for the border color
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp) // Consistent shape
            ) {
                // Simplified text: "Join Space"
                Text(text = stringResource(R.string.join_space_action))
            }
        }
    }
}