package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.util.BanglaTokBackgroundSyncWorker
import com.example.util.BanglaTokNotificationHelper
import com.example.util.NetworkConnectivityObserver
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.CloudSqlVideoRepository
import com.example.data.LumoraCommunityRepository
import com.example.data.LumoraRepository
import com.example.data.ThemeMode
import com.example.data.ThemePreferences
import com.example.data.authStateFlow
import com.example.data.model.Post
import com.example.data.model.StoryItem
import com.example.data.model.UiState
import com.example.data.signOutLumora
import com.example.ui.components.BanglaTokBannerLogo
import com.example.ui.components.BanglaTokInlineLoader
import com.example.ui.components.BanglaTokUpdateAvailableSheet
import com.example.ui.components.IncomingCallBanner
import com.example.ui.components.LumoraBottomNavBar
import com.example.ui.components.LumoraDualToneIcon
import com.example.ui.components.LumoraFullCallOverlay
import com.example.ui.components.LumoraIconType
import com.example.ui.components.LumoraLogoMark
import com.example.ui.components.LumoraPrimaryBrandLogo
import com.example.ui.components.LumoraTab
import com.example.ui.screens.AdminCenterScreen
import com.example.ui.screens.BanglaTokHomeScreen
import com.example.ui.screens.BanglaTokVideoDetailScreen
import com.example.ui.screens.ChannelsAndCommunitiesScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.CreateMode
import com.example.ui.screens.CreateStudioScreen
import com.example.ui.screens.CreatorDashboardScreen
import com.example.ui.screens.DirectMessagesScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.LumoraAuthScreen
import com.example.ui.screens.LumoraOnboardingScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StoryViewerScreen
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraTheme
import com.example.ui.theme.TikTokHotPink
import com.example.viewmodel.LumoraViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private object LumoraRoutes {
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val CREATE = "create"
    const val INBOX = "inbox"
    const val PROFILE = "profile"
    const val VIDEO_DETAIL = "video/{postId}"
    const val USER_PROFILE = "profile/{userId}"
    const val CHAT = "chat/{chatId}"
    const val NOTIFICATIONS = "notifications"
    const val CHANNELS = "channels"
    const val DASHBOARD = "dashboard"
    const val SETTINGS = "settings"
    const val ADMIN = "admin"

    fun videoDetail(postId: String) = "video/$postId"
    fun userProfile(userId: String) = "profile/$userId"
    fun chat(chatId: String) = "chat/$chatId"
}

class MainActivity : ComponentActivity() {

    private var deepLinkUriState by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        deepLinkUriState = intent?.data

        setContent {
            val appContext = applicationContext
            val themePrefs = remember(appContext) { ThemePreferences(appContext) }
            val themeMode by themePrefs.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.DARK)

            LumoraTheme(themeMode = themeMode) {
                BanglaTokRootApp(
                    themePrefs = themePrefs,
                    pendingDeepLink = deepLinkUriState,
                    onConsumeDeepLink = { deepLinkUriState = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        deepLinkUriState = intent.data
    }
}

@Composable
private fun BanglaTokRootApp(
    themePrefs: ThemePreferences,
    pendingDeepLink: Uri?,
    onConsumeDeepLink: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    // Strict Online-Only Policy: block the entire app whenever internet connectivity is unavailable
    val observedOnline by remember(context) { NetworkConnectivityObserver.observeOnlineState(context) }
        .collectAsStateWithLifecycle(initialValue = NetworkConnectivityObserver.isCurrentlyOnline(context))
    var manualOnlineOverride by remember { mutableStateOf<Boolean?>(null) }
    val isOnline = manualOnlineOverride ?: observedOnline
    LaunchedEffect(observedOnline) {
        manualOnlineOverride = null
    }

    if (!isOnline) {
        BanglaTokOfflineScreen(
            onRetry = {
                manualOnlineOverride = NetworkConnectivityObserver.isCurrentlyOnline(context)
            },
        )
        return
    }

    val authUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    if (authUser == null) {
        LumoraAuthScreen(
            themePrefs = themePrefs,
            onAuthSuccess = {},
        )
        return
    }

    val uid = authUser!!.uid
    val emailOrName = authUser?.email ?: authUser?.displayName ?: uid.take(8)
    val loginStamp = remember(uid) {
        val device = "${Build.MANUFACTURER} ${Build.MODEL}".trim().replaceFirstChar { it.uppercase() }
        val fmt = SimpleDateFormat("MMM dd, HH:mm", Locale.US).format(Date())
        "$device · $fmt"
    }
    LaunchedEffect(uid) {
        themePrefs.recordAccount(emailOrName)
        themePrefs.recordLoginSession(loginStamp)
    }

    key(uid) {
        val appContext = context.applicationContext
        val viewModel: LumoraViewModel = viewModel(
            key = uid,
            factory = viewModelFactory {
                initializer {
                    val db = FirebaseFirestore.getInstance(
                        appContext.getString(R.string.firestore_database_id),
                    )
                    val repo = LumoraRepository(db)
                    val communityRepo = LumoraCommunityRepository(db)
                    val videoRepo = CloudSqlVideoRepository(appContext, db)
                    LumoraViewModel(repo, communityRepo, videoRepo, uid)
                }
            },
        )

        val ownProfileState by viewModel.ownProfileState.collectAsStateWithLifecycle()
        val publicProfiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
        val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
        val onboardedUids by themePrefs.onboardedUids.collectAsStateWithLifecycle(initialValue = null)

        // Instant zero-wait launch for returning users + sync login history to Firestore
        LaunchedEffect(ownProfileState) {
            if (ownProfileState is UiState.Success && (ownProfileState as UiState.Success).data != null) {
                themePrefs.markOnboarded(uid)
                viewModel.recordLoginHistoryEntry(loginStamp)
            }
        }

        when (val state = ownProfileState) {
            is UiState.Loading -> {
                if (onboardedUids?.contains(uid) == true) {
                    BanglaTokMainShell(
                        viewModel = viewModel,
                        themePrefs = themePrefs,
                        pendingDeepLink = pendingDeepLink,
                        onConsumeDeepLink = onConsumeDeepLink,
                        onSignOut = { signOutLumora(credentialManager, scope) },
                    )
                } else {
                    BanglaTokSplashLoading()
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    LumoraLogoMark(size = 64.dp)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Couldn't load your BanglaTok profile",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalLumoraColors.current.secondaryText,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = {
                            val fallback = viewModel.currentProfileOrFallback()
                            viewModel.saveProfile(
                                username = fallback.username,
                                displayName = fallback.displayName,
                                pronouns = "",
                                bio = "",
                                category = "",
                                websiteUrl = "",
                                avatarData = fallback.avatarData,
                                accountType = "CREATOR",
                                privateAccount = false,
                                isNewProfile = true,
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TikTokHotPink),
                    ) {
                        Text("Create BanglaTok Profile", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { signOutLumora(credentialManager, scope) }) {
                        Text("Sign Out")
                    }
                }
            }

            is UiState.Success -> {
                val profile = state.data
                if (profile == null) {
                    LumoraOnboardingScreen(
                        existingUsernames = publicProfiles.map { it.username },
                        isSaving = isBusy,
                        onCompleteOnboarding = { username, displayName, pronouns, bio, category, websiteUrl, avatarData, accountType, privateAccount ->
                            viewModel.saveProfile(
                                username = username,
                                displayName = displayName,
                                pronouns = pronouns,
                                bio = bio,
                                category = category,
                                websiteUrl = websiteUrl,
                                avatarData = avatarData,
                                accountType = accountType,
                                privateAccount = privateAccount,
                                isNewProfile = true,
                            )
                        },
                    )
                } else {
                    BanglaTokMainShell(
                        viewModel = viewModel,
                        themePrefs = themePrefs,
                        pendingDeepLink = pendingDeepLink,
                        onConsumeDeepLink = onConsumeDeepLink,
                        onSignOut = { signOutLumora(credentialManager, scope) },
                    )
                }
            }
        }
    }
}

@Composable
private fun BanglaTokOfflineScreen(
    onRetry: () -> Unit,
) {
    var checking by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val infinite = rememberInfiniteTransition(label = "offline_pulse")
    val ringScale by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "offline_ring_scale",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 32.dp)
            .testTag("offline_blocker_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier.size(118.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = CircleShape,
                    color = TikTokHotPink.copy(alpha = 0.12f),
                    border = BorderStroke(1.2.dp, TikTokHotPink.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .size(110.dp)
                        .scale(ringScale),
                ) {}
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(78.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.WifiOff,
                            contentDescription = "No internet connection",
                            tint = TikTokHotPink,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                }
            }

            Text(
                text = "No Internet Connection",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "BanglaTok requires an active internet connection. Connect to Wi-Fi or mobile data to watch videos, chat, and receive updates.",
                style = MaterialTheme.typography.bodyMedium,
                color = LocalLumoraColors.current.secondaryText,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(6.dp))

            Button(
                onClick = {
                    if (!checking) {
                        checking = true
                        scope.launch {
                            delay(550L)
                            onRetry()
                            checking = false
                        }
                    }
                },
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TikTokHotPink,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .height(50.dp)
                    .fillMaxWidth(0.72f)
                    .testTag("offline_retry_button"),
            ) {
                if (checking) {
                    BanglaTokInlineLoader(dotSize = 7.dp, travelWidth = 24.dp)
                } else {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Try Again", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LumoraLogoMark(size = 34.dp, animated = true, glowing = true)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "BanglaTok · Online Only",
                style = MaterialTheme.typography.labelSmall,
                color = LocalLumoraColors.current.secondaryText,
            )
        }
    }
}

@Composable
private fun BanglaTokSplashLoading() {
    val infinite = rememberInfiniteTransition(label = "bt_splash_anim")
    val orbit by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2100, easing = LinearEasing), RepeatMode.Restart),
        label = "splash_orbit",
    )
    val breath by infinite.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(tween(1250, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "splash_breath",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07070D)),
        contentAlignment = Alignment.Center,
    ) {
        // Soft atmospheric Neon Purple + Electric Blue + Cyan ambient lighting
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFA855F7).copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(size.width * 0.24f, size.height * 0.26f),
                    radius = size.width * 0.74f,
                ),
                radius = size.width * 0.74f,
                center = Offset(size.width * 0.24f, size.height * 0.26f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF3987FF).copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.78f, size.height * 0.72f),
                    radius = size.width * 0.74f,
                ),
                radius = size.width * 0.74f,
                center = Offset(size.width * 0.78f, size.height * 0.72f),
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(156.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 2.6.dp.toPx()
                    val inset = strokeW * 2.4f
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(Color.Transparent, Color(0xFFA855F7), Color.White.copy(alpha = 0.92f), Color.Transparent),
                        ),
                        startAngle = orbit,
                        sweepAngle = 126f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round),
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(Color.Transparent, Color(0xFF3987FF), Color(0xFF25F4EE), Color.Transparent),
                        ),
                        startAngle = orbit + 180f,
                        sweepAngle = 126f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round),
                    )
                }
                LumoraPrimaryBrandLogo(
                    size = 104.dp,
                    onDarkSurface = true,
                    animated = true,
                    glowing = true,
                    modifier = Modifier.scale(breath),
                )
            }
            Spacer(Modifier.height(14.dp))
            BanglaTokBannerLogo(height = 42.dp, onDarkSurface = true)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "তোমার ভিডিও, তোমার গল্প।",
                fontFamily = com.example.ui.theme.NotoSansBengaliFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFB4BCD6),
            )
            Spacer(Modifier.height(22.dp))
            BanglaTokInlineLoader(dotSize = 9.dp, travelWidth = 36.dp)
        }

        Surface(
            color = Color(0x66151726),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.12f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 30.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "BanglaTok",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 1.6.sp,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "By Prachurjo",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFC084FC),
                    letterSpacing = 1.3.sp,
                )
            }
        }
    }
}

@Composable
private fun BanglaTokMainShell(
    viewModel: LumoraViewModel,
    themePrefs: ThemePreferences,
    pendingDeepLink: Uri?,
    onConsumeDeepLink: () -> Unit,
    onSignOut: () -> Unit,
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val ownProfileState by viewModel.ownProfileState.collectAsStateWithLifecycle()
    val privateSettings by viewModel.privateSettings.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdminState.collectAsStateWithLifecycle()
    val incomingCallChat by viewModel.incomingCallChat.collectAsStateWithLifecycle()
    val activeCallChatId by viewModel.activeCallChatId.collectAsStateWithLifecycle()
    val activeCallType by viewModel.activeCallType.collectAsStateWithLifecycle()
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val publicProfiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val platformConfig by viewModel.platformConfig.collectAsStateWithLifecycle()
    val autoCheckUpdates by themePrefs.autoCheckUpdates.collectAsStateWithLifecycle(initialValue = true)
    val backgroundAlertsEnabled by themePrefs.backgroundAlertsEnabled.collectAsStateWithLifecycle(initialValue = true)
    var updateSheetDismissedCode by remember { mutableIntStateOf(-1) }

    val ownProfile = (ownProfileState as? UiState.Success)?.data ?: viewModel.currentProfileOrFallback()
    val unreadNotifCount = notifications.count { !it.read }
    val hasUnreadNotifs = unreadNotifCount > 0

    // Ensure Android Notification Channels + ask POST_NOTIFICATIONS once on Android 13+
    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { /* Permission state handled gracefully by BanglaTokNotificationHelper */ }

    LaunchedEffect(Unit) {
        BanglaTokNotificationHelper.ensureChannels(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !BanglaTokNotificationHelper.hasNotificationPermission(context)
        ) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Schedule / Cancel Battery-Friendly 15-Minute WorkManager Background Notification Sync
    LaunchedEffect(backgroundAlertsEnabled, viewModel.currentUserId) {
        if (backgroundAlertsEnabled) {
            BanglaTokBackgroundSyncWorker.schedulePeriodicSync(context)
        } else {
            BanglaTokBackgroundSyncWorker.cancelPeriodicSync(context)
        }
    }

    // Real-Time Online / Offline Presence Lifecycle Observer + 45s Foreground Heartbeat + Background Check on Exit
    DisposableEffect(lifecycleOwner, backgroundAlertsEnabled) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START, Lifecycle.Event.ON_RESUME -> viewModel.setUserPresence(true)
                Lifecycle.Event.ON_STOP -> {
                    viewModel.setUserPresence(false)
                    if (backgroundAlertsEnabled) {
                        BanglaTokBackgroundSyncWorker.triggerImmediateSync(context)
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        viewModel.setUserPresence(true)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.setUserPresence(false)
        }
    }

    LaunchedEffect(privateSettings?.activityStatusEnabled) {
        while (true) {
            viewModel.setUserPresence(true)
            delay(45_000L)
        }
    }

    // Real-Time Phone Notification Bridge for ALL Social Activity (Likes, Comments, Follows, Mentions, Reposts, Messages)
    val seenNotifIds = remember { mutableSetOf<String>() }
    var notifBaselineReady by remember { mutableStateOf(false) }
    LaunchedEffect(notifications, privateSettings) {
        if (!notifBaselineReady) {
            seenNotifIds.addAll(notifications.mapNotNull { it.id.takeIf(String::isNotBlank) })
            notifBaselineReady = true
            return@LaunchedEffect
        }
        notifications
            .filter { it.id.isNotBlank() && it.id !in seenNotifIds && !it.read && it.actorId != viewModel.currentUserId }
            .take(5)
            .forEach { fresh ->
                seenNotifIds.add(fresh.id)
                BanglaTokNotificationHelper.showActivityNotification(
                    context = context,
                    notif = fresh,
                    settings = privateSettings,
                )
            }
    }

    // Real-Time Message Delivery Acknowledgment (Sent -> Delivered) + Direct Phone Message Notifications
    val lastKnownChatMsgIds = remember { mutableMapOf<String, String>() }
    var chatsBaselineReady by remember { mutableStateOf(false) }
    LaunchedEffect(chats, privateSettings, publicProfiles) {
        // Always acknowledge delivery for incoming messages so senders immediately see double-tick Delivered
        chats.forEach { chat ->
            if (chat.lastMessageSenderId.isNotBlank() &&
                chat.lastMessageSenderId != viewModel.currentUserId &&
                viewModel.currentUserId !in chat.deliveredToUids
            ) {
                viewModel.markChatDelivered(chat)
            }
        }
        if (!chatsBaselineReady) {
            chats.forEach { chat ->
                if (chat.lastMessageId.isNotBlank()) {
                    lastKnownChatMsgIds[chat.id] = chat.lastMessageId
                }
            }
            chatsBaselineReady = true
            return@LaunchedEffect
        }
        val activeRoute = navController.currentBackStackEntry?.destination?.route.orEmpty()
        chats.forEach { chat ->
            val prevMsgId = lastKnownChatMsgIds[chat.id]
            val currMsgId = chat.lastMessageId
            if (currMsgId.isNotBlank() && currMsgId != prevMsgId) {
                lastKnownChatMsgIds[chat.id] = currMsgId
                val isMuted = viewModel.currentUserId in chat.mutedByUids
                val isFromOther = chat.lastMessageSenderId.isNotBlank() && chat.lastMessageSenderId != viewModel.currentUserId
                val isOpenRightNow = activeRoute.startsWith("chat/") &&
                    navController.currentBackStackEntry?.arguments?.getString("chatId") == chat.id
                if (isFromOther && !isMuted && !isOpenRightNow) {
                    val senderProfile = publicProfiles.firstOrNull { it.userId == chat.lastMessageSenderId }
                    val senderName = senderProfile?.displayName?.ifBlank { "@${senderProfile.username}" }
                        ?: chat.title.ifBlank { "BanglaTok Friend" }
                    BanglaTokNotificationHelper.showDirectMessageNotification(
                        context = context,
                        chatId = chat.id,
                        senderName = senderName,
                        preview = chat.lastMessageText,
                        settings = privateSettings,
                    )
                }
            }
        }
    }

    // Incoming Call Phone Notification
    var lastNotifiedCallId by remember { mutableStateOf("") }
    LaunchedEffect(incomingCallChat, activeCallChatId, publicProfiles, privateSettings) {
        val callChat = incomingCallChat ?: return@LaunchedEffect
        if (activeCallChatId == null && callChat.activeCallId.isNotBlank() && callChat.activeCallId != lastNotifiedCallId) {
            lastNotifiedCallId = callChat.activeCallId
            val caller = publicProfiles.firstOrNull { it.userId == callChat.activeCallHostId }
            val callerName = caller?.displayName?.ifBlank { "@${caller.username}" } ?: callChat.title
            BanglaTokNotificationHelper.showIncomingCallNotification(
                context = context,
                chatId = callChat.id,
                callerName = callerName,
                isVideo = callChat.activeCallType == "VIDEO",
                settings = privateSettings,
            )
        }
    }

    // Account Suspension Guard (Admins are never locked out)
    if (ownProfile.suspended && !isAdmin) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            LumoraDualToneIcon(
                type = LumoraIconType.ADMIN_SHIELD,
                contentDescription = "Account Suspended",
                size = 56.dp,
                selected = true,
                activeTint = TikTokHotPink,
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Account Suspended",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = ownProfile.suspendedReason.ifBlank {
                    "Your BanglaTok account has been temporarily restricted by an administrator."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(containerColor = TikTokHotPink),
                modifier = Modifier.fillMaxWidth(0.7f),
            ) {
                Text("Sign Out", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    var pendingDiscoverQuery by remember { mutableStateOf("") }
    var pendingCreateMode by remember { mutableStateOf(CreateMode.VIDEO) }
    var pendingDuetPost by remember { mutableStateOf<Post?>(null) }
    var pendingStitchPost by remember { mutableStateOf<Post?>(null) }
    var activeStories by remember { mutableStateOf<List<StoryItem>?>(null) }
    var activeStoryStartIndex by remember { mutableIntStateOf(0) }

    val savedCloudSqlUrl by themePrefs.cloudSqlApiUrl.collectAsStateWithLifecycle(initialValue = "")

    LaunchedEffect(savedCloudSqlUrl) {
        viewModel.updateCloudSqlEndpoint(savedCloudSqlUrl)
    }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    // Handle deep links
    LaunchedEffect(pendingDeepLink) {
        val uri = pendingDeepLink ?: return@LaunchedEffect
        val segments = uri.pathSegments.orEmpty()
        val host = uri.host.orEmpty()
        when {
            host == "video" || segments.firstOrNull() == "video" -> {
                val vid = segments.lastOrNull().orEmpty()
                if (vid.isNotBlank()) navController.navigate(LumoraRoutes.videoDetail(vid))
            }
            host == "channels" || segments.firstOrNull() == "channels" -> {
                navController.navigate(LumoraRoutes.CHANNELS)
            }
            host == "u" || segments.firstOrNull() == "u" -> {
                val handle = segments.lastOrNull().orEmpty()
                if (handle.isNotBlank()) {
                    pendingDiscoverQuery = handle
                    navController.navigate(LumoraRoutes.DISCOVER)
                }
            }
        }
        onConsumeDeepLink()
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: LumoraRoutes.HOME

    val currentTab = when (currentRoute) {
        LumoraRoutes.HOME -> LumoraTab.HOME
        LumoraRoutes.DISCOVER -> LumoraTab.DISCOVER
        LumoraRoutes.CREATE -> LumoraTab.CREATE
        LumoraRoutes.INBOX -> LumoraTab.INBOX
        LumoraRoutes.PROFILE -> LumoraTab.PROFILE
        else -> null
    }

    fun navigateTopTab(tab: LumoraTab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openUserProfile(userId: String) {
        if (userId.isBlank() || userId == viewModel.currentUserId) {
            navigateTopTab(LumoraTab.PROFILE)
        } else {
            navController.navigate(LumoraRoutes.userProfile(userId))
        }
    }

    fun startDuet(post: Post) {
        pendingDuetPost = post
        pendingStitchPost = null
        pendingCreateMode = CreateMode.DUET
        navigateTopTab(LumoraTab.CREATE)
    }

    fun startStitch(post: Post) {
        pendingStitchPost = post
        pendingDuetPost = null
        pendingCreateMode = CreateMode.STITCH
        navigateTopTab(LumoraTab.CREATE)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useLeftNavRail = maxWidth >= 720.dp

        Row(modifier = Modifier.fillMaxSize()) {
            // Adaptive Expanded Layout: Left NavigationRail for Tablets/Foldables/Desktop
            if (useLeftNavRail && currentTab != null && activeStories == null) {
                NavigationRail(
                    containerColor = Color(0xFF0A0A0D),
                    contentColor = Color.White,
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding(),
                    header = {
                        LumoraLogoMark(size = 38.dp, modifier = Modifier.padding(vertical = 12.dp))
                    },
                ) {
                    LumoraTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        val iconType = when (tab) {
                            LumoraTab.HOME -> LumoraIconType.HOME
                            LumoraTab.DISCOVER -> LumoraIconType.EXPLORE
                            LumoraTab.CREATE -> LumoraIconType.PLUS
                            LumoraTab.INBOX -> LumoraIconType.MESSAGES
                            LumoraTab.PROFILE -> LumoraIconType.PROFILE
                        }
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                if (tab == LumoraTab.CREATE) {
                                    pendingDuetPost = null
                                    pendingStitchPost = null
                                    pendingCreateMode = CreateMode.VIDEO
                                }
                                navigateTopTab(tab)
                            },
                            icon = {
                                LumoraDualToneIcon(
                                    type = iconType,
                                    contentDescription = tab.label,
                                    size = 24.dp,
                                    selected = selected,
                                    activeTint = if (tab == LumoraTab.CREATE) TikTokHotPink else AuroraCyan,
                                    tint = Color.White.copy(alpha = 0.65f),
                                )
                            },
                            label = {
                                Text(
                                    text = if (tab == LumoraTab.INBOX && unreadNotifCount > 0) "${tab.label} ($unreadNotifCount)" else tab.label,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Scaffold(
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .navigationBarsPadding()
                                .padding(bottom = if (currentTab != null && !useLeftNavRail) 94.dp else 16.dp),
                        )
                    },
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = LumoraRoutes.HOME,
                        enterTransition = {
                            fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                                slideInHorizontally(animationSpec = tween(260, easing = FastOutSlowInEasing)) { it / 12 } +
                                scaleIn(initialScale = 0.98f, animationSpec = tween(240))
                        },
                        exitTransition = {
                            fadeOut(animationSpec = tween(170, easing = FastOutSlowInEasing)) +
                                slideOutHorizontally(animationSpec = tween(200, easing = FastOutSlowInEasing)) { -it / 16 }
                        },
                        popEnterTransition = {
                            fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing)) +
                                slideInHorizontally(animationSpec = tween(240, easing = FastOutSlowInEasing)) { -it / 12 }
                        },
                        popExitTransition = {
                            fadeOut(animationSpec = tween(170, easing = FastOutSlowInEasing)) +
                                slideOutHorizontally(animationSpec = tween(220, easing = FastOutSlowInEasing)) { it / 10 }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        composable(LumoraRoutes.HOME) {
                            BanglaTokHomeScreen(
                                viewModel = viewModel,
                                themePrefs = themePrefs,
                                onOpenDiscover = { query ->
                                    pendingDiscoverQuery = query
                                    navigateTopTab(LumoraTab.DISCOVER)
                                },
                                onOpenProfile = { uid -> openUserProfile(uid) },
                                onOpenCreateVideo = {
                                    pendingDuetPost = null
                                    pendingStitchPost = null
                                    pendingCreateMode = CreateMode.VIDEO
                                    navigateTopTab(LumoraTab.CREATE)
                                },
                                onOpenLive = {
                                    pendingDuetPost = null
                                    pendingStitchPost = null
                                    pendingCreateMode = CreateMode.LIVE
                                    navigateTopTab(LumoraTab.CREATE)
                                },
                                onStartDuet = { post -> startDuet(post) },
                                onStartStitch = { post -> startStitch(post) },
                                onOpenChat = { chatId -> navController.navigate(LumoraRoutes.chat(chatId)) },
                            )
                        }

                        composable(LumoraRoutes.DISCOVER) {
                            ExploreScreen(
                                viewModel = viewModel,
                                initialQuery = pendingDiscoverQuery,
                                onOpenProfile = { uid -> openUserProfile(uid) },
                                onOpenVideo = { postId -> navController.navigate(LumoraRoutes.videoDetail(postId)) },
                                onOpenChannelsHub = { navController.navigate(LumoraRoutes.CHANNELS) },
                            )
                        }

                        composable(LumoraRoutes.CREATE) {
                            CreateStudioScreen(
                                viewModel = viewModel,
                                initialMode = pendingCreateMode,
                                duetSourcePost = pendingDuetPost,
                                stitchSourcePost = pendingStitchPost,
                                onClearCollab = {
                                    pendingDuetPost = null
                                    pendingStitchPost = null
                                },
                                onClose = {
                                    pendingCreateMode = CreateMode.VIDEO
                                    navigateTopTab(LumoraTab.HOME)
                                },
                                onPublished = {
                                    pendingCreateMode = CreateMode.VIDEO
                                    navigateTopTab(LumoraTab.HOME)
                                },
                            )
                        }

                        composable(LumoraRoutes.INBOX) {
                            DirectMessagesScreen(
                                viewModel = viewModel,
                                onBack = null,
                                onOpenChat = { chatId -> navController.navigate(LumoraRoutes.chat(chatId)) },
                                onOpenNotifications = { navController.navigate(LumoraRoutes.NOTIFICATIONS) },
                                onOpenCreateStory = {
                                    pendingCreateMode = CreateMode.STORY
                                    navigateTopTab(LumoraTab.CREATE)
                                },
                                onOpenStoryViewer = { stories, idx ->
                                    activeStories = stories
                                    activeStoryStartIndex = idx
                                },
                                onOpenProfile = { uid -> openUserProfile(uid) },
                            )
                        }

                        composable(LumoraRoutes.PROFILE) {
                            ProfileScreen(
                                viewModel = viewModel,
                                targetUserId = null,
                                themePrefs = themePrefs,
                                onBack = null,
                                onOpenProfile = { uid -> openUserProfile(uid) },
                                onOpenChat = { chatId -> navController.navigate(LumoraRoutes.chat(chatId)) },
                                onOpenCreate = {
                                    pendingCreateMode = CreateMode.VIDEO
                                    navigateTopTab(LumoraTab.CREATE)
                                },
                                onOpenVideo = { postId -> navController.navigate(LumoraRoutes.videoDetail(postId)) },
                                onOpenStories = { stories, idx ->
                                    activeStories = stories
                                    activeStoryStartIndex = idx
                                },
                                onOpenSettings = { navController.navigate(LumoraRoutes.SETTINGS) },
                                onOpenDashboard = { navController.navigate(LumoraRoutes.DASHBOARD) },
                                onOpenChannels = { navController.navigate(LumoraRoutes.CHANNELS) },
                                onSwitchAccount = onSignOut,
                            )
                        }

                        composable(
                            route = LumoraRoutes.VIDEO_DETAIL,
                            arguments = listOf(navArgument("postId") { type = NavType.StringType }),
                        ) { entry ->
                            val postId = entry.arguments?.getString("postId").orEmpty()
                            BanglaTokVideoDetailScreen(
                                postId = postId,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOpenProfile = { uid -> openUserProfile(uid) },
                                onOpenVideo = { nextId -> navController.navigate(LumoraRoutes.videoDetail(nextId)) },
                                onStartDuet = { post -> startDuet(post) },
                                onStartStitch = { post -> startStitch(post) },
                            )
                        }

                        composable(
                            route = LumoraRoutes.USER_PROFILE,
                            arguments = listOf(navArgument("userId") { type = NavType.StringType }),
                        ) { entry ->
                            val targetId = entry.arguments?.getString("userId")
                            ProfileScreen(
                                viewModel = viewModel,
                                targetUserId = targetId,
                                themePrefs = themePrefs,
                                onBack = { navController.popBackStack() },
                                onOpenProfile = { uid -> openUserProfile(uid) },
                                onOpenChat = { chatId -> navController.navigate(LumoraRoutes.chat(chatId)) },
                                onOpenCreate = {
                                    pendingCreateMode = CreateMode.VIDEO
                                    navigateTopTab(LumoraTab.CREATE)
                                },
                                onOpenVideo = { postId -> navController.navigate(LumoraRoutes.videoDetail(postId)) },
                                onOpenStories = { stories, idx ->
                                    activeStories = stories
                                    activeStoryStartIndex = idx
                                },
                                onOpenSettings = { navController.navigate(LumoraRoutes.SETTINGS) },
                                onOpenDashboard = { navController.navigate(LumoraRoutes.DASHBOARD) },
                                onOpenChannels = { navController.navigate(LumoraRoutes.CHANNELS) },
                                onSwitchAccount = onSignOut,
                            )
                        }

                        composable(
                            route = LumoraRoutes.CHAT,
                            arguments = listOf(navArgument("chatId") { type = NavType.StringType }),
                        ) { entry ->
                            val chatId = entry.arguments?.getString("chatId").orEmpty()
                            ChatDetailScreen(
                                chatId = chatId,
                                viewModel = viewModel,
                                onBack = {
                                    viewModel.selectChat(null)
                                    navController.popBackStack()
                                },
                                onOpenProfile = { uid -> openUserProfile(uid) },
                            )
                        }

                        composable(LumoraRoutes.NOTIFICATIONS) {
                            NotificationsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOpenProfile = { uid -> openUserProfile(uid) },
                            )
                        }

                        composable(LumoraRoutes.CHANNELS) {
                            ChannelsAndCommunitiesScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOpenProfile = { uid -> openUserProfile(uid) },
                            )
                        }

                        composable(LumoraRoutes.DASHBOARD) {
                            CreatorDashboardScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOpenCreate = {
                                    pendingCreateMode = CreateMode.VIDEO
                                    navigateTopTab(LumoraTab.CREATE)
                                },
                            )
                        }

                        composable(LumoraRoutes.SETTINGS) {
                            SettingsScreen(
                                viewModel = viewModel,
                                themePrefs = themePrefs,
                                onBack = { navController.popBackStack() },
                                onOpenAdmin = { navController.navigate(LumoraRoutes.ADMIN) },
                                onOpenDashboard = { navController.navigate(LumoraRoutes.DASHBOARD) },
                                onOpenChannels = { navController.navigate(LumoraRoutes.CHANNELS) },
                                onSignOut = onSignOut,
                            )
                        }

                        composable(LumoraRoutes.ADMIN) {
                            AdminCenterScreen(
                                viewModel = viewModel,
                                themePrefs = themePrefs,
                                onBack = { navController.popBackStack() },
                                onOpenProfile = { uid -> openUserProfile(uid) },
                            )
                        }
                    }
                }

                // Authentic iOS-style floating white navigation pill on handheld widths (hidden on full-screen Create camera)
                androidx.compose.animation.AnimatedVisibility(
                    visible = !useLeftNavRail && currentTab != null && currentTab != LumoraTab.CREATE && activeStories == null,
                    enter = fadeIn(tween(200)) + slideInVertically(tween(240)) { it / 2 },
                    exit = fadeOut(tween(150)) + slideOutVertically(tween(180)) { it / 2 },
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    if (currentTab != null) {
                        LumoraBottomNavBar(
                            currentTab = currentTab,
                            userAvatar = ownProfile.avatarData,
                            userInitial = ownProfile.displayName.ifBlank { ownProfile.username },
                            hasUnreadBadge = hasUnreadNotifs,
                            unreadCount = unreadNotifCount,
                            onSelectTab = { tab ->
                                if (tab == LumoraTab.CREATE) {
                                    pendingDuetPost = null
                                    pendingStitchPost = null
                                    pendingCreateMode = CreateMode.VIDEO
                                }
                                navigateTopTab(tab)
                            },
                        )
                    }
                }
            }
        }

        // Fullscreen Story Viewer Overlay
        activeStories?.let { stories ->
            StoryViewerScreen(
                stories = stories,
                initialIndex = activeStoryStartIndex,
                viewModel = viewModel,
                onClose = { activeStories = null },
            )
        }

        // Global Floating Incoming Call Takeover Banner
        val profileById = remember(publicProfiles) { publicProfiles.associateBy { it.userId } }
        androidx.compose.animation.AnimatedVisibility(
            visible = incomingCallChat != null && activeCallChatId == null,
            enter = fadeIn(tween(200)) + slideInVertically(tween(260)) { -it },
            exit = fadeOut(tween(180)) + slideOutVertically(tween(200)) { -it },
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            incomingCallChat?.let { callChat ->
                val caller = profileById[callChat.activeCallHostId]
                    ?: callChat.memberUids.firstOrNull { it != viewModel.currentUserId }?.let { profileById[it] }
                IncomingCallBanner(
                    chat = callChat,
                    callerProfile = caller,
                    onAccept = { viewModel.acceptIncomingCall(callChat) },
                    onDecline = { viewModel.declineIncomingCall(callChat) },
                )
            }
        }

        // Full-Screen Audio & Video Call Overlay with Real CameraX Preview
        val activeCallChat = remember(chats, activeCallChatId) {
            activeCallChatId?.let { id -> chats.firstOrNull { it.id == id } }
        }
        if (activeCallChat != null) {
            val peerId = activeCallChat.memberUids.firstOrNull { it != viewModel.currentUserId }
            val peerProfile = peerId?.let { profileById[it] }
            LumoraFullCallOverlay(
                chat = activeCallChat,
                callType = activeCallType,
                currentUserId = viewModel.currentUserId,
                peerProfile = peerProfile,
                onSwitchCallType = { nextType ->
                    viewModel.switchActiveCallType(activeCallChat.id, toVideo = nextType == "VIDEO")
                },
                onEndCall = { durationSec ->
                    viewModel.endActiveCall(activeCallChat, activeCallType, durationSec.toLong())
                },
            )
        }

        // Automatic Play-Policy Compliant In-App Update Prompt
        val hasNewerRelease = platformConfig.latestVersionCode > BuildConfig.VERSION_CODE
        if (hasNewerRelease && (autoCheckUpdates || platformConfig.forceUpdate) &&
            updateSheetDismissedCode != platformConfig.latestVersionCode
        ) {
            BanglaTokUpdateAvailableSheet(
                platformConfig = platformConfig,
                onDismiss = { updateSheetDismissedCode = platformConfig.latestVersionCode },
            )
        }
    }
}
