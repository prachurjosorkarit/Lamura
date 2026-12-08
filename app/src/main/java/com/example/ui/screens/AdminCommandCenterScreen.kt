package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ThemePreferences
import com.example.data.model.Post
import com.example.data.model.PublicProfile
import com.example.data.model.StoryItem
import com.example.ui.components.AdminCrownPill
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LumoraAdminCrownShield
import com.example.ui.components.LumoraDualToneIcon
import com.example.ui.components.LumoraIconType
import com.example.ui.components.LumoraJewelVerifiedBadge
import com.example.ui.components.LumoraMediaSurface
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.LumoraHeartRed
import com.example.ui.theme.TabularCounterStyle
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.launch

private val AdminGold = Color(0xFFFFC94D)
private val AdminGoldDeep = Color(0xFFD98B14)
private val AdminCyan = Color(0xFF00E5FF)
private val AdminElectric = Color(0xFF0066FF)
private val AdminGoldBrush = Brush.linearGradient(listOf(AdminGold, AdminGoldDeep))
private val AdminObsidianBrush = Brush.verticalGradient(listOf(Color(0xFF070910), Color(0xFF0C1020), Color(0xFF05070C)))

private enum class AdminCommandTab(val label: String) {
    OVERVIEW("Overview"),
    BOOST("Boost Studio"),
    USERS("Users"),
    CONTENT("Content"),
    REPORTS("Reports"),
    PLATFORM("Platform & Team"),
}

@Composable
fun AdminCommandCenterScreen(
    viewModel: LumoraViewModel,
    themePrefs: ThemePreferences,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    BackHandler { onBack() }

    val ext = LocalLumoraColors.current
    val scope = rememberCoroutineScope()
    val isAdmin by viewModel.isAdminState.collectAsStateWithLifecycle()
    val profiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val allPosts by viewModel.allPostsForAdmin.collectAsStateWithLifecycle()
    val allStories by viewModel.allStoriesForAdmin.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val adminRoster by viewModel.adminRoster.collectAsStateWithLifecycle()
    val platformConfig by viewModel.platformConfig.collectAsStateWithLifecycle()
    val videoBackendLabel by viewModel.videoStorageBackendLabelFlow.collectAsStateWithLifecycle()
    val savedCloudSqlUrl by themePrefs.cloudSqlApiUrl.collectAsStateWithLifecycle(initialValue = "")

    var selectedTab by remember { mutableStateOf(AdminCommandTab.OVERVIEW) }
    var boostSubTab by remember { mutableIntStateOf(0) } // 0 = Users, 1 = Posts/Reels, 2 = Stories
    var userSearch by remember { mutableStateOf("") }
    var contentSearch by remember { mutableStateOf("") }
    var focusedBoostUserId by remember { mutableStateOf<String?>(null) }

    // Dialog states
    var suspendTarget by remember { mutableStateOf<PublicProfile?>(null) }
    var suspendReasonInput by remember { mutableStateOf("") }
    var editUserTarget by remember { mutableStateOf<PublicProfile?>(null) }
    var editDisplayName by remember { mutableStateOf("") }
    var editBio by remember { mutableStateOf("") }
    var editAccountType by remember { mutableStateOf("PERSONAL") }

    // Custom exact boost dialog
    var exactBoostUser by remember { mutableStateOf<PublicProfile?>(null) }
    var exactFollowersInput by remember { mutableStateOf("") }
    var exactFollowingInput by remember { mutableStateOf("") }
    var exactProfileViewsInput by remember { mutableStateOf("") }

    var exactBoostPost by remember { mutableStateOf<Post?>(null) }
    var exactLikesInput by remember { mutableStateOf("") }
    var exactViewsInput by remember { mutableStateOf("") }
    var exactRepostsInput by remember { mutableStateOf("") }

    var exactBoostStory by remember { mutableStateOf<StoryItem?>(null) }
    var exactStoryViewsInput by remember { mutableStateOf("") }
    var exactStoryLikesInput by remember { mutableStateOf("") }

    // Platform config form states
    var bannerEnabled by remember(platformConfig.broadcastBannerEnabled) { mutableStateOf(platformConfig.broadcastBannerEnabled) }
    var bannerText by remember(platformConfig.broadcastBannerText) { mutableStateOf(platformConfig.broadcastBannerText) }
    var bannerLevel by remember(platformConfig.broadcastBannerLevel) { mutableStateOf(platformConfig.broadcastBannerLevel.ifBlank { "INFO" }) }
    var bannerActionTag by remember(platformConfig.bannerActionTag) { mutableStateOf(platformConfig.bannerActionTag.ifBlank { "#BanglaTok" }) }
    var bannerImageUrl by remember(platformConfig.bannerImageUrl) { mutableStateOf(platformConfig.bannerImageUrl) }
    var defaultVideoQuality by remember(platformConfig.defaultVideoQuality) { mutableStateOf(platformConfig.defaultVideoQuality.ifBlank { "Auto" }) }
    var newCategoryInput by remember { mutableStateOf("") }
    var postingEnabled by remember(platformConfig.postingEnabled) { mutableStateOf(platformConfig.postingEnabled) }
    var signupsEnabled by remember(platformConfig.signupsEnabled) { mutableStateOf(platformConfig.signupsEnabled) }
    var maintenanceMsg by remember(platformConfig.maintenanceMessage) { mutableStateOf(platformConfig.maintenanceMessage) }
    var releaseVersionCode by remember(platformConfig.latestVersionCode) {
        mutableStateOf(
            if (platformConfig.latestVersionCode > 0) platformConfig.latestVersionCode.toString()
            else com.example.BuildConfig.VERSION_CODE.toString(),
        )
    }
    var releaseVersionName by remember(platformConfig.latestVersionName) {
        mutableStateOf(platformConfig.latestVersionName.ifBlank { com.example.BuildConfig.VERSION_NAME })
    }
    var releaseNotes by remember(platformConfig.updateNotes) { mutableStateOf(platformConfig.updateNotes) }
    var releaseDownloadUrl by remember(platformConfig.updateDownloadUrl) { mutableStateOf(platformConfig.updateDownloadUrl) }
    var releaseForceUpdate by remember(platformConfig.forceUpdate) { mutableStateOf(platformConfig.forceUpdate) }
    var announceTitle by remember { mutableStateOf("") }
    var announceBody by remember { mutableStateOf("") }
    var newAdminEmail by remember { mutableStateOf("") }
    var newAdminNote by remember { mutableStateOf("") }
    var cloudSqlEndpointInput by remember(savedCloudSqlUrl) {
        mutableStateOf(savedCloudSqlUrl.ifBlank { viewModel.activeCloudSqlUrl })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminObsidianBrush)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Obsidian & Gold Liquid Glass Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("admin_back_btn"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            LumoraAdminCrownShield(size = 26.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "BanglaTok Admin",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
                Text(
                    text = "Trending · Banners · Categories · Users · Boosts",
                    style = MaterialTheme.typography.labelSmall,
                    color = AdminGold,
                )
            }
            AdminCrownPill(label = "ROYAL")
        }

        if (!isAdmin) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                LiquidGlassSurface(shape = RoundedCornerShape(24.dp)) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        LumoraAdminCrownShield(size = 48.dp)
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Admin Access Required",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Only verified BanglaTok administrators can access All-Control moderation and Boost Studio.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f),
                        )
                    }
                }
            }
            return
        }

        // Scrollable 6-Tab Gold/Obsidian Pill Switcher
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(AdminCommandTab.entries) { tab ->
                val active = selectedTab == tab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .then(
                            if (active) Modifier.background(AdminGoldBrush)
                            else Modifier
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(999.dp)),
                        )
                        .testTag("admin_tab_${tab.name.lowercase()}")
                        .clickable { selectedTab = tab }
                        .padding(horizontal = 15.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (active) Color.Black else Color.White.copy(alpha = 0.85f),
                    )
                }
            }
        }

        // Active Tab Body
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (selectedTab) {
                AdminCommandTab.OVERVIEW -> {
                    val verifiedCount = profiles.count { it.verified }
                    val suspendedCount = profiles.count { it.suspended }
                    val openReports = reports.count { it.status == "OPEN" }
                    val totalLikes = allPosts.sumOf { it.likesCount }
                    val totalViews = allPosts.sumOf { it.viewsCount }

                    item {
                        AdminGlassCard(borderColor = AdminGold.copy(alpha = 0.45f)) {
                            Text(
                                text = "PLATFORM TELEMETRY",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                                color = AdminGold,
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AdminKpiTile("Users", formatCompactCount(profiles.size.toLong()), AdminCyan, Modifier.weight(1f))
                                AdminKpiTile("Verified", formatCompactCount(verifiedCount.toLong()), AdminElectric, Modifier.weight(1f))
                                AdminKpiTile("Suspended", formatCompactCount(suspendedCount.toLong()), LumoraHeartRed, Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AdminKpiTile("Posts/Reels", formatCompactCount(allPosts.size.toLong()), AdminGold, Modifier.weight(1f))
                                AdminKpiTile("Total Likes", formatCompactCount(totalLikes), Color(0xFFFF5C8A), Modifier.weight(1f))
                                AdminKpiTile("Total Views", formatCompactCount(totalViews), LumoraGreen, Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AdminKpiTile("Active Stories", formatCompactCount(allStories.size.toLong()), Color(0xFFA78BFA), Modifier.weight(1f))
                                AdminKpiTile("Open Reports", formatCompactCount(openReports.toLong()), if (openReports > 0) LumoraHeartRed else LumoraGreen, Modifier.weight(1f))
                                AdminKpiTile("Broadcast", if (platformConfig.broadcastBannerEnabled) "LIVE" else "OFF", if (platformConfig.broadcastBannerEnabled) AdminCyan else Color.Gray, Modifier.weight(1f))
                            }
                        }
                    }

                    item {
                        AdminGlassCard {
                            Text("Quick Command Actions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { selectedTab = AdminCommandTab.BOOST },
                                    colors = ButtonDefaults.buttonColors(containerColor = AdminGold, contentColor = Color.Black),
                                    modifier = Modifier.weight(1f).testTag("admin_quick_boost_btn"),
                                ) {
                                    Text("Boost Studio", fontWeight = FontWeight.ExtraBold)
                                }
                                Button(
                                    onClick = { selectedTab = AdminCommandTab.USERS },
                                    colors = ButtonDefaults.buttonColors(containerColor = AdminElectric, contentColor = Color.White),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Manage Users", fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { selectedTab = AdminCommandTab.CONTENT },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Moderate Content", color = Color.White)
                                }
                                OutlinedButton(
                                    onClick = { selectedTab = AdminCommandTab.PLATFORM },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Broadcast Banner", color = AdminCyan)
                                }
                            }
                        }
                    }
                }

                AdminCommandTab.BOOST -> {
                    item {
                        AdminGlassCard(borderColor = AdminCyan.copy(alpha = 0.45f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LumoraDualToneIcon(
                                    type = LumoraIconType.BOOST,
                                    contentDescription = "Boost Studio",
                                    size = 24.dp,
                                    selected = true,
                                    activeTint = AdminCyan,
                                )
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("Metric Boost Studio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    Text("Instantly boost Followers, Likes, Views & Reposts across any user, post, reel, or story.", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Users (Followers)", "Posts & Reels", "Stories").forEachIndexed { idx, label ->
                                    val sel = boostSubTab == idx
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (sel) AdminElectric else Color.White.copy(alpha = 0.08f))
                                            .border(1.dp, if (sel) AdminCyan else Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                                            .testTag("boost_subtab_$idx")
                                            .clickable { boostSubTab = idx }
                                            .padding(vertical = 9.dp, horizontal = 6.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (boostSubTab == 0) {
                        item {
                            OutlinedTextField(
                                value = userSearch,
                                onValueChange = { userSearch = it },
                                placeholder = { Text("Search user to boost followers / views...") },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().testTag("boost_user_search"),
                            )
                        }
                        val sortedUsers = profiles
                            .filter {
                                userSearch.isBlank() ||
                                    it.username.contains(userSearch, ignoreCase = true) ||
                                    it.displayName.contains(userSearch, ignoreCase = true)
                            }
                            .sortedByDescending { it.userId == focusedBoostUserId }
                        items(sortedUsers, key = { "boost_u_${it.userId}" }) { user ->
                            AdminGlassCard(
                                borderColor = if (user.userId == focusedBoostUserId) AdminGold else Color.White.copy(alpha = 0.12f),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    StoryRingAvatar(user.avatarData, user.username, size = 44.dp, ringState = StoryRingState.NONE)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(user.displayName.ifBlank { user.username }, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                            if (user.verified) {
                                                Spacer(Modifier.width(4.dp))
                                                LumoraJewelVerifiedBadge(size = 14.dp)
                                            }
                                        }
                                        Text(
                                            text = "@${user.username} · ${formatCompactCount(user.followersCount)} followers · ${formatCompactCount(user.profileViewsCount)} views",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AdminCyan,
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            exactBoostUser = user
                                            exactFollowersInput = user.followersCount.toString()
                                            exactFollowingInput = user.followingCount.toString()
                                            exactProfileViewsInput = user.profileViewsCount.toString()
                                        },
                                    ) {
                                        Text("Custom", color = AdminGold, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text("Boost Followers", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(5.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    listOf(100L to "+100", 1_000L to "+1K", 10_000L to "+10K", 100_000L to "+100K").forEach { (delta, lbl) ->
                                        BoostPillButton(
                                            label = lbl,
                                            accent = AdminGold,
                                            modifier = Modifier.weight(1f).testTag("boost_followers_${user.userId}_$delta"),
                                        ) {
                                            viewModel.adminBoostProfileStats(
                                                targetUid = user.userId,
                                                followersCount = user.followersCount + delta,
                                                label = "Boosted @${user.username} $lbl followers",
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text("Boost Profile Views", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(5.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    listOf(500L to "+500", 5_000L to "+5K", 25_000L to "+25K").forEach { (delta, lbl) ->
                                        BoostPillButton(
                                            label = lbl,
                                            accent = AdminCyan,
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            viewModel.adminBoostProfileStats(
                                                targetUid = user.userId,
                                                profileViewsCount = user.profileViewsCount + delta,
                                                label = "Boosted @${user.username} $lbl views",
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else if (boostSubTab == 1) {
                        item {
                            OutlinedTextField(
                                value = contentSearch,
                                onValueChange = { contentSearch = it },
                                placeholder = { Text("Search post or reel by author or caption...") },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        val filteredPosts = allPosts.filter {
                            contentSearch.isBlank() ||
                                it.authorUsername.contains(contentSearch, ignoreCase = true) ||
                                it.caption.contains(contentSearch, ignoreCase = true)
                        }
                        items(filteredPosts, key = { "boost_p_${it.id}" }) { post ->
                            AdminGlassCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (post.mediaUrls.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .size(52.dp)
                                                .clip(RoundedCornerShape(10.dp)),
                                        ) {
                                            LumoraMediaSurface(post.mediaUrls.first(), modifier = Modifier.fillMaxSize())
                                        }
                                        Spacer(Modifier.width(10.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "@${post.authorUsername} · ${post.postType}",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                        )
                                        Text(
                                            text = post.caption.ifBlank { "(Media post)" },
                                            color = Color.White.copy(alpha = 0.72f),
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "❤️ ${formatCompactCount(post.likesCount)}  👁 ${formatCompactCount(post.viewsCount)}  🔁 ${formatCompactCount(post.repostsCount)}",
                                            color = AdminCyan,
                                            style = TabularCounterStyle.copy(fontSize = 11.sp),
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            exactBoostPost = post
                                            exactLikesInput = post.likesCount.toString()
                                            exactViewsInput = post.viewsCount.toString()
                                            exactRepostsInput = post.repostsCount.toString()
                                        },
                                    ) {
                                        Text("Custom", color = AdminGold, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text("Boost Likes", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    listOf(100L to "+100", 1_000L to "+1K", 10_000L to "+10K").forEach { (delta, lbl) ->
                                        BoostPillButton(lbl, Color(0xFFFF4D6D), Modifier.weight(1f)) {
                                            viewModel.adminBoostPostStats(
                                                postId = post.id,
                                                likesCount = post.likesCount + delta,
                                                label = "Boosted $lbl Likes",
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text("Boost Views & Reposts", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    BoostPillButton("+1K Views", AdminCyan, Modifier.weight(1f)) {
                                        viewModel.adminBoostPostStats(post.id, viewsCount = post.viewsCount + 1_000L, label = "Boosted +1K Views")
                                    }
                                    BoostPillButton("+10K Views", AdminElectric, Modifier.weight(1f)) {
                                        viewModel.adminBoostPostStats(post.id, viewsCount = post.viewsCount + 10_000L, label = "Boosted +10K Views")
                                    }
                                    BoostPillButton("+500 Reposts", AdminGold, Modifier.weight(1f)) {
                                        viewModel.adminBoostPostStats(post.id, repostsCount = post.repostsCount + 500L, label = "Boosted +500 Reposts")
                                    }
                                }
                            }
                        }
                    } else {
                        if (allStories.isEmpty()) {
                            item {
                                AdminGlassCard {
                                    Text("No active stories to boost right now.", color = Color.White.copy(alpha = 0.7f))
                                }
                            }
                        }
                        items(allStories, key = { "boost_s_${it.id}" }) { story ->
                            AdminGlassCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    StoryRingAvatar(story.authorAvatar, story.authorUsername, size = 40.dp, ringState = StoryRingState.UNSEEN)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("@${story.authorUsername} · ${story.mediaType} Story", color = Color.White, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "👁 ${formatCompactCount(story.viewsCount)} views · ❤️ ${formatCompactCount(story.likesCount)} likes",
                                            color = AdminCyan,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            exactBoostStory = story
                                            exactStoryViewsInput = story.viewsCount.toString()
                                            exactStoryLikesInput = story.likesCount.toString()
                                        },
                                    ) {
                                        Text("Custom", color = AdminGold)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    BoostPillButton("+500 Views", AdminCyan, Modifier.weight(1f)) {
                                        viewModel.adminBoostStoryStats(story.id, viewsCount = story.viewsCount + 500L, label = "Boosted +500 Story Views")
                                    }
                                    BoostPillButton("+5K Views", AdminElectric, Modifier.weight(1f)) {
                                        viewModel.adminBoostStoryStats(story.id, viewsCount = story.viewsCount + 5_000L, label = "Boosted +5K Story Views")
                                    }
                                    BoostPillButton("+500 Likes", Color(0xFFFF4D6D), Modifier.weight(1f)) {
                                        viewModel.adminBoostStoryStats(story.id, likesCount = story.likesCount + 500L, label = "Boosted +500 Story Likes")
                                    }
                                }
                            }
                        }
                    }
                }

                AdminCommandTab.USERS -> {
                    item {
                        OutlinedTextField(
                            value = userSearch,
                            onValueChange = { userSearch = it },
                            placeholder = { Text("Search users to verify, suspend, or edit...") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    val filteredUsers = profiles.filter {
                        userSearch.isBlank() ||
                            it.username.contains(userSearch, ignoreCase = true) ||
                            it.displayName.contains(userSearch, ignoreCase = true)
                    }
                    items(filteredUsers, key = { "admin_u_${it.userId}" }) { user ->
                        AdminGlassCard(
                            borderColor = if (user.suspended) LumoraHeartRed.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.12f),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { onOpenProfile(user.userId) },
                            ) {
                                StoryRingAvatar(user.avatarData, user.username, size = 44.dp, ringState = StoryRingState.NONE)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Text(user.displayName.ifBlank { user.username }, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                        if (user.verified) LumoraJewelVerifiedBadge(size = 15.dp)
                                        if (user.suspended) {
                                            Surface(color = LumoraHeartRed.copy(alpha = 0.25f), shape = RoundedCornerShape(999.dp)) {
                                                Text("SUSPENDED", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = LumoraHeartRed, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                            }
                                        }
                                    }
                                    Text(
                                        text = "@${user.username} · ${user.accountType} · ${formatCompactCount(user.followersCount)} followers",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.7f),
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                BoostPillButton(
                                    label = if (user.verified) "Unverify" else "Verify",
                                    accent = if (user.verified) Color.Gray else AdminCyan,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    viewModel.adminToggleVerified(user.userId, !user.verified)
                                }
                                BoostPillButton(
                                    label = if (user.suspended) "Reinstate" else "Suspend",
                                    accent = if (user.suspended) LumoraGreen else LumoraHeartRed,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    if (user.suspended) {
                                        viewModel.adminToggleUserSuspended(user.userId, false)
                                    } else {
                                        suspendTarget = user
                                        suspendReasonInput = ""
                                    }
                                }
                                BoostPillButton(
                                    label = "Edit",
                                    accent = AdminElectric,
                                    modifier = Modifier.weight(0.8f),
                                ) {
                                    editUserTarget = user
                                    editDisplayName = user.displayName
                                    editBio = user.bio
                                    editAccountType = user.accountType
                                }
                                BoostPillButton(
                                    label = "Boost",
                                    accent = AdminGold,
                                    modifier = Modifier.weight(0.85f),
                                ) {
                                    focusedBoostUserId = user.userId
                                    boostSubTab = 0
                                    selectedTab = AdminCommandTab.BOOST
                                }
                            }
                        }
                    }
                }

                AdminCommandTab.CONTENT -> {
                    item {
                        OutlinedTextField(
                            value = contentSearch,
                            onValueChange = { contentSearch = it },
                            placeholder = { Text("Search posts & reels to spotlight, lock, or delete...") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    val filteredPosts = allPosts.filter {
                        contentSearch.isBlank() ||
                            it.authorUsername.contains(contentSearch, ignoreCase = true) ||
                            it.caption.contains(contentSearch, ignoreCase = true)
                    }
                    items(filteredPosts, key = { "mod_p_${it.id}" }) { post ->
                        AdminGlassCard(
                            borderColor = when {
                                post.trendingPinned -> com.example.ui.theme.TikTokHotPink.copy(alpha = 0.7f)
                                post.featuredSpotlight -> AdminGold.copy(alpha = 0.65f)
                                else -> Color.White.copy(alpha = 0.12f)
                            },
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("@${post.authorUsername}", color = Color.White, fontWeight = FontWeight.Bold)
                                        Text("· ${post.category} · ${post.visibility}", color = AdminCyan, fontSize = 11.sp)
                                        if (post.trendingPinned) {
                                            Text("🔥 TRENDING", color = com.example.ui.theme.TikTokHotPink, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                        if (post.featuredSpotlight) {
                                            Text("★ SPOTLIGHT", color = AdminGold, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                    Text(
                                        text = post.caption.ifBlank { "(Video clip)" },
                                        color = Color.White.copy(alpha = 0.78f),
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                BoostPillButton(
                                    label = if (post.trendingPinned) "Unpin 🔥" else "Trending 🔥",
                                    accent = com.example.ui.theme.TikTokHotPink,
                                    modifier = Modifier.weight(1.1f),
                                ) {
                                    viewModel.adminToggleTrendingPinned(post)
                                }
                                BoostPillButton(
                                    label = if (post.featuredSpotlight) "Unfeature" else "Spotlight",
                                    accent = AdminGold,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    viewModel.adminTogglePostSpotlight(post)
                                }
                                BoostPillButton(
                                    label = if (post.commentsDisabled) "Unlock" else "Lock Cmt",
                                    accent = AdminElectric,
                                    modifier = Modifier.weight(0.95f),
                                ) {
                                    viewModel.adminTogglePostComments(post)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                BoostPillButton(
                                    label = if (post.visibility == "ARCHIVED") "Restore" else "Hide Video",
                                    accent = AdminCyan,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    viewModel.adminSetPostVisibility(post, if (post.visibility == "ARCHIVED") "PUBLIC" else "ARCHIVED")
                                }
                                BoostPillButton(
                                    label = "Delete Video",
                                    accent = LumoraHeartRed,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    viewModel.deletePost(post.id)
                                }
                            }
                        }
                    }
                    if (allStories.isNotEmpty()) {
                        item {
                            Text(
                                text = "ACTIVE STORIES (${allStories.size})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AdminGold,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                        items(allStories, key = { "mod_s_${it.id}" }) { story ->
                            AdminGlassCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("@${story.authorUsername} · ${story.mediaType} · ${story.textOverlay.take(28)}", color = Color.White, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    TextButton(onClick = { viewModel.deleteStory(story.id) }) {
                                        Text("Delete", color = LumoraHeartRed, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                AdminCommandTab.REPORTS -> {
                    if (reports.isEmpty()) {
                        item {
                            AdminGlassCard {
                                Text("Moderation queue is crystal clear — zero reports!", color = LumoraGreen, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    } else {
                        items(reports, key = { it.id }) { report ->
                            val isOpen = report.status == "OPEN"
                            AdminGlassCard(borderColor = if (isOpen) LumoraHeartRed.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${report.targetType} · ${report.status}",
                                        color = if (isOpen) LumoraHeartRed else LumoraGreen,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text("ID: ${report.targetId.take(10)}", color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(report.reason, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                                if (isOpen) {
                                    Spacer(Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        if (report.targetType == "POST") {
                                            BoostPillButton("Delete Post", LumoraHeartRed, Modifier.weight(1f)) {
                                                viewModel.deletePost(report.targetId)
                                                viewModel.adminUpdateReport(report.id, "RESOLVED", "Post removed by admin")
                                            }
                                        }
                                        BoostPillButton("Resolve", LumoraGreen, Modifier.weight(1f)) {
                                            viewModel.adminUpdateReport(report.id, "RESOLVED", "Reviewed & resolved")
                                        }
                                        BoostPillButton("Dismiss", Color.Gray, Modifier.weight(1f)) {
                                            viewModel.adminUpdateReport(report.id, "DISMISSED", "No policy violation")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AdminCommandTab.PLATFORM -> {
                    // Global Banner Management, App Settings & Video Quality
                    item {
                        AdminGlassCard(borderColor = AdminCyan.copy(alpha = 0.5f)) {
                            Text("BANNER MANAGEMENT & APP SETTINGS", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AdminCyan, letterSpacing = 0.9.sp)
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Promo & Broadcast Banner", color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("Shown live on Discover carousel & Home feed", color = Color.White.copy(alpha = 0.65f), style = MaterialTheme.typography.labelSmall)
                                }
                                Switch(checked = bannerEnabled, onCheckedChange = { bannerEnabled = it })
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = bannerText,
                                onValueChange = { bannerText = it.take(240) },
                                label = { Text("Banner Headline") },
                                modifier = Modifier.fillMaxWidth().testTag("admin_broadcast_input"),
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = bannerActionTag,
                                onValueChange = { bannerActionTag = it.take(40) },
                                label = { Text("Clickable Tag (e.g. #BanglaTok)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = bannerImageUrl,
                                onValueChange = { bannerImageUrl = it.take(400) },
                                label = { Text("Optional Banner Image URL") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("INFO", "PROMO", "ALERT").forEach { lvl ->
                                    FilterChip(
                                        selected = bannerLevel == lvl,
                                        onClick = { bannerLevel = lvl },
                                        label = { Text(lvl) },
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("Default App Video Quality", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                                items(com.example.data.model.VideoQualityOption.entries) { qOpt ->
                                    FilterChip(
                                        selected = defaultVideoQuality == qOpt.label,
                                        onClick = { defaultVideoQuality = qOpt.label },
                                        label = { Text(qOpt.label, fontSize = 11.sp) },
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text("Global Video Uploads Enabled", color = Color.White, modifier = Modifier.weight(1f))
                                Switch(checked = postingEnabled, onCheckedChange = { postingEnabled = it })
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text("New Signups Enabled", color = Color.White, modifier = Modifier.weight(1f))
                                Switch(checked = signupsEnabled, onCheckedChange = { signupsEnabled = it })
                            }
                            OutlinedTextField(
                                value = maintenanceMsg,
                                onValueChange = { maintenanceMsg = it.take(200) },
                                label = { Text("Maintenance Notice (optional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    viewModel.updatePlatformConfig(
                                        broadcastBannerEnabled = bannerEnabled,
                                        broadcastBannerText = bannerText,
                                        broadcastBannerLevel = bannerLevel,
                                        postingEnabled = postingEnabled,
                                        signupsEnabled = signupsEnabled,
                                        maintenanceMessage = maintenanceMsg,
                                        bannerImageUrl = bannerImageUrl,
                                        bannerActionTag = bannerActionTag,
                                        managedCategories = platformConfig.managedCategories,
                                        defaultVideoQuality = defaultVideoQuality,
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AdminGold, contentColor = Color.Black),
                                modifier = Modifier.fillMaxWidth().testTag("admin_save_platform_config_btn"),
                            ) {
                                Text("Save Banner & App Settings", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }

                    // Live App Release & Update Publisher (Auto + Manual Check)
                    item {
                        AdminGlassCard(borderColor = Color(0xFFA855F7).copy(alpha = 0.6f)) {
                            Text(
                                "APP RELEASE & AUTO-UPDATE PUBLISHER",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFC084FC),
                                letterSpacing = 0.9.sp,
                            )
                            Text(
                                "Publish a new BanglaTok build to notify all installed apps automatically and via Settings → Check for Updates.",
                                color = Color.White.copy(alpha = 0.72f),
                                style = MaterialTheme.typography.labelSmall,
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = releaseVersionCode,
                                    onValueChange = { releaseVersionCode = it.filter(Char::isDigit).take(6) },
                                    label = { Text("Version Code") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = releaseVersionName,
                                    onValueChange = { releaseVersionName = it.take(24) },
                                    label = { Text("Version Name") },
                                    placeholder = { Text("2.4") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = releaseDownloadUrl,
                                onValueChange = { releaseDownloadUrl = it.take(300) },
                                label = { Text("Release / Download URL (https://...)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = releaseNotes,
                                onValueChange = { releaseNotes = it.take(480) },
                                label = { Text("What's New / Changelog") },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Require Mandatory Update", color = Color.White, style = MaterialTheme.typography.bodySmall)
                                Switch(checked = releaseForceUpdate, onCheckedChange = { releaseForceUpdate = it })
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    viewModel.publishAppReleaseUpdate(
                                        latestVersionCode = releaseVersionCode.toIntOrNull() ?: com.example.BuildConfig.VERSION_CODE,
                                        latestVersionName = releaseVersionName.ifBlank { com.example.BuildConfig.VERSION_NAME },
                                        updateNotes = releaseNotes,
                                        updateDownloadUrl = releaseDownloadUrl,
                                        forceUpdate = releaseForceUpdate,
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA855F7), contentColor = Color.White),
                                modifier = Modifier.fillMaxWidth().testTag("admin_publish_app_update_btn"),
                            ) {
                                Text("Publish App Update Notice", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }

                    // Category Management (Live Discover & Studio Categories)
                    item {
                        AdminGlassCard(borderColor = com.example.ui.theme.TikTokHotPink.copy(alpha = 0.5f)) {
                            Text("CATEGORY MANAGEMENT", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = com.example.ui.theme.TikTokHotPink, letterSpacing = 0.9.sp)
                            Text("Manage BanglaTok Discover & Create Studio categories live.", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newCategoryInput,
                                    onValueChange = { newCategoryInput = it.take(24) },
                                    label = { Text("New Category") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                Button(
                                    onClick = {
                                        val clean = newCategoryInput.trim()
                                        if (clean.isNotBlank()) {
                                            val updated = (platformConfig.managedCategories + clean).distinct().take(20)
                                            viewModel.adminUpdateCategories(updated)
                                            newCategoryInput = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.TikTokHotPink),
                                ) {
                                    Text("Add", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(platformConfig.managedCategories) { cat ->
                                    Surface(
                                        onClick = {
                                            if (platformConfig.managedCategories.size > 1) {
                                                viewModel.adminUpdateCategories(platformConfig.managedCategories - cat)
                                            }
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color.White.copy(alpha = 0.1f),
                                    ) {
                                        Text(
                                            text = "$cat ×",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Publish Announcement
                    item {
                        AdminGlassCard {
                            Text("Publish Community Announcement", color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = announceTitle,
                                onValueChange = { announceTitle = it.take(80) },
                                label = { Text("Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = announceBody,
                                onValueChange = { announceBody = it.take(400) },
                                label = { Text("Announcement body") },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    if (announceTitle.isNotBlank() && announceBody.isNotBlank()) {
                                        viewModel.adminPublishAnnouncement(announceTitle, announceBody)
                                        announceTitle = ""
                                        announceBody = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AdminElectric, contentColor = Color.White),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Publish Announcement", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Video Backend Config
                    item {
                        AdminGlassCard {
                            Text("Video Storage Server", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Active: $videoBackendLabel", color = AdminCyan, style = MaterialTheme.typography.labelSmall)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = cloudSqlEndpointInput,
                                onValueChange = { cloudSqlEndpointInput = it },
                                label = { Text("Cloud SQL API URL (optional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    val cleaned = cloudSqlEndpointInput.trim()
                                    scope.launch { themePrefs.setCloudSqlApiUrl(cleaned) }
                                    viewModel.updateCloudSqlEndpoint(cleaned)
                                    viewModel.showToast("Video backend endpoint saved")
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Save Endpoint")
                            }
                        }
                    }

                    // Admin Roster
                    item {
                        AdminGlassCard(borderColor = AdminGold.copy(alpha = 0.45f)) {
                            Text("ADMIN TEAM ROSTER", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AdminGold)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = newAdminEmail,
                                onValueChange = { newAdminEmail = it },
                                label = { Text("Grant Admin by Google Email") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = newAdminNote,
                                onValueChange = { newAdminNote = it.take(80) },
                                label = { Text("Role note (e.g. Co-Admin)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    if (newAdminEmail.isNotBlank()) {
                                        viewModel.adminAddAdmin(email = newAdminEmail, note = newAdminNote)
                                        newAdminEmail = ""
                                        newAdminNote = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AdminGold, contentColor = Color.Black),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Add Admin", fontWeight = FontWeight.Bold)
                            }
                            if (adminRoster.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                adminRoster.forEach { rec ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rec.email.ifBlank { rec.targetUid }, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                            if (rec.note.isNotBlank()) {
                                                Text(rec.note, color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
                                            }
                                        }
                                        TextButton(onClick = { viewModel.adminRemoveAdmin(rec.email, rec.targetUid) }) {
                                            Text("Remove", color = LumoraHeartRed, fontSize = 12.sp)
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

    // Suspend User Dialog
    suspendTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { suspendTarget = null },
            title = { Text("Suspend @${target.username}?", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = suspendReasonInput,
                    onValueChange = { suspendReasonInput = it.take(200) },
                    label = { Text("Reason shown to user") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.adminToggleUserSuspended(target.userId, true, suspendReasonInput)
                        suspendTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LumoraHeartRed),
                ) { Text("Suspend", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { suspendTarget = null }) { Text("Cancel") } },
        )
    }

    // Edit User Details Dialog
    editUserTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { editUserTarget = null },
            title = { Text("Edit @${target.username}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editDisplayName, onValueChange = { editDisplayName = it.take(64) }, label = { Text("Display Name") }, singleLine = true)
                    OutlinedTextField(value = editBio, onValueChange = { editBio = it.take(220) }, label = { Text("Bio") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("PERSONAL", "CREATOR", "BUSINESS").forEach { t ->
                            FilterChip(selected = editAccountType == t, onClick = { editAccountType = t }, label = { Text(t, fontSize = 11.sp) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.adminUpdateUserDetails(target.userId, editDisplayName, editBio, editAccountType)
                    editUserTarget = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editUserTarget = null }) { Text("Cancel") } },
        )
    }

    // Exact Custom User Boost Dialog
    exactBoostUser?.let { target ->
        AlertDialog(
            onDismissRequest = { exactBoostUser = null },
            title = { Text("Set Exact Stats · @${target.username}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = exactFollowersInput,
                        onValueChange = { exactFollowersInput = it.filter(Char::isDigit).take(10) },
                        label = { Text("Followers Count") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = exactFollowingInput,
                        onValueChange = { exactFollowingInput = it.filter(Char::isDigit).take(10) },
                        label = { Text("Following Count") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = exactProfileViewsInput,
                        onValueChange = { exactProfileViewsInput = it.filter(Char::isDigit).take(10) },
                        label = { Text("Profile Views Count") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.adminBoostProfileStats(
                        targetUid = target.userId,
                        followersCount = exactFollowersInput.toLongOrNull(),
                        followingCount = exactFollowingInput.toLongOrNull(),
                        profileViewsCount = exactProfileViewsInput.toLongOrNull(),
                        label = "Updated @${target.username} stats",
                    )
                    exactBoostUser = null
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { exactBoostUser = null }) { Text("Cancel") } },
        )
    }

    // Exact Custom Post/Reel Boost Dialog
    exactBoostPost?.let { target ->
        AlertDialog(
            onDismissRequest = { exactBoostPost = null },
            title = { Text("Set Exact Post Metrics", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = exactLikesInput,
                        onValueChange = { exactLikesInput = it.filter(Char::isDigit).take(10) },
                        label = { Text("Likes Count") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = exactViewsInput,
                        onValueChange = { exactViewsInput = it.filter(Char::isDigit).take(10) },
                        label = { Text("Views Count") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = exactRepostsInput,
                        onValueChange = { exactRepostsInput = it.filter(Char::isDigit).take(10) },
                        label = { Text("Reposts Count") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.adminBoostPostStats(
                        postId = target.id,
                        likesCount = exactLikesInput.toLongOrNull(),
                        viewsCount = exactViewsInput.toLongOrNull(),
                        repostsCount = exactRepostsInput.toLongOrNull(),
                        label = "Updated post metrics",
                    )
                    exactBoostPost = null
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { exactBoostPost = null }) { Text("Cancel") } },
        )
    }

    // Exact Custom Story Boost Dialog
    exactBoostStory?.let { target ->
        AlertDialog(
            onDismissRequest = { exactBoostStory = null },
            title = { Text("Set Exact Story Metrics", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = exactStoryViewsInput,
                        onValueChange = { exactStoryViewsInput = it.filter(Char::isDigit).take(10) },
                        label = { Text("Story Views") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = exactStoryLikesInput,
                        onValueChange = { exactStoryLikesInput = it.filter(Char::isDigit).take(10) },
                        label = { Text("Story Likes") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.adminBoostStoryStats(
                        storyId = target.id,
                        viewsCount = exactStoryViewsInput.toLongOrNull(),
                        likesCount = exactStoryLikesInput.toLongOrNull(),
                        label = "Updated story metrics",
                    )
                    exactBoostStory = null
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { exactBoostStory = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun AdminGlassCard(
    borderColor: Color = Color.White.copy(alpha = 0.12f),
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF101526).copy(alpha = 0.92f))
            .border(1.dp, borderColor, RoundedCornerShape(22.dp))
            .padding(14.dp),
    ) {
        content()
    }
}

@Composable
private fun AdminKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(0.8.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            color = accent,
            style = TabularCounterStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.ExtraBold),
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun BoostPillButton(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.18f))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
