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
import com.example.data.MessengerPreferences
import com.example.data.ThemePreferences
import com.example.data.configureAppCheck
import com.example.data.model.MessengerStory
import com.example.ui.components.IosLiquidGlassNavigationDock
import com.example.ui.components.MessengerNavTab
import com.example.ui.components.MessengerSplashOverlay
import com.example.ui.screens.ActiveMessengerCallScreen
import com.example.ui.screens.CreateMessengerStorySheet
import com.example.ui.screens.IncomingCallOverlay
import com.example.ui.screens.MessengerAuthScreen
import com.example.ui.screens.MessengerCallsTabScreen
import com.example.ui.screens.MessengerChatsTabScreen
import com.example.ui.screens.MessengerPeopleTabScreen
import com.example.ui.screens.MessengerSettingsSheet
import com.example.ui.screens.MessengerStoriesTabScreen
import com.example.ui.screens.MessengerStoryViewerScreen
import com.example.ui.screens.MessengerThreadScreen
import com.example.ui.theme.PSMessengerTheme
import com.example.viewmodel.MessengerViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            PSMessengerRootApp()
        }
    }
}

@Composable
private fun PSMessengerRootApp() {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val themePreferences = remember(appContext) { ThemePreferences(appContext) }
    val prefs by themePreferences.preferencesFlow.collectAsState(initial = MessengerPreferences())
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

    PSMessengerTheme(
        appTheme = prefs.appTheme,
        isBangla = prefs.isBangla,
        hapticsEnabled = prefs.hapticsEnabled,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val signedInUser = currentUser
            if (signedInUser == null) {
                MessengerAuthScreen(
                    isBangla = prefs.isBangla,
                    onToggleLanguage = { isBn -> scope.launch { themePreferences.setLanguageBangla(isBn) } },
                    onSignedIn = { user -> currentUser = user },
                )
            } else {
                key(signedInUser.uid) {
                    val vm: MessengerViewModel = viewModel(
                        key = signedInUser.uid,
                        factory = viewModelFactory {
                            initializer {
                                MessengerViewModel(
                                    appContext = appContext,
                                    currentUser = signedInUser,
                                    themePreferences = themePreferences,
                                )
                            }
                        },
                    )
                    AuthenticatedMessengerShell(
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
                MessengerSplashOverlay(onFinished = { showSplash = false })
            }
        }
    }
}

@Composable
private fun AuthenticatedMessengerShell(
    viewModel: MessengerViewModel,
    onSignOut: () -> Unit,
) {
    var selectedTab by remember { mutableStateOf(MessengerNavTab.CHATS) }
    var activeChatId by remember { mutableStateOf<String?>(null) }
    var activeStory by remember { mutableStateOf<MessengerStory?>(null) }
    var showCreateStory by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    val chats by viewModel.chats.collectAsState()
    val calls by viewModel.calls.collectAsState()
    val stories by viewModel.stories.collectAsState()
    val incomingCall by viewModel.incomingRingingCall.collectAsState()
    val activeCall by viewModel.activeCall.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatus()
        }
    }

    val unreadChats = remember(chats, viewModel.currentUid) {
        chats.count { c ->
            viewModel.currentUid !in c.archivedByUids &&
                c.lastSenderUid.isNotBlank() &&
                c.lastSenderUid != viewModel.currentUid &&
                (c.lastReadBy[viewModel.currentUid] ?: 0L) < (c.updatedAt?.toDate()?.time ?: 0L)
        }
    }
    val missedCalls = remember(calls, viewModel.currentUid) {
        calls.count { it.calleeUid == viewModel.currentUid && it.status == "MISSED" }
    }
    val unreadStories = remember(stories, viewModel.currentUid) {
        stories.count { viewModel.currentUid !in it.viewedByUids }
    }

    val showLiquidDock = activeChatId == null && activeStory == null && activeCall == null && incomingCall == null

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = if (showLiquidDock) 88.dp else 12.dp),
            )
        },
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                activeCall != null -> {
                    val call = activeCall!!
                    ActiveMessengerCallScreen(
                        call = call,
                        currentUid = viewModel.currentUid,
                        onEndCall = { elapsed -> viewModel.endCurrentCall(call, elapsed) },
                    )
                }
                incomingCall != null -> {
                    val call = incomingCall!!
                    IncomingCallOverlay(
                        call = call,
                        onAnswer = { viewModel.answerIncomingCall(call) },
                        onDecline = { viewModel.declineIncomingCall(call) },
                    )
                }
                activeStory != null -> {
                    val story = activeStory!!
                    MessengerStoryViewerScreen(
                        story = story,
                        currentUid = viewModel.currentUid,
                        onVotePoll = { opt -> viewModel.voteStoryPoll(story, opt) },
                        onSubmitSlider = { score -> viewModel.submitStorySlider(story, score) },
                        onClose = { activeStory = null },
                    )
                }
                activeChatId != null -> {
                    MessengerThreadScreen(
                        viewModel = viewModel,
                        chatId = activeChatId!!,
                        onBack = { activeChatId = null },
                    )
                }
                else -> {
                    when (selectedTab) {
                        MessengerNavTab.CHATS -> {
                            MessengerChatsTabScreen(
                                viewModel = viewModel,
                                onOpenChat = { activeChatId = it },
                                onOpenMenu = { showSettingsSheet = true },
                            )
                        }
                        MessengerNavTab.CALLS -> {
                            MessengerCallsTabScreen(
                                viewModel = viewModel,
                                onOpenMenu = { showSettingsSheet = true },
                            )
                        }
                        MessengerNavTab.STORIES -> {
                            MessengerStoriesTabScreen(
                                viewModel = viewModel,
                                onOpenMenu = { showSettingsSheet = true },
                                onOpenStory = { activeStory = it },
                                onAddStory = { showCreateStory = true },
                            )
                        }
                        MessengerNavTab.PEOPLE -> {
                            MessengerPeopleTabScreen(
                                viewModel = viewModel,
                                onOpenMenu = { showSettingsSheet = true },
                                onOpenChat = { activeChatId = it },
                            )
                        }
                    }
                }
            }

            if (showLiquidDock) {
                IosLiquidGlassNavigationDock(
                    selectedTab = selectedTab,
                    unreadChatsCount = unreadChats,
                    missedCallsCount = missedCalls,
                    activeStoriesCount = unreadStories,
                    onSelectTab = { selectedTab = it },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }

    if (showSettingsSheet) {
        MessengerSettingsSheet(
            viewModel = viewModel,
            onDismiss = { showSettingsSheet = false },
            onSignOut = onSignOut,
        )
    }

    if (showCreateStory) {
        CreateMessengerStorySheet(
            onDismiss = { showCreateStory = false },
            onPublish = { caption, mediaData, pollQ, optA, optB, emoji, accentHex ->
                viewModel.publishStory(caption, mediaData, pollQ, optA, optB, emoji, accentHex) {
                    showCreateStory = false
                }
            },
        )
    }
}
