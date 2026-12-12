package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val displayName: String = "BanglaTok Creator",
    val handle: String = "creator",
    val bio: String = "Creating short stories & vibes on BanglaTok.",
    val avatarData: String = "",
    val coverPreset: String = "aurora",
    val moodNote: String = "",
    val moodEmoji: String = "✨",
    val voiceBioText: String = "",
    val voiceBioDurationSec: Int = 0,
    val highlights: List<String> = emptyList(),
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val totalLikes: Int = 0,
    val verified: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VideoPost(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorHandle: String = "",
    val authorAvatar: String = "",
    val caption: String = "",
    val hashtags: List<String> = emptyList(),
    val mediaData: String = "",
    val mediaType: String = "CARD",
    val filterPreset: String = "ORIGINAL",
    val stickerText: String = "",
    val soundId: String = "bt_original_beat",
    val soundTitle: String = "Original Sound · BanglaTok",
    val challengeTag: String = "",
    val accentHex: String = "#FF2D78",
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val savesCount: Int = 0,
    val viewsCount: Int = 1,
    val likedByUids: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PostComment(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val text: String = "",
    val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StoryItem(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorAvatar: String = "",
    val caption: String = "",
    val mediaData: String = "",
    val musicTitle: String = "Dhaka Midnight Lo-Fi",
    val pollQuestion: String = "",
    val pollOptionA: String = "",
    val pollOptionB: String = "",
    val pollVotes: Map<String, String> = emptyMap(),
    val sliderEmoji: String = "🔥",
    val sliderScores: Map<String, Long> = emptyMap(),
    val accentHex: String = "#7C3AED",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatThread(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    val memberAvatars: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastSenderUid: String = "",
    val themeName: String = "BanglaTok Neon",
    val customWallpaperData: String = "",
    val wallpaperBlur: Int = 6,
    val wallpaperDim: Int = 36,
    val bubbleStyle: String = "ROUNDED",
    val customBubbleStartHex: String = "",
    val customBubbleEndHex: String = "",
    val pinnedMessageId: String = "",
    val pinnedMessagePreview: String = "",
    val streakDays: Long = 0L,
    val lastStreakDayKey: String = "",
    val vanishMode: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    fun peerUid(currentUid: String): String =
        memberUids.firstOrNull { it != currentUid } ?: currentUid

    fun peerName(currentUid: String): String {
        val peer = peerUid(currentUid)
        return memberNames[peer]?.takeIf { it.isNotBlank() } ?: "BanglaTok Friend"
    }

    fun peerAvatar(currentUid: String): String {
        val peer = peerUid(currentUid)
        return memberAvatars[peer].orEmpty()
    }
}

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val senderUid: String = "",
    val senderName: String = "",
    val text: String = "",
    val mediaData: String = "",
    val mediaType: String = "TEXT",
    val replyToPreview: String = "",
    val reactions: Map<String, String> = emptyMap(),
    val starredByUids: List<String> = emptyList(),
    val pollQuestion: String = "",
    val pollOptions: List<String> = emptyList(),
    val pollVotes: Map<String, Int> = emptyMap(),
    val vanish: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    @get:com.google.firebase.firestore.Exclude
    val senderUsername: String
        get() = senderName

    @get:com.google.firebase.firestore.Exclude
    val messageType: String
        get() = if (mediaType == "PHOTO") "IMAGE" else mediaType
}

@Keep
@IgnoreExtraProperties
data class SavedCollection(
    @DocumentId val id: String = "",
    val name: String = "Favorites",
    val emoji: String = "⭐",
    val postIds: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WatchHistoryEntry(
    @DocumentId val id: String = "",
    val postId: String = "",
    val caption: String = "",
    val authorName: String = "",
    val soundTitle: String = "",
    val accentHex: String = "#FF2D78",
    val watchedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CreatorDraft(
    @DocumentId val id: String = "",
    val caption: String = "",
    val mediaData: String = "",
    val filterPreset: String = "ORIGINAL",
    val stickerText: String = "",
    val soundId: String = "bt_dhaka_pulse",
    val soundTitle: String = "Dhaka Pulse · BanglaTok Beat",
    val challengeTag: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

data class SoundTrackItem(
    val id: String,
    val title: String,
    val artist: String,
    val bpm: Int,
    val durationLabel: String,
    val moodTag: String,
    val accentHex: String,
)

data class WeeklyChallengeItem(
    val id: String,
    val tag: String,
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val subtitleBn: String,
    val rewardBadge: String,
    val accentHex: String,
)

enum class CreatorLevel(
    val labelEn: String,
    val labelBn: String,
    val minScore: Int,
    val badgeEmoji: String,
) {
    RISING("Rising Creator", "রাইজিং ক্রিয়েটর", 0, "🌱"),
    PRO("Pro Creator", "প্রো ক্রিয়েটর", 20, "⚡"),
    STAR("BanglaTok Star", "বাংলাটক স্টার", 100, "🌟"),
    LEGEND("Hall of Legend", "লিজেন্ড ক্রিয়েটর", 350, "👑");

    companion object {
        fun forScore(score: Int): CreatorLevel =
            entries.lastOrNull { score >= it.minScore } ?: RISING
    }
}

sealed interface AiTextUiState {
    data object Idle : AiTextUiState
    data object Loading : AiTextUiState
    data class Streaming(val text: String) : AiTextUiState
    data class Success(val text: String) : AiTextUiState
    data class Error(val message: String) : AiTextUiState
}

enum class MediaFilterPreset(
    val id: String,
    val labelEn: String,
    val labelBn: String,
) {
    ORIGINAL("ORIGINAL", "Original", "অরিজিনাল"),
    CINEMA("CINEMA", "Cinema", "সিনেমা"),
    NEON("NEON", "Neon Glow", "নিওন গ্লো"),
    WARM("WARM", "Golden Warm", "গোল্ডেন ওয়ার্ম"),
    BW("BW", "Noir B&W", "সাদা-কালো");

    companion object {
        fun fromId(raw: String): MediaFilterPreset =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: ORIGINAL
    }
}

object BanglaTokCatalog {
    val sounds: List<SoundTrackItem> = listOf(
        SoundTrackItem("bt_dhaka_pulse", "Dhaka Midnight Pulse", "BanglaTok Studio", 118, "0:32", "Lo-Fi", "#00E5FF"),
        SoundTrackItem("bt_shonar_beat", "Shonar Bangla Trap", "Padma Beats", 128, "0:28", "Trending", "#FF2D78"),
        SoundTrackItem("bt_monsoon_flute", "Borsha Banshi Chill", "Sylhet Acoustic", 92, "0:40", "Chill", "#10B981"),
        SoundTrackItem("bt_rickshaw_funk", "Rickshaw Neon Funk", "Old Dhaka Club", 124, "0:25", "Dance", "#8B5CF6"),
        SoundTrackItem("bt_pohela_dhol", "Utshob Dhol Remix", "Bengal Folk Lab", 132, "0:35", "Festival", "#F59E0B"),
    )

    val weeklyChallenges: List<WeeklyChallengeItem> = listOf(
        WeeklyChallengeItem(
            id = "ch_neon_dhaka",
            tag = "#NeonBanglaVibes",
            titleEn = "Neon Bangla Vibes",
            titleBn = "নিওন বাংলা ভাইবস",
            subtitleEn = "Show your city lights, rain moods, or evening chai clips",
            subtitleBn = "শহরের আলো, বৃষ্টির মুড বা সন্ধ্যার চায়ের ভিডিও শেয়ার করুন",
            rewardBadge = "Neon Crown",
            accentHex = "#FF2D78",
        ),
        WeeklyChallengeItem(
            id = "ch_60s_craft",
            tag = "#60sCreatorStory",
            titleEn = "60s Creator Story",
            titleBn = "৬০ সেকেন্ডের গল্প",
            subtitleEn = "Share a mini story, comedy skit, or behind-the-scenes moment",
            subtitleBn = "ছোট গল্প, কমেডি বা বিহাইন্ড-দ্য-সিন মুহূর্ত শেয়ার করুন",
            rewardBadge = "Story Master",
            accentHex = "#00E5FF",
        ),
        WeeklyChallengeItem(
            id = "ch_street_food",
            tag = "#BanglaTasteTour",
            titleEn = "Bangla Taste Tour",
            titleBn = "বাংলা টেস্ট ট্যুর",
            subtitleEn = "Fuchka, biriyani, or home-cooked magic in crisp Cinema filter",
            subtitleBn = "ফুচকা, বিরিয়ানি বা ঘরের খাবারের সেরা ক্লিপ দিন",
            rewardBadge = "Taste Star",
            accentHex = "#F59E0B",
        ),
    )
}
