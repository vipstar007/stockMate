package com.stockmate.app.ui.screens.addtransaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stockmate.app.data.repository.NewTransaction
import com.stockmate.app.data.repository.StockException
import com.stockmate.app.data.repository.TransactionRepository
import com.stockmate.app.data.repository.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

// ─────────────────────────────────────────────────────────────────────────────
// Form state — all fields the user can edit + validation errors
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Holds every piece of mutable form data plus per-field validation messages.
 * A null error means the field is valid.
 */
data class AddTransactionFormState(
    val stockCode:      String = "",
    val type:           TransactionType = TransactionType.BUY,
    val quantityText:   String = "",
    val priceText:      String = "",
    val date:           String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),

    // Validation errors — null means no error
    val stockCodeError: String? = null,
    val quantityError:  String? = null,
    val priceError:     String? = null,
    val dateError:      String? = null
)

// ─────────────────────────────────────────────────────────────────────────────
// Submit state — tracks the API call lifecycle
// ─────────────────────────────────────────────────────────────────────────────

sealed interface SubmitState {
    /** No submit operation is in progress. */
    data object Idle    : SubmitState
    /** API call is in flight — show a loading indicator on the button. */
    data object Loading : SubmitState
    /** Transaction was saved successfully. Navigate away or show a confirmation. */
    data class  Success(val transactionId: Long) : SubmitState
    /** API call failed — show error message to the user. */
    data class  Error(val message: String)       : SubmitState
}

// ─────────────────────────────────────────────────────────────────────────────
// ViewModel
// ─────────────────────────────────────────────────────────────────────────────

/**
 * ViewModel for [AddTransactionScreen].
 *
 * ## Responsibilities
 * - Hold all form field values as [AddTransactionFormState]
 * - Validate fields before submitting
 * - Call [TransactionRepository.addTransaction] and emit [SubmitState]
 *
 * ## Usage
 * The screen observes [formState] and [submitState].
 * It notifies the ViewModel of every keystroke via the `onXxxChange` methods.
 * It calls [submit] when the user taps the button.
 */
@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    // ── Form state ────────────────────────────────────────────────────────────

    private val _formState   = MutableStateFlow(AddTransactionFormState())
    private val _submitState = MutableStateFlow<SubmitState>(SubmitState.Idle)

    val formState:   StateFlow<AddTransactionFormState> = _formState.asStateFlow()
    val submitState: StateFlow<SubmitState>             = _submitState.asStateFlow()

    // ── Prefill (called from navigation when symbol is known) ─────────────────

    /** Prefills the stock code field — called when navigating from a Stock Detail screen. */
    fun prefillSymbol(symbol: String) {
        if (symbol.isNotBlank()) {
            _formState.update { it.copy(stockCode = symbol.uppercase()) }
        }
    }

    // ── Field change handlers ─────────────────────────────────────────────────

    fun onStockCodeChange(value: String) =
        _formState.update { it.copy(stockCode = value.uppercase(), stockCodeError = null) }

    fun onTypeChange(type: TransactionType) =
        _formState.update { it.copy(type = type) }

    fun onQuantityChange(value: String) =
        _formState.update { it.copy(quantityText = value, quantityError = null) }

    fun onPriceChange(value: String) =
        _formState.update { it.copy(priceText = value, priceError = null) }

    fun onDateChange(value: String) =
        _formState.update { it.copy(date = value, dateError = null) }

    /** Allows the user to dismiss a submit-level error and return to the form. */
    fun resetSubmitError() =
        _submitState.update { SubmitState.Idle }

    // ── Validation ────────────────────────────────────────────────────────────

    /**
     * Validates all fields and updates [formState] with per-field error messages.
     * @return `true` when every field is valid.
     */
    private fun validate(): Boolean {
        val s = _formState.value
        var valid = true

        val stockCodeError = when {
            s.stockCode.isBlank()         -> "Stock code is required."
            s.stockCode.length > 10       -> "Stock code is too long."
            else                          -> null
        }

        val qty = s.quantityText.toIntOrNull()
        val quantityError = when {
            s.quantityText.isBlank()      -> "Quantity is required."
            qty == null                   -> "Enter a whole number (e.g. 100)."
            qty <= 0                      -> "Quantity must be greater than zero."
            else                          -> null
        }

        val price = s.priceText.replace(",", ".").toDoubleOrNull()
        val priceError = when {
            s.priceText.isBlank()         -> "Price is required."
            price == null                 -> "Enter a valid number (e.g. 88500)."
            price <= 0                    -> "Price must be greater than zero."
            else                          -> null
        }

        val dateError = when {
            s.date.isBlank()              -> "Date is required."
            !s.date.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) ->
                "Use format YYYY-MM-DD (e.g. 2024-04-19)."
            else                          -> null
        }

        if (stockCodeError != null || quantityError != null ||
            priceError != null || dateError != null) valid = false

        _formState.update {
            it.copy(
                stockCodeError = stockCodeError,
                quantityError  = quantityError,
                priceError     = priceError,
                dateError      = dateError
            )
        }
        return valid
    }

    // ── Submit ────────────────────────────────────────────────────────────────

    /**
     * Validates the form and, if valid, calls the repository to submit the transaction.
     * The result is emitted to [submitState].
     */
    fun submit() {
        if (!validate()) return

        val s = _formState.value
        val quantity = s.quantityText.toInt()
        val price    = s.priceText.replace(",", ".").toDouble()

        viewModelScope.launch {
            _submitState.value = SubmitState.Loading

            repository.addTransaction(
                NewTransaction(
                    stockCode = s.stockCode,
                    type      = s.type,
                    quantity  = quantity,
                    price     = price,
                    date      = s.date
                )
            ).fold(
                onSuccess = { id      -> _submitState.value = SubmitState.Success(id) },
                onFailure = { cause   -> _submitState.value = SubmitState.Error(cause.toMessage()) }
            )
        }
    }

    // ── Error → message mapping ───────────────────────────────────────────────

    private fun Throwable.toMessage(): String = when (this) {
        is StockException.Unauthorized       -> "Session expired. Please log in again."
        is StockException.NetworkUnavailable -> "No internet connection. Try again."
        is StockException.ServerError        -> message ?: "Server error."
        else                                 -> message ?: "Something went wrong."
    }
}
