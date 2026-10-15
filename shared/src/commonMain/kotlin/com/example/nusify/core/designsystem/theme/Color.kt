package com.example.nusify.core.designsystem.theme

import androidx.compose.ui.graphics.Color

// ---------------------------------------------------------------------------
// Primitive Palette Tokens (Internal to Design System)
// ---------------------------------------------------------------------------
internal val BrandNavy = Color(0xFF2D5D83)
internal val BrandCyan = Color(0xFF25C5DF)
internal val BrandLightBlue = Color(0xFF4F9BD9)
internal val NeutralSlate = Color(0xFF8B888E)
internal val NeutralWhite = Color(0xFFFFFFFF)
internal val StatusRed = Color(0xFFEF4444)

// ---------------------------------------------------------------------------
// Light Color Scheme Tokens
// Primary: Navy (Update / Submit)
// Secondary: Cyan (Add / Create)
// ---------------------------------------------------------------------------
val LightPrimary = BrandNavy
val LightOnPrimary = NeutralWhite
val LightPrimaryContainer = Color(0xFFE4F1FA)
val LightOnPrimaryContainer = Color(0xFF173D5B)

val LightSecondary = BrandCyan
val LightOnSecondary = Color(0xFF12364D)
val LightSecondaryContainer = Color(0xFFDDF7FA)
val LightOnSecondaryContainer = Color(0xFF164457)

val LightBackground = Color(0xFFF8FAFC)
val LightSurface = NeutralWhite
val LightOnSurface = Color(0xFF102F45)
val LightSurfaceVariant = Color(0xFFF0F5F8)
val LightOnSurfaceVariant = Color(0xFF536A7A)
val LightOutline = NeutralSlate

// ---------------------------------------------------------------------------
// Dark Color Scheme Tokens
// Primary: Light Blue (Update / Submit)
// Secondary: Cyan (Add / Create)
// ---------------------------------------------------------------------------
val DarkPrimary = BrandLightBlue
val DarkOnPrimary = Color(0xFF102F45)
val DarkPrimaryContainer = Color(0xFF214A68)
val DarkOnPrimaryContainer = Color(0xFFD4EBF8)

val DarkSecondary = BrandCyan
val DarkOnSecondary = Color(0xFF103A4A)
val DarkSecondaryContainer = Color(0xFF174E5A)
val DarkOnSecondaryContainer = Color(0xFFC5F7FB)

val DarkBackground = Color(0xFF0A0F1D)
val DarkSurface = Color(0xFF111827)
val DarkOnSurface = Color(0xFFF8FAFC)
val DarkSurfaceVariant = Color(0xFF1E293B)
val DarkOnSurfaceVariant = Color(0xFF94A3B8)
val DarkOutline = Color(0xFF334155)

// ---------------------------------------------------------------------------
// Status / Feedback Tokens
// Error / Destructive: Red (Delete / Destructive actions)
// ---------------------------------------------------------------------------
val ErrorRed = StatusRed
val ErrorContainer = Color(0xFFFEE2E2)
val OnErrorContainer = Color(0xFF7F1D1D)
