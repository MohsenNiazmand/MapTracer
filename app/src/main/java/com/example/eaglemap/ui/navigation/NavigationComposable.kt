package com.example.eaglemap.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.eaglemap.ui.pages.ConnectionSpaceScreen
import com.example.eaglemap.ui.pages.LoginScreen
import com.example.eaglemap.ui.pages.MapScreen
import com.example.eaglemap.ui.pages.SplashPage

@Composable
fun NavigationComposable(){
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Splash.route) {

        composable(Splash.route) {
            SplashPage(navController=navController)
        }
        composable(Map.route) {
            MapScreen(navController = navController)
        }

        composable(Login.route) {
            LoginScreen(navController = navController)
        }

        composable(ConnectionSpace.route) {
            ConnectionSpaceScreen(navController = navController)
        }


    }
}