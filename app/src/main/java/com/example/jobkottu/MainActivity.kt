package com.example.jobkottu

import com.google.firebase.auth.FirebaseAuth
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.jobkottu.db.AppDatabase
import com.google.android.gms.ads.MobileAds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Room Database and Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = JobRepository(database.jobDao())
        MobileAds.initialize(this)

        setContent {
            val viewModel: JobViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return JobViewModel(repository) as T
                    }
                }
            )

            val themeMode by viewModel.themeMode.collectAsState()
            val darkTheme = when (themeMode) {
                "Light" -> false
                "Dark" -> true
                else -> isSystemInDarkTheme()
            }

            // FCM Token Refresh
            repository.getToken()

            // Permission Handling for Android 13+
            val context = LocalContext.current
            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
                onResult = { }
            )

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            // Update Checker
            val appConfig by viewModel.appConfig.collectAsState()
            var showUpdateDialog by remember { mutableStateOf(false) }
            
            LaunchedEffect(appConfig) {
                appConfig?.let { config ->
                    val currentVersionCode = try {
                        context.packageManager.getPackageInfo(context.packageName, 0).versionCode
                    } catch (e: Exception) { 1 }
                    
                    if (config.latestVersionCode > currentVersionCode) {
                        showUpdateDialog = true
                    }
                }
            }

            if (showUpdateDialog) {
                AlertDialog(
                    onDismissRequest = { showUpdateDialog = false },
                    title = { Text("Update Available") },
                    text = { Text(appConfig?.updateMessage ?: "A new version is available!") },
                    confirmButton = {
                        Button(onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(appConfig?.updateUrl))
                            context.startActivity(intent)
                            showUpdateDialog = false
                        }) { Text("Update Now") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showUpdateDialog = false }) { Text("Later") }
                    }
                )
            }

            MaterialTheme(colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                val showBottomBar = currentDestination?.route in bottomNavItems.map { it.route }

                Scaffold(
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar {
                                bottomNavItems.forEach { screen ->
                                    NavigationBarItem(
                                        icon = { Icon(screen.icon, contentDescription = null) },
                                        label = { Text(screen.title) },
                                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                                        onClick = {
                                            navController.navigate(screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Splash.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Splash.route) {
                            SplashScreen(onTimeout = {
                                val user = FirebaseAuth.getInstance().currentUser

                                if (user != null) {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Splash.route) {
                                            inclusive = true
                                        }
                                    }
                                } else {
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(Screen.Splash.route) {
                                            inclusive = true
                                        }
                                    }
                                }
                            })

                        }
                        composable(Screen.Privacy.route) {
                            PrivacyPolicyScreen(
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable(Screen.Home.route) {
                            HomeScreen(
                                viewModel = viewModel,
                                onJobClick = { jobId ->
                                    navController.navigate(
                                        Screen.JobDetail.createRoute(jobId)
                                    )
                                },
                                onNotificationClick = {
                                    navController.navigate(Screen.Alerts.route)
                                }
                            )
                        }
                        composable(Screen.Profile.route) {
                            ProfileScreen(
                                onAdminClick = {
                                    if (viewModel.isAdminLoggedIn.value) {
                                        navController.navigate(Screen.Admin.route)
                                    } else {
                                        navController.navigate(Screen.AdminLogin.route)
                                    }
                                },
                                onLogout = {
                                    viewModel.logout()
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(0)
                                    }
                                },
                                onPrivacyClick = {
                                    navController.navigate(Screen.Privacy.route)
                                }
                            )
                        }

                        composable(Screen.Saved.route) {
                            SavedScreen(viewModel, onJobClick = { jobId ->
                                navController.navigate(Screen.JobDetail.createRoute(jobId))
                            })
                        }
                        composable(Screen.News.route) {
                            NewsScreen(viewModel)
                        }
                        composable(Screen.Alerts.route) {
                            AlertsScreen(viewModel)
                        }

                        composable(
                            route = Screen.JobDetail.route,
                            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
                            JobDetailScreen(jobId, viewModel, onBack = { navController.popBackStack() })
                        }

                        composable(Screen.Login.route) {
                            LoginScreen(
                                viewModel = viewModel,
                                onLoginSuccess = {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Login.route) {
                                            inclusive = true
                                        }
                                    }
                                },
                                onRegisterClick = {
                                    navController.navigate(Screen.Register.route)
                                }
                            )
                        }
                        composable(Screen.Register.route) {
                            RegisterScreen(
                                viewModel = viewModel,
                                onRegisterSuccess = {
                                    navController.navigate(Screen.Home.route)
                                }
                            )
                        }
                        composable(Screen.AdminLogin.route) {
                            AdminLoginScreen(viewModel, onLoginSuccess = {
                                navController.navigate(Screen.Admin.route) {
                                    popUpTo(Screen.AdminLogin.route) { inclusive = true }
                                }
                            })
                        }
                        composable(Screen.Admin.route) {
                            AdminScreen(viewModel, onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
