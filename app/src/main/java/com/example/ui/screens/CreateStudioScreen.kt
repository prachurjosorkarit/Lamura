package com.example.ui.screens

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Drafts
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Wallpaper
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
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

private enum class CreateStage {
    CAPTURE,
    POST_DETAILS,
}

private enum class CaptureTab(val label: String, val durationSec: Int = 60) {
    THREE_MIN("3m", 180),
    SIXTY_SEC("60s", 60),
    FIFTEEN_SEC("15s", 15),
    PHOTO("Photo", 0),
    STORY("Story", 0),
    LIVE("LIVE", 0),
    DRAFTS("Drafts", 0),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateStudioScreen(
    viewModel: LumoraViewModel,
    initialMode: CreateMode = CreateMode.VIDEO,
    duetSourcePost: Post? = null,
    stitchSourcePost: Post? = null,
    onClearCollab: () -> Unit = {},
    onClose: () -> Unit = {},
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

    var captureTab by remember(initialMode) {
        mutableStateOf(
            when (initialMode) {
                CreateMode.STORY -> CaptureTab.STORY
                CreateMode.LIVE -> CaptureTab.LIVE
                CreateMode.DRAFTS -> CaptureTab.DRAFTS
                else -> CaptureTab.SIXTY_SEC
            },
        )
    }

    var stage by remember { mutableStateOf(CreateStage.CAPTURE) }
    var activeDuetPost by remember(duetSourcePost) { mutableStateOf(duetSourcePost) }
    var activeStitchPost by remember(stitchSourcePost) { mutableStateOf(stitchSourcePost) }

    // Camera & Recording state
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var flashEnabled by remember { mutableStateOf(false) }
    var speedLabel by remember { mutableStateOf("1x") }
    var timerCountdownSetting by remember { mutableIntStateOf(0) } // 0, 3, 10
    var activeCountdown by remember { mutableIntStateOf(0) }
    var maxRecordSeconds by remember { mutableIntStateOf(60) }
    var isRecording by remember { mutableStateOf(false) }
    var recordedSeconds by remember { mutableIntStateOf(0) }
    var isLiveBroadcasting by remember { mutableStateOf(false) }
    var liveTitle by remember { mutableStateOf("BanglaTok LIVE Hangout") }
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

    // Creative overlays & sheets
    var selectedFilter by remember { mutableStateOf(LumoraFilterPreset.NORMAL) }
    var musicTitle by remember { mutableStateOf("") }
    var musicArtist by remember { mutableStateOf("") }
    var soundEffectName by remember { mutableStateOf("None") }
    var videoEffectName by remember { mutableStateOf("None") }
    var greenScreenStyle by remember { mutableStateOf("") }
    var showMusicLibrarySheet by remember { mutableStateOf(false) }
    var showEffectsTray by remember { mutableStateOf(false) }
    var showFiltersTray by remember { mutableStateOf(false) }
    var showTrimPanel by remember { mutableStateOf(false) }
    var showMoreOptions by remember { mutableStateOf(false) }
    var showLocationInput by remember { mutableStateOf(false) }
    var showPrivacySheet by remember { mutableStateOf(false) }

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
    var storyBg by remember { mutableStateOf("AURORA") }
    var storyAudience by remember { mutableStateOf("PUBLIC") }

    BackHandler(enabled = stage == CreateStage.POST_DETAILS || showEffectsTray || showFiltersTray) {
        when {
            showEffectsTray -> showEffectsTray = false
            showFiltersTray -> showFiltersTray = false
            stage == CreateStage.POST_DETAILS -> stage = CreateStage.CAPTURE
        }
    }

    // Countdown before recording starts
    LaunchedEffect(activeCountdown) {
        if (activeCountdown > 0) {
            delay(1000L)
            activeCountdown -= 1
            if (activeCountdown == 0) {
                isRecording = true
            }
        }
    }

    // Recording timer progress
    LaunchedEffect(isRecording, maxRecordSeconds) {
        if (isRecording) {
            while (isRecording && recordedSeconds < maxRecordSeconds) {
                delay(1000L)
                recordedSeconds += 1
            }
            if (recordedSeconds >= maxRecordSeconds) {
                isRecording = false
                trimRangeSec = 0f..recordedSeconds.toFloat().coerceAtLeast(3f)
                stage = CreateStage.POST_DETAILS
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
        if (granted && captureTab == CaptureTab.LIVE) {
            isLiveBroadcasting = true
        } else if (!granted) {
            viewModel.showToast("Camera permission needed for recording or LIVE")
        }
    }

    // Native system camera MP4 recorder
    val systemVideoCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo(),
    ) { success ->
        val uri = capturedVideoUriTemp
        if (success && uri != null) {
            pendingVideoUri = uri
            selectedMedia.clear()
            trimRangeSec = 0f..30f
            stage = CreateStage.POST_DETAILS
            viewModel.showToast("HD camera video ready to edit & post")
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
        } else if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Zero-permission Android Photo Picker (Video + Image)
    val galleryMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri).orEmpty()
            if (mime.startsWith("video/")) {
                pendingVideoUri = uri
                selectedMedia.clear()
                trimRangeSec = 0f..30f
                if (captureTab == CaptureTab.PHOTO) captureTab = CaptureTab.SIXTY_SEC
                stage = CreateStage.POST_DETAILS
            } else {
                scope.launch {
                    isProcessingMedia = true
                    val encoded = withContext(Dispatchers.IO) {
                        MediaCodecUtil.compressUriToDataUri(context, uri, maxDimension = 1080, quality = 76)
                    }
                    isProcessingMedia = false
                    if (encoded != null) {
                        selectedMedia.clear()
                        selectedMedia.add(encoded)
                        if (videoCoverData.isBlank()) videoCoverData = encoded
                        stage = CreateStage.POST_DETAILS
                    }
                }
            }
        }
    }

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
                    viewModel.showToast("Custom cover frame selected")
                }
            }
        }
    }

    val postingLocked = !platformConfig.postingEnabled && !isAdmin
    val hasRecordedOrSelectedMedia = pendingVideoUri != null || selectedMedia.isNotEmpty() || recordedSeconds > 0
    val canPublish = !isProcessingMedia && (
        captureTab == CaptureTab.LIVE ||
            hasRecordedOrSelectedMedia ||
            caption.isNotBlank()
        )

    fun saveCurrentAsDraft() {
        viewModel.saveDraft(
            postType = if (captureTab == CaptureTab.STORY) "STORY" else "REEL",
            caption = caption,
            location = location,
            musicTitle = musicTitle,
            filterName = selectedFilter.label,
            visibility = visibility,
            scheduledLabel = selectedCategory,
            mediaData = videoCoverData.ifBlank { selectedMedia.firstOrNull().orEmpty() },
        )
    }

    fun handlePublish() {
        if (postingLocked) {
            viewModel.showToast("Uploads are temporarily paused by BanglaTok Admin")
            return
        }
        if (captureTab == CaptureTab.LIVE || mode == CreateMode.LIVE) {
            if (hasCameraPermission) {
                isLiveBroadcasting = true
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
            return
        }
        if (captureTab == CaptureTab.STORY || mode == CreateMode.STORY) {
            viewModel.publishStoryWithProgress(
                mediaType = if (selectedMedia.isNotEmpty()) "PHOTO" else "TEXT",
                mediaData = selectedMedia.firstOrNull().orEmpty(),
                textOverlay = caption.ifBlank { "New Story on BanglaTok" },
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
            postType = if (pendingVideoUri != null || recordedSeconds > 0 || mode == CreateMode.DUET || mode == CreateMode.STITCH) {
                "REEL"
            } else if (selectedMedia.isNotEmpty()) {
                "PHOTO"
            } else {
                "REEL"
            },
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
            greenScreenStyle = if (videoEffectName == "Green Screen") {
                greenScreenStyle.ifBlank { BanglaTokShowcaseData.greenScreenBackdrops.first() }
            } else {
                ""
            },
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

    AnimatedContent(
        targetState = stage,
        transitionSpec = {
            if (targetState == CreateStage.POST_DETAILS) {
                (slideInHorizontally(tween(260)) { it / 3 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(200)) { -it / 4 } + fadeOut(tween(160)))
            } else {
                (slideInHorizontally(tween(240)) { -it / 3 } + fadeIn(tween(200))) togetherWith
                    (slideOutHorizontally(tween(200)) { it / 3 } + fadeOut(tween(160)))
            }
        },
        label = "tiktokCreateStage",
    ) { currentStage ->
        when (currentStage) {
            CreateStage.CAPTURE -> {
                // STEP 1: FULL-SCREEN TIKTOK CAMERA & CREATION CANVAS
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                ) {
                    // 1. Background CameraX Preview or Duet Split / Styled Studio Backdrop
                    if (captureTab != CaptureTab.DRAFTS) {
                        if (mode == CreateMode.DUET && activeDuetPost != null) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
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
                                            .align(Alignment.BottomStart)
                                            .padding(12.dp),
                                    ) {
                                        Text(
                                            text = "Duet @${activeDuetPost!!.authorUsername}",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                    if (hasCameraPermission) {
                                        FullBleedCameraSurface(lensFacing = lensFacing, flashEnabled = flashEnabled)
                                    } else {
                                        StudioAmbientCanvas(videoEffectName, greenScreenStyle, storyBg)
                                    }
                                }
                            }
                        } else if (hasCameraPermission) {
                            FullBleedCameraSurface(lensFacing = lensFacing, flashEnabled = flashEnabled)
                        } else {
                            StudioAmbientCanvas(videoEffectName, greenScreenStyle, storyBg)
                        }

                        // Subtle TikTok top/bottom readability vignette
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color.Black.copy(alpha = 0.56f),
                                        0.22f to Color.Transparent,
                                        0.68f to Color.Transparent,
                                        1f to Color.Black.copy(alpha = 0.86f),
                                    ),
                                ),
                        )
                    }

                    // 2. Top Recording Progress Bar (exact TikTok slim cyan/pink bar at very top)
                    if (recordedSeconds > 0 || isRecording) {
                        val progress by animateFloatAsState(
                            targetValue = (recordedSeconds.toFloat() / maxRecordSeconds.coerceAtLeast(1)).coerceIn(0f, 1f),
                            animationSpec = tween(250),
                            label = "recProgress",
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.25f)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(progress)
                                    .background(Brush.horizontalGradient(listOf(AuroraCyan, TikTokHotPink))),
                            )
                        }
                    }

                    // 3. Top Header Row: Close (✕) · Add Sound Pill · Drafts/Next
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(
                            onClick = {
                                isRecording = false
                                onClose()
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.36f))
                                .testTag("create_close_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close studio",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }

                        // Authentic TikTok Top Center "Add sound" Pill
                        if (captureTab != CaptureTab.DRAFTS && captureTab != CaptureTab.LIVE) {
                            Surface(
                                onClick = { showMusicLibrarySheet = true },
                                shape = RoundedCornerShape(999.dp),
                                color = Color.Black.copy(alpha = 0.50f),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.18f)),
                                modifier = Modifier.testTag("create_add_sound_pill"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MusicNote,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = musicTitle.ifBlank { "Add sound" },
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.width(126.dp),
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        } else if (captureTab == CaptureTab.DRAFTS) {
                            Text(
                                text = "Drafts (${drafts.size})",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        } else {
                            Surface(
                                color = TikTokHotPink,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = "LIVE STUDIO",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                )
                            }
                        }

                        // Right top slot: Next pill if media exists, or subtle HD Cam trigger
                        if (captureTab != CaptureTab.DRAFTS && captureTab != CaptureTab.LIVE) {
                            if (hasRecordedOrSelectedMedia) {
                                Surface(
                                    onClick = {
                                        isRecording = false
                                        stage = CreateStage.POST_DETAILS
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = TikTokHotPink,
                                ) {
                                    Text(
                                        text = "Next",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    )
                                }
                            } else {
                                Surface(
                                    onClick = { launchRealCameraVideoRecorder() },
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.Black.copy(alpha = 0.42f),
                                    border = BorderStroke(0.8.dp, AuroraCyan.copy(alpha = 0.65f)),
                                ) {
                                    Text(
                                        text = "HD Cam",
                                        color = AuroraCyan,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        } else {
                            Spacer(Modifier.size(42.dp))
                        }
                    }

                    // 4. Drafts Tab Full-Screen List View
                    if (captureTab == CaptureTab.DRAFTS) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .padding(top = 66.dp, bottom = 100.dp),
                        ) {
                            if (drafts.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize().padding(32.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Filled.Drafts,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.55f),
                                            modifier = Modifier.size(52.dp),
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            text = "No drafts yet",
                                            color = Color.White,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "Saved videos and unfinished posts will appear here.",
                                            color = Color.White.copy(alpha = 0.62f),
                                            style = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp),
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
                                                captureTab = CaptureTab.SIXTY_SEC
                                                stage = CreateStage.POST_DETAILS
                                                viewModel.showToast("Draft restored")
                                            },
                                            onDelete = { viewModel.deleteDraft(draft.id) },
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // 5. Right Vertical TikTok Camera Tool Rail (Flip, Speed, Filters, Effects, Timer, Flash)
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 12.dp, bottom = 70.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            TikTokCameraRailButton(
                                icon = Icons.Filled.Cameraswitch,
                                label = "Flip",
                                onClick = {
                                    lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                        CameraSelector.LENS_FACING_FRONT
                                    } else {
                                        CameraSelector.LENS_FACING_BACK
                                    }
                                },
                            )
                            TikTokCameraRailButton(
                                icon = Icons.Filled.Speed,
                                label = speedLabel,
                                active = speedLabel != "1x",
                                onClick = {
                                    speedLabel = when (speedLabel) {
                                        "1x" -> "2x"
                                        "2x" -> "0.5x"
                                        else -> "1x"
                                    }
                                },
                            )
                            TikTokCameraRailButton(
                                icon = Icons.Filled.FilterVintage,
                                label = "Filters",
                                active = selectedFilter != LumoraFilterPreset.NORMAL || showFiltersTray,
                                onClick = {
                                    showFiltersTray = !showFiltersTray
                                    showEffectsTray = false
                                },
                            )
                            TikTokCameraRailButton(
                                icon = Icons.Filled.AutoAwesome,
                                label = "Effects",
                                active = videoEffectName != "None" || showEffectsTray,
                                onClick = {
                                    showEffectsTray = !showEffectsTray
                                    showFiltersTray = false
                                },
                            )
                            TikTokCameraRailButton(
                                icon = Icons.Filled.Timer,
                                label = if (timerCountdownSetting == 0) "Timer" else "${timerCountdownSetting}s",
                                active = timerCountdownSetting > 0,
                                onClick = {
                                    timerCountdownSetting = when (timerCountdownSetting) {
                                        0 -> 3
                                        3 -> 10
                                        else -> 0
                                    }
                                    viewModel.showToast(
                                        if (timerCountdownSetting == 0) "Countdown off" else "${timerCountdownSetting}s timer ready",
                                    )
                                },
                            )
                            TikTokCameraRailButton(
                                icon = if (flashEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                                label = "Flash",
                                active = flashEnabled,
                                onClick = { flashEnabled = !flashEnabled },
                            )
                        }

                        // Center camera permission prompt pill (only when camera not yet granted)
                        if (!hasCameraPermission) {
                            Surface(
                                onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                shape = RoundedCornerShape(20.dp),
                                color = Color.Black.copy(alpha = 0.62f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 36.dp),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Videocam,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp),
                                    )
                                    Text(
                                        text = "Enable Camera Preview",
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "Record straight in BanglaTok or tap Upload below",
                                        color = Color.White.copy(alpha = 0.72f),
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }

                        // Countdown Center Overlay (3.. 2.. 1..)
                        if (activeCountdown > 0) {
                            Text(
                                text = "$activeCountdown",
                                color = Color.White,
                                fontSize = 86.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.align(Alignment.Center),
                            )
                        }

                        // Active Filter / Effect pill banner
                        if (videoEffectName != "None" || selectedFilter != LumoraFilterPreset.NORMAL) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.56f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .statusBarsPadding()
                                    .padding(start = 14.dp, top = 72.dp),
                            ) {
                                Text(
                                    text = buildString {
                                        if (selectedFilter != LumoraFilterPreset.NORMAL) append(selectedFilter.label)
                                        if (videoEffectName != "None") {
                                            if (isNotEmpty()) append(" · ")
                                            append(videoEffectName)
                                        }
                                    },
                                    color = AuroraCyan,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }

                    // 6. Bottom TikTok Control Deck (Trays + Shutter/LIVE + Mode Strip)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(bottom = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Optional Inline Filters Tray
                        AnimatedVisibility(
                            visible = showFiltersTray && captureTab != CaptureTab.DRAFTS,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically(),
                        ) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(LumoraFilterPreset.entries) { preset ->
                                    val active = selectedFilter == preset
                                    Surface(
                                        onClick = { selectedFilter = preset },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (active) Color.White else Color.Black.copy(alpha = 0.58f),
                                        border = BorderStroke(1.dp, if (active) Color.White else Color.White.copy(alpha = 0.25f)),
                                    ) {
                                        Text(
                                            text = preset.label,
                                            color = if (active) Color.Black else Color.White,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Optional Inline Effects & Green Screen Tray
                        AnimatedVisibility(
                            visible = showEffectsTray && captureTab != CaptureTab.DRAFTS,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically(),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    items(BanglaTokShowcaseData.videoEffects) { fx ->
                                        val active = videoEffectName == fx
                                        Surface(
                                            onClick = {
                                                videoEffectName = fx
                                                if (fx == "Green Screen" && greenScreenStyle.isBlank()) {
                                                    greenScreenStyle = BanglaTokShowcaseData.greenScreenBackdrops.first()
                                                }
                                            },
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (active) TikTokHotPink else Color.Black.copy(alpha = 0.62f),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                                        ) {
                                            Text(
                                                text = fx,
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                            )
                                        }
                                    }
                                }
                                if (videoEffectName == "Green Screen") {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        items(BanglaTokShowcaseData.greenScreenBackdrops) { bg ->
                                            val active = greenScreenStyle == bg
                                            Surface(
                                                onClick = { greenScreenStyle = bg },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (active) Color(0xFF00C853) else Color.Black.copy(alpha = 0.62f),
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                ) {
                                                    Icon(Icons.Filled.Wallpaper, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                                    Text(bg, color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // LIVE Mode Launch Panel OR Main TikTok Shutter Row
                        if (captureTab == CaptureTab.LIVE) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                OutlinedTextField(
                                    value = liveTitle,
                                    onValueChange = { liveTitle = it.take(80) },
                                    placeholder = { Text("Add a LIVE title…", color = Color.White.copy(alpha = 0.6f)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedContainerColor = Color.Black.copy(alpha = 0.55f),
                                        unfocusedContainerColor = Color.Black.copy(alpha = 0.45f),
                                        focusedBorderColor = TikTokHotPink,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    onClick = { handlePublish() },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = TikTokHotPink, contentColor = Color.White),
                                    modifier = Modifier
                                        .fillMaxWidth(0.7f)
                                        .height(50.dp)
                                        .testTag("create_go_live_button"),
                                ) {
                                    Icon(Icons.Filled.LiveTv, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Go LIVE", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                }
                            }
                        } else if (captureTab != CaptureTab.DRAFTS) {
                            // Recording clock pill when active
                            if (isRecording || recordedSeconds > 0) {
                                Surface(
                                    color = if (isRecording) TikTokHotPink else Color.Black.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier.padding(bottom = 10.dp),
                                ) {
                                    Text(
                                        text = "${recordedSeconds / 60}:${(recordedSeconds % 60).toString().padStart(2, '0')} / ${maxRecordSeconds}s",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            // Iconic TikTok 3-Button Shutter Row: [Effects]  (( REC ))  [Upload]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 28.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                // Left: Effects Square Tile
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            showEffectsTray = !showEffectsTray
                                            showFiltersTray = false
                                        }
                                        .padding(4.dp)
                                        .testTag("create_effects_tile"),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                Brush.linearGradient(listOf(Color(0xFF7B2FF7), TikTokHotPink)),
                                            )
                                            .border(1.5.dp, Color.White, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = "Effects",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Spacer(Modifier.height(5.dp))
                                    Text("Effects", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }

                                // Center: Iconic TikTok Double-Ring Red Shutter
                                TikTokShutterButton(
                                    isRecording = isRecording,
                                    isPhotoMode = captureTab == CaptureTab.PHOTO || captureTab == CaptureTab.STORY,
                                    progress = if (maxRecordSeconds > 0) (recordedSeconds.toFloat() / maxRecordSeconds) else 0f,
                                    onClick = {
                                        if (captureTab == CaptureTab.PHOTO || captureTab == CaptureTab.STORY) {
                                            stage = CreateStage.POST_DETAILS
                                        } else if (isRecording) {
                                            isRecording = false
                                            trimRangeSec = 0f..recordedSeconds.toFloat().coerceAtLeast(3f)
                                            stage = CreateStage.POST_DETAILS
                                        } else {
                                            if (timerCountdownSetting > 0) {
                                                activeCountdown = timerCountdownSetting
                                            } else {
                                                isRecording = true
                                            }
                                        }
                                    },
                                )

                                // Right: Upload Gallery Square Tile (Zero-Permission Photo Picker!)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            galleryMediaPicker.launch(
                                                PickVisualMediaRequest(
                                                    if (captureTab == CaptureTab.PHOTO || captureTab == CaptureTab.STORY) {
                                                        ActivityResultContracts.PickVisualMedia.ImageAndVideo
                                                    } else {
                                                        ActivityResultContracts.PickVisualMedia.ImageAndVideo
                                                    },
                                                ),
                                            )
                                        }
                                        .padding(4.dp)
                                        .testTag("create_upload_tile"),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                Brush.linearGradient(listOf(Color(0xFF1C2333), Color(0xFF0E1320))),
                                            )
                                            .border(1.5.dp, Color.White, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (isProcessingMedia) {
                                            CircularProgressIndicator(
                                                color = Color.White,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.PhotoLibrary,
                                                contentDescription = "Upload from gallery",
                                                tint = Color.White,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(5.dp))
                                    Text("Upload", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        // Bottom TikTok Mode & Duration Strip: 3m · 60s · 15s · Photo · Story · LIVE · Drafts
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(CaptureTab.entries) { tab ->
                                val selected = captureTab == tab
                                Surface(
                                    onClick = {
                                        captureTab = tab
                                        if (tab.durationSec > 0) maxRecordSeconds = tab.durationSec
                                        mode = when (tab) {
                                            CaptureTab.STORY -> CreateMode.STORY
                                            CaptureTab.LIVE -> CreateMode.LIVE
                                            CaptureTab.DRAFTS -> CreateMode.DRAFTS
                                            else -> if (activeDuetPost != null) CreateMode.DUET
                                            else if (activeStitchPost != null) CreateMode.STITCH
                                            else CreateMode.VIDEO
                                        }
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) Color.White.copy(alpha = 0.20f) else Color.Transparent,
                                ) {
                                    val suffix = if (tab == CaptureTab.DRAFTS && drafts.isNotEmpty()) " (${drafts.size})" else ""
                                    Text(
                                        text = "${tab.label}$suffix",
                                        color = if (selected) Color.White else Color.White.copy(alpha = 0.62f),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            CreateStage.POST_DETAILS -> {
                // STEP 2: AUTHENTIC TIKTOK POST COMPOSER SCREEN
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .statusBarsPadding(),
                ) {
                    // Clean Top Bar: ← Back · "Post"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { stage = CreateStage.CAPTURE },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to camera",
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        Text(
                            text = if (captureTab == CaptureTab.STORY) "Post Story" else "Post",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.size(48.dp))
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        if (postingLocked) {
                            Surface(
                                color = TikTokHotPink.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = platformConfig.maintenanceMessage.ifBlank { "Uploads are temporarily paused by BanglaTok Admin." },
                                    color = TikTokHotPink,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }

                        // Top Split Section: Left Caption + #/@ Chips | Right 9:16 Video Cover Card
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(114.dp),
                                ) {
                                    if (caption.isEmpty()) {
                                        Text(
                                            text = "Describe your video, add #hashtags, or @mention creators…",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ext.secondaryText,
                                        )
                                    }
                                    BasicTextField(
                                        value = caption,
                                        onValueChange = { caption = it.take(400) },
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onBackground,
                                        ),
                                        cursorBrush = SolidColor(TikTokHotPink),
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .testTag("create_caption_input"),
                                    )
                                }

                                // Quick # Hashtags & @ Mention buttons (exact TikTok chips)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        onClick = { caption = "$caption #BanglaTok ".trimStart() },
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    ) {
                                        Text(
                                            text = "# Hashtags",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                    Surface(
                                        onClick = { caption = "$caption @".trimStart() },
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    ) {
                                        Text(
                                            text = "@ Mention",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }

                            // Right 9:16 Cover Preview Thumbnail with "Edit cover" overlay
                            Box(
                                modifier = Modifier
                                    .width(98.dp)
                                    .aspectRatio(0.72f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF141824))
                                    .clickable {
                                        coverFramePicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                        )
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                val thumb = videoCoverData.ifBlank { selectedMedia.firstOrNull().orEmpty() }
                                if (thumb.isNotBlank()) {
                                    LumoraMediaSurface(mediaUrl = thumb, modifier = Modifier.fillMaxSize())
                                } else {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = if (pendingVideoUri != null || recordedSeconds > 0) Icons.Filled.Videocam else Icons.Filled.Image,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.78f),
                                            modifier = Modifier.size(28.dp),
                                        )
                                        if (recordedSeconds > 0) {
                                            Text(
                                                text = "${recordedSeconds}s clip",
                                                color = AuroraCyan,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }

                                // Top-right Trim button
                                Surface(
                                    onClick = { showTrimPanel = !showTrimPanel },
                                    color = Color.Black.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCut,
                                        contentDescription = "Trim clip",
                                        tint = if (showTrimPanel) AuroraCyan else Color.White,
                                        modifier = Modifier.padding(4.dp).size(14.dp),
                                    )
                                }

                                // Bottom "Edit cover" bar
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(Color.Black.copy(alpha = 0.62f))
                                        .padding(vertical = 4.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "Edit cover",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }

                        // @Mention Autocomplete Strip
                        val activeMentionToken = remember(caption) {
                            val token = caption.substringAfterLast(' ')
                            if (token.startsWith("@") && token.length >= 1) token.removePrefix("@").lowercase() else null
                        }
                        if (activeMentionToken != null) {
                            val suggestions = remember(activeMentionToken, publicProfiles) {
                                publicProfiles
                                    .filter {
                                        activeMentionToken.isEmpty() ||
                                            it.username.lowercase().contains(activeMentionToken) ||
                                            it.displayName.lowercase().contains(activeMentionToken)
                                    }
                                    .take(6)
                            }
                            if (suggestions.isNotEmpty()) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    items(suggestions, key = { it.userId }) { user ->
                                        Surface(
                                            onClick = {
                                                val prefix = caption.substringBeforeLast("@")
                                                caption = "$prefix@${user.username} "
                                            },
                                            shape = RoundedCornerShape(999.dp),
                                            color = AuroraCyan.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.4f)),
                                        ) {
                                            Text(
                                                text = "@${user.username}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = AuroraCyan,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Collapsible Video Trim Range Slider
                        AnimatedVisibility(visible = showTrimPanel) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text("Trim clip", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${trimRangeSec.start.toInt()}s – ${trimRangeSec.endInclusive.toInt()}s",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TikTokHotPink,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    RangeSlider(
                                        value = trimRangeSec,
                                        onValueChange = { trimRangeSec = it },
                                        valueRange = 0f..maxRecordSeconds.toFloat().coerceAtLeast(30f),
                                        colors = SliderDefaults.colors(
                                            thumbColor = TikTokHotPink,
                                            activeTrackColor = TikTokHotPink,
                                        ),
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

                        // Structured TikTok Settings Rows
                        TikTokPostSettingRow(
                            icon = Icons.Filled.MusicNote,
                            title = "Sound & SFX",
                            value = buildString {
                                append(musicTitle.ifBlank { "Add sound" })
                                if (soundEffectName != "None") append(" · $soundEffectName")
                            },
                            onClick = { showMusicLibrarySheet = true },
                        )

                        TikTokPostSettingRow(
                            icon = Icons.Filled.LocationOn,
                            title = "Location",
                            value = location.ifBlank { "Add location" },
                            onClick = { showLocationInput = !showLocationInput },
                        )

                        AnimatedVisibility(visible = showLocationInput) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedTextField(
                                    value = location,
                                    onValueChange = { location = it.take(60) },
                                    placeholder = { Text("Dhaka, Bangladesh") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf("Dhaka", "Chattogram", "Sylhet", "Cox's Bazar", "Rajshahi")) { city ->
                                        Surface(
                                            onClick = { location = "$city, Bangladesh" },
                                            shape = RoundedCornerShape(999.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        ) {
                                            Text(
                                                text = city,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Category Selector Strip
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            Text(
                                text = "Category",
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.secondaryText,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(categories) { cat ->
                                    val active = selectedCategory == cat
                                    Surface(
                                        onClick = { selectedCategory = cat },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (active) TikTokHotPink else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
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
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

                        TikTokPostSettingRow(
                            icon = if (visibility == "PRIVATE") Icons.Filled.Lock else Icons.Filled.Public,
                            title = "Who can watch this video",
                            value = when (visibility) {
                                "FOLLOWERS" -> "Friends"
                                "PRIVATE" -> "Only you"
                                else -> "Everyone"
                            },
                            onClick = { showPrivacySheet = true },
                        )

                        TikTokPostSettingRow(
                            icon = Icons.Filled.MoreHoriz,
                            title = "More options",
                            value = if (showMoreOptions) "Hide" else "Comments, Duet, Stitch",
                            onClick = { showMoreOptions = !showMoreOptions },
                        )

                        AnimatedVisibility(visible = showMoreOptions) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text("Who can comment", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("EVERYONE" to "Everyone", "FRIENDS" to "Friends", "NO_ONE" to "Off").forEach { (key, label) ->
                                        val active = commentControl == key
                                        Surface(
                                            onClick = { commentControl = key },
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (active) TikTokHotPink else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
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
                                StudioToggleRow("Allow Downloads", allowDownload) { allowDownload = it }
                                StudioToggleRow("Allow Duet", allowDuet) { allowDuet = it }
                                StudioToggleRow("Allow Stitch", allowStitch) { allowStitch = it }
                                StudioToggleRow("Hide Like Count", hideLikeCount) { hideLikeCount = it }
                            }
                        }

                        Spacer(Modifier.height(28.dp))
                    }

                    // Bottom TikTok Split Action Bar: [Drafts]   [Post]
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(
                            onClick = { saveCurrentAsDraft() },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("create_save_draft_button"),
                        ) {
                            Icon(Icons.Filled.Drafts, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Drafts", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { handlePublish() },
                            enabled = canPublish && !postingLocked,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TikTokHotPink,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("create_share_button"),
                        ) {
                            if (isProcessingMedia) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Text("Post", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Privacy Selector Bottom Sheet
    if (showPrivacySheet) {
        ModalBottomSheet(
            onDismissRequest = { showPrivacySheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Who can watch this video", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(4.dp))
                listOf(
                    Triple("PUBLIC", "Everyone", "Visible on For You, Following, and Profile"),
                    Triple("FOLLOWERS", "Friends", "Only mutual followers can watch"),
                    Triple("PRIVATE", "Only you", "Private video visible only on your profile"),
                ).forEach { (key, title, subtitle) ->
                    val selected = visibility == key
                    Surface(
                        onClick = {
                            visibility = key
                            showPrivacySheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) TikTokHotPink.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = ext.secondaryText)
                            }
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = TikTokHotPink)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    // Music Library & Sound Effects Modal Bottom Sheet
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
                    Text("Sounds & SFX", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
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

                Spacer(Modifier.height(8.dp))
                Text("Sound Effects", style = MaterialTheme.typography.labelMedium, color = ext.secondaryText, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BanglaTokShowcaseData.soundEffects) { sfx ->
                        val active = soundEffectName == sfx
                        Surface(
                            onClick = { soundEffectName = sfx },
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) AuroraCyan else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    Icons.Filled.GraphicEq,
                                    contentDescription = null,
                                    tint = if (active) Color.Black else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = sfx,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.Black else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("Trending BanglaTok Sounds", style = MaterialTheme.typography.labelMedium, color = ext.secondaryText, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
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
private fun TikTokCameraRailButton(
    icon: ImageVector,
    label: String,
    active: Boolean = false,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) TikTokHotPink else Color.White,
            modifier = Modifier.size(26.dp),
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = if (active) TikTokHotPink else Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun TikTokShutterButton(
    isRecording: Boolean,
    isPhotoMode: Boolean,
    progress: Float,
    onClick: () -> Unit,
) {
    val innerSize by animateDpAsState(
        targetValue = if (isRecording) 30.dp else 62.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "shutterInnerSize",
    )
    val innerCorner by animateDpAsState(
        targetValue = if (isRecording) 8.dp else 31.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "shutterCorner",
    )
    val outerScale by animateFloatAsState(
        targetValue = if (isRecording) 1.09f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "shutterScale",
    )

    Box(
        modifier = Modifier
            .size((82.dp * outerScale))
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("create_shutter_button"),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 4.5.dp.toPx()
            val inset = strokePx / 2f
            drawCircle(
                color = if (isRecording) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.92f),
                style = Stroke(width = strokePx),
                radius = size.minDimension / 2f - inset,
            )
            if (isRecording && progress > 0f) {
                drawArc(
                    color = TikTokHotPink,
                    startAngle = -90f,
                    sweepAngle = 360f * progress.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
        Box(
            modifier = Modifier
                .size(innerSize)
                .clip(RoundedCornerShape(innerCorner))
                .background(if (isPhotoMode) Color.White else TikTokHotPink),
        )
    }
}

@Composable
private fun TikTokPostSettingRow(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = ext.secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = ext.secondaryText,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun StudioAmbientCanvas(
    videoEffectName: String,
    greenScreenStyle: String,
    storyBg: String,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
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
                        else ->
                            listOf(Color(0xFF090C14), Color(0xFF131929), Color(0xFF1A0E22))
                    },
                ),
            ),
    )
}

@Composable
private fun FullBleedCameraSurface(
    lensFacing: Int,
    flashEnabled: Boolean,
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
        onDispose { runCatching { future.get().unbindAll() } }
    }

    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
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
    Surface(
        onClick = onResume,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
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
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = buildString {
                        append(draft.visibility)
                        if (draft.musicTitle.isNotBlank()) append(" · ♫ ${draft.musicTitle}")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.65f),
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete draft", tint = TikTokHotPink)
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
            "dhaka_vibes_rafi" to "Assalamu Alaikum! LIVE looks super crisp",
            "tania_beats" to "Sending hearts from Dhaka!",
            "sajid_comedy" to "Shoutout BanglaTok fam!!",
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
                        text = "$viewerCount watching · $heartCount likes",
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
