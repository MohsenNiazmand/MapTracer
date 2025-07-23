package com.mnz.maptracer.presentation.ui.pages

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mnz.maptracer.BuildConfig
import com.mnz.maptracer.R
import com.mnz.maptracer.data.APP_VERSION
import com.mnz.maptracer.data.model.AppVersion
import com.mnz.maptracer.data.model.User
import com.mnz.maptracer.presentation.ui.components.UpdateDialog
import com.mnz.maptracer.presentation.ui.theme.darkAccent
import com.mnz.maptracer.presentation.viewmodel.AuthViewModel
import com.mnz.maptracer.presentation.viewmodel.SpaceViewModel
import com.mnz.maptracer.presentation.viewmodel.UserViewModel
import com.mnz.maptracer.util.ResultBody
import com.mnz.maptracer.util.supportWideScreen
import kotlinx.coroutines.delay

@Composable
fun SplashPage(
    onSplashToSelectLanguage: () -> Unit = {},
    onSplashToMainScreen: () -> Unit = {},
    authViewModel: AuthViewModel,
    userViewModel: UserViewModel,
    spaceViewModel: SpaceViewModel

) {

    val tokenState by authViewModel.token.collectAsState()
    val userState by userViewModel.user.collectAsState()
    val errorState by userViewModel.errorState.collectAsState()
    val checkVersionState by authViewModel.checkVersionState.collectAsState()
    val mContext = LocalContext.current;
    var errorHappen by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var currentAppVersion by remember { mutableStateOf<AppVersion?>(null) }

    when (errorState) {
        is Throwable -> {
            LaunchedEffect(Unit) {
                errorHappen=true
                Toast.makeText(
                    mContext,
                    "Error: ${errorState?.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        null -> { /* Default or empty state */
        }
    }

    LaunchedEffect(Unit) {
        delay(1000)
        // اگر کاربر لاگین است، چک کردن نسخه
        if (tokenState?.isNotBlank() == true) {
            authViewModel.checkVersion()
        } else {
            // اگر لاگین نیست، مستقیماً به صفحه انتخاب زبان
            onSplashToSelectLanguage()
        }
    }

    // تابع برای ادامه روند عادی
    fun continueToNextStep() {
        userViewModel.fetchUserFromServer()
    }

    // مدیریت نتیجه چک کردن نسخه
    LaunchedEffect(checkVersionState) {
        when (checkVersionState) {
            is ResultBody.Success -> {
                val appVersion = (checkVersionState as ResultBody.Success<AppVersion>).data
                currentAppVersion = appVersion
                
                // مقایسه با نسخه فعلی اپ
                val currentVersionCode = BuildConfig.VERSION_CODE
                if (appVersion.versionCode > currentVersionCode) {
                    showUpdateDialog = true
                } else {
                    // اگر آپدیت نیاز نیست، ادامه روند عادی
                    continueToNextStep()
                }
            }
            is ResultBody.Error -> {
                // اگر خطا در چک کردن نسخه، ادامه روند عادی
                continueToNextStep()
            }
            is ResultBody.Loading -> {
                // در حال چک کردن نسخه
            }
            null -> {
                // initial state
            }
        }
    }



    when (userState) {
        is ResultBody.Loading -> {
//                    LinearProgressIndicator(Modifier.fillMaxWidth())

        }

        is ResultBody.Success -> {
//                    Text()
            LaunchedEffect(key1 = userState) {
                val spaceId=(userState as ResultBody.Success<User>).data.spaceId
                if(spaceId!=null){
                    spaceViewModel.setSpaceId(spaceId)
                    spaceViewModel.getLastLocations()
                    spaceViewModel.connectSocket()
                }else{
                    spaceViewModel.stopLocationService(mContext)
                }

                onSplashToMainScreen()
            }
        }

        is ResultBody.Error -> {
            LaunchedEffect(Unit) {
                Toast.makeText(
                    mContext,
                    (userState as ResultBody.Error).message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        null -> {
            // No state yet, do nothing or show default UI
        }
    }

    Surface(modifier = Modifier
        .semantics { contentDescription = "Splash Screen" }
        .supportWideScreen()
        .clickable {

        }) {
        
        // نمایش Dialog آپدیت
        if (showUpdateDialog && currentAppVersion != null) {
            UpdateDialog(
                appVersion = currentAppVersion!!,
                onUpdateClick = {
                    // باز کردن لینک دانلود
                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                        data = android.net.Uri.parse(currentAppVersion!!.downloadLink)
                    }
                    mContext.startActivity(intent)
                    
                    // اگر force update نباشد، دیالوگ بسته می‌شود
                    if (!currentAppVersion!!.force) {
                        showUpdateDialog = false
                        continueToNextStep()
                    }
                },
                onDismiss = {
                    showUpdateDialog = false
                    continueToNextStep()
                }
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {


            Column(modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .fillMaxHeight(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Image(painter = painterResource(id = R.drawable.ic_new), contentDescription = null)
                Spacer(modifier = Modifier.height(100.dp))
                if(!errorHappen){
                    Box(Modifier.size(18.dp)) {
                        CircularProgressIndicator(strokeWidth = 2.dp)
                    }
                }else{
                    Button(
                        onClick = {
                            userViewModel.clearUserState()
                            userViewModel.clearErrorState()
                            errorHappen=false
                            userViewModel.fetchUserFromServer()
                        },
                        colors = ButtonDefaults.buttonColors(darkAccent),
//                        modifier = Modifier

                    ) {
                        Row {
                            Text(
                                text = stringResource(R.string.retry),
                                color = MaterialTheme.colorScheme.background
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Filled.Refresh, contentDescription = "item")
                        }
                    }
                }


            }


            Text(text= APP_VERSION, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(32.dp))


        }

    }
}