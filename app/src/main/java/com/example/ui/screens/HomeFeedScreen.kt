package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.ModeComment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.net.Uri
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.FeedCategory
import com.example.data.model.FeedFilter
import com.example.data.model.Post
import com.example.data.model.PublicProfile
import com.example.data.model.StoryItem
import com.example.data.model.UiState
import com.example.ui.components.AdminBadge
import com.example.ui.components.AdminCrownPill
import com.example.ui.components.FeedCategoryChipsRow
import com.example.ui.components.FeedNotesStrip
import com.example.ui.components.InlineFeedVideoPlayer
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LumoraLogoMark
import com.example.ui.components.LumoraShimmerPostCard
import com.example.ui.components.LumoraWordmark
import com.example.ui.components.MediaCarousel
import com.example.ui.components.MotionReelsFeedShelf
import com.example.ui.components.MultiEmojiReactionDock
import com.example.ui.components.QuickPulseComposerCard
import com.example.ui.components.QuickThoughtPostDialog
import com.example.ui.components.StatusNoteComposerDialog
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.SuggestedCreatorsFeedCarousel
import com.example.ui.components.TrendingAndSpotlightCard
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.AuroraBrush
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraMagenta
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.LumoraHeartRed
import com.example.ui.theme.TabularCounterStyle
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFeedScreen(
    viewModel: LumoraViewModel,
    onOpenNotifications: () -> Unit,
    onOpenMessages: () -> Unit,
    onOpenChat: (String) -> Unit = {},
    onOpenCreateStory: () -> Unit,
    onOpenCreatePost: () -> Unit,
    onOpenCreateVideo: () -> Unit = {},
    onOpenStoryViewer: (List<StoryItem>, Int) -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenHashtagSearch: (String) -> Unit,
    onOpenChannelsHub: () -> Unit,
    onOpenReels: () -> Unit = {},
) {
    val ext = LocalLumoraColors.current
    val feedState by viewModel.feedPostsState.collectAsStateWithLifecycle()
    val ownProfileState by viewModel.ownProfileState.collectAsStateWithLifecycle()
    val publicProfiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val publicStories by viewModel.publicStories.collectAsStateWithLifecycle()
    val ownStories by viewModel.ownStories.collectAsStateWithLifecycle()
    val following by viewModel.following.collectAsStateWithLifecycle()
    val settings by viewModel.privateSettings.collectAsStateWithLifecycle()
    val savedCollections by viewModel.savedCollections.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val communities by viewModel.communities.collectAsStateWithLifecycle()
    val feedFilter by viewModel.feedFilter.collectAsStateWithLifecycle()
    val feedCategory by viewModel.feedCategory.collectAsStateWithLifecycle()
    val likedIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val userPostReactions by viewModel.userPostReactions.collectAsStateWithLifecycle()
    val seenStoryIds by viewModel.seenStoryIds.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val myProfile = (ownProfileState as? UiState.Success)?.data ?: viewModel.currentProfileOrFallback()
    val followingUids = remember(following) { following.map { it.targetId }.toSet() }
    val favoriteUids = remember(settings) { settings?.favoriteIds.orEmpty().toSet() }
    val blockedOrMutedUids = remember(settings) {
        (settings?.blockedIds.orEmpty() + settings?.mutedIds.orEmpty()).toSet()
    }
    val savedPostIds = remember(savedCollections) { savedCollections.flatMap { it.postIds }.toSet() }
    val unreadNotifCount = remember(notifications) { notifications.count { !it.read } }

    var showFilterDropdown by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    var showQuickThoughtDialog by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var activeInlineVideoPostId by remember { mutableStateOf<String?>(null) }
    var inlineVideoMuted by remember { mutableStateOf(true) }

    // Sheet states
    var commentsPost by remember { mutableStateOf<Post?>(null) }
    var likesPost by remember { mutableStateOf<Post?>(null) }
    var sharePost by remember { mutableStateOf<Post?>(null) }
    var moreMenuPost by remember { mutableStateOf<Post?>(null) }
    var savePickerPost by remember { mutableStateOf<Post?>(null) }

    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            delay(500)
            isRefreshing = false
        }
    }

    val activeFriendNotes = remember(publicProfiles, blockedOrMutedUids) {
        publicProfiles.filter {
            it.userId != viewModel.currentUserId &&
                it.userId !in blockedOrMutedUids &&
                it.activeNoteText.isNotBlank()
        }
    }

    val suggestedCreators = remember(publicProfiles, followingUids, blockedOrMutedUids) {
        publicProfiles
            .filter {
                it.userId != viewModel.currentUserId &&
                    it.userId !in followingUids &&
                    it.userId !in blockedOrMutedUids
            }
            .sortedByDescending { it.followersCount }
    }

    val allFeedPosts = (feedState as? UiState.Success)?.data.orEmpty()
    val trendingTags = remember(allFeedPosts) {
        allFeedPosts
            .flatMap { it.hashtags }
            .map { it.trim().removePrefix("#").lowercase() }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(8)
            .map { it.key to it.value }
    }
    val spotlightCommunity = remember(communities) {
        communities.sortedByDescending { it.membersCount + it.goingCount }.firstOrNull()
    }
    val reelShelfPosts = remember(allFeedPosts, blockedOrMutedUids) {
        allFeedPosts
            .filterNot { it.authorId in blockedOrMutedUids }
            .filter { post ->
                post.postType == "REEL" || post.postType == "VIDEO" || post.mediaUrls.any {
                    it.startsWith("lumora-video://") || it.contains("/api/videos/") || it.endsWith(".mp4", ignoreCase = true)
                }
            }
    }

    // Group active stories by author
    val allActiveStories = remember(publicStories, ownStories, blockedOrMutedUids) {
        (ownStories.filter { !it.archived } + publicStories)
            .distinctBy { it.id }
            .filterNot { it.authorId in blockedOrMutedUids }
    }
    val myActiveStories = remember(allActiveStories) {
        allActiveStories.filter { it.authorId == viewModel.currentUserId }
    }
    val otherStoryGroups = remember(allActiveStories) {
        allActiveStories
            .filter { it.authorId != viewModel.currentUserId }
            .groupBy { it.authorId }
            .entries.toList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        // Original Floating Liquid Glass Pulse Top Capsule
        LiquidGlassSurface(
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .testTag("feed_filter_dropdown")
                            .clickable { showFilterDropdown = true }
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                    ) {
                        LumoraLogoMark(size = 28.dp)
                        Spacer(Modifier.width(8.dp))
                        LumoraWordmark(height = 24.dp)
                        Spacer(Modifier.width(4.dp))
                        Surface(
                            color = AuroraIndigo.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = feedFilter.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AuroraCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                )
                                Icon(
                                    imageVector = Icons.Filled.ExpandMore,
                                    contentDescription = "Switch feed filter",
                                    tint = AuroraCyan,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                    DropdownMenu(
                        expanded = showFilterDropdown,
                        onDismissRequest = { showFilterDropdown = false },
                    ) {
                        FeedFilter.entries.forEach { filter ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = filter.label,
                                        fontWeight = if (filter == feedFilter) FontWeight.Bold else FontWeight.Normal,
                                        color = if (filter == feedFilter) LumoraBlue else MaterialTheme.colorScheme.onSurface,
                                    )
                                },
                                onClick = {
                                    viewModel.setFeedFilter(filter)
                                    showFilterDropdown = false
                                },
                            )
                        }
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Pulse Channels & Events") },
                            leadingIcon = { Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            onClick = {
                                showFilterDropdown = false
                                onOpenChannelsHub()
                            },
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                // Quick Channels Bolt Button
                IconButton(
                    onClick = onOpenChannelsHub,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = "Channels and Hubs",
                        tint = AuroraCyan,
                        modifier = Modifier.size(22.dp),
                    )
                }

                // Activity Bell with glow dot
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.size(40.dp).testTag("top_notifications_button"),
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(22.dp),
                        )
                        if (unreadNotifCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(LumoraHeartRed),
                            )
                        }
                    }
                }

                // Waves / Messages button with badge
                IconButton(
                    onClick = onOpenMessages,
                    modifier = Modifier.size(40.dp).testTag("top_messages_button"),
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Rounded.Forum,
                            contentDescription = "Direct Messages",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(22.dp),
                        )
                        if (chats.isNotEmpty()) {
                            Surface(
                                color = AuroraMagenta,
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(15.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = chats.size.coerceAtMost(9).toString(),
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { isRefreshing = true },
            modifier = Modifier.weight(1f),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 108.dp),
            ) {
                // Horizontal Stories Tray
                item(key = "stories_tray") {
                    StoriesTrayRow(
                        myProfile = myProfile,
                        myActiveStories = myActiveStories,
                        otherStoryGroups = otherStoryGroups,
                        seenStoryIds = seenStoryIds,
                        closeFriendIds = settings?.closeFriendIds.orEmpty().toSet(),
                        onYourStoryClick = {
                            if (myActiveStories.isNotEmpty()) {
                                onOpenStoryViewer(myActiveStories, 0)
                            } else {
                                onOpenCreateStory()
                            }
                        },
                        onAddStoryClick = onOpenCreateStory,
                        onOpenOtherGroup = { stories ->
                            onOpenStoryViewer(stories, 0)
                        },
                    )
                    HorizontalDivider(thickness = 0.6.dp, color = ext.hairlineBorder)
                }

                // Quick Pulse Composer Card
                item(key = "quick_pulse_composer") {
                    QuickPulseComposerCard(
                        myProfile = myProfile,
                        onOpenQuickThought = { showQuickThoughtDialog = true },
                        onOpenPhotoPost = onOpenCreatePost,
                        onOpenVideoReel = onOpenCreateVideo,
                        onOpenNoteDialog = { showNoteDialog = true },
                    )
                }

                // 24-Hour Status Notes Strip
                item(key = "feed_notes_strip") {
                    FeedNotesStrip(
                        myProfile = myProfile,
                        activeFriendNotes = activeFriendNotes,
                        onEditMyNote = { showNoteDialog = true },
                        onTapFriendNote = { friend ->
                            viewModel.openOrCreateChat(listOf(friend)) { chatId -> onOpenChat(chatId) }
                        },
                    )
                }

                // Feed Category Filter Chips (All, Videos, Photos, Quotes)
                item(key = "feed_category_chips") {
                    FeedCategoryChipsRow(
                        selectedCategory = feedCategory,
                        onSelectCategory = { viewModel.setFeedCategory(it) },
                    )
                }

                // Live Trending Topics & Community Spotlight
                if (trendingTags.isNotEmpty() || spotlightCommunity != null) {
                    item(key = "trending_spotlight") {
                        TrendingAndSpotlightCard(
                            trendingTags = trendingTags,
                            spotlightCommunity = spotlightCommunity,
                            onTagClick = onOpenHashtagSearch,
                            onRsvpCommunity = { item ->
                                val field = if (item.itemType == "EVENT") "goingCount" else "membersCount"
                                val label = if (item.itemType == "EVENT") "RSVP confirmed for ${item.name}!" else "Joined ${item.name}!"
                                viewModel.rsvpOrJoinCommunity(item.id, field, label)
                            },
                            onOpenHub = onOpenChannelsHub,
                        )
                    }
                }

                // Active Filter indicator chip if not For You
                if (feedFilter != FeedFilter.FOR_YOU) {
                    item(key = "filter_banner") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Showing ${feedFilter.label} feed",
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.secondaryText,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = { viewModel.setFeedFilter(FeedFilter.FOR_YOU) }) {
                                Text("Back to For you", color = LumoraBlue)
                            }
                        }
                    }
                }

                // Latest Admin Platform Announcement (if any)
                if (announcements.isNotEmpty()) {
                    item(key = "announcement_banner") {
                        val ann = announcements.first()
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .border(1.dp, ext.hairlineBorder, RoundedCornerShape(12.dp)),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = AuroraCyan)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ann.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(ann.body, style = MaterialTheme.typography.bodySmall, color = ext.secondaryText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                when (val state = feedState) {
                    is UiState.Loading -> {
                        items(2) { LumoraShimmerPostCard() }
                    }
                    is UiState.Error -> {
                        item(key = "feed_error") {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text("Could not load feed", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(6.dp))
                                Text(state.message, style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                            }
                        }
                    }
                    is UiState.Success -> {
                        val filteredPosts = state.data
                            .filterNot { it.authorId in blockedOrMutedUids }
                            .filter { post ->
                                when (feedFilter) {
                                    FeedFilter.FOR_YOU -> true
                                    FeedFilter.FOLLOWING -> post.authorId == viewModel.currentUserId || post.authorId in followingUids
                                    FeedFilter.FAVORITES -> post.authorId in favoriteUids
                                }
                            }
                            .filter { post ->
                                val isVideo = post.postType == "REEL" || post.postType == "VIDEO" || post.mediaUrls.any {
                                    it.startsWith("lumora-video://") || it.contains("/api/videos/") || it.endsWith(".mp4", ignoreCase = true)
                                }
                                when (feedCategory) {
                                    FeedCategory.ALL -> true
                                    FeedCategory.VIDEOS -> isVideo
                                    FeedCategory.PHOTOS -> !isVideo && (post.postType == "PHOTO" || post.postType == "CAROUSEL" || post.mediaUrls.isNotEmpty())
                                    FeedCategory.QUOTES -> post.postType == "QUOTE" || post.quotedAuthorUsername.isNotBlank() || post.mediaUrls.isEmpty()
                                }
                            }

                        val defaultInlineVideoId = filteredPosts.firstOrNull { post ->
                            post.postType == "REEL" || post.postType == "VIDEO" || post.mediaUrls.any {
                                it.startsWith("lumora-video://") || it.contains("/api/videos/") || it.endsWith(".mp4", ignoreCase = true)
                            }
                        }?.id
                        val effectiveInlineVideoId = activeInlineVideoPostId?.takeIf { id ->
                            filteredPosts.any { it.id == id }
                        } ?: defaultInlineVideoId

                        if (filteredPosts.isEmpty()) {
                            item(key = "empty_feed") {
                                EmptyFeedHeroCard(
                                    filter = feedFilter,
                                    onCreatePost = onOpenCreatePost,
                                    onCreateStory = onOpenCreateStory,
                                    onExploreChannels = onOpenChannelsHub,
                                )
                            }
                            if (suggestedCreators.isNotEmpty()) {
                                item(key = "empty_suggested_creators") {
                                    SuggestedCreatorsFeedCarousel(
                                        creators = suggestedCreators,
                                        followingUids = followingUids,
                                        isKnownAdmin = { viewModel.isKnownAdmin(it) },
                                        onOpenProfile = onOpenProfile,
                                        onToggleFollow = { viewModel.toggleFollow(it) },
                                    )
                                }
                            }
                        } else {
                            itemsIndexed(filteredPosts, key = { _, post -> post.id }) { index, post ->
                                val authorProfile = publicProfiles.firstOrNull { it.userId == post.authorId }
                                val isFollowingAuthor = post.authorId in followingUids
                                val chosenEmoji = userPostReactions[post.id] ?: if (post.id in likedIds) "❤️" else null

                                PostCard(
                                    post = post,
                                    isOwnPost = post.authorId == viewModel.currentUserId,
                                    isAdminAuthor = viewModel.isKnownAdmin(post.authorId),
                                    isLiked = chosenEmoji != null,
                                    selectedReactionEmoji = chosenEmoji,
                                    isSaved = post.id in savedPostIds,
                                    isFollowingAuthor = isFollowingAuthor,
                                    hasActiveStory = allActiveStories.any { it.authorId == post.authorId },
                                    isInlineVideoActive = post.id == effectiveInlineVideoId,
                                    isInlineVideoMuted = inlineVideoMuted,
                                    onToggleInlineVideoMute = { inlineVideoMuted = !inlineVideoMuted },
                                    onRequestInlineVideoPlay = { activeInlineVideoPostId = post.id },
                                    resolveVideoUri = { url -> viewModel.resolveVideoUri(url) },
                                    onAvatarClick = { onOpenProfile(post.authorId) },
                                    onFollowClick = {
                                        val target = authorProfile ?: PublicProfile(
                                            id = post.authorId,
                                            userId = post.authorId,
                                            username = post.authorUsername,
                                            displayName = post.authorDisplayName,
                                            avatarData = post.authorAvatar,
                                        )
                                        viewModel.toggleFollow(target)
                                    },
                                    onLikeClick = { viewModel.toggleLike(post) },
                                    onReact = { emoji -> viewModel.reactToPost(post, emoji) },
                                    onDoubleTapLike = { if (chosenEmoji == null) viewModel.reactToPost(post, "❤️") },
                                    onCommentClick = {
                                        viewModel.openPostComments(post.id)
                                        commentsPost = post
                                    },
                                    onShareClick = { sharePost = post },
                                    onSaveClick = { viewModel.quickSavePost(post) },
                                    onSaveLongClick = { savePickerPost = post },
                                    onLikesCountClick = {
                                        viewModel.openPostLikes(post.id)
                                        likesPost = post
                                    },
                                    onMoreClick = { moreMenuPost = post },
                                    onHashtagClick = onOpenHashtagSearch,
                                    onMentionClick = { username ->
                                        val match = publicProfiles.firstOrNull { it.username.equals(username, ignoreCase = true) }
                                        if (match != null) onOpenProfile(match.userId)
                                        else onOpenHashtagSearch(username)
                                    },
                                    onOpenVideoMotion = onOpenReels,
                                )

                                // Interleaved Motion Reels Shelf after post #2
                                val reelsInsertIdx = minOf(1, filteredPosts.lastIndex)
                                if (index == reelsInsertIdx && feedCategory == FeedCategory.ALL && reelShelfPosts.isNotEmpty()) {
                                    MotionReelsFeedShelf(
                                        reelPosts = reelShelfPosts,
                                        onOpenReels = onOpenReels,
                                        onOpenProfile = onOpenProfile,
                                    )
                                }

                                // Interleaved Suggested Creators Carousel after post #4 (or last post if shorter)
                                val creatorsInsertIdx = minOf(3, filteredPosts.lastIndex)
                                if (index == creatorsInsertIdx && suggestedCreators.isNotEmpty()) {
                                    SuggestedCreatorsFeedCarousel(
                                        creators = suggestedCreators,
                                        followingUids = followingUids,
                                        isKnownAdmin = { viewModel.isKnownAdmin(it) },
                                        onOpenProfile = onOpenProfile,
                                        onToggleFollow = { viewModel.toggleFollow(it) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQuickThoughtDialog) {
        QuickThoughtPostDialog(
            isBusy = isBusy,
            onDismiss = { showQuickThoughtDialog = false },
            onPublishThought = { caption, location ->
                viewModel.publishPost(
                    postType = "QUOTE",
                    mediaUrls = emptyList(),
                    caption = caption,
                    location = location,
                    musicTitle = "",
                    musicArtist = "",
                    filterName = "Normal",
                    aspectRatio = "1:1",
                    altText = "",
                    taggedUsers = emptyList(),
                    collaboratorUsername = "",
                    visibility = "PUBLIC",
                    hideLikeCount = false,
                    commentsDisabled = false,
                    paidPartnership = false,
                    onPublished = { showQuickThoughtDialog = false },
                )
            },
        )
    }

    if (showNoteDialog) {
        StatusNoteComposerDialog(
            initialText = myProfile.activeNoteText,
            initialMusic = myProfile.activeNoteMusic,
            initialAudience = myProfile.activeNoteAudience,
            onDismiss = { showNoteDialog = false },
            onShareNote = { text, music, audience ->
                viewModel.updateActiveNote(text, music, audience)
                showNoteDialog = false
            },
            onClearNote = {
                viewModel.updateActiveNote("", "", "FOLLOWERS")
                showNoteDialog = false
            },
        )
    }

    // Bottom Sheets
    commentsPost?.let { post ->
        PostCommentsBottomSheet(
            post = post,
            viewModel = viewModel,
            onDismiss = {
                commentsPost = null
                viewModel.openPostComments(null)
            },
            onOpenProfile = onOpenProfile,
        )
    }

    likesPost?.let { post ->
        PostLikesBottomSheet(
            post = post,
            viewModel = viewModel,
            onDismiss = {
                likesPost = null
                viewModel.openPostLikes(null)
            },
            onOpenProfile = onOpenProfile,
        )
    }

    sharePost?.let { post ->
        PostShareBottomSheet(
            post = post,
            viewModel = viewModel,
            onDismiss = { sharePost = null },
            onQuotePost = {
                viewModel.publishPost(
                    postType = "QUOTE",
                    mediaUrls = post.mediaUrls.take(1),
                    caption = "Reposted from @${post.authorUsername}: ${post.caption.take(140)}",
                    location = "",
                    musicTitle = "",
                    musicArtist = "",
                    filterName = "Normal",
                    aspectRatio = "1:1",
                    altText = "",
                    taggedUsers = listOf(post.authorUsername),
                    collaboratorUsername = "",
                    visibility = "PUBLIC",
                    hideLikeCount = false,
                    commentsDisabled = false,
                    paidPartnership = false,
                    quotedPost = post,
                )
                sharePost = null
            },
            onAddToStory = {
                viewModel.publishStory(
                    mediaType = if (post.mediaUrls.isNotEmpty()) "PHOTO" else "TEXT",
                    mediaData = post.mediaUrls.firstOrNull().orEmpty(),
                    textOverlay = "@${post.authorUsername}: ${post.caption.take(100)}",
                    backgroundStyle = "AURORA",
                    musicTitle = post.musicTitle,
                    audience = "PUBLIC",
                    stickerType = "MENTION",
                    stickerPrompt = "@${post.authorUsername}",
                    stickerOptionA = "",
                    stickerOptionB = "",
                    stickerLinkUrl = "",
                )
                sharePost = null
            },
        )
    }

    savePickerPost?.let { post ->
        SaveToCollectionBottomSheet(
            post = post,
            viewModel = viewModel,
            onDismiss = { savePickerPost = null },
        )
    }

    moreMenuPost?.let { post ->
        PostMoreOptionsBottomSheet(
            post = post,
            isOwner = post.authorId == viewModel.currentUserId,
            viewModel = viewModel,
            onDismiss = { moreMenuPost = null },
        )
    }
}

@Composable
private fun StoriesTrayRow(
    myProfile: PublicProfile,
    myActiveStories: List<StoryItem>,
    otherStoryGroups: List<Map.Entry<String, List<StoryItem>>>,
    seenStoryIds: Set<String>,
    closeFriendIds: Set<String>,
    onYourStoryClick: () -> Unit,
    onAddStoryClick: () -> Unit,
    onOpenOtherGroup: (List<StoryItem>) -> Unit,
) {
    val ext = LocalLumoraColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(14.dp))
            Text(
                text = "LUMORA SPARKS",
                style = MaterialTheme.typography.labelSmall,
                color = ext.secondaryText,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp,
            )
        }
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Original Squircle "Your Spark" Card
            item(key = "your_story") {
                Box(
                    modifier = Modifier
                        .width(86.dp)
                        .height(108.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    AuroraIndigo.copy(alpha = 0.22f),
                                    MaterialTheme.colorScheme.surfaceVariant,
                                ),
                            ),
                        )
                        .border(
                            width = 1.4.dp,
                            brush = if (myActiveStories.isNotEmpty()) AuroraBrush else Brush.linearGradient(listOf(ext.hairlineBorder, ext.hairlineBorder)),
                            shape = RoundedCornerShape(22.dp),
                        )
                        .testTag("your_story_button")
                        .clickable(onClick = if (myActiveStories.isNotEmpty()) onYourStoryClick else onAddStoryClick)
                        .padding(8.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            StoryRingAvatar(
                                avatarData = myProfile.avatarData,
                                fallbackInitial = myProfile.displayName.ifBlank { myProfile.username },
                                size = 54.dp,
                                ringState = if (myActiveStories.isNotEmpty()) StoryRingState.UNSEEN else StoryRingState.NONE,
                                onClick = if (myActiveStories.isNotEmpty()) onYourStoryClick else onAddStoryClick,
                            )
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(AuroraBrush)
                                    .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add Spark", tint = Color.White, modifier = Modifier.size(13.dp))
                            }
                        }
                        Text(
                            text = if (myActiveStories.isNotEmpty()) "My Spark" else "+ Spark",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }

            items(otherStoryGroups, key = { it.key }) { (_, stories) ->
                val first = stories.first()
                val allSeen = stories.all { it.id in seenStoryIds }
                val hasLive = stories.any { it.mediaType == "LIVE" }
                val isCloseFriend = first.audience == "CLOSE_FRIENDS" || first.authorId in closeFriendIds
                val borderBrush = when {
                    hasLive -> Brush.linearGradient(listOf(LumoraHeartRed, AuroraMagenta))
                    isCloseFriend -> Brush.linearGradient(listOf(LumoraGreen, AuroraCyan))
                    allSeen -> Brush.linearGradient(listOf(ext.hairlineBorder, ext.hairlineBorder))
                    else -> AuroraBrush
                }
                Box(
                    modifier = Modifier
                        .width(86.dp)
                        .height(108.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.6.dp, borderBrush, RoundedCornerShape(22.dp))
                        .clickable { onOpenOtherGroup(stories) }
                        .padding(8.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(contentAlignment = Alignment.BottomCenter) {
                            StoryRingAvatar(
                                avatarData = first.authorAvatar,
                                fallbackInitial = first.authorUsername,
                                size = 54.dp,
                                ringState = StoryRingState.NONE,
                            )
                            if (hasLive) {
                                Surface(color = LumoraHeartRed, shape = RoundedCornerShape(999.dp)) {
                                    Text(
                                        "LIVE",
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = first.authorUsername,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PostCard(
    post: Post,
    isOwnPost: Boolean,
    isAdminAuthor: Boolean = false,
    isLiked: Boolean,
    selectedReactionEmoji: String? = if (isLiked) "❤️" else null,
    isSaved: Boolean,
    isFollowingAuthor: Boolean,
    hasActiveStory: Boolean,
    isInlineVideoActive: Boolean = false,
    isInlineVideoMuted: Boolean = true,
    onToggleInlineVideoMute: () -> Unit = {},
    onRequestInlineVideoPlay: () -> Unit = {},
    resolveVideoUri: (suspend (String) -> Uri?)? = null,
    onAvatarClick: () -> Unit,
    onFollowClick: () -> Unit,
    onLikeClick: () -> Unit,
    onReact: ((String) -> Unit)? = null,
    onDoubleTapLike: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit,
    onSaveLongClick: () -> Unit,
    onLikesCountClick: () -> Unit,
    onMoreClick: () -> Unit,
    onHashtagClick: (String) -> Unit,
    onMentionClick: (String) -> Unit,
    onOpenVideoMotion: () -> Unit = {},
) {
    val ext = LocalLumoraColors.current
    var captionExpanded by remember(post.id) { mutableStateOf(false) }
    var showTranslation by remember(post.id) { mutableStateOf(false) }
    var showReactionDock by remember(post.id) { mutableStateOf(false) }
    val heartScale by animateFloatAsState(
        targetValue = if (isLiked) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "heart_scale",
    )
    val videoMediaUrl = remember(post.mediaUrls) {
        post.mediaUrls.firstOrNull {
            it.startsWith("lumora-video://") || it.contains("/api/videos/") || it.endsWith(".mp4", ignoreCase = true)
        }
    }
    val isMotionVideoPost = remember(post.postType, videoMediaUrl) {
        post.postType == "REEL" || post.postType == "VIDEO" || videoMediaUrl != null
    }

    // Original Floating Editorial Glass Card
    LiquidGlassSurface(
        shape = RoundedCornerShape(26.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .testTag("post_card_${post.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
        ) {
            // Post Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StoryRingAvatar(
                    avatarData = post.authorAvatar,
                    fallbackInitial = post.authorUsername,
                    size = 38.dp,
                    ringState = if (hasActiveStory) StoryRingState.UNSEEN else StoryRingState.NONE,
                    onClick = onAvatarClick,
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f).clickable(onClick = onAvatarClick)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = post.authorUsername,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (post.authorVerified) {
                            Spacer(Modifier.width(4.dp))
                            VerifiedBadge(size = 15.dp)
                        }
                        if (isAdminAuthor) {
                            Spacer(Modifier.width(5.dp))
                            AdminCrownPill(label = "ADMIN")
                        }
                        if (post.collaboratorUsername.isNotBlank()) {
                            Text(
                                text = " & ${post.collaboratorUsername}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (post.pinned) {
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.Filled.PushPin,
                                contentDescription = "Pinned",
                                tint = AuroraCyan,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }

                    val subtitle = buildString {
                        append(formatRelativeTime(post.createdAt))
                        when {
                            post.paidPartnership -> append(" · Paid partnership")
                            post.musicTitle.isNotBlank() -> {
                                append(" · ♪ ${post.musicTitle}")
                                if (post.musicArtist.isNotBlank()) append(" (${post.musicArtist})")
                            }
                            post.location.isNotBlank() -> append(" · ${post.location}")
                        }
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (!isOwnPost && !isFollowingAuthor) {
                    Surface(
                        color = AuroraIndigo.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .border(0.8.dp, AuroraCyan.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                            .clickable(onClick = onFollowClick)
                            .padding(end = 2.dp),
                    ) {
                        Text(
                            text = "Connect",
                            style = MaterialTheme.typography.labelSmall,
                            color = AuroraCyan,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }

                IconButton(onClick = onMoreClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "More options",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            // Rounded Editorial Media Frame (Inline Video Preview or Photo Carousel)
            if (isMotionVideoPost && videoMediaUrl != null && resolveVideoUri != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                        .clip(RoundedCornerShape(20.dp)),
                ) {
                    InlineFeedVideoPlayer(
                        mediaUrl = videoMediaUrl,
                        isActive = isInlineVideoActive,
                        isMuted = isInlineVideoMuted,
                        onToggleMute = onToggleInlineVideoMute,
                        onRequestActive = onRequestInlineVideoPlay,
                        onOpenFullscreenMotion = onOpenVideoMotion,
                        resolveVideoUri = resolveVideoUri,
                    )
                }
            } else if (post.mediaUrls.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                        .clip(RoundedCornerShape(20.dp)),
                ) {
                    MediaCarousel(
                        mediaUrls = post.mediaUrls,
                        filterName = post.filterName,
                        taggedUsers = post.taggedUsers,
                        aspectRatio = post.aspectRatio,
                        onDoubleTapLike = onDoubleTapLike,
                        onTagClick = onMentionClick,
                    )
                    if (isMotionVideoPost) {
                        Surface(
                            color = Color(0xCC060918),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                                .border(1.dp, AuroraCyan.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                                .clickable { onOpenVideoMotion() },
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
                    }
                }
            }

            // Quote / Repost Embed Card
            if (post.quotedAuthorUsername.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .border(1.dp, ext.hairlineBorder, RoundedCornerShape(14.dp)),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Quoted from @${post.quotedAuthorUsername}",
                            style = MaterialTheme.typography.labelMedium,
                            color = LumoraBlue,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = post.quotedCaption.ifBlank { "Original Lumora post" },
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Mini Audio Bar if attached
            if (post.musicTitle.isNotBlank() && post.postType != "REEL") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${post.musicTitle}${if (post.musicArtist.isNotBlank()) " — ${post.musicArtist}" else ""}",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Floating Multi-Emoji Reaction Dock (revealed on long-press of Like/Reaction pill)
            MultiEmojiReactionDock(
                visible = showReactionDock,
                selectedEmoji = selectedReactionEmoji,
                onSelectEmoji = { emoji ->
                    if (onReact != null) onReact(emoji) else onLikeClick()
                    showReactionDock = false
                },
            )

            // Original Rounded Pill Engagement Dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val activeEmoji = selectedReactionEmoji
                val pillTint = when {
                    activeEmoji == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    activeEmoji == "❤️" -> LumoraHeartRed.copy(alpha = 0.16f)
                    else -> AuroraIndigo.copy(alpha = 0.22f)
                }
                val textTint = when {
                    activeEmoji == null -> MaterialTheme.colorScheme.onBackground
                    activeEmoji == "❤️" -> LumoraHeartRed
                    else -> AuroraCyan
                }
                Surface(
                    color = pillTint,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .testTag("like_button_${post.id}")
                        .combinedClickable(
                            onClick = {
                                if (showReactionDock) {
                                    showReactionDock = false
                                } else if (onReact != null) {
                                    onReact(activeEmoji ?: "❤️")
                                } else {
                                    onLikeClick()
                                }
                            },
                            onLongClick = { showReactionDock = !showReactionDock },
                        ),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        if (activeEmoji != null && activeEmoji != "❤️") {
                            Text(
                                text = activeEmoji,
                                fontSize = 17.sp,
                                modifier = Modifier.scale(heartScale),
                            )
                        } else {
                            Icon(
                                imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "React or long-press for emojis",
                                tint = if (isLiked) LumoraHeartRed else MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(20.dp).scale(heartScale),
                            )
                        }
                        if (!post.hideLikeCount && post.likesCount > 0L) {
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = formatCompactCount(post.likesCount),
                                style = TabularCounterStyle.copy(fontSize = 12.sp),
                                color = textTint,
                            )
                        }
                    }
                }

                if (!post.commentsDisabled) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .testTag("comment_button_${post.id}")
                            .clickable(onClick = onCommentClick),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ModeComment,
                                contentDescription = "Comment",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(19.dp),
                            )
                            if (post.commentsCount > 0L) {
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = formatCompactCount(post.commentsCount),
                                    style = TabularCounterStyle.copy(fontSize = 12.sp),
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .testTag("share_button_${post.id}")
                        .clickable(onClick = onShareClick),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.IosShare,
                            contentDescription = "Share",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(19.dp),
                        )
                        if (post.sharesCount > 0L) {
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = formatCompactCount(post.sharesCount),
                                style = TabularCounterStyle.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                Surface(
                    color = if (isSaved) AuroraCyan.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(38.dp)
                        .combinedClickable(
                            onClick = onSaveClick,
                            onLongClick = onSaveLongClick,
                        ),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Save to collection",
                            tint = if (isSaved) AuroraCyan else MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

        // Likes count
        if (!post.hideLikeCount) {
            Text(
                text = "${formatCompactCount(post.likesCount)} ${if (post.likesCount == 1L) "like" else "likes"}",
                style = TabularCounterStyle.copy(fontSize = 14.sp),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .clickable(onClick = onLikesCountClick),
            )
        } else {
            Text(
                text = "Liked by community",
                style = MaterialTheme.typography.titleSmall,
                color = ext.secondaryText,
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .clickable(onClick = onLikesCountClick),
            )
        }

        // Caption with hashtags, mentions, expandable ...more & See translation
        if (post.caption.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            val displayedCaption = if (showTranslation) "${post.caption} (Translated to English)" else post.caption
            val annotated = remember(post.authorUsername, displayedCaption) {
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(post.authorUsername)
                        append(" ")
                    }
                    displayedCaption.split(" ").forEachIndexed { idx, token ->
                        if (idx > 0) append(" ")
                        if (token.startsWith("#") || token.startsWith("@")) {
                            withStyle(SpanStyle(color = LumoraBlue, fontWeight = FontWeight.Medium)) {
                                append(token)
                            }
                        } else {
                            append(token)
                        }
                    }
                }
            }
            Text(
                text = annotated,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = if (captionExpanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .clickable { captionExpanded = !captionExpanded },
            )

            // Clickable hashtag chips if present
            if (post.hashtags.isNotEmpty() && captionExpanded) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(post.hashtags) { tag ->
                        Surface(
                            color = LumoraBlue.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.clickable { onHashtagClick(tag) },
                        ) {
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelSmall,
                                color = LumoraBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (!captionExpanded && post.caption.length > 90) {
                    Text(
                        text = "...more",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText,
                        modifier = Modifier.clickable { captionExpanded = true },
                    )
                }
                Text(
                    text = if (showTranslation) "See original" else "See translation",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.secondaryText,
                    modifier = Modifier.clickable { showTranslation = !showTranslation },
                )
            }
        }

        // View comments link
        if (!post.commentsDisabled && post.commentsCount > 0) {
            Text(
                text = "View all ${formatCompactCount(post.commentsCount)} comments",
                style = MaterialTheme.typography.bodySmall,
                color = ext.secondaryText,
                modifier = Modifier
                    .padding(horizontal = 14.dp, vertical = 2.dp)
                    .clickable(onClick = onCommentClick),
            )
        }
        }
    }
}

@Composable
private fun EmptyFeedHeroCard(
    filter: FeedFilter,
    onCreatePost: () -> Unit,
    onCreateStory: () -> Unit,
    onExploreChannels: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LumoraLogoMark(size = 64.dp)
        Spacer(Modifier.height(16.dp))
        Text(
            text = when (filter) {
                FeedFilter.FOR_YOU -> "Share Your First Light on Lumora"
                FeedFilter.FOLLOWING -> "No posts from people you follow yet"
                FeedFilter.FAVORITES -> "Your Favorites feed is quiet"
            },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Publish a photo carousel, vertical Reel, or 24-hour interactive Story to ignite your feed in real time.",
            style = MaterialTheme.typography.bodyMedium,
            color = ext.secondaryText,
        )
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onCreatePost,
                colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Create Post")
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .border(1.dp, ext.hairlineBorder, RoundedCornerShape(12.dp))
                    .clickable(onClick = onCreateStory),
            ) {
                Text(
                    "Add Story",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onExploreChannels) {
            Text("Explore Broadcast Channels & Communities", color = LumoraBlue)
        }
    }
}
