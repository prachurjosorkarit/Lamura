package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaCodecUtil
import com.example.data.model.AiTextUiState
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.ui.components.ChatPinnedMessageBanner
import com.example.ui.components.ChatPollMessageCard
import com.example.ui.components.ChatSmartReplyStrip
import com.example.ui.components.ChatStreakPill
import com.example.ui.components.ChatThemeStudioSheet
import com.example.ui.components.ChatWallpaperBackdropLayer
import com.example.ui.components.CreateChatPollSheet
import com.example.ui.components.MessengerChatInfoSheet
import com.example.ui.components.RotatingNeonAvatar
import com.example.ui.components.chatBubbleSurfaceStyle
import com.example.ui.components.resolveBubbleCornerShape
import com.example.ui.components.resolveChatVisualStyle
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.BanglaTokPurple
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.TikTokHotPink
import com.example.ui.theme.rememberBanglaTokHaptic
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun InboxAndChatContainerScreen(
    viewModel: LumoraViewModel,
    activeChatId: String?,
    onOpenChat: (String) -> Unit,
    onCloseChat: () -> Unit,
) {
    if (activeChatId != null) {
        ChatDetailScreen(
            chatId = activeChatId,
            viewModel = viewModel,
            onBack = onCloseChat,
        )
    } else {
        InboxListScreen(
            viewModel = viewModel,
            onOpenChat = onOpenChat,
        )
    }
}

@Composable
fun InboxListScreen(
    viewModel: LumoraViewModel,
    onOpenChat: (String) -> Unit,
) {
    val chats by viewModel.chats.collectAsState()
    val users by viewModel.users.collectAsState()
    val ext = LocalLumoraColors.current
    val strings = LocalAppStrings.current
    val haptic = rememberBanglaTokHaptic()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "inbox_header") {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (strings.isBangla) "চ্যাট স্টুডিও ইনবক্স" else "Chat Studio Inbox",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = if (strings.isBangla) {
                            "কাস্টম গ্যালারি ওয়ালপেপার, পোল, স্ট্রিক ও ভ্যানিশ মোড"
                        } else {
                            "Synced gallery wallpapers, polls, streaks & vanish mode"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryText,
                    )
                }
            }
        }

        // Creators Row to start instant chat (including Self-Notes Studio chat!)
        item(key = "creators_row") {
            Text(
                text = if (strings.isBangla) "চ্যাট শুরু করুন" else "Start a Chat",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(users, key = { it.uid.ifBlank { it.id } }) { peer ->
                    val isMe = peer.uid == viewModel.currentUid
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(72.dp)
                            .clickable {
                                haptic.tap()
                                viewModel.startChatWith(peer, onOpenChat)
                            }
                            .testTag("start_chat_${peer.uid.take(6)}"),
                    ) {
                        RotatingNeonAvatar(
                            name = peer.displayName,
                            avatarData = peer.avatarData,
                            size = 56.dp,
                            hasActiveStory = true,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isMe) (if (strings.isBangla) "নিজের চ্যাট" else "My Studio") else peer.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        if (chats.isEmpty()) {
            item(key = "empty_chats") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.hairlineBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("💬", fontSize = 36.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (strings.isBangla) "উপর থেকে যেকোনো প্রোফাইলে ট্যাপ করে চ্যাট স্টুডিও চালু করুন" else "Tap any creator above (or My Studio) to open Chat Studio",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryText,
                        )
                    }
                }
            }
        } else {
            items(chats, key = { it.id }) { chat ->
                val peerName = if (chat.memberUids.size <= 1) {
                    if (strings.isBangla) "আমার চ্যাট স্টুডিও" else "My Chat Studio"
                } else {
                    chat.peerName(viewModel.currentUid)
                }
                val peerAvatar = chat.peerAvatar(viewModel.currentUid)

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        0.9.dp,
                        if (chat.vanishMode) AuroraCyan.copy(alpha = 0.55f) else ext.hairlineBorder,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            haptic.tap()
                            onOpenChat(chat.id)
                        }
                        .testTag("chat_thread_card_${chat.id.take(8)}"),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        RotatingNeonAvatar(name = peerName, avatarData = peerAvatar, size = 50.dp, hasActiveStory = chat.customWallpaperData.isNotBlank())
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(peerName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (chat.vanishMode) {
                                    Text("👻", fontSize = 13.sp)
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = chat.lastMessage.ifBlank { "Tap to chat" },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (chat.streakDays > 0) {
                            ChatStreakPill(streakDays = chat.streakDays)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    chatId: String,
    viewModel: LumoraViewModel,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val chats by viewModel.chats.collectAsState()
    val chat = remember(chats, chatId) { chats.firstOrNull { it.id == chatId } }
    val messages by viewModel.observeChatMessages(chatId).collectAsState(initial = emptyList())
    val translatedMap by viewModel.translatedItems.collectAsState()
    val translatingKey by viewModel.translatingKey.collectAsState()
    val aiCoachState by viewModel.aiChatCoachState.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current
    val strings = LocalAppStrings.current
    val haptic = rememberBanglaTokHaptic()
    val listState = rememberLazyListState()

    val visualStyle = remember(chat) { resolveChatVisualStyle(chat) }
    val hasWallpaper = visualStyle.customWallpaperData.isNotBlank()
    val peerName = when {
        chat == null -> "Chat"
        chat.memberUids.size <= 1 -> if (strings.isBangla) "আমার চ্যাট স্টুডিও" else "My Chat Studio"
        else -> chat.peerName(viewModel.currentUid)
    }
    val peerAvatar = chat?.peerAvatar(viewModel.currentUid).orEmpty()

    var inputText by remember { mutableStateOf("") }
    var replyPreview by remember { mutableStateOf("") }
    var showExtraStrip by remember { mutableStateOf(false) }
    var showThemeStudio by remember { mutableStateOf(false) }
    var showCreatePoll by remember { mutableStateOf(false) }
    var showChatInfo by remember { mutableStateOf(false) }
    var actionMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var highlightedMessageId by remember { mutableStateOf<String?>(null) }

    val lastIncomingText = remember(messages, viewModel.currentUid) {
        messages.lastOrNull { it.senderUid != viewModel.currentUid && it.text.isNotBlank() }?.text
            ?: messages.lastOrNull { it.text.isNotBlank() }?.text.orEmpty()
    }

    LaunchedEffect(highlightedMessageId) {
        if (highlightedMessageId != null) {
            delay(1800)
            highlightedMessageId = null
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && chat != null) {
            scope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    MediaCodecUtil.compressImageToDataUri(context, uri, maxDimension = 840, quality = 74, maxBytes = 420_000)
                }
                if (encoded != null) {
                    viewModel.sendChatMessage(chat = chat, text = "📷 Photo", mediaData = encoded, mediaType = "PHOTO")
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (chat?.vanishMode == true) Color(0xFF06060D) else MaterialTheme.colorScheme.background),
    ) {
        // v3.1 Synced Gallery Wallpaper Layer with Blur & Dimness
        ChatWallpaperBackdropLayer(
            visualStyle = visualStyle,
            vanishMode = chat?.vanishMode == true,
            isDark = ext.isDark,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding(),
        ) {
            // Floating Frosted Glass Chat Header
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = if (chat?.vanishMode == true) Color(0xD9100C24) else ext.glassSurface,
                border = BorderStroke(
                    1.dp,
                    if (chat?.vanishMode == true) AuroraCyan.copy(alpha = 0.65f) else ext.hairlineBorder,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    RotatingNeonAvatar(name = peerName, avatarData = peerAvatar, size = 38.dp, hasActiveStory = hasWallpaper)
                    Spacer(Modifier.width(8.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showChatInfo = true },
                    ) {
                        Text(peerName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (chat != null && chat.streakDays > 0) {
                                ChatStreakPill(streakDays = chat.streakDays)
                            }
                            if (chat?.vanishMode == true) {
                                Text("👻 Vanish ON", style = MaterialTheme.typography.labelSmall, color = AuroraCyan, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    IconButton(
                        onClick = { chat?.let { viewModel.toggleVanishMode(it, messages) } },
                        modifier = Modifier.testTag("header_vanish_toggle"),
                    ) {
                        Icon(
                            Icons.Rounded.VisibilityOff,
                            contentDescription = strings.vanishMode,
                            tint = if (chat?.vanishMode == true) AuroraCyan else ext.secondaryText,
                        )
                    }
                    IconButton(
                        onClick = { showThemeStudio = true },
                        modifier = Modifier.testTag("header_chat_studio_button"),
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = "Chat Theme Studio", tint = visualStyle.accent)
                    }
                    IconButton(
                        onClick = { showChatInfo = true },
                        modifier = Modifier.testTag("header_chat_info_button"),
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = "Chat Info")
                    }
                }
            }

            // Pinned Message Banner
            if (chat != null && chat.pinnedMessageId.isNotBlank()) {
                ChatPinnedMessageBanner(
                    preview = chat.pinnedMessagePreview,
                    accent = visualStyle.accent,
                    isDark = ext.isDark,
                    onJumpToPinned = {
                        val idx = messages.indexOfFirst { it.id == chat.pinnedMessageId }
                        if (idx >= 0) {
                            highlightedMessageId = chat.pinnedMessageId
                            scope.launch { listState.animateScrollToItem(idx) }
                        }
                    },
                    onUnpin = { viewModel.clearPinnedMessage(chat.id) },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                )
            }

            // Message Stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(messages, key = { it.id }) { msg ->
                    val isMine = msg.senderUid == viewModel.currentUid
                    val isStarred = viewModel.currentUid in msg.starredByUids
                    val isHighlighted = highlightedMessageId == msg.id
                    val tKey = "msg_${msg.id}"
                    val translated = translatedMap[tKey]

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                    ) {
                        Column(
                            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
                            modifier = Modifier.widthIn(max = 296.dp),
                        ) {
                            if (msg.mediaType == "POLL" && msg.pollOptions.isNotEmpty()) {
                                ChatPollMessageCard(
                                    message = msg,
                                    currentUserId = viewModel.currentUid,
                                    isMine = isMine,
                                    accent = visualStyle.accent,
                                    onVote = { optIdx ->
                                        viewModel.voteChatPoll(chatId, msg, optIdx)
                                    },
                                )
                            } else {
                                val bubbleShape = resolveBubbleCornerShape(
                                    style = visualStyle.bubbleStyle,
                                    isMine = isMine,
                                    groupedWithPrev = false,
                                    groupedWithNext = false,
                                )
                                Box(
                                    modifier = Modifier
                                        .chatBubbleSurfaceStyle(
                                            isMine = isMine,
                                            unsent = false,
                                            shape = bubbleShape,
                                            visualStyle = visualStyle,
                                            isDark = ext.isDark,
                                            hairlineColor = ext.hairlineBorder,
                                            hasWallpaper = hasWallpaper,
                                            incomingFallbackBg = MaterialTheme.colorScheme.surfaceVariant,
                                        )
                                        .then(
                                            if (isHighlighted) {
                                                Modifier.border(2.dp, AuroraCyan, bubbleShape)
                                            } else {
                                                Modifier
                                            },
                                        )
                                        .combinedClickable(
                                            onClick = { actionMessage = msg },
                                            onLongClick = {
                                                haptic.doubleTap()
                                                actionMessage = msg
                                            },
                                        )
                                        .padding(horizontal = 13.dp, vertical = 9.dp),
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        if (msg.replyToPreview.isNotBlank()) {
                                            Text(
                                                text = "↩ ${msg.replyToPreview}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isMine) Color.White.copy(alpha = 0.78f) else ext.secondaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        if (msg.mediaData.isNotBlank()) {
                                            val bmp = remember(msg.mediaData) { MediaCodecUtil.decodeDataUri(msg.mediaData) }
                                            if (bmp != null) {
                                                Image(
                                                    bitmap = bmp,
                                                    contentDescription = "Shared photo",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(175.dp)
                                                        .clip(RoundedCornerShape(14.dp)),
                                                )
                                            }
                                        }
                                        if (msg.text.isNotBlank()) {
                                            Text(
                                                text = if (msg.vanish) "👻 ${msg.text}" else msg.text,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                        if (!translated.isNullOrBlank()) {
                                            Text(
                                                text = "✨ $translated",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isMine) AuroraCyan else visualStyle.accent,
                                            )
                                        }
                                    }
                                }
                            }

                            // Reactions & Star Indicator row
                            if (msg.reactions.isNotEmpty() || isStarred) {
                                Row(
                                    modifier = Modifier.padding(top = 3.dp, start = 4.dp, end = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    msg.reactions.values.distinct().forEach { emoji ->
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                            border = BorderStroke(0.6.dp, ext.hairlineBorder),
                                        ) {
                                            Text(emoji, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                    if (isStarred) {
                                        Icon(Icons.Rounded.Star, contentDescription = "Starred", tint = AmberGold, modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Gemini AI Smart Reply Coach output strip
            when (val coach = aiCoachState) {
                is AiTextUiState.Loading -> {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = AuroraCyan)
                        Text("Gemini AI Coach thinking...", style = MaterialTheme.typography.labelSmall, color = AuroraCyan)
                    }
                }
                is AiTextUiState.Streaming, is AiTextUiState.Success -> {
                    val raw = if (coach is AiTextUiState.Streaming) coach.text else (coach as AiTextUiState.Success).text
                    val lines = raw.lines().map { it.trim().trimStart('-', '*', '•', '1', '2', '3', '.', ' ') }.filter { it.isNotBlank() }.take(3)
                    if (lines.isNotEmpty()) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(lines) { suggestion ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = BanglaTokPurple.copy(alpha = 0.30f),
                                    border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.6f)),
                                    modifier = Modifier.clickable {
                                        chat?.let { c ->
                                            viewModel.sendChatMessage(c, suggestion, replyToPreview = replyPreview)
                                            replyPreview = ""
                                            viewModel.clearAiChatCoach()
                                        }
                                    },
                                ) {
                                    Text(
                                        text = "✨ $suggestion",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                is AiTextUiState.Error -> {
                    Text(
                        text = coach.message,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFF8A80),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 3.dp),
                    )
                }
                AiTextUiState.Idle -> Unit
            }

            // Extra Media & Poll Strip
            AnimatedVisibility(visible = showExtraStrip) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ext.glassSurface,
                        border = BorderStroke(0.8.dp, ext.hairlineBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                showExtraStrip = false
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                            .testTag("chat_send_photo_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = visualStyle.accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (strings.isBangla) "গ্যালারি ফটো" else "Photo", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ext.glassSurface,
                        border = BorderStroke(0.8.dp, ext.hairlineBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                showExtraStrip = false
                                showCreatePoll = true
                            }
                            .testTag("chat_create_poll_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.BarChart, contentDescription = null, tint = visualStyle.accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (strings.isBangla) "পোল তৈরি" else "Create Poll", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BanglaTokPurple.copy(alpha = 0.25f),
                        border = BorderStroke(0.8.dp, AuroraCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                showExtraStrip = false
                                viewModel.generateAiChatReplies(lastIncomingText)
                            }
                            .testTag("chat_ai_coach_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("AI Coach", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Quick Bangla & English Smart Reply Chips
            AnimatedVisibility(visible = chat != null && inputText.isEmpty() && !showExtraStrip) {
                ChatSmartReplyStrip(
                    lastIncomingText = lastIncomingText,
                    accent = visualStyle.accent,
                    isDark = ext.isDark,
                    hasWallpaper = hasWallpaper,
                    onSelectChip = { chipText ->
                        chat?.let { c ->
                            haptic.tap()
                            viewModel.sendChatMessage(c, chipText, replyToPreview = replyPreview)
                            replyPreview = ""
                        }
                    },
                )
            }

            // Reply Preview Bar
            AnimatedVisibility(visible = replyPreview.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null, tint = visualStyle.accent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(replyPreview, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Icon(Icons.Rounded.Close, contentDescription = "Cancel reply", modifier = Modifier.size(16.dp).clickable { replyPreview = "" })
                }
            }

            // Floating Frosted Glass Composer
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = ext.glassSurface,
                border = BorderStroke(1.dp, ext.hairlineBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { showExtraStrip = !showExtraStrip },
                        modifier = Modifier.testTag("chat_plus_tools_button"),
                    ) {
                        Icon(
                            if (showExtraStrip) Icons.Rounded.Close else Icons.Rounded.Add,
                            contentDescription = "Tools",
                            tint = visualStyle.accent,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp),
                    ) {
                        if (inputText.isEmpty()) {
                            Text(
                                text = if (chat?.vanishMode == true) {
                                    if (strings.isBangla) "👻 ভ্যানিশ মেসেজ লিখুন..." else "👻 Send vanishing message..."
                                } else {
                                    if (strings.isBangla) "মেসেজ লিখুন..." else "Message..."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.secondaryText,
                            )
                        }
                        BasicTextField(
                            value = inputText,
                            onValueChange = { inputText = it.take(2000) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(visualStyle.accent),
                            modifier = Modifier.fillMaxWidth().testTag("chat_message_input"),
                        )
                    }
                    IconButton(
                        onClick = {
                            val trimmed = inputText.trim()
                            if (trimmed.isNotEmpty() && chat != null) {
                                haptic.tap()
                                viewModel.sendChatMessage(chat, trimmed, replyToPreview = replyPreview)
                                inputText = ""
                                replyPreview = ""
                            }
                        },
                        modifier = Modifier.testTag("chat_send_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(visualStyle.outgoingBrush),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    // Message Action Sheet (React, Reply, Pin, Star, Gemini AI Translate)
    actionMessage?.let { targetMsg ->
        val isStarred = viewModel.currentUid in targetMsg.starredByUids
        val isPinned = chat?.pinnedMessageId == targetMsg.id
        ModalBottomSheet(
            onDismissRequest = { actionMessage = null },
            containerColor = ext.elevatedSheet,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    listOf("❤️", "😂", "🔥", "😮", "👍").forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 26.sp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    viewModel.toggleMessageReaction(chatId, targetMsg, emoji)
                                    actionMessage = null
                                }
                                .padding(8.dp),
                        )
                    }
                }
                MessageSheetRow(Icons.AutoMirrored.Rounded.Reply, if (strings.isBangla) "রিপ্লাই দিন" else "Reply") {
                    replyPreview = targetMsg.text.ifBlank { "Media" }.take(80)
                    actionMessage = null
                }
                MessageSheetRow(Icons.Rounded.PushPin, if (isPinned) "Unpin Message" else "Pin Message") {
                    chat?.let { viewModel.togglePinMessage(it, targetMsg) }
                    actionMessage = null
                }
                MessageSheetRow(
                    if (isStarred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    if (isStarred) "Remove Star" else "Star Favorite",
                ) {
                    viewModel.toggleStarMessage(chatId, targetMsg)
                    actionMessage = null
                }
                if (targetMsg.text.isNotBlank()) {
                    MessageSheetRow(
                        Icons.Rounded.Translate,
                        if (translatingKey == "msg_${targetMsg.id}") "Translating..." else "${strings.translateAi} (Gemini)",
                    ) {
                        viewModel.translateContent("msg_${targetMsg.id}", targetMsg.text)
                        actionMessage = null
                    }
                }
            }
        }
    }

    // Chat Theme & Synced Gallery Wallpaper Studio Sheet (from ChatStudioComponents.kt)
    if (showThemeStudio && chat != null) {
        ChatThemeStudioSheet(
            chat = chat,
            onDismiss = { showThemeStudio = false },
            onApply = { themeName, wallpaperData, blur, dim, bubbleStyle, startHex, endHex ->
                viewModel.applyChatStudioTheme(
                    chatId = chat.id,
                    themeName = themeName,
                    customWallpaperData = wallpaperData,
                    wallpaperBlur = blur,
                    wallpaperDim = dim,
                    bubbleStyle = bubbleStyle,
                    customBubbleStartHex = startHex,
                    customBubbleEndHex = endHex,
                )
                showThemeStudio = false
            },
        )
    }

    // Interactive Create Poll Sheet (from ChatStudioComponents.kt)
    if (showCreatePoll && chat != null) {
        CreateChatPollSheet(
            accent = visualStyle.accent,
            onDismiss = { showCreatePoll = false },
            onCreatePoll = { q, opts ->
                viewModel.sendChatPoll(chat, q, opts)
                showCreatePoll = false
            },
        )
    }

    // Chat Info Sheet (Shared Stats, Starred Vault, Vanish Mode, Theme Studio shortcut)
    if (showChatInfo && chat != null) {
        MessengerChatInfoSheet(
            chat = chat,
            peerName = peerName,
            peerAvatar = peerAvatar,
            messages = messages,
            currentUid = viewModel.currentUid,
            onDismiss = { showChatInfo = false },
            onOpenChatStudio = { showThemeStudio = true },
            onToggleVanishMode = { viewModel.toggleVanishMode(chat, messages) },
            onJumpToMessage = { target ->
                val idx = messages.indexOfFirst { it.id == target.id }
                if (idx >= 0) {
                    highlightedMessageId = target.id
                    scope.launch { listState.animateScrollToItem(idx) }
                }
            },
        )
    }
}

@Composable
private fun MessageSheetRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(icon, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(20.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}
