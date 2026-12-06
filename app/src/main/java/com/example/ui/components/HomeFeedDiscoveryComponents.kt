package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.data.model.CommunityEvent
import com.example.data.model.FeedCategory
import com.example.data.model.Post
import com.example.data.model.PublicProfile
import com.example.ui.theme.AuroraBrush
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraMagenta
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.ui.theme.LumoraGreen
import kotlinx.coroutines.delay

val LUMORA_POST_REACTIONS = listOf("❤️", "🔥", "😂", "😮", "👏", "✨")

/**
 * Floating Liquid Glass Quick Pulse Composer card at the top of the Home Feed.
 */
@Composable
fun QuickPulseComposerCard(
    myProfile: PublicProfile,
    onOpenQuickThought: () -> Unit,
    onOpenPhotoPost: () -> Unit,
    onOpenVideoReel: () -> Unit,
    onOpenNoteDialog: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    LiquidGlassSurface(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("quick_pulse_composer_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                StoryRingAvatar(
                    avatarData = myProfile.avatarData,
                    fallbackInitial = myProfile.displayName.ifBlank { myProfile.username },
                    size = 38.dp,
                    ringState = StoryRingState.NONE,
                )
                Spacer(Modifier.width(10.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(0.8.dp, ext.hairlineBorder, RoundedCornerShape(999.dp))
                        .testTag("quick_thought_trigger")
                        .clickable(onClick = onOpenQuickThought),
                ) {
                    Text(
                        text = "Share a spark, quote, or vibe...",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickActionPill(
                    icon = Icons.Rounded.PhotoLibrary,
                    label = "Photo",
                    tint = AuroraCyan,
                    modifier = Modifier.weight(1f).testTag("quick_photo_button"),
                    onClick = onOpenPhotoPost,
                )
                QuickActionPill(
                    icon = Icons.Rounded.Videocam,
                    label = "Motion",
                    tint = AuroraMagenta,
                    modifier = Modifier.weight(1f).testTag("quick_video_button"),
                    onClick = onOpenVideoReel,
                )
                QuickActionPill(
                    icon = Icons.Rounded.AutoAwesome,
                    label = "24h Note",
                    tint = AuroraIndigo,
                    modifier = Modifier.weight(1f).testTag("quick_note_button"),
                    onClick = onOpenNoteDialog,
                )
            }
        }
    }
}

@Composable
private fun QuickActionPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    Surface(
        color = tint.copy(alpha = 0.12f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .border(0.8.dp, ext.hairlineBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
            )
        }
    }
}

/**
 * Compact 24-Hour Status Notes Strip directly inside the Home Feed.
 */
@Composable
fun FeedNotesStrip(
    myProfile: PublicProfile,
    activeFriendNotes: List<PublicProfile>,
    onEditMyNote: () -> Unit,
    onTapFriendNote: (PublicProfile) -> Unit,
) {
    val ext = LocalLumoraColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = AuroraMagenta, modifier = Modifier.size(14.dp))
            Text(
                text = "LIVE 24H NOTES",
                style = MaterialTheme.typography.labelSmall,
                color = ext.secondaryText,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp,
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "feed_my_note") {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .width(154.dp)
                        .testTag("feed_my_note_card")
                        .clickable(onClick = onEditMyNote),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StoryRingAvatar(
                            avatarData = myProfile.avatarData,
                            fallbackInitial = myProfile.username,
                            size = 34.dp,
                            ringState = StoryRingState.NONE,
                            showAddBadge = myProfile.activeNoteText.isBlank(),
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "My Note",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = AuroraCyan,
                                maxLines = 1,
                            )
                            Text(
                                text = myProfile.activeNoteText.ifBlank { "Drop a 24h vibe..." },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (myProfile.activeNoteText.isBlank()) ext.secondaryText else MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            items(activeFriendNotes, key = { it.userId }) { friend ->
                LiquidGlassSurface(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .width(178.dp)
                        .clickable { onTapFriendNote(friend) },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StoryRingAvatar(
                            avatarData = friend.avatarData,
                            fallbackInitial = friend.username,
                            size = 34.dp,
                            ringState = StoryRingState.NONE,
                            showOnlineDot = friend.onlineStatus,
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "@${friend.username}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = friend.activeNoteText,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (friend.activeNoteMusic.isNotBlank()) {
                                Text(
                                    text = "♪ ${friend.activeNoteMusic}",
                                    fontSize = 10.sp,
                                    color = AuroraCyan,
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
}

/**
 * Horizontal Feed Category Chips (All, Videos, Photos, Quotes).
 */
@Composable
fun FeedCategoryChipsRow(
    selectedCategory: FeedCategory,
    onSelectCategory: (FeedCategory) -> Unit,
) {
    val ext = LocalLumoraColors.current
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(FeedCategory.entries, key = { it.name }) { category ->
            val selected = category == selectedCategory
            val icon = when (category) {
                FeedCategory.ALL -> Icons.Rounded.Bolt
                FeedCategory.VIDEOS -> Icons.Rounded.PlayCircleFilled
                FeedCategory.PHOTOS -> Icons.Rounded.PhotoLibrary
                FeedCategory.POLLS -> Icons.Rounded.BarChart
                FeedCategory.QUOTES -> Icons.Rounded.FormatQuote
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .then(
                        if (selected) Modifier.background(AuroraBrush)
                        else Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                            .border(0.8.dp, ext.hairlineBorder, RoundedCornerShape(999.dp)),
                    )
                    .testTag("feed_category_${category.name.lowercase()}")
                    .clickable { onSelectCategory(category) }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = category.label,
                        tint = if (selected) Color.White else AuroraCyan,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }
    }
}

/**
 * Live Trending Hashtags & Community Event Spotlight Liquid Glass Card.
 */
@Composable
fun TrendingAndSpotlightCard(
    trendingTags: List<Pair<String, Int>>,
    spotlightCommunity: CommunityEvent?,
    onTagClick: (String) -> Unit,
    onRsvpCommunity: (CommunityEvent) -> Unit,
    onOpenHub: () -> Unit,
) {
    if (trendingTags.isEmpty() && spotlightCommunity == null) return
    val ext = LocalLumoraColors.current
    LiquidGlassSurface(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("trending_spotlight_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = AuroraMagenta, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "TRENDING PULSE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    color = AuroraCyan,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "Hub →",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = LumoraBlue,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenHub)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }

            if (trendingTags.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(trendingTags, key = { it.first }) { (tag, count) ->
                        Surface(
                            color = AuroraIndigo.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .border(0.8.dp, AuroraCyan.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                                .clickable { onTagClick(tag) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Rounded.Tag, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(13.dp))
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryText,
                                )
                            }
                        }
                    }
                }
            }

            if (spotlightCommunity != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .border(0.8.dp, ext.hairlineBorder, RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenHub)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AuroraBrush),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.EventAvailable, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = spotlightCommunity.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val meta = buildString {
                            append(spotlightCommunity.category)
                            if (spotlightCommunity.eventDateLabel.isNotBlank()) append(" · ${spotlightCommunity.eventDateLabel}")
                            append(" · ${formatCompactCount(spotlightCommunity.membersCount)} members")
                        }
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = AuroraCyan.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .border(0.8.dp, AuroraCyan.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                            .clickable { onRsvpCommunity(spotlightCommunity) },
                    ) {
                        Text(
                            text = if (spotlightCommunity.itemType == "EVENT") "Going" else "Join",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = AuroraCyan,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Single-active Inline Muted Video Preview using Media3 ExoPlayer with sound toggle & Motion Reels jump.
 */
@Composable
fun InlineFeedVideoPlayer(
    mediaUrl: String,
    isActive: Boolean,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onRequestActive: () -> Unit,
    onOpenFullscreenMotion: () -> Unit,
    resolveVideoUri: suspend (String) -> Uri?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var resolvedUri by remember(mediaUrl) { mutableStateOf<Uri?>(null) }
    var isResolving by remember(mediaUrl) { mutableStateOf(false) }
    var isPausedByUser by remember(mediaUrl) { mutableStateOf(false) }
    var progress by remember(mediaUrl) { mutableFloatStateOf(0f) }

    LaunchedEffect(mediaUrl, isActive) {
        if (isActive && resolvedUri == null && mediaUrl.isNotBlank()) {
            isResolving = true
            resolvedUri = resolveVideoUri(mediaUrl)
            isResolving = false
        }
    }

    val exoPlayer = remember(resolvedUri, isActive) {
        if (resolvedUri != null && isActive) {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(resolvedUri!!))
                repeatMode = Player.REPEAT_MODE_ONE
                volume = if (isMuted) 0f else 1f
                prepare()
                playWhenReady = !isPausedByUser
            }
        } else {
            null
        }
    }

    LaunchedEffect(exoPlayer, isMuted) {
        exoPlayer?.volume = if (isMuted) 0f else 1f
    }

    LaunchedEffect(exoPlayer, isPausedByUser, isActive) {
        exoPlayer?.playWhenReady = isActive && !isPausedByUser
    }

    LaunchedEffect(exoPlayer, isActive) {
        while (exoPlayer != null && isActive) {
            val dur = exoPlayer.duration
            if (dur > 0L) {
                progress = (exoPlayer.currentPosition.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
            }
            delay(250)
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer?.release()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(4f / 5f)
            .background(Color(0xFF070A18))
            .clickable {
                if (!isActive) {
                    isPausedByUser = false
                    onRequestActive()
                } else {
                    isPausedByUser = !isPausedByUser
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        if (exoPlayer != null) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        player = exoPlayer
                    }
                },
                update = { it.player = exoPlayer },
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF0E142D), Color(0xFF1F163D), Color(0xFF081D2B)),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (isResolving) {
                    CircularProgressIndicator(color = AuroraCyan, strokeWidth = 2.5.dp, modifier = Modifier.size(34.dp))
                } else {
                    Surface(
                        color = Color(0xAA060918),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(62.dp)
                            .border(1.2.dp, AuroraCyan.copy(alpha = 0.7f), CircleShape),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play video", tint = Color.White, modifier = Modifier.size(34.dp))
                        }
                    }
                }
            }
        }

        // Pause indicator overlay
        if (exoPlayer != null && isPausedByUser) {
            Surface(
                color = Color(0x99060918),
                shape = CircleShape,
                modifier = Modifier.size(56.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Pause, contentDescription = "Paused", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
        }

        // Top-left Live Motion badge
        Surface(
            color = Color(0xBB060918),
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .border(0.8.dp, AuroraCyan.copy(alpha = 0.5f), RoundedCornerShape(999.dp)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(if (isActive && !isPausedByUser) LumoraGreen else AuroraCyan))
                Text(
                    text = if (isActive && !isPausedByUser) "PLAYING" else "MOTION",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                )
            }
        }

        // Top-right Mute / Unmute glass pill
        Surface(
            color = Color(0xBB060918),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(40.dp)
                .border(0.8.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                .clickable(onClick = onToggleMute),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isMuted) "Unmute video" else "Mute video",
                    tint = Color.White,
                    modifier = Modifier.size(19.dp),
                )
            }
        }

        // Bottom-right Watch Motion fullscreen jump pill
        Surface(
            color = Color(0xCC060918),
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .border(1.dp, AuroraCyan.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                .clickable(onClick = onOpenFullscreenMotion),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(Icons.Rounded.PlayCircleFilled, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(16.dp))
                Text("Watch Motion", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Subtle animated playback progress bar at bottom edge
        if (exoPlayer != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.2f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                        .height(3.dp)
                        .background(AuroraBrush),
                )
            }
        }
    }
}

/**
 * Horizontal Motion Reels Shelf interleaved inside the Home Feed.
 */
@Composable
fun MotionReelsFeedShelf(
    reelPosts: List<Post>,
    onOpenReels: () -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    if (reelPosts.isEmpty()) return
    val ext = LocalLumoraColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .testTag("motion_reels_feed_shelf"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.PlayCircleFilled, contentDescription = null, tint = AuroraMagenta, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = "MOTION REELS",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp,
                color = ext.secondaryText,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "Watch all →",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = AuroraCyan,
                modifier = Modifier.clickable(onClick = onOpenReels),
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(reelPosts.take(10), key = { it.id }) { reel ->
                Box(
                    modifier = Modifier
                        .width(138.dp)
                        .height(212.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF131B3A), Color(0xFF2B144A), Color(0xFF0A2438)),
                            ),
                        )
                        .border(1.dp, AuroraCyan.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenReels),
                ) {
                    val cover = reel.mediaUrls.firstOrNull().orEmpty()
                    if (cover.isNotBlank() && !cover.startsWith("lumora-video://")) {
                        LumoraMediaSurface(
                            mediaUrl = cover,
                            filterName = reel.filterName,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x22000000), Color.Transparent, Color(0xCC050714)),
                                ),
                            ),
                    )
                    Surface(
                        color = Color(0x99060918),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(28.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Watch reel", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onOpenProfile(reel.authorId) },
                        ) {
                            StoryRingAvatar(
                                avatarData = reel.authorAvatar,
                                fallbackInitial = reel.authorUsername,
                                size = 22.dp,
                                ringState = StoryRingState.NONE,
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = reel.authorUsername,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = reel.caption.ifBlank { "Watch Lumora Motion" },
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 10.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * In-Feed Suggested Creators Carousel interleaved between posts.
 */
@Composable
fun SuggestedCreatorsFeedCarousel(
    creators: List<PublicProfile>,
    followingUids: Set<String>,
    isKnownAdmin: (String) -> Boolean,
    onOpenProfile: (String) -> Unit,
    onToggleFollow: (PublicProfile) -> Unit,
) {
    if (creators.isEmpty()) return
    val ext = LocalLumoraColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .testTag("suggested_creators_carousel"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(16.dp))
            Text(
                text = "CREATORS TO CONNECT",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp,
                color = ext.secondaryText,
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(creators.take(10), key = { it.userId }) { creator ->
                val isFollowing = creator.userId in followingUids
                LiquidGlassSurface(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .width(152.dp)
                        .clickable { onOpenProfile(creator.userId) },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StoryRingAvatar(
                            avatarData = creator.avatarData,
                            fallbackInitial = creator.displayName.ifBlank { creator.username },
                            size = 56.dp,
                            ringState = StoryRingState.UNSEEN,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = creator.displayName.ifBlank { creator.username },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (creator.verified) {
                                Spacer(Modifier.width(3.dp))
                                VerifiedBadge(size = 13.dp)
                            }
                            if (isKnownAdmin(creator.userId)) {
                                Spacer(Modifier.width(3.dp))
                                AdminBadge(size = 13.dp)
                            }
                        }
                        Text(
                            text = "@${creator.username}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${formatCompactCount(creator.followersCount)} followers",
                            style = MaterialTheme.typography.labelSmall,
                            color = AuroraCyan,
                            fontSize = 10.sp,
                        )
                        Surface(
                            color = if (isFollowing) MaterialTheme.colorScheme.surfaceVariant else LumoraBlue,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleFollow(creator) },
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 7.dp),
                            ) {
                                Text(
                                    text = if (isFollowing) "Connected" else "Connect",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isFollowing) MaterialTheme.colorScheme.onSurface else Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Floating Liquid Glass 6-Emoji Reaction Picker Dock shown on long-press of the reaction button.
 */
@Composable
fun MultiEmojiReactionDock(
    visible: Boolean,
    selectedEmoji: String?,
    onSelectEmoji: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.85f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
        exit = fadeOut() + scaleOut(targetScale = 0.85f),
        modifier = modifier,
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LUMORA_POST_REACTIONS.forEach { emoji ->
                    val isPicked = selectedEmoji == emoji
                    val scale by animateFloatAsState(
                        targetValue = if (isPicked) 1.28f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "emoji_pop",
                    )
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isPicked) AuroraIndigo.copy(alpha = 0.28f) else Color.Transparent)
                            .clickable { onSelectEmoji(emoji) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = emoji,
                            fontSize = 20.sp,
                            modifier = Modifier.scale(scale),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Quick Thought / Quote Composer Dialog launched directly from the Home Feed.
 */
@Composable
fun QuickThoughtPostDialog(
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onPublishThought: (caption: String, location: String) -> Unit,
) {
    var caption by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AuroraCyan)
                Text("Quick Pulse", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it.take(1000) },
                    label = { Text("What's glowing in your world?") },
                    placeholder = { Text("Add #hashtags or @mentions...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth().testTag("quick_thought_input"),
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it.take(80) },
                    label = { Text("Location (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                enabled = caption.trim().isNotEmpty() && !isBusy,
                onClick = { onPublishThought(caption.trim(), location.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue, contentColor = Color.White),
                modifier = Modifier.testTag("quick_thought_publish_button"),
            ) {
                Text(if (isBusy) "Sharing..." else "Share Pulse")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

/**
 * 24-Hour Status Note Composer Dialog shared cleanly between Home Feed and Messages.
 */
@Composable
fun StatusNoteComposerDialog(
    initialText: String,
    initialMusic: String,
    initialAudience: String,
    onDismiss: () -> Unit,
    onShareNote: (text: String, music: String, audience: String) -> Unit,
    onClearNote: () -> Unit,
) {
    var noteText by remember { mutableStateOf(initialText) }
    var noteMusic by remember { mutableStateOf(initialMusic) }
    var noteAudience by remember { mutableStateOf(initialAudience.ifBlank { "FOLLOWERS" }) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share a 24h Note", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it.take(60) },
                    label = { Text("What's on your mind? (max 60)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = noteMusic,
                    onValueChange = { noteMusic = it.take(80) },
                    label = { Text("Attach Music Track (optional)") },
                    leadingIcon = { Icon(Icons.Rounded.MusicNote, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = noteAudience == "FOLLOWERS",
                        onClick = { noteAudience = "FOLLOWERS" },
                        label = { Text("Followers") },
                    )
                    FilterChip(
                        selected = noteAudience == "CLOSE_FRIENDS",
                        onClick = { noteAudience = "CLOSE_FRIENDS" },
                        label = { Text("Close Friends") },
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onShareNote(noteText, noteMusic, noteAudience) },
                colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue, contentColor = Color.White),
            ) {
                Text("Share")
            }
        },
        dismissButton = {
            TextButton(onClick = onClearNote) { Text("Clear Note") }
        },
    )
}
