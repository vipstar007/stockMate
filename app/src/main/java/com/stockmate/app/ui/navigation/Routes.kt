package com.stockmate.app.ui.navigation

/**
 * All navigation route constants for StockMate.
 *
 * Naming convention:
 *  - Simple routes:    const val NAME = "name"
 *  - Routes with args: const val NAME = "name/{argName}"
 *
 * Navigation graph:
 * ```
 * BottomNav tabs (always visible)
 * ├── HOME          — dashboard
 * ├── SEARCH        — stock search
 * ├── PORTFOLIO     — holdings list
 * └── WATCHLIST     — watched stocks
 *
 * Sub-screens (no bottom nav)
 * ├── STOCK_DETAIL/{symbol}   — full stock detail + chart
 * └── TRADE/{symbol}          — buy / sell dialog
 * ```
 */
object Routes {

    // ── Bottom nav tabs ───────────────────────────────────────────────────────
    const val HOME        = "home"
    const val SEARCH      = "search"
    const val PORTFOLIO   = "portfolio"
    const val WATCHLIST   = "watchlist"

    // ── Sub-screens ───────────────────────────────────────────────────────────

    /**
     * Stock detail screen.
     * NavArgument: `symbol` (String) — ticker, e.g. "FPT"
     * Navigate via: `navController.navigate(Routes.stockDetail("FPT"))`
     */
    const val STOCK_DETAIL = "stock_detail/{symbol}"

    /**
     * Trade sheet (BUY / SELL).
     * NavArgument: `symbol` (String) — ticker
     */
    const val TRADE            = "trade/{symbol}"

    /**
     * Add Transaction form.
     * NavArgument: `symbol` (String) — ticker to prefill; pass empty string for blank form.
     * Navigate via: `navController.navigate(Routes.addTransaction("FPT"))`
     */
    const val ADD_TRANSACTION  = "add_transaction/{symbol}"

    /**
     * Transaction history list.
     * No arguments — shows all transactions for the current user.
     */
    const val TRANSACTIONS     = "transactions"

    // ── Route builder helpers ─────────────────────────────────────────────────

    fun stockDetail(symbol: String)      = "stock_detail/$symbol"
    fun trade(symbol: String)            = "trade/$symbol"
    fun addTransaction(symbol: String)   = "add_transaction/$symbol"
}
