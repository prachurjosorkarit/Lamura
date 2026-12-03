package com.example.ui.screens

import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.model.Post
import com.example.data.model.PublicProfile
import com.example.data.model.UiState
import com.example.ui.components.DoubleTapHeartBurst
import com.example.ui.components.LumoraAuroraLoader
import com.example.ui.components.LumoraLogoMark
import com.example.ui.components.LumoraMediaSurface
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.AuroraBrush
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.ui.theme.LumoraHeartRed
import com.example.ui.theme.TabularCounterStyle
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelsScreen(
    viewModel: LumoraViewModel,
    onOpenCreateReel: () -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    val feedState by viewModel.feedPostsState.collectAsStateWithLifecycle()
    val likedIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val following by viewModel.following.collectAsStateWithLifecycle()
    val savedCollections by viewModel.savedCollections.collectAsStateWithLifecycle()
    val savedAudioTitles by viewModel.savedAudioTitles.collectAsStateWithLifecycle()

    val followingUids = remember(following) { following.map { it.targetId }.toSet() }
    val savedPostIds = remember(savedCollections) { savedCollections.flatMap { it.postIds }.toSet() }

    val reels = remember(feedState) {
        val all = (feedState as? UiState.Success)?.data.orEmpty()
        val onlyReels = all.filter { it.postType == "REEL" || it.postType == "VIDEO" }
        if (onlyReels.isNotEmpty()) onlyReels else all
    }

    var isMuted by remember { mutableStateOf(false) }
    var showCaptions by remember { mutableStateOf(true) }
    var commentPost by remember { mutableStateOf<Post?>(null) }
    var sharePost by remember { mutableStateOf<Post?>(null) }
    var audioSheetPost by remember { mutableStateOf<Post?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (reels.isEmpty()) {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                LumoraLogoMark(size = 64.dp)
                Spacer(Modifier.height(16.dp))
                Text("No Reels yet", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Record or pick a vertical video in Create Studio to launch the first Lumora Reel.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.72f),
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onOpenCreateReel,
                    colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue, contentColor = Color.White),
                ) {
                    Text("Create Reel")
                }
            }
        } else {
            val pagerState = rememberPagerState(pageCount = { reels.size })
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                val reel = reels[page]
                val isActive = pagerState.currentPage == page
                ReelPageItem(
                    reel = reel,
                    isActive = isActive,
                    isMuted = isMuted,
                    showCaptions = showCaptions,
                    isLiked = reel.id in likedIds,
                    isSaved = reel.id in savedPostIds,
                    isFollowing = reel.authorId in followingUids || reel.authorId == viewModel.currentUserId,
                    onToggleMute = { isMuted = !isMuted },
                    onToggleCaptions = { showCaptions = !showCaptions },
                    onLike = { viewModel.toggleLike(reel) },
                    onDoubleTapLike = { if (reel.id !in likedIds) viewModel.toggleLike(reel) },
                    onComment = {
                        viewModel.openPostComments(reel.id)
                        commentPost = reel
                    },
                    onShare = { sharePost = reel },
                    onSave = { viewModel.quickSavePost(reel) },
                    onFollow = {
                        viewModel.toggleFollow(
                            PublicProfile(
                                id = reel.authorId,
                                userId = reel.authorId,
                                username = reel.authorUsername,
                                displayName = reel.authorDisplayName,
                                avatarData = reel.authorAvatar,
                            ),
                        )
                    },
                    onOpenProfile = { onOpenProfile(reel.authorId) },
                    onOpenAudio = { audioSheetPost = reel },
                    onReport = { viewModel.submitReport("POST", reel.id, "Reported from Reels") },
                    resolveVideoUri = { url -> viewModel.resolveVideoUri(url) },
                )
            }
        }

        // Top Reels Overlay Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Reels",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { isMuted = !isMuted }) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Toggle mute",
                    tint = Color.White,
                )
            }
            IconButton(onClick = onOpenCreateReel) {
                Icon(Icons.Filled.CameraAlt, contentDescription = "Create Reel", tint = Color.White)
            }
        }
    }

    commentPost?.let { p ->
        PostCommentsBottomSheet(
            post = p,
            viewModel = viewModel,
            onDismiss = {
                commentPost = null
                viewModel.openPostComments(null)
            },
            onOpenProfile = onOpenProfile,
        )
    }

    sharePost?.let { p ->
        PostShareBottomSheet(
            post = p,
            viewModel = viewModel,
            onDismiss = { sharePost = null },
            onQuotePost = { sharePost = null },
            onAddToStory = {
                viewModel.publishStory(
                    mediaType = "TEXT",
                    mediaData = "",
                    textOverlay = "Watching @${p.authorUsername}'s Reel!",
                    backgroundStyle = "AURORA",
                    musicTitle = p.musicTitle,
                    audience = "PUBLIC",
                    stickerType = "MENTION",
                    stickerPrompt = "@${p.authorUsername}",
                    stickerOptionA = "",
                    stickerOptionB = "",
                    stickerLinkUrl = "",
                )
                sharePost = null
            },
        )
    }

    audioSheetPost?.let { p ->
        val ext = LocalLumoraColors.current
        val audioTitle = p.musicTitle.ifBlank { "Original Audio · ${p.authorUsername}" }
        val isAudioSaved = audioTitle in savedAudioTitles
        ModalBottomSheet(onDismissRequest = { audioSheetPost = null }, containerColor = ext.elevatedSheet) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(AuroraBrush),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.MusicNote, contentDescription = null, tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(audioTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(p.musicArtist.ifBlank { "@${p.authorUsername}" }, style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { viewModel.toggleSavedAudio(audioTitle) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAudioSaved) MaterialTheme.colorScheme.surfaceVariant else LumoraBlue,
                            contentColor = if (isAudioSaved) MaterialTheme.colorScheme.onBackground else Color.White,
                        ),
                    ) {
                        Text(if (isAudioSaved) "Audio Saved" else "Save Audio")
                    }
                    Button(
                        onClick = {
                            audioSheetPost = null
                            onOpenCreateReel()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue, contentColor = Color.White),
                    ) {
                        Text("Use Audio")
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ReelPageItem(
    reel: Post,
    isActive: Boolean,
    isMuted: Boolean,
    showCaptions: Boolean,
    isLiked: Boolean,
    isSaved: Boolean,
    isFollowing: Boolean,
    onToggleMute: () -> Unit,
    onToggleCaptions: () -> Unit,
    onLike: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onComment: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
    onFollow: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAudio: () -> Unit,
    onReport: () -> Unit,
    resolveVideoUri: suspend (String) -> Uri?,
) {
    val context = LocalContext.current
    var isPaused by remember { mutableStateOf(false) }
    var fastSpeed by remember { mutableStateOf(false) }
    var showHeartBurst by remember { mutableStateOf(false) }
    var expandedCaption by remember { mutableStateOf(false) }

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(700)
            showHeartBurst = false
        }
    }

    val mediaUrl = reel.mediaUrls.firstOrNull().orEmpty()
    val isPlayableVideo = remember(mediaUrl, reel.postType) {
        mediaUrl.startsWith("lumora-video://") ||
            (mediaUrl.startsWith("http") && (mediaUrl.endsWith(".mp4") || mediaUrl.endsWith(".webm") || mediaUrl.endsWith(".m3u8") || mediaUrl.contains("/api/videos/"))) ||
            (mediaUrl.startsWith("content://") && (reel.postType == "REEL" || reel.postType == "VIDEO"))
    }
    var resolvedVideoUri by remember(mediaUrl) { mutableStateOf<Uri?>(null) }
    var isResolvingVideo by remember(mediaUrl) { mutableStateOf(isPlayableVideo) }

    LaunchedEffect(mediaUrl, isPlayableVideo) {
        if (isPlayableVideo) {
            isResolvingVideo = true
            resolvedVideoUri = resolveVideoUri(mediaUrl)
            isResolvingVideo = false
        } else {
            resolvedVideoUri = null
            isResolvingVideo = false
        }
    }

    val discSpin = rememberInfiniteTransition(label = "disc")
    val discAngle by discSpin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4500, easing = LinearEasing), RepeatMode.Restart),
        label = "disc_angle",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(reel.id) {
                detectTapGestures(
                    onDoubleTap = {
                        showHeartBurst = true
                        onDoubleTapLike()
                    },
                    onTap = { onToggleMute() },
                    onLongPress = { offset ->
                        if (offset.x > size.width * 0.72f) fastSpeed = !fastSpeed
                        else isPaused = !isPaused
                    },
                )
            },
    ) {
        if (isPlayableVideo) {
            val playable = resolvedVideoUri
            if (playable != null) {
                val exoPlayer = remember(playable) {
                    ExoPlayer.Builder(context).build().apply {
                        setMediaItem(MediaItem.fromUri(playable))
                        repeatMode = Player.REPEAT_MODE_ONE
                        prepare()
                    }
                }
                LaunchedEffect(isActive, isPaused, isMuted, fastSpeed, exoPlayer) {
                    exoPlayer.playWhenReady = isActive && !isPaused
                    exoPlayer.volume = if (isMuted) 0f else 1f
                    exoPlayer.setPlaybackSpeed(if (fastSpeed) 2f else 1f)
                }
                DisposableEffect(exoPlayer) {
                    onDispose { exoPlayer.release() }
                }
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = false
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (isResolvingVideo) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LumoraAuroraLoader(size = 64.dp, label = "Loading cloud video...")
                }
            } else {
                LumoraMediaSurface(
                    mediaUrl = mediaUrl,
                    filterName = reel.filterName,
                    contentDescription = "Reel visual by ${reel.authorUsername}",
                    modifier = Modifier.fillMaxSize(),
                )
            }
        } else {
            LumoraMediaSurface(
                mediaUrl = mediaUrl,
                filterName = reel.filterName,
                contentDescription = "Reel visual by ${reel.authorUsername}",
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Gradient Scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.35f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.78f),
                        ),
                    ),
                ),
        )

        if (isPaused) {
            Icon(
                imageVector = Icons.Filled.Pause,
                contentDescription = "Paused",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(64.dp).align(Alignment.Center),
            )
        }
        if (fastSpeed) {
            Surface(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 60.dp),
            ) {
                Text("2x Speed", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
            }
        }

        DoubleTapHeartBurst(visible = showHeartBurst, modifier = Modifier.align(Alignment.Center))

        // Bottom-Left Overlay: Author + Caption + Audio Pill
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.78f)
                .padding(start = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StoryRingAvatar(
                    avatarData = reel.authorAvatar,
                    fallbackInitial = reel.authorUsername,
                    size = 36.dp,
                    ringState = StoryRingState.UNSEEN,
                    onClick = onOpenProfile,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = reel.authorUsername,
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onOpenProfile),
                )
                if (reel.authorVerified) {
                    Spacer(Modifier.width(4.dp))
                    VerifiedBadge(size = 13.dp)
                }
                if (!isFollowing) {
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .border(1.dp, Color.White, RoundedCornerShape(8.dp))
                            .clickable(onClick = onFollow),
                    ) {
                        Text(
                            "Follow",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            if (showCaptions && reel.caption.isNotBlank()) {
                Text(
                    text = reel.caption,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = if (expandedCaption) 6 else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable { expandedCaption = !expandedCaption },
                )
            }

            Surface(
                color = Color.Black.copy(alpha = 0.52f),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.clickable(onClick = onOpenAudio),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = reel.musicTitle.ifBlank { "Original Audio · ${reel.authorUsername}" },
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Right Floating Action Rail
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 96.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ReelRailAction(
                icon = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                tint = if (isLiked) LumoraHeartRed else Color.White,
                label = formatCompactCount(reel.likesCount),
                onClick = onLike,
            )
            ReelRailAction(
                icon = Icons.Filled.ChatBubble,
                tint = Color.White,
                label = formatCompactCount(reel.commentsCount),
                onClick = onComment,
            )
            ReelRailAction(
                icon = Icons.AutoMirrored.Filled.Send,
                tint = Color.White,
                label = formatCompactCount(reel.sharesCount),
                onClick = onShare,
            )
            ReelRailAction(
                icon = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                tint = Color.White,
                label = "Save",
                onClick = onSave,
            )
            IconButton(onClick = onToggleCaptions, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Filled.ClosedCaption,
                    contentDescription = "Toggle captions",
                    tint = if (showCaptions) LumoraBlue else Color.White.copy(alpha = 0.7f),
                )
            }
            IconButton(onClick = onReport, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Filled.MoreVert, contentDescription = "More options", tint = Color.White)
            }

            // Rotating Audio Disc
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .rotate(if (isActive && !isPaused) discAngle else 0f)
                    .clip(CircleShape)
                    .background(AuroraBrush)
                    .border(2.dp, Color.White, CircleShape)
                    .clickable(onClick = onOpenAudio),
                contentAlignment = Alignment.Center,
            ) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color.Black))
            }
        }
    }
}

@Composable
private fun ReelRailAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, color = Color.White, style = TabularCounterStyle.copy(fontSize = 12.sp))
    }
}
