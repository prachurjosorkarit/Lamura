package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaCodecUtil
import com.example.data.model.BanglaTokCatalog
import com.example.data.model.MediaFilterPreset
import com.example.data.model.SavedCollection
import com.example.data.model.StoryItem
import com.example.data.model.VideoPost
import com.example.ui.components.AnimatedAudioWaveBars
import com.example.ui.components.BanglaTokShimmerCard
import com.example.ui.components.DoubleTapNeonHeartBurst
import com.example.ui.components.RotatingNeonAvatar
import com.example.ui.components.colorFilterForPreset
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.BanglaTokPurple
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TabularCounterStyle
import com.example.ui.theme.TikTokHotPink
import com.example.ui.theme.parseHexColorSafe
import com.example.ui.theme.rememberBanglaTokHaptic
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BanglaTokHomeScreen(
    viewModel: LumoraViewModel,
    onOpenStory: (StoryItem) -> Unit,
    onOpenCreateStory: () -> Unit,
    onUseSoundInCreate: (String, String) -> Unit,
    onGoToCreate: () -> Unit,
) {
    val posts by viewModel.posts.collectAsState()
    val stories by viewModel.stories.collectAsState()
    val users by viewModel.users.collectAsState()
    val collections by viewModel.collections.collectAsState()
    val isLoaded by viewModel.isFeedLoaded.collectAsState()
    val prefs by viewModel.userPrefs.collectAsState()
    val translatedMap by viewModel.translatedItems.collectAsState()
    val translatingKey by viewModel.translatingKey.collectAsState()

    val strings = LocalAppStrings.current
    val ext = LocalLumoraColors.current
    val haptic = rememberBanglaTokHaptic()

    var selectedFeedTab by remember { mutableIntStateOf(0) }
    var cleanMode by remember(prefs.cleanModeDefault) { mutableStateOf(prefs.cleanModeDefault) }
    var playbackSpeed by remember { mutableFloatStateOf(1f) }
    var commentsPost by remember { mutableStateOf<VideoPost?>(null) }
    var collectionPost by remember { mutableStateOf<VideoPost?>(null) }
    var soundDiscoveryPost by remember { mutableStateOf<VideoPost?>(null) }

    val visiblePosts = remember(posts, selectedFeedTab, viewModel.currentUid) {
        when (selectedFeedTab) {
            1 -> posts.filter { it.authorUid != viewModel.currentUid }.ifEmpty { posts }
            2 -> posts.filter { it.likesCount > 0 || it.authorUid == viewModel.currentUid }.ifEmpty { posts }
            else -> posts
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (!isLoaded && posts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                BanglaTokShimmerCard(height = 84.dp)
                BanglaTokShimmerCard(height = 420.dp)
                BanglaTokShimmerCard(height = 120.dp)
            }
        } else if (visiblePosts.isEmpty()) {
            // Premium empty feed with Stories bar & Create CTA
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = 96.dp),
            ) {
                HomeTopFeedHeader(
                    selectedTab = selectedFeedTab,
                    onSelectTab = { selectedFeedTab = it },
                    cleanMode = cleanMode,
                    onToggleCleanMode = { cleanMode = !cleanMode },
                    playbackSpeed = playbackSpeed,
                    onCycleSpeed = {
                        playbackSpeed = when (playbackSpeed) {
                            1f -> 1.5f
                            1.5f -> 2f
                            2f -> 0.5f
                            else -> 1f
                        }
                    },
                )
                StoryAndMoodStrip(
                    stories = stories,
                    moodUsers = users.filter { it.moodNote.isNotBlank() },
                    onAddStory = onOpenCreateStory,
                    onOpenStory = onOpenStory,
                )
                Box(
                    modifier = Modifier.fillMaxSize().padding(28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.hairlineBorder),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("🎬", fontSize = 44.sp)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (strings.isBangla) "আপনার প্রথম বাংলাটক রিল পোস্ট করুন!" else "Share the first BanglaTok Reel!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (strings.isBangla) {
                                    "ক্রিয়েট স্টুডিওতে ফিল্টার, বাংলা স্টিকার, ট্রেন্ডিং সাউন্ড আর Gemini AI ক্যাপশন ব্যবহার করুন।"
                                } else {
                                    "Use filters, Bangla text stickers, trending sounds & Gemini AI captions in Create Studio."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryText,
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = onGoToCreate,
                                colors = ButtonDefaults.buttonColors(containerColor = ext.accentPrimary),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("empty_feed_create_button"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(strings.create)
                            }
                        }
                    }
                }
            }
        } else {
            val pagerState = rememberPagerState(pageCount = { visiblePosts.size })

            LaunchedEffect(pagerState.currentPage, visiblePosts) {
                visiblePosts.getOrNull(pagerState.currentPage)?.let { currentPost ->
                    viewModel.recordWatchHistory(currentPost)
                }
            }

            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                val post = visiblePosts[page]
                val isLiked = viewModel.currentUid in post.likedByUids
                val isSaved = collections.any { post.id in it.postIds }
                val accent = parseHexColorSafe(post.accentHex, ext.accentPrimary)
                var showHeartBurst by remember { mutableStateOf(false) }

                LaunchedEffect(showHeartBurst) {
                    if (showHeartBurst) {
                        delay(700)
                        showHeartBurst = false
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    accent.copy(alpha = 0.34f),
                                    ObsidianBg,
                                    accent.copy(alpha = 0.24f),
                                ),
                            ),
                        )
                        .pointerInput(post.id, isLiked) {
                            detectTapGestures(
                                onDoubleTap = {
                                    haptic.doubleTap()
                                    showHeartBurst = true
                                    if (!isLiked) viewModel.toggleLikePost(post)
                                },
                            )
                        },
                ) {
                    // Media Backdrop with Live Filter Preset
                    val decodedMedia = remember(post.mediaData) { MediaCodecUtil.decodeDataUri(post.mediaData) }
                    if (decodedMedia != null) {
                        Image(
                            bitmap = decodedMedia,
                            contentDescription = post.caption,
                            contentScale = ContentScale.Crop,
                            colorFilter = colorFilterForPreset(MediaFilterPreset.fromId(post.filterPreset)),
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        // Ambient Cinema Card Backdrop
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        listOf(accent.copy(alpha = 0.55f), Color(0xFF110D24), ObsidianBg),
                                        radius = 1100f,
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 32.dp),
                            ) {
                                Text(
                                    text = post.caption,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }

                    // Bottom readability scrim
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Black.copy(alpha = 0.52f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.78f),
                                    ),
                                ),
                            ),
                    )

                    // Stylish Bangla Text Sticker Overlay (if set)
                    if (post.stickerText.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = accent.copy(alpha = 0.85f),
                            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 24.dp),
                        ) {
                            Text(
                                text = post.stickerText,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            )
                        }
                    }

                    DoubleTapNeonHeartBurst(
                        visible = showHeartBurst,
                        modifier = Modifier.align(Alignment.Center),
                    )

                    // Right Action Rail (Hidden in Clean Mode)
                    if (!cleanMode) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 14.dp, bottom = 104.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            RotatingNeonAvatar(
                                name = post.authorName,
                                avatarData = post.authorAvatar,
                                size = 48.dp,
                            )
                            ReelRailAction(
                                icon = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                tint = if (isLiked) TikTokHotPink else Color.White,
                                label = post.likesCount.toString(),
                                tag = "reel_like_button",
                                onClick = {
                                    haptic.tap()
                                    viewModel.toggleLikePost(post)
                                },
                            )
                            ReelRailAction(
                                icon = Icons.Rounded.ChatBubbleOutline,
                                tint = Color.White,
                                label = post.commentsCount.toString(),
                                tag = "reel_comment_button",
                                onClick = {
                                    haptic.tap()
                                    commentsPost = post
                                },
                            )
                            ReelRailAction(
                                icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                tint = if (isSaved) AuroraCyan else Color.White,
                                label = post.savesCount.toString(),
                                tag = "reel_save_button",
                                onClick = {
                                    haptic.tap()
                                    collectionPost = post
                                },
                            )
                            ReelRailAction(
                                icon = Icons.Rounded.Share,
                                tint = Color.White,
                                label = if (strings.isBangla) "শেয়ার" else "Share",
                                tag = "reel_share_button",
                                onClick = {
                                    haptic.tap()
                                    viewModel.showMessage("Link ready to share ✨")
                                },
                            )
                            // Sound Disc Button
                            Surface(
                                shape = CircleShape,
                                color = accent.copy(alpha = 0.85f),
                                border = BorderStroke(2.dp, Color.White.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .size(44.dp)
                                    .clickable {
                                        haptic.tap()
                                        soundDiscoveryPost = post
                                    }
                                    .testTag("reel_sound_disc"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.MusicNote, contentDescription = post.soundTitle, tint = Color.White)
                                }
                            }
                        }

                        // Bottom Left Creator Info + Caption + Sound Pill
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth(0.76f)
                                .padding(start = 16.dp, bottom = 104.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "@${post.authorHandle.ifBlank { post.authorName }}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                if (post.challengeTag.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = accent.copy(alpha = 0.35f),
                                        border = BorderStroke(0.8.dp, accent),
                                    ) {
                                        Text(
                                            text = post.challengeTag,
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = post.caption,
                                color = Color.White.copy(alpha = 0.94f),
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.Black.copy(alpha = 0.48f),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.24f)),
                                modifier = Modifier.clickable { soundDiscoveryPost = post },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    AnimatedAudioWaveBars(color = AuroraCyan)
                                    Text(
                                        text = "${post.soundTitle} · ${playbackSpeed}x",
                                        color = Color.White,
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

            // Floating Top Header & Stories Bar (Hidden in Clean Mode except restore button)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .align(Alignment.TopCenter),
            ) {
                HomeTopFeedHeader(
                    selectedTab = selectedFeedTab,
                    onSelectTab = { selectedFeedTab = it },
                    cleanMode = cleanMode,
                    onToggleCleanMode = { cleanMode = !cleanMode },
                    playbackSpeed = playbackSpeed,
                    onCycleSpeed = {
                        playbackSpeed = when (playbackSpeed) {
                            1f -> 1.5f
                            1.5f -> 2f
                            2f -> 0.5f
                            else -> 1f
                        }
                    },
                )
                if (!cleanMode) {
                    StoryAndMoodStrip(
                        stories = stories,
                        moodUsers = users.filter { it.moodNote.isNotBlank() },
                        onAddStory = onOpenCreateStory,
                        onOpenStory = onOpenStory,
                    )
                }
            }
        }
    }

    // Comments Sheet with 1-Tap Gemini AI Translation
    commentsPost?.let { activePost ->
        val comments by viewModel.observeComments(activePost.id).collectAsState(initial = emptyList())
        var commentText by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { commentsPost = null },
            containerColor = ext.elevatedSheet,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "${strings.comments} (${comments.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(comments, key = { it.id }) { item ->
                        val tKey = "cmt_${item.id}"
                        val translated = translatedMap[tKey]
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(item.authorName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = AuroraCyan.copy(alpha = 0.16f),
                                        modifier = Modifier.clickable { viewModel.translateContent(tKey, item.text) },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(Icons.Rounded.Translate, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(13.dp))
                                            Text(
                                                text = if (translatingKey == tKey) "..." else strings.translateAi,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AuroraCyan,
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(item.text, style = MaterialTheme.typography.bodyMedium)
                                if (!translated.isNullOrBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "✨ $translated",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AuroraCyan,
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it.take(500) },
                        placeholder = { Text(if (strings.isBangla) "কমেন্ট লিখুন..." else "Write a comment...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (commentText.isNotBlank()) {
                                viewModel.addComment(activePost.id, commentText)
                                commentText = ""
                            }
                        },
                        modifier = Modifier.testTag("send_comment_button"),
                    ) {
                        Icon(Icons.Rounded.Send, contentDescription = "Send", tint = ext.accentPrimary)
                    }
                }
            }
        }
    }

    // Save to Collection Sheet
    collectionPost?.let { targetPost ->
        var newFolderName by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { collectionPost = null },
            containerColor = ext.elevatedSheet,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(strings.saveCollection, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                collections.forEach { col ->
                    val saved = targetPost.id in col.postIds
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (saved) ext.accentPrimary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, if (saved) ext.accentPrimary else ext.hairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.togglePostInCollection(col, targetPost.id) },
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(col.emoji, fontSize = 20.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(col.name, fontWeight = FontWeight.Bold)
                                Text("${col.postIds.size} saved", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                            }
                            if (saved) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Saved", tint = LumoraGreen)
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newFolderName,
                        onValueChange = { newFolderName = it.take(40) },
                        placeholder = { Text(if (strings.isBangla) "নতুন ফোল্ডার নাম..." else "New collection name...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (newFolderName.isNotBlank()) {
                                viewModel.createCollection(newFolderName, "🎬")
                                newFolderName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ext.accentPrimary),
                    ) {
                        Text(if (strings.isBangla) "তৈরি" else "Add")
                    }
                }
            }
        }
    }

    // Sound & Audio Discovery Sheet
    soundDiscoveryPost?.let { post ->
        val matchingPosts = posts.filter { it.soundId == post.soundId }
        val soundMeta = BanglaTokCatalog.sounds.firstOrNull { it.id == post.soundId }
        ModalBottomSheet(
            onDismissRequest = { soundDiscoveryPost = null },
            containerColor = ext.elevatedSheet,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(TikTokHotPink, BanglaTokPurple))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(post.soundTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${soundMeta?.artist ?: "BanglaTok Creator Audio"} · ${matchingPosts.size} videos",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                        )
                    }
                    AnimatedAudioWaveBars(color = AuroraCyan)
                }
                Button(
                    onClick = {
                        soundDiscoveryPost = null
                        onUseSoundInCreate(post.soundId, post.soundTitle)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ext.accentPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("use_this_sound_button"),
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.useSound, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun HomeTopFeedHeader(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    cleanMode: Boolean,
    onToggleCleanMode: () -> Unit,
    playbackSpeed: Float,
    onCycleSpeed: () -> Unit,
) {
    val strings = LocalAppStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!cleanMode) {
            val tabs = listOf(strings.forYou, strings.following, strings.friends)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                tabs.forEachIndexed { idx, label ->
                    Text(
                        text = label,
                        color = if (selectedTab == idx) Color.White else Color.White.copy(alpha = 0.62f),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (selectedTab == idx) FontWeight.ExtraBold else FontWeight.Medium,
                        modifier = Modifier.clickable { onSelectTab(idx) },
                    )
                }
            }
        } else {
            Spacer(Modifier.weight(1f))
        }

        // Playback Speed chip
        if (!cleanMode) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.Black.copy(alpha = 0.42f),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.25f)),
                modifier = Modifier
                    .clickable(onClick = onCycleSpeed)
                    .testTag("playback_speed_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Rounded.Speed, contentDescription = "Playback speed", tint = AuroraCyan, modifier = Modifier.size(14.dp))
                    Text("${playbackSpeed}x", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(8.dp))
        }

        // Clean Mode toggle
        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.45f),
            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.28f)),
            modifier = Modifier
                .size(34.dp)
                .clickable(onClick = onToggleCleanMode)
                .testTag("clean_mode_toggle"),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (cleanMode) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    contentDescription = strings.cleanMode,
                    tint = Color.White,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

@Composable
private fun StoryAndMoodStrip(
    stories: List<StoryItem>,
    moodUsers: List<com.example.data.model.UserProfile>,
    onAddStory: () -> Unit,
    onOpenStory: (StoryItem) -> Unit,
) {
    val strings = LocalAppStrings.current
    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "add_story") {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(66.dp)
                    .clickable(onClick = onAddStory)
                    .testTag("add_story_ring_button"),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(TikTokHotPink, BanglaTokPurple)))
                        .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add story", tint = Color.White)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (strings.isBangla) "স্টোরি" else "Story+",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                )
            }
        }

        items(stories, key = { it.id }) { story ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(66.dp)
                    .clickable { onOpenStory(story) },
            ) {
                RotatingNeonAvatar(
                    name = story.authorName,
                    avatarData = story.authorAvatar,
                    size = 56.dp,
                    hasActiveStory = true,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = story.authorName,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        items(moodUsers.take(8), key = { "mood_${it.uid}" }) { user ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Black.copy(alpha = 0.45f),
                border = BorderStroke(0.8.dp, AuroraCyan.copy(alpha = 0.5f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(user.moodEmoji.ifBlank { "✨" }, fontSize = 16.sp)
                    Column {
                        Text(user.displayName, color = AuroraCyan, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(user.moodNote, color = Color.White, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReelRailAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
    tag: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(tag),
    ) {
        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.40f),
            modifier = Modifier.size(44.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            style = TabularCounterStyle.copy(fontSize = 11.sp),
            color = Color.White,
        )
    }
}
