package com.profilediscovery.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.profilediscovery.ui.auth.ForgotPasswordScreen
import com.profilediscovery.ui.auth.LoginScreen
import com.profilediscovery.ui.auth.RegisterScreen
import com.profilediscovery.ui.discovery.DiscoveryScreen
import com.profilediscovery.ui.discovery.ProfileDetailScreen
import com.profilediscovery.ui.favorites.FavoritesScreen
import com.profilediscovery.ui.profile.EditProfileScreen
import com.profilediscovery.ui.profile.MyProfileScreen
import com.profilediscovery.ui.settings.SettingsScreen
import com.profilediscovery.ui.splash.SplashScreen
import androidx.compose.runtime.getValue

@Composable
fun ProfileDiscoveryNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen(onSessionResolved = { isLoggedIn ->
                val destination = if (isLoggedIn) Screen.Discovery.route else Screen.Login.route
                navController.navigate(destination) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }

        // ---- Auth flow ----
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Discovery.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onNavigateToForgotPassword = { navController.navigate(Screen.ForgotPassword.route) }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screen.Discovery.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                onBack = { navController.popBackStack() },
                onResetSuccess = { navController.popBackStack() }
            )
        }

        // ---- Main app shell (bottom-nav tabs) ----
        composable(Screen.Discovery.route) {
            MainShell(rootNavController = navController, startTab = Screen.Discovery)
        }
        composable(Screen.Favorites.route) {
            MainShell(rootNavController = navController, startTab = Screen.Favorites)
        }
        composable(Screen.MyProfile.route) {
            MainShell(rootNavController = navController, startTab = Screen.MyProfile)
        }
        composable(Screen.Settings.route) {
            MainShell(rootNavController = navController, startTab = Screen.Settings)
        }
    }
}

/**
 * Holds the bottom navigation bar plus the four primary tabs, each with its
 * own internal NavHost so tab switches preserve scroll/back-stack state.
 * Cross-shell navigation (e.g. logout) bubbles up via [rootNavController].
 */
@Composable
private fun MainShell(rootNavController: NavHostController, startTab: Screen) {
    val tabNavController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val currentEntry by tabNavController.currentBackStackEntryAsState()
                val currentRoute = currentEntry?.destination?.route

                bottomNavScreens.forEach { screen ->
                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = {
                            tabNavController.navigate(screen.route) {
                                popUpTo(tabNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(screenIcon(screen), contentDescription = screenLabel(screen)) },
                        label = { Text(screenLabel(screen)) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = tabNavController,
            startDestination = startTab.route,
            modifier = androidx.compose.ui.Modifier.padding(padding)
        ) {
            composable(Screen.Discovery.route) {
                DiscoveryScreen(onProfileClick = { id ->
                    tabNavController.navigate(Screen.ProfileDetail.createRoute(id))
                })
            }
            composable(Screen.Favorites.route) {
                FavoritesScreen(onProfileClick = { id ->
                    tabNavController.navigate(Screen.ProfileDetail.createRoute(id))
                })
            }
            composable(Screen.MyProfile.route) {
                MyProfileScreen(onEditProfile = { tabNavController.navigate(Screen.EditProfile.route) })
            }
            composable(Screen.Settings.route) {
                SettingsScreen(onLoggedOut = {
                    rootNavController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                })
            }
            composable(Screen.EditProfile.route) {
                EditProfileScreen(
                    onBack = { tabNavController.popBackStack() },
                    onSaved = { tabNavController.popBackStack() }
                )
            }
            composable(
                route = Screen.ProfileDetail.route,
                arguments = listOf(navArgument("profileId") { })
            ) {
                ProfileDetailScreen(onBack = { tabNavController.popBackStack() })
            }
        }
    }
}

private fun screenIcon(screen: Screen) = when (screen) {
    Screen.Discovery -> Icons.Filled.Search
    Screen.Favorites -> Icons.Filled.Favorite
    Screen.MyProfile -> Icons.Filled.Person
    Screen.Settings -> Icons.Filled.Settings
    else -> Icons.Filled.Search
}

private fun screenLabel(screen: Screen) = when (screen) {
    Screen.Discovery -> "Discover"
    Screen.Favorites -> "Saved"
    Screen.MyProfile -> "Profile"
    Screen.Settings -> "Settings"
    else -> ""
}
