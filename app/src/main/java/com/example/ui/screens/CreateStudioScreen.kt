package com.example.ui.screens

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Drafts
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwitchVideo
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BanglaTokShowcaseData
import com.example.data.MediaCodecUtil
import com.example.data.model.DraftItem
import com.example.data.model.LumoraFilterPreset
import com.example.data.model.Post
import com.example.data.model.UiState
import com.example.ui.components.LumoraLogoMark
import com.example.ui.components.LumoraMediaSurface
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.TikTokHotPink
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class CreateMode(val label: String) {
    VIDEO("Video"),
    STORY("Story 24h"),
    DUET("Duet"),
    STITCH("Stitch"),
    LIVE("Go LIVE"),
    DRAFTS("Drafts"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateStudioScreen(
    viewModel: LumoraViewModel,
    initialMode: CreateMode = CreateMode.VIDEO,
    duetSourcePost: Post? = null,
    stitchSourcePost: Post? = null,
    onClearCollab: () -> Unit = {},
    onPublished: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current
    val platformConfig by viewModel.platformConfig.collectAsStateWithLifecycle()
    val privateSettings by viewModel.privateSettings.collectAsStateWithLifecycle()
    val drafts by viewModel.drafts.collectAsStateWithLifecycle()
    val publicProfiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val feedState by viewModel.feedPostsState.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdminState.collectAsStateWithLifecycle()

    var mode by remember(initialMode, duetSourcePost, stitchSourcePost) {
        mutableStateOf(
            when {
                duetSourcePost != null -> CreateMode.DUET
                stitchSourcePost != null -> CreateMode.STITCH
                else -> initialMode
            },
        )
    }

    var activeDuetPost by remember(duetSourcePost) { mutableStateOf(duetSourcePost) }
    var activeStitchPost by remember(stitchSourcePost) { mutableStateOf(stitchSourcePost) }

    // Camera & Recording state
    var useCamera by remember { mutableStateOf(false) }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var flashEnabled by remember { mutableStateOf(false) }
    var maxRecordSeconds by remember { mutableIntStateOf(60) }
    var isTimerRecording by remember { mutableStateOf(false) }
    var recordedSeconds by remember { mutableIntStateOf(0) }
    var isLiveBroadcasting by remember { mutableStateOf(false) }
    var liveTitle by remember { mutableStateOf("BanglaTok LIVE Hangout 🔥") }
    var capturedVideoUriTemp by remember { mutableStateOf<Uri?>(null) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED,
        )
    }

    // Media & Edit state
    var isProcessingMedia by remember { mutableStateOf(false) }
    val selectedMedia = remember { mutableStateListOf<String>() }
    var pendingVideoUri by remember { mutableStateOf<Uri?>(null) }
    var videoCoverData by remember { mutableStateOf("") }
    var trimRangeSec by remember { mutableStateOf(0f..30f) }

    // Creative tools: Music, SFX, Filters, Video Effects, Green Screen
    var selectedFilter by remember { mutableStateOf(LumoraFilterPreset.NORMAL) }
    var musicTitle by remember { mutableStateOf("") }
    var musicArtist by remember { mutableStateOf("") }
    var soundEffectName by remember { mutableStateOf("None") }
    var videoEffectName by remember { mutableStateOf("None") }
    var greenScreenStyle by remember { mutableStateOf("") }
    var showMusicLibrarySheet by remember { mutableStateOf(false) }

    // Metadata & Privacy controls
    val categories = remember(platformConfig.managedCategories) {
        platformConfig.managedCategories.ifEmpty {
            listOf("Entertainment", "Music", "Comedy", "Dance", "Vlog", "Food", "Tech", "Sports", "Education", "Gaming")
        }
    }
    var selectedCategory by remember(categories) { mutableStateOf(categories.first()) }
    var caption by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var visibility by remember { mutableStateOf("PUBLIC") }
    var commentControl by remember(privateSettings) {
        mutableStateOf(privateSettings?.commentControlDefault ?: "EVERYONE")
    }
    var allowDownload by remember(privateSettings) {
        mutableStateOf(privateSettings?.allowDownloadDefault ?: true)
    }
    var allowDuet by remember { mutableStateOf(true) }
    var allowStitch by remember { mutableStateOf(true) }
    var hideLikeCount by remember { mutableStateOf(false) }

    // Story 24h fields
    var storyText by remember { mutableStateOf("") }
    var storyBg by remember { mutableStateOf("AURORA") }
    var storyAudience by remember { mutableStateOf("PUBLIC") }

    // Timer simulation for live CameraX studio mode (up to 60s)
    LaunchedEffect(isTimerRecording, maxRecordSeconds) {
        if (isTimerRecording) {
            recordedSeconds = 0
            while (isTimerRecording && recordedSeconds < maxRecordSeconds) {
                delay(1000L)
                recordedSeconds += 1
            }
            if (recordedSeconds >= maxRecordSeconds) {
                isTimerRecording = false
                viewModel.showToast("Recorded ${recordedSeconds}s clip ready to trim & publish")
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
        if (granted) {
            if (mode == CreateMode.LIVE) isLiveBroadcasting = true
            else useCamera = true
        } else {
            viewModel.showToast("Camera permission needed for recording or LIVE")
        }
    }

    // Native system camera video recorder (records real MP4 directly to MediaStore!)
    val systemVideoCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo(),
    ) { success ->
        val uri = capturedVideoUriTemp
        if (success && uri != null) {
            pendingVideoUri = uri
            selectedMedia.clear()
            useCamera = false
            viewModel.showToast("Camera video captured! Trim or add music below.")
        } else {
            capturedVideoUriTemp = null
        }
    }

    fun launchRealCameraVideoRecorder() {
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, "BanglaTok_${System.currentTimeMillis()}.mp4")
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
        }
        val uri = runCatching {
            context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
        }.getOrNull()
        if (uri != null) {
            capturedVideoUriTemp = uri
            systemVideoCaptureLauncher.launch(uri)
        } else {
            // Fallback to live CameraX studio preview
            if (hasCameraPermission) useCamera = true
            else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Play-Policy compliant zero-permission Android Photo Picker (Video)
    val galleryVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            pendingVideoUri = uri
            selectedMedia.clear()
            useCamera = false
            viewModel.showToast("Video selected — trim & choose a cover frame")
        }
    }

    // Gallery Photo/Media picker (for Story or photo reel)
    val galleryMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri).orEmpty()
            if (mime.startsWith("video/")) {
                pendingVideoUri = uri
                selectedMedia.clear()
                useCamera = false
            } else {
                scope.launch {
                    isProcessingMedia = true
                    val encoded = withContext(Dispatchers.IO) {
                        MediaCodecUtil.compressUriToDataUri(context, uri, maxDimension = 960, quality = 74)
                    }
                    isProcessingMedia = false
                    if (encoded != null) {
                        selectedMedia.clear()
                        selectedMedia.add(encoded)
                        if (videoCoverData.isBlank()) videoCoverData = encoded
                        useCamera = false
                    }
                }
            }
        }
    }

    // Cover Frame Image Picker
    val coverFramePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isProcessingMedia = true
                val encoded = withContext(Dispatchers.IO) {
                    MediaCodecUtil.compressUriToDataUri(context, uri, maxDimension = 720, quality = 74)
                }
                isProcessingMedia = false
                if (encoded != null) {
                    videoCoverData = encoded
                    viewModel.showToast("Custom video cover selected")
                }
            }
        }
    }

    val collabCandidates = remember(feedState) {
        val real = (feedState as? UiState.Success)?.data.orEmpty().filter { it.allowDuet || it.allowStitch }
        (real + BanglaTokShowcaseData.demoVideos).distinctBy { it.id }.take(12)
    }

    val postingLocked = !platformConfig.postingEnabled && !isAdmin
    val canPublish = when (mode) {
        CreateMode.VIDEO -> !isProcessingMedia && (pendingVideoUri != null || selectedMedia.isNotEmpty() || caption.isNotBlank())
        CreateMode.STORY -> !isProcessingMedia && (selectedMedia.isNotEmpty() || storyText.isNotBlank())
        CreateMode.DUET -> !isProcessingMedia && activeDuetPost != null && (pendingVideoUri != null || selectedMedia.isNotEmpty() || caption.isNotBlank())
        CreateMode.STITCH -> !isProcessingMedia && activeStitchPost != null && (pendingVideoUri != null || selectedMedia.isNotEmpty() || caption.isNotBlank())
        CreateMode.LIVE -> !isProcessingMedia && liveTitle.isNotBlank()
        CreateMode.DRAFTS -> false
    }

    fun handlePublish() {
        if (postingLocked) {
            viewModel.showToast("Uploads are temporarily paused by BanglaTok Admin")
            return
        }
        if (mode == CreateMode.LIVE) {
            if (hasCameraPermission) {
                isLiveBroadcasting = true
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
            return
        }
        if (mode == CreateMode.STORY) {
            viewModel.publishStoryWithProgress(
                mediaType = if (selectedMedia.isNotEmpty()) "PHOTO" else "TEXT",
                mediaData = selectedMedia.firstOrNull().orEmpty(),
                textOverlay = storyText,
                backgroundStyle = storyBg,
                musicTitle = musicTitle,
                audience = storyAudience,
                stickerType = "NONE",
                stickerPrompt = "",
                stickerOptionA = "",
                stickerOptionB = "",
                stickerLinkUrl = "",
                onStarted = onPublished,
            )
            return
        }
        val finalCaption = caption.ifBlank {
            when (mode) {
                CreateMode.DUET -> "Duet with @${activeDuetPost?.authorUsername.orEmpty()} #BanglaTok #Duet"
                CreateMode.STITCH -> "Stitch with @${activeStitchPost?.authorUsername.orEmpty()} #BanglaTok #Stitch"
                else -> "New video on #BanglaTok"
            }
        }
        viewModel.publishPostWithProgress(
            postType = if (pendingVideoUri != null || mode == CreateMode.DUET || mode == CreateMode.STITCH) "REEL" else if (selectedMedia.isNotEmpty()) "PHOTO" else "REEL",
            mediaUrls = selectedMedia.toList(),
            videoSourceUri = pendingVideoUri,
            caption = finalCaption,
            location = location,
            musicTitle = musicTitle,
            musicArtist = musicArtist,
            filterName = selectedFilter.label,
            aspectRatio = "9:16",
            visibility = visibility,
            hideLikeCount = hideLikeCount,
            commentsDisabled = commentControl == "NO_ONE",
            category = selectedCategory,
            videoCoverData = videoCoverData,
            trimStartMs = (trimRangeSec.start * 1000L).toLong(),
            trimEndMs = (trimRangeSec.endInclusive * 1000L).toLong(),
            soundEffectName = if (soundEffectName == "None") "" else soundEffectName,
            videoEffectName = videoEffectName,
            greenScreenStyle = if (videoEffectName == "Green Screen") greenScreenStyle.ifBlank { BanglaTokShowcaseData.greenScreenBackdrops.first() } else "",
            allowDownload = allowDownload,
            allowDuet = allowDuet,
            allowStitch = allowStitch,
            duetOfPost = if (mode == CreateMode.DUET) activeDuetPost else null,
            stitchOfPost = if (mode == CreateMode.STITCH) activeStitchPost else null,
            commentControl = commentControl,
            onStarted = {
                onClearCollab()
                onPublished()
            },
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = TikTokHotPink,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.18f),
    )

    // Full-Screen Go LIVE CameraX Broadcast Room Overlay
    if (isLiveBroadcasting) {
        BanglaTokLiveBroadcastOverlay(
            title = liveTitle,
            lensFacing = lensFacing,
            onFlipCamera = {
                lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                    CameraSelector.LENS_FACING_FRONT
                } else {
                    CameraSelector.LENS_FACING_BACK
                }
            },
            onEndLive = { durationSec, likes ->
                isLiveBroadcasting = false
                viewModel.showToast("LIVE ended · ${durationSec}s · $likes hearts")
                onPublished()
            },
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .imePadding(),
    ) {
        // 1. Top Studio Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LumoraLogoMark(size = 28.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "BanglaTok Studio",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (mode != CreateMode.DRAFTS && mode != CreateMode.LIVE && (caption.isNotBlank() || selectedMedia.isNotEmpty() || pendingVideoUri != null)) {
                    OutlinedButton(
                        onClick = {
                            viewModel.saveDraft(
                                postType = "REEL",
                                caption = caption.ifBlank { storyText },
                                location = location,
                                musicTitle = musicTitle,
                                filterName = selectedFilter.label,
                                visibility = visibility,
                                scheduledLabel = selectedCategory,
                                mediaData = videoCoverData.ifBlank { selectedMedia.firstOrNull().orEmpty() },
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("create_save_draft_button"),
                    ) {
                        Icon(Icons.Filled.Drafts, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Draft", style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (mode != CreateMode.DRAFTS) {
                    Button(
                        onClick = { handlePublish() },
                        enabled = canPublish && !postingLocked,
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TikTokHotPink,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("create_share_button"),
                    ) {
                        Text(
                            text = if (mode == CreateMode.LIVE) "Start LIVE" else "Post",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        if (postingLocked) {
            Surface(
                color = TikTokHotPink.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    text = platformConfig.maintenanceMessage.ifBlank { "Uploads are temporarily paused by BanglaTok Admin." },
                    style = MaterialTheme.typography.labelMedium,
                    color = TikTokHotPink,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        // 2. Mode Switcher Strip (Video · Story 24h · Duet · Stitch · Go LIVE · Drafts)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 10.dp),
        ) {
            items(CreateMode.entries) { itemMode ->
                val active = mode == itemMode
                val badgeCount = if (itemMode == CreateMode.DRAFTS && drafts.isNotEmpty()) " (${drafts.size})" else ""
                Surface(
                    onClick = { mode = itemMode },
                    shape = RoundedCornerShape(999.dp),
                    color = if (active) TikTokHotPink else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        1.dp,
                        if (active) TikTokHotPink else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                    ),
                    modifier = Modifier.testTag("create_mode_${itemMode.name.lowercase()}"),
                ) {
                    Text(
                        text = "${itemMode.label}$badgeCount",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }

        // 3. Drafts Manager Tab
        if (mode == CreateMode.DRAFTS) {
            if (drafts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.Drafts,
                            contentDescription = null,
                            tint = AuroraCyan,
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("No saved drafts yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tap Draft while creating a video to save your work and resume anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(drafts, key = { it.id }) { draft ->
                        DraftCardRow(
                            draft = draft,
                            onResume = {
                                caption = draft.caption
                                location = draft.location
                                musicTitle = draft.musicTitle
                                visibility = draft.visibility
                                if (draft.mediaData.isNotBlank()) {
                                    videoCoverData = draft.mediaData
                                    selectedMedia.clear()
                                    selectedMedia.add(draft.mediaData)
                                }
                                if (draft.scheduledLabel in categories) {
                                    selectedCategory = draft.scheduledLabel
                                }
                                mode = CreateMode.VIDEO
                                viewModel.showToast("Draft restored in Studio")
                            },
                            onDelete = { viewModel.deleteDraft(draft.id) },
                        )
                    }
                }
            }
            return
        }

        // 4. Scrollable Studio Stage + Controls
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 108.dp),
        ) {
            // 9:16 Vertical Preview Stage (or Duet Split Screen)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .aspectRatio(if (mode == CreateMode.LIVE) 0.85f else 0.72f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            when {
                                videoEffectName == "Green Screen" && greenScreenStyle == "Sunset Cox's Bazar" ->
                                    listOf(Color(0xFF3A0CA3), Color(0xFFF72585), Color(0xFFFF9E00))
                                videoEffectName == "Green Screen" && greenScreenStyle == "Neon Studio" ->
                                    listOf(Color(0xFF001427), Color(0xFF0066FF), Color(0xFF00E5FF))
                                videoEffectName == "Green Screen" && greenScreenStyle == "Cyber Galaxy" ->
                                    listOf(Color(0xFF09001A), Color(0xFF560BAD), Color(0xFF00E5FF))
                                storyBg == "SUNSET" ->
                                    listOf(Color(0xFF2E0B2D), Color(0xFFFE2C55), Color(0xFFFF884D))
                                storyBg == "CYBER_BLUE" ->
                                    listOf(Color(0xFF001A4D), Color(0xFF0066FF), Color(0xFF00E5FF))
                                else ->
                                    listOf(Color(0xFF070B14), Color(0xFF10192D), Color(0xFF1A0F28))
                            },
                        ),
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = Triple(useCamera, mode, pendingVideoUri != null || selectedMedia.isNotEmpty()),
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "btStudioStage",
                ) { (camOn, curMode, hasMedia) ->
                    when {
                        camOn && hasCameraPermission -> {
                            BanglaTokCameraPreviewBox(
                                lensFacing = lensFacing,
                                flashEnabled = flashEnabled,
                                isRecording = isTimerRecording,
                                recordedSeconds = recordedSeconds,
                                maxSeconds = maxRecordSeconds,
                                activeEffect = videoEffectName,
                                greenScreenLabel = greenScreenStyle,
                                onFlip = {
                                    lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                        CameraSelector.LENS_FACING_FRONT
                                    } else {
                                        CameraSelector.LENS_FACING_BACK
                                    }
                                },
                                onToggleFlash = { flashEnabled = !flashEnabled },
                                onCycleDuration = {
                                    maxRecordSeconds = when (maxRecordSeconds) {
                                        15 -> 30
                                        30 -> 60
                                        else -> 15
                                    }
                                },
                                onToggleRecord = { isTimerRecording = !isTimerRecording },
                                onCaptureSystemVideo = { launchRealCameraVideoRecorder() },
                                onCloseCamera = {
                                    isTimerRecording = false
                                    useCamera = false
                                },
                            )
                        }
                        curMode == CreateMode.DUET && activeDuetPost != null -> {
                            // Authentic Side-by-Side 50/50 Duet Preview
                            Row(modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                ) {
                                    LumoraMediaSurface(
                                        mediaUrl = activeDuetPost!!.videoCoverData.ifBlank {
                                            activeDuetPost!!.mediaUrls.firstOrNull().orEmpty()
                                        },
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(8.dp),
                                    ) {
                                        Text(
                                            text = "@${activeDuetPost!!.authorUsername}",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .fillMaxHeight()
                                        .background(AuroraCyan),
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(Color(0xFF0E1320)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selectedMedia.isNotEmpty() || videoCoverData.isNotBlank()) {
                                        LumoraMediaSurface(
                                            mediaUrl = videoCoverData.ifBlank { selectedMedia.first() },
                                            filterName = selectedFilter.label,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(12.dp)) {
                                            Icon(Icons.Filled.ViewColumn, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(30.dp))
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = if (pendingVideoUri != null) "Your Duet Video Ready" else "Your Side",
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        curMode == CreateMode.LIVE -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = TikTokHotPink,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Filled.LiveTv, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("LIVE BROADCAST", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = liveTitle.ifBlank { "Go LIVE with your followers" },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Real-time CameraX stream · Live viewer chat · Heart reactions",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.72f),
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = { handlePublish() },
                                    colors = ButtonDefaults.buttonColors(containerColor = TikTokHotPink),
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier.testTag("start_live_stage_button"),
                                ) {
                                    Icon(Icons.Filled.VideoCall, contentDescription = null, tint = Color.White)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Go LIVE Now", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        hasMedia -> {
                            Box(modifier = Modifier.fillMaxSize()) {
                                val coverToShow = videoCoverData.ifBlank { selectedMedia.firstOrNull().orEmpty() }
                                if (coverToShow.isNotBlank()) {
                                    LumoraMediaSurface(
                                        mediaUrl = coverToShow,
                                        filterName = selectedFilter.label,
                                        contentDescription = "Video cover preview",
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                if (pendingVideoUri != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = if (coverToShow.isNotBlank()) 0.35f else 0f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Box(
                                                modifier = Modifier
                                                    .size(64.dp)
                                                    .clip(CircleShape)
                                                    .background(TikTokHotPink.copy(alpha = 0.9f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(Icons.Filled.PlayArrow, contentDescription = "Video ready", tint = Color.White, modifier = Modifier.size(34.dp))
                                            }
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                text = "9:16 Video Ready · ${trimRangeSec.start.toInt()}s–${trimRangeSec.endInclusive.toInt()}s",
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            if (curMode == CreateMode.STITCH && activeStitchPost != null) {
                                                Text(
                                                    text = "Stitched with @${activeStitchPost!!.authorUsername}",
                                                    color = AuroraCyan,
                                                    style = MaterialTheme.typography.labelSmall,
                                                )
                                            }
                                        }
                                    }
                                }
                                if (curMode == CreateMode.STORY && storyText.isNotBlank()) {
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .padding(18.dp),
                                    ) {
                                        Text(
                                            text = storyText,
                                            color = Color.White,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                        )
                                    }
                                }
                            }
                        }
                        else -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clickable {
                                        if (curMode == CreateMode.STORY) {
                                            galleryMediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        } else {
                                            galleryVideoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                                        }
                                    }
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(66.dp)
                                        .clip(CircleShape)
                                        .background(TikTokHotPink.copy(alpha = 0.2f))
                                        .border(1.5.dp, TikTokHotPink, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.VideoLibrary,
                                        contentDescription = "Select video",
                                        tint = TikTokHotPink,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = when (curMode) {
                                        CreateMode.STORY -> "Tap to pick a 24h Story photo"
                                        CreateMode.DUET -> "Upload or record your Duet clip"
                                        CreateMode.STITCH -> "Upload or record your Stitch reply"
                                        else -> "Upload 9:16 Video from Gallery"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Or tap Camera below to shoot up to 60s directly",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }

                // Active Effect / Music pill overlay at top of preview
                if (!useCamera && (musicTitle.isNotBlank() || videoEffectName != "None")) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (musicTitle.isNotBlank()) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.68f),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Filled.MusicNote, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(musicTitle, color = Color.White, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                            }
                        }
                        if (videoEffectName != "None") {
                            Surface(
                                color = TikTokHotPink.copy(alpha = 0.82f),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = if (videoEffectName == "Green Screen") "Green Screen · ${greenScreenStyle.ifBlank { "Studio" }}" else videoEffectName,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }

                if (isProcessingMedia) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = AuroraCyan)
                    }
                }

                // Bottom quick media buttons inside stage (Gallery Video, CameraX Record, Cover Picker)
                if (!useCamera && mode != CreateMode.LIVE) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                onClick = {
                                    if (mode == CreateMode.STORY) {
                                        galleryMediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    } else {
                                        galleryVideoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                                    }
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = Color.Black.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.5f)),
                                modifier = Modifier.testTag("create_pick_gallery_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Gallery", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Surface(
                                onClick = {
                                    if (hasCameraPermission) useCamera = true
                                    else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = TikTokHotPink.copy(alpha = 0.88f),
                                modifier = Modifier.testTag("create_open_camera_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Filled.FiberManualRecord, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Camera", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (mode != CreateMode.STORY) {
                            Surface(
                                onClick = {
                                    coverFramePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = Color.Black.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                modifier = Modifier.testTag("create_pick_cover_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Filled.Image, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Cover", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Duet / Stitch Source Video Selector
                if (mode == CreateMode.DUET || mode == CreateMode.STITCH) {
                    val activeCollab = if (mode == CreateMode.DUET) activeDuetPost else activeStitchPost
                    Text(
                        text = if (mode == CreateMode.DUET) "Select Video to Duet With" else "Select Video to Stitch With",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(collabCandidates, key = { it.id }) { cand ->
                            val isSelected = activeCollab?.id == cand.id
                            Surface(
                                onClick = {
                                    if (mode == CreateMode.DUET) activeDuetPost = cand
                                    else activeStitchPost = cand
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) TikTokHotPink.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, if (isSelected) TikTokHotPink else Color.White.copy(alpha = 0.1f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (mode == CreateMode.DUET) Icons.Filled.ViewColumn else Icons.Filled.SwitchVideo,
                                        contentDescription = null,
                                        tint = if (isSelected) TikTokHotPink else AuroraCyan,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "@${cand.authorUsername}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }
                }

                // LIVE Broadcast Setup
                if (mode == CreateMode.LIVE) {
                    OutlinedTextField(
                        value = liveTitle,
                        onValueChange = { liveTitle = it.take(100) },
                        label = { Text("LIVE Stream Title") },
                        placeholder = { Text("Chatting with BanglaTok fam!") },
                        colors = fieldColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Story 24h Composer
                if (mode == CreateMode.STORY) {
                    OutlinedTextField(
                        value = storyText,
                        onValueChange = { storyText = it.take(220) },
                        label = { Text("24h Story Text Overlay") },
                        placeholder = { Text("What's happening right now?") },
                        colors = fieldColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("AURORA" to "Midnight", "CYBER_BLUE" to "Electric Cyan", "SUNSET" to "Hot Pink")) { (key, label) ->
                            val selected = storyBg == key
                            Surface(
                                onClick = { storyBg = key },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) TikTokHotPink else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                }

                // Video Studio Controls (Video / Duet / Stitch)
                if (mode == CreateMode.VIDEO || mode == CreateMode.DUET || mode == CreateMode.STITCH) {
                    // 1. Video Trimming Slider (0s - 60s)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.ContentCut, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Video Trim", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = "${trimRangeSec.start.toInt()}s – ${trimRangeSec.endInclusive.toInt()}s (${(trimRangeSec.endInclusive - trimRangeSec.start).toInt()}s)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AuroraCyan,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            RangeSlider(
                                value = trimRangeSec,
                                onValueChange = { range ->
                                    if (range.endInclusive - range.start >= 3f) trimRangeSec = range
                                },
                                valueRange = 0f..60f,
                                colors = SliderDefaults.colors(
                                    thumbColor = TikTokHotPink,
                                    activeTrackColor = TikTokHotPink,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.2f),
                                ),
                            )
                        }
                    }

                    // 2. Background Music & Sound Effects Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            onClick = { showMusicLibrarySheet = true },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, if (musicTitle.isNotBlank()) AuroraCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("create_music_library_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Filled.MusicNote, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Music Library", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                                    Text(
                                        text = musicTitle.ifBlank { "Add Background Sound" },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    // Sound Effects (SFX) quick chips
                    Text("Sound Effects (SFX)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = ext.secondaryText)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(BanglaTokShowcaseData.soundEffects) { sfx ->
                            val selected = soundEffectName == sfx
                            Surface(
                                onClick = { soundEffectName = sfx },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) AuroraCyan.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f),
                                border = BorderStroke(1.dp, if (selected) AuroraCyan else Color.Transparent),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = if (selected) AuroraCyan else ext.secondaryText, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(sfx, style = MaterialTheme.typography.labelMedium, color = if (selected) AuroraCyan else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }

                    // 3. Video Effects, Filters & Green Screen
                    Text("Video Effects & Green Screen", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = ext.secondaryText)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(BanglaTokShowcaseData.videoEffects) { effect ->
                            val selected = videoEffectName == effect
                            Surface(
                                onClick = {
                                    videoEffectName = effect
                                    if (effect == "Green Screen" && greenScreenStyle.isBlank()) {
                                        greenScreenStyle = BanglaTokShowcaseData.greenScreenBackdrops.first()
                                    }
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) TikTokHotPink.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f),
                                border = BorderStroke(1.dp, if (selected) TikTokHotPink else Color.Transparent),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (effect == "Green Screen") Icons.Filled.Wallpaper else Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (selected) TikTokHotPink else ext.secondaryText,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(effect, style = MaterialTheme.typography.labelMedium, color = if (selected) TikTokHotPink else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }

                    if (videoEffectName == "Green Screen") {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(BanglaTokShowcaseData.greenScreenBackdrops) { bg ->
                                val selected = greenScreenStyle == bg
                                Surface(
                                    onClick = { greenScreenStyle = bg },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) Color(0xFF0066FF).copy(alpha = 0.26f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                    border = BorderStroke(1.dp, if (selected) AuroraCyan else Color.White.copy(alpha = 0.1f)),
                                ) {
                                    Text(
                                        text = bg,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) AuroraCyan else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Color Filters
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LumoraFilterPreset.entries) { preset ->
                            val active = preset == selectedFilter
                            Surface(
                                onClick = { selectedFilter = preset },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) Color(0xFF0066FF).copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                border = BorderStroke(1.dp, if (active) AuroraCyan else Color.Transparent),
                            ) {
                                Text(
                                    text = "Filter: ${preset.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) AuroraCyan else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    // 4. Caption + #Hashtags & @Mentions quick-insert chips
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it.take(1000) },
                        label = { Text("Caption, #Hashtags & @Mentions") },
                        placeholder = { Text("Describe your video, add #BanglaTok #Dhaka or @mention creators…") },
                        minLines = 2,
                        maxLines = 4,
                        colors = fieldColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_caption_input"),
                    )

                    val quickTags = listOf("#BanglaTok", "#Dhaka", "#ForYou", "#ViralBD", "#Music", "#Comedy", "#FoodieBD")
                    val quickMentions = remember(publicProfiles) {
                        (publicProfiles.map { it.username } + BanglaTokShowcaseData.demoCreators.map { it.username })
                            .distinct()
                            .take(6)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(quickTags) { tag ->
                            Surface(
                                onClick = { caption = if (caption.isBlank()) "$tag " else "$caption $tag " },
                                shape = RoundedCornerShape(999.dp),
                                color = TikTokHotPink.copy(alpha = 0.14f),
                            ) {
                                Text(tag, color = TikTokHotPink, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                            }
                        }
                        items(quickMentions) { handle ->
                            Surface(
                                onClick = { caption = if (caption.isBlank()) "@$handle " else "$caption @$handle " },
                                shape = RoundedCornerShape(999.dp),
                                color = AuroraCyan.copy(alpha = 0.14f),
                            ) {
                                Text("@$handle", color = AuroraCyan, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                            }
                        }
                    }

                    // 5. Category Selector (Admin-Managed Categories)
                    Text("Category", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = ext.secondaryText)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            val active = selectedCategory == cat
                            Surface(
                                onClick = { selectedCategory = cat },
                                shape = RoundedCornerShape(999.dp),
                                color = if (active) TikTokHotPink else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }

                    // 6. Privacy & Permissions Controls
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Privacy & Creator Controls", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("PUBLIC" to "Everyone", "FOLLOWERS" to "Friends", "PRIVATE" to "Only Me").forEach { (key, label) ->
                                    val active = visibility == key
                                    Surface(
                                        onClick = { visibility = key },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (active) TikTokHotPink else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }

                            Text("Who can comment", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("EVERYONE" to "Everyone", "FRIENDS" to "Friends", "NO_ONE" to "Off").forEach { (key, label) ->
                                    val active = commentControl == key
                                    Surface(
                                        onClick = { commentControl = key },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (active) AuroraCyan.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                        border = BorderStroke(1.dp, if (active) AuroraCyan else Color.Transparent),
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (active) AuroraCyan else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                        )
                                    }
                                }
                            }

                            StudioToggleRow("Allow Downloads", allowDownload) { allowDownload = it }
                            StudioToggleRow("Allow Duet", allowDuet) { allowDuet = it }
                            StudioToggleRow("Allow Stitch", allowStitch) { allowStitch = it }
                            StudioToggleRow("Hide Like Count", hideLikeCount) { hideLikeCount = it }
                        }
                    }
                }
            }
        }
    }

    // Music Library Modal Bottom Sheet
    if (showMusicLibrarySheet) {
        ModalBottomSheet(
            onDismissRequest = { showMusicLibrarySheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("BanglaTok Music Library", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    if (musicTitle.isNotBlank()) {
                        OutlinedButton(onClick = {
                            musicTitle = ""
                            musicArtist = ""
                            showMusicLibrarySheet = false
                        }) {
                            Text("Remove")
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                BanglaTokShowcaseData.trendingSounds.forEach { (title, artist, usage) ->
                    val active = musicTitle == title
                    Surface(
                        onClick = {
                            musicTitle = title
                            musicArtist = artist
                            showMusicLibrarySheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) TikTokHotPink.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.linearGradient(listOf(TikTokHotPink, AuroraCyan))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("$artist · $usage", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                            }
                            Text(
                                text = if (active) "Selected" else "Use",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (active) TikTokHotPink else AuroraCyan,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StudioToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = TikTokHotPink,
            ),
        )
    }
}

@Composable
private fun DraftCardRow(
    draft: DraftItem,
    onResume: () -> Unit,
    onDelete: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    Surface(
        onClick = onResume,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 66.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF141824)),
                contentAlignment = Alignment.Center,
            ) {
                if (draft.mediaData.isNotBlank()) {
                    LumoraMediaSurface(mediaUrl = draft.mediaData, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(Icons.Filled.Drafts, contentDescription = null, tint = AuroraCyan)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = draft.caption.ifBlank { "Untitled Draft (${draft.postType})" },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = buildString {
                        append(draft.visibility)
                        if (draft.musicTitle.isNotBlank()) append(" · ♫ ${draft.musicTitle}")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.secondaryText,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete draft", tint = TikTokHotPink)
            }
        }
    }
}

@Composable
private fun BanglaTokCameraPreviewBox(
    lensFacing: Int,
    flashEnabled: Boolean,
    isRecording: Boolean,
    recordedSeconds: Int,
    maxSeconds: Int,
    activeEffect: String,
    greenScreenLabel: String,
    onFlip: () -> Unit,
    onToggleFlash: () -> Unit,
    onCycleDuration: () -> Unit,
    onToggleRecord: () -> Unit,
    onCaptureSystemVideo: () -> Unit,
    onCloseCamera: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(lensFacing, flashEnabled) {
        val future = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        val listener = Runnable {
            runCatching {
                val provider = future.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val selector = CameraSelector.Builder().requireLensFacing(lensFacing).build()
                provider.unbindAll()
                val camera = provider.bindToLifecycle(lifecycleOwner, selector, preview)
                if (camera.cameraInfo.hasFlashUnit()) {
                    camera.cameraControl.enableTorch(flashEnabled)
                }
            }
        }
        future.addListener(listener, executor)
        onDispose {
            runCatching { future.get().unbindAll() }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

        // Green Screen / Video Effect frame overlay
        if (activeEffect != "None") {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 3.dp,
                        color = if (activeEffect == "Green Screen") Color(0xFF00E676) else AuroraCyan,
                        shape = RoundedCornerShape(24.dp),
                    ),
            )
        }

        // Top controls bar
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = if (isRecording) TikTokHotPink else Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(999.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Timer, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isRecording) "${recordedSeconds}s / ${maxSeconds}s" else "${maxSeconds}s",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(
                    onClick = onCycleDuration,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f)),
                ) {
                    Text("${maxSeconds}s", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(
                    onClick = onToggleFlash,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f)),
                ) {
                    Icon(
                        imageVector = if (flashEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                        contentDescription = "Toggle flash",
                        tint = if (flashEnabled) Color(0xFFFFD600) else Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(
                    onClick = onFlip,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f)),
                ) {
                    Icon(Icons.Filled.Cameraswitch, contentDescription = "Flip camera", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = onCloseCamera,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f)),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close camera", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Bottom Record Shutter + Native MP4 Record trigger
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 14.dp, start = 14.dp, end = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onCaptureSystemVideo,
                shape = RoundedCornerShape(999.dp),
                color = Color.Black.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, AuroraCyan),
            ) {
                Text(
                    text = "HD Cam",
                    color = AuroraCyan,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .border(3.dp, Color.White, CircleShape)
                    .padding(5.dp)
                    .clip(if (isRecording) RoundedCornerShape(10.dp) else CircleShape)
                    .background(TikTokHotPink)
                    .clickable { onToggleRecord() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.FiberManualRecord,
                    contentDescription = if (isRecording) "Stop recording" else "Start recording",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }

            if (activeEffect == "Green Screen") {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xAA00C853),
                ) {
                    Text(
                        text = greenScreenLabel.take(10),
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            } else {
                Spacer(Modifier.width(64.dp))
            }
        }
    }
}

@Composable
private fun BanglaTokLiveBroadcastOverlay(
    title: String,
    lensFacing: Int,
    onFlipCamera: () -> Unit,
    onEndLive: (durationSec: Int, hearts: Int) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var viewerCount by remember { mutableIntStateOf(12) }
    var heartCount by remember { mutableIntStateOf(24) }
    var micMuted by remember { mutableStateOf(false) }
    var chatInput by remember { mutableStateOf("") }
    val liveChat = remember {
        mutableStateListOf(
            "dhaka_vibes_rafi" to "Assalamu Alaikum! LIVE looks super crisp 🔥",
            "tania_beats" to "Sending hearts from Dhaka! ❤️🇧🇩",
            "sajid_comedy" to "Shoutout BanglaTok fam!! 😂",
        )
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            elapsedSec += 1
            if (elapsedSec % 4 == 0) {
                viewerCount += 1
                heartCount += 3
            }
        }
    }

    DisposableEffect(lensFacing) {
        val future = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        val listener = Runnable {
            runCatching {
                val provider = future.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val selector = CameraSelector.Builder().requireLensFacing(lensFacing).build()
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, selector, preview)
            }
        }
        future.addListener(listener, executor)
        onDispose { runCatching { future.get().unbindAll() } }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent, Color.Black.copy(alpha = 0.78f)),
                    ),
                ),
        )

        // Top LIVE Header
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(color = TikTokHotPink, shape = RoundedCornerShape(999.dp)) {
                    Text(
                        text = "LIVE · ${elapsedSec / 60}:${(elapsedSec % 60).toString().padStart(2, '0')}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
                Surface(color = Color.Black.copy(alpha = 0.6f), shape = RoundedCornerShape(999.dp)) {
                    Text(
                        text = "$viewerCount watching · ❤️ $heartCount",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            Button(
                onClick = { onEndLive(elapsedSec, heartCount) },
                colors = ButtonDefaults.buttonColors(containerColor = TikTokHotPink),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier.height(34.dp),
            ) {
                Text("End", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        // Bottom Live Chat + Controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            liveChat.takeLast(4).forEach { (user, msg) ->
                Surface(
                    color = Color.Black.copy(alpha = 0.52f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = "@$user: $msg",
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = chatInput,
                    onValueChange = { chatInput = it.take(120) },
                    placeholder = { Text("Say something to viewers…", color = Color.White.copy(alpha = 0.6f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AuroraCyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                    ),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = {
                        if (chatInput.isNotBlank()) {
                            liveChat.add("Host" to chatInput.trim())
                            chatInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(AuroraCyan),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send live chat", tint = Color.Black)
                }
                IconButton(
                    onClick = { micMuted = !micMuted },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f)),
                ) {
                    Icon(if (micMuted) Icons.Filled.MicOff else Icons.Filled.Mic, contentDescription = "Mute mic", tint = Color.White)
                }
                IconButton(
                    onClick = onFlipCamera,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f)),
                ) {
                    Icon(Icons.Filled.Cameraswitch, contentDescription = "Flip camera", tint = Color.White)
                }
                IconButton(
                    onClick = { heartCount += 1 },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(TikTokHotPink),
                ) {
                    Icon(Icons.Filled.Favorite, contentDescription = "Send heart", tint = Color.White)
                }
            }
        }
    }
}
