package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppAccentTheme
import com.example.data.BanglaTokAiService
import com.example.data.LumoraCommunityRepository
import com.example.data.ThemePreferences
import com.example.data.UserAppPreferences
import com.example.data.model.AiTextUiState
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.CreatorDraft
import com.example.data.model.PostComment
import com.example.data.model.SavedCollection
import com.example.data.model.StoryItem
import com.example.data.model.UserProfile
import com.example.data.model.VideoPost
import com.example.data.model.WatchHistoryEntry
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val VM_TAG = "LumoraViewModel"

class LumoraViewModel(
    appContext: Context,
    val currentUser: FirebaseUser,
    private val themePreferences: ThemePreferences,
) : ViewModel() {

    private val repo = LumoraCommunityRepository(appContext)
    private val aiService = BanglaTokAiService()

    val currentUid: String = currentUser.uid
    val isAdminUser: Boolean = currentUser.email.equals("sorkarporosh6@gmail.com", ignoreCase = true)

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isFeedLoaded = MutableStateFlow(false)
    val isFeedLoaded: StateFlow<Boolean> = _isFeedLoaded.asStateFlow()

    private val _aiCaptionState = MutableStateFlow<AiTextUiState>(AiTextUiState.Idle)
    val aiCaptionState: StateFlow<AiTextUiState> = _aiCaptionState.asStateFlow()

    private val _aiChatCoachState = MutableStateFlow<AiTextUiState>(AiTextUiState.Idle)
    val aiChatCoachState: StateFlow<AiTextUiState> = _aiChatCoachState.asStateFlow()

    private val _translatedItems = MutableStateFlow<Map<String, String>>(emptyMap())
    val translatedItems: StateFlow<Map<String, String>> = _translatedItems.asStateFlow()

    private val _translatingKey = MutableStateFlow<String?>(null)
    val translatingKey: StateFlow<String?> = _translatingKey.asStateFlow()

    private val _pendingSoundForCreate = MutableStateFlow<Pair<String, String>?>(null)
    val pendingSoundForCreate: StateFlow<Pair<String, String>?> = _pendingSoundForCreate.asStateFlow()

    private val _pendingChallengeForCreate = MutableStateFlow<String?>(null)
    val pendingChallengeForCreate: StateFlow<String?> = _pendingChallengeForCreate.asStateFlow()

    private val _pendingDraftForCreate = MutableStateFlow<CreatorDraft?>(null)
    val pendingDraftForCreate: StateFlow<CreatorDraft?> = _pendingDraftForCreate.asStateFlow()

    val userPrefs: StateFlow<UserAppPreferences> = themePreferences.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserAppPreferences())

    private fun <T> Flow<T>.safeStateIn(initial: T, label: String): StateFlow<T> =
        this.catch { error ->
            val firestoreErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (error is CancellationException && firestoreErr == null) {
                throw error
            }
            Log.e(VM_TAG, "Stream error on $label", error)
            _statusMessage.value = firestoreErr?.localizedMessage ?: error.localizedMessage ?: "Sync error on $label"
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)

    val users: StateFlow<List<UserProfile>> = repo.observeUsers(currentUid)
        .safeStateIn(emptyList(), "users")

    val myProfile: StateFlow<UserProfile> = users.combine(MutableStateFlow(currentUid)) { list, uid ->
        list.firstOrNull { it.uid == uid || it.id == uid } ?: UserProfile(
            id = uid,
            uid = uid,
            displayName = currentUser.displayName ?: "BanglaTok Creator",
            handle = (currentUser.displayName ?: "creator").lowercase().replace(" ", ""),
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        UserProfile(
            id = currentUid,
            uid = currentUid,
            displayName = currentUser.displayName ?: "BanglaTok Creator",
        ),
    )

    val posts: StateFlow<List<VideoPost>> = repo.observePosts(currentUid)
        .catch { error ->
            val firestoreErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (error is CancellationException && firestoreErr == null) throw error
            _isFeedLoaded.value = true
            _statusMessage.value = firestoreErr?.localizedMessage ?: "Could not load feed."
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val stories: StateFlow<List<StoryItem>> = repo.observeStories(currentUid)
        .safeStateIn(emptyList(), "stories")

    val chats: StateFlow<List<ChatThread>> = repo.observeChats(currentUid)
        .safeStateIn(emptyList(), "chats")

    val collections: StateFlow<List<SavedCollection>> = repo.observeCollections(currentUid)
        .safeStateIn(emptyList(), "collections")

    val watchHistory: StateFlow<List<WatchHistoryEntry>> = repo.observeWatchHistory(currentUid)
        .safeStateIn(emptyList(), "watchHistory")

    val drafts: StateFlow<List<CreatorDraft>> = repo.observeDrafts(currentUid)
        .safeStateIn(emptyList(), "drafts")

    init {
        viewModelScope.launch {
            repo.ensureUserProfile(currentUser)
            kotlinx.coroutines.delay(550)
            _isFeedLoaded.value = true
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    // --- THEME & LANGUAGE ---

    fun setAccentTheme(theme: AppAccentTheme) {
        viewModelScope.launch { themePreferences.setAccentTheme(theme) }
    }

    fun setLanguageBangla(isBangla: Boolean) {
        viewModelScope.launch { themePreferences.setLanguageBangla(isBangla) }
    }

    fun setCleanModeDefault(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setCleanModeDefault(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setHapticsEnabled(enabled) }
    }

    // --- CREATE STUDIO HANDOFFS ---

    fun prepareCreateWithSound(soundId: String, soundTitle: String) {
        _pendingSoundForCreate.value = soundId to soundTitle
    }

    fun prepareCreateWithChallenge(tag: String) {
        _pendingChallengeForCreate.value = tag
    }

    fun prepareCreateFromDraft(draft: CreatorDraft) {
        _pendingDraftForCreate.value = draft
    }

    fun consumePendingCreateParams() {
        _pendingSoundForCreate.value = null
        _pendingChallengeForCreate.value = null
        _pendingDraftForCreate.value = null
    }

    // --- PROFILE ---

    fun saveMyProfile(
        displayName: String,
        bio: String,
        coverPreset: String,
        moodNote: String,
        moodEmoji: String,
        voiceBioText: String,
        voiceBioDurationSec: Int,
        highlights: List<String>,
        avatarData: String? = null,
    ) {
        viewModelScope.launch {
            val res = repo.updateMyProfile(
                displayName = displayName,
                bio = bio,
                coverPreset = coverPreset,
                moodNote = moodNote,
                moodEmoji = moodEmoji,
                voiceBioText = voiceBioText,
                voiceBioDurationSec = voiceBioDurationSec,
                highlights = highlights,
                avatarData = avatarData,
            )
            _statusMessage.value = if (res.isSuccess) "Profile updated ✨" else res.exceptionOrNull()?.localizedMessage
        }
    }

    // --- POSTS & COMMENTS ---

    fun publishPost(
        caption: String,
        mediaData: String,
        mediaType: String,
        filterPreset: String,
        stickerText: String,
        soundId: String,
        soundTitle: String,
        challengeTag: String,
        accentHex: String,
        onPublished: () -> Unit = {},
    ) {
        viewModelScope.launch {
            val res = repo.createPost(
                author = myProfile.value,
                caption = caption,
                mediaData = mediaData,
                mediaType = mediaType,
                filterPreset = filterPreset,
                stickerText = stickerText,
                soundId = soundId,
                soundTitle = soundTitle,
                challengeTag = challengeTag,
                accentHex = accentHex,
            )
            if (res.isSuccess) {
                _statusMessage.value = "Posted to BanglaTok Feed 🔥"
                onPublished()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to publish post."
            }
        }
    }

    fun toggleLikePost(post: VideoPost) {
        viewModelScope.launch {
            val res = repo.toggleLikePost(post)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            val res = repo.deletePost(postId)
            _statusMessage.value = if (res.isSuccess) "Post deleted" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun observeComments(postId: String): Flow<List<PostComment>> =
        repo.observeComments(postId).catch { error ->
            val firestoreErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (error is CancellationException && firestoreErr == null) throw error
            emit(emptyList())
        }

    fun addComment(postId: String, text: String) {
        viewModelScope.launch {
            val res = repo.addComment(postId, myProfile.value.displayName, text)
            if (res.isFailure) _statusMessage.value = res.exceptionOrNull()?.localizedMessage
        }
    }

    // --- STORIES ---

    fun publishStory(
        caption: String,
        mediaData: String,
        musicTitle: String,
        pollQuestion: String,
        pollOptionA: String,
        pollOptionB: String,
        sliderEmoji: String,
        accentHex: String,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            val res = repo.createStory(
                author = myProfile.value,
                caption = caption,
                mediaData = mediaData,
                musicTitle = musicTitle,
                pollQuestion = pollQuestion,
                pollOptionA = pollOptionA,
                pollOptionB = pollOptionB,
                sliderEmoji = sliderEmoji,
                accentHex = accentHex,
            )
            if (res.isSuccess) {
                _statusMessage.value = "Story published ✨"
                onDone()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun voteStoryPoll(story: StoryItem, option: String) {
        viewModelScope.launch { repo.voteStoryPoll(story, option) }
    }

    fun submitStorySlider(story: StoryItem, scorePercent: Int) {
        viewModelScope.launch { repo.submitStorySlider(story, scorePercent) }
    }

    // --- COLLECTIONS, WATCH HISTORY & DRAFTS ---

    fun createCollection(name: String, emoji: String) {
        viewModelScope.launch {
            val res = repo.createCollection(name, emoji)
            _statusMessage.value = if (res.isSuccess) "Collection created" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun togglePostInCollection(collection: SavedCollection, postId: String) {
        viewModelScope.launch {
            val res = repo.togglePostInCollection(collection, postId)
            if (res.isSuccess) {
                val added = postId !in collection.postIds
                _statusMessage.value = if (added) "Saved to ${collection.name}" else "Removed from ${collection.name}"
            }
        }
    }

    fun recordWatchHistory(post: VideoPost) {
        viewModelScope.launch { repo.recordWatchHistory(post) }
    }

    fun saveDraft(
        caption: String,
        mediaData: String,
        filterPreset: String,
        stickerText: String,
        soundId: String,
        soundTitle: String,
        challengeTag: String,
    ) {
        viewModelScope.launch {
            val res = repo.saveDraft(caption, mediaData, filterPreset, stickerText, soundId, soundTitle, challengeTag)
            _statusMessage.value = if (res.isSuccess) "Draft saved to your profile 💾" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun deleteDraft(draftId: String) {
        viewModelScope.launch { repo.deleteDraft(draftId) }
    }

    // --- CHAT STUDIO ---

    fun observeChatMessages(chatId: String): Flow<List<ChatMessage>> =
        repo.observeMessages(chatId, currentUid).catch { error ->
            val firestoreErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (error is CancellationException && firestoreErr == null) throw error
            emit(emptyList())
        }

    fun startChatWith(peer: UserProfile, onOpened: (String) -> Unit) {
        viewModelScope.launch {
            val res = repo.openOrCreateDirectChat(myProfile.value, peer)
            res.onSuccess(onOpened).onFailure {
                _statusMessage.value = it.localizedMessage ?: "Unable to open chat."
            }
        }
    }

    fun sendChatMessage(
        chat: ChatThread,
        text: String,
        mediaData: String = "",
        mediaType: String = "TEXT",
        replyToPreview: String = "",
    ) {
        viewModelScope.launch {
            val res = repo.sendMessage(
                chat = chat,
                senderName = myProfile.value.displayName,
                text = text,
                mediaData = mediaData,
                mediaType = mediaType,
                replyToPreview = replyToPreview,
            )
            if (res.isFailure) _statusMessage.value = res.exceptionOrNull()?.localizedMessage
        }
    }

    fun sendChatPoll(chat: ChatThread, question: String, options: List<String>) {
        viewModelScope.launch {
            val res = repo.sendPollMessage(chat, myProfile.value.displayName, question, options)
            if (res.isFailure) _statusMessage.value = res.exceptionOrNull()?.localizedMessage
        }
    }

    fun voteChatPoll(chatId: String, message: ChatMessage, optionIndex: Int) {
        viewModelScope.launch { repo.voteInChatPoll(chatId, message, optionIndex) }
    }

    fun toggleMessageReaction(chatId: String, message: ChatMessage, emoji: String) {
        viewModelScope.launch { repo.toggleMessageReaction(chatId, message, emoji) }
    }

    fun toggleStarMessage(chatId: String, message: ChatMessage) {
        viewModelScope.launch { repo.toggleStarMessage(chatId, message) }
    }

    fun togglePinMessage(chat: ChatThread, message: ChatMessage) {
        viewModelScope.launch {
            val unpin = chat.pinnedMessageId == message.id
            val nextId = if (unpin) "" else message.id
            val nextPreview = if (unpin) "" else message.text.ifBlank { "Media message" }.take(120)
            repo.setPinnedMessage(chat.id, nextId, nextPreview)
        }
    }

    fun clearPinnedMessage(chatId: String) {
        viewModelScope.launch { repo.setPinnedMessage(chatId, "", "") }
    }

    fun applyChatStudioTheme(
        chatId: String,
        themeName: String,
        customWallpaperData: String,
        wallpaperBlur: Int,
        wallpaperDim: Int,
        bubbleStyle: String,
        customBubbleStartHex: String,
        customBubbleEndHex: String,
    ) {
        viewModelScope.launch {
            val res = repo.updateChatStudioTheme(
                chatId = chatId,
                themeName = themeName,
                customWallpaperData = customWallpaperData,
                wallpaperBlur = wallpaperBlur,
                wallpaperDim = wallpaperDim,
                bubbleStyle = bubbleStyle,
                customBubbleStartHex = customBubbleStartHex,
                customBubbleEndHex = customBubbleEndHex,
            )
            _statusMessage.value = if (res.isSuccess) "Chat Studio theme synced ✨" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun toggleVanishMode(chat: ChatThread, currentMessages: List<ChatMessage>) {
        viewModelScope.launch {
            val nextEnabled = !chat.vanishMode
            if (!nextEnabled) {
                repo.clearVanishMessages(chat.id, currentMessages)
            }
            val res = repo.toggleVanishMode(chat.id, nextEnabled)
            if (res.isSuccess) {
                _statusMessage.value = if (nextEnabled) {
                    "👻 Vanish Mode ON — messages clear when turned off"
                } else {
                    "Vanish Mode OFF — disappearing messages cleared"
                }
            }
        }
    }

    // --- BANGLATOK GEMINI AI ASSISTANT (FIREBASE AI LOGIC) ---

    fun generateAiCaption(topic: String, filterLabel: String, soundTitle: String) {
        viewModelScope.launch {
            _aiCaptionState.value = AiTextUiState.Loading
            try {
                val result = aiService.streamViralCaption(
                    topic = topic,
                    preferBangla = userPrefs.value.isBangla,
                    filterLabel = filterLabel,
                    soundTitle = soundTitle,
                ) { partial ->
                    _aiCaptionState.value = AiTextUiState.Streaming(partial)
                }
                _aiCaptionState.value = if (result.isNotBlank()) {
                    AiTextUiState.Success(result)
                } else {
                    AiTextUiState.Error("Gemini returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_TAG, "AI caption timed out", e)
                _aiCaptionState.value = AiTextUiState.Error("AI generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "AI caption failed", e)
                _aiCaptionState.value = AiTextUiState.Error(e.localizedMessage ?: "AI generation failed.")
            }
        }
    }

    fun resetAiCaptionState() {
        _aiCaptionState.value = AiTextUiState.Idle
    }

    fun translateContent(key: String, sourceText: String) {
        if (sourceText.isBlank()) return
        viewModelScope.launch {
            _translatingKey.value = key
            try {
                val hasBengaliChars = sourceText.any { it in '\u0980'..'\u09FF' }
                val translated = aiService.streamTranslation(
                    sourceText = sourceText,
                    toBangla = !hasBengaliChars,
                ) { partial ->
                    _translatedItems.value = _translatedItems.value + (key to partial)
                }
                if (translated.isNotBlank()) {
                    _translatedItems.value = _translatedItems.value + (key to translated)
                }
            } catch (e: TimeoutCancellationException) {
                _statusMessage.value = "Translation timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "AI translation failed", e)
                _statusMessage.value = e.localizedMessage ?: "Translation failed."
            } finally {
                if (_translatingKey.value == key) _translatingKey.value = null
            }
        }
    }

    fun generateAiChatReplies(lastIncomingMessage: String) {
        viewModelScope.launch {
            _aiChatCoachState.value = AiTextUiState.Loading
            try {
                val output = aiService.streamChatReplyIdeas(
                    lastIncomingMessage = lastIncomingMessage,
                    preferBangla = userPrefs.value.isBangla,
                ) { partial ->
                    _aiChatCoachState.value = AiTextUiState.Streaming(partial)
                }
                _aiChatCoachState.value = if (output.isNotBlank()) {
                    AiTextUiState.Success(output)
                } else {
                    AiTextUiState.Error("No suggestions returned.")
                }
            } catch (e: TimeoutCancellationException) {
                _aiChatCoachState.value = AiTextUiState.Error("AI reply coach timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "AI chat coach failed", e)
                _aiChatCoachState.value = AiTextUiState.Error(e.localizedMessage ?: "AI reply coach failed.")
            }
        }
    }

    fun clearAiChatCoach() {
        _aiChatCoachState.value = AiTextUiState.Idle
    }
}
