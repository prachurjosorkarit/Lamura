package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.ui.components.InstagramFollowButton
import com.example.ui.components.LumoraMediaSurface
import com.example.ui.components.ProfileThemePalette
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraGreen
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

    val userVideos = remember(isOwner, ownPosts, allPublicPosts, resolvedUid) {
        val raw = if (isOwner) {
            ownPosts.filter { it.visibility != "ARCHIVED" && it.visibility != "PRIVATE" }
        } else {
            (allPublicPosts + BanglaTokShowcaseData.demoVideos)
                .distinctBy { it.id }
                .filter { it.authorId == resolvedUid && it.visibility != "ARCHIVED" && it.visibility != "PRIVATE" }
        }
        raw.sortedWith(compareByDescending<Post> { it.pinned }.thenByDescending { it.createdAt?.seconds ?: 0L })
    }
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

    val activeStories = remember(isOwner, ownStories, publicStories, resolvedUid) {
        (if (isOwner) ownStories else publicStories.filter { it.authorId == resolvedUid }).filter { !it.archived }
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

    var showEditSheet by remember { mutableStateOf(false) }
    var showCoverStudioSheet by remember { mutableStateOf(false) }
    var showCoverLightbox by remember { mutableStateOf(false) }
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

    BanglaTokPullToRefresh(
        isRefreshing = isRefreshing,
        onRefresh = {
            if (!isRefreshing) {
                isRefreshing = true
                scope.launch {
                    delay(750L)
                    isRefreshing = false
                }
            }
        },
        indicatorTopPadding = 52.dp,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp),
        ) {
            // 1. Full-Bleed Edge-to-Edge Cover Photo Banner + Overlapping Centered Avatar
            item(key = "clean_header") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(266.dp),
                    ) {
                        // Full-Bleed Top Cover Photo Banner (212dp) behind transparent status bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(212.dp)
                                .clickable { showCoverLightbox = true }
                                .testTag("profile_cover_banner"),
                        ) {
                            CoverArtworkCanvas(
                                coverPhotoData = profile.coverPhotoData,
                                coverPreset = profile.coverPreset,
                                theme = profileTheme,
                                blurDp = profile.coverBlurLevel.toFloat(),
                                scrimAlpha = (profile.coverScrimAlpha.coerceIn(15L, 80L)) / 100f,
                                modifier = Modifier.fillMaxSize(),
                            )
                            // Top status-bar readability gradient & smooth bottom fade into profile surface
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Black.copy(alpha = 0.54f), Color.Transparent),
                                        ),
                                    ),
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.85f)),
                                        ),
                                    ),
                            )

                            // Floating Translucent Glass Top Navigation Bar over Cover Photo
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (onBack != null) {
                                    Surface(
                                        onClick = onBack,
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.44f),
                                        border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.22f)),
                                        modifier = Modifier.size(38.dp).testTag("profile_back_btn"),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                } else {
                                    Surface(
                                        onClick = { showSuggestedCreators = !showSuggestedCreators },
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.44f),
                                        border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.22f)),
                                        modifier = Modifier.size(38.dp).testTag("profile_add_friends_btn"),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.PersonAdd,
                                                contentDescription = "Add friends",
                                                tint = if (showSuggestedCreators) TikTokHotPink else Color.White,
                                                modifier = Modifier.size(19.dp),
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.width(8.dp))

                                // Center Frosted Display Name Pill
                                Surface(
                                    onClick = { if (isOwner) onSwitchAccount() },
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.Black.copy(alpha = 0.40f),
                                    border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.20f)),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (profile.privateAccount) {
                                            Icon(Icons.Rounded.Lock, contentDescription = "Private account", tint = Color.White, modifier = Modifier.size(13.dp))
                                            Spacer(Modifier.width(4.dp))
                                        }
                                        Text(
                                            text = profile.displayName.ifBlank { profile.username.ifBlank { "BanglaTok" } },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (profile.verified) {
                                            Spacer(Modifier.width(5.dp))
                                            VerifiedBadge(size = 15.dp, onDarkMedia = true)
                                        }
                                        if (isAdminProfile) {
                                            Spacer(Modifier.width(4.dp))
                                            AdminBadge(size = 15.dp)
                                        }
                                        if (isOwner) {
                                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Switch account", tint = Color.White, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }

                                Spacer(Modifier.width(8.dp))

                                if (isOwner) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            onClick = onOpenDashboard,
                                            shape = CircleShape,
                                            color = Color.Black.copy(alpha = 0.44f),
                                            border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.22f)),
                                            modifier = Modifier.size(36.dp).testTag("profile_views_studio_btn"),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Rounded.Visibility, contentDescription = "Profile views & studio", tint = Color.White, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Surface(
                                            onClick = {
                                                scope.launch {
                                                    themePrefs.setThemeMode(if (themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK)
                                                }
                                            },
                                            shape = CircleShape,
                                            color = Color.Black.copy(alpha = 0.44f),
                                            border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.22f)),
                                            modifier = Modifier.size(36.dp).testTag("profile_theme_toggle"),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (ext.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                                    contentDescription = "Toggle theme",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = onOpenSettings,
                                            shape = CircleShape,
                                            color = Color.Black.copy(alpha = 0.44f),
                                            border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.22f)),
                                            modifier = Modifier.size(36.dp).testTag("profile_settings_btn"),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Rounded.Menu, contentDescription = "Settings", tint = Color.White, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            onClick = shareProfileAction,
                                            shape = CircleShape,
                                            color = Color.Black.copy(alpha = 0.44f),
                                            border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.22f)),
                                            modifier = Modifier.size(36.dp).testTag("profile_top_share_btn"),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Rounded.Share, contentDescription = "Share profile", tint = Color.White, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Surface(
                                            onClick = { showMoreSheet = true },
                                            shape = CircleShape,
                                            color = Color.Black.copy(alpha = 0.44f),
                                            border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.22f)),
                                            modifier = Modifier.size(36.dp).testTag("profile_more_btn"),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Rounded.MoreHoriz, contentDescription = "More options", tint = Color.White, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            // Floating Translucent "Edit Cover" Glass Pill for Owner
                            if (isOwner) {
                                Surface(
                                    onClick = { showCoverStudioSheet = true },
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.Black.copy(alpha = 0.56f),
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.30f)),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 14.dp, bottom = 14.dp)
                                        .testTag("profile_edit_cover_btn"),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Wallpaper,
                                            contentDescription = "Edit cover photo",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = "Edit Cover",
                                            color = Color.White,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }

                        // Centered 98dp Overlapping Avatar resting cleanly across Cover Banner bottom edge
                        Box(
                            modifier = Modifier.align(Alignment.BottomCenter),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(114.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.background),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    if (profile.avatarFrame.isNotBlank() && !profile.avatarFrame.equals("None", ignoreCase = true)) {
                                        AnimatedProfileAvatarFrame(
                                            avatarData = profile.avatarData,
                                            fallbackInitial = profile.displayName.ifBlank { profile.username },
                                            frameStyleId = profile.avatarFrame,
                                            theme = profileTheme,
                                            size = 98.dp,
                                            ringState = if (activeStories.isNotEmpty()) StoryRingState.UNSEEN else StoryRingState.NONE,
                                            onClick = {
                                                if (activeStories.isNotEmpty()) {
                                                    onOpenStories(activeStories, 0)
                                                } else if (isOwner) {
                                                    showEditSheet = true
                                                }
                                            },
                                        )
                                    } else {
                                        StoryRingAvatar(
                                            avatarData = profile.avatarData,
                                            fallbackInitial = profile.displayName.ifBlank { profile.username },
                                            size = 98.dp,
                                            ringState = if (activeStories.isNotEmpty()) StoryRingState.UNSEEN else StoryRingState.NONE,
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
                                    if (isOwner) {
                                        Box(
                                            modifier = Modifier
                                                .offset(x = (-2).dp, y = (-2).dp)
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF20D5EC))
                                                .border(2.5.dp, MaterialTheme.colorScheme.background, CircleShape)
                                                .clickable { onOpenCreate() }
                                                .testTag("profile_avatar_add_story"),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = "Add to story",
                                                tint = Color.White,
                                                modifier = Modifier.size(17.dp),
                                            )
                                        }
                                    } else if (isPeerOnline && profile.avatarFrame.isNotBlank() && !profile.avatarFrame.equals("None", ignoreCase = true)) {
                                        Box(
                                            modifier = Modifier
                                                .offset(x = (-4).dp, y = (-4).dp)
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(LumoraGreen)
                                                .border(2.5.dp, MaterialTheme.colorScheme.background, CircleShape),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {

                    // TikTok @username Handle Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                if (isOwner) showQrSheet = true
                            }
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = "@${profile.username.ifBlank { "banglatok" }}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (isOwner) {
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.Rounded.QrCode2,
                                contentDescription = "Show QR code",
                                tint = ext.secondaryText,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }

                    if (!isOwner) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = PresenceUtils.formatPresenceLabel(profile),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isPeerOnline) LumoraGreen else ext.secondaryText,
                            fontWeight = if (isPeerOnline) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // Authentic TikTok 3-Column Metrics Row
                    Row(
                        modifier = Modifier.fillMaxWidth(0.84f),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CleanStatMetric(
                            value = formatCompactCount(profile.followingCount),
                            label = "Following",
                            onClick = { showFollowListTitle = "Following" },
                        )
                        Box(
                            modifier = Modifier
                                .width(0.8.dp)
                                .height(18.dp)
                                .background(ext.hairlineBorder),
                        )
                        CleanStatMetric(
                            value = formatCompactCount(profile.followersCount),
                            label = "Followers",
                            onClick = { showFollowListTitle = "Followers" },
                        )
                        Box(
                            modifier = Modifier
                                .width(0.8.dp)
                                .height(18.dp)
                                .background(ext.hairlineBorder),
                        )
                        CleanStatMetric(
                            value = formatCompactCount(totalLikes),
                            label = "Likes",
                            onClick = {},
                        )
                    }

                    Spacer(Modifier.height(15.dp))

                    // Authentic TikTok Action Pills Row
                    val pillColor = if (ext.isDark) Color(0xFF232328) else Color(0xFFF1F1F2)
                    if (isOwner) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                onClick = { showEditSheet = true },
                                shape = RoundedCornerShape(8.dp),
                                color = pillColor,
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("profile_edit_btn"),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 20.dp),
                                ) {
                                    Text(
                                        text = "Edit profile",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                            Surface(
                                onClick = shareProfileAction,
                                shape = RoundedCornerShape(8.dp),
                                color = pillColor,
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("profile_share_btn"),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 20.dp),
                                ) {
                                    Text(
                                        text = "Share profile",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                            Surface(
                                onClick = { showSuggestedCreators = !showSuggestedCreators },
                                shape = RoundedCornerShape(8.dp),
                                color = pillColor,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("profile_discover_people_btn"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.PersonAdd,
                                        contentDescription = "Suggested creators",
                                        tint = if (showSuggestedCreators) TikTokHotPink else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(0.92f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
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
                                    .height(42.dp)
                                    .testTag("profile_follow_btn"),
                            )
                            Surface(
                                onClick = {
                                    viewModel.openOrCreateChat(
                                        otherMembers = listOf(profile),
                                        onOpened = onOpenChat,
                                    )
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = pillColor,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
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
                                shape = RoundedCornerShape(8.dp),
                                color = pillColor,
                                modifier = Modifier
                                    .size(42.dp)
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

                    // TikTok Bio / "+ Add bio" Pill & Creator Studio Quick Link
                    Spacer(Modifier.height(12.dp))
                    if (profile.bio.isNotBlank()) {
                        Text(
                            text = profile.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    } else if (isOwner) {
                        Surface(
                            onClick = { showEditSheet = true },
                            shape = RoundedCornerShape(6.dp),
                            color = pillColor,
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

                    if (profile.websiteUrl.isNotBlank() || isOwner) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (profile.websiteUrl.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Link,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = TikTokHotPink,
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = profile.websiteUrl.removePrefix("https://").removePrefix("http://"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            if (isOwner) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenDashboard() }
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                        .testTag("profile_studio_btn"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BarChart,
                                        contentDescription = "BanglaTok Studio",
                                        tint = TikTokHotPink,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "BanglaTok Studio",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }

                    // Collapsible TikTok Suggested Accounts Strip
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
                                modifier = Modifier.padding(bottom = 8.dp),
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(suggestedCreators, key = { "sug_${it.userId}" }) { creator ->
                                    val isFollowingCreator = creator.userId in followingIdSet
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (ext.isDark) Color(0xFF17181E) else Color(0xFFF7F7F8),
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
                                                size = 54.dp,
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
                                                shape = RoundedCornerShape(6.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isFollowingCreator) pillColor else TikTokHotPink,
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
                    }
                }
            }

            // 2. Sticky Pinned Animated Underline Icon Tab Bar
            stickyHeader(key = "clean_tabs") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background),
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
                                            .clickable { selectedTabIdx = idx }
                                            .testTag("profile_tab_${tab.name.lowercase()}"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.label,
                                            tint = tint,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .offset(x = indicatorOffset)
                                    .width(tabW)
                                    .height(2.dp)
                                    .padding(horizontal = 18.dp)
                                    .background(MaterialTheme.colorScheme.onSurface, RoundedCornerShape(999.dp)),
                            )
                        }
                    }
                    HorizontalDivider(thickness = 0.6.dp, color = ext.hairlineBorder)
                }
            }

            // 3. Content Area: Private Account Lock, Empty State, or Clean 3-Column 9:16 Grid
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
                                shape = RoundedCornerShape(10.dp),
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
                val rows = displayedVideos.chunked(3)
                items(rows, key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 1.5.dp),
                        horizontalArrangement = Arrangement.spacedBy(1.5.dp),
                    ) {
                        rowItems.forEach { post ->
                            CleanVideoGridTile(
                                post = post,
                                onClick = { onOpenVideo(post.id) },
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

    // Clean Edit Profile Bottom Sheet
    if (showEditSheet && isOwner) {
        CleanEditProfileSheet(
            profile = ownProfile,
            viewModel = viewModel,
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

    // Followers / Following Sheet with Instagram-Style Follow Buttons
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
private fun CleanStatMetric(
    value: String,
    label: String,
    onClick: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = value,
            style = TabularCounterStyle.copy(fontSize = 17.sp),
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ext.secondaryText,
        )
    }
}

@Composable
private fun CleanVideoGridTile(
    post: Post,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val thumb = post.videoCoverData.ifBlank { post.mediaUrls.firstOrNull().orEmpty() }
    Box(
        modifier = modifier
            .aspectRatio(0.72f)
            .background(Color(0xFF141418))
            .clickable(onClick = onClick)
            .testTag("profile_video_${post.id}"),
    ) {
        if (thumb.isNotBlank()) {
            LumoraMediaSurface(
                mediaUrl = thumb,
                contentDescription = post.caption.ifBlank { "Video" },
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF1A1A22), Color(0xFF0E0E12)))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White.copy(alpha = 0.5f))
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.65f)),
                    ),
                ),
        )

        if (post.pinned) {
            Surface(
                color = TikTokHotPink,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.PushPin, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                    Spacer(Modifier.width(2.dp))
                    Text("Pinned", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(2.dp))
            Text(
                text = formatCompactCount(post.viewsCount.coerceAtLeast(post.likesCount)),
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CleanEditProfileSheet(
    profile: PublicProfile,
    viewModel: LumoraViewModel,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current

    var displayName by remember(profile) { mutableStateOf(profile.displayName) }
    var username by remember(profile) { mutableStateOf(profile.username) }
    var bio by remember(profile) { mutableStateOf(profile.bio) }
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
            Text("Edit Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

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
                Text("Change profile photo", color = Color(0xFF0095F6), fontWeight = FontWeight.SemiBold)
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
                label = { Text("Bio") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = website,
                onValueChange = { website = it.take(120) },
                label = { Text("Website") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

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
                        category = profile.category,
                        websiteUrl = website,
                        avatarData = avatarData,
                        accountType = profile.accountType,
                        privateAccount = isPrivate,
                        isNewProfile = false,
                        onComplete = onDismiss,
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0095F6)),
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
