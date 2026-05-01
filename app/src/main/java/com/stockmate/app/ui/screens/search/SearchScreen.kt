package com.stockmate.app.ui.screens.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stockmate.app.data.model.Stock
import com.stockmate.app.viewmodel.StockListUiState
import com.stockmate.app.viewmodel.StockViewModel

/**
 * Search screen — full-text search across symbol and company name.
 * Uses the shared [StockViewModel] injected by Hilt.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onStockClick: (symbol: String) -> Unit,
    viewModel:    StockViewModel = hiltViewModel()
) {
    val query   by viewModel.searchQuery.collectAsStateWithLifecycle()
    val results by viewModel.searchResults.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    SearchBar(
                        inputField = {
                            SearchBarDefaults.InputField(
                                query           = query,
                                onQueryChange   = viewModel::onSearchQueryChange,
                                onSearch        = {},
                                expanded        = false,
                                onExpandedChange = {},
                                leadingIcon      = { Icon(Icons.Default.Search, null) },
                                trailingIcon     = {
                                    if (query.isNotEmpty()) {
                                        IconButton(onClick = viewModel::clearSearch) {
                                            Icon(Icons.Default.Clear, "Clear")
                                        }
                                    }
                                },
                                placeholder      = { Text("Search stocks…") }
                            )
                        },
                        expanded        = false,
                        onExpandedChange = {},
                        modifier        = Modifier.fillMaxWidth()
                    ) {}
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when {
                query.length < 2 -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            "Type at least 2 characters to search",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
                else -> when (val r = results) {
                    is StockListUiState.Loading -> CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                    is StockListUiState.Error -> Text(
                        r.message,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    is StockListUiState.Success -> {
                        if (r.stocks.isEmpty()) {
                            Text(
                                "No results for \"$query\"",
                                modifier = Modifier.align(Alignment.Center),
                                color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        } else {
                            SearchResults(r.stocks, onStockClick)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResults(stocks: List<Stock>, onTap: (String) -> Unit) {
    LazyColumn {
        items(stocks, key = { it.symbol }) { stock ->
            ListItem(
                headlineContent   = { Text(stock.symbol) },
                supportingContent = { Text(stock.name) },
                modifier          = Modifier
                    .fillMaxWidth()
                    .clickable { onTap(stock.symbol) }
            )
            HorizontalDivider(thickness = 0.5.dp)
        }
    }
}
