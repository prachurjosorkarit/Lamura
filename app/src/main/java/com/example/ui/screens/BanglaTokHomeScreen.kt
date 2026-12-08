package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwitchVideo
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.BanglaTokShowcaseData
import com.example.data.ThemePreferences
import com.example.data.model.FeedFilter
import com.example.data.model.Post
import com.example.data.model.PublicProfile
import com.example.data.model.UiState
import com.example.data.model.VideoQualityOption
import com.example.ui.components.BanglaTokPullToRefresh
import com.example.ui.components.LumoraAuroraLoader
import com.example.ui.components.LumoraDualToneIcon
import com.example.ui.components.LumoraIconType
import com.example.ui.components.LumoraLogoMark
import com.example.ui.components.LumoraMediaSurface
import com.example.ui.components.LumoraUploadProgressBanner
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.AuroraBrush
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraMagenta
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraHeartRed
import com.example.ui.theme.TabularCounterStyle
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val TikTokPink = Color(0xFFFE2C55)
private val TikTokTeal = Color(0xFF25F4EE)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BanglaTokHomeScreen(
    viewModel: LumoraViewModel,
    themePrefs: ThemePreferences,
    onOpenDiscover: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenCreateVideo: () -> Unit,
    onOpenLive: () -> Unit,
    onStartDuet: (Post) -> Unit,
    onStartStitch: (Post) -> Unit,
    onOpenChat: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val feedState by viewModel.feedPostsState.collectAsStateWithLifecycle()
    val feedFilter by viewModel.feedFilter.collectAsStateWithLifecycle()
    val likedIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val following by viewModel.following.collectAsStateWithLifecycle()
    val followers by viewModel.followers.collectAsStateWithLifecycle()
    val savedCollections by viewModel.savedCollections.collectAsStateWithLifecycle()
    val savedAudioTitles by viewModel.savedAudioTitles.collectAsStateWithLifecycle()
    val privateSettings by viewModel.privateSettings.collectAsStateWithLifecycle()
    val uploadState by viewModel.uploadState.collectAsStateWithLifecycle()
    val platformConfig by viewModel.platformConfig.collectAsStateWithLifecycle()
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val publicProfiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val selectedQuality by themePrefs.videoQuality.collectAsStateWithLifecycle(initialValue = "Auto")

    val blockedIds = remember(privateSettings) { privateSettings?.blockedIds.orEmpty().toSet() }
    val followingUids = remember(following) { following.map { it.targetId }.toSet() }
    val followerUids = remember(followers) { followers.map { it.followerId }.toSet() }
    val mutualFriendUids = remember(followingUids, followerUids) { followingUids.intersect(followerUids) }
    val savedPostIds = remember(savedCollections) { savedCollections.flatMap { it.postIds }.toSet() }

    // Local optimistic toggle state for demo showcase videos so every button works seamlessly on first load
    var demoLikedIds by remember { mutableStateOf(setOf<String>()) }
    var demoSavedIds by remember { mutableStateOf(setOf<String>()) }
    var demoRepostedIds by remember { mutableStateOf(setOf<String>()) }
    var demoFollowedIds by remember { mutableStateOf(setOf<String>()) }

    val rawLivePosts = (feedState as? UiState.Success)?.data.orEmpty()
        .filterNot { it.authorId in blockedIds }

    val mergedPool = remember(rawLivePosts, blockedIds) {
        if (rawLivePosts.size >= 6) {
            rawLivePosts
        } else {
            val liveIds = rawLivePosts.map { it.id }.toSet()
            rawLivePosts + BanglaTokShowcaseData.demoVideos.filterNot { it.id in liveIds || it.authorId in blockedIds }
        }
    }

    val displayedVideos = remember(mergedPool, feedFilter, followingUids, mutualFriendUids, demoFollowedIds) {
        when (feedFilter) {
            FeedFilter.FOR_YOU -> mergedPool.sortedWith(
                compareByDescending<Post> { it.trendingPinned }
                    .thenByDescending { it.featuredSpotlight }
                    .thenByDescending { !BanglaTokShowcaseData.isDemoId(it.id) }
                    .thenByDescending { it.likesCount * 3L + it.repostsCount * 5L + it.viewsCount },
            )
            FeedFilter.FOLLOWING -> mergedPool.filter {
                it.authorId in followingUids || it.authorId in demoFollowedIds || it.authorId == viewModel.currentUserId
            }
            FeedFilter.FRIENDS -> mergedPool.filter {
                it.authorId in mutualFriendUids || it.authorId == viewModel.currentUserId
            }
        }
    }

    var isMuted by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    var commentPost by remember { mutableStateOf<Post?>(null) }
    var shareSheetPost by remember { mutableStateOf<Post?>(null) }
    var qualitySheetOpen by remember { mutableStateOf(false) }
    var audioSheetPost by remember { mutableStateOf<Post?>(null) }
    var reportTargetPost by remember { mutableStateOf<Post?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        BanglaTokPullToRefresh(
            isRefreshing = isRefreshing,
            onRefresh = {
                scope.launch {
                    isRefreshing = true
                    delay(650L)
                    isRefreshing = false
                    viewModel.showToast("For You feed refreshed")
                }
            },
            indicatorTopPadding = 86.dp,
            onDarkSurface = true,
            modifier = Modifier.fillMaxSize(),
        ) {
            when {
                feedState is UiState.Loading && rawLivePosts.isEmpty() && displayedVideos.isEmpty() -> {
                    BanglaTokFeedSkeleton()
                }
            displayedVideos.isEmpty() -> {
                BanglaTokEmptyTabState(
                    filter = feedFilter,
                    onDiscover = { onOpenDiscover("") },
                    onCreate = onOpenCreateVideo,
                    onSwitchForYou = { viewModel.setFeedFilter(FeedFilter.FOR_YOU) },
                )
            }
            else -> {
                val pagerState = rememberPagerState(
                    initialPage = 0,
                    pageCount = { displayedVideos.size },
                )
                LaunchedEffect(feedFilter) {
                    if (pagerState.currentPage != 0 && displayedVideos.isNotEmpty()) {
                        pagerState.scrollToPage(0)
                    }
                }
                VerticalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("banglatok_vertical_pager"),
                ) { page ->
                    val video = displayedVideos[page]
                    val isDemo = BanglaTokShowcaseData.isDemoId(video.id)
                    val isActive = pagerState.currentPage == page
                    val isLiked = if (isDemo) video.id in demoLikedIds else video.id in likedIds
                    val isSaved = if (isDemo) video.id in demoSavedIds else video.id in savedPostIds
                    val isReposted = if (isDemo) video.id in demoRepostedIds else video.repostsCount > 0L
                    val isFollowing = video.authorId == viewModel.currentUserId ||
                        video.authorId in followingUids ||
                        video.authorId in demoFollowedIds

                    LaunchedEffect(isActive, video.id) {
                        if (isActive && !isDemo) {
                            viewModel.recordVideoView(video)
                        }
                    }

                    BanglaTokVideoPage(
                        video = video,
                        isActive = isActive,
                        isMuted = isMuted,
                        selectedQuality = selectedQuality,
                        isLiked = isLiked,
                        likeDelta = if (isDemo && isLiked) 1L else 0L,
                        isSaved = isSaved,
                        saveDelta = if (isDemo && isSaved) 1L else 0L,
                        isReposted = isReposted,
                        repostDelta = if (isDemo && isReposted) 1L else 0L,
                        isFollowing = isFollowing,
                        onToggleMute = { isMuted = !isMuted },
                        onOpenQuality = { qualitySheetOpen = true },
                        onLike = {
                            if (isDemo) {
                                demoLikedIds = if (isLiked) demoLikedIds - video.id else demoLikedIds + video.id
                            } else {
                                viewModel.toggleLike(video)
                            }
                        },
                        onDoubleTapLike = {
                            if (isDemo) {
                                demoLikedIds = demoLikedIds + video.id
                            } else if (!isLiked) {
                                viewModel.toggleLike(video)
                            }
                        },
                        onComment = {
                            if (video.commentsDisabled || video.commentControl == "NO_ONE") {
                                viewModel.showToast("Comments are turned off for this video")
                            } else if (video.commentControl == "FRIENDS" && video.authorId != viewModel.currentUserId && video.authorId !in mutualFriendUids) {
                                viewModel.showToast("Only friends can comment on this video")
                            } else if (isDemo) {
                                viewModel.showToast("Join the conversation by posting your own BanglaTok video!")
                            } else {
                                viewModel.openPostComments(video.id)
                                commentPost = video
                            }
                        },
                        onSave = {
                            if (isDemo) {
                                demoSavedIds = if (isSaved) demoSavedIds - video.id else demoSavedIds + video.id
                                viewModel.showToast(if (isSaved) "Removed from Favorites" else "Saved to Favorites")
                            } else {
                                viewModel.quickSavePost(video)
                            }
                        },
                        onRepost = {
                            if (isDemo) {
                                demoRepostedIds = if (isReposted) demoRepostedIds - video.id else demoRepostedIds + video.id
                                viewModel.showToast(if (isReposted) "Repost removed" else "Reposted to your profile")
                            } else {
                                viewModel.repostPost(video, "")
                            }
                        },
                        onShare = { shareSheetPost = video },
                        onFollow = {
                            if (isDemo) {
                                demoFollowedIds = demoFollowedIds + video.authorId
                                viewModel.showToast("Following @${video.authorUsername}")
                            } else {
                                viewModel.toggleFollow(
                                    PublicProfile(
                                        id = video.authorId,
                                        userId = video.authorId,
                                        username = video.authorUsername,
                                        displayName = video.authorDisplayName,
                                        avatarData = video.authorAvatar,
                                    ),
                                )
                            }
                        },
                        onOpenProfile = { onOpenProfile(video.authorId) },
                        onOpenAudio = { audioSheetPost = video },
                        onOpenHashtag = { tag -> onOpenDiscover("#$tag") },
                        resolveVideoUri = { url -> viewModel.resolveVideoUri(url) },
                    )
                }
            }
        }
        }

        // Top Translucent Header + Live Upload Banner + Admin Broadcast Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.56f),
                            Color.Black.copy(alpha = 0.22f),
                            Color.Transparent,
                        ),
                    ),
                )
                .statusBarsPadding()
                .align(Alignment.TopCenter),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Sleek Frosted Glass LIVE pill
                Surface(
                    color = Color.Black.copy(alpha = 0.36f),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .border(0.9.dp, TikTokPink.copy(alpha = 0.72f), RoundedCornerShape(999.dp))
                        .clip(RoundedCornerShape(999.dp))
                        .testTag("home_live_button")
                        .clickable(onClick = onOpenLive),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(TikTokPink),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "LIVE",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp,
                        )
                    }
                }

                // Center Feed Tabs: Following | Friends | For You
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val orderedTabs = listOf(FeedFilter.FOLLOWING, FeedFilter.FRIENDS, FeedFilter.FOR_YOU)
                    orderedTabs.forEach { tab ->
                        val active = feedFilter == tab
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .testTag("feed_tab_${tab.name.lowercase()}")
                                .clickable { viewModel.setFeedFilter(tab) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = tab.label,
                                color = if (active) Color.White else Color.White.copy(alpha = 0.64f),
                                fontSize = if (active) 15.5.sp else 14.sp,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                letterSpacing = (-0.2).sp,
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(if (active) 26.dp else 0.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFFA855F7), Color(0xFF3987FF), Color(0xFF25F4EE)),
                                        ),
                                    ),
                            )
                        }
                    }
                }

                // Frosted Glass Search Circle -> Discover
                Surface(
                    color = Color.Black.copy(alpha = 0.34f),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(38.dp)
                        .border(0.8.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                        .clip(CircleShape)
                        .testTag("home_search_button")
                        .clickable { onOpenDiscover("") },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        LumoraDualToneIcon(
                            type = LumoraIconType.SEARCH,
                            contentDescription = "Search BanglaTok",
                            size = 20.dp,
                            selected = false,
                            tint = Color.White,
                            inactiveTint = Color.White,
                        )
                    }
                }
            }

            // IG/TikTok Live Upload % Banner
            LumoraUploadProgressBanner(
                state = uploadState,
                onDismiss = { viewModel.clearUploadState() },
            )

            // Admin Global Broadcast Banner
            if (platformConfig.broadcastBannerEnabled && platformConfig.broadcastBannerText.isNotBlank()) {
                val bannerColor = when (platformConfig.broadcastBannerLevel) {
                    "ALERT" -> TikTokPink.copy(alpha = 0.88f)
                    "PROMO" -> Color(0xCC0066FF)
                    else -> Color(0xBB101420)
                }
                Surface(
                    color = bannerColor,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .border(0.8.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .clickable {
                            if (platformConfig.bannerActionTag.isNotBlank()) {
                                onOpenDiscover(platformConfig.bannerActionTag)
                            }
                        },
                ) {
                    Text(
                        text = "📢 ${platformConfig.broadcastBannerText}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }
        }
    }

    // Comments Bottom Sheet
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

    // Comprehensive TikTok Share / Duet / Stitch / Download / Quality / Report Sheet
    shareSheetPost?.let { post ->
        val ext = LocalLumoraColors.current
        ModalBottomSheet(
            onDismissRequest = { shareSheetPost = null },
            containerColor = ext.elevatedSheet,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Share & Actions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )

                // Send to existing chats / friends
                val recipients = remember(publicProfiles) {
                    publicProfiles.filter { it.userId != viewModel.currentUserId }.take(8)
                }
                if (recipients.isNotEmpty() && !BanglaTokShowcaseData.isDemoId(post.id)) {
                    Text("Send to Chat", style = MaterialTheme.typography.labelMedium, color = ext.secondaryText)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(recipients, key = { it.userId }) { friend ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(64.dp)
                                    .clickable {
                                        viewModel.sharePostToChat(post, friend)
                                        shareSheetPost = null
                                    },
                            ) {
                                StoryRingAvatar(
                                    avatarData = friend.avatarData,
                                    fallbackInitial = friend.displayName.ifBlank { friend.username },
                                    size = 48.dp,
                                    ringState = StoryRingState.NONE,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = friend.username,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = ext.hairlineBorder)
                }

                // Action grid row 1: Duet, Stitch, Repost, Download
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    ShareCircleAction(
                        icon = Icons.Filled.ViewColumn,
                        label = "Duet",
                        tint = TikTokTeal,
                        enabled = post.allowDuet,
                        onClick = {
                            shareSheetPost = null
                            if (post.allowDuet) onStartDuet(post)
                            else viewModel.showToast("Creator disabled Duet for this video")
                        },
                    )
                    ShareCircleAction(
                        icon = Icons.Filled.SwitchVideo,
                        label = "Stitch",
                        tint = AuroraMagenta,
                        enabled = post.allowStitch,
                        onClick = {
                            shareSheetPost = null
                            if (post.allowStitch) onStartStitch(post)
                            else viewModel.showToast("Creator disabled Stitch for this video")
                        },
                    )
                    ShareCircleAction(
                        icon = Icons.Filled.Repeat,
                        label = "Repost",
                        tint = Color(0xFF1CD14F),
                        onClick = {
                            shareSheetPost = null
                            if (BanglaTokShowcaseData.isDemoId(post.id)) {
                                demoRepostedIds = demoRepostedIds + post.id
                                viewModel.showToast("Reposted to your profile")
                            } else {
                                viewModel.repostPost(post, "")
                            }
                        },
                    )
                    ShareCircleAction(
                        icon = Icons.Filled.Download,
                        label = if (post.allowDownload) "Save Video" else "No Save",
                        tint = Color(0xFF0066FF),
                        enabled = post.allowDownload,
                        onClick = {
                            shareSheetPost = null
                            viewModel.recordVideoShareOrDownload(post, isDownload = true)
                        },
                    )
                }

                // Action grid row 2: Copy Link, Quality, Block, Report
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    ShareCircleAction(
                        icon = Icons.Filled.ContentCopy,
                        label = "Copy Link",
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cb?.setPrimaryClip(
                                ClipData.newPlainText("BanglaTok Video", "https://banglatok.app/@${post.authorUsername}/video/${post.id}"),
                            )
                            viewModel.showToast("Video link copied")
                            shareSheetPost = null
                        },
                    )
                    ShareCircleAction(
                        icon = Icons.Filled.HighQuality,
                        label = selectedQuality,
                        tint = TikTokTeal,
                        onClick = {
                            shareSheetPost = null
                            qualitySheetOpen = true
                        },
                    )
                    ShareCircleAction(
                        icon = Icons.Filled.Block,
                        label = "Block",
                        tint = Color(0xFFFF9800),
                        onClick = {
                            shareSheetPost = null
                            if (post.authorId != viewModel.currentUserId) {
                                viewModel.toggleUserInPrivacyList(
                                    field = "blockedIds",
                                    targetUid = post.authorId,
                                    addedMsg = "Blocked @${post.authorUsername}",
                                    removedMsg = "Unblocked @${post.authorUsername}",
                                )
                            }
                        },
                    )
                    ShareCircleAction(
                        icon = Icons.Filled.Flag,
                        label = "Report",
                        tint = TikTokPink,
                        onClick = {
                            shareSheetPost = null
                            reportTargetPost = post
                        },
                    )
                }

                Spacer(Modifier.height(14.dp))
            }
        }
    }

    // Video Quality Selection Sheet
    if (qualitySheetOpen) {
        val ext = LocalLumoraColors.current
        ModalBottomSheet(
            onDismissRequest = { qualitySheetOpen = false },
            containerColor = ext.elevatedSheet,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Tune, contentDescription = null, tint = TikTokTeal)
                    Spacer(Modifier.width(8.dp))
                    Text("Video Playback Quality", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                VideoQualityOption.entries.forEach { option ->
                    val active = selectedQuality == option.label
                    Surface(
                        color = if (active) TikTokPink.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (active) 1.2.dp else 0.8.dp,
                                color = if (active) TikTokPink else ext.hairlineBorder,
                                shape = RoundedCornerShape(14.dp),
                            )
                            .clickable {
                                scope.launch { themePrefs.setVideoQuality(option.label) }
                                viewModel.showToast("Video quality set to ${option.label}")
                                qualitySheetOpen = false
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(option.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    when (option) {
                                        VideoQualityOption.AUTO -> "Adapts automatically to your network speed"
                                        VideoQualityOption.HD_1080 -> "Crisp full HD playback for Wi-Fi"
                                        VideoQualityOption.SD_720 -> "Balanced clarity and fast buffering"
                                        VideoQualityOption.SAVER_480 -> "Saves mobile data on cellular networks"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryText,
                                )
                            }
                            if (active) {
                                Icon(Icons.Filled.Check, contentDescription = "Selected", tint = TikTokPink)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    // Sound Details Sheet
    audioSheetPost?.let { p ->
        val ext = LocalLumoraColors.current
        val audioTitle = p.musicTitle.ifBlank { "Original Sound · @${p.authorUsername}" }
        val isAudioSaved = audioTitle in savedAudioTitles
        ModalBottomSheet(
            onDismissRequest = { audioSheetPost = null },
            containerColor = ext.elevatedSheet,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AuroraBrush),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(audioTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(p.musicArtist.ifBlank { "@${p.authorUsername}" }, style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                        if (p.soundEffectName.isNotBlank() && p.soundEffectName != "None") {
                            Text("SFX: ${p.soundEffectName}", style = MaterialTheme.typography.labelSmall, color = TikTokTeal)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { viewModel.toggleSavedAudio(audioTitle) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (isAudioSaved) "Saved Sound ✓" else "Save Sound")
                    }
                    Button(
                        onClick = {
                            audioSheetPost = null
                            onOpenCreateVideo()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = TikTokPink, contentColor = Color.White),
                    ) {
                        Text("Use this Sound")
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    // Report Dialog with Reason Chips + Details
    reportTargetPost?.let { post ->
        val reasons = listOf("Spam or misleading", "Harassment", "Inappropriate content", "Copyright issue", "Dangerous act")
        var selectedReason by remember { mutableStateOf(reasons.first()) }
        var extraNote by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reportTargetPost = null },
            title = { Text("Report Video", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        reasons.forEach { reason ->
                            FilterChip(
                                selected = selectedReason == reason,
                                onClick = { selectedReason = reason },
                                label = { Text(reason, fontSize = 12.sp) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = extraNote,
                        onValueChange = { extraNote = it.take(200) },
                        label = { Text("Additional details (optional)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val fullReason = if (extraNote.isBlank()) selectedReason else "$selectedReason: $extraNote"
                        viewModel.submitReport("POST", post.id, fullReason)
                        reportTargetPost = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TikTokPink, contentColor = Color.White),
                ) {
                    Text("Submit Report")
                }
            },
            dismissButton = {
                TextButton(onClick = { reportTargetPost = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun BanglaTokVideoPage(
    video: Post,
    isActive: Boolean,
    isMuted: Boolean,
    selectedQuality: String,
    isLiked: Boolean,
    likeDelta: Long,
    isSaved: Boolean,
    saveDelta: Long,
    isReposted: Boolean,
    repostDelta: Long,
    isFollowing: Boolean,
    onToggleMute: () -> Unit,
    onOpenQuality: () -> Unit,
    onLike: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onComment: () -> Unit,
    onSave: () -> Unit,
    onRepost: () -> Unit,
    onShare: () -> Unit,
    onFollow: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAudio: () -> Unit,
    onOpenHashtag: (String) -> Unit,
    resolveVideoUri: suspend (String) -> Uri?,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    var isPaused by remember(video.id) { mutableStateOf(false) }
    var clearDisplayMode by remember(video.id) { mutableStateOf(false) }
    var playbackSpeed by remember(video.id) { mutableFloatStateOf(1f) }
    var tapHeartOffset by remember { mutableStateOf<Offset?>(null) }
    var tapHeartSeq by remember { mutableIntStateOf(0) }
    var expandedCaption by remember(video.id) { mutableStateOf(false) }
    var currentPositionMs by remember(video.id) { mutableLongStateOf(0L) }
    var totalDurationMs by remember(video.id) { mutableLongStateOf(0L) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember(video.id) { mutableFloatStateOf(0f) }
    var activeExoPlayer by remember(video.id) { mutableStateOf<ExoPlayer?>(null) }

    val burstProgress = remember { Animatable(0f) }
    LaunchedEffect(tapHeartSeq) {
        if (tapHeartSeq > 0 && tapHeartOffset != null) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(1f, tween(820, easing = FastOutSlowInEasing))
            tapHeartOffset = null
        }
    }

    val overlayAlpha by animateFloatAsState(
        targetValue = if (clearDisplayMode) 0f else 1f,
        animationSpec = tween(220),
        label = "clear_display_alpha",
    )

    val mediaUrl = video.mediaUrls.firstOrNull().orEmpty()
    val isPlayableVideo = remember(mediaUrl, video.postType) {
        mediaUrl.startsWith("lumora-video://") ||
            (mediaUrl.startsWith("http") && (mediaUrl.endsWith(".mp4") || mediaUrl.endsWith(".webm") || mediaUrl.endsWith(".m3u8") || mediaUrl.contains("/api/videos/"))) ||
            (mediaUrl.startsWith("content://") && (video.postType == "REEL" || video.postType == "VIDEO"))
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

    val discSpin = rememberInfiniteTransition(label = "vinyl_spin")
    val discAngle by discSpin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "vinyl_angle",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(video.id) {
                detectTapGestures(
                    onDoubleTap = { offset ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        tapHeartOffset = offset
                        tapHeartSeq += 1
                        onDoubleTapLike()
                    },
                    onTap = {
                        if (clearDisplayMode) {
                            clearDisplayMode = false
                        } else {
                            isPaused = !isPaused
                        }
                    },
                    onLongPress = { offset ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (offset.x > size.width * 0.72f) {
                            playbackSpeed = if (playbackSpeed >= 2f) 1f else 2f
                        } else {
                            clearDisplayMode = !clearDisplayMode
                        }
                    },
                )
            },
    ) {
        // Video / Visual Media Layer (Full-screen 9:16 edge-to-edge)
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
                LaunchedEffect(exoPlayer) { activeExoPlayer = exoPlayer }
                LaunchedEffect(isActive, isPaused, isMuted, playbackSpeed, exoPlayer) {
                    exoPlayer.playWhenReady = isActive && !isPaused
                    exoPlayer.volume = if (isMuted) 0f else 1f
                    exoPlayer.setPlaybackSpeed(playbackSpeed)
                }
                LaunchedEffect(exoPlayer, isActive, video.trimStartMs, video.trimEndMs) {
                    if (video.trimStartMs > 0L) {
                        exoPlayer.seekTo(video.trimStartMs)
                    }
                    while (isActive) {
                        val dur = exoPlayer.duration.coerceAtLeast(0L)
                        totalDurationMs = dur
                        if (!isScrubbing && dur > 0L) {
                            val pos = exoPlayer.currentPosition.coerceIn(0L, dur)
                            if (video.trimEndMs > video.trimStartMs && pos >= video.trimEndMs) {
                                exoPlayer.seekTo(video.trimStartMs)
                            }
                            currentPositionMs = pos
                            scrubFraction = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                        }
                        delay(160)
                    }
                }
                DisposableEffect(exoPlayer) {
                    onDispose {
                        activeExoPlayer = null
                        exoPlayer.release()
                    }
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
                    LumoraAuroraLoader(size = 64.dp, label = "Loading video…")
                }
            } else {
                BanglaTokRichVerticalPoster(video = video, isPaused = isPaused)
            }
        } else if (mediaUrl.startsWith("data:") || mediaUrl.startsWith("http") || mediaUrl.startsWith("content://")) {
            LumoraMediaSurface(
                mediaUrl = mediaUrl,
                filterName = video.filterName,
                contentDescription = "BanglaTok video by @${video.authorUsername}",
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            BanglaTokRichVerticalPoster(video = video, isPaused = isPaused)
        }

        // Edge-to-edge cinematic legibility scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Black.copy(alpha = 0.50f),
                            0.22f to Color.Transparent,
                            0.62f to Color.Transparent,
                            0.85f to Color.Black.copy(alpha = 0.65f),
                            1.0f to Color.Black.copy(alpha = 0.90f),
                        ),
                    ),
                ),
        )

        // Centered Pause/Play Frosted Badge on Tap
        AnimatedVisibility(
            visible = isPaused,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(150)),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Resume video",
                    tint = Color.White,
                    modifier = Modifier.size(46.dp),
                )
            }
        }

        // Multi-Heart Kinetic Burst Cluster at Exact Double-Tap Point
        tapHeartOffset?.let { pt ->
            val p = burstProgress.value
            val fadeAlpha = if (p < 0.65f) 1f else ((1f - p) / 0.35f).coerceIn(0f, 1f)
            val mainScale = if (p < 0.22f) (0.35f + (p / 0.22f) * 1.0f) else (1.35f - (p - 0.22f) * 0.25f)
            val hearts = listOf(
                Triple(0f, 0f, 102.dp to -10f),
                Triple(-56f, -34f, 46.dp to -24f),
                Triple(62f, -44f, 40.dp to 20f),
                Triple(12f, -82f, 34.dp to 8f),
            )
            hearts.forEachIndexed { idx, (dx, dy, sizeRot) ->
                val (heartDp, rotDeg) = sizeRot
                val halfPx = with(density) { (heartDp / 2f).toPx() }
                val driftY = with(density) { (dy - p * (64f + idx * 24f)).dp.toPx() }
                val driftX = with(density) { (dx * (0.4f + 0.8f * p)).dp.toPx() }
                val tint = if (idx == 2) TikTokTeal else TikTokPink
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = tint.copy(alpha = fadeAlpha),
                    modifier = Modifier
                        .offset { IntOffset((pt.x + driftX - halfPx).roundToInt(), (pt.y + driftY - halfPx).roundToInt()) }
                        .size(heartDp)
                        .rotate(rotDeg)
                        .scale(if (idx == 0) mainScale else (0.55f + 0.65f * p)),
                )
            }
        }

        // Clear Display Mode floating restore chip
        AnimatedVisibility(
            visible = clearDisplayMode,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(140)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 96.dp),
        ) {
            Surface(
                onClick = { clearDisplayMode = false },
                color = Color.Black.copy(alpha = 0.52f),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.border(0.8.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(999.dp)),
            ) {
                Text(
                    text = "Clear Display · Tap to restore",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                )
            }
        }

        // Quick Controls Pill Row below Header (Quality · Speed · Mute)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 56.dp, end = 12.dp)
                .graphicsLayer { alpha = overlayAlpha },
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.45f),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(999.dp))
                    .clickable(onClick = onOpenQuality),
            ) {
                Text(
                    text = selectedQuality.substringBefore(" "),
                    color = TikTokTeal,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                )
            }
            Surface(
                color = if (playbackSpeed > 1f) TikTokPink.copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.45f),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(999.dp))
                    .clickable {
                        playbackSpeed = when (playbackSpeed) {
                            1f -> 1.5f
                            1.5f -> 2f
                            else -> 1f
                        }
                    },
            ) {
                Text(
                    text = if (playbackSpeed == 1.5f) "1.5x" else "${playbackSpeed.toInt()}x",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                )
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                    .clickable(onClick = onToggleMute),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Toggle mute",
                    tint = if (isMuted) TikTokPink else Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        // Bottom-Left TikTok Info Overlay: Badges + @username + Highlighted Caption + Scrolling Sound
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.78f)
                .navigationBarsPadding()
                .padding(start = 14.dp, bottom = 100.dp)
                .graphicsLayer { alpha = overlayAlpha },
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            // Context Badges (Trending / Category / Duet / Stitch / Effect)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (video.trendingPinned) {
                    GlassTagPill("🔥 Trending", TikTokPink)
                }
                if (video.category.isNotBlank()) {
                    GlassTagPill(video.category, TikTokTeal)
                }
                if (video.duetAuthorUsername.isNotBlank()) {
                    GlassTagPill("Duet · @${video.duetAuthorUsername}", AuroraMagenta)
                }
                if (video.stitchAuthorUsername.isNotBlank()) {
                    GlassTagPill("Stitch · @${video.stitchAuthorUsername}", AuroraCyan)
                }
                if (video.videoEffectName.isNotBlank() && video.videoEffectName != "None") {
                    GlassTagPill("✨ ${video.videoEffectName}", Color(0xFFFFD166))
                }
            }

            // Creator @username + Dual-Theme Verified Badge (Dark-media variant)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = onOpenProfile),
            ) {
                Text(
                    text = "@${video.authorUsername}",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                if (video.authorVerified) {
                    Spacer(Modifier.width(5.dp))
                    VerifiedBadge(size = 15.dp, onDarkMedia = true)
                }
            }

            // Caption with highlighted #hashtags and @mentions
            if (video.caption.isNotBlank()) {
                val styledCaption = remember(video.caption) {
                    buildAnnotatedString {
                        val tokens = video.caption.split(" ")
                        tokens.forEachIndexed { i, word ->
                            when {
                                word.startsWith("#") -> withStyle(SpanStyle(color = TikTokTeal, fontWeight = FontWeight.Bold)) {
                                    append(word)
                                }
                                word.startsWith("@") -> withStyle(SpanStyle(color = Color(0xFFFFD166), fontWeight = FontWeight.Bold)) {
                                    append(word)
                                }
                                else -> withStyle(SpanStyle(color = Color.White.copy(alpha = 0.92f))) {
                                    append(word)
                                }
                            }
                            if (i < tokens.lastIndex) append(" ")
                        }
                    }
                }
                Text(
                    text = styledCaption,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = if (expandedCaption) 6 else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable {
                        val firstTag = video.hashtags.firstOrNull()
                        if (expandedCaption && !firstTag.isNullOrBlank()) {
                            onOpenHashtag(firstTag)
                        } else {
                            expandedCaption = !expandedCaption
                        }
                    },
                )
            }

            // Scrolling TikTok Sound Marquee Pill + Animated 3-Bar Equalizer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.Black.copy(alpha = 0.48f))
                    .border(0.7.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(999.dp))
                    .clickable(onClick = onOpenAudio)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                AnimatedSoundEqualizer(isPlaying = isActive && !isPaused)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = buildString {
                        append(video.musicTitle.ifBlank { "Original Sound · ${video.authorUsername}" })
                        if (video.soundEffectName.isNotBlank() && video.soundEffectName != "None") {
                            append(" · SFX: ${video.soundEffectName}")
                        }
                        append("     •     ")
                    },
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    modifier = Modifier
                        .width(172.dp)
                        .basicMarquee(iterations = Int.MAX_VALUE),
                )
            }
        }

        // Right-Side TikTok Action Rail: Avatar+Follow, Like, Comment, Save, Repost, Share, Vinyl Disc
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 10.dp, bottom = 100.dp)
                .graphicsLayer { alpha = overlayAlpha },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(15.dp),
        ) {
            // Creator Avatar with Follow "+" Badge
            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier.padding(bottom = 6.dp),
            ) {
                StoryRingAvatar(
                    avatarData = video.authorAvatar,
                    fallbackInitial = video.authorDisplayName.ifBlank { video.authorUsername },
                    size = 46.dp,
                    ringState = StoryRingState.UNSEEN,
                    onClick = onOpenProfile,
                )
                if (!isFollowing) {
                    Box(
                        modifier = Modifier
                            .offset(y = 8.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(TikTokPink)
                            .border(1.5.dp, Color.White, CircleShape)
                            .testTag("video_quick_follow_${video.id}")
                            .clickable(onClick = onFollow),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Follow creator", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }

            TikTokRailAction(
                type = LumoraIconType.HEART,
                selected = isLiked,
                activeTint = TikTokPink,
                count = formatCompactCount(video.likesCount + likeDelta),
                tag = "feed_like_${video.id}",
                onClick = onLike,
            )
            TikTokRailAction(
                type = LumoraIconType.COMMENT,
                selected = false,
                activeTint = Color.White,
                count = formatCompactCount(video.commentsCount),
                tag = "feed_comment_${video.id}",
                onClick = onComment,
            )
            TikTokRailAction(
                type = LumoraIconType.BOOKMARK,
                selected = isSaved,
                activeTint = Color(0xFFFACC15),
                count = formatCompactCount(video.savesCount + saveDelta),
                tag = "feed_save_${video.id}",
                onClick = onSave,
            )
            TikTokRailAction(
                type = LumoraIconType.REPOST,
                selected = isReposted,
                activeTint = Color(0xFF22C55E),
                count = formatCompactCount(video.repostsCount + repostDelta),
                tag = "feed_repost_${video.id}",
                onClick = onRepost,
            )
            TikTokRailAction(
                type = LumoraIconType.SHARE,
                selected = false,
                activeTint = TikTokTeal,
                count = formatCompactCount(video.sharesCount),
                tag = "feed_share_${video.id}",
                onClick = onShare,
            )

            // Spinning Vinyl Sound Disc
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .rotate(if (isActive && !isPaused) discAngle else 0f)
                    .clip(CircleShape)
                    .background(
                        Brush.sweepGradient(listOf(Color(0xFF18181B), Color(0xFF3F3F46), Color(0xFF09090B), Color(0xFF27272A))),
                    )
                    .border(2.dp, AuroraBrush, CircleShape)
                    .clickable(onClick = onOpenAudio),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(TikTokPink)
                        .border(2.dp, Color.Black, CircleShape),
                )
            }
        }

        // Thin Progress Bar / Scrubber at Bottom (just above Bottom Nav)
        if (totalDurationMs > 0L) {
            Slider(
                value = scrubFraction,
                onValueChange = {
                    isScrubbing = true
                    scrubFraction = it
                },
                onValueChangeFinished = {
                    val target = (scrubFraction * totalDurationMs).toLong().coerceIn(0L, totalDurationMs)
                    activeExoPlayer?.seekTo(target)
                    currentPositionMs = target
                    isScrubbing = false
                },
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = TikTokPink,
                    inactiveTrackColor = Color.White.copy(alpha = 0.24f),
                ),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 82.dp)
                    .height(18.dp),
            )
        } else {
            // Animated ambient progress bar for poster/showcase vertical videos
            val barTransition = rememberInfiniteTransition(label = "ambient_bar")
            val ambientProgress by barTransition.animateFloat(
                initialValue = 0.05f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
                label = "ambient_progress",
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 86.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.16f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(if (isPaused) 0.4f else ambientProgress)
                        .height(2.5.dp)
                        .background(Brush.horizontalGradient(listOf(TikTokTeal, TikTokPink))),
                )
            }
        }
    }
}

@Composable
private fun BanglaTokRichVerticalPoster(video: Post, isPaused: Boolean) {
    val pulse = rememberInfiniteTransition(label = "poster_glow")
    val glowScale by pulse.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "poster_scale",
    )
    val palette = remember(video.id, video.category) {
        when (video.category) {
            "Music" -> listOf(Color(0xFF0A0D24), Color(0xFF3B0764), Color(0xFF831843))
            "Comedy" -> listOf(Color(0xFF140F2D), Color(0xFF0E7490), Color(0xFF1E1B4B))
            "Dance" -> listOf(Color(0xFF1A0622), Color(0xFFBE185D), Color(0xFF0F172A))
            "Tech" -> listOf(Color(0xFF020617), Color(0xFF0369A1), Color(0xFF0F172A))
            "Food" -> listOf(Color(0xFF1F0C08), Color(0xFFB45309), Color(0xFF18181B))
            else -> listOf(Color(0xFF040B1A), Color(0xFF003BCE), Color(0xFF28052E))
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(palette)),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle animated equalizer visual center
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(if (isPaused) 1f else glowScale)
                .padding(horizontal = 32.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.4.dp, AuroraBrush, RoundedCornerShape(26.dp)),
                contentAlignment = Alignment.Center,
            ) {
                LumoraLogoMark(size = 64.dp, onDarkSurface = true)
            }
            Spacer(Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = TikTokTeal, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${video.category.uppercase()} · ${formatCompactCount(video.viewsCount)} VIEWS",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                )
            }
        }
    }
}

@Composable
private fun AnimatedSoundEqualizer(isPlaying: Boolean) {
    val infinite = rememberInfiniteTransition(label = "sound_eq")
    val b1 by infinite.animateFloat(
        initialValue = 0.28f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eq1",
    )
    val b2 by infinite.animateFloat(
        initialValue = 0.95f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(340, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eq2",
    )
    val b3 by infinite.animateFloat(
        initialValue = 0.40f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(tween(480, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eq3",
    )
    val heights = if (isPlaying) listOf(b1, b2, b3) else listOf(0.45f, 0.72f, 0.38f)
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.height(13.dp),
    ) {
        heights.forEachIndexed { idx, frac ->
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height((13.dp * frac).coerceAtLeast(3.dp))
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (idx == 1) TikTokPink else TikTokTeal),
            )
        }
    }
}

@Composable
private fun TikTokRailAction(
    type: LumoraIconType,
    selected: Boolean,
    activeTint: Color,
    count: String,
    tag: String,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "rail_scale_$tag",
    )
    val sparkle = remember { Animatable(0f) }
    LaunchedEffect(selected) {
        if (selected) {
            sparkle.snapTo(0f)
            sparkle.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
    }

    val repostSpin by animateFloatAsState(
        targetValue = if (type == LumoraIconType.REPOST && selected) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "rail_spin_$tag",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .testTag(tag)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center,
        ) {
            // Subtle dark ambient halo so filled white SF-Symbol icons stay razor-sharp over bright scenes
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.34f), Color.Transparent),
                        ),
                    ),
            )
            if (selected && sparkle.value in 0.02f..0.98f) {
                val p = sparkle.value
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val rOuter = size.minDimension * (0.28f + 0.38f * p)
                    val dotAlpha = (1f - p).coerceIn(0f, 1f)
                    for (i in 0 until 6) {
                        val rad = Math.toRadians(i * 60.0 + 18.0)
                        val px = cx + (rOuter * kotlin.math.cos(rad)).toFloat()
                        val py = cy + (rOuter * kotlin.math.sin(rad)).toFloat()
                        drawCircle(
                            color = (if (i % 2 == 0) activeTint else TikTokTeal).copy(alpha = dotAlpha),
                            radius = 2.4.dp.toPx() * (1f - p * 0.45f),
                            center = Offset(px, py),
                        )
                    }
                }
            }
            LumoraDualToneIcon(
                type = type,
                contentDescription = count,
                size = 31.dp,
                selected = selected,
                activeTint = activeTint,
                inactiveTint = Color.White,
                filledStyle = true,
                modifier = Modifier
                    .scale(scale)
                    .graphicsLayer { rotationZ = repostSpin },
            )
        }
        Spacer(Modifier.height(1.dp))
        AnimatedContent(
            targetState = count,
            transitionSpec = {
                (slideInVertically(tween(180)) { -it / 2 } + fadeIn(tween(180))) togetherWith
                    (slideOutVertically(tween(160)) { it / 2 } + fadeOut(tween(140)))
            },
            label = "rail_count_$tag",
        ) { animatedCount ->
            Text(
                text = animatedCount,
                color = Color.White,
                style = TabularCounterStyle.copy(fontSize = 12.sp),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun GlassTagPill(label: String, accent: Color) {
    Surface(
        color = Color.Black.copy(alpha = 0.48f),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.border(0.8.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(8.dp)),
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun ShareCircleAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(72.dp)
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = if (enabled) 0.14f else 0.06f))
                .border(1.dp, tint.copy(alpha = if (enabled) 0.4f else 0.15f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) tint else tint.copy(alpha = 0.35f),
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 0.9f else 0.45f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun BanglaTokFeedSkeleton() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        LumoraAuroraLoader(size = 76.dp, label = "Loading BanglaTok For You…")
    }
}

@Composable
private fun BanglaTokEmptyTabState(
    filter: FeedFilter,
    onDiscover: () -> Unit,
    onCreate: () -> Unit,
    onSwitchForYou: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        LumoraLogoMark(size = 64.dp, onDarkSurface = true)
        Spacer(Modifier.height(18.dp))
        Text(
            text = when (filter) {
                FeedFilter.FOLLOWING -> "No videos from followed creators yet"
                FeedFilter.FRIENDS -> "No Friends videos yet"
                FeedFilter.FOR_YOU -> "Be the first to post on BanglaTok!"
            },
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = when (filter) {
                FeedFilter.FOLLOWING -> "Follow creators in Discover or For You to build your personal feed."
                FeedFilter.FRIENDS -> "Friends are people you follow who follow you back."
                FeedFilter.FOR_YOU -> "Upload or record a 9:16 video to launch the feed."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.68f),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = if (filter == FeedFilter.FOR_YOU) onCreate else onDiscover,
                colors = ButtonDefaults.buttonColors(containerColor = TikTokPink, contentColor = Color.White),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Text(if (filter == FeedFilter.FOR_YOU) "Create Video" else "Explore Creators", fontWeight = FontWeight.Bold)
            }
            if (filter != FeedFilter.FOR_YOU) {
                OutlinedButton(
                    onClick = onSwitchForYou,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                ) {
                    Text("Go to For You")
                }
            }
        }
    }
}
