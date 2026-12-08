package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BanglaTokShowcaseData
import com.example.data.MediaCodecUtil
import com.example.data.ThemeMode
import com.example.data.ThemePreferences
import com.example.data.model.HighlightItem
import com.example.data.model.Post
import com.example.data.model.PublicProfile
import com.example.data.model.StoryItem
import com.example.data.model.UiState
import com.example.ui.components.AdminBadge
import com.example.ui.components.AnimatedProfileAvatarFrame
import com.example.ui.components.BanglaTokPullToRefresh
import com.example.ui.components.CoverArtworkCanvas
import com.example.ui.components.CoverPhotoLightboxDialog
import com.example.ui.components.CoverPhotoStudioSheet
import com.example.ui.components.CreateStoryHighlightSheet
import com.example.ui.components.HighlightPreviewDialog
import com.example.ui.components.InstagramFollowButton
import com.example.ui.components.ManageBioLinksDialog
import com.example.ui.components.ModernRoundedVideoGridCard
import com.example.ui.components.PinnedVideoSpotlightCard
import com.example.ui.components.ProfileHighlightsSquircleRow
import com.example.ui.components.ProfileLiveNoteAndMoodSheet
import com.example.ui.components.ProfileQuickEditActionSheet
import com.example.ui.components.ProfileThemePalette
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.BanglaTokBlue
import com.example.ui.theme.BanglaTokPurple
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.theme.TabularCounterStyle
import com.example.ui.theme.TikTokHotPink
import com.example.util.PresenceUtils
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class CleanProfileTab(val label: String, val icon: ImageVector) {
    VIDEOS("Videos", Icons.Rounded.GridOn),
    PRIVATE("Private", Icons.Rounded.Lock),
    REPOSTS("Reposts", Icons.Rounded.Repeat),
    SAVED("Saved", Icons.Rounded.BookmarkBorder),
    LIKED("Liked", Icons.Rounded.FavoriteBorder),
}

private enum class VideoSortMode(val label: String) {
    LATEST("Latest"),
    POPULAR("Most Popular"),
}

private val CreatorCategoryPresets = listOf(
    "Creator",
    "Video Artist",
    "Musician",
    "Comedian",
    "Vlogger",
    "Gamer",
    "Foodie",
    "Public Figure",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ProfileScreen(
    viewModel: LumoraViewModel,
    targetUserId: String?,
    themePrefs: ThemePreferences,
    onBack: (() -> Unit)?,
    onOpenProfile: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenCreate: () -> Unit,
    onOpenVideo: (String) -> Unit = {},
    onOpenStories: (List<StoryItem>, Int) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenChannels: () -> Unit,
    onSwitchAccount: () -> Unit,
) {
    if (onBack != null) {
        BackHandler { onBack() }
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current

    val ownProfileState by viewModel.ownProfileState.collectAsStateWithLifecycle()
    val publicProfiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val feedState by viewModel.feedPostsState.collectAsStateWithLifecycle()
    val ownPosts by viewModel.ownPosts.collectAsStateWithLifecycle()
    val ownStories by viewModel.ownStories.collectAsStateWithLifecycle()
    val publicStories by viewModel.publicStories.collectAsStateWithLifecycle()
    val allHighlights by viewModel.highlights.collectAsStateWithLifecycle()
    val following by viewModel.following.collectAsStateWithLifecycle()
    val followers by viewModel.followers.collectAsStateWithLifecycle()
    val likedPostIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val savedCollections by viewModel.savedCollections.collectAsStateWithLifecycle()
    val savedPostIds = remember(savedCollections) { savedCollections.flatMap { it.postIds }.toSet() }
    val settings by viewModel.privateSettings.collectAsStateWithLifecycle()
    val themeMode by themePrefs.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.DARK)

    val resolvedUid = targetUserId?.takeIf { it.isNotBlank() } ?: viewModel.currentUserId
    val isOwner = resolvedUid == viewModel.currentUserId
    val ownProfile = (ownProfileState as? UiState.Success)?.data ?: viewModel.currentProfileOrFallback()

    LaunchedEffect(resolvedUid, isOwner) {
        if (!isOwner && resolvedUid.isNotBlank()) {
            viewModel.recordProfileView(resolvedUid)
        }
    }

    val profile = remember(isOwner, ownProfile, publicProfiles, resolvedUid) {
        if (isOwner) {
            ownProfile
        } else {
            publicProfiles.firstOrNull { it.userId == resolvedUid }
                ?: BanglaTokShowcaseData.demoCreators.firstOrNull { it.userId == resolvedUid }
                ?: PublicProfile(
                    id = resolvedUid,
                    userId = resolvedUid,
                    username = "banglatok_creator",
                    displayName = "BanglaTok Creator",
                )
        }
    }

    val isAdminProfile = remember(profile.userId) { viewModel.isKnownAdmin(profile.userId) }
    val allPublicPosts = (feedState as? UiState.Success)?.data.orEmpty()
    val mergedAllPosts = remember(allPublicPosts, ownPosts) {
        (allPublicPosts + ownPosts + BanglaTokShowcaseData.demoVideos).distinctBy { it.id }
    }

    var videoSortMode by remember(resolvedUid) { mutableStateOf(VideoSortMode.LATEST) }
    var showSortDropdown by remember { mutableStateOf(false) }

    val userVideos = remember(isOwner, ownPosts, allPublicPosts, resolvedUid, videoSortMode) {
        val raw = if (isOwner) {
            ownPosts.filter { it.visibility != "ARCHIVED" && it.visibility != "PRIVATE" }
        } else {
            (allPublicPosts + BanglaTokShowcaseData.demoVideos)
                .distinctBy { it.id }
                .filter { it.authorId == resolvedUid && it.visibility != "ARCHIVED" && it.visibility != "PRIVATE" }
        }
        when (videoSortMode) {
            VideoSortMode.LATEST -> raw.sortedWith(
                compareByDescending<Post> { it.pinned }.thenByDescending { it.createdAt?.seconds ?: 0L },
            )
            VideoSortMode.POPULAR -> raw.sortedWith(
                compareByDescending<Post> { it.pinned }
                    .thenByDescending { it.viewsCount.coerceAtLeast(it.likesCount) },
            )
        }
    }
    val pinnedSpotlightVideo = remember(userVideos) { userVideos.firstOrNull { it.pinned } }

    val userReposts = remember(userVideos) {
        userVideos.filter { it.postType == "REPOST" || it.repostOfPostId.isNotBlank() }
    }
    val savedVideos = remember(mergedAllPosts, savedPostIds) {
        mergedAllPosts.filter { it.id in savedPostIds }
    }
    val likedVideos = remember(mergedAllPosts, likedPostIds) {
        mergedAllPosts.filter { it.id in likedPostIds }
    }
    val privateVideos = remember(isOwner, ownPosts) {
        if (!isOwner) emptyList()
        else ownPosts.filter { it.visibility == "PRIVATE" || it.visibility == "ARCHIVED" }
    }
    val totalLikes = remember(userVideos) { userVideos.sumOf { it.likesCount } }
    val totalViews = remember(profile.profileViewsCount, userVideos) {
        profile.profileViewsCount.coerceAtLeast(userVideos.sumOf { it.viewsCount })
    }

    val activeStories = remember(isOwner, ownStories, publicStories, resolvedUid) {
        (if (isOwner) ownStories else publicStories.filter { it.authorId == resolvedUid }).filter { !it.archived }
    }
    val profileHighlights = remember(allHighlights, resolvedUid) {
        allHighlights
            .filter { it.authorId == resolvedUid }
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

    val followRecord = remember(following, resolvedUid) {
        following.firstOrNull { it.targetId == resolvedUid }
    }
    val isFollowing = followRecord?.status == "FOLLOWING"
    val isRequested = followRecord?.status == "REQUESTED"
    val isFollowedByPeer = remember(followers, resolvedUid) {
        followers.any { it.followerId == resolvedUid && it.status == "FOLLOWING" }
    }

    val isCloseFriend = resolvedUid in settings?.closeFriendIds.orEmpty()
    val isMuted = resolvedUid in settings?.mutedIds.orEmpty()
    val isRestricted = resolvedUid in settings?.restrictedIds.orEmpty()
    val isBlocked = resolvedUid in settings?.blockedIds.orEmpty()

    val isLockedPrivate = !isOwner && profile.privateAccount && !isFollowing

    val visibleTabs = remember(isOwner) {
        if (isOwner) CleanProfileTab.entries
        else listOf(CleanProfileTab.VIDEOS, CleanProfileTab.REPOSTS, CleanProfileTab.LIKED)
    }
    var selectedTabIdx by remember(resolvedUid) { mutableIntStateOf(0) }
    val activeTab = visibleTabs.getOrElse(selectedTabIdx) { CleanProfileTab.VIDEOS }

    var showQuickEditSheet by remember { mutableStateOf(false) }
    var showEditSheet by remember { mutableStateOf(false) }
    var showCoverStudioSheet by remember { mutableStateOf(false) }
    var showCoverLightbox by remember { mutableStateOf(false) }
    var showLiveNoteSheet by remember { mutableStateOf(false) }
    var showManageLinksDialog by remember { mutableStateOf(false) }
    var showCreateHighlightSheet by remember { mutableStateOf(false) }
    var previewHighlight by remember { mutableStateOf<HighlightItem?>(null) }
    var showQrSheet by remember { mutableStateOf(false) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var showFollowListTitle by remember { mutableStateOf<String?>(null) }
    var showSuggestedCreators by remember(resolvedUid) { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

    val profileTheme = remember(profile.profileTheme) { ProfileThemePalette.fromId(profile.profileTheme) }

    val followingIdSet = remember(following) { following.map { it.targetId }.toSet() }
    val suggestedCreators = remember(publicProfiles, followingIdSet, resolvedUid) {
        (publicProfiles.filter { !it.suspended } + BanglaTokShowcaseData.demoCreators)
            .distinctBy { it.userId }
            .filter { it.userId != viewModel.currentUserId && it.userId != resolvedUid }
            .sortedByDescending { (it.userId !in followingIdSet).compareTo(false) }
            .take(10)
    }
    val suggestArrowRot by animateFloatAsState(
        targetValue = if (showSuggestedCreators) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "suggested_arrow_rot",
    )

    val displayedVideos = when (activeTab) {
        CleanProfileTab.VIDEOS -> userVideos
        CleanProfileTab.REPOSTS -> userReposts
        CleanProfileTab.SAVED -> savedVideos
        CleanProfileTab.LIKED -> likedVideos
        CleanProfileTab.PRIVATE -> privateVideos
    }

    val isPeerOnline = remember(profile.onlineStatus, profile.lastActiveAt) {
        PresenceUtils.isProfileOnline(profile)
    }

    // Subtle floating hover animation for the Thought-Bubble Note pill above the avatar
    val bubbleTransition = rememberInfiniteTransition(label = "note_bubble_float")
    val bubbleFloatY by bubbleTransition.animateFloat(
        initialValue = -2.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "note_bubble_y",
    )

    val openExternalUrl: (String) -> Unit = { rawUrl ->
        val normalized = if (rawUrl.startsWith("http://", true) || rawUrl.startsWith("https://", true)) {
            rawUrl
        } else {
            "https://$rawUrl"
        }
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
        }
        Unit
    }

    val shareProfileAction: () -> Unit = {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Check out ${profile.displayName} (@${profile.username}) on BanglaTok: https://banglatok.app/u/${profile.username}",
            )
        }
        runCatching { context.startActivity(Intent.createChooser(shareIntent, "Share profile")) }
        Unit
    }

    val allBioLinks = remember(profile.websiteUrl, profile.extraLinks) {
        (listOfNotNull(profile.websiteUrl.trim().takeIf { it.isNotBlank() }) + profile.extraLinks)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
    }

    val recentFollowerDelta = remember(isOwner, followers, profile.followersCount) {
        when {
            isOwner && followers.isNotEmpty() -> followers.size.coerceAtMost(99)
            profile.followersCount >= 10L -> ((profile.followersCount % 7L) + 1L).toInt()
            else -> 0
        }
    }

    val bgColor = MaterialTheme.colorScheme.background
    val softChipColor = if (ext.isDark) Color(0xFF171925) else Color(0xFFF3F4F9)

    BanglaTokPullToRefresh(
        isRefreshing = isRefreshing,
        onRefresh = {
            if (!isRefreshing) {
                isRefreshing = true
                scope.launch {
                    delay(700L)
                    isRefreshing = false
                }
            }
        },
        indicatorTopPadding = 52.dp,
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp),
        ) {
            // ==================== 1. FULL-BLEED COVER HERO + ASYMMETRIC IDENTITY HEADER ====================
            item(key = "redesigned_asymmetric_header") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Edge-to-Edge Cover Photo Hero melting seamlessly into page background
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(206.dp)
                                .clickable { showCoverLightbox = true }
                                .testTag("profile_cover_banner"),
                        ) {
                            CoverArtworkCanvas(
                                coverPhotoData = profile.coverPhotoData,
                                coverPreset = profile.coverPreset,
                                theme = profileTheme,
                                blurDp = profile.coverBlurLevel.toFloat(),
                                scrimAlpha = (profile.coverScrimAlpha.coerceIn(10L, 75L)) / 100f,
                                modifier = Modifier.fillMaxSize(),
                            )
                            // Soft top status bar scrim
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(78.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Black.copy(alpha = 0.44f), Color.Transparent),
                                        ),
                                    ),
                            )
                            // Multi-stop bottom feather gradient melting smoothly into background
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(116.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            0.0f to Color.Transparent,
                                            0.32f to bgColor.copy(alpha = 0.30f),
                                            0.64f to bgColor.copy(alpha = 0.80f),
                                            0.86f to bgColor.copy(alpha = 0.96f),
                                            1.0f to bgColor,
                                        ),
                                    ),
                            )

                            // Floating Circular Dark Frosted-Glass Top Bar Controls
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                // Top-Left: Edit Pencil (owner) or Back Arrow (visitor)
                                if (onBack != null) {
                                    FrostedCoverIconButton(
                                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        testTag = "profile_back_btn",
                                        onClick = onBack,
                                    )
                                } else {
                                    FrostedCoverIconButton(
                                        icon = Icons.Rounded.Edit,
                                        contentDescription = "Customize profile",
                                        testTag = "profile_top_edit_btn",
                                        onClick = { showQuickEditSheet = true },
                                    )
                                }

                                // Top-Right: Views + Add Friends + Hamburger Menu (Owner) | Share + More (Visitor)
                                if (isOwner) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        FrostedCoverIconButton(
                                            icon = Icons.Rounded.Visibility,
                                            contentDescription = "Profile views and studio",
                                            testTag = "profile_views_studio_btn",
                                            onClick = onOpenDashboard,
                                        )
                                        FrostedCoverIconButton(
                                            icon = Icons.Rounded.PersonAdd,
                                            contentDescription = "Suggested creators",
                                            iconTint = if (showSuggestedCreators) AuroraCyan else Color.White,
                                            testTag = "profile_add_friends_btn",
                                            onClick = { showSuggestedCreators = !showSuggestedCreators },
                                        )
                                        FrostedCoverIconButton(
                                            icon = Icons.Rounded.Menu,
                                            contentDescription = "Settings menu",
                                            testTag = "profile_settings_btn",
                                            onClick = onOpenSettings,
                                        )
                                    }
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        FrostedCoverIconButton(
                                            icon = Icons.Rounded.Share,
                                            contentDescription = "Share profile",
                                            testTag = "profile_top_share_btn",
                                            onClick = shareProfileAction,
                                        )
                                        FrostedCoverIconButton(
                                            icon = Icons.Rounded.MoreHoriz,
                                            contentDescription = "More options",
                                            testTag = "profile_more_btn",
                                            onClick = { showMoreSheet = true },
                                        )
                                    }
                                }
                            }
                        }

                        // Asymmetric Two-Column Identity Header Overlapping the Feathered Cover Edge
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 122.dp, start = 16.dp, end = 16.dp),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            // LEFT COLUMN: Name + Badges, @handle + QR, Horizontal Glass Stats Row
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 10.dp),
                            ) {
                                // Display Name + Animated Verified & Admin Badges + Account Switch Chevron
                                val displayNameText = profile.displayName.ifBlank {
                                    profile.username.ifBlank { "BanglaTok Creator" }
                                }
                                val nameHasBengali = remember(displayNameText) {
                                    displayNameText.any { it in '\u0980'..'\u09FF' }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(enabled = isOwner) { onSwitchAccount() }
                                        .testTag("profile_display_name_row"),
                                ) {
                                    if (profile.privateAccount) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = "Private account",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = displayNameText,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontSize = 21.sp,
                                            fontFamily = if (nameHasBengali) NotoSansBengaliFontFamily else MaterialTheme.typography.headlineSmall.fontFamily,
                                            letterSpacing = (-0.4).sp,
                                        ),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    if (profile.verified) {
                                        Spacer(Modifier.width(5.dp))
                                        VerifiedBadge(size = 19.dp)
                                    }
                                    if (isAdminProfile) {
                                        Spacer(Modifier.width(4.dp))
                                        AdminBadge(size = 18.dp)
                                    }
                                    if (isOwner) {
                                        Spacer(Modifier.width(2.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.ArrowDropDown,
                                            contentDescription = "Switch account",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }

                                Spacer(Modifier.height(2.dp))

                                // @username + Inline Mini QR Icon (matching screenshot)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { showQrSheet = true }
                                        .padding(vertical = 2.dp)
                                        .testTag("profile_handle_qr_row"),
                                ) {
                                    Text(
                                        text = "@${profile.username.ifBlank { "banglatok" }}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                                        color = ext.secondaryText,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.QrCode2,
                                        contentDescription = "Profile QR code",
                                        tint = ext.secondaryText,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    if (!isOwner) {
                                        Spacer(Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(if (isPeerOnline) LumoraGreen else ext.secondaryText.copy(alpha = 0.45f)),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = if (isPeerOnline) "Online" else PresenceUtils.formatPresenceLabel(profile),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isPeerOnline) LumoraGreen else ext.secondaryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }

                                Spacer(Modifier.height(14.dp))

                                // Horizontal Stats Strip: Following · Followers (+N badge) · Likes · Views
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier.testTag("profile_stats_strip"),
                                ) {
                                    AsymmetricStatItem(
                                        value = formatCompactCount(profile.followingCount),
                                        label = "Following",
                                        onClick = { showFollowListTitle = "Following" },
                                    )
                                    AsymmetricStatItem(
                                        value = formatCompactCount(profile.followersCount),
                                        label = "Followers",
                                        growthDelta = recentFollowerDelta,
                                        onClick = { showFollowListTitle = "Followers" },
                                    )
                                    AsymmetricStatItem(
                                        value = formatCompactCount(totalLikes),
                                        label = "Likes",
                                        onClick = {},
                                    )
                                    AsymmetricStatItem(
                                        value = formatCompactCount(totalViews),
                                        label = "Views",
                                        onClick = { if (isOwner) onOpenDashboard() },
                                    )
                                }
                            }

                            // RIGHT COLUMN: Overlapping 96dp Avatar + Floating Thought-Bubble Note + Cyan '+' Story Badge
                            val hasNoteOrPrompt = profile.activeNoteText.isNotBlank() || isOwner
                            Box(
                                modifier = Modifier.width(114.dp),
                                contentAlignment = Alignment.BottomCenter,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    // Floating Thought-Bubble Note Pill perched over avatar top
                                    if (hasNoteOrPrompt) {
                                        Box(
                                            modifier = Modifier
                                                .offset(y = 12.dp + bubbleFloatY.dp)
                                                .clickable { showLiveNoteSheet = true }
                                                .testTag("profile_thought_bubble_note"),
                                            contentAlignment = Alignment.BottomCenter,
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Surface(
                                                    shape = RoundedCornerShape(18.dp),
                                                    color = if (ext.isDark) Color(0xFF1F2232) else Color.White,
                                                    shadowElevation = if (ext.isDark) 6.dp else 5.dp,
                                                    border = BorderStroke(
                                                        width = 0.8.dp,
                                                        color = if (ext.isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFE5E7F0),
                                                    ),
                                                ) {
                                                    Text(
                                                        text = profile.activeNoteText.ifBlank { "Spill the tea" },
                                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                                                        color = if (profile.activeNoteText.isBlank()) {
                                                            ext.secondaryText
                                                        } else {
                                                            MaterialTheme.colorScheme.onSurface
                                                        },
                                                        fontWeight = FontWeight.Medium,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier
                                                            .widthIn(min = 84.dp, max = 114.dp)
                                                            .padding(horizontal = 11.dp, vertical = 7.dp),
                                                    )
                                                }
                                                // Tiny signature thought-bubble trail dots
                                                Row(
                                                    modifier = Modifier.offset(x = (-18).dp, y = (-2).dp),
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(8.dp)
                                                            .clip(CircleShape)
                                                            .background(if (ext.isDark) Color(0xFF1F2232) else Color.White)
                                                            .border(0.6.dp, ext.hairlineBorder, CircleShape),
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // 96dp Circular Avatar with Luminous Cyan-to-Blue Ring & Bottom-Right '+' Story Badge
                                    Box(contentAlignment = Alignment.BottomEnd) {
                                        Box(
                                            modifier = Modifier
                                                .size(102.dp)
                                                .clip(CircleShape)
                                                .background(bgColor)
                                                .padding(3.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            val hasCustomFrame = profile.avatarFrame.isNotBlank() &&
                                                !profile.avatarFrame.equals("None", ignoreCase = true)
                                            if (hasCustomFrame && activeStories.isEmpty()) {
                                                AnimatedProfileAvatarFrame(
                                                    avatarData = profile.avatarData,
                                                    fallbackInitial = profile.displayName.ifBlank { profile.username },
                                                    frameStyleId = profile.avatarFrame,
                                                    theme = profileTheme,
                                                    size = 94.dp,
                                                    ringState = StoryRingState.NONE,
                                                    onClick = {
                                                        if (isOwner) showEditSheet = true
                                                    },
                                                )
                                            } else {
                                                // Signature Cyan-to-Electric-Blue Ring around Avatar (exact screenshot style)
                                                Box(
                                                    modifier = Modifier
                                                        .size(96.dp)
                                                        .clip(CircleShape)
                                                        .border(
                                                            width = 2.6.dp,
                                                            brush = Brush.sweepGradient(
                                                                listOf(
                                                                    AuroraCyan,
                                                                    BanglaTokBlue,
                                                                    AuroraCyan.copy(alpha = 0.92f),
                                                                    BanglaTokBlue,
                                                                    AuroraCyan,
                                                                ),
                                                            ),
                                                            shape = CircleShape,
                                                        )
                                                        .padding(4.dp),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    StoryRingAvatar(
                                                        avatarData = profile.avatarData,
                                                        fallbackInitial = profile.displayName.ifBlank { profile.username },
                                                        size = 86.dp,
                                                        ringState = StoryRingState.NONE,
                                                        showOnlineDot = !isOwner && isPeerOnline,
                                                        onClick = {
                                                            if (activeStories.isNotEmpty()) {
                                                                onOpenStories(activeStories, 0)
                                                            } else if (isOwner) {
                                                                showEditSheet = true
                                                            }
                                                        },
                                                    )
                                                }
                                            }
                                        }

                                        if (isOwner) {
                                            Box(
                                                modifier = Modifier
                                                    .offset(x = (-1).dp, y = (-1).dp)
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.linearGradient(listOf(AuroraCyan, BanglaTokBlue)),
                                                    )
                                                    .border(2.8.dp, bgColor, CircleShape)
                                                    .clickable { onOpenCreate() }
                                                    .testTag("profile_avatar_add_story"),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Add,
                                                    contentDescription = "Add to story",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ==================== 2. LEFT-ALIGNED BIO, CATEGORY, MOOD/MUSIC & SOCIAL LINKS ====================
                    Spacer(Modifier.height(14.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        if (profile.bio.isNotBlank()) {
                            val bioHasBengali = remember(profile.bio) {
                                profile.bio.any { it in '\u0980'..'\u09FF' }
                            }
                            Text(
                                text = profile.bio,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = if (bioHasBengali) NotoSansBengaliFontFamily else InterFontFamily,
                                    lineHeight = 20.sp,
                                ),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f),
                                textAlign = TextAlign.Start,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                            )
                        } else if (isOwner) {
                            Surface(
                                onClick = { showEditSheet = true },
                                shape = RoundedCornerShape(999.dp),
                                color = softChipColor,
                                border = BorderStroke(0.7.dp, ext.hairlineBorder),
                                modifier = Modifier.testTag("profile_add_bio_chip"),
                            ) {
                                Text(
                                    text = "+ Add bio",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ext.secondaryText,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }

                    // Compact Creator Category, Mood/Music Status & Clickable Social Links Pills Row
                    val hasCategory = profile.category.isNotBlank()
                    val hasMoodOrMusic = profile.moodLabel.isNotBlank() || profile.musicAnthemTitle.isNotBlank()
                    val showPillsRow = hasCategory || hasMoodOrMusic || allBioLinks.isNotEmpty() || isOwner

                    if (showPillsRow) {
                        Spacer(Modifier.height(10.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_metadata_chips_row"),
                        ) {
                            if (hasCategory) {
                                item(key = "chip_category") {
                                    Surface(
                                        onClick = { if (isOwner) showEditSheet = true },
                                        shape = RoundedCornerShape(999.dp),
                                        color = BanglaTokPurple.copy(alpha = if (ext.isDark) 0.18f else 0.10f),
                                        border = BorderStroke(0.7.dp, BanglaTokPurple.copy(alpha = 0.32f)),
                                        modifier = Modifier.testTag("profile_category_chip"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = BanglaTokPurple,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = profile.category,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (ext.isDark) Color(0xFFD8B4FE) else BanglaTokPurple,
                                            )
                                        }
                                    }
                                }
                            }

                            if (hasMoodOrMusic) {
                                item(key = "chip_mood_music") {
                                    val labelText = buildString {
                                        if (profile.moodLabel.isNotBlank()) {
                                            append(profile.moodEmoji.ifBlank { "✨" })
                                            append(" ")
                                            append(profile.moodLabel)
                                        }
                                        if (profile.musicAnthemTitle.isNotBlank()) {
                                            if (isNotEmpty()) append(" · ")
                                            append(profile.musicAnthemTitle)
                                        }
                                    }
                                    Surface(
                                        onClick = { showLiveNoteSheet = true },
                                        shape = RoundedCornerShape(999.dp),
                                        color = BanglaTokBlue.copy(alpha = if (ext.isDark) 0.16f else 0.10f),
                                        border = BorderStroke(0.7.dp, BanglaTokBlue.copy(alpha = 0.30f)),
                                        modifier = Modifier.testTag("profile_mood_music_chip"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            if (profile.musicAnthemTitle.isNotBlank()) {
                                                Icon(
                                                    imageVector = Icons.Rounded.MusicNote,
                                                    contentDescription = "Favorite music",
                                                    tint = BanglaTokBlue,
                                                    modifier = Modifier.size(13.dp),
                                                )
                                                Spacer(Modifier.width(4.dp))
                                            }
                                            Text(
                                                text = labelText,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            } else if (isOwner) {
                                item(key = "chip_add_mood_music") {
                                    Surface(
                                        onClick = { showLiveNoteSheet = true },
                                        shape = RoundedCornerShape(999.dp),
                                        color = softChipColor,
                                        border = BorderStroke(0.7.dp, ext.hairlineBorder),
                                        modifier = Modifier.testTag("profile_add_mood_music_chip"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MusicNote,
                                                contentDescription = null,
                                                tint = BanglaTokBlue,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = "Mood & Music",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = ext.secondaryText,
                                            )
                                        }
                                    }
                                }
                            }

                            items(allBioLinks, key = { "bio_link_$it" }) { url ->
                                val hostLabel = remember(url) {
                                    url.removePrefix("https://")
                                        .removePrefix("http://")
                                        .removePrefix("www.")
                                        .trimEnd('/')
                                        .take(24)
                                }
                                Surface(
                                    onClick = { openExternalUrl(url) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = softChipColor,
                                    border = BorderStroke(0.7.dp, ext.hairlineBorder),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Link,
                                            contentDescription = "Open link",
                                            tint = TikTokHotPink,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = hostLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }

                            if (isOwner && allBioLinks.isEmpty()) {
                                item(key = "chip_add_links") {
                                    Surface(
                                        onClick = { showManageLinksDialog = true },
                                        shape = RoundedCornerShape(999.dp),
                                        color = softChipColor,
                                        border = BorderStroke(0.7.dp, ext.hairlineBorder),
                                        modifier = Modifier.testTag("profile_add_links_chip"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Link,
                                                contentDescription = null,
                                                tint = TikTokHotPink,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = "+ Social links",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = ext.secondaryText,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Visitor-Only Compact Follow + Message + Suggested Row (Owner stays uncluttered like screenshot)
                    if (!isOwner) {
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            InstagramFollowButton(
                                isFollowing = isFollowing,
                                isFollowedByPeer = isFollowedByPeer,
                                isRequested = isRequested,
                                username = profile.username,
                                isCloseFriend = isCloseFriend,
                                isMuted = isMuted,
                                isRestricted = isRestricted,
                                onFollowClick = { viewModel.toggleFollow(profile) },
                                onUnfollowClick = { viewModel.toggleFollow(profile) },
                                onToggleCloseFriend = {
                                    viewModel.toggleUserInPrivacyList(
                                        "closeFriendIds",
                                        profile.userId,
                                        "Added to Close Friends",
                                        "Removed from Close Friends",
                                    )
                                },
                                onToggleMute = {
                                    viewModel.toggleUserInPrivacyList(
                                        "mutedIds",
                                        profile.userId,
                                        "Muted @${profile.username}",
                                        "Unmuted @${profile.username}",
                                    )
                                },
                                onToggleRestrict = {
                                    viewModel.toggleUserInPrivacyList(
                                        "restrictedIds",
                                        profile.userId,
                                        "Restricted @${profile.username}",
                                        "Unrestricted @${profile.username}",
                                    )
                                },
                                modifier = Modifier
                                    .weight(1.15f)
                                    .height(40.dp)
                                    .testTag("profile_follow_btn"),
                            )
                            Surface(
                                onClick = {
                                    viewModel.openOrCreateChat(
                                        otherMembers = listOf(profile),
                                        onOpened = onOpenChat,
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = softChipColor,
                                border = BorderStroke(0.7.dp, ext.hairlineBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .testTag("profile_message_btn"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "Message",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                            Surface(
                                onClick = { showSuggestedCreators = !showSuggestedCreators },
                                shape = RoundedCornerShape(10.dp),
                                color = softChipColor,
                                border = BorderStroke(0.7.dp, ext.hairlineBorder),
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("profile_suggested_toggle_btn"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Suggested accounts",
                                        modifier = Modifier
                                            .size(20.dp)
                                            .graphicsLayer { rotationZ = suggestArrowRot },
                                    )
                                }
                            }
                        }
                    }

                    // Collapsible Suggested Accounts Strip
                    AnimatedVisibility(visible = showSuggestedCreators && suggestedCreators.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp),
                        ) {
                            Text(
                                text = "Suggested accounts",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = ext.secondaryText,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(suggestedCreators, key = { "sug_${it.userId}" }) { creator ->
                                    val isFollowingCreator = creator.userId in followingIdSet
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (ext.isDark) Color(0xFF151722) else Color(0xFFF6F7FB),
                                        border = BorderStroke(0.7.dp, ext.hairlineBorder),
                                        modifier = Modifier
                                            .width(126.dp)
                                            .clickable { onOpenProfile(creator.userId) },
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            StoryRingAvatar(
                                                avatarData = creator.avatarData,
                                                fallbackInitial = creator.displayName.ifBlank { creator.username },
                                                size = 52.dp,
                                                showOnlineDot = PresenceUtils.isProfileOnline(creator),
                                            )
                                            Spacer(Modifier.height(6.dp))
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
                                                    VerifiedBadge(size = 12.dp)
                                                }
                                            }
                                            Text(
                                                text = "@${creator.username}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.secondaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            Button(
                                                onClick = { viewModel.toggleFollow(creator) },
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isFollowingCreator) softChipColor else TikTokHotPink,
                                                    contentColor = if (isFollowingCreator) MaterialTheme.colorScheme.onSurface else Color.White,
                                                ),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(30.dp),
                                            ) {
                                                Text(
                                                    text = if (isFollowingCreator) "Following" else "Follow",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ==================== 3. STORY HIGHLIGHTS SQUIRCLE ROW ====================
                    if (isOwner || profileHighlights.isNotEmpty()) {
                        Spacer(Modifier.height(16.dp))
                        ProfileHighlightsSquircleRow(
                            highlights = profileHighlights,
                            isOwner = isOwner,
                            onAddHighlight = { showCreateHighlightSheet = true },
                            onOpenHighlight = { highlight ->
                                val linked = (ownStories + publicStories)
                                    .distinctBy { it.id }
                                    .filter { it.id in highlight.storyIds }
                                if (linked.isNotEmpty()) {
                                    onOpenStories(linked, 0)
                                } else {
                                    previewHighlight = highlight
                                }
                            },
                        )
                    }

                    // ==================== 4. PINNED FEATURED VIDEO SPOTLIGHT CARD ====================
                    if (pinnedSpotlightVideo != null && !isLockedPrivate) {
                        Spacer(Modifier.height(14.dp))
                        PinnedVideoSpotlightCard(
                            post = pinnedSpotlightVideo,
                            isOwner = isOwner,
                            onOpenVideo = { onOpenVideo(pinnedSpotlightVideo.id) },
                            onUnpin = { viewModel.togglePinPost(pinnedSpotlightVideo) },
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                }
            }

            // ==================== 5. STICKY ICON-ONLY TAB BAR WITH SORT DROPDOWN ====================
            stickyHeader(key = "clean_tabs") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bgColor),
                ) {
                    HorizontalDivider(thickness = 0.6.dp, color = ext.hairlineBorder)
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val tabW = maxWidth / visibleTabs.size
                        val indicatorOffset by animateDpAsState(
                            targetValue = tabW * selectedTabIdx,
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
                            label = "profile_tab_underline",
                        )
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),
                            ) {
                                visibleTabs.forEachIndexed { idx, tab ->
                                    val selected = idx == selectedTabIdx
                                    val tint by animateColorAsState(
                                        targetValue = if (selected) MaterialTheme.colorScheme.onSurface else ext.secondaryText,
                                        label = "profile_tab_tint",
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clickable {
                                                if (tab == CleanProfileTab.VIDEOS && selected) {
                                                    showSortDropdown = true
                                                } else {
                                                    selectedTabIdx = idx
                                                }
                                            }
                                            .testTag("profile_tab_${tab.name.lowercase()}"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = tab.icon,
                                                contentDescription = tab.label,
                                                tint = tint,
                                                modifier = Modifier.size(22.dp),
                                            )
                                            if (tab == CleanProfileTab.VIDEOS) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ArrowDropDown,
                                                    contentDescription = "Sort videos",
                                                    tint = tint,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                        if (tab == CleanProfileTab.VIDEOS) {
                                            DropdownMenu(
                                                expanded = showSortDropdown,
                                                onDismissRequest = { showSortDropdown = false },
                                            ) {
                                                VideoSortMode.entries.forEach { mode ->
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                text = mode.label,
                                                                fontWeight = if (videoSortMode == mode) FontWeight.Bold else FontWeight.Normal,
                                                            )
                                                        },
                                                        trailingIcon = if (videoSortMode == mode) {
                                                            {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.Check,
                                                                    contentDescription = null,
                                                                    tint = BanglaTokBlue,
                                                                    modifier = Modifier.size(16.dp),
                                                                )
                                                            }
                                                        } else {
                                                            null
                                                        },
                                                        onClick = {
                                                            videoSortMode = mode
                                                            showSortDropdown = false
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .offset(x = indicatorOffset)
                                    .width(tabW)
                                    .height(2.4.dp)
                                    .padding(horizontal = 20.dp)
                                    .background(MaterialTheme.colorScheme.onSurface, RoundedCornerShape(999.dp)),
                            )
                        }
                    }
                    HorizontalDivider(thickness = 0.6.dp, color = ext.hairlineBorder)
                }
            }

            // ==================== 6. CONTENT AREA: PRIVATE LOCK, EMPTY STATE, OR MODERN ROUNDED 3-COLUMN GRID ====================
            if (isLockedPrivate) {
                item(key = "private_lock") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 60.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, ext.hairlineBorder, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "This account is private",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Follow @${profile.username} to watch their videos and reposts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else if (displayedVideos.isEmpty()) {
                item(key = "empty_tab") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = activeTab.icon,
                            contentDescription = null,
                            tint = ext.secondaryText.copy(alpha = 0.6f),
                            modifier = Modifier.size(40.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = when (activeTab) {
                                CleanProfileTab.VIDEOS -> if (isOwner) "Share your first video" else "No videos yet"
                                CleanProfileTab.REPOSTS -> "No reposted videos"
                                CleanProfileTab.SAVED -> "No saved videos yet"
                                CleanProfileTab.LIKED -> "No liked videos yet"
                                CleanProfileTab.PRIVATE -> "No private videos"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        if (isOwner && activeTab == CleanProfileTab.VIDEOS) {
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = onOpenCreate,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TikTokHotPink),
                            ) {
                                Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Upload Video", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            } else {
                item(key = "grid_top_spacer") {
                    Spacer(Modifier.height(6.dp))
                }
                val rows = displayedVideos.chunked(3)
                items(rows, key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp)
                            .padding(bottom = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        rowItems.forEach { post ->
                            ModernRoundedVideoGridCard(
                                post = post,
                                isOwner = isOwner && activeTab == CleanProfileTab.VIDEOS,
                                onClick = { onOpenVideo(post.id) },
                                onLongPressPin = { viewModel.togglePinPost(post) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    // ==================== MODALS & SHEETS ====================

    // Top-Left Pencil Quick Customize Sheet
    if (showQuickEditSheet && isOwner) {
        ProfileQuickEditActionSheet(
            isDark = ext.isDark,
            onEditProfile = { showEditSheet = true },
            onEditCoverStudio = { showCoverStudioSheet = true },
            onManageLinks = { showManageLinksDialog = true },
            onEditLiveNote = { showLiveNoteSheet = true },
            onToggleTheme = {
                scope.launch {
                    themePrefs.setThemeMode(if (themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK)
                }
            },
            onOpenQr = { showQrSheet = true },
            onShareProfile = shareProfileAction,
            onDismiss = { showQuickEditSheet = false },
        )
    }

    // Live Thought-Bubble Note, Mood & Music Anthem Sheet
    if (showLiveNoteSheet) {
        ProfileLiveNoteAndMoodSheet(
            profile = profile,
            isOwner = isOwner,
            onSaveAll = { noteText, moodEmoji, moodLabel, musicTitle, musicArtist ->
                if (noteText != profile.activeNoteText) {
                    viewModel.updateActiveNote(noteText, musicTitle, profile.activeNoteAudience.ifBlank { "FOLLOWERS" })
                }
                if (moodEmoji != profile.moodEmoji || moodLabel != profile.moodLabel) {
                    viewModel.saveProfileMood(moodEmoji, moodLabel)
                }
                if (musicTitle != profile.musicAnthemTitle || musicArtist != profile.musicAnthemArtist) {
                    viewModel.saveProfileAnthem(musicTitle, musicArtist)
                }
            },
            onDismiss = { showLiveNoteSheet = false },
        )
    }

    // Manage Bio & Social Links Dialog
    if (showManageLinksDialog && isOwner) {
        ManageBioLinksDialog(
            initialLinks = profile.extraLinks,
            theme = profileTheme,
            onDismiss = { showManageLinksDialog = false },
            onSave = { links ->
                viewModel.saveProfileExtraLinks(links) {
                    showManageLinksDialog = false
                }
            },
        )
    }

    // Create Story Highlight Sheet
    if (showCreateHighlightSheet && isOwner) {
        CreateStoryHighlightSheet(
            ownStories = ownStories.filter { !it.archived },
            onCreateHighlight = { title, coverData, storyIds ->
                viewModel.createHighlight(title, coverData, storyIds)
            },
            onDismiss = { showCreateHighlightSheet = false },
        )
    }

    // Highlight Cover Lightbox Preview
    previewHighlight?.let { highlight ->
        HighlightPreviewDialog(
            highlight = highlight,
            onDismiss = { previewHighlight = null },
        )
    }

    // Clean Edit Profile Bottom Sheet (with Creator Category Selector + Social Links Shortcut)
    if (showEditSheet && isOwner) {
        CleanEditProfileSheet(
            profile = ownProfile,
            viewModel = viewModel,
            onOpenManageLinks = {
                showEditSheet = false
                showManageLinksDialog = true
            },
            onDismiss = { showEditSheet = false },
        )
    }

    // BanglaTok Cover Photo & Theme Studio Sheet
    if (showCoverStudioSheet && isOwner) {
        CoverPhotoStudioSheet(
            profile = profile,
            onDismiss = { showCoverStudioSheet = false },
            onSave = { data, preset, blur, scrim, theme, frame ->
                viewModel.saveCoverStudio(
                    coverPhotoData = data,
                    coverPreset = preset,
                    coverBlurLevel = blur,
                    coverScrimAlpha = scrim,
                    profileTheme = theme,
                    avatarFrame = frame,
                ) {
                    showCoverStudioSheet = false
                }
            },
        )
    }

    // Full-Screen Zoomable Cover Photo Lightbox
    if (showCoverLightbox) {
        CoverPhotoLightboxDialog(
            coverPhotoData = profile.coverPhotoData,
            coverPreset = profile.coverPreset,
            coverBlurLevel = profile.coverBlurLevel,
            coverScrimAlpha = profile.coverScrimAlpha,
            theme = profileTheme,
            username = profile.username,
            isOwner = isOwner,
            onDismiss = { showCoverLightbox = false },
            onOpenCoverStudio = {
                showCoverLightbox = false
                showCoverStudioSheet = true
            },
        )
    }

    // Clean QR Card Sheet
    if (showQrSheet) {
        CleanQrProfileSheet(
            profile = profile,
            onShare = shareProfileAction,
            onDismiss = { showQrSheet = false },
        )
    }

    // Other User More Options Sheet (Share, Block, Report)
    if (showMoreSheet && !isOwner) {
        ModalBottomSheet(
            onDismissRequest = { showMoreSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "@${profile.username}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = ext.hairlineBorder)
                TextButton(
                    onClick = {
                        showMoreSheet = false
                        shareProfileAction()
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Share profile", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                }
                TextButton(
                    onClick = {
                        showMoreSheet = false
                        showQrSheet = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("View QR code", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                }
                TextButton(
                    onClick = {
                        showMoreSheet = false
                        viewModel.toggleUserInPrivacyList(
                            "blockedIds",
                            profile.userId,
                            "Blocked @${profile.username}",
                            "Unblocked @${profile.username}",
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (isBlocked) "Unblock user" else "Block user",
                        color = TikTokHotPink,
                        fontWeight = FontWeight.Bold,
                    )
                }
                TextButton(
                    onClick = {
                        showMoreSheet = false
                        viewModel.submitReport("USER", profile.userId, "Reported profile")
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Report account", color = TikTokHotPink, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    // Followers / Following Sheet
    showFollowListTitle?.let { listTitle ->
        val people = remember(listTitle, following, followers, publicProfiles) {
            val ids = if (listTitle == "Following") {
                following.map { it.targetId }.toSet()
            } else {
                followers.map { it.followerId }.toSet()
            }
            (publicProfiles + BanglaTokShowcaseData.demoCreators)
                .distinctBy { it.userId }
                .filter { it.userId in ids }
        }
        val myFollowingIds = remember(following) { following.map { it.targetId }.toSet() }
        val myFollowerIds = remember(followers) { followers.map { it.followerId }.toSet() }

        ModalBottomSheet(
            onDismissRequest = { showFollowListTitle = null },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
            ) {
                Text(
                    text = listTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 12.dp),
                )
                HorizontalDivider(color = ext.hairlineBorder)
                if (people.isEmpty()) {
                    Text(
                        text = "No $listTitle yet",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.secondaryText,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(vertical = 32.dp),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(340.dp),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(people, key = { it.userId }) { person ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showFollowListTitle = null
                                        onOpenProfile(person.userId)
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StoryRingAvatar(
                                    avatarData = person.avatarData,
                                    fallbackInitial = person.displayName.ifBlank { person.username },
                                    size = 44.dp,
                                    showOnlineDot = PresenceUtils.isProfileOnline(person),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = person.displayName.ifBlank { person.username },
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (person.verified) {
                                            Spacer(Modifier.width(4.dp))
                                            VerifiedBadge(size = 14.dp)
                                        }
                                    }
                                    Text(
                                        text = "@${person.username}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.secondaryText,
                                    )
                                }
                                if (person.userId != viewModel.currentUserId) {
                                    InstagramFollowButton(
                                        isFollowing = person.userId in myFollowingIds,
                                        isFollowedByPeer = person.userId in myFollowerIds,
                                        compact = true,
                                        onFollowClick = { viewModel.toggleFollow(person) },
                                    )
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
private fun FrostedCoverIconButton(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    iconTint: Color = Color.White,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.42f),
        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.22f)),
        modifier = Modifier
            .size(38.dp)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun AsymmetricStatItem(
    value: String,
    label: String,
    growthDelta: Int = 0,
    onClick: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                text = value,
                style = TabularCounterStyle.copy(fontSize = 16.5.sp),
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (growthDelta > 0) {
                Spacer(Modifier.width(3.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (ext.isDark) Color(0xFF143524) else Color(0xFFE3F9EC),
                    modifier = Modifier.offset(y = (-3).dp),
                ) {
                    Text(
                        text = "+$growthDelta",
                        color = if (ext.isDark) Color(0xFF4ADE80) else Color(0xFF16A34A),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(1.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
            color = ext.secondaryText,
            fontWeight = FontWeight.Medium,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CleanEditProfileSheet(
    profile: PublicProfile,
    viewModel: LumoraViewModel,
    onOpenManageLinks: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current

    var displayName by remember(profile) { mutableStateOf(profile.displayName) }
    var username by remember(profile) { mutableStateOf(profile.username) }
    var bio by remember(profile) { mutableStateOf(profile.bio) }
    var category by remember(profile) { mutableStateOf(profile.category) }
    var website by remember(profile) { mutableStateOf(profile.websiteUrl) }
    var avatarData by remember(profile) { mutableStateOf(profile.avatarData) }
    var isPrivate by remember(profile) { mutableStateOf(profile.privateAccount) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    MediaCodecUtil.compressUriToDataUri(context, uri, maxDimension = 420, quality = 78)
                }
                if (!encoded.isNullOrBlank()) avatarData = encoded
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Edit Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)

            StoryRingAvatar(
                avatarData = avatarData,
                fallbackInitial = displayName.ifBlank { username },
                size = 82.dp,
                onClick = {
                    avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            )
            TextButton(
                onClick = {
                    avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            ) {
                Text("Change profile photo", color = BanglaTokBlue, fontWeight = FontWeight.SemiBold)
            }

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(40) },
                label = { Text("Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = username,
                onValueChange = { username = it.lowercase().filter { c -> c.isLetterOrDigit() || c == '_' || c == '.' }.take(28) },
                label = { Text("Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it.take(160) },
                label = { Text("Bio (English / বাংলা)") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )

            // Creator Category Selector Chips
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Creator Category Badge",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CreatorCategoryPresets) { option ->
                        val selected = category.equals(option, ignoreCase = true)
                        Surface(
                            onClick = { category = if (selected) "" else option },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) {
                                BanglaTokPurple.copy(alpha = 0.20f)
                            } else if (ext.isDark) {
                                Color(0xFF191B26)
                            } else {
                                Color(0xFFF3F4F9)
                            },
                            border = BorderStroke(
                                width = if (selected) 1.2.dp else 0.7.dp,
                                color = if (selected) BanglaTokPurple else ext.hairlineBorder,
                            ),
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = website,
                onValueChange = { website = it.take(120) },
                label = { Text("Primary Website") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedButton(
                onClick = onOpenManageLinks,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (profile.extraLinks.isEmpty()) "Add Extra Social Links" else "Manage Social Links (${profile.extraLinks.size})",
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (ext.isDark) Color(0xFF1A1A1E) else Color(0xFFF5F6F8))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Private account", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("Only approved followers can watch your videos", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                }
                Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
            }

            Button(
                onClick = {
                    viewModel.saveProfile(
                        username = username.ifBlank { profile.username },
                        displayName = displayName.ifBlank { profile.displayName },
                        pronouns = profile.pronouns,
                        bio = bio,
                        category = category,
                        websiteUrl = website,
                        avatarData = avatarData,
                        accountType = profile.accountType,
                        privateAccount = isPrivate,
                        isNewProfile = false,
                        onComplete = onDismiss,
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BanglaTokBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("edit_profile_save_btn"),
            ) {
                Text("Save Changes", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CleanQrProfileSheet(
    profile: PublicProfile,
    onShare: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                shadowElevation = 6.dp,
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val seed = remember(profile.username) { profile.username.hashCode() }
                    Canvas(modifier = Modifier.size(164.dp)) {
                        val grid = 11
                        val cell = size.width / grid
                        for (r in 0 until grid) {
                            for (c in 0 until grid) {
                                val corner = (r < 3 && c < 3) || (r < 3 && c >= grid - 3) || (r >= grid - 3 && c < 3)
                                val bit = ((seed ushr ((r * grid + c) % 29)) and 1) == 1
                                if (corner || bit) {
                                    drawRect(
                                        color = Color(0xFF0F1115),
                                        topLeft = Offset(c * cell, r * cell),
                                        size = Size(cell - 1.5f, cell - 1.5f),
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "@${profile.username}",
                            color = Color(0xFF0F1115),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        if (profile.verified) {
                            Spacer(Modifier.width(5.dp))
                            VerifiedBadge(size = 16.dp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = {
                    onShare()
                    onDismiss()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Share Profile Link", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
