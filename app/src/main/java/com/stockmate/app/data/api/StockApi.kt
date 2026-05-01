package com.stockmate.app.data.api

import com.stockmate.app.data.model.PortfolioResponseDto
import com.stockmate.app.data.model.StockDetailDto
import com.stockmate.app.data.model.StockDto
import com.stockmate.app.data.model.TransactionListResponseDto
import com.stockmate.app.data.model.TransactionRequestDto
import com.stockmate.app.data.model.TransactionResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit interface for the StockMate backend.
 *
 * All endpoints require a JWT in the Authorization header — injected
 * automatically by the [AuthInterceptor] attached to the OkHttpClient.
 *
 * Base URL: defined in [NetworkModule].
 */
interface StockApi {

    /**
     * GET /api/stocks
     * Returns a list of trending / top stocks for the Home dashboard.
     *
     * @param limit maximum number of results (default 20)
     * @param sort  field to sort by: "change_percent" | "volume" | "market_cap"
     */
    @GET("api/stocks")
    suspend fun getStocks(
        @Query("limit") limit: Int    = 20,
        @Query("sort")  sort:  String = "change_percent"
    ): List<StockDto>

    /**
     * GET /api/stocks/search?q={query}
     * Full-text search across symbol and company name.
     *
     * @param query the search term, e.g. "FPT" or "Vinhomes"
     * @param limit maximum results (default 30)
     */
    @GET("api/stocks/search")
    suspend fun searchStocks(
        @Query("q")     query: String,
        @Query("limit") limit: Int = 30
    ): List<StockDto>

    /**
     * GET /api/stocks/{symbol}
     * Full stock detail including price history for the chart.
     *
     * @param symbol ticker, e.g. "FPT"
     * @param period chart period: "1d" | "1w" | "1m" | "3m" | "1y"
     */
    @GET("api/stocks/{symbol}")
    suspend fun getStockDetail(
        @Path("symbol")  symbol: String,
        @Query("period") period: String = "1m"
    ): StockDetailDto

    /**
     * GET /api/portfolio
     * Returns the authenticated user's stock holdings with current prices.
     * Requires a valid JWT in the Authorization header.
     */
    @GET("api/portfolio")
    suspend fun getPortfolio(): PortfolioResponseDto

    /**
     * POST /api/transactions
     * Records a new BUY or SELL transaction for the authenticated user.
     *
     * @param body [TransactionRequestDto] with stock_code, type, quantity, price, date
     * @return [TransactionResponseDto] with the server-assigned transaction ID
     */
    @POST("api/transactions")
    suspend fun addTransaction(@Body body: TransactionRequestDto): TransactionResponseDto

    /**
     * GET /api/transactions
     * Returns all recorded transactions for the authenticated user,
     * sorted by date descending (newest first).
     *
     * @param limit  max results per page (default 50)
     * @param offset pagination offset (default 0)
     */
    @GET("api/transactions")
    suspend fun getTransactions(
        @Query("limit")  limit:  Int = 50,
        @Query("offset") offset: Int = 0
    ): TransactionListResponseDto
}
