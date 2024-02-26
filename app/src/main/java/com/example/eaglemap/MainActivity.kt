package com.example.eaglemap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.MutableLiveData
import androidx.navigation.compose.rememberNavController
import com.example.eaglemap.ui.navigation.HomeNavigationComposable
import com.example.eaglemap.ui.navigation.MainNavigationComposable
import com.example.eaglemap.ui.pages.MainScreen
import com.example.eaglemap.ui.theme.EagleMapTheme
import com.example.eaglemap.util.PreferencesManager

class MainActivity : ComponentActivity() {
    private var token = MutableLiveData<String>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sharedPreferences = PreferencesManager(context = this)
        token.value = sharedPreferences.getData("userName", "");
        setContent {

            EagleMapTheme {
                val navController = rememberNavController()

                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if(token.value!!.isEmpty()){
                        MainNavigationComposable(navController=navController)
                    }else{
                        MainScreen()
                    }
                }
            }
        }
    }
}





