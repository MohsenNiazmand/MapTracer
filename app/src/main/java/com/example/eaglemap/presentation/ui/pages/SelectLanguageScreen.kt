package com.example.eaglemap.presentation.ui.pages

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.eaglemap.R
import com.example.eaglemap.presentation.ui.AppPage
import com.example.eaglemap.presentation.ui.theme.primaryBlue
import com.example.eaglemap.presentation.viewmodel.UserViewModel


enum class Language {
    ENGLISH, PERSIAN, ARABIC
}

@Composable
fun SelectLanguageScreen(
    onSelectLanguageToSignIn: () -> Unit = {},
    userViewModel: UserViewModel,
) {
    val mContext = LocalContext.current
    val activity = LocalContext.current as Activity
    val currentLanguage by userViewModel.currentLanguage.collectAsState()

    var selectedLanguage by remember { mutableStateOf<Language?>(null) }

    val scrollController= rememberScrollState()

    AppPage(appBarTitle = stringResource(id = R.string.selectLanguage)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .fillMaxWidth()
                .padding(all = 32.dp)
        ) {

            Box(
                modifier = Modifier
                    .weight(1f), contentAlignment = Alignment.Center
            ) {
                Column(modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .verticalScroll(scrollController)
                    ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .border(
                                border = if (selectedLanguage == Language.ENGLISH) BorderStroke(
                                    3.dp,
                                    primaryBlue
                                ) else BorderStroke(0.dp, Color.Transparent),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                selectedLanguage = Language.ENGLISH
                                userViewModel.changeLanguage("en")

                            },
                        shape = RoundedCornerShape(16.dp),
                        elevation = 3.dp,

                        ) {

                        Column(
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.england_flag),
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "English",
                                style = MaterialTheme.typography.h5
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .border(
                                border = if (selectedLanguage == Language.PERSIAN) BorderStroke(
                                    3.dp,
                                    primaryBlue
                                ) else BorderStroke(0.dp, Color.Transparent),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                selectedLanguage = Language.PERSIAN
                                userViewModel.changeLanguage("fa")

                            },
                        shape = RoundedCornerShape(16.dp),
                        elevation = 3.dp,

                        ) {
                        Column(
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.iran_flag),
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "فارسی",
                                style = MaterialTheme.typography.h5
                            )
                        }

                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .border(
                                border = if (selectedLanguage == Language.ARABIC) BorderStroke(
                                    3.dp,
                                    primaryBlue
                                ) else BorderStroke(0.dp, Color.Transparent),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                selectedLanguage = Language.ARABIC
                                userViewModel.changeLanguage("ar")

                            },
                        shape = RoundedCornerShape(16.dp),
                        elevation = 3.dp,

                        ) {
                        Column(
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.uae_flag),
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "العربیه",
                                style = MaterialTheme.typography.h5
                            )
                        }

                    }
                }
            }



            Button(
                onClick = {
                    if (selectedLanguage != null) {
                        onSelectLanguageToSignIn()
//                        activity.recreate()
                    } else {
                        Toast.makeText(
                            mContext,
                            mContext.getString(R.string.please_choose_your_language),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },

                colors = ButtonDefaults.buttonColors(primaryBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 32.dp)
            ) {
                Text(
                    text = when (currentLanguage) {
                        "en" -> "Continue"
                        "fa" -> "ادامه"
                        "ar" -> "استمرار"
                        else -> "Continue" // Fallback
                    },
                    style = MaterialTheme.typography.body2.copy(color = Color.White)
                )
            }

        }

    }
}