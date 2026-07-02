package com.profilediscovery.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")

    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")

    object Discovery : Screen("discovery")
    object Favorites : Screen("favorites")
    object MyProfile : Screen("my_profile")
    object Settings : Screen("settings")

    object ProfileDetail : Screen("profile_detail/{profileId}") {
        fun createRoute(profileId: String) = "profile_detail/$profileId"
    }

    object EditProfile : Screen("edit_profile")
}

/** Bottom navigation destinations (post-login main shell). */
val bottomNavScreens = listOf(Screen.Discovery, Screen.Favorites, Screen.MyProfile, Screen.Settings)
