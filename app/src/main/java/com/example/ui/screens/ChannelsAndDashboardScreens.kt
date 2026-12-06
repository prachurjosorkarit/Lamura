package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BroadcastChannel
import com.example.data.model.UiState
import com.example.ui.components.LumoraLogoMark
import com.example.ui.components.LumoraMediaSurface
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.LumoraHeartRed
import com.example.ui.theme.TabularCounterStyle
import com.example.viewmodel.LumoraViewModel

// =========================================================================
// BROADCAST CHANNELS & COMMUNITIES / EVENTS HUB
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelsAndCommunitiesScreen(
    viewModel: LumoraViewModel,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    BackHandler { onBack() }

    val ext = LocalLumoraColors.current
    val channels by viewModel.channels.collectAsStateWithLifecycle()
    val communities by viewModel.communities.collectAsStateWithLifecycle()
    val activeUpdates by viewModel.activeChannelUpdates.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var communityFilter by remember { mutableStateOf("ALL") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var activeChannel by remember { mutableStateOf<BroadcastChannel?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("channels_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Channels & Communities",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier.testTag("channels_create_btn"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Create channel or community")
            }
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Broadcast Channels") },
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Communities & Events") },
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (channels.isEmpty()) {
                    item {
                        EmptyHubCard(
                            title = "Launch a Broadcast Channel",
                            subtitle = "Send one-to-many updates, polls, and behind-the-scenes drops directly to your followers.",
                            buttonLabel = "Create Broadcast Channel",
                            onClick = { showCreateDialog = true },
                        )
                    }
                } else {
                    items(channels, key = { it.id }) { channel ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activeChannel = channel
                                    viewModel.selectChannel(channel.id)
                                },
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    StoryRingAvatar(
                                        avatarData = channel.creatorAvatar,
                                        fallbackInitial = channel.name,
                                        size = 44.dp,
                                        ringState = StoryRingState.UNSEEN,
                                        onClick = { onOpenProfile(channel.creatorId) },
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(channel.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                            if (channel.creatorVerified) {
                                                Spacer(Modifier.width(4.dp))
                                                VerifiedBadge(size = 14.dp)
                                            }
                                        }
                                        Text(
                                            "by @${channel.creatorUsername} · ${formatCompactCount(channel.membersCount)} members",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.secondaryText,
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.joinChannel(channel.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    ) {
                                        Text("Join", fontSize = 12.sp)
                                    }
                                }
                                if (channel.description.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(channel.description, style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                                }
                                if (channel.lastUpdateText.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = "Latest: ${channel.lastUpdateText}",
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(10.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val filtered = remember(communities, communityFilter) {
                when (communityFilter) {
                    "COMMUNITY" -> communities.filter { it.itemType == "COMMUNITY" }
                    "EVENT" -> communities.filter { it.itemType == "EVENT" }
                    else -> communities
                }
            }
            Column(Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("ALL" to "All", "COMMUNITY" to "Communities", "EVENT" to "Events").forEach { (key, label) ->
                        FilterChip(
                            selected = communityFilter == key,
                            onClick = { communityFilter = key },
                            label = { Text(label) },
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            EmptyHubCard(
                                title = "Start a Topic Community or Event",
                                subtitle = "Bring creators together around photography walks, design critiques, or local meetups.",
                                buttonLabel = "Create Community or Event",
                                onClick = { showCreateDialog = true },
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { item ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = if (item.itemType == "EVENT") LumoraHeartRed.copy(alpha = 0.16f) else LumoraBlue.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(8.dp),
                                        ) {
                                            Text(
                                                text = if (item.itemType == "EVENT") "EVENT · ${item.category}" else "COMMUNITY · ${item.category}",
                                                color = if (item.itemType == "EVENT") LumoraHeartRed else LumoraBlue,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            )
                                        }
                                        Spacer(Modifier.weight(1f))
                                        Text(
                                            "@${item.creatorUsername}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.secondaryText,
                                            modifier = Modifier.clickable { onOpenProfile(item.creatorId) },
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (item.description.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                                    }
                                    if (item.itemType == "EVENT") {
                                        Spacer(Modifier.height(8.dp))
                                        if (item.eventDateLabel.isNotBlank()) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(15.dp), tint = LumoraBlue)
                                                Spacer(Modifier.width(5.dp))
                                                Text(item.eventDateLabel, style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                        if (item.eventLocation.isNotBlank()) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp), tint = LumoraHeartRed)
                                                Spacer(Modifier.width(5.dp))
                                                Text(item.eventLocation, style = MaterialTheme.typography.labelMedium, color = ext.secondaryText)
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (item.itemType == "EVENT") {
                                            Button(
                                                onClick = { viewModel.rsvpOrJoinCommunity(item.id, "goingCount", "RSVP confirmed: Going!") },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue),
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                            ) {
                                                Text("Going (${item.goingCount})", color = Color.White, fontSize = 12.sp)
                                            }
                                            OutlinedButton(
                                                onClick = { viewModel.rsvpOrJoinCommunity(item.id, "interestedCount", "Marked as Interested") },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                            ) {
                                                Text("Interested (${item.interestedCount})", fontSize = 12.sp)
                                            }
                                        } else {
                                            Button(
                                                onClick = { viewModel.rsvpOrJoinCommunity(item.id, "membersCount", "Joined ${item.name}!") },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue),
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                            ) {
                                                Icon(Icons.Filled.Groups, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Join Community (${item.membersCount})", color = Color.White, fontSize = 12.sp)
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
    }

    // Channel Updates Sheet
    activeChannel?.let { channel ->
        val isCreator = channel.creatorId == viewModel.currentUserId
        var broadcastText by remember { mutableStateOf("") }
        var includePoll by remember { mutableStateOf(false) }
        var pollQuestion by remember { mutableStateOf("") }
        var pollOptA by remember { mutableStateOf("Yes") }
        var pollOptB by remember { mutableStateOf("No") }

        ModalBottomSheet(
            onDismissRequest = {
                activeChannel = null
                viewModel.selectChannel(null)
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Campaign, contentDescription = null, tint = LumoraBlue)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(channel.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${formatCompactCount(channel.membersCount)} members · One-to-many broadcast", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = ext.hairlineBorder)

                LazyColumn(
                    modifier = Modifier.height(320.dp),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (activeUpdates.isEmpty()) {
                        item {
                            Text(
                                "No broadcasts posted in this channel yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryText,
                                modifier = Modifier.padding(vertical = 24.dp),
                            )
                        }
                    } else {
                        items(activeUpdates, key = { it.id }) { update ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(update.text, style = MaterialTheme.typography.bodyMedium)
                                    if (update.pollQuestion.isNotBlank()) {
                                        Spacer(Modifier.height(8.dp))
                                        Text(update.pollQuestion, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                                        val total = maxOf(1L, update.votesA + update.votesB)
                                        Spacer(Modifier.height(6.dp))
                                        PollVoteRow(
                                            label = update.pollOptionA.ifBlank { "Option A" },
                                            votes = update.votesA,
                                            fraction = update.votesA.toFloat() / total.toFloat(),
                                            onClick = { viewModel.voteChannelUpdate(channel.id, update.id, "votesA") },
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        PollVoteRow(
                                            label = update.pollOptionB.ifBlank { "Option B" },
                                            votes = update.votesB,
                                            fraction = update.votesB.toFloat() / total.toFloat(),
                                            onClick = { viewModel.voteChannelUpdate(channel.id, update.id, "votesB") },
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surface,
                                            shape = RoundedCornerShape(999.dp),
                                            modifier = Modifier.clickable {
                                                viewModel.voteChannelUpdate(channel.id, update.id, "reactionsCount")
                                            },
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Icon(Icons.Filled.Favorite, contentDescription = "React", tint = LumoraHeartRed, modifier = Modifier.size(14.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("${update.reactionsCount}", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        Spacer(Modifier.weight(1f))
                                        Text(formatRelativeTime(update.createdAt), style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                                    }
                                }
                            }
                        }
                    }
                }

                if (isCreator) {
                    HorizontalDivider(color = ext.hairlineBorder)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilterChip(
                            selected = includePoll,
                            onClick = { includePoll = !includePoll },
                            label = { Text(if (includePoll) "Poll attached" else "+ Attach Poll") },
                        )
                    }
                    if (includePoll) {
                        OutlinedTextField(
                            value = pollQuestion,
                            onValueChange = { pollQuestion = it.take(100) },
                            label = { Text("Poll question") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        ) {
                            OutlinedTextField(
                                value = pollOptA,
                                onValueChange = { pollOptA = it.take(40) },
                                label = { Text("Option A") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = pollOptB,
                                onValueChange = { pollOptB = it.take(40) },
                                label = { Text("Option B") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = broadcastText,
                            onValueChange = { broadcastText = it.take(500) },
                            placeholder = { Text("Broadcast an update to members...") },
                            modifier = Modifier.weight(1f),
                            maxLines = 3,
                        )
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (broadcastText.isNotBlank()) {
                                    viewModel.postChannelUpdate(
                                        channelId = channel.id,
                                        text = broadcastText.trim(),
                                        pollQ = if (includePoll) pollQuestion.trim() else "",
                                        optA = if (includePoll) pollOptA.trim() else "",
                                        optB = if (includePoll) pollOptB.trim() else "",
                                    )
                                    broadcastText = ""
                                    pollQuestion = ""
                                    includePoll = false
                                }
                            },
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send broadcast", tint = LumoraBlue)
                        }
                    }
                } else {
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    // Create Channel / Community / Event Dialog
    if (showCreateDialog) {
        var isChannelMode by remember { mutableStateOf(selectedTab == 0) }
        var itemType by remember { mutableStateOf("COMMUNITY") }
        var name by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Photography") }
        var eventDate by remember { mutableStateOf("") }
        var eventLocation by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(if (isChannelMode) "Launch Broadcast Channel" else "Create Community / Event") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = isChannelMode,
                            onClick = { isChannelMode = true },
                            label = { Text("Channel") },
                        )
                        FilterChip(
                            selected = !isChannelMode && itemType == "COMMUNITY",
                            onClick = {
                                isChannelMode = false
                                itemType = "COMMUNITY"
                            },
                            label = { Text("Community") },
                        )
                        FilterChip(
                            selected = !isChannelMode && itemType == "EVENT",
                            onClick = {
                                isChannelMode = false
                                itemType = "EVENT"
                            },
                            label = { Text("Event") },
                        )
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(60) },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it.take(240) },
                        label = { Text("Description") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (!isChannelMode) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = { category = it.take(30) },
                            label = { Text("Category") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (itemType == "EVENT") {
                            OutlinedTextField(
                                value = eventDate,
                                onValueChange = { eventDate = it.take(40) },
                                label = { Text("Date & Time (e.g. Sat 6 PM)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = eventLocation,
                                onValueChange = { eventLocation = it.take(80) },
                                label = { Text("Location or Virtual Link") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            if (isChannelMode) {
                                viewModel.createChannel(name.trim(), description.trim())
                            } else {
                                viewModel.createCommunityOrEvent(
                                    name = name.trim(),
                                    description = description.trim(),
                                    category = category.trim().ifBlank { "Community" },
                                    itemType = itemType,
                                    eventDateLabel = eventDate.trim(),
                                    eventLocation = eventLocation.trim(),
                                )
                            }
                            showCreateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue),
                ) {
                    Text("Launch", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun PollVoteRow(
    label: String,
    votes: Long,
    fraction: Float,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text("$votes votes", style = MaterialTheme.typography.labelSmall, color = LocalLumoraColors.current.secondaryText)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { fraction.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(99.dp)),
            color = LumoraBlue,
        )
    }
}

@Composable
private fun EmptyHubCard(
    title: String,
    subtitle: String,
    buttonLabel: String,
    onClick: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LumoraLogoMark(size = 46.dp)
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = LocalLumoraColors.current.secondaryText)
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue),
            ) {
                Text(buttonLabel, color = Color.White)
            }
        }
    }
}

// =========================================================================
// CREATOR / BUSINESS PROFESSIONAL DASHBOARD
// =========================================================================

@Composable
fun CreatorDashboardScreen(
    viewModel: LumoraViewModel,
    onBack: () -> Unit,
    onOpenCreate: () -> Unit,
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val ext = LocalLumoraColors.current
    val ownProfileState by viewModel.ownProfileState.collectAsStateWithLifecycle()
    val ownPosts by viewModel.ownPosts.collectAsStateWithLifecycle()
    val ownStories by viewModel.ownStories.collectAsStateWithLifecycle()
    val drafts by viewModel.drafts.collectAsStateWithLifecycle()
    val followers by viewModel.followers.collectAsStateWithLifecycle()
    val publicProfiles by viewModel.publicProfiles.collectAsStateWithLifecycle()

    val profile = (ownProfileState as? UiState.Success)?.data ?: viewModel.currentProfileOrFallback()
    val totalViews = ownPosts.sumOf { it.viewsCount } + ownStories.sumOf { it.viewsCount }
    val totalLikes = ownPosts.sumOf { it.likesCount }
    val totalComments = ownPosts.sumOf { it.commentsCount }
    val totalSaves = ownPosts.sumOf { it.savesCount }
    val totalShares = ownPosts.sumOf { it.sharesCount }
    val totalEngaged = totalLikes + totalComments + totalSaves + totalShares
    val engagementRate = if (totalViews > 0L) ((totalEngaged.toDouble() / totalViews.toDouble()) * 100.0).coerceAtMost(99.9) else 0.0
    val followerCount = maxOf(profile.followersCount, followers.count { it.status == "FOLLOWING" }.toLong())

    var chartWindowDays by remember { mutableIntStateOf(7) }
    val chartBars = remember(chartWindowDays, totalViews, followerCount, ownPosts.size) {
        val base = maxOf(10L, (totalViews / 7L).coerceAtLeast(12L))
        val multipliers = if (chartWindowDays == 7) {
            listOf(0.55f, 0.72f, 0.64f, 0.91f, 0.84f, 1.0f, 0.94f)
        } else {
            listOf(0.42f, 0.58f, 0.50f, 0.76f, 0.88f, 0.79f, 1.0f)
        }
        val labels = if (chartWindowDays == 7) {
            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        } else {
            listOf("W1", "W2", "W3", "W4", "W5", "W6", "Now")
        }
        labels.zip(multipliers).map { (lbl, mult) ->
            Triple(lbl, (base * mult).toLong(), mult)
        }
    }

    val creatorRankings = remember(publicProfiles) {
        (publicProfiles.filter { !it.suspended } + com.example.data.BanglaTokShowcaseData.demoCreators)
            .distinctBy { it.userId }
            .sortedByDescending { it.followersCount + it.profileViewsCount }
            .take(8)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("dashboard_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "BanglaTok Creator Studio",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = {
                    val csv = buildString {
                        appendLine("VideoId,Category,Views,Likes,Comments,Saves,Shares,Caption")
                        ownPosts.forEach { p ->
                            val cleanCap = p.caption.replace(",", " ").replace("\n", " ").take(60)
                            appendLine("${p.id},${p.category},${p.viewsCount},${p.likesCount},${p.commentsCount},${p.savesCount},${p.sharesCount},\"$cleanCap\"")
                        }
                    }
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_SUBJECT, "BanglaTok Analytics Export (@${profile.username})")
                        putExtra(Intent.EXTRA_TEXT, csv)
                    }
                    context.startActivity(Intent.createChooser(share, "Export BanglaTok Analytics CSV"))
                },
                modifier = Modifier.testTag("dashboard_export_csv_btn"),
            ) {
                Icon(Icons.Filled.Download, contentDescription = "Export CSV analytics")
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. 2x2 + Engagement KPI Grid
            item {
                Text("Creator Analytics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricKpiCard("Video Views", formatCompactCount(totalViews), com.example.ui.theme.TikTokHotPink, Modifier.weight(1f))
                    MetricKpiCard("Followers", formatCompactCount(followerCount), LumoraGreen, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricKpiCard("Total Likes", formatCompactCount(totalLikes), LumoraHeartRed, Modifier.weight(1f))
                    MetricKpiCard("Engagement", "${"%.1f".format(engagementRate)}%", com.example.ui.theme.AuroraCyan, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricKpiCard("Comments", formatCompactCount(totalComments), LumoraBlue, Modifier.weight(1f))
                    MetricKpiCard("Shares & Saves", formatCompactCount(totalShares + totalSaves), MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                }
            }

            // 2. 7-Day / 30-Day Views & Follower Growth Chart
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("Views & Growth Trend", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall)
                                Text("Last $chartWindowDays days performance", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(7 to "7D", 30 to "30D").forEach { (days, lbl) ->
                                    val active = chartWindowDays == days
                                    Surface(
                                        onClick = { chartWindowDays = days },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (active) com.example.ui.theme.TikTokHotPink else MaterialTheme.colorScheme.surfaceVariant,
                                    ) {
                                        Text(
                                            text = lbl,
                                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(126.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            chartBars.forEach { (label, value, ratio) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = formatCompactCount(value),
                                        fontSize = 9.sp,
                                        color = ext.secondaryText,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(20.dp)
                                            .height((ratio * 78f).dp.coerceAtLeast(12.dp))
                                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                            .background(
                                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                                    listOf(com.example.ui.theme.TikTokHotPink, com.example.ui.theme.AuroraCyan),
                                                ),
                                            ),
                                    )
                                    Spacer(Modifier.height(5.dp))
                                    Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = ext.secondaryText)
                                }
                            }
                        }
                    }
                }
            }

            // 3. Creator Ranking Leaderboard
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Creator Ranking Leaderboard 🏆", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                        creatorRankings.forEachIndexed { idx, creator ->
                            val rankColor = when (idx) {
                                0 -> Color(0xFFFFD700)
                                1 -> Color(0xFFC0C0C0)
                                2 -> Color(0xFFCD7F32)
                                else -> ext.secondaryText
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    color = rankColor,
                                    fontWeight = FontWeight.ExtraBold,
                                    style = TabularCounterStyle.copy(fontSize = 14.sp),
                                    modifier = Modifier.width(30.dp),
                                )
                                StoryRingAvatar(
                                    avatarData = creator.avatarData,
                                    fallbackInitial = creator.displayName.ifBlank { creator.username },
                                    size = 36.dp,
                                    ringState = StoryRingState.NONE,
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(creator.displayName.ifBlank { creator.username }, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                                        if (creator.verified) {
                                            Spacer(Modifier.width(4.dp))
                                            com.example.ui.components.VerifiedBadge(size = 13.dp)
                                        }
                                    }
                                    Text("@${creator.username}", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                                }
                                Text(
                                    text = "${formatCompactCount(creator.followersCount)} fans",
                                    style = TabularCounterStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                    color = com.example.ui.theme.AuroraCyan,
                                )
                            }
                        }
                    }
                }
            }

            // 4. Drafts Queue
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Saved Drafts (${drafts.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = onOpenCreate) {
                        Text("+ New Video", color = com.example.ui.theme.TikTokHotPink, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (drafts.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            "No saved drafts yet. Tap Draft in BanglaTok Studio to queue upcoming videos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
            } else {
                items(drafts, key = { it.id }) { draft ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(modifier = Modifier.size(46.dp, 64.dp).clip(RoundedCornerShape(10.dp))) {
                                LumoraMediaSurface(
                                    mediaUrl = draft.mediaData.ifBlank { draft.id },
                                    filterName = draft.filterName,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    draft.caption.ifBlank { "Untitled Video Draft" },
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    draft.scheduledLabel.ifBlank { "Saved Draft · ${draft.visibility}" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryText,
                                )
                            }
                            IconButton(
                                onClick = {
                                    viewModel.publishPost(
                                        postType = "REEL",
                                        mediaUrls = listOfNotNull(draft.mediaData.ifBlank { null }),
                                        caption = draft.caption,
                                        location = draft.location,
                                        musicTitle = draft.musicTitle,
                                        musicArtist = "",
                                        filterName = draft.filterName,
                                        aspectRatio = "9:16",
                                        altText = "",
                                        taggedUsers = emptyList(),
                                        collaboratorUsername = "",
                                        visibility = draft.visibility,
                                        hideLikeCount = false,
                                        commentsDisabled = false,
                                        paidPartnership = false,
                                        onPublished = { viewModel.deleteDraft(draft.id) },
                                    )
                                },
                            ) {
                                Icon(Icons.Filled.Publish, contentDescription = "Publish draft now", tint = com.example.ui.theme.TikTokHotPink)
                            }
                            IconButton(onClick = { viewModel.deleteDraft(draft.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete draft", tint = LumoraHeartRed)
                            }
                        }
                    }
                }
            }

            // 5. Top Performing Videos
            item {
                Text("Top Performing Videos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            }
            if (ownPosts.isEmpty()) {
                item {
                    Text(
                        "Upload videos to track views, likes, comments, saves, and shares per video.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryText,
                    )
                }
            } else {
                val ranked = ownPosts.sortedByDescending { it.viewsCount + it.likesCount * 3L + it.commentsCount * 2L }
                items(ranked, key = { it.id }) { post ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(modifier = Modifier.size(46.dp, 68.dp).clip(RoundedCornerShape(10.dp))) {
                                LumoraMediaSurface(
                                    mediaUrl = post.videoCoverData.ifBlank { post.mediaUrls.firstOrNull().orEmpty().ifBlank { post.id } },
                                    filterName = post.filterName,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    post.caption.ifBlank { "BanglaTok Video" },
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "${formatCompactCount(post.likesCount)} likes · ${post.commentsCount} cmts · ${post.sharesCount} shares",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryText,
                                )
                                Text(
                                    text = "${post.category} · ${post.visibility}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = com.example.ui.theme.AuroraCyan,
                                )
                            }
                            Text(
                                "${formatCompactCount(post.viewsCount)} views",
                                style = TabularCounterStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                color = com.example.ui.theme.TikTokHotPink,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricKpiCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = LocalLumoraColors.current.secondaryText)
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = TabularCounterStyle.copy(fontSize = 24.sp, fontWeight = FontWeight.ExtraBold),
                color = accent,
            )
        }
    }
}
