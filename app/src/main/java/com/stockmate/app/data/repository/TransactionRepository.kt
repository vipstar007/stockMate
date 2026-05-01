package com.stockmate.app.data.repository

import com.stockmate.app.data.api.StockApi
import com.stockmate.app.data.model.Transaction
import com.stockmate.app.data.model.TransactionRequestDto
import com.stockmate.app.data.model.toDomain
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

// ─────────────────────────────────────────────────────────────────────────────
// Domain model — Transaction (form data submitted by the user)
// ─────────────────────────────────────────────────────────────────────────────

/** Transaction type chosen by the user. */
enum class TransactionType { BUY, SELL }

/**
 * Clean domain object representing one transaction the user wants to record.
 * Passed from the UI layer to the ViewModel layer.
 */
data class NewTransaction(
    val stockCode: String,
    val type:      TransactionType,
    val quantity:  Int,
    val price:     Double,
    val date:      String          // ISO-8601 "yyyy-MM-dd"
)

// ─────────────────────────────────────────────────────────────────────────────
// Contract
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Contract for transaction data access.
 * Returns a typed [Result] so the ViewModel never touches HTTP exceptions.
 */
interface TransactionRepository {
    /**
     * Submit a new BUY or SELL transaction to the backend.
     * @return [Result.success] with the server-assigned transaction ID,
     *         or [Result.failure] with a [StockException].
     */
    suspend fun addTransaction(transaction: NewTransaction): Result<Long>

    /**
     * Fetch the full transaction history for the authenticated user.
     * @return [Result.success] with a list sorted newest-first,
     *         or [Result.failure] with a [StockException].
     */
    suspend fun getTransactions(): Result<List<Transaction>>
}

// ─────────────────────────────────────────────────────────────────────────────
// Production implementation
// ─────────────────────────────────────────────────────────────────────────────

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val api: StockApi
) : TransactionRepository {

    override suspend fun addTransaction(transaction: NewTransaction): Result<Long> =
        safeCall {
            val dto = TransactionRequestDto(
                stockCode = transaction.stockCode.uppercase(),
                type      = transaction.type.name,   // "BUY" or "SELL"
                quantity  = transaction.quantity,
                price     = transaction.price,
                date      = transaction.date
            )
            api.addTransaction(dto).id
        }

    override suspend fun getTransactions(): Result<List<Transaction>> =
        safeCall {
            api.getTransactions()
                .transactions
                .map { it.toDomain() }
        }

    // ── Safe call wrapper (same pattern as other repositories) ────────────────

    private inline fun <T> safeCall(block: () -> T): Result<T> =
        runCatching(block)
            .recoverCatching { cause ->
                throw when (cause) {
                    is HttpException -> when (cause.code()) {
                        400          -> StockException.Unknown("Invalid transaction data.")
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
