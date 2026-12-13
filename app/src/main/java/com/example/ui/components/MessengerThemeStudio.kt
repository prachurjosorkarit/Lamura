package com.example.ui.components

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaCodecUtil
import com.example.data.model.MessengerChat
import com.example.data.model.MessengerMessage
import com.example.ui.theme.LocalMessengerColors
import com.example.ui.theme.LocalMessengerStrings
import com.example.ui.theme.MessengerBlue
import com.example.ui.theme.MessengerPink
import com.example.ui.theme.MessengerViolet
import com.example.ui.theme.parseHexColorSafe
import com.example.ui.theme.rememberMessengerHaptic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class MessengerBubbleStyle(val id: String, val label: String) {
    ROUNDED("ROUNDED", "Rounded"),
    PILL("PILL", "Pill"),
    GLASS("GLASS", "Liquid Glass"),
    SHARP("SHARP", "Sharp");

    companion object {
        fun fromId(raw: String): MessengerBubbleStyle =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: ROUNDED
    }
}

@Composable
fun MessengerWallpaperBackdrop(
    chat: MessengerChat,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val preset = resolveMessengerTheme(chat.themeName)
    val decoded = remember(chat.customWallpaperData) { MediaCodecUtil.decodeDataUri(chat.customWallpaperData) }

    Box(modifier = modifier.fillMaxSize()) {
        if (chat.vanishMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF0A0614), Color(0xFF030308)))),
            )
        } else if (decoded != null) {
            val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && chat.wallpaperBlur > 0) {
                Modifier.blur(chat.wallpaperBlur.dp)
            } else {
                Modifier
            }
            Image(
                bitmap = decoded,
                contentDescription = "Chat wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().then(blurModifier),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = (chat.wallpaperDim / 100f).coerceIn(0f, 0.85f))),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(preset.chatBackdropBrush(isDark)),
            )
        }
    }
}

/**
 * Synced Custom Gallery Wallpaper + Auto Bubble Palette + Blur/Dimness + Bubble Shapes + Quick Emoji Studio.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessengerThemeStudioSheet(
    chat: MessengerChat,
    onDismiss: () -> Unit,
    onSave: (
        themeName: String,
        quickReaction: String,
        wallpaperData: String,
        blur: Int,
        dim: Int,
        bubbleStyle: String,
        startHex: String,
        endHex: String,
    ) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalMessengerColors.current
    val strings = LocalMessengerStrings.current
    val haptic = rememberMessengerHaptic()

    var selectedTheme by remember { mutableStateOf(resolveMessengerTheme(chat.themeName)) }
    var quickEmoji by remember { mutableStateOf(chat.quickReactionEmoji.ifBlank { "👍" }) }
    var wallpaperData by remember { mutableStateOf(chat.customWallpaperData) }
    var blurVal by remember { mutableFloatStateOf(chat.wallpaperBlur.toFloat()) }
    var dimVal by remember { mutableFloatStateOf(chat.wallpaperDim.toFloat()) }
    var bubbleStyle by remember { mutableStateOf(MessengerBubbleStyle.fromId(chat.bubbleStyle)) }
    var autoStartHex by remember { mutableStateOf(chat.customBubbleStartHex) }
    var autoEndHex by remember { mutableStateOf(chat.customBubbleEndHex) }
    var autoMatchEnabled by remember { mutableStateOf(chat.customBubbleStartHex.isNotBlank()) }
    var isProcessingPhoto by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            isProcessingPhoto = true
            scope.launch {
                val triple = withContext(Dispatchers.IO) {
                    MediaCodecUtil.compressWallpaperWithPalette(context, uri)
                }
                isProcessingPhoto = false
                if (triple != null) {
                    wallpaperData = triple.first
                    autoStartHex = triple.second
                    autoEndHex = triple.third
                    autoMatchEnabled = true
                }
            }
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
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = strings.themeStudio,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = if (strings.isBangla) {
                    "গ্যালারি থেকে ওয়ালপেপার দিন—উভয়ের চ্যাটেই সিঙ্ক হবে এবং ছবির সাথে মিলিয়ে বাবল কালার সেট হবে!"
                } else {
                    "Upload a gallery wallpaper synced to everyone in this chat with automatic bubble color matching."
                },
                style = MaterialTheme.typography.bodySmall,
                color = ext.secondaryText,
            )

            // Live Mini Preview Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, ext.hairlineBorder, RoundedCornerShape(24.dp)),
            ) {
                MessengerWallpaperBackdrop(
                    chat = chat.copy(
                        themeName = selectedTheme.id,
                        customWallpaperData = wallpaperData,
                        wallpaperBlur = blurVal.toInt(),
                        wallpaperDim = dimVal.toInt(),
                        vanishMode = false,
                    ),
                    isDark = ext.isDark,
                )
                Column(
                    modifier = Modifier.fillMaxSize().padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ext.incomingBubble.copy(alpha = 0.9f),
                    ) {
                        Text("Hey! Love this theme 😍", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                    }
                    val outBrush = if (autoMatchEnabled && autoStartHex.isNotBlank() && autoEndHex.isNotBlank()) {
                        Brush.linearGradient(listOf(parseHexColorSafe(autoStartHex), parseHexColorSafe(autoEndHex)))
                    } else {
                        selectedTheme.outgoingBrush
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.End)
                            .clip(RoundedCornerShape(18.dp))
                            .background(outBrush)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text("Synced for both of us $quickEmoji", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Upload Gallery Wallpaper Button + Remove
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        haptic.tap()
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    enabled = !isProcessingPhoto,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("upload_gallery_wallpaper_btn"),
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isProcessingPhoto) "Processing..." else if (strings.isBangla) "গ্যালারি ওয়ালপেপার" else "Gallery Wallpaper",
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (wallpaperData.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            wallpaperData = ""
                            autoStartHex = ""
                            autoEndHex = ""
                            autoMatchEnabled = false
                        },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Wallpaper Blur & Dimness Sliders + Auto Palette Toggle
            if (wallpaperData.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ext.searchPillBg,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MessengerViolet, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (strings.isBangla) "ছবি থেকে অটো বাবল কালার" else "Auto-Match Bubble Colors",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f),
                            )
                            Switch(checked = autoMatchEnabled, onCheckedChange = { autoMatchEnabled = it })
                        }
                        Text("Blur: ${blurVal.toInt()} dp", style = MaterialTheme.typography.labelMedium, color = ext.secondaryText)
                        Slider(
                            value = blurVal,
                            onValueChange = { blurVal = it },
                            valueRange = 0f..24f,
                            colors = SliderDefaults.colors(thumbColor = MessengerBlue, activeTrackColor = MessengerBlue),
                        )
                        Text("Dimness: ${dimVal.toInt()}%", style = MaterialTheme.typography.labelMedium, color = ext.secondaryText)
                        Slider(
                            value = dimVal,
                            onValueChange = { dimVal = it },
                            valueRange = 0f..80f,
                            colors = SliderDefaults.colors(thumbColor = MessengerViolet, activeTrackColor = MessengerViolet),
                        )
                    }
                }
            }

            // Preset Messenger Themes
            Text("Preset Themes", style = MaterialTheme.typography.labelLarge, color = ext.secondaryText)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(MessengerChatTheme.entries) { theme ->
                    val chosen = theme == selectedTheme && !autoMatchEnabled
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ext.searchPillBg,
                        border = BorderStroke(1.5.dp, if (chosen) theme.accent else ext.hairlineBorder),
                        modifier = Modifier.clickable {
                            selectedTheme = theme
                            autoMatchEnabled = false
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(Modifier.size(20.dp).clip(CircleShape).background(theme.outgoingBrush))
                            Text(theme.label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Bubble Shapes
            Text("Bubble Style", style = MaterialTheme.typography.labelLarge, color = ext.secondaryText)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MessengerBubbleStyle.entries) { st ->
                    val active = st == bubbleStyle
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (active) MessengerBlue.copy(alpha = 0.2f) else ext.searchPillBg,
                        border = BorderStroke(1.dp, if (active) MessengerBlue else ext.hairlineBorder),
                        modifier = Modifier.clickable { bubbleStyle = st },
                    ) {
                        Text(
                            text = st.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (active) MessengerBlue else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        )
                    }
                }
            }

            // Quick Reaction Emoji
            Text("Quick Reaction Emoji", style = MaterialTheme.typography.labelLarge, color = ext.secondaryText)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(listOf("👍", "❤️", "🔥", "😂", "🎉", "✨", "😎")) { em ->
                    Surface(
                        shape = CircleShape,
                        color = if (quickEmoji == em) MessengerBlue.copy(alpha = 0.24f) else ext.searchPillBg,
                        border = BorderStroke(1.2.dp, if (quickEmoji == em) MessengerBlue else ext.hairlineBorder),
                        modifier = Modifier.size(44.dp).clickable { quickEmoji = em },
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text(em, fontSize = 20.sp) }
                    }
                }
            }

            Button(
                onClick = {
                    haptic.confirm()
                    onSave(
                        selectedTheme.id,
                        quickEmoji,
                        wallpaperData,
                        blurVal.toInt(),
                        dimVal.toInt(),
                        bubbleStyle.id,
                        if (autoMatchEnabled) autoStartHex else "",
                        if (autoMatchEnabled) autoEndHex else "",
                    )
                },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_chat_theme_btn"),
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (strings.isBangla) "উভয়ের জন্য সেভ করুন" else "Apply for Everyone", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessengerPollCreatorSheet(
    onDismiss: () -> Unit,
    onCreatePoll: (String, List<String>) -> Unit,
) {
    val ext = LocalMessengerColors.current
    var question by remember { mutableStateOf("") }
    val options = remember { mutableStateListOf("", "") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ext.elevatedSheet,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Create Chat Poll", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = question,
                onValueChange = { question = it },
                label = { Text("Ask a question") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            options.forEachIndexed { idx, opt ->
                OutlinedTextField(
                    value = opt,
                    onValueChange = { options[idx] = it },
                    label = { Text("Option ${idx + 1}") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (options.size < 4) {
                OutlinedButton(
                    onClick = { options.add("") },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("+ Add option")
                }
            }
            Button(
                onClick = {
                    val valid = options.map { it.trim() }.filter { it.isNotBlank() }
                    if (question.isNotBlank() && valid.size >= 2) {
                        onCreatePoll(question.trim(), valid)
                    }
                },
                enabled = question.isNotBlank() && options.count { it.isNotBlank() } >= 2,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Text("Send Poll", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessengerChatInfoSheet(
    chat: MessengerChat,
    currentUid: String,
    messages: List<MessengerMessage>,
    onDismiss: () -> Unit,
    onAudioCall: () -> Unit,
    onVideoCall: () -> Unit,
    onOpenThemeStudio: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleVanish: () -> Unit,
) {
    val ext = LocalMessengerColors.current
    val strings = LocalMessengerStrings.current
    val title = chat.displayTitle(currentUid)
    val starred = remember(messages, currentUid) { messages.filter { currentUid in it.starredByUids && !it.unsent } }
    val photos = remember(messages) { messages.filter { it.mediaType == "PHOTO" && it.mediaData.isNotBlank() && !it.unsent } }
    val isMuted = currentUid in chat.mutedByUids

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ext.elevatedSheet,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            MessengerAvatar(
                name = title,
                avatarData = chat.displayAvatar(currentUid),
                size = 80.dp,
                isOnline = !chat.isGroup,
                isGroup = chat.isGroup,
                groupEmoji = chat.groupEmoji,
            )
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            if (chat.isGroup) {
                Text("${chat.memberUids.size} members", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
            } else {
                Text("🔥 ${chat.streakDays} day streak · ${messages.size} messages", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
            }

            // Messenger 4-Circle Quick Action Row (Audio / Video / Theme / Mute)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                InfoCircleAction(Icons.Rounded.Call, strings.audioCall, onAudioCall)
                InfoCircleAction(Icons.Rounded.Videocam, strings.videoCall, onVideoCall)
                InfoCircleAction(Icons.Rounded.Palette, "Theme", onOpenThemeStudio)
                InfoCircleAction(Icons.Rounded.NotificationsOff, if (isMuted) "Unmute" else "Mute", onToggleMute)
            }

            // Vanish Mode Toggle Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ext.searchPillBg,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.VisibilityOff, contentDescription = null, tint = MessengerViolet)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.vanishMode, fontWeight = FontWeight.Bold)
                        Text("Disappearing messages & stealth backdrop", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                    }
                    Switch(checked = chat.vanishMode, onCheckedChange = { onToggleVanish() })
                }
            }

            // Shared Media Strip
            if (photos.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Shared Media (${photos.size})", style = MaterialTheme.typography.labelLarge, color = ext.secondaryText)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(photos.takeLast(10), key = { it.id }) { m ->
                            val bmp = remember(m.mediaData) { MediaCodecUtil.decodeDataUri(m.mediaData) }
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = "Shared photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(74.dp).clip(RoundedCornerShape(14.dp)),
                                )
                            }
                        }
                    }
                }
            }

            // Starred Vault
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(18.dp))
                    Text("Starred Messages (${starred.size})", style = MaterialTheme.typography.labelLarge, color = ext.secondaryText)
                }
                if (starred.isEmpty()) {
                    Text("Long-press any message to star it here.", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                } else {
                    starred.takeLast(5).forEach { msg ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ext.searchPillBg,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "${msg.senderName}: ${msg.text.ifBlank { msg.mediaType }}",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            }

            if (chat.pinnedMessagePreview.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MessengerBlue.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.PushPin, contentDescription = null, tint = MessengerBlue, modifier = Modifier.size(16.dp))
                        Text(chat.pinnedMessagePreview, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun InfoCircleAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val ext = LocalMessengerColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = CircleShape,
            color = ext.searchPillBg,
            border = BorderStroke(0.8.dp, ext.hairlineBorder),
            modifier = Modifier.size(48.dp).clickable(onClick = onClick),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
    }
}
