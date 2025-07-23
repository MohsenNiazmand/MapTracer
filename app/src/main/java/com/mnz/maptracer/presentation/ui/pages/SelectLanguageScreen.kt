package com.mnz.maptracer.presentation.ui.pages

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mnz.maptracer.BuildConfig
import com.mnz.maptracer.R
import com.mnz.maptracer.data.model.AppVersion
import com.mnz.maptracer.presentation.ui.components.UpdateDialog
import com.mnz.maptracer.presentation.ui.theme.primaryBlue
import com.mnz.maptracer.presentation.viewmodel.AuthViewModel
import com.mnz.maptracer.presentation.viewmodel.UserViewModel
import com.mnz.maptracer.util.LocaleManager
import com.mnz.maptracer.util.ResultBody


enum class Language {
    ENGLISH, PERSIAN, ARABIC
}

@Composable
fun SelectLanguageScreen(
    onSelectLanguageToSignIn: () -> Unit = {},
    userViewModel: UserViewModel,
    authViewModel: AuthViewModel,
) {
    val mContext = LocalContext.current
    val currentLanguage by userViewModel.currentLanguage.collectAsState()
    val checkVersionState by authViewModel.checkVersionState.collectAsState()

    var selectedLanguage by remember { mutableStateOf<Language?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var currentAppVersion by remember { mutableStateOf<AppVersion?>(null) }
    var languageSelected by remember { mutableStateOf(false) }

    val scrollController = rememberScrollState()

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
                    onSelectLanguageToSignIn()
                }
            }
            is ResultBody.Error -> {
                // اگر خطا در چک کردن نسخه، ادامه روند عادی
                onSelectLanguageToSignIn()
            }
            is ResultBody.Loading -> {
                // در حال چک کردن نسخه
            }
            null -> {
                // initial state
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedLanguage != null) {
                        languageSelected = true
                        // ابتدا چک کردن نسخه
                        authViewModel.checkVersion()
                    } else {
                        Toast.makeText(
                            mContext,
                            mContext.getString(R.string.please_choose_your_language),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                // --- MODIFIED LINE (Improved disabled colors) ---
                containerColor = if (selectedLanguage != null) primaryBlue else Color(0xFFCCCCCC), // Lighter gray for disabled
                contentColor = if (selectedLanguage != null) Color.White else Color(0xFF666666), // Darker gray for disabled icon
                // --- MODIFIED LINE ---
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Filled.ArrowForward, contentDescription = "Continue")
            }
        }
    ) { paddingValues ->
        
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
                        onSelectLanguageToSignIn()
                    }
                },
                onDismiss = {
                    showUpdateDialog = false
                    onSelectLanguageToSignIn()
                }
            )
        }
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues) // Ensures content stays within Scaffold's bounds
                .padding(horizontal = 24.dp, vertical = 24.dp)
                .verticalScroll(scrollController),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                stringResource(id = R.string.selectLanguage),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(top = 80.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                LanguageSelectionCard(
                    languageText = "English",
                    isSelected = selectedLanguage == Language.ENGLISH,
                    onClick = {
                        selectedLanguage = Language.ENGLISH
                        userViewModel.changeLanguage("en")
                        LocaleManager.updateLocale(mContext, "en")
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))

                LanguageSelectionCard(
                    languageText = "فارسی",
                    isSelected = selectedLanguage == Language.PERSIAN,
                    onClick = {
                        selectedLanguage = Language.PERSIAN
                        userViewModel.changeLanguage("fa")
                        LocaleManager.updateLocale(mContext, "fa")
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))

                LanguageSelectionCard(
                    languageText = "العربیه",
                    isSelected = selectedLanguage == Language.ARABIC,
                    onClick = {
                        selectedLanguage = Language.ARABIC
                        userViewModel.changeLanguage("ar")
                        LocaleManager.updateLocale(mContext, "ar")
                    }
                )
            }
        }
    }
}


@Composable
fun LanguageSelectionCard(
    languageText: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 6.dp else 2.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) primaryBlue else Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = languageText,
                style = MaterialTheme.typography.bodyLarge.copy(color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface)
            )
        }
    }
}