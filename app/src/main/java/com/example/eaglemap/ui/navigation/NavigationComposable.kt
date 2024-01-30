package com.example.eaglemap.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.eaglemap.ui.pages.ConnectionSpaceScreen
import com.example.eaglemap.ui.pages.LoginScreen
import com.example.eaglemap.ui.pages.MainScreen
import com.example.eaglemap.ui.pages.MapScreen
import com.example.eaglemap.ui.pages.ProfileScreen
import com.example.eaglemap.ui.pages.SingInScreen
import com.example.eaglemap.ui.pages.SplashPage

@Composable
fun MainNavigationComposable(){
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Splash.route) {
        composable(Splash.route) {
            SplashPage(navController=navController)
        }
        composable(MainScreen.route) {
            MainScreen()
        }
        composable(Login.route) {
            LoginScreen(navController = navController)
        }
        composable(SignIn.route) {
            SingInScreen(navController = navController)
        }
    }
}

@Composable
fun HomeNavigationComposable(navController:NavHostController,paddingValues:PaddingValues){
    NavHost(
        navController = navController,
        startDestination = MapPage.route,
        modifier = Modifier.padding(paddingValues = paddingValues)
    ) {
        composable(MapPage.route) {
            MapScreen(navController = navController, modifier = null)
        }
        composable(ConnectionSpace.route) {
            ConnectionSpaceScreen(navController = navController)
        }
        composable(Profile.route) {
            ProfileScreen(navController = navController)
        }
    }
}