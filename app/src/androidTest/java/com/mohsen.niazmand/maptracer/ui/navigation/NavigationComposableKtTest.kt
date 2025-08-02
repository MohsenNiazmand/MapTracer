package com.mohsen.niazmand.maptracer.ui.navigation

//import androidx.navigation.testing.TestNavHostController
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import org.junit.Before
import org.junit.Rule
import org.junit.Test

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
//            MainNavigationComposable(navController = navController)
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