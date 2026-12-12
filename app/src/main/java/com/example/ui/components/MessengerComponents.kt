package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.BanglaTokBlue
import com.example.ui.theme.BanglaTokPurple
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.RoseGoldAccent
import com.example.ui.theme.TikTokHotPink

enum class MessengerChatTheme(
    val id: String,
    val label: String,
    val accent: Color,
    val outgoingBrush: Brush,
    private val darkBackdropColors: List<Color>,
    private val lightBackdropColors: List<Color>,
) {
    BANGLATOK_NEON(
        id = "BanglaTok Neon",
        label = "BanglaTok Neon",
        accent = TikTokHotPink,
        outgoingBrush = Brush.linearGradient(listOf(TikTokHotPink, BanglaTokPurple)),
        darkBackdropColors = listOf(Color(0xFF190C2E), Color(0xFF080811)),
        lightBackdropColors = listOf(Color(0xFFFDF2F8), Color(0xFFF5F3FF)),
    ),
    DHAKA_OCEAN(
        id = "Dhaka Ocean",
        label = "Dhaka Ocean",
        accent = AuroraCyan,
        outgoingBrush = Brush.linearGradient(listOf(BanglaTokBlue, AuroraCyan)),
        darkBackdropColors = listOf(Color(0xFF071B2F), Color(0xFF060B16)),
        lightBackdropColors = listOf(Color(0xFFECFEFF), Color(0xFFEFF6FF)),
    ),
    ROYAL_EMERALD(
        id = "Royal Emerald",
        label = "Royal Emerald",
        accent = LumoraGreen,
        outgoingBrush = Brush.linearGradient(listOf(Color(0xFF059669), LumoraGreen)),
        darkBackdropColors = listOf(Color(0xFF07211B), Color(0xFF060E0D)),
        lightBackdropColors = listOf(Color(0xFFECFDF5), Color(0xFFF0FDF4)),
    ),
    SUNSET_GOLD(
        id = "Sunset Gold",
        label = "Sunset Gold",
        accent = AmberGold,
        outgoingBrush = Brush.linearGradient(listOf(Color(0xFFEA580C), AmberGold)),
        darkBackdropColors = listOf(Color(0xFF281308), Color(0xFF0E0907)),
        lightBackdropColors = listOf(Color(0xFFFFF7ED), Color(0xFFFFFBEB)),
    ),
    ROSE_VELVET(
        id = "Rose Velvet",
        label = "Rose Velvet",
        accent = RoseGoldAccent,
        outgoingBrush = Brush.linearGradient(listOf(Color(0xFFBE185D), RoseGoldAccent)),
        darkBackdropColors = listOf(Color(0xFF280C1F), Color(0xFF0D070F)),
        lightBackdropColors = listOf(Color(0xFFFFF1F2), Color(0xFFFDF2F8)),
    );

    fun chatBackdropBrush(isDark: Boolean): Brush =
        Brush.verticalGradient(if (isDark) darkBackdropColors else lightBackdropColors)
}

fun formatCompactCount(count: Long): String = when {
    count >= 1_000_000L -> String.format("%.1fM", count / 1_000_000.0)
    count >= 1_000L -> String.format("%.1fK", count / 1_000.0)
    else -> count.toString()
}

fun resolveMessengerTheme(name: String): MessengerChatTheme {
    return MessengerChatTheme.entries.firstOrNull {
        it.id.equals(name, ignoreCase = true) || it.label.equals(name, ignoreCase = true)
    } ?: MessengerChatTheme.BANGLATOK_NEON
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessengerChatInfoSheet(
    chat: ChatThread,
    peerName: String,
    peerAvatar: String,
    messages: List<ChatMessage>,
    currentUid: String,
    onDismiss: () -> Unit,
    onOpenChatStudio: () -> Unit,
    onToggleVanishMode: () -> Unit,
    onJumpToMessage: (ChatMessage) -> Unit,
) {
    val ext = LocalLumoraColors.current
    val strings = LocalAppStrings.current
    val starredMessages = messages.filter { currentUid in it.starredByUids }
    val mediaCount = messages.count { it.mediaType == "PHOTO" || it.mediaData.isNotBlank() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ext.elevatedSheet,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RotatingNeonAvatar(name = peerName, avatarData = peerAvatar, size = 56.dp, hasActiveStory = true)
                Column(modifier = Modifier.weight(1f)) {
                    Text(peerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Text(
                        text = if (chat.customWallpaperData.isNotBlank()) {
                            if (strings.isBangla) "কাস্টম গ্যালারি ওয়ালপেপার সিঙ্কড ✨" else "Synced Custom Gallery Wallpaper ✨"
                        } else {
                            chat.themeName
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryText,
                    )
                }
                ChatStreakPill(streakDays = chat.streakDays)
            }

            // Custom Gallery Wallpaper & Studio Launch Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BanglaTokPurple.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onDismiss()
                        onOpenChatStudio()
                    }
                    .testTag("open_chat_studio_from_info"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(TikTokHotPink, BanglaTokPurple, AuroraCyan))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (strings.isBangla) "কাস্টম গ্যালারি ওয়ালপেপার ও থিম স্টুডিও" else "Custom Gallery Wallpaper & Studio",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (strings.isBangla) {
                                "ফটো আপলোড, অটো বাবল কালার, ব্লার ও গ্লাস স্টাইল"
                            } else {
                                "Photo upload, auto bubble colors, blur & glass styles"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                        )
                    }
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AuroraCyan)
                }
            }

            // v4.0 Vanish Mode Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(0.8.dp, ext.hairlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.VisibilityOff, contentDescription = null, tint = AuroraCyan)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.vanishMode, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (strings.isBangla) {
                                "বন্ধ করলে ভ্যানিশ মেসেজ অটো মুছে যাবে"
                            } else {
                                "Disappearing messages clear when switched off"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                        )
                    }
                    Switch(
                        checked = chat.vanishMode,
                        onCheckedChange = { onToggleVanishMode() },
                        modifier = Modifier.testTag("vanish_mode_switch"),
                    )
                }
            }

            // Shared Stats & Starred Messages Vault from ChatStudioComponents.kt
            ChatSharedStatsAndStarredSection(
                chat = chat,
                totalMessages = messages.size,
                sharedMediaCount = mediaCount,
                starredMessages = starredMessages,
                accent = resolveChatVisualStyle(chat).accent,
                onJumpToMessage = { msg ->
                    onDismiss()
                    onJumpToMessage(msg)
                },
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}
