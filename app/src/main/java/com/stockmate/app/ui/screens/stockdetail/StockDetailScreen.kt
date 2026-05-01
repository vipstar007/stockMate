package com.stockmate.app.ui.screens.stockdetail

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight

/**
 * Stock detail screen — stub.
 * Shows full price chart + fundamentals for a given [symbol].
 *
 * @param symbol  ticker e.g. "FPT"
 * @param onBack  navigate back
 * @param onTrade navigate to TradeScreen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockDetailScreen(
    symbol:  String,
    onBack:  () -> Unit,
    onTrade: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title         = { Text(symbol, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onTrade) {
                Text("Trade")
            }
        }
    ) { padding ->
        Box(
            modifier         = Modifier.padding(padding).fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Detail for $symbol — coming soon",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}
