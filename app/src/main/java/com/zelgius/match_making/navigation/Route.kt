package com.zelgius.match_making.navigation

sealed class Route(val name: String){
    open fun routeString() = name

    object Home : Route("home")
    object Match : Route("match")
    object Settings : Route("settings")
}

