package com.stockmate.app.ui.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
// Root composable
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Dashboard / Home screen.
 *
 * Shows:
 * - Total asset value hero card with gradient background
 * - Total profit/loss and daily profit summary cards
 * - 7-day portfolio value sparkline chart
 * - Today's top movers from the user's holdings
 *
 * @param onStockClick navigate to StockDetailScreen for a tapped mover
 * @param viewModel    Hilt-provided [DashboardViewModel]
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onStockClick: (symbol: String) -> Unit = {},
    viewModel:    DashboardViewModel = hiltViewModel()
) {
    val uiState      by viewModel.uiState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val pullState     = rememberPullToRefreshState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text       = "Dashboard",
                        fontWeight = FontWeight.Bold,
                        fontSize   = 20.sp
                    )
                },
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(
                            imageVector        = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint               = StockPrimary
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
        PullToRefreshBox(
            state        = pullState,
            isRefreshing = isRefreshing,
            onRefresh    = viewModel::refresh,
            modifier     = Modifier.padding(padding)
        ) {
            when (val s = uiState) {
                is DashboardUiState.Loading -> DashboardSkeleton()
                is DashboardUiState.Error   -> DashboardError(s.message, viewModel::retry)
                is DashboardUiState.Success -> DashboardContent(
                    data         = s.data,
                    onStockClick = onStockClick
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Dashboard content — scrollable column of cards
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DashboardContent(
    data:         DashboardData,
    onStockClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ── Hero card — total asset ───────────────────────────────────────────
        TotalAssetCard(
            totalAsset    = data.totalAsset,
            totalProfit   = data.totalProfit,
            totalProfitPct = data.totalProfitPct,
            isGain        = data.isGain
        )

        // ── Daily P&L card ────────────────────────────────────────────────────
        DailyProfitCard(
            dailyProfit = data.dailyProfit,
            isDailyGain = data.isDailyGain
        )

        // ── Sparkline chart card ──────────────────────────────────────────────
        ChartCard(chartPoints = data.chartPoints, isGain = data.isGain)

        // ── Top movers ────────────────────────────────────────────────────────
        if (data.topMovers.isNotEmpty()) {
            TopMoversCard(movers = data.topMovers, onStockClick = onStockClick)
        }

        Spacer(Modifier.height(24.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Hero card — Total asset + overall P&L
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TotalAssetCard(
    totalAsset:    BigDecimal,
    totalProfit:   BigDecimal,
    totalProfitPct: BigDecimal,
    isGain:        Boolean
) {
    val gainColor      = if (isGain) ProfitGreen else LossRed
    val profitSign     = if (totalProfit >= BigDecimal.ZERO) "+" else ""

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1A1A2E),
                            Color(0xFF16213E),
                            Color(0xFF0F3460)
                        )
                    )
                )
                .padding(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Label
                Text(
                    text  = "Total Assets",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.6f)
                )

                // Big total asset number
                Text(
                    text       = formatVnd(totalAsset),
                    fontSize   = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color      = Color.White,
                    letterSpacing = (-0.5).sp
                )

                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                // P&L row
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text  = "Total P&L",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                        Text(
                            text       = "$profitSign${formatVnd(totalProfit)}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize   = 15.sp,
                            color      = gainColor
                        )
                    }

                    // Percent badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(gainColor.copy(alpha = 0.2f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isGain) Icons.AutoMirrored.Filled.TrendingUp
                                              else Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = gainColor
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text       = "${if (isGain) "+" else ""}$totalProfitPct%",
                                color      = gainColor,
                                fontWeight = FontWeight.Bold,
                                fontSize   = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Daily P&L card
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DailyProfitCard(
    dailyProfit: BigDecimal,
    isDailyGain: Boolean
) {
    val gainColor  = if (isDailyGain) ProfitGreen else LossRed
    val profitSign = if (dailyProfit >= BigDecimal.ZERO) "+" else ""

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = MaterialTheme.shapes.large,
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            // Left side label
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text  = "Today's Change",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                )
                Text(
                    text       = "$profitSign${formatVnd(dailyProfit)}",
                    fontWeight = FontWeight.Bold,
                    fontSize   = 20.sp,
                    color      = gainColor
                )
            }

            // Right side icon circle
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(gainColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isDailyGain) Icons.AutoMirrored.Filled.TrendingUp
                                  else Icons.AutoMirrored.Filled.TrendingDown,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                    tint = gainColor
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Sparkline chart card
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ChartCard(
    chartPoints: List<ChartPoint>,
    isGain:      Boolean
) {
    val lineColor = if (isGain) ProfitGreen else LossRed

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = MaterialTheme.shapes.large,
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text       = "7-Day Portfolio Value",
                fontWeight = FontWeight.SemiBold,
                fontSize   = 15.sp,
                color      = MaterialTheme.colorScheme.onSurface
            )

            // ── Sparkline drawn with Canvas ───────────────────────────────────
            Sparkline(
                points    = chartPoints.map { it.value.toDouble() },
                lineColor = lineColor,
                modifier  = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            )

            // ── X-axis labels ─────────────────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                chartPoints.forEach { point ->
                    Text(
                        text  = point.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }
}

/** Lightweight Canvas sparkline — no external chart library needed. */
@Composable
private fun Sparkline(
    points:    List<Double>,
    lineColor: Color,
    modifier:  Modifier = Modifier
) {
    if (points.size < 2) return

    Canvas(modifier = modifier) {
        val minY  = points.min()
        val maxY  = points.max()
        val range = (maxY - minY).coerceAtLeast(1.0)
        val w     = size.width
        val h     = size.height
        val step  = w / (points.size - 1)

        // Build path
        val path = Path()
        val fillPath = Path()

        points.forEachIndexed { i, value ->
            val x = i * step
            val y = h - ((value - minY) / range * h).toFloat()
            if (i == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                // Smooth cubic bezier between points
                val prevX = (i - 1) * step
                val prevY = h - ((points[i - 1] - minY) / range * h).toFloat()
                val cx    = (prevX + x) / 2
                path.cubicTo(cx, prevY, cx, y, x, y)
                fillPath.cubicTo(cx, prevY, cx, y, x, y)
            }
        }

        // Fill gradient under the line
        fillPath.lineTo(w, h)
        fillPath.close()
        drawPath(
            path  = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.3f), Color.Transparent)
            )
        )

        // Draw line
        drawPath(
            path  = path,
            color = lineColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )

        // Draw last point dot
        val lastX = (points.size - 1) * step
        val lastY = h - ((points.last() - minY) / range * h).toFloat()
        drawCircle(
            color  = lineColor,
            radius = 5.dp.toPx(),
            center = Offset(lastX, lastY)
        )
        drawCircle(
            color  = Color.White,
            radius = 2.5.dp.toPx(),
            center = Offset(lastX, lastY)
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Top movers card
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TopMoversCard(
    movers:       List<TopMover>,
    onStockClick: (String) -> Unit
) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = MaterialTheme.shapes.large,
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier            = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Text(
                text       = "Today's Movers",
                fontWeight = FontWeight.SemiBold,
                fontSize   = 15.sp,
                color      = MaterialTheme.colorScheme.onSurface,
                modifier   = Modifier.padding(bottom = 12.dp)
            )

            movers.forEachIndexed { index, mover ->
                MoverRow(mover = mover, onClick = { onStockClick(mover.symbol) })
                if (index < movers.lastIndex) {
                    HorizontalDivider(
                        color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MoverRow(mover: TopMover, onClick: () -> Unit) {
    val gainColor  = if (mover.isGain) ProfitGreen else LossRed
    val changeSign = if (mover.changePercent >= 0) "+" else ""

    Surface(
        onClick = onClick,
        color   = Color.Transparent
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Symbol avatar
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = mover.symbol.take(2),
                    fontWeight = FontWeight.Bold,
                    fontSize   = 12.sp,
                    color      = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.width(12.dp))

            // Name
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = mover.symbol,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 14.sp,
                    color      = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text  = mover.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            // Change pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(gainColor.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text       = "$changeSign${"%.2f".format(mover.changePercent)}%",
                    color      = gainColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 13.sp
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Loading skeleton
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DashboardSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SkeletonBox(Modifier.fillMaxWidth().height(180.dp), radius = 20.dp)
        SkeletonBox(Modifier.fillMaxWidth().height(80.dp))
        SkeletonBox(Modifier.fillMaxWidth().height(160.dp))
        SkeletonBox(Modifier.fillMaxWidth().height(160.dp))
    }
}

@Composable
private fun SkeletonBox(
    modifier: Modifier = Modifier,
    radius:   androidx.compose.ui.unit.Dp = 12.dp
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(radius))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Error state
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DashboardError(message: String, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier            = Modifier.padding(32.dp)
        ) {
            Text("⚠️", fontSize = 40.sp)
            Text(
                text      = message,
                style     = MaterialTheme.typography.bodyMedium,
                color     = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRetry,
                colors  = ButtonDefaults.buttonColors(containerColor = StockPrimary)
            ) {
                Text("Retry", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Formatting helper
// ─────────────────────────────────────────────────────────────────────────────

private val vndNumberFormat = NumberFormat.getNumberInstance(Locale("vi", "VN")).apply {
    maximumFractionDigits = 0
}

private fun formatVnd(value: BigDecimal): String = "${vndNumberFormat.format(value)} ₫"

// ─────────────────────────────────────────────────────────────────────────────
// Previews
// ─────────────────────────────────────────────────────────────────────────────

private fun previewData() = DashboardData(
    totalAsset      = BigDecimal("1245600000"),
    totalProfit     = BigDecimal("145600000"),
    totalProfitPct  = BigDecimal("13.24"),
    dailyProfit     = BigDecimal("12350000"),
    isGain          = true,
    isDailyGain     = true,
    chartPoints     = listOf(
        ChartPoint("Mon", BigDecimal("1185000000")),
        ChartPoint("Tue", BigDecimal("1195000000")),
        ChartPoint("Wed", BigDecimal("1210000000")),
        ChartPoint("Thu", BigDecimal("1200000000")),
        ChartPoint("Fri", BigDecimal("1220000000")),
        ChartPoint("Sat", BigDecimal("1233000000")),
        ChartPoint("Sun", BigDecimal("1245600000"))
    ),
    topMovers       = listOf(
        TopMover("FPT", "FPT Corporation",  +8.71),
        TopMover("TCB", "Techcombank",       +5.23),
        TopMover("VNM", "Vinamilk",          -4.12)
    )
)

@Preview(name = "Dashboard — success", showBackground = true, showSystemUi = true)
@Composable
private fun PreviewDashboard() {
    StockMateTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            DashboardContent(data = previewData(), onStockClick = {})
        }
    }
}

@Preview(name = "Dashboard — skeleton", showBackground = true)
@Composable
private fun PreviewSkeleton() {
    StockMateTheme { DashboardSkeleton() }
}
