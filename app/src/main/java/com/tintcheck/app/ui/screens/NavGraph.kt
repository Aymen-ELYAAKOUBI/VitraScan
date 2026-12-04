package com.tintcheck.app.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.tintcheck.app.ui.theme.*
import com.tintcheck.app.viewmodel.AnalysisViewModel
import com.tintcheck.app.viewmodel.HistoryViewModel
import com.tintcheck.app.viewmodel.SettingsViewModel

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Home : Screen("home")
    data object Camera : Screen("camera")
    data object Gallery : Screen("gallery")
    data object QualityValidation : Screen("quality/{uri}") {
        fun createRoute(uri: String) = "quality/$uri"
    }
    data object Analysis : Screen("analysis/{uri}") {
        fun createRoute(uri: String) = "analysis/$uri"
    }
    data object Results : Screen("results")
    data object History : Screen("history")
    data object AnalysisDetails : Screen("details/{id}") {
        fun createRoute(id: Long) = "details/$id"
    }
    data object Settings : Screen("settings")
}

@Composable
fun VitraScanNavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val analysisViewModel: AnalysisViewModel = viewModel()
    val historyViewModel: HistoryViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()
    val historyList by historyViewModel.historyList.collectAsState()

    val isDarkMode by settingsViewModel.isDarkMode.collectAsState()
    val currentLanguage by settingsViewModel.currentLanguage.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isTabActive = currentRoute in listOf(Screen.Home.route, Screen.History.route, Screen.Settings.route)

    VitraScanTheme(darkTheme = isDarkMode) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (isTabActive) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(PrimaryCyan, Color(0xFF006D67))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "VS",
                                        color = DarkBackground,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = settingsViewModel.getString("app_title"),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = when (currentRoute) {
                                            Screen.History.route -> settingsViewModel.getString("history")
                                            Screen.Settings.route -> settingsViewModel.getString("profile")
                                            else -> settingsViewModel.getString("app_subtitle")
                                        },
                                        color = PrimaryCyan,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    if (currentRoute != Screen.Settings.route) {
                                        navController.navigate(Screen.Settings.route) {
                                            popUpTo(Screen.Home.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, SurfaceVariant, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = settingsViewModel.getString("settings"),
                                    tint = SecondarySilver,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (isTabActive) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp,
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(vertical = 6.dp, horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Tab 1: Accueil
                            VelloraTabItem(
                                label = settingsViewModel.getString("home"),
                                icon = Icons.Default.Home,
                                isSelected = currentRoute == Screen.Home.route,
                                onClick = {
                                    if (currentRoute != Screen.Home.route) {
                                        navController.navigate(Screen.Home.route) {
                                            popUpTo(Screen.Home.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            )

                            // Tab 2: Historique
                            VelloraTabItem(
                                label = settingsViewModel.getString("history"),
                                icon = Icons.AutoMirrored.Filled.List,
                                isSelected = currentRoute == Screen.History.route,
                                onClick = {
                                    if (currentRoute != Screen.History.route) {
                                        navController.navigate(Screen.History.route) {
                                            popUpTo(Screen.Home.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            )

                            // Tab 3: Scanner (+)
                            VelloraTabItem(
                                label = settingsViewModel.getString("scanner"),
                                icon = Icons.Default.Add,
                                isSelected = currentRoute == Screen.Camera.route,
                                onClick = {
                                    if (currentRoute != Screen.Camera.route) {
                                        navController.navigate(Screen.Camera.route) {
                                            popUpTo(Screen.Home.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            )

                            // Tab 3: Profil & Info
                            VelloraTabItem(
                                label = settingsViewModel.getString("profile"),
                                icon = Icons.Default.Person,
                                isSelected = currentRoute == Screen.Settings.route,
                                onClick = {
                                    if (currentRoute != Screen.Settings.route) {
                                        navController.navigate(Screen.Settings.route) {
                                            popUpTo(Screen.Home.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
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
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(340)
                    ) + fadeIn(animationSpec = tween(340))
                },
                exitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(340)
                    ) + fadeOut(animationSpec = tween(340))
                },
                popEnterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(340)
                    ) + fadeIn(animationSpec = tween(340))
                },
                popExitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(340)
                    ) + fadeOut(animationSpec = tween(340))
                }
            ) {
                composable(
                    route = Screen.Splash.route,
                    enterTransition = { fadeIn(tween(400)) },
                    exitTransition = { fadeOut(tween(400)) }
                ) {
                    SplashScreen(onNavigateToHome = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    })
                }

                composable(
                    route = Screen.Home.route,
                    enterTransition = { fadeIn(tween(300)) },
                    exitTransition = { fadeOut(tween(300)) }
                ) {
                    HomeScreen(
                        historyList = historyList,
                        onNavigateToCamera = { navController.navigate(Screen.Camera.route) },
                        onNavigateToGallery = { navController.navigate(Screen.Gallery.route) },
                        onNavigateToHistory = { navController.navigate(Screen.History.route) },
                        onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                        onItemClick = { id -> navController.navigate(Screen.AnalysisDetails.createRoute(id)) }
                    )
                }

                composable(
                    route = Screen.Camera.route,
                    enterTransition = {
                        slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Up, tween(350)) + fadeIn(tween(350))
                    },
                    exitTransition = {
                        slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, tween(350)) + fadeOut(tween(350))
                    }
                ) {
                    CameraScreen(
                        onImageCaptured = { uri ->
                            analysisViewModel.setSelectedImageUri(uri)
                            val encodedUri = Uri.encode(uri.toString())
                            navController.navigate(Screen.QualityValidation.createRoute(encodedUri))
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Gallery.route) {
                    GalleryScreen(
                        onImageSelected = { uri ->
                            analysisViewModel.setSelectedImageUri(uri)
                            val encodedUri = Uri.encode(uri.toString())
                            navController.navigate(Screen.QualityValidation.createRoute(encodedUri)) {
                                popUpTo(Screen.Home.route)
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Screen.QualityValidation.route,
                    arguments = listOf(navArgument("uri") { type = NavType.StringType })
                ) { backStackEntry ->
                    val uri = backStackEntry.arguments?.getString("uri") ?: ""
                    QualityValidationScreen(
                        imageUri = uri,
                        onProceedToAnalysis = { capturedUri ->
                            val encodedUri = Uri.encode(capturedUri.toString())
                            navController.navigate(Screen.Analysis.createRoute(encodedUri)) {
                                popUpTo(Screen.QualityValidation.route) { inclusive = true }
                            }
                        },
                        onRetake = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Screen.Analysis.route,
                    arguments = listOf(navArgument("uri") { type = NavType.StringType })
                ) { backStackEntry ->
                    val uri = backStackEntry.arguments?.getString("uri") ?: ""
                    AnalysisScreen(
                        imageUri = uri,
                        viewModel = analysisViewModel,
                        onAnalysisCompleted = { _ ->
                            navController.navigate(Screen.Results.route) {
                                popUpTo(Screen.Analysis.route) { inclusive = true }
                            }
                        },
                        onError = { message ->
                            Toast.makeText(context, "Erreur d'analyse : $message", Toast.LENGTH_LONG).show()
                            navController.popBackStack()
                        }
                    )
                }

                composable(Screen.Results.route) {
                    val result by analysisViewModel.latestResult.collectAsState()
                    val uri by analysisViewModel.selectedImageUri.collectAsState()
                    ResultsScreen(
                        result = result,
                        imageUri = uri?.toString(),
                        onNavigateHome = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        },
                        onViewHistory = { navController.navigate(Screen.History.route) }
                    )
                }

                composable(Screen.History.route) {
                    HistoryScreen(
                        viewModel = historyViewModel,
                        onItemClick = { id ->
                            navController.navigate(Screen.AnalysisDetails.createRoute(id))
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Screen.AnalysisDetails.route,
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getLong("id") ?: 0L
                    AnalysisDetailsScreen(
                        analysisId = id,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Settings.route) {
                    SettingsScreen(settingsViewModel = settingsViewModel)
                }
            }
        }
    }
}

@Composable
private fun VelloraTabItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 44.dp, height = 28.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (isSelected) PrimaryCyan.copy(alpha = 0.18f) else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) PrimaryCyan else SecondarySilver.copy(alpha = 0.5f),
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = if (isSelected) PrimaryCyan else SecondarySilver.copy(alpha = 0.5f),
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
