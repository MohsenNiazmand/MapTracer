package com.mohsenniazmand.maptracer.presentation.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.mohsenniazmand.maptracer.presentation.ui.pages.ConnectedSpaceScreen
import com.mohsenniazmand.maptracer.presentation.ui.pages.ConnectionSpaceScreen
import com.mohsenniazmand.maptracer.presentation.ui.pages.ForgotPasswordScreen
import com.mohsenniazmand.maptracer.presentation.ui.pages.LoginScreen
import com.mohsenniazmand.maptracer.presentation.ui.pages.MainScreen
import com.mohsenniazmand.maptracer.presentation.ui.pages.MapScreen
import com.mohsenniazmand.maptracer.presentation.ui.pages.ProfileScreen
import com.mohsenniazmand.maptracer.presentation.ui.pages.ResetPasswordScreen
import com.mohsenniazmand.maptracer.presentation.ui.pages.SelectLanguageScreen
import com.mohsenniazmand.maptracer.presentation.ui.pages.SignUpScreen
import com.mohsenniazmand.maptracer.presentation.ui.pages.SplashPage
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel

@Composable
fun MainNavigationComposable(
    navController: NavHostController,
    userViewModel: UserViewModel
) {
    val spaceViewModel: SpaceViewModel = hiltViewModel()


    NavHost(navController = navController, startDestination = Splash.route) {
        composable(Splash.route) {
            SplashPage(spaceViewModel = spaceViewModel,
                userViewModel = userViewModel,
                onSplashToSelectLanguage = {
                    navController.navigate(SelectLanguage.route) {
                        popUpTo(0)
                    }
                },
                onSplashToMainScreen = {
                    navController.navigate(MainScreen.route) {
                        popUpTo(0)
                    }
                }
            )
        }
        composable(MainScreen.route) {
            MainScreen(
                parentNav = navController,
                spaceViewModel = spaceViewModel,
                userViewModel = userViewModel
            )
        }
        composable(Login.route) {
            LoginScreen(spaceViewModel = spaceViewModel,
                userViewModel = userViewModel,
                onSingInClicked = {
                    navController.navigate(MainScreen.route) {
                        popUpTo(0)
                    }
                },
                onSignUpClicked = {
                    navController.navigate(SignUp.route)
                },
                onForgotClicked = {
                    navController.navigate(ForgotPassword.route)

                }
            )
        }
        composable(SignUp.route) {
            SignUpScreen(onSignInConfirmClicked = {
                navController.navigate(MainScreen.route) {
                    popUpTo(0)
                }
            },
                onBackClick = { navController.popBackStack() }, userViewModel = userViewModel
            )
        }
        composable(ForgotPassword.route) {
            ForgotPasswordScreen(
                onSendClicked = {
                    navController.popBackStack()

                },
                onBackClicked = {
                    navController.popBackStack()
                }
            )
        }
        composable(
            "auth/reset/{token}",
            arguments = listOf(navArgument("token") { type = NavType.StringType }),
            deepLinks = listOf(navDeepLink {
                uriPattern = "https://maptracer/auth/reset/{token}"
            })
        ) { backStackEntry ->
            val token = backStackEntry.arguments?.getString("token")
            ResetPasswordScreen(token, onConfirmClicked = {
                navController.navigate(Login.route) {
                    popUpTo(0)
                }
            })
        }

        composable(SelectLanguage.route) {
            SelectLanguageScreen(
                userViewModel = userViewModel,
                onSelectLanguageToSignIn = {
                    navController.navigate(Login.route) {
                        popUpTo(0)
                    }
                })
        }

        composable(ResetPassword.route) {
            ResetPasswordScreen(token = "asdasd")
        }
    }
}

@Composable
fun HomeNavigationComposable(
    parentNav: NavHostController,
    navController: NavHostController,
    paddingValues: PaddingValues,
    spaceViewModel: SpaceViewModel,
    userViewModel: UserViewModel
) {
    NavHost(
        navController = navController,
        startDestination = MapPage.route,
        modifier = Modifier.padding(paddingValues = paddingValues)
    ) {
        composable(MapPage.route) {
            MapScreen(spaceViewModel = spaceViewModel, userViewModel = userViewModel)
        }
        composable(ConnectionSpace.route) {
            ConnectionSpaceNavGraph(spaceViewModel = spaceViewModel, userViewModel = userViewModel)
        }

        composable(Profile.route) {
            ProfileScreen(
                parentNav = parentNav,
                userViewModel = userViewModel,
                spaceViewModel = spaceViewModel
            )
        }
        composable(ConnectedSpace.route) {
            ConnectedSpaceScreen(
                spaceViewModel = spaceViewModel,
                userViewModel = userViewModel,
                onLeaveSpace = {
                    navController.navigate(ConnectionSpace.route) {
                        popUpTo(ConnectedSpace.route) {
                            inclusive = true
                        }
                    }
                })
        }

    }
}

@Composable
fun ConnectionSpaceNavGraph(
    spaceViewModel: SpaceViewModel,
    userViewModel: UserViewModel
) {
    val nestedNavController = rememberNavController()

    NavHost(
        navController = nestedNavController,
        startDestination = ConnectionSpace.route
    ) {
        composable(ConnectionSpace.route) {
            ConnectionSpaceScreen(
                spaceViewModel = spaceViewModel,

                userViewModel = userViewModel,
                onJoinDone = {
                    nestedNavController.navigate(ConnectedSpace.route) {
                        popUpTo(ConnectionSpace.route) {
                            inclusive = true
                        }
                    }
                }
            )
        }
        composable(ConnectedSpace.route) {
            ConnectedSpaceScreen(
                spaceViewModel = spaceViewModel,
                userViewModel = userViewModel,
                onLeaveSpace = {
                    nestedNavController.navigate(ConnectionSpace.route) {
                        popUpTo(ConnectedSpace.route) {
                            inclusive = true
                        }
                    }
                })
        }
    }
}