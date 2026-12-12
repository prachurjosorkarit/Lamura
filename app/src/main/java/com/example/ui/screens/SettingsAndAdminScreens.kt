package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppAccentTheme
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.BanglaTokBlue
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.RoseGoldAccent
import com.example.ui.theme.TikTokHotPink
import com.example.viewmodel.LumoraViewModel

@Composable
fun SettingsAndThemeStudioScreen(
    viewModel: LumoraViewModel,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val prefs by viewModel.userPrefs.collectAsState()
    val posts by viewModel.posts.collectAsState()
    val users by viewModel.users.collectAsState()
    val ext = LocalLumoraColors.current
    val strings = LocalAppStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(strings.settings, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }

        // App Accent Theme & AMOLED Mode Studio
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.hairlineBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = ext.accentPrimary)
                    Text(
                        text = if (strings.isBangla) "অ্যাপ থিম ও AMOLED স্টুডিও" else "App Accent Theme & AMOLED Studio",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                AppAccentTheme.entries.forEach { theme ->
                    val selected = prefs.accentTheme == theme
                    val swatch = when (theme) {
                        AppAccentTheme.MIDNIGHT_NEON -> listOf(TikTokHotPink, AuroraCyan)
                        AppAccentTheme.AMOLED_BLACK -> listOf(AmoledBlack, AuroraCyan)
                        AppAccentTheme.ROYAL_EMERALD -> listOf(LumoraGreen, AuroraCyan)
                        AppAccentTheme.ROSE_GOLD -> listOf(RoseGoldAccent, AmberGold)
                        AppAccentTheme.CLEAN_DAYLIGHT -> listOf(Color(0xFFFFFFFF), BanglaTokBlue)
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) ext.accentPrimary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, if (selected) ext.accentPrimary else ext.hairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.setAccentTheme(theme) }
                            .testTag("accent_theme_${theme.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(swatch)),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = if (strings.isBangla) theme.labelBn else theme.labelEn,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            if (selected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = ext.accentPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Language, Clean Mode & Haptics
        SettingsToggleCard(
            icon = Icons.Rounded.Translate,
            title = if (strings.isBangla) "বাংলা ভাষা (Bangla UI)" else "Bangla Language (বাংলা)",
            subtitle = if (strings.isBangla) "পুরো অ্যাপ বাংলায় ব্যবহার করুন" else "Switch entire app between Bangla & English",
            checked = prefs.isBangla,
            tag = "settings_bangla_toggle",
            onCheckedChange = { viewModel.setLanguageBangla(it) },
        )
        SettingsToggleCard(
            icon = Icons.Rounded.VisibilityOff,
            title = strings.cleanMode,
            subtitle = if (strings.isBangla) "ভিডিও ফিডে ক্লিন মোড ডিফল্ট রাখুন" else "Start Home Reels feed in distraction-free Clean Mode",
            checked = prefs.cleanModeDefault,
            tag = "settings_clean_mode_toggle",
            onCheckedChange = { viewModel.setCleanModeDefault(it) },
        )
        SettingsToggleCard(
            icon = Icons.Rounded.Vibration,
            title = if (strings.isBangla) "হ্যাপটিক ফিডব্যাক" else "Haptic Feedback",
            subtitle = if (strings.isBangla) "ট্যাপ ও লাইকে সফট ভাইব্রেশন" else "Crisp tactile vibrations on taps and double-tap likes",
            checked = prefs.hapticsEnabled,
            tag = "settings_haptics_toggle",
            onCheckedChange = { viewModel.setHapticsEnabled(it) },
        )

        // Admin Command Center card (only for verified admin email)
        if (viewModel.isAdminUser) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = AmberGold.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = AmberGold)
                        Text("Admin Command Center", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Text("Live Creators: ${users.size} · Live Reels: ${posts.size}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Button(
            onClick = onSignOut,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("settings_sign_out_button"),
        ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (strings.isBangla) "সাইন আউট" else "Sign Out", fontWeight = FontWeight.Bold)
        }

        Text(
            text = "${stringResource(R.string.creator_credit)} · v4.0",
            style = MaterialTheme.typography.labelSmall,
            color = ext.secondaryText,
        )
    }
}

@Composable
private fun SettingsToggleCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    val ext = LocalLumoraColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, ext.hairlineBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = AuroraCyan)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(tag),
            )
        }
    }
}
