package com.example.eaglemap.presentation.ui.navigation


interface Destinations {
    val route:String
}

object Splash: Destinations {
    override val route= "Splash"
}

object MapPage : Destinations {
    override val route= "Map"
}
object MainScreen : Destinations {
    override val route= "MainScreen"
}

object ForgotPassword : Destinations {
    override val route= "ForgotPassword"
}

object SignIn : Destinations {
    override val route= "SingIn"
}

object SignUp : Destinations {
    override val route= "SignUp"
}

object Setting : Destinations {
    override val route= "Setting"
}

object ConnectionSpace : Destinations {
    override val route= "ConnectionSpace"
}

object ConnectedSpace : Destinations {
    override val route= "ConnectedSpace"
}

object SelectLanguage : Destinations {
    override val route= "SelectLanguage"
}

object ResetPassword : Destinations {
    override val route= "ResetPassword"
}