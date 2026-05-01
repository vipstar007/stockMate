package com.stockmate.app.data.repository

import com.stockmate.app.data.api.StockApi
import com.stockmate.app.data.model.PortfolioHoldingDto
import com.stockmate.app.ui.screens.portfolio.PortfolioHolding
import retrofit2.HttpException
import java.math.BigDecimal
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

// ─────────────────────────────────────────────────────────────────────────────
// Contract
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Contract for portfolio data access.
 * Keeping it as an interface makes it easy to swap with a fake in unit tests.
 */
interface PortfolioRepository {
    /**
     * Fetch the authenticated user's holdings from the backend.
     * Returns [Result.success] with a sorted list on success,
     * or [Result.failure] with a [StockException] on any error.
     */
    suspend fun getPortfolio(): Result<List<PortfolioHolding>>
}

// ─────────────────────────────────────────────────────────────────────────────
// Production implementation
// ─────────────────────────────────────────────────────────────────────────────

@Singleton
class PortfolioRepositoryImpl @Inject constructor(
    private val api: StockApi
) : PortfolioRepository {

    override suspend fun getPortfolio(): Result<List<PortfolioHolding>> =
        safeCall {
            api.getPortfolio()
                .holdings
                .map { it.toDomain() }
                .sortedByDescending { it.profit }   // best performers first
        }

    // ── Safe call wrapper (same pattern as StockRepository) ───────────────────

    private inline fun <T> safeCall(block: () -> T): Result<T> =
        runCatching(block)
            .recoverCatching { cause ->
                throw when (cause) {
                    is HttpException -> when (cause.code()) {
                        401          -> StockException.Unauthorized
                        404          -> StockException.NotFound
                        in 500..599  -> StockException.ServerError(cause.code())
                        else         -> StockException.Unknown(cause.message())
                    }
                    is UnknownHostException,
                    is SocketTimeoutException -> StockException.NetworkUnavailable
                    else -> StockException.Unknown(cause.message ?: "Unexpected error")
                }
            }
}

// ─────────────────────────────────────────────────────────────────────────────
// DTO → Domain mapper
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Converts a [PortfolioHoldingDto] received from the network into a
 * [PortfolioHolding] domain object.
 *
 * [BigDecimal] is used for monetary values to avoid IEEE-754 rounding issues
 * when displaying currency figures to the user.
 */
private fun PortfolioHoldingDto.toDomain() = PortfolioHolding(
    stockCode    = stockCode,
    stockName    = stockName,
    quantity     = quantity,
    avgPrice     = BigDecimal(avgPrice.toString()),
    currentPrice = BigDecimal(currentPrice.toString())
)
