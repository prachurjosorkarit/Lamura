package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallMissed
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.MessengerCall
import com.example.data.model.MessengerUser
import com.example.ui.components.MessengerAvatar
import com.example.ui.components.formatCallDuration
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.LocalMessengerColors
import com.example.ui.theme.LocalMessengerStrings
import com.example.ui.theme.MessengerActiveGreen
import com.example.ui.theme.MessengerBlue
import com.example.ui.theme.MessengerCoral
import com.example.ui.theme.MessengerPink
import com.example.ui.theme.MessengerViolet
import com.example.ui.theme.TabularTimeStyle
import com.example.ui.theme.rememberMessengerHaptic
import com.example.viewmodel.MessengerViewModel
import kotlinx.coroutines.delay

/**
 * Full Messenger Calls Tab: Quick-dial active contacts + full Audio/Video Call history with 1-tap callback.
 */
@Composable
fun MessengerCallsTabScreen(
    viewModel: MessengerViewModel,
    onOpenMenu: () -> Unit,
) {
    val calls by viewModel.calls.collectAsState()
    val users by viewModel.users.collectAsState()
    val ext = LocalMessengerColors.current
    val strings = LocalMessengerStrings.current
    val haptic = rememberMessengerHaptic()
    val otherUsers = remember(users, viewModel.currentUid) {
        users.filter { (it.uid.ifBlank { it.id }) != viewModel.currentUid }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        // iOS-style Messenger Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = ext.searchPillBg,
                modifier = Modifier.size(40.dp),
            ) {
                IconButton(onClick = onOpenMenu, modifier = Modifier.testTag("calls_menu_btn")) {
                    Icon(Icons.Rounded.Menu, contentDescription = "Menu")
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = strings.calls,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (otherUsers.isNotEmpty()) {
                item {
                    Text(
                        text = if (strings.isBangla) "দ্রুত কল করুন" else "Start a Call",
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.secondaryText,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(otherUsers, key = { it.uid.ifBlank { it.id } }) { peer ->
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, ext.hairlineBorder),
                                modifier = Modifier.width(134.dp),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    MessengerAvatar(
                                        name = peer.displayName,
                                        avatarData = peer.avatarData,
                                        size = 54.dp,
                                        isOnline = peer.activeStatus,
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = peer.displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MessengerBlue.copy(alpha = 0.16f),
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clickable {
                                                    haptic.tap()
                                                    viewModel.startCallWithUser(peer, "AUDIO")
                                                },
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Rounded.Call, contentDescription = "Audio call", tint = MessengerBlue, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = MessengerViolet.copy(alpha = 0.18f),
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clickable {
                                                    haptic.tap()
                                                    viewModel.startCallWithUser(peer, "VIDEO")
                                                },
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Rounded.Videocam, contentDescription = "Video call", tint = MessengerViolet, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = if (strings.isBangla) "সাম্প্রতিক কল" else "Recent",
                    style = MaterialTheme.typography.labelLarge,
                    color = ext.secondaryText,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            if (calls.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.hairlineBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = MessengerBlue, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (strings.isBangla) "এখনও কোনো কল হিস্ট্রি নেই" else "No recent calls yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (strings.isBangla) "যেকোনো বন্ধুকে অডিও বা ভিডিও কল দিন।" else "Tap audio or video on any friend or chat to call instantly.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryText,
                            )
                        }
                    }
                }
            } else {
                items(calls, key = { it.id }) { call ->
                    val isOutgoing = call.callerUid == viewModel.currentUid
                    val peerUid = if (isOutgoing) call.calleeUid else call.callerUid
                    val peerName = if (isOutgoing) call.calleeName else call.callerName
                    val peerAvatar = if (isOutgoing) call.calleeAvatar else call.callerAvatar
                    val peerUser = users.firstOrNull { (it.uid.ifBlank { it.id }) == peerUid }
                        ?: MessengerUser(id = peerUid, uid = peerUid, displayName = peerName, avatarData = peerAvatar)
                    val isMissed = call.status == "MISSED" || call.status == "DECLINED"

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.hairlineBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MessengerAvatar(name = peerName, avatarData = peerAvatar, size = 48.dp, isOnline = peerUser.activeStatus)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = peerName.ifBlank { "Messenger User" },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMissed) MessengerCoral else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    val dirIcon = when {
                                        isMissed -> Icons.AutoMirrored.Rounded.CallMissed
                                        isOutgoing -> Icons.AutoMirrored.Rounded.CallMade
                                        else -> Icons.AutoMirrored.Rounded.CallReceived
                                    }
                                    Icon(
                                        imageVector = dirIcon,
                                        contentDescription = null,
                                        tint = if (isMissed) MessengerCoral else MessengerActiveGreen,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    val statusLabel = when {
                                        isMissed -> if (strings.isBangla) "মিসড" else "Missed"
                                        isOutgoing -> if (strings.isBangla) "আউটগোয়িং" else "Outgoing"
                                        else -> if (strings.isBangla) "ইনকামিং" else "Incoming"
                                    }
                                    val durPart = if (call.durationSec > 0) " · ${formatCallDuration(call.durationSec)}" else ""
                                    Text(
                                        text = "$statusLabel$durPart · ${formatRelativeTime(call.createdAt)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.secondaryText,
                                    )
                                }
                            }
                            IconButton(
                                onClick = { haptic.tap(); viewModel.startCallWithUser(peerUser, "AUDIO", call.chatId) },
                                modifier = Modifier.size(44.dp),
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = "Audio call back", tint = MessengerBlue)
                            }
                            IconButton(
                                onClick = { haptic.tap(); viewModel.startCallWithUser(peerUser, "VIDEO", call.chatId) },
                                modifier = Modifier.size(44.dp),
                            ) {
                                Icon(Icons.Rounded.Videocam, contentDescription = "Video call back", tint = MessengerViolet)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full-screen iOS-glass Incoming Call Ringing Overlay.
 */
@Composable
fun IncomingCallOverlay(
    call: MessengerCall,
    onAnswer: () -> Unit,
    onDecline: () -> Unit,
) {
    val haptic = rememberMessengerHaptic()
    val pulse = rememberInfiniteTransition(label = "incomingPulse")
    val ringScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ringScale",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0B1530), Color(0xFF070810), Color(0xFF1A0A26))),
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(28.dp),
    ) {
        Column(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = if (call.callType == "VIDEO") "Incoming PS Messenger Video Call" else "Incoming PS Messenger Audio Call",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFFA7B4D4),
            )
            Spacer(Modifier.height(34.dp))
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(138.dp)
                        .scale(ringScale)
                        .clip(CircleShape)
                        .background(MessengerBlue.copy(alpha = 0.22f)),
                )
                MessengerAvatar(name = call.callerName, avatarData = call.callerAvatar, size = 112.dp)
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = call.callerName.ifBlank { "Messenger User" },
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Ringing...",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF8AA2D6),
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = MessengerCoral,
                    modifier = Modifier
                        .size(68.dp)
                        .clickable { haptic.heavy(); onDecline() }
                        .testTag("incoming_call_decline"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.CallEnd, contentDescription = "Decline", tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Decline", color = Color.White, style = MaterialTheme.typography.labelMedium)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = MessengerActiveGreen,
                    modifier = Modifier
                        .size(68.dp)
                        .clickable { haptic.confirm(); onAnswer() }
                        .testTag("incoming_call_answer"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (call.callType == "VIDEO") Icons.Rounded.Videocam else Icons.Rounded.Call,
                            contentDescription = "Accept",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Accept", color = Color.White, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

/**
 * Full-Screen Live Audio & Video Call Screen with Real CameraX Preview, AudioManager Speakerphone,
 * Mute, Camera Flip, Reaction Bursts, and Live Timer.
 */
@Composable
fun ActiveMessengerCallScreen(
    call: MessengerCall,
    currentUid: String,
    onEndCall: (Int) -> Unit,
) {
    val context = LocalContext.current
    val haptic = rememberMessengerHaptic()
    val isVideoCall = call.callType == "VIDEO"
    val isCaller = call.callerUid == currentUid
    val peerName = if (isCaller) call.calleeName else call.callerName
    val peerAvatar = if (isCaller) call.calleeAvatar else call.callerAvatar

    var isMuted by remember { mutableStateOf(false) }
    var isSpeakerOn by remember { mutableStateOf(isVideoCall) }
    var isCameraEnabled by remember { mutableStateOf(isVideoCall) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var floatingEmoji by remember { mutableStateOf<String?>(null) }

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var hasMicPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED,
        )
    }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { res ->
        hasCameraPerm = res[Manifest.permission.CAMERA] ?: hasCameraPerm
        hasMicPerm = res[Manifest.permission.RECORD_AUDIO] ?: hasMicPerm
    }

    LaunchedEffect(Unit) {
        val needed = buildList {
            if (!hasMicPerm) add(Manifest.permission.RECORD_AUDIO)
            if (isVideoCall && !hasCameraPerm) add(Manifest.permission.CAMERA)
        }
        if (needed.isNotEmpty()) {
            permLauncher.launch(needed.toTypedArray())
        }
    }

    // Speakerphone via Android AudioManager
    DisposableEffect(isSpeakerOn) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        runCatching {
            am?.mode = AudioManager.MODE_IN_COMMUNICATION
            @Suppress("DEPRECATION")
            am?.isSpeakerphoneOn = isSpeakerOn
        }
        onDispose {
            runCatching {
                @Suppress("DEPRECATION")
                am?.isSpeakerphoneOn = false
                am?.mode = AudioManager.MODE_NORMAL
            }
        }
    }

    // Live timer
    LaunchedEffect(call.id, call.status) {
        while (true) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    LaunchedEffect(floatingEmoji) {
        if (floatingEmoji != null) {
            delay(1200)
            floatingEmoji = null
        }
    }

    BackHandler { onEndCall(elapsedSeconds) }

    val pulse = rememberInfiniteTransition(label = "activeCallPulse")
    val waveScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "waveScale",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0B142C), Color(0xFF06080F), Color(0xFF150B24))),
            ),
    ) {
        // Real CameraX live preview when Video Call + camera enabled + permission granted
        if (isVideoCall && isCameraEnabled && hasCameraPerm) {
            LiveCameraPreviewSurface(
                useFrontCamera = useFrontCamera,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent, Color.Black.copy(alpha = 0.72f)),
                        ),
                    ),
            )
        } else {
            // Audio Call / Camera Off pulsing glass aura
            Column(
                modifier = Modifier.align(Alignment.Center).padding(bottom = 80.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(164.dp)
                            .scale(waveScale)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(listOf(MessengerBlue.copy(alpha = 0.30f), Color.Transparent)),
                            ),
                    )
                    MessengerAvatar(name = peerName, avatarData = peerAvatar, size = 118.dp, isOnline = true)
                }
                Spacer(Modifier.height(22.dp))
                Text(
                    text = peerName.ifBlank { "Messenger User" },
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (call.status == "RINGING" && elapsedSeconds < 3) {
                        "Calling..."
                    } else {
                        "${if (isVideoCall) "Video" else "Audio"} · ${formatCallDuration(elapsedSeconds)}"
                    },
                    style = TabularTimeStyle,
                    fontSize = 14.sp,
                    color = Color(0xFFB4C3E4),
                )
            }
        }

        // Top Call Status Bar
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(MessengerActiveGreen))
                    Text(
                        text = "${peerName.ifBlank { "Call" }} · ${formatCallDuration(elapsedSeconds)}",
                        style = TabularTimeStyle,
                        color = Color.White,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            if (isVideoCall && isCameraEnabled) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.42f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                ) {
                    IconButton(onClick = { haptic.tap(); useFrontCamera = !useFrontCamera }) {
                        Icon(Icons.Rounded.Cameraswitch, contentDescription = "Switch camera", tint = Color.White)
                    }
                }
            }
        }

        if (floatingEmoji != null) {
            Text(
                text = floatingEmoji.orEmpty(),
                fontSize = 68.sp,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        // Bottom Liquid Glass Call Controls Dock
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Quick In-Call Reaction Strip
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("❤️", "😂", "🔥", "👍", "👏").forEach { em ->
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .size(42.dp)
                            .clickable { haptic.tap(); floatingEmoji = em },
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text(em, fontSize = 18.sp) }
                    }
                }
            }

            // Frosted iOS Liquid Glass Control Pill
            Surface(
                shape = RoundedCornerShape(34.dp),
                color = Color(0xCC141826),
                border = BorderStroke(1.1.dp, Color.White.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CallControlCircle(
                        icon = if (isCameraEnabled) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                        label = "Video",
                        active = isCameraEnabled,
                        onClick = {
                            haptic.tap()
                            if (!hasCameraPerm) {
                                permLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                            } else {
                                isCameraEnabled = !isCameraEnabled
                            }
                        },
                    )
                    CallControlCircle(
                        icon = if (isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        label = if (isMuted) "Unmute" else "Mute",
                        active = !isMuted,
                        onClick = { haptic.tap(); isMuted = !isMuted },
                    )
                    CallControlCircle(
                        icon = if (isSpeakerOn) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        label = "Speaker",
                        active = isSpeakerOn,
                        onClick = { haptic.tap(); isSpeakerOn = !isSpeakerOn },
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = MessengerCoral,
                            modifier = Modifier
                                .size(56.dp)
                                .clickable { haptic.heavy(); onEndCall(elapsedSeconds) }
                                .testTag("active_call_end_btn"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.CallEnd, contentDescription = "End call", tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("End", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun CallControlCircle(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = CircleShape,
            color = if (active) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f),
            border = BorderStroke(0.9.dp, Color.White.copy(alpha = if (active) 0.35f else 0.14f)),
            modifier = Modifier
                .size(54.dp)
                .clickable(onClick = onClick),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = Color.White.copy(alpha = 0.82f), fontSize = 11.sp)
    }
}

@Composable
private fun LiveCameraPreviewSurface(
    useFrontCamera: Boolean,
    modifier: Modifier = Modifier,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
        },
        update = { previewView ->
            val cameraProviderFuture = ProcessCameraProvider.getInstance(previewView.context)
            cameraProviderFuture.addListener(
                {
                    runCatching {
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }
                        val selector = if (useFrontCamera) {
                            CameraSelector.DEFAULT_FRONT_CAMERA
                        } else {
                            CameraSelector.DEFAULT_BACK_CAMERA
                        }
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
                    }
                },
                ContextCompat.getMainExecutor(previewView.context),
            )
        },
    )
}
