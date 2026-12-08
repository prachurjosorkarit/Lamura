package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.MediaCodecUtil
import com.example.data.model.HighlightItem
import com.example.data.model.Post
import com.example.data.model.PublicProfile
import com.example.data.model.StoryItem
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.BanglaTokBlue
import com.example.ui.theme.BanglaTokPurple
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.theme.TikTokHotPink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val MoodPresetOptions: List<Pair<String, String>> = listOf(
    "✨" to "Vibing",
    "🔥" to "Creating",
    "🎧" to "Music mode",
    "☕" to "Chilling",
    "🌙" to "Night owl",
    "🎬" to "Filming",
    "💚" to "Grateful",
    "✈️" to "Traveling",
)

// ==================== QUICK EDIT ACTION SHEET (TOP-LEFT PENCIL) ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileQuickEditActionSheet(
    isDark: Boolean,
    onEditProfile: () -> Unit,
    onEditCoverStudio: () -> Unit,
    onManageLinks: () -> Unit,
    onEditLiveNote: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenQr: () -> Unit,
    onShareProfile: () -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Customize Profile",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )
            QuickEditSheetRow(
                icon = Icons.Rounded.Edit,
                accent = BanglaTokBlue,
                title = "Edit Profile Info",
                subtitle = "Name, username, bio, creator category & avatar",
                testTag = "quick_sheet_edit_profile",
                onClick = {
                    onDismiss()
                    onEditProfile()
                },
            )
            QuickEditSheetRow(
                icon = Icons.Rounded.Wallpaper,
                accent = BanglaTokPurple,
                title = "Edit Cover & Theme",
                subtitle = "Cover photo, blur, aura palette & avatar frame",
                testTag = "quick_sheet_cover_studio",
                onClick = {
                    onDismiss()
                    onEditCoverStudio()
                },
            )
            QuickEditSheetRow(
                icon = Icons.Rounded.AutoAwesome,
                accent = AuroraCyan,
                title = "Live Note, Mood & Music",
                subtitle = "Update thought bubble, mood status & favorite anthem",
                testTag = "quick_sheet_live_note",
                onClick = {
                    onDismiss()
                    onEditLiveNote()
                },
            )
            QuickEditSheetRow(
                icon = Icons.Rounded.Link,
                accent = TikTokHotPink,
                title = "Bio & Social Links",
                subtitle = "Add YouTube, Instagram, portfolio or store links",
                testTag = "quick_sheet_manage_links",
                onClick = {
                    onDismiss()
                    onManageLinks()
                },
            )
            HorizontalDivider(color = ext.hairlineBorder, modifier = Modifier.padding(vertical = 2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    onClick = {
                        onToggleTheme()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (ext.isDark) Color(0xFF191B26) else Color(0xFFF3F4F9),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_sheet_theme_toggle"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Switch theme",
                            tint = BanglaTokPurple,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isDark) "Light" else "Dark",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Surface(
                    onClick = {
                        onDismiss()
                        onOpenQr()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (ext.isDark) Color(0xFF191B26) else Color(0xFFF3F4F9),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_sheet_qr"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCode2,
                            contentDescription = "QR code",
                            tint = BanglaTokBlue,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "QR Card",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Surface(
                    onClick = {
                        onDismiss()
                        onShareProfile()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (ext.isDark) Color(0xFF191B26) else Color(0xFFF3F4F9),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_sheet_share"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share profile",
                            tint = TikTokHotPink,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Share",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickEditSheetRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (ext.isDark) Color(0xFF171924) else Color(0xFFF6F7FB),
        border = BorderStroke(0.7.dp, ext.hairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

// ==================== LIVE NOTE, MOOD & MUSIC ANTHEM SHEET ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileLiveNoteAndMoodSheet(
    profile: PublicProfile,
    isOwner: Boolean,
    onSaveAll: (noteText: String, moodEmoji: String, moodLabel: String, musicTitle: String, musicArtist: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    var noteText by remember(profile.activeNoteText) { mutableStateOf(profile.activeNoteText) }
    var moodEmoji by remember(profile.moodEmoji) { mutableStateOf(profile.moodEmoji) }
    var moodLabel by remember(profile.moodLabel) { mutableStateOf(profile.moodLabel) }
    var anthemTitle by remember(profile.musicAnthemTitle) { mutableStateOf(profile.musicAnthemTitle) }
    var anthemArtist by remember(profile.musicAnthemArtist) { mutableStateOf(profile.musicAnthemArtist) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (!isOwner) {
                // Sleek Visitor Read-Only Note & Vibe Card
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StoryRingAvatar(
                        avatarData = profile.avatarData,
                        fallbackInitial = profile.displayName.ifBlank { profile.username },
                        size = 46.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = profile.displayName.ifBlank { "@${profile.username}" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "@${profile.username}'s live status",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryText,
                        )
                    }
                }
                if (profile.activeNoteText.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (ext.isDark) Color(0xFF1A1C28) else Color(0xFFF3F4FA),
                        border = BorderStroke(0.8.dp, ext.hairlineBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "LIVE NOTE",
                                style = MaterialTheme.typography.labelSmall,
                                color = BanglaTokBlue,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = profile.activeNoteText,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
                if (profile.moodLabel.isNotBlank() || profile.musicAnthemTitle.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = BanglaTokPurple.copy(alpha = 0.12f),
                        border = BorderStroke(0.8.dp, BanglaTokPurple.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (profile.moodLabel.isNotBlank()) {
                                Text(
                                    text = "${profile.moodEmoji.ifBlank { "✨" }} Mood: ${profile.moodLabel}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            if (profile.musicAnthemTitle.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.MusicNote,
                                        contentDescription = "Favorite music",
                                        tint = BanglaTokPurple,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = buildString {
                                            append(profile.musicAnthemTitle)
                                            if (profile.musicAnthemArtist.isNotBlank()) {
                                                append(" · ")
                                                append(profile.musicAnthemArtist)
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            } else {
                // Owner Editor: Thought-Bubble Note + Mood Picker + Favorite Music Anthem
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "Live Note, Mood & Music",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Float a note over your avatar & set your vibe",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryText,
                        )
                    }
                    if (noteText.isNotBlank() || moodLabel.isNotBlank() || anthemTitle.isNotBlank()) {
                        TextButton(
                            onClick = {
                                noteText = ""
                                moodEmoji = ""
                                moodLabel = ""
                                anthemTitle = ""
                                anthemArtist = ""
                            },
                        ) {
                            Text("Clear all", color = TikTokHotPink, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // Live Preview of Thought Bubble
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (ext.isDark) Color(0xFF171924) else Color(0xFFF5F6FA),
                    border = BorderStroke(0.8.dp, ext.hairlineBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StoryRingAvatar(
                            avatarData = profile.avatarData,
                            fallbackInitial = profile.displayName.ifBlank { profile.username },
                            size = 44.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (ext.isDark) Color(0xFF232638) else Color.White,
                            shadowElevation = 2.dp,
                            border = BorderStroke(0.8.dp, ext.hairlineBorder),
                        ) {
                            Text(
                                text = noteText.ifBlank { "Spill the tea..." },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (noteText.isBlank()) ext.secondaryText else MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it.take(60) },
                    label = { Text("Thought-bubble note (max 60 chars)") },
                    placeholder = { Text("Spill the tea, drop a thought...") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_note_input"),
                )

                Text(
                    text = "Current Mood",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MoodPresetOptions) { (emoji, label) ->
                        val selected = moodLabel.equals(label, ignoreCase = true)
                        val chipBg by animateColorAsState(
                            targetValue = if (selected) {
                                BanglaTokPurple.copy(alpha = 0.22f)
                            } else if (ext.isDark) {
                                Color(0xFF191B26)
                            } else {
                                Color(0xFFF3F4F9)
                            },
                            label = "mood_chip_bg",
                        )
                        Surface(
                            onClick = {
                                if (selected) {
                                    moodEmoji = ""
                                    moodLabel = ""
                                } else {
                                    moodEmoji = emoji
                                    moodLabel = label
                                }
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = chipBg,
                            border = BorderStroke(
                                width = if (selected) 1.2.dp else 0.7.dp,
                                color = if (selected) BanglaTokPurple else ext.hairlineBorder,
                            ),
                        ) {
                            Text(
                                text = "$emoji $label",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }

                Text(
                    text = "Favorite Music Anthem",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = anthemTitle,
                        onValueChange = { anthemTitle = it.take(40) },
                        label = { Text("Track title") },
                        placeholder = { Text("e.g. Shada Shada") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_music_title_input"),
                    )
                    OutlinedTextField(
                        value = anthemArtist,
                        onValueChange = { anthemArtist = it.take(36) },
                        label = { Text("Artist") },
                        placeholder = { Text("Artist name") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_music_artist_input"),
                    )
                }

                Button(
                    onClick = {
                        onSaveAll(
                            noteText.trim(),
                            moodEmoji.trim(),
                            moodLabel.trim(),
                            anthemTitle.trim(),
                            anthemArtist.trim(),
                        )
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BanglaTokBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("profile_save_note_mood_btn"),
                ) {
                    Text("Save Status", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==================== CREATE STORY HIGHLIGHT SHEET ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateStoryHighlightSheet(
    ownStories: List<StoryItem>,
    onCreateHighlight: (title: String, coverData: String, storyIds: List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current

    var title by remember { mutableStateOf("") }
    var coverData by remember { mutableStateOf("") }
    var selectedStoryIds by remember { mutableStateOf(setOf<String>()) }
    var isCompressing by remember { mutableStateOf(false) }

    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isCompressing = true
                val encoded = withContext(Dispatchers.IO) {
                    MediaCodecUtil.compressUriToDataUri(context, uri, maxDimension = 540, quality = 72)
                }
                isCompressing = false
                if (!encoded.isNullOrBlank()) {
                    coverData = encoded.take(285000)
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
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "New Story Highlight",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
            )

            // Squircle Cover Preview
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (ext.isDark) Color(0xFF191B26) else Color(0xFFF2F3F8))
                    .border(
                        width = 1.6.dp,
                        brush = Brush.linearGradient(listOf(AuroraCyan, BanglaTokBlue, BanglaTokPurple)),
                        shape = RoundedCornerShape(24.dp),
                    )
                    .clickable {
                        coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                    .testTag("highlight_pick_cover_btn"),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    isCompressing -> CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.4.dp)
                    coverData.isNotBlank() -> LumoraMediaSurface(
                        mediaUrl = coverData,
                        contentDescription = "Highlight cover preview",
                        modifier = Modifier.fillMaxSize(),
                    )
                    else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = "Choose cover photo",
                            tint = BanglaTokBlue,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(Modifier.height(3.dp))
                        Text("Cover", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(28) },
                label = { Text("Highlight title (English or বাংলা)") },
                placeholder = { Text("e.g. Memories ✨ or প্রতিষ্ঠিত") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("highlight_title_input"),
            )

            if (ownStories.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Link active stories (optional)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ownStories, key = { it.id }) { story ->
                            val isSelected = story.id in selectedStoryIds
                            Box(
                                modifier = Modifier
                                    .size(width = 64.dp, height = 88.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        width = if (isSelected) 2.2.dp else 0.8.dp,
                                        color = if (isSelected) BanglaTokBlue else ext.hairlineBorder,
                                        shape = RoundedCornerShape(14.dp),
                                    )
                                    .clickable {
                                        selectedStoryIds = if (isSelected) {
                                            selectedStoryIds - story.id
                                        } else {
                                            if (coverData.isBlank() && story.mediaData.isNotBlank()) {
                                                coverData = story.mediaData
                                            }
                                            selectedStoryIds + story.id
                                        }
                                    },
                            ) {
                                if (story.mediaData.isNotBlank()) {
                                    LumoraMediaSurface(
                                        mediaUrl = story.mediaData,
                                        contentDescription = story.textOverlay.ifBlank { "Story" },
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Brush.verticalGradient(listOf(BanglaTokPurple, BanglaTokBlue))),
                                    )
                                }
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(BanglaTokBlue),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val resolvedCover = coverData.ifBlank {
                        ownStories.firstOrNull { it.id in selectedStoryIds }?.mediaData.orEmpty()
                    }
                    onCreateHighlight(
                        title.trim().ifBlank { "Highlights" },
                        resolvedCover,
                        selectedStoryIds.toList(),
                    )
                    onDismiss()
                },
                enabled = !isCompressing && (title.isNotBlank() || coverData.isNotBlank() || selectedStoryIds.isNotEmpty()),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BanglaTokBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("highlight_create_submit_btn"),
            ) {
                Text("Add to Profile", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==================== HIGHLIGHT PHOTO LIGHTBOX PREVIEW ====================

@Composable
fun HighlightPreviewDialog(
    highlight: HighlightItem,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .clickable(onClick = onDismiss),
        ) {
            if (highlight.coverData.isNotBlank()) {
                LumoraMediaSurface(
                    mediaUrl = highlight.coverData,
                    contentDescription = highlight.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.75f)
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(24.dp)),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(32.dp))
                        .background(Brush.linearGradient(listOf(BanglaTokPurple, BanglaTokBlue, AuroraCyan))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(56.dp),
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 48.dp)
                    .align(Alignment.TopCenter),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = highlight.title.ifBlank { "Highlight" },
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close highlight", tint = Color.White)
                }
            }
        }
    }
}

// ==================== STORY HIGHLIGHTS SQUIRCLE ROW (EXACT SCREENSHOT STYLE) ====================

@Composable
fun ProfileHighlightsSquircleRow(
    highlights: List<HighlightItem>,
    isOwner: Boolean,
    onAddHighlight: () -> Unit,
    onOpenHighlight: (HighlightItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalLumoraColors.current
    if (!isOwner && highlights.isEmpty()) return

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (isOwner) {
            item(key = "highlight_add_new") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(68.dp)
                        .clickable(onClick = onAddHighlight)
                        .testTag("profile_highlight_new_btn"),
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (ext.isDark) Color(0xFF161823) else Color(0xFFF8F9FC),
                        border = BorderStroke(
                            width = 1.2.dp,
                            color = if (ext.isDark) Color(0xFF2B2E42) else Color(0xFFE2E5F0),
                        ),
                        modifier = Modifier.size(64.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "New highlight",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "New",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        items(highlights, key = { it.id.ifBlank { it.title } }) { item ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(68.dp)
                    .clickable { onOpenHighlight(item) }
                    .testTag("profile_highlight_${item.id}"),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    AuroraCyan.copy(alpha = 0.85f),
                                    BanglaTokBlue.copy(alpha = 0.85f),
                                    BanglaTokPurple.copy(alpha = 0.85f),
                                ),
                            ),
                            shape = RoundedCornerShape(20.dp),
                        )
                        .padding(3.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(if (ext.isDark) Color(0xFF171925) else Color(0xFFF1F2F7)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (item.coverData.isNotBlank()) {
                        LumoraMediaSurface(
                            mediaUrl = item.coverData,
                            contentDescription = item.title,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(BanglaTokPurple.copy(alpha = 0.7f), BanglaTokBlue.copy(alpha = 0.8f)),
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = item.title.take(1).uppercase().ifBlank { "★" },
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                val hasBengali = remember(item.title) { item.title.any { it in '\u0980'..'\u09FF' } }
                Text(
                    text = item.title.ifBlank { "Highlight" },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = if (hasBengali) NotoSansBengaliFontFamily else InterFontFamily,
                    ),
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

// ==================== PINNED FEATURED VIDEO SPOTLIGHT CARD ====================

@Composable
fun PinnedVideoSpotlightCard(
    post: Post,
    isOwner: Boolean,
    onOpenVideo: () -> Unit,
    onUnpin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalLumoraColors.current
    val thumb = post.videoCoverData.ifBlank { post.mediaUrls.firstOrNull().orEmpty() }

    Surface(
        onClick = onOpenVideo,
        shape = RoundedCornerShape(18.dp),
        color = if (ext.isDark) Color(0xFF141622) else Color(0xFFF5F6FC),
        border = BorderStroke(
            width = 0.9.dp,
            brush = Brush.linearGradient(
                listOf(
                    BanglaTokPurple.copy(alpha = 0.40f),
                    BanglaTokBlue.copy(alpha = 0.35f),
                ),
            ),
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("profile_pinned_spotlight_card"),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 62.dp, height = 78.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF14151E)),
                contentAlignment = Alignment.Center,
            ) {
                if (thumb.isNotBlank()) {
                    LumoraMediaSurface(
                        mediaUrl = thumb,
                        contentDescription = post.caption.ifBlank { "Pinned video" },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.52f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play pinned video",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = TikTokHotPink.copy(alpha = 0.16f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = null,
                                tint = TikTokHotPink,
                                modifier = Modifier.size(10.dp),
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "PINNED SPOTLIGHT",
                                color = TikTokHotPink,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                    Text(
                        text = "${formatCompactCount(post.viewsCount.coerceAtLeast(post.likesCount))} views",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText,
                    )
                }
                Text(
                    text = post.caption.ifBlank { "Featured creator video" },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (isOwner) {
                IconButton(
                    onClick = onUnpin,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("profile_spotlight_unpin_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Unpin featured video",
                        tint = ext.secondaryText,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

// ==================== MODERN ROUNDED 3-COLUMN VIDEO GRID CARD ====================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ModernRoundedVideoGridCard(
    post: Post,
    isOwner: Boolean,
    onClick: () -> Unit,
    onLongPressPin: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val thumb = post.videoCoverData.ifBlank { post.mediaUrls.firstOrNull().orEmpty() }
    val isMultiMedia = post.mediaUrls.size > 1

    Box(
        modifier = modifier
            .aspectRatio(0.74f)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF14151E))
            .combinedClickable(
                onClick = onClick,
                onLongClick = if (isOwner) onLongPressPin else null,
            )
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
                    .background(Brush.verticalGradient(listOf(Color(0xFF1B1D2B), Color(0xFF0E0F16)))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.size(28.dp),
                )
            }
        }

        // Smooth bottom contrast scrim for crisp view counter readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.55f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.68f),
                    ),
                ),
        )

        if (post.pinned) {
            Surface(
                color = TikTokHotPink.copy(alpha = 0.92f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = "Pinned",
                        tint = Color.White,
                        modifier = Modifier.size(9.dp),
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "Pinned",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        if (isMultiMedia) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Collections,
                    contentDescription = "Photo carousel",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp),
                )
            }
        }

        // Bottom-left translucent play triangle + view counter badge
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 6.dp, vertical = 5.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.Black.copy(alpha = 0.34f))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(13.dp),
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
