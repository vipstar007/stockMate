package com.stockmate.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.stockmate.app.ui.navigation.AppNavGraph
import com.stockmate.app.ui.navigation.Routes
import com.stockmate.app.ui.theme.StockMateTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single Activity — hosts the entire Compose navigation tree.
 *
 * Responsibilities:
 *  1. Install splash screen
 *  2. Enable edge-to-edge display
 *  3. Host [AppNavGraph] with a persistent [NavHostController]
 *  4. Show/hide the animated bottom navigation bar based on current route
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            StockMateTheme {
                StockMateMainScreen()
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// App shell
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StockMateMainScreen() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute   = backStackEntry?.destination?.route

    // Routes where the bottom bar should be visible
    val bottomBarRoutes = setOf(
        Routes.HOME,
        Routes.SEARCH,
        Routes.PORTFOLIO,
        Routes.WATCHLIST
    )
    val showBottomBar = currentRoute in bottomBarRoutes

    Scaffold(
        bottomBar = {
            // ── Animated slide-in / slide-out bottom bar ──────────────────────
            AnimatedVisibility(
                visible = showBottomBar,
                enter   = slideInVertically { it },
                exit    = slideOutVertically { it }
            ) {
                StockMateBottomBar(
                    currentRoute = currentRoute,
                    onNavigate   = { route ->
                        navController.navigate(route) {
                            // Keep only one copy of each tab on the back stack
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState    = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            AppNavGraph(navController = navController)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Bottom navigation bar
// ─────────────────────────────────────────────────────────────────────────────

private data class BottomNavItem(
    val route:        String,
    val label:        String,
    val selectedIcon: ImageVector,
    val defaultIcon:  ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(
        route        = Routes.HOME,
        label        = "Dashboard",
        selectedIcon = Icons.Filled.Dashboard,
        defaultIcon  = Icons.Outlined.Dashboard
    ),
    BottomNavItem(
        route        = Routes.SEARCH,
        label        = "Search",
        selectedIcon = Icons.Filled.Search,
        defaultIcon  = Icons.Outlined.Search
    ),
    BottomNavItem(
        route        = Routes.PORTFOLIO,
        label        = "Portfolio",
        selectedIcon = Icons.Filled.PieChart,
        defaultIcon  = Icons.Outlined.PieChart
    ),
    BottomNavItem(
        route        = Routes.WATCHLIST,
        label        = "Watchlist",
        selectedIcon = Icons.Filled.Star,
        defaultIcon  = Icons.Outlined.Star
    )
)

@Composable
private fun StockMateBottomBar(
    currentRoute: String?,
    onNavigate:   (String) -> Unit
) {
    NavigationBar {
        bottomNavItems.forEach { item ->
            val isSelected = currentRoute == item.route

            NavigationBarItem(
                selected = isSelected,
                onClick  = { onNavigate(item.route) },
                icon     = {
                    Icon(
                        imageVector        = if (isSelected) item.selectedIcon else item.defaultIcon,
                        contentDescription = item.label
                    )
                },
                label    = {
                    Text(
                        text       = item.label,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize   = 11.sp
                    )
                },
                alwaysShowLabel = true
            )
        }
    }
}
