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
import com.example.data.AppAccentTheme

val TikTokHotPink = Color(0xFFFF2D78)
val AuroraCyan = Color(0xFF00E5FF)
val BanglaTokPurple = Color(0xFF7C3AED)
val BanglaTokBlue = Color(0xFF2563EB)
val LumoraGreen = Color(0xFF10B981)
val RoseGoldAccent = Color(0xFFF472B6)
val AmberGold = Color(0xFFF59E0B)
val ObsidianBg = Color(0xFF080811)
val AmoledBlack = Color(0xFF000000)

val SoraFontFamily = FontFamily(Font(R.font.sora, FontWeight.Bold))
val OutfitFontFamily = FontFamily(Font(R.font.outfit, FontWeight.SemiBold))
val DmSansFontFamily = FontFamily(Font(R.font.dm_sans, FontWeight.Normal))
val InterFontFamily = FontFamily(Font(R.font.inter, FontWeight.Normal))
val NotoSansBengaliFontFamily = FontFamily(Font(R.font.noto_sans_bengali, FontWeight.Medium))
val JetBrainsMonoFontFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Medium))

val TabularCounterStyle = TextStyle(
    fontFamily = JetBrainsMonoFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 13.sp,
    fontFeatureSettings = "tnum",
)

@Immutable
data class LumoraExtendedColors(
    val isDark: Boolean,
    val secondaryText: Color,
    val hairlineBorder: Color,
    val elevatedSheet: Color,
    val glassSurface: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
)

val LocalLumoraColors = staticCompositionLocalOf {
    LumoraExtendedColors(
        isDark = true,
        secondaryText = Color(0xFFA0A7BD),
        hairlineBorder = Color(0xFF252A3F),
        elevatedSheet = Color(0xFF121426),
        glassSurface = Color(0xCC111324),
        accentPrimary = TikTokHotPink,
        accentSecondary = AuroraCyan,
    )
}

@Immutable
data class BanglaTokStrings(
    val isBangla: Boolean = false,
) {
    val home: String get() = if (isBangla) "হোম" else "Home"
    val explore: String get() = if (isBangla) "এক্সপ্লোর" else "Explore"
    val create: String get() = if (isBangla) "ক্রিয়েট" else "Create"
    val inbox: String get() = if (isBangla) "ইনবক্স" else "Inbox"
    val profile: String get() = if (isBangla) "প্রোফাইল" else "Profile"
    val forYou: String get() = if (isBangla) "ফর ইউ" else "For You"
    val following: String get() = if (isBangla) "ফলোয়িং" else "Following"
    val friends: String get() = if (isBangla) "ফ্রেন্ডস" else "Friends"
    val cleanMode: String get() = if (isBangla) "ক্লিন মোড" else "Clean Mode"
    val comments: String get() = if (isBangla) "কমেন্টস" else "Comments"
    val translateAi: String get() = if (isBangla) "AI অনুবাদ" else "AI Translate"
    val useSound: String get() = if (isBangla) "এই সাউন্ড ব্যবহার করুন" else "Use This Sound"
    val saveCollection: String get() = if (isBangla) "কালেকশনে সেভ করুন" else "Save to Collection"
    val vanishMode: String get() = if (isBangla) "ভ্যানিশ মোড" else "Vanish Mode"
    val aiCaptionBtn: String get() = if (isBangla) "AI ক্যাপশন ও হ্যাশট্যাগ" else "AI Caption & Hashtags"
    val saveDraft: String get() = if (isBangla) "ড্রাফট সেভ" else "Save Draft"
    val publishNow: String get() = if (isBangla) "পোস্ট করুন" else "Publish Now"
    val settings: String get() = if (isBangla) "সেটিংস ও থিম" else "Settings & Theme"
    val challenges: String get() = if (isBangla) "সাপ্তাহিক চ্যালেঞ্জ" else "Weekly Challenges"
    val leaderboard: String get() = if (isBangla) "টপ ক্রিয়েটর লিডারবোর্ড" else "Creator Leaderboard"
    val sounds: String get() = if (isBangla) "ট্রেন্ডিং সাউন্ডস" else "Trending Sounds"
    val moodNote: String get() = if (isBangla) "২৪ ঘণ্টা মুড নোট" else "24h Mood Note"
    val voiceBio: String get() = if (isBangla) "ভয়েস বায়ো" else "Voice Bio"
    val highlights: String get() = if (isBangla) "হাইলাইটস" else "Highlights"
    val watchHistory: String get() = if (isBangla) "ওয়াচ হিস্ট্রি" else "Watch History"
    val drafts: String get() = if (isBangla) "ড্রাফটস" else "Drafts"
    val collections: String get() = if (isBangla) "কালেকশনস" else "Collections"
}

val LocalAppStrings = staticCompositionLocalOf { BanglaTokStrings(false) }

class BanglaTokHapticController(
    private val enabled: Boolean,
    private val onPerform: (Int) -> Unit,
) {
    fun tap() {
        if (enabled) onPerform(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    fun doubleTap() {
        if (enabled) onPerform(HapticFeedbackConstants.LONG_PRESS)
    }

    fun success() {
        if (enabled) onPerform(HapticFeedbackConstants.VIRTUAL_KEY)
    }
}

val LocalHapticsEnabled = staticCompositionLocalOf { true }

@Composable
fun rememberBanglaTokHaptic(): BanglaTokHapticController {
    val view = LocalView.current
    val enabled = LocalHapticsEnabled.current
    return remember(view, enabled) {
        BanglaTokHapticController(enabled) { code ->
            view.performHapticFeedback(code)
        }
    }
}

fun parseHexColorSafe(hex: String, fallback: Color = TikTokHotPink): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrElse { fallback }
}

private fun buildTypography(isBangla: Boolean): Typography {
    val displayFamily = if (isBangla) NotoSansBengaliFontFamily else SoraFontFamily
    val bodyFamily = if (isBangla) NotoSansBengaliFontFamily else DmSansFontFamily
    return Typography(
        headlineMedium = TextStyle(fontFamily = displayFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp),
        titleLarge = TextStyle(fontFamily = displayFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp),
        titleMedium = TextStyle(fontFamily = OutfitFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
        titleSmall = TextStyle(fontFamily = OutfitFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
        bodyLarge = TextStyle(fontFamily = bodyFamily, fontWeight = FontWeight.Normal, fontSize = 15.sp),
        bodyMedium = TextStyle(fontFamily = bodyFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp),
        bodySmall = TextStyle(fontFamily = bodyFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp),
        labelLarge = TextStyle(fontFamily = OutfitFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
        labelMedium = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp),
        labelSmall = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp),
    )
}

private data class ThemePalette(
    val accentPrimary: Color,
    val accentSecondary: Color,
    val bgColor: Color,
    val surfaceColor: Color,
    val surfaceVariant: Color,
    val sheetColor: Color,
)

@Composable
fun BanglaTokTheme(
    accentTheme: AppAccentTheme = AppAccentTheme.MIDNIGHT_NEON,
    isBangla: Boolean = false,
    hapticsEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val isDark = accentTheme.isDarkDefault
    val palette = when (accentTheme) {
        AppAccentTheme.MIDNIGHT_NEON -> ThemePalette(
            TikTokHotPink,
            AuroraCyan,
            ObsidianBg,
            Color(0xFF111322),
            Color(0xFF1A1D33),
            Color(0xFF121426),
        )
        AppAccentTheme.AMOLED_BLACK -> ThemePalette(
            AuroraCyan,
            TikTokHotPink,
            AmoledBlack,
            Color(0xFF0A0A0F),
            Color(0xFF14141D),
            Color(0xFF0B0B12),
        )
        AppAccentTheme.ROYAL_EMERALD -> ThemePalette(
            LumoraGreen,
            AuroraCyan,
            Color(0xFF061311),
            Color(0xFF0D201D),
            Color(0xFF15302B),
            Color(0xFF0C1C19),
        )
        AppAccentTheme.ROSE_GOLD -> ThemePalette(
            RoseGoldAccent,
            AmberGold,
            Color(0xFF140B14),
            Color(0xFF211321),
            Color(0xFF2E1B2E),
            Color(0xFF1C101C),
        )
        AppAccentTheme.CLEAN_DAYLIGHT -> ThemePalette(
            TikTokHotPink,
            BanglaTokBlue,
            Color(0xFFF6F7FB),
            Color(0xFFFFFFFF),
            Color(0xFFECEEF6),
            Color(0xFFFFFFFF),
        )
    }
    val accentPrimary = palette.accentPrimary
    val accentSecondary = palette.accentSecondary
    val bgColor = palette.bgColor
    val surfaceColor = palette.surfaceColor
    val surfaceVariant = palette.surfaceVariant
    val sheetColor = palette.sheetColor

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accentPrimary,
            secondary = accentSecondary,
            tertiary = BanglaTokPurple,
            background = bgColor,
            surface = surfaceColor,
            surfaceVariant = surfaceVariant,
            onPrimary = Color.White,
            onSecondary = Color(0xFF050811),
            onBackground = Color(0xFFF4F6FF),
            onSurface = Color(0xFFF4F6FF),
            onSurfaceVariant = Color(0xFFB4BCD3),
        )
    } else {
        lightColorScheme(
            primary = accentPrimary,
            secondary = accentSecondary,
            tertiary = BanglaTokPurple,
            background = bgColor,
            surface = surfaceColor,
            surfaceVariant = surfaceVariant,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = Color(0xFF101324),
            onSurface = Color(0xFF101324),
            onSurfaceVariant = Color(0xFF545B75),
        )
    }

    val ext = LumoraExtendedColors(
        isDark = isDark,
        secondaryText = if (isDark) Color(0xFFA0A7BD) else Color(0xFF5A627A),
        hairlineBorder = if (isDark) Color.White.copy(alpha = 0.12f) else Color(0xFF101324).copy(alpha = 0.10f),
        elevatedSheet = sheetColor,
        glassSurface = if (isDark) surfaceColor.copy(alpha = 0.84f) else Color.White.copy(alpha = 0.90f),
        accentPrimary = accentPrimary,
        accentSecondary = accentSecondary,
    )

    CompositionLocalProvider(
        LocalLumoraColors provides ext,
        LocalAppStrings provides BanglaTokStrings(isBangla),
        LocalHapticsEnabled provides hapticsEnabled,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildTypography(isBangla),
            content = content,
        )
    }
}
