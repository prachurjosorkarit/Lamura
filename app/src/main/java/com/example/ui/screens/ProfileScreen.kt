package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonPin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MediaCodecUtil
import com.example.data.ThemePreferences
import com.example.data.model.AccountType
import com.example.data.model.Post
import com.example.data.model.PublicProfile
import com.example.data.model.SavedCollection
import com.example.data.model.StoryItem
import com.example.data.model.UiState
import com.example.ui.components.AdminBadge
import com.example.ui.components.AdminCrownPill
import com.example.ui.components.AnimatedProfileAvatarFrame
import com.example.ui.components.BadgeDetailSheet
import com.example.ui.components.CoverPhotoLightboxDialog
import com.example.ui.components.CoverPhotoStudioSheet
import com.example.ui.components.CreatorBadge
import com.example.ui.components.CreatorBadgesStrip
import com.example.ui.components.HolographicProfileQrDialog
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LumoraDualToneIcon
import com.example.ui.components.LumoraIconType
import com.example.ui.components.LumoraJewelVerifiedBadge
import com.example.ui.components.LumoraLogoMark
import com.example.ui.components.LumoraMediaSurface
import com.example.ui.components.ManageBioLinksDialog
import com.example.ui.components.MediaCarousel
import com.example.ui.components.ParallaxCoverHeroCanvas
import com.example.ui.components.PinnedShowcaseStrip
import com.example.ui.components.ProfileAnthemEditorDialog
import com.example.ui.components.ProfileInsightsCard
import com.example.ui.components.ProfileMoodChip
import com.example.ui.components.ProfileMoodComposerDialog
import com.example.ui.components.ProfileMusicAnthemBar
import com.example.ui.components.ProfileThemePalette
import com.example.ui.components.RichBioLinksStrip
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.computeCreatorBadges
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

private enum class ProfileTab(val label: String) {
    VIDEOS("Videos"),
    REPOSTS("Reposts"),
    SAVED("Saved"),
    LIKED("Liked"),
    PRIVATE("Private"),
}

@OptIn(ExperimentalMaterial3Api::class)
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
    val ext = LocalLumoraColors.current
    val ownProfileState by viewModel.ownProfileState.collectAsStateWithLifecycle()
    val publicProfiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val privateSettings by viewModel.privateSettings.collectAsStateWithLifecycle()
    val feedState by viewModel.feedPostsState.collectAsStateWithLifecycle()
    val ownPosts by viewModel.ownPosts.collectAsStateWithLifecycle()
    val publicStories by viewModel.publicStories.collectAsStateWithLifecycle()
    val ownStories by viewModel.ownStories.collectAsStateWithLifecycle()
    val highlights by viewModel.highlights.collectAsStateWithLifecycle()
    val following by viewModel.following.collectAsStateWithLifecycle()
    val followers by viewModel.followers.collectAsStateWithLifecycle()
    val savedCollections by viewModel.savedCollections.collectAsStateWithLifecycle()
    val likedPostIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val knownAccounts by themePrefs.knownAccounts.collectAsStateWithLifecycle(initialValue = emptyList())

    val isOwner = targetUserId.isNullOrBlank() || targetUserId == viewModel.currentUserId
    val resolvedUid = if (isOwner) viewModel.currentUserId else targetUserId!!
    val isAdminState by viewModel.isAdminState.collectAsStateWithLifecycle()
    val adminRoster by viewModel.adminRoster.collectAsStateWithLifecycle()
    val isProfileAdmin = remember(isOwner, isAdminState, adminRoster, resolvedUid) {
        (isOwner && isAdminState) || adminRoster.any { it.targetUid.isNotBlank() && it.targetUid == resolvedUid }
    }
    val profile = remember(ownProfileState, publicProfiles, resolvedUid, isOwner) {
        if (isOwner) {
            (ownProfileState as? UiState.Success)?.data ?: viewModel.currentProfileOrFallback()
        } else {
            publicProfiles.firstOrNull { it.userId == resolvedUid }
                ?: com.example.data.BanglaTokShowcaseData.demoCreators.firstOrNull { it.userId == resolvedUid }
                ?: PublicProfile(
                    id = resolvedUid,
                    userId = resolvedUid,
                    username = "banglatok_user",
                    displayName = "BanglaTok Creator",
                )
        }
    }

    val allPublicPosts = (feedState as? UiState.Success)?.data.orEmpty()
    val mergedAllPosts = remember(allPublicPosts, ownPosts) {
        (allPublicPosts + ownPosts + com.example.data.BanglaTokShowcaseData.demoVideos).distinctBy { it.id }
    }
    val userPosts = remember(isOwner, ownPosts, allPublicPosts, resolvedUid) {
        val raw = if (isOwner) ownPosts.filter { it.visibility != "ARCHIVED" && it.visibility != "PRIVATE" }
        else (allPublicPosts + com.example.data.BanglaTokShowcaseData.demoVideos)
            .distinctBy { it.id }
            .filter { it.authorId == resolvedUid && it.visibility != "ARCHIVED" }
        raw.sortedWith(compareByDescending<Post> { it.pinned }.thenByDescending { it.createdAt?.seconds ?: 0L })
    }
    val userPrivatePosts = remember(isOwner, ownPosts) {
        if (!isOwner) emptyList()
        else ownPosts.filter { it.visibility == "PRIVATE" || it.visibility == "ARCHIVED" }
    }
    val userReposts = remember(userPosts) {
        userPosts.filter { it.postType == "REPOST" || it.repostOfPostId.isNotBlank() }
    }
    val likedPosts = remember(mergedAllPosts, likedPostIds) {
        mergedAllPosts.filter { it.id in likedPostIds }
    }
    val totalLikesReceived = remember(userPosts) {
        userPosts.sumOf { it.likesCount }
    }

    val userStories = remember(isOwner, ownStories, publicStories, resolvedUid) {
        val src = if (isOwner) ownStories else publicStories.filter { it.authorId == resolvedUid }
        src.filter { !it.archived }
    }
    val userHighlights = remember(highlights, resolvedUid) {
        highlights.filter { it.authorId == resolvedUid }
    }

    val isFollowingTarget = remember(following, resolvedUid) {
        following.any { it.targetId == resolvedUid && it.status == "FOLLOWING" }
    }
    val isRequestedTarget = remember(following, resolvedUid) {
        following.any { it.targetId == resolvedUid && it.status == "REQUESTED" }
    }
    val isPrivateLockedForVisitor = !isOwner && profile.privateAccount && !isFollowingTarget
    val isCloseFriend = privateSettings?.closeFriendIds?.contains(resolvedUid) == true
    val isFavorite = privateSettings?.favoriteIds?.contains(resolvedUid) == true
    val isMuted = privateSettings?.mutedIds?.contains(resolvedUid) == true
    val isRestricted = privateSettings?.restrictedIds?.contains(resolvedUid) == true
    val isBlocked = privateSettings?.blockedIds?.contains(resolvedUid) == true

    var selectedTab by remember { mutableStateOf(ProfileTab.VIDEOS) }
    var selectedCollectionIdx by remember { mutableIntStateOf(0) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showShareQr by remember { mutableStateOf(false) }
    var showCoverStudio by remember { mutableStateOf(false) }
    var showCoverLightbox by remember { mutableStateOf(false) }
    var showAnthemDialog by remember { mutableStateOf(false) }
    var showMoodDialog by remember { mutableStateOf(false) }
    var showManageLinksDialog by remember { mutableStateOf(false) }
    var selectedBadge by remember { mutableStateOf<CreatorBadge?>(null) }
    var bioExpanded by remember { mutableStateOf(false) }
    var showMenuSheet by remember { mutableStateOf(false) }
    var showAccountSwitcher by remember { mutableStateOf(false) }
    var showArchiveSheet by remember { mutableStateOf(false) }
    var showHighlightDialog by remember { mutableStateOf(false) }
    var showNewCollectionDialog by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var showFollowListMode by remember { mutableStateOf<String?>(null) }
    var showVisitorMenu by remember { mutableStateOf(false) }
    var showDiscoverPeople by remember { mutableStateOf(false) }
    var focusedPost by remember { mutableStateOf<Post?>(null) }
    var commentsPost by remember { mutableStateOf<Post?>(null) }
    var sharePost by remember { mutableStateOf<Post?>(null) }
    var savePost by remember { mutableStateOf<Post?>(null) }

    val profileTheme = remember(profile.profileTheme) { ProfileThemePalette.fromId(profile.profileTheme) }
    val pinnedPosts = remember(userPosts) { userPosts.filter { it.pinned }.take(3) }
    val creatorBadges = remember(profile, userPosts, userStories, isProfileAdmin) {
        computeCreatorBadges(profile, userPosts, userStories, isProfileAdmin)
    }

    LaunchedEffect(resolvedUid, isOwner) {
        if (!isOwner && resolvedUid.isNotBlank()) {
            viewModel.recordProfileView(resolvedUid)
        }
    }

    val listState = rememberLazyListState()
    val scrollOffsetPx by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex == 0) {
                listState.firstVisibleItemScrollOffset.toFloat()
            } else {
                520f
            }
        }
    }
    val headerBackdropAlpha by remember {
        derivedStateOf { (scrollOffsetPx / 260f).coerceIn(0f, 0.94f) }
    }
    val headerOverCover = headerBackdropAlpha < 0.45f
    val headerContentColor = if (headerOverCover) Color.White else MaterialTheme.colorScheme.onBackground

    val availableTabs = if (isOwner) {
        ProfileTab.entries
    } else {
        listOf(ProfileTab.VIDEOS, ProfileTab.REPOSTS, ProfileTab.LIKED)
    }

    val displayedGridPosts = remember(
        selectedTab,
        userPosts,
        userReposts,
        likedPosts,
        userPrivatePosts,
        savedCollections,
        selectedCollectionIdx,
        mergedAllPosts,
    ) {
        when (selectedTab) {
            ProfileTab.VIDEOS -> userPosts
            ProfileTab.REPOSTS -> userReposts
            ProfileTab.LIKED -> likedPosts
            ProfileTab.PRIVATE -> userPrivatePosts
            ProfileTab.SAVED -> {
                val postMap = mergedAllPosts.associateBy { it.id }
                val activeIds = if (savedCollections.isEmpty()) {
                    emptyList()
                } else {
                    val col = savedCollections.getOrNull(selectedCollectionIdx) ?: savedCollections.first()
                    col.postIds
                }
                activeIds.mapNotNull { postMap[it] }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp),
        ) {
            // Full-Bleed Parallax Liquid Glass Cover Hero + Overlapping Identity Card
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    ParallaxCoverHeroCanvas(
                        coverPhotoData = profile.coverPhotoData,
                        coverPreset = profile.coverPreset,
                        coverBlurLevel = profile.coverBlurLevel,
                        coverScrimAlpha = profile.coverScrimAlpha,
                        theme = profileTheme,
                        scrollOffsetPx = scrollOffsetPx,
                        isOwner = isOwner,
                        onOpenLightbox = { showCoverLightbox = true },
                        onOpenCoverStudio = { showCoverStudio = true },
                    )

                    // Overlapping Liquid Glass Identity Card
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 212.dp, start = 12.dp, end = 12.dp, bottom = 6.dp)
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        profileTheme.primary.copy(alpha = 0.42f),
                                        Color.White.copy(alpha = 0.14f),
                                        profileTheme.tertiary.copy(alpha = 0.36f),
                                    ),
                                ),
                                shape = RoundedCornerShape(28.dp),
                            ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(contentAlignment = Alignment.TopCenter) {
                                    AnimatedProfileAvatarFrame(
                                        avatarData = profile.avatarData,
                                        fallbackInitial = profile.displayName.ifBlank { profile.username },
                                        frameStyleId = profile.avatarFrame,
                                        theme = profileTheme,
                                        size = 82.dp,
                                        ringState = when {
                                            userStories.any { it.audience == "CLOSE_FRIENDS" } -> StoryRingState.CLOSE_FRIENDS
                                            userStories.isNotEmpty() -> StoryRingState.UNSEEN
                                            else -> StoryRingState.NONE
                                        },
                                        showAddBadge = isOwner && userStories.isEmpty(),
                                        onClick = {
                                            if (userStories.isNotEmpty()) {
                                                onOpenStories(userStories, 0)
                                            } else if (isOwner) {
                                                onOpenCreate()
                                            }
                                        },
                                    )
                                    if (profile.activeNoteText.isNotBlank() || isOwner) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(14.dp),
                                            shadowElevation = 2.dp,
                                            modifier = Modifier
                                                .padding(bottom = 4.dp)
                                                .clickable(enabled = isOwner) { showNoteDialog = true },
                                        ) {
                                            Text(
                                                text = profile.activeNoteText.ifBlank { "Status..." },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (profile.activeNoteText.isBlank()) ext.secondaryText else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.width(12.dp))

                                // TikTok-Style Stat Tiles: Following | Followers | Likes
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.56f),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                            ProfileStatCounter(
                                                count = if (isOwner) maxOf(profile.followingCount, following.count { it.status == "FOLLOWING" }.toLong()) else profile.followingCount,
                                                label = "Following",
                                                onClick = { showFollowListMode = "FOLLOWING" },
                                            )
                                        }
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.56f),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                            ProfileStatCounter(
                                                count = if (isOwner) maxOf(profile.followersCount, followers.count { it.status == "FOLLOWING" }.toLong()) else profile.followersCount,
                                                label = "Followers",
                                                onClick = { showFollowListMode = "FOLLOWERS" },
                                            )
                                        }
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.56f),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                            ProfileStatCounter(
                                                count = totalLikesReceived,
                                                label = "Likes",
                                                onClick = { selectedTab = ProfileTab.VIDEOS },
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            // Display name + Verified + Admin + Live Mood Pill
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = profile.displayName.ifBlank { profile.username },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (profile.verified) {
                                    LumoraJewelVerifiedBadge(size = 18.dp, shimmer = true)
                                }
                                if (isProfileAdmin) {
                                    AdminCrownPill(label = if (isOwner) "ADMIN" else "STAFF")
                                }
                                if (profile.pronouns.isNotBlank()) {
                                    Text(
                                        text = profile.pronouns,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.secondaryText,
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                                ProfileMoodChip(
                                    emoji = profile.moodEmoji,
                                    label = profile.moodLabel,
                                    theme = profileTheme,
                                    isOwner = isOwner,
                                    onClick = { showMoodDialog = true },
                                )
                            }

                            if (profile.category.isNotBlank() || profile.accountType != "PERSONAL") {
                                Text(
                                    text = profile.category.ifBlank { profile.accountType.lowercase().replaceFirstChar { it.uppercase() } },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = profileTheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }

                            if (profile.bio.isNotBlank()) {
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = profile.bio,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = if (bioExpanded) Int.MAX_VALUE else 3,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.clickable { bioExpanded = !bioExpanded },
                                )
                            }

                            // Rich Bio Links Strip
                            if (profile.websiteUrl.isNotBlank() || profile.extraLinks.isNotEmpty() || isOwner) {
                                Spacer(Modifier.height(8.dp))
                                RichBioLinksStrip(
                                    websiteUrl = profile.websiteUrl,
                                    extraLinks = profile.extraLinks,
                                    theme = profileTheme,
                                    isOwner = isOwner,
                                    onManageLinks = { showManageLinksDialog = true },
                                )
                            }

                            // Profile Music Anthem Bar
                            if (profile.musicAnthemTitle.isNotBlank() || isOwner) {
                                Spacer(Modifier.height(10.dp))
                                ProfileMusicAnthemBar(
                                    title = profile.musicAnthemTitle,
                                    artist = profile.musicAnthemArtist,
                                    theme = profileTheme,
                                    isOwner = isOwner,
                                    onEditClick = { showAnthemDialog = true },
                                )
                            }

                            // Creator Achievement Badges Strip
                            Spacer(Modifier.height(10.dp))
                            CreatorBadgesStrip(
                                badges = creatorBadges,
                                onBadgeClick = { selectedBadge = it },
                            )

                            Spacer(Modifier.height(12.dp))

                            // Action Pill Row (Theme-Tinted)
                            if (isOwner) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .testTag("edit_profile_btn")
                                            .clickable { showEditProfile = true },
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("Edit Profile", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(profileTheme.brush)
                                            .testTag("open_cover_studio_btn")
                                            .clickable { showCoverStudio = true },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            Icon(Icons.Rounded.Wallpaper, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                            Text("Cover Studio", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("share_profile_btn")
                                            .clickable { showShareQr = true },
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Filled.QrCode2,
                                                contentDescription = "Share QR Card",
                                                tint = profileTheme.primary,
                                                modifier = Modifier.size(19.dp),
                                            )
                                        }
                                    }
                                    Surface(
                                        color = if (showDiscoverPeople) profileTheme.primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("profile_discover_people_btn")
                                            .clickable { showDiscoverPeople = !showDiscoverPeople },
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Filled.PersonAdd,
                                                contentDescription = "Discover people",
                                                tint = if (showDiscoverPeople) profileTheme.primary else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }

                                if (showDiscoverPeople) {
                                    val suggestions = remember(publicProfiles, following) {
                                        val followingSet = following.map { it.targetId }.toSet()
                                        publicProfiles.filter { it.userId != viewModel.currentUserId && it.userId !in followingSet }.take(10)
                                    }
                                    if (suggestions.isNotEmpty()) {
                                        Spacer(Modifier.height(12.dp))
                                        Text("Discover people", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(8.dp))
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(suggestions, key = { it.userId }) { suggested ->
                                                Surface(
                                                    color = MaterialTheme.colorScheme.surface,
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier
                                                        .width(136.dp)
                                                        .border(0.8.dp, ext.hairlineBorder, RoundedCornerShape(14.dp))
                                                        .clickable { onOpenProfile(suggested.userId) },
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(10.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                    ) {
                                                        StoryRingAvatar(
                                                            avatarData = suggested.avatarData,
                                                            fallbackInitial = suggested.username,
                                                            size = 54.dp,
                                                            ringState = StoryRingState.NONE,
                                                        )
                                                        Spacer(Modifier.height(6.dp))
                                                        Text(
                                                            suggested.username,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                        Text(
                                                            suggested.displayName.ifBlank { "Suggested" },
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = ext.secondaryText,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                        Spacer(Modifier.height(8.dp))
                                                        Button(
                                                            onClick = { viewModel.toggleFollow(suggested) },
                                                            modifier = Modifier.fillMaxWidth().height(30.dp),
                                                            shape = RoundedCornerShape(8.dp),
                                                            colors = ButtonDefaults.buttonColors(containerColor = profileTheme.secondary),
                                                            contentPadding = PaddingValues(0.dp),
                                                        ) {
                                                            Text("Follow", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Owner-only expandable Profile Insights Card
                                Spacer(Modifier.height(12.dp))
                                ProfileInsightsCard(
                                    profileViewsCount = profile.profileViewsCount,
                                    userPosts = userPosts,
                                    followersCount = maxOf(profile.followersCount, followers.count { it.status == "FOLLOWING" }.toLong()),
                                    theme = profileTheme,
                                    onOpenDashboard = onOpenDashboard,
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Button(
                                        onClick = { viewModel.toggleFollow(profile) },
                                        modifier = Modifier.weight(1f).height(38.dp).testTag("profile_follow_btn"),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isFollowingTarget || isRequestedTarget) MaterialTheme.colorScheme.surfaceVariant else profileTheme.secondary,
                                            contentColor = if (isFollowingTarget || isRequestedTarget) MaterialTheme.colorScheme.onSurface else Color.White,
                                        ),
                                        contentPadding = PaddingValues(0.dp),
                                    ) {
                                        Text(
                                            text = when {
                                                isFollowingTarget -> "Following"
                                                isRequestedTarget -> "Requested"
                                                else -> "Follow"
                                            },
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                        )
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .testTag("profile_message_btn")
                                            .clickable {
                                                viewModel.openOrCreateChat(listOf(profile)) { chatId ->
                                                    onOpenChat(chatId)
                                                }
                                            },
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("Message", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        }
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clickable { showShareQr = true },
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Filled.QrCode2,
                                                contentDescription = "Profile QR card",
                                                tint = profileTheme.primary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                    Surface(
                                        color = if (isCloseFriend) LumoraGreen.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clickable {
                                                viewModel.toggleUserInPrivacyList(
                                                    "closeFriendIds",
                                                    resolvedUid,
                                                    "Added to Close Friends",
                                                    "Removed from Close Friends",
                                                )
                                            },
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Filled.Star,
                                                contentDescription = "Close Friends",
                                                tint = if (isCloseFriend) LumoraGreen else ext.secondaryText,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Theme-Ringed Story Highlights Row
            if (isOwner || userHighlights.isNotEmpty()) {
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        if (isOwner) {
                            item {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(66.dp)
                                        .testTag("add_highlight_btn")
                                        .clickable { showHighlightDialog = true },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(62.dp)
                                            .clip(CircleShape)
                                            .background(profileTheme.primary.copy(alpha = 0.1f))
                                            .border(1.4.dp, profileTheme.brush, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "New highlight", tint = profileTheme.primary, modifier = Modifier.size(26.dp))
                                    }
                                    Spacer(Modifier.height(5.dp))
                                    Text("New", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                            }
                        }
                        items(userHighlights, key = { it.id }) { highlight ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(66.dp)
                                    .clickable {
                                        val matching = (ownStories + publicStories)
                                            .distinctBy { it.id }
                                            .filter { highlight.storyIds.contains(it.id) || it.authorId == resolvedUid }
                                        if (matching.isNotEmpty()) {
                                            onOpenStories(matching, 0)
                                        } else {
                                            viewModel.showToast("Highlight \"${highlight.title}\" has no stories yet")
                                        }
                                    },
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(CircleShape)
                                        .border(1.8.dp, profileTheme.brush, CircleShape)
                                        .padding(3.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    StoryRingAvatar(
                                        avatarData = highlight.coverData.ifBlank { profile.avatarData },
                                        fallbackInitial = highlight.title,
                                        size = 54.dp,
                                        ringState = StoryRingState.NONE,
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = highlight.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // Pinned Showcase Strip (up to 3 featured posts)
            if (pinnedPosts.isNotEmpty()) {
                item {
                    PinnedShowcaseStrip(
                        pinnedPosts = pinnedPosts,
                        theme = profileTheme,
                        onPostClick = { focusedPost = it },
                    )
                }
            }

            // Profile Grid Tabs with Theme-Tinted Liquid Glass Pill + Reposts Tab
            item {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                            availableTabs.forEach { tab ->
                                val selected = selectedTab == tab
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(15.dp))
                                        .background(if (selected) profileTheme.secondary.copy(alpha = 0.24f) else Color.Transparent)
                                        .testTag("profile_tab_${tab.name.lowercase()}")
                                        .clickable { selectedTab = tab },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        when (tab) {
                                            ProfileTab.VIDEOS -> LumoraDualToneIcon(
                                                type = LumoraIconType.REELS,
                                                contentDescription = tab.label,
                                                size = 20.dp,
                                                selected = selected,
                                                activeTint = com.example.ui.theme.TikTokHotPink,
                                                inactiveTint = ext.secondaryText,
                                            )
                                            ProfileTab.REPOSTS -> LumoraDualToneIcon(
                                                type = LumoraIconType.REPOST,
                                                contentDescription = tab.label,
                                                size = 20.dp,
                                                selected = selected,
                                                activeTint = com.example.ui.theme.TikTokHotPink,
                                                inactiveTint = ext.secondaryText,
                                            )
                                            ProfileTab.SAVED -> LumoraDualToneIcon(
                                                type = LumoraIconType.BOOKMARK,
                                                contentDescription = tab.label,
                                                size = 20.dp,
                                                selected = selected,
                                                activeTint = com.example.ui.theme.TikTokHotPink,
                                                inactiveTint = ext.secondaryText,
                                            )
                                            ProfileTab.LIKED -> Icon(
                                                imageVector = Icons.Filled.Favorite,
                                                contentDescription = tab.label,
                                                tint = if (selected) com.example.ui.theme.TikTokHotPink else ext.secondaryText,
                                                modifier = Modifier.size(19.dp),
                                            )
                                            ProfileTab.PRIVATE -> Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = tab.label,
                                                tint = if (selected) com.example.ui.theme.TikTokHotPink else ext.secondaryText,
                                                modifier = Modifier.size(19.dp),
                                            )
                                        }
                                        Text(
                                            text = tab.label,
                                            fontSize = 9.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) com.example.ui.theme.TikTokHotPink else ext.secondaryText,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Saved Collections Sub-strip
            if (isOwner && selectedTab == ProfileTab.SAVED) {
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { showNewCollectionDialog = true },
                                label = { Text("+ New Collection") },
                            )
                        }
                        items(savedCollections.size) { idx ->
                            val col = savedCollections[idx]
                            FilterChip(
                                selected = selectedCollectionIdx == idx,
                                onClick = { selectedCollectionIdx = idx },
                                label = { Text("${col.name} (${col.postIds.size})") },
                                trailingIcon = if (savedCollections.size > 1) {
                                    {
                                        Icon(
                                            Icons.Filled.Close,
                                            contentDescription = "Delete collection",
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable {
                                                    viewModel.deleteCollection(col.id)
                                                    selectedCollectionIdx = 0
                                                },
                                        )
                                    }
                                } else null,
                            )
                        }
                    }
                }
            }

            // Private Account Lock State OR 9:16 Video Grid / Empty State
            if (isPrivateLockedForVisitor) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 52.dp, horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Private Account",
                            tint = com.example.ui.theme.TikTokHotPink,
                            modifier = Modifier.size(44.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("This account is private", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Follow @${profile.username} to watch their BanglaTok videos, reposts, and liked clips.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else if (displayedGridPosts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        LumoraLogoMark(size = 44.dp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = when (selectedTab) {
                                ProfileTab.VIDEOS -> "No videos uploaded yet"
                                ProfileTab.REPOSTS -> "No reposts yet"
                                ProfileTab.SAVED -> "No saved favorites yet"
                                ProfileTab.LIKED -> "No liked videos yet"
                                ProfileTab.PRIVATE -> "No private videos"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isOwner && selectedTab == ProfileTab.VIDEOS) {
                                "Upload or record your first 9:16 video to shine on BanglaTok."
                            } else {
                                "Videos in this tab will appear here in 9:16 format."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                            textAlign = TextAlign.Center,
                        )
                        if (isOwner && selectedTab == ProfileTab.VIDEOS) {
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = onOpenCreate,
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.TikTokHotPink),
                            ) {
                                Text("Upload Video", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                val rows = displayedGridPosts.chunked(3)
                items(rows.size) { rowIdx ->
                    val rowPosts = rows[rowIdx]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp)
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rowPosts.forEach { post ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(9f / 16f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(0.7.dp, ext.hairlineBorder, RoundedCornerShape(14.dp))
                                    .clickable {
                                        if (post.id.isNotBlank()) onOpenVideo(post.id)
                                        else focusedPost = post
                                    },
                            ) {
                                LumoraMediaSurface(
                                    mediaUrl = post.videoCoverData.ifBlank { post.mediaUrls.firstOrNull().orEmpty().ifBlank { post.id } },
                                    filterName = post.filterName,
                                    contentDescription = post.caption.ifBlank { "BanglaTok video" },
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.68f)),
                                            ),
                                        ),
                                )
                                if (post.pinned) {
                                    Surface(
                                        color = com.example.ui.theme.TikTokHotPink,
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(6.dp),
                                    ) {
                                        Text(
                                            text = "Pinned",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = formatCompactCount(maxOf(1L, post.viewsCount + post.likesCount)),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                        repeat(3 - rowPosts.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Floating Translucent Top Header Bar (condenses smoothly on scroll)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background.copy(alpha = headerBackdropAlpha))
                .statusBarsPadding()
                .height(54.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (headerOverCover) Color.Black.copy(alpha = 0.32f) else Color.Transparent)
                        .testTag("profile_back_btn"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = headerContentColor)
                }
                Spacer(Modifier.width(6.dp))
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = isOwner) { showAccountSwitcher = true }
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (profile.privateAccount) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Private account",
                        tint = headerContentColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                }
                Text(
                    text = profile.username.ifBlank { "lumora" },
                    style = MaterialTheme.typography.titleLarge,
                    color = headerContentColor,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (profile.verified) {
                    Spacer(Modifier.width(5.dp))
                    VerifiedBadge(size = 17.dp)
                }
                if (isProfileAdmin) {
                    Spacer(Modifier.width(6.dp))
                    AdminBadge(size = 18.dp)
                }
                if (isOwner) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Switch account",
                        tint = headerContentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            if (isOwner) {
                val quickThemeScope = rememberCoroutineScope()
                IconButton(
                    onClick = {
                        quickThemeScope.launch {
                            themePrefs.setThemeMode(if (ext.isDark) com.example.data.ThemeMode.LIGHT else com.example.data.ThemeMode.DARK)
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (headerOverCover) Color.Black.copy(alpha = 0.32f) else Color.Transparent)
                        .testTag("profile_theme_toggle_btn"),
                ) {
                    Text(
                        text = if (ext.isDark) "☀️" else "🌙",
                        fontSize = 16.sp,
                    )
                }
                Spacer(Modifier.width(4.dp))
                IconButton(
                    onClick = onOpenDashboard,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (headerOverCover) Color.Black.copy(alpha = 0.32f) else Color.Transparent)
                        .testTag("profile_dashboard_btn"),
                ) {
                    Icon(
                        Icons.Filled.BarChart,
                        contentDescription = "Creator Studio",
                        tint = if (headerOverCover) Color.White else com.example.ui.theme.TikTokHotPink,
                    )
                }
                Spacer(Modifier.width(4.dp))
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (headerOverCover) Color.Black.copy(alpha = 0.32f) else Color.Transparent)
                        .testTag("profile_menu_btn"),
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Settings and privacy", tint = headerContentColor)
                }
            } else {
                Box {
                    IconButton(
                        onClick = { showVisitorMenu = true },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (headerOverCover) Color.Black.copy(alpha = 0.32f) else Color.Transparent)
                            .testTag("visitor_more_btn"),
                    ) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "User options", tint = headerContentColor)
                    }
                    DropdownMenu(
                        expanded = showVisitorMenu,
                        onDismissRequest = { showVisitorMenu = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (isCloseFriend) "Remove from Close Friends" else "Add to Close Friends") },
                            onClick = {
                                showVisitorMenu = false
                                viewModel.toggleUserInPrivacyList(
                                    "closeFriendIds",
                                    resolvedUid,
                                    "Added to Close Friends",
                                    "Removed from Close Friends",
                                )
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(if (isFavorite) "Remove from Favorites" else "Add to Favorites") },
                            onClick = {
                                showVisitorMenu = false
                                viewModel.toggleUserInPrivacyList(
                                    "favoriteIds",
                                    resolvedUid,
                                    "Added to Favorites",
                                    "Removed from Favorites",
                                )
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(if (isMuted) "Unmute account" else "Mute account") },
                            onClick = {
                                showVisitorMenu = false
                                viewModel.toggleUserInPrivacyList(
                                    "mutedIds",
                                    resolvedUid,
                                    "Account muted",
                                    "Account unmuted",
                                )
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(if (isRestricted) "Unrestrict account" else "Restrict account") },
                            onClick = {
                                showVisitorMenu = false
                                viewModel.toggleUserInPrivacyList(
                                    "restrictedIds",
                                    resolvedUid,
                                    "Account restricted",
                                    "Account unrestricted",
                                )
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(if (isBlocked) "Unblock account" else "Block account", color = LumoraHeartRed) },
                            onClick = {
                                showVisitorMenu = false
                                viewModel.toggleUserInPrivacyList(
                                    "blockedIds",
                                    resolvedUid,
                                    "Account blocked",
                                    "Account unblocked",
                                )
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Report account", color = LumoraHeartRed) },
                            onClick = {
                                showVisitorMenu = false
                                viewModel.submitReport("USER", resolvedUid, "Reported profile @${profile.username}")
                            },
                        )
                    }
                }
            }
        }
    }

    // ==================== MODALS & SHEETS ====================

    if (showEditProfile) {
        EditProfileSheet(
            profile = profile,
            onDismiss = { showEditProfile = false },
            onSave = { username, displayName, pronouns, bio, category, website, avatarData, accountType, privateAcc ->
                viewModel.saveProfile(
                    username = username,
                    displayName = displayName,
                    pronouns = pronouns,
                    bio = bio,
                    category = category,
                    websiteUrl = website,
                    avatarData = avatarData,
                    accountType = accountType,
                    privateAccount = privateAcc,
                    isNewProfile = false,
                    onComplete = { showEditProfile = false },
                )
            },
        )
    }

    if (showCoverStudio) {
        CoverPhotoStudioSheet(
            profile = profile,
            onDismiss = { showCoverStudio = false },
            onSave = { coverPhotoData, coverPreset, coverBlurLevel, coverScrimAlpha, profileThemeId, avatarFrame ->
                viewModel.saveCoverStudio(
                    coverPhotoData = coverPhotoData,
                    coverPreset = coverPreset,
                    coverBlurLevel = coverBlurLevel,
                    coverScrimAlpha = coverScrimAlpha,
                    profileTheme = profileThemeId,
                    avatarFrame = avatarFrame,
                    onComplete = { showCoverStudio = false },
                )
            },
        )
    }

    if (showCoverLightbox) {
        CoverPhotoLightboxDialog(
            coverPhotoData = profile.coverPhotoData,
            coverPreset = profile.coverPreset,
            coverBlurLevel = profile.coverBlurLevel,
            coverScrimAlpha = profile.coverScrimAlpha,
            theme = profileTheme,
            username = profile.username.ifBlank { "lumora" },
            isOwner = isOwner,
            onDismiss = { showCoverLightbox = false },
            onOpenCoverStudio = { showCoverStudio = true },
        )
    }

    if (showAnthemDialog) {
        ProfileAnthemEditorDialog(
            initialTitle = profile.musicAnthemTitle,
            initialArtist = profile.musicAnthemArtist,
            theme = profileTheme,
            onDismiss = { showAnthemDialog = false },
            onSave = { title, artist ->
                viewModel.saveProfileAnthem(title, artist) { showAnthemDialog = false }
            },
        )
    }

    if (showMoodDialog) {
        ProfileMoodComposerDialog(
            initialEmoji = profile.moodEmoji,
            initialLabel = profile.moodLabel,
            theme = profileTheme,
            onDismiss = { showMoodDialog = false },
            onSave = { emoji, label ->
                viewModel.saveProfileMood(emoji, label) { showMoodDialog = false }
            },
        )
    }

    if (showManageLinksDialog) {
        ManageBioLinksDialog(
            initialLinks = profile.extraLinks,
            theme = profileTheme,
            onDismiss = { showManageLinksDialog = false },
            onSave = { links ->
                viewModel.saveProfileExtraLinks(links) { showManageLinksDialog = false }
            },
        )
    }

    selectedBadge?.let { badge ->
        BadgeDetailSheet(
            badge = badge,
            onDismiss = { selectedBadge = null },
        )
    }

    if (showShareQr) {
        HolographicProfileQrDialog(
            profile = profile,
            theme = profileTheme,
            isAdmin = isProfileAdmin,
            onDismiss = { showShareQr = false },
            onCopied = { viewModel.showToast("Profile link copied") },
        )
    }

    if (showMenuSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMenuSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                ProfileMenuRow(Icons.Filled.Settings, "Settings & Privacy") {
                    showMenuSheet = false
                    onOpenSettings()
                }
                ProfileMenuRow(Icons.Filled.BarChart, "Creator & Business Dashboard") {
                    showMenuSheet = false
                    onOpenDashboard()
                }
                ProfileMenuRow(Icons.Filled.Campaign, "Broadcast Channels & Communities") {
                    showMenuSheet = false
                    onOpenChannels()
                }
                ProfileMenuRow(Icons.Filled.Archive, "Archive (Stories & Posts)") {
                    showMenuSheet = false
                    showArchiveSheet = true
                }
                ProfileMenuRow(Icons.Filled.Bookmark, "Saved Collections") {
                    showMenuSheet = false
                    selectedTab = ProfileTab.SAVED
                }
                ProfileMenuRow(Icons.Filled.QrCode2, "Lumora QR Code") {
                    showMenuSheet = false
                    showShareQr = true
                }
            }
        }
    }

    if (showAccountSwitcher) {
        ModalBottomSheet(
            onDismissRequest = { showAccountSwitcher = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text("Accounts on this device", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StoryRingAvatar(
                        avatarData = profile.avatarData,
                        fallbackInitial = profile.username,
                        size = 44.dp,
                        ringState = StoryRingState.UNSEEN,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("@${profile.username}", fontWeight = FontWeight.Bold)
                        Text("Active Lumora account", style = MaterialTheme.typography.labelSmall, color = LumoraGreen)
                    }
                }
                knownAccounts.filterNot { it.contains(profile.username, ignoreCase = true) }.forEach { label ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showAccountSwitcher = false
                                onSwitchAccount()
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LumoraLogoMark(size = 36.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text("Switch", color = LumoraBlue, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        showAccountSwitcher = false
                        onSwitchAccount()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Switch or add Google account")
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showArchiveSheet) {
        ModalBottomSheet(
            onDismissRequest = { showArchiveSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Stories Archive", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = {
                        showArchiveSheet = false
                        showHighlightDialog = true
                    }) {
                        Text("+ Create Highlight", color = LumoraBlue)
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (ownStories.isEmpty()) {
                    Text(
                        "Your shared stories will automatically archive here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryText,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                } else {
                    LazyColumn(modifier = Modifier.height(320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ownStories, key = { it.id }) { story ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable {
                                        showArchiveSheet = false
                                        onOpenStories(listOf(story), 0)
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(modifier = Modifier.size(46.dp).clip(RoundedCornerShape(8.dp))) {
                                    LumoraMediaSurface(
                                        mediaUrl = story.mediaData.ifBlank { story.backgroundStyle },
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        story.textOverlay.ifBlank { "Story · ${story.audience}" },
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        "${story.viewsCount} views · ${formatRelativeTime(story.createdAt)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.secondaryText,
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteStory(story.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete story", tint = LumoraHeartRed)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showHighlightDialog) {
        var title by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showHighlightDialog = false },
            title = { Text("New Story Highlight") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(30) },
                        label = { Text("Highlight name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        "Includes ${ownStories.size} archived/active stories.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.createHighlight(
                            title = title.ifBlank { "Highlights" },
                            coverData = ownStories.firstOrNull()?.mediaData.orEmpty().ifBlank { profile.avatarData },
                            storyIds = ownStories.take(15).map { it.id },
                        )
                        showHighlightDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue),
                ) {
                    Text("Save", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showHighlightDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showNewCollectionDialog) {
        var colName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewCollectionDialog = false },
            title = { Text("New Saved Collection") },
            text = {
                OutlinedTextField(
                    value = colName,
                    onValueChange = { colName = it.take(40) },
                    label = { Text("Collection name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (colName.isNotBlank()) {
                            viewModel.createCollection(colName.trim())
                            showNewCollectionDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue),
                ) {
                    Text("Create", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewCollectionDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showNoteDialog) {
        var noteText by remember { mutableStateOf(profile.activeNoteText) }
        var noteMusic by remember { mutableStateOf(profile.activeNoteMusic) }
        var noteAudience by remember { mutableStateOf(profile.activeNoteAudience.ifBlank { "FOLLOWERS" }) }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("Share a 24h Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it.take(60) },
                        label = { Text("What's on your mind? (60 chars)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = noteMusic,
                        onValueChange = { noteMusic = it.take(40) },
                        label = { Text("Song clip (optional)") },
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
                    onClick = {
                        viewModel.updateActiveNote(noteText, noteMusic, noteAudience)
                        showNoteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue),
                ) {
                    Text("Share", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.updateActiveNote("", "", "FOLLOWERS")
                    showNoteDialog = false
                }) { Text("Clear Note") }
            },
        )
    }

    if (showFollowListMode != null) {
        val mode = showFollowListMode!!
        var filterQuery by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { showFollowListMode = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    text = if (mode == "FOLLOWERS") "Followers" else "Following",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = filterQuery,
                    onValueChange = { filterQuery = it },
                    placeholder = { Text("Search users...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                val matchingProfiles = remember(mode, followers, following, publicProfiles, filterQuery, isOwner) {
                    val base = if (isOwner) {
                        if (mode == "FOLLOWERS") {
                            followers.map { rec ->
                                publicProfiles.firstOrNull { it.userId == rec.followerId }
                                    ?: PublicProfile(
                                        id = rec.followerId,
                                        userId = rec.followerId,
                                        username = rec.followerUsername,
                                        displayName = rec.followerUsername,
                                        avatarData = rec.followerAvatar,
                                    )
                            }
                        } else {
                            following.map { rec ->
                                publicProfiles.firstOrNull { it.userId == rec.targetId }
                                    ?: PublicProfile(
                                        id = rec.targetId,
                                        userId = rec.targetId,
                                        username = rec.targetUsername,
                                        displayName = rec.targetUsername,
                                        avatarData = rec.targetAvatar,
                                    )
                            }
                        }
                    } else {
                        publicProfiles.filter { it.userId != resolvedUid }
                    }
                    if (filterQuery.isBlank()) base
                    else base.filter {
                        it.username.contains(filterQuery, ignoreCase = true) ||
                            it.displayName.contains(filterQuery, ignoreCase = true)
                    }
                }

                LazyColumn(modifier = Modifier.height(340.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (matchingProfiles.isEmpty()) {
                        item {
                            Text(
                                "No accounts found.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryText,
                                modifier = Modifier.padding(vertical = 20.dp),
                            )
                        }
                    } else {
                        items(matchingProfiles, key = { it.userId }) { user ->
                            val amFollowing = following.any { it.targetId == user.userId }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showFollowListMode = null
                                        onOpenProfile(user.userId)
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StoryRingAvatar(
                                    avatarData = user.avatarData,
                                    fallbackInitial = user.username,
                                    size = 42.dp,
                                    ringState = StoryRingState.NONE,
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(user.username, fontWeight = FontWeight.Bold)
                                        if (user.verified) {
                                            Spacer(Modifier.width(4.dp))
                                            VerifiedBadge(size = 13.dp)
                                        }
                                    }
                                    Text(user.displayName, style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                                }
                                if (user.userId != viewModel.currentUserId) {
                                    OutlinedButton(
                                        onClick = { viewModel.toggleFollow(user) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    ) {
                                        Text(if (amFollowing) "Following" else "Follow", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Focused Post Preview Modal
    focusedPost?.let { post ->
        val isLiked = likedPostIds.contains(post.id)
        val isSaved = savedCollections.any { it.postIds.contains(post.id) }
        val isPostOwner = post.authorId == viewModel.currentUserId
        ModalBottomSheet(
            onDismissRequest = { focusedPost = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StoryRingAvatar(
                        avatarData = post.authorAvatar,
                        fallbackInitial = post.authorUsername,
                        size = 34.dp,
                        ringState = StoryRingState.NONE,
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(post.authorUsername, fontWeight = FontWeight.Bold)
                        if (post.location.isNotBlank()) {
                            Text(post.location, style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                        }
                    }
                    if (isPostOwner) {
                        TextButton(onClick = {
                            viewModel.togglePinPost(post)
                            focusedPost = null
                        }) {
                            Text(if (post.pinned) "Unpin" else "Pin")
                        }
                        IconButton(onClick = {
                            viewModel.deletePost(post.id)
                            focusedPost = null
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete post", tint = LumoraHeartRed)
                        }
                    }
                }
                MediaCarousel(
                    mediaUrls = post.mediaUrls,
                    filterName = post.filterName,
                    taggedUsers = post.taggedUsers,
                    aspectRatio = post.aspectRatio,
                    onDoubleTapLike = { if (!isLiked) viewModel.toggleLike(post) },
                    onTagClick = { tag ->
                        publicProfiles.firstOrNull { it.username.equals(tag, ignoreCase = true) }?.let {
                            focusedPost = null
                            onOpenProfile(it.userId)
                        }
                    },
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { viewModel.toggleLike(post) }) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (isLiked) LumoraHeartRed else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(onClick = {
                        focusedPost = null
                        commentsPost = post
                        viewModel.openPostComments(post.id)
                    }) {
                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comments")
                    }
                    IconButton(onClick = {
                        focusedPost = null
                        sharePost = post
                    }) {
                        Icon(Icons.Filled.Share, contentDescription = "Share")
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = {
                        focusedPost = null
                        savePost = post
                    }) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Save",
                        )
                    }
                }
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    if (!post.hideLikeCount) {
                        Text("${formatCompactCount(post.likesCount)} likes", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    }
                    if (post.caption.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("${post.authorUsername} ${post.caption}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(formatRelativeTime(post.createdAt), style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                }
            }
        }
    }

    commentsPost?.let { post ->
        PostCommentsBottomSheet(
            post = post,
            viewModel = viewModel,
            onDismiss = {
                commentsPost = null
                viewModel.openPostComments(null)
            },
            onOpenProfile = { uid ->
                commentsPost = null
                viewModel.openPostComments(null)
                onOpenProfile(uid)
            },
        )
    }

    sharePost?.let { post ->
        PostShareBottomSheet(
            post = post,
            viewModel = viewModel,
            onDismiss = { sharePost = null },
            onQuotePost = {
                sharePost = null
                viewModel.publishPost(
                    postType = "PHOTO",
                    mediaUrls = post.mediaUrls.take(1),
                    caption = "Quoting @${post.authorUsername}: ${post.caption.take(120)}",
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
            },
            onAddToStory = {
                sharePost = null
                viewModel.publishStory(
                    mediaType = "PHOTO",
                    mediaData = post.mediaUrls.firstOrNull().orEmpty(),
                    textOverlay = "Shared @${post.authorUsername}'s post",
                    backgroundStyle = "AURORA",
                    musicTitle = post.musicTitle,
                    audience = "PUBLIC",
                    stickerType = "NONE",
                    stickerPrompt = "",
                    stickerOptionA = "",
                    stickerOptionB = "",
                    stickerLinkUrl = "",
                )
            },
        )
    }

    savePost?.let { post ->
        SaveToCollectionBottomSheet(
            post = post,
            viewModel = viewModel,
            onDismiss = { savePost = null },
        )
    }
}

@Composable
private fun ProfileStatCounter(
    count: Long,
    label: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
    ) {
        Text(
            text = formatCompactCount(count),
            style = TabularCounterStyle.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = LocalLumoraColors.current.secondaryText,
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileSheet(
    profile: PublicProfile,
    onDismiss: () -> Unit,
    onSave: (
        username: String,
        displayName: String,
        pronouns: String,
        bio: String,
        category: String,
        website: String,
        avatarData: String,
        accountType: String,
        privateAcc: Boolean,
    ) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var username by remember { mutableStateOf(profile.username) }
    var displayName by remember { mutableStateOf(profile.displayName) }
    var pronouns by remember { mutableStateOf(profile.pronouns) }
    var bio by remember { mutableStateOf(profile.bio) }
    var category by remember { mutableStateOf(profile.category) }
    var website by remember { mutableStateOf(profile.websiteUrl) }
    var avatarData by remember { mutableStateOf(profile.avatarData) }
    var accountType by remember { mutableStateOf(profile.accountType.ifBlank { "PERSONAL" }) }
    var privateAcc by remember { mutableStateOf(profile.privateAccount) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    MediaCodecUtil.compressUriToDataUri(context, uri, maxDimension = 384, quality = 74)
                }
                if (!encoded.isNullOrBlank()) {
                    avatarData = encoded
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Edit Profile", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    StoryRingAvatar(
                        avatarData = avatarData,
                        fallbackInitial = displayName.ifBlank { username },
                        size = 76.dp,
                        ringState = StoryRingState.UNSEEN,
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    )
                    TextButton(onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) {
                        Text("Change profile photo", color = LumoraBlue)
                    }
                }
            }

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(60) },
                label = { Text("Display Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = username,
                onValueChange = { username = it.lowercase().replace(Regex("[^a-z0-9._]"), "").take(30) },
                label = { Text("Username") },
                prefix = { Text("@") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = pronouns,
                onValueChange = { pronouns = it.take(24) },
                label = { Text("Pronouns") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it.take(240) },
                label = { Text("Bio") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = category,
                onValueChange = { category = it.take(40) },
                label = { Text("Category (e.g. Photographer, Digital Creator)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = website,
                onValueChange = { website = it.take(120) },
                label = { Text("Website Link") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Text("Account Type", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AccountType.entries.forEach { type ->
                    FilterChip(
                        selected = accountType == type.name,
                        onClick = { accountType = type.name },
                        label = { Text(type.label) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Private Account", fontWeight = FontWeight.SemiBold)
                    Text("Approve new followers manually", style = MaterialTheme.typography.labelSmall, color = LocalLumoraColors.current.secondaryText)
                }
                Switch(checked = privateAcc, onCheckedChange = { privateAcc = it })
            }

            Button(
                onClick = {
                    onSave(username, displayName, pronouns, bio, category, website, avatarData, accountType, privateAcc)
                },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_profile_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue),
            ) {
                Text("Save Changes", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

