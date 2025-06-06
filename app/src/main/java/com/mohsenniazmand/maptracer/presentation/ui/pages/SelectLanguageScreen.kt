package com.mohsenniazmand.maptracer.presentation.ui.pages

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.presentation.ui.AppPage
import com.mohsenniazmand.maptracer.presentation.ui.theme.primaryBlue
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.LocaleManager


enum class Language {
    ENGLISH, PERSIAN, ARABIC
}

@Composable
fun SelectLanguageScreen(
    onSelectLanguageToSignIn: () -> Unit = {},
    userViewModel: UserViewModel,
) {
    val mContext = LocalContext.current
    val currentLanguage by userViewModel.currentLanguage.collectAsState()

    var selectedLanguage by remember { mutableStateOf<Language?>(null) }

    val scrollController = rememberScrollState()

    AppPage(appBarTitle = null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 24.dp)
                .verticalScroll(scrollController), // Scrollable for the whole content
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween // Distribute space evenly
        ) {
            // Text at the top
            Text(
                stringResource(id = R.string.selectLanguage),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(top = 80.dp) // Add some top padding if needed
            )

            // Language Selection Cards in the middle
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f), // Occupy available space
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center // Center the cards vertically
            ) {
                LanguageSelectionCard(
                    flagResId = R.drawable.england_flag,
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
                    flagResId = R.drawable.iran_flag,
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
                    flagResId = R.drawable.uae_flag,
                    languageText = "العربیه",
                    isSelected = selectedLanguage == Language.ARABIC,
                    onClick = {
                        selectedLanguage = Language.ARABIC
                        userViewModel.changeLanguage("ar")
                        LocaleManager.updateLocale(mContext, "ar")
                    }
                )
            }

            // Continue Button at the bottom
            Button(
                onClick = {
                    if (selectedLanguage != null) {
                        onSelectLanguageToSignIn()
                    } else {
                        Toast.makeText(
                            mContext,
                            mContext.getString(R.string.please_choose_your_language),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = when (currentLanguage) {
                        "en" -> "Continue"
                        "fa" -> "ادامه"
                        "ar" -> "استمرار"
                        else -> "Continue" // Fallback
                    },
                    style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                )
            }
        }
    }
}


@Composable
fun LanguageSelectionCard(
    flagResId: Int,
    languageText: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 6.dp else 2.dp),
        border = if (isSelected) BorderStroke(3.dp, primaryBlue) else null,
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = flagResId),
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = languageText,
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}