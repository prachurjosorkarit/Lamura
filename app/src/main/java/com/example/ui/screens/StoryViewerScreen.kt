package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PublicProfile
import com.example.data.model.StoryItem
import com.example.ui.components.LumoraMediaSurface
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatRelativeTime
import com.example.ui.components.gradientForToken
import com.example.ui.theme.AuroraCoral
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraMagenta
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.LumoraHeartRed
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryViewerScreen(
    stories: List<StoryItem>,
    initialIndex: Int,
    viewModel: LumoraViewModel,
    onClose: () -> Unit,
) {
    BackHandler { onClose() }
    if (stories.isEmpty()) {
        onClose()
        return
    }

    var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, stories.lastIndex)) }
    var isPaused by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var replyText by remember { mutableStateOf("") }
    var likedLocal by remember(currentIndex) { mutableStateOf(false) }
    var floatingEmoji by remember { mutableStateOf<String?>(null) }
    var showOwnerSheet by remember { mutableStateOf(false) }

    val story = stories[currentIndex]
    val isOwner = story.authorId == viewModel.currentUserId
    val quickReactions = listOf("😂", "😮", "😍", "😢", "👏", "🔥", "🎉", "❤️")

    LaunchedEffect(story.id) {
        viewModel.markStorySeen(story.id)
    }

    LaunchedEffect(currentIndex, isPaused) {
        progress = 0f
        while (progress < 1f) {
            delay(50)
            if (!isPaused) {
                progress += 0.01f // ~5 seconds per story slide
            }
        }
        if (currentIndex < stories.lastIndex) {
            currentIndex++
        } else {
            onClose()
        }
    }

    LaunchedEffect(floatingEmoji) {
        if (floatingEmoji != null) {
            delay(900)
            floatingEmoji = null
        }
    }

    val storyBg = remember(story.backgroundStyle) {
        when (story.backgroundStyle) {
            "SUNSET" -> Brush.linearGradient(listOf(Color(0xFFEA580C), Color(0xFFDB2777), Color(0xFF7C3AED)))
            "OCEAN" -> Brush.linearGradient(listOf(Color(0xFF0284C7), Color(0xFF06B6D4), Color(0xFF10B981)))
            "MIDNIGHT" -> Brush.linearGradient(listOf(Color(0xFF09090B), Color(0xFF1E1B4B), Color(0xFF312E81)))
            else -> Brush.linearGradient(listOf(AuroraCyan, AuroraIndigo, AuroraMagenta, AuroraCoral))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(currentIndex) {
                detectTapGestures(
                    onPress = {
                        isPaused = true
                        tryAwaitRelease()
                        isPaused = false
                    },
                    onTap = { offset ->
                        if (offset.x < size.width * 0.30f) {
                            if (currentIndex > 0) currentIndex-- else progress = 0f
                        } else {
                            if (currentIndex < stories.lastIndex) currentIndex++ else onClose()
                        }
                    },
                )
            },
    ) {
        // Story Visual Background
        if (story.mediaData.isNotBlank() && story.mediaType != "TEXT") {
            LumoraMediaSurface(
                mediaUrl = story.mediaData,
                contentDescription = "Story media by ${story.authorUsername}",
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.5f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.65f),
                            ),
                        ),
                    ),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (story.backgroundStyle.isNotBlank()) storyBg else gradientForToken(story.id)),
            )
        }

        // Top Segmented Progress Bars & Author Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                stories.forEachIndexed { idx, _ ->
                    val segProgress = when {
                        idx < currentIndex -> 1f
                        idx == currentIndex -> progress
                        else -> 0f
                    }
                    LinearProgressIndicator(
                        progress = { segProgress },
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.32f),
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(999.dp)),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                StoryRingAvatar(
                    avatarData = story.authorAvatar,
                    fallbackInitial = story.authorUsername,
                    size = 34.dp,
                    ringState = StoryRingState.NONE,
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = story.authorUsername,
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        if (story.authorVerified) {
                            Spacer(Modifier.width(4.dp))
                            VerifiedBadge(size = 13.dp, onDarkMedia = true)
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = formatRelativeTime(story.createdAt),
                            color = Color.White.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (story.audience == "CLOSE_FRIENDS") {
                            Surface(color = LumoraGreen, shape = RoundedCornerShape(999.dp)) {
                                Text(
                                    "Close Friends",
                                    color = Color.Black,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                        if (story.musicTitle.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                Text(story.musicTitle, color = Color.White, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Close story", tint = Color.White)
                }
            }
        }

        // Center Text Overlay & Interactive Stickers
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (story.textOverlay.isNotBlank()) {
                Surface(
                    color = Color.Black.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        text = story.textOverlay,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    )
                }
            }

            // Interactive Sticker Renderer
            when (story.stickerType) {
                "POLL", "QUIZ" -> {
                    val total = (story.stickerVotesA + story.stickerVotesB).coerceAtLeast(1L)
                    val pctA = ((story.stickerVotesA * 100) / total).toInt()
                    val pctB = 100 - pctA
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(0.86f),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = story.stickerPrompt.ifBlank { if (story.stickerType == "QUIZ") "Quick Quiz" else "Vote now" },
                                color = Color.Black,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Surface(
                                color = LumoraBlue.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.voteStoryPoll(story.id, true) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(story.stickerOptionA.ifBlank { "Option A" }, color = Color.Black, fontWeight = FontWeight.SemiBold)
                                    Text("$pctA%", color = LumoraBlue, fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(
                                color = AuroraMagenta.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.voteStoryPoll(story.id, false) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(story.stickerOptionB.ifBlank { "Option B" }, color = Color.Black, fontWeight = FontWeight.SemiBold)
                                    Text("$pctB%", color = AuroraMagenta, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                "SLIDER" -> {
                    var sliderVal by remember(story.id) { mutableFloatStateOf(story.stickerSliderAvg / 100f) }
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(0.84f),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(story.stickerPrompt.ifBlank { "Rate this vibe 🔥" }, color = Color.Black, fontWeight = FontWeight.Bold)
                            Slider(
                                value = sliderVal,
                                onValueChange = { sliderVal = it },
                                onValueChangeFinished = {
                                    viewModel.updateStorySlider(story.id, (sliderVal * 100).toLong())
                                },
                            )
                        }
                    }
                }
                "LINK" -> {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.clickable {
                            viewModel.showToast("Opening ${story.stickerLinkUrl.ifBlank { "lumora.social" }}")
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Link, contentDescription = null, tint = LumoraBlue, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(story.stickerPrompt.ifBlank { story.stickerLinkUrl.ifBlank { "Visit Link" } }, color = LumoraBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                "QUESTION", "COUNTDOWN", "MENTION", "LOCATION" -> {
                    Surface(
                        color = Color.White.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(
                            text = story.stickerPrompt.ifBlank { story.stickerType },
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }

        // Floating Emoji Reaction Burst
        AnimatedVisibility(
            visible = floatingEmoji != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Text(text = floatingEmoji.orEmpty(), fontSize = 72.sp)
        }

        // Bottom Bar: Owner Controls OR Viewer Reactions & DM Reply
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            if (isOwner) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.clickable {
                            isPaused = true
                            showOwnerSheet = true
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("${story.viewsCount} viewers · ${story.likesCount} likes", color = Color.White, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Surface(
                        color = LumoraBlue,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.clickable {
                            viewModel.createHighlight("Highlights", story.mediaData, listOf(story.id))
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Highlight", color = Color.White, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            } else {
                // Quick Emoji Reaction Row
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    quickReactions.forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 22.sp,
                            modifier = Modifier.clickable {
                                floatingEmoji = emoji
                                viewModel.likeStory(story.id)
                            },
                        )
                    }
                }

                // Private DM Reply + Heart toggle
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it.take(200) },
                        placeholder = { Text("Send message...", color = Color.White.copy(alpha = 0.7f)) },
                        singleLine = true,
                        shape = RoundedCornerShape(999.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            likedLocal = !likedLocal
                            if (likedLocal) viewModel.likeStory(story.id)
                        },
                    ) {
                        Icon(
                            imageVector = if (likedLocal) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like story",
                            tint = if (likedLocal) LumoraHeartRed else Color.White,
                        )
                    }
                    if (replyText.isNotBlank()) {
                        IconButton(
                            onClick = {
                                val target = PublicProfile(
                                    id = story.authorId,
                                    userId = story.authorId,
                                    username = story.authorUsername,
                                    avatarData = story.authorAvatar,
                                )
                                val msg = replyText.trim()
                                viewModel.openOrCreateChat(listOf(target)) { chatId ->
                                    val chat = viewModel.chats.value.firstOrNull { it.id == chatId }
                                    if (chat != null) {
                                        viewModel.sendChatMessage(chat, "Replied to story: $msg")
                                    }
                                }
                                replyText = ""
                                viewModel.showToast("Reply sent to @${story.authorUsername}")
                            },
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send reply", tint = LumoraBlue)
                        }
                    }
                }
            }
        }
    }

    if (showOwnerSheet) {
        val ext = LocalLumoraColors.current
        ModalBottomSheet(
            onDismissRequest = {
                showOwnerSheet = false
                isPaused = false
            },
            containerColor = ext.elevatedSheet,
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Story Insights & Actions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Views: ${story.viewsCount} · Likes: ${story.likesCount}", style = MaterialTheme.typography.bodyMedium, color = ext.secondaryText)
                Row(
                    modifier = Modifier.fillMaxWidth().clickable {
                        viewModel.archiveStory(story.id)
                        showOwnerSheet = false
                        onClose()
                    }.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Archive, contentDescription = null)
                    Spacer(Modifier.width(12.dp))
                    Text("Archive Story")
                }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable {
                        viewModel.deleteStory(story.id)
                        showOwnerSheet = false
                        onClose()
                    }.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, tint = LumoraHeartRed)
                    Spacer(Modifier.width(12.dp))
                    Text("Delete Story", color = LumoraHeartRed)
                }
            }
        }
    }
}
