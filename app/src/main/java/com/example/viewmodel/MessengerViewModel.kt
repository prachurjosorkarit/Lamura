package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MessengerAiService
import com.example.data.MessengerAppTheme
import com.example.data.MessengerPreferences
import com.example.data.MessengerRepository
import com.example.data.ThemePreferences
import com.example.data.VoiceNoteAudioEngine
import com.example.data.model.AiAssistUiState
import com.example.data.model.MessengerCall
import com.example.data.model.MessengerChat
import com.example.data.model.MessengerMessage
import com.example.data.model.MessengerStory
import com.example.data.model.MessengerUser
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val VM_TAG = "MessengerViewModel"

class MessengerViewModel(
    appContext: Context,
    val currentUser: FirebaseUser,
    private val themePreferences: ThemePreferences,
) : ViewModel() {

    private val repo = MessengerRepository(appContext)
    private val aiService = MessengerAiService()
    val voiceEngine = VoiceNoteAudioEngine(appContext)

    val currentUid: String = currentUser.uid

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _activeCallId = MutableStateFlow<String?>(null)
    val activeCallId: StateFlow<String?> = _activeCallId.asStateFlow()

    private val _aiReplyState = MutableStateFlow<AiAssistUiState>(AiAssistUiState.Idle)
    val aiReplyState: StateFlow<AiAssistUiState> = _aiReplyState.asStateFlow()

    private val _translatedMessages = MutableStateFlow<Map<String, String>>(emptyMap())
    val translatedMessages: StateFlow<Map<String, String>> = _translatedMessages.asStateFlow()

    private val _translatingMsgId = MutableStateFlow<String?>(null)
    val translatingMsgId: StateFlow<String?> = _translatingMsgId.asStateFlow()

    val prefs: StateFlow<MessengerPreferences> = themePreferences.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MessengerPreferences())

    private fun <T> Flow<T>.safeState(initial: T, label: String): StateFlow<T> =
        this.catch { err ->
            val fsErr = generateSequence(err) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (err is CancellationException && fsErr == null) throw err
            Log.e(VM_TAG, "Stream error on $label", err)
            _statusMessage.value = fsErr?.localizedMessage ?: err.localizedMessage
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)

    val users: StateFlow<List<MessengerUser>> = repo.observeUsers(currentUid)
        .safeState(emptyList(), "users")

    val myProfile: StateFlow<MessengerUser> = users.combine(MutableStateFlow(currentUid)) { list, uid ->
        list.firstOrNull { it.uid == uid || it.id == uid } ?: MessengerUser(
            id = uid,
            uid = uid,
            displayName = currentUser.displayName ?: "Messenger User",
            activeStatus = true,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        MessengerUser(id = currentUid, uid = currentUid, displayName = currentUser.displayName ?: "Messenger User"),
    )

    val chats: StateFlow<List<MessengerChat>> = repo.observeChats(currentUid)
        .safeState(emptyList(), "chats")

    val calls: StateFlow<List<MessengerCall>> = repo.observeCalls(currentUid)
        .safeState(emptyList(), "calls")

    val stories: StateFlow<List<MessengerStory>> = repo.observeStories(currentUid)
        .safeState(emptyList(), "stories")

    val incomingRingingCall: StateFlow<MessengerCall?> = calls.map { list ->
        list.firstOrNull { it.calleeUid == currentUid && it.status == "RINGING" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val activeCall: StateFlow<MessengerCall?> = combine(calls, activeCallId) { list, id ->
        if (id == null) null else list.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        viewModelScope.launch {
            repo.ensureUserProfile(currentUser, activeStatus = true)
        }
    }

    override fun onCleared() {
        voiceEngine.release()
        super.onCleared()
    }

    fun clearStatus() { _statusMessage.value = null }
    fun showStatus(msg: String) { _statusMessage.value = msg }

    // --- PREFERENCES ---

    fun setAppTheme(theme: MessengerAppTheme) {
        viewModelScope.launch { themePreferences.setAppTheme(theme) }
    }

    fun setLanguageBangla(isBangla: Boolean) {
        viewModelScope.launch { themePreferences.setLanguageBangla(isBangla) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setHapticsEnabled(enabled) }
    }

    fun setShowActiveStatus(enabled: Boolean) {
        viewModelScope.launch {
            themePreferences.setShowActiveStatus(enabled)
            repo.setActiveStatus(enabled)
        }
    }

    // --- PROFILE & 24h NOTE ---

    fun saveProfile(displayName: String, bio: String, noteText: String, noteEmoji: String, avatarData: String? = null) {
        viewModelScope.launch {
            val res = repo.updateMyProfile(
                displayName = displayName,
                bio = bio,
                noteText = noteText,
                noteEmoji = noteEmoji,
                activeStatus = prefs.value.showActiveStatus,
                avatarData = avatarData,
            )
            _statusMessage.value = if (res.isSuccess) "Profile updated" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun saveMyNote(noteText: String, noteEmoji: String) {
        viewModelScope.launch {
            val res = repo.updateMyNote(noteText, noteEmoji)
            _statusMessage.value = if (res.isSuccess) "Note shared for 24h" else res.exceptionOrNull()?.localizedMessage
        }
    }

    // --- CHATS & MESSAGES ---

    fun observeMessages(chatId: String): Flow<List<MessengerMessage>> =
        repo.observeMessages(chatId, currentUid)

    fun openDirectChat(peer: MessengerUser, onReady: (String) -> Unit) {
        viewModelScope.launch {
            val res = repo.openOrCreateDirectChat(myProfile.value, peer)
            res.onSuccess(onReady).onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun createGroupChat(peers: List<MessengerUser>, groupName: String, groupEmoji: String, onReady: (String) -> Unit) {
        viewModelScope.launch {
            val res = repo.createGroupChat(myProfile.value, peers, groupName, groupEmoji)
            res.onSuccess(onReady).onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun sendMessage(
        chat: MessengerChat,
        text: String,
        mediaData: String = "",
        mediaType: String = "TEXT",
        voiceDurationSec: Int = 0,
        replyToPreview: String = "",
    ) {
        viewModelScope.launch {
            val res = repo.sendMessage(
                chat = chat,
                senderName = myProfile.value.displayName,
                text = text,
                mediaData = mediaData,
                mediaType = mediaType,
                voiceDurationSec = voiceDurationSec,
                replyToPreview = replyToPreview,
            )
            if (res.isFailure) _statusMessage.value = res.exceptionOrNull()?.localizedMessage
        }
    }

    fun sendPoll(chat: MessengerChat, question: String, options: List<String>) {
        viewModelScope.launch {
            val res = repo.sendPollMessage(chat, myProfile.value.displayName, question, options)
            if (res.isFailure) _statusMessage.value = res.exceptionOrNull()?.localizedMessage
        }
    }

    fun setTyping(chat: MessengerChat, isTyping: Boolean) {
        viewModelScope.launch { repo.setTyping(chat, isTyping) }
    }

    fun markChatRead(chat: MessengerChat) {
        viewModelScope.launch { repo.markChatRead(chat) }
    }

    fun toggleReaction(chatId: String, msg: MessengerMessage, emoji: String) {
        viewModelScope.launch { repo.toggleReaction(chatId, msg, emoji) }
    }

    fun toggleStarMessage(chatId: String, msg: MessengerMessage) {
        viewModelScope.launch { repo.toggleStarMessage(chatId, msg) }
    }

    fun votePoll(chatId: String, msg: MessengerMessage, optionIdx: Int) {
        viewModelScope.launch { repo.votePoll(chatId, msg, optionIdx) }
    }

    fun unsendMessage(chatId: String, msgId: String) {
        viewModelScope.launch {
            val res = repo.unsendMessage(chatId, msgId)
            if (res.isSuccess) _statusMessage.value = "Message unsent"
        }
    }

    fun pinMessage(chatId: String, messageId: String, preview: String) {
        viewModelScope.launch {
            repo.pinMessage(chatId, messageId, preview)
            _statusMessage.value = if (messageId.isBlank()) "Unpinned" else "Pinned to chat"
        }
    }

    fun toggleMuteChat(chat: MessengerChat) {
        viewModelScope.launch { repo.toggleChatListFlag(chat, "mutedByUids") }
    }

    fun toggleArchiveChat(chat: MessengerChat) {
        viewModelScope.launch { repo.toggleChatListFlag(chat, "archivedByUids") }
    }

    fun togglePinChat(chat: MessengerChat) {
        viewModelScope.launch { repo.toggleChatListFlag(chat, "pinnedByUids") }
    }

    fun saveChatCustomization(
        chatId: String,
        themeName: String,
        quickReactionEmoji: String,
        customWallpaperData: String,
        wallpaperBlur: Int,
        wallpaperDim: Int,
        bubbleStyle: String,
        customBubbleStartHex: String,
        customBubbleEndHex: String,
    ) {
        viewModelScope.launch {
            val res = repo.updateChatCustomization(
                chatId = chatId,
                themeName = themeName,
                quickReactionEmoji = quickReactionEmoji,
                customWallpaperData = customWallpaperData,
                wallpaperBlur = wallpaperBlur,
                wallpaperDim = wallpaperDim,
                bubbleStyle = bubbleStyle,
                customBubbleStartHex = customBubbleStartHex,
                customBubbleEndHex = customBubbleEndHex,
            )
            _statusMessage.value = if (res.isSuccess) "Chat theme synced for everyone ✨" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun toggleVanishMode(chatId: String, enabled: Boolean) {
        viewModelScope.launch {
            repo.toggleVanishMode(chatId, enabled)
            _statusMessage.value = if (enabled) "Vanish Mode turned on 👻" else "Vanish Mode turned off"
        }
    }

    // --- LIVE AUDIO & VIDEO CALLING ---

    fun startCallWithUser(peer: MessengerUser, callType: String, existingChatId: String = "") {
        viewModelScope.launch {
            val chatId = if (existingChatId.isNotBlank()) {
                existingChatId
            } else {
                repo.openOrCreateDirectChat(myProfile.value, peer).getOrDefault("")
            }
            val res = repo.startCall(myProfile.value, peer, chatId, callType)
            res.onSuccess { call ->
                _activeCallId.value = call.id
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Unable to start call"
            }
        }
    }

    fun answerIncomingCall(call: MessengerCall) {
        viewModelScope.launch {
            repo.updateCallStatus(call.id, "ACTIVE", 0)
            _activeCallId.value = call.id
        }
    }

    fun declineIncomingCall(call: MessengerCall) {
        viewModelScope.launch {
            repo.updateCallStatus(call.id, "DECLINED", 0)
            if (_activeCallId.value == call.id) _activeCallId.value = null
        }
    }

    fun endCurrentCall(call: MessengerCall, elapsedSeconds: Int) {
        viewModelScope.launch {
            val finalStatus = if (elapsedSeconds > 0 || call.status == "ACTIVE") "ENDED" else "MISSED"
            repo.updateCallStatus(call.id, finalStatus, elapsedSeconds)
            _activeCallId.value = null
            // Log call summary pill into the chat thread if linked
            val linkedChat = chats.value.firstOrNull { it.id == call.chatId }
            if (linkedChat != null) {
                val mins = elapsedSeconds / 60
                val secs = elapsedSeconds % 60
                val durText = if (elapsedSeconds > 0) String.format("%d:%02d", mins, secs) else "No answer"
                val icon = if (call.callType == "VIDEO") "📹" else "📞"
                val label = if (call.callType == "VIDEO") "Video call" else "Audio call"
                repo.sendMessage(
                    chat = linkedChat,
                    senderName = myProfile.value.displayName,
                    text = "$icon $label · $durText",
                    mediaType = "CALL",
                )
            }
        }
    }

    // --- STORIES ---

    fun publishStory(
        caption: String,
        mediaData: String,
        pollQuestion: String,
        pollOptionA: String,
        pollOptionB: String,
        sliderEmoji: String,
        accentHex: String,
        onDone: () -> Unit,
    ) {
        viewModelScope.launch {
            val res = repo.createStory(
                author = myProfile.value,
                caption = caption,
                mediaData = mediaData,
                pollQuestion = pollQuestion,
                pollOptionA = pollOptionA,
                pollOptionB = pollOptionB,
                sliderEmoji = sliderEmoji,
                accentHex = accentHex,
            )
            if (res.isSuccess) {
                _statusMessage.value = "Added to your story"
                onDone()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun markStoryViewed(story: MessengerStory) {
        viewModelScope.launch { repo.markStoryViewed(story) }
    }

    fun voteStoryPoll(story: MessengerStory, option: String) {
        viewModelScope.launch { repo.voteStoryPoll(story, option) }
    }

    fun submitStorySlider(story: MessengerStory, score: Int) {
        viewModelScope.launch { repo.submitStorySlider(story, score) }
    }

    // --- GEMINI AI SMART REPLIES & 1-TAP TRANSLATE ---

    fun generateSmartReplies(lastIncoming: String) {
        viewModelScope.launch {
            _aiReplyState.value = AiAssistUiState.Streaming("")
            try {
                val final = aiService.streamReplySuggestions(
                    lastIncomingMessage = lastIncoming,
                    preferBangla = prefs.value.isBangla,
                    onDelta = { _aiReplyState.value = AiAssistUiState.Streaming(it) },
                )
                _aiReplyState.value = AiAssistUiState.Success(final)
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                _aiReplyState.value = AiAssistUiState.Error("AI timed out. Try again.")
            } catch (e: Exception) {
                _aiReplyState.value = AiAssistUiState.Error(e.localizedMessage ?: "AI reply failed.")
            }
        }
    }

    fun clearAiReplyState() { _aiReplyState.value = AiAssistUiState.Idle }

    fun translateMessage(msgId: String, sourceText: String) {
        if (sourceText.isBlank()) return
        viewModelScope.launch {
            _translatingMsgId.value = msgId
            try {
                val hasBengali = sourceText.any { it in '\u0980'..'\u09FF' }
                val translated = aiService.streamTranslation(
                    sourceText = sourceText,
                    toBangla = !hasBengali,
                    onDelta = { partial ->
                        _translatedMessages.value = _translatedMessages.value + (msgId to partial)
                    },
                )
                _translatedMessages.value = _translatedMessages.value + (msgId to translated)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusMessage.value = e.localizedMessage ?: "Translation failed."
            } finally {
                _translatingMsgId.value = null
            }
        }
    }
}
