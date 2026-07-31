package com.example.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.YTAiViewModel

sealed class NavDestination(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Dashboard : NavDestination("dashboard", "Dashboard", Icons.Default.Dashboard)
    object SeoGenerator : NavDestination("seo_generator", "SEO Meta", Icons.Default.AutoAwesome)
    object Multimodal : NavDestination("multimodal", "Face Ref", Icons.Default.Face)
    object ThumbnailGuide : NavDestination("thumbnail_guide", "Thumbnail", Icons.Default.Palette)
    object History : NavDestination("history", "Saved", Icons.Default.Bookmark)
    object Settings : NavDestination("settings", "Settings", Icons.Default.Settings)
}

val BottomNavItems = listOf(
    NavDestination.Dashboard,
    NavDestination.SeoGenerator,
    NavDestination.Multimodal,
    NavDestination.ThumbnailGuide,
    NavDestination.History,
    NavDestination.Settings
)

@Composable
fun YTJobsMainApp(
    viewModel: YTAiViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: NavDestination.Dashboard.route

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                contentColor = TextPrimaryDark
            ) {
                BottomNavItems.forEach { item ->
                    val isSelected = currentRoute == item.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != item.route) {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = if (isSelected) YoutubeRed else TextSecondaryDark
                            )
                        },
                        label = {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSelected) YoutubeRed else TextSecondaryDark
                                )
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = SurfaceHighlightDark
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavDestination.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavDestination.Dashboard.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToSeo = { navController.navigate(NavDestination.SeoGenerator.route) },
                    onNavigateToMultimodal = { navController.navigate(NavDestination.Multimodal.route) },
                    onNavigateToThumbnail = { navController.navigate(NavDestination.ThumbnailGuide.route) },
                    onNavigateToSettings = { navController.navigate(NavDestination.Settings.route) }
                )
            }
            composable(NavDestination.SeoGenerator.route) {
                SeoGeneratorScreen(viewModel = viewModel)
            }
            composable(NavDestination.Multimodal.route) {
                MultimodalScreen(viewModel = viewModel)
            }
            composable(NavDestination.ThumbnailGuide.route) {
                ThumbnailGuideScreen(viewModel = viewModel)
            }
            composable(NavDestination.History.route) {
                HistoryScreen(viewModel = viewModel)
            }
            composable(NavDestination.Settings.route) {
                SettingsScreen(viewModel = viewModel)
            }
        }
    }
}
