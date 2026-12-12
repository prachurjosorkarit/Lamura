package com.example.ui.components

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaCodecUtil
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.BanglaTokBlue
import com.example.ui.theme.BanglaTokPurple
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.theme.TabularCounterStyle
import com.example.ui.theme.TikTokHotPink
import com.example.ui.theme.rememberBanglaTokHaptic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ChatBubbleStyle(
    val id: String,
    val labelEn: String,
    val labelBn: String,
) {
    ROUNDED("ROUNDED", "Classic", "ক্লাসিক"),
    GLASS("GLASS", "Frosted Glass", "ফ্রস্টেড গ্লাস"),
    NEON_OUTLINE("NEON_OUTLINE", "Neon Outline", "নিওন বর্ডার"),
    PILL("PILL", "Soft Pill", "সফট পিল");

    fun label(isBangla: Boolean): String = if (isBangla) labelBn else labelEn
}

fun resolveChatBubbleStyle(raw: String): ChatBubbleStyle {
    return ChatBubbleStyle.entries.firstOrNull {
        it.id.equals(raw, ignoreCase = true)
    } ?: ChatBubbleStyle.ROUNDED
}

fun parseHexColorOrNull(hex: String): Color? {
    val clean = hex.trim()
    if (clean.isBlank()) return null
    return runCatching {
        Color(android.graphics.Color.parseColor(if (clean.startsWith("#")) clean else "#$clean"))
    }.getOrNull()
}

data class ResolvedChatVisualStyle(
    val presetTheme: MessengerChatTheme,
    val outgoingBrush: Brush,
    val accent: Color,
    val bubbleStyle: ChatBubbleStyle,
    val customWallpaperData: String,
    val wallpaperBlur: Int,
    val wallpaperDim: Int,
    val usingPhotoPalette: Boolean,
)

fun resolveChatVisualStyle(chat: ChatThread?): ResolvedChatVisualStyle {
    val preset = resolveMessengerTheme(chat?.themeName ?: "BanglaTok Neon")
    val style = resolveChatBubbleStyle(chat?.bubbleStyle ?: "ROUNDED")
    val startCol = parseHexColorOrNull(chat?.customBubbleStartHex.orEmpty())
    val endCol = parseHexColorOrNull(chat?.customBubbleEndHex.orEmpty())
    val hasAutoPalette = startCol != null && endCol != null
    val outgoingBrush = if (hasAutoPalette) {
        Brush.linearGradient(listOf(startCol!!, endCol!!))
    } else {
        preset.outgoingBrush
    }
    val accent = startCol ?: preset.accent
    return ResolvedChatVisualStyle(
        presetTheme = preset,
        outgoingBrush = outgoingBrush,
        accent = accent,
        bubbleStyle = style,
        customWallpaperData = chat?.customWallpaperData.orEmpty(),
        wallpaperBlur = (chat?.wallpaperBlur ?: 0).coerceIn(0, 24),
        wallpaperDim = (chat?.wallpaperDim ?: 34).coerceIn(0, 85),
        usingPhotoPalette = hasAutoPalette,
    )
}

fun resolveBubbleCornerShape(
    style: ChatBubbleStyle,
    isMine: Boolean,
    groupedWithPrev: Boolean,
    groupedWithNext: Boolean,
): Shape {
    val outer = when (style) {
        ChatBubbleStyle.PILL -> 26.dp
        ChatBubbleStyle.NEON_OUTLINE -> 18.dp
        ChatBubbleStyle.GLASS -> 20.dp
        ChatBubbleStyle.ROUNDED -> 20.dp
    }
    val inner = when (style) {
        ChatBubbleStyle.PILL -> 10.dp
        else -> 6.dp
    }
    return if (isMine) {
        RoundedCornerShape(
            topStart = outer,
            bottomStart = outer,
            topEnd = if (groupedWithPrev) inner else outer,
            bottomEnd = if (groupedWithNext) inner else inner,
        )
    } else {
        RoundedCornerShape(
            topEnd = outer,
            bottomEnd = outer,
            topStart = if (groupedWithPrev) inner else outer,
            bottomStart = if (groupedWithNext) inner else inner,
        )
    }
}

fun Modifier.chatBubbleSurfaceStyle(
    isMine: Boolean,
    unsent: Boolean,
    shape: Shape,
    visualStyle: ResolvedChatVisualStyle,
    isDark: Boolean,
    hairlineColor: Color,
    hasWallpaper: Boolean,
    incomingFallbackBg: Color,
): Modifier {
    if (unsent) {
        return this
            .background(incomingFallbackBg.copy(alpha = 0.72f))
            .border(0.8.dp, hairlineColor, shape)
    }
    return when (visualStyle.bubbleStyle) {
        ChatBubbleStyle.GLASS -> {
            if (isMine) {
                this
                    .background(visualStyle.accent.copy(alpha = if (hasWallpaper) 0.56f else 0.44f))
                    .border(1.1.dp, Color.White.copy(alpha = 0.36f), shape)
            } else {
                this
                    .background(
                        if (isDark || hasWallpaper) Color(0xFF141826).copy(alpha = 0.68f)
                        else Color.White.copy(alpha = 0.78f),
                    )
                    .border(1.dp, Color.White.copy(alpha = if (isDark || hasWallpaper) 0.22f else 0.65f), shape)
            }
        }
        ChatBubbleStyle.NEON_OUTLINE -> {
            if (isMine) {
                this
                    .background(Color(0xFF0E1020).copy(alpha = if (hasWallpaper) 0.80f else 0.88f))
                    .border(1.6.dp, visualStyle.outgoingBrush, shape)
            } else {
                this
                    .background(
                        if (isDark || hasWallpaper) Color(0xFF121524).copy(alpha = 0.78f)
                        else incomingFallbackBg.copy(alpha = 0.90f),
                    )
                    .border(1.1.dp, visualStyle.accent.copy(alpha = 0.55f), shape)
            }
        }
        ChatBubbleStyle.ROUNDED, ChatBubbleStyle.PILL -> {
            if (isMine) {
                this.background(visualStyle.outgoingBrush)
            } else {
                this
                    .background(
                        if (hasWallpaper) {
                            if (isDark) Color(0xFF161926).copy(alpha = 0.82f) else Color.White.copy(alpha = 0.88f)
                        } else {
                            incomingFallbackBg.copy(alpha = 0.88f)
                        },
                    )
                    .border(0.8.dp, hairlineColor, shape)
            }
        }
    }
}

@Composable
fun ChatWallpaperBackdropLayer(
    visualStyle: ResolvedChatVisualStyle,
    vanishMode: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    if (vanishMode) {
        Box(modifier = modifier.fillMaxSize().background(Color(0xFF090614)))
        return
    }
    val decodedWallpaper = remember(visualStyle.customWallpaperData) {
        if (visualStyle.customWallpaperData.isNotBlank()) {
            MediaCodecUtil.decodeDataUri(visualStyle.customWallpaperData)
        } else {
            null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (decodedWallpaper != null) {
            val blurMod = if (visualStyle.wallpaperBlur > 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.blur(visualStyle.wallpaperBlur.dp)
            } else {
                Modifier
            }
            Image(
                bitmap = decodedWallpaper,
                contentDescription = "Custom chat wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurMod),
            )
            // Soft atmospheric veil fallback for pre-Android 12 blur feel
            if (visualStyle.wallpaperBlur > 0 && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            visualStyle.accent.copy(
                                alpha = (visualStyle.wallpaperBlur / 24f * 0.24f).coerceIn(0f, 0.28f),
                            ),
                        ),
                )
            }
            // Adjustable dark contrast scrim ensuring crystal-clear readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = (visualStyle.wallpaperDim / 100f).coerceIn(0f, 0.85f))),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(visualStyle.presetTheme.chatBackdropBrush(isDark)),
            )
        }
    }
}

@Composable
fun ChatStreakPill(
    streakDays: Long,
    modifier: Modifier = Modifier,
) {
    if (streakDays <= 0L) return
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color(0xFFFF6B35).copy(alpha = 0.20f),
        border = BorderStroke(0.8.dp, Color(0xFFFF8C42).copy(alpha = 0.55f)),
        modifier = modifier.testTag("chat_streak_pill"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = "Chat streak",
                tint = Color(0xFFFF8C42),
                modifier = Modifier.size(13.dp),
            )
            Spacer(Modifier.width(2.dp))
            Text(
                text = "${streakDays}d",
                style = TabularCounterStyle.copy(fontSize = 11.sp),
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFFFB74D),
            )
        }
    }
}

@Composable
fun ChatPinnedMessageBanner(
    preview: String,
    accent: Color,
    isDark: Boolean,
    onJumpToPinned: () -> Unit,
    onUnpin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (preview.isBlank()) return
    val strings = LocalAppStrings.current
    Surface(
        onClick = onJumpToPinned,
        shape = RoundedCornerShape(16.dp),
        color = if (isDark) Color(0xFF141826).copy(alpha = 0.88f) else Color.White.copy(alpha = 0.92f),
        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.45f)),
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("chat_pinned_banner"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(28.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(accent),
            )
            Spacer(Modifier.width(10.dp))
            Icon(
                imageVector = Icons.Rounded.PushPin,
                contentDescription = "Pinned message",
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (strings.isBangla) "পিন করা মেসেজ" else "Pinned Message",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = if (strings.isBangla) NotoSansBengaliFontFamily else MaterialTheme.typography.labelSmall.fontFamily,
                    ),
                    fontWeight = FontWeight.Bold,
                    color = accent,
                )
                Text(
                    text = preview,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onUnpin,
                modifier = Modifier
                    .size(34.dp)
                    .testTag("chat_unpin_banner_btn"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Unpin message",
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun ChatSmartReplyStrip(
    lastIncomingText: String,
    accent: Color,
    isDark: Boolean,
    hasWallpaper: Boolean,
    onSelectChip: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val chips = remember(lastIncomingText, strings.isBangla) {
        val lower = lastIncomingText.lowercase()
        when {
            lower.contains("?") || lower.contains("kemon") || lower.contains("কেমন") -> {
                if (strings.isBangla) {
                    listOf("আলহামদুলিল্লাহ ভালো ✨", "তুমি কেমন আছো? 😊", "একটু পরে বলছি 👍", "হ্যাঁ অবশ্যই! 🔥")
                } else {
                    listOf("Doing great! ✨", "How about you? 😊", "Yes, for sure! 🔥", "Texting you soon 👍")
                }
            }
            lower.contains("video") || lower.contains("reel") || lower.contains("ভিডিও") -> {
                if (strings.isBangla) {
                    listOf("অসাধারণ ভিডিও! 🔥", "দারুণ হয়েছে 😍", "আরও চাই! ✨", "শেয়ার করলাম 🚀")
                } else {
                    listOf("Fire video! 🔥", "Loved this 😍", "Drop part 2! ✨", "Shared it 🚀")
                }
            }
            else -> {
                if (strings.isBangla) {
                    listOf("কি খবর? ✨", "একদম ঠিক! 🔥", "হাহা 😂", "পরে কথা বলছি 👍", "দারুণ 😍")
                } else {
                    listOf("What's up? ✨", "Sounds good! 🔥", "Haha 😂", "On my way 👍", "Love it 😍")
                }
            }
        }
    }

    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("chat_smart_reply_strip"),
    ) {
        items(chips, key = { it }) { chip ->
            Surface(
                onClick = { onSelectChip(chip) },
                shape = RoundedCornerShape(999.dp),
                color = if (isDark || hasWallpaper) Color(0xFF141826).copy(alpha = 0.82f) else Color.White.copy(alpha = 0.92f),
                border = BorderStroke(0.85.dp, accent.copy(alpha = 0.45f)),
            ) {
                Text(
                    text = chip,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = if (strings.isBangla) NotoSansBengaliFontFamily else MaterialTheme.typography.labelMedium.fontFamily,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark || hasWallpaper) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
fun ChatPollMessageCard(
    message: ChatMessage,
    currentUserId: String,
    isMine: Boolean,
    accent: Color,
    onVote: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val btHaptic = rememberBanglaTokHaptic()
    val options = message.pollOptions.ifEmpty { listOf("Yes", "No") }
    val votesMap = message.pollVotes
    val totalVotes = votesMap.size
    val myChoice = votesMap[currentUserId]
    val primaryText = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
    val secondaryText = if (isMine) Color.White.copy(alpha = 0.78f) else LocalLumoraColors.current.secondaryText

    Column(
        modifier = modifier
            .widthIn(min = 216.dp, max = 256.dp)
            .testTag("chat_poll_card_${message.id}"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.BarChart,
                contentDescription = "Poll",
                tint = if (isMine) Color.White else accent,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (strings.isBangla) "লাইভ পোল" else "LIVE POLL",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = secondaryText,
                letterSpacing = 0.6.sp,
            )
        }
        Text(
            text = message.pollQuestion.ifBlank { message.text },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = primaryText,
        )

        options.forEachIndexed { idx, optLabel ->
            val count = votesMap.values.count { it == idx }
            val fraction = if (totalVotes > 0) count.toFloat() / totalVotes.toFloat() else 0f
            val animatedFraction by animateFloatAsState(
                targetValue = fraction,
                animationSpec = tween(420, easing = FastOutSlowInEasing),
                label = "poll_opt_$idx",
            )
            val chosen = myChoice == idx
            val pct = (fraction * 100f).toInt()

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isMine) Color.White.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                    )
                    .border(
                        width = if (chosen) 1.4.dp else 0.7.dp,
                        color = if (chosen) {
                            if (isMine) Color.White else accent
                        } else {
                            if (isMine) Color.White.copy(alpha = 0.25f) else LocalLumoraColors.current.hairlineBorder
                        },
                        shape = RoundedCornerShape(12.dp),
                    )
                    .clickable {
                        btHaptic.tap()
                        onVote(idx)
                    }
                    .testTag("chat_poll_opt_${message.id}_$idx"),
            ) {
                // Animated live fill bar
                if (animatedFraction > 0.01f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedFraction)
                            .matchParentSize()
                            .background(
                                if (isMine) Color.White.copy(alpha = 0.26f)
                                else accent.copy(alpha = 0.22f),
                            ),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 11.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (chosen) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Your vote",
                            tint = if (isMine) Color.White else accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = optLabel,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (chosen) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = primaryText,
                        modifier = Modifier.weight(1f),
                    )
                    if (totalVotes > 0) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "$pct%",
                            style = TabularCounterStyle.copy(fontSize = 11.sp),
                            fontWeight = FontWeight.Bold,
                            color = primaryText,
                        )
                    }
                }
            }
        }

        Text(
            text = if (totalVotes == 0) {
                if (strings.isBangla) "ভোট দিতে অপশনে ট্যাপ করুন" else "Tap an option to vote"
            } else {
                if (strings.isBangla) "$totalVotes জন ভোট দিয়েছে" else "$totalVotes vote${if (totalVotes == 1) "" else "s"}"
            },
            style = MaterialTheme.typography.labelSmall,
            color = secondaryText,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateChatPollSheet(
    accent: Color,
    onDismiss: () -> Unit,
    onCreatePoll: (question: String, options: List<String>) -> Unit,
) {
    val ext = LocalLumoraColors.current
    val strings = LocalAppStrings.current
    val btHaptic = rememberBanglaTokHaptic()
    var question by remember { mutableStateOf("") }
    val options = remember { mutableStateListOf("", "") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ext.elevatedSheet,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.BarChart, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (strings.isBangla) "নতুন চ্যাট পোল তৈরি করুন" else "Create Chat Poll",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = if (strings.isBangla) NotoSansBengaliFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                    ),
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            OutlinedTextField(
                value = question,
                onValueChange = { question = it.take(160) },
                label = { Text(if (strings.isBangla) "আপনার প্রশ্ন লিখুন" else "Ask a question…") },
                singleLine = false,
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("poll_question_input"),
            )

            options.forEachIndexed { idx, value ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedTextField(
                        value = value,
                        onValueChange = { options[idx] = it.take(60) },
                        label = { Text(if (strings.isBangla) "অপশন ${idx + 1}" else "Option ${idx + 1}") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("poll_option_input_$idx"),
                    )
                    if (options.size > 2) {
                        IconButton(onClick = { options.removeAt(idx) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove option")
                        }
                    }
                }
            }

            if (options.size < 4) {
                OutlinedButton(
                    onClick = { options.add("") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (strings.isBangla) "আরও অপশন যোগ করুন" else "Add another option")
                }
            }

            val validOptions = options.map { it.trim() }.filter { it.isNotBlank() }
            val canSubmit = question.trim().isNotBlank() && validOptions.size >= 2
            Button(
                onClick = {
                    btHaptic.tap()
                    onCreatePoll(question.trim(), validOptions)
                    onDismiss()
                },
                enabled = canSubmit,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("poll_send_btn"),
            ) {
                Text(
                    text = if (strings.isBangla) "পোল পাঠান" else "Send Poll to Chat",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatThemeStudioSheet(
    chat: ChatThread,
    onDismiss: () -> Unit,
    onApply: (
        themeName: String,
        customWallpaperData: String,
        wallpaperBlur: Int,
        wallpaperDim: Int,
        bubbleStyle: String,
        customBubbleStartHex: String,
        customBubbleEndHex: String,
    ) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current
    val strings = LocalAppStrings.current
    val btHaptic = rememberBanglaTokHaptic()

    var selectedTheme by remember(chat.id) { mutableStateOf(resolveMessengerTheme(chat.themeName)) }
    var wallpaperData by remember(chat.id) { mutableStateOf(chat.customWallpaperData) }
    var blurValue by remember(chat.id) { mutableFloatStateOf(chat.wallpaperBlur.toFloat()) }
    var dimValue by remember(chat.id) { mutableFloatStateOf(chat.wallpaperDim.toFloat()) }
    var bubbleStyle by remember(chat.id) { mutableStateOf(resolveChatBubbleStyle(chat.bubbleStyle)) }
    var extractedStartHex by remember(chat.id) { mutableStateOf(chat.customBubbleStartHex) }
    var extractedEndHex by remember(chat.id) { mutableStateOf(chat.customBubbleEndHex) }
    var useAutoPhotoColors by remember(chat.id) {
        mutableStateOf(chat.customBubbleStartHex.isNotBlank() && chat.customBubbleEndHex.isNotBlank())
    }
    var isProcessingPhoto by remember { mutableStateOf(false) }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            isProcessingPhoto = true
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    MediaCodecUtil.compressWallpaperWithPalette(context, uri)
                }
                if (result != null) {
                    wallpaperData = result.first
                    extractedStartHex = result.second
                    extractedEndHex = result.third
                    useAutoPhotoColors = true
                    if (dimValue < 18f) dimValue = 32f
                    btHaptic.tap()
                }
                isProcessingPhoto = false
            }
        }
    }

    val previewVisual = remember(
        selectedTheme,
        wallpaperData,
        blurValue,
        dimValue,
        bubbleStyle,
        extractedStartHex,
        extractedEndHex,
        useAutoPhotoColors,
    ) {
        val activeStart = if (useAutoPhotoColors && wallpaperData.isNotBlank()) extractedStartHex else ""
        val activeEnd = if (useAutoPhotoColors && wallpaperData.isNotBlank()) extractedEndHex else ""
        resolveChatVisualStyle(
            chat.copy(
                themeName = selectedTheme.id,
                customWallpaperData = wallpaperData,
                wallpaperBlur = blurValue.toInt(),
                wallpaperDim = dimValue.toInt(),
                bubbleStyle = bubbleStyle.id,
                customBubbleStartHex = activeStart,
                customBubbleEndHex = activeEnd,
            ),
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ext.elevatedSheet,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Title Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(BanglaTokPurple, BanglaTokBlue, AuroraCyan))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (strings.isBangla) "চ্যাট থিম স্টুডিও" else "Chat Theme Studio",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = if (strings.isBangla) NotoSansBengaliFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                            ),
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = if (strings.isBangla) "দুজন ইউজারের জন্যই লাইভ সিঙ্ক হবে" else "Syncs live to both users in this chat",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryText,
                        )
                    }
                }
            }

            // LIVE MINI-CHAT PREVIEW CANVAS
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .border(1.dp, ext.hairlineBorder, RoundedCornerShape(22.dp))
                    .testTag("chat_studio_live_preview"),
            ) {
                ChatWallpaperBackdropLayer(
                    visualStyle = previewVisual,
                    vanishMode = false,
                    isDark = ext.isDark,
                    modifier = Modifier.fillMaxSize(),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterVertically),
                ) {
                    val inShape = resolveBubbleCornerShape(bubbleStyle, isMine = false, groupedWithPrev = false, groupedWithNext = false)
                    val outShape = resolveBubbleCornerShape(bubbleStyle, isMine = true, groupedWithPrev = false, groupedWithNext = false)
                    Box(
                        modifier = Modifier
                            .align(Alignment.Start)
                            .clip(inShape)
                            .chatBubbleSurfaceStyle(
                                isMine = false,
                                unsent = false,
                                shape = inShape,
                                visualStyle = previewVisual,
                                isDark = ext.isDark,
                                hairlineColor = ext.hairlineBorder,
                                hasWallpaper = wallpaperData.isNotBlank(),
                                incomingFallbackBg = MaterialTheme.colorScheme.surfaceVariant,
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = if (strings.isBangla) "নতুন গ্যালারি থিমটা দারুণ লাগছে! ✨" else "This new gallery theme looks awesome! ✨",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (ext.isDark || wallpaperData.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.End)
                            .clip(outShape)
                            .chatBubbleSurfaceStyle(
                                isMine = true,
                                unsent = false,
                                shape = outShape,
                                visualStyle = previewVisual,
                                isDark = ext.isDark,
                                hairlineColor = ext.hairlineBorder,
                                hasWallpaper = wallpaperData.isNotBlank(),
                                incomingFallbackBg = MaterialTheme.colorScheme.surfaceVariant,
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = if (strings.isBangla) "একদম! বাবল কালারও অটো ম্যাচ হয়েছে 🔥" else "Right? Auto-matched bubble colors too 🔥",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
                if (isProcessingPhoto) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = AuroraCyan, strokeWidth = 3.dp)
                    }
                }
            }

            // GALLERY UPLOAD & REMOVE ROW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        btHaptic.tap()
                        galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BanglaTokBlue),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("chat_studio_pick_gallery_btn"),
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = if (wallpaperData.isBlank()) {
                            if (strings.isBangla) "গ্যালারি থেকে ছবি নিন" else "Upload Gallery Photo"
                        } else {
                            if (strings.isBangla) "ছবি পরিবর্তন করুন" else "Change Photo"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (wallpaperData.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            btHaptic.tap()
                            wallpaperData = ""
                            useAutoPhotoColors = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(46.dp)
                            .testTag("chat_studio_remove_photo_btn"),
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove photo", modifier = Modifier.size(18.dp))
                    }
                }
            }

            // AUTO COLOR EXTRACT + BLUR & DIMNESS CONTROLS (when gallery photo is selected)
            if (wallpaperData.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (ext.isDark) Color(0xFF151828) else Color(0xFFF5F6FA),
                    border = BorderStroke(0.75.dp, ext.hairlineBorder),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Auto-match bubble colors switch with extracted swatches
                        if (extractedStartHex.isNotBlank() && extractedEndHex.isNotBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BanglaTokPurple, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = if (strings.isBangla) "অটো ফটো কালার ম্যাচ" else "Auto-Match Photo Colors",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            val c1 = parseHexColorOrNull(extractedStartHex) ?: BanglaTokPurple
                                            val c2 = parseHexColorOrNull(extractedEndHex) ?: AuroraCyan
                                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(c1))
                                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(c2))
                                            Text(
                                                text = if (strings.isBangla) "ছবি থেকে বাবল কালার" else "Extracted bubble palette",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.secondaryText,
                                            )
                                        }
                                    }
                                }
                                Switch(
                                    checked = useAutoPhotoColors,
                                    onCheckedChange = {
                                        btHaptic.tap()
                                        useAutoPhotoColors = it
                                    },
                                    modifier = Modifier.testTag("chat_studio_auto_color_switch"),
                                )
                            }
                        }

                        // Wallpaper Blur Slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = if (strings.isBangla) "ব্যাকগ্রাউন্ড ব্লার" else "Wallpaper Blur",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${blurValue.toInt()} dp",
                                    style = TabularCounterStyle.copy(fontSize = 12.sp),
                                    color = previewVisual.accent,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Slider(
                                value = blurValue,
                                onValueChange = { blurValue = it },
                                valueRange = 0f..24f,
                                colors = SliderDefaults.colors(
                                    thumbColor = previewVisual.accent,
                                    activeTrackColor = previewVisual.accent,
                                ),
                                modifier = Modifier.testTag("chat_studio_blur_slider"),
                            )
                        }

                        // Dark Dimness Scrim Slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = if (strings.isBangla) "ডার্ক ডিমনেস (পড়ার সুবিধা)" else "Dark Dimness Scrim",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${dimValue.toInt()}%",
                                    style = TabularCounterStyle.copy(fontSize = 12.sp),
                                    color = previewVisual.accent,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Slider(
                                value = dimValue,
                                onValueChange = { dimValue = it },
                                valueRange = 0f..80f,
                                colors = SliderDefaults.colors(
                                    thumbColor = previewVisual.accent,
                                    activeTrackColor = previewVisual.accent,
                                ),
                                modifier = Modifier.testTag("chat_studio_dim_slider"),
                            )
                        }
                    }
                }
            }

            // BUBBLE STYLES SELECTOR
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (strings.isBangla) "মেসেজ বাবল স্টাইল" else "Message Bubble Style",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ChatBubbleStyle.entries, key = { it.id }) { style ->
                        val active = bubbleStyle == style
                        Surface(
                            onClick = {
                                btHaptic.tap()
                                bubbleStyle = style
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) previewVisual.accent.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(
                                width = if (active) 1.4.dp else 0.75.dp,
                                color = if (active) previewVisual.accent else ext.hairlineBorder,
                            ),
                            modifier = Modifier.testTag("chat_bubble_style_${style.id.lowercase()}"),
                        ) {
                            Text(
                                text = style.label(strings.isBangla),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            )
                        }
                    }
                }
            }

            // PRESET GRADIENT THEMES PICKER (Manual override)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (strings.isBangla) "থিম ও বাবল কালার" else "Accent & Gradient Themes",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(MessengerChatTheme.entries, key = { it.id }) { theme ->
                        val selected = selectedTheme == theme && !useAutoPhotoColors
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    btHaptic.tap()
                                    selectedTheme = theme
                                    useAutoPhotoColors = false
                                }
                                .padding(4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(theme.outgoingBrush)
                                    .then(
                                        if (selected) Modifier.border(2.4.dp, Color.White, CircleShape)
                                        else Modifier,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = theme.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // APPLY BUTTON
            Button(
                onClick = {
                    btHaptic.tap()
                    val finalStart = if (useAutoPhotoColors && wallpaperData.isNotBlank()) extractedStartHex else ""
                    val finalEnd = if (useAutoPhotoColors && wallpaperData.isNotBlank()) extractedEndHex else ""
                    onApply(
                        selectedTheme.id,
                        wallpaperData,
                        blurValue.toInt(),
                        dimValue.toInt(),
                        bubbleStyle.id,
                        finalStart,
                        finalEnd,
                    )
                    onDismiss()
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = previewVisual.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("chat_studio_apply_btn"),
            ) {
                Text(
                    text = if (strings.isBangla) "চ্যাটে সেট করুন (দুজনই দেখবে)" else "Apply Theme to Chat",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

@Composable
fun ChatSharedStatsAndStarredSection(
    chat: ChatThread,
    totalMessages: Int,
    sharedMediaCount: Int,
    starredMessages: List<ChatMessage>,
    accent: Color,
    onJumpToMessage: (ChatMessage) -> Unit,
) {
    val ext = LocalLumoraColors.current
    val strings = LocalAppStrings.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Shared Stats & Streak Showcase
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (ext.isDark) Color(0xFF151828) else Color(0xFFF5F6FA),
            border = BorderStroke(0.85.dp, accent.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("chat_shared_stats_card"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                ChatStatMiniColumn(
                    value = "🔥 ${chat.streakDays.coerceAtLeast(1L)}d",
                    label = if (strings.isBangla) "স্ট্রিক" else "Streak",
                    tint = Color(0xFFFF8C42),
                )
                ChatStatMiniColumn(
                    value = formatCompactCount(totalMessages.toLong()),
                    label = if (strings.isBangla) "মেসেজ" else "Messages",
                    tint = accent,
                )
                ChatStatMiniColumn(
                    value = formatCompactCount(sharedMediaCount.toLong()),
                    label = if (strings.isBangla) "মিডিয়া" else "Media",
                    tint = AuroraCyan,
                )
                ChatStatMiniColumn(
                    value = formatCompactCount(starredMessages.size.toLong()),
                    label = if (strings.isBangla) "স্টার" else "Starred",
                    tint = Color(0xFFFACC15),
                )
            }
        }

        // Starred Messages Vault
        if (starredMessages.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFACC15), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (strings.isBangla) "স্টার করা মেসেজ (${starredMessages.size})" else "Starred Messages (${starredMessages.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                starredMessages.take(8).forEach { msg ->
                    Surface(
                        onClick = { onJumpToMessage(msg) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (ext.isDark) Color(0xFF151828) else Color(0xFFF5F6FA),
                        border = BorderStroke(0.7.dp, ext.hairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("starred_msg_row_${msg.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFACC15), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "@${msg.senderUsername}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = when (msg.messageType) {
                                        "POLL" -> "📊 ${msg.pollQuestion.ifBlank { msg.text }}"
                                        "IMAGE" -> "📷 Photo"
                                        "VOICE" -> "🎤 Voice note"
                                        else -> msg.text.ifBlank { msg.messageType }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatStatMiniColumn(
    value: String,
    label: String,
    tint: Color,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = TabularCounterStyle.copy(fontSize = 15.sp),
            fontWeight = FontWeight.ExtraBold,
            color = tint,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = LocalLumoraColors.current.secondaryText,
        )
    }
}
