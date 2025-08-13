package com.mohsenniazmand.maptracer.presentation.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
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
import com.mohsenniazmand.maptracer.presentation.viewmodel.AuthViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.LocationServiceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.SpaceViewModel
import com.mohsenniazmand.maptracer.presentation.viewmodel.UserViewModel

@Composable
fun MainNavigationComposable(
    navController: NavHostController,
    userViewModel: UserViewModel,
    locationServicesViewModel: LocationServiceViewModel
) {
    val spaceViewModel: SpaceViewModel = hiltViewModel()
    val authViewModel: AuthViewModel = hiltViewModel()


    NavHost(navController = navController, startDestination = Splash.route) {
        composable(Splash.route) {
            SplashPage(
                authViewModel = authViewModel,
                spaceViewModel = spaceViewModel,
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
                userViewModel = userViewModel,
                authViewModel = authViewModel,
                locationServicesViewModel = locationServicesViewModel
            )
        }
        composable(Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                spaceViewModel = spaceViewModel,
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
            SignUpScreen(
                authViewModel = authViewModel,
                onSignInConfirmClicked = {
                    navController.navigate(MainScreen.route) {
                        popUpTo(0)
                    }
                },
                onBackClick = { navController.popBackStack() }, userViewModel = userViewModel
            )
        }
        composable(ForgotPassword.route) {
            ForgotPasswordScreen(
                authViewModel = authViewModel,
                onSendClicked = {
                    navController.navigate(ResetPassword.route)


                },
                onBackClicked = {
                    navController.popBackStack()
                }
            )
        }
        composable(ResetPassword.route) {
            ResetPasswordScreen(
                authViewModel = authViewModel,
                onConfirmClicked = {
                    navController.navigate(Login.route) {
                        popUpTo(0)
                    }
                })
        }

        composable(SelectLanguage.route) {
            SelectLanguageScreen(
                authViewModel=authViewModel,
                userViewModel = userViewModel,
                onSelectLanguageToSignIn = {
                    navController.navigate(Login.route) {
                        popUpTo(0)
                    }
                })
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