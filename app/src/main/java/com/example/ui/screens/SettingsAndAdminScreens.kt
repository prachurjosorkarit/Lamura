package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ThemeMode
import com.example.data.ThemePreferences
import com.example.data.model.AccountType
import com.example.data.model.PrivateUserSettings
import com.example.data.model.UiState
import com.example.ui.components.LumoraLogoMark
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.AuroraBrush
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.LumoraHeartRed
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    viewModel: LumoraViewModel,
    themePrefs: ThemePreferences,
    onBack: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenDashboard: () -> Unit,
    onSignOut: () -> Unit,
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current

    val themeMode by themePrefs.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.DARK)
    val knownAccounts by themePrefs.knownAccounts.collectAsStateWithLifecycle(initialValue = emptyList())
    val ownProfileState by viewModel.ownProfileState.collectAsStateWithLifecycle()
    val settingsOrNull by viewModel.privateSettings.collectAsStateWithLifecycle()
    val ownPosts by viewModel.ownPosts.collectAsStateWithLifecycle()
    val ownStories by viewModel.ownStories.collectAsStateWithLifecycle()
    val savedCollections by viewModel.savedCollections.collectAsStateWithLifecycle()
    val following by viewModel.following.collectAsStateWithLifecycle()

    val profile = (ownProfileState as? UiState.Success)?.data ?: viewModel.currentProfileOrFallback()
    val settings = settingsOrNull ?: PrivateUserSettings(userId = viewModel.currentUserId)

    var newHiddenWord by remember { mutableStateOf("") }
    var legalDialogTitle by remember { mutableStateOf<String?>(null) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.showToast("Notification permission granted")
        }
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
                .height(54.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Settings & Activity",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Admin Role-Guarded Card
            if (viewModel.isAdminUser) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(AuroraBrush)
                            .testTag("open_admin_center_btn")
                            .clickable { onOpenAdmin() }
                            .padding(16.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Lumora Admin Center", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("Moderation reports, verified badges & announcements", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // Account Center & Multi-Account Switcher
            item {
                SettingsSectionCard(title = "Account Center") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StoryRingAvatar(
                            avatarData = profile.avatarData,
                            fallbackInitial = profile.username,
                            size = 46.dp,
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
                            Text("@${profile.username} · ${profile.accountType}", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                        }
                    }
                    if (knownAccounts.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Signed-in accounts history: ${knownAccounts.joinToString(", ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryText,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOpenDashboard,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Icon(Icons.Filled.BarChart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Dashboard", fontSize = 12.sp)
                        }
                        Button(
                            onClick = onSignOut,
                            modifier = Modifier.weight(1f).testTag("settings_sign_out_btn"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = LumoraHeartRed),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sign Out", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Theme Appearance (DataStore persisted)
            item {
                SettingsSectionCard(title = "Appearance & Theme", icon = Icons.Filled.Palette) {
                    Text(
                        "Switch instantly between OLED Pure Black Dark Mode, Pure White Light Mode, or System Default.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryText,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            ThemeMode.DARK to "OLED Dark",
                            ThemeMode.LIGHT to "Pure White",
                            ThemeMode.SYSTEM to "System",
                        ).forEach { (mode, label) ->
                            FilterChip(
                                selected = themeMode == mode,
                                onClick = {
                                    scope.launch { themePrefs.setThemeMode(mode) }
                                    viewModel.showToast("Theme set to $label")
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("theme_chip_${mode.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            // Account Type Switcher
            item {
                SettingsSectionCard(title = "Account Type") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AccountType.entries.forEach { type ->
                            FilterChip(
                                selected = profile.accountType == type.name,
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
                                },
                                label = { Text(type.label) },
                            )
                        }
                    }
                }
            }

            // Privacy & Safety
            item {
                SettingsSectionCard(title = "Privacy & Safety") {
                    SettingsToggleRow(
                        title = "Private Account",
                        subtitle = "Only approved followers can see your private updates",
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
                    SettingsToggleRow(
                        title = "Activity Status",
                        subtitle = "Show green online indicator in Messages",
                        checked = settings.activityStatusEnabled,
                        onCheckedChange = { viewModel.updateSettings(mapOf("activityStatusEnabled" to it)) },
                    )
                    SettingsToggleRow(
                        title = "Read Receipts",
                        subtitle = "Let friends know when you've seen their DMs",
                        checked = settings.readReceiptsEnabled,
                        onCheckedChange = { viewModel.updateSettings(mapOf("readReceiptsEnabled" to it)) },
                    )
                    SettingsToggleRow(
                        title = "Hide Like Counts by Default",
                        subtitle = "Default new posts to hide public like totals",
                        checked = settings.hideLikeCountsDefault,
                        onCheckedChange = { viewModel.updateSettings(mapOf("hideLikeCountsDefault" to it)) },
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = ext.hairlineBorder)
                    Text("Hidden Words Filter", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newHiddenWord,
                            onValueChange = { newHiddenWord = it.take(30) },
                            placeholder = { Text("Add keyword to filter...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val word = newHiddenWord.trim()
                                if (word.isNotBlank()) {
                                    val updated = (settings.hiddenWords + word).distinct().take(50)
                                    viewModel.updateSettings(mapOf("hiddenWords" to updated), "Hidden word added")
                                    newHiddenWord = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue),
                        ) {
                            Text("Add", color = Color.White)
                        }
                    }
                    if (settings.hiddenWords.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            settings.hiddenWords.take(6).forEach { word ->
                                FilterChip(
                                    selected = true,
                                    onClick = {
                                        viewModel.updateSettings(
                                            mapOf("hiddenWords" to (settings.hiddenWords - word)),
                                            "Removed \"$word\"",
                                        )
                                    },
                                    label = { Text(word) },
                                    trailingIcon = { Icon(Icons.Filled.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp)) },
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Close Friends: ${settings.closeFriendIds.size} · Favorites: ${settings.favoriteIds.size} · Muted: ${settings.mutedIds.size} · Restricted: ${settings.restrictedIds.size} · Blocked: ${settings.blockedIds.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText,
                    )
                }
            }

            // Notifications & Media Preferences
            item {
                SettingsSectionCard(title = "Notifications & Media", icon = Icons.Filled.Notifications) {
                    SettingsToggleRow(
                        title = "Likes & Reactions",
                        subtitle = "Notify when someone likes your posts or stories",
                        checked = settings.notifyLikes,
                        onCheckedChange = { enabled ->
                            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            viewModel.updateSettings(mapOf("notifyLikes" to enabled))
                        },
                    )
                    SettingsToggleRow(
                        title = "Comments & Replies",
                        subtitle = "Notify on new comments and @mentions",
                        checked = settings.notifyComments,
                        onCheckedChange = { viewModel.updateSettings(mapOf("notifyComments" to it)) },
                    )
                    SettingsToggleRow(
                        title = "New Followers & Requests",
                        subtitle = "Notify when people follow you",
                        checked = settings.notifyFollows,
                        onCheckedChange = { viewModel.updateSettings(mapOf("notifyFollows" to it)) },
                    )
                    SettingsToggleRow(
                        title = "Direct Messages",
                        subtitle = "Notify on incoming DMs and group chats",
                        checked = settings.notifyMessages,
                        onCheckedChange = { viewModel.updateSettings(mapOf("notifyMessages" to it)) },
                    )
                    SettingsToggleRow(
                        title = "Broadcast Channels & Live",
                        subtitle = "Notify when creators drop updates",
                        checked = settings.notifyLive,
                        onCheckedChange = { viewModel.updateSettings(mapOf("notifyLive" to it)) },
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = ext.hairlineBorder)
                    SettingsToggleRow(
                        title = "Data Saver",
                        subtitle = "Reduce media preloading on cellular networks",
                        checked = settings.dataSaverEnabled,
                        onCheckedChange = { viewModel.updateSettings(mapOf("dataSaverEnabled" to it)) },
                    )
                    SettingsToggleRow(
                        title = "High-Quality Uploads",
                        subtitle = "Preserve maximum sharpness for photos and Reels",
                        checked = settings.highQualityUploads,
                        onCheckedChange = { viewModel.updateSettings(mapOf("highQualityUploads" to it)) },
                    )
                    SettingsToggleRow(
                        title = "Auto Captions",
                        subtitle = "Display captions on Reels and Stories",
                        checked = settings.captionsEnabled,
                        onCheckedChange = { viewModel.updateSettings(mapOf("captionsEnabled" to it)) },
                    )
                }
            }

            // Your Activity, Time Spent & Data Export
            item {
                SettingsSectionCard(title = "Your Activity & Time Management") {
                    Text(
                        "${ownPosts.size} Posts · ${ownStories.size} Stories · ${savedCollections.size} Collections · ${following.size} Following",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryText,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Daily Time Reminder", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                        listOf(30L to "30m", 60L to "60m", 90L to "90m", 0L to "Off").forEach { (mins, label) ->
                            FilterChip(
                                selected = settings.dailyLimitMinutes == mins,
                                onClick = { viewModel.updateSettings(mapOf("dailyLimitMinutes" to mins), "Daily limit updated") },
                                label = { Text(label) },
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            val jsonExport = """
                                {
                                  "app": "Lumora",
                                  "username": "${profile.username}",
                                  "displayName": "${profile.displayName}",
                                  "accountType": "${profile.accountType}",
                                  "postsCount": ${ownPosts.size},
                                  "storiesCount": ${ownStories.size},
                                  "followingCount": ${following.size},
                                  "savedCollections": ${savedCollections.size}
                                }
                            """.trimIndent()
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_SUBJECT, "Lumora Data Export (@${profile.username})")
                                putExtra(Intent.EXTRA_TEXT, jsonExport)
                            }
                            context.startActivity(Intent.createChooser(share, "Download / Export Lumora Data"))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Download Your Data (JSON)")
                    }
                }
            }

            // Security
            item {
                SettingsSectionCard(title = "Security", icon = Icons.Filled.Security) {
                    SettingsToggleRow(
                        title = "Two-Factor Authentication (2FA)",
                        subtitle = "Require verified Google security challenge on new logins",
                        checked = settings.twoFactorEnabled,
                        onCheckedChange = { viewModel.updateSettings(mapOf("twoFactorEnabled" to it), "Security preference updated") },
                    )
                    Text(
                        "Active Session: Android Device · Signed in via Google Credential Manager",
                        style = MaterialTheme.typography.labelSmall,
                        color = LumoraGreen,
                    )
                }
            }

            // Legal & About Lumora
            item {
                SettingsSectionCard(title = "About Lumora", icon = Icons.Filled.Info) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LumoraLogoMark(size = 38.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Lumora v1.0.0", fontWeight = FontWeight.Bold)
                            Text("Share Your Light. Connect Everyone.", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { legalDialogTitle = "Terms of Service" }) { Text("Terms") }
                        TextButton(onClick = { legalDialogTitle = "Privacy Policy" }) { Text("Privacy") }
                        TextButton(onClick = { legalDialogTitle = "Community Guidelines" }) { Text("Guidelines") }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = ext.hairlineBorder)
                    Text(
                        text = "Prachurjo Sorkar Porosh (sorkarporosh6@gmail.com) · © 2026 Lumora",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.secondaryText,
                    )
                }
            }
        }
    }

    legalDialogTitle?.let { title ->
        AlertDialog(
            onDismissRequest = { legalDialogTitle = null },
            title = { Text("Lumora $title") },
            text = {
                Text(
                    when (title) {
                        "Terms of Service" -> "By using Lumora, you agree to share original or properly credited media, respect fellow community members, and follow applicable laws. You retain full ownership of content you publish."
                        "Privacy Policy" -> "Lumora authenticates securely with Google Sign-In and stores your profile, posts, stories, and direct messages in isolated Cloud Firestore collections protected by strict owner and participant access rules."
                        else -> "Lumora is built for authentic creativity and kindness. Harassment, spam, impersonation, and unsafe content are prohibited and reviewed in the Lumora Moderation Center."
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
            },
            confirmButton = {
                TextButton(onClick = { legalDialogTitle = null }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    content: @Composable () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = LumoraBlue, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            content()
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
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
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
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    BackHandler { onBack() }

    val ext = LocalLumoraColors.current
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val profiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchUser by remember { mutableStateOf("") }
    var announceTitle by remember { mutableStateOf("") }
    var announceBody by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Lumora Admin Center", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        if (!viewModel.isAdminUser) {
            Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("Admin access is restricted to verified Lumora administrators.", color = LumoraHeartRed)
            }
            return
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Reports (${reports.size})") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Verification") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Announcements") })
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

            else -> {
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
        }
    }
}
