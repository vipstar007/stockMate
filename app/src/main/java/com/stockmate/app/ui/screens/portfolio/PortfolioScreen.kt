package com.stockmate.app.ui.screens.portfolio

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stockmate.app.ui.theme.*
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

// ─────────────────────────────────────────────────────────────────────────────
// Formatting helpers
// ─────────────────────────────────────────────────────────────────────────────

private val vndFormat: NumberFormat by lazy {
    NumberFormat.getNumberInstance(Locale("vi", "VN")).apply {
        maximumFractionDigits = 0
    }
}

private fun BigDecimal.toVnd(): String = "${vndFormat.format(this)}₫"

private fun BigDecimal.toSignedVnd(): String =
    (if (this >= BigDecimal.ZERO) "+" else "") + "${vndFormat.format(this)}₫"

private fun BigDecimal.toSignedPct(): String =
    (if (this >= BigDecimal.ZERO) "+" else "") + "${this}%"

// ─────────────────────────────────────────────────────────────────────────────
// Profit / loss colour helpers
// ─────────────────────────────────────────────────────────────────────────────

private fun pnlColor(holding: PortfolioHolding): Color = when {
    holding.isBreakeven -> NeutralGray
    holding.isGain      -> ProfitGreen
    else                -> LossRed
}

private fun pnlColor(summary: PortfolioSummary): Color = when {
    summary.totalProfit.compareTo(BigDecimal.ZERO) == 0 -> NeutralGray
    summary.isGain                                      -> ProfitGreen
    else                                                -> LossRed
}

// ─────────────────────────────────────────────────────────────────────────────
// Root composable
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Portfolio screen — displays the user's stock holdings with P&L colouring.
 *
 * ## States handled
 * | State   | UI shown                               |
 * |---------|----------------------------------------|
 * | Loading | Shimmer skeleton (summary + 5 rows)    |
 * | Success | Summary header card + LazyColumn list  |
 * | Error   | Centred error message + Retry button   |
 *
 * @param onStockClick        navigate to StockDetailScreen for the tapped symbol
 * @param onAddTransaction    navigate to AddTransactionScreen
 * @param onViewTransactions  navigate to TransactionListScreen
 * @param viewModel           Hilt-provided [PortfolioViewModel]
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioScreen(
    onStockClick:        (symbol: String) -> Unit = {},
    onAddTransaction:    () -> Unit               = {},
    onViewTransactions:  () -> Unit               = {},
    viewModel:           PortfolioViewModel       = hiltViewModel()
) {
    val uiState      by viewModel.uiState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val pullState     = rememberPullToRefreshState()

    Scaffold(
        topBar         = { PortfolioTopBar(
            onRefresh      = viewModel::refresh,
            onViewHistory  = onViewTransactions
        ) },
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick           = onAddTransaction,
                containerColor    = StockPrimary,
                contentColor      = androidx.compose.ui.graphics.Color.White,
                shape             = CircleShape
            ) {
                Icon(
                    imageVector        = Icons.Default.Add,
                    contentDescription = "Add transaction"
                )
            }
        }
    ) { padding ->
        when (val s = uiState) {
            is PortfolioUiState.Loading -> {
                PortfolioSkeleton(Modifier.padding(padding))
            }

            is PortfolioUiState.Error -> {
                PortfolioErrorState(
                    message  = s.message,
                    onRetry  = viewModel::retry,
                    modifier = Modifier.padding(padding)
                )
            }

            is PortfolioUiState.Success -> {
                PullToRefreshBox(
                    state        = pullState,
                    isRefreshing = isRefreshing,
                    onRefresh    = viewModel::refresh,
                    modifier     = Modifier.padding(padding)
                ) {
                    PortfolioContent(
                        state        = s,
                        onStockClick = onStockClick
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Top bar
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PortfolioTopBar(
    onRefresh:     () -> Unit,
    onViewHistory: () -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text       = "My Portfolio",
                fontWeight = FontWeight.Bold,
                fontSize   = 20.sp
            )
        },
        actions = {
            // History icon — navigates to Transaction List
            IconButton(onClick = onViewHistory) {
                Icon(
                    imageVector        = Icons.Default.History,
                    contentDescription = "Transaction history",
                    tint               = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            IconButton(onClick = onRefresh) {
                Icon(
                    imageVector        = Icons.Default.Refresh,
                    contentDescription = "Refresh portfolio",
                    tint               = StockPrimary
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Success content — summary + holding list
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun PortfolioContent(
    state:        PortfolioUiState.Success,
    onStockClick: (String) -> Unit
) {
    LazyColumn(
        modifier            = Modifier.fillMaxSize(),
        contentPadding      = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // ── Portfolio summary header ──────────────────────────────────────────
        item(key = "summary") {
            SummaryHeaderCard(summary = state.summary)
        }

        // ── Section label ─────────────────────────────────────────────────────
        item(key = "label") {
            Text(
                text     = "Holdings (${state.holdings.size})",
                style    = MaterialTheme.typography.labelMedium,
                color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }

        // ── Holding cards ─────────────────────────────────────────────────────
        itemsIndexed(state.holdings, key = { _, h -> h.stockCode }) { index, holding ->
            AnimatedVisibility(
                visible = true,
                enter   = fadeIn(tween(300, delayMillis = index * 50)) +
                          slideInVertically(tween(300, delayMillis = index * 50)) { it / 3 }
            ) {
                HoldingCard(
                    holding  = holding,
                    onTap    = { onStockClick(holding.stockCode) },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Summary header card
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SummaryHeaderCard(summary: PortfolioSummary) {
    val pnlIcon = if (summary.isGain) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(GradientStart, GradientMid, GradientEnd))
            )
            .padding(horizontal = 20.dp, vertical = 28.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {

            Text(
                text  = "Total Portfolio Value",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )

            Text(
                text       = summary.totalMarketValue.toVnd(),
                style      = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color      = Color.White
            )

            Spacer(Modifier.height(6.dp))

            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Cost basis
                Column {
                    Text(
                        text  = "Cost Basis",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.65f)
                    )
                    Text(
                        text  = summary.totalCostBasis.toVnd(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }

                VerticalDivider(
                    modifier  = Modifier.height(36.dp),
                    color     = Color.White.copy(alpha = 0.3f),
                    thickness = 1.dp
                )

                // Total P&L badge
                Surface(
                    color = Color.White.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier              = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector        = pnlIcon,
                            contentDescription = null,
                            tint               = Color.White,
                            modifier           = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text       = summary.totalProfit.toSignedVnd(),
                                style      = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color      = Color.White
                            )
                            Text(
                                text  = summary.totalProfitPercent.toSignedPct(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Holding card
// ─────────────────────────────────────────────────────────────────────────────

/**
 * A single portfolio holding row rendered as a Material3 [Card].
 *
 * Layout:
 * ```
 * ┌──────────────────────────────────────┐
 * │  [●]  FPT          96,200₫           │
 * │       FPT Corp     9,620,000₫ value  │
 * │       100 × 88,500  [+8.70%]         │
 * │                  +770,000₫           │
 * ├──────────────────────────────────────┤  ← coloured accent bar
 * ```
 *
 * @param holding  the position data
 * @param onTap    navigate to stock detail
 * @param modifier standard Compose modifier chain
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HoldingCard(
    holding:  PortfolioHolding,
    onTap:    () -> Unit,
    modifier: Modifier = Modifier
) {
    val color   = pnlColor(holding)
    val pnlIcon = when {
        holding.isBreakeven -> Icons.AutoMirrored.Filled.TrendingFlat
        holding.isGain      -> Icons.AutoMirrored.Filled.TrendingUp
        else                -> Icons.AutoMirrored.Filled.TrendingDown
    }

    Card(
        onClick    = onTap,
        modifier   = modifier.fillMaxWidth(),
        shape      = RoundedCornerShape(16.dp),
        colors     = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation  = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // ── Main row content ──────────────────────────────────────────────
            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                // Left side: ticker badge + name + meta
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier              = Modifier.weight(1f)
                ) {
                    // ── Ticker initials badge ─────────────────────────────────
                    Box(
                        modifier         = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(StockPrimary, StockSecondary))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text       = holding.stockCode.take(2),
                            style      = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color      = Color.White,
                            fontSize   = 12.sp
                        )
                    }

                    // ── Stock info column ──────────────────────────────────────
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        // stock_code
                        Text(
                            text       = holding.stockCode,
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color      = MaterialTheme.colorScheme.onSurface
                        )
                        // stock_name
                        Text(
                            text     = holding.stockName,
                            style    = MaterialTheme.typography.bodySmall,
                            color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        // quantity × avg_price
                        Text(
                            text  = "${holding.quantity} shares · avg ${holding.avgPrice.toVnd()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }
                }

                // Right side: current_price, market_value, profit + profit_percent
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    // current_price
                    Text(
                        text       = holding.currentPrice.toVnd(),
                        style      = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color      = MaterialTheme.colorScheme.onSurface
                    )

                    // market value
                    Text(
                        text  = holding.marketValue.toVnd(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )

                    // profit + profit_percent chip
                    Surface(
                        color = color.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier              = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment      = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector        = pnlIcon,
                                contentDescription = null,
                                tint               = color,
                                modifier           = Modifier.size(12.dp)
                            )
                            Column(horizontalAlignment = Alignment.End) {
                                // profit (absolute)
                                Text(
                                    text       = holding.profit.toSignedVnd(),
                                    style      = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color      = color,
                                    fontSize   = 10.sp
                                )
                                // profit_percent
                                Text(
                                    text  = holding.profitPercent.toSignedPct(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = color.copy(alpha = 0.85f),
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
            }

            // ── Bottom accent bar (colour = profit/loss) ──────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                color.copy(alpha = 0.0f),
                                color.copy(alpha = 0.75f),
                                color.copy(alpha = 0.0f)
                            )
                        )
                    )
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Loading skeleton
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun PortfolioSkeleton(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue  = 0.25f,
        targetValue   = 0.6f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label         = "shimmerAlpha"
    )
    val shimmerBrush = Brush.horizontalGradient(
        listOf(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha),
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha * 1.4f),
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha)
        )
    )

    LazyColumn(
        modifier            = modifier.fillMaxSize(),
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Summary skeleton
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(shimmerBrush)
            )
        }
        // Row skeletons
        items(6) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(shimmerBrush)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Error state
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun PortfolioErrorState(
    message:  String,
    onRetry:  () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier         = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier            = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector        = Icons.AutoMirrored.Filled.TrendingDown,
                contentDescription = null,
                tint               = LossRed,
                modifier           = Modifier.size(56.dp)
            )
            Text(
                text      = "Couldn't load portfolio",
                style     = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                color     = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text      = message,
                style     = MaterialTheme.typography.bodySmall,
                color     = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRetry,
                colors  = ButtonDefaults.buttonColors(containerColor = StockPrimary)
            ) {
                Text("Retry")
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// @Preview
// ─────────────────────────────────────────────────────────────────────────────

@Preview(name = "Portfolio — Success (dark)", showBackground = true, backgroundColor = 0xFF0D0D14)
@Composable
private fun PreviewPortfolioSuccess() {
    StockMateTheme(darkTheme = true) {
        val state = sampleSuccessState()
        Scaffold(
            topBar = { PortfolioTopBar(onRefresh = {}) }
        ) { _ ->
            PortfolioContent(
                state        = state,
                onStockClick = {}
            )
        }
    }
}

@Preview(name = "Portfolio — Loading", showBackground = true, backgroundColor = 0xFF0D0D14)
@Composable
private fun PreviewPortfolioLoading() {
    StockMateTheme(darkTheme = true) {
        Scaffold(
            topBar = { PortfolioTopBar(onRefresh = {}) }
        ) { padding ->
            PortfolioSkeleton(Modifier.padding(padding))
        }
    }
}

@Preview(name = "Portfolio — Error", showBackground = true)
@Composable
private fun PreviewPortfolioError() {
    StockMateTheme {
        Scaffold(
            topBar = { PortfolioTopBar(onRefresh = {}) }
        ) { padding ->
            PortfolioErrorState(
                message  = "No internet connection.",
                onRetry  = {},
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Preview(name = "Holding Card — Gain", showBackground = true, backgroundColor = 0xFF1F1F2C)
@Composable
private fun PreviewHoldingCardGain() {
    StockMateTheme(darkTheme = true) {
        HoldingCard(
            holding = sampleHoldings().first { it.stockCode == "FPT" },
            onTap   = {},
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Preview(name = "Holding Card — Loss", showBackground = true, backgroundColor = 0xFF1F1F2C)
@Composable
private fun PreviewHoldingCardLoss() {
    StockMateTheme(darkTheme = true) {
        HoldingCard(
            holding  = sampleHoldings().first { it.stockCode == "VNM" },
            onTap    = {},
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Preview(name = "Holding Card — Breakeven", showBackground = true, backgroundColor = 0xFF1F1F2C)
@Composable
private fun PreviewHoldingCardBreakeven() {
    StockMateTheme(darkTheme = true) {
        HoldingCard(
            holding  = sampleHoldings().first { it.stockCode == "VHM" },
            onTap    = {},
            modifier = Modifier.padding(12.dp)
        )
    }
}
