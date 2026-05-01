package com.stockmate.app.ui.screens.addtransaction

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stockmate.app.data.repository.TransactionType
import com.stockmate.app.ui.theme.*

// ─────────────────────────────────────────────────────────────────────────────
// Root composable
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Add Transaction screen.
 *
 * Presents a simple form with five fields:
 * stock_code | type (BUY/SELL) | quantity | price | date
 *
 * @param prefillSymbol ticker to pre-fill — empty string for a blank form
 * @param onBack        pop back to the previous screen
 * @param onSuccess     called after the transaction is saved; passes the new transaction ID
 * @param viewModel     Hilt-provided [AddTransactionViewModel]
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    prefillSymbol: String,
    onBack:        () -> Unit,
    onSuccess:     (transactionId: Long) -> Unit,
    viewModel:     AddTransactionViewModel = hiltViewModel()
) {
    // Prefill symbol when navigating here from another screen
    LaunchedEffect(prefillSymbol) {
        viewModel.prefillSymbol(prefillSymbol)
    }

    val form        by viewModel.formState.collectAsStateWithLifecycle()
    val submitState by viewModel.submitState.collectAsStateWithLifecycle()

    // Navigate away when transaction is saved
    LaunchedEffect(submitState) {
        if (submitState is SubmitState.Success) {
            onSuccess((submitState as SubmitState.Success).transactionId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text       = "Add Transaction",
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
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // ── Stock code ────────────────────────────────────────────────────
            FormSection(title = "Stock Code") {
                StockMateTextField(
                    value         = form.stockCode,
                    onValueChange = viewModel::onStockCodeChange,
                    label         = "e.g. FPT, VNM, HPG",
                    errorMessage  = form.stockCodeError,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        keyboardType   = KeyboardType.Text
                    )
                )
            }

            // ── Transaction type ──────────────────────────────────────────────
            FormSection(title = "Transaction Type") {
                TransactionTypeSelector(
                    selected  = form.type,
                    onSelect  = viewModel::onTypeChange
                )
            }

            // ── Quantity ──────────────────────────────────────────────────────
            FormSection(title = "Quantity (shares)") {
                StockMateTextField(
                    value         = form.quantityText,
                    onValueChange = viewModel::onQuantityChange,
                    label         = "e.g. 100",
                    errorMessage  = form.quantityError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            // ── Price ─────────────────────────────────────────────────────────
            FormSection(title = "Price per Share (VND)") {
                StockMateTextField(
                    value         = form.priceText,
                    onValueChange = viewModel::onPriceChange,
                    label         = "e.g. 88500",
                    errorMessage  = form.priceError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }

            // ── Date ──────────────────────────────────────────────────────────
            FormSection(title = "Date") {
                StockMateTextField(
                    value         = form.date,
                    onValueChange = viewModel::onDateChange,
                    label         = "YYYY-MM-DD",
                    errorMessage  = form.dateError,
                    trailingIcon  = {
                        Icon(
                            imageVector        = Icons.Default.CalendarMonth,
                            contentDescription = "Date",
                            tint               = NeutralGray
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
                )
            }

            // ── Submit error banner ───────────────────────────────────────────
            AnimatedVisibility(visible = submitState is SubmitState.Error) {
                if (submitState is SubmitState.Error) {
                    ErrorBanner(
                        message   = (submitState as SubmitState.Error).message,
                        onDismiss = viewModel::resetSubmitError
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // ── Submit button ─────────────────────────────────────────────────
            SubmitButton(
                isLoading         = submitState is SubmitState.Loading,
                transactionType   = form.type,
                onClick           = viewModel::submit
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Sub-composables
// ─────────────────────────────────────────────────────────────────────────────

/** Wraps a field with a section title label. */
@Composable
private fun FormSection(
    title:   String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text  = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        content()
    }
}

/** Reusable outlined text field with consistent error display. */
@Composable
private fun StockMateTextField(
    value:           String,
    onValueChange:   (String) -> Unit,
    label:           String,
    errorMessage:    String?,
    modifier:        Modifier = Modifier,
    trailingIcon:    (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value         = value,
        onValueChange = onValueChange,
        placeholder   = { Text(label, style = MaterialTheme.typography.bodyMedium) },
        isError       = errorMessage != null,
        supportingText = {
            if (errorMessage != null) {
                Text(
                    text  = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        },
        trailingIcon    = trailingIcon,
        keyboardOptions = keyboardOptions,
        singleLine      = true,
        modifier        = modifier.fillMaxWidth(),
        shape           = MaterialTheme.shapes.medium,
        colors          = OutlinedTextFieldDefaults.colors(
            focusedBorderColor   = StockPrimary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
        )
    )
}

/** BUY / SELL toggle selector. */
@Composable
private fun TransactionTypeSelector(
    selected: TransactionType,
    onSelect: (TransactionType) -> Unit
) {
    Row(
        modifier            = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TransactionType.entries.forEach { type ->
            val isSelected  = type == selected
            val buttonColor = if (type == TransactionType.BUY) ProfitGreen else LossRed
            val containerColor = if (isSelected) buttonColor
                                 else MaterialTheme.colorScheme.surfaceVariant

            Button(
                onClick  = { onSelect(type) },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor = containerColor,
                    contentColor   = if (isSelected) Color.White
                                     else MaterialTheme.colorScheme.onSurface
                ),
                shape    = MaterialTheme.shapes.medium
            ) {
                if (isSelected) {
                    Icon(
                        imageVector        = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier           = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text       = type.name,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    fontSize   = 15.sp
                )
            }
        }
    }
}

/** Red dismissible error banner shown below the form on API failure. */
@Composable
private fun ErrorBanner(
    message:   String,
    onDismiss: () -> Unit
) {
    Surface(
        color  = MaterialTheme.colorScheme.errorContainer,
        shape  = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Text(
                text     = message,
                color    = MaterialTheme.colorScheme.onErrorContainer,
                style    = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDismiss) {
                Text(
                    "Dismiss",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

/** Submit button — shows a spinner while the API call is in flight. */
@Composable
private fun SubmitButton(
    isLoading:       Boolean,
    transactionType: TransactionType,
    onClick:         () -> Unit
) {
    val label      = if (transactionType == TransactionType.BUY) "Record BUY" else "Record SELL"
    val btnColor   = if (transactionType == TransactionType.BUY) ProfitGreen  else LossRed

    Button(
        onClick  = onClick,
        enabled  = !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        colors   = ButtonDefaults.buttonColors(containerColor = btnColor),
        shape    = MaterialTheme.shapes.medium
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier  = Modifier.size(22.dp),
                color     = Color.White,
                strokeWidth = 2.5.dp
            )
            Spacer(Modifier.width(10.dp))
            Text("Saving…", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        } else {
            Text(label, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// @Preview
// ─────────────────────────────────────────────────────────────────────────────

@Preview(name = "Add Transaction — blank", showBackground = true)
@Composable
private fun PreviewAddTransactionBlank() {
    StockMateTheme {
        // Preview renders the layout without a real ViewModel
        Scaffold(
            topBar = {
                @OptIn(ExperimentalMaterial3Api::class)
                TopAppBar(title = { Text("Add Transaction", fontWeight = FontWeight.Bold) })
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                FormSection("Stock Code") {
                    StockMateTextField("FPT", {}, "e.g. FPT", null)
                }
                FormSection("Transaction Type") {
                    TransactionTypeSelector(TransactionType.BUY) {}
                }
                FormSection("Quantity (shares)") {
                    StockMateTextField("100", {}, "e.g. 100", null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                FormSection("Price per Share (VND)") {
                    StockMateTextField("88500", {}, "e.g. 88500",
                        errorMessage = "Price must be greater than zero.",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }
                SubmitButton(isLoading = false, transactionType = TransactionType.BUY) {}
            }
        }
    }
}
