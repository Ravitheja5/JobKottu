package com.example.jobkottu

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.filled.Lock

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Splash : Screen("splash", "Splash", Icons.Default.Home)
    object Home : Screen("home", "Home", Icons.Default.Home)
    object News : Screen("news", "News", Icons.Default.Info)
    object Alerts : Screen("alerts", "Alerts", Icons.Default.Notifications)
    object Saved : Screen("saved", "Saved", Icons.Default.Star)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    
    object JobDetail : Screen("jobDetail/{jobId}", "Details", Icons.Default.Home) {
        fun createRoute(jobId: String) = "jobDetail/$jobId"
    }
    object Admin : Screen("admin", "Admin", Icons.Default.Settings)
    object AdminLogin : Screen("admin_login", "Admin Login", Icons.Default.Settings)

    object Login : Screen(
        route = "login",
        title = "Login",
        icon = Icons.Default.Person
    )

    object Register : Screen(
        route = "register",
        title = "Register",
        icon = Icons.Default.Person
    )
    object Privacy : Screen(
        route = "privacy",
        title = "Privacy",
        icon = Icons.Default.Lock
    )
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.News,
    Screen.Alerts,
    Screen.Saved,
    Screen.Profile
)
