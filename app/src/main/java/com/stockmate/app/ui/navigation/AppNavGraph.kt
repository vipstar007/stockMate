package com.stockmate.app.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.*
import androidx.navigation.compose.*
import com.stockmate.app.ui.screens.addtransaction.AddTransactionScreen
import com.stockmate.app.ui.screens.home.HomeScreen
import com.stockmate.app.ui.screens.portfolio.PortfolioScreen
import com.stockmate.app.ui.screens.search.SearchScreen
import com.stockmate.app.ui.screens.stockdetail.StockDetailScreen
import com.stockmate.app.ui.screens.trade.TradeScreen
import com.stockmate.app.ui.screens.transactions.TransactionListScreen
import com.stockmate.app.ui.screens.watchlist.WatchlistScreen

// ─────────────────────────────────────────────────────────────────────────────
// Animation specs shared across all transitions
// ─────────────────────────────────────────────────────────────────────────────

private const val ANIM_DURATION_MS = 280

// ── Tab switch — crossfade (no directional slide) ─────────────────────────────
private val tabEnter:  EnterTransition  = fadeIn(tween(ANIM_DURATION_MS))
private val tabExit:   ExitTransition   = fadeOut(tween(ANIM_DURATION_MS))

// ── Sub-screen push — slide in from right ─────────────────────────────────────
private val subEnter:  EnterTransition  =
    slideInHorizontally(animationSpec = tween(ANIM_DURATION_MS)) { it } +
    fadeIn(tween(ANIM_DURATION_MS, delayMillis = 40), initialAlpha = 0.3f)

private val subExit:   ExitTransition   =
    slideOutHorizontally(animationSpec = tween(ANIM_DURATION_MS)) { -it / 3 } +
    fadeOut(tween(ANIM_DURATION_MS))

// ── Sub-screen pop — slide back to right ─────────────────────────────────────
private val subPopEnter: EnterTransition =
    slideInHorizontally(animationSpec = tween(ANIM_DURATION_MS)) { -it / 3 } +
    fadeIn(tween(ANIM_DURATION_MS), initialAlpha = 0.3f)

private val subPopExit: ExitTransition  =
    slideOutHorizontally(animationSpec = tween(ANIM_DURATION_MS)) { it } +
    fadeOut(tween(ANIM_DURATION_MS))

// ─────────────────────────────────────────────────────────────────────────────
// Navigation graph
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Root navigation graph for StockMate.
 *
 * ## Screen map
 * ```
 * BottomNav tabs ─────────────────────────────────────────────────────────────
 * ├── HOME        ─ DashboardScreen (total assets, P&L, chart, movers)
 * ├── SEARCH      ─ SearchScreen    (full-text stock search)
 * ├── PORTFOLIO   ─ PortfolioScreen (holdings list)
 * │   ├── [FAB] ──────────────────► ADD_TRANSACTION (blank form)
 * │   └── [TopBar History] ────────► TRANSACTIONS   (history list)
 * └── WATCHLIST   ─ WatchlistScreen (coming soon)
 *
 * Sub-screens (slide push / pop, no bottom bar) ──────────────────────────────
 * ├── STOCK_DETAIL/{symbol}
 * │   └── [Trade FAB] ─────────────► TRADE/{symbol}
 * │                                   ├── [BUY] ──► ADD_TRANSACTION/{symbol}
 * │                                   └── [SELL] ─► ADD_TRANSACTION/{symbol}
 * ├── TRADE/{symbol}
 * ├── ADD_TRANSACTION/{symbol}       ← success → popBackStack
 * └── TRANSACTIONS                   ← history list, back → Portfolio
 * ```
 *
 * ## Back-stack contracts
 * - Tab navigations use `popUpTo + saveState + restoreState` so the
 *   back stack is never bloated by multiple copies of the same tab.
 * - Sub-screens always pop back with `popBackStack()`.
 */
@Composable
fun AppNavGraph(
    navController:    NavHostController,
    startDestination: String = Routes.HOME
) {
    NavHost(
        navController    = navController,
        startDestination = startDestination,
        // Default transitions — overridden per-composable for tab routes
        enterTransition   = { subEnter      },
        exitTransition    = { subExit       },
        popEnterTransition = { subPopEnter  },
        popExitTransition  = { subPopExit   }
    ) {

        // ── PRIMARY TABS ──────────────────────────────────────────────────────

        composable(
            route          = Routes.HOME,
            enterTransition = { tabEnter },
            exitTransition  = { tabExit  }
        ) {
            HomeScreen(
                onStockClick = { symbol ->
                    navController.navigate(Routes.stockDetail(symbol))
                }
            )
        }

        composable(
            route          = Routes.SEARCH,
            enterTransition = { tabEnter },
            exitTransition  = { tabExit  }
        ) {
            SearchScreen(
                onStockClick = { symbol ->
                    navController.navigate(Routes.stockDetail(symbol))
                }
            )
        }

        composable(
            route          = Routes.PORTFOLIO,
            enterTransition = { tabEnter },
            exitTransition  = { tabExit  }
        ) {
            PortfolioScreen(
                onStockClick       = { symbol ->
                    navController.navigate(Routes.stockDetail(symbol))
                },
                onAddTransaction   = {
                    navController.navigate(Routes.addTransaction(""))
                },
                onViewTransactions = {
                    navController.navigate(Routes.TRANSACTIONS)
                }
            )
        }

        composable(
            route          = Routes.WATCHLIST,
            enterTransition = { tabEnter },
            exitTransition  = { tabExit  }
        ) {
            WatchlistScreen(
                onStockClick = { symbol ->
                    navController.navigate(Routes.stockDetail(symbol))
                }
            )
        }

        // ── SUB-SCREENS ───────────────────────────────────────────────────────

        composable(
            route     = Routes.STOCK_DETAIL,
            arguments = listOf(navArgument("symbol") { type = NavType.StringType })
        ) { backStackEntry ->
            val symbol = backStackEntry.arguments
                ?.getString("symbol")
                ?.ifBlank { null }
                ?: return@composable  // guard against empty symbol — should not happen

            StockDetailScreen(
                symbol  = symbol,
                onBack  = { navController.popBackStack() },
                onTrade = { navController.navigate(Routes.trade(symbol)) }
            )
        }

        composable(
            route     = Routes.TRADE,
            arguments = listOf(navArgument("symbol") { type = NavType.StringType })
        ) { backStackEntry ->
            val symbol = backStackEntry.arguments
                ?.getString("symbol")
                ?.ifBlank { null }
                ?: return@composable

            TradeScreen(
                symbol = symbol,
                onDone = { navController.popBackStack() },
                // BUY / SELL both go to AddTransaction with the symbol prefilled.
                // popUpTo(Routes.TRADE) so Back from the form returns to StockDetail,
                // not to this chooser screen.
                onBuy  = {
                    navController.navigate(Routes.addTransaction(symbol)) {
                        popUpTo(Routes.trade(symbol)) { inclusive = true }
                    }
                },
                onSell = {
                    navController.navigate(Routes.addTransaction(symbol)) {
                        popUpTo(Routes.trade(symbol)) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route     = Routes.ADD_TRANSACTION,
            arguments = listOf(navArgument("symbol") { type = NavType.StringType })
        ) { backStackEntry ->
            val symbol = backStackEntry.arguments
                ?.getString("symbol")
                .orEmpty()

            AddTransactionScreen(
                prefillSymbol = symbol,
                onBack        = { navController.popBackStack() },
                onSuccess     = {
                    // After a successful save, pop back to Portfolio
                    // (or StockDetail if navigated from Trade → AddTransaction).
                    navController.popBackStack()
                }
            )
        }

        composable(route = Routes.TRANSACTIONS) {
            TransactionListScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
