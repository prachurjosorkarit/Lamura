package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AuthHelper
import com.example.data.ThemePreferences
import com.example.data.UserAppPreferences
import com.example.data.configureAppCheck
import com.example.data.model.StoryItem
import com.example.ui.components.BanglaTokNavTab
import com.example.ui.components.BanglaTokSplashOverlay
import com.example.ui.components.FloatingGlassNavigationDock
import com.example.ui.screens.BanglaTokAuthScreen
import com.example.ui.screens.BanglaTokHomeScreen
import com.example.ui.screens.CreateStorySheet
import com.example.ui.screens.CreateStudioScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.InboxAndChatContainerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsAndThemeStudioScreen
import com.example.ui.screens.StoryViewerScreen
import com.example.ui.theme.BanglaTokTheme
import com.example.viewmodel.LumoraViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1 (MANDATORY): Configure Firebase App Check with launch intent before any UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            BanglaTokRootApp()
        }
    }
}

@Composable
private fun BanglaTokRootApp() {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val themePreferences = remember(appContext) { ThemePreferences(appContext) }
    val prefs by themePreferences.preferencesFlow.collectAsState(initial = UserAppPreferences())
    val scope = rememberCoroutineScope()

    var currentUser by remember {
        mutableStateOf<FirebaseUser?>(runCatching { Firebase.auth.currentUser }.getOrNull())
    }
    var showSplash by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val authInstance = runCatching { Firebase.auth }.getOrNull()
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        authInstance?.addAuthStateListener(listener)
        onDispose { authInstance?.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        val existing = runCatching { Firebase.auth.currentUser }.getOrNull()
        if (existing == null) {
            runCatching { AuthHelper.attemptSilentAutoSignIn(context) }.getOrNull()?.let { user ->
                currentUser = user
            }
        }
    }

    BanglaTokTheme(
        accentTheme = prefs.accentTheme,
        isBangla = prefs.isBangla,
        hapticsEnabled = prefs.hapticsEnabled,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val signedInUser = currentUser
            if (signedInUser == null) {
                BanglaTokAuthScreen(
                    isBangla = prefs.isBangla,
                    onToggleLanguage = { isBn ->
                        scope.launch { themePreferences.setLanguageBangla(isBn) }
                    },
                    onSignedIn = { user -> currentUser = user },
                )
            } else {
                key(signedInUser.uid) {
                    val vm: LumoraViewModel = viewModel(
                        key = signedInUser.uid,
                        factory = viewModelFactory {
                            initializer {
                                LumoraViewModel(
                                    appContext = appContext,
                                    currentUser = signedInUser,
                                    themePreferences = themePreferences,
                                )
                            }
                        },
                    )
                    AuthenticatedBanglaTokShell(
                        viewModel = vm,
                        onSignOut = {
                            scope.launch {
                                AuthHelper.signOut(context)
                                currentUser = null
                            }
                        },
                    )
                }
            }

            if (showSplash) {
                BanglaTokSplashOverlay(onFinished = { showSplash = false })
            }
        }
    }
}

@Composable
private fun AuthenticatedBanglaTokShell(
    viewModel: LumoraViewModel,
    onSignOut: () -> Unit,
) {
    var selectedTab by remember { mutableStateOf(BanglaTokNavTab.HOME) }
    var activeChatId by remember { mutableStateOf<String?>(null) }
    var activeStory by remember { mutableStateOf<StoryItem?>(null) }
    var showCreateStory by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    val chats by viewModel.chats.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val showDock = activeChatId == null && activeStory == null && !showSettings

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = if (showDock) 84.dp else 12.dp),
            )
        },
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                activeStory != null -> {
                    val story = activeStory!!
                    StoryViewerScreen(
                        story = story,
                        currentUid = viewModel.currentUid,
                        onVotePoll = { opt -> viewModel.voteStoryPoll(story, opt) },
                        onSubmitSlider = { score -> viewModel.submitStorySlider(story, score) },
                        onClose = { activeStory = null },
                    )
                }
                showSettings -> {
                    SettingsAndThemeStudioScreen(
                        viewModel = viewModel,
                        onBack = { showSettings = false },
                        onSignOut = onSignOut,
                    )
                }
                else -> {
                    when (selectedTab) {
                        BanglaTokNavTab.HOME -> {
                            BanglaTokHomeScreen(
                                viewModel = viewModel,
                                onOpenStory = { activeStory = it },
                                onOpenCreateStory = { showCreateStory = true },
                                onUseSoundInCreate = { soundId, soundTitle ->
                                    viewModel.prepareCreateWithSound(soundId, soundTitle)
                                    selectedTab = BanglaTokNavTab.CREATE
                                },
                                onGoToCreate = { selectedTab = BanglaTokNavTab.CREATE },
                            )
                        }
                        BanglaTokNavTab.EXPLORE -> {
                            ExploreScreen(
                                viewModel = viewModel,
                                onUseSound = { soundId, soundTitle ->
                                    viewModel.prepareCreateWithSound(soundId, soundTitle)
                                    selectedTab = BanglaTokNavTab.CREATE
                                },
                                onJoinChallenge = { tag ->
                                    viewModel.prepareCreateWithChallenge(tag)
                                    selectedTab = BanglaTokNavTab.CREATE
                                },
                            )
                        }
                        BanglaTokNavTab.CREATE -> {
                            CreateStudioScreen(
                                viewModel = viewModel,
                                onPublished = { selectedTab = BanglaTokNavTab.HOME },
                            )
                        }
                        BanglaTokNavTab.INBOX -> {
                            InboxAndChatContainerScreen(
                                viewModel = viewModel,
                                activeChatId = activeChatId,
                                onOpenChat = { activeChatId = it },
                                onCloseChat = { activeChatId = null },
                            )
                        }
                        BanglaTokNavTab.PROFILE -> {
                            ProfileScreen(
                                viewModel = viewModel,
                                onOpenSettings = { showSettings = true },
                                onResumeDraft = { draft ->
                                    viewModel.prepareCreateFromDraft(draft)
                                    selectedTab = BanglaTokNavTab.CREATE
                                },
                            )
                        }
                    }
                }
            }

            if (showDock) {
                FloatingGlassNavigationDock(
                    selectedTab = selectedTab,
                    unreadChatsCount = chats.count { it.lastSenderUid.isNotBlank() && it.lastSenderUid != viewModel.currentUid },
                    onSelectTab = { tab ->
                        activeChatId = null
                        selectedTab = tab
                    },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }

    if (showCreateStory) {
        CreateStorySheet(
            onDismiss = { showCreateStory = false },
            onPublish = { caption, mediaData, musicTitle, pollQ, optA, optB, emoji, accentHex ->
                viewModel.publishStory(
                    caption = caption,
                    mediaData = mediaData,
                    musicTitle = musicTitle,
                    pollQuestion = pollQ,
                    pollOptionA = optA,
                    pollOptionB = optB,
                    sliderEmoji = emoji,
                    accentHex = accentHex,
                    onDone = { showCreateStory = false },
                )
            },
        )
    }
}
