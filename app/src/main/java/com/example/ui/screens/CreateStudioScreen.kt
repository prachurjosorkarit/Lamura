package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MediaCodecUtil
import com.example.data.model.LumoraFilterPreset
import com.example.ui.components.LumoraMediaSurface
import com.example.ui.theme.AuroraBrush
import com.example.ui.theme.AuroraCoral
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraMagenta
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.LumoraHeartRed
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class CreateMode(val label: String) {
    POST("POST"),
    STORY("STORY"),
    REEL("REEL"),
    LIVE("LIVE"),
}

@Composable
fun CreateStudioScreen(
    viewModel: LumoraViewModel,
    initialMode: CreateMode = CreateMode.POST,
    onPublished: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    var mode by remember { mutableStateOf(initialMode) }
    var useCamera by remember { mutableStateOf(false) }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED,
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
        if (granted) useCamera = true
        else viewModel.showToast("Camera permission needed for live capture. You can still pick media from Gallery.")
    }

    // Shared media selection (up to 10 items for Carousel!)
    val selectedMedia = remember { mutableStateListOf<String>() }
    var selectedFilter by remember { mutableStateOf(LumoraFilterPreset.NORMAL) }
    var brightness by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(1f) }
    var saturation by remember { mutableFloatStateOf(1f) }
    var warmth by remember { mutableFloatStateOf(0f) }
    var aspectRatio by remember { mutableStateOf("1:1") }

    // Post & Reel fields
    var caption by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var musicTitle by remember { mutableStateOf("") }
    var musicArtist by remember { mutableStateOf("") }
    var taggedPeopleRaw by remember { mutableStateOf("") }
    var collaborator by remember { mutableStateOf("") }
    var altText by remember { mutableStateOf("") }
    var visibility by remember { mutableStateOf("PUBLIC") }
    var hideLikeCount by remember { mutableStateOf(false) }
    var commentsDisabled by remember { mutableStateOf(false) }
    var paidPartnership by remember { mutableStateOf(false) }
    var scheduleLabel by remember { mutableStateOf("") }
    var reelSpeed by remember { mutableStateOf("1x") }

    // Story fields
    var storyText by remember { mutableStateOf("") }
    var storyBg by remember { mutableStateOf("AURORA") }
    var storyAudience by remember { mutableStateOf("PUBLIC") }
    var storyStickerType by remember { mutableStateOf("POLL") }
    var stickerPrompt by remember { mutableStateOf("") }
    var stickerOptA by remember { mutableStateOf("Yes ✨") }
    var stickerOptB by remember { mutableStateOf("No 🌙") }
    var stickerLink by remember { mutableStateOf("") }

    // Live Broadcast state
    var liveTitle by remember { mutableStateOf("Lumora Live Session") }
    var liveAudience by remember { mutableStateOf("PUBLIC") }
    var isLiveActive by remember { mutableStateOf(false) }
    var liveViewers by remember { mutableIntStateOf(1) }
    val liveComments = remember { mutableStateListOf<String>() }
    var liveCommentDraft by remember { mutableStateOf("") }

    // Play-Policy Compliant Zero-Permission Android Photo Picker
    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10),
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    uris.mapNotNull { uri ->
                        MediaCodecUtil.compressUriToDataUri(context, uri, maxDimension = 720, quality = 66)
                    }
                }
                if (encoded.isNotEmpty()) {
                    selectedMedia.clear()
                    selectedMedia.addAll(encoded)
                    useCamera = false
                }
            }
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            selectedMedia.clear()
            selectedMedia.add(uri.toString())
            useCamera = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .imePadding(),
    ) {
        // Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Create ${mode.label.lowercase().replaceFirstChar { it.uppercase() }}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            if (mode == CreateMode.POST || mode == CreateMode.REEL) {
                IconButton(
                    onClick = {
                        viewModel.saveDraft(
                            postType = if (mode == CreateMode.REEL) "REEL" else "PHOTO",
                            caption = caption,
                            location = location,
                            musicTitle = musicTitle,
                            filterName = selectedFilter.label,
                            visibility = visibility,
                            scheduledLabel = scheduleLabel,
                            mediaData = selectedMedia.firstOrNull().orEmpty(),
                        )
                    },
                ) {
                    Icon(Icons.Filled.Save, contentDescription = "Save draft", tint = MaterialTheme.colorScheme.onBackground)
                }
            }
        }

        HorizontalDivider(color = ext.hairlineBorder)

        // Mode Switcher Row: POST | STORY | REEL | LIVE
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            CreateMode.entries.forEach { m ->
                val active = m == mode
                Surface(
                    color = if (active) LumoraBlue else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("create_mode_${m.name.lowercase()}")
                        .clickable {
                            mode = m
                            if (m == CreateMode.LIVE && hasCameraPermission) useCamera = true
                        },
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = m.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Scrollable Studio Canvas & Controls
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Camera / Visual Preview Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(if (mode == CreateMode.REEL || mode == CreateMode.STORY || mode == CreateMode.LIVE) 0.78f else 1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF101014))
                    .border(1.dp, ext.hairlineBorder, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    useCamera && hasCameraPermission -> {
                        CameraXLivePreview(
                            lensFacing = lensFacing,
                            modifier = Modifier.fillMaxSize(),
                        )
                        IconButton(
                            onClick = {
                                lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                    CameraSelector.LENS_FACING_FRONT
                                } else {
                                    CameraSelector.LENS_FACING_BACK
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f)),
                        ) {
                            Icon(Icons.Filled.Cameraswitch, contentDescription = "Switch camera", tint = Color.White)
                        }
                    }
                    selectedMedia.isNotEmpty() -> {
                        LumoraMediaSurface(
                            mediaUrl = selectedMedia.first(),
                            filterName = selectedFilter.label,
                            brightness = brightness,
                            contrast = contrast,
                            saturation = saturation,
                            warmth = warmth,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (selectedMedia.size > 1) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
                            ) {
                                Text(
                                    text = "${selectedMedia.size} slides selected",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                    mode == CreateMode.STORY -> {
                        val bg = when (storyBg) {
                            "SUNSET" -> Brush.linearGradient(listOf(Color(0xFFEA580C), Color(0xFFDB2777), Color(0xFF7C3AED)))
                            "OCEAN" -> Brush.linearGradient(listOf(Color(0xFF0284C7), Color(0xFF06B6D4), Color(0xFF10B981)))
                            "MIDNIGHT" -> Brush.linearGradient(listOf(Color(0xFF09090B), Color(0xFF1E1B4B), Color(0xFF312E81)))
                            else -> Brush.linearGradient(listOf(AuroraCyan, AuroraIndigo, AuroraMagenta, AuroraCoral))
                        }
                        Box(modifier = Modifier.fillMaxSize().background(bg), contentAlignment = Alignment.Center) {
                            Text(
                                text = storyText.ifBlank { "Type your Story or pick a photo ✨" },
                                color = Color.White,
                                style = MaterialTheme.typography.headlineMedium,
                                modifier = Modifier.padding(24.dp),
                            )
                        }
                    }
                    else -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Select up to 10 photos/videos or open CameraX",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.8f),
                            )
                        }
                    }
                }

                // Live Room overlay when Live is active
                if (mode == CreateMode.LIVE && isLiveActive) {
                    Row(
                        modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(color = LumoraHeartRed, shape = RoundedCornerShape(6.dp)) {
                            Text("LIVE", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                        Surface(color = Color.Black.copy(alpha = 0.6f), shape = RoundedCornerShape(6.dp)) {
                            Text("$liveViewers watching", color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        liveComments.takeLast(4).forEach { c ->
                            Text(c, color = Color.White, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Capture / Pick Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        if (mode == CreateMode.REEL) {
                            videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                        } else {
                            multiPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("create_pick_media_button"),
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (mode == CreateMode.REEL) "Pick Video/Photo" else "Gallery (1–10)")
                }

                OutlinedButton(
                    onClick = {
                        if (hasCameraPermission) {
                            useCamera = !useCamera
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("create_camera_button"),
                ) {
                    Icon(
                        imageVector = if (mode == CreateMode.LIVE) Icons.Filled.Videocam else Icons.Filled.CameraAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (useCamera) "Close Camera" else "CameraX")
                }
            }

            // Mode-Specific Editor Controls
            when (mode) {
                CreateMode.POST, CreateMode.REEL -> {
                    // 9 Live Photo Filters
                    Text("Live Filters", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LumoraFilterPreset.entries) { preset ->
                            FilterChip(
                                selected = selectedFilter == preset,
                                onClick = { selectedFilter = preset },
                                label = { Text(preset.label) },
                            )
                        }
                    }

                    // Adjustments (Brightness, Contrast, Saturation, Warmth)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, ext.hairlineBorder, RoundedCornerShape(14.dp)),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Fine-Tune Adjustments", style = MaterialTheme.typography.titleSmall)
                            AdjustmentRow("Brightness", brightness, -0.5f..0.5f) { brightness = it }
                            AdjustmentRow("Contrast", contrast, 0.6f..1.6f) { contrast = it }
                            AdjustmentRow("Saturation", saturation, 0f..1.8f) { saturation = it }
                            AdjustmentRow("Warmth", warmth, -0.5f..0.5f) { warmth = it }
                        }
                    }

                    if (mode == CreateMode.POST) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("1:1", "4:5", "16:9").forEach { ratio ->
                                FilterChip(
                                    selected = aspectRatio == ratio,
                                    onClick = { aspectRatio = ratio },
                                    label = { Text(ratio) },
                                )
                            }
                        }
                    } else {
                        Text("Playback Speed", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("0.3x", "0.5x", "1x", "2x", "3x").forEach { spd ->
                                FilterChip(
                                    selected = reelSpeed == spd,
                                    onClick = { reelSpeed = spd },
                                    label = { Text(spd) },
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it.take(2200) },
                        label = { Text("Write a caption... (#hashtags, @mentions)") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth().testTag("create_caption_input"),
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it.take(100) },
                            label = { Text("Location") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = collaborator,
                            onValueChange = { collaborator = it.take(32) },
                            label = { Text("Collaborator @") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = musicTitle,
                            onValueChange = { musicTitle = it.take(100) },
                            label = { Text("Add Music Track") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = musicArtist,
                            onValueChange = { musicArtist = it.take(100) },
                            label = { Text("Artist") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    OutlinedTextField(
                        value = taggedPeopleRaw,
                        onValueChange = { taggedPeopleRaw = it },
                        label = { Text("Tag People (comma-separated usernames)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = altText,
                        onValueChange = { altText = it.take(300) },
                        label = { Text("Accessibility Alt Text") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = scheduleLabel,
                        onValueChange = { scheduleLabel = it.take(64) },
                        label = { Text("Schedule Date/Time (optional, saves to Drafts)") },
                        placeholder = { Text("e.g., Tomorrow 6:00 PM") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text("Audience", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("PUBLIC", "FOLLOWERS", "CLOSE_FRIENDS", "PRIVATE")) { aud ->
                            FilterChip(
                                selected = visibility == aud,
                                onClick = { visibility = aud },
                                label = { Text(aud.replace("_", " ")) },
                            )
                        }
                    }

                    ToggleSettingRow("Hide like counts", hideLikeCount) { hideLikeCount = it }
                    ToggleSettingRow("Turn off commenting", commentsDisabled) { commentsDisabled = it }
                    ToggleSettingRow("Paid partnership label", paidPartnership) { paidPartnership = it }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AuroraBrush)
                            .testTag("create_publish_button")
                            .clickable(enabled = !isBusy) {
                                val tags = taggedPeopleRaw.split(",")
                                    .map { it.trim().removePrefix("@") }
                                    .filter { it.isNotBlank() }
                                    .take(15)
                                val postType = when {
                                    mode == CreateMode.REEL -> "REEL"
                                    selectedMedia.size > 1 -> "CAROUSEL"
                                    else -> "PHOTO"
                                }
                                val mediaToPublish = if (selectedMedia.isNotEmpty()) selectedMedia.toList()
                                else listOf("aurora_${System.currentTimeMillis()}")
                                viewModel.publishPost(
                                    postType = postType,
                                    mediaUrls = mediaToPublish,
                                    caption = caption.ifBlank { "Shared via Lumora ✨" },
                                    location = location,
                                    musicTitle = musicTitle,
                                    musicArtist = musicArtist,
                                    filterName = selectedFilter.label,
                                    aspectRatio = if (mode == CreateMode.REEL) "4:5" else aspectRatio,
                                    altText = altText,
                                    taggedUsers = tags,
                                    collaboratorUsername = collaborator.removePrefix("@"),
                                    visibility = visibility,
                                    hideLikeCount = hideLikeCount,
                                    commentsDisabled = commentsDisabled,
                                    paidPartnership = paidPartnership,
                                    onPublished = {
                                        caption = ""
                                        selectedMedia.clear()
                                        onPublished()
                                    },
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                        } else {
                            Text(
                                text = if (mode == CreateMode.REEL) "Share Reel" else "Share Post",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                CreateMode.STORY -> {
                    Text("Background Gradient", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("AURORA", "SUNSET", "OCEAN", "MIDNIGHT").forEach { style ->
                            FilterChip(
                                selected = storyBg == style,
                                onClick = { storyBg = style },
                                label = { Text(style) },
                            )
                        }
                    }

                    OutlinedTextField(
                        value = storyText,
                        onValueChange = { storyText = it.take(300) },
                        label = { Text("Story Text Overlay") },
                        modifier = Modifier.fillMaxWidth().testTag("story_text_input"),
                    )

                    OutlinedTextField(
                        value = musicTitle,
                        onValueChange = { musicTitle = it.take(100) },
                        label = { Text("Music Sticker / Lyrics Track") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text("Interactive Sticker", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("NONE", "POLL", "QUIZ", "QUESTION", "SLIDER", "COUNTDOWN", "LINK", "MENTION", "LOCATION")) { st ->
                            FilterChip(
                                selected = storyStickerType == st,
                                onClick = { storyStickerType = st },
                                label = { Text(st) },
                            )
                        }
                    }

                    if (storyStickerType != "NONE") {
                        OutlinedTextField(
                            value = stickerPrompt,
                            onValueChange = { stickerPrompt = it.take(160) },
                            label = { Text("Sticker Prompt / Question / Label") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (storyStickerType == "POLL" || storyStickerType == "QUIZ") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = stickerOptA,
                                    onValueChange = { stickerOptA = it.take(60) },
                                    label = { Text("Option A") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = stickerOptB,
                                    onValueChange = { stickerOptB = it.take(60) },
                                    label = { Text("Option B") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        if (storyStickerType == "LINK") {
                            OutlinedTextField(
                                value = stickerLink,
                                onValueChange = { stickerLink = it.take(200) },
                                label = { Text("Link URL") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                storyAudience = "PUBLIC"
                                viewModel.publishStory(
                                    mediaType = if (selectedMedia.isNotEmpty()) "PHOTO" else "TEXT",
                                    mediaData = selectedMedia.firstOrNull().orEmpty(),
                                    textOverlay = storyText,
                                    backgroundStyle = storyBg,
                                    musicTitle = musicTitle,
                                    audience = "PUBLIC",
                                    stickerType = storyStickerType,
                                    stickerPrompt = stickerPrompt,
                                    stickerOptionA = stickerOptA,
                                    stickerOptionB = stickerOptB,
                                    stickerLinkUrl = stickerLink,
                                    onPublished = {
                                        storyText = ""
                                        selectedMedia.clear()
                                        onPublished()
                                    },
                                )
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue, contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("publish_your_story_button"),
                        ) {
                            Text("Your Story", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                storyAudience = "CLOSE_FRIENDS"
                                viewModel.publishStory(
                                    mediaType = if (selectedMedia.isNotEmpty()) "PHOTO" else "TEXT",
                                    mediaData = selectedMedia.firstOrNull().orEmpty(),
                                    textOverlay = storyText,
                                    backgroundStyle = storyBg,
                                    musicTitle = musicTitle,
                                    audience = "CLOSE_FRIENDS",
                                    stickerType = storyStickerType,
                                    stickerPrompt = stickerPrompt,
                                    stickerOptionA = stickerOptA,
                                    stickerOptionB = stickerOptB,
                                    stickerLinkUrl = stickerLink,
                                    onPublished = {
                                        storyText = ""
                                        selectedMedia.clear()
                                        onPublished()
                                    },
                                )
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = LumoraGreen, contentColor = Color.Black),
                            modifier = Modifier.weight(1f).height(50.dp),
                        ) {
                            Text("Close Friends", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                CreateMode.LIVE -> {
                    OutlinedTextField(
                        value = liveTitle,
                        onValueChange = { liveTitle = it.take(80) },
                        label = { Text("Live Broadcast Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("PUBLIC", "CLOSE_FRIENDS", "PRACTICE").forEach { aud ->
                            FilterChip(
                                selected = liveAudience == aud,
                                onClick = { liveAudience = aud },
                                label = { Text(aud.replace("_", " ")) },
                            )
                        }
                    }

                    if (!isLiveActive) {
                        Button(
                            onClick = {
                                isLiveActive = true
                                liveComments.add("Lumora Live Room started · $liveTitle")
                                if (liveAudience != "PRACTICE") {
                                    viewModel.publishStory(
                                        mediaType = "LIVE",
                                        mediaData = "",
                                        textOverlay = "LIVE NOW: $liveTitle",
                                        backgroundStyle = "AURORA",
                                        musicTitle = "",
                                        audience = if (liveAudience == "CLOSE_FRIENDS") "CLOSE_FRIENDS" else "PUBLIC",
                                        stickerType = "NONE",
                                        stickerPrompt = "",
                                        stickerOptionA = "",
                                        stickerOptionB = "",
                                        stickerLinkUrl = "",
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = LumoraHeartRed, contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                        ) {
                            Icon(Icons.Filled.RadioButtonChecked, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Go Live Now", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = liveCommentDraft,
                                onValueChange = { liveCommentDraft = it },
                                placeholder = { Text("Pin live Q&A or comment...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            Button(
                                onClick = {
                                    if (liveCommentDraft.isNotBlank()) {
                                        liveComments.add("Host: ${liveCommentDraft.trim()}")
                                        liveCommentDraft = ""
                                    }
                                },
                            ) { Text("Pin") }
                            IconButton(onClick = {
                                liveViewers += 1
                                liveComments.add("❤️ Viewer sent Aurora love")
                            }) {
                                Icon(Icons.Filled.Favorite, contentDescription = "Send heart", tint = LumoraHeartRed)
                            }
                        }

                        Button(
                            onClick = {
                                isLiveActive = false
                                viewModel.showToast("Live broadcast ended & saved to Live Archive")
                                onPublished()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = LumoraHeartRed),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("End Live & Save Replay")
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AdjustmentRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(78.dp))
        Slider(value = value, onValueChange = onChange, valueRange = range, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ToggleSettingRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun CameraXLivePreview(
    lensFacing: Int,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(lensFacing, lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        cameraProviderFuture.addListener(
            {
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val selector = CameraSelector.Builder().requireLensFacing(lensFacing).build()
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
                } catch (_: Exception) {
                    // Graceful fallback on emulators without physical rear/front camera
                }
            },
            executor,
        )
        onDispose {
            try {
                cameraProviderFuture.get().unbindAll()
            } catch (_: Exception) {
            }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier,
    )
}
