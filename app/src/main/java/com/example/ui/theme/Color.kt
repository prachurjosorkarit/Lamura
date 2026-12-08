package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Flagship Deep Obsidian Dark Mode Tokens
val OledBlack = Color(0xFF07070D)
val DarkSurface = Color(0xFF10111A)
val DarkElevated = Color(0xFF181A27)
val DarkBorder = Color(0xFF24273A)
val DarkTextPrimary = Color(0xFFF6F7FB)
val DarkTextSecondary = Color(0xFF9EA4BC)

// Crisp Pearl Light Mode Tokens
val PureWhite = Color(0xFFFAFAFD)
val LightSurface = Color(0xFFFFFFFF)
val LightElevated = Color(0xFFF1F2F8)
val LightBorder = Color(0xFFE3E5F0)
val LightTextPrimary = Color(0xFF0B0C14)
val LightTextSecondary = Color(0xFF64697D)

// Signature BanglaTok Brand Accent Tokens
val BanglaTokPurple = Color(0xFFA855F7)
val BanglaTokBlue = Color(0xFF3987FF)
val LumoraBlue = Color(0xFF3987FF)
val LumoraHeartRed = Color(0xFFFE2C55)
val TikTokHotPink = Color(0xFFFE2C55)
val TikTokTeal = Color(0xFF25F4EE)
val LumoraGreen = Color(0xFF1CD14F)
val SeenRingGray = Color(0xFF3F4254)

// BanglaTok Luminous Gradient Tokens
val AuroraCyan = Color(0xFF25F4EE)
val AuroraIndigo = Color(0xFF3987FF)
val AuroraMagenta = Color(0xFFA855F7)
val AuroraCoral = Color(0xFFFE2C55)
val AuroraGoldSpark = Color(0xFFFFD166)

val AuroraGradientColors = listOf(
    AuroraCyan,
    BanglaTokBlue,
    BanglaTokPurple,
)

val BanglaTokSignatureBrush = Brush.linearGradient(
    colors = listOf(BanglaTokPurple, BanglaTokBlue),
)
val AuroraBrush = Brush.linearGradient(colors = AuroraGradientColors)
val CloseFriendsBrush = Brush.linearGradient(colors = listOf(LumoraGreen, Color(0xFF10B981)))
val LiveRingBrush = Brush.linearGradient(colors = listOf(LumoraHeartRed, BanglaTokPurple, AuroraCyan))
