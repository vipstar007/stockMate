package com.stockmate.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stockmate.app.ui.theme.StockPrimary

// ─────────────────────────────────────────────────────────────────────────────
// Loading indicator
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Centered circular progress indicator.
 * Use in place of any screen content while data is being fetched.
 */
@Composable
fun FullScreenLoading(modifier: Modifier = Modifier) {
    Box(
        modifier         = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = StockPrimary)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Error view
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Centered error state with an optional icon, message, and retry button.
 *
 * @param message   Human-readable error text shown to the user.
 * @param onRetry   Called when the user taps "Try Again". Pass `null` to hide the button.
 * @param icon      Leading emoji or icon path (defaults to ⚠️ text).
 */
@Composable
fun FullScreenError(
    message:  String,
    onRetry:  (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier              = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment   = Alignment.CenterHorizontally,
        verticalArrangement   = Arrangement.Center
    ) {
        Text(text = "⚠️", fontSize = 44.sp)

        Spacer(Modifier.height(16.dp))

        Text(
            text      = message,
            style     = MaterialTheme.typography.bodyLarge,
            color     = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )

        if (onRetry != null) {
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onRetry,
                colors  = ButtonDefaults.buttonColors(containerColor = StockPrimary),
                shape   = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text       = "Try Again",
                    color      = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Empty state
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Generic empty-state placeholder with icon, title, and subtitle.
 *
 * @param icon      Material icon to display.
 * @param title     Primary message, e.g. "No transactions yet".
 * @param subtitle  Optional secondary line with instructions.
 * @param action    Optional call-to-action composable below the subtitle.
 */
@Composable
fun EmptyState(
    icon:     ImageVector,
    title:    String,
    subtitle: String?   = null,
    modifier: Modifier  = Modifier,
    action:   (@Composable () -> Unit)? = null
) {
    Column(
        modifier              = modifier
            .fillMaxSize()
            .padding(40.dp),
        horizontalAlignment   = Alignment.CenterHorizontally,
        verticalArrangement   = Arrangement.Center
    ) {
        Icon(
            imageVector        = icon,
            contentDescription = null,
            modifier           = Modifier.size(64.dp),
            tint               = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text       = title,
            style      = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign  = TextAlign.Center,
            color      = MaterialTheme.colorScheme.onSurface
        )

        if (subtitle != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text      = subtitle,
                style     = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color     = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }

        if (action != null) {
            Spacer(Modifier.height(24.dp))
            action()
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Network error — specialised for offline scenarios
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Shows a Wi-Fi Off icon and a "No internet connection" message.
 * Convenience wrapper around [EmptyState].
 */
@Composable
fun NetworkErrorState(
    onRetry:  () -> Unit,
    modifier: Modifier = Modifier
) {
    EmptyState(
        icon     = Icons.Default.WifiOff,
        title    = "No internet connection",
        subtitle = "Check your connection and tap Retry.",
        modifier = modifier,
        action   = {
            Button(
                onClick = onRetry,
                colors  = ButtonDefaults.buttonColors(containerColor = StockPrimary),
                shape   = RoundedCornerShape(10.dp)
            ) {
                Text("Retry", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
