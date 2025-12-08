package com.mohsenniazmand.maptracer.presentation.ui.pages

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.COMPANY_EMAIL
import com.mohsenniazmand.maptracer.data.model.Language
import com.mohsenniazmand.maptracer.data.model.User
import com.mohsenniazmand.maptracer.presentation.ui.AppPage
import com.mohsenniazmand.maptracer.presentation.ui.dialogs.MapTracerWarningDialog
import com.mohsenniazmand.maptracer.presentation.ui.modal.ProfilePictureModal
import com.mohsenniazmand.maptracer.presentation.ui.navigation.Login
import com.mohsenniazmand.maptracer.presentation.ui.theme.cyanAccent
import com.mohsenniazmand.maptracer.presentation.ui.theme.darkAccent
import com.mohsenniazmand.maptracer.presentation.ui.theme.errorRed
import com.mohsenniazmand.maptracer.presentation.ui.theme.neutral100
import com.mohsenniazmand.maptracer.presentation.ui.theme.primaryBlue
import com.mohsenniazmand.maptracer.presentation.ui.widgets.LanguageDropdown
import com.mohsenniazmand.maptracer.presentation.viewmodel.AuthViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.AppLocaleManager
import com.mohsenniazmand.maptracer.util.ErrorHandler
import com.mohsenniazmand.maptracer.util.PowerManagementUtil
import com.mohsenniazmand.maptracer.util.PreferencesManager
import com.mohsenniazmand.maptracer.util.ResultBody
import com.mohsenniazmand.maptracer.util.supportWideScreen
import com.yalantis.ucrop.UCrop

val languages = listOf(
    Language(name = "English", code = "en"),
    Language(name = "فارسی", code = "fa"),
    Language(name = "العربیه", code = "ar")
)

@SuppressLint("ContextCastToActivity")
@Composable
fun ProfileScreen(
    parentNav: NavController,
    authViewModel: AuthViewModel = hiltViewModel(),
    userViewModel: UserViewModel,
    spaceViewModel: SpaceViewModel,
) {
    val mContext = LocalContext.current
    remember { PreferencesManager(mContext) }
    val currentLanguage by userViewModel.currentLanguage.collectAsState()

    val userProfileState by userViewModel.user.collectAsState()
    val logoutState by authViewModel.logoutState.collectAsState()
    val deleteAccountState by authViewModel.deleteAccountState.collectAsState()
    val errorState by userViewModel.errorState.collectAsState()
    val leaveSpaceStateApi by spaceViewModel.leaveState.collectAsState()
    val deleteSpaceStateApi by spaceViewModel.deleteState.collectAsState()

    var usernameText by remember { mutableStateOf("") }
    var emailText by remember { mutableStateOf("") }
    var profilePictureUrl by remember { mutableStateOf<String?>(null) }
    var profileLoading by remember { mutableStateOf(false) }
    var user by remember { mutableStateOf<User?>(null) }

    val (logoutDialog, setLogoutDialogVisible) = remember { mutableStateOf(false) }
    val (deleteAccountDialog, setDeleteAccountDialog) = remember { mutableStateOf(false) }
    val appLocaleManager = AppLocaleManager()

    var showProfilePictureModalSheet by remember { mutableStateOf(false) }
    if (showProfilePictureModalSheet) {
        ProfilePictureModal(
            userViewModel = userViewModel,
            hasProfile = (profilePictureUrl != null)
        ) {
            showProfilePictureModalSheet = false
        }
    }
    LaunchedEffect(Unit) {
        userViewModel.getUser()
    }

    val activity = LocalContext.current as Activity

    val pickImageLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                userViewModel.onCropImage(it, activity)
            }
        }

    val takePictureLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
            if (success) {
                userViewModel.pickedImageUri.value?.let {
                    userViewModel.onCropImage(it, activity)
                }
            }
        }

    val uCropResultLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.let { intent ->
                val resultUri = UCrop.getOutput(intent)
                resultUri?.let { uri ->
                    userViewModel.uploadImage(uri, mContext)
                }
            }
        } else if (result.resultCode == UCrop.RESULT_ERROR) {
            val cropError = UCrop.getError(result.data!!)
            cropError?.printStackTrace()
        }
    }


    LaunchedEffect(Unit) {
        userViewModel.initLaunchers(pickImageLauncher, takePictureLauncher, uCropResultLauncher)
    }

    val uploadResult by userViewModel.uploadResult.collectAsState()
    val deleteProfilePictureResult by userViewModel.deleteResult.collectAsState()


    when (logoutState) {
        is ResultBody.Loading -> {
            LaunchedEffect(Unit) {
                profileLoading = true
            }
        }

        is ResultBody.Success -> {

            LaunchedEffect(Unit) {
                try {
                    profileLoading = false
                    user?.let { userViewModel.deleteUserFromDb(it.id) }
                    userViewModel.clearUserState()
                    spaceViewModel.setSpaceId(-1)
                    spaceViewModel.disconnectSocket()
                    spaceViewModel.clearSocketData()
                    spaceViewModel.clearConnectionStates()
                    spaceViewModel.stopLocationService(mContext)
                    parentNav.navigate(Login.route) {
                        popUpTo(0)
                    }
                } catch (e: Error) {
                    ErrorHandler.handle(e)
                }
            }
        }

        is ResultBody.Error -> {
            LaunchedEffect(Unit) {
                profileLoading = false
                Toast.makeText(
                    mContext,
                    "Error: ${(logoutState as ResultBody.Error).message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        null -> {}
    }

    when (deleteAccountState) {
        is ResultBody.Loading -> {
            LaunchedEffect(Unit) {
                profileLoading = true
            }
        }

        is ResultBody.Success -> {

            LaunchedEffect(Unit) {
                profileLoading = false
                user?.let { userViewModel.deleteUserFromDb(it.id) }
                userViewModel.clearUserState()
                spaceViewModel.setSpaceId(-1)
                spaceViewModel.disconnectSocket()
                spaceViewModel.clearSocketData()
                spaceViewModel.clearConnectionStates()
                spaceViewModel.stopLocationService(mContext)
                parentNav.navigate(Login.route) {
                    popUpTo(0)
                }
            }
        }

        is ResultBody.Error -> {
            LaunchedEffect(Unit) {
                profileLoading = false
                Toast.makeText(
                    mContext,
                    "Error: ${(deleteAccountState as ResultBody.Error).message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        null -> {}
    }

    when (deleteSpaceStateApi) {
        is ResultBody.Loading -> {
            LaunchedEffect(Unit) {
                profileLoading = true
            }
        }

        is ResultBody.Success -> {
            LaunchedEffect(key1 = deleteSpaceStateApi) {
                profileLoading = false
                mContext.deleteDatabase("app_database")
                authViewModel.deleteAccount()
            }
        }

        is ResultBody.Error -> {
            LaunchedEffect(key1 = deleteSpaceStateApi) {
                profileLoading = false
                Toast.makeText(
                    mContext,
                    "Error: ${(deleteSpaceStateApi as ResultBody.Error).message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        null -> {}
    }


    when (leaveSpaceStateApi) {
        is ResultBody.Loading -> {
            LaunchedEffect(Unit) {
                profileLoading = true
            }
        }

        is ResultBody.Success -> {
            LaunchedEffect(key1 = leaveSpaceStateApi) {
                profileLoading = false
                mContext.deleteDatabase("app_database")
                authViewModel.deleteAccount()
            }
        }

        is ResultBody.Error -> {
            LaunchedEffect(key1 = leaveSpaceStateApi) {
                profileLoading = false
                Toast.makeText(
                    mContext,
                    "Error: ${(leaveSpaceStateApi as ResultBody.Error).message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        null -> {}
    }



    when (uploadResult) {
        is ResultBody.Loading -> {
            LaunchedEffect(Unit) {
                profileLoading = true
            }
        }

        is ResultBody.Success -> {

            LaunchedEffect(Unit) {
                profilePictureUrl = (uploadResult as ResultBody.Success).data.profilePicture
                profileLoading = false
            }
        }

        is ResultBody.Error -> {
            LaunchedEffect(Unit) {
                profileLoading = false
                Toast.makeText(
                    mContext,
                    "Error: ${(uploadResult as ResultBody.Error).message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        null -> {}
    }
    when (deleteProfilePictureResult) {
        is ResultBody.Loading -> {
            LaunchedEffect(Unit) {
                profileLoading = true
            }
        }

        is ResultBody.Success -> {

            LaunchedEffect(Unit) {
                profilePictureUrl = null
                profileLoading = false
            }
        }

        is ResultBody.Error -> {
            LaunchedEffect(Unit) {
                profileLoading = false
                Toast.makeText(
                    mContext,
                    "Error: ${(deleteProfilePictureResult as ResultBody.Error).message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        null -> {}
    }

    when (userProfileState) {
        is ResultBody.Loading -> {
            LaunchedEffect(Unit) {
                profileLoading = true
            }
        }

        is ResultBody.Success -> {

            LaunchedEffect(Unit) {
                user = (userProfileState as ResultBody.Success).data
                usernameText = user?.username.toString()
                emailText = user?.email.toString()
                profilePictureUrl = user?.profilePicture
                profileLoading = false
            }
        }

        is ResultBody.Error -> {
            LaunchedEffect(Unit) {
                profileLoading = false
            }
        }

        null -> {}
    }

    when (errorState) {
        is Throwable -> {
            LaunchedEffect(Unit) {
                Toast.makeText(
                    mContext,
                    "Error: ${errorState?.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        null -> {}
    }


    AppPage(appBarTitle = null, loading = profileLoading, content = {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = 24.dp)
                .supportWideScreen()
                .verticalScroll(rememberScrollState())
        ) {

            if (logoutDialog)
                MapTracerWarningDialog(
                    onDismiss = { setLogoutDialogVisible(false) },
                    onAccept = {
                        setLogoutDialogVisible(false)
                        authViewModel.logout()
                        mContext.deleteDatabase("app_database")
                    },
                    onDecline = {
                        setLogoutDialogVisible(false)
                    },
                    text = stringResource(R.string.are_you_sure_to_exit)
                )

            if (deleteAccountDialog)
                MapTracerWarningDialog(
                    onDismiss = { setDeleteAccountDialog(false) },
                    onAccept = {
                        setDeleteAccountDialog(false)
                        if(spaceViewModel.spaceId.value!=-1){
                            if (user?.role == "member") {
                                spaceViewModel.leaveSpace()
                            } else {
                                spaceViewModel.deleteSpace()
                            }
                        }else{
                            mContext.deleteDatabase("app_database")
                            authViewModel.deleteAccount()
                        }

                    },
                    onDecline = {
                        setDeleteAccountDialog(false)
                    },
                    text = stringResource(R.string.are_you_sure_to_delete_your_account)
                )

            Spacer(modifier = Modifier.height(32.dp))


            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(shape = RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(primaryBlue, cyanAccent)
                        )
                    ),
            ) {
                Image(
                    // Replace 'painterResource' with your actual Drawable/Vector resource for the streets
                    painter = painterResource(id = R.drawable.profile_banner),
                    contentDescription = null, // Descriptive text not needed for background graphics
                    contentScale = ContentScale.Crop, // Ensures the map fills the area nicely
                    // Use a semi-transparent color filter or alpha to ensure the text remains legible
//                    colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.1f)), // Example: Very light, subtle black overlay
                    alpha = 0.3f, // Control the overall transparency of the street drawing
                    modifier = Modifier.fillMaxSize() // Make sure the image covers the entire Box area
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    ProfilePicture(
                        loading = profileLoading,
                        imageUrl = profilePictureUrl,
                        onClick = { showProfilePictureModalSheet = true },
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column (modifier= Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start){
                        Text(
                            text = usernameText,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = emailText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White
                        )
                    }

                }
            }


            Spacer(modifier = Modifier.height(24.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Button(
                    colors = ButtonDefaults.buttonColors(neutral100),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp).padding(top = 2.dp),
                    contentPadding =PaddingValues(all = 0.dp) ,
                    shape = RoundedCornerShape(12.dp),
                    onClick = {
                    }
                ) {


                    LanguageDropdown(
                        languages = languages,
                        currentLanguageCode = currentLanguage,
                        onLanguageSelected = { lng ->
                            if (currentLanguage != lng) {
                                userViewModel.changeLanguage(lng)
                                appLocaleManager.changeLanguage(mContext, lng, activity)
                            }
                        }
                    )

                }
                Spacer(modifier = Modifier.height(16.dp))

                if (PowerManagementUtil.isAutoStartRequired(mContext)) {
                Button(
                    colors = ButtonDefaults.buttonColors(neutral100),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    onClick = {
                        PowerManagementUtil.openAutostartSettings(
                            mContext
                        )
                    },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.auto_start_settings),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            Icons.Rounded.Settings,
                            tint = darkAccent,
                            contentDescription = ("auto_start_settings_icon_desc")
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.auto_start_warning),
                    color = errorRed,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                }

                Button(
                    colors = ButtonDefaults.buttonColors(neutral100),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    onClick = {
                        val emailUri = "mailto:$COMPANY_EMAIL"
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = emailUri.toUri()
                        }
                        mContext.startActivity(intent)
                    },

                    ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.contact_us),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            Icons.Rounded.Email,
                            tint = darkAccent,
                            contentDescription = ("contact_us_icon_desc")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { setDeleteAccountDialog(true) },
                    colors = ButtonDefaults.buttonColors(errorRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = stringResource(R.string.delete_account), color = Color.White)
                        Icon(
                            Icons.Rounded.Delete,
                            tint = Color.White,
                            contentDescription = ("delete_account_icon_desc")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { setLogoutDialogVisible(true) },
                    colors = ButtonDefaults.buttonColors(darkAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = stringResource(R.string.log_out), color = Color.White)
                        Icon(
                            Icons.AutoMirrored.Rounded.ExitToApp,
                            tint = Color.White,
                            contentDescription = ("log_out_icon_desc")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    })
}

@Composable
fun ProfilePicture(imageUrl: String?, onClick: () -> Unit, loading: Boolean, size: Dp? = null) {
    val actualSize = size ?: 100.dp

    val painter = rememberAsyncImagePainter(
        ImageRequest.Builder(LocalContext.current).data(data = imageUrl)
            .apply {
                transformations(CircleCropTransformation())
                placeholder(R.drawable.profile_place_holder)
                error(R.drawable.profile_place_holder)
                diskCachePolicy(CachePolicy.ENABLED)
                memoryCachePolicy(CachePolicy.ENABLED)
            }.build()
    )

    val painterState = painter.state

    Box(
        modifier = Modifier
            .size(actualSize)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(
                onClick = onClick,
                indication = ripple(bounded = false, radius = actualSize / 2),
                interactionSource = remember { MutableInteractionSource() }
            )
    ) {
        Image(
            painter = painter,
            contentDescription = ("profile_picture_content_desc"),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
        )

        if ((painterState is AsyncImagePainter.State.Loading) || loading)
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(actualSize),
                color =if(imageUrl!=null) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
            )
    }
}


@Composable
@Preview(showBackground = true, heightDp = 600)
fun ProfilePreview() {

}