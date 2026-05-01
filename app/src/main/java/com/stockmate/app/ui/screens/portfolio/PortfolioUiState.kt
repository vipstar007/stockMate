package com.stockmate.app.ui.screens.portfolio

import java.math.BigDecimal
import java.math.RoundingMode

// ─────────────────────────────────────────────────────────────────────────────
// Domain model
// ─────────────────────────────────────────────────────────────────────────────

/**
 * A single stock position in the portfolio.
 *
 * All monetary values use [BigDecimal] to avoid IEEE-754 rounding surprising
 * users when displaying currency figures.
 *
 * Derived fields ([profit], [profitPercent], [marketValue]) are computed
 * properties so they are always consistent with the raw inputs.
 *
 * @param stockCode     Ticker symbol, e.g. "FPT"
 * @param stockName     Full company name, e.g. "FPT Corporation"
 * @param quantity      Number of shares held
 * @param avgPrice      Average buy price per share (VND)
 * @param currentPrice  Latest market price per share (VND)
 */
data class PortfolioHolding(
    val stockCode:    String,
    val stockName:    String,
    val quantity:     Int,
    val avgPrice:     BigDecimal,
    val currentPrice: BigDecimal
) {
    /** Total cost basis: avgPrice × quantity */
    val costBasis: BigDecimal
        get() = avgPrice.multiply(BigDecimal(quantity))

    /** Current market value: currentPrice × quantity */
    val marketValue: BigDecimal
        get() = currentPrice.multiply(BigDecimal(quantity))

    /** Absolute profit / loss (positive = gain, negative = loss) */
    val profit: BigDecimal
        get() = marketValue.subtract(costBasis)

    /**
     * Profit / loss as a percentage of cost basis.
     * Returns 0 if costBasis is zero to avoid division-by-zero.
     */
    val profitPercent: BigDecimal
        get() = if (costBasis.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO
                else profit
                    .divide(costBasis, 6, RoundingMode.HALF_UP)
                    .multiply(BigDecimal("100"))
                    .setScale(2, RoundingMode.HALF_UP)

    /** True for gain or breakeven, false for loss. */
    val isGain: Boolean
        get() = profit >= BigDecimal.ZERO

    /** True when profit is exactly zero (breakeven). */
    val isBreakeven: Boolean
        get() = profit.compareTo(BigDecimal.ZERO) == 0
}

// ─────────────────────────────────────────────────────────────────────────────
// Portfolio summary (aggregated totals shown in the header card)
// ─────────────────────────────────────────────────────────────────────────────

data class PortfolioSummary(
    val totalMarketValue:   BigDecimal,
    val totalCostBasis:     BigDecimal,
    val totalProfit:        BigDecimal,
    val totalProfitPercent: BigDecimal,
    val isGain:             Boolean
)

// ─────────────────────────────────────────────────────────────────────────────
// UI state — sealed interface
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Represents the complete state of the Portfolio screen at any point in time.
 *
 * ```
 * Loading  → skeleton shown on cold start or retry
 * Success  → summary card + holdings list
 * Error    → error message + retry button
 * ```
 */
sealed interface PortfolioUiState {

    /** Full-screen loading skeleton — shown on cold start / retry. */
    data object Loading : PortfolioUiState

    /**
     * Data loaded successfully.
     *
     * @param holdings flattened list, already sorted by [PortfolioHolding.profit] descending
     * @param summary  aggregated totals for the header card
     */
    data class Success(
        val holdings: List<PortfolioHolding>,
        val summary:  PortfolioSummary
    ) : PortfolioUiState

    /**
     * Loading failed.
     * @param message user-readable description of the problem
     */
    data class Error(val message: String) : PortfolioUiState
}
