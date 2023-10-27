package com.example.eaglemap.ui.navigation


interface Destinations {
    val route:String
}

object Splash: Destinations{
    override val route= "Splash"
}

object Map : Destinations{
    override val route= "Map"
}

object Login : Destinations{
    override val route= "Login"
}

object ConnectionSpace : Destinations{
    override val route= "ConnectionSpace"
}