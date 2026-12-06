package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwitchVideo
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.BanglaTokShowcaseData
import com.example.data.model.Post
import com.example.data.model.PublicProfile
import com.example.data.model.UiState
import com.example.ui.components.LumoraMediaSurface
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.TabularCounterStyle
import com.example.viewmodel.LumoraViewModel

@Composable
fun BanglaTokVideoDetailScreen(
    postId: String,
    viewModel: LumoraViewModel,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenVideo: (String) -> Unit,
    onStartDuet: (Post) -> Unit,
    onStartStitch: (Post) -> Unit,
) {
    val ext = LocalLumoraColors.current
    val context = LocalContext.current
    val feedState by viewModel.feedPostsState.collectAsStateWithLifecycle()
    val ownPosts by viewModel.ownPosts.collectAsStateWithLifecycle()
    val likedIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val savedCollections by viewModel.savedCollections.collectAsStateWithLifecycle()
    val following by viewModel.following.collectAsStateWithLifecycle()

    val allVideos = remember(feedState, ownPosts) {
        val live = ((feedState as? UiState.Success)?.data.orEmpty() + ownPosts).distinctBy { it.id }
        (live + BanglaTokShowcaseData.demoVideos).distinctBy { it.id }
    }
    val video = remember(allVideos, postId) { allVideos.firstOrNull { it.id == postId } }
    val relatedVideos = remember(allVideos, video) {
        if (video == null) emptyList()
        else allVideos.filter { it.id != video.id }.sortedByDescending { it.category == video.category }.take(8)
    }

    var showComments by remember { mutableStateOf(false) }

    if (video == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("Video not found", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onBack) { Text("Go Back") }
        }
        return
    }

    val isDemo = BanglaTokShowcaseData.isDemoId(video.id)
    val isLiked = video.id in likedIds
    val isSaved = remember(savedCollections, video.id) { savedCollections.any { video.id in it.postIds } }
    val isFollowing = remember(following, video.authorId) {
        video.authorId == viewModel.currentUserId || following.any { it.targetId == video.authorId }
    }

    val mediaUrl = video.mediaUrls.firstOrNull().orEmpty()
    val isPlayable = remember(mediaUrl) {
        mediaUrl.startsWith("lumora-video://") ||
            (mediaUrl.startsWith("http") && (mediaUrl.endsWith(".mp4") || mediaUrl.contains("/api/videos/")))
    }
    var resolvedUri by remember(mediaUrl) { mutableStateOf<Uri?>(null) }
    LaunchedEffect(mediaUrl, isPlayable) {
        if (isPlayable) resolvedUri = viewModel.resolveVideoUri(mediaUrl)
    }
    LaunchedEffect(video.id) {
        if (!isDemo) viewModel.recordVideoView(video)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "@${video.authorUsername}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    color = Color(0xFFFE2C55).copy(alpha = 0.14f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = video.category,
                        color = Color(0xFFFE2C55),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        // 9:16 Video Player Container
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .aspectRatio(9f / 14f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                val playable = resolvedUri
                if (isPlayable && playable != null) {
                    val exoPlayer = remember(playable) {
                        ExoPlayer.Builder(context).build().apply {
                            setMediaItem(MediaItem.fromUri(playable))
                            repeatMode = Player.REPEAT_MODE_ONE
                            playWhenReady = true
                            prepare()
                        }
                    }
                    DisposableEffect(exoPlayer) {
                        onDispose { exoPlayer.release() }
                    }
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                player = exoPlayer
                                useController = true
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    LumoraMediaSurface(
                        mediaUrl = mediaUrl.ifBlank { "banglatok_${video.category}" },
                        filterName = video.filterName,
                        contentDescription = video.caption,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        // Creator Card + Follow
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, ext.hairlineBorder, RoundedCornerShape(18.dp)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StoryRingAvatar(
                        avatarData = video.authorAvatar,
                        fallbackInitial = video.authorDisplayName.ifBlank { video.authorUsername },
                        size = 46.dp,
                        ringState = StoryRingState.UNSEEN,
                        onClick = { onOpenProfile(video.authorId) },
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenProfile(video.authorId) },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = video.authorDisplayName.ifBlank { video.authorUsername },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            if (video.authorVerified) {
                                Spacer(Modifier.width(4.dp))
                                VerifiedBadge(size = 14.dp)
                            }
                        }
                        Text(
                            text = "@${video.authorUsername}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                        )
                    }
                    if (video.authorId != viewModel.currentUserId && !isDemo) {
                        Button(
                            onClick = {
                                viewModel.toggleFollow(
                                    PublicProfile(
                                        id = video.authorId,
                                        userId = video.authorId,
                                        username = video.authorUsername,
                                        displayName = video.authorDisplayName,
                                        avatarData = video.authorAvatar,
                                    ),
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowing) MaterialTheme.colorScheme.surface else Color(0xFFFE2C55),
                                contentColor = if (isFollowing) MaterialTheme.colorScheme.onSurface else Color.White,
                            ),
                        ) {
                            Text(if (isFollowing) "Following" else "Follow", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Caption + Music + Full Stats Strip
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (video.caption.isNotBlank()) {
                    Text(video.caption, style = MaterialTheme.typography.bodyLarge)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.MusicNote, contentDescription = null, tint = Color(0xFF25F4EE), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = video.musicTitle.ifBlank { "Original Sound · @${video.authorUsername}" },
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.secondaryText,
                    )
                }

                // 5-Metric Stats Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, ext.hairlineBorder, RoundedCornerShape(16.dp))
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    VideoStatCell("Views", formatCompactCount(video.viewsCount))
                    VideoStatCell("Likes", formatCompactCount(video.likesCount))
                    VideoStatCell("Comments", formatCompactCount(video.commentsCount))
                    VideoStatCell("Saves", formatCompactCount(video.savesCount))
                    VideoStatCell("Shares", formatCompactCount(video.sharesCount))
                }

                // Interactive Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    DetailActionChip(Icons.Filled.Favorite, "Like", if (isLiked) Color(0xFFFE2C55) else ext.secondaryText) {
                        if (!isDemo) viewModel.toggleLike(video) else viewModel.showToast("Liked showcase video ❤️")
                    }
                    DetailActionChip(Icons.Filled.ChatBubble, "Comment", Color(0xFF25F4EE)) {
                        if (!isDemo) {
                            viewModel.openPostComments(video.id)
                            showComments = true
                        } else {
                            viewModel.showToast("Upload a video to start a live comment thread!")
                        }
                    }
                    DetailActionChip(Icons.Filled.Bookmark, if (isSaved) "Saved" else "Save", Color(0xFFFFD166)) {
                        if (!isDemo) viewModel.quickSavePost(video) else viewModel.showToast("Saved to Favorites")
                    }
                    DetailActionChip(Icons.Filled.Repeat, "Repost", Color(0xFF1CD14F)) {
                        if (!isDemo) viewModel.repostPost(video, "") else viewModel.showToast("Reposted")
                    }
                    DetailActionChip(Icons.Filled.ViewColumn, "Duet", Color(0xFF0066FF)) {
                        onStartDuet(video)
                    }
                    DetailActionChip(Icons.Filled.SwitchVideo, "Stitch", Color(0xFFFF0099)) {
                        onStartStitch(video)
                    }
                    DetailActionChip(Icons.Filled.Download, "Save", ext.secondaryText) {
                        viewModel.recordVideoShareOrDownload(video, isDownload = true)
                    }
                }
            }
        }

        // Related Videos 9:16 Carousel
        if (relatedVideos.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Related Videos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(relatedVideos, key = { it.id }) { rel ->
                            Box(
                                modifier = Modifier
                                    .width(116.dp)
                                    .aspectRatio(9f / 16f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF121214))
                                    .clickable { onOpenVideo(rel.id) },
                            ) {
                                LumoraMediaSurface(
                                    mediaUrl = rel.videoCoverData.ifBlank { rel.mediaUrls.firstOrNull().orEmpty() },
                                    filterName = rel.filterName,
                                    contentDescription = rel.caption,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))),
                                        ),
                                )
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Text(
                                        text = formatCompactCount(rel.viewsCount),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showComments) {
        PostCommentsBottomSheet(
            post = video,
            viewModel = viewModel,
            onDismiss = {
                showComments = false
                viewModel.openPostComments(null)
            },
            onOpenProfile = onOpenProfile,
        )
    }
}

@Composable
private fun VideoStatCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = TabularCounterStyle, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = LocalLumoraColors.current.secondaryText)
    }
}

@Composable
private fun DetailActionChip(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
