package com.stockmate.app.ui.screens.portfolio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stockmate.app.data.repository.PortfolioRepository
import com.stockmate.app.data.repository.StockException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

/**
 * ViewModel for [PortfolioScreen].
 *
 * ## State machine
 * ```
 * Loading ──► Success
 *         └──► Error ──► (retry) ──► Loading
 * ```
 *
 * ## Data flow
 * Calls [PortfolioRepository.getPortfolio] which hits GET /api/portfolio.
 * The repository handles HTTP errors and returns a typed [Result].
 *
 * ## Separate refresh state
 * [isRefreshing] is `true` only during pull-to-refresh so the existing list
 * stays visible while a background reload is in flight.
 */
@HiltViewModel
class PortfolioViewModel @Inject constructor(
    private val repository: PortfolioRepository
) : ViewModel() {

    // ── Private mutable state ─────────────────────────────────────────────────

    private val _uiState      = MutableStateFlow<PortfolioUiState>(PortfolioUiState.Loading)
    private val _isRefreshing = MutableStateFlow(false)

    // ── Public read-only state ────────────────────────────────────────────────

    /**
     * Primary screen state.
     * - [PortfolioUiState.Loading]  — full-screen skeleton (cold start / retry)
     * - [PortfolioUiState.Success]  — summary header + holdings list
     * - [PortfolioUiState.Error]    — error message + retry button
     */
    val uiState: StateFlow<PortfolioUiState> = _uiState.asStateFlow()

    /**
     * `true` while a pull-to-refresh is in flight.
     * Drive the PullToRefreshBox indicator from this; do **not** use [uiState].
     */
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // ── Init ──────────────────────────────────────────────────────────────────

    init {
        loadPortfolio(showSkeleton = true)
    }

    // ── Public actions ────────────────────────────────────────────────────────

    /** Triggered by pull-to-refresh — keeps list visible, shows spinner only. */
    fun refresh() = loadPortfolio(showSkeleton = false)

    /** Triggered by the Retry button on the Error state — shows skeleton again. */
    fun retry()   = loadPortfolio(showSkeleton = true)

    // ── Data loading ──────────────────────────────────────────────────────────

    /**
     * Fetches portfolio data from the backend.
     *
     * @param showSkeleton `true`  → transitions to [PortfolioUiState.Loading] (cold start / retry)
     *                     `false` → sets [isRefreshing] only (pull-to-refresh)
     */
    private fun loadPortfolio(showSkeleton: Boolean) {
        viewModelScope.launch {
            // Show the appropriate loading indicator
            if (showSkeleton) {
                _uiState.value = PortfolioUiState.Loading
            } else {
                _isRefreshing.value = true
            }

            // Call the repository — network, mapping, error handling all done there
            repository.getPortfolio().fold(
                onSuccess = { holdings ->
                    _uiState.value = PortfolioUiState.Success(
                        holdings = holdings,
                        summary  = buildSummary(holdings)
                    )
                },
                onFailure = { cause ->
                    // On pull-to-refresh failure, keep the stale list visible
                    if (showSkeleton || _uiState.value is PortfolioUiState.Loading) {
                        _uiState.value = PortfolioUiState.Error(cause.toMessage())
                    }
                    // (Snackbar for refresh errors can be added later)
                }
            )

            _isRefreshing.value = false
        }
    }

    // ── Summary builder ───────────────────────────────────────────────────────

    /**
     * Aggregates individual holdings into portfolio-level totals.
     * Called after a successful API response.
     */
    private fun buildSummary(holdings: List<PortfolioHolding>): PortfolioSummary {
        val totalValue = holdings.fold(BigDecimal.ZERO) { acc, h -> acc + h.marketValue }
        val totalCost  = holdings.fold(BigDecimal.ZERO) { acc, h -> acc + h.costBasis  }
        val totalPnL   = totalValue - totalCost
        val pnlPct     = if (totalCost.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO
                         else totalPnL
                             .divide(totalCost, 6, RoundingMode.HALF_UP)
                             .multiply(BigDecimal("100"))
                             .setScale(2, RoundingMode.HALF_UP)

        return PortfolioSummary(
            totalMarketValue   = totalValue,
            totalCostBasis     = totalCost,
            totalProfit        = totalPnL,
            totalProfitPercent = pnlPct,
            isGain             = totalPnL >= BigDecimal.ZERO
        )
    }

    // ── Error message helper ──────────────────────────────────────────────────

    private fun Throwable.toMessage(): String = when (this) {
        is StockException.Unauthorized       -> message ?: "Session expired."
        is StockException.NotFound           -> message ?: "Portfolio not found."
        is StockException.NetworkUnavailable -> message ?: "No internet connection."
        is StockException.ServerError        -> message ?: "Server error."
        else                                 -> message ?: "Something went wrong."
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Sample / preview data  (kept for @Preview composables only)
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Realistic Vietnamese stock holdings for @Preview use only.
 * Not used in production — the ViewModel now fetches from the real API.
 */
fun sampleHoldings(): List<PortfolioHolding> = listOf(
    PortfolioHolding(
        stockCode    = "FPT",
        stockName    = "FPT Corporation",
        quantity     = 100,
        avgPrice     = BigDecimal("88500"),
        currentPrice = BigDecimal("96200")
    ),
    PortfolioHolding(
        stockCode    = "VNM",
        stockName    = "Vinamilk",
        quantity     = 200,
        avgPrice     = BigDecimal("72000"),
        currentPrice = BigDecimal("68500")
    ),
    PortfolioHolding(
        stockCode    = "HPG",
        stockName    = "Hoa Phat Group",
        quantity     = 300,
        avgPrice     = BigDecimal("25800"),
        currentPrice = BigDecimal("29400")
    ),
    PortfolioHolding(
        stockCode    = "VHM",
        stockName    = "Vinhomes",
        quantity     = 80,
        avgPrice     = BigDecimal("43500"),
        currentPrice = BigDecimal("43500")   // breakeven
    ),
    PortfolioHolding(
        stockCode    = "MBB",
        stockName    = "MB Bank",
        quantity     = 500,
        avgPrice     = BigDecimal("22100"),
        currentPrice = BigDecimal("24800")
    )
)

/** Convenience for @Preview — wraps [sampleHoldings] in a [PortfolioUiState.Success]. */
fun sampleSuccessState(): PortfolioUiState.Success {
    val holdings   = sampleHoldings().sortedByDescending { it.profit }
    val totalValue = holdings.fold(BigDecimal.ZERO) { acc, h -> acc + h.marketValue }
    val totalCost  = holdings.fold(BigDecimal.ZERO) { acc, h -> acc + h.costBasis  }
    val totalPnL   = totalValue - totalCost
    val pnlPct     = if (totalCost.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO
                     else totalPnL
                         .divide(totalCost, 6, RoundingMode.HALF_UP)
                         .multiply(BigDecimal("100"))
                         .setScale(2, RoundingMode.HALF_UP)
    return PortfolioUiState.Success(
        holdings = holdings,
        summary  = PortfolioSummary(
            totalMarketValue   = totalValue,
            totalCostBasis     = totalCost,
            totalProfit        = totalPnL,
            totalProfitPercent = pnlPct,
            isGain             = totalPnL >= BigDecimal.ZERO
        )
    )
}
