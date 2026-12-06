package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ThemeMode
import com.example.data.ThemePreferences
import com.example.data.model.AccountType
import com.example.data.model.PrivateUserSettings
import com.example.data.model.PublicProfile
import com.example.data.model.UiState
import com.example.ui.components.AdminBadge
import com.example.ui.components.AdminCrownPill
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LumoraLogoMark
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.AuroraBrush
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.LumoraHeartRed
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.launch

private enum class SettingsSheet {
    ACCOUNTS_CENTER,
    YOUR_ACTIVITY,
    NOTIFICATIONS,
    TIME_MANAGEMENT,
    ACCOUNT_TYPE,
    VERIFIED_INFO,
    ACCOUNT_PRIVACY,
    CLOSE_FRIENDS,
    BLOCKED,
    HIDE_STORY_LIVE,
    MESSAGES_REPLIES,
    INTERACTIONS,
    RESTRICTED,
    HIDDEN_WORDS,
    FAVORITES,
    MUTED,
    LIKE_COUNTS,
    APPEARANCE,
    DEVICE_PERMISSIONS,
    ACCESSIBILITY_LANG,
    DATA_MEDIA,
    ACCOUNT_STATUS,
    LEGAL,
    ABOUT,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: LumoraViewModel,
    themePrefs: ThemePreferences,
    onBack: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenChannels: () -> Unit = {},
    onSignOut: () -> Unit,
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current

    val themeMode by themePrefs.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.DARK)
    val knownAccounts by themePrefs.knownAccounts.collectAsStateWithLifecycle(initialValue = emptyList())
    val savedVideoQuality by themePrefs.videoQuality.collectAsStateWithLifecycle(initialValue = "Auto")
    val localLoginHistory by themePrefs.loginHistory.collectAsStateWithLifecycle(initialValue = emptyList())
    val ownProfileState by viewModel.ownProfileState.collectAsStateWithLifecycle()
    val publicProfiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val settingsOrNull by viewModel.privateSettings.collectAsStateWithLifecycle()
    val ownPosts by viewModel.ownPosts.collectAsStateWithLifecycle()
    val ownStories by viewModel.ownStories.collectAsStateWithLifecycle()
    val savedCollections by viewModel.savedCollections.collectAsStateWithLifecycle()
    val following by viewModel.following.collectAsStateWithLifecycle()
    val followers by viewModel.followers.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdminState.collectAsStateWithLifecycle()
    val videoBackendLabel by viewModel.videoStorageBackendLabelFlow.collectAsStateWithLifecycle()

    val profile = (ownProfileState as? UiState.Success)?.data ?: viewModel.currentProfileOrFallback()
    val settings = settingsOrNull ?: PrivateUserSettings(userId = viewModel.currentUserId)

    var searchQuery by remember { mutableStateOf("") }
    var activeSheet by remember { mutableStateOf<SettingsSheet?>(null) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.showToast("Notification permission granted")
        }
    }

    fun matches(vararg keywords: String): Boolean {
        val q = searchQuery.trim()
        if (q.isBlank()) return true
        return keywords.any { it.contains(q, ignoreCase = true) }
    }

    val totalSavedPosts = remember(savedCollections) { savedCollections.sumOf { it.postIds.size } }
    val themeLabel = when (themeMode) {
        ThemeMode.DARK -> "Dark"
        ThemeMode.LIGHT -> "Light"
        ThemeMode.SYSTEM -> "System"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Settings and activity",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
        }

        // Authentic Compact Search Pill Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .height(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = ext.secondaryText,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text("Search", style = MaterialTheme.typography.bodyMedium, color = ext.secondaryText)
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onBackground),
                        cursorBrush = SolidColor(LumoraBlue),
                        modifier = Modifier.fillMaxWidth().testTag("settings_search_input"),
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear search",
                        tint = ext.secondaryText,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { searchQuery = "" },
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 36.dp),
        ) {
            // 1. YOUR ACCOUNT — ACCOUNTS CENTER
            if (matches("accounts center", "password", "security", "personal details", "2fa", "login")) {
                item {
                    SettingsSectionHeader("Your account", trailingLabel = "Lumora")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeSheet = SettingsSheet.ACCOUNTS_CENTER }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Accounts Center", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Password, security, personal details, multi-account",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryText,
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = ext.secondaryText,
                        )
                    }
                    Text(
                        text = "Manage your connected experiences and account settings across Lumora.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryText,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                    SettingsSectionDivider()
                }
            }

            // 2. HOW YOU USE LUMORA
            val showHowYouUse = matches("saved", "archive", "your activity", "notifications", "time management", "daily limit", "download data")
            if (showHowYouUse) {
                item { SettingsSectionHeader("How you use Lumora") }
                if (matches("saved", "collections", "bookmarks")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.BookmarkBorder,
                            title = "Saved",
                            badge = if (totalSavedPosts > 0) "$totalSavedPosts" else null,
                            onClick = { activeSheet = SettingsSheet.YOUR_ACTIVITY },
                        )
                    }
                }
                if (matches("archive", "stories archive")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.Archive,
                            title = "Archive",
                            badge = if (ownStories.isNotEmpty()) "${ownStories.size}" else null,
                            onClick = { activeSheet = SettingsSheet.YOUR_ACTIVITY },
                        )
                    }
                }
                if (matches("your activity", "activity", "download", "export", "likes", "comments")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.History,
                            title = "Your activity",
                            onClick = { activeSheet = SettingsSheet.YOUR_ACTIVITY },
                        )
                    }
                }
                if (matches("notifications", "push", "alerts", "likes", "messages")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.NotificationsNone,
                            title = "Notifications",
                            onClick = { activeSheet = SettingsSheet.NOTIFICATIONS },
                        )
                    }
                }
                if (matches("time management", "daily limit", "screen time", "break")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.AccessTime,
                            title = "Time management",
                            badge = if (settings.dailyLimitMinutes > 0) "${settings.dailyLimitMinutes}m" else "Off",
                            onClick = { activeSheet = SettingsSheet.TIME_MANAGEMENT },
                        )
                    }
                }
                item { SettingsSectionDivider() }
            }

            // 3. FOR PROFESSIONALS
            val showPro = matches("professional", "dashboard", "creator", "business", "account type", "verified", "channels")
            if (showPro) {
                item { SettingsSectionHeader("For professionals") }
                if (matches("professional", "dashboard", "insights", "analytics", "drafts")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.BarChart,
                            title = "Creator tools and insights",
                            onClick = onOpenDashboard,
                        )
                    }
                }
                if (matches("channels", "broadcast", "communities")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.Campaign,
                            title = "Broadcast channels & communities",
                            onClick = onOpenChannels,
                        )
                    }
                }
                if (matches("account type", "personal", "creator", "business", "switch")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.SwitchAccount,
                            title = "Account type and tools",
                            badge = profile.accountType.lowercase().replaceFirstChar { it.uppercase() },
                            onClick = { activeSheet = SettingsSheet.ACCOUNT_TYPE },
                        )
                    }
                }
                if (matches("verified", "badge")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.Verified,
                            title = "Lumora Verified",
                            badge = if (profile.verified) "Active" else null,
                            onClick = { activeSheet = SettingsSheet.VERIFIED_INFO },
                        )
                    }
                }
                item { SettingsSectionDivider() }
            }

            // 4. WHO CAN SEE YOUR CONTENT
            val showWhoCanSee = matches("account privacy", "private", "public", "close friends", "blocked", "hide story")
            if (showWhoCanSee) {
                item { SettingsSectionHeader("Who can see your content") }
                if (matches("account privacy", "private", "public")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.Lock,
                            title = "Account privacy",
                            badge = if (profile.privateAccount) "Private" else "Public",
                            onClick = { activeSheet = SettingsSheet.ACCOUNT_PRIVACY },
                        )
                    }
                }
                if (matches("close friends", "green ring")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.Stars,
                            title = "Close Friends",
                            badge = "${settings.closeFriendIds.size}",
                            onClick = { activeSheet = SettingsSheet.CLOSE_FRIENDS },
                        )
                    }
                }
                if (matches("blocked", "block")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.Block,
                            title = "Blocked",
                            badge = "${settings.blockedIds.size}",
                            onClick = { activeSheet = SettingsSheet.BLOCKED },
                        )
                    }
                }
                if (matches("hide story", "live")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.VisibilityOff,
                            title = "Hide story and live",
                            badge = "${settings.mutedIds.size}",
                            onClick = { activeSheet = SettingsSheet.HIDE_STORY_LIVE },
                        )
                    }
                }
                item { SettingsSectionDivider() }
            }

            // 5. HOW OTHERS CAN INTERACT WITH YOU
            val showInteract = matches("messages", "story replies", "activity status", "read receipts", "tags", "mentions", "comments", "sharing", "remixes", "restricted", "hidden words")
            if (showInteract) {
                item { SettingsSectionHeader("How others can interact with you") }
                if (matches("messages", "story replies", "activity status", "read receipts")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.AutoMirrored.Filled.Chat,
                            title = "Messages and story replies",
                            onClick = { activeSheet = SettingsSheet.MESSAGES_REPLIES },
                        )
                    }
                }
                if (matches("tags", "mentions")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.AlternateEmail,
                            title = "Tags and mentions",
                            onClick = { activeSheet = SettingsSheet.INTERACTIONS },
                        )
                    }
                }
                if (matches("comments")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.Comment,
                            title = "Comments",
                            onClick = { activeSheet = SettingsSheet.INTERACTIONS },
                        )
                    }
                }
                if (matches("sharing", "remixes", "reuse")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.Repeat,
                            title = "Sharing and reuse",
                            onClick = { activeSheet = SettingsSheet.INTERACTIONS },
                        )
                    }
                }
                if (matches("restricted", "restrict")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.PersonOff,
                            title = "Restricted",
                            badge = "${settings.restrictedIds.size}",
                            onClick = { activeSheet = SettingsSheet.RESTRICTED },
                        )
                    }
                }
                if (matches("hidden words", "filter", "keywords")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.VisibilityOff,
                            title = "Hidden Words",
                            badge = "${settings.hiddenWords.size}",
                            onClick = { activeSheet = SettingsSheet.HIDDEN_WORDS },
                        )
                    }
                }
                item { SettingsSectionDivider() }
            }

            // 6. WHAT YOU SEE
            val showWhatYouSee = matches("favorites", "muted", "like", "share counts", "hide likes")
            if (showWhatYouSee) {
                item { SettingsSectionHeader("What you see") }
                if (matches("favorites", "star")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.StarBorder,
                            title = "Favorites",
                            badge = "${settings.favoriteIds.size}",
                            onClick = { activeSheet = SettingsSheet.FAVORITES },
                        )
                    }
                }
                if (matches("muted", "mute")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.NotificationsOff,
                            title = "Muted accounts",
                            badge = "${settings.mutedIds.size}",
                            onClick = { activeSheet = SettingsSheet.MUTED },
                        )
                    }
                }
                if (matches("like", "share counts", "hide likes")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.FavoriteBorder,
                            title = "Like and share counts",
                            badge = if (settings.hideLikeCountsDefault) "Hidden" else "Visible",
                            onClick = { activeSheet = SettingsSheet.LIKE_COUNTS },
                        )
                    }
                }
                item { SettingsSectionDivider() }
            }

            // 7. YOUR APP AND MEDIA
            val showAppMedia = matches("theme", "dark", "light", "appearance", "permissions", "accessibility", "captions", "language", "data usage", "media quality", "high quality")
            if (showAppMedia) {
                item { SettingsSectionHeader("Your app and media") }
                if (matches("theme", "dark", "light", "appearance")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.DarkMode,
                            title = "Theme & Appearance",
                            badge = themeLabel,
                            testTagName = "settings_theme_row",
                            onClick = { activeSheet = SettingsSheet.APPEARANCE },
                        )
                    }
                }
                if (matches("device permissions", "camera", "permissions")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.PhoneAndroid,
                            title = "Device permissions",
                            onClick = { activeSheet = SettingsSheet.DEVICE_PERMISSIONS },
                        )
                    }
                }
                if (matches("accessibility", "captions", "language", "translations")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.ClosedCaption,
                            title = "Accessibility and translations",
                            badge = settings.languageCode.uppercase(),
                            onClick = { activeSheet = SettingsSheet.ACCESSIBILITY_LANG },
                        )
                    }
                }
                if (matches("data usage", "media quality", "data saver", "high quality")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.DataUsage,
                            title = "Media quality & data usage",
                            badge = if (settings.dataSaverEnabled) "Saver" else "HD",
                            onClick = { activeSheet = SettingsSheet.DATA_MEDIA },
                        )
                    }
                }
                item { SettingsSectionDivider() }
            }

            // 8. MORE INFO AND SUPPORT
            val showInfo = matches("help", "account status", "privacy center", "terms", "guidelines", "about", "lumora")
            if (showInfo) {
                item { SettingsSectionHeader("More info and support") }
                if (matches("account status", "help", "support")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            title = "Account Status & Help",
                            onClick = { activeSheet = SettingsSheet.ACCOUNT_STATUS },
                        )
                    }
                }
                if (matches("privacy", "terms", "guidelines", "policy")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.Policy,
                            title = "Privacy Center & Policies",
                            onClick = { activeSheet = SettingsSheet.LEGAL },
                        )
                    }
                }
                if (matches("about", "version", "lumora", "creator")) {
                    item {
                        SettingsActionRow(
                            icon = Icons.Filled.Info,
                            title = "About",
                            badge = "v1.0.0",
                            onClick = { activeSheet = SettingsSheet.ABOUT },
                        )
                    }
                }
                item { SettingsSectionDivider() }
            }

            // ROLE-GUARDED ADMIN SECTION
            if (isAdmin && matches("admin", "moderation", "reports", "verify", "cloud", "sql", "video")) {
                item {
                    SettingsSectionHeader("Administration")
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF14110B))
                            .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                            .testTag("open_admin_center_btn")
                            .clickable { onOpenAdmin() }
                            .padding(14.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AdminBadge(size = 32.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("BanglaTok Admin Panel", color = Color.White, fontWeight = FontWeight.Bold)
                                    AdminCrownPill(label = "ADMIN")
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "Users, Video Moderation, Trending, Banners, Categories & Analytics",
                                    color = Color(0xFFFDE68A).copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color(0xFFFBBF24))
                        }
                    }
                    SettingsSectionDivider()
                }
            }

            // 9. LOGIN SECTION
            if (matches("login", "add account", "log out", "sign out", "switch")) {
                item {
                    SettingsSectionHeader("Login")
                    Text(
                        text = "Add or switch account",
                        color = LumoraBlue,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSignOut() }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                    )
                    Text(
                        text = "Log out @${profile.username.ifBlank { "account" }}",
                        color = LumoraHeartRed,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_sign_out_btn")
                            .clickable { onSignOut() }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                    )
                    Spacer(Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        com.example.ui.components.BanglaTokBannerLogo(height = 42.dp)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "BanglaTok · Security, Privacy & Creator Controls",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }

    // ==================== INTERACTIVE SETTINGS SUB-SHEETS ====================

    activeSheet?.let { sheet ->
        ModalBottomSheet(
            onDismissRequest = { activeSheet = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ext.elevatedSheet,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (sheet) {
                    SettingsSheet.ACCOUNTS_CENTER -> {
                        Text("Accounts Center", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StoryRingAvatar(
                                avatarData = profile.avatarData,
                                fallbackInitial = profile.username,
                                size = 50.dp,
                                ringState = StoryRingState.UNSEEN,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(profile.displayName.ifBlank { profile.username }, fontWeight = FontWeight.Bold)
                                    if (profile.verified) {
                                        Spacer(Modifier.width(4.dp))
                                        VerifiedBadge(size = 14.dp)
                                    }
                                }
                                Text("@${profile.username} · ${settings.email.ifBlank { "Google Account" }}", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                            }
                        }
                        HorizontalDivider(color = ext.hairlineBorder)
                        SettingsToggleRow(
                            title = "Two-Step Verification (2FA)",
                            subtitle = "Require verified Google security challenge on new logins",
                            checked = settings.twoFactorEnabled,
                            onCheckedChange = { viewModel.updateSettings(mapOf("twoFactorEnabled" to it), "Two-step verification updated") },
                        )
                        HorizontalDivider(color = ext.hairlineBorder)
                        Text("Login History", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        val mergedLoginHistory = remember(settings.loginHistory, localLoginHistory) {
                            (settings.loginHistory + localLoginHistory).distinct().take(10)
                        }
                        if (mergedLoginHistory.isEmpty()) {
                            Text(
                                text = "Active Android device via Google Credential Manager",
                                style = MaterialTheme.typography.labelSmall,
                                color = LumoraGreen,
                            )
                        } else {
                            mergedLoginHistory.forEachIndexed { idx, entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Filled.History, contentDescription = null, tint = if (idx == 0) LumoraGreen else ext.secondaryText, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (idx == 0) "$entry (Active now)" else entry,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (idx == 0) LumoraGreen else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                activeSheet = null
                                onSignOut()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("Switch Google Account")
                        }
                    }

                    SettingsSheet.YOUR_ACTIVITY -> {
                        Text("Your activity", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "One place to manage your interactions, content, saved posts, and downloadable data.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ActivityStatTile("Posts", "${ownPosts.size}", Modifier.weight(1f))
                            ActivityStatTile("Stories", "${ownStories.size}", Modifier.weight(1f))
                            ActivityStatTile("Saved", "$totalSavedPosts", Modifier.weight(1f))
                            ActivityStatTile("Following", "${following.size}", Modifier.weight(1f))
                        }
                        HorizontalDivider(color = ext.hairlineBorder)
                        Text(
                            "Followers: ${followers.size} · Saved collections: ${savedCollections.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                        )
                        Button(
                            onClick = {
                                val jsonExport = """
                                    {
                                      "app": "Lumora",
                                      "username": "${profile.username}",
                                      "displayName": "${profile.displayName}",
                                      "accountType": "${profile.accountType}",
                                      "postsCount": ${ownPosts.size},
                                      "storiesCount": ${ownStories.size},
                                      "followersCount": ${followers.size},
                                      "followingCount": ${following.size},
                                      "savedPostsCount": $totalSavedPosts
                                    }
                                """.trimIndent()
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/json"
                                    putExtra(Intent.EXTRA_SUBJECT, "Lumora Data Export (@${profile.username})")
                                    putExtra(Intent.EXTRA_TEXT, jsonExport)
                                }
                                context.startActivity(Intent.createChooser(share, "Download Your Lumora Information"))
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue),
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Download your information (JSON)", color = Color.White)
                        }
                    }

                    SettingsSheet.NOTIFICATIONS -> {
                        Text("Notifications", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        val allPaused = !settings.notifyLikes && !settings.notifyComments && !settings.notifyFollows && !settings.notifyMessages && !settings.notifyLive
                        SettingsToggleRow(
                            title = "Pause all",
                            subtitle = "Temporarily mute all push notifications",
                            checked = allPaused,
                            onCheckedChange = { pause ->
                                val next = !pause
                                if (next && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                viewModel.updateSettings(
                                    mapOf(
                                        "notifyLikes" to next,
                                        "notifyComments" to next,
                                        "notifyFollows" to next,
                                        "notifyMessages" to next,
                                        "notifyLive" to next,
                                    ),
                                    if (pause) "Notifications paused" else "Notifications resumed",
                                )
                            },
                        )
                        HorizontalDivider(color = ext.hairlineBorder)
                        SettingsToggleRow("Likes & Story reactions", "Posts, Reels, and Stories", settings.notifyLikes) {
                            if (it && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            viewModel.updateSettings(mapOf("notifyLikes" to it))
                        }
                        SettingsToggleRow("Comments & @mentions", "Replies and mentions on posts", settings.notifyComments) {
                            viewModel.updateSettings(mapOf("notifyComments" to it))
                        }
                        SettingsToggleRow("Following and followers", "New followers and requests", settings.notifyFollows) {
                            viewModel.updateSettings(mapOf("notifyFollows" to it))
                        }
                        SettingsToggleRow("Messages & Notes", "Direct messages, group chats, calls", settings.notifyMessages) {
                            viewModel.updateSettings(mapOf("notifyMessages" to it))
                        }
                        SettingsToggleRow("Live & Broadcast Channels", "Creator drops and polls", settings.notifyLive) {
                            viewModel.updateSettings(mapOf("notifyLive" to it))
                        }
                    }

                    SettingsSheet.TIME_MANAGEMENT -> {
                        Text("Time management", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "Set a daily reminder to take a break after spending your selected time on Lumora.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15L to "15m", 30L to "30m", 60L to "1h", 90L to "1h 30m", 0L to "Off").forEach { (mins, label) ->
                                FilterChip(
                                    selected = settings.dailyLimitMinutes == mins,
                                    onClick = { viewModel.updateSettings(mapOf("dailyLimitMinutes" to mins), "Daily reminder set to $label") },
                                    label = { Text(label) },
                                )
                            }
                        }
                    }

                    SettingsSheet.ACCOUNT_TYPE -> {
                        Text("Account type and tools", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "Switch between Personal, Creator, or Business to unlock professional analytics, categories, and contact controls.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                        )
                        AccountType.entries.forEach { type ->
                            val selected = profile.accountType == type.name
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) LumoraBlue.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable {
                                        viewModel.saveProfile(
                                            username = profile.username,
                                            displayName = profile.displayName,
                                            pronouns = profile.pronouns,
                                            bio = profile.bio,
                                            category = profile.category,
                                            websiteUrl = profile.websiteUrl,
                                            avatarData = profile.avatarData,
                                            accountType = type.name,
                                            privateAccount = profile.privateAccount,
                                            isNewProfile = false,
                                        )
                                    }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(type.label, fontWeight = FontWeight.Bold)
                                    Text(
                                        when (type) {
                                            AccountType.PERSONAL -> "Best for sharing with friends and family"
                                            AccountType.CREATOR -> "Insights, drafts, broadcast channels & flexible profile labels"
                                            AccountType.BUSINESS -> "Brand tools, analytics export & professional dashboard"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.secondaryText,
                                    )
                                }
                                if (selected) {
                                    Text("Active", color = LumoraBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    SettingsSheet.VERIFIED_INFO -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            VerifiedBadge(size = 24.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Lumora Verified", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = if (profile.verified) {
                                "Your account @${profile.username} has an active Lumora Verified badge confirming authenticity across posts, Reels, comments, and search."
                            } else {
                                "Verified badges are granted by Lumora administrators to authentic creators, public figures, and trusted community members."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryText,
                        )
                    }

                    SettingsSheet.ACCOUNT_PRIVACY -> {
                        Text("Account privacy", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        SettingsToggleRow(
                            title = "Private account",
                            subtitle = "When your account is private, only followers you approve can follow your private updates.",
                            checked = profile.privateAccount,
                            onCheckedChange = { next ->
                                viewModel.saveProfile(
                                    username = profile.username,
                                    displayName = profile.displayName,
                                    pronouns = profile.pronouns,
                                    bio = profile.bio,
                                    category = profile.category,
                                    websiteUrl = profile.websiteUrl,
                                    avatarData = profile.avatarData,
                                    accountType = profile.accountType,
                                    privateAccount = next,
                                    isNewProfile = false,
                                )
                            },
                        )
                    }

                    SettingsSheet.CLOSE_FRIENDS -> PrivacyListManagerContent(
                        title = "Close Friends",
                        subtitle = "Share Stories and Notes exclusively with your green-ring Close Friends list.",
                        profiles = publicProfiles.filter { it.userId != viewModel.currentUserId },
                        selectedIds = settings.closeFriendIds,
                        onToggle = { uid ->
                            viewModel.toggleUserInPrivacyList("closeFriendIds", uid, "Added to Close Friends", "Removed from Close Friends")
                        },
                    )

                    SettingsSheet.FAVORITES -> PrivacyListManagerContent(
                        title = "Favorites",
                        subtitle = "Posts from Favorites appear higher in your Home feed and under the Favorites feed filter.",
                        profiles = publicProfiles.filter { it.userId != viewModel.currentUserId },
                        selectedIds = settings.favoriteIds,
                        onToggle = { uid ->
                            viewModel.toggleUserInPrivacyList("favoriteIds", uid, "Added to Favorites", "Removed from Favorites")
                        },
                    )

                    SettingsSheet.BLOCKED -> PrivacyListManagerContent(
                        title = "Blocked accounts",
                        subtitle = "Blocked accounts are hidden from your feed, stories, and discovery.",
                        profiles = publicProfiles.filter { it.userId != viewModel.currentUserId },
                        selectedIds = settings.blockedIds,
                        onToggle = { uid ->
                            viewModel.toggleUserInPrivacyList("blockedIds", uid, "Account blocked", "Account unblocked")
                        },
                    )

                    SettingsSheet.RESTRICTED -> PrivacyListManagerContent(
                        title = "Restricted accounts",
                        subtitle = "Limit unwanted interactions without blocking or unfollowing.",
                        profiles = publicProfiles.filter { it.userId != viewModel.currentUserId },
                        selectedIds = settings.restrictedIds,
                        onToggle = { uid ->
                            viewModel.toggleUserInPrivacyList("restrictedIds", uid, "Account restricted", "Account unrestricted")
                        },
                    )

                    SettingsSheet.MUTED, SettingsSheet.HIDE_STORY_LIVE -> PrivacyListManagerContent(
                        title = if (sheet == SettingsSheet.MUTED) "Muted accounts" else "Hide story and live",
                        subtitle = "Hide posts and stories from selected accounts without unfollowing.",
                        profiles = publicProfiles.filter { it.userId != viewModel.currentUserId },
                        selectedIds = settings.mutedIds,
                        onToggle = { uid ->
                            viewModel.toggleUserInPrivacyList("mutedIds", uid, "Account muted", "Account unmuted")
                        },
                    )

                    SettingsSheet.MESSAGES_REPLIES -> {
                        Text("Messages and story replies", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        SettingsToggleRow(
                            title = "Show activity status",
                            subtitle = "Allow accounts you follow and message to see when you were last active.",
                            checked = settings.activityStatusEnabled,
                            onCheckedChange = { viewModel.updateSettings(mapOf("activityStatusEnabled" to it)) },
                        )
                        SettingsToggleRow(
                            title = "Show read receipts",
                            subtitle = "Others can see when you've read their direct messages.",
                            checked = settings.readReceiptsEnabled,
                            onCheckedChange = { viewModel.updateSettings(mapOf("readReceiptsEnabled" to it)) },
                        )
                    }

                    SettingsSheet.INTERACTIONS -> {
                        Text("Comments & Download Permissions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "Control who can comment on your BanglaTok videos by default and whether viewers can download your videos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                        )
                        Text("Default Comment Control", fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("EVERYONE" to "Everyone", "FRIENDS" to "Friends", "NO_ONE" to "No One").forEach { (key, label) ->
                                FilterChip(
                                    selected = settings.commentControlDefault == key,
                                    onClick = {
                                        viewModel.updateSettings(mapOf("commentControlDefault" to key), "Comment control set to $label")
                                    },
                                    label = { Text(label) },
                                )
                            }
                        }
                        SettingsToggleRow(
                            title = "Allow Video Downloads",
                            subtitle = "Let viewers save your public BanglaTok videos offline",
                            checked = settings.allowDownloadDefault,
                            onCheckedChange = {
                                viewModel.updateSettings(mapOf("allowDownloadDefault" to it), if (it) "Downloads allowed" else "Downloads disabled")
                            },
                        )
                        SettingsToggleRow(
                            title = "Filter comments with Hidden Words",
                            subtitle = "${settings.hiddenWords.size} custom filtered words active",
                            checked = settings.hiddenWords.isNotEmpty(),
                            onCheckedChange = { activeSheet = SettingsSheet.HIDDEN_WORDS },
                        )
                    }

                    SettingsSheet.HIDDEN_WORDS -> {
                        var newWord by remember { mutableStateOf("") }
                        Text("Hidden Words", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "Automatically hide comments containing words or phrases you add below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newWord,
                                onValueChange = { newWord = it.take(30) },
                                placeholder = { Text("Add custom word...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val clean = newWord.trim()
                                    if (clean.isNotBlank()) {
                                        viewModel.updateSettings(
                                            mapOf("hiddenWords" to (settings.hiddenWords + clean).distinct().take(50)),
                                            "Added \"$clean\"",
                                        )
                                        newWord = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue),
                            ) {
                                Text("Add", color = Color.White)
                            }
                        }
                        settings.hiddenWords.forEach { word ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(word, modifier = Modifier.weight(1f))
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = "Remove $word",
                                    tint = LumoraHeartRed,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable {
                                            viewModel.updateSettings(mapOf("hiddenWords" to (settings.hiddenWords - word)))
                                        },
                                )
                            }
                        }
                    }

                    SettingsSheet.LIKE_COUNTS -> {
                        Text("Like and share counts", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        SettingsToggleRow(
                            title = "Hide like and share counts",
                            subtitle = "New posts will default to hiding public like totals. You can also toggle this per post.",
                            checked = settings.hideLikeCountsDefault,
                            onCheckedChange = { viewModel.updateSettings(mapOf("hideLikeCountsDefault" to it)) },
                        )
                    }

                    SettingsSheet.APPEARANCE -> {
                        Text("Theme & Appearance", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        listOf(
                            Triple(ThemeMode.DARK, "Dark (OLED Pure Black)", "True #000000 background for zero glare"),
                            Triple(ThemeMode.LIGHT, "Light (Pure White)", "Crisp #FFFFFF canvas with subtle hairlines"),
                            Triple(ThemeMode.SYSTEM, "System default", "Automatically matches your Android display theme"),
                        ).forEach { (mode, title, desc) ->
                            val selected = themeMode == mode
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) LumoraBlue.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant)
                                    .testTag("theme_chip_${mode.name.lowercase()}")
                                    .clickable {
                                        scope.launch { themePrefs.setThemeMode(mode) }
                                        viewModel.showToast("Theme set to $title")
                                    }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(title, fontWeight = FontWeight.Bold)
                                    Text(desc, style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, if (selected) LumoraBlue else ext.secondaryText, CircleShape)
                                        .background(if (selected) LumoraBlue else Color.Transparent),
                                )
                            }
                        }
                    }

                    SettingsSheet.DEVICE_PERMISSIONS -> {
                        Text("Device permissions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        val cameraGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        val audioGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        val notifGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                        PermissionStatusRow("Camera", if (cameraGranted) "Allowed" else "Requested in Create Studio")
                        PermissionStatusRow("Microphone", if (audioGranted) "Allowed" else "Requested for Voice Notes & Reels")
                        PermissionStatusRow("Photos & Videos", "Android Photo Picker (Zero-permission private access)")
                        PermissionStatusRow("Notifications", if (notifGranted) "Allowed" else "Not enabled")
                    }

                    SettingsSheet.ACCESSIBILITY_LANG -> {
                        Text("Accessibility and translations", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        SettingsToggleRow(
                            title = "Always show captions",
                            subtitle = "Automatically display captions on Reels and video stories",
                            checked = settings.captionsEnabled,
                            onCheckedChange = { viewModel.updateSettings(mapOf("captionsEnabled" to it)) },
                        )
                        Text("Preferred Language", fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("en" to "English", "bn" to "বাংলা", "hi" to "हिन्दी", "es" to "Español").forEach { (code, label) ->
                                FilterChip(
                                    selected = settings.languageCode == code,
                                    onClick = { viewModel.updateSettings(mapOf("languageCode" to code), "Language set to $label") },
                                    label = { Text(label) },
                                )
                            }
                        }
                    }

                    SettingsSheet.DATA_MEDIA -> {
                        Text("Video Quality & Storage", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Preferred Playback Quality", fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            com.example.data.model.VideoQualityOption.entries.forEach { qOpt ->
                                FilterChip(
                                    selected = savedVideoQuality == qOpt.label,
                                    onClick = {
                                        scope.launch { themePrefs.setVideoQuality(qOpt.label) }
                                        viewModel.showToast("Video quality set to ${qOpt.label}")
                                    },
                                    label = { Text(qOpt.label, fontSize = 12.sp) },
                                )
                            }
                        }
                        LiquidGlassSurface(
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Active Video Storage Engine", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                }
                                Text(
                                    text = videoBackendLabel,
                                    color = LumoraBlue,
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                        SettingsToggleRow(
                            title = "Use less mobile data",
                            subtitle = "Reduce video preloading on cellular connections",
                            checked = settings.dataSaverEnabled,
                            onCheckedChange = { viewModel.updateSettings(mapOf("dataSaverEnabled" to it)) },
                        )
                        SettingsToggleRow(
                            title = "Upload at highest quality",
                            subtitle = "Always upload crisp 9:16 HD BanglaTok videos",
                            checked = settings.highQualityUploads,
                            onCheckedChange = { viewModel.updateSettings(mapOf("highQualityUploads" to it)) },
                        )
                    }

                    SettingsSheet.ACCOUNT_STATUS -> {
                        Text("Account Status", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = LumoraGreen, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("Your account is in good standing", fontWeight = FontWeight.Bold, color = LumoraGreen)
                        }
                        Text(
                            "You have no removed content or Community Guidelines restrictions. Your posts and Reels are eligible for Explore and Reels recommendations.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                        )
                    }

                    SettingsSheet.LEGAL -> {
                        Text("Privacy Center & Policies", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Terms of Service", fontWeight = FontWeight.Bold)
                        Text(
                            "You retain ownership of all photos, Reels, and stories shared on Lumora while agreeing to follow community safety standards.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                        )
                        Text("Privacy Policy", fontWeight = FontWeight.Bold)
                        Text(
                            "Lumora signs you in with Google Credential Manager and stores data in owner-isolated Cloud Firestore collections with strict zero-trust security rules.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                        )
                    }

                    SettingsSheet.ABOUT -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LumoraLogoMark(size = 44.dp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Lumora", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("Version 1.0.0 · Native Android APK", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                            }
                        }
                        Text("Share Your Light. Connect Everyone.", style = MaterialTheme.typography.bodyMedium)
                        HorizontalDivider(color = ext.hairlineBorder)
                        Text(
                            "Created by Prachurjo Sorkar Porosh (sorkarporosh6@gmail.com) · © 2026 Lumora",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.secondaryText,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(
    title: String,
    trailingLabel: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = LocalLumoraColors.current.secondaryText,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        if (trailingLabel != null) {
            Text(
                text = trailingLabel,
                style = MaterialTheme.typography.labelMedium,
                color = LumoraBlue,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    badge: String? = null,
    testTagName: String? = null,
    onClick: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTagName != null) Modifier.testTag(testTagName) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (!badge.isNullOrBlank()) {
            Text(
                text = badge,
                style = MaterialTheme.typography.bodyMedium,
                color = ext.secondaryText,
                modifier = Modifier.padding(end = 4.dp),
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = ext.secondaryText,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SettingsSectionDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(top = 6.dp),
        thickness = 4.dp,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    )
}

@Composable
private fun ActivityStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(label, style = MaterialTheme.typography.labelSmall, color = LocalLumoraColors.current.secondaryText)
        }
    }
}

@Composable
private fun PermissionStatusRow(name: String, status: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(name, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text(status, style = MaterialTheme.typography.labelSmall, color = LocalLumoraColors.current.secondaryText)
    }
}

@Composable
private fun PrivacyListManagerContent(
    title: String,
    subtitle: String,
    profiles: List<PublicProfile>,
    selectedIds: List<String>,
    onToggle: (String) -> Unit,
) {
    val ext = LocalLumoraColors.current
    var search by remember { mutableStateOf("") }
    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
    OutlinedTextField(
        value = search,
        onValueChange = { search = it },
        placeholder = { Text("Search users...") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    val filtered = profiles.filter {
        search.isBlank() || it.username.contains(search, ignoreCase = true) || it.displayName.contains(search, ignoreCase = true)
    }
    if (filtered.isEmpty()) {
        Text("No matching accounts found.", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
    } else {
        filtered.take(25).forEach { user ->
            val checked = selectedIds.contains(user.userId)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle(user.userId) }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StoryRingAvatar(
                    avatarData = user.avatarData,
                    fallbackInitial = user.username,
                    size = 40.dp,
                    ringState = StoryRingState.NONE,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(user.username, fontWeight = FontWeight.Bold)
                    Text(user.displayName, style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                }
                Switch(checked = checked, onCheckedChange = { onToggle(user.userId) })
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = LocalLumoraColors.current.secondaryText)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

// =========================================================================
// ROLE-GUARDED ADMIN MODERATION CENTER
// =========================================================================

@Composable
fun AdminCenterScreen(
    viewModel: LumoraViewModel,
    themePrefs: ThemePreferences,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    AdminCommandCenterScreen(
        viewModel = viewModel,
        themePrefs = themePrefs,
        onBack = onBack,
        onOpenProfile = onOpenProfile,
    )
}

@Suppress("unused")
@Composable
private fun LegacyAdminCenterScreen(
    viewModel: LumoraViewModel,
    themePrefs: ThemePreferences,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    BackHandler { onBack() }

    val ext = LocalLumoraColors.current
    val scope = rememberCoroutineScope()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val profiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val adminRoster by viewModel.adminRoster.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdminState.collectAsStateWithLifecycle()
    val videoBackendLabel by viewModel.videoStorageBackendLabelFlow.collectAsStateWithLifecycle()
    val savedCloudSqlUrl by themePrefs.cloudSqlApiUrl.collectAsStateWithLifecycle(initialValue = "")

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchUser by remember { mutableStateOf("") }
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
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            AdminBadge(size = 24.dp)
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Admin Center",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            AdminCrownPill(label = "ROYAL ADMIN")
            Spacer(Modifier.width(8.dp))
        }

        if (!isAdmin) {
            Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("Admin access is restricted to verified Lumora administrators.", color = LumoraHeartRed)
            }
            return
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Reports", fontSize = 11.sp, maxLines = 1) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Verify", fontSize = 11.sp, maxLines = 1) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("News", fontSize = 11.sp, maxLines = 1) })
            Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Admins", fontSize = 11.sp, maxLines = 1) })
            Tab(selected = selectedTab == 4, onClick = { selectedTab = 4 }, text = { Text("Cloud SQL", fontSize = 11.sp, maxLines = 1) })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (reports.isEmpty()) {
                        item {
                            Text("No moderation reports in the queue.", color = ext.secondaryText, style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        items(reports, key = { it.id }) { report ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("${report.targetType} · ${report.status}", fontWeight = FontWeight.Bold, color = LumoraBlue)
                                        Spacer(Modifier.weight(1f))
                                        Text(formatRelativeTime(report.createdAt), style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(report.reason, style = MaterialTheme.typography.bodyMedium)
                                    Text("Target ID: ${report.targetId}", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { viewModel.adminUpdateReport(report.id, "REVIEWED", "Reviewed by admin") }) {
                                            Text("Review", fontSize = 12.sp)
                                        }
                                        Button(
                                            onClick = { viewModel.adminUpdateReport(report.id, "RESOLVED", "Resolved by admin") },
                                            colors = ButtonDefaults.buttonColors(containerColor = LumoraGreen),
                                        ) {
                                            Text("Resolve", color = Color.White, fontSize = 12.sp)
                                        }
                                        TextButton(onClick = { viewModel.adminUpdateReport(report.id, "DISMISSED", "Dismissed") }) {
                                            Text("Dismiss", color = LumoraHeartRed, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    OutlinedTextField(
                        value = searchUser,
                        onValueChange = { searchUser = it },
                        placeholder = { Text("Search users to grant/revoke verified badge...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    val filtered = profiles.filter {
                        searchUser.isBlank() || it.username.contains(searchUser, ignoreCase = true) || it.displayName.contains(searchUser, ignoreCase = true)
                    }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filtered, key = { it.userId }) { user ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().clickable { onOpenProfile(user.userId) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    StoryRingAvatar(
                                        avatarData = user.avatarData,
                                        fallbackInitial = user.username,
                                        size = 40.dp,
                                        ringState = StoryRingState.NONE,
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("@${user.username}", fontWeight = FontWeight.Bold)
                                            if (user.verified) {
                                                Spacer(Modifier.width(4.dp))
                                                VerifiedBadge(size = 14.dp)
                                            }
                                        }
                                        Text(user.displayName, style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                                    }
                                    Switch(
                                        checked = user.verified,
                                        onCheckedChange = { next -> viewModel.adminToggleVerified(user.userId, next) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Publish Platform Announcement", fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = announceTitle,
                                    onValueChange = { announceTitle = it.take(100) },
                                    label = { Text("Announcement title") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                OutlinedTextField(
                                    value = announceBody,
                                    onValueChange = { announceBody = it.take(600) },
                                    label = { Text("Announcement body") },
                                    maxLines = 4,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    onClick = {
                                        if (announceTitle.isNotBlank() && announceBody.isNotBlank()) {
                                            viewModel.adminPublishAnnouncement(announceTitle.trim(), announceBody.trim())
                                            announceTitle = ""
                                            announceBody = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue),
                                ) {
                                    Icon(Icons.Filled.Verified, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Publish to All Users", color = Color.White)
                                }
                            }
                        }
                    }
                    items(announcements, key = { it.id }) { ann ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(ann.title, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(ann.body, style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                                Spacer(Modifier.height(4.dp))
                                Text(formatRelativeTime(ann.createdAt), style = MaterialTheme.typography.labelSmall, color = LumoraBlue)
                            }
                        }
                    }
                }
            }

            3 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AdminBadge(size = 20.dp)
                                    Text("Add New Admin", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                }
                                Text(
                                    "Grant verified Google accounts full Admin Center access and the exclusive Royal Admin Crown badge.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryText,
                                )
                                OutlinedTextField(
                                    value = newAdminEmail,
                                    onValueChange = { newAdminEmail = it.take(160) },
                                    label = { Text("New admin Google email") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_add_email_input"),
                                )
                                OutlinedTextField(
                                    value = newAdminNote,
                                    onValueChange = { newAdminNote = it.take(120) },
                                    label = { Text("Role / Note (e.g. Moderator)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    onClick = {
                                        if (newAdminEmail.isNotBlank()) {
                                            viewModel.adminAddAdmin(email = newAdminEmail.trim(), note = newAdminNote.trim())
                                            newAdminEmail = ""
                                            newAdminNote = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("admin_add_submit_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue),
                                ) {
                                    Text("Add Admin", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF14110B)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.55f), RoundedCornerShape(16.dp)),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AdminBadge(size = 22.dp)
                                    AdminCrownPill(label = "FOUNDER · SUPER ADMIN")
                                }
                                Text("prachurjosorkarporosh@gmail.com", fontWeight = FontWeight.Bold, color = Color.White)
                                Text("sorkarporosh6@gmail.com (Creator)", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFDE68A))
                            }
                        }
                    }

                    items(adminRoster, key = { it.id }) { admin ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AdminBadge(size = 20.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(admin.email, fontWeight = FontWeight.Bold)
                                    if (admin.note.isNotBlank()) {
                                        Text(admin.note, style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                                    }
                                }
                                TextButton(onClick = { viewModel.adminRemoveAdmin(admin.email, admin.targetUid) }) {
                                    Text("Remove", color = LumoraHeartRed)
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        LiquidGlassSurface(
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Rounded.Storage, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(24.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text("Cloud SQL Video Storage", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                        Text(videoBackendLabel, color = LumoraBlue, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Text(
                                    "Connect your Google Cloud SQL / Cloud Run video API endpoint below. Lumora automatically authenticates uploads using your Firebase ID token and stores video metadata + chunks into PostgreSQL tables (cloud_sql_video_schema.sql).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryText,
                                )
                                OutlinedTextField(
                                    value = cloudSqlEndpointInput,
                                    onValueChange = { cloudSqlEndpointInput = it.take(240) },
                                    label = { Text("Cloud SQL API Base URL") },
                                    placeholder = { Text("https://lumora-video-api.run.app") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_cloud_sql_url_input"),
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = {
                                            val clean = cloudSqlEndpointInput.trim().trimEnd('/')
                                            scope.launch {
                                                themePrefs.setCloudSqlApiUrl(clean)
                                                viewModel.updateCloudSqlEndpoint(clean)
                                                viewModel.showToast(
                                                    if (clean.isBlank()) "Switched to Built-in Cloud Video Sync"
                                                    else "Cloud SQL Video Endpoint activated",
                                                )
                                            }
                                        },
                                        modifier = Modifier.weight(1f).testTag("admin_cloud_sql_save_btn"),
                                        colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue),
                                    ) {
                                        Text("Save & Enable", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.testCloudSqlEndpoint(cloudSqlEndpointInput) },
                                        modifier = Modifier.weight(1f).testTag("admin_cloud_sql_test_btn"),
                                    ) {
                                        Icon(Icons.Rounded.WifiTethering, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Test API")
                                    }
                                }
                                if (cloudSqlEndpointInput.isNotBlank()) {
                                    TextButton(
                                        onClick = {
                                            cloudSqlEndpointInput = ""
                                            scope.launch {
                                                themePrefs.setCloudSqlApiUrl("")
                                                viewModel.updateCloudSqlEndpoint("")
                                                viewModel.showToast("Using built-in Lumora Cloud Video Sync")
                                            }
                                        },
                                    ) {
                                        Text("Reset to Built-in Cloud Sync", color = ext.secondaryText)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("How Cloud Video Upload & Playback Works", fontWeight = FontWeight.Bold)
                                Text(
                                    "1. Pick any video in Spark Studio (Motion Reel or Post).\n" +
                                        "2. If a Cloud SQL API URL is set, Lumora uploads via HTTPS multipart POST /api/videos/upload with Bearer Auth into PostgreSQL (lumora_videos & lumora_video_chunks).\n" +
                                        "3. If no external API is configured, Lumora automatically stores video chunks in Cloud Sync (/videoAssets/{id}/chunks) and streams smoothly via ExoPlayer cache across all devices — zero setup errors!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryText,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
