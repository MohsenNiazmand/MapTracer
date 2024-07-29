package com.example.eaglemap.presentation.ui.pages

import android.app.Activity
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberImagePainter
import coil.transform.CircleCropTransformation
import com.example.eaglemap.R
import com.example.eaglemap.data.model.UploadProfileResponse
import com.example.eaglemap.data.model.User
import com.example.eaglemap.presentation.ui.modal.ProfilePictureModal
import com.example.eaglemap.presentation.ui.navigation.Login
import com.example.eaglemap.presentation.ui.theme.blacky
import com.example.eaglemap.presentation.ui.theme.whity
import com.example.eaglemap.presentation.viewmodel.AuthViewModel
import com.example.eaglemap.presentation.viewmodel.UserViewModel
import com.example.eaglemap.util.PreferencesManager
import com.example.eaglemap.util.ResultBody
import com.example.eaglemap.util.supportWideScreen
import com.yalantis.ucrop.UCrop
import java.io.File

@Composable
fun ProfileScreen(
    parentNav: NavController,
    authViewModel: AuthViewModel = hiltViewModel(),
    userViewModel: UserViewModel = hiltViewModel(),
) {
    val mContext = LocalContext.current;
    remember { PreferencesManager(mContext) }
    val userState by userViewModel.user.collectAsState()
    var showProfilePictureModalSheet by remember { mutableStateOf(false) }
    if (showProfilePictureModalSheet) {
        ProfilePictureModal {
            showProfilePictureModalSheet = false
        }
    }

    var usernameText by remember { mutableStateOf(("")) }
    var emailText by remember { mutableStateOf(("")) }


    LaunchedEffect(Unit) {
        userViewModel.getUser()
    }
    val activity = LocalContext.current as Activity

    val pickImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            userViewModel.onCropImage(it,activity)
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
        if (success) {
            userViewModel.pickedImageUri.value?.let {
                userViewModel.onCropImage(it,activity)
            }
        }
    }

    val uCropResultLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = UCrop.getOutput(result.data!!)
            uri?.let {
                userViewModel.uploadImage(File(it.path!!))
            }
        }
    }

    // Initialize the ViewModel launchers
    LaunchedEffect(Unit) {
        userViewModel.initLaunchers(pickImageLauncher, takePictureLauncher, uCropResultLauncher)
    }
    val uploadResult by userViewModel.uploadResult.collectAsState()
    val error by userViewModel.error.collectAsState()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .supportWideScreen()
            .padding(16.dp)
    ) {
        if (userState is ResultBody.Loading)
            LinearProgressIndicator(Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(id = R.string.profile),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 48.dp)
        )

        when (userState) {
            is ResultBody.Loading -> {

            }

            is ResultBody.Success -> {
                ProfilePicture(
                    imageUrl = "${(userState as ResultBody.Success<User>).data.profilePicture}",
                    onClick = {
                        showProfilePictureModalSheet = true
                    })

                LaunchedEffect(Unit) {
                    usernameText = (userState as ResultBody.Success<User>).data.username
                    emailText = (userState as ResultBody.Success<User>).data.email

                }
            }

            is ResultBody.Error -> {
                LaunchedEffect(Unit) {
                    Toast.makeText(
                        mContext,
                        "Login Failed: ${(userState as ResultBody.Error).exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            null -> {
                // No state yet, do nothing or show default UI
            }
        }



        when (uploadResult) {
            is ResultBody.Loading -> {

            }

            is ResultBody.Success -> {
                ProfilePicture(
                    imageUrl = "${(uploadResult as ResultBody.Success<UploadProfileResponse>).data.profilePicture}",
                    onClick = {
                        showProfilePictureModalSheet = true
                    })

                LaunchedEffect(Unit) {
//                    usernameText = (uploadResult as ResultBody.Success<UploadProfileResponse>).data.username
//                    emailText = (uploadResult as ResultBody.Success<UploadProfileResponse>).data.email

                }
            }

            is ResultBody.Error -> {
                LaunchedEffect(Unit) {
                    Toast.makeText(
                        mContext,
                        "Login Failed: ${(uploadResult as ResultBody.Error).exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            null -> {
                // No state yet, do nothing or show default UI
            }
        }



        Spacer(modifier = Modifier.height(32.dp))


        Row (){
            Button(onClick = { userViewModel.onPickImage() }) {
                Text(text = "Gallery")
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(onClick = {
                val photoUri =userViewModel.createImageUri(mContext) // Function to create URI for camera image
                userViewModel.onTakePicture(photoUri)

            }) {
                Text(text = "Camera")
            }
        }

        // Handle upload result
        uploadResult?.let {
            // Handle the upload result (e.g., show a message or update UI)
        }

        // Handle error
        error?.let {
            // Show error message
        }



        OutlinedTextField(
            readOnly = true,
            value = usernameText,
            onValueChange = { it -> usernameText = it },
            label = ({ Text(text = stringResource(id = R.string.username)) }),
            modifier = Modifier
                .fillMaxWidth()
        )



        OutlinedTextField(
            readOnly = true,
            value = emailText,
            onValueChange = { it -> emailText = it },
            label = ({ Text(text = stringResource(R.string.email)) }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )
        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {
                authViewModel.logout()
                parentNav.navigate(Login.route) {
                    popUpTo(0)
                }
//                userViewModel.getUser()
            },
            colors = ButtonDefaults.buttonColors(blacky),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(top = 10.dp),
            shape = RoundedCornerShape(20),

            ) {
            Text(text = stringResource(R.string.log_out), color = whity)
            Spacer(modifier = Modifier.width(16.dp))
            Icon(Icons.Rounded.ExitToApp, contentDescription = "Exit Icon")
        }
    }

}

@Composable
fun ProfilePicture(imageUrl: String, onClick: () -> Unit) {
    Image(
        modifier = Modifier
            .size(100.dp)
            .padding(8.dp)
            .clickable {
                onClick()
            },
        painter = rememberImagePainter(
            data = imageUrl,
            builder = {
                transformations(CircleCropTransformation())
                placeholder(R.drawable.profile_place_holder)
                error(R.drawable.error_place_holder)
            }
        ),
        contentDescription = null,
        contentScale = ContentScale.Crop,

        )
}


@Composable
@Preview(showBackground = true, heightDp = 600)
fun ProfilePreview() {
//    val navController = rememberNavController()

//    ProfileScreen(parentNav = navController)
}