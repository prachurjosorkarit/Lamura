package com.example.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CloudSqlVideoRepository
import com.example.data.LumoraCommunityRepository
import com.example.data.LumoraRepository
import com.example.data.model.AdminRecord
import com.example.data.model.BroadcastChannel
import com.example.data.model.ChannelUpdate
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.CommentItem
import com.example.data.model.CommunityEvent
import com.example.data.model.DraftItem
import com.example.data.model.FeedCategory
import com.example.data.model.FeedFilter
import com.example.data.model.FollowRecord
import com.example.data.model.HighlightItem
import com.example.data.model.ModerationReport
import com.example.data.model.NotificationItem
import com.example.data.model.PlatformAnnouncement
import com.example.data.model.PlatformConfig
import com.example.data.model.Post
import com.example.data.model.PostLike
import com.example.data.model.PrivateUserSettings
import com.example.data.model.PublicProfile
import com.example.data.model.SavedCollection
import com.example.data.model.StoryItem
import com.example.data.model.UiState
import com.example.data.model.UploadTaskState
import kotlinx.coroutines.delay
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class LumoraViewModel(
    private val repo: LumoraRepository,
    private val communityRepo: LumoraCommunityRepository,
    private val videoRepo: CloudSqlVideoRepository,
    val currentUserId: String,
) : ViewModel() {

    private val _videoStorageBackendLabel = MutableStateFlow(videoRepo.storageBackendLabel)
    val videoStorageBackendLabelFlow: StateFlow<String> = _videoStorageBackendLabel.asStateFlow()

    val videoStorageBackendLabel: String
        get() = videoRepo.storageBackendLabel

    val activeCloudSqlUrl: String
        get() = videoRepo.activeCloudSqlBaseUrl

    fun updateCloudSqlEndpoint(url: String) {
        videoRepo.updateCloudSqlEndpoint(url)
        _videoStorageBackendLabel.value = videoRepo.storageBackendLabel
    }

    fun testCloudSqlEndpoint(url: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = videoRepo.testCloudSqlConnection(url)
            _isBusy.value = false
            res.onSuccess { msg -> showToast(msg) }
                .onFailure { err -> showToast(err.localizedMessage ?: "Cloud SQL connection check failed") }
        }
    }

    private val bootstrappedAdminEmails = setOf(
        "prachurjosorkarporosh@gmail.com",
        "sorkarporosh6@gmail.com",
    )

    private val isBootstrappedAdmin: Boolean
        get() {
            val u = Firebase.auth.currentUser
            val email = u?.email?.lowercase().orEmpty()
            return email in bootstrappedAdminEmails && u?.isEmailVerified == true
        }

    val isAdminState: StateFlow<Boolean> = combine(
        communityRepo.observeDynamicAdminByUid(currentUserId),
        communityRepo.observeDynamicAdminByEmail(Firebase.auth.currentUser?.email.orEmpty(), currentUserId),
    ) { byUid, byEmail ->
        isBootstrappedAdmin || byUid || (byEmail && Firebase.auth.currentUser?.isEmailVerified == true)
    }.toSafeList("isAdminState", isBootstrappedAdmin)

    val isAdminUser: Boolean
        get() = isBootstrappedAdmin || isAdminState.value

    fun isKnownAdmin(userId: String): Boolean {
        if (userId.isBlank()) return false
        if (userId == currentUserId && isAdminState.value) return true
        return adminRoster.value.any { it.targetUid.isNotBlank() && it.targetUid == userId }
    }

    private fun <T> Flow<T>.toSafeUiState(tag: String, fallbackError: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w("LumoraVM", "Error in $tag", root)
                emit(UiState.Error(root.message ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )

    private fun <T> Flow<T>.toSafeList(tag: String, defaultVal: T): StateFlow<T> =
        catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            Log.w("LumoraVM", "Stream warning in $tag: ${(fsErr ?: error).message}")
            emit(defaultVal)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = defaultVal,
        )

    // ==================== CORE REALTIME STREAMS ====================

    val ownProfileState: StateFlow<UiState<PublicProfile?>> =
        repo.observeOwnProfile(currentUserId).toSafeUiState("ownProfile", "Could not load profile")

    val publicProfiles: StateFlow<List<PublicProfile>> =
        repo.observePublicProfiles(currentUserId).toSafeList("publicProfiles", emptyList())

    val privateSettings: StateFlow<PrivateUserSettings?> =
        repo.observePrivateSettings(currentUserId).toSafeList("privateSettings", null)

    val feedPostsState: StateFlow<UiState<List<Post>>> =
        repo.observePublicPosts(currentUserId).toSafeUiState("publicPosts", "Failed to load feed")

    val ownPosts: StateFlow<List<Post>> =
        repo.observeOwnPosts(currentUserId).toSafeList("ownPosts", emptyList())

    val publicStories: StateFlow<List<StoryItem>> =
        repo.observePublicStories(currentUserId).toSafeList("publicStories", emptyList())

    val ownStories: StateFlow<List<StoryItem>> =
        repo.observeOwnStories(currentUserId).toSafeList("ownStories", emptyList())

    val highlights: StateFlow<List<HighlightItem>> =
        repo.observePublicHighlights(currentUserId).toSafeList("highlights", emptyList())

    val following: StateFlow<List<FollowRecord>> =
        repo.observeFollowing(currentUserId).toSafeList("following", emptyList())

    val followers: StateFlow<List<FollowRecord>> =
        repo.observeFollowers(currentUserId).toSafeList("followers", emptyList())

    val savedCollections: StateFlow<List<SavedCollection>> =
        repo.observeSavedCollections(currentUserId).toSafeList("collections", emptyList())

    val drafts: StateFlow<List<DraftItem>> =
        repo.observeDrafts(currentUserId).toSafeList("drafts", emptyList())

    val notifications: StateFlow<List<NotificationItem>> =
        repo.observeNotifications(currentUserId).toSafeList("notifications", emptyList())

    val chats: StateFlow<List<ChatThread>> =
        communityRepo.observeChats(currentUserId).toSafeList("chats", emptyList())

    val channels: StateFlow<List<BroadcastChannel>> =
        communityRepo.observeChannels(currentUserId).toSafeList("channels", emptyList())

    val communities: StateFlow<List<CommunityEvent>> =
        communityRepo.observeCommunities(currentUserId).toSafeList("communities", emptyList())

    val announcements: StateFlow<List<PlatformAnnouncement>> =
        communityRepo.observeAnnouncements(currentUserId).toSafeList("announcements", emptyList())

    val reports: StateFlow<List<ModerationReport>> = isAdminState
        .flatMapLatest { admin -> communityRepo.observeReports(currentUserId, admin) }
        .toSafeList("reports", emptyList())

    val adminRoster: StateFlow<List<AdminRecord>> = isAdminState
        .flatMapLatest { admin ->
            if (admin) communityRepo.observeAdminRoster(currentUserId) else flowOf(emptyList())
        }
        .toSafeList("adminRoster", emptyList())

    val platformConfig: StateFlow<PlatformConfig> =
        communityRepo.observePlatformConfig(currentUserId).toSafeList("platformConfig", PlatformConfig())

    val allPostsForAdmin: StateFlow<List<Post>> = isAdminState
        .flatMapLatest { admin ->
            if (admin) repo.observeAllPostsForAdmin(currentUserId) else flowOf(emptyList())
        }
        .toSafeList("allPostsForAdmin", emptyList())

    val allStoriesForAdmin: StateFlow<List<StoryItem>> = isAdminState
        .flatMapLatest { admin ->
            if (admin) repo.observeAllStoriesForAdmin(currentUserId) else flowOf(emptyList())
        }
        .toSafeList("allStoriesForAdmin", emptyList())

    private val _uploadState = MutableStateFlow<UploadTaskState>(UploadTaskState.Idle)
    val uploadState: StateFlow<UploadTaskState> = _uploadState.asStateFlow()

    private val _activeCallChatId = MutableStateFlow<String?>(null)
    val activeCallChatId: StateFlow<String?> = _activeCallChatId.asStateFlow()

    private val _activeCallType = MutableStateFlow("NONE")
    val activeCallType: StateFlow<String> = _activeCallType.asStateFlow()

    val incomingCallChat: StateFlow<ChatThread?> = combine(chats, _activeCallChatId) { list, activeId ->
        list.firstOrNull { chat ->
            chat.id != activeId &&
                chat.activeCallType != "NONE" &&
                chat.activeCallStatus == "RINGING" &&
                chat.activeCallHostId.isNotBlank() &&
                chat.activeCallHostId != currentUserId
        }
    }.toSafeList("incomingCallChat", null)

    // ==================== FOCUSED SUB-STREAMS ====================

    private val _activeCommentPostId = MutableStateFlow<String?>(null)
    val activePostComments: StateFlow<List<CommentItem>> = _activeCommentPostId
        .flatMapLatest { postId ->
            if (postId.isNullOrBlank()) flowOf(emptyList())
            else repo.observePostComments(postId, currentUserId)
        }
        .toSafeList("postComments", emptyList())

    private val _activeLikesPostId = MutableStateFlow<String?>(null)
    val activePostLikes: StateFlow<List<PostLike>> = _activeLikesPostId
        .flatMapLatest { postId ->
            if (postId.isNullOrBlank()) flowOf(emptyList())
            else repo.observePostLikes(postId, currentUserId)
        }
        .toSafeList("postLikes", emptyList())

    private val _activeChatId = MutableStateFlow<String?>(null)
    val activeChatMessages: StateFlow<List<ChatMessage>> = _activeChatId
        .flatMapLatest { chatId ->
            if (chatId.isNullOrBlank()) flowOf(emptyList())
            else communityRepo.observeMessages(chatId, currentUserId)
        }
        .toSafeList("chatMessages", emptyList())

    private val _activeChannelId = MutableStateFlow<String?>(null)
    val activeChannelUpdates: StateFlow<List<ChannelUpdate>> = _activeChannelId
        .flatMapLatest { channelId ->
            if (channelId.isNullOrBlank()) flowOf(emptyList())
            else communityRepo.observeChannelUpdates(channelId, currentUserId)
        }
        .toSafeList("channelUpdates", emptyList())

    // ==================== UI TRANSIENT STATE ====================

    private val _feedFilter = MutableStateFlow(FeedFilter.FOR_YOU)
    val feedFilter: StateFlow<FeedFilter> = _feedFilter.asStateFlow()

    private val _feedCategory = MutableStateFlow(FeedCategory.ALL)
    val feedCategory: StateFlow<FeedCategory> = _feedCategory.asStateFlow()

    private val _likedPostIds = MutableStateFlow<Set<String>>(emptySet())
    val likedPostIds: StateFlow<Set<String>> = _likedPostIds.asStateFlow()

    private val _userPostReactions = MutableStateFlow<Map<String, String>>(emptyMap())
    val userPostReactions: StateFlow<Map<String, String>> = _userPostReactions.asStateFlow()

    private val _seenStoryIds = MutableStateFlow<Set<String>>(emptySet())
    val seenStoryIds: StateFlow<Set<String>> = _seenStoryIds.asStateFlow()

    private val _savedAudioTitles = MutableStateFlow<Set<String>>(emptySet())
    val savedAudioTitles: StateFlow<Set<String>> = _savedAudioTitles.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val visitedProfileIds = mutableSetOf<String>()

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun setFeedFilter(filter: FeedFilter) {
        _feedFilter.value = filter
    }

    fun setFeedCategory(category: FeedCategory) {
        _feedCategory.value = category
    }

    fun openPostComments(postId: String?) {
        _activeCommentPostId.value = postId
    }

    fun openPostLikes(postId: String?) {
        _activeLikesPostId.value = postId
    }

    fun selectChat(chatId: String?) {
        _activeChatId.value = chatId
    }

    fun selectChannel(channelId: String?) {
        _activeChannelId.value = channelId
    }

    fun markStorySeen(storyId: String) {
        _seenStoryIds.value = _seenStoryIds.value + storyId
        viewModelScope.launch {
            repo.interactWithStory(storyId, mapOf("viewsCount" to FieldValue.increment(1L)))
        }
    }

    fun toggleSavedAudio(title: String) {
        if (title.isBlank()) return
        val next = if (_savedAudioTitles.value.contains(title)) {
            showToast("Removed audio from saved")
            _savedAudioTitles.value - title
        } else {
            showToast("Audio saved")
            _savedAudioTitles.value + title
        }
        _savedAudioTitles.value = next
    }

    fun currentProfileOrFallback(): PublicProfile {
        val loaded = (ownProfileState.value as? UiState.Success)?.data
        if (loaded != null) return loaded
        val user = Firebase.auth.currentUser
        val sanitized = user?.displayName?.lowercase()?.replace(Regex("[^a-z0-9_]"), "")?.take(20).orEmpty()
        val safeHandle = if (sanitized.length >= 2) sanitized else "banglatok_${currentUserId.take(6)}"
        return PublicProfile(
            id = currentUserId,
            userId = currentUserId,
            username = safeHandle,
            displayName = user?.displayName?.ifBlank { safeHandle } ?: "BanglaTok Creator",
            avatarData = user?.photoUrl?.toString().orEmpty(),
        )
    }

    // ==================== PROFILE & ONBOARDING ACTIONS ====================

    fun saveProfile(
        username: String,
        displayName: String,
        pronouns: String,
        bio: String,
        category: String,
        websiteUrl: String,
        avatarData: String,
        accountType: String,
        privateAccount: Boolean,
        isNewProfile: Boolean,
        onComplete: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.createOrUpdateProfile(
                username = username,
                displayName = displayName,
                pronouns = pronouns,
                bio = bio,
                category = category,
                websiteUrl = websiteUrl,
                avatarData = avatarData,
                accountType = accountType,
                privateAccount = privateAccount,
                email = Firebase.auth.currentUser?.email,
                isNewProfile = isNewProfile,
            )
            _isBusy.value = false
            res.onSuccess {
                showToast(if (isNewProfile) "Welcome to BanglaTok!" else "Profile updated")
                onComplete()
            }.onFailure {
                showToast(it.localizedMessage ?: "Failed to save profile")
            }
        }
    }

    fun updateActiveNote(text: String, music: String, audience: String) {
        viewModelScope.launch {
            repo.updateActiveNote(text, music, audience)
                .onSuccess { showToast(if (text.isBlank()) "Note cleared" else "24h Note shared") }
                .onFailure { showToast(it.localizedMessage ?: "Could not update note") }
        }
    }

    fun saveCoverStudio(
        coverPhotoData: String,
        coverPreset: String,
        coverBlurLevel: Long,
        coverScrimAlpha: Long,
        profileTheme: String,
        avatarFrame: String,
        onComplete: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.updateProfileCoverStudio(
                coverPhotoData = coverPhotoData,
                coverPreset = coverPreset,
                coverBlurLevel = coverBlurLevel,
                coverScrimAlpha = coverScrimAlpha,
                profileTheme = profileTheme,
                avatarFrame = avatarFrame,
            )
            _isBusy.value = false
            res.onSuccess {
                showToast("Profile cover & theme updated")
                onComplete()
            }.onFailure {
                showToast(it.localizedMessage ?: "Could not save cover look")
            }
        }
    }

    fun saveProfileAnthem(title: String, artist: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repo.updateProfileAnthem(title, artist)
                .onSuccess {
                    showToast(if (title.isBlank()) "Profile anthem cleared" else "Profile anthem updated")
                    onComplete()
                }
                .onFailure { showToast(it.localizedMessage ?: "Could not update anthem") }
        }
    }

    fun saveProfileMood(emoji: String, label: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repo.updateProfileMood(emoji, label)
                .onSuccess {
                    showToast(if (label.isBlank() && emoji.isBlank()) "Mood cleared" else "Live mood updated")
                    onComplete()
                }
                .onFailure { showToast(it.localizedMessage ?: "Could not update mood") }
        }
    }

    fun saveProfileExtraLinks(links: List<String>, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repo.updateProfileExtraLinks(links)
                .onSuccess {
                    showToast("Bio links updated")
                    onComplete()
                }
                .onFailure { showToast(it.localizedMessage ?: "Could not save links") }
        }
    }

    fun recordProfileView(targetUserId: String) {
        if (targetUserId.isBlank() || targetUserId == currentUserId) return
        if (!visitedProfileIds.add(targetUserId)) return
        viewModelScope.launch {
            repo.incrementProfileViews(targetUserId)
        }
    }

    fun togglePinPost(post: Post) {
        val nextPinned = !post.pinned
        if (nextPinned) {
            val currentPinnedCount = ownPosts.value.count { it.pinned && it.id != post.id }
            if (currentPinnedCount >= 3) {
                showToast("You can pin up to 3 posts in your showcase")
                return
            }
        }
        updatePostOwnerFields(
            postId = post.id,
            fields = mapOf("pinned" to nextPinned),
            message = if (nextPinned) "Pinned to profile showcase" else "Unpinned from profile",
        )
    }

    fun updateSettings(fields: Map<String, Any>, feedback: String? = null) {
        viewModelScope.launch {
            repo.updateSettings(fields)
                .onSuccess { feedback?.let { showToast(it) } }
                .onFailure { showToast(it.localizedMessage ?: "Failed to save setting") }
        }
    }

    fun recordRecentSearch(query: String) {
        val clean = query.trim().take(60)
        if (clean.isBlank()) return
        val existing = privateSettings.value?.recentSearches.orEmpty()
        val updated = (listOf(clean) + existing.filterNot { it.equals(clean, ignoreCase = true) }).take(20)
        updateSettings(mapOf("recentSearches" to updated))
    }

    fun clearRecentSearches() {
        updateSettings(mapOf("recentSearches" to emptyList<String>()), "Recent searches cleared")
    }

    fun toggleUserInPrivacyList(field: String, targetUid: String, addedMsg: String, removedMsg: String) {
        val s = privateSettings.value ?: return
        val list = when (field) {
            "closeFriendIds" -> s.closeFriendIds
            "favoriteIds" -> s.favoriteIds
            "blockedIds" -> s.blockedIds
            "restrictedIds" -> s.restrictedIds
            "mutedIds" -> s.mutedIds
            else -> return
        }
        val exists = list.contains(targetUid)
        val next = if (exists) list - targetUid else (list + targetUid).distinct().take(200)
        updateSettings(mapOf(field to next), if (exists) removedMsg else addedMsg)
    }

    // ==================== POSTS, LIKES, COMMENTS & SAVES ====================

    fun publishPost(
        postType: String,
        mediaUrls: List<String>,
        caption: String,
        location: String,
        musicTitle: String,
        musicArtist: String,
        filterName: String,
        aspectRatio: String,
        altText: String,
        taggedUsers: List<String>,
        collaboratorUsername: String,
        visibility: String,
        hideLikeCount: Boolean,
        commentsDisabled: Boolean,
        paidPartnership: Boolean,
        quotedPost: Post? = null,
        onPublished: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.createPost(
                author = currentProfileOrFallback(),
                postType = postType,
                mediaUrls = mediaUrls,
                caption = caption,
                location = location,
                musicTitle = musicTitle,
                musicArtist = musicArtist,
                filterName = filterName,
                aspectRatio = aspectRatio,
                altText = altText,
                taggedUsers = taggedUsers,
                collaboratorUsername = collaboratorUsername,
                visibility = visibility,
                hideLikeCount = hideLikeCount,
                commentsDisabled = commentsDisabled,
                paidPartnership = paidPartnership,
                quotedPost = quotedPost,
            )
            _isBusy.value = false
            res.onSuccess {
                showToast(if (postType == "REEL") "Reel published to BanglaTok" else "Post shared to BanglaTok")
                onPublished()
            }.onFailure {
                showToast(it.localizedMessage ?: "Failed to publish")
            }
        }
    }

    fun clearUploadState() {
        _uploadState.value = UploadTaskState.Idle
    }

    private val viewedPostIds = mutableSetOf<String>()

    fun recordVideoView(post: Post) {
        if (post.id.isBlank() || !viewedPostIds.add(post.id)) return
        viewModelScope.launch {
            repo.incrementPostCounter(post.id, "viewsCount")
        }
    }

    fun recordVideoShareOrDownload(post: Post, isDownload: Boolean) {
        if (isDownload && !post.allowDownload && post.authorId != currentUserId) {
            showToast("Creator disabled downloads for this video")
            return
        }
        viewModelScope.launch {
            repo.incrementPostCounter(post.id, "sharesCount")
            showToast(if (isDownload) "Video link saved for offline access" else "Video link ready to share")
        }
    }

    fun recordLoginHistoryEntry(deviceLabel: String) {
        if (deviceLabel.isBlank()) return
        val existing = privateSettings.value?.loginHistory.orEmpty()
        if (existing.firstOrNull() == deviceLabel) return
        val updated = (listOf(deviceLabel.trim().take(120)) + existing).distinct().take(20)
        updateSettings(mapOf("loginHistory" to updated))
    }

    private fun dispatchMentionNotifications(text: String, postId: String, contextLabel: String) {
        val mentions = Regex("@([A-Za-z0-9_.]{2,30})").findAll(text)
            .map { it.groupValues[1].lowercase() }
            .distinct()
            .take(5)
            .toList()
        if (mentions.isEmpty()) return
        val actor = currentProfileOrFallback()
        val profiles = publicProfiles.value
        viewModelScope.launch {
            mentions.forEach { handle ->
                val target = profiles.firstOrNull { it.username.equals(handle, ignoreCase = true) }
                if (target != null && target.userId != currentUserId) {
                    runCatching {
                        repo.sendNotification(
                            recipientId = target.userId,
                            actor = actor,
                            type = "MENTION",
                            message = "mentioned you in $contextLabel",
                            targetPostId = postId,
                        )
                    }
                }
            }
        }
    }

    fun publishPostWithProgress(
        postType: String,
        mediaUrls: List<String>,
        videoSourceUri: Uri? = null,
        caption: String,
        location: String = "",
        musicTitle: String = "",
        musicArtist: String = "",
        filterName: String = "Normal",
        aspectRatio: String = "9:16",
        altText: String = "",
        taggedUsers: List<String> = emptyList(),
        collaboratorUsername: String = "",
        visibility: String = "PUBLIC",
        hideLikeCount: Boolean = false,
        commentsDisabled: Boolean = false,
        paidPartnership: Boolean = false,
        pollQuestion: String = "",
        pollOptions: List<String> = emptyList(),
        category: String = "Entertainment",
        videoCoverData: String = "",
        trimStartMs: Long = 0L,
        trimEndMs: Long = 0L,
        soundEffectName: String = "",
        videoEffectName: String = "None",
        greenScreenStyle: String = "",
        allowDownload: Boolean = true,
        allowDuet: Boolean = true,
        allowStitch: Boolean = true,
        duetOfPost: Post? = null,
        stitchOfPost: Post? = null,
        commentControl: String = "EVERYONE",
        onStarted: () -> Unit = {},
    ) {
        if (!platformConfig.value.postingEnabled && !isAdminUser) {
            showToast("Posting is currently paused by BanglaTok Admin")
            return
        }
        val modeLabel = when {
            duetOfPost != null -> "Duet"
            stitchOfPost != null -> "Stitch"
            postType == "REEL" || postType == "VIDEO" -> "Video"
            postType == "POLL" -> "Poll"
            postType == "QUOTE" -> "Quote"
            else -> "Post"
        }
        val preview = videoCoverData.ifBlank { mediaUrls.firstOrNull().orEmpty() }
        onStarted()
        viewModelScope.launch {
            _uploadState.value = UploadTaskState.InProgress(14, "Preparing $modeLabel…", preview, modeLabel)
            delay(160)
            var finalUrls = mediaUrls
            if (videoSourceUri != null) {
                _uploadState.value = UploadTaskState.InProgress(36, "Encoding video…", preview, modeLabel)
                val upRes = videoRepo.uploadVideo(videoSourceUri, currentUserId)
                if (upRes.isFailure) {
                    val errMsg = upRes.exceptionOrNull()?.localizedMessage ?: "Video upload failed"
                    _uploadState.value = UploadTaskState.Failed(errMsg)
                    return@launch
                }
                finalUrls = listOf(upRes.getOrThrow().playbackUri)
                _uploadState.value = UploadTaskState.InProgress(74, "Uploading to BanglaTok…", preview, modeLabel)
                delay(160)
            } else {
                _uploadState.value = UploadTaskState.InProgress(48, "Optimizing media…", preview, modeLabel)
                delay(180)
                _uploadState.value = UploadTaskState.InProgress(78, "Uploading to BanglaTok…", preview, modeLabel)
                delay(160)
            }
            _uploadState.value = UploadTaskState.InProgress(94, "Publishing $modeLabel…", preview, modeLabel)
            val res = repo.createPost(
                author = currentProfileOrFallback(),
                postType = postType,
                mediaUrls = finalUrls,
                caption = caption,
                location = location,
                musicTitle = musicTitle,
                musicArtist = musicArtist,
                filterName = filterName,
                aspectRatio = aspectRatio,
                altText = altText,
                taggedUsers = taggedUsers,
                collaboratorUsername = collaboratorUsername,
                visibility = visibility,
                hideLikeCount = hideLikeCount,
                commentsDisabled = commentsDisabled,
                paidPartnership = paidPartnership,
                pollQuestion = pollQuestion,
                pollOptions = pollOptions,
                category = category,
                videoCoverData = videoCoverData,
                trimStartMs = trimStartMs,
                trimEndMs = trimEndMs,
                soundEffectName = soundEffectName,
                videoEffectName = videoEffectName,
                greenScreenStyle = greenScreenStyle,
                allowDownload = allowDownload,
                allowDuet = allowDuet,
                allowStitch = allowStitch,
                duetOfPost = duetOfPost,
                stitchOfPost = stitchOfPost,
                commentControl = commentControl,
            )
            res.onSuccess { postId ->
                dispatchMentionNotifications(caption, postId, "a video")
                _uploadState.value = UploadTaskState.Success("$modeLabel shared on BanglaTok!")
                delay(2400)
                if (_uploadState.value is UploadTaskState.Success) {
                    _uploadState.value = UploadTaskState.Idle
                }
            }.onFailure { err ->
                _uploadState.value = UploadTaskState.Failed(err.localizedMessage ?: "Failed to publish $modeLabel")
            }
        }
    }

    fun publishStoryWithProgress(
        mediaType: String,
        mediaData: String,
        textOverlay: String,
        backgroundStyle: String,
        musicTitle: String,
        audience: String,
        stickerType: String,
        stickerPrompt: String,
        stickerOptionA: String,
        stickerOptionB: String,
        stickerLinkUrl: String,
        onStarted: () -> Unit = {},
    ) {
        if (!platformConfig.value.postingEnabled && !isAdminUser) {
            showToast("Posting is currently paused by BanglaTok Admin")
            return
        }
        onStarted()
        viewModelScope.launch {
            _uploadState.value = UploadTaskState.InProgress(18, "Preparing Story…", mediaData, "Story")
            delay(180)
            _uploadState.value = UploadTaskState.InProgress(58, "Uploading Story…", mediaData, "Story")
            delay(200)
            _uploadState.value = UploadTaskState.InProgress(92, "Publishing Story…", mediaData, "Story")
            val res = repo.createStory(
                author = currentProfileOrFallback(),
                mediaType = mediaType,
                mediaData = mediaData,
                textOverlay = textOverlay,
                backgroundStyle = backgroundStyle,
                musicTitle = musicTitle,
                audience = audience,
                stickerType = stickerType,
                stickerPrompt = stickerPrompt,
                stickerOptionA = stickerOptionA,
                stickerOptionB = stickerOptionB,
                stickerLinkUrl = stickerLinkUrl,
            )
            res.onSuccess {
                _uploadState.value = UploadTaskState.Success("Story shared!")
                delay(2400)
                if (_uploadState.value is UploadTaskState.Success) {
                    _uploadState.value = UploadTaskState.Idle
                }
            }.onFailure { err ->
                _uploadState.value = UploadTaskState.Failed(err.localizedMessage ?: "Failed to share story")
            }
        }
    }

    fun repostPost(post: Post, quoteNote: String = "") {
        viewModelScope.launch {
            repo.repostPost(post, currentProfileOrFallback(), quoteNote)
                .onSuccess {
                    showToast(if (quoteNote.isBlank()) "Reposted to your profile & feed" else "Quote Repost published")
                }
                .onFailure { showToast(it.localizedMessage ?: "Repost failed") }
        }
    }

    fun voteOnPoll(post: Post, optionIndex: Int) {
        viewModelScope.launch {
            repo.voteOnPostPoll(post, optionIndex)
                .onSuccess { showToast("Vote recorded") }
                .onFailure { showToast(it.localizedMessage ?: "Could not vote") }
        }
    }

    fun toggleLike(post: Post) {
        val currentEmoji = _userPostReactions.value[post.id]
            ?: if (_likedPostIds.value.contains(post.id)) "❤️" else null
        reactToPost(post, currentEmoji ?: "❤️")
    }

    fun reactToPost(post: Post, emoji: String) {
        val previousEmoji = _userPostReactions.value[post.id]
            ?: if (_likedPostIds.value.contains(post.id)) "❤️" else null
        val removing = previousEmoji == emoji
        val nextMap = if (removing) {
            _userPostReactions.value - post.id
        } else {
            _userPostReactions.value + (post.id to emoji)
        }
        _userPostReactions.value = nextMap
        _likedPostIds.value = nextMap.keys
        viewModelScope.launch {
            repo.reactToPost(post, currentProfileOrFallback(), emoji, previousEmoji)
                .onSuccess { finalEmoji ->
                    val synced = if (finalEmoji == null) {
                        _userPostReactions.value - post.id
                    } else {
                        _userPostReactions.value + (post.id to finalEmoji)
                    }
                    _userPostReactions.value = synced
                    _likedPostIds.value = synced.keys
                }
                .onFailure {
                    // Revert optimistic state
                    val reverted = if (previousEmoji == null) {
                        _userPostReactions.value - post.id
                    } else {
                        _userPostReactions.value + (post.id to previousEmoji)
                    }
                    _userPostReactions.value = reverted
                    _likedPostIds.value = reverted.keys
                    showToast(it.localizedMessage ?: "Could not update reaction")
                }
        }
    }

    fun addComment(post: Post, text: String, parentCommentId: String = "") {
        viewModelScope.launch {
            repo.addComment(post, currentProfileOrFallback(), text, parentCommentId)
                .onSuccess {
                    dispatchMentionNotifications(text, post.id, "a comment")
                    showToast("Comment posted")
                }
                .onFailure { showToast(it.localizedMessage ?: "Could not post comment") }
        }
    }

    fun likeComment(postId: String, commentId: String) {
        viewModelScope.launch { repo.likeComment(postId, commentId) }
    }

    fun pinComment(postId: String, commentId: String, pinned: Boolean) {
        viewModelScope.launch {
            repo.pinComment(postId, commentId, pinned)
                .onSuccess { showToast(if (pinned) "Comment pinned" else "Comment unpinned") }
        }
    }

    fun deleteComment(postId: String, commentId: String) {
        viewModelScope.launch {
            repo.deleteComment(postId, commentId)
                .onSuccess { showToast("Comment deleted") }
        }
    }

    fun updatePostOwnerFields(postId: String, fields: Map<String, Any>, message: String) {
        viewModelScope.launch {
            repo.updatePostOwnerFields(postId, fields)
                .onSuccess { showToast(message) }
                .onFailure { showToast(it.localizedMessage ?: "Update failed") }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            repo.deletePost(postId)
                .onSuccess { showToast("Post deleted") }
                .onFailure { showToast(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun quickSavePost(post: Post) {
        viewModelScope.launch {
            val collections = savedCollections.value
            val defaultCol = collections.firstOrNull()
            if (defaultCol == null) {
                repo.createSavedCollection("All Saved", post.id, post.mediaUrls.firstOrNull().orEmpty())
                    .onSuccess { showToast("Saved to All Saved") }
            } else {
                val alreadySaved = defaultCol.postIds.contains(post.id)
                repo.toggleSavePostInCollection(defaultCol, post.id, post.mediaUrls.firstOrNull().orEmpty())
                    .onSuccess { showToast(if (alreadySaved) "Removed from Saved" else "Saved to ${defaultCol.name}") }
            }
        }
    }

    fun savePostToCollection(collection: SavedCollection, post: Post) {
        viewModelScope.launch {
            repo.toggleSavePostInCollection(collection, post.id, post.mediaUrls.firstOrNull().orEmpty())
                .onSuccess { showToast("Updated ${collection.name}") }
        }
    }

    fun createCollection(name: String, initialPostId: String = "", coverData: String = "") {
        viewModelScope.launch {
            repo.createSavedCollection(name, initialPostId, coverData)
                .onSuccess { showToast("Collection \"$name\" created") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to create collection") }
        }
    }

    fun deleteCollection(collectionId: String) {
        viewModelScope.launch {
            repo.deleteSavedCollection(collectionId)
                .onSuccess { showToast("Collection deleted") }
        }
    }

    // ==================== STORIES, HIGHLIGHTS & DRAFTS ====================

    fun publishStory(
        mediaType: String,
        mediaData: String,
        textOverlay: String,
        backgroundStyle: String,
        musicTitle: String,
        audience: String,
        stickerType: String,
        stickerPrompt: String,
        stickerOptionA: String,
        stickerOptionB: String,
        stickerLinkUrl: String,
        onPublished: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.createStory(
                author = currentProfileOrFallback(),
                mediaType = mediaType,
                mediaData = mediaData,
                textOverlay = textOverlay,
                backgroundStyle = backgroundStyle,
                musicTitle = musicTitle,
                audience = audience,
                stickerType = stickerType,
                stickerPrompt = stickerPrompt,
                stickerOptionA = stickerOptionA,
                stickerOptionB = stickerOptionB,
                stickerLinkUrl = stickerLinkUrl,
            )
            _isBusy.value = false
            res.onSuccess {
                showToast(if (audience == "CLOSE_FRIENDS") "Shared to Close Friends" else "Story published")
                onPublished()
            }.onFailure {
                showToast(it.localizedMessage ?: "Failed to share story")
            }
        }
    }

    fun voteStoryPoll(storyId: String, optionA: Boolean) {
        viewModelScope.launch {
            val field = if (optionA) "stickerVotesA" else "stickerVotesB"
            repo.interactWithStory(storyId, mapOf(field to FieldValue.increment(1L)))
                .onSuccess { showToast("Vote recorded") }
        }
    }

    fun likeStory(storyId: String) {
        viewModelScope.launch {
            repo.interactWithStory(storyId, mapOf("likesCount" to FieldValue.increment(1L)))
                .onSuccess { showToast("Liked story ❤️") }
        }
    }

    fun updateStorySlider(storyId: String, score: Long) {
        viewModelScope.launch {
            repo.interactWithStory(storyId, mapOf("stickerSliderAvg" to score.coerceIn(0L, 100L)))
                .onSuccess { showToast("Reaction sent!") }
        }
    }

    fun archiveStory(storyId: String) {
        viewModelScope.launch {
            repo.interactWithStory(storyId, mapOf("archived" to true))
                .onSuccess { showToast("Story archived") }
        }
    }

    fun deleteStory(storyId: String) {
        viewModelScope.launch {
            repo.deleteStory(storyId)
                .onSuccess { showToast("Story deleted") }
        }
    }

    fun createHighlight(title: String, coverData: String, storyIds: List<String>) {
        viewModelScope.launch {
            repo.createHighlight(title, coverData, storyIds)
                .onSuccess { showToast("Highlight \"$title\" added") }
                .onFailure { showToast(it.localizedMessage ?: "Could not create highlight") }
        }
    }

    fun saveDraft(
        postType: String,
        caption: String,
        location: String,
        musicTitle: String,
        filterName: String,
        visibility: String,
        scheduledLabel: String,
        mediaData: String,
    ) {
        viewModelScope.launch {
            repo.saveDraft(postType, caption, location, musicTitle, filterName, visibility, scheduledLabel, mediaData)
                .onSuccess { showToast(if (scheduledLabel.isNotBlank()) "Post scheduled ($scheduledLabel)" else "Saved to Drafts") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to save draft") }
        }
    }

    fun deleteDraft(draftId: String) {
        viewModelScope.launch {
            repo.deleteDraft(draftId).onSuccess { showToast("Draft removed") }
        }
    }

    // ==================== FOLLOWS & NOTIFICATIONS ====================

    fun toggleFollow(target: PublicProfile) {
        val isFollowing = following.value.any { it.targetId == target.userId }
        viewModelScope.launch {
            repo.toggleFollow(currentProfileOrFallback(), target, isFollowing)
                .onSuccess {
                    showToast(
                        when {
                            isFollowing -> "Unfollowed @${target.username}"
                            target.privateAccount -> "Follow request sent to @${target.username}"
                            else -> "Following @${target.username}"
                        },
                    )
                }
                .onFailure { showToast(it.localizedMessage ?: "Follow action failed") }
        }
    }

    fun respondFollowRequest(record: FollowRecord, accept: Boolean) {
        viewModelScope.launch {
            repo.respondFollowRequest(record, accept)
                .onSuccess { showToast(if (accept) "Accepted @${record.followerUsername}" else "Request removed") }
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repo.markAllNotificationsRead(notifications.value)
                .onSuccess { showToast("All notifications marked as read") }
        }
    }

    // ==================== CHATS, CHANNELS, COMMUNITIES & ADMIN ====================

    fun openOrCreateChat(otherMembers: List<PublicProfile>, groupTitle: String = "", onOpened: (String) -> Unit) {
        viewModelScope.launch {
            communityRepo.createOrOpenChat(currentProfileOrFallback(), otherMembers, groupTitle)
                .onSuccess { chatId ->
                    selectChat(chatId)
                    onOpened(chatId)
                }
                .onFailure { showToast(it.localizedMessage ?: "Could not start chat") }
        }
    }

    fun sendChatMessage(
        chat: ChatThread,
        text: String,
        messageType: String = "TEXT",
        mediaData: String = "",
        voiceDurationSec: Long = 0L,
        sharedPostId: String = "",
        replyToPreview: String = "",
        forwarded: Boolean = false,
    ) {
        viewModelScope.launch {
            val sender = currentProfileOrFallback()
            communityRepo.sendMessage(
                chat = chat,
                sender = sender,
                text = text,
                messageType = messageType,
                mediaData = mediaData,
                voiceDurationSec = voiceDurationSec,
                sharedPostId = sharedPostId,
                replyToPreview = replyToPreview,
                forwarded = forwarded,
            ).onSuccess {
                chat.memberUids.filter { it != currentUserId }.take(5).forEach { peerUid ->
                    runCatching {
                        repo.sendNotification(
                            recipientId = peerUid,
                            actor = sender,
                            type = "MESSAGE",
                            message = when (messageType) {
                                "IMAGE" -> "sent you a photo"
                                "VIDEO" -> "sent you a video"
                                "VOICE" -> "sent a voice note"
                                "POST_SHARE" -> "shared a BanglaTok video"
                                else -> "messaged: ${text.trim().take(50)}"
                            },
                            targetPostId = chat.id,
                        )
                    }
                }
            }.onFailure { showToast(it.localizedMessage ?: "Message failed") }
        }
    }

    fun sendVideoChatMessage(chat: ChatThread, videoUri: Uri, caption: String = "", replyToPreview: String = "") {
        viewModelScope.launch {
            _isBusy.value = true
            showToast("Uploading video to chat…")
            val upRes = videoRepo.uploadVideo(videoUri, currentUserId)
            _isBusy.value = false
            upRes.onSuccess { uploaded ->
                sendChatMessage(
                    chat = chat,
                    text = caption.ifBlank { "Shared a video clip" },
                    messageType = "VIDEO",
                    mediaData = uploaded.playbackUri,
                    replyToPreview = replyToPreview,
                )
                showToast("Video sent!")
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Video message upload failed")
            }
        }
    }

    fun setUserPresence(isOnline: Boolean) {
        val allowActivity = privateSettings.value?.activityStatusEnabled ?: true
        val effectiveOnline = isOnline && allowActivity
        viewModelScope.launch {
            repo.updatePresence(effectiveOnline)
        }
    }

    fun markChatDelivered(chat: ChatThread) {
        if (currentUserId.isBlank() || currentUserId in chat.deliveredToUids) return
        if (chat.lastMessageSenderId == currentUserId) return
        viewModelScope.launch {
            communityRepo.markChatDelivered(chat.id)
        }
    }

    fun markChatSeen(chat: ChatThread) {
        if (currentUserId.isBlank()) return
        val allowReadReceipts = privateSettings.value?.readReceiptsEnabled ?: true
        if (!allowReadReceipts) {
            markChatDelivered(chat)
            return
        }
        if (currentUserId in chat.seenByUids && currentUserId in chat.deliveredToUids) return
        viewModelScope.launch {
            communityRepo.markChatSeen(chat.id)
        }
    }

    fun markMessagesDelivered(chatId: String, messages: List<ChatMessage>) {
        if (currentUserId.isBlank() || chatId.isBlank()) return
        val pendingIds = messages
            .filter { it.senderId != currentUserId && currentUserId !in it.deliveredToUids && it.id.isNotBlank() }
            .map { it.id }
        if (pendingIds.isEmpty()) return
        viewModelScope.launch {
            communityRepo.markMessagesDelivered(chatId, pendingIds)
        }
    }

    fun markMessagesSeen(chatId: String, messages: List<ChatMessage>) {
        if (currentUserId.isBlank() || chatId.isBlank()) return
        val allowReadReceipts = privateSettings.value?.readReceiptsEnabled ?: true
        if (!allowReadReceipts) {
            markMessagesDelivered(chatId, messages)
            return
        }
        val unseenIds = messages
            .filter { it.senderId != currentUserId && currentUserId !in it.seenByUids && it.id.isNotBlank() }
            .map { it.id }
        if (unseenIds.isEmpty()) return
        viewModelScope.launch {
            communityRepo.markMessagesSeen(chatId, unseenIds)
        }
    }

    fun updateChatQuickEmoji(chatId: String, emoji: String) {
        viewModelScope.launch {
            communityRepo.updateChatQuickEmoji(chatId, emoji)
                .onSuccess { showToast("Quick reaction set to $emoji") }
                .onFailure { showToast(it.localizedMessage ?: "Could not update quick emoji") }
        }
    }

    fun updateChatNickname(chat: ChatThread, targetUid: String, nickname: String) {
        viewModelScope.launch {
            communityRepo.updateChatNickname(chat.id, targetUid, nickname, chat.nicknames)
                .onSuccess {
                    showToast(if (nickname.isBlank()) "Nickname cleared" else "Nickname set to $nickname")
                }
                .onFailure { showToast(it.localizedMessage ?: "Could not update nickname") }
        }
    }

    fun forwardMessageToChat(msg: ChatMessage, targetChat: ChatThread) {
        viewModelScope.launch {
            val safeType = if (msg.messageType == "VIEW_ONCE") "IMAGE" else msg.messageType
            communityRepo.sendMessage(
                chat = targetChat,
                sender = currentProfileOrFallback(),
                text = msg.text,
                messageType = safeType,
                mediaData = msg.mediaData,
                voiceDurationSec = msg.voiceDurationSec,
                sharedPostId = msg.sharedPostId,
                forwarded = true,
            ).onSuccess { showToast("Forwarded to ${targetChat.title.ifBlank { "chat" }}") }
                .onFailure { showToast(it.localizedMessage ?: "Forward failed") }
        }
    }

    fun forwardMessageToUser(msg: ChatMessage, targetProfile: PublicProfile) {
        viewModelScope.launch {
            communityRepo.createOrOpenChat(currentProfileOrFallback(), listOf(targetProfile))
                .onSuccess { chatId ->
                    val chat = chats.value.firstOrNull { it.id == chatId } ?: ChatThread(
                        id = chatId,
                        memberUids = listOf(currentUserId, targetProfile.userId).distinct(),
                        title = targetProfile.username,
                    )
                    val safeType = if (msg.messageType == "VIEW_ONCE") "IMAGE" else msg.messageType
                    communityRepo.sendMessage(
                        chat = chat,
                        sender = currentProfileOrFallback(),
                        text = msg.text,
                        messageType = safeType,
                        mediaData = msg.mediaData,
                        voiceDurationSec = msg.voiceDurationSec,
                        sharedPostId = msg.sharedPostId,
                        forwarded = true,
                    ).onSuccess { showToast("Forwarded to @${targetProfile.username}") }
                        .onFailure { showToast(it.localizedMessage ?: "Forward failed") }
                }
                .onFailure { showToast(it.localizedMessage ?: "Could not open chat") }
        }
    }

    fun sharePostToChat(post: Post, targetProfile: PublicProfile) {
        viewModelScope.launch {
            communityRepo.createOrOpenChat(currentProfileOrFallback(), listOf(targetProfile))
                .onSuccess { chatId ->
                    val chat = chats.value.firstOrNull { it.id == chatId } ?: ChatThread(
                        id = chatId,
                        memberUids = listOf(currentUserId, targetProfile.userId).distinct(),
                        title = targetProfile.username,
                    )
                    communityRepo.sendMessage(
                        chat = chat,
                        sender = currentProfileOrFallback(),
                        text = "Shared @${post.authorUsername}'s post: ${post.caption.take(80)}",
                        messageType = "POST_SHARE",
                        mediaData = post.mediaUrls.firstOrNull().orEmpty(),
                        sharedPostId = post.id,
                    ).onSuccess { showToast("Sent to @${targetProfile.username}") }
                }
        }
    }

    fun updateChatMetadata(chatId: String, updates: Map<String, Any>, toast: String? = null) {
        viewModelScope.launch {
            communityRepo.updateChatMetadata(chatId, updates)
                .onSuccess { toast?.let { showToast(it) } }
        }
    }

    fun setChatTyping(chatId: String, isTyping: Boolean) {
        viewModelScope.launch {
            communityRepo.setTypingState(chatId, isTyping)
        }
    }

    fun togglePinChat(chat: ChatThread) {
        val pinned = currentUserId in chat.pinnedByUids
        viewModelScope.launch {
            communityRepo.togglePinChat(chat.id, pinned)
                .onSuccess { showToast(if (pinned) "Conversation unpinned" else "Conversation pinned") }
                .onFailure { showToast(it.localizedMessage ?: "Could not update pin") }
        }
    }

    fun toggleMuteChat(chat: ChatThread) {
        val muted = currentUserId in chat.mutedByUids
        viewModelScope.launch {
            communityRepo.toggleMuteChat(chat.id, muted)
                .onSuccess { showToast(if (muted) "Conversation unmuted" else "Conversation muted") }
                .onFailure { showToast(it.localizedMessage ?: "Could not update mute") }
        }
    }

    fun moveChatFolder(chatId: String, folder: String) {
        viewModelScope.launch {
            communityRepo.moveChatFolder(chatId, folder)
                .onSuccess { showToast("Moved to ${folder.lowercase().replaceFirstChar { it.uppercase() }}") }
                .onFailure { showToast(it.localizedMessage ?: "Could not move conversation") }
        }
    }

    fun reactToMessage(chatId: String, messageId: String, emoji: String) {
        viewModelScope.launch { communityRepo.reactToMessage(chatId, messageId, emoji) }
    }

    fun toggleReactToMessage(chatId: String, messageId: String, emoji: String, currentEmoji: String) {
        val next = if (currentEmoji == emoji) "" else emoji
        viewModelScope.launch { communityRepo.reactToMessage(chatId, messageId, next) }
    }

    fun unsendMessage(chatId: String, messageId: String) {
        viewModelScope.launch {
            communityRepo.unsendMessage(chatId, messageId)
                .onSuccess { showToast("Message unsent") }
        }
    }

    fun editMessage(chatId: String, messageId: String, newText: String) {
        viewModelScope.launch {
            communityRepo.editMessage(chatId, messageId, newText)
                .onSuccess { showToast("Message edited") }
        }
    }

    fun createChannel(name: String, description: String) {
        viewModelScope.launch {
            communityRepo.createChannel(currentProfileOrFallback(), name, description)
                .onSuccess { showToast("Broadcast Channel launched") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to create channel") }
        }
    }

    fun joinChannel(channelId: String) {
        viewModelScope.launch {
            communityRepo.joinChannel(channelId).onSuccess { showToast("Joined Broadcast Channel") }
        }
    }

    fun postChannelUpdate(channelId: String, text: String, pollQ: String, optA: String, optB: String) {
        viewModelScope.launch {
            communityRepo.postChannelUpdate(channelId, text, pollQ, optA, optB)
                .onSuccess { showToast("Update broadcasted") }
                .onFailure { showToast(it.localizedMessage ?: "Could not post update") }
        }
    }

    fun voteChannelUpdate(channelId: String, updateId: String, field: String) {
        viewModelScope.launch { communityRepo.voteOrReactChannelUpdate(channelId, updateId, field) }
    }

    fun createCommunityOrEvent(
        name: String,
        description: String,
        category: String,
        itemType: String,
        eventDateLabel: String,
        eventLocation: String,
    ) {
        viewModelScope.launch {
            communityRepo.createCommunityOrEvent(
                currentProfileOrFallback(),
                name,
                description,
                category,
                itemType,
                eventDateLabel,
                eventLocation,
            ).onSuccess { showToast(if (itemType == "EVENT") "Event published" else "Community created") }
                .onFailure { showToast(it.localizedMessage ?: "Creation failed") }
        }
    }

    fun rsvpOrJoinCommunity(communityId: String, field: String, label: String) {
        viewModelScope.launch {
            communityRepo.rsvpOrJoinCommunity(communityId, field)
                .onSuccess { showToast(label) }
        }
    }

    fun submitReport(targetType: String, targetId: String, reason: String) {
        viewModelScope.launch {
            communityRepo.submitReport(targetType, targetId, reason)
                .onSuccess { showToast("Report submitted for BanglaTok review") }
                .onFailure { showToast(it.localizedMessage ?: "Report failed") }
        }
    }

    fun adminUpdateReport(reportId: String, status: String, note: String) {
        viewModelScope.launch {
            communityRepo.adminUpdateReport(reportId, status, note)
                .onSuccess { showToast("Report marked $status") }
                .onFailure { showToast(it.localizedMessage ?: "Admin update failed") }
        }
    }

    fun adminToggleVerified(targetUid: String, verified: Boolean) {
        viewModelScope.launch {
            communityRepo.adminToggleUserVerified(targetUid, verified)
                .onSuccess { showToast(if (verified) "Verified badge granted" else "Verified badge removed") }
                .onFailure { showToast(it.localizedMessage ?: "Could not update verification") }
        }
    }

    fun adminPublishAnnouncement(title: String, body: String) {
        viewModelScope.launch {
            communityRepo.adminPublishAnnouncement(title, body)
                .onSuccess { showToast("Platform announcement published") }
                .onFailure { showToast(it.localizedMessage ?: "Could not publish announcement") }
        }
    }

    fun adminAddAdmin(email: String, targetUid: String = "", note: String = "") {
        viewModelScope.launch {
            communityRepo.adminAddByEmail(email, targetUid, note)
                .onSuccess { showToast("Admin added: $email") }
                .onFailure { showToast(it.localizedMessage ?: "Could not add admin") }
        }
    }

    fun adminRemoveAdmin(email: String, targetUid: String = "") {
        viewModelScope.launch {
            communityRepo.adminRemoveByEmail(email, targetUid)
                .onSuccess { showToast("Admin removed: $email") }
                .onFailure { showToast(it.localizedMessage ?: "Could not remove admin") }
        }
    }

    // ==================== LIVE AUDIO & VIDEO CALLING ====================

    fun startCall(chat: ChatThread, callType: String) {
        val safeType = if (callType == "VIDEO") "VIDEO" else "AUDIO"
        _activeCallChatId.value = chat.id
        _activeCallType.value = safeType
        viewModelScope.launch {
            communityRepo.startCallSession(chat.id, safeType)
                .onFailure {
                    _activeCallChatId.value = null
                    _activeCallType.value = "NONE"
                    showToast(it.localizedMessage ?: "Could not start call")
                }
        }
    }

    fun acceptIncomingCall(chat: ChatThread) {
        _activeCallChatId.value = chat.id
        _activeCallType.value = if (chat.activeCallType == "VIDEO") "VIDEO" else "AUDIO"
        viewModelScope.launch {
            communityRepo.acceptCallSession(chat.id)
                .onFailure { showToast(it.localizedMessage ?: "Could not accept call") }
        }
    }

    fun declineIncomingCall(chat: ChatThread) {
        viewModelScope.launch {
            communityRepo.endCallSession(
                chat = chat,
                sender = currentProfileOrFallback(),
                callType = chat.activeCallType,
                durationSec = 0L,
                missed = true,
                logEvent = true,
            )
            showToast("Call declined")
        }
    }

    fun switchActiveCallType(chatId: String, toVideo: Boolean) {
        val next = if (toVideo) "VIDEO" else "AUDIO"
        _activeCallType.value = next
        viewModelScope.launch {
            communityRepo.upgradeCallType(chatId, next)
        }
    }

    fun endActiveCall(chat: ChatThread, callType: String, durationSec: Long) {
        _activeCallChatId.value = null
        _activeCallType.value = "NONE"
        viewModelScope.launch {
            communityRepo.endCallSession(
                chat = chat,
                sender = currentProfileOrFallback(),
                callType = callType,
                durationSec = durationSec,
                missed = false,
                logEvent = true,
            )
        }
    }

    // ==================== ADMIN ALL-CONTROL & BOOST STUDIO ====================

    fun adminBoostProfileStats(
        targetUid: String,
        followersCount: Long? = null,
        followingCount: Long? = null,
        profileViewsCount: Long? = null,
        label: String = "Profile boosted",
    ) {
        val map = mutableMapOf<String, Any>()
        if (followersCount != null) map["followersCount"] = followersCount.coerceAtLeast(0L)
        if (followingCount != null) map["followingCount"] = followingCount.coerceAtLeast(0L)
        if (profileViewsCount != null) map["profileViewsCount"] = profileViewsCount.coerceAtLeast(0L)
        if (map.isEmpty()) return
        viewModelScope.launch {
            repo.adminBoostProfile(targetUid, map)
                .onSuccess { showToast(label) }
                .onFailure { showToast(it.localizedMessage ?: "Boost failed") }
        }
    }

    fun adminBoostPostStats(
        postId: String,
        likesCount: Long? = null,
        viewsCount: Long? = null,
        repostsCount: Long? = null,
        label: String = "Post metrics boosted",
    ) {
        val map = mutableMapOf<String, Any>()
        if (likesCount != null) map["likesCount"] = likesCount.coerceAtLeast(0L)
        if (viewsCount != null) map["viewsCount"] = viewsCount.coerceAtLeast(0L)
        if (repostsCount != null) map["repostsCount"] = repostsCount.coerceAtLeast(0L)
        if (map.isEmpty()) return
        viewModelScope.launch {
            repo.adminBoostPost(postId, map)
                .onSuccess { showToast(label) }
                .onFailure { showToast(it.localizedMessage ?: "Post boost failed") }
        }
    }

    fun adminBoostStoryStats(
        storyId: String,
        viewsCount: Long? = null,
        likesCount: Long? = null,
        label: String = "Story boosted",
    ) {
        val map = mutableMapOf<String, Any>()
        if (viewsCount != null) map["viewsCount"] = viewsCount.coerceAtLeast(0L)
        if (likesCount != null) map["likesCount"] = likesCount.coerceAtLeast(0L)
        if (map.isEmpty()) return
        viewModelScope.launch {
            repo.adminBoostStory(storyId, map)
                .onSuccess { showToast(label) }
                .onFailure { showToast(it.localizedMessage ?: "Story boost failed") }
        }
    }

    fun adminToggleUserSuspended(targetUid: String, suspended: Boolean, reason: String = "") {
        viewModelScope.launch {
            repo.adminBoostProfile(
                targetUid,
                mapOf(
                    "suspended" to suspended,
                    "suspendedReason" to if (suspended) reason.trim().ifBlank { "Suspended by BanglaTok Admin" }.take(200) else "",
                ),
            ).onSuccess { showToast(if (suspended) "User suspended" else "User reinstated") }
                .onFailure { showToast(it.localizedMessage ?: "Suspension update failed") }
        }
    }

    fun adminUpdateUserDetails(targetUid: String, displayName: String, bio: String, accountType: String) {
        val safeType = if (accountType in listOf("PERSONAL", "CREATOR", "BUSINESS")) accountType else "PERSONAL"
        viewModelScope.launch {
            repo.adminBoostProfile(
                targetUid,
                mapOf(
                    "displayName" to displayName.trim().ifBlank { "BanglaTok User" }.take(64),
                    "bio" to bio.trim().take(220),
                    "accountType" to safeType,
                ),
            ).onSuccess { showToast("Profile updated by Admin") }
                .onFailure { showToast(it.localizedMessage ?: "Profile update failed") }
        }
    }

    fun adminTogglePostSpotlight(post: Post) {
        viewModelScope.launch {
            repo.adminBoostPost(post.id, mapOf("featuredSpotlight" to !post.featuredSpotlight))
                .onSuccess { showToast(if (!post.featuredSpotlight) "Featured in Spotlight" else "Removed from Spotlight") }
                .onFailure { showToast(it.localizedMessage ?: "Spotlight update failed") }
        }
    }

    fun adminToggleTrendingPinned(post: Post) {
        viewModelScope.launch {
            repo.adminBoostPost(post.id, mapOf("trendingPinned" to !post.trendingPinned))
                .onSuccess { showToast(if (!post.trendingPinned) "Pinned to BanglaTok Trending 🔥" else "Removed from Trending") }
                .onFailure { showToast(it.localizedMessage ?: "Trending update failed") }
        }
    }

    fun adminTogglePostComments(post: Post) {
        viewModelScope.launch {
            repo.adminBoostPost(post.id, mapOf("commentsDisabled" to !post.commentsDisabled))
                .onSuccess { showToast(if (!post.commentsDisabled) "Comments locked" else "Comments unlocked") }
        }
    }

    fun adminSetPostVisibility(post: Post, visibility: String) {
        viewModelScope.launch {
            repo.adminBoostPost(post.id, mapOf("visibility" to visibility))
                .onSuccess { showToast("Video visibility set to $visibility") }
        }
    }

    fun updatePlatformConfig(
        broadcastBannerEnabled: Boolean,
        broadcastBannerText: String,
        broadcastBannerLevel: String,
        postingEnabled: Boolean,
        signupsEnabled: Boolean,
        maintenanceMessage: String,
        bannerImageUrl: String = platformConfig.value.bannerImageUrl,
        bannerActionTag: String = platformConfig.value.bannerActionTag,
        managedCategories: List<String> = platformConfig.value.managedCategories,
        defaultVideoQuality: String = platformConfig.value.defaultVideoQuality,
        latestVersionCode: Int = platformConfig.value.latestVersionCode,
        latestVersionName: String = platformConfig.value.latestVersionName,
        updateNotes: String = platformConfig.value.updateNotes,
        updateDownloadUrl: String = platformConfig.value.updateDownloadUrl,
        forceUpdate: Boolean = platformConfig.value.forceUpdate,
    ) {
        viewModelScope.launch {
            communityRepo.updatePlatformConfig(
                broadcastBannerEnabled = broadcastBannerEnabled,
                broadcastBannerText = broadcastBannerText,
                broadcastBannerLevel = broadcastBannerLevel,
                postingEnabled = postingEnabled,
                signupsEnabled = signupsEnabled,
                maintenanceMessage = maintenanceMessage,
                bannerImageUrl = bannerImageUrl,
                bannerActionTag = bannerActionTag,
                managedCategories = managedCategories,
                defaultVideoQuality = defaultVideoQuality,
                latestVersionCode = latestVersionCode,
                latestVersionName = latestVersionName,
                updateNotes = updateNotes,
                updateDownloadUrl = updateDownloadUrl,
                forceUpdate = forceUpdate,
            ).onSuccess { showToast("BanglaTok platform config saved") }
                .onFailure { showToast(it.localizedMessage ?: "Could not save platform config") }
        }
    }

    fun publishAppReleaseUpdate(
        latestVersionCode: Int,
        latestVersionName: String,
        updateNotes: String,
        updateDownloadUrl: String,
        forceUpdate: Boolean,
    ) {
        val cfg = platformConfig.value
        updatePlatformConfig(
            broadcastBannerEnabled = cfg.broadcastBannerEnabled,
            broadcastBannerText = cfg.broadcastBannerText,
            broadcastBannerLevel = cfg.broadcastBannerLevel,
            postingEnabled = cfg.postingEnabled,
            signupsEnabled = cfg.signupsEnabled,
            maintenanceMessage = cfg.maintenanceMessage,
            bannerImageUrl = cfg.bannerImageUrl,
            bannerActionTag = cfg.bannerActionTag,
            managedCategories = cfg.managedCategories,
            defaultVideoQuality = cfg.defaultVideoQuality,
            latestVersionCode = latestVersionCode,
            latestVersionName = latestVersionName,
            updateNotes = updateNotes,
            updateDownloadUrl = updateDownloadUrl,
            forceUpdate = forceUpdate,
        )
    }

    fun adminUpdateCategories(categories: List<String>) {
        val cfg = platformConfig.value
        updatePlatformConfig(
            broadcastBannerEnabled = cfg.broadcastBannerEnabled,
            broadcastBannerText = cfg.broadcastBannerText,
            broadcastBannerLevel = cfg.broadcastBannerLevel,
            postingEnabled = cfg.postingEnabled,
            signupsEnabled = cfg.signupsEnabled,
            maintenanceMessage = cfg.maintenanceMessage,
            bannerImageUrl = cfg.bannerImageUrl,
            bannerActionTag = cfg.bannerActionTag,
            managedCategories = categories,
            defaultVideoQuality = cfg.defaultVideoQuality,
        )
    }

    suspend fun uploadVideoToCloud(sourceUri: Uri): Result<String> {
        return videoRepo.uploadVideo(sourceUri, currentUserId).map { uploaded ->
            showToast("Video stored on ${uploaded.backendUsed}")
            uploaded.playbackUri
        }
    }

    suspend fun resolveVideoUri(mediaUrl: String): Uri? {
        return videoRepo.resolvePlayableVideoUri(mediaUrl)
    }
}
