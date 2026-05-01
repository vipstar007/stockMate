package com.stockmate.app.ui.screens.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stockmate.app.data.model.Transaction
import com.stockmate.app.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

// ─────────────────────────────────────────────────────────────────────────────
// Root composable
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Transaction history screen — shows a list of all the user's BUY/SELL records.
 *
 * @param onBack    pop back to the previous screen
 * @param viewModel Hilt-provided [TransactionListViewModel]
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionListScreen(
    onBack:    () -> Unit,
    viewModel: TransactionListViewModel = hiltViewModel()
) {
    val uiState      by viewModel.uiState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val pullState     = rememberPullToRefreshState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text       = "Transaction History",
                        fontWeight = FontWeight.Bold,
                        fontSize   = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector        = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        when (val s = uiState) {
            // ── Loading skeleton ──────────────────────────────────────────────
            is TransactionListUiState.Loading -> {
                TransactionSkeleton(Modifier.padding(padding))
            }

            // ── Error state ──────────────────────────────────────────────────
            is TransactionListUiState.Error -> {
                TransactionErrorState(
                    message  = s.message,
                    onRetry  = viewModel::retry,
                    modifier = Modifier.padding(padding)
                )
            }

            // ── Success ───────────────────────────────────────────────────────
            is TransactionListUiState.Success -> {
                PullToRefreshBox(
                    state        = pullState,
                    isRefreshing = isRefreshing,
                    onRefresh    = viewModel::refresh,
                    modifier     = Modifier.padding(padding)
                ) {
                    if (s.transactions.isEmpty()) {
                        EmptyTransactions(modifier = Modifier.fillMaxSize())
                    } else {
                        TransactionList(transactions = s.transactions)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Transaction LazyColumn
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TransactionList(
    transactions: List<Transaction>,
    modifier:     Modifier = Modifier
) {
    LazyColumn(
        modifier            = modifier.fillMaxSize(),
        contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(
            items = transactions,
            key   = { _, tx -> tx.id }
        ) { _, transaction ->
            TransactionRow(transaction = transaction)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Single row card
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TransactionRow(transaction: Transaction) {
    val typeColor = if (transaction.isBuy) ProfitGreen else LossRed
    val typeLabel = if (transaction.isBuy) "BUY"       else "SELL"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = MaterialTheme.shapes.medium,
        colors   = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ── Left: type badge + stock code ─────────────────────────────────
            Column(
                modifier            = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment      = Alignment.CenterVertically,
                    horizontalArrangement  = Arrangement.spacedBy(8.dp)
                ) {
                    // Type badge (BUY/SELL chip)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(typeColor.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text       = typeLabel,
                            color      = typeColor,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 11.sp
                        )
                    }

                    // Stock code
                    Text(
                        text       = transaction.stockCode,
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 16.sp,
                        color      = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Date
                Text(
                    text  = transaction.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            // ── Right: quantity + price ───────────────────────────────────────
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text       = "${transaction.quantity} shares",
                    fontWeight = FontWeight.Medium,
                    fontSize   = 14.sp,
                    color      = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text  = formatVnd(transaction.price),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                // Total value
                Text(
                    text  = "= " + formatVnd(transaction.totalValue),
                    style = MaterialTheme.typography.labelSmall,
                    color = typeColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Loading skeleton
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TransactionSkeleton(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier            = modifier.fillMaxSize(),
        contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        userScrollEnabled   = false
    ) {
        items(8) {
            SkeletonRow()
        }
    }
}

@Composable
private fun SkeletonRow() {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = MaterialTheme.shapes.medium,
        colors    = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SkeletonBox(width = 120.dp, height = 16.dp)
                SkeletonBox(width = 80.dp,  height = 12.dp)
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SkeletonBox(width = 90.dp,  height = 14.dp)
                SkeletonBox(width = 110.dp, height = 12.dp)
            }
        }
    }
}

@Composable
private fun SkeletonBox(
    width:  androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Error state
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TransactionErrorState(
    message:  String,
    onRetry:  () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier              = modifier.fillMaxSize(),
        horizontalAlignment   = Alignment.CenterHorizontally,
        verticalArrangement   = Arrangement.Center
    ) {
        Text(
            text      = "⚠️",
            fontSize  = 40.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text      = message,
            style     = MaterialTheme.typography.bodyLarge,
            color     = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier  = Modifier.padding(horizontal = 32.dp)
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onRetry,
            colors  = ButtonDefaults.buttonColors(containerColor = StockPrimary)
        ) {
            Text("Try Again", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Empty state
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun EmptyTransactions(modifier: Modifier = Modifier) {
    Column(
        modifier              = modifier,
        horizontalAlignment   = Alignment.CenterHorizontally,
        verticalArrangement   = Arrangement.Center
    ) {
        Icon(
            imageVector        = Icons.Default.Receipt,
            contentDescription = null,
            modifier           = Modifier.size(64.dp),
            tint               = NeutralGray
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text      = "No transactions yet",
            style     = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color     = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text      = "Your BUY and SELL records will appear here.",
            style     = MaterialTheme.typography.bodySmall,
            color     = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
            modifier  = Modifier.padding(horizontal = 40.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Formatting helper
// ─────────────────────────────────────────────────────────────────────────────

private val vndFormat = NumberFormat.getNumberInstance(Locale("vi", "VN")).apply {
    maximumFractionDigits = 0
}

private fun formatVnd(value: Double): String = "${vndFormat.format(value)} ₫"

// ─────────────────────────────────────────────────────────────────────────────
// Previews
// ─────────────────────────────────────────────────────────────────────────────

private fun previewTransactions() = listOf(
    Transaction(1L,  "FPT",  "BUY",  100, 88500.0,  "2024-04-10"),
    Transaction(2L,  "VNM",  "SELL", 200, 68500.0,  "2024-04-12"),
    Transaction(3L,  "HPG",  "BUY",  300, 25800.0,  "2024-04-15"),
    Transaction(4L,  "VIC",  "BUY",   50, 48000.0,  "2024-04-17"),
    Transaction(5L,  "MBB",  "SELL", 500, 24800.0,  "2024-04-19"),
)

@Preview(name = "Transaction List — data", showBackground = true)
@Composable
private fun PreviewTransactionList() {
    StockMateTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            TransactionList(transactions = previewTransactions())
        }
    }
}

@Preview(name = "Transaction List — empty", showBackground = true)
@Composable
private fun PreviewEmpty() {
    StockMateTheme {
        EmptyTransactions(modifier = Modifier.fillMaxSize())
    }
}

@Preview(name = "Transaction List — skeleton", showBackground = true)
@Composable
private fun PreviewSkeleton() {
    StockMateTheme {
        TransactionSkeleton()
    }
}
