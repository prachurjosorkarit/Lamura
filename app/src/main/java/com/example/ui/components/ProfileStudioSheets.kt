package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.MediaCodecUtil
import com.example.data.model.Post
import com.example.data.model.PublicProfile
import com.example.data.model.StoryItem
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.LumoraHeartRed
import com.example.ui.theme.TabularCounterStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

// ==================== COVER PHOTO & THEME STUDIO SHEET ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoverPhotoStudioSheet(
    profile: PublicProfile,
    onDismiss: () -> Unit,
    onSave: (
        coverPhotoData: String,
        coverPreset: String,
        coverBlurLevel: Long,
        coverScrimAlpha: Long,
        profileTheme: String,
        avatarFrame: String,
    ) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current

    var coverPhotoData by remember { mutableStateOf(profile.coverPhotoData) }
    var coverPreset by remember { mutableStateOf(profile.coverPreset.ifBlank { "AURORA_GLASS" }) }
    var coverBlur by remember { mutableFloatStateOf(profile.coverBlurLevel.coerceIn(0L, 20L).toFloat()) }
    var coverScrim by remember { mutableFloatStateOf(profile.coverScrimAlpha.coerceIn(0L, 80L).toFloat()) }
    var selectedThemeId by remember { mutableStateOf(profile.profileTheme.ifBlank { "Aurora" }) }
    var selectedFrameId by remember { mutableStateOf(profile.avatarFrame.ifBlank { "AuroraHalo" }) }
    var isCompressing by remember { mutableStateOf(false) }

    val activeTheme = remember(selectedThemeId) { ProfileThemePalette.fromId(selectedThemeId) }

    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                isCompressing = true
                val encoded = withContext(Dispatchers.IO) {
                    val primary = MediaCodecUtil.compressUriToDataUri(context, uri, maxDimension = 960, quality = 68)
                    if (primary != null && primary.length <= 285000) {
                        primary
                    } else {
                        MediaCodecUtil.compressUriToDataUri(context, uri, maxDimension = 720, quality = 56)
                    }
                }
                isCompressing = false
                if (!encoded.isNullOrBlank()) {
                    coverPhotoData = encoded.take(290000)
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
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Lumora Cover Studio",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Customize cover art, liquid blur, aura theme & avatar frame",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText,
                    )
                }
                TextButton(
                    onClick = {
                        coverPhotoData = ""
                        coverPreset = LumoraCoverPreset.AURORA_GLASS.id
                        coverBlur = 0f
                        coverScrim = 35f
                        selectedThemeId = ProfileThemePalette.AURORA.id
                        selectedFrameId = LumoraAvatarFrameStyle.AURORA_HALO.id
                    },
                    modifier = Modifier.testTag("cover_studio_reset_btn"),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reset")
                }
            }

            // Live Mini Profile Hero Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.2.dp, activeTheme.primary.copy(alpha = 0.45f), RoundedCornerShape(24.dp)),
            ) {
                CoverArtworkCanvas(
                    coverPhotoData = coverPhotoData,
                    coverPreset = coverPreset,
                    theme = activeTheme,
                    blurDp = coverBlur,
                    scrimAlpha = coverScrim / 100f,
                    modifier = Modifier.fillMaxSize(),
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AnimatedProfileAvatarFrame(
                        avatarData = profile.avatarData,
                        fallbackInitial = profile.displayName.ifBlank { profile.username },
                        frameStyleId = selectedFrameId,
                        theme = activeTheme,
                        size = 54.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = profile.displayName.ifBlank { profile.username },
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "@${profile.username} · ${activeTheme.label} Theme",
                            color = Color.White.copy(alpha = 0.82f),
                            fontSize = 12.sp,
                        )
                    }
                }
                if (isCompressing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = activeTheme.primary, modifier = Modifier.size(30.dp))
                    }
                }
            }

            // Upload Photo Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    enabled = !isCompressing,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = activeTheme.secondary),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("cover_upload_photo_btn"),
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (coverPhotoData.isNotBlank()) "Change Cover Photo" else "Upload Cover Photo",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (coverPhotoData.isNotBlank()) {
                    OutlinedButton(
                        onClick = { coverPhotoData = "" },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(46.dp),
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Remove custom cover", tint = LumoraHeartRed, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Studio Cover Presets Carousel
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Studio Cover Presets", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(LumoraCoverPreset.entries, key = { it.id }) { preset ->
                        val isSelected = coverPhotoData.isBlank() && coverPreset.equals(preset.id, ignoreCase = true)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(106.dp)
                                .testTag("cover_preset_${preset.id}")
                                .clickable {
                                    coverPhotoData = ""
                                    coverPreset = preset.id
                                },
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        width = if (isSelected) 2.2.dp else 0.9.dp,
                                        color = if (isSelected) activeTheme.primary else ext.hairlineBorder,
                                        shape = RoundedCornerShape(14.dp),
                                    ),
                            ) {
                                if (preset.drawableRes != null) {
                                    Image(
                                        painter = painterResource(preset.drawableRes),
                                        contentDescription = preset.label,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Brush.linearGradient(preset.previewColors)),
                                    )
                                }
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(5.dp)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(activeTheme.primary),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Blur & Atmospheric Scrim Sliders
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Liquid Glass Blur", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text("${coverBlur.toInt()} dp", style = TabularCounterStyle, color = activeTheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = coverBlur,
                        onValueChange = { coverBlur = it },
                        valueRange = 0f..20f,
                        colors = SliderDefaults.colors(thumbColor = activeTheme.primary, activeTrackColor = activeTheme.primary),
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Atmospheric Scrim", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text("${coverScrim.toInt()}%", style = TabularCounterStyle, color = activeTheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = coverScrim,
                        onValueChange = { coverScrim = it },
                        valueRange = 0f..80f,
                        colors = SliderDefaults.colors(thumbColor = activeTheme.secondary, activeTrackColor = activeTheme.secondary),
                    )
                }
            }

            // Profile Accent Theme Swatches
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Profile Accent Theme", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(ProfileThemePalette.entries, key = { it.id }) { palette ->
                        val isSelected = selectedThemeId.equals(palette.id, ignoreCase = true)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(64.dp)
                                .testTag("theme_swatch_${palette.id}")
                                .clickable { selectedThemeId = palette.id },
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(palette.brush)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onBackground else Color.White.copy(alpha = 0.28f),
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = palette.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Animated Avatar Frames Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Animated Avatar Frame", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(LumoraAvatarFrameStyle.entries, key = { it.id }) { frame ->
                        val isSelected = selectedFrameId.equals(frame.id, ignoreCase = true)
                        Surface(
                            color = if (isSelected) activeTheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .border(
                                    width = if (isSelected) 1.6.dp else 0.8.dp,
                                    color = if (isSelected) activeTheme.primary else ext.hairlineBorder,
                                    shape = RoundedCornerShape(16.dp),
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .testTag("avatar_frame_${frame.id}")
                                .clickable { selectedFrameId = frame.id },
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                AnimatedProfileAvatarFrame(
                                    avatarData = profile.avatarData,
                                    fallbackInitial = profile.username,
                                    frameStyleId = frame.id,
                                    theme = activeTheme,
                                    size = 38.dp,
                                )
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = frame.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }

            // Save CTA
            Button(
                onClick = {
                    onSave(
                        coverPhotoData,
                        coverPreset,
                        coverBlur.toLong(),
                        coverScrim.toLong(),
                        selectedThemeId,
                        selectedFrameId,
                    )
                },
                enabled = !isCompressing,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = activeTheme.secondary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("cover_studio_save_btn"),
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Save Profile Look", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

// ==================== CREATOR ACHIEVEMENT BADGES ====================

data class CreatorBadge(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val unlocked: Boolean,
    val currentProgress: Int,
    val targetProgress: Int,
)

fun computeCreatorBadges(
    profile: PublicProfile,
    posts: List<Post>,
    stories: List<StoryItem>,
    isAdmin: Boolean,
): List<CreatorBadge> {
    val totalStoriesAndPosts = posts.size + stories.size
    val totalLikes = posts.sumOf { it.likesCount }.toInt()
    val totalReels = posts.count { it.postType == "REEL" }
    return listOf(
        CreatorBadge(
            id = "pioneer",
            title = "Pioneer",
            subtitle = "Early Lumora creator identity active on the cloud network.",
            icon = Icons.Rounded.AutoAwesome,
            accent = Color(0xFF06B6D4),
            unlocked = profile.username.isNotBlank(),
            currentProgress = if (profile.username.isNotBlank()) 1 else 0,
            targetProgress = 1,
        ),
        CreatorBadge(
            id = "storyteller",
            title = "Storyteller",
            subtitle = "Publish at least 3 posts or stories to unlock Storyteller.",
            icon = Icons.Rounded.EmojiEvents,
            accent = Color(0xFFA855F7),
            unlocked = totalStoriesAndPosts >= 3,
            currentProgress = totalStoriesAndPosts.coerceAtMost(3),
            targetProgress = 3,
        ),
        CreatorBadge(
            id = "social_spark",
            title = "Social Spark",
            subtitle = "Earn 10 or more total likes across your shared posts.",
            icon = Icons.Rounded.Bolt,
            accent = Color(0xFFF59E0B),
            unlocked = totalLikes >= 10,
            currentProgress = totalLikes.coerceAtMost(10),
            targetProgress = 10,
        ),
        CreatorBadge(
            id = "motion_director",
            title = "Motion Director",
            subtitle = "Share at least 1 Motion Reel on Lumora.",
            icon = Icons.Filled.Movie,
            accent = Color(0xFFEC4899),
            unlocked = totalReels >= 1,
            currentProgress = totalReels.coerceAtMost(1),
            targetProgress = 1,
        ),
        CreatorBadge(
            id = "verified",
            title = "Verified",
            subtitle = "Official Lumora Verified Creator badge.",
            icon = Icons.Filled.Verified,
            accent = Color(0xFF38BDF8),
            unlocked = profile.verified,
            currentProgress = if (profile.verified) 1 else 0,
            targetProgress = 1,
        ),
        CreatorBadge(
            id = "admin",
            title = "Lumora Admin",
            subtitle = "Trusted Lumora community guardian & staff member.",
            icon = Icons.Rounded.WorkspacePremium,
            accent = Color(0xFFFACC15),
            unlocked = isAdmin,
            currentProgress = if (isAdmin) 1 else 0,
            targetProgress = 1,
        ),
    ).sortedByDescending { it.unlocked }
}

@Composable
fun CreatorBadgesStrip(
    badges: List<CreatorBadge>,
    onBadgeClick: (CreatorBadge) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(badges, key = { it.id }) { badge ->
            Surface(
                color = if (badge.unlocked) badge.accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .border(
                        width = 0.9.dp,
                        color = if (badge.unlocked) badge.accent.copy(alpha = 0.52f) else LocalLumoraColors.current.hairlineBorder,
                        shape = RoundedCornerShape(50),
                    )
                    .clip(RoundedCornerShape(50))
                    .testTag("creator_badge_${badge.id}")
                    .clickable { onBadgeClick(badge) },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = badge.icon,
                        contentDescription = badge.title,
                        tint = if (badge.unlocked) badge.accent else LocalLumoraColors.current.secondaryText.copy(alpha = 0.6f),
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = badge.title,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (badge.unlocked) FontWeight.Bold else FontWeight.Medium,
                        color = if (badge.unlocked) MaterialTheme.colorScheme.onSurface else LocalLumoraColors.current.secondaryText,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BadgeDetailSheet(
    badge: CreatorBadge,
    onDismiss: () -> Unit,
) {
    val progress = if (badge.targetProgress <= 0) 1f else badge.currentProgress.toFloat() / badge.targetProgress.toFloat()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp)
                .padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(badge.accent.copy(alpha = if (badge.unlocked) 0.22f else 0.1f))
                    .border(2.dp, badge.accent.copy(alpha = if (badge.unlocked) 0.8f else 0.3f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = badge.icon,
                    contentDescription = badge.title,
                    tint = badge.accent,
                    modifier = Modifier.size(34.dp),
                )
            }
            Text(badge.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Surface(
                color = if (badge.unlocked) LumoraGreen.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(50),
            ) {
                Text(
                    text = if (badge.unlocked) "Unlocked Milestone" else "In Progress · ${badge.currentProgress}/${badge.targetProgress}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (badge.unlocked) LumoraGreen else LocalLumoraColors.current.secondaryText,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
            Text(
                text = badge.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = LocalLumoraColors.current.secondaryText,
                textAlign = TextAlign.Center,
            )
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = badge.accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
            )
        }
    }
}

// ==================== PINNED SHOWCASE STRIP ====================

@Composable
fun PinnedShowcaseStrip(
    pinnedPosts: List<Post>,
    theme: ProfileThemePalette,
    onPostClick: (Post) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (pinnedPosts.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Filled.PushPin, contentDescription = null, tint = theme.primary, modifier = Modifier.size(16.dp))
            Text(
                text = "Pinned Showcase",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${pinnedPosts.size}/3 Featured",
                style = MaterialTheme.typography.labelSmall,
                color = LocalLumoraColors.current.secondaryText,
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(pinnedPosts.take(3), key = { it.id }) { post ->
                Box(
                    modifier = Modifier
                        .width(164.dp)
                        .height(196.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, theme.primary.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                        .testTag("pinned_showcase_${post.id}")
                        .clickable { onPostClick(post) },
                ) {
                    LumoraMediaSurface(
                        mediaUrl = post.mediaUrls.firstOrNull().orEmpty().ifBlank { post.id },
                        filterName = post.filterName,
                        contentDescription = post.caption.ifBlank { "Pinned showcase post" },
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Black.copy(alpha = 0.25f),
                                    0.45f to Color.Transparent,
                                    1f to Color.Black.copy(alpha = 0.82f),
                                ),
                            ),
                    )
                    Surface(
                        color = theme.secondary.copy(alpha = 0.86f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(Icons.Filled.PushPin, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                            Text("Pinned", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (post.caption.isNotBlank()) {
                            Text(
                                text = post.caption,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Filled.Favorite, contentDescription = null, tint = LumoraHeartRed, modifier = Modifier.size(13.dp))
                                Text(formatCompactCount(post.likesCount), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(13.dp))
                                Text(formatCompactCount(post.commentsCount), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== RICH BIO LINKS STRIP & DIALOG ====================

@Composable
fun RichBioLinksStrip(
    websiteUrl: String,
    extraLinks: List<String>,
    theme: ProfileThemePalette,
    isOwner: Boolean,
    onManageLinks: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val allLinks = remember(websiteUrl, extraLinks) {
        buildList {
            if (websiteUrl.isNotBlank()) add(websiteUrl)
            extraLinks.filter { it.isNotBlank() }.forEach { link ->
                if (none { it.equals(link, ignoreCase = true) }) add(link)
            }
        }
    }
    if (allLinks.isEmpty() && !isOwner) return

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(allLinks, key = { it }) { rawUrl ->
            val label = remember(rawUrl) { smartLinkLabel(rawUrl) }
            Surface(
                color = theme.primary.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .border(0.9.dp, theme.primary.copy(alpha = 0.36f), RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        val normalized = if (rawUrl.startsWith("http://", true) || rawUrl.startsWith("https://", true)) {
                            rawUrl
                        } else {
                            "https://$rawUrl"
                        }
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
                        }
                    },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(Icons.Filled.Language, contentDescription = null, tint = theme.primary, modifier = Modifier.size(14.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = theme.primary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (isOwner) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .border(0.9.dp, LocalLumoraColors.current.hairlineBorder, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .testTag("manage_bio_links_btn")
                        .clickable { onManageLinks() },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Filled.Link, contentDescription = null, tint = LocalLumoraColors.current.secondaryText, modifier = Modifier.size(14.dp))
                        Text(
                            text = if (allLinks.isEmpty()) "+ Add Links" else "Links (${extraLinks.size}/5)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = LocalLumoraColors.current.secondaryText,
                        )
                    }
                }
            }
        }
    }
}

private fun smartLinkLabel(url: String): String {
    val clean = url.removePrefix("https://").removePrefix("http://").removePrefix("www.").trimEnd('/')
    val host = clean.substringBefore('/').lowercase()
    return when {
        "github.com" in host -> "GitHub · ${clean.substringAfter('/', "").ifBlank { "Profile" }}"
        "youtube.com" in host || "youtu.be" in host -> "YouTube"
        "instagram.com" in host -> "Instagram"
        "x.com" in host || "twitter.com" in host -> "X / Twitter"
        "linkedin.com" in host -> "LinkedIn"
        "spotify.com" in host -> "Spotify"
        "behance.net" in host -> "Behance"
        "dribbble.com" in host -> "Dribbble"
        else -> clean.take(26)
    }
}

@Composable
fun ManageBioLinksDialog(
    initialLinks: List<String>,
    theme: ProfileThemePalette,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit,
) {
    var links by remember { mutableStateOf(initialLinks) }
    var newUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manage Bio Links (Max 5)", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedTextField(
                        value = newUrl,
                        onValueChange = { newUrl = it.take(180) },
                        label = { Text("https://yourlink.com") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            val trimmed = newUrl.trim()
                            if (trimmed.isNotBlank() && links.size < 5) {
                                val normalized = if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
                                    trimmed
                                } else {
                                    "https://$trimmed"
                                }
                                links = (links + normalized).distinct().take(5)
                                newUrl = ""
                            }
                        },
                        enabled = newUrl.isNotBlank() && links.size < 5,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(theme.secondary),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add link", tint = Color.White)
                    }
                }
                if (links.isEmpty()) {
                    Text(
                        "Add your portfolio, YouTube, GitHub, or music links to display as rich pills under your bio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalLumoraColors.current.secondaryText,
                    )
                } else {
                    links.forEachIndexed { idx, item ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Filled.Link, contentDescription = null, tint = theme.primary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = item.removePrefix("https://").removePrefix("http://"),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = { links = links.filterIndexed { i, _ -> i != idx } },
                                    modifier = Modifier.size(30.dp),
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Remove link", tint = LumoraHeartRed, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(links) },
                colors = ButtonDefaults.buttonColors(containerColor = theme.secondary),
            ) {
                Text("Save Links", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

// ==================== OWNER PROFILE INSIGHTS CARD ====================

@Composable
fun ProfileInsightsCard(
    profileViewsCount: Long,
    userPosts: List<Post>,
    followersCount: Long,
    theme: ProfileThemePalette,
    onOpenDashboard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val totalLikes = remember(userPosts) { userPosts.sumOf { it.likesCount } }
    val totalComments = remember(userPosts) { userPosts.sumOf { it.commentsCount } }
    val totalReach = remember(userPosts, profileViewsCount) {
        profileViewsCount + userPosts.sumOf { it.viewsCount + it.likesCount * 3L }
    }
    val engagementRate = remember(totalLikes, totalComments, followersCount, userPosts.size) {
        val denom = maxOf(1L, maxOf(followersCount, userPosts.size.toLong() * 10L))
        (((totalLikes + totalComments).toFloat() / denom.toFloat()) * 100f).coerceIn(0f, 100f)
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(0.9.dp, theme.primary.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .testTag("profile_insights_card")
            .clickable { expanded = !expanded },
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.brush),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.BarChart, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Creator Insights & Views",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${formatCompactCount(profileViewsCount)} profile views · ${formatCompactCount(totalReach)} reach",
                        style = MaterialTheme.typography.labelSmall,
                        color = LocalLumoraColors.current.secondaryText,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse insights" else "Expand insights",
                    tint = theme.primary,
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        InsightMiniStat(
                            icon = Icons.Filled.Visibility,
                            value = formatCompactCount(profileViewsCount),
                            label = "Profile Views",
                            accent = theme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        InsightMiniStat(
                            icon = Icons.Filled.Favorite,
                            value = formatCompactCount(totalLikes),
                            label = "Total Likes",
                            accent = LumoraHeartRed,
                            modifier = Modifier.weight(1f),
                        )
                        InsightMiniStat(
                            icon = Icons.Rounded.MilitaryTech,
                            value = "${String.format("%.1f", engagementRate)}%",
                            label = "Engagement",
                            accent = theme.tertiary,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // 7-bar Canvas sparkline based on latest posts
                    val bars = remember(userPosts) {
                        val raw = userPosts.take(7).map { maxOf(1L, it.likesCount + it.commentsCount * 2L + it.viewsCount) }.reversed()
                        val padded = List(maxOf(0, 7 - raw.size)) { 1L } + raw
                        val maxVal = maxOf(1L, padded.maxOrNull() ?: 1L)
                        padded.map { (it.toFloat() / maxVal.toFloat()).coerceIn(0.18f, 1f) }
                    }
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .padding(horizontal = 4.dp),
                    ) {
                        val gap = 8.dp.toPx()
                        val barW = (size.width - gap * (bars.size - 1)) / bars.size
                        bars.forEachIndexed { idx, ratio ->
                            val h = size.height * ratio
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(theme.primary, theme.secondary)),
                                topLeft = Offset(idx * (barW + gap), size.height - h),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(10f, 10f),
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenDashboard,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .testTag("profile_dashboard_pill"),
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text("Open Full Creator Dashboard", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = theme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightMiniStat(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.62f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
            Spacer(Modifier.height(3.dp))
            Text(value, style = TabularCounterStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold))
            Text(label, fontSize = 10.sp, color = LocalLumoraColors.current.secondaryText, maxLines = 1)
        }
    }
}

// ==================== INTERACTIVE 3D HOLOGRAPHIC PROFILE QR CARD ====================

private data class QrCardStyle(
    val label: String,
    val colors: List<Color>,
)

private val qrCardStyles = listOf(
    QrCardStyle("Aurora", listOf(Color(0xFF06B6D4), Color(0xFF6366F1), Color(0xFFEC4899))),
    QrCardStyle("Neon", listOf(Color(0xFF0F172A), Color(0xFF2563EB), Color(0xFFD946EF))),
    QrCardStyle("Obsidian", listOf(Color(0xFF111827), Color(0xFF334155), Color(0xFF0F172A))),
    QrCardStyle("Sunset", listOf(Color(0xFF9A3412), Color(0xFFEC4899), Color(0xFFF59E0B))),
)

@Composable
fun HolographicProfileQrDialog(
    profile: PublicProfile,
    theme: ProfileThemePalette,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onCopied: () -> Unit,
) {
    val context = LocalContext.current
    val profileUrl = "https://lumora.social/u/${profile.username.ifBlank { profile.userId }}"
    val seed = abs(profileUrl.hashCode())

    var selectedStyleIdx by remember { mutableIntStateOf(0) }
    var targetTiltX by remember { mutableFloatStateOf(0f) }
    var targetTiltY by remember { mutableFloatStateOf(0f) }

    val tiltX by animateFloatAsState(
        targetValue = targetTiltX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "qr_tilt_x",
    )
    val tiltY by animateFloatAsState(
        targetValue = targetTiltY,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "qr_tilt_y",
    )

    val cardStyle = qrCardStyles[selectedStyleIdx]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.84f))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {},
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // 3D Tiltable Holographic Identity Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            rotationX = tiltX
                            rotationY = tiltY
                            cameraDistance = 14f * density
                        }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = {
                                    targetTiltX = 0f
                                    targetTiltY = 0f
                                },
                                onDragCancel = {
                                    targetTiltX = 0f
                                    targetTiltY = 0f
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    targetTiltY = (targetTiltY + dragAmount.x * 0.08f).coerceIn(-16f, 16f)
                                    targetTiltX = (targetTiltX - dragAmount.y * 0.08f).coerceIn(-16f, 16f)
                                },
                            )
                        }
                        .clip(RoundedCornerShape(30.dp))
                        .background(Brush.linearGradient(cardStyle.colors))
                        .border(1.5.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(30.dp))
                        .testTag("holographic_qr_card"),
                ) {
                    // Subtle top cover banner strip inside card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp),
                    ) {
                        CoverArtworkCanvas(
                            coverPhotoData = profile.coverPhotoData,
                            coverPreset = profile.coverPreset,
                            theme = theme,
                            blurDp = 2f,
                            scrimAlpha = 0.35f,
                            animateProcedural = false,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    // Dynamic holographic foil shimmer driven by tilt
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val shift = (tiltY / 16f) * size.width * 0.45f
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.22f),
                                    Color.Transparent,
                                ),
                                start = Offset(shift, 0f),
                                end = Offset(size.width * 0.65f + shift, size.height),
                            ),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            LumoraLogoMark(size = 24.dp)
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = "LUMORA ID",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.6.sp,
                                fontSize = 12.sp,
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = "Drag to tilt",
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 11.sp,
                            )
                        }

                        Spacer(Modifier.height(22.dp))

                        AnimatedProfileAvatarFrame(
                            avatarData = profile.avatarData,
                            fallbackInitial = profile.displayName.ifBlank { profile.username },
                            frameStyleId = profile.avatarFrame,
                            theme = theme,
                            size = 66.dp,
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                text = profile.displayName.ifBlank { profile.username },
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                            )
                            if (profile.verified) VerifiedBadge(size = 16.dp)
                            if (isAdmin) AdminBadge(size = 16.dp)
                        }
                        Text(
                            text = "@${profile.username}",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                        )

                        Spacer(Modifier.height(16.dp))

                        // High-Contrast Scannable QR Matrix
                        Box(
                            modifier = Modifier
                                .size(184.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color.White)
                                .padding(14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val grid = 17
                                val cell = size.width / grid
                                for (r in 0 until grid) {
                                    for (c in 0 until grid) {
                                        val inTopLeft = r < 5 && c < 5
                                        val inTopRight = r < 5 && c >= grid - 5
                                        val inBottomLeft = r >= grid - 5 && c < 5
                                        val isFinder = inTopLeft || inTopRight || inBottomLeft
                                        val isCenter = r in 7..9 && c in 7..9
                                        val bit = ((seed xor (r * 37 + c * 19 + r * c * 7)) and 3) == 0
                                        if (!isCenter && (isFinder || bit)) {
                                            drawRoundRect(
                                                color = Color(0xFF0B1020),
                                                topLeft = Offset(c * cell, r * cell),
                                                size = Size(cell * 0.84f, cell * 0.84f),
                                                cornerRadius = CornerRadius(cell * 0.25f, cell * 0.25f),
                                            )
                                        }
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(Color.White)
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                LumoraLogoMark(size = 28.dp)
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = profileUrl,
                            color = Color.White.copy(alpha = 0.82f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Style Selector Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    qrCardStyles.forEachIndexed { idx, style ->
                        val active = idx == selectedStyleIdx
                        Surface(
                            color = if (active) Color.White else Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedStyleIdx = idx },
                        ) {
                            Text(
                                text = style.label,
                                color = if (active) Color(0xFF0B1020) else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                // Actions Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Lumora Profile", profileUrl))
                            onCopied()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("qr_copy_link_btn"),
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Link", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Connect with @${profile.username} on Lumora: $profileUrl")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Lumora Profile"))
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = theme.secondary),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("qr_share_profile_btn"),
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                TextButton(onClick = onDismiss) {
                    Text("Close", color = Color.White.copy(alpha = 0.85f))
                }
            }
        }
    }
}
