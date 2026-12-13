package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.data.MessengerAppTheme
import com.example.data.model.MessengerStory
import com.example.ui.components.MessengerAvatar
import com.example.ui.theme.LocalMessengerColors
import com.example.ui.theme.LocalMessengerStrings
import com.example.ui.theme.MessengerActiveGreen
import com.example.ui.theme.MessengerBlue
import com.example.ui.theme.MessengerCoral
import com.example.ui.theme.MessengerPink
import com.example.ui.theme.MessengerViolet
import com.example.ui.theme.parseHexColorSafe
import com.example.ui.theme.rememberMessengerHaptic
import com.example.viewmodel.MessengerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Messenger 2-Column Visual Stories Grid Tab.
 */
@Composable
fun MessengerStoriesTabScreen(
    viewModel: MessengerViewModel,
    onOpenMenu: () -> Unit,
    onOpenStory: (MessengerStory) -> Unit,
    onAddStory: () -> Unit,
) {
    val stories by viewModel.stories.collectAsState()
    val myProfile by viewModel.myProfile.collectAsState()
    val ext = LocalMessengerColors.current
    val strings = LocalMessengerStrings.current
    val haptic = rememberMessengerHaptic()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(shape = CircleShape, color = ext.searchPillBg, modifier = Modifier.size(40.dp)) {
                IconButton(onClick = onOpenMenu) { Icon(Icons.Rounded.Menu, contentDescription = "Menu") }
            }
            Spacer(Modifier.width(12.dp))
            Text(strings.stories, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // "Add to story" Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.72f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.verticalGradient(listOf(MessengerBlue.copy(alpha = 0.25f), MaterialTheme.colorScheme.surface)))
                        .border(1.dp, ext.hairlineBorder, RoundedCornerShape(24.dp))
                        .clickable { haptic.tap(); onAddStory() }
                        .testTag("add_story_card"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MessengerBlue,
                        modifier = Modifier.align(Alignment.TopStart).padding(12.dp).size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add story", tint = Color.White)
                        }
                    }
                    Column(modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                        MessengerAvatar(name = myProfile.displayName, avatarData = myProfile.avatarData, size = 38.dp)
                        Spacer(Modifier.height(6.dp))
                        Text(strings.addStory, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            items(stories, key = { it.id }) { story ->
                val accent = parseHexColorSafe(story.accentHex, MessengerBlue)
                val bmp = remember(story.mediaData) { MediaCodecUtil.decodeDataUri(story.mediaData) }
                val unread = viewModel.currentUid !in story.viewedByUids

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.72f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.65f), Color(0xFF0A0D18))))
                        .clickable {
                            haptic.tap()
                            viewModel.markStoryViewed(story)
                            onOpenStory(story)
                        },
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = story.caption,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent, Color.Black.copy(alpha = 0.72f)))),
                    )
                    MessengerAvatar(
                        name = story.authorName,
                        avatarData = story.authorAvatar,
                        size = 42.dp,
                        hasUnreadStory = unread,
                        modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                    )
                    Column(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                        Text(
                            text = story.authorName,
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (story.caption.isNotBlank()) {
                            Text(
                                text = story.caption,
                                color = Color.White.copy(alpha = 0.82f),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full-Screen Interactive Messenger Story Viewer.
 */
@Composable
fun MessengerStoryViewerScreen(
    story: MessengerStory,
    currentUid: String,
    onVotePoll: (String) -> Unit,
    onSubmitSlider: (Int) -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)
    val accent = parseHexColorSafe(story.accentHex, MessengerBlue)
    val bmp = remember(story.mediaData) { MediaCodecUtil.decodeDataUri(story.mediaData) }
    var sliderVal by remember(story.id) {
        mutableFloatStateOf((story.sliderScores[currentUid] ?: 75L).toFloat())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.7f), Color(0xFF070912)))),
    ) {
        if (bmp != null) {
            Image(bitmap = bmp, contentDescription = story.caption, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent, Color.Black.copy(alpha = 0.78f)))),
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MessengerAvatar(name = story.authorName, avatarData = story.authorAvatar, size = 40.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(story.authorName, color = Color.White, fontWeight = FontWeight.Bold)
                Text("${story.viewedByUids.size} views", color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelSmall)
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Close story", tint = Color.White)
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (story.caption.isNotBlank()) {
                Text(story.caption, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            if (story.pollQuestion.isNotBlank() && story.pollOptionA.isNotBlank() && story.pollOptionB.isNotBlank()) {
                val votesA = story.pollVotes.values.count { it == "A" }
                val votesB = story.pollVotes.values.count { it == "B" }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Black.copy(alpha = 0.56f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(story.pollQuestion, color = Color.White, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onVotePoll("A") },
                                colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f),
                            ) { Text("${story.pollOptionA} ($votesA)") }
                            Button(
                                onClick = { onVotePoll("B") },
                                colors = ButtonDefaults.buttonColors(containerColor = MessengerViolet),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f),
                            ) { Text("${story.pollOptionB} ($votesB)") }
                        }
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.Black.copy(alpha = 0.56f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text("${story.sliderEmoji} Slide to react (${sliderVal.toInt()}%)", color = Color.White, style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = sliderVal,
                        onValueChange = { sliderVal = it },
                        onValueChangeFinished = { onSubmitSlider(sliderVal.toInt()) },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(thumbColor = MessengerPink, activeTrackColor = MessengerBlue),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMessengerStorySheet(
    onDismiss: () -> Unit,
    onPublish: (caption: String, mediaData: String, pollQ: String, optA: String, optB: String, emoji: String, accentHex: String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalMessengerColors.current
    var caption by remember { mutableStateOf("") }
    var mediaData by remember { mutableStateOf("") }
    var pollQ by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("Yes") }
    var optB by remember { mutableStateOf("No") }
    var emoji by remember { mutableStateOf("❤️") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                mediaData = withContext(Dispatchers.IO) { MediaCodecUtil.compressImageToDataUri(context, uri) }.orEmpty()
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = ext.elevatedSheet) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Add to Story", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedButton(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (mediaData.isNotBlank()) "Photo Selected ✓" else "Choose Photo from Gallery")
            }
            OutlinedTextField(value = caption, onValueChange = { caption = it }, label = { Text("Caption") }, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = pollQ, onValueChange = { pollQ = it }, label = { Text("Optional Poll Question") }, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth())
            if (pollQ.isNotBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, modifier = Modifier.weight(1f))
                }
            }
            Button(
                onClick = { onPublish(caption, mediaData, pollQ, optA, optB, emoji, "#0084FF") },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue),
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Text("Share to Story", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

/**
 * Messenger People & Active Contacts Tab.
 */
@Composable
fun MessengerPeopleTabScreen(
    viewModel: MessengerViewModel,
    onOpenMenu: () -> Unit,
    onOpenChat: (String) -> Unit,
) {
    val users by viewModel.users.collectAsState()
    val ext = LocalMessengerColors.current
    val strings = LocalMessengerStrings.current
    val haptic = rememberMessengerHaptic()

    val others = remember(users, viewModel.currentUid) {
        users.filter { (it.uid.ifBlank { it.id }) != viewModel.currentUid }
            .sortedByDescending { it.activeStatus }
    }
    val activeCount = others.count { it.activeStatus }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(shape = CircleShape, color = ext.searchPillBg, modifier = Modifier.size(40.dp)) {
                IconButton(onClick = onOpenMenu) { Icon(Icons.Rounded.Menu, contentDescription = "Menu") }
            }
            Spacer(Modifier.width(12.dp))
            Text(strings.people, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            Surface(shape = RoundedCornerShape(16.dp), color = MessengerActiveGreen.copy(alpha = 0.16f)) {
                Text(
                    text = "● $activeCount ${strings.activeNow}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MessengerActiveGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(others, key = { it.uid.ifBlank { it.id } }) { peer ->
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.hairlineBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MessengerAvatar(name = peer.displayName, avatarData = peer.avatarData, size = 48.dp, isOnline = peer.activeStatus)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(peer.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = peer.noteText.ifBlank { if (peer.activeStatus) strings.activeNow else "@${peer.username.ifBlank { "user" }}" },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (peer.activeStatus) MessengerActiveGreen else ext.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(onClick = {
                            haptic.tap()
                            viewModel.openDirectChat(peer) { chatId ->
                                onOpenChat(chatId)
                            }
                        }) {
                            Icon(Icons.Rounded.ChatBubble, contentDescription = "Message", tint = MessengerBlue, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { haptic.tap(); viewModel.startCallWithUser(peer, "AUDIO") }) {
                            Icon(Icons.Rounded.Call, contentDescription = "Audio call", tint = MessengerActiveGreen, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { haptic.tap(); viewModel.startCallWithUser(peer, "VIDEO") }) {
                            Icon(Icons.Rounded.Videocam, contentDescription = "Video call", tint = MessengerViolet, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Messenger Left Drawer / Profile & iOS Settings Modal Sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessengerSettingsSheet(
    viewModel: MessengerViewModel,
    onDismiss: () -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val myProfile by viewModel.myProfile.collectAsState()
    val prefs by viewModel.prefs.collectAsState()
    val ext = LocalMessengerColors.current
    val strings = LocalMessengerStrings.current
    val haptic = rememberMessengerHaptic()

    var displayName by remember(myProfile.displayName) { mutableStateOf(myProfile.displayName) }
    var bio by remember(myProfile.bio) { mutableStateOf(myProfile.bio) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = withContext(Dispatchers.IO) { MediaCodecUtil.compressImageToDataUri(context, uri, maxDimension = 420, quality = 80, maxBytes = 240_000) }
                if (encoded != null) {
                    viewModel.saveProfile(displayName, bio, myProfile.noteText, myProfile.noteEmoji, encoded)
                }
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = ext.elevatedSheet) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Profile Header
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(modifier = Modifier.clickable { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                    MessengerAvatar(name = myProfile.displayName, avatarData = myProfile.avatarData, size = 66.dp, isOnline = prefs.showActiveStatus)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(myProfile.displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text("Tap photo to change avatar", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                }
            }

            // Quick Edit Name & Bio
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("Display Name") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio / Status") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    haptic.confirm()
                    viewModel.saveProfile(displayName, bio, myProfile.noteText, myProfile.noteEmoji)
                },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue),
                modifier = Modifier.fillMaxWidth().height(46.dp),
            ) {
                Text("Save Profile", fontWeight = FontWeight.Bold)
            }

            // App Theme Selector (Messenger Dark / AMOLED / Light / Violet / Emerald)
            Text("App Appearance", style = MaterialTheme.typography.labelLarge, color = ext.secondaryText)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MessengerAppTheme.entries.forEach { theme ->
                    val active = prefs.appTheme == theme
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (active) MessengerBlue.copy(alpha = 0.16f) else ext.searchPillBg,
                        border = BorderStroke(1.dp, if (active) MessengerBlue else ext.hairlineBorder),
                        modifier = Modifier.fillMaxWidth().clickable { haptic.tap(); viewModel.setAppTheme(theme) },
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(if (prefs.isBangla) theme.labelBn else theme.labelEn, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            if (active) Text("✓", color = MessengerBlue, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            // Toggles (Active Status, Bangla/English, Haptics)
            Surface(shape = RoundedCornerShape(20.dp), color = ext.searchPillBg, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(MessengerActiveGreen))
                        Spacer(Modifier.width(10.dp))
                        Text("Active Status", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                        Switch(checked = prefs.showActiveStatus, onCheckedChange = { viewModel.setShowActiveStatus(it) })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Translate, contentDescription = null, tint = MessengerBlue, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("বাংলা ভাষা (Bangla)", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                        Switch(checked = prefs.isBangla, onCheckedChange = { viewModel.setLanguageBangla(it) })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Vibration, contentDescription = null, tint = MessengerViolet, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Haptic Feedback", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                        Switch(checked = prefs.hapticsEnabled, onCheckedChange = { viewModel.setHapticsEnabled(it) })
                    }
                }
            }

            OutlinedButton(
                onClick = { onDismiss(); onSignOut() },
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MessengerCoral.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_sign_out_btn"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = MessengerCoral)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = MessengerCoral, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
