package com.mohsen.niazmand.maptracer.presentation.ui.navigation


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

object Login : Destinations {
    override val route= "Login"
}

object SignUp : Destinations {
    override val route= "SignUp"
}

object Profile : Destinations {
    override val route= "Profile"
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