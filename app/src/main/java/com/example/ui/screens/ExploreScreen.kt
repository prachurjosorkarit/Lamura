package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Post
import com.example.data.model.UiState
import com.example.ui.components.AdminBadge
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LumoraMediaSurface
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.viewmodel.LumoraViewModel

enum class SearchTab(val label: String) {
    TOP("Top"),
    ACCOUNTS("Accounts"),
    AUDIO("Audio"),
    TAGS("Tags"),
    PLACES("Places"),
    REELS("Reels"),
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExploreScreen(
    viewModel: LumoraViewModel,
    initialQuery: String = "",
    onOpenProfile: (String) -> Unit,
    onOpenReels: () -> Unit,
    onOpenChannelsHub: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    val feedState by viewModel.feedPostsState.collectAsStateWithLifecycle()
    val profiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val settings by viewModel.privateSettings.collectAsStateWithLifecycle()

    val posts = (feedState as? UiState.Success)?.data.orEmpty()
    val recentSearches = settings?.recentSearches.orEmpty()

    var query by remember(initialQuery) { mutableStateOf(initialQuery) }
    var activeTab by remember { mutableStateOf(SearchTab.TOP) }
    var selectedCategory by remember { mutableStateOf("All") }
    var peekPost by remember { mutableStateOf<Post?>(null) }

    val categories = listOf("All", "Photography", "Design", "Travel", "Music", "Tech", "Art", "Reels")
    val trendingTags = remember(posts) {
        val fromPosts = posts.flatMap { it.hashtags }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.map { it.key }
        if (fromPosts.isNotEmpty()) fromPosts.take(10) else listOf("lumora", "aurora", "photography", "design", "reels", "creators")
    }

    val filteredPosts = remember(posts, query, selectedCategory) {
        posts.filter { post ->
            val matchesQuery = query.isBlank() ||
                post.caption.contains(query, ignoreCase = true) ||
                post.authorUsername.contains(query, ignoreCase = true) ||
                post.location.contains(query, ignoreCase = true) ||
                post.musicTitle.contains(query, ignoreCase = true) ||
                post.hashtags.any { it.contains(query.removePrefix("#"), ignoreCase = true) }
            val matchesCat = when (selectedCategory) {
                "All" -> true
                "Reels" -> post.postType == "REEL" || post.postType == "VIDEO"
                else -> post.caption.contains(selectedCategory, ignoreCase = true) ||
                    post.hashtags.any { it.equals(selectedCategory, ignoreCase = true) }
            }
            matchesQuery && matchesCat
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        // Original Liquid Glass Prism Search Capsule
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LiquidGlassSurface(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TravelExplore,
                        contentDescription = null,
                        tint = AuroraCyan,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text("Explore Prism — creators, motion, tags...", style = MaterialTheme.typography.bodyMedium, color = ext.secondaryText)
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onBackground),
                            cursorBrush = SolidColor(AuroraCyan),
                            modifier = Modifier.fillMaxWidth().testTag("explore_search_input"),
                        )
                    }
                    if (query.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = ext.secondaryText,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { query = "" },
                        )
                    }
                }
            }
            if (query.isNotBlank()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = AuroraCyan,
                    modifier = Modifier.clickable { query = "" }.padding(horizontal = 4.dp, vertical = 6.dp),
                )
            }
        }

        // Category & Trending Chips
        if (query.isBlank()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = onOpenChannelsHub,
                        label = { Text("Channels & Events") },
                    )
                }
            }

            if (recentSearches.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Recent", style = MaterialTheme.typography.labelMedium, color = ext.secondaryText, modifier = Modifier.weight(1f))
                    TextButton(onClick = { viewModel.clearRecentSearches() }) {
                        Text("Clear all", color = LumoraBlue, style = MaterialTheme.typography.labelSmall)
                    }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(recentSearches) { recent ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.clickable { query = recent },
                        ) {
                            Text(recent, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }

            // Explore 3-Column Alternating Featured Grid
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 108.dp),
            ) {
                // Trending Hashtags row
                item(key = "trending_tags") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(trendingTags) { tag ->
                            Surface(
                                color = LumoraBlue.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.clickable {
                                    query = "#$tag"
                                    viewModel.recordRecentSearch("#$tag")
                                },
                            ) {
                                Text("#$tag", color = LumoraBlue, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                            }
                        }
                    }
                }

                if (filteredPosts.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(36.dp), contentAlignment = Alignment.Center) {
                            Text("No Explore posts match this filter yet.", color = ext.secondaryText)
                        }
                    }
                } else {
                    val blocks = filteredPosts.chunked(5)
                    items(blocks.size) { blockIdx ->
                        val block = blocks[blockIdx]
                        if (block.size == 5) {
                            val tallOnRight = blockIdx % 2 == 0
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .padding(horizontal = 10.dp)
                                    .padding(bottom = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (!tallOnRight) {
                                    ExploreMosaicTile(
                                        post = block[0],
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                        onClick = {
                                            if (block[0].postType == "REEL") onOpenReels() else peekPost = block[0]
                                        },
                                        onLongClick = { peekPost = block[0] },
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(2f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    val small = if (tallOnRight) block.take(4) else block.drop(1)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        ExploreMosaicTile(
                                            post = small[0],
                                            modifier = Modifier.weight(1f).aspectRatio(1f),
                                            onClick = { if (small[0].postType == "REEL") onOpenReels() else peekPost = small[0] },
                                            onLongClick = { peekPost = small[0] },
                                        )
                                        ExploreMosaicTile(
                                            post = small[1],
                                            modifier = Modifier.weight(1f).aspectRatio(1f),
                                            onClick = { if (small[1].postType == "REEL") onOpenReels() else peekPost = small[1] },
                                            onLongClick = { peekPost = small[1] },
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        ExploreMosaicTile(
                                            post = small[2],
                                            modifier = Modifier.weight(1f).aspectRatio(1f),
                                            onClick = { if (small[2].postType == "REEL") onOpenReels() else peekPost = small[2] },
                                            onLongClick = { peekPost = small[2] },
                                        )
                                        ExploreMosaicTile(
                                            post = small[3],
                                            modifier = Modifier.weight(1f).aspectRatio(1f),
                                            onClick = { if (small[3].postType == "REEL") onOpenReels() else peekPost = small[3] },
                                            onLongClick = { peekPost = small[3] },
                                        )
                                    }
                                }
                                if (tallOnRight) {
                                    ExploreMosaicTile(
                                        post = block[4],
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                        onClick = {
                                            if (block[4].postType == "REEL") onOpenReels() else peekPost = block[4]
                                        },
                                        onLongClick = { peekPost = block[4] },
                                    )
                                }
                            }
                        } else {
                            block.chunked(3).forEach { rowPosts ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp)
                                        .padding(bottom = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    rowPosts.forEach { post ->
                                        ExploreMosaicTile(
                                            post = post,
                                            modifier = Modifier.weight(1f).aspectRatio(1f),
                                            onClick = { if (post.postType == "REEL") onOpenReels() else peekPost = post },
                                            onLongClick = { peekPost = post },
                                        )
                                    }
                                    repeat(3 - rowPosts.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Active Search Tabs: Top | Accounts | Audio | Tags | Places | Reels
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(SearchTab.entries) { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = {
                            activeTab = tab
                            viewModel.recordRecentSearch(query)
                        },
                        label = { Text(tab.label) },
                    )
                }
            }
            HorizontalDivider(color = ext.hairlineBorder)

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (activeTab) {
                    SearchTab.ACCOUNTS, SearchTab.TOP -> {
                        val matchedAccounts = profiles.filter {
                            it.username.contains(query.removePrefix("@"), ignoreCase = true) ||
                                it.displayName.contains(query, ignoreCase = true)
                        }
                        items(matchedAccounts, key = { it.userId }) { profile ->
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
                                    size = 46.dp,
                                    ringState = StoryRingState.NONE,
                                    showOnlineDot = profile.onlineStatus,
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(profile.username, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        if (profile.verified) {
                                            Spacer(Modifier.width(4.dp))
                                            VerifiedBadge(size = 14.dp)
                                        }
                                        if (viewModel.isKnownAdmin(profile.userId)) {
                                            Spacer(Modifier.width(4.dp))
                                            AdminBadge(size = 15.dp)
                                        }
                                    }
                                    Text(
                                        "${profile.displayName} · ${formatCompactCount(profile.followersCount)} followers",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.secondaryText,
                                    )
                                }
                            }
                        }
                        if (activeTab == SearchTab.TOP) {
                            items(filteredPosts.take(10), key = { "post_${it.id}" }) { post ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable { peekPost = post },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(Modifier.size(52.dp).clip(RoundedCornerShape(12.dp))) {
                                        LumoraMediaSurface(post.mediaUrls.firstOrNull().orEmpty(), post.filterName, modifier = Modifier.fillMaxSize())
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("@${post.authorUsername}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(post.caption, style = MaterialTheme.typography.bodySmall, color = ext.secondaryText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                    SearchTab.AUDIO -> {
                        val audioTracks = filteredPosts.filter { it.musicTitle.isNotBlank() }.distinctBy { it.musicTitle }
                        items(audioTracks) { post ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { viewModel.toggleSavedAudio(post.musicTitle) },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = AuroraCyan)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(post.musicTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(post.musicArtist.ifBlank { post.authorUsername }, style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                                }
                                Text("Save", color = LumoraBlue, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    SearchTab.TAGS -> {
                        val tags = trendingTags.filter { it.contains(query.removePrefix("#"), ignoreCase = true) }
                        items(tags) { tag ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { query = "#$tag" },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.Tag, contentDescription = null, tint = AuroraCyan)
                                Spacer(Modifier.width(12.dp))
                                Text("#$tag", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    SearchTab.PLACES -> {
                        val places = filteredPosts.map { it.location }.filter { it.isNotBlank() }.distinct()
                        items(places) { place ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Rounded.Place, contentDescription = null, tint = AuroraCyan)
                                Spacer(Modifier.width(12.dp))
                                Text(place, style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                    SearchTab.REELS -> {
                        val reels = filteredPosts.filter { it.postType == "REEL" || it.postType == "VIDEO" }
                        items(reels, key = { it.id }) { reel ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenReels),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(Modifier.size(56.dp, 80.dp).clip(RoundedCornerShape(8.dp))) {
                                    LumoraMediaSurface(reel.mediaUrls.firstOrNull().orEmpty(), reel.filterName, modifier = Modifier.fillMaxSize())
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("@${reel.authorUsername}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(reel.caption, style = MaterialTheme.typography.bodySmall, color = ext.secondaryText, maxLines = 2)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Quick Peek Preview Dialog
    peekPost?.let { post ->
        AlertDialog(
            onDismissRequest = { peekPost = null },
            title = { Text("@${post.authorUsername}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp))) {
                        LumoraMediaSurface(post.mediaUrls.firstOrNull().orEmpty(), post.filterName, modifier = Modifier.fillMaxSize())
                    }
                    if (post.caption.isNotBlank()) Text(post.caption, style = MaterialTheme.typography.bodyMedium)
                    Text("${formatCompactCount(post.likesCount)} likes · ${formatCompactCount(post.commentsCount)} comments", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.toggleLike(post)
                    peekPost = null
                }) { Text("Like") }
            },
            dismissButton = {
                TextButton(onClick = {
                    onOpenProfile(post.authorId)
                    peekPost = null
                }) { Text("View Profile") }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExploreMosaicTile(
    post: Post,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(0.7.dp, LocalLumoraColors.current.hairlineBorder, RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        LumoraMediaSurface(
            mediaUrl = post.mediaUrls.firstOrNull().orEmpty().ifBlank { post.id },
            filterName = post.filterName,
            modifier = Modifier.fillMaxSize(),
        )
        if (post.postType == "REEL" || post.postType == "VIDEO") {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(4.dp),
            ) {
                Icon(
                    Icons.Rounded.SlowMotionVideo,
                    contentDescription = "Motion Video",
                    tint = AuroraCyan,
                    modifier = Modifier.size(15.dp),
                )
            }
        } else if (post.mediaUrls.size > 1) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(4.dp),
            ) {
                Icon(
                    Icons.Rounded.AutoAwesomeMotion,
                    contentDescription = "Carousel",
                    tint = Color.White,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

