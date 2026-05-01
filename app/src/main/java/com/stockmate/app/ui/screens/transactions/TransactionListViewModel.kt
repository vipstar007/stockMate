package com.stockmate.app.ui.screens.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stockmate.app.data.model.Transaction
import com.stockmate.app.data.repository.StockException
import com.stockmate.app.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// ─────────────────────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────────────────────

sealed interface TransactionListUiState {
    /** Initial load or retry in progress. */
    data object Loading : TransactionListUiState

    /** Transactions loaded — may be an empty list. */
    data class Success(val transactions: List<Transaction>) : TransactionListUiState

    /** Load failed. */
    data class Error(val message: String) : TransactionListUiState
}

// ─────────────────────────────────────────────────────────────────────────────
// ViewModel
// ─────────────────────────────────────────────────────────────────────────────

/**
 * ViewModel for [TransactionListScreen].
 *
 * ## State machine
 * ```
 * Loading ──► Success (list may be empty)
 *         └──► Error ──► (retry) ──► Loading
 * ```
 *
 * [isRefreshing] drives the pull-to-refresh indicator separately from [uiState]
 * so the list remains visible during a background reload.
 */
@HiltViewModel
class TransactionListViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _uiState      = MutableStateFlow<TransactionListUiState>(TransactionListUiState.Loading)
    private val _isRefreshing = MutableStateFlow(false)

    val uiState:      StateFlow<TransactionListUiState> = _uiState.asStateFlow()
    val isRefreshing: StateFlow<Boolean>                = _isRefreshing.asStateFlow()

    init {
        load(showSkeleton = true)
    }

    fun refresh() = load(showSkeleton = false)
    fun retry()   = load(showSkeleton = true)

    private fun load(showSkeleton: Boolean) {
        viewModelScope.launch {
            if (showSkeleton) {
                _uiState.value = TransactionListUiState.Loading
            } else {
                _isRefreshing.value = true
            }

            repository.getTransactions().fold(
                onSuccess = { list ->
                    _uiState.value = TransactionListUiState.Success(list)
                },
                onFailure = { cause ->
                    if (showSkeleton || _uiState.value is TransactionListUiState.Loading) {
                        _uiState.value = TransactionListUiState.Error(cause.toMessage())
                    }
                }
            )

            _isRefreshing.value = false
        }
    }

    private fun Throwable.toMessage(): String = when (this) {
        is StockException.Unauthorized       -> "Session expired. Please log in again."
        is StockException.NetworkUnavailable -> "No internet connection."
        is StockException.ServerError        -> message ?: "Server error."
        else                                 -> message ?: "Something went wrong."
    }
}
