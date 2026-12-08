package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.ChatThread
import com.example.data.model.PublicProfile
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.LumoraHeartRed
import kotlinx.coroutines.delay

private val CallElectricBlue = Color(0xFF0066FF)
private val CallNeonCyan = Color(0xFF00E5FF)
private val CallDeepObsidian = Color(0xFF040711)

/**
 * Floating global Incoming Call Takeover Banner rendered above every screen
 * whenever Firestore signals an active incoming RINGING session.
 */
@Composable
fun IncomingCallBanner(
    chat: ChatThread,
    callerProfile: PublicProfile?,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "incoming_call_ring")
    val ringPulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ring_pulse",
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "glow_alpha",
    )

    val isVideo = chat.activeCallType == "VIDEO"
    val callerName = callerProfile?.displayName?.ifBlank { callerProfile.username }
        ?: chat.title.ifBlank { "BanglaTok Caller" }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xF5070B18), Color(0xF50D1733), Color(0xF5070D1D)),
                ),
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    listOf(
                        CallElectricBlue.copy(alpha = glowAlpha),
                        CallNeonCyan.copy(alpha = glowAlpha),
                    ),
                ),
                shape = RoundedCornerShape(26.dp),
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("incoming_call_banner"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.scale(ringPulse)) {
                StoryRingAvatar(
                    avatarData = callerProfile?.avatarData.orEmpty(),
                    fallbackInitial = callerName,
                    size = 48.dp,
                    ringState = StoryRingState.LIVE,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = callerName,
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (callerProfile?.verified == true) {
                        Spacer(Modifier.width(4.dp))
                        VerifiedBadge(size = 14.dp, onDarkMedia = true)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (isVideo) "Incoming Video Call · BanglaTok" else "Incoming Audio Call · BanglaTok",
                    color = CallNeonCyan,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            // Decline
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(LumoraHeartRed)
                    .testTag("incoming_call_decline")
                    .clickable(onClick = onDecline),
                contentAlignment = Alignment.Center,
            ) {
                LumoraDualToneIcon(
                    type = LumoraIconType.END_CALL,
                    contentDescription = "Decline call",
                    size = 22.dp,
                    selected = true,
                    activeTint = Color.White,
                )
            }
            Spacer(Modifier.width(10.dp))
            // Accept
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .scale(ringPulse)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(LumoraGreen, Color(0xFF00C980))))
                    .testTag("incoming_call_accept")
                    .clickable(onClick = onAccept),
                contentAlignment = Alignment.Center,
            ) {
                LumoraDualToneIcon(
                    type = if (isVideo) LumoraIconType.VIDEO_CALL else LumoraIconType.AUDIO_CALL,
                    contentDescription = "Accept call",
                    size = 22.dp,
                    selected = true,
                    activeTint = Color.White,
                )
            }
        }
    }
}

/**
 * Full-screen Audio & Video Call experience with real CameraX local preview,
 * live Firestore ringing/connected status, mic/speaker/camera controls, and duration timer.
 */
@Composable
fun LumoraFullCallOverlay(
    chat: ChatThread,
    callType: String,
    currentUserId: String,
    peerProfile: PublicProfile?,
    onSwitchCallType: (String) -> Unit,
    onEndCall: (durationSec: Int) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isVideo = callType == "VIDEO"

    var elapsedSeconds by remember(chat.id, chat.activeCallId) { mutableIntStateOf(0) }
    var micMuted by remember { mutableStateOf(false) }
    var speakerOn by remember(isVideo) { mutableStateOf(isVideo) }
    var cameraEnabled by remember(isVideo) { mutableStateOf(isVideo) }
    var useFrontCamera by remember { mutableStateOf(true) }

    BackHandler { onEndCall(elapsedSeconds) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED,
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        hasCameraPermission = grants[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        hasAudioPermission = grants[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    }

    LaunchedEffect(isVideo) {
        val needed = buildList {
            if (!hasAudioPermission) add(Manifest.permission.RECORD_AUDIO)
            if (isVideo && !hasCameraPermission) add(Manifest.permission.CAMERA)
        }
        if (needed.isNotEmpty()) {
            permissionLauncher.launch(needed.toTypedArray())
        }
    }

    // Configure speakerphone routing cleanly
    DisposableEffect(speakerOn) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        runCatching {
            audioManager?.mode = AudioManager.MODE_IN_COMMUNICATION
            audioManager?.isSpeakerphoneOn = speakerOn
        }
        onDispose {
            runCatching {
                audioManager?.mode = AudioManager.MODE_NORMAL
                audioManager?.isSpeakerphoneOn = false
            }
        }
    }

    // Live call duration timer
    val isConnected = chat.activeCallStatus == "CONNECTED"
    LaunchedEffect(chat.id, chat.activeCallId, isConnected) {
        while (true) {
            delay(1000)
            elapsedSeconds++
        }
    }

    val peerName = peerProfile?.displayName?.ifBlank { peerProfile.username }
        ?: chat.title.ifBlank { "BanglaTok Call" }
    val timeLabel = remember(elapsedSeconds) {
        val m = elapsedSeconds / 60
        val s = elapsedSeconds % 60
        "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
    }
    val statusText = when {
        chat.activeCallStatus == "CONNECTED" -> "Connected · $timeLabel"
        chat.activeCallHostId == currentUserId -> "Ringing… · $timeLabel"
        else -> "Connecting… · $timeLabel"
    }

    val infinite = rememberInfiniteTransition(label = "call_rings")
    val wave1 by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.65f,
        animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "wave1",
    )
    val wave1Alpha by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "wave1_alpha",
    )
    val wave2 by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "wave2",
    )
    val wave2Alpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "wave2_alpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(CallDeepObsidian, Color(0xFF0A1432), Color(0xFF050814)),
                ),
            )
            .testTag("lumora_full_call_overlay"),
    ) {
        // Real CameraX Video Feed when Video Call + camera active + permission granted
        if (isVideo && cameraEnabled && hasCameraPermission) {
            CallCameraPreviewSurface(
                useFrontCamera = useFrontCamera,
                lifecycleOwner = lifecycleOwner,
                modifier = Modifier.fillMaxSize(),
            )
            // Subtle dark vignette for crisp HUD contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.62f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.72f),
                            ),
                        ),
                    ),
            )
        } else {
            // Audio Call / Camera-Off Futuristic Concentric Pulse Stage
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(164.dp)
                        .scale(wave1)
                        .alpha(wave1Alpha)
                        .border(2.dp, CallNeonCyan, CircleShape),
                )
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .scale(wave2)
                        .alpha(wave2Alpha)
                        .border(2.5.dp, CallElectricBlue, CircleShape),
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    StoryRingAvatar(
                        avatarData = peerProfile?.avatarData.orEmpty(),
                        fallbackInitial = peerName,
                        size = 114.dp,
                        ringState = StoryRingState.LIVE,
                    )
                    Spacer(Modifier.height(18.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = peerName,
                            color = Color.White,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        if (peerProfile?.verified == true) {
                            Spacer(Modifier.width(6.dp))
                            VerifiedBadge(size = 18.dp)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = statusText,
                        color = CallNeonCyan,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (isVideo && !hasCameraPermission) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = CallElectricBlue.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.clickable {
                                permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
                            },
                        ) {
                            Text(
                                text = "Tap to allow Camera for Video Call",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }
        }

        // Top Call Status HUD
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.52f),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.border(1.dp, CallNeonCyan.copy(alpha = 0.35f), RoundedCornerShape(999.dp)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isConnected) LumoraGreen else CallNeonCyan),
                    )
                    Text(
                        text = if (isVideo) "LUMORA VIDEO · $timeLabel" else "LUMORA AUDIO · $timeLabel",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp,
                    )
                }
            }

            if (isVideo && cameraEnabled && hasCameraPermission) {
                // Floating Peer Mini Identity Card on Video Mode
                Surface(
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StoryRingAvatar(
                            avatarData = peerProfile?.avatarData.orEmpty(),
                            fallbackInitial = peerName,
                            size = 28.dp,
                            ringState = StoryRingState.LIVE,
                        )
                        Column {
                            Text(
                                text = peerName,
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (isConnected) "Live" else "Ringing…",
                                color = CallNeonCyan,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }
            }
        }

        // Bottom Translucent Glass Call Action Dock
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (isVideo && cameraEnabled && hasCameraPermission) {
                Text(
                    text = statusText,
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color(0xD80A1022))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(30.dp))
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Mic Mute
                CallControlOrb(
                    label = if (micMuted) "Unmute" else "Mute",
                    active = micMuted,
                    testTag = "call_toggle_mute",
                    onClick = { micMuted = !micMuted },
                ) {
                    if (micMuted) {
                        Icon(Icons.Filled.MicOff, contentDescription = "Unmute microphone", tint = Color.White, modifier = Modifier.size(22.dp))
                    } else {
                        LumoraDualToneIcon(
                            type = LumoraIconType.MIC,
                            contentDescription = "Mute microphone",
                            size = 22.dp,
                            selected = true,
                            activeTint = Color.White,
                        )
                    }
                }

                // Speakerphone
                CallControlOrb(
                    label = if (speakerOn) "Speaker" else "Earpiece",
                    active = speakerOn,
                    testTag = "call_toggle_speaker",
                    onClick = { speakerOn = !speakerOn },
                ) {
                    Icon(
                        imageVector = Icons.Filled.VolumeUp,
                        contentDescription = "Toggle speaker",
                        tint = if (speakerOn) CallNeonCyan else Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }

                // Video On/Off or Upgrade to Video
                CallControlOrb(
                    label = if (isVideo) (if (cameraEnabled) "Cam On" else "Cam Off") else "Video",
                    active = isVideo && cameraEnabled,
                    testTag = "call_toggle_video",
                    onClick = {
                        if (!isVideo) {
                            cameraEnabled = true
                            onSwitchCallType("VIDEO")
                        } else {
                            cameraEnabled = !cameraEnabled
                        }
                    },
                ) {
                    if (isVideo && !cameraEnabled) {
                        Icon(Icons.Filled.VideocamOff, contentDescription = "Turn camera on", tint = Color.White, modifier = Modifier.size(22.dp))
                    } else {
                        LumoraDualToneIcon(
                            type = LumoraIconType.VIDEO_CALL,
                            contentDescription = "Toggle video",
                            size = 22.dp,
                            selected = isVideo && cameraEnabled,
                            activeTint = CallNeonCyan,
                            inactiveTint = Color.White,
                        )
                    }
                }

                // Flip Camera (visible in Video mode)
                if (isVideo && cameraEnabled) {
                    CallControlOrb(
                        label = "Flip",
                        active = false,
                        testTag = "call_flip_camera",
                        onClick = { useFrontCamera = !useFrontCamera },
                    ) {
                        Icon(Icons.Filled.Cameraswitch, contentDescription = "Flip camera", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }

                // End Call
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(LumoraHeartRed)
                            .testTag("call_end_button")
                            .clickable { onEndCall(elapsedSeconds) },
                        contentAlignment = Alignment.Center,
                    ) {
                        LumoraDualToneIcon(
                            type = LumoraIconType.END_CALL,
                            contentDescription = "End call",
                            size = 24.dp,
                            selected = true,
                            activeTint = Color.White,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("End", color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun CallControlOrb(
    label: String,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(if (active) CallElectricBlue.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.14f))
                .border(
                    width = 1.dp,
                    color = if (active) CallNeonCyan.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.14f),
                    shape = CircleShape,
                )
                .testTag(testTag)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun CallCameraPreviewSurface(
    useFrontCamera: Boolean,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(useFrontCamera, lifecycleOwner) {
        val future = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        var boundProvider: ProcessCameraProvider? = null
        future.addListener(
            {
                runCatching {
                    val provider = future.get()
                    boundProvider = provider
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val selector = if (useFrontCamera) {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    }
                    provider.unbindAll()
                    provider.bindToLifecycle(lifecycleOwner, selector, preview)
                }
            },
            executor,
        )
        onDispose {
            runCatching { boundProvider?.unbindAll() }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier,
    )
}
