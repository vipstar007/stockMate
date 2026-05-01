package com.stockmate.app.data.model

import com.google.gson.annotations.SerializedName

// ─────────────────────────────────────────────────────────────────────────────
// Domain model — Stock
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Core domain model for a stock.
 *
 * This is the object that flows through the app (ViewModel → UI).
 * It is mapped from [StockDto] in the repository layer.
 */
data class Stock(
    val symbol:        String,
    val name:          String,
    val price:         Double,
    val change:        Double,      // absolute price change vs previous close
    val changePercent: Double,      // percentage change
    val volume:        Long,
    val marketCap:     Long
) {
    val isGain: Boolean get() = change >= 0.0
}

// ─────────────────────────────────────────────────────────────────────────────
// Domain model — StockDetail
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Extended detail model including chart data.
 * Returned by [StockRepository.getStockDetail].
 */
data class StockDetail(
    val stock:       Stock,
    val description: String,
    val high52w:     Double,
    val low52w:      Double,
    val pe:          Double?,
    val eps:         Double?,
    val priceHistory: List<PricePoint>   // ordered oldest → newest
)

data class PricePoint(
    val timestamp: Long,    // epoch millis
    val price:     Double
)

// ─────────────────────────────────────────────────────────────────────────────
// Network DTO — mapped to domain in Repository
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Raw JSON shape returned by the backend.
 * Field names mirror the backend's snake_case keys via [SerializedName].
 */
data class StockDto(
    @SerializedName("symbol")          val symbol:        String,
    @SerializedName("name")            val name:          String,
    @SerializedName("price")           val price:         Double,
    @SerializedName("change")          val change:        Double,
    @SerializedName("change_percent")  val changePercent: Double,
    @SerializedName("volume")          val volume:        Long,
    @SerializedName("market_cap")      val marketCap:     Long
)

data class StockDetailDto(
    @SerializedName("stock")        val stock:       StockDto,
    @SerializedName("description")  val description: String,
    @SerializedName("high_52w")     val high52w:     Double,
    @SerializedName("low_52w")      val low52w:      Double,
    @SerializedName("pe")           val pe:          Double?,
    @SerializedName("eps")          val eps:         Double?,
    @SerializedName("history")      val history:     List<PricePointDto>
)

data class PricePointDto(
    @SerializedName("ts")    val timestamp: Long,
    @SerializedName("price") val price:     Double
)

// ─────────────────────────────────────────────────────────────────────────────
// DTO → Domain mappers
// ─────────────────────────────────────────────────────────────────────────────

fun StockDto.toDomain() = Stock(
    symbol        = symbol,
    name          = name,
    price         = price,
    change        = change,
    changePercent = changePercent,
    volume        = volume,
    marketCap     = marketCap
)

fun StockDetailDto.toDomain() = StockDetail(
    stock        = stock.toDomain(),
    description  = description,
    high52w      = high52w,
    low52w       = low52w,
    pe           = pe,
    eps          = eps,
    priceHistory = history.map { PricePoint(it.timestamp, it.price) }
)

// ─────────────────────────────────────────────────────────────────────────────
// Network DTOs — Portfolio  (GET /api/portfolio)
// ─────────────────────────────────────────────────────────────────────────────

/**
 * A single holding entry as returned by the backend.
 * Field names mirror the backend's snake_case keys via [SerializedName].
 */
data class PortfolioHoldingDto(
    @SerializedName("stock_code")    val stockCode:    String,
    @SerializedName("stock_name")    val stockName:    String,
    @SerializedName("quantity")      val quantity:     Int,
    @SerializedName("avg_price")     val avgPrice:     Double,
    @SerializedName("current_price") val currentPrice: Double
)

/**
 * Top-level response wrapper for GET /api/portfolio.
 * Backend may return a wrapper object; adjust if your API returns a bare list.
 */
data class PortfolioResponseDto(
    @SerializedName("holdings") val holdings: List<PortfolioHoldingDto>
)

// ─────────────────────────────────────────────────────────────────────────────
// Network DTOs — Transaction  (POST /api/transactions)
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Request body sent to POST /api/transactions.
 *
 * @param stockCode  ticker symbol, e.g. "FPT"
 * @param type       "BUY" or "SELL"
 * @param quantity   number of shares
 * @param price      price per share (VND)
 * @param date       transaction date in ISO-8601 format "yyyy-MM-dd"
 */
data class TransactionRequestDto(
    @SerializedName("stock_code") val stockCode: String,
    @SerializedName("type")       val type:      String,
    @SerializedName("quantity")   val quantity:  Int,
    @SerializedName("price")      val price:     Double,
    @SerializedName("date")       val date:      String
)

/**
 * Response returned by POST /api/transactions on success.
 *
 * @param id      server-assigned transaction ID
 * @param message confirmation message from the backend
 */
data class TransactionResponseDto(
    @SerializedName("id")      val id:      Long,
    @SerializedName("message") val message: String
)

// ─────────────────────────────────────────────────────────────────────────────
// Domain model + DTOs — Transaction List  (GET /api/transactions)
// ─────────────────────────────────────────────────────────────────────────────

/**
 * A single recorded transaction as displayed in the list screen.
 *
 * @param id        server-assigned unique ID
 * @param stockCode ticker, e.g. "FPT"
 * @param type      "BUY" or "SELL"
 * @param quantity  number of shares
 * @param price     price per share at time of transaction (VND)
 * @param date      date string as returned by the backend, e.g. "2024-04-19"
 */
data class Transaction(
    val id:        Long,
    val stockCode: String,
    val type:      String,
    val quantity:  Int,
    val price:     Double,
    val date:      String
) {
    val isBuy: Boolean get() = type.equals("BUY", ignoreCase = true)
    /** Total value of this transaction: price × quantity */
    val totalValue: Double get() = price * quantity
}

/**
 * Single transaction entry as returned by GET /api/transactions.
 */
data class TransactionDto(
    @SerializedName("id")         val id:        Long,
    @SerializedName("stock_code") val stockCode: String,
    @SerializedName("type")       val type:      String,
    @SerializedName("quantity")   val quantity:  Int,
    @SerializedName("price")      val price:     Double,
    @SerializedName("date")       val date:      String
)

/**
 * Top-level response wrapper for GET /api/transactions.
 * Adjust if your backend returns a bare list instead of a wrapper.
 */
data class TransactionListResponseDto(
    @SerializedName("transactions") val transactions: List<TransactionDto>
)

/** Maps a [TransactionDto] from the network to a [Transaction] domain object. */
fun TransactionDto.toDomain() = Transaction(
    id        = id,
    stockCode = stockCode,
    type      = type,
    quantity  = quantity,
    price     = price,
    date      = date
)
