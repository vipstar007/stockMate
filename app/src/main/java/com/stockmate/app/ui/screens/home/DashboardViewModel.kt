package com.stockmate.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

// ─────────────────────────────────────────────────────────────────────────────
// Domain models
// ─────────────────────────────────────────────────────────────────────────────

/** A single data point for the mini sparkline chart (7-day asset value). */
data class ChartPoint(
    val label: String,      // e.g. "Mon", "Tue"
    val value: BigDecimal   // total portfolio value on that day
)

/** Top-mover stock shown in the "Today's Movers" section. */
data class TopMover(
    val symbol:        String,
    val name:          String,
    val changePercent: Double,
    val isGain:        Boolean = changePercent >= 0
)

// ─────────────────────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────────────────────

data class DashboardData(
    /** Current market value of the entire portfolio (VND). */
    val totalAsset:    BigDecimal,
    /** Cumulative profit / loss vs. cost basis (VND). */
    val totalProfit:   BigDecimal,
    /** Profit / loss as a percentage of cost basis. */
    val totalProfitPct: BigDecimal,
    /** Estimated change in portfolio value today (VND). */
    val dailyProfit:   BigDecimal,
    /** True when overall portfolio is in profit or breakeven. */
    val isGain:        Boolean,
    /** True when today's change is positive. */
    val isDailyGain:   Boolean,
    /** 7-day asset value history for the sparkline chart. */
    val chartPoints:   List<ChartPoint>,
    /** Top 3 movers from the user's holdings. */
    val topMovers:     List<TopMover>
)

sealed interface DashboardUiState {
    data object Loading                       : DashboardUiState
    data class  Success(val data: DashboardData) : DashboardUiState
    data class  Error(val message: String)    : DashboardUiState
}

// ─────────────────────────────────────────────────────────────────────────────
// ViewModel
// ─────────────────────────────────────────────────────────────────────────────

/**
 * ViewModel for [HomeScreen] Dashboard.
 *
 * Currently uses mock data with a simulated 600 ms network delay.
 * Replace the body of [load] with real repository calls when the
 * backend API is ready.
 */
@HiltViewModel
class DashboardViewModel @Inject constructor() : ViewModel() {

    private val _uiState      = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    private val _isRefreshing = MutableStateFlow(false)

    val uiState:      StateFlow<DashboardUiState> = _uiState.asStateFlow()
    val isRefreshing: StateFlow<Boolean>           = _isRefreshing.asStateFlow()

    init { load(showSkeleton = true) }

    fun refresh() = load(showSkeleton = false)
    fun retry()   = load(showSkeleton = true)

    private fun load(showSkeleton: Boolean) {
        viewModelScope.launch {
            if (showSkeleton) _uiState.value = DashboardUiState.Loading
            else              _isRefreshing.value = true

            delay(600L) // simulate network delay

            // ── Mock data — replace with real API calls ─────────────────────
            val totalAsset   = BigDecimal("1_245_600_000".replace("_", ""))
            val totalCost    = BigDecimal("1_100_000_000".replace("_", ""))
            val totalProfit  = totalAsset - totalCost
            val profitPct    = totalProfit
                .divide(totalCost, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP)
            val dailyProfit  = BigDecimal("12_350_000".replace("_", ""))

            val chartPoints = listOf(
                ChartPoint("Mon", BigDecimal("1_185_000_000".replace("_", ""))),
                ChartPoint("Tue", BigDecimal("1_195_000_000".replace("_", ""))),
                ChartPoint("Wed", BigDecimal("1_210_000_000".replace("_", ""))),
                ChartPoint("Thu", BigDecimal("1_200_000_000".replace("_", ""))),
                ChartPoint("Fri", BigDecimal("1_220_000_000".replace("_", ""))),
                ChartPoint("Sat", BigDecimal("1_233_000_000".replace("_", ""))),
                ChartPoint("Sun", BigDecimal("1_245_600_000".replace("_", "")))
            )

            val topMovers = listOf(
                TopMover("FPT",  "FPT Corporation",  +8.71),
                TopMover("TCB",  "Techcombank",       +5.23),
                TopMover("VNM",  "Vinamilk",          -4.12)
            )

            _uiState.value = DashboardUiState.Success(
                DashboardData(
                    totalAsset    = totalAsset,
                    totalProfit   = totalProfit,
                    totalProfitPct = profitPct,
                    dailyProfit   = dailyProfit,
                    isGain        = totalProfit >= BigDecimal.ZERO,
                    isDailyGain   = dailyProfit >= BigDecimal.ZERO,
                    chartPoints   = chartPoints,
                    topMovers     = topMovers
                )
            )
            _isRefreshing.value = false
        }
    }
}
