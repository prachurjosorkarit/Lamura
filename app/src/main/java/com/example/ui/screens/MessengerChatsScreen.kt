package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MessengerChat
import com.example.data.model.MessengerUser
import com.example.ui.components.MessengerAvatar
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.LocalMessengerColors
import com.example.ui.theme.LocalMessengerStrings
import com.example.ui.theme.MessengerBlue
import com.example.ui.theme.MessengerViolet
import com.example.ui.theme.rememberMessengerHaptic
import com.example.viewmodel.MessengerViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MessengerChatsTabScreen(
    viewModel: MessengerViewModel,
    onOpenChat: (String) -> Unit,
    onOpenMenu: () -> Unit,
) {
    val chats by viewModel.chats.collectAsState()
    val users by viewModel.users.collectAsState()
    val stories by viewModel.stories.collectAsState()
    val myProfile by viewModel.myProfile.collectAsState()
    val ext = LocalMessengerColors.current
    val strings = LocalMessengerStrings.current
    val haptic = rememberMessengerHaptic()

    var searchQuery by remember { mutableStateOf("") }
    var filterIndex by remember { mutableIntStateOf(0) } // 0=All, 1=Unread, 2=Groups, 3=Archived
    var showNewChatSheet by remember { mutableStateOf(false) }
    var showNoteSheet by remember { mutableStateOf(false) }
    var actionMenuChat by remember { mutableStateOf<MessengerChat?>(null) }

    val otherUsers = remember(users, viewModel.currentUid) {
        users.filter { (it.uid.ifBlank { it.id }) != viewModel.currentUid }
    }
    val userById = remember(users) { users.associateBy { it.uid.ifBlank { it.id } } }

    val filteredChats = remember(chats, searchQuery, filterIndex, viewModel.currentUid) {
        chats.filter { chat ->
            val archived = viewModel.currentUid in chat.archivedByUids
            val matchesFilter = when (filterIndex) {
                1 -> !archived && chat.lastSenderUid.isNotBlank() && chat.lastSenderUid != viewModel.currentUid &&
                    (chat.lastReadBy[viewModel.currentUid] ?: 0L) < (chat.updatedAt?.toDate()?.time ?: 0L)
                2 -> !archived && chat.isGroup
                3 -> archived
                else -> !archived
            }
            val title = chat.displayTitle(viewModel.currentUid)
            val matchesQuery = searchQuery.isBlank() ||
                title.contains(searchQuery, ignoreCase = true) ||
                chat.lastMessage.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        // iOS-styled Messenger Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = ext.searchPillBg,
                border = BorderStroke(0.8.dp, ext.hairlineBorder),
                modifier = Modifier.size(40.dp),
            ) {
                IconButton(onClick = { haptic.tap(); onOpenMenu() }, modifier = Modifier.testTag("chats_menu_btn")) {
                    Icon(Icons.Rounded.Menu, contentDescription = "Menu")
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = strings.chats,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
            )
            Surface(
                shape = CircleShape,
                color = ext.searchPillBg,
                border = BorderStroke(0.8.dp, ext.hairlineBorder),
                modifier = Modifier.size(40.dp),
            ) {
                IconButton(
                    onClick = { haptic.tap(); showNewChatSheet = true },
                    modifier = Modifier.testTag("chats_compose_btn"),
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = strings.newMessage, modifier = Modifier.size(20.dp))
                }
            }
        }

        // iOS Frosted Rounded Search Pill
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ext.searchPillBg,
            border = BorderStroke(0.8.dp, ext.hairlineBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .height(44.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = ext.secondaryText, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(strings.search, color = ext.secondaryText, style = MaterialTheme.typography.bodyMedium)
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(ext.accentPrimary),
                        modifier = Modifier.fillMaxWidth().testTag("chats_search_input"),
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = ext.secondaryText, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 10.dp, bottom = 112.dp),
        ) {
            // Active Now + 24h Notes Horizontal Strip (Messenger signature!)
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // My Note Bubble
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(72.dp)
                                .clickable { haptic.tap(); showNoteSheet = true }
                                .testTag("my_note_item"),
                        ) {
                            Box(contentAlignment = Alignment.TopCenter) {
                                Box(modifier = Modifier.padding(top = 14.dp)) {
                                    MessengerAvatar(
                                        name = myProfile.displayName,
                                        avatarData = myProfile.avatarData,
                                        size = 58.dp,
                                        isOnline = myProfile.activeStatus,
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.9.dp, ext.hairlineBorder),
                                    shadowElevation = 3.dp,
                                ) {
                                    Text(
                                        text = if (myProfile.noteText.isNotBlank()) {
                                            "${myProfile.noteEmoji} ${myProfile.noteText.take(10)}"
                                        } else {
                                            if (strings.isBangla) "+ নোট" else "+ Note"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = strings.yourNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    // Active Friends Strip
                    items(otherUsers, key = { it.uid.ifBlank { it.id } }) { peer ->
                        val peerUid = peer.uid.ifBlank { peer.id }
                        val hasStory = stories.any { it.authorUid == peerUid && viewModel.currentUid !in it.viewedByUids }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(72.dp)
                                .clickable {
                                    haptic.tap()
                                    viewModel.openDirectChat(peer, onOpenChat)
                                },
                        ) {
                            Box(contentAlignment = Alignment.TopCenter) {
                                Box(modifier = Modifier.padding(top = 14.dp)) {
                                    MessengerAvatar(
                                        name = peer.displayName,
                                        avatarData = peer.avatarData,
                                        size = 58.dp,
                                        isOnline = peer.activeStatus,
                                        hasUnreadStory = hasStory,
                                    )
                                }
                                if (peer.noteText.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(0.9.dp, ext.hairlineBorder),
                                        shadowElevation = 3.dp,
                                    ) {
                                        Text(
                                            text = "${peer.noteEmoji} ${peer.noteText.take(9)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = peer.displayName.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Filter Pills (All / Unread / Groups / Archived)
            item {
                val labels = if (strings.isBangla) {
                    listOf("সব", "আনরিড", "গ্রুপস", "আর্কাইভ")
                } else {
                    listOf("All", "Unread", "Groups", "Archived")
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(labels.size) { idx ->
                        FilterChip(
                            selected = filterIndex == idx,
                            onClick = { haptic.tap(); filterIndex = idx },
                            label = { Text(labels[idx], fontWeight = FontWeight.SemiBold) },
                            shape = RoundedCornerShape(18.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ext.accentPrimary.copy(alpha = 0.20f),
                                selectedLabelColor = ext.accentPrimary,
                            ),
                        )
                    }
                }
            }

            if (filteredChats.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.hairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("💬", fontSize = 42.sp)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (strings.isBangla) "কোনো চ্যাট নেই — নতুন কথা শুরু করুন!" else "Start your first conversation",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (strings.isBangla) {
                                    "বন্ধুকে মেসেজ দিন, গ্রুপ চ্যাট খুলুন অথবা HD অডিও/ভিডিও কল করুন।"
                                } else {
                                    "Send a message, create a group chat, or start a live audio & video call."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryText,
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = { haptic.tap(); showNewChatSheet = true },
                                colors = ButtonDefaults.buttonColors(containerColor = ext.accentPrimary),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.testTag("empty_new_chat_btn"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.newMessage)
                            }
                        }
                    }
                }
            } else {
                items(filteredChats, key = { it.id }) { chat ->
                    val title = chat.displayTitle(viewModel.currentUid)
                    val peerUid = chat.peerUid(viewModel.currentUid)
                    val peerUser = userById[peerUid]
                    val isOnline = !chat.isGroup && (peerUser?.activeStatus ?: false)
                    val isUnread = chat.lastSenderUid.isNotBlank() &&
                        chat.lastSenderUid != viewModel.currentUid &&
                        (chat.lastReadBy[viewModel.currentUid] ?: 0L) < (chat.updatedAt?.toDate()?.time ?: 0L)
                    val isPinned = viewModel.currentUid in chat.pinnedByUids
                    val isMuted = viewModel.currentUid in chat.mutedByUids
                    val isOtherTyping = chat.typingUids.any { it != viewModel.currentUid }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = { haptic.tap(); onOpenChat(chat.id) },
                                onLongClick = { haptic.heavy(); actionMenuChat = chat },
                            )
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("chat_row_${chat.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MessengerAvatar(
                            name = title,
                            avatarData = chat.displayAvatar(viewModel.currentUid),
                            size = 56.dp,
                            isOnline = isOnline,
                            isGroup = chat.isGroup,
                            groupEmoji = chat.groupEmoji,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontSize = 15.5.sp,
                                    fontWeight = if (isUnread) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                if (chat.streakDays >= 2L) {
                                    Spacer(Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFFF6B35).copy(alpha = 0.16f),
                                    ) {
                                        Text(
                                            text = "🔥${chat.streakDays}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFF8C42),
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                                if (isPinned) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.PushPin, contentDescription = "Pinned", tint = ext.accentPrimary, modifier = Modifier.size(13.dp))
                                }
                                if (isMuted) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.NotificationsOff, contentDescription = "Muted", tint = ext.secondaryText, modifier = Modifier.size(13.dp))
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val prefix = if (chat.lastSenderUid == viewModel.currentUid) "You: " else ""
                                Text(
                                    text = if (isOtherTyping) strings.typing else "$prefix${chat.lastMessage.ifBlank { "Say hi 👋" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 13.sp,
                                    fontWeight = if (isUnread || isOtherTyping) FontWeight.Bold else FontWeight.Normal,
                                    color = when {
                                        isOtherTyping -> ext.accentPrimary
                                        isUnread -> MaterialTheme.colorScheme.onSurface
                                        else -> ext.secondaryText
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Text(
                                    text = " · ${formatRelativeTime(chat.updatedAt)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryText,
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        if (isUnread) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(MessengerBlue),
                            )
                        }
                    }
                }
            }
        }
    }

    // Long-press Chat Actions Sheet (Pin / Mute / Archive)
    actionMenuChat?.let { chat ->
        ModalBottomSheet(
            onDismissRequest = { actionMenuChat = null },
            containerColor = ext.elevatedSheet,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(chat.displayTitle(viewModel.currentUid), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                val pinned = viewModel.currentUid in chat.pinnedByUids
                val muted = viewModel.currentUid in chat.mutedByUids
                val archived = viewModel.currentUid in chat.archivedByUids

                SheetOptionRow(
                    icon = Icons.Rounded.PushPin,
                    label = if (pinned) "Unpin chat" else "Pin to top",
                    onClick = { viewModel.togglePinChat(chat); actionMenuChat = null },
                )
                SheetOptionRow(
                    icon = Icons.Rounded.NotificationsOff,
                    label = if (muted) "Unmute notifications" else "Mute notifications",
                    onClick = { viewModel.toggleMuteChat(chat); actionMenuChat = null },
                )
                SheetOptionRow(
                    icon = Icons.Rounded.Archive,
                    label = if (archived) "Unarchive chat" else "Archive chat",
                    onClick = { viewModel.toggleArchiveChat(chat); actionMenuChat = null },
                )
                Spacer(Modifier.height(10.dp))
            }
        }
    }

    // Share 24h Note Sheet
    if (showNoteSheet) {
        var noteText by remember { mutableStateOf(myProfile.noteText) }
        var noteEmoji by remember { mutableStateOf(myProfile.noteEmoji.ifBlank { "✨" }) }
        ModalBottomSheet(
            onDismissRequest = { showNoteSheet = false },
            containerColor = ext.elevatedSheet,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (strings.isBangla) "২৪ ঘণ্টার মেসেঞ্জার নোট" else "Share a 24h Note",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("✨", "☕", "🎧", "🔥", "📚", "🌙", "💬", "😊")) { em ->
                        Surface(
                            shape = CircleShape,
                            color = if (noteEmoji == em) ext.accentPrimary.copy(alpha = 0.24f) else ext.searchPillBg,
                            border = BorderStroke(1.dp, if (noteEmoji == em) ext.accentPrimary else ext.hairlineBorder),
                            modifier = Modifier.size(42.dp).clickable { noteEmoji = em },
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text(em, fontSize = 18.sp) }
                        }
                    }
                }
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { if (it.length <= 60) noteText = it },
                    label = { Text(if (strings.isBangla) "মনে কী চলছে?" else "Share a thought...") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        viewModel.saveMyNote(noteText, noteEmoji)
                        showNoteSheet = false
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ext.accentPrimary),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                ) {
                    Text(if (strings.isBangla) "নোট শেয়ার করুন" else "Share Note", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }

    // New Message / Create Group Sheet
    if (showNewChatSheet) {
        NewChatOrGroupSheet(
            users = otherUsers,
            myProfile = myProfile,
            onDismiss = { showNewChatSheet = false },
            onStartDirect = { peer ->
                showNewChatSheet = false
                viewModel.openDirectChat(peer, onOpenChat)
            },
            onCreateGroup = { selectedPeers, groupName, emoji ->
                showNewChatSheet = false
                viewModel.createGroupChat(selectedPeers, groupName, emoji, onOpenChat)
            },
        )
    }
}

@Composable
private fun SheetOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val ext = LocalMessengerColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ext.searchPillBg,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(icon, contentDescription = null, tint = ext.accentPrimary, modifier = Modifier.size(20.dp))
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewChatOrGroupSheet(
    users: List<MessengerUser>,
    myProfile: MessengerUser,
    onDismiss: () -> Unit,
    onStartDirect: (MessengerUser) -> Unit,
    onCreateGroup: (List<MessengerUser>, String, String) -> Unit,
) {
    val ext = LocalMessengerColors.current
    val strings = LocalMessengerStrings.current
    var isGroupMode by remember { mutableStateOf(false) }
    var groupName by remember { mutableStateOf("") }
    var groupEmoji by remember { mutableStateOf("👥") }
    val selectedUids = remember { mutableStateListOf<String>() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ext.elevatedSheet,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isGroupMode) strings.newGroup else strings.newMessage,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isGroupMode) MessengerViolet.copy(alpha = 0.2f) else ext.searchPillBg,
                    modifier = Modifier.clickable { isGroupMode = !isGroupMode },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Rounded.GroupAdd, contentDescription = null, tint = MessengerViolet, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (isGroupMode) "1-on-1" else strings.newGroup,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            if (isGroupMode) {
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    label = { Text(if (strings.isBangla) "গ্রুপের নাম" else "Group name") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("👥", "🔥", "🎉", "💼", "🎮", "❤️", "✈️")) { em ->
                        Surface(
                            shape = CircleShape,
                            color = if (groupEmoji == em) ext.accentPrimary.copy(alpha = 0.25f) else ext.searchPillBg,
                            modifier = Modifier.size(38.dp).clickable { groupEmoji = em },
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text(em, fontSize = 16.sp) }
                        }
                    }
                }
            }

            // Saved Messages (Chat with yourself)
            if (!isGroupMode) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ext.searchPillBg,
                    modifier = Modifier.fillMaxWidth().clickable { onStartDirect(myProfile) },
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        MessengerAvatar(name = myProfile.displayName, avatarData = myProfile.avatarData, size = 44.dp, isOnline = true)
                        Column {
                            Text(if (strings.isBangla) "নিজেকে মেসেজ (Saved Notes)" else "Message Yourself (Saved)", fontWeight = FontWeight.Bold)
                            Text("Private cloud notes & reminders", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.height(260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(users, key = { it.uid.ifBlank { it.id } }) { peer ->
                    val uid = peer.uid.ifBlank { peer.id }
                    val isSelected = uid in selectedUids
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) ext.accentPrimary.copy(alpha = 0.16f) else ext.searchPillBg,
                        border = BorderStroke(1.dp, if (isSelected) ext.accentPrimary else Color.Transparent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isGroupMode) {
                                    if (isSelected) selectedUids.remove(uid) else selectedUids.add(uid)
                                } else {
                                    onStartDirect(peer)
                                }
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MessengerAvatar(name = peer.displayName, avatarData = peer.avatarData, size = 44.dp, isOnline = peer.activeStatus)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(peer.displayName, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = if (peer.activeStatus) strings.activeNow else "@${peer.username.ifBlank { "user" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryText,
                                )
                            }
                            if (isGroupMode && isSelected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ext.accentPrimary)
                            }
                        }
                    }
                }
            }

            if (isGroupMode) {
                Button(
                    onClick = {
                        val chosen = users.filter { (it.uid.ifBlank { it.id }) in selectedUids }
                        onCreateGroup(chosen, groupName.ifBlank { "New Group" }, groupEmoji)
                    },
                    enabled = selectedUids.isNotEmpty(),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ext.accentPrimary),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                ) {
                    Text(
                        text = "${strings.newGroup} (${selectedUids.size + 1})",
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}
