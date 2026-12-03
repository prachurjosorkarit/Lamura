package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MediaCodecUtil
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.PublicProfile
import com.example.data.model.UiState
import com.example.ui.components.LumoraMediaSurface
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.AuroraBrush
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraMagenta
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.LumoraHeartRed
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DirectMessagesScreen(
    viewModel: LumoraViewModel,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit,
) {
    BackHandler { onBack() }
    val ext = LocalLumoraColors.current
    val ownProfileState by viewModel.ownProfileState.collectAsStateWithLifecycle()
    val profiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val chats by viewModel.chats.collectAsStateWithLifecycle()

    val myProfile = (ownProfileState as? UiState.Success)?.data ?: viewModel.currentProfileOrFallback()
    var activeFolder by remember { mutableStateOf("PRIMARY") }
    var search by remember { mutableStateOf("") }
    var showNoteDialog by remember { mutableStateOf(false) }
    var showNewChatDialog by remember { mutableStateOf(false) }

    val activeNotes = remember(profiles) {
        profiles.filter { it.userId != viewModel.currentUserId && it.activeNoteText.isNotBlank() }
    }

    val filteredChats = remember(chats, activeFolder, search) {
        chats.filter { chat ->
            val matchesFolder = chat.folder == activeFolder
            val matchesSearch = search.isBlank() ||
                chat.title.contains(search, ignoreCase = true) ||
                chat.lastMessageText.contains(search, ignoreCase = true)
            matchesFolder && matchesSearch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = myProfile.username.ifBlank { "Messages" },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { showNewChatDialog = true }, modifier = Modifier.testTag("dm_new_chat_button")) {
                Icon(Icons.Filled.Edit, contentDescription = "New message or group chat")
            }
        }

        // Search
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search messages...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
        )

        // 24-Hour DM Notes Horizontal Tray
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "your_note") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(78.dp)
                        .testTag("dm_your_note_button")
                        .clickable { showNoteDialog = true },
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.border(1.dp, ext.hairlineBorder, RoundedCornerShape(14.dp)),
                    ) {
                        Text(
                            text = myProfile.activeNoteText.ifBlank { "Note..." },
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    StoryRingAvatar(
                        avatarData = myProfile.avatarData,
                        fallbackInitial = myProfile.username,
                        size = 56.dp,
                        ringState = StoryRingState.NONE,
                        showAddBadge = myProfile.activeNoteText.isBlank(),
                    )
                    Text("Your note", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText, maxLines = 1)
                }
            }

            items(activeNotes, key = { it.userId }) { friend ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(78.dp)
                        .clickable {
                            viewModel.openOrCreateChat(listOf(friend)) { chatId -> onOpenChat(chatId) }
                        },
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.border(1.dp, ext.hairlineBorder, RoundedCornerShape(14.dp)),
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                            Text(friend.activeNoteText, style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            if (friend.activeNoteMusic.isNotBlank()) {
                                Text("♪ ${friend.activeNoteMusic}", fontSize = 9.sp, color = LumoraBlue, maxLines = 1)
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    StoryRingAvatar(
                        avatarData = friend.avatarData,
                        fallbackInitial = friend.username,
                        size = 56.dp,
                        ringState = StoryRingState.NONE,
                        showOnlineDot = friend.onlineStatus,
                    )
                    Text(friend.username, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Inbox Folder Tabs: Primary | General | Requests
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("PRIMARY" to "Primary", "GENERAL" to "General", "REQUESTS" to "Requests").forEach { (key, label) ->
                FilterChip(
                    selected = activeFolder == key,
                    onClick = { activeFolder = key },
                    label = { Text(label) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        HorizontalDivider(color = ext.hairlineBorder)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (filteredChats.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("No conversations in ${activeFolder.lowercase()}", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text("Tap the compose icon to start a 1:1 or Group DM.", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { showNewChatDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue, contentColor = Color.White)) {
                            Text("Start Chat")
                        }
                    }
                }
            } else {
                items(filteredChats, key = { it.id }) { chat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                viewModel.selectChat(chat.id)
                                onOpenChat(chat.id)
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StoryRingAvatar(
                            avatarData = "",
                            fallbackInitial = chat.title,
                            size = 50.dp,
                            ringState = if (chat.activeCallType != "NONE") StoryRingState.LIVE else StoryRingState.NONE,
                            showOnlineDot = true,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = chat.title + if (chat.groupChat) " (Group)" else "",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = chat.lastMessageText.ifBlank { "Tap to chat" },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = formatRelativeTime(chat.updatedAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryText,
                        )
                    }
                }
            }
        }
    }

    // 24-Hour DM Note Composer Dialog
    if (showNoteDialog) {
        var noteText by remember { mutableStateOf(myProfile.activeNoteText) }
        var noteMusic by remember { mutableStateOf(myProfile.activeNoteMusic) }
        var noteAudience by remember { mutableStateOf(myProfile.activeNoteAudience) }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("Share a 24h Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it.take(60) },
                        label = { Text("What's on your mind? (max 60)") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = noteMusic,
                        onValueChange = { noteMusic = it.take(80) },
                        label = { Text("Attach Music Song (optional)") },
                        leadingIcon = { Icon(Icons.Filled.MusicNote, contentDescription = null) },
                        singleLine = true,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = noteAudience == "FOLLOWERS", onClick = { noteAudience = "FOLLOWERS" }, label = { Text("Followers") })
                        FilterChip(selected = noteAudience == "CLOSE_FRIENDS", onClick = { noteAudience = "CLOSE_FRIENDS" }, label = { Text("Close Friends") })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateActiveNote(noteText, noteMusic, noteAudience)
                    showNoteDialog = false
                }) { Text("Share") }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.updateActiveNote("", "", "FOLLOWERS")
                    showNoteDialog = false
                }) { Text("Clear Note") }
            },
        )
    }

    // New 1:1 / Group Chat Creator Dialog
    if (showNewChatDialog) {
        val selectedUsers = remember { mutableStateListOf<PublicProfile>() }
        var groupName by remember { mutableStateOf("") }
        val otherUsers = profiles.filter { it.userId != viewModel.currentUserId }
        AlertDialog(
            onDismissRequest = { showNewChatDialog = false },
            title = { Text("New Message / Group Chat") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it.take(60) },
                        label = { Text("Group Title (optional)") },
                        singleLine = true,
                    )
                    if (otherUsers.isEmpty()) {
                        Text("You can also start a personal Saved Notes chat with yourself right now!", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                    } else {
                        otherUsers.take(8).forEach { user ->
                            val picked = selectedUsers.any { it.userId == user.userId }
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    if (picked) selectedUsers.removeAll { it.userId == user.userId }
                                    else selectedUsers.add(user)
                                }.padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("@${user.username}", modifier = Modifier.weight(1f))
                                if (picked) Icon(Icons.Filled.Check, contentDescription = null, tint = LumoraBlue)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.openOrCreateChat(
                        otherMembers = selectedUsers.toList(),
                        groupTitle = groupName.ifBlank { if (selectedUsers.isEmpty()) "Saved Notes" else "" },
                        onOpened = { chatId ->
                            showNewChatDialog = false
                            onOpenChat(chatId)
                        },
                    )
                }) { Text("Start") }
            },
            dismissButton = {
                TextButton(onClick = { showNewChatDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatDetailScreen(
    chatId: String,
    viewModel: LumoraViewModel,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val messages by viewModel.activeChatMessages.collectAsStateWithLifecycle()

    LaunchedEffect(chatId) { viewModel.selectChat(chatId) }

    val chat = chats.firstOrNull { it.id == chatId }
    var inputText by remember { mutableStateOf("") }
    var replyPreview by remember { mutableStateOf("") }
    var isRecordingVoice by remember { mutableStateOf(false) }
    var voiceSeconds by remember { mutableIntStateOf(0) }
    var activeCallMode by remember { mutableStateOf<String?>(null) }
    var callMuted by remember { mutableStateOf(false) }
    var callSpeaker by remember { mutableStateOf(true) }
    var selectedMsgForActions by remember { mutableStateOf<ChatMessage?>(null) }

    LaunchedEffect(isRecordingVoice) {
        if (isRecordingVoice) {
            voiceSeconds = 0
            while (isRecordingVoice && voiceSeconds < 60) {
                delay(1000)
                voiceSeconds++
            }
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) isRecordingVoice = true
        else viewModel.showToast("Microphone permission required for voice notes & calls")
    }

    val dmPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null && chat != null) {
            scope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    MediaCodecUtil.compressUriToDataUri(context, uri, maxDimension = 640, quality = 65)
                }
                if (encoded != null) {
                    viewModel.sendChatMessage(chat, "Photo", messageType = "IMAGE", mediaData = encoded)
                }
            }
        }
    }

    val themeBrush = when (chat?.themeName) {
        "Midnight" -> Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E1B4B)))
        "Ocean" -> Brush.linearGradient(listOf(Color(0xFF0284C7), Color(0xFF06B6D4)))
        "Rose" -> Brush.linearGradient(listOf(Color(0xFFDB2777), Color(0xFFFB7185)))
        else -> AuroraBrush
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (chat?.vanishMode == true) Color(0xFF0A0614) else MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Chat Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(chat?.title ?: "Chat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (chat?.vanishMode == true) "Vanish Mode Active" else "Active now",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (chat?.vanishMode == true) AuroraMagenta else LumoraGreen,
                    )
                }
                IconButton(onClick = {
                    chat?.let {
                        val themes = listOf("Aurora", "Midnight", "Ocean", "Rose")
                        val next = themes[(themes.indexOf(it.themeName) + 1) % themes.size]
                        viewModel.updateChatMetadata(it.id, mapOf("themeName" to next), "Chat theme: $next")
                    }
                }) {
                    Icon(Icons.Filled.Palette, contentDescription = "Change chat theme")
                }
                IconButton(onClick = {
                    chat?.let {
                        viewModel.updateChatMetadata(it.id, mapOf("vanishMode" to !it.vanishMode), if (it.vanishMode) "Vanish Mode off" else "Vanish Mode on")
                    }
                }) {
                    Icon(Icons.Filled.VisibilityOff, contentDescription = "Toggle Vanish Mode", tint = if (chat?.vanishMode == true) AuroraMagenta else MaterialTheme.colorScheme.onBackground)
                }
                IconButton(onClick = {
                    activeCallMode = "AUDIO"
                    chat?.let {
                        viewModel.updateChatMetadata(it.id, mapOf("activeCallType" to "AUDIO", "activeCallHostId" to viewModel.currentUserId))
                        viewModel.sendChatMessage(it, "Started an Audio Call", messageType = "CALL_EVENT")
                    }
                }) {
                    Icon(Icons.Filled.Call, contentDescription = "Audio call")
                }
                IconButton(onClick = {
                    activeCallMode = "VIDEO"
                    chat?.let {
                        viewModel.updateChatMetadata(it.id, mapOf("activeCallType" to "VIDEO", "activeCallHostId" to viewModel.currentUserId))
                        viewModel.sendChatMessage(it, "Started a Video Call", messageType = "CALL_EVENT")
                    }
                }) {
                    Icon(Icons.Filled.Videocam, contentDescription = "Video call")
                }
            }

            HorizontalDivider(color = ext.hairlineBorder)

            // Messages Stream
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(messages, key = { it.id }) { msg ->
                    val isMine = msg.senderId == viewModel.currentUserId
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
                    ) {
                        if (msg.replyToPreview.isNotBlank()) {
                            Text(
                                text = "↩ ${msg.replyToPreview}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.secondaryText,
                                modifier = Modifier.padding(bottom = 2.dp),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .widthIn(max = 280.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .then(
                                    if (isMine && !msg.unsent) Modifier.background(themeBrush)
                                    else Modifier.background(MaterialTheme.colorScheme.surfaceVariant),
                                )
                                .combinedClickable(
                                    onClick = { replyPreview = msg.text.take(60) },
                                    onDoubleClick = { viewModel.reactToMessage(chatId, msg.id, "❤️") },
                                    onLongClick = { selectedMsgForActions = msg },
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (msg.unsent) {
                                    Text("Message unsent", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                                } else {
                                    if (msg.mediaData.isNotBlank()) {
                                        Box(Modifier.size(190.dp).clip(RoundedCornerShape(12.dp))) {
                                            LumoraMediaSurface(msg.mediaData, modifier = Modifier.fillMaxSize())
                                        }
                                    }
                                    if (msg.messageType == "VOICE") {
                                        Text("🎙️ Voice Note · 0:${msg.voiceDurationSec.toString().padStart(2, '0')}", color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface)
                                    } else if (msg.text.isNotBlank()) {
                                        Text(
                                            text = msg.text + if (msg.edited) " (edited)" else "",
                                            color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (msg.reactionEmoji.isNotBlank()) {
                                Text(msg.reactionEmoji, fontSize = 14.sp)
                            }
                            Text(
                                text = "${formatRelativeTime(msg.createdAt)}${if (isMine) " · Seen" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.secondaryText,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }
            }

            if (replyPreview.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Replying to: $replyPreview", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f), maxLines = 1)
                    Icon(Icons.Filled.Close, contentDescription = "Cancel reply", modifier = Modifier.size(16.dp).clickable { replyPreview = "" })
                }
            }

            // Composer Bar
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = {
                    dmPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    Icon(Icons.Filled.Photo, contentDescription = "Send photo", tint = LumoraBlue)
                }
                IconButton(onClick = {
                    if (isRecordingVoice && chat != null) {
                        isRecordingVoice = false
                        viewModel.sendChatMessage(
                            chat = chat,
                            text = "Voice note",
                            messageType = "VOICE",
                            voiceDurationSec = voiceSeconds.coerceAtLeast(1).toLong(),
                        )
                    } else {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        if (granted) isRecordingVoice = true
                        else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = "Record voice note",
                        tint = if (isRecordingVoice) LumoraHeartRed else MaterialTheme.colorScheme.onBackground,
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it.take(2000) },
                    placeholder = { Text(if (isRecordingVoice) "Recording voice (${voiceSeconds}s)..." else "Message...") },
                    singleLine = true,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.weight(1f).testTag("chat_message_input"),
                )

                IconButton(
                    onClick = {
                        if (chat != null) {
                            val textToSend = inputText.trim().ifBlank { "❤️" }
                            viewModel.sendChatMessage(chat, textToSend, replyToPreview = replyPreview)
                            inputText = ""
                            replyPreview = ""
                        }
                    },
                    modifier = Modifier.testTag("chat_send_button"),
                ) {
                    Icon(
                        imageVector = if (inputText.isBlank()) Icons.Filled.Favorite else Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = if (inputText.isBlank()) LumoraHeartRed else LumoraBlue,
                    )
                }
            }
        }

        // Fullscreen Native Call Overlay (WebRTC signaling backed by Firestore Chat activeCallType)
        if (activeCallMode != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color.Black))),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    StoryRingAvatar(avatarData = "", fallbackInitial = chat?.title ?: "L", size = 96.dp, ringState = StoryRingState.LIVE)
                    Text(chat?.title ?: "Lumora Call", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("${activeCallMode} Call · Connected via Lumora Live Signaling", color = AuroraCyan, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(36.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        IconButton(
                            onClick = { callMuted = !callMuted },
                            modifier = Modifier.size(56.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f)),
                        ) {
                            Icon(if (callMuted) Icons.Filled.MicOff else Icons.Filled.Mic, contentDescription = "Mute", tint = Color.White)
                        }
                        IconButton(
                            onClick = { callSpeaker = !callSpeaker },
                            modifier = Modifier.size(56.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f)),
                        ) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = "Speaker", tint = if (callSpeaker) AuroraCyan else Color.White)
                        }
                        IconButton(
                            onClick = {
                                activeCallMode = null
                                chat?.let {
                                    viewModel.updateChatMetadata(it.id, mapOf("activeCallType" to "NONE", "activeCallHostId" to ""))
                                }
                            },
                            modifier = Modifier.size(56.dp).clip(CircleShape).background(LumoraHeartRed),
                        ) {
                            Icon(Icons.Filled.CallEnd, contentDescription = "End call", tint = Color.White)
                        }
                    }
                }
            }
        }
    }

    selectedMsgForActions?.let { msg ->
        AlertDialog(
            onDismissRequest = { selectedMsgForActions = null },
            title = { Text("Message Actions") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                        listOf("❤️", "😂", "🔥", "😮", "😢", "👏").forEach { emoji ->
                            Text(emoji, fontSize = 24.sp, modifier = Modifier.clickable {
                                viewModel.reactToMessage(chatId, msg.id, emoji)
                                selectedMsgForActions = null
                            })
                        }
                    }
                    if (msg.senderId == viewModel.currentUserId && !msg.unsent) {
                        TextButton(onClick = {
                            viewModel.unsendMessage(chatId, msg.id)
                            selectedMsgForActions = null
                        }) { Text("Unsend Message", color = LumoraHeartRed) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    replyPreview = msg.text.take(60)
                    selectedMsgForActions = null
                }) { Text("Reply") }
            },
        )
    }
}

@Composable
fun NotificationsScreen(
    viewModel: LumoraViewModel,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val ext = LocalLumoraColors.current
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val followers by viewModel.followers.collectAsStateWithLifecycle()
    val following by viewModel.following.collectAsStateWithLifecycle()
    val followingIds = remember(following) { following.map { it.targetId }.toSet() }
    val pendingRequests = remember(followers) { followers.filter { it.status == "REQUESTED" } }

    var hasNotifPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotifPermission = granted
        viewModel.showToast(if (granted) "Notifications enabled" else "Notification permission denied")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Notifications", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (notifications.any { !it.read }) {
                TextButton(onClick = { viewModel.markAllNotificationsRead() }) {
                    Text("Mark all read", color = LumoraBlue)
                }
            }
        }
        HorizontalDivider(color = ext.hairlineBorder)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                item {
                    Surface(
                        color = LumoraBlue.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, LumoraBlue.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = LumoraBlue)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Enable push alerts", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Get instant alerts for likes, comments, DMs & follows.", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue, contentColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            ) {
                                Text("Allow", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Follow Requests Section
            if (pendingRequests.isNotEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, ext.hairlineBorder, RoundedCornerShape(14.dp)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Follow Requests (${pendingRequests.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            pendingRequests.forEach { req ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    StoryRingAvatar(req.followerAvatar, req.followerUsername, size = 40.dp, ringState = StoryRingState.NONE)
                                    Spacer(Modifier.width(10.dp))
                                    Text("@${req.followerUsername}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    Button(
                                        onClick = { viewModel.respondFollowRequest(req, true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue, contentColor = Color.White),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    ) { Text("Confirm", fontSize = 12.sp) }
                                    Spacer(Modifier.width(6.dp))
                                    TextButton(onClick = { viewModel.respondFollowRequest(req, false) }) {
                                        Text("Delete", color = ext.secondaryText, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (notifications.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Text("You're all caught up! Likes, comments, mentions, and follows will appear here.", color = ext.secondaryText)
                    }
                }
            } else {
                items(notifications, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (!item.read) LumoraBlue.copy(alpha = 0.08f) else Color.Transparent)
                            .clickable { onOpenProfile(item.actorId) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StoryRingAvatar(item.actorAvatar, item.actorUsername, size = 42.dp, ringState = StoryRingState.NONE)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "@${item.actorUsername} ${item.message}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (!item.read) FontWeight.SemiBold else FontWeight.Normal,
                            )
                            Text(formatRelativeTime(item.createdAt), style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                        }
                        if (item.type == "FOLLOW" && item.actorId !in followingIds) {
                            Button(
                                onClick = {
                                    viewModel.toggleFollow(
                                        PublicProfile(
                                            id = item.actorId,
                                            userId = item.actorId,
                                            username = item.actorUsername,
                                            avatarData = item.actorAvatar,
                                        ),
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue, contentColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            ) {
                                Text("Follow Back", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
