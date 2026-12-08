package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class FeedFilter(val label: String) {
    FOR_YOU("For You"),
    FOLLOWING("Following"),
    FRIENDS("Friends"),
}

enum class VideoQualityOption(val label: String, val badge: String) {
    AUTO("Auto", "Auto"),
    HD_1080("1080p HD", "1080p"),
    SD_720("720p", "720p"),
    SAVER_480("480p Saver", "480p"),
}

enum class FeedCategory(val label: String) {
    ALL("All"),
    VIDEOS("Videos"),
    PHOTOS("Photos"),
    POLLS("Polls"),
    QUOTES("Quotes"),
}

enum class AccountType(val label: String) {
    PERSONAL("Personal"),
    CREATOR("Creator"),
    BUSINESS("Business"),
}

enum class LumoraFilterPreset(val label: String) {
    NORMAL("Normal"),
    CLARENDON("Clarendon"),
    GINGHAM("Gingham"),
    MOON("Moon"),
    LARK("Lark"),
    REYES("Reyes"),
    JUNO("Juno"),
    SLUMBER("Slumber"),
    ADEN("Aden"),
}

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "",
    val pronouns: String = "",
    val bio: String = "",
    val category: String = "",
    val websiteUrl: String = "",
    val extraLinks: List<String> = emptyList(),
    val avatarData: String = "",
    val coverPhotoData: String = "",
    val coverPreset: String = "AURORA_GLASS",
    val coverBlurLevel: Long = 0L,
    val coverScrimAlpha: Long = 35L,
    val profileTheme: String = "Aurora",
    val avatarFrame: String = "AuroraHalo",
    val musicAnthemTitle: String = "",
    val musicAnthemArtist: String = "",
    val moodEmoji: String = "",
    val moodLabel: String = "",
    val profileViewsCount: Long = 0L,
    val accountType: String = "PERSONAL",
    val visibility: String = "PUBLIC",
    val privateAccount: Boolean = false,
    val verified: Boolean = false,
    val suspended: Boolean = false,
    val suspendedReason: String = "",
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val postsCount: Long = 0L,
    val repostsCount: Long = 0L,
    val activeNoteText: String = "",
    val activeNoteMusic: String = "",
    val activeNoteAudience: String = "FOLLOWERS",
    val onlineStatus: Boolean = true,
    @ServerTimestamp val lastActiveAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PrivateUserSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val activityStatusEnabled: Boolean = true,
    val readReceiptsEnabled: Boolean = true,
    val hideLikeCountsDefault: Boolean = false,
    val dataSaverEnabled: Boolean = false,
    val highQualityUploads: Boolean = true,
    val captionsEnabled: Boolean = true,
    val twoFactorEnabled: Boolean = false,
    val dailyLimitMinutes: Long = 60L,
    val languageCode: String = "en",
    val hiddenWords: List<String> = emptyList(),
    val closeFriendIds: List<String> = emptyList(),
    val favoriteIds: List<String> = emptyList(),
    val blockedIds: List<String> = emptyList(),
    val restrictedIds: List<String> = emptyList(),
    val mutedIds: List<String> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val notifyLikes: Boolean = true,
    val notifyComments: Boolean = true,
    val notifyFollows: Boolean = true,
    val notifyMessages: Boolean = true,
    val notifyLive: Boolean = true,
    val commentControlDefault: String = "EVERYONE",
    val allowDownloadDefault: Boolean = true,
    val loginHistory: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Post(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val authorDisplayName: String = "",
    val authorAvatar: String = "",
    val authorVerified: Boolean = false,
    val collaboratorUsername: String = "",
    val postType: String = "PHOTO",
    val mediaUrls: List<String> = emptyList(),
    val caption: String = "",
    val location: String = "",
    val musicTitle: String = "",
    val musicArtist: String = "",
    val filterName: String = "Normal",
    val aspectRatio: String = "1:1",
    val altText: String = "",
    val taggedUsers: List<String> = emptyList(),
    val hashtags: List<String> = emptyList(),
    val visibility: String = "PUBLIC",
    val hideLikeCount: Boolean = false,
    val commentsDisabled: Boolean = false,
    val pinned: Boolean = false,
    val paidPartnership: Boolean = false,
    val quotedPostId: String = "",
    val quotedAuthorUsername: String = "",
    val quotedCaption: String = "",
    val repostOfPostId: String = "",
    val repostAuthorUsername: String = "",
    val repostsCount: Long = 0L,
    val pollQuestion: String = "",
    val pollOptions: List<String> = emptyList(),
    val pollVoteCounts: List<Long> = emptyList(),
    val pollVoterIds: List<String> = emptyList(),
    val featuredSpotlight: Boolean = false,
    val trendingPinned: Boolean = false,
    val category: String = "Entertainment",
    val videoCoverData: String = "",
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 0L,
    val soundEffectName: String = "",
    val videoEffectName: String = "None",
    val greenScreenStyle: String = "",
    val allowDownload: Boolean = true,
    val allowDuet: Boolean = true,
    val allowStitch: Boolean = true,
    val duetOfPostId: String = "",
    val duetAuthorUsername: String = "",
    val stitchOfPostId: String = "",
    val stitchAuthorUsername: String = "",
    val commentControl: String = "EVERYONE",
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val sharesCount: Long = 0L,
    val savesCount: Long = 0L,
    val viewsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PostLike(
    @DocumentId val id: String = "",
    val postId: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "",
    val avatarData: String = "",
    val reactionEmoji: String = "❤️",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CommentItem(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val authorAvatar: String = "",
    val authorVerified: Boolean = false,
    val parentCommentId: String = "",
    val text: String = "",
    val pinned: Boolean = false,
    val likesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StoryItem(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val authorAvatar: String = "",
    val authorVerified: Boolean = false,
    val mediaData: String = "",
    val mediaType: String = "TEXT",
    val textOverlay: String = "",
    val backgroundStyle: String = "AURORA",
    val musicTitle: String = "",
    val audience: String = "PUBLIC",
    val stickerType: String = "NONE",
    val stickerPrompt: String = "",
    val stickerOptionA: String = "",
    val stickerOptionB: String = "",
    val stickerVotesA: Long = 0L,
    val stickerVotesB: Long = 0L,
    val stickerSliderAvg: Long = 75L,
    val stickerLinkUrl: String = "",
    val archived: Boolean = false,
    val viewsCount: Long = 0L,
    val likesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class HighlightItem(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val title: String = "",
    val coverData: String = "",
    val storyIds: List<String> = emptyList(),
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FollowRecord(
    @DocumentId val id: String = "",
    val followerId: String = "",
    val followerUsername: String = "",
    val followerAvatar: String = "",
    val targetId: String = "",
    val targetUsername: String = "",
    val targetAvatar: String = "",
    val status: String = "FOLLOWING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatThread(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val memberNames: List<String> = emptyList(),
    val title: String = "",
    val groupChat: Boolean = false,
    val folder: String = "PRIMARY",
    val themeName: String = "Messenger",
    val quickEmoji: String = "👍",
    val nicknames: Map<String, String> = emptyMap(),
    val deliveredToUids: List<String> = emptyList(),
    val seenByUids: List<String> = emptyList(),
    val lastMessageId: String = "",
    val vanishMode: Boolean = false,
    val pinnedByUids: List<String> = emptyList(),
    val mutedByUids: List<String> = emptyList(),
    val lastMessageText: String = "",
    val lastMessageSenderId: String = "",
    val typingUids: List<String> = emptyList(),
    val activeCallType: String = "NONE",
    val activeCallHostId: String = "",
    val activeCallStatus: String = "IDLE",
    val activeCallId: String = "",
    val activeCallStartedAt: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val chatId: String = "",
    val memberUids: List<String> = emptyList(),
    val senderId: String = "",
    val senderUsername: String = "",
    val text: String = "",
    val messageType: String = "TEXT",
    val mediaData: String = "",
    val voiceDurationSec: Long = 0L,
    val sharedPostId: String = "",
    val replyToPreview: String = "",
    val reactionEmoji: String = "",
    val edited: Boolean = false,
    val unsent: Boolean = false,
    val forwarded: Boolean = false,
    val vanish: Boolean = false,
    val deliveredToUids: List<String> = emptyList(),
    val seenByUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SavedCollection(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val postIds: List<String> = emptyList(),
    val coverData: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DraftItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val postType: String = "PHOTO",
    val caption: String = "",
    val location: String = "",
    val musicTitle: String = "",
    val filterName: String = "Normal",
    val visibility: String = "PUBLIC",
    val scheduledLabel: String = "",
    val mediaData: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val recipientId: String = "",
    val actorId: String = "",
    val actorUsername: String = "",
    val actorAvatar: String = "",
    val type: String = "LIKE",
    val message: String = "",
    val targetPostId: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BroadcastChannel(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val creatorUsername: String = "",
    val creatorAvatar: String = "",
    val creatorVerified: Boolean = false,
    val name: String = "",
    val description: String = "",
    val membersCount: Long = 1L,
    val visibility: String = "PUBLIC",
    val lastUpdateText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChannelUpdate(
    @DocumentId val id: String = "",
    val channelId: String = "",
    val creatorId: String = "",
    val text: String = "",
    val pollQuestion: String = "",
    val pollOptionA: String = "",
    val pollOptionB: String = "",
    val votesA: Long = 0L,
    val votesB: Long = 0L,
    val reactionsCount: Long = 0L,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CommunityEvent(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val creatorUsername: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "Design",
    val itemType: String = "COMMUNITY",
    val eventDateLabel: String = "",
    val eventLocation: String = "",
    val membersCount: Long = 1L,
    val goingCount: Long = 0L,
    val interestedCount: Long = 0L,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ModerationReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetType: String = "POST",
    val targetId: String = "",
    val reason: String = "",
    val status: String = "OPEN",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PlatformAnnouncement(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val title: String = "",
    val body: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdminRecord(
    @DocumentId val id: String = "",
    val targetUid: String = "",
    val email: String = "",
    val addedByUid: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PlatformConfig(
    @DocumentId val id: String = "global",
    val broadcastBannerEnabled: Boolean = false,
    val broadcastBannerText: String = "",
    val broadcastBannerLevel: String = "INFO",
    val bannerImageUrl: String = "",
    val bannerActionTag: String = "",
    val managedCategories: List<String> = listOf(
        "Comedy", "Music", "Dance", "Vlog", "Tech", "Gaming", "Food", "Sports", "Education", "Travel",
    ),
    val defaultVideoQuality: String = "Auto",
    val postingEnabled: Boolean = true,
    val signupsEnabled: Boolean = true,
    val maintenanceMessage: String = "",
    val latestVersionCode: Int = 0,
    val latestVersionName: String = "",
    val updateNotes: String = "",
    val updateDownloadUrl: String = "",
    val forceUpdate: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

sealed interface UploadTaskState {
    data object Idle : UploadTaskState
    data class InProgress(
        val progress: Int,
        val stageLabel: String,
        val previewData: String = "",
        val modeLabel: String = "Post",
    ) : UploadTaskState
    data class Success(val message: String) : UploadTaskState
    data class Failed(val error: String) : UploadTaskState
}


