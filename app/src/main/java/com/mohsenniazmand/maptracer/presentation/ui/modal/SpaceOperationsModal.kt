package com.mohsenniazmand.maptracer.presentation.ui.modal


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
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.presentation.ui.theme.darkAccent
import com.mohsenniazmand.maptracer.presentation.ui.theme.offWhite
import com.mohsenniazmand.maptracer.presentation.ui.theme.primaryBlue


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpaceOperationsModal(
    onDismiss: () -> Unit,
    onJoinClick: () -> Unit,
    onCreateClick: () -> Unit
) {
    val modalBottomSheetState = rememberModalBottomSheetState()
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
            Modifier
                .padding(bottom = 56.dp, start = 20.dp, end = 20.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            Text(
                text = stringResource(R.string.you_can_create_a_new_space_or_join_existing_spaces),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    onJoinClick()

                },
                colors = ButtonDefaults.buttonColors(darkAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.join_space), color = offWhite)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    onCreateClick()

                },
                colors = ButtonDefaults.buttonColors(primaryBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.create_space_as_host), color = Color.White)
            }

        }
    }
}

