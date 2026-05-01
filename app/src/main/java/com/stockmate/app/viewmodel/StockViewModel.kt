package com.stockmate.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stockmate.app.data.model.Stock
import com.stockmate.app.data.repository.StockException
import com.stockmate.app.data.repository.StockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ─────────────────────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────────────────────

sealed interface StockListUiState {
    data object Loading                          : StockListUiState
    data class  Success(val stocks: List<Stock>) : StockListUiState
    data class  Error(val message: String)       : StockListUiState
}

// ─────────────────────────────────────────────────────────────────────────────
// ViewModel
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Shared ViewModel used by HomeScreen and SearchScreen.
 *
 * ## StateFlow design
 *
 * | Flow             | Type                | Purpose                          |
 * |------------------|---------------------|----------------------------------|
 * | `uiState`        | StockListUiState    | Loading / Success / Error        |
 * | `isRefreshing`   | Boolean             | pull-to-refresh spinner          |
 * | `searchQuery`    | String              | search box text (debounced)      |
 * | `searchResults`  | StockListUiState    | search-specific list             |
 *
 * `searchQuery` is debounced 400 ms so we don't fire a request on every
 * character, and it ignores queries shorter than 2 characters.
 */
@OptIn(FlowPreview::class)
@HiltViewModel
class StockViewModel @Inject constructor(
    private val repository: StockRepository
) : ViewModel() {

    // ── Trending stocks ───────────────────────────────────────────────────────

    private val _uiState      = MutableStateFlow<StockListUiState>(StockListUiState.Loading)
    private val _isRefreshing = MutableStateFlow(false)

    val uiState:      StateFlow<StockListUiState> = _uiState.asStateFlow()
    val isRefreshing: StateFlow<Boolean>          = _isRefreshing.asStateFlow()

    // ── Search ────────────────────────────────────────────────────────────────

    private val _searchQuery   = MutableStateFlow("")
    private val _searchResults = MutableStateFlow<StockListUiState>(StockListUiState.Success(emptyList()))

    val searchQuery:   StateFlow<String>          = _searchQuery.asStateFlow()
    val searchResults: StateFlow<StockListUiState> = _searchResults.asStateFlow()

    // ── Init ──────────────────────────────────────────────────────────────────

    init {
        loadTrending(showSkeleton = true)
        observeSearchQuery()
    }

    // ── Public actions ────────────────────────────────────────────────────────

    /** Pull-to-refresh — keeps list visible, shows spinner. */
    fun refresh()  = loadTrending(showSkeleton = false)

    /** Retry after error — shows full-screen skeleton again. */
    fun retry()    = loadTrending(showSkeleton = true)

    /** Updates the search query; triggers debounced API call. */
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    /** Clears the search box. */
    fun clearSearch() {
        _searchQuery.value = ""
        _searchResults.value = StockListUiState.Success(emptyList())
    }

    // ── Trending load ─────────────────────────────────────────────────────────

    private fun loadTrending(showSkeleton: Boolean) {
        viewModelScope.launch {
            if (showSkeleton) {
                _uiState.value = StockListUiState.Loading
            } else {
                _isRefreshing.value = true
            }

            repository.getStocks().fold(
                onSuccess = { stocks ->
                    _uiState.value = StockListUiState.Success(stocks)
                },
                onFailure = { cause ->
                    if (showSkeleton || _uiState.value is StockListUiState.Loading) {
                        _uiState.value = StockListUiState.Error(cause.toMessage())
                    }
                    // On refresh failure keep the stale list; Snackbar surfaces the error
                }
            )

            _isRefreshing.value = false
        }
    }

    // ── Search query debounce ─────────────────────────────────────────────────

    private fun observeSearchQuery() {
        viewModelScope.launch {
            _searchQuery
                .debounce(400)                         // wait 400 ms after last keystroke
                .filter { it.length >= 2 }             // ignore very short queries
                .distinctUntilChanged()                // skip if same as last value
                .collectLatest { query ->
                    _searchResults.value = StockListUiState.Loading
                    repository.searchStocks(query).fold(
                        onSuccess = { stocks ->
                            _searchResults.value = StockListUiState.Success(stocks)
                        },
                        onFailure = { cause ->
                            _searchResults.value = StockListUiState.Error(cause.toMessage())
                        }
                    )
                }
        }
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private fun Throwable.toMessage(): String = when (this) {
        is StockException.Unauthorized       -> message ?: "Session expired."
        is StockException.NotFound           -> message ?: "Not found."
        is StockException.NetworkUnavailable -> message ?: "No internet."
        is StockException.ServerError        -> message ?: "Server error."
        else                                 -> message ?: "Something went wrong."
    }
}
