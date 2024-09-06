package com.example.eaglemap.presentation

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.example.eaglemap.presentation.ui.navigation.MainNavigationComposable
import com.example.eaglemap.presentation.ui.theme.EagleMapTheme
import com.example.eaglemap.presentation.viewmodel.UserViewModel
import com.example.eaglemap.util.updateLocale
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val userViewModel: UserViewModel = hiltViewModel()


            val currentLanguage by userViewModel.currentLanguage.collectAsState()
            updateLocale(currentLanguage)
            EagleMapTheme {
                val navController = rememberNavController()

                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                        MainNavigationComposable(navController=navController, userViewModel=userViewModel)

                }
            }
        }
    }
}





