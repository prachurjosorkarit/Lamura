package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BanglaTokShowcaseData
import com.example.data.model.Post
import com.example.data.model.PublicProfile
import com.example.data.model.UiState
import com.example.ui.components.AdminBadge
import com.example.ui.components.InstagramFollowButton
import com.example.ui.components.LumoraDualToneIcon
import com.example.ui.components.LumoraIconType
import com.example.ui.components.LumoraLogoMark
import com.example.ui.components.LumoraMediaSurface
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.TabularCounterStyle
import com.example.ui.theme.TikTokHotPink
import androidx.compose.runtime.rememberCoroutineScope
import com.example.ui.components.BanglaTokPullToRefresh
import com.example.util.PresenceUtils
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class DiscoverSearchTab(val label: String) {
    VIDEOS("Videos"),
    CREATORS("Creators"),
    SOUNDS("Sounds"),
    HASHTAGS("Hashtags"),
}

private data class DiscoverSpotlightSlide(
    val badge: String,
    val title: String,
    val subtitle: String,
    val actionLabel: String,
    val mediaUrl: String,
    val filterName: String,
    val videoId: String?,
    val actionTag: String,
    val creatorAvatar: String,
    val creatorHandle: String,
    val creatorVerified: Boolean,
    val viewsCount: Long,
    val accentGradient: List<Color>,
)

@Composable
fun ExploreScreen(
    viewModel: LumoraViewModel,
    initialQuery: String = "",
    onOpenProfile: (String) -> Unit,
    onOpenVideo: (String) -> Unit,
    onOpenChannelsHub: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    val feedState by viewModel.feedPostsState.collectAsStateWithLifecycle()
    val profiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val settings by viewModel.privateSettings.collectAsStateWithLifecycle()
    val following by viewModel.following.collectAsStateWithLifecycle()
    val platformConfig by viewModel.platformConfig.collectAsStateWithLifecycle()
    val savedAudioTitles by viewModel.savedAudioTitles.collectAsStateWithLifecycle()

    val realPosts = (feedState as? UiState.Success)?.data.orEmpty().filter { it.visibility != "ARCHIVED" && it.visibility != "PRIVATE" }
    val allVideos = remember(realPosts) {
        val merged = (realPosts + BanglaTokShowcaseData.demoVideos).distinctBy { it.id }
        merged.sortedWith(
            compareByDescending<Post> { it.trendingPinned }
                .thenByDescending { it.viewsCount + it.likesCount * 3 },
        )
    }
    val allCreators = remember(profiles) {
        (profiles.filter { !it.suspended } + BanglaTokShowcaseData.demoCreators)
            .distinctBy { it.userId }
            .sortedByDescending { it.followersCount }
    }
    val followingIds = remember(following) { following.map { it.targetId }.toSet() }
    val recentSearches = settings?.recentSearches.orEmpty()

    val scope = rememberCoroutineScope()
    var rawQuery by remember(initialQuery) { mutableStateOf(initialQuery) }
    var debouncedQuery by remember(initialQuery) { mutableStateOf(initialQuery) }
    var activeSearchTab by remember { mutableStateOf(DiscoverSearchTab.VIDEOS) }
    var selectedCategory by remember { mutableStateOf("All") }
    var isRefreshing by remember { mutableStateOf(false) }

    // Debounced search (250ms)
    LaunchedEffect(rawQuery) {
        delay(250L)
        debouncedQuery = rawQuery.trim()
    }

    val categories = remember(platformConfig.managedCategories) {
        listOf("All") + platformConfig.managedCategories.ifEmpty {
            listOf("Entertainment", "Music", "Comedy", "Dance", "Vlog", "Food", "Tech", "Sports", "Education", "Gaming")
        }
    }

    val trendingHashtags = remember(allVideos) {
        val counts = allVideos.flatMap { it.hashtags }
            .map { it.lowercase() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
        if (counts.isNotEmpty()) counts.take(12)
        else listOf("banglatok" to 42, "dhaka" to 28, "music" to 19, "comedy" to 15, "foodiebd" to 12)
    }

    val allSounds = remember(allVideos) {
        val fromPosts = allVideos
            .filter { it.musicTitle.isNotBlank() }
            .groupBy { it.musicTitle }
            .map { (title, list) ->
                Triple(title, list.first().musicArtist.ifBlank { list.first().authorUsername }, "${list.size} videos")
            }
        (fromPosts + BanglaTokShowcaseData.trendingSounds).distinctBy { it.first.lowercase() }
    }

    val filteredVideos = remember(allVideos, debouncedQuery, selectedCategory) {
        val q = debouncedQuery.removePrefix("#").removePrefix("@")
        allVideos.filter { post ->
            val matchesQuery = q.isBlank() ||
                post.caption.contains(q, ignoreCase = true) ||
                post.authorUsername.contains(q, ignoreCase = true) ||
                post.authorDisplayName.contains(q, ignoreCase = true) ||
                post.musicTitle.contains(q, ignoreCase = true) ||
                post.category.contains(q, ignoreCase = true) ||
                post.hashtags.any { it.contains(q, ignoreCase = true) }
            val matchesCat = selectedCategory == "All" ||
                post.category.equals(selectedCategory, ignoreCase = true) ||
                post.hashtags.any { it.equals(selectedCategory, ignoreCase = true) } ||
                post.caption.contains(selectedCategory, ignoreCase = true)
            matchesQuery && matchesCat
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        // 1. Top Discover Header & Debounced Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LumoraLogoMark(size = 34.dp, animated = true, glowing = true)
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (ext.isDark) 0.78f else 0.92f),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (rawQuery.isNotBlank()) Color(0xFF3987FF).copy(alpha = 0.55f) else ext.hairlineBorder,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                ) {
                    LumoraDualToneIcon(
                        type = LumoraIconType.SEARCH,
                        contentDescription = "Search",
                        size = 20.dp,
                        selected = false,
                        tint = ext.secondaryText,
                        inactiveTint = ext.secondaryText,
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (rawQuery.isEmpty()) {
                            Text(
                                text = "Search videos, creators, sounds, #tags…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = rawQuery,
                            onValueChange = { rawQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onBackground),
                            cursorBrush = SolidColor(TikTokHotPink),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("explore_search_input"),
                        )
                    }
                    if (rawQuery.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear search",
                            tint = ext.secondaryText,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { rawQuery = "" },
                        )
                    }
                }
            }
            if (rawQuery.isNotBlank()) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = TikTokHotPink,
                    modifier = Modifier
                        .clickable { rawQuery = "" }
                        .padding(vertical = 6.dp),
                )
            }
        }

        if (debouncedQuery.isBlank()) {
            // ==================== DISCOVER HOME (PRE-SEARCH) ====================
            BanglaTokPullToRefresh(
                isRefreshing = isRefreshing,
                onRefresh = {
                    scope.launch {
                        isRefreshing = true
                        delay(650L)
                        isRefreshing = false
                        viewModel.showToast("Discover refreshed")
                    }
                },
                modifier = Modifier.weight(1f),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // 1. Auto-Sliding Cinematic Video Spotlight Banner Carousel
                    item(key = "promo_banners") {
                        val spotlightSlides = remember(
                            allVideos,
                            platformConfig.broadcastBannerEnabled,
                            platformConfig.broadcastBannerText,
                            platformConfig.bannerActionTag,
                        ) {
                            buildList {
                                val topTrending = allVideos.take(4)
                                if (platformConfig.broadcastBannerEnabled && platformConfig.broadcastBannerText.isNotBlank()) {
                                    val backdrop = topTrending.firstOrNull()
                                    add(
                                        DiscoverSpotlightSlide(
                                            badge = "OFFICIAL SPOTLIGHT",
                                            title = platformConfig.broadcastBannerText,
                                            subtitle = "BanglaTok Featured Announcement",
                                            actionLabel = "Explore ${platformConfig.bannerActionTag.ifBlank { "#BanglaTok" }}",
                                            mediaUrl = backdrop?.videoCoverData?.ifBlank { backdrop.mediaUrls.firstOrNull().orEmpty() }.orEmpty(),
                                            filterName = backdrop?.filterName.orEmpty(),
                                            videoId = null,
                                            actionTag = platformConfig.bannerActionTag.ifBlank { "#BanglaTok" },
                                            creatorAvatar = backdrop?.authorAvatar.orEmpty(),
                                            creatorHandle = "banglatok",
                                            creatorVerified = true,
                                            viewsCount = backdrop?.viewsCount ?: 0L,
                                            accentGradient = listOf(Color(0xFFA855F7), Color(0xFF3987FF)),
                                        ),
                                    )
                                }
                                topTrending.take(3).forEachIndexed { idx, post ->
                                    val media = post.videoCoverData.ifBlank { post.mediaUrls.firstOrNull().orEmpty().ifBlank { post.id } }
                                    val tag = post.hashtags.firstOrNull()?.let { "#$it" } ?: "#BanglaTok"
                                    val badgeLabel = when (idx) {
                                        0 -> "#1 VIDEO SPOTLIGHT"
                                        1 -> "TRENDING NOW"
                                        else -> "FEATURED CREATOR"
                                    }
                                    val palette = when (idx) {
                                        0 -> listOf(Color(0xFFA855F7), Color(0xFF3987FF))
                                        1 -> listOf(TikTokHotPink, Color(0xFFA855F7))
                                        else -> listOf(Color(0xFF3987FF), AuroraCyan)
                                    }
                                    add(
                                        DiscoverSpotlightSlide(
                                            badge = badgeLabel,
                                            title = post.caption.ifBlank { "Watch Trending Video on BanglaTok" },
                                            subtitle = post.musicTitle.ifBlank { "Original Sound · @${post.authorUsername}" },
                                            actionLabel = "Watch Now",
                                            mediaUrl = media,
                                            filterName = post.filterName,
                                            videoId = post.id,
                                            actionTag = tag,
                                            creatorAvatar = post.authorAvatar,
                                            creatorHandle = post.authorUsername,
                                            creatorVerified = post.authorVerified,
                                            viewsCount = post.viewsCount,
                                            accentGradient = palette,
                                        ),
                                    )
                                }
                                if (isEmpty()) {
                                    add(
                                        DiscoverSpotlightSlide(
                                            badge = "BANGLATOK SPOTLIGHT",
                                            title = "Discover & Create Trending Videos in Bangladesh",
                                            subtitle = "Upload your first clip to appear in Spotlight",
                                            actionLabel = "Explore #BanglaTok",
                                            mediaUrl = "",
                                            filterName = "",
                                            videoId = null,
                                            actionTag = "#BanglaTok",
                                            creatorAvatar = "",
                                            creatorHandle = "banglatok",
                                            creatorVerified = true,
                                            viewsCount = 0L,
                                            accentGradient = listOf(Color(0xFFA855F7), Color(0xFF3987FF)),
                                        ),
                                    )
                                }
                            }
                        }

                        val pagerState = rememberPagerState(pageCount = { spotlightSlides.size })
                        LaunchedEffect(spotlightSlides.size) {
                            if (spotlightSlides.size > 1) {
                                while (true) {
                                    delay(4500L)
                                    val nextPage = (pagerState.currentPage + 1) % spotlightSlides.size
                                    pagerState.animateScrollToPage(nextPage)
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            HorizontalPager(
                                state = pagerState,
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                pageSpacing = 12.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("discover_hero_carousel"),
                            ) { page ->
                                val slide = spotlightSlides[page]
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(208.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(Brush.linearGradient(slide.accentGradient))
                                        .border(
                                            width = 1.1.dp,
                                            brush = Brush.linearGradient(
                                                listOf(
                                                    Color.White.copy(alpha = 0.34f),
                                                    slide.accentGradient.first().copy(alpha = 0.55f),
                                                    slide.accentGradient.last().copy(alpha = 0.45f),
                                                ),
                                            ),
                                            shape = RoundedCornerShape(24.dp),
                                        )
                                        .clickable {
                                            if (slide.videoId != null) {
                                                onOpenVideo(slide.videoId)
                                            } else {
                                                rawQuery = slide.actionTag
                                                viewModel.recordRecentSearch(slide.actionTag)
                                            }
                                        },
                                ) {
                                    // Full-bleed video cover backdrop
                                    if (slide.mediaUrl.isNotBlank()) {
                                        LumoraMediaSurface(
                                            mediaUrl = slide.mediaUrl,
                                            filterName = slide.filterName,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                    // Rich cinematic dark readability scrim
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    0.0f to Color.Black.copy(alpha = 0.38f),
                                                    0.42f to Color.Black.copy(alpha = 0.18f),
                                                    0.74f to Color.Black.copy(alpha = 0.68f),
                                                    1.0f to Color(0xEE080811),
                                                ),
                                            ),
                                    )

                                    // Top Row: Spotlight Glass Badge + View Count Pill
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.TopCenter)
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(
                                            color = Color.Black.copy(alpha = 0.54f),
                                            shape = RoundedCornerShape(999.dp),
                                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.28f)),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Icon(
                                                    imageVector = if (slide.videoId != null) Icons.Filled.LocalFireDepartment else Icons.Filled.Campaign,
                                                    contentDescription = null,
                                                    tint = if (slide.videoId != null) TikTokHotPink else Color(0xFF3987FF),
                                                    modifier = Modifier.size(13.dp),
                                                )
                                                Spacer(Modifier.width(5.dp))
                                                Text(
                                                    text = slide.badge,
                                                    color = Color.White,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    letterSpacing = 0.6.sp,
                                                )
                                            }
                                        }

                                        if (slide.viewsCount > 0L) {
                                            Surface(
                                                color = Color.Black.copy(alpha = 0.52f),
                                                shape = RoundedCornerShape(999.dp),
                                                border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.2f)),
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.PlayArrow,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(13.dp),
                                                    )
                                                    Spacer(Modifier.width(3.dp))
                                                    Text(
                                                        text = formatCompactCount(slide.viewsCount),
                                                        color = Color.White,
                                                        style = TabularCounterStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Center Glass Play Button on Video Slides
                                    if (slide.videoId != null) {
                                        Surface(
                                            color = Color.Black.copy(alpha = 0.44f),
                                            shape = CircleShape,
                                            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.52f)),
                                            modifier = Modifier
                                                .align(Alignment.Center)
                                                .size(50.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.PlayArrow,
                                                    contentDescription = "Play spotlight video",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(28.dp),
                                                )
                                            }
                                        }
                                    }

                                    // Bottom Metadata Row: Headline + Creator Info + Action Pill
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.BottomStart)
                                            .padding(horizontal = 15.dp, vertical = 13.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp),
                                    ) {
                                        Text(
                                            text = slide.title,
                                            color = Color.White,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                StoryRingAvatar(
                                                    avatarData = slide.creatorAvatar,
                                                    fallbackInitial = slide.creatorHandle,
                                                    size = 24.dp,
                                                    ringState = StoryRingState.NONE,
                                                )
                                                Spacer(Modifier.width(7.dp))
                                                Text(
                                                    text = "@${slide.creatorHandle}",
                                                    color = Color.White.copy(alpha = 0.94f),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                if (slide.creatorVerified) {
                                                    Spacer(Modifier.width(4.dp))
                                                    VerifiedBadge(size = 13.dp, onDarkMedia = true)
                                                }
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Surface(
                                                color = Color.White.copy(alpha = 0.18f),
                                                shape = RoundedCornerShape(999.dp),
                                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.34f)),
                                            ) {
                                                Text(
                                                    text = "${slide.actionLabel} →",
                                                    color = Color.White,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // iOS Animated Pill Dots
                            if (spotlightSlides.size > 1) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    repeat(spotlightSlides.size) { index ->
                                        val active = pagerState.currentPage == index
                                        val dotWidth by animateDpAsState(
                                            targetValue = if (active) 24.dp else 6.dp,
                                            label = "discover_dot_width_$index",
                                        )
                                        Box(
                                            modifier = Modifier
                                                .height(6.dp)
                                                .width(dotWidth)
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(
                                                    if (active) Brush.horizontalGradient(listOf(Color(0xFFA855F7), Color(0xFF3987FF)))
                                                    else Brush.horizontalGradient(
                                                        listOf(
                                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f),
                                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f),
                                                        ),
                                                    ),
                                                ),
                                        )
                                    }
                                }
                            }
                        }
                    }

                // Recent Searches
                if (recentSearches.isNotEmpty()) {
                    item(key = "recent_searches") {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Recent Searches", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                TextButton(onClick = { viewModel.clearRecentSearches() }) {
                                    Text("Clear", color = TikTokHotPink, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(recentSearches) { item ->
                                    Surface(
                                        onClick = { rawQuery = item },
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    ) {
                                        Text(item, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Trending Hashtags Row
                item(key = "trending_hashtags") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = TikTokHotPink, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Trending Hashtags", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(trendingHashtags) { (tag, count) ->
                                Surface(
                                    onClick = {
                                        rawQuery = "#$tag"
                                        viewModel.recordRecentSearch("#$tag")
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = TikTokHotPink.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, TikTokHotPink.copy(alpha = 0.3f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text("#$tag", color = TikTokHotPink, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.width(6.dp))
                                        Text("${count}x", color = ext.secondaryText, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Popular Creators Row with Follow Buttons
                item(key = "popular_creators") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Popular Creators", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                            Text(
                                text = "Channels →",
                                style = MaterialTheme.typography.labelMedium,
                                color = AuroraCyan,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable(onClick = onOpenChannelsHub),
                            )
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(allCreators.take(10), key = { it.userId }) { creator ->
                                val isFollowing = creator.userId in followingIds
                                val isSelf = creator.userId == viewModel.currentUserId
                                Surface(
                                    onClick = { onOpenProfile(creator.userId) },
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
                                    modifier = Modifier.width(138.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        StoryRingAvatar(
                                            avatarData = creator.avatarData,
                                            fallbackInitial = creator.displayName.ifBlank { creator.username },
                                            size = 54.dp,
                                            ringState = if (creator.verified) StoryRingState.UNSEEN else StoryRingState.NONE,
                                            showOnlineDot = PresenceUtils.isProfileOnline(creator),
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = creator.displayName.ifBlank { creator.username },
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (creator.verified) {
                                                Spacer(Modifier.width(3.dp))
                                                VerifiedBadge(size = 13.dp)
                                            }
                                        }
                                        Text(
                                            text = "${formatCompactCount(creator.followersCount)} followers",
                                            style = TabularCounterStyle.copy(fontSize = 11.sp),
                                            color = ext.secondaryText,
                                            maxLines = 1,
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        if (!isSelf) {
                                            InstagramFollowButton(
                                                isFollowing = isFollowing,
                                                username = creator.username,
                                                compact = true,
                                                onFollowClick = {
                                                    if (BanglaTokShowcaseData.isDemoId(creator.userId)) {
                                                        viewModel.showToast("Following @${creator.username}")
                                                    } else {
                                                        viewModel.toggleFollow(creator)
                                                    }
                                                },
                                                onUnfollowClick = {
                                                    if (!BanglaTokShowcaseData.isDemoId(creator.userId)) {
                                                        viewModel.toggleFollow(creator)
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Admin-Managed Category Chips
                item(key = "categories_row") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(categories) { cat ->
                            val active = selectedCategory == cat
                            Surface(
                                onClick = { selectedCategory = cat },
                                shape = RoundedCornerShape(999.dp),
                                color = if (active) TikTokHotPink else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, if (active) TikTokHotPink else Color.Transparent),
                            ) {
                                Text(
                                    text = cat,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }

                // 5. Trending 9:16 Video Grid (2 columns, rounded corners, view counts, 🔥 TRENDING badge)
                item(key = "trending_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (selectedCategory == "All") "Trending Videos" else "$selectedCategory Videos",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "${filteredVideos.size} clips",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryText,
                        )
                    }
                }

                if (feedState is UiState.Loading && realPosts.isEmpty()) {
                    items(2, key = { "shimmer_row_$it" }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            DiscoverVideoShimmerCard916(modifier = Modifier.weight(1f))
                            DiscoverVideoShimmerCard916(modifier = Modifier.weight(1f))
                        }
                    }
                } else if (filteredVideos.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("No videos in $selectedCategory yet.", color = ext.secondaryText)
                        }
                    }
                } else {
                    // #1 Featured Trending Video Hero Card
                    val topVideo = filteredVideos.first()
                    item(key = "hero_trending_${topVideo.id}") {
                        DiscoverFeaturedNumberOneCard(
                            post = topVideo,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            onClick = { onOpenVideo(topVideo.id) },
                        )
                    }

                    val remainingVideos = filteredVideos.drop(1)
                    val rows = remainingVideos.chunked(2)
                    items(rows.size) { rowIndex ->
                        val rowItems = rows[rowIndex]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowItems.forEach { post ->
                                DiscoverVideoCard916(
                                    post = post,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onOpenVideo(post.id) },
                                )
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
            }
        } else {
            // ==================== ACTIVE DEBOUNCED SEARCH RESULTS ====================
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(DiscoverSearchTab.entries) { tab ->
                    val active = activeSearchTab == tab
                    Surface(
                        onClick = {
                            activeSearchTab = tab
                            viewModel.recordRecentSearch(debouncedQuery)
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = if (active) TikTokHotPink else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    ) {
                        Text(
                            text = tab.label,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }
            HorizontalDivider(color = ext.hairlineBorder)

            val qClean = debouncedQuery.removePrefix("#").removePrefix("@")

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (activeSearchTab) {
                    DiscoverSearchTab.VIDEOS -> {
                        if (filteredVideos.isEmpty()) {
                            item { Text("No videos matched \"$debouncedQuery\"", color = ext.secondaryText) }
                        } else {
                            val rows = filteredVideos.chunked(2)
                            items(rows.size) { rowIndex ->
                                val rowItems = rows[rowIndex]
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    rowItems.forEach { post ->
                                        DiscoverVideoCard916(
                                            post = post,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                viewModel.recordRecentSearch(debouncedQuery)
                                                onOpenVideo(post.id)
                                            },
                                        )
                                    }
                                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    DiscoverSearchTab.CREATORS -> {
                        val matched = allCreators.filter {
                            it.username.contains(qClean, ignoreCase = true) ||
                                it.displayName.contains(qClean, ignoreCase = true) ||
                                it.bio.contains(qClean, ignoreCase = true)
                        }
                        if (matched.isEmpty()) {
                            item { Text("No creators matched \"$debouncedQuery\"", color = ext.secondaryText) }
                        } else {
                            items(matched, key = { it.userId }) { profile ->
                                val isFollowing = profile.userId in followingIds
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.recordRecentSearch(profile.username)
                                            onOpenProfile(profile.userId)
                                        },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    StoryRingAvatar(
                                        avatarData = profile.avatarData,
                                        fallbackInitial = profile.username,
                                        size = 48.dp,
                                        ringState = StoryRingState.NONE,
                                        showOnlineDot = profile.onlineStatus,
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(profile.displayName.ifBlank { profile.username }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            if (profile.verified) {
                                                Spacer(Modifier.width(4.dp))
                                                VerifiedBadge(size = 14.dp)
                                            }
                                            if (viewModel.isKnownAdmin(profile.userId)) {
                                                Spacer(Modifier.width(4.dp))
                                                AdminBadge(size = 14.dp)
                                            }
                                        }
                                        Text(
                                            "@${profile.username} · ${formatCompactCount(profile.followersCount)} followers",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.secondaryText,
                                        )
                                    }
                                    if (profile.userId != viewModel.currentUserId) {
                                        Button(
                                            onClick = {
                                                if (BanglaTokShowcaseData.isDemoId(profile.userId)) {
                                                    viewModel.showToast("Following @${profile.username}")
                                                } else {
                                                    viewModel.toggleFollow(profile)
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isFollowing) MaterialTheme.colorScheme.surfaceVariant else TikTokHotPink,
                                                contentColor = if (isFollowing) MaterialTheme.colorScheme.onSurface else Color.White,
                                            ),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                            modifier = Modifier.height(34.dp),
                                        ) {
                                            Text(if (isFollowing) "Following" else "Follow", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    DiscoverSearchTab.SOUNDS -> {
                        val matchedSounds = allSounds.filter { (title, artist, _) ->
                            title.contains(qClean, ignoreCase = true) || artist.contains(qClean, ignoreCase = true)
                        }
                        if (matchedSounds.isEmpty()) {
                            item { Text("No sounds matched \"$debouncedQuery\"", color = ext.secondaryText) }
                        } else {
                            items(matchedSounds) { (title, artist, usage) ->
                                val saved = title in savedAudioTitles
                                Surface(
                                    onClick = { viewModel.toggleSavedAudio(title) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Brush.linearGradient(listOf(TikTokHotPink, AuroraCyan))),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(Icons.Filled.MusicNote, contentDescription = null, tint = Color.White)
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text("$artist · $usage", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                                        }
                                        Text(
                                            text = if (saved) "Saved" else "Save",
                                            color = if (saved) AuroraCyan else TikTokHotPink,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    DiscoverSearchTab.HASHTAGS -> {
                        val matchedTags = trendingHashtags.filter { it.first.contains(qClean, ignoreCase = true) }
                        if (matchedTags.isEmpty()) {
                            item { Text("No hashtags matched \"$debouncedQuery\"", color = ext.secondaryText) }
                        } else {
                            items(matchedTags) { (tag, count) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            rawQuery = "#$tag"
                                            activeSearchTab = DiscoverSearchTab.VIDEOS
                                        }
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(TikTokHotPink.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Filled.Tag, contentDescription = null, tint = TikTokHotPink, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("#$tag", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("$count trending videos", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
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

@Composable
private fun DiscoverVideoCard916(
    post: Post,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .aspectRatio(9f / 16f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF10131C))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        LumoraMediaSurface(
            mediaUrl = post.videoCoverData.ifBlank { post.mediaUrls.firstOrNull().orEmpty().ifBlank { post.id } },
            filterName = post.filterName,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.25f), Color.Transparent, Color.Black.copy(alpha = 0.82f)),
                    ),
                ),
        )

        if (post.trendingPinned) {
            Surface(
                color = TikTokHotPink,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
            ) {
                Text(
                    text = "🔥 TRENDING",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        } else if (post.category.isNotBlank()) {
            Surface(
                color = Color.Black.copy(alpha = 0.58f),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
            ) {
                Text(
                    text = post.category,
                    color = AuroraCyan,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = post.caption.ifBlank { "@${post.authorUsername}" },
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "@${post.authorUsername}",
                    color = Color.White.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Text(
                        text = formatCompactCount(post.viewsCount),
                        color = Color.White,
                        style = TabularCounterStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscoverFeaturedNumberOneCard(
    post: Post,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(220.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF0E111A))
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(listOf(TikTokHotPink.copy(alpha = 0.72f), AuroraCyan.copy(alpha = 0.65f))),
                shape = RoundedCornerShape(22.dp),
            )
            .clickable(onClick = onClick)
            .testTag("discover_featured_number_one"),
    ) {
        LumoraMediaSurface(
            mediaUrl = post.videoCoverData.ifBlank { post.mediaUrls.firstOrNull().orEmpty().ifBlank { post.id } },
            filterName = post.filterName,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.30f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.88f),
                        ),
                    ),
                ),
        )

        // Top-left #1 Trending in BD Pill
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = TikTokHotPink,
                shape = RoundedCornerShape(999.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "#1 TRENDING IN BD",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                    )
                }
            }
        }

        // Top-right play pill
        Surface(
            color = Color.Black.copy(alpha = 0.56f),
            shape = CircleShape,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .size(36.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Play featured video",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        // Bottom metadata
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = post.caption.ifBlank { "Featured Trending Reel" },
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = "@${post.authorUsername}",
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (post.authorVerified) {
                        VerifiedBadge(size = 13.dp, onDarkMedia = true)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "${formatCompactCount(post.viewsCount)} views",
                        color = Color.White,
                        style = TabularCounterStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscoverVideoShimmerCard916(modifier: Modifier = Modifier) {
    val ext = LocalLumoraColors.current
    val transition = rememberInfiniteTransition(label = "discover_shimmer")
    val shimmerX by transition.animateFloat(
        initialValue = -320f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_translate",
    )
    val baseColor = if (ext.isDark) Color(0xFF1A1D26) else Color(0xFFE7E9EF)
    val highlightColor = if (ext.isDark) Color(0xFF2B3040) else Color(0xFFF6F7FA)
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(baseColor, highlightColor, baseColor),
        start = Offset(shimmerX - 240f, 0f),
        end = Offset(shimmerX + 240f, 360f),
    )

    Box(
        modifier = modifier
            .aspectRatio(9f / 16f)
            .clip(RoundedCornerShape(16.dp))
            .background(shimmerBrush)
            .border(0.8.dp, ext.hairlineBorder, RoundedCornerShape(16.dp)),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = if (ext.isDark) 0.14f else 0.55f)),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.45f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = if (ext.isDark) 0.10f else 0.45f)),
            )
        }
    }
}
