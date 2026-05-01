package com.stockmate.app.ui.theme

import androidx.compose.ui.graphics.Color

// ── Brand palette ─────────────────────────────────────────────────────────────
val StockPrimary      = Color(0xFF00D4AA)    // Teal-green — main brand accent
val StockPrimaryDark  = Color(0xFF009E7F)    // Pressed / dark variant
val StockSecondary    = Color(0xFF7B61FF)    // Purple — secondary actions

// ── Semantic — profit / loss ──────────────────────────────────────────────────
val ProfitGreen       = Color(0xFF00C853)    // Vivid gain green
val LossRed           = Color(0xFFFF1744)    // Vivid loss red
val NeutralGray       = Color(0xFF9E9E9E)    // Breakeven / muted text

// ── Dark theme surfaces ───────────────────────────────────────────────────────
val DarkBackground    = Color(0xFF0D0D14)    // Page background
val DarkSurface       = Color(0xFF16161F)    // Card / bottom sheet surface
val DarkSurfaceVar    = Color(0xFF1F1F2C)    // Elevated card variant
val DarkOnBackground  = Color(0xFFF0F0FF)    // Primary text
val DarkOnSurface     = Color(0xFFD0D0E8)    // Secondary text

// ── Light theme surfaces ──────────────────────────────────────────────────────
val LightBackground   = Color(0xFFF4F6FF)
val LightSurface      = Color(0xFFFFFFFF)
val LightSurfaceVar   = Color(0xFFEEF0FF)
val LightOnBackground = Color(0xFF0D0D14)
val LightOnSurface    = Color(0xFF2A2A3D)

// ── Gradient helpers ──────────────────────────────────────────────────────────
val GradientStart     = StockPrimary
val GradientMid       = StockSecondary
val GradientEnd       = Color(0xFF4CACFF)   // Sky blue
