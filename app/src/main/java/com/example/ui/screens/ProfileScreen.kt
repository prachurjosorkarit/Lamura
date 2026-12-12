package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MediaCodecUtil
import com.example.data.model.CreatorDraft
import com.example.ui.components.AnimatedAudioWaveBars
import com.example.ui.components.CreatorAnalyticsMiniChart
import com.example.ui.components.CreatorLevelBadgePill
import com.example.ui.components.RotatingNeonAvatar
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.BanglaTokPurple
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.TabularCounterStyle
import com.example.ui.theme.TikTokHotPink
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun coverResForPreset(preset: String): Int = when (preset.lowercase()) {
    "nebula" -> R.drawable.img_cover_cosmic_nebula_1796392826346
    "golden" -> R.drawable.img_cover_golden_dusk_1796392827833
    "ocean" -> R.drawable.img_cover_ocean_liquid_1796392826940
    else -> R.drawable.img_cover_aurora_glass_1796392825804
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: LumoraViewModel,
    onOpenSettings: () -> Unit,
    onResumeDraft: (CreatorDraft) -> Unit,
) {
    val profile by viewModel.myProfile.collectAsState()
    val posts by viewModel.posts.collectAsState()
    val collections by viewModel.collections.collectAsState()
    val history by viewModel.watchHistory.collectAsState()
    val drafts by viewModel.drafts.collectAsState()
    val ext = LocalLumoraColors.current
    val strings = LocalAppStrings.current

    val myPosts = remember(posts, viewModel.currentUid) { posts.filter { it.authorUid == viewModel.currentUid } }
    val totalLikes = remember(myPosts) { myPosts.sumOf { it.likesCount } }
    val totalComments = remember(myPosts) { myPosts.sumOf { it.commentsCount } }
    val totalSaves = remember(myPosts) { myPosts.sumOf { it.savesCount } }
    val creatorScore = myPosts.size * 10 + totalLikes * 3 + totalComments * 2

    var selectedSubTab by remember { mutableIntStateOf(0) }
    var showEditSheet by remember { mutableStateOf(false) }
    var isPlayingVoiceBio by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Cover Banner + Avatar + Mood Note + Settings
        item(key = "profile_hero") {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = coverResForPreset(profile.coverPreset)),
                    contentDescription = "Profile cover",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.25f), MaterialTheme.colorScheme.background),
                            ),
                        ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.48f),
                        modifier = Modifier
                            .size(40.dp)
                            .clickable { showEditSheet = true }
                            .testTag("profile_edit_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit profile", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.48f),
                        modifier = Modifier
                            .size(40.dp)
                            .clickable(onClick = onOpenSettings)
                            .testTag("profile_settings_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Settings, contentDescription = strings.settings, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 126.dp, start = 16.dp, end = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (profile.moodNote.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = ext.glassSurface,
                            border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.55f)),
                            modifier = Modifier.clickable { showEditSheet = true },
                        ) {
                            Text(
                                text = "${profile.moodEmoji.ifBlank { "✨" }} ${profile.moodNote}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    RotatingNeonAvatar(
                        name = profile.displayName,
                        avatarData = profile.avatarData,
                        size = 86.dp,
                        hasActiveStory = true,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(profile.displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text("@${profile.handle}", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                    Spacer(Modifier.height(6.dp))
                    CreatorLevelBadgePill(score = creatorScore)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = profile.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.secondaryText,
                    )

                    // Voice Bio Pill
                    if (profile.voiceBioText.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = BanglaTokPurple.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .clickable { isPlayingVoiceBio = !isPlayingVoiceBio }
                                .testTag("voice_bio_pill"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (isPlayingVoiceBio) {
                                    AnimatedAudioWaveBars(color = AuroraCyan)
                                } else {
                                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(18.dp))
                                }
                                Text(
                                    text = "${strings.voiceBio}: ${profile.voiceBioText}",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Story Highlights Bubbles
        item(key = "highlights_row") {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(strings.highlights, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                val itemsList = profile.highlights.ifEmpty { listOf("Dhaka Nights", "Reels", "Music") }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(itemsList) { label ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(68.dp).clickable { showEditSheet = true },
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(TikTokHotPink.copy(alpha = 0.35f), BanglaTokPurple.copy(alpha = 0.45f)))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(label.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Creator Analytics Chart
        item(key = "analytics_chart") {
            CreatorAnalyticsMiniChart(
                bars = listOf(
                    "Reels" to myPosts.size,
                    "Likes" to totalLikes,
                    "Cmts" to totalComments,
                    "Saves" to totalSaves,
                ),
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        // 4 Profile Tabs: Reels, Collections, Watch History, Drafts
        item(key = "profile_subtabs") {
            val labels = listOf(
                if (strings.isBangla) "রিলস" else "Reels",
                strings.collections,
                strings.watchHistory,
                strings.drafts,
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(labels.indices.toList()) { idx ->
                    val active = selectedSubTab == idx
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (active) ext.accentPrimary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clickable { selectedSubTab = idx }
                            .testTag("profile_tab_$idx"),
                    ) {
                        Text(
                            text = labels[idx],
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        when (selectedSubTab) {
            0 -> {
                if (myPosts.isEmpty()) {
                    item(key = "empty_reels") {
                        ProfileEmptyHint(if (strings.isBangla) "এখনো কোনো রিল পোস্ট করেননি।" else "No reels posted yet.")
                    }
                } else {
                    items(myPosts, key = { it.id }) { post ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.8.dp, ext.hairlineBorder),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(post.caption, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text("🎵 ${post.soundTitle} · ❤️ ${post.likesCount} · 💬 ${post.commentsCount}", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                                }
                                IconButton(onClick = { viewModel.deletePost(post.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete post", tint = ext.secondaryText)
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                items(collections, key = { it.id }) { col ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, ext.hairlineBorder),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(col.emoji, fontSize = 24.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(col.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${col.postIds.size} saved items", style = TabularCounterStyle.copy(fontSize = 11.sp), color = ext.secondaryText)
                            }
                        }
                    }
                }
            }
            2 -> {
                if (history.isEmpty()) {
                    item(key = "empty_hist") {
                        ProfileEmptyHint(if (strings.isBangla) "ওয়াচ হিস্ট্রি খালি।" else "Your watch history will appear here.")
                    }
                } else {
                    items(history, key = { it.id }) { entry ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.8.dp, ext.hairlineBorder),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(entry.caption, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("@${entry.authorName} · 🎵 ${entry.soundTitle}", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                            }
                        }
                    }
                }
            }
            else -> {
                if (drafts.isEmpty()) {
                    item(key = "empty_drafts") {
                        ProfileEmptyHint(if (strings.isBangla) "কোনো সেভ করা ড্রাফট নেই।" else "No saved drafts yet. Save one from Create Studio!")
                    }
                } else {
                    items(drafts, key = { it.id }) { draft ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.8.dp, AuroraCyan.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clickable { onResumeDraft(draft) },
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(draft.caption.ifBlank { "Untitled Draft" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("Filter: ${draft.filterPreset} · Tap to edit in Studio", style = MaterialTheme.typography.labelSmall, color = AuroraCyan)
                                }
                                IconButton(onClick = { viewModel.deleteDraft(draft.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete draft", tint = ext.secondaryText)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditSheet) {
        EditProfileStudioSheet(
            profile = profile,
            onDismiss = { showEditSheet = false },
            onSave = { name, bio, cover, mood, emoji, voiceText, highlights, avatar ->
                viewModel.saveMyProfile(
                    displayName = name,
                    bio = bio,
                    coverPreset = cover,
                    moodNote = mood,
                    moodEmoji = emoji,
                    voiceBioText = voiceText,
                    voiceBioDurationSec = if (voiceText.isNotBlank()) 12 else 0,
                    highlights = highlights,
                    avatarData = avatar,
                )
                showEditSheet = false
            },
        )
    }
}

@Composable
private fun ProfileEmptyHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = LocalLumoraColors.current.secondaryText,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileStudioSheet(
    profile: com.example.data.model.UserProfile,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, List<String>, String?) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current

    var displayName by remember { mutableStateOf(profile.displayName) }
    var bio by remember { mutableStateOf(profile.bio) }
    var coverPreset by remember { mutableStateOf(profile.coverPreset) }
    var moodNote by remember { mutableStateOf(profile.moodNote) }
    var moodEmoji by remember { mutableStateOf(profile.moodEmoji.ifBlank { "✨" }) }
    var voiceBioText by remember { mutableStateOf(profile.voiceBioText) }
    var highlightsCsv by remember { mutableStateOf(profile.highlights.joinToString(", ")) }
    var newAvatarData by remember { mutableStateOf<String?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                newAvatarData = withContext(Dispatchers.IO) {
                    MediaCodecUtil.compressImageToDataUri(context, uri, maxDimension = 420, quality = 72, maxBytes = 180_000)
                }
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = ext.elevatedSheet) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Edit Profile & Mood Studio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedButton(
                onClick = { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.PhotoCamera, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (newAvatarData != null) "Avatar Updated ✓" else "Upload New Avatar")
            }
            OutlinedTextField(value = displayName, onValueChange = { displayName = it.take(60) }, label = { Text("Display Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = bio, onValueChange = { bio = it.take(260) }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = moodNote, onValueChange = { moodNote = it.take(80) }, label = { Text("24h Mood Note") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("✨", "🔥", "🎵", "☕", "🌙", "❤️").forEach { e ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (moodEmoji == e) TikTokHotPink.copy(alpha = 0.25f) else Color.Transparent,
                        border = BorderStroke(1.dp, if (moodEmoji == e) TikTokHotPink else ext.hairlineBorder),
                        modifier = Modifier.clickable { moodEmoji = e },
                    ) {
                        Text(e, fontSize = 18.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }
            OutlinedTextField(value = voiceBioText, onValueChange = { voiceBioText = it.take(140) }, label = { Text("Voice Bio Intro Line") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = highlightsCsv, onValueChange = { highlightsCsv = it.take(140) }, label = { Text("Highlights (comma-separated)") }, modifier = Modifier.fillMaxWidth())

            Text("Cover Theme", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("aurora", "nebula", "golden", "ocean").forEach { preset ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (coverPreset == preset) ext.accentPrimary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { coverPreset = preset },
                    ) {
                        Text(
                            text = preset.replaceFirstChar { it.uppercase() },
                            color = if (coverPreset == preset) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val hl = highlightsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    onSave(displayName, bio, coverPreset, moodNote, moodEmoji, voiceBioText, hl, newAvatarData)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ext.accentPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("save_profile_studio_button"),
            ) {
                Text("Save Changes", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
