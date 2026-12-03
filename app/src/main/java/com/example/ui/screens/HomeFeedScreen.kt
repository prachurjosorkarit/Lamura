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
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Forum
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.FeedFilter
import com.example.data.model.Post
import com.example.data.model.PublicProfile
import com.example.data.model.StoryItem
import com.example.data.model.UiState
import com.example.ui.components.LumoraLogoMark
import com.example.ui.components.LumoraShimmerPostCard
import com.example.ui.components.LumoraWordmark
import com.example.ui.components.MediaCarousel
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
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
    onOpenCreateStory: () -> Unit,
    onOpenCreatePost: () -> Unit,
    onOpenStoryViewer: (List<StoryItem>, Int) -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenHashtagSearch: (String) -> Unit,
    onOpenChannelsHub: () -> Unit,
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
    val feedFilter by viewModel.feedFilter.collectAsStateWithLifecycle()
    val likedIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val seenStoryIds by viewModel.seenStoryIds.collectAsStateWithLifecycle()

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
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .testTag("feed_filter_dropdown")
                        .clickable { showFilterDropdown = true }
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                ) {
                    LumoraWordmark(height = 28.dp)
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Filled.ExpandMore,
                        contentDescription = "Switch feed filter",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(18.dp),
                    )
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
                        text = { Text("Channels & Communities") },
                        leadingIcon = { Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        onClick = {
                            showFilterDropdown = false
                            onOpenChannelsHub()
                        },
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Notifications icon with unread dot
            IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier.testTag("top_notifications_button"),
            ) {
                Box {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = "Notifications",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(26.dp),
                    )
                    if (unreadNotifCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(LumoraHeartRed),
                        )
                    }
                }
            }

            // Direct Messages icon with badge
            IconButton(
                onClick = onOpenMessages,
                modifier = Modifier.testTag("top_messages_button"),
            ) {
                Box {
                    Icon(
                        imageVector = Icons.Outlined.Forum,
                        contentDescription = "Direct Messages",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(25.dp),
                    )
                    if (chats.isNotEmpty()) {
                        Surface(
                            color = LumoraHeartRed,
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(16.dp),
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

        HorizontalDivider(thickness = 0.6.dp, color = ext.hairlineBorder)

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
                                Icon(Icons.Filled.Campaign, contentDescription = null, tint = AuroraCyan)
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

                        if (filteredPosts.isEmpty()) {
                            item(key = "empty_feed") {
                                EmptyFeedHeroCard(
                                    filter = feedFilter,
                                    onCreatePost = onOpenCreatePost,
                                    onCreateStory = onOpenCreateStory,
                                    onExploreChannels = onOpenChannelsHub,
                                )
                            }
                        } else {
                            items(filteredPosts, key = { it.id }) { post ->
                                val authorProfile = publicProfiles.firstOrNull { it.userId == post.authorId }
                                val isFollowingAuthor = post.authorId in followingUids
                                PostCard(
                                    post = post,
                                    isOwnPost = post.authorId == viewModel.currentUserId,
                                    isLiked = post.id in likedIds,
                                    isSaved = post.id in savedPostIds,
                                    isFollowingAuthor = isFollowingAuthor,
                                    hasActiveStory = allActiveStories.any { it.authorId == post.authorId },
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
                                    onDoubleTapLike = { if (post.id !in likedIds) viewModel.toggleLike(post) },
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
                                )
                            }
                        }
                    }
                }
            }
        }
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
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "your_story") {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(72.dp)
                    .testTag("your_story_button")
                    .clickable(onClick = onYourStoryClick),
            ) {
                StoryRingAvatar(
                    avatarData = myProfile.avatarData,
                    fallbackInitial = myProfile.displayName.ifBlank { myProfile.username },
                    size = 62.dp,
                    ringState = if (myActiveStories.isNotEmpty()) StoryRingState.UNSEEN else StoryRingState.NONE,
                    showAddBadge = myActiveStories.isEmpty(),
                    onClick = if (myActiveStories.isNotEmpty()) onYourStoryClick else onAddStoryClick,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Your story",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = ext.secondaryText,
                )
            }
        }

        items(otherStoryGroups, key = { it.key }) { (_, stories) ->
            val first = stories.first()
            val allSeen = stories.all { it.id in seenStoryIds }
            val hasLive = stories.any { it.mediaType == "LIVE" }
            val isCloseFriend = first.audience == "CLOSE_FRIENDS" || first.authorId in closeFriendIds
            val ringState = when {
                hasLive -> StoryRingState.LIVE
                allSeen -> StoryRingState.SEEN
                isCloseFriend -> StoryRingState.CLOSE_FRIENDS
                else -> StoryRingState.UNSEEN
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(72.dp)
                    .clickable { onOpenOtherGroup(stories) },
            ) {
                StoryRingAvatar(
                    avatarData = first.authorAvatar,
                    fallbackInitial = first.authorUsername,
                    size = 62.dp,
                    ringState = ringState,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = first.authorUsername,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PostCard(
    post: Post,
    isOwnPost: Boolean,
    isLiked: Boolean,
    isSaved: Boolean,
    isFollowingAuthor: Boolean,
    hasActiveStory: Boolean,
    onAvatarClick: () -> Unit,
    onFollowClick: () -> Unit,
    onLikeClick: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit,
    onSaveLongClick: () -> Unit,
    onLikesCountClick: () -> Unit,
    onMoreClick: () -> Unit,
    onHashtagClick: (String) -> Unit,
    onMentionClick: (String) -> Unit,
) {
    val ext = LocalLumoraColors.current
    var captionExpanded by remember(post.id) { mutableStateOf(false) }
    var showTranslation by remember(post.id) { mutableStateOf(false) }
    val heartScale by animateFloatAsState(
        targetValue = if (isLiked) 1.15f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "heart_scale",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .testTag("post_card_${post.id}"),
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
                size = 34.dp,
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
                        VerifiedBadge(size = 13.dp)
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
                            tint = ext.secondaryText,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                    Text(
                        text = " · ${formatRelativeTime(post.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryText,
                    )
                }

                val subtitle = when {
                    post.paidPartnership -> "Paid partnership"
                    post.musicTitle.isNotBlank() -> "♪ ${post.musicTitle}" + if (post.musicArtist.isNotBlank()) " · ${post.musicArtist}" else ""
                    post.location.isNotBlank() -> post.location
                    else -> ""
                }
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (!isOwnPost && !isFollowingAuthor) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .clickable(onClick = onFollowClick)
                        .padding(end = 4.dp),
                ) {
                    Text(
                        text = "Follow",
                        style = MaterialTheme.typography.labelMedium,
                        color = LumoraBlue,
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

        // Media Carousel
        MediaCarousel(
            mediaUrls = post.mediaUrls,
            filterName = post.filterName,
            taggedUsers = post.taggedUsers,
            aspectRatio = post.aspectRatio,
            onDoubleTapLike = onDoubleTapLike,
            onTagClick = onMentionClick,
        )

        // Quote / Repost Embed Card
        if (post.quotedAuthorUsername.isNotBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .border(1.dp, ext.hairlineBorder, RoundedCornerShape(12.dp)),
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

        // Mini Music Bar if attached to Photo post
        if (post.musicTitle.isNotBlank() && post.postType != "REEL") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.MusicNote, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${post.musicTitle}${if (post.musicArtist.isNotBlank()) " — ${post.musicArtist}" else ""}",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Action Bar with inline engagement counters
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .testTag("like_button_${post.id}")
                    .clickable(onClick = onLikeClick)
                    .padding(horizontal = 6.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (isLiked) LumoraHeartRed else MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(26.dp).scale(heartScale),
                )
                if (!post.hideLikeCount && post.likesCount > 0L) {
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = formatCompactCount(post.likesCount),
                        style = TabularCounterStyle.copy(fontSize = 13.sp),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
            if (!post.commentsDisabled) {
                Spacer(Modifier.width(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .testTag("comment_button_${post.id}")
                        .clickable(onClick = onCommentClick)
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Comment",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(24.dp),
                    )
                    if (post.commentsCount > 0L) {
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = formatCompactCount(post.commentsCount),
                            style = TabularCounterStyle.copy(fontSize = 13.sp),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }
            Spacer(Modifier.width(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .testTag("share_button_${post.id}")
                    .clickable(onClick = onShareClick)
                    .padding(horizontal = 6.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Send,
                    contentDescription = "Share",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(23.dp),
                )
                if (post.sharesCount > 0L) {
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = formatCompactCount(post.sharesCount),
                        style = TabularCounterStyle.copy(fontSize = 13.sp),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .combinedClickable(
                        onClick = onSaveClick,
                        onLongClick = onSaveLongClick,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Save to collection",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(25.dp),
                )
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
