package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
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
import com.example.data.model.StoryItem
import com.example.data.model.UiState
import com.example.data.signOutLumora
import com.example.ui.components.LumoraAuroraLoader
import com.example.ui.components.LumoraBottomNavBar
import com.example.ui.components.LumoraLogoMark
import com.example.ui.components.LumoraTab
import com.example.ui.components.LumoraWordmark
import com.example.ui.screens.AdminCenterScreen
import com.example.ui.screens.ChannelsAndCommunitiesScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.CreateMode
import com.example.ui.screens.CreateStudioScreen
import com.example.ui.screens.CreatorDashboardScreen
import com.example.ui.screens.DirectMessagesScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.LumoraAuthScreen
import com.example.ui.screens.LumoraOnboardingScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StoryViewerScreen
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraMagenta
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.ui.theme.LumoraTheme
import com.example.viewmodel.LumoraViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private object LumoraRoutes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val CREATE = "create"
    const val REELS = "reels"
    const val PROFILE = "profile"
    const val USER_PROFILE = "profile/{userId}"
    const val MESSAGES = "messages"
    const val CHAT = "chat/{chatId}"
    const val NOTIFICATIONS = "notifications"
    const val CHANNELS = "channels"
    const val DASHBOARD = "dashboard"
    const val SETTINGS = "settings"
    const val ADMIN = "admin"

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
                LumoraRootApp(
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
private fun LumoraRootApp(
    themePrefs: ThemePreferences,
    pendingDeepLink: Uri?,
    onConsumeDeepLink: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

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
    LaunchedEffect(uid) {
        themePrefs.recordAccount(emailOrName)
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

        when (val state = ownProfileState) {
            is UiState.Loading -> {
                LumoraSplashLoading()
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
                        text = "Couldn't load your Lumora profile",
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
                                accountType = "PERSONAL",
                                privateAccount = false,
                                isNewProfile = true,
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue),
                    ) {
                        Text("Create Profile", color = Color.White)
                    }
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = {
                        signOutLumora(credentialManager, scope)
                    }) {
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
                    LumoraMainShell(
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
private fun LumoraSplashLoading() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(280.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            AuroraIndigo.copy(alpha = 0.24f),
                            AuroraMagenta.copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LumoraAuroraLoader(
                size = 86.dp,
                label = "Lighting up Lumora...",
            )
            Spacer(Modifier.height(14.dp))
            LumoraWordmark(height = 32.dp)
        }
    }
}

@Composable
private fun LumoraMainShell(
    viewModel: LumoraViewModel,
    themePrefs: ThemePreferences,
    pendingDeepLink: Uri?,
    onConsumeDeepLink: () -> Unit,
    onSignOut: () -> Unit,
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val ownProfileState by viewModel.ownProfileState.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val ownProfile = (ownProfileState as? UiState.Success)?.data ?: viewModel.currentProfileOrFallback()
    val hasUnreadNotifs = notifications.any { !it.read }

    var pendingExploreQuery by remember { mutableStateOf("") }
    var pendingCreateMode by remember { mutableStateOf(CreateMode.POST) }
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

    // Handle deep links like lumora://profile/<id>, https://lumora.social/u/<username>, lumora://reels
    LaunchedEffect(pendingDeepLink) {
        val uri = pendingDeepLink ?: return@LaunchedEffect
        val segments = uri.pathSegments.orEmpty()
        val host = uri.host.orEmpty()
        when {
            host == "reels" || segments.firstOrNull() == "reels" -> {
                navController.navigate(LumoraRoutes.REELS)
            }
            host == "channels" || segments.firstOrNull() == "channels" -> {
                navController.navigate(LumoraRoutes.CHANNELS)
            }
            host == "u" || segments.firstOrNull() == "u" -> {
                val handle = segments.lastOrNull().orEmpty()
                if (handle.isNotBlank()) {
                    pendingExploreQuery = handle
                    navController.navigate(LumoraRoutes.EXPLORE)
                }
            }
        }
        onConsumeDeepLink()
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: LumoraRoutes.HOME

    val currentTab = when (currentRoute) {
        LumoraRoutes.HOME -> LumoraTab.HOME
        LumoraRoutes.EXPLORE -> LumoraTab.EXPLORE
        LumoraRoutes.CREATE -> LumoraTab.CREATE
        LumoraRoutes.REELS -> LumoraTab.REELS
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

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = if (currentTab != null) 82.dp else 12.dp),
                )
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = LumoraRoutes.HOME,
                enterTransition = {
                    fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.985f, animationSpec = tween(220))
                },
                exitTransition = {
                    fadeOut(animationSpec = tween(170))
                },
                popEnterTransition = {
                    fadeIn(animationSpec = tween(200))
                },
                popExitTransition = {
                    fadeOut(animationSpec = tween(160))
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                composable(LumoraRoutes.HOME) {
                    HomeFeedScreen(
                        viewModel = viewModel,
                        onOpenNotifications = { navController.navigate(LumoraRoutes.NOTIFICATIONS) },
                        onOpenMessages = { navController.navigate(LumoraRoutes.MESSAGES) },
                        onOpenChat = { chatId -> navController.navigate(LumoraRoutes.chat(chatId)) },
                        onOpenCreateStory = {
                            pendingCreateMode = CreateMode.STORY
                            navigateTopTab(LumoraTab.CREATE)
                        },
                        onOpenCreatePost = {
                            pendingCreateMode = CreateMode.POST
                            navigateTopTab(LumoraTab.CREATE)
                        },
                        onOpenCreateVideo = {
                            pendingCreateMode = CreateMode.REEL
                            navigateTopTab(LumoraTab.CREATE)
                        },
                        onOpenStoryViewer = { stories, index ->
                            activeStories = stories
                            activeStoryStartIndex = index
                        },
                        onOpenProfile = { uid -> openUserProfile(uid) },
                        onOpenHashtagSearch = { tag ->
                            pendingExploreQuery = "#$tag"
                            navigateTopTab(LumoraTab.EXPLORE)
                        },
                        onOpenChannelsHub = { navController.navigate(LumoraRoutes.CHANNELS) },
                        onOpenReels = { navigateTopTab(LumoraTab.REELS) },
                    )
                }

                composable(LumoraRoutes.EXPLORE) {
                    ExploreScreen(
                        viewModel = viewModel,
                        initialQuery = pendingExploreQuery,
                        onOpenProfile = { uid -> openUserProfile(uid) },
                        onOpenReels = { navigateTopTab(LumoraTab.REELS) },
                        onOpenChannelsHub = { navController.navigate(LumoraRoutes.CHANNELS) },
                    )
                }

                composable(LumoraRoutes.CREATE) {
                    CreateStudioScreen(
                        viewModel = viewModel,
                        initialMode = pendingCreateMode,
                        onPublished = {
                            pendingCreateMode = CreateMode.POST
                            navigateTopTab(LumoraTab.HOME)
                        },
                    )
                }

                composable(LumoraRoutes.REELS) {
                    ReelsScreen(
                        viewModel = viewModel,
                        onOpenCreateReel = {
                            pendingCreateMode = CreateMode.REEL
                            navigateTopTab(LumoraTab.CREATE)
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
                            pendingCreateMode = CreateMode.POST
                            navigateTopTab(LumoraTab.CREATE)
                        },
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
                            pendingCreateMode = CreateMode.POST
                            navigateTopTab(LumoraTab.CREATE)
                        },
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

                composable(LumoraRoutes.MESSAGES) {
                    DirectMessagesScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onOpenChat = { chatId -> navController.navigate(LumoraRoutes.chat(chatId)) },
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
                            pendingCreateMode = CreateMode.POST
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

        // Floating iOS 26 Liquid Glass Capsule Tab Bar Overlay
        AnimatedVisibility(
            visible = currentTab != null && activeStories == null,
            enter = fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 2 },
            exit = fadeOut(tween(160)) + slideOutVertically(tween(180)) { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            if (currentTab != null) {
                LumoraBottomNavBar(
                    currentTab = currentTab,
                    userAvatar = ownProfile.avatarData,
                    userInitial = ownProfile.displayName.ifBlank { ownProfile.username },
                    hasUnreadBadge = hasUnreadNotifs,
                    onSelectTab = { tab ->
                        if (tab == LumoraTab.CREATE) {
                            pendingCreateMode = CreateMode.POST
                        }
                        navigateTopTab(tab)
                    },
                )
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
    }
}
