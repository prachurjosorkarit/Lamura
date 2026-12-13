package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Videocam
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.MediaCodecUtil
import com.example.data.model.AiAssistUiState
import com.example.data.model.MessengerChat
import com.example.data.model.MessengerMessage
import com.example.data.model.MessengerUser
import com.example.ui.components.MessengerAvatar
import com.example.ui.components.MessengerBubbleStyle
import com.example.ui.components.MessengerChatInfoSheet
import com.example.ui.components.MessengerPollCreatorSheet
import com.example.ui.components.MessengerThemeStudioSheet
import com.example.ui.components.MessengerWallpaperBackdrop
import com.example.ui.components.formatCallDuration
import com.example.ui.components.resolveMessengerTheme
import com.example.ui.theme.LocalMessengerColors
import com.example.ui.theme.LocalMessengerStrings
import com.example.ui.theme.MessengerBlue
import com.example.ui.theme.MessengerCoral
import com.example.ui.theme.MessengerViolet
import com.example.ui.theme.TabularTimeStyle
import com.example.ui.theme.parseHexColorSafe
import com.example.ui.theme.rememberMessengerHaptic
import com.example.viewmodel.MessengerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MessengerThreadScreen(
    viewModel: MessengerViewModel,
    chatId: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalMessengerColors.current
    val strings = LocalMessengerStrings.current
    val haptic = rememberMessengerHaptic()

    val chats by viewModel.chats.collectAsState()
    val users by viewModel.users.collectAsState()
    val aiReplyState by viewModel.aiReplyState.collectAsState()
    val translatedMap by viewModel.translatedMessages.collectAsState()
    val translatingId by viewModel.translatingMsgId.collectAsState()

    val chat = chats.firstOrNull { it.id == chatId }
    val messagesFlow = remember(chatId) { viewModel.observeMessages(chatId) }
    val messages by messagesFlow.collectAsState(initial = emptyList())

    var draftText by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<MessengerMessage?>(null) }
    var selectedMessage by remember { mutableStateOf<MessengerMessage?>(null) }
    var showChatInfo by remember { mutableStateOf(false) }
    var showThemeStudio by remember { mutableStateOf(false) }
    var showPollCreator by remember { mutableStateOf(false) }
    var showMoreDrawer by remember { mutableStateOf(false) }
    var isRecordingVoice by remember { mutableStateOf(false) }
    var recordingSec by remember { mutableIntStateOf(0) }
    var playingVoiceId by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()

    BackHandler {
        if (isRecordingVoice) {
            viewModel.voiceEngine.stopRecordingAndDiscard()
            isRecordingVoice = false
        } else {
            onBack()
        }
    }

    // Mark read & clear typing on exit
    LaunchedEffect(chat?.id, messages.size) {
        if (chat != null) {
            viewModel.markChatRead(chat)
        }
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    LaunchedEffect(draftText, chat?.id) {
        if (chat != null) {
            viewModel.setTyping(chat, draftText.isNotBlank())
        }
    }

    DisposableEffect(chatId) {
        onDispose {
            chat?.let { viewModel.setTyping(it, false) }
            viewModel.voiceEngine.stopPlayback()
            viewModel.voiceEngine.stopRecordingAndDiscard()
        }
    }

    LaunchedEffect(isRecordingVoice) {
        if (isRecordingVoice) {
            recordingSec = 0
            while (isRecordingVoice) {
                delay(1000L)
                recordingSec++
                if (recordingSec >= 45) {
                    val encoded = viewModel.voiceEngine.stopRecordingAndEncode()
                    isRecordingVoice = false
                    if (encoded != null && chat != null) {
                        viewModel.sendMessage(chat, "Voice note", encoded.first, "VOICE", encoded.second)
                    }
                }
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && chat != null) {
            scope.launch {
                val dataUri = withContext(Dispatchers.IO) {
                    MediaCodecUtil.compressImageToDataUri(context, uri, maxDimension = 960, quality = 78)
                }
                if (dataUri != null) {
                    viewModel.sendMessage(chat, "", dataUri, "PHOTO")
                }
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            if (viewModel.voiceEngine.startRecording()) {
                isRecordingVoice = true
            }
        } else {
            viewModel.showStatus("Microphone permission needed for voice notes.")
        }
    }

    if (chat == null) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val title = chat.displayTitle(viewModel.currentUid)
    val peerUid = chat.peerUid(viewModel.currentUid)
    val peerUser = users.firstOrNull { (it.uid.ifBlank { it.id }) == peerUid }
        ?: MessengerUser(id = peerUid, uid = peerUid, displayName = title, avatarData = chat.displayAvatar(viewModel.currentUid))
    val isOtherTyping = chat.typingUids.any { it != viewModel.currentUid }
    val presetTheme = resolveMessengerTheme(chat.themeName)
    val accentColor = if (chat.customBubbleStartHex.isNotBlank()) {
        parseHexColorSafe(chat.customBubbleStartHex, presetTheme.accent)
    } else {
        presetTheme.accent
    }
    val outgoingBrush = if (chat.vanishMode) {
        Brush.linearGradient(listOf(Color(0xFF4C1D95), Color(0xFF7C3AED)))
    } else if (chat.customBubbleStartHex.isNotBlank() && chat.customBubbleEndHex.isNotBlank()) {
        Brush.linearGradient(listOf(parseHexColorSafe(chat.customBubbleStartHex), parseHexColorSafe(chat.customBubbleEndHex)))
    } else {
        presetTheme.outgoingBrush
    }
    val bubbleStyle = MessengerBubbleStyle.fromId(chat.bubbleStyle)
    val quickReplies = if (strings.isBangla) {
        listOf("হ্যাঁ, ঠিক আছে 👍", "এখনই আসছি ✨", "কল দিচ্ছি 📞", "অনেক সুন্দর 😍")
    } else {
        listOf("Sounds great 👍", "On my way ✨", "Calling you 📞", "Love it 😍")
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MessengerWallpaperBackdrop(chat = chat, isDark = ext.isDark)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            // iOS Frosted Glass Messenger Top Bar
            Surface(
                color = if (chat.vanishMode) Color(0xCC0D091C) else ext.glassSurface,
                border = BorderStroke(0.6.dp, ext.hairlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { haptic.tap(); onBack() }, modifier = Modifier.testTag("thread_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = accentColor)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { haptic.tap(); showChatInfo = true },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MessengerAvatar(
                            name = title,
                            avatarData = chat.displayAvatar(viewModel.currentUid),
                            size = 40.dp,
                            isOnline = !chat.isGroup && peerUser.activeStatus,
                            isGroup = chat.isGroup,
                            groupEmoji = chat.groupEmoji,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = when {
                                    isOtherTyping -> strings.typing
                                    chat.vanishMode -> "👻 ${strings.vanishMode}"
                                    chat.isGroup -> "${chat.memberUids.size} members"
                                    peerUser.activeStatus -> strings.activeNow
                                    else -> "PS Messenger"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isOtherTyping) accentColor else ext.secondaryText,
                            )
                        }
                    }
                    IconButton(
                        onClick = { haptic.tap(); viewModel.startCallWithUser(peerUser, "AUDIO", chat.id) },
                        modifier = Modifier.testTag("thread_audio_call_btn"),
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = "Audio call", tint = accentColor)
                    }
                    IconButton(
                        onClick = { haptic.tap(); viewModel.startCallWithUser(peerUser, "VIDEO", chat.id) },
                        modifier = Modifier.testTag("thread_video_call_btn"),
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = "Video call", tint = accentColor)
                    }
                    IconButton(
                        onClick = { haptic.tap(); showChatInfo = true },
                        modifier = Modifier.testTag("thread_info_btn"),
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = "Chat info", tint = accentColor)
                    }
                }
            }

            // Pinned Message Banner
            if (chat.pinnedMessagePreview.isNotBlank()) {
                Surface(
                    color = ext.glassSurface,
                    border = BorderStroke(0.6.dp, ext.hairlineBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.PushPin, contentDescription = null, tint = accentColor, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = chat.pinnedMessagePreview,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { viewModel.pinMessage(chat.id, "", "") }, modifier = Modifier.size(26.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Unpin", modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }

            // Messages Stream
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (messages.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            MessengerAvatar(
                                name = title,
                                avatarData = chat.displayAvatar(viewModel.currentUid),
                                size = 76.dp,
                                isOnline = !chat.isGroup && peerUser.activeStatus,
                                isGroup = chat.isGroup,
                                groupEmoji = chat.groupEmoji,
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Say hello on PS Messenger 👋", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    val isMine = msg.senderUid == viewModel.currentUid
                    val isLastMsg = msg.id == messages.lastOrNull()?.id
                    val peerLastRead = chat.lastReadBy.entries.firstOrNull { it.key != viewModel.currentUid }?.value ?: 0L
                    val isSeen = isMine && isLastMsg && peerLastRead >= (msg.createdAt?.toDate()?.time ?: Long.MAX_VALUE)

                    if (msg.mediaType == "CALL") {
                        // Centered Messenger Call Summary Pill
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ext.glassSurface,
                                border = BorderStroke(0.8.dp, ext.hairlineBorder),
                            ) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                )
                            }
                        }
                    } else {
                        MessengerMessageBubbleRow(
                            msg = msg,
                            isMine = isMine,
                            showSenderName = chat.isGroup && !isMine,
                            outgoingBrush = outgoingBrush,
                            accentColor = accentColor,
                            bubbleStyle = bubbleStyle,
                            isPlayingVoice = playingVoiceId == msg.id,
                            translatedText = translatedMap[msg.id],
                            isTranslating = translatingId == msg.id,
                            isSeen = isSeen,
                            currentUid = viewModel.currentUid,
                            onLongPress = { haptic.heavy(); selectedMessage = msg },
                            onToggleVoicePlay = {
                                val started = viewModel.voiceEngine.togglePlayback(msg.id, msg.mediaData) {
                                    playingVoiceId = null
                                }
                                playingVoiceId = if (started) msg.id else null
                            },
                            onVotePoll = { optIdx -> haptic.tap(); viewModel.votePoll(chat.id, msg, optIdx) },
                        )
                    }
                }

                if (isOtherTyping) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = ext.incomingBubble,
                        ) {
                            Text(
                                text = "•••",
                                style = MaterialTheme.typography.titleMedium,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            // Gemini AI Smart Reply Suggestions Panel
            when (val ai = aiReplyState) {
                is AiAssistUiState.Streaming, is AiAssistUiState.Success -> {
                    val raw = if (ai is AiAssistUiState.Streaming) ai.partialText else (ai as AiAssistUiState.Success).resultText
                    val lines = raw.lines().map { it.trim().trimStart('-', '*', '•', '1', '2', '3', '.', ' ') }.filter { it.isNotBlank() }.take(3)
                    Surface(
                        color = ext.glassSurface,
                        border = BorderStroke(0.8.dp, MessengerViolet.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MessengerViolet, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.aiReplies, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                IconButton(onClick = { viewModel.clearAiReplyState() }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close", modifier = Modifier.size(15.dp))
                                }
                            }
                            if (lines.isEmpty()) {
                                Text("Thinking...", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                            } else {
                                lines.forEach { suggestion ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MessengerViolet.copy(alpha = 0.16f),
                                        modifier = Modifier.fillMaxWidth().clickable {
                                            draftText = suggestion
                                            viewModel.clearAiReplyState()
                                        },
                                    ) {
                                        Text(suggestion, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                is AiAssistUiState.Error -> {
                    Text(
                        text = ai.message,
                        color = MessengerCoral,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
                    )
                }
                else -> Unit
            }

            // Quick Bangla/English Reply Chips + AI Coach Trigger
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MessengerViolet.copy(alpha = 0.22f),
                        border = BorderStroke(0.9.dp, MessengerViolet.copy(alpha = 0.55f)),
                        modifier = Modifier.clickable {
                            haptic.tap()
                            val lastIn = messages.lastOrNull { it.senderUid != viewModel.currentUid && it.text.isNotBlank() }?.text.orEmpty()
                            viewModel.generateSmartReplies(lastIn)
                        }.testTag("ai_reply_coach_chip"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MessengerViolet, modifier = Modifier.size(14.dp))
                            Text(strings.aiReplies, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                items(quickReplies) { chip ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ext.glassSurface,
                        border = BorderStroke(0.7.dp, ext.hairlineBorder),
                        modifier = Modifier.clickable {
                            haptic.tap()
                            viewModel.sendMessage(chat, chip)
                        },
                    ) {
                        Text(chip, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }

            // Reply-To Preview Strip
            replyTarget?.let { target ->
                Surface(
                    color = ext.glassSurface,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${target.senderName}: ${target.text.ifBlank { target.mediaType }}",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { replyTarget = null }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cancel reply", modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }

            // Messenger iOS-Glass Bottom Composer Bar
            Surface(
                color = if (chat.vanishMode) Color(0xDD0D091C) else ext.glassSurface,
                border = BorderStroke(0.6.dp, ext.hairlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (isRecordingVoice) {
                    // Live Voice Note Recording Bar
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = {
                                viewModel.voiceEngine.stopRecordingAndDiscard()
                                isRecordingVoice = false
                            },
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Cancel recording", tint = MessengerCoral)
                        }
                        Box(Modifier.size(10.dp).clip(CircleShape).background(MessengerCoral))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Recording voice note · ${formatCallDuration(recordingSec)}",
                            style = TabularTimeStyle,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            shape = CircleShape,
                            color = accentColor,
                            modifier = Modifier
                                .size(42.dp)
                                .clickable {
                                    haptic.confirm()
                                    val encoded = viewModel.voiceEngine.stopRecordingAndEncode()
                                    isRecordingVoice = false
                                    if (encoded != null) {
                                        viewModel.sendMessage(chat, "Voice note", encoded.first, "VOICE", encoded.second)
                                    } else {
                                        viewModel.showStatus("Voice note too short or failed.")
                                    }
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Stop, contentDescription = "Send voice note", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { haptic.tap(); showMoreDrawer = true }, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Rounded.AddCircle, contentDescription = "More actions", tint = accentColor)
                        }
                        IconButton(
                            onClick = {
                                haptic.tap()
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Photo", tint = accentColor)
                        }
                        IconButton(
                            onClick = {
                                haptic.tap()
                                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    if (viewModel.voiceEngine.startRecording()) isRecordingVoice = true
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier.size(40.dp).testTag("voice_record_btn"),
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = "Voice note", tint = accentColor)
                        }

                        // Rounded iOS Pill Input Field
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = ext.searchPillBg,
                            border = BorderStroke(0.7.dp, ext.hairlineBorder),
                            modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                if (draftText.isEmpty()) {
                                    Text(
                                        text = if (chat.vanishMode) "Vanish message..." else "Message",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.secondaryText,
                                    )
                                }
                                BasicTextField(
                                    value = draftText,
                                    onValueChange = { draftText = it },
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                    cursorBrush = SolidColor(accentColor),
                                    maxLines = 4,
                                    modifier = Modifier.fillMaxWidth().testTag("message_composer_input"),
                                )
                            }
                        }

                        // Classic Messenger: Quick-Reaction Emoji when empty, Send Arrow when typing!
                        if (draftText.isBlank()) {
                            IconButton(
                                onClick = {
                                    haptic.tap()
                                    viewModel.sendMessage(chat, chat.quickReactionEmoji.ifBlank { "👍" }, mediaType = "STICKER")
                                },
                                modifier = Modifier.size(44.dp).testTag("quick_reaction_send_btn"),
                            ) {
                                Text(chat.quickReactionEmoji.ifBlank { "👍" }, fontSize = 22.sp)
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    haptic.tap()
                                    val text = draftText.trim()
                                    val replyPreview = replyTarget?.let { "${it.senderName}: ${it.text.ifBlank { it.mediaType }}" }.orEmpty()
                                    draftText = ""
                                    replyTarget = null
                                    viewModel.sendMessage(chat, text, replyToPreview = replyPreview)
                                },
                                modifier = Modifier.size(44.dp).testTag("send_message_btn"),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = accentColor)
                            }
                        }
                    }
                }
            }
        }
    }

    // "+" More Actions Sheet (Create Poll, Theme & Wallpaper, Vanish Mode)
    if (showMoreDrawer) {
        ModalBottomSheet(onDismissRequest = { showMoreDrawer = false }, containerColor = ext.elevatedSheet) {
            Column(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Chat Actions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                MoreActionTile(Icons.Rounded.Poll, "Create Interactive Poll", "Vote together live in chat") {
                    showMoreDrawer = false; showPollCreator = true
                }
                MoreActionTile(Icons.Rounded.PhotoLibrary, "Custom Gallery Wallpaper & Theme", "Synced to everyone with auto bubble colors") {
                    showMoreDrawer = false; showThemeStudio = true
                }
                MoreActionTile(Icons.Rounded.VisibilityOff, if (chat.vanishMode) "Turn Off Vanish Mode" else "Turn On Vanish Mode", "Ephemeral stealth chat mode") {
                    showMoreDrawer = false; viewModel.toggleVanishMode(chat.id, !chat.vanishMode)
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }

    // Long-Press Message Action Sheet
    selectedMessage?.let { msg ->
        ModalBottomSheet(onDismissRequest = { selectedMessage = null }, containerColor = ext.elevatedSheet) {
            Column(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf("❤️", "😆", "😮", "😢", "😠", "👍").forEach { em ->
                        Surface(
                            shape = CircleShape,
                            color = ext.searchPillBg,
                            modifier = Modifier.size(46.dp).clickable {
                                haptic.tap()
                                viewModel.toggleReaction(chat.id, msg, em)
                                selectedMessage = null
                            },
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text(em, fontSize = 22.sp) }
                        }
                    }
                }
                MoreActionTile(Icons.AutoMirrored.Rounded.Reply, "Reply", "Quote this message") {
                    replyTarget = msg; selectedMessage = null
                }
                if (msg.text.isNotBlank() && !msg.unsent) {
                    MoreActionTile(Icons.Rounded.Translate, strings.aiTranslate, "Translate Bangla ↔ English with AI") {
                        viewModel.translateMessage(msg.id, msg.text); selectedMessage = null
                    }
                }
                MoreActionTile(Icons.Rounded.PushPin, "Pin to Chat", "Show at top of conversation") {
                    viewModel.pinMessage(chat.id, msg.id, msg.text.ifBlank { msg.mediaType }); selectedMessage = null
                }
                MoreActionTile(Icons.Rounded.Star, if (viewModel.currentUid in msg.starredByUids) "Unstar" else "Star Message", "Save to Starred Vault") {
                    viewModel.toggleStarMessage(chat.id, msg); selectedMessage = null
                }
                if (msg.senderUid == viewModel.currentUid && !msg.unsent) {
                    MoreActionTile(Icons.Rounded.DeleteOutline, "Unsend Message", "Remove for everyone") {
                        viewModel.unsendMessage(chat.id, msg.id); selectedMessage = null
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (showChatInfo) {
        MessengerChatInfoSheet(
            chat = chat,
            currentUid = viewModel.currentUid,
            messages = messages,
            onDismiss = { showChatInfo = false },
            onAudioCall = { showChatInfo = false; viewModel.startCallWithUser(peerUser, "AUDIO", chat.id) },
            onVideoCall = { showChatInfo = false; viewModel.startCallWithUser(peerUser, "VIDEO", chat.id) },
            onOpenThemeStudio = { showChatInfo = false; showThemeStudio = true },
            onToggleMute = { viewModel.toggleMuteChat(chat) },
            onToggleVanish = { viewModel.toggleVanishMode(chat.id, !chat.vanishMode) },
        )
    }

    if (showThemeStudio) {
        MessengerThemeStudioSheet(
            chat = chat,
            onDismiss = { showThemeStudio = false },
            onSave = { themeName, quickEm, wallData, blur, dim, style, sHex, eHex ->
                showThemeStudio = false
                viewModel.saveChatCustomization(chat.id, themeName, quickEm, wallData, blur, dim, style, sHex, eHex)
            },
        )
    }

    if (showPollCreator) {
        MessengerPollCreatorSheet(
            onDismiss = { showPollCreator = false },
            onCreatePoll = { q, opts ->
                showPollCreator = false
                viewModel.sendPoll(chat, q, opts)
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessengerMessageBubbleRow(
    msg: MessengerMessage,
    isMine: Boolean,
    showSenderName: Boolean,
    outgoingBrush: Brush,
    accentColor: Color,
    bubbleStyle: MessengerBubbleStyle,
    isPlayingVoice: Boolean,
    translatedText: String?,
    isTranslating: Boolean,
    isSeen: Boolean,
    currentUid: String,
    onLongPress: () -> Unit,
    onToggleVoicePlay: () -> Unit,
    onVotePoll: (Int) -> Unit,
) {
    val ext = LocalMessengerColors.current
    val shape = when (bubbleStyle) {
        MessengerBubbleStyle.PILL -> RoundedCornerShape(26.dp)
        MessengerBubbleStyle.SHARP -> RoundedCornerShape(10.dp)
        MessengerBubbleStyle.GLASS -> RoundedCornerShape(22.dp)
        MessengerBubbleStyle.ROUNDED -> RoundedCornerShape(
            topStart = 20.dp,
            topEnd = 20.dp,
            bottomStart = if (isMine) 20.dp else 6.dp,
            bottomEnd = if (isMine) 6.dp else 20.dp,
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
    ) {
        if (showSenderName) {
            Text(
                text = msg.senderName,
                style = MaterialTheme.typography.labelSmall,
                color = ext.secondaryText,
                modifier = Modifier.padding(start = 8.dp, bottom = 2.dp),
            )
        }

        if (msg.unsent) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, ext.hairlineBorder),
            ) {
                Text(
                    text = "Message unsent",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = ext.secondaryText,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }
            return
        }

        if (msg.mediaType == "STICKER" && msg.text.length <= 4) {
            Text(
                text = msg.text,
                fontSize = 42.sp,
                modifier = Modifier.combinedClickable(onClick = {}, onLongClick = onLongPress),
            )
        } else {
            val bubbleBgModifier = when {
                isMine && bubbleStyle == MessengerBubbleStyle.GLASS -> Modifier
                    .clip(shape)
                    .background(accentColor.copy(alpha = 0.42f))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), shape)
                isMine -> Modifier.clip(shape).background(outgoingBrush)
                bubbleStyle == MessengerBubbleStyle.GLASS -> Modifier
                    .clip(shape)
                    .background(ext.incomingBubble.copy(alpha = 0.65f))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), shape)
                else -> Modifier.clip(shape).background(ext.incomingBubble)
            }

            val textColor = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface

            Box(
                modifier = Modifier
                    .widthIn(max = 286.dp)
                    .then(bubbleBgModifier)
                    .combinedClickable(onClick = {}, onLongClick = onLongPress)
                    .padding(horizontal = 13.dp, vertical = 9.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (msg.replyToPreview.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.16f),
                        ) {
                            Text(
                                text = msg.replyToPreview,
                                style = MaterialTheme.typography.labelSmall,
                                color = textColor.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    when (msg.mediaType) {
                        "PHOTO" -> {
                            val bmp = remember(msg.mediaData) { MediaCodecUtil.decodeDataUri(msg.mediaData) }
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = "Photo message",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(14.dp)),
                                )
                            }
                            if (msg.text.isNotBlank()) {
                                Text(msg.text, color = textColor, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        "VOICE" -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.clickable(onClick = onToggleVoicePlay),
                            ) {
                                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.22f), modifier = Modifier.size(34.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isPlayingVoice) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Play voice note",
                                            tint = textColor,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = textColor, modifier = Modifier.size(22.dp))
                                Text(
                                    text = formatCallDuration(msg.voiceDurationSec.coerceAtLeast(1)),
                                    style = TabularTimeStyle,
                                    color = textColor,
                                )
                            }
                        }
                        "POLL" -> {
                            Text(
                                text = "📊 ${msg.pollQuestion}",
                                color = textColor,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            val totalVotes = msg.pollVotes.size.coerceAtLeast(1)
                            msg.pollOptions.forEachIndexed { idx, opt ->
                                val count = msg.pollVotes.values.count { it == idx }
                                val myVote = msg.pollVotes[currentUid] == idx
                                val pct = (count * 100) / totalVotes
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (myVote) Color.White.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, if (myVote) Color.White else Color.White.copy(alpha = 0.2f)),
                                    modifier = Modifier.fillMaxWidth().clickable { onVotePoll(idx) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(opt, color = textColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                        Text("$count ($pct%)", color = textColor.copy(alpha = 0.85f), style = TabularTimeStyle)
                                    }
                                }
                            }
                        }
                        else -> {
                            Text(msg.text, color = textColor, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    if (!translatedText.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.20f),
                        ) {
                            Text(
                                text = "AI: $translatedText",
                                color = textColor.copy(alpha = 0.92f),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            )
                        }
                    } else if (isTranslating) {
                        Text("Translating...", color = textColor.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Reaction Pills + Star indicator
        if (msg.reactions.isNotEmpty() || currentUid in msg.starredByUids) {
            Row(
                modifier = Modifier.padding(top = 2.dp, start = 6.dp, end = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                msg.reactions.values.groupingBy { it }.eachCount().forEach { (emoji, count) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.glassSurface,
                        border = BorderStroke(0.7.dp, ext.hairlineBorder),
                    ) {
                        Text(
                            text = if (count > 1) "$emoji $count" else emoji,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                if (currentUid in msg.starredByUids) {
                    Icon(Icons.Rounded.Star, contentDescription = "Starred", tint = Color(0xFFFFC107), modifier = Modifier.size(13.dp))
                }
            }
        }

        if (isSeen) {
            Text(
                text = "Seen",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = ext.secondaryText,
                modifier = Modifier.padding(top = 2.dp, end = 4.dp),
            )
        }
    }
}

@Composable
private fun MoreActionTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val ext = LocalMessengerColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ext.searchPillBg,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(icon, contentDescription = null, tint = MessengerBlue, modifier = Modifier.size(22.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
            }
        }
    }
}
