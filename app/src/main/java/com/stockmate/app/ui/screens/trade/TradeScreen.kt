package com.stockmate.app.ui.screens.trade

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stockmate.app.ui.theme.LossRed
import com.stockmate.app.ui.theme.ProfitGreen

/**
 * Trade entry screen — directs the user to record a BUY or SELL transaction.
 *
 * Instead of duplicating the transaction form, this screen delegates
 * to [AddTransactionScreen] via the navigation callbacks provided by
 * the app shell. The symbol is pre-filled when navigated to from
 * StockDetailScreen.
 *
 * @param symbol    ticker the user wishes to trade, e.g. "FPT"
 * @param onBuy     navigate to AddTransaction pre-set to BUY
 * @param onSell    navigate to AddTransaction pre-set to SELL
 * @param onDone    pop back — called from the ← back button
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeScreen(
    symbol: String,
    onBuy:  () -> Unit,
    onSell: () -> Unit,
    onDone: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title          = { Text("Trade $symbol", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier              = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment   = Alignment.CenterHorizontally,
            verticalArrangement   = Arrangement.Center
        ) {
            Text(
                text       = symbol,
                style      = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color      = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text  = "Choose a transaction type",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
            )

            Spacer(Modifier.height(40.dp))

            // ── BUY button ────────────────────────────────────────────────────
            Button(
                onClick  = onBuy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = ProfitGreen),
                shape    = MaterialTheme.shapes.medium
            ) {
                Text(
                    text       = "BUY  $symbol",
                    color      = Color.White,
                    fontWeight = FontWeight.Bold,
                    style      = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(Modifier.height(14.dp))

            // ── SELL button ───────────────────────────────────────────────────
            Button(
                onClick  = onSell,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = LossRed),
                shape    = MaterialTheme.shapes.medium
            ) {
                Text(
                    text       = "SELL  $symbol",
                    color      = Color.White,
                    fontWeight = FontWeight.Bold,
                    style      = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(Modifier.height(20.dp))

            TextButton(onClick = onDone) {
                Text(
                    text  = "Cancel",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}
