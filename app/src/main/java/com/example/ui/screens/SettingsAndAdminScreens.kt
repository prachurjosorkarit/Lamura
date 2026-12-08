package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.MarkChatRead
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.BuildConfig
import com.example.data.ThemeMode
import com.example.data.ThemePreferences
import com.example.data.model.AccountType
import com.example.data.model.PrivateUserSettings
import com.example.data.model.UiState
import com.example.data.model.VideoQualityOption
import com.example.ui.components.AdminBadge
import com.example.ui.components.AdminCrownPill
import com.example.ui.components.BanglaTokFramelessLogo
import com.example.ui.components.BanglaTokUpdateAvailableSheet
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.LumoraHeartRed
import com.example.ui.theme.TikTokHotPink
import com.example.util.BanglaTokBackgroundSyncWorker
import com.example.util.BanglaTokNotificationHelper
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val DEVELOPER_PHOTO_URL =
    "https://pictureurl.com/api/storage/file?key=u%2Fanon%2F9056917a-86a0-4786-8b01-56cdd84b8a34-img_launcher_icon_1788283637356.jpg"
private const val DEVELOPER_EMAIL = "prachurjosorkarporosh@gmail.com"
private val NeonPurple = Color(0xFFA855F7)
private val ElectricBlue = Color(0xFF3987FF)

private enum class SettingsModal {
    SAFETY_LISTS,
    SECURITY_HISTORY,
    VIDEO_QUALITY,
    COMMENT_CONTROLS,
    ACCOUNT_TYPE,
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
    val savedVideoQuality by themePrefs.videoQuality.collectAsStateWithLifecycle(initialValue = "Auto")
    val autoCheckUpdates by themePrefs.autoCheckUpdates.collectAsStateWithLifecycle(initialValue = true)
    val backgroundAlertsEnabled by themePrefs.backgroundAlertsEnabled.collectAsStateWithLifecycle(initialValue = true)
    val autoScrollVideos by themePrefs.autoScrollVideos.collectAsStateWithLifecycle(initialValue = false)
    val localLoginHistory by themePrefs.loginHistory.collectAsStateWithLifecycle(initialValue = emptyList())

    val ownProfileState by viewModel.ownProfileState.collectAsStateWithLifecycle()
    val publicProfiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val settingsOrNull by viewModel.privateSettings.collectAsStateWithLifecycle()
    val platformConfig by viewModel.platformConfig.collectAsStateWithLifecycle()
    val ownPosts by viewModel.ownPosts.collectAsStateWithLifecycle()
    val ownStories by viewModel.ownStories.collectAsStateWithLifecycle()
    val savedCollections by viewModel.savedCollections.collectAsStateWithLifecycle()
    val following by viewModel.following.collectAsStateWithLifecycle()
    val followers by viewModel.followers.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdminState.collectAsStateWithLifecycle()

    val profile = (ownProfileState as? UiState.Success)?.data ?: viewModel.currentProfileOrFallback()
    val settings = settingsOrNull ?: PrivateUserSettings(userId = viewModel.currentUserId)

    var searchQuery by remember { mutableStateOf("") }
    var activeModal by remember { mutableStateOf<SettingsModal?>(null) }
    var showUpdateSheet by remember { mutableStateOf(false) }
    var showDevPhotoLightbox by remember { mutableStateOf(false) }
    var cacheBytes by remember { mutableLongStateOf(0L) }
    var isClearingCache by remember { mutableStateOf(false) }
    var lastSyncMs by remember { mutableLongStateOf(BanglaTokNotificationHelper.getLastBackgroundSyncMs(context)) }
    var isSyncingNow by remember { mutableStateOf(false) }

    var hasNotifPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED,
        )
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            BanglaTokBackgroundSyncWorker.schedulePeriodicSync(context)
            BanglaTokBackgroundSyncWorker.triggerImmediateSync(context)
            viewModel.showToast("Phone alerts enabled")
        } else {
            viewModel.showToast("Notification permission denied")
        }
    }

    LaunchedEffect(Unit) {
        cacheBytes = withContext(Dispatchers.IO) { computeDirectoryBytes(context.cacheDir) }
    }

    val updateAvailable = platformConfig.latestVersionCode > BuildConfig.VERSION_CODE
    val iosCanvasBg = if (ext.isDark) Color(0xFF0A0A12) else Color(0xFFF2F2F7)
    val iosCardBg = if (ext.isDark) Color(0xFF141522) else Color.White
    val iosCardBorder = if (ext.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)

    fun matches(vararg keywords: String): Boolean {
        val q = searchQuery.trim()
        if (q.isBlank()) return true
        return keywords.any { it.contains(q, ignoreCase = true) }
    }

    fun shareBanglaTokApp() {
        val url = platformConfig.updateDownloadUrl.trim()
            .takeIf { it.startsWith("http://") || it.startsWith("https://") }
            ?: "https://banglatok.app"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Join me on BanglaTok!")
            putExtra(
                Intent.EXTRA_TEXT,
                "Watch & create short videos with me on BanglaTok (@${profile.username.ifBlank { "banglatok" }})! $url",
            )
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share BanglaTok"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(iosCanvasBg)
            .statusBarsPadding(),
    ) {
        // Clean iOS Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("settings_back_btn"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.4).sp,
                modifier = Modifier.weight(1f),
            )
            BanglaTokFramelessLogo(
                size = 28.dp,
                onDarkSurface = ext.isDark,
                animated = true,
                glowing = false,
                modifier = Modifier.padding(end = 10.dp),
            )
        }

        // Compact Rounded Pill Search Bar
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (ext.isDark) Color(0xFF1A1C2B) else Color(0xFFE5E5EA),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .height(40.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = ext.secondaryText,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search settings, updates, privacy…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryText,
                            maxLines = 1,
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onBackground),
                        cursorBrush = SolidColor(ElectricBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_search_input"),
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // 1. ACCOUNT HERO GROUP CARD
            if (matches("profile", "account", "creator", "channels", "studio", "dashboard")) {
                item(key = "group_account_hero") {
                    IosSettingsGroupCard(cardColor = iosCardBg, borderColor = iosCardBorder) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StoryRingAvatar(
                                avatarData = profile.avatarData,
                                fallbackInitial = profile.displayName.ifBlank { profile.username },
                                size = 56.dp,
                                ringState = StoryRingState.UNSEEN,
                            )
                            Spacer(Modifier.width(13.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = profile.displayName.ifBlank { profile.username },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (profile.verified) {
                                        Spacer(Modifier.width(4.dp))
                                        VerifiedBadge(size = 15.dp)
                                    }
                                    if (isAdmin) {
                                        Spacer(Modifier.width(4.dp))
                                        AdminBadge(size = 15.dp)
                                    }
                                }
                                Text(
                                    text = "@${profile.username.ifBlank { "banglatok" }} · ${settings.email.ifBlank { "Google Account" }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(6.dp))
                                Surface(
                                    onClick = { activeModal = SettingsModal.ACCOUNT_TYPE },
                                    color = NeonPurple.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(0.7.dp, NeonPurple.copy(alpha = 0.36f)),
                                ) {
                                    Text(
                                        text = "${profile.accountType.lowercase().replaceFirstChar { it.uppercase() }} Account ▾",
                                        color = NeonPurple,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }

                        IosGroupDivider(insetStart = 16.dp)

                        IosNavRow(
                            icon = Icons.Filled.BarChart,
                            iconBg = Color(0xFF7C3AED),
                            title = "Creator Studio & Insights",
                            subtitle = "Analytics, drafts & audience growth",
                            onClick = onOpenDashboard,
                        )
                        IosGroupDivider()
                        IosNavRow(
                            icon = Icons.Filled.Campaign,
                            iconBg = Color(0xFF0EA5E9),
                            title = "Broadcast Channels",
                            subtitle = "Manage & join BanglaTok communities",
                            onClick = onOpenChannels,
                        )
                    }
                }
            }

            // 2. ROLE-GUARDED ADMIN COMMAND CENTER CARD
            if (isAdmin && matches("admin", "moderation", "reports", "update", "release", "verify")) {
                item(key = "group_admin") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        IosSectionLabel("ADMINISTRATION")
                        Surface(
                            onClick = onOpenAdmin,
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF16120A),
                            border = BorderStroke(1.1.dp, Color(0xFFF59E0B).copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_admin_center_btn"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AdminBadge(size = 34.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = "BanglaTok Admin Panel",
                                            color = Color.White,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                        AdminCrownPill(label = "ADMIN")
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "Publish App Updates, Users, Moderation & Spotlight",
                                        color = Color(0xFFFDE68A).copy(alpha = 0.85f),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color(0xFFFBBF24),
                                )
                            }
                        }
                    }
                }
            }

            // 3. APPEARANCE & PLAYBACK GROUP
            if (matches("theme", "dark", "light", "appearance", "video", "quality", "auto scroll", "hd", "data saver", "captions")) {
                item(key = "group_appearance_playback") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        IosSectionLabel("APPEARANCE & PLAYBACK")
                        IosSettingsGroupCard(cardColor = iosCardBg, borderColor = iosCardBorder) {
                            // Segmented Light / Dark / System Picker
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 13.dp)
                                    .testTag("settings_theme_row"),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IosIconBadge(icon = Icons.Filled.DarkMode, bgColor = Color(0xFF5856D6))
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = "Theme",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (ext.isDark) Color(0xFF0E0F18) else Color(0xFFEBEBF0),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(3.dp),
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        listOf(
                                            ThemeMode.LIGHT to "Light",
                                            ThemeMode.DARK to "Dark",
                                            ThemeMode.SYSTEM to "System",
                                        ).forEach { (mode, label) ->
                                            val active = themeMode == mode
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .then(
                                                        if (active) Modifier.background(Brush.horizontalGradient(listOf(NeonPurple, ElectricBlue)))
                                                        else Modifier,
                                                    )
                                                    .clickable {
                                                        scope.launch { themePrefs.setThemeMode(mode) }
                                                    }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (active) Color.White else ext.secondaryText,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            IosGroupDivider()

                            IosToggleRow(
                                icon = Icons.Filled.PlayCircleOutline,
                                iconBg = TikTokHotPink,
                                title = "Auto-Scroll Next Video",
                                subtitle = "Automatically advance when a clip ends",
                                checked = autoScrollVideos,
                                onCheckedChange = { enabled ->
                                    scope.launch { themePrefs.setAutoScrollVideos(enabled) }
                                },
                            )
                            IosGroupDivider()
                            IosNavRow(
                                icon = Icons.Filled.Tune,
                                iconBg = Color(0xFF007AFF),
                                title = "Default Video Quality",
                                trailingBadge = savedVideoQuality,
                                onClick = { activeModal = SettingsModal.VIDEO_QUALITY },
                            )
                            IosGroupDivider()
                            IosToggleRow(
                                icon = Icons.Filled.Hd,
                                iconBg = Color(0xFF34C759),
                                title = "HD Video Uploads",
                                subtitle = "Upload videos in crisp full resolution",
                                checked = settings.highQualityUploads,
                                onCheckedChange = { enabled ->
                                    viewModel.updateSettings(mapOf("highQualityUploads" to enabled))
                                },
                            )
                            IosGroupDivider()
                            IosToggleRow(
                                icon = Icons.Filled.DataUsage,
                                iconBg = Color(0xFFFF9500),
                                title = "Data Saver",
                                subtitle = "Reduce cellular data while browsing videos",
                                checked = settings.dataSaverEnabled,
                                onCheckedChange = { enabled ->
                                    viewModel.updateSettings(mapOf("dataSaverEnabled" to enabled))
                                },
                            )
                            IosGroupDivider()
                            IosToggleRow(
                                icon = Icons.Filled.ClosedCaption,
                                iconBg = Color(0xFF06B6D4),
                                title = "Auto Captions",
                                subtitle = "Show captions when available on clips",
                                checked = settings.captionsEnabled,
                                onCheckedChange = { enabled ->
                                    viewModel.updateSettings(mapOf("captionsEnabled" to enabled))
                                },
                            )
                        }
                    }
                }
            }

            // 4. NOTIFICATIONS & BACKGROUND SYNC GROUP
            if (matches("notification", "push", "background", "sync", "alert", "likes", "comments", "messages", "live")) {
                item(key = "group_notifications") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        IosSectionLabel("NOTIFICATIONS & BACKGROUND SYNC")
                        IosSettingsGroupCard(cardColor = iosCardBg, borderColor = iosCardBorder) {
                            if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(TikTokHotPink.copy(alpha = 0.12f))
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.NotificationsActive,
                                        contentDescription = null,
                                        tint = TikTokHotPink,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Spacer(Modifier.width(11.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Allow Phone Notifications",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = "Needed to deliver alerts when BanglaTok is closed",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.secondaryText,
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                        shape = RoundedCornerShape(999.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = TikTokHotPink, contentColor = Color.White),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    ) {
                                        Text("Allow", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                IosGroupDivider(insetStart = 0.dp)
                            }

                            IosToggleRow(
                                icon = Icons.Rounded.Schedule,
                                iconBg = NeonPurple,
                                title = "Background Alerts (Every 15 min)",
                                subtitle = "Battery-friendly WorkManager check when app is closed",
                                checked = backgroundAlertsEnabled,
                                onCheckedChange = { enabled ->
                                    scope.launch {
                                        themePrefs.setBackgroundAlertsEnabled(enabled)
                                        if (enabled) {
                                            if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                            BanglaTokBackgroundSyncWorker.schedulePeriodicSync(context)
                                            viewModel.showToast("15-min background alerts active")
                                        } else {
                                            BanglaTokBackgroundSyncWorker.cancelPeriodicSync(context)
                                            viewModel.showToast("Background alerts paused")
                                        }
                                    }
                                },
                            )
                            IosGroupDivider()
                            IosNavRow(
                                icon = Icons.Filled.Refresh,
                                iconBg = ElectricBlue,
                                title = if (isSyncingNow) "Syncing Alerts…" else "Sync Alerts Now",
                                subtitle = formatLastSyncSubtitle(lastSyncMs),
                                trailingBadge = if (isSyncingNow) "…" else "Run",
                                onClick = {
                                    if (!isSyncingNow) {
                                        scope.launch {
                                            isSyncingNow = true
                                            BanglaTokBackgroundSyncWorker.triggerImmediateSync(context)
                                            delay(900L)
                                            BanglaTokNotificationHelper.markLastBackgroundSync(context)
                                            lastSyncMs = BanglaTokNotificationHelper.getLastBackgroundSyncMs(context)
                                            isSyncingNow = false
                                            viewModel.showToast("Background notification sync triggered")
                                        }
                                    }
                                },
                            )
                            IosGroupDivider()
                            IosToggleRow(
                                icon = Icons.Filled.NotificationsNone,
                                iconBg = Color(0xFFFF3B30),
                                title = "Direct Messages",
                                checked = settings.notifyMessages,
                                onCheckedChange = { viewModel.updateSettings(mapOf("notifyMessages" to it)) },
                            )
                            IosGroupDivider()
                            IosToggleRow(
                                icon = Icons.Filled.FavoriteBorder,
                                iconBg = TikTokHotPink,
                                title = "Likes & Reactions",
                                checked = settings.notifyLikes,
                                onCheckedChange = { viewModel.updateSettings(mapOf("notifyLikes" to it)) },
                            )
                            IosGroupDivider()
                            IosToggleRow(
                                icon = Icons.Filled.Comment,
                                iconBg = Color(0xFF007AFF),
                                title = "Comments & Mentions",
                                checked = settings.notifyComments,
                                onCheckedChange = { viewModel.updateSettings(mapOf("notifyComments" to it)) },
                            )
                            IosGroupDivider()
                            IosToggleRow(
                                icon = Icons.Rounded.AutoAwesome,
                                iconBg = Color(0xFF34C759),
                                title = "New Followers & Live Calls",
                                checked = settings.notifyFollows && settings.notifyLive,
                                onCheckedChange = { enabled ->
                                    viewModel.updateSettings(mapOf("notifyFollows" to enabled, "notifyLive" to enabled))
                                },
                            )
                        }
                    }
                }
            }

            // 5. PRIVACY & SAFETY GROUP
            if (matches("privacy", "private", "activity", "read receipts", "likes", "comment", "download", "blocked", "muted", "security", "2fa", "data")) {
                item(key = "group_privacy_safety") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        IosSectionLabel("PRIVACY & SAFETY")
                        IosSettingsGroupCard(cardColor = iosCardBg, borderColor = iosCardBorder) {
                            IosToggleRow(
                                icon = Icons.Filled.Lock,
                                iconBg = Color(0xFF5856D6),
                                title = "Private Account",
                                subtitle = "Only approved followers can watch your videos",
                                checked = profile.privateAccount,
                                onCheckedChange = { nextPrivate ->
                                    viewModel.saveProfile(
                                        username = profile.username,
                                        displayName = profile.displayName,
                                        pronouns = profile.pronouns,
                                        bio = profile.bio,
                                        category = profile.category,
                                        websiteUrl = profile.websiteUrl,
                                        avatarData = profile.avatarData,
                                        accountType = profile.accountType,
                                        privateAccount = nextPrivate,
                                        isNewProfile = false,
                                    )
                                },
                            )
                            IosGroupDivider()
                            IosToggleRow(
                                icon = Icons.Filled.Visibility,
                                iconBg = Color(0xFF34C759),
                                title = "Show Activity Status",
                                subtitle = "Let friends see when you're online in Chats",
                                checked = settings.activityStatusEnabled,
                                onCheckedChange = { viewModel.updateSettings(mapOf("activityStatusEnabled" to it)) },
                            )
                            IosGroupDivider()
                            IosToggleRow(
                                icon = Icons.Rounded.MarkChatRead,
                                iconBg = Color(0xFF0084FF),
                                title = "Read Receipts",
                                subtitle = "Show Seen indicator in direct messages",
                                checked = settings.readReceiptsEnabled,
                                onCheckedChange = { viewModel.updateSettings(mapOf("readReceiptsEnabled" to it)) },
                            )
                            IosGroupDivider()
                            IosToggleRow(
                                icon = Icons.Filled.FavoriteBorder,
                                iconBg = Color(0xFFFF2D55),
                                title = "Hide Like Counts",
                                subtitle = "Hide total like numbers on your new clips",
                                checked = settings.hideLikeCountsDefault,
                                onCheckedChange = { viewModel.updateSettings(mapOf("hideLikeCountsDefault" to it)) },
                            )
                            IosGroupDivider()
                            IosToggleRow(
                                icon = Icons.Filled.Download,
                                iconBg = Color(0xFF0EA5E9),
                                title = "Allow Video Downloads",
                                checked = settings.allowDownloadDefault,
                                onCheckedChange = { viewModel.updateSettings(mapOf("allowDownloadDefault" to it)) },
                            )
                            IosGroupDivider()
                            IosNavRow(
                                icon = Icons.Filled.Comment,
                                iconBg = Color(0xFF8B5CF6),
                                title = "Who Can Comment",
                                trailingBadge = settings.commentControlDefault.lowercase().replaceFirstChar { it.uppercase() },
                                onClick = { activeModal = SettingsModal.COMMENT_CONTROLS },
                            )
                            IosGroupDivider()
                            IosNavRow(
                                icon = Icons.Filled.Block,
                                iconBg = Color(0xFFFF3B30),
                                title = "Blocked, Muted & Restricted",
                                trailingBadge = "${settings.blockedIds.size + settings.mutedIds.size + settings.restrictedIds.size}",
                                onClick = { activeModal = SettingsModal.SAFETY_LISTS },
                            )
                            IosGroupDivider()
                            IosNavRow(
                                icon = Icons.Filled.Security,
                                iconBg = Color(0xFF10B981),
                                title = "Security & Login History",
                                trailingBadge = if (settings.twoFactorEnabled) "2FA On" else null,
                                onClick = { activeModal = SettingsModal.SECURITY_HISTORY },
                            )
                            IosGroupDivider()
                            IosNavRow(
                                icon = Icons.Filled.History,
                                iconBg = Color(0xFF6366F1),
                                title = "Export My BanglaTok Data (JSON)",
                                onClick = {
                                    val totalSaved = savedCollections.sumOf { it.postIds.size }
                                    val jsonExport = """
                                        {
                                          "app": "BanglaTok",
                                          "version": "${BuildConfig.VERSION_NAME}",
                                          "username": "${profile.username}",
                                          "displayName": "${profile.displayName}",
                                          "accountType": "${profile.accountType}",
                                          "videosCount": ${ownPosts.size},
                                          "storiesCount": ${ownStories.size},
                                          "followersCount": ${followers.size},
                                          "followingCount": ${following.size},
                                          "savedCount": $totalSaved
                                        }
                                    """.trimIndent()
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/json"
                                        putExtra(Intent.EXTRA_SUBJECT, "BanglaTok Data Export (@${profile.username})")
                                        putExtra(Intent.EXTRA_TEXT, jsonExport)
                                    }
                                    context.startActivity(Intent.createChooser(share, "Export Your BanglaTok Data"))
                                },
                            )
                        }
                    }
                }
            }

            // 6. APP UPDATES & STORAGE GROUP
            if (matches("update", "version", "auto", "cache", "storage", "clear", "share")) {
                item(key = "group_updates_storage") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        IosSectionLabel("APP UPDATES & STORAGE")
                        IosSettingsGroupCard(cardColor = iosCardBg, borderColor = iosCardBorder) {
                            IosNavRow(
                                icon = Icons.Filled.SystemUpdate,
                                iconBg = if (updateAvailable) NeonPurple else LumoraGreen,
                                title = "Check for Updates",
                                subtitle = if (updateAvailable) {
                                    "BanglaTok v${platformConfig.latestVersionName.ifBlank { platformConfig.latestVersionCode.toString() }} is ready"
                                } else {
                                    "Installed: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) · Up to date"
                                },
                                trailingBadge = if (updateAvailable) "NEW" else "v${BuildConfig.VERSION_NAME}",
                                trailingBadgeAccent = updateAvailable,
                                testTagName = "settings_check_updates_row",
                                onClick = {
                                    if (updateAvailable) {
                                        showUpdateSheet = true
                                    } else {
                                        viewModel.showToast("BanglaTok v${BuildConfig.VERSION_NAME} is up to date ✓")
                                    }
                                },
                            )
                            IosGroupDivider()
                            IosToggleRow(
                                icon = Icons.Filled.CheckCircle,
                                iconBg = ElectricBlue,
                                title = "Auto-Check Updates on Launch",
                                subtitle = "Automatically notify when a new BanglaTok build drops",
                                checked = autoCheckUpdates,
                                onCheckedChange = { enabled ->
                                    scope.launch { themePrefs.setAutoCheckUpdates(enabled) }
                                },
                            )
                            IosGroupDivider()
                            IosNavRow(
                                icon = Icons.Filled.DeleteSweep,
                                iconBg = Color(0xFFFF9500),
                                title = if (isClearingCache) "Clearing Cache…" else "Clear App Cache",
                                subtitle = "Frees temporary video & image cache without deleting drafts",
                                trailingBadge = formatByteSize(cacheBytes),
                                testTagName = "settings_clear_cache_row",
                                onClick = {
                                    if (!isClearingCache) {
                                        scope.launch {
                                            isClearingCache = true
                                            withContext(Dispatchers.IO) {
                                                clearDirectoryContents(context.cacheDir)
                                            }
                                            cacheBytes = withContext(Dispatchers.IO) {
                                                computeDirectoryBytes(context.cacheDir)
                                            }
                                            isClearingCache = false
                                            viewModel.showToast("App cache cleared")
                                        }
                                    }
                                },
                            )
                            IosGroupDivider()
                            IosNavRow(
                                icon = Icons.Filled.Share,
                                iconBg = TikTokHotPink,
                                title = "Share BanglaTok with Friends",
                                onClick = { shareBanglaTokApp() },
                            )
                        }
                    }
                }
            }

            // 7. DEVELOPER INFO CARD — PRACHURJO SORKAR POROSH (PURE BANGLATOK BRANDING)
            if (matches("developer", "prachurjo", "creator", "about", "info", "version", "banglatok", "contact")) {
                item(key = "group_developer_info") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        IosSectionLabel("DEVELOPER INFO")
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = iosCardBg,
                            border = BorderStroke(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        NeonPurple.copy(alpha = 0.52f),
                                        ElectricBlue.copy(alpha = 0.45f),
                                    ),
                                ),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_developer_info_card"),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                // Top Brand Badge Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        BanglaTokFramelessLogo(
                                            size = 24.dp,
                                            onDarkSurface = ext.isDark,
                                            animated = true,
                                            glowing = true,
                                        )
                                        Text(
                                            text = "BanglaTok",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = NeonPurple.copy(alpha = 0.14f),
                                        border = BorderStroke(0.7.dp, NeonPurple.copy(alpha = 0.35f)),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Code,
                                                contentDescription = null,
                                                tint = NeonPurple,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Text(
                                                text = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                                                color = NeonPurple,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }

                                // Developer Avatar + Bio Row (Tap Photo for Lightbox)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(NeonPurple, ElectricBlue, AuroraCyan)))
                                            .padding(2.5.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF0E101C))
                                            .clickable { showDevPhotoLightbox = true }
                                            .testTag("developer_photo_avatar"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(DEVELOPER_PHOTO_URL)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = "Prachurjo Sorkar Porosh developer photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape),
                                        )
                                    }

                                    Spacer(Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "Prachurjo Sorkar Porosh",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Spacer(Modifier.width(5.dp))
                                            VerifiedBadge(size = 15.dp)
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "Founder & Lead Android Developer",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ElectricBlue,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = "BanglaTok · Crafted with Jetpack Compose & Firebase",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.secondaryText,
                                            lineHeight = 15.sp,
                                        )
                                    }
                                }

                                // Contact & Share Action Pills
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Surface(
                                        onClick = {
                                            val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                                data = Uri.parse("mailto:$DEVELOPER_EMAIL")
                                                putExtra(Intent.EXTRA_SUBJECT, "BanglaTok v${BuildConfig.VERSION_NAME} Feedback")
                                            }
                                            runCatching {
                                                context.startActivity(Intent.createChooser(mailIntent, "Contact Prachurjo"))
                                            }.onFailure {
                                                viewModel.showToast("Email: $DEVELOPER_EMAIL")
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = ElectricBlue.copy(alpha = 0.14f),
                                        border = BorderStroke(0.8.dp, ElectricBlue.copy(alpha = 0.35f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .testTag("developer_contact_btn"),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Email,
                                                contentDescription = null,
                                                tint = ElectricBlue,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "Contact Dev",
                                                color = ElectricBlue,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }

                                    Surface(
                                        onClick = { shareBanglaTokApp() },
                                        shape = RoundedCornerShape(14.dp),
                                        color = NeonPurple.copy(alpha = 0.14f),
                                        border = BorderStroke(0.8.dp, NeonPurple.copy(alpha = 0.35f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Share,
                                                contentDescription = null,
                                                tint = NeonPurple,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "Share App",
                                                color = NeonPurple,
                                                style = MaterialTheme.typography.labelMedium,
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

            // 8. ACCOUNT ACTIONS (SWITCH / SIGN OUT)
            if (matches("sign out", "log out", "switch", "account", "login")) {
                item(key = "group_sign_out") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        IosSectionLabel("SESSION")
                        IosSettingsGroupCard(cardColor = iosCardBg, borderColor = iosCardBorder) {
                            IosNavRow(
                                icon = Icons.Filled.SwitchAccount,
                                iconBg = ElectricBlue,
                                title = "Switch Google Account",
                                onClick = onSignOut,
                            )
                            IosGroupDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSignOut() }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("settings_sign_out_btn"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IosIconBadge(icon = Icons.AutoMirrored.Filled.Logout, bgColor = LumoraHeartRed)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = "Sign Out @${profile.username.ifBlank { "account" }}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = LumoraHeartRed,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "BanglaTok By Prachurjo · v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }

    // ==================== UPDATE SHEET ====================
    if (showUpdateSheet) {
        BanglaTokUpdateAvailableSheet(
            platformConfig = platformConfig,
            onDismiss = { showUpdateSheet = false },
        )
    }

    // ==================== ZOOMABLE DEVELOPER PHOTO LIGHTBOX ====================
    if (showDevPhotoLightbox) {
        var scale by remember { mutableFloatStateOf(1f) }
        Dialog(
            onDismissRequest = { showDevPhotoLightbox = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xF2080811))
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 3.2f)
                        }
                    }
                    .clickable { showDevPhotoLightbox = false },
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(24.dp),
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(DEVELOPER_PHOTO_URL)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Prachurjo Sorkar Porosh full photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(280.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(RoundedCornerShape(28.dp))
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(listOf(NeonPurple, ElectricBlue)),
                                shape = RoundedCornerShape(28.dp),
                            ),
                    )
                    Text(
                        text = "Prachurjo Sorkar Porosh",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Founder & Developer · BanglaTok",
                        color = Color.White.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                IconButton(
                    onClick = { showDevPhotoLightbox = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f)),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close photo", tint = Color.White)
                }
            }
        }
    }

    // ==================== COMPACT SETTINGS MODALS ====================
    activeModal?.let { modal ->
        ModalBottomSheet(
            onDismissRequest = { activeModal = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = if (ext.isDark) Color(0xFF141522) else Color.White,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (modal) {
                    SettingsModal.VIDEO_QUALITY -> {
                        Text("Default Video Quality", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        VideoQualityOption.entries.forEach { option ->
                            val selected = savedVideoQuality == option.label
                            Surface(
                                onClick = {
                                    scope.launch { themePrefs.setVideoQuality(option.label) }
                                    viewModel.showToast("Video quality set to ${option.label}")
                                    activeModal = null
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) ElectricBlue.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(if (selected) 1.2.dp else 0.6.dp, if (selected) ElectricBlue else iosCardBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(option.label, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    if (selected) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }

                    SettingsModal.COMMENT_CONTROLS -> {
                        Text("Who Can Comment", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        listOf(
                            "EVERYONE" to "Everyone on BanglaTok",
                            "FRIENDS" to "Mutual friends only",
                            "NO_ONE" to "Turn off comments by default",
                        ).forEach { (key, desc) ->
                            val selected = settings.commentControlDefault.equals(key, ignoreCase = true)
                            Surface(
                                onClick = {
                                    viewModel.updateSettings(mapOf("commentControlDefault" to key), "Comment controls updated")
                                    activeModal = null
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) NeonPurple.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(if (selected) 1.2.dp else 0.6.dp, if (selected) NeonPurple else iosCardBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(key.lowercase().replaceFirstChar { it.uppercase() }.replace("_", " "), fontWeight = FontWeight.Bold)
                                        Text(desc, style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                                    }
                                    if (selected) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }

                    SettingsModal.ACCOUNT_TYPE -> {
                        Text("Account Type", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        AccountType.entries.forEach { type ->
                            val selected = profile.accountType.equals(type.name, ignoreCase = true)
                            Surface(
                                onClick = {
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
                                    activeModal = null
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) NeonPurple.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(if (selected) 1.2.dp else 0.6.dp, if (selected) NeonPurple else iosCardBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(type.name.lowercase().replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    if (selected) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }

                    SettingsModal.SAFETY_LISTS -> {
                        Text("Blocked, Muted & Restricted", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        val profileById = remember(publicProfiles) { publicProfiles.associateBy { it.userId } }
                        val allSafetyEntries = remember(settings.blockedIds, settings.mutedIds, settings.restrictedIds) {
                            settings.blockedIds.map { Triple(it, "blockedIds", "Blocked") } +
                                settings.mutedIds.map { Triple(it, "mutedIds", "Muted") } +
                                settings.restrictedIds.map { Triple(it, "restrictedIds", "Restricted") }
                        }
                        if (allSafetyEntries.isEmpty()) {
                            Text(
                                text = "You haven't blocked, muted, or restricted any accounts.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.secondaryText,
                                modifier = Modifier.padding(vertical = 12.dp),
                            )
                        } else {
                            allSafetyEntries.take(15).forEach { (uid, field, label) ->
                                val target = profileById[uid]
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    StoryRingAvatar(
                                        avatarData = target?.avatarData.orEmpty(),
                                        fallbackInitial = target?.username ?: uid,
                                        size = 38.dp,
                                        ringState = StoryRingState.NONE,
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("@${target?.username ?: uid.take(8)}", fontWeight = FontWeight.Bold)
                                        Text(label, style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                                    }
                                    TextButton(
                                        onClick = {
                                            viewModel.toggleUserInPrivacyList(
                                                field = field,
                                                targetUid = uid,
                                                addedMsg = "Updated",
                                                removedMsg = "Removed from $label list",
                                            )
                                        },
                                    ) {
                                        Text("Remove", color = LumoraHeartRed, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    SettingsModal.SECURITY_HISTORY -> {
                        Text("Security & Login History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Two-Step Verification (2FA)", fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "Protected via Google Sign-In & Credential Manager",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryText,
                                )
                            }
                            Switch(
                                checked = settings.twoFactorEnabled,
                                onCheckedChange = {
                                    viewModel.updateSettings(mapOf("twoFactorEnabled" to it), "Security preference saved")
                                },
                            )
                        }
                        HorizontalDivider(color = ext.hairlineBorder)
                        val merged = remember(settings.loginHistory, localLoginHistory) {
                            (settings.loginHistory + localLoginHistory).distinct().take(8)
                        }
                        if (merged.isEmpty()) {
                            Text("Active session on this Android device", color = LumoraGreen, style = MaterialTheme.typography.bodySmall)
                        } else {
                            merged.forEachIndexed { idx, entry ->
                                Text(
                                    text = if (idx == 0) "• $entry (Active now)" else "• $entry",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (idx == 0) LumoraGreen else ext.secondaryText,
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                activeModal = null
                                onSignOut()
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Sign Out & Switch Account")
                        }
                    }
                }
            }
        }
    }
}

// ==================== CLEAN iOS GROUPED BUILDING BLOCKS ====================

@Composable
private fun IosSectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        color = LocalLumoraColors.current.secondaryText,
        modifier = Modifier.padding(start = 10.dp),
    )
}

@Composable
private fun IosSettingsGroupCard(
    cardColor: Color,
    borderColor: Color,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cardColor,
        border = BorderStroke(0.7.dp, borderColor),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
private fun IosGroupDivider(insetStart: androidx.compose.ui.unit.Dp = 58.dp) {
    HorizontalDivider(
        color = LocalLumoraColors.current.hairlineBorder.copy(alpha = 0.65f),
        thickness = 0.6.dp,
        modifier = Modifier.padding(start = insetStart),
    )
}

@Composable
private fun IosIconBadge(
    icon: ImageVector,
    bgColor: Color,
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(bgColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun IosNavRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String? = null,
    trailingBadge: String? = null,
    trailingBadgeAccent: Boolean = false,
    testTagName: String? = null,
    onClick: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTagName != null) Modifier.testTag(testTagName) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IosIconBadge(icon = icon, bgColor = iconBg)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (!trailingBadge.isNullOrBlank()) {
            Spacer(Modifier.width(8.dp))
            if (trailingBadgeAccent) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = NeonPurple,
                ) {
                    Text(
                        text = trailingBadge,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            } else {
                Text(
                    text = trailingBadge,
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.secondaryText,
                )
            }
        }
        Spacer(Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = ext.secondaryText.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun IosToggleRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val ext = LocalLumoraColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IosIconBadge(icon = icon, bgColor = iconBg)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.secondaryText,
                    maxLines = 2,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF34C759),
            ),
        )
    }
}

private fun computeDirectoryBytes(dir: File?): Long {
    if (dir == null || !dir.exists()) return 0L
    var total = 0L
    dir.walkTopDown().forEach { file ->
        if (file.isFile) total += file.length()
    }
    return total
}

private fun clearDirectoryContents(dir: File?) {
    if (dir == null || !dir.exists()) return
    dir.listFiles()?.forEach { child ->
        runCatching { child.deleteRecursively() }
    }
}

private fun formatByteSize(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb < 0.1) "${(bytes / 1024L).coerceAtLeast(1L)} KB"
    else String.format(Locale.US, "%.1f MB", mb)
}

private fun formatLastSyncSubtitle(lastSyncMs: Long): String {
    if (lastSyncMs <= 0L) return "Tap to check for new phone alerts immediately"
    val formatted = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(lastSyncMs))
    return "Last checked at $formatted"
}

// =========================================================================
// ROLE-GUARDED ADMIN MODERATION CENTER ENTRYPOINT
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
