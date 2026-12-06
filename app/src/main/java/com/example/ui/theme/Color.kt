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

// Exact BanglaTok & TikTok Accent Tokens
val LumoraBlue = Color(0xFF0066FF)
val LumoraHeartRed = Color(0xFFFE2C55)
val TikTokHotPink = Color(0xFFFE2C55)
val TikTokTeal = Color(0xFF25F4EE)
val LumoraGreen = Color(0xFF1CD14F)
val SeenRingGray = Color(0xFF3F3F46)

// BanglaTok Brand Gradient Colors (from exact uploaded logos)
val AuroraCyan = Color(0xFF00E5FF)
val AuroraIndigo = Color(0xFF0066FF)
val AuroraMagenta = Color(0xFFFF0099)
val AuroraCoral = Color(0xFFFE2C55)
val AuroraGoldSpark = Color(0xFFFFD166)

val AuroraGradientColors = listOf(
    AuroraCyan,
    AuroraIndigo,
    AuroraMagenta,
)

val AuroraBrush = Brush.linearGradient(colors = AuroraGradientColors)
val CloseFriendsBrush = Brush.linearGradient(colors = listOf(LumoraGreen, Color(0xFF10B981)))
val LiveRingBrush = Brush.linearGradient(colors = listOf(LumoraHeartRed, AuroraMagenta, AuroraCyan))
