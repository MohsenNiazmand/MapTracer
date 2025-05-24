package com.mohsenniazmand.maptracer.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.mohsenniazmand.maptracer.presentation.ui.widgets.InternetWarning
import com.mohsenniazmand.maptracer.presentation.viewmodel.ConnectivityViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.forceLayoutDirection
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val userViewModel: UserViewModel = hiltViewModel()
            val connectivityViewModel: ConnectivityViewModel = hiltViewModel()

            val currentLanguage by userViewModel.currentLanguage.collectAsState()
            
            // Update locale when language changes
            LaunchedEffect(currentLanguage) {
                val locale = Locale(currentLanguage)
                Locale.setDefault(locale)
                val config = resources.configuration
                config.setLocale(locale)
                resources.updateConfiguration(config, resources.displayMetrics)
                createConfigurationContext(config)
            }

            val isConnected by connectivityViewModel.isConnected.collectAsState()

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
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier
                            .fillMaxWidth()
                            ) {
                            if (!isConnected) {
                                InternetWarning()
                            }
                        }

                        Box(modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)) {
                            MainNavigationComposable(
                                navController=navController, userViewModel=userViewModel)
                        }


                    }


                }
            }
        }
    }
}





