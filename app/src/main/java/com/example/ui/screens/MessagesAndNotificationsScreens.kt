package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Forward
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BanglaTokShowcaseData
import com.example.data.MediaCodecUtil
import com.example.data.VoiceNotePlayer
import com.example.data.VoiceNoteRecorder
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.PublicProfile
import com.example.data.model.UiState
import com.example.ui.components.AdminBadge
import com.example.ui.components.BanglaTokInlineLoader
import com.example.ui.components.GlossyEmojiPill
import com.example.ui.components.GlossyIosReactionBar
import com.example.ui.components.InstagramFollowButton
import com.example.ui.components.IosStyleEmojiPickerSheet
import com.example.ui.components.LUMORA_POST_REACTIONS
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LumoraDualToneIcon
import com.example.ui.components.LumoraIconType
import com.example.ui.components.LumoraMediaSurface
import kotlin.math.roundToInt
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.graphics.SolidColor
import com.example.ui.components.BanglaTokPullToRefresh
import com.example.ui.components.MessengerBlue
import com.example.ui.components.MessengerChatInfoSheet
import com.example.ui.components.MessengerClassicBrush
import com.example.ui.components.MessengerDateDivider
import com.example.ui.components.MessengerForwardSheet
import com.example.ui.components.MessengerPhotoLightboxDialog
import com.example.ui.components.MessengerTypingBubble
import com.example.ui.components.MessengerVoiceNoteBubble
import com.example.ui.components.StatusNoteComposerDialog
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatChatDateDivider
import com.example.ui.components.formatMessageClockTime
import com.example.ui.components.formatRelativeTime
import com.example.ui.components.isSameCalendarDay
import com.example.ui.components.resolveMessengerTheme
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraMagenta
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.ui.theme.LumoraGreen
import com.example.util.MessageDeliveryState
import com.example.util.PresenceUtils
import com.example.ui.theme.LumoraHeartRed
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun ChatThread.isUnreadFor(uid: String): Boolean {
    return uid !in seenByUids &&
        lastMessageSenderId.isNotBlank() &&
        lastMessageSenderId != uid &&
        lastMessageText.isNotBlank()
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DirectMessagesScreen(
    viewModel: LumoraViewModel,
    onBack: (() -> Unit)? = null,
    onOpenChat: (String) -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenCreateStory: () -> Unit = {},
    onOpenStoryViewer: (List<com.example.data.model.StoryItem>, Int) -> Unit = { _, _ -> },
    onOpenProfile: (String) -> Unit = {},
) {
    if (onBack != null) {
        BackHandler { onBack() }
    }
    val ext = LocalLumoraColors.current
    val ownProfileState by viewModel.ownProfileState.collectAsStateWithLifecycle()
    val profiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val publicStories by viewModel.publicStories.collectAsStateWithLifecycle()
    val ownStories by viewModel.ownStories.collectAsStateWithLifecycle()

    val myProfile = (ownProfileState as? UiState.Success)?.data ?: viewModel.currentProfileOrFallback()
    val profileById = remember(profiles) { profiles.associateBy { it.userId } }
    val unreadNotifs = remember(notifications) { notifications.count { !it.read } }
    val activeStories = remember(ownStories, publicStories) {
        (ownStories + publicStories).filter { !it.archived }.distinctBy { it.id }
    }

    val scope = rememberCoroutineScope()
    var activeFolder by remember { mutableStateOf("PRIMARY") }
    var search by remember { mutableStateOf("") }
    var showNoteDialog by remember { mutableStateOf(false) }
    var showNewChatDialog by remember { mutableStateOf(false) }
    var selectedChatForActions by remember { mutableStateOf<ChatThread?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }

    val activeRailUsers = remember(profiles, viewModel.currentUserId) {
        profiles
            .filter { it.userId != viewModel.currentUserId && (it.activeNoteText.isNotBlank() || it.onlineStatus) }
            .sortedWith(
                compareByDescending<PublicProfile> { it.activeNoteText.isNotBlank() }
                    .thenByDescending { it.onlineStatus },
            )
    }

    val totalUnread = remember(chats, viewModel.currentUserId) {
        chats.count { it.isUnreadFor(viewModel.currentUserId) }
    }

    val folderCounts = remember(chats, viewModel.currentUserId) {
        mapOf(
            "PRIMARY" to chats.count { it.folder == "PRIMARY" },
            "GENERAL" to chats.count { it.folder == "GENERAL" },
            "REQUESTS" to chats.count { it.folder == "REQUESTS" },
            "UNREAD" to chats.count { it.isUnreadFor(viewModel.currentUserId) },
        )
    }
    val folderUnreads = remember(chats, viewModel.currentUserId) {
        mapOf(
            "PRIMARY" to chats.count { it.folder == "PRIMARY" && it.isUnreadFor(viewModel.currentUserId) },
            "GENERAL" to chats.count { it.folder == "GENERAL" && it.isUnreadFor(viewModel.currentUserId) },
            "REQUESTS" to chats.count { it.folder == "REQUESTS" && it.isUnreadFor(viewModel.currentUserId) },
            "UNREAD" to chats.count { it.isUnreadFor(viewModel.currentUserId) },
        )
    }

    val filteredChats = remember(chats, activeFolder, search, viewModel.currentUserId, profileById) {
        chats
            .filter { chat ->
                val matchesFolder = if (activeFolder == "UNREAD") {
                    chat.isUnreadFor(viewModel.currentUserId)
                } else {
                    chat.folder == activeFolder
                }
                val peerUid = if (chat.groupChat) null else chat.memberUids.firstOrNull { it != viewModel.currentUserId }
                val peerName = peerUid?.let { chat.nicknames[it] ?: profileById[it]?.displayName ?: profileById[it]?.username }.orEmpty()
                val matchesSearch = search.isBlank() ||
                    chat.title.contains(search, ignoreCase = true) ||
                    peerName.contains(search, ignoreCase = true) ||
                    chat.lastMessageText.contains(search, ignoreCase = true)
                matchesFolder && matchesSearch
            }
            .sortedWith(
                compareByDescending<ChatThread> { viewModel.currentUserId in it.pinnedByUids }
                    .thenByDescending { it.updatedAt?.seconds ?: 0L },
            )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        // Clean Messenger-Style Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.width(4.dp))
            } else {
                com.example.ui.components.LumoraLogoMark(size = 30.dp)
                Spacer(Modifier.width(10.dp))
            }
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Chats",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                )
                if (totalUnread > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(MessengerClassicBrush)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = if (totalUnread > 99) "99+" else "$totalUnread",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )
                    }
                }
            }

            // Notifications Bell Circle with Unread Dot Badge
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .testTag("inbox_activity_banner"),
            ) {
                Surface(
                    onClick = onOpenNotifications,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    border = BorderStroke(0.7.dp, ext.hairlineBorder),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsNone,
                            contentDescription = "Activity and notifications",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
                if (unreadNotifs > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 2.dp, y = (-2).dp)
                            .clip(CircleShape)
                            .background(com.example.ui.theme.TikTokHotPink)
                            .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape)
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (unreadNotifs > 9) "9+" else "$unreadNotifs",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }

            Spacer(Modifier.width(10.dp))

            // Classic Messenger Gradient Compose Button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MessengerClassicBrush)
                    .testTag("dm_new_chat_button")
                    .clickable { showNewChatDialog = true },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.Edit,
                    contentDescription = "New message or group chat",
                    tint = Color.White,
                    modifier = Modifier.size(19.dp),
                )
            }
        }

        // Sleek Messenger Rounded Pill Search Bar
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            border = BorderStroke(0.7.dp, ext.hairlineBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .height(42.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LumoraDualToneIcon(
                    type = LumoraIconType.SEARCH,
                    contentDescription = "Search chats",
                    size = 18.dp,
                    selected = false,
                    tint = ext.secondaryText,
                    inactiveTint = ext.secondaryText,
                )
                Spacer(Modifier.width(9.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (search.isEmpty()) {
                        Text(
                            text = "Search messages & friends",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = search,
                        onValueChange = { search = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onBackground),
                        cursorBrush = SolidColor(MessengerBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dm_search_input"),
                    )
                }
                if (search.isNotBlank()) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear search",
                        tint = ext.secondaryText,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { search = "" },
                    )
                }
            }
        }

        // Baseline-Aligned Active Now + 24h Stories + Notes Rail
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            item(key = "your_note") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier
                        .width(82.dp)
                        .height(114.dp)
                        .testTag("dm_your_note_button")
                        .clickable { showNoteDialog = true },
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (ext.isDark) Color(0xFF1F222C) else Color.White,
                        shadowElevation = 3.dp,
                        border = BorderStroke(0.7.dp, ext.hairlineBorder),
                    ) {
                        Text(
                            text = myProfile.activeNoteText.ifBlank { "Note..." },
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = if (myProfile.activeNoteText.isBlank()) ext.secondaryText else MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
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
                    Spacer(Modifier.height(4.dp))
                    Text("Your note", style = MaterialTheme.typography.labelSmall, color = MessengerBlue, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }

            item(key = "add_24h_story") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier
                        .width(74.dp)
                        .height(114.dp)
                        .clickable {
                            if (ownStories.isNotEmpty()) onOpenStoryViewer(ownStories, 0)
                            else onOpenCreateStory()
                        },
                ) {
                    StoryRingAvatar(
                        avatarData = myProfile.avatarData,
                        fallbackInitial = myProfile.username,
                        size = 56.dp,
                        ringState = if (ownStories.isNotEmpty()) StoryRingState.UNSEEN else StoryRingState.NONE,
                        showAddBadge = ownStories.isEmpty(),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("24h Story", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }

            if (activeStories.isNotEmpty()) {
                val groupedByAuthor = activeStories.groupBy { it.authorId }
                items(groupedByAuthor.entries.toList(), key = { "story_${it.key}" }) { (_, authorStories) ->
                    val first = authorStories.first()
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .width(74.dp)
                            .height(114.dp)
                            .clickable { onOpenStoryViewer(authorStories, 0) },
                    ) {
                        StoryRingAvatar(
                            avatarData = first.authorAvatar,
                            fallbackInitial = first.authorUsername,
                            size = 56.dp,
                            ringState = StoryRingState.UNSEEN,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(first.authorUsername, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            items(activeRailUsers, key = { it.userId }) { friend ->
                val friendOnline = PresenceUtils.isProfileOnline(friend)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier
                        .width(80.dp)
                        .height(114.dp)
                        .clickable {
                            viewModel.openOrCreateChat(listOf(friend)) { chatId -> onOpenChat(chatId) }
                        },
                ) {
                    if (friend.activeNoteText.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (ext.isDark) Color(0xFF1F222C) else Color.White,
                            shadowElevation = 3.dp,
                            border = BorderStroke(0.7.dp, ext.hairlineBorder),
                        ) {
                            Text(
                                text = friend.activeNoteText,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                    StoryRingAvatar(
                        avatarData = friend.avatarData,
                        fallbackInitial = friend.username,
                        size = 56.dp,
                        ringState = StoryRingState.NONE,
                        showOnlineDot = friendOnline,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = friend.displayName.ifBlank { friend.username },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (friendOnline) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Messenger Folder Filter Pills: Primary | General | Requests | Unread
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(
                listOf(
                    "PRIMARY" to "Primary",
                    "GENERAL" to "General",
                    "REQUESTS" to "Requests",
                    "UNREAD" to "Unread",
                ),
            ) { (key, label) ->
                val selected = activeFolder == key
                val unreadInFolder = folderUnreads[key] ?: 0
                val countInFolder = folderCounts[key] ?: 0
                val badgeVal = if (unreadInFolder > 0) unreadInFolder else countInFolder
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .then(
                            if (selected) Modifier.background(MessengerClassicBrush)
                            else Modifier
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f))
                                .border(0.7.dp, ext.hairlineBorder, RoundedCornerShape(999.dp)),
                        )
                        .testTag("dm_folder_${key.lowercase()}")
                        .clickable { activeFolder = key }
                        .padding(vertical = 8.dp, horizontal = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                        )
                        if (badgeVal > 0) {
                            Surface(
                                color = when {
                                    selected -> Color.White.copy(alpha = 0.24f)
                                    unreadInFolder > 0 -> MessengerBlue
                                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                                },
                                shape = CircleShape,
                            ) {
                                Text(
                                    text = badgeVal.coerceAtMost(99).toString(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected || unreadInFolder > 0) Color.White else ext.secondaryText,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // Conversation Threads Stream with Pull-to-Refresh
        BanglaTokPullToRefresh(
            isRefreshing = isRefreshing,
            onRefresh = {
                scope.launch {
                    isRefreshing = true
                    delay(650L)
                    isRefreshing = false
                    viewModel.showToast("Chats synced")
                }
            },
            modifier = Modifier.weight(1f),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
            if (filteredChats.isEmpty()) {
                item {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MessengerBlue, modifier = Modifier.size(34.dp))
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "No chats in ${activeFolder.lowercase().replaceFirstChar { it.uppercase() }}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Start a 1:1 or Group conversation, or long-press any thread to pin, mute, or move folders.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryText,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = { showNewChatDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue, contentColor = Color.White),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text("New Chat", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(filteredChats, key = { it.id }) { chat ->
                    val peerUid = remember(chat.memberUids, chat.groupChat, viewModel.currentUserId) {
                        if (chat.groupChat) null
                        else chat.memberUids.firstOrNull { it != viewModel.currentUserId } ?: viewModel.currentUserId
                    }
                    val peerProfile = peerUid?.let { profileById[it] }
                    val isPinned = viewModel.currentUserId in chat.pinnedByUids
                    val isMuted = viewModel.currentUserId in chat.mutedByUids
                    val isUnread = chat.isUnreadFor(viewModel.currentUserId)
                    val otherTyping = (chat.typingUids - viewModel.currentUserId).isNotEmpty()
                    val isPeerOnline = PresenceUtils.isProfileOnline(peerProfile)
                    val peerPresenceCompact = if (!chat.groupChat) PresenceUtils.formatCompactOfflineBadge(peerProfile) else ""
                    val peerSeenLastMine = chat.lastMessageSenderId == viewModel.currentUserId &&
                        chat.seenByUids.any { it != viewModel.currentUserId }
                    val peerDeliveredLastMine = chat.lastMessageSenderId == viewModel.currentUserId &&
                        chat.deliveredToUids.any { it != viewModel.currentUserId }

                    val displayName = when {
                        chat.groupChat -> chat.title.ifBlank { "Group Chat" }
                        peerUid != null && !chat.nicknames[peerUid].isNullOrBlank() -> chat.nicknames[peerUid].orEmpty()
                        peerProfile != null -> peerProfile.displayName.ifBlank { peerProfile.username }
                        else -> chat.title.ifBlank { "BanglaTok Chat" }
                    }
                    val subtitleText = when {
                        otherTyping -> "Typing..."
                        chat.lastMessageText.isBlank() -> if (!chat.groupChat) PresenceUtils.formatPresenceLabel(peerProfile) else "Tap to say hi"
                        chat.lastMessageSenderId == viewModel.currentUserId -> "You: ${chat.lastMessageText}"
                        else -> chat.lastMessageText
                    }

                    LiquidGlassSurface(
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isUnread) Modifier.border(1.dp, MessengerBlue.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                                else Modifier,
                            )
                            .testTag("chat_thread_card_${chat.id}")
                            .combinedClickable(
                                onClick = {
                                    viewModel.selectChat(chat.id)
                                    onOpenChat(chat.id)
                                },
                                onLongClick = { selectedChatForActions = chat },
                            ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StoryRingAvatar(
                                avatarData = peerProfile?.avatarData.orEmpty(),
                                fallbackInitial = displayName,
                                size = 54.dp,
                                ringState = when {
                                    chat.activeCallType != "NONE" -> StoryRingState.LIVE
                                    otherTyping || isUnread -> StoryRingState.UNSEEN
                                    else -> StoryRingState.NONE
                                },
                                showOnlineDot = isPeerOnline,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (isUnread) FontWeight.ExtraBold else FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    if (peerProfile?.verified == true) {
                                        Spacer(Modifier.width(4.dp))
                                        VerifiedBadge(size = 14.dp)
                                    }
                                    if (peerUid != null && viewModel.isKnownAdmin(peerUid)) {
                                        Spacer(Modifier.width(4.dp))
                                        AdminBadge(size = 14.dp)
                                    }
                                    if (chat.groupChat) {
                                        Spacer(Modifier.width(5.dp))
                                        Surface(
                                            color = MessengerBlue.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(999.dp),
                                        ) {
                                            Text(
                                                text = "GROUP",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MessengerBlue,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = subtitleText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = when {
                                        otherTyping -> MessengerBlue
                                        isUnread -> MaterialTheme.colorScheme.onBackground
                                        else -> ext.secondaryText
                                    },
                                    fontWeight = if (otherTyping || isUnread) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Text(
                                    text = formatRelativeTime(chat.updatedAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isUnread) MessengerBlue else ext.secondaryText,
                                    fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 11.sp,
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (isPinned) {
                                        Icon(
                                            imageVector = Icons.Filled.PushPin,
                                            contentDescription = "Pinned",
                                            tint = AuroraCyan,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                    if (isMuted) {
                                        Icon(
                                            imageVector = Icons.Filled.NotificationsOff,
                                            contentDescription = "Muted",
                                            tint = ext.secondaryText,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                    if (isUnread) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(MessengerBlue),
                                        )
                                    } else if (chat.lastMessageSenderId == viewModel.currentUserId) {
                                        when {
                                            peerSeenLastMine && peerProfile != null -> {
                                                StoryRingAvatar(
                                                    avatarData = peerProfile.avatarData,
                                                    fallbackInitial = peerProfile.username,
                                                    size = 16.dp,
                                                    ringState = StoryRingState.NONE,
                                                )
                                            }
                                            peerSeenLastMine -> {
                                                Icon(
                                                    imageVector = Icons.Filled.DoneAll,
                                                    contentDescription = "Seen",
                                                    tint = AuroraCyan,
                                                    modifier = Modifier.size(15.dp),
                                                )
                                            }
                                            peerDeliveredLastMine -> {
                                                Icon(
                                                    imageVector = Icons.Filled.DoneAll,
                                                    contentDescription = "Delivered",
                                                    tint = ext.secondaryText,
                                                    modifier = Modifier.size(15.dp),
                                                )
                                            }
                                            else -> {
                                                Icon(
                                                    imageVector = Icons.Filled.Done,
                                                    contentDescription = "Sent",
                                                    tint = ext.secondaryText,
                                                    modifier = Modifier.size(15.dp),
                                                )
                                            }
                                        }
                                    } else if (peerPresenceCompact.isNotBlank() && !isPeerOnline) {
                                        Text(
                                            text = peerPresenceCompact,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.secondaryText,
                                            fontSize = 10.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }

    // Long-press Thread Management Bottom Sheet (Pin, Mute, Move Folder)
    selectedChatForActions?.let { chat ->
        val isPinned = viewModel.currentUserId in chat.pinnedByUids
        val isMuted = viewModel.currentUserId in chat.mutedByUids
        ModalBottomSheet(
            onDismissRequest = { selectedChatForActions = null },
            containerColor = ext.elevatedSheet,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = chat.title.ifBlank { "Conversation Options" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                HorizontalDivider(color = ext.hairlineBorder)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            viewModel.togglePinChat(chat)
                            selectedChatForActions = null
                        }
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.PushPin, contentDescription = null, tint = MessengerBlue, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(if (isPinned) "Unpin conversation" else "Pin to top", style = MaterialTheme.typography.bodyLarge)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            viewModel.toggleMuteChat(chat)
                            selectedChatForActions = null
                        }
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                        contentDescription = null,
                        tint = AuroraMagenta,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(if (isMuted) "Unmute notifications" else "Mute notifications", style = MaterialTheme.typography.bodyLarge)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    Icon(Icons.Rounded.Folder, contentDescription = null, tint = ext.secondaryText, modifier = Modifier.size(16.dp))
                    Text("Move to folder", style = MaterialTheme.typography.labelMedium, color = ext.secondaryText)
                }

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
                                    if (active) Modifier.background(MessengerClassicBrush)
                                    else Modifier.background(MaterialTheme.colorScheme.surfaceVariant),
                                )
                                .clickable {
                                    viewModel.moveChatFolder(chat.id, key)
                                    selectedChatForActions = null
                                }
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
        }
    }

    // 24-Hour DM Note Composer Dialog
    if (showNoteDialog) {
        StatusNoteComposerDialog(
            initialText = myProfile.activeNoteText,
            initialMusic = myProfile.activeNoteMusic,
            initialAudience = myProfile.activeNoteAudience,
            onDismiss = { showNoteDialog = false },
            onShareNote = { text, music, audience ->
                viewModel.updateActiveNote(text, music, audience)
                showNoteDialog = false
            },
            onClearNote = {
                viewModel.updateActiveNote("", "", "FOLLOWERS")
                showNoteDialog = false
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
            title = { Text("New Message / Group", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it.take(60) },
                        label = { Text("Group Title (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (otherUsers.isEmpty()) {
                        Text(
                            "You can also start a personal Saved Notes chat with yourself right now!",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                        )
                    } else {
                        otherUsers.take(10).forEach { user ->
                            val picked = selectedUsers.any { it.userId == user.userId }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (picked) selectedUsers.removeAll { it.userId == user.userId }
                                        else selectedUsers.add(user)
                                    }
                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StoryRingAvatar(
                                    avatarData = user.avatarData,
                                    fallbackInitial = user.username,
                                    size = 34.dp,
                                    ringState = StoryRingState.NONE,
                                    showOnlineDot = user.onlineStatus,
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.displayName.ifBlank { user.username }, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                    Text("@${user.username}", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                                }
                                if (picked) Icon(Icons.Filled.Check, contentDescription = null, tint = MessengerBlue)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.openOrCreateChat(
                            otherMembers = selectedUsers.toList(),
                            groupTitle = groupName.ifBlank { if (selectedUsers.isEmpty()) "Saved Notes" else "" },
                            onOpened = { chatId ->
                                showNewChatDialog = false
                                onOpenChat(chatId)
                            },
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue, contentColor = Color.White),
                ) { Text("Start Chat") }
            },
            dismissButton = {
                TextButton(onClick = { showNewChatDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    chatId: String,
    viewModel: LumoraViewModel,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit = {},
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val profiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val messages by viewModel.activeChatMessages.collectAsStateWithLifecycle()

    LaunchedEffect(chatId) { viewModel.selectChat(chatId) }

    val profileById = remember(profiles) { profiles.associateBy { it.userId } }
    val chat = chats.firstOrNull { it.id == chatId }
    val peerUid = remember(chat, viewModel.currentUserId) {
        if (chat == null || chat.groupChat) null
        else chat.memberUids.firstOrNull { it != viewModel.currentUserId } ?: viewModel.currentUserId
    }
    val peerProfile = peerUid?.let { profileById[it] }
    val activeTheme = resolveMessengerTheme(chat?.themeName ?: "Messenger")
    val quickEmoji = chat?.quickEmoji?.ifBlank { "👍" } ?: "👍"

    val resolvedTitle = remember(chat, peerProfile, peerUid) {
        when {
            chat == null -> "Chat"
            chat.groupChat -> chat.title.ifBlank { "Group Chat" }
            peerUid != null && !chat.nicknames[peerUid].isNullOrBlank() -> chat.nicknames[peerUid].orEmpty()
            peerProfile != null -> peerProfile.displayName.ifBlank { peerProfile.username }
            else -> chat.title.ifBlank { "Chat" }
        }
    }

    val otherTyping = remember(chat?.typingUids, viewModel.currentUserId) {
        (chat?.typingUids.orEmpty() - viewModel.currentUserId).isNotEmpty()
    }

    // Real Delivery & Seen Receipt Sync: acknowledge incoming messages as Delivered & Seen when chat is open
    LaunchedEffect(chat?.id, chat?.lastMessageId, chat?.seenByUids, chat?.deliveredToUids, messages.size) {
        if (chat != null) {
            if (viewModel.currentUserId !in chat.deliveredToUids) {
                viewModel.markChatDelivered(chat)
            }
            if (viewModel.currentUserId !in chat.seenByUids) {
                viewModel.markChatSeen(chat)
            }
            if (messages.isNotEmpty()) {
                viewModel.markMessagesDelivered(chat.id, messages)
                viewModel.markMessagesSeen(chat.id, messages)
            }
        }
    }

    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }
    var replyPreview by remember { mutableStateOf("") }
    var editingMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var nextPhotoViewOnce by remember { mutableStateOf(false) }
    var isSendingMedia by remember { mutableStateOf(false) }

    // Real Voice Note Recorder + Player Engines
    val voiceRecorder = remember(context) { VoiceNoteRecorder(context) }
    val voicePlayer = remember(context) { VoiceNotePlayer(context, scope) }
    val playingVoiceMsgId by voicePlayer.playingMessageId.collectAsStateWithLifecycle()
    val playingVoiceProgress by voicePlayer.progress.collectAsStateWithLifecycle()
    var isRecordingVoice by remember { mutableStateOf(false) }
    var voiceSeconds by remember { mutableIntStateOf(0) }
    val liveAmplitudes = remember { mutableStateListOf<Float>() }

    // Messenger Overlays & Sheets
    var showChatInfoSheet by remember { mutableStateOf(false) }
    var showInChatSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var searchMatchCursor by remember { mutableIntStateOf(0) }
    var lightboxMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var forwardingMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var selectedMsgForActions by remember { mutableStateOf<ChatMessage?>(null) }
    var showComposerEmojiPicker by remember { mutableStateOf(false) }
    var emojiPickerTargetMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var openedViewOnceIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var viewingOnceMedia by remember { mutableStateOf<String?>(null) }

    // In-Chat Search Matches
    val searchMatchIndices = remember(messages, searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else messages.mapIndexedNotNull { idx, msg ->
            if (!msg.unsent && msg.text.contains(searchQuery, ignoreCase = true)) idx else null
        }
    }
    LaunchedEffect(searchQuery, searchMatchIndices.size) {
        searchMatchCursor = if (searchMatchIndices.isEmpty()) 0 else searchMatchIndices.lastIndex
        searchMatchIndices.getOrNull(searchMatchCursor)?.let { target ->
            listState.animateScrollToItem(target)
        }
    }

    // Auto-scroll to newest message or typing bubble (when not actively searching)
    LaunchedEffect(messages.size, otherTyping) {
        if (!showInChatSearch && (messages.isNotEmpty() || otherTyping)) {
            val targetIndex = if (otherTyping) messages.size else (messages.size - 1).coerceAtLeast(0)
            listState.animateScrollToItem(targetIndex)
        }
    }

    // Live Typing Presence (debounced clear after 3 seconds)
    LaunchedEffect(inputText, chatId) {
        if (inputText.isNotBlank() && editingMessage == null) {
            viewModel.setChatTyping(chatId, true)
            delay(3000)
            viewModel.setChatTyping(chatId, false)
        } else {
            viewModel.setChatTyping(chatId, false)
        }
    }

    // Lifecycle cleanup for typing, voice recorder, and voice playback
    DisposableEffect(chatId) {
        onDispose {
            viewModel.setChatTyping(chatId, false)
            voiceRecorder.cancel()
            voicePlayer.stop()
        }
    }

    fun finishAndSendVoiceNote() {
        val currentChat = chat ?: run {
            voiceRecorder.cancel()
            isRecordingVoice = false
            return
        }
        if (isSendingMedia) return
        isRecordingVoice = false
        isSendingMedia = true
        scope.launch {
            val result = voiceRecorder.stopAndEncode()
            isSendingMedia = false
            result.onSuccess { (audioDataUri, sec) ->
                viewModel.sendChatMessage(
                    chat = currentChat,
                    text = "Voice message",
                    messageType = "VOICE",
                    mediaData = audioDataUri,
                    voiceDurationSec = sec,
                    replyToPreview = replyPreview,
                )
                replyPreview = ""
            }.onFailure { err ->
                viewModel.showToast(err.localizedMessage ?: "Voice note too short")
            }
        }
    }

    // Real-time amplitude sampler & timer while recording voice
    LaunchedEffect(isRecordingVoice) {
        if (isRecordingVoice) {
            voiceSeconds = 0
            liveAmplitudes.clear()
            var ticks = 0
            while (isRecordingVoice) {
                delay(125)
                ticks++
                val amp = voiceRecorder.pollAmplitude()
                liveAmplitudes.add(amp)
                if (liveAmplitudes.size > 22) liveAmplitudes.removeAt(0)
                if (ticks % 8 == 0) {
                    voiceSeconds++
                    if (voiceSeconds >= 45) {
                        finishAndSendVoiceNote()
                        break
                    }
                }
            }
        }
    }

    fun beginVoiceRecording() {
        voicePlayer.stop()
        voiceRecorder.start()
            .onSuccess { isRecordingVoice = true }
            .onFailure {
                viewModel.showToast("Microphone unavailable on this device")
                isRecordingVoice = false
            }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) beginVoiceRecording()
        else viewModel.showToast("Microphone permission required for voice notes")
    }

    val dmPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val viewOnce = nextPhotoViewOnce
        nextPhotoViewOnce = false
        if (uri != null && chat != null && !isSendingMedia) {
            isSendingMedia = true
            scope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    MediaCodecUtil.compressUriToDataUri(context, uri, maxDimension = 720, quality = 68)
                }
                isSendingMedia = false
                if (encoded != null) {
                    viewModel.sendChatMessage(
                        chat = chat,
                        text = if (viewOnce) "View-once photo" else "Photo",
                        messageType = if (viewOnce) "VIEW_ONCE" else "IMAGE",
                        mediaData = encoded,
                        replyToPreview = replyPreview,
                    )
                    replyPreview = ""
                } else {
                    viewModel.showToast("Could not process selected photo")
                }
            }
        }
    }

    val dmVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null && chat != null && !isSendingMedia) {
            viewModel.sendVideoChatMessage(
                chat = chat,
                videoUri = uri,
                replyToPreview = replyPreview,
            )
            replyPreview = ""
        }
    }

    val sharedMediaMessages = remember(messages) {
        messages.filter { !it.unsent && it.mediaData.isNotBlank() && it.messageType in listOf("IMAGE", "VIDEO", "POST_SHARE") }
            .reversed()
    }

    val lastMyMessageId = remember(messages, viewModel.currentUserId) {
        messages.lastOrNull { it.senderId == viewModel.currentUserId && !it.unsent && it.messageType != "CALL_EVENT" }?.id
    }
    val seenByPeers = remember(chat?.seenByUids, viewModel.currentUserId, profileById) {
        chat?.seenByUids.orEmpty()
            .filter { it != viewModel.currentUserId }
            .mapNotNull { uid -> profileById[uid] ?: PublicProfile(id = uid, userId = uid, username = "Peer") }
    }

    val pulseTransition = rememberInfiniteTransition(label = "chat_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "pulse_alpha",
    )

    val sendScale by animateFloatAsState(
        targetValue = if (inputText.isNotBlank()) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "send_scale",
    )

    var composerToolsExpanded by remember { mutableStateOf(false) }
    var showExtraMediaStrip by remember { mutableStateOf(false) }
    val showScrollToBottom by remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 4 && lastVisible < total - 3
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (chat?.vanishMode == true) Color(0xFF090614) else MaterialTheme.colorScheme.background)
            .background(if (chat?.vanishMode == true) Color.Transparent else activeTheme.atmosphereTint)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        val glassTint = if (ext.isDark) Color(0xFF10131C).copy(alpha = 0.86f) else Color.White.copy(alpha = 0.90f)
        val glassBorder = if (ext.isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f)

        // True Layered Full-Bleed Messages Stream gliding behind translucent floating Header & Composer
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = if (showInChatSearch) 142.dp else 78.dp,
                bottom = if (replyPreview.isNotBlank() || editingMessage != null || showExtraMediaStrip) 136.dp else 90.dp,
            ),
        ) {
            // Messenger Profile Intro Card at top of conversation
            item(key = "messenger_profile_intro") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    StoryRingAvatar(
                        avatarData = peerProfile?.avatarData.orEmpty(),
                        fallbackInitial = resolvedTitle,
                        size = 76.dp,
                        ringState = if (PresenceUtils.isProfileOnline(peerProfile)) StoryRingState.UNSEEN else StoryRingState.NONE,
                        showOnlineDot = PresenceUtils.isProfileOnline(peerProfile),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = resolvedTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        if (peerProfile?.verified == true) {
                            Spacer(Modifier.width(5.dp))
                            VerifiedBadge(size = 16.dp)
                        }
                    }
                    Text(
                        text = if (chat?.groupChat == true) {
                            "BanglaTok Group · ${chat.memberUids.size} members"
                        } else {
                            "@${peerProfile?.username.orEmpty().ifBlank { "banglatok" }} · BanglaTok"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryText,
                    )
                    if (!peerProfile?.bio.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = peerProfile?.bio.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 28.dp),
                        )
                    }
                    if (peerUid != null && chat?.groupChat == false) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            onClick = { onOpenProfile(peerUid) },
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f),
                            border = BorderStroke(0.7.dp, ext.hairlineBorder),
                        ) {
                            Text(
                                text = "View Profile",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }

            itemsIndexed(messages, key = { _, m -> m.id }) { index, msg ->
                    val prev = messages.getOrNull(index - 1)
                    val next = messages.getOrNull(index + 1)
                    val isMine = msg.senderId == viewModel.currentUserId

                    val showDateDivider = prev == null || !isSameCalendarDay(prev.createdAt, msg.createdAt)
                    if (showDateDivider) {
                        MessengerDateDivider(label = formatChatDateDivider(msg.createdAt))
                    }

                    if (msg.messageType == "CALL_EVENT") {
                        val isVideoEvent = msg.text.contains("Video", ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .border(
                                        width = 1.dp,
                                        color = activeTheme.accent.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(20.dp),
                                    )
                                    .clickable {
                                        chat?.let { viewModel.startCall(it, if (isVideoEvent) "VIDEO" else "AUDIO") }
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(activeTheme.accent.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        LumoraDualToneIcon(
                                            type = if (isVideoEvent) LumoraIconType.VIDEO_CALL else LumoraIconType.AUDIO_CALL,
                                            contentDescription = null,
                                            size = 17.dp,
                                            selected = true,
                                            activeTint = activeTheme.accent,
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "${msg.senderUsername} · ${formatMessageClockTime(msg.createdAt)} · Tap to call back",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.secondaryText,
                                            fontSize = 10.sp,
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        val groupedWithPrev = prev != null &&
                            !showDateDivider &&
                            prev.messageType != "CALL_EVENT" &&
                            prev.senderId == msg.senderId &&
                            ((msg.createdAt?.seconds ?: 0L) - (prev.createdAt?.seconds ?: 0L)) in 0L..180L
                        val groupedWithNext = next != null &&
                            isSameCalendarDay(msg.createdAt, next.createdAt) &&
                            next.messageType != "CALL_EVENT" &&
                            next.senderId == msg.senderId &&
                            ((next.createdAt?.seconds ?: 0L) - (msg.createdAt?.seconds ?: 0L)) in 0L..180L

                        val isSearchMatch = searchQuery.isNotBlank() &&
                            !msg.unsent &&
                            msg.text.contains(searchQuery, ignoreCase = true)
                        val isActiveSearchMatch = searchMatchIndices.getOrNull(searchMatchCursor) == index

                        val bubbleShape = RoundedCornerShape(
                            topStart = if (!isMine && groupedWithPrev) 6.dp else 20.dp,
                            topEnd = if (isMine && groupedWithPrev) 6.dp else 20.dp,
                            bottomStart = if (!isMine && groupedWithNext) 6.dp else if (!isMine) 6.dp else 20.dp,
                            bottomEnd = if (isMine && groupedWithNext) 6.dp else if (isMine) 6.dp else 20.dp,
                        )

                        val senderProfile = profileById[msg.senderId]
                        val senderLabel = chat?.nicknames?.get(msg.senderId)?.takeIf { it.isNotBlank() }
                            ?: senderProfile?.displayName?.ifBlank { senderProfile.username }
                            ?: msg.senderUsername

                        val swipeOffset = remember(msg.id) { Animatable(0f) }
                        val swipeProgress = (swipeOffset.value / 78f).coerceIn(0f, 1f)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    top = if (groupedWithPrev) 2.dp else 8.dp,
                                    bottom = if (groupedWithNext) 1.dp else 4.dp,
                                )
                                .pointerInput(msg.id, msg.unsent) {
                                    if (msg.unsent) return@pointerInput
                                    detectHorizontalDragGestures(
                                        onDragEnd = {
                                            if (swipeOffset.value >= 64f) {
                                                replyPreview = msg.text.ifBlank { msg.messageType }.take(60)
                                                editingMessage = null
                                            }
                                            scope.launch {
                                                swipeOffset.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = spring(
                                                        dampingRatio = 0.62f,
                                                        stiffness = Spring.StiffnessMediumLow,
                                                    ),
                                                )
                                            }
                                        },
                                        onDragCancel = {
                                            scope.launch {
                                                swipeOffset.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = spring(
                                                        dampingRatio = 0.65f,
                                                        stiffness = Spring.StiffnessMediumLow,
                                                    ),
                                                )
                                            }
                                        },
                                    ) { _, dragAmount ->
                                        val nextVal = (swipeOffset.value + dragAmount * 0.72f).coerceIn(0f, 94f)
                                        scope.launch { swipeOffset.snapTo(nextVal) }
                                    }
                                },
                        ) {
                            // Elastic Swipe-to-Reply Indicator Icon revealed on right-drag
                            if (swipeProgress > 0.04f) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .padding(start = 6.dp)
                                        .size(30.dp)
                                        .scale(0.6f + swipeProgress * 0.45f)
                                        .alpha(swipeProgress)
                                        .clip(CircleShape)
                                        .background(activeTheme.accent.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Reply,
                                        contentDescription = "Swipe to reply",
                                        tint = activeTheme.accent,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .offset { IntOffset(swipeOffset.value.roundToInt(), 0) },
                                horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
                            ) {
                            // Sender Name in Group Chats (on first message of a cluster)
                            if (!isMine && chat?.groupChat == true && !groupedWithPrev) {
                                Text(
                                    text = senderLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryText,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(start = 36.dp, bottom = 2.dp),
                                )
                            }

                            // Forwarded tag
                            if (msg.forwarded && !msg.unsent) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.padding(
                                        start = if (isMine) 0.dp else 36.dp,
                                        bottom = 2.dp,
                                    ),
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Forward,
                                        contentDescription = null,
                                        tint = ext.secondaryText,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = "Forwarded",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontStyle = FontStyle.Italic,
                                        color = ext.secondaryText,
                                        fontSize = 10.sp,
                                    )
                                }
                            }

                            // Quoted Reply Preview Pill
                            if (msg.replyToPreview.isNotBlank() && !msg.unsent) {
                                Row(
                                    modifier = Modifier
                                        .padding(
                                            start = if (isMine) 0.dp else 34.dp,
                                            bottom = 3.dp,
                                        )
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.5.dp)
                                            .height(14.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(activeTheme.accent),
                                    )
                                    Text(
                                        text = msg.replyToPreview,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.secondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                            ) {
                                // Peer mini avatar shown on the final message of an incoming cluster
                                if (!isMine) {
                                    if (!groupedWithNext) {
                                        StoryRingAvatar(
                                            avatarData = senderProfile?.avatarData.orEmpty(),
                                            fallbackInitial = senderLabel,
                                            size = 26.dp,
                                            ringState = StoryRingState.NONE,
                                        )
                                    } else {
                                        Spacer(Modifier.width(26.dp))
                                    }
                                    Spacer(Modifier.width(8.dp))
                                }

                                // Main Message Bubble
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 278.dp)
                                        .clip(bubbleShape)
                                        .then(
                                            if (isMine && !msg.unsent) Modifier.background(activeTheme.outgoingBrush)
                                            else Modifier
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f))
                                                .border(0.8.dp, ext.hairlineBorder, bubbleShape),
                                        )
                                        .then(
                                            when {
                                                isActiveSearchMatch -> Modifier.border(2.2.dp, Color(0xFFFFD166), bubbleShape)
                                                isSearchMatch -> Modifier.border(1.4.dp, activeTheme.accent, bubbleShape)
                                                else -> Modifier
                                            },
                                        )
                                        .combinedClickable(
                                            onClick = {
                                                if (!msg.unsent) {
                                                    when {
                                                        msg.messageType == "VIEW_ONCE" && msg.mediaData.isNotBlank() -> {
                                                            if (msg.id !in openedViewOnceIds) {
                                                                openedViewOnceIds = openedViewOnceIds + msg.id
                                                                viewingOnceMedia = msg.mediaData
                                                            } else {
                                                                viewModel.showToast("View-once photo already opened")
                                                            }
                                                        }
                                                        msg.messageType == "VOICE" -> {
                                                            voicePlayer.togglePlay(msg.id, msg.mediaData, msg.voiceDurationSec)
                                                        }
                                                        msg.mediaData.isNotBlank() && msg.messageType in listOf("IMAGE", "POST_SHARE") -> {
                                                            lightboxMessage = msg
                                                        }
                                                        else -> {
                                                            replyPreview = msg.text.take(60)
                                                            editingMessage = null
                                                        }
                                                    }
                                                }
                                            },
                                            onDoubleClick = {
                                                if (!msg.unsent) {
                                                    viewModel.toggleReactToMessage(chatId, msg.id, "❤️", msg.reactionEmoji)
                                                }
                                            },
                                            onLongClick = { selectedMsgForActions = msg },
                                        )
                                        .padding(horizontal = 13.dp, vertical = 9.dp),
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        when {
                                            msg.unsent -> {
                                                Text(
                                                    text = "Message unsent",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontStyle = FontStyle.Italic,
                                                    color = ext.secondaryText,
                                                )
                                            }
                                            msg.messageType == "VIEW_ONCE" -> {
                                                val opened = msg.id in openedViewOnceIds
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                ) {
                                                    Surface(
                                                        color = if (isMine) Color.White.copy(alpha = 0.22f) else activeTheme.accent.copy(alpha = 0.2f),
                                                        shape = CircleShape,
                                                        modifier = Modifier.size(32.dp),
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                imageVector = if (opened) Icons.Filled.Lock else Icons.Rounded.Timer,
                                                                contentDescription = null,
                                                                tint = if (isMine) Color.White else activeTheme.accent,
                                                                modifier = Modifier.size(17.dp),
                                                            )
                                                        }
                                                    }
                                                    Column {
                                                        Text(
                                                            text = if (opened) "Opened" else "View-Once Photo",
                                                            fontWeight = FontWeight.Bold,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
                                                        )
                                                        Text(
                                                            text = if (opened) "Expired after viewing" else "Tap to view once",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (isMine) Color.White.copy(alpha = 0.78f) else ext.secondaryText,
                                                        )
                                                    }
                                                }
                                            }
                                            msg.messageType == "VOICE" -> {
                                                MessengerVoiceNoteBubble(
                                                    messageId = msg.id,
                                                    isMine = isMine,
                                                    isPlaying = playingVoiceMsgId == msg.id,
                                                    progress = if (playingVoiceMsgId == msg.id) playingVoiceProgress else 0f,
                                                    durationSec = msg.voiceDurationSec,
                                                    accentColor = activeTheme.accent,
                                                )
                                            }
                                            msg.messageType == "VIDEO" -> {
                                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    ) {
                                                        Icon(
                                                            Icons.Filled.Videocam,
                                                            contentDescription = null,
                                                            tint = if (isMine) Color.White else AuroraCyan,
                                                            modifier = Modifier.size(16.dp),
                                                        )
                                                        Text(
                                                            text = "VIDEO CLIP",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            letterSpacing = 0.8.sp,
                                                            color = if (isMine) Color.White else AuroraCyan,
                                                        )
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(164.dp)
                                                            .clip(RoundedCornerShape(12.dp))
                                                            .background(Color(0xFF0E1320)),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        if (msg.mediaData.isNotBlank()) {
                                                            LumoraMediaSurface(msg.mediaData, modifier = Modifier.fillMaxSize())
                                                        }
                                                        Box(
                                                            modifier = Modifier
                                                                .size(46.dp)
                                                                .clip(CircleShape)
                                                                .background(com.example.ui.theme.TikTokHotPink.copy(alpha = 0.9f)),
                                                            contentAlignment = Alignment.Center,
                                                        ) {
                                                            Icon(Icons.Filled.Videocam, contentDescription = "Shared video", tint = Color.White, modifier = Modifier.size(22.dp))
                                                        }
                                                    }
                                                    if (msg.text.isNotBlank()) {
                                                        Text(
                                                            text = msg.text,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                }
                                            }
                                            msg.messageType == "POST_SHARE" -> {
                                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    ) {
                                                        Icon(
                                                            Icons.Rounded.AutoAwesome,
                                                            contentDescription = null,
                                                            tint = if (isMine) Color.White else activeTheme.accent,
                                                            modifier = Modifier.size(13.dp),
                                                        )
                                                        Text(
                                                            text = "SHARED BANGLATOK VIDEO",
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            letterSpacing = 0.8.sp,
                                                            color = if (isMine) Color.White.copy(alpha = 0.85f) else activeTheme.accent,
                                                        )
                                                    }
                                                    if (msg.mediaData.isNotBlank()) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(152.dp)
                                                                .clip(RoundedCornerShape(12.dp)),
                                                        ) {
                                                            LumoraMediaSurface(msg.mediaData, modifier = Modifier.fillMaxSize())
                                                        }
                                                    }
                                                    if (msg.text.isNotBlank()) {
                                                        Text(
                                                            text = msg.text,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 3,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                }
                                            }
                                            else -> {
                                                if (msg.mediaData.isNotBlank()) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(214.dp)
                                                            .clip(RoundedCornerShape(14.dp)),
                                                    ) {
                                                        LumoraMediaSurface(msg.mediaData, modifier = Modifier.fillMaxSize())
                                                    }
                                                }
                                                if (msg.text.isNotBlank() && !(msg.messageType == "IMAGE" && msg.text == "Photo")) {
                                                    val isBigSingleEmoji = msg.text.length <= 4 && msg.mediaData.isBlank() &&
                                                        msg.text.none { it.isLetterOrDigit() }
                                                    Text(
                                                        text = msg.text + if (msg.edited) " (edited)" else "",
                                                        color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
                                                        style = if (isBigSingleEmoji) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.bodyMedium,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Reaction badge + Timestamp on final bubble of cluster (or whenever reacted)
                            if (msg.reactionEmoji.isNotBlank() || !groupedWithNext) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(
                                        top = 2.dp,
                                        start = if (isMine) 4.dp else 36.dp,
                                        end = 4.dp,
                                    ),
                                ) {
                                    if (msg.reactionEmoji.isNotBlank()) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .border(0.6.dp, ext.hairlineBorder, CircleShape)
                                                .clickable {
                                                    viewModel.toggleReactToMessage(chatId, msg.id, msg.reactionEmoji, msg.reactionEmoji)
                                                },
                                        ) {
                                            Text(
                                                text = msg.reactionEmoji,
                                                fontSize = 13.sp,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                    if (!groupedWithNext) {
                                        Text(
                                            text = PresenceUtils.formatMessageClock(msg.createdAt),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.secondaryText,
                                            fontSize = 10.sp,
                                        )
                                        if (isMine && !msg.unsent) {
                                            val delivery = PresenceUtils.resolveMessageDeliveryState(msg, chat, viewModel.currentUserId)
                                            Icon(
                                                imageVector = if (delivery == MessageDeliveryState.SENT) Icons.Filled.Done else Icons.Filled.DoneAll,
                                                contentDescription = delivery.name,
                                                tint = if (delivery == MessageDeliveryState.SEEN) activeTheme.accent else ext.secondaryText,
                                                modifier = Modifier.size(14.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            // Real Sent / Delivered / Seen Status & Mini-Avatar Receipt beneath our latest message
                            if (isMine && msg.id == lastMyMessageId) {
                                val latestDelivery = PresenceUtils.resolveMessageDeliveryState(msg, chat, viewModel.currentUserId)
                                Row(
                                    modifier = Modifier.padding(top = 3.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    when (latestDelivery) {
                                        MessageDeliveryState.SEEN -> {
                                            seenByPeers.take(3).forEach { reader ->
                                                StoryRingAvatar(
                                                    avatarData = reader.avatarData,
                                                    fallbackInitial = reader.username,
                                                    size = 15.dp,
                                                    ringState = StoryRingState.NONE,
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Filled.DoneAll,
                                                contentDescription = "Seen",
                                                tint = activeTheme.accent,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Text(
                                                text = "Seen",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = activeTheme.accent,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                        MessageDeliveryState.DELIVERED -> {
                                            Icon(
                                                imageVector = Icons.Filled.DoneAll,
                                                contentDescription = "Delivered",
                                                tint = ext.secondaryText,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Text(
                                                text = "Delivered",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.secondaryText,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium,
                                            )
                                        }
                                        MessageDeliveryState.SENT -> {
                                            Icon(
                                                imageVector = Icons.Filled.Done,
                                                contentDescription = "Sent",
                                                tint = ext.secondaryText,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Text(
                                                text = "Sent",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.secondaryText,
                                                fontSize = 10.sp,
                                            )
                                        }
                                    }
                                }
                            }
                            }
                        }
                    }
                }

                // Animated 3-dot Messenger Typing Bubble inside stream
                if (otherTyping) {
                    item(key = "messenger_typing_bubble") {
                        MessengerTypingBubble(
                            peerAvatar = peerProfile?.avatarData.orEmpty(),
                            peerInitial = resolvedTitle,
                            accentColor = activeTheme.accent,
                        )
                    }
                }
            }

            // Floating Translucent Frosted Glass Messenger Header Overlay
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
            ) {
                Surface(
                    color = glassTint,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(0.9.dp, glassBorder),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = activeTheme.accent)
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { if (chat != null) showChatInfoSheet = true }
                                .padding(vertical = 2.dp, horizontal = 4.dp)
                                .testTag("chat_header_identity"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val isPeerOnline = PresenceUtils.isProfileOnline(peerProfile)
                            val presenceSubtitle = remember(peerProfile, isPeerOnline, otherTyping, chat?.vanishMode, chat?.groupChat, chat?.memberUids?.size) {
                                when {
                                    otherTyping -> "Typing..."
                                    chat?.vanishMode == true -> "Vanish Mode"
                                    chat?.groupChat == true -> "${chat.memberUids.size} members"
                                    peerProfile != null -> PresenceUtils.formatPresenceLabel(peerProfile)
                                    else -> "Tap for info"
                                }
                            }
                            StoryRingAvatar(
                                avatarData = peerProfile?.avatarData.orEmpty(),
                                fallbackInitial = resolvedTitle,
                                size = 38.dp,
                                ringState = if (otherTyping) StoryRingState.UNSEEN else StoryRingState.NONE,
                                showOnlineDot = isPeerOnline,
                            )
                            Spacer(Modifier.width(9.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = resolvedTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    if (peerProfile?.verified == true) {
                                        Spacer(Modifier.width(4.dp))
                                        VerifiedBadge(size = 13.dp)
                                    }
                                    if (peerUid != null && viewModel.isKnownAdmin(peerUid)) {
                                        Spacer(Modifier.width(4.dp))
                                        AdminBadge(size = 13.dp)
                                    }
                                }
                                Text(
                                    text = presenceSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        otherTyping -> activeTheme.accent
                                        chat?.vanishMode == true -> AuroraMagenta
                                        isPeerOnline -> LumoraGreen
                                        else -> ext.secondaryText
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = if (otherTyping) Modifier.alpha(pulseAlpha) else Modifier,
                                )
                            }
                        }
                        // Clean 3-Action Messenger Bar (Audio, Video, Info)
                        IconButton(
                            onClick = { chat?.let { viewModel.startCall(it, "AUDIO") } },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("chat_audio_call_button"),
                        ) {
                            LumoraDualToneIcon(
                                type = LumoraIconType.AUDIO_CALL,
                                contentDescription = "Audio call",
                                size = 22.dp,
                                selected = true,
                                activeTint = activeTheme.accent,
                            )
                        }
                        IconButton(
                            onClick = { chat?.let { viewModel.startCall(it, "VIDEO") } },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("chat_video_call_button"),
                        ) {
                            LumoraDualToneIcon(
                                type = LumoraIconType.VIDEO_CALL,
                                contentDescription = "Video call",
                                size = 22.dp,
                                selected = true,
                                activeTint = activeTheme.accent,
                            )
                        }
                        IconButton(
                            onClick = { if (chat != null) showChatInfoSheet = true },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("chat_info_button"),
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = "Chat info and themes", tint = activeTheme.accent, modifier = Modifier.size(22.dp))
                        }
                    }
                }

                // Expandable In-Chat Search Bar (triggered from Chat Info)
                AnimatedVisibility(visible = showInChatSearch) {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 2.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search in conversation...", fontSize = 13.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_in_search_input"),
                            )
                            if (searchQuery.isNotBlank()) {
                                Text(
                                    text = if (searchMatchIndices.isEmpty()) "0/0" else "${searchMatchCursor + 1}/${searchMatchIndices.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = activeTheme.accent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp),
                                )
                                IconButton(
                                    onClick = {
                                        if (searchMatchIndices.isNotEmpty()) {
                                            searchMatchCursor = (searchMatchCursor - 1 + searchMatchIndices.size) % searchMatchIndices.size
                                            scope.launch { listState.animateScrollToItem(searchMatchIndices[searchMatchCursor] + 1) }
                                        }
                                    },
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Previous match", modifier = Modifier.size(20.dp))
                                }
                                IconButton(
                                    onClick = {
                                        if (searchMatchIndices.isNotEmpty()) {
                                            searchMatchCursor = (searchMatchCursor + 1) % searchMatchIndices.size
                                            scope.launch { listState.animateScrollToItem(searchMatchIndices[searchMatchCursor] + 1) }
                                        }
                                    },
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Next match", modifier = Modifier.size(20.dp))
                                }
                            }
                            IconButton(
                                onClick = {
                                    showInChatSearch = false
                                    searchQuery = ""
                                },
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Close search", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Floating Scroll-to-Bottom Pill when scrolled up
            AnimatedVisibility(
                visible = showScrollToBottom,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 92.dp),
            ) {
                Surface(
                    onClick = {
                        scope.launch {
                            val target = listState.layoutInfo.totalItemsCount.coerceAtLeast(1) - 1
                            listState.animateScrollToItem(target)
                        }
                    },
                    shape = CircleShape,
                    color = glassTint,
                    border = BorderStroke(0.9.dp, activeTheme.accent.copy(alpha = 0.45f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Scroll to latest message",
                            tint = activeTheme.accent,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            // Floating Bottom Composer Stack Overlay
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
            ) {
                // Expandable Extra Media Tray (+ Video Clip, View-Once Photo)
                AnimatedVisibility(visible = showExtraMediaStrip && !isRecordingVoice) {
                    Surface(
                        color = glassTint,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(0.8.dp, glassBorder),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                onClick = {
                                    showExtraMediaStrip = false
                                    dmVideoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = com.example.ui.theme.TikTokHotPink.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_send_video_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Icon(Icons.Filled.Videocam, contentDescription = null, tint = com.example.ui.theme.TikTokHotPink, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Video Clip", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(
                                onClick = {
                                    showExtraMediaStrip = false
                                    nextPhotoViewOnce = true
                                    dmPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = AuroraMagenta.copy(alpha = 0.14f),
                                modifier = Modifier.weight(1f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = AuroraMagenta, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("View-Once", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Reply OR Inline Edit Banner
                AnimatedVisibility(visible = replyPreview.isNotBlank() || editingMessage != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f))
                            .border(0.8.dp, activeTheme.accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (editingMessage != null) Icons.Filled.Edit else Icons.AutoMirrored.Filled.Reply,
                            contentDescription = null,
                            tint = activeTheme.accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (editingMessage != null) "Editing message" else "Replying to: $replyPreview",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Cancel",
                            modifier = Modifier
                                .size(18.dp)
                                .clickable {
                                    replyPreview = ""
                                    if (editingMessage != null) {
                                        editingMessage = null
                                        inputText = ""
                                    }
                                },
                        )
                    }
                }

                // Floating Frosted Glass Collapsible Smart Messenger Composer OR Voice Recorder Bar
                Surface(
                    color = glassTint,
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(0.9.dp, glassBorder),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    if (isRecordingVoice) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(LumoraHeartRed.copy(alpha = pulseAlpha)),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                                    modifier = Modifier.height(22.dp),
                                ) {
                                    val displayBars = if (liveAmplitudes.isEmpty()) List(14) { 0.25f } else liveAmplitudes
                                    displayBars.forEach { amp ->
                                        Box(
                                            modifier = Modifier
                                                .width(3.dp)
                                                .height((6 + (amp * 16f).toInt()).dp)
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(activeTheme.accent),
                                        )
                                    }
                                }
                                Text(
                                    text = "0:${voiceSeconds.toString().padStart(2, '0')} / 0:45 · Recording audio",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryText,
                                )
                            }
                            TextButton(
                                onClick = {
                                    isRecordingVoice = false
                                    voiceRecorder.cancel()
                                },
                            ) {
                                Text("Cancel", color = ext.secondaryText)
                            }
                            Spacer(Modifier.width(4.dp))
                            Button(
                                onClick = { finishAndSendVoiceNote() },
                                colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue, contentColor = Color.White),
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("voice_send_button"),
                            ) {
                                Text("Send", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        val showFullTools = inputText.isBlank() || composerToolsExpanded
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (showFullTools) {
                                IconButton(
                                    onClick = { showExtraMediaStrip = !showExtraMediaStrip },
                                    enabled = !isSendingMedia,
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(activeTheme.accent.copy(alpha = if (showExtraMediaStrip) 0.28f else 0.14f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (showExtraMediaStrip) Icons.Filled.Close else Icons.Filled.Add,
                                            contentDescription = "More media",
                                            tint = activeTheme.accent,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        showExtraMediaStrip = false
                                        nextPhotoViewOnce = false
                                        dmPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    enabled = !isSendingMedia,
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Icon(Icons.Filled.Photo, contentDescription = "Send photo", tint = activeTheme.accent, modifier = Modifier.size(21.dp))
                                }
                                IconButton(
                                    onClick = {
                                        showExtraMediaStrip = false
                                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                        if (granted) beginVoiceRecording()
                                        else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    },
                                    enabled = !isSendingMedia,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .testTag("chat_voice_record_button"),
                                ) {
                                    LumoraDualToneIcon(
                                        type = LumoraIconType.MIC,
                                        contentDescription = "Record voice note",
                                        size = 20.dp,
                                        selected = true,
                                        activeTint = activeTheme.accent,
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = { composerToolsExpanded = true },
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Expand media tools",
                                        tint = activeTheme.accent,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }

                            // Sleek Messenger Rounded Pill Input with Inline Emoji Button
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                                border = BorderStroke(0.7.dp, ext.hairlineBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(start = 14.dp, end = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        if (inputText.isEmpty()) {
                                            Text(
                                                text = if (editingMessage != null) "Edit message..." else "Message",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = ext.secondaryText,
                                                maxLines = 1,
                                            )
                                        }
                                        BasicTextField(
                                            value = inputText,
                                            onValueChange = {
                                                inputText = it.take(2000)
                                                if (it.isNotEmpty()) {
                                                    composerToolsExpanded = false
                                                    showExtraMediaStrip = false
                                                }
                                            },
                                            singleLine = true,
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onBackground),
                                            cursorBrush = SolidColor(activeTheme.accent),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("chat_message_input"),
                                        )
                                    }
                                    IconButton(
                                        onClick = { showComposerEmojiPicker = true },
                                        enabled = !isSendingMedia,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .testTag("chat_emoji_picker_button"),
                                    ) {
                                        Text("😊", fontSize = 18.sp)
                                    }
                                }
                            }

                            Spacer(Modifier.width(6.dp))
                            if (isSendingMedia) {
                                BanglaTokInlineLoader(
                                    modifier = Modifier.padding(horizontal = 6.dp),
                                    dotSize = 9.dp,
                                )
                            } else {
                                IconButton(
                                    onClick = {
                                        val currentEdit = editingMessage
                                        if (currentEdit != null) {
                                            val trimmed = inputText.trim()
                                            if (trimmed.isNotEmpty()) {
                                                viewModel.editMessage(chatId, currentEdit.id, trimmed)
                                            }
                                            editingMessage = null
                                            inputText = ""
                                        } else if (chat != null) {
                                            val textToSend = inputText.trim().ifBlank { quickEmoji }
                                            viewModel.setChatTyping(chatId, false)
                                            viewModel.sendChatMessage(chat, textToSend, replyToPreview = replyPreview)
                                            inputText = ""
                                            replyPreview = ""
                                            composerToolsExpanded = false
                                        }
                                    },
                                    modifier = Modifier
                                        .size(42.dp)
                                        .scale(sendScale)
                                        .testTag("chat_send_button"),
                                ) {
                                    when {
                                        editingMessage != null -> {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(LumoraGreen),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(Icons.Filled.Check, contentDescription = "Save edit", tint = Color.White, modifier = Modifier.size(19.dp))
                                            }
                                        }
                                        inputText.isBlank() -> {
                                            Text(quickEmoji, fontSize = 23.sp)
                                        }
                                        else -> {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(activeTheme.outgoingBrush),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                                    contentDescription = "Send",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

    // Messenger Chat Info Sheet (Themes, Quick Emoji, Nicknames, Vanish, Folder, Shared Media Gallery)
    if (showChatInfoSheet && chat != null) {
        MessengerChatInfoSheet(
            chat = chat,
            currentUserId = viewModel.currentUserId,
            peerProfile = peerProfile,
            profileById = profileById,
            isPeerAdmin = peerUid != null && viewModel.isKnownAdmin(peerUid),
            sharedMediaMessages = sharedMediaMessages,
            onDismiss = { showChatInfoSheet = false },
            onOpenProfile = onOpenProfile,
            onToggleMute = { viewModel.toggleMuteChat(chat) },
            onTogglePin = { viewModel.togglePinChat(chat) },
            onStartSearch = { showInChatSearch = true },
            onSelectTheme = { theme ->
                viewModel.updateChatMetadata(chat.id, mapOf("themeName" to theme.id), "Theme: ${theme.label}")
            },
            onSelectQuickEmoji = { emoji ->
                viewModel.updateChatQuickEmoji(chat.id, emoji)
            },
            onSetNickname = { targetUid, nickname ->
                viewModel.updateChatNickname(chat, targetUid, nickname)
            },
            onToggleVanishMode = { enabled ->
                viewModel.updateChatMetadata(
                    chat.id,
                    mapOf("vanishMode" to enabled),
                    if (enabled) "Vanish Mode on" else "Vanish Mode off",
                )
            },
            onMoveFolder = { folder ->
                viewModel.moveChatFolder(chat.id, folder)
            },
            onOpenMedia = { mediaMsg ->
                lightboxMessage = mediaMsg
            },
        )
    }

    // Fullscreen Zoomable Photo Lightbox
    lightboxMessage?.let { mediaMsg ->
        MessengerPhotoLightboxDialog(
            mediaData = mediaMsg.mediaData,
            senderName = chat?.nicknames?.get(mediaMsg.senderId)?.takeIf { it.isNotBlank() } ?: mediaMsg.senderUsername,
            caption = mediaMsg.text,
            onDismiss = { lightboxMessage = null },
        )
    }

    // Forward Message Picker Sheet
    forwardingMessage?.let { msgToForward ->
        MessengerForwardSheet(
            message = msgToForward,
            currentChatId = chatId,
            chats = chats,
            profiles = profiles,
            currentUserId = viewModel.currentUserId,
            onForwardToChat = { targetChat -> viewModel.forwardMessageToChat(msgToForward, targetChat) },
            onForwardToProfile = { targetProfile -> viewModel.forwardMessageToUser(msgToForward, targetProfile) },
            onDismiss = { forwardingMessage = null },
        )
    }

    // View-Once Photo Preview Dialog
    viewingOnceMedia?.let { media ->
        AlertDialog(
            onDismissRequest = { viewingOnceMedia = null },
            title = { Text("View-Once Photo", fontWeight = FontWeight.Bold) },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(16.dp)),
                ) {
                    LumoraMediaSurface(media, modifier = Modifier.fillMaxSize())
                }
            },
            confirmButton = {
                Button(onClick = { viewingOnceMedia = null }) { Text("Close") }
            },
        )
    }

    // Messenger Long-Press Message Action Sheet (Toggleable 6-Emoji, Reply, Forward, Edit, Copy, Unsend)
    selectedMsgForActions?.let { msg ->
        ModalBottomSheet(
            onDismissRequest = { selectedMsgForActions = null },
            containerColor = ext.elevatedSheet,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!msg.unsent) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                    ) {
                        GlossyIosReactionBar(
                            selectedEmoji = msg.reactionEmoji.takeIf { it.isNotBlank() },
                            onSelectEmoji = { emoji ->
                                viewModel.toggleReactToMessage(chatId, msg.id, emoji, msg.reactionEmoji)
                                selectedMsgForActions = null
                            },
                            modifier = Modifier.weight(1f),
                        )
                        GlossyEmojiPill(
                            emoji = "+",
                            size = 40.dp,
                            onClick = {
                                emojiPickerTargetMessage = msg
                                selectedMsgForActions = null
                            },
                        )
                    }
                    HorizontalDivider(color = ext.hairlineBorder)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                replyPreview = msg.text.ifBlank { msg.messageType }.take(60)
                                editingMessage = null
                                selectedMsgForActions = null
                            }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = null, tint = activeTheme.accent)
                        Spacer(Modifier.width(12.dp))
                        Text("Reply", style = MaterialTheme.typography.bodyLarge)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                forwardingMessage = msg
                                selectedMsgForActions = null
                            }
                            .padding(vertical = 12.dp, horizontal = 8.dp)
                            .testTag("message_action_forward"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Forward, contentDescription = null, tint = AuroraCyan)
                        Spacer(Modifier.width(12.dp))
                        Text("Forward", style = MaterialTheme.typography.bodyLarge)
                    }

                    if (msg.senderId == viewModel.currentUserId && msg.messageType == "TEXT") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    editingMessage = msg
                                    inputText = msg.text
                                    replyPreview = ""
                                    selectedMsgForActions = null
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, tint = MessengerBlue)
                            Spacer(Modifier.width(12.dp))
                            Text("Edit message", style = MaterialTheme.typography.bodyLarge)
                        }
                    }

                    if (msg.text.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    val clip = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clip.setPrimaryClip(ClipData.newPlainText("BanglaTok Message", msg.text))
                                    viewModel.showToast("Message copied")
                                    selectedMsgForActions = null
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.width(12.dp))
                            Text("Copy text", style = MaterialTheme.typography.bodyLarge)
                        }
                    }

                    if (msg.senderId == viewModel.currentUserId) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.unsendMessage(chatId, msg.id)
                                    selectedMsgForActions = null
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = null, tint = LumoraHeartRed)
                            Spacer(Modifier.width(12.dp))
                            Text("Unsend message", style = MaterialTheme.typography.bodyLarge, color = LumoraHeartRed)
                        }
                    }
                } else {
                    Text(
                        text = "This message was unsent.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.secondaryText,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                }
            }
        }
    }

    // Glossy iOS Emoji Picker Sheet (for Composer or Message Reaction)
    if (showComposerEmojiPicker) {
        IosStyleEmojiPickerSheet(
            title = "iOS Emoji Picker",
            onSelectEmoji = { emoji ->
                inputText = (inputText + emoji).take(2000)
            },
            onDismiss = { showComposerEmojiPicker = false },
        )
    }
    emojiPickerTargetMessage?.let { targetMsg ->
        IosStyleEmojiPickerSheet(
            title = "React to Message",
            onSelectEmoji = { emoji ->
                viewModel.toggleReactToMessage(chatId, targetMsg.id, emoji, targetMsg.reactionEmoji)
            },
            onDismiss = { emojiPickerTargetMessage = null },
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
    val feedState by viewModel.feedPostsState.collectAsStateWithLifecycle()
    val ownPosts by viewModel.ownPosts.collectAsStateWithLifecycle()
    val followingIds = remember(following) { following.map { it.targetId }.toSet() }
    val pendingRequests = remember(followers) { followers.filter { it.status == "REQUESTED" } }
    val postById = remember(feedState, ownPosts) {
        val feedPosts = (feedState as? UiState.Success)?.data.orEmpty()
        (feedPosts + ownPosts + BanglaTokShowcaseData.demoVideos).associateBy { it.id }
    }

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
        var selectedNotifFilter by remember { mutableStateOf("ALL") }
        val notifFilters = listOf(
            "ALL" to "All",
            "LIKE" to "Likes",
            "COMMENT" to "Comments",
            "FOLLOW" to "Followers",
            "MENTION" to "Mentions",
            "REPOST" to "Reposts",
            "MESSAGE" to "Messages",
        )
        val filteredNotifications = remember(notifications, selectedNotifFilter) {
            if (selectedNotifFilter == "ALL") notifications
            else notifications.filter { it.type.equals(selectedNotifFilter, ignoreCase = true) }
        }
        val groupedSections = remember(filteredNotifications) {
            val nowMs = System.currentTimeMillis()
            val dayMs = 24L * 60L * 60L * 1000L
            val weekMs = 7L * dayMs
            val newItems = filteredNotifications.filter { !it.read }
            val readItems = filteredNotifications.filter { it.read }
            val todayItems = readItems.filter {
                val t = it.createdAt?.toDate()?.time ?: 0L
                (nowMs - t) < dayMs
            }
            val weekItems = readItems.filter {
                val t = it.createdAt?.toDate()?.time ?: 0L
                (nowMs - t) in dayMs until weekMs
            }
            val earlierItems = readItems.filter {
                val t = it.createdAt?.toDate()?.time ?: 0L
                (nowMs - t) >= weekMs
            }
            listOf(
                "New" to newItems,
                "Today" to todayItems,
                "This Week" to weekItems,
                "Earlier" to earlierItems,
            ).filter { it.second.isNotEmpty() }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(notifFilters) { (key, label) ->
                val active = selectedNotifFilter == key
                Surface(
                    onClick = { selectedNotifFilter = key },
                    shape = RoundedCornerShape(999.dp),
                    color = if (active) com.example.ui.theme.TikTokHotPink else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                ) {
                    Text(
                        text = label,
                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                    )
                }
            }
        }
        HorizontalDivider(color = ext.hairlineBorder)

        val notifScope = rememberCoroutineScope()
        var isNotifRefreshing by remember { mutableStateOf(false) }

        BanglaTokPullToRefresh(
            isRefreshing = isNotifRefreshing,
            onRefresh = {
                notifScope.launch {
                    isNotifRefreshing = true
                    delay(650L)
                    isNotifRefreshing = false
                    viewModel.showToast("Activity refreshed")
                }
            },
            modifier = Modifier.weight(1f),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 112.dp),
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
                                Text("Get instant alerts for likes, comments, mentions, reposts & DMs.", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.TikTokHotPink, contentColor = Color.White),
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
                                        colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.TikTokHotPink, contentColor = Color.White),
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

            if (filteredNotifications.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Text("You're all caught up! Likes, comments, mentions, reposts, and followers will appear here.", color = ext.secondaryText, textAlign = TextAlign.Center)
                    }
                }
            } else {
                groupedSections.forEach { (sectionTitle, sectionItems) ->
                    item(key = "notif_header_$sectionTitle") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = sectionTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (sectionTitle == "New") com.example.ui.theme.TikTokHotPink else MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "${sectionItems.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.secondaryText,
                            )
                        }
                    }

                    items(sectionItems, key = { it.id }) { item ->
                        val targetPost = item.targetPostId.takeIf { it.isNotBlank() }?.let { postById[it] }
                        val isFollowNotif = item.type.equals("FOLLOW", ignoreCase = true) ||
                            item.type.equals("FOLLOW_REQUEST", ignoreCase = true)
                        val isFollowingActor = item.actorId in followingIds

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (!item.read) com.example.ui.theme.TikTokHotPink.copy(alpha = 0.08f)
                                    else Color.Transparent,
                                )
                                .clickable { onOpenProfile(item.actorId) }
                                .padding(horizontal = 8.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StoryRingAvatar(item.actorAvatar, item.actorUsername, size = 44.dp, ringState = StoryRingState.NONE)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "@${item.actorUsername} ${item.message}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (!item.read) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = formatRelativeTime(item.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryText,
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            if (isFollowNotif) {
                                InstagramFollowButton(
                                    isFollowing = isFollowingActor,
                                    isFollowedByPeer = true,
                                    isRequested = false,
                                    username = item.actorUsername,
                                    onFollowClick = {
                                        viewModel.toggleFollow(
                                            PublicProfile(
                                                id = item.actorId,
                                                userId = item.actorId,
                                                username = item.actorUsername,
                                                avatarData = item.actorAvatar,
                                            ),
                                        )
                                    },
                                    onUnfollowClick = {
                                        viewModel.toggleFollow(
                                            PublicProfile(
                                                id = item.actorId,
                                                userId = item.actorId,
                                                username = item.actorUsername,
                                                avatarData = item.actorAvatar,
                                            ),
                                        )
                                    },
                                    compact = true,
                                )
                            } else if (targetPost != null) {
                                Box(
                                    modifier = Modifier
                                        .width(38.dp)
                                        .height(54.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF141720))
                                        .border(0.7.dp, ext.hairlineBorder, RoundedCornerShape(8.dp)),
                                ) {
                                    LumoraMediaSurface(
                                        mediaUrl = targetPost.videoCoverData.ifBlank {
                                            targetPost.mediaUrls.firstOrNull().orEmpty().ifBlank { targetPost.id }
                                        },
                                        filterName = targetPost.filterName,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}
