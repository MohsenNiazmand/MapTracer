package com.example.eaglemap.ui.navigation

import org.junit.Assert.*

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import com.example.eaglemap.presentation.ui.navigation.MainNavigationComposable
//import androidx.navigation.testing.TestNavHostController
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

import org.junit.After

class NavigationComposableKtTest {

    @get:Rule
    val composeTestRule = createComposeRule()
    lateinit var navController: TestNavHostController

    @Before
    fun setUp() {
        composeTestRule.setContent {
            // Creates a TestNavHostController
            navController = TestNavHostController(LocalContext.current)
            // Sets a ComposeNavigator to the navController so it can navigate through composables
            navController.navigatorProvider.addNavigator(ComposeNavigator())
            MainNavigationComposable(navController = navController)
        }
    }

 @Test
 fun mainNavHost_mainScreenStartDestination(){
     composeTestRule.onNodeWithContentDescription("Splash Screen")
         .assertIsDisplayed()
 }

    @Test
    fun mainNavHost_loginScreenStartDestination(){
        composeTestRule
            .onNodeWithContentDescription("Login Screen")
            .assertIsDisplayed()
    }
}