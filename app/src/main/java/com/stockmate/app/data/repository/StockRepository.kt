package com.stockmate.app.data.repository

import com.stockmate.app.data.api.StockApi
import com.stockmate.app.data.model.Stock
import com.stockmate.app.data.model.StockDetail
import com.stockmate.app.data.model.toDomain
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Contract for stock data access.
 * Defined here so the ViewModel depends on an abstraction, not a concrete class.
 * Easily swap with a fake in unit tests.
 */
interface StockRepository {
    suspend fun getStocks(sort: String = "change_percent"): Result<List<Stock>>
    suspend fun searchStocks(query: String): Result<List<Stock>>
    suspend fun getStockDetail(symbol: String, period: String = "1m"): Result<StockDetail>
}

// ─────────────────────────────────────────────────────────────────────────────
// Production implementation
// ─────────────────────────────────────────────────────────────────────────────

@Singleton
class StockRepositoryImpl @Inject constructor(
    private val api: StockApi
) : StockRepository {

    override suspend fun getStocks(sort: String): Result<List<Stock>> =
        safeCall { api.getStocks(sort = sort).map { it.toDomain() } }

    override suspend fun searchStocks(query: String): Result<List<Stock>> =
        safeCall { api.searchStocks(query = query).map { it.toDomain() } }

    override suspend fun getStockDetail(symbol: String, period: String): Result<StockDetail> =
        safeCall { api.getStockDetail(symbol = symbol, period = period).toDomain() }

    // ─── Safe call wrapper ────────────────────────────────────────────────────

    /**
     * Wraps a suspend API call in runCatching and maps exceptions to
     * user-readable [StockException]s, keeping the ViewModel free of HTTP details.
     */
    private inline fun <T> safeCall(block: () -> T): Result<T> =
        runCatching(block).mapCatching { it }
            .recoverCatching { cause ->
                throw when (cause) {
                    is HttpException -> when (cause.code()) {
                        401  -> StockException.Unauthorized
                        404  -> StockException.NotFound
                        in 500..599 -> StockException.ServerError(cause.code())
                        else -> StockException.Unknown(cause.message())
                    }
                    is UnknownHostException,
                    is SocketTimeoutException -> StockException.NetworkUnavailable
                    else -> StockException.Unknown(cause.message ?: "Unexpected error")
                }
            }
}

// ─────────────────────────────────────────────────────────────────────────────
// Domain exceptions
// ─────────────────────────────────────────────────────────────────────────────

sealed class StockException(message: String) : Exception(message) {
    data object Unauthorized      : StockException("Session expired. Please log in.")
    data object NotFound          : StockException("Stock not found.")
    data object NetworkUnavailable : StockException("No internet connection.")
    class ServerError(code: Int)  : StockException("Server error ($code). Try again later.")
    class Unknown(msg: String)    : StockException(msg)
}
