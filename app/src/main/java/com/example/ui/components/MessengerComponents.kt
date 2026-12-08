package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.util.PresenceUtils
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.PublicProfile
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraMagenta
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraGreen
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

val MessengerBlue = Color(0xFF0084FF)
val MessengerPurple = Color(0xFF8B3DFF)
val MessengerPink = Color(0xFFD92BFF)
val MessengerClassicBrush = Brush.linearGradient(listOf(MessengerBlue, MessengerPurple, MessengerPink))

val MESSENGER_QUICK_EMOJIS = listOf("👍", "❤️", "🔥", "😂", "🙌", "✨", "😍", "🎉")

enum class MessengerChatTheme(
    val id: String,
    val label: String,
    val colors: List<Color>,
    val accent: Color,
    val atmosphereTint: Color,
) {
    MESSENGER(
        id = "Messenger",
        label = "Messenger",
        colors = listOf(Color(0xFF0084FF), Color(0xFF8B3DFF), Color(0xFFD92BFF)),
        accent = Color(0xFF0084FF),
        atmosphereTint = Color(0xFF0084FF).copy(alpha = 0.05f),
    ),
    AURORA(
        id = "Aurora",
        label = "Aurora",
        colors = listOf(AuroraIndigo, AuroraMagenta, AuroraCyan),
        accent = AuroraCyan,
        atmosphereTint = AuroraIndigo.copy(alpha = 0.06f),
    ),
    MIDNIGHT(
        id = "Midnight",
        label = "Midnight",
        colors = listOf(Color(0xFF1E293B), Color(0xFF312E81), Color(0xFF4F46E5)),
        accent = Color(0xFF818CF8),
        atmosphereTint = Color(0xFF1E1B4B).copy(alpha = 0.12f),
    ),
    OCEAN(
        id = "Ocean",
        label = "Ocean",
        colors = listOf(Color(0xFF0284C7), Color(0xFF06B6D4), Color(0xFF22D3EE)),
        accent = Color(0xFF0EA5E9),
        atmosphereTint = Color(0xFF0284C7).copy(alpha = 0.06f),
    ),
    ROSE(
        id = "Rose",
        label = "Rose",
        colors = listOf(Color(0xFFDB2777), Color(0xFFF43F5E), Color(0xFFFB7185)),
        accent = Color(0xFFF43F5E),
        atmosphereTint = Color(0xFFDB2777).copy(alpha = 0.06f),
    ),
    EMERALD(
        id = "Emerald",
        label = "Emerald",
        colors = listOf(Color(0xFF059669), Color(0xFF10B981), Color(0xFF14B8A6)),
        accent = Color(0xFF10B981),
        atmosphereTint = Color(0xFF059669).copy(alpha = 0.06f),
    ),
    SUNSET(
        id = "Sunset",
        label = "Sunset",
        colors = listOf(Color(0xFFFF6B35), Color(0xFFEC4899), Color(0xFF8B5CF6)),
        accent = Color(0xFFFF6B35),
        atmosphereTint = Color(0xFFFF6B35).copy(alpha = 0.06f),
    ),
    MONOCHROME(
        id = "Monochrome",
        label = "Monochrome",
        colors = listOf(Color(0xFF27272A), Color(0xFF3F3F46), Color(0xFF52525B)),
        accent = Color(0xFF71717A),
        atmosphereTint = Color(0xFF27272A).copy(alpha = 0.07f),
    );

    val outgoingBrush: Brush
        get() = Brush.linearGradient(colors)
}

fun resolveMessengerTheme(themeName: String): MessengerChatTheme {
    return MessengerChatTheme.entries.firstOrNull {
        it.id.equals(themeName, ignoreCase = true)
    } ?: MessengerChatTheme.MESSENGER
}

fun isSameCalendarDay(a: Timestamp?, b: Timestamp?): Boolean {
    if (a == null || b == null) return false
    val calA = Calendar.getInstance().apply { time = a.toDate() }
    val calB = Calendar.getInstance().apply { time = b.toDate() }
    return calA.get(Calendar.YEAR) == calB.get(Calendar.YEAR) &&
        calA.get(Calendar.DAY_OF_YEAR) == calB.get(Calendar.DAY_OF_YEAR)
}

fun formatChatDateDivider(ts: Timestamp?): String {
    if (ts == null) return "Today"
    val target = Calendar.getInstance().apply { time = ts.toDate() }
    val today = Calendar.getInstance()
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    return when {
        target.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
            target.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) -> "Today"
        target.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
            target.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR) -> "Yesterday"
        target.get(Calendar.YEAR) == today.get(Calendar.YEAR) ->
            SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(ts.toDate())
        else ->
            SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(ts.toDate())
    }
}

fun formatMessageClockTime(ts: Timestamp?): String {
    if (ts == null) return ""
    return SimpleDateFormat("h:mm a", Locale.getDefault()).format(ts.toDate())
}

@Composable
fun MessengerDateDivider(label: String) {
    val ext = LocalLumoraColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier.border(0.6.dp, ext.hairlineBorder, RoundedCornerShape(999.dp)),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = ext.secondaryText,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
fun MessengerTypingBubble(
    peerAvatar: String,
    peerInitial: String,
    accentColor: Color = MessengerBlue,
) {
    val ext = LocalLumoraColors.current
    val transition = rememberInfiniteTransition(label = "messenger_typing_dots")
    val offsets = listOf(0, 170, 340).map { delayMs ->
        transition.animateFloat(
            initialValue = 0f,
            targetValue = -5.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
                initialStartOffset = StartOffset(delayMs),
            ),
            label = "dot_$delayMs",
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StoryRingAvatar(
            avatarData = peerAvatar,
            fallbackInitial = peerInitial,
            size = 26.dp,
            ringState = StoryRingState.NONE,
        )
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 6.dp),
            modifier = Modifier.border(0.8.dp, ext.hairlineBorder, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 6.dp)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                offsets.forEach { anim ->
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .offset(y = anim.value.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.85f)),
                    )
                }
            }
        }
    }
}

@Composable
fun MessengerVoiceNoteBubble(
    messageId: String,
    isMine: Boolean,
    isPlaying: Boolean,
    progress: Float,
    durationSec: Long,
    accentColor: Color,
) {
    val safeDuration = durationSec.coerceAtLeast(1L)
    val bars = remember(messageId) {
        val seed = abs(messageId.hashCode())
        List(16) { idx ->
            val v = ((seed shr (idx % 12)) + idx * 7) % 15
            8 + v
        }
    }
    val displaySec = if (isPlaying) {
        val elapsed = (safeDuration * progress).toLong().coerceIn(0L, safeDuration)
        elapsed
    } else {
        safeDuration
    }
    val formattedTime = "${displaySec / 60}:${(displaySec % 60).toString().padStart(2, '0')}"

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        modifier = Modifier.padding(vertical = 2.dp),
    ) {
        Surface(
            color = if (isMine) Color.White.copy(alpha = 0.24f) else accentColor.copy(alpha = 0.18f),
            shape = CircleShape,
            modifier = Modifier.size(36.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause voice message" else "Play voice message",
                    tint = if (isMine) Color.White else accentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        ) {
            bars.forEachIndexed { idx, heightDp ->
                val barRatio = (idx + 1).toFloat() / bars.size.toFloat()
                val active = isPlaying && barRatio <= progress.coerceAtLeast(0.06f)
                val barColor = when {
                    isMine && active -> Color.White
                    isMine -> Color.White.copy(alpha = 0.45f)
                    active -> accentColor
                    else -> accentColor.copy(alpha = 0.35f)
                }
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(heightDp.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(barColor),
                )
            }
        }
        Text(
            text = formattedTime,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun MessengerPhotoLightboxDialog(
    mediaData: String,
    senderName: String,
    caption: String,
    onDismiss: () -> Unit,
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.96f))
                .statusBarsPadding(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val nextScale = (scale * zoom).coerceIn(1f, 4f)
                            scale = nextScale
                            if (nextScale > 1.02f) {
                                offsetX += pan.x
                                offsetY += pan.y
                            } else {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.2f) {
                                    scale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                } else {
                                    scale = 2.4f
                                }
                            },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 260.dp, max = 560.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offsetX
                            translationY = offsetY
                        },
                ) {
                    LumoraMediaSurface(
                        mediaUrl = mediaData,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // Top overlay bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent)),
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = senderName.ifBlank { "Shared Photo" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = "Pinch or double-tap to zoom",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f),
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .testTag("photo_lightbox_close"),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close photo", tint = Color.White)
                }
            }

            if (caption.isNotBlank() && caption != "Photo") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))),
                        )
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                ) {
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessengerChatInfoSheet(
    chat: ChatThread,
    currentUserId: String,
    peerProfile: PublicProfile?,
    profileById: Map<String, PublicProfile>,
    isPeerAdmin: Boolean,
    sharedMediaMessages: List<ChatMessage>,
    onDismiss: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onToggleMute: () -> Unit,
    onTogglePin: () -> Unit,
    onStartSearch: () -> Unit,
    onSelectTheme: (MessengerChatTheme) -> Unit,
    onSelectQuickEmoji: (String) -> Unit,
    onSetNickname: (targetUid: String, nickname: String) -> Unit,
    onToggleVanishMode: (Boolean) -> Unit,
    onMoveFolder: (String) -> Unit,
    onOpenMedia: (ChatMessage) -> Unit,
) {
    val ext = LocalLumoraColors.current
    val activeTheme = resolveMessengerTheme(chat.themeName)
    val isMuted = currentUserId in chat.mutedByUids
    val isPinned = currentUserId in chat.pinnedByUids
    var editingNicknameFor by remember { mutableStateOf<Pair<String, String>?>(null) }
    var nicknameDraft by remember { mutableStateOf("") }

    val resolvedTitle = remember(chat, peerProfile) {
        if (!chat.groupChat && peerProfile != null) {
            chat.nicknames[peerProfile.userId]?.takeIf { it.isNotBlank() }
                ?: peerProfile.displayName.ifBlank { peerProfile.username }
        } else {
            chat.title.ifBlank { "Conversation" }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ext.elevatedSheet,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Hero Peer Identity
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val isPeerOnline = PresenceUtils.isProfileOnline(peerProfile)
                StoryRingAvatar(
                    avatarData = peerProfile?.avatarData.orEmpty(),
                    fallbackInitial = resolvedTitle,
                    size = 76.dp,
                    ringState = if (isPeerOnline) StoryRingState.UNSEEN else StoryRingState.NONE,
                    showOnlineDot = isPeerOnline,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = resolvedTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (peerProfile?.verified == true) {
                        Spacer(Modifier.width(5.dp))
                        VerifiedBadge(size = 16.dp)
                    }
                    if (isPeerAdmin) {
                        Spacer(Modifier.width(5.dp))
                        AdminBadge(size = 16.dp)
                    }
                }
                Text(
                    text = when {
                        chat.groupChat -> "${chat.memberUids.size} members · Group Chat"
                        peerProfile != null -> "${PresenceUtils.formatPresenceLabel(peerProfile)} · @${peerProfile.username}"
                        else -> "BanglaTok Messenger"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isPeerOnline) LumoraGreen else ext.secondaryText,
                )
            }

            // Quick Actions Row (Profile, Mute, Pin, Search)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                if (!chat.groupChat && peerProfile != null && peerProfile.userId != currentUserId) {
                    ChatInfoQuickAction(
                        icon = Icons.Filled.Person,
                        label = "Profile",
                        tint = activeTheme.accent,
                        testTag = "chat_info_profile_btn",
                        onClick = {
                            onDismiss()
                            onOpenProfile(peerProfile.userId)
                        },
                    )
                }
                ChatInfoQuickAction(
                    icon = if (isMuted) Icons.Filled.NotificationsOff else Icons.Filled.NotificationsActive,
                    label = if (isMuted) "Unmute" else "Mute",
                    tint = if (isMuted) AuroraMagenta else activeTheme.accent,
                    testTag = "chat_info_mute_btn",
                    onClick = onToggleMute,
                )
                ChatInfoQuickAction(
                    icon = Icons.Filled.PushPin,
                    label = if (isPinned) "Unpin" else "Pin",
                    tint = if (isPinned) AuroraCyan else activeTheme.accent,
                    testTag = "chat_info_pin_btn",
                    onClick = onTogglePin,
                )
                ChatInfoQuickAction(
                    icon = Icons.Filled.Search,
                    label = "Search",
                    tint = activeTheme.accent,
                    testTag = "chat_info_search_btn",
                    onClick = {
                        onDismiss()
                        onStartSearch()
                    },
                )
            }

            HorizontalDivider(color = ext.hairlineBorder)

            // Per-Chat Themes Picker
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Chat Theme",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(MessengerChatTheme.entries, key = { it.id }) { theme ->
                        val selected = activeTheme == theme
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectTheme(theme) }
                                .padding(4.dp)
                                .testTag("chat_theme_${theme.id.lowercase()}"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(theme.outgoingBrush)
                                    .then(
                                        if (selected) Modifier.border(2.5.dp, Color.White, CircleShape)
                                        else Modifier,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(22.dp))
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = theme.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) theme.accent else ext.secondaryText,
                            )
                        }
                    }
                }
            }

            // Quick Reaction Emoji Picker
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Quick Reaction",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(MESSENGER_QUICK_EMOJIS) { emoji ->
                        val selected = chat.quickEmoji.ifBlank { "👍" } == emoji
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) activeTheme.accent.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 0.7.dp,
                                    color = if (selected) activeTheme.accent else ext.hairlineBorder,
                                    shape = CircleShape,
                                )
                                .clickable { onSelectQuickEmoji(emoji) }
                                .testTag("quick_emoji_$emoji"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(emoji, fontSize = 21.sp)
                        }
                    }
                }
            }

            HorizontalDivider(color = ext.hairlineBorder)

            // Custom Nicknames Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Nicknames",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                chat.memberUids.distinct().forEach { memberUid ->
                    val memberProfile = profileById[memberUid]
                    val baseName = memberProfile?.displayName?.ifBlank { memberProfile.username }
                        ?: if (memberUid == currentUserId) "You" else "Member"
                    val currentNick = chat.nicknames[memberUid].orEmpty()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .clickable {
                                editingNicknameFor = memberUid to baseName
                                nicknameDraft = currentNick
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StoryRingAvatar(
                            avatarData = memberProfile?.avatarData.orEmpty(),
                            fallbackInitial = baseName,
                            size = 36.dp,
                            ringState = StoryRingState.NONE,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentNick.ifBlank { baseName },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = if (currentNick.isNotBlank()) "Nickname for $baseName" else "Set nickname",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.secondaryText,
                            )
                        }
                        Icon(Icons.Filled.Edit, contentDescription = "Edit nickname", tint = activeTheme.accent, modifier = Modifier.size(18.dp))
                    }
                }
            }

            HorizontalDivider(color = ext.hairlineBorder)

            // Privacy & Folder Organization
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Filled.VisibilityOff,
                    contentDescription = null,
                    tint = if (chat.vanishMode) AuroraMagenta else ext.secondaryText,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Vanish Mode", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("Dark ephemeral atmosphere for sensitive chats", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                }
                Switch(
                    checked = chat.vanishMode,
                    onCheckedChange = onToggleVanishMode,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Inbox Folder",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("PRIMARY" to "Primary", "GENERAL" to "General", "REQUESTS" to "Requests").forEach { (key, label) ->
                        val active = chat.folder == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(999.dp))
                                .then(
                                    if (active) Modifier.background(activeTheme.outgoingBrush)
                                    else Modifier
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                                        .border(0.7.dp, ext.hairlineBorder, RoundedCornerShape(999.dp)),
                                )
                                .clickable { onMoveFolder(key) }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = ext.hairlineBorder)

            // Shared Media Gallery (3-column grid)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = activeTheme.accent, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Shared Media (${sharedMediaMessages.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (sharedMediaMessages.isEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Photos and shared posts in this conversation will appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(18.dp),
                        )
                    }
                } else {
                    val rows = sharedMediaMessages.take(24).chunked(3)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                rowItems.forEach { mediaMsg ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                onDismiss()
                                                onOpenMedia(mediaMsg)
                                            },
                                    ) {
                                        LumoraMediaSurface(
                                            mediaUrl = mediaMsg.mediaData,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                }
                                repeat(3 - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Inline Nickname Edit Dialog
    editingNicknameFor?.let { (targetUid, baseName) ->
        AlertDialog(
            onDismissRequest = { editingNicknameFor = null },
            title = { Text("Nickname for $baseName", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = nicknameDraft,
                    onValueChange = { nicknameDraft = it.take(40) },
                    placeholder = { Text("Enter custom nickname...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetNickname(targetUid, nicknameDraft)
                        editingNicknameFor = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue, contentColor = Color.White),
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                Row {
                    if (chat.nicknames.containsKey(targetUid)) {
                        TextButton(
                            onClick = {
                                onSetNickname(targetUid, "")
                                editingNicknameFor = null
                            },
                        ) {
                            Text("Remove")
                        }
                    }
                    TextButton(onClick = { editingNicknameFor = null }) {
                        Text("Cancel")
                    }
                }
            },
        )
    }
}

@Composable
private fun ChatInfoQuickAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(testTag),
    ) {
        Surface(
            color = tint.copy(alpha = 0.16f),
            shape = CircleShape,
            modifier = Modifier
                .size(48.dp)
                .border(0.8.dp, tint.copy(alpha = 0.35f), CircleShape),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = ext.secondaryText, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessengerForwardSheet(
    message: ChatMessage,
    currentChatId: String,
    chats: List<ChatThread>,
    profiles: List<PublicProfile>,
    currentUserId: String,
    onForwardToChat: (ChatThread) -> Unit,
    onForwardToProfile: (PublicProfile) -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    var query by remember { mutableStateOf("") }
    val profileById = remember(profiles) { profiles.associateBy { it.userId } }
    val targetChats = remember(chats, currentChatId, query) {
        chats.filter { it.id != currentChatId && (query.isBlank() || it.title.contains(query, ignoreCase = true)) }
    }
    val targetPeople = remember(profiles, currentUserId, query) {
        profiles.filter {
            it.userId != currentUserId &&
                (query.isBlank() || it.username.contains(query, ignoreCase = true) || it.displayName.contains(query, ignoreCase = true))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ext.elevatedSheet,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Forward Message", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = when (message.messageType) {
                        "IMAGE", "VIEW_ONCE" -> "Photo${if (message.text.isNotBlank() && message.text != "Photo") ": ${message.text}" else ""}"
                        "VOICE" -> "Voice message (${message.voiceDurationSec.coerceAtLeast(1L)}s)"
                        else -> message.text.ifBlank { "Shared message" }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(12.dp),
                )
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search chats or people...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ext.secondaryText) },
                singleLine = true,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (targetChats.isNotEmpty()) {
                    item {
                        Text("Recent Chats", style = MaterialTheme.typography.labelMedium, color = ext.secondaryText, fontWeight = FontWeight.Bold)
                    }
                    items(targetChats, key = { "fwd_chat_${it.id}" }) { chat ->
                        val peerId = if (chat.groupChat) null else chat.memberUids.firstOrNull { it != currentUserId }
                        val peer = peerId?.let { profileById[it] }
                        val title = peer?.displayName?.ifBlank { peer.username } ?: chat.title.ifBlank { "Chat" }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StoryRingAvatar(
                                avatarData = peer?.avatarData.orEmpty(),
                                fallbackInitial = title,
                                size = 40.dp,
                                ringState = StoryRingState.NONE,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Button(
                                onClick = {
                                    onForwardToChat(chat)
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue, contentColor = Color.White),
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Send", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (targetPeople.isNotEmpty()) {
                    item {
                        Text("People", style = MaterialTheme.typography.labelMedium, color = ext.secondaryText, fontWeight = FontWeight.Bold)
                    }
                    items(targetPeople.take(15), key = { "fwd_user_${it.userId}" }) { user ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StoryRingAvatar(
                                avatarData = user.avatarData,
                                fallbackInitial = user.username,
                                size = 40.dp,
                                ringState = StoryRingState.NONE,
                                showOnlineDot = user.onlineStatus,
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.displayName.ifBlank { user.username }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("@${user.username}", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                            }
                            Button(
                                onClick = {
                                    onForwardToProfile(user)
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue, contentColor = Color.White),
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                            ) {
                                Text("Send", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
