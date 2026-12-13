package com.example.ui.theme

import android.view.HapticFeedbackConstants
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MessengerAppTheme

val MessengerBlue = Color(0xFF0084FF)
val MessengerCyan = Color(0xFF00C6FF)
val MessengerViolet = Color(0xFF8B3DFF)
val MessengerPink = Color(0xFFFF4B8B)
val MessengerActiveGreen = Color(0xFF31A24C)
val MessengerCoral = Color(0xFFFF3B30)
val MessengerAmber = Color(0xFFFF9F0A)
val MessengerDarkBg = Color(0xFF080A12)
val MessengerAmoledBg = Color(0xFF000000)

val SoraFontFamily = FontFamily(Font(R.font.sora, FontWeight.Bold))
val OutfitFontFamily = FontFamily(Font(R.font.outfit, FontWeight.SemiBold))
val DmSansFontFamily = FontFamily(Font(R.font.dm_sans, FontWeight.Normal))
val InterFontFamily = FontFamily(Font(R.font.inter, FontWeight.Normal))
val NotoSansBengaliFontFamily = FontFamily(Font(R.font.noto_sans_bengali, FontWeight.Medium))
val JetBrainsMonoFontFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Medium))

val TabularTimeStyle = TextStyle(
    fontFamily = JetBrainsMonoFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 12.sp,
    fontFeatureSettings = "tnum",
)

@Immutable
data class MessengerExtendedColors(
    val isDark: Boolean,
    val secondaryText: Color,
    val hairlineBorder: Color,
    val glassSurface: Color,
    val liquidDockSurface: Color,
    val liquidDockHighlight: Color,
    val elevatedSheet: Color,
    val incomingBubble: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val searchPillBg: Color,
)

val LocalMessengerColors = staticCompositionLocalOf {
    MessengerExtendedColors(
        isDark = true,
        secondaryText = Color(0xFF9BA3B8),
        hairlineBorder = Color.White.copy(alpha = 0.14f),
        glassSurface = Color(0xCC141826),
        liquidDockSurface = Color(0xD9121624),
        liquidDockHighlight = Color.White.copy(alpha = 0.28f),
        elevatedSheet = Color(0xFF131724),
        incomingBubble = Color(0xFF232736),
        accentPrimary = MessengerBlue,
        accentSecondary = MessengerViolet,
        searchPillBg = Color(0xFF191D2D),
    )
}

@Immutable
data class MessengerStrings(val isBangla: Boolean = false) {
    val chats: String get() = if (isBangla) "চ্যাটস" else "Chats"
    val calls: String get() = if (isBangla) "কলস" else "Calls"
    val stories: String get() = if (isBangla) "স্টোরিজ" else "Stories"
    val people: String get() = if (isBangla) "পিপল" else "People"
    val search: String get() = if (isBangla) "খুঁজুন..." else "Search"
    val activeNow: String get() = if (isBangla) "এখন সক্রিয়" else "Active now"
    val yourNote: String get() = if (isBangla) "আপনার নোট" else "Your note"
    val newMessage: String get() = if (isBangla) "নতুন মেসেজ" else "New message"
    val newGroup: String get() = if (isBangla) "নতুন গ্রুপ" else "Create group"
    val vanishMode: String get() = if (isBangla) "ভ্যানিশ মোড" else "Vanish Mode"
    val audioCall: String get() = if (isBangla) "অডিও কল" else "Audio"
    val videoCall: String get() = if (isBangla) "ভিডিও কল" else "Video"
    val themeStudio: String get() = if (isBangla) "থিম ও ওয়ালপেপার" else "Theme & Wallpaper"
    val settings: String get() = if (isBangla) "সেটিংস" else "Settings"
    val addStory: String get() = if (isBangla) "স্টোরি যোগ করুন" else "Add to story"
    val typing: String get() = if (isBangla) "টাইপ করছে..." else "Typing..."
    val seen: String get() = if (isBangla) "দেখেছে" else "Seen"
    val aiReplies: String get() = if (isBangla) "AI স্মার্ট রিপ্লাই" else "AI Smart Replies"
    val aiTranslate: String get() = if (isBangla) "AI অনুবাদ" else "AI Translate"
}

val LocalMessengerStrings = staticCompositionLocalOf { MessengerStrings(false) }

class MessengerHapticController(
    private val enabled: Boolean,
    private val onPerform: (Int) -> Unit,
) {
    fun tap() { if (enabled) onPerform(HapticFeedbackConstants.KEYBOARD_TAP) }
    fun heavy() { if (enabled) onPerform(HapticFeedbackConstants.LONG_PRESS) }
    fun confirm() { if (enabled) onPerform(HapticFeedbackConstants.VIRTUAL_KEY) }
}

val LocalHapticsEnabled = staticCompositionLocalOf { true }

@Composable
fun rememberMessengerHaptic(): MessengerHapticController {
    val view = LocalView.current
    val enabled = LocalHapticsEnabled.current
    return remember(view, enabled) {
        MessengerHapticController(enabled) { code -> view.performHapticFeedback(code) }
    }
}

fun parseHexColorSafe(hex: String, fallback: Color = MessengerBlue): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrElse { fallback }

private fun buildTypography(isBangla: Boolean): Typography {
    val display = if (isBangla) NotoSansBengaliFontFamily else SoraFontFamily
    val body = if (isBangla) NotoSansBengaliFontFamily else DmSansFontFamily
    return Typography(
        headlineMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 26.sp, letterSpacing = (-0.4).sp),
        titleLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 21.sp, letterSpacing = (-0.2).sp),
        titleMedium = TextStyle(fontFamily = OutfitFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
        titleSmall = TextStyle(fontFamily = OutfitFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
        bodyLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 15.sp),
        bodyMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 14.sp),
        bodySmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 12.sp),
        labelLarge = TextStyle(fontFamily = OutfitFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
        labelMedium = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp),
        labelSmall = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp),
    )
}

private data class MessengerPalette(
    val primary: Color,
    val secondary: Color,
    val bg: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val incomingBubble: Color,
    val searchPill: Color,
)

@Composable
fun PSMessengerTheme(
    appTheme: MessengerAppTheme = MessengerAppTheme.MESSENGER_DARK,
    isBangla: Boolean = false,
    hapticsEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val isDark = appTheme.isDark
    val p = when (appTheme) {
        MessengerAppTheme.MESSENGER_DARK -> MessengerPalette(
            primary = MessengerBlue,
            secondary = MessengerViolet,
            bg = MessengerDarkBg,
            surface = Color(0xFF121521),
            surfaceVariant = Color(0xFF1B1F30),
            incomingBubble = Color(0xFF23283B),
            searchPill = Color(0xFF181C2B),
        )
        MessengerAppTheme.AMOLED_BLACK -> MessengerPalette(
            primary = MessengerBlue,
            secondary = MessengerCyan,
            bg = MessengerAmoledBg,
            surface = Color(0xFF0A0B10),
            surfaceVariant = Color(0xFF14161F),
            incomingBubble = Color(0xFF1C1F2B),
            searchPill = Color(0xFF12141C),
        )
        MessengerAppTheme.MESSENGER_LIGHT -> MessengerPalette(
            primary = MessengerBlue,
            secondary = MessengerViolet,
            bg = Color(0xFFF6F7FB),
            surface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFECEFF6),
            incomingBubble = Color(0xFFE9ECF4),
            searchPill = Color(0xFFEAEFF7),
        )
        MessengerAppTheme.MIDNIGHT_VIOLET -> MessengerPalette(
            primary = MessengerViolet,
            secondary = MessengerPink,
            bg = Color(0xFF0C0818),
            surface = Color(0xFF171029),
            surfaceVariant = Color(0xFF23193D),
            incomingBubble = Color(0xFF281E42),
            searchPill = Color(0xFF1F1636),
        )
        MessengerAppTheme.EMERALD_CHAT -> MessengerPalette(
            primary = Color(0xFF10B981),
            secondary = MessengerCyan,
            bg = Color(0xFF061210),
            surface = Color(0xFF0E1F1C),
            surfaceVariant = Color(0xFF162E2A),
            incomingBubble = Color(0xFF1B3631),
            searchPill = Color(0xFF132925),
        )
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = p.primary,
            secondary = p.secondary,
            tertiary = MessengerPink,
            background = p.bg,
            surface = p.surface,
            surfaceVariant = p.surfaceVariant,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = Color(0xFFF5F7FF),
            onSurface = Color(0xFFF5F7FF),
            onSurfaceVariant = Color(0xFFA7B0C6),
        )
    } else {
        lightColorScheme(
            primary = p.primary,
            secondary = p.secondary,
            tertiary = MessengerPink,
            background = p.bg,
            surface = p.surface,
            surfaceVariant = p.surfaceVariant,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = Color(0xFF0B0E17),
            onSurface = Color(0xFF0B0E17),
            onSurfaceVariant = Color(0xFF5A637A),
        )
    }

    val ext = MessengerExtendedColors(
        isDark = isDark,
        secondaryText = if (isDark) Color(0xFF98A2BA) else Color(0xFF636C82),
        hairlineBorder = if (isDark) Color.White.copy(alpha = 0.13f) else Color(0xFF0B0E17).copy(alpha = 0.08f),
        glassSurface = if (isDark) p.surface.copy(alpha = 0.80f) else Color.White.copy(alpha = 0.84f),
        liquidDockSurface = if (isDark) Color(0xD6121626) else Color(0xE0FFFFFF),
        liquidDockHighlight = if (isDark) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.95f),
        elevatedSheet = p.surface,
        incomingBubble = p.incomingBubble,
        accentPrimary = p.primary,
        accentSecondary = p.secondary,
        searchPillBg = p.searchPill,
    )

    CompositionLocalProvider(
        LocalMessengerColors provides ext,
        LocalMessengerStrings provides MessengerStrings(isBangla),
        LocalHapticsEnabled provides hapticsEnabled,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildTypography(isBangla),
            content = content,
        )
    }
}
