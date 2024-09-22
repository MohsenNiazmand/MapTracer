package com.mohsenniazmand.maptracer.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.mohsenniazmand.maptracer.presentation.ui.navigation.MainNavigationComposable
import com.mohsenniazmand.maptracer.presentation.ui.theme.MapTracerTheme
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.forceLayoutDirection
import com.mohsenniazmand.maptracer.util.updateLocale
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val userViewModel: UserViewModel = hiltViewModel()


            val currentLanguage by userViewModel.currentLanguage.collectAsState()
            updateLocale(currentLanguage)
            MapTracerTheme {
                val navController = rememberNavController()

                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val rootView = LocalView.current

                    // Force the layout direction dynamically
                    LaunchedEffect(currentLanguage) {
                        forceLayoutDirection(rootView, currentLanguage)
                    }

                    MainNavigationComposable(navController=navController, userViewModel=userViewModel)

                }
            }
        }
    }
}





