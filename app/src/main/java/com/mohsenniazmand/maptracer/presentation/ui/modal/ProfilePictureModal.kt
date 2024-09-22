package com.mohsenniazmand.maptracer.presentation.ui.modal


import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.presentation.ui.theme.darkAccent
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilePictureModal(userViewModel: UserViewModel,hasProfile: Boolean, onDismiss: () -> Unit) {
    val modalBottomSheetState = rememberModalBottomSheetState()
    var chooseSource by remember { mutableStateOf<Boolean>(false) }
    val mContext = LocalContext.current


    ModalBottomSheet(
        onDismissRequest = { onDismiss() },
        sheetState = modalBottomSheetState,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        if (!chooseSource && hasProfile)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp, 16.dp, 16.dp, 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedButton(modifier = Modifier.height(56.dp),onClick = {
                    chooseSource = true

                }, shape = RoundedCornerShape(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically ) {
                        Image(
                            modifier = Modifier.size(24.dp),
                            imageVector = ImageVector.vectorResource(id = R.drawable.upload),
                            contentDescription = "delete"
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = stringResource(R.string.update_profile_picture), color = darkAccent)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(modifier = Modifier.height(56.dp),onClick = {
                    userViewModel.deleteProfilePicture()
                    onDismiss()

                }, shape = RoundedCornerShape(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically ) {
                        Image(
                            modifier = Modifier.size(24.dp),
                            imageVector = ImageVector.vectorResource(id = R.drawable.trash),
                            contentDescription = "delete"
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = stringResource(R.string.remove_profile), color = darkAccent)
                    }
                }
            }
        else
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp, 16.dp, 16.dp, 32.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedButton(modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 16.dp)
                    .height(104.dp),onClick = {
                    onDismiss()
                    userViewModel.onPickImage()
                }, shape = RoundedCornerShape(8.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Image(
                            modifier = Modifier.size(32.dp),
                            imageVector = ImageVector.vectorResource(id = R.drawable.gallery),
                            contentDescription = "gallery"
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = stringResource(id = R.string.gallery), style = MaterialTheme.typography.bodyMedium)
                    }


                }
                Spacer(modifier = Modifier.width(16.dp))
                OutlinedButton(modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 16.dp)
                    .height(104.dp), onClick = {
                        onDismiss()
                    val photoUri = userViewModel.createImageUri(mContext)
                    userViewModel._pickedImageUri.value = photoUri
                    userViewModel.onTakePicture(photoUri)
                }, shape = RoundedCornerShape(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Image(
                            modifier = Modifier.size(32.dp),
                            imageVector = ImageVector.vectorResource(id = R.drawable.camera),
                            contentDescription = "camera"
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = stringResource(id = R.string.camera), style = MaterialTheme.typography.bodyMedium)

                    }


                }
            }


    }
}

