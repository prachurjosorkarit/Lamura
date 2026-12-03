package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// OLED Dark Mode Tokens
val OledBlack = Color(0xFF000000)
val DarkSurface = Color(0xFF121212)
val DarkElevated = Color(0xFF1C1C1E)
val DarkBorder = Color(0xFF262626)
val DarkTextPrimary = Color(0xFFF5F5F5)
val DarkTextSecondary = Color(0xFFA8A8A8)

// Pure White Light Mode Tokens
val PureWhite = Color(0xFFFFFFFF)
val LightSurface = Color(0xFFF5F5F5)
val LightElevated = Color(0xFFEFEFEF)
val LightBorder = Color(0xFFDBDBDB)
val LightTextPrimary = Color(0xFF000000)
val LightTextSecondary = Color(0xFF737373)

// Exact Lumora Accent Tokens
val LumoraBlue = Color(0xFF0095F6)
val LumoraHeartRed = Color(0xFFFF3040)
val LumoraGreen = Color(0xFF1CD14F)
val SeenRingGray = Color(0xFF3F3F46)

// Aurora Jewel Gradient Colors
val AuroraCyan = Color(0xFF0EA5E9)
val AuroraIndigo = Color(0xFF6366F1)
val AuroraMagenta = Color(0xFFD946EF)
val AuroraCoral = Color(0xFFFB7185)
val AuroraGoldSpark = Color(0xFFFEF08A)

val AuroraGradientColors = listOf(
    AuroraCyan,
    AuroraIndigo,
    AuroraMagenta,
    AuroraCoral,
)

val AuroraBrush = Brush.linearGradient(colors = AuroraGradientColors)
val CloseFriendsBrush = Brush.linearGradient(colors = listOf(LumoraGreen, Color(0xFF10B981)))
val LiveRingBrush = Brush.linearGradient(colors = listOf(LumoraHeartRed, AuroraMagenta, AuroraCoral))
