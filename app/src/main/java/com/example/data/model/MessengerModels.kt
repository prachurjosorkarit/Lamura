package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class MessengerUser(
    @DocumentId val id: String = "",
    val uid: String = "",
    val displayName: String = "Messenger User",
    val username: String = "",
    val bio: String = "",
    val avatarData: String = "",
    val activeStatus: Boolean = true,
    val noteText: String = "",
    val noteEmoji: String = "✨",
    val lastSeenAt: Timestamp? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

data class MessengerChat(
    @DocumentId val id: String = "",
    val isGroup: Boolean = false,
    val groupName: String = "",
    val groupEmoji: String = "💬",
    val memberUids: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    val memberAvatars: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastSenderUid: String = "",
    val lastReadBy: Map<String, Long> = emptyMap(),
    val typingUids: List<String> = emptyList(),
    val mutedByUids: List<String> = emptyList(),
    val archivedByUids: List<String> = emptyList(),
    val pinnedByUids: List<String> = emptyList(),
    val themeName: String = "Messenger Blue",
    val quickReactionEmoji: String = "👍",
    val customWallpaperData: String = "",
    val wallpaperBlur: Int = 6,
    val wallpaperDim: Int = 36,
    val bubbleStyle: String = "ROUNDED",
    val customBubbleStartHex: String = "",
    val customBubbleEndHex: String = "",
    val pinnedMessageId: String = "",
    val pinnedMessagePreview: String = "",
    val streakDays: Long = 1L,
    val lastStreakDayKey: String = "",
    val vanishMode: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    fun displayTitle(currentUid: String): String {
        if (isGroup && groupName.isNotBlank()) return groupName
        val peerUid = memberUids.firstOrNull { it != currentUid } ?: currentUid
        return memberNames[peerUid]?.takeIf { it.isNotBlank() } ?: "Messenger Chat"
    }

    fun peerUid(currentUid: String): String =
        memberUids.firstOrNull { it != currentUid } ?: currentUid

    fun displayAvatar(currentUid: String): String {
        if (isGroup) return ""
        return memberAvatars[peerUid(currentUid)].orEmpty()
    }
}

data class MessengerMessage(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val senderUid: String = "",
    val senderName: String = "",
    val text: String = "",
    val mediaData: String = "",
    val mediaType: String = "TEXT", // TEXT, PHOTO, VOICE, POLL, CALL, STICKER
    val voiceDurationSec: Int = 0,
    val replyToPreview: String = "",
    val reactions: Map<String, String> = emptyMap(),
    val starredByUids: List<String> = emptyList(),
    val pollQuestion: String = "",
    val pollOptions: List<String> = emptyList(),
    val pollVotes: Map<String, Int> = emptyMap(),
    val vanish: Boolean = false,
    val unsent: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

data class MessengerCall(
    @DocumentId val id: String = "",
    val callerUid: String = "",
    val callerName: String = "",
    val callerAvatar: String = "",
    val calleeUid: String = "",
    val calleeName: String = "",
    val calleeAvatar: String = "",
    val participantUids: List<String> = emptyList(),
    val chatId: String = "",
    val callType: String = "AUDIO", // AUDIO or VIDEO
    val status: String = "RINGING", // RINGING, ACTIVE, ENDED, MISSED, DECLINED
    val durationSec: Int = 0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

data class MessengerStory(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorAvatar: String = "",
    val caption: String = "",
    val mediaData: String = "",
    val pollQuestion: String = "",
    val pollOptionA: String = "",
    val pollOptionB: String = "",
    val pollVotes: Map<String, String> = emptyMap(),
    val sliderEmoji: String = "❤️",
    val sliderScores: Map<String, Long> = emptyMap(),
    val accentHex: String = "#0084FF",
    val viewedByUids: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

sealed interface AiAssistUiState {
    data object Idle : AiAssistUiState
    data class Streaming(val partialText: String) : AiAssistUiState
    data class Success(val resultText: String) : AiAssistUiState
    data class Error(val message: String) : AiAssistUiState
}
