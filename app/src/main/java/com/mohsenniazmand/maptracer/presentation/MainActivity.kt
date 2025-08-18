package com.mohsenniazmand.maptracer.presentation

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.google.firebase.messaging.FirebaseMessaging
import com.mohsenniazmand.maptracer.data.TAG
import com.mohsenniazmand.maptracer.presentation.ui.navigation.MainNavigationComposable
import com.mohsenniazmand.maptracer.presentation.ui.theme.MapTracerTheme
import com.mohsenniazmand.maptracer.presentation.ui.widgets.InternetWarning
import com.mohsenniazmand.maptracer.presentation.viewmodel.ConnectivityViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.LocationServiceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel
import com.mohsenniazmand.maptracer.util.LocaleManager
import com.mohsenniazmand.maptracer.util.forceLayoutDirection
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w(TAG, "Fetching FCM registration token failed", task.exception)
                return@addOnCompleteListener
            }

            // Get new FCM registration token
            val token = task.result
            Log.d(TAG, "FCM Registration Token: $token")
            // Send token to your app server (if you have one)
            // sendRegistrationToServer(token)
        }


    setContent {
            val userViewModel: UserViewModel = hiltViewModel()
            val connectivityViewModel: ConnectivityViewModel = hiltViewModel()
            val locationServicesViewModel: LocationServiceViewModel = hiltViewModel()
            val context = LocalContext.current

            val currentLanguage by userViewModel.currentLanguage.collectAsState()
            
            // Update locale when language changes
            LaunchedEffect(currentLanguage) {
                LocaleManager.updateLocale(context, currentLanguage)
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

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (!isConnected) {
                                InternetWarning()
                            }
                        }

                        Box(modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)) {
                            MainNavigationComposable(
                                navController=navController,
                                userViewModel=userViewModel,
                                locationServicesViewModel=locationServicesViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}





