package com.stockmate.app.ui.screens.watchlist

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight

/**
 * Watchlist screen — stub.
 *
 * @param onStockClick navigate to StockDetailScreen for the tapped symbol
 */
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("UNUSED_PARAMETER")
@Composable
fun WatchlistScreen(
    onStockClick: (symbol: String) -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Watchlist", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        Box(
            modifier         = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Watchlist — coming soon",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}
