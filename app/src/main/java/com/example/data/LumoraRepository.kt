package com.example.data

import android.content.Context
import com.example.R
import com.example.data.model.CommentItem
import com.example.data.model.DraftItem
import com.example.data.model.FollowRecord
import com.example.data.model.HighlightItem
import com.example.data.model.NotificationItem
import com.example.data.model.Post
import com.example.data.model.PostLike
import com.example.data.model.PrivateUserSettings
import com.example.data.model.PublicProfile
import com.example.data.model.SavedCollection
import com.example.data.model.StoryItem
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LumoraRepository(
    val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun safeUsername(raw: String, uid: String): String {
        val clean = raw.trim().take(32)
        return if (clean.length >= 2) clean else "user_${uid.take(6).ifBlank { "lumora" }}"
    }

    private fun <T> Flow<T>.logAndRethrow(op: OperationType, path: String, expectedUid: String): Flow<T> =
        catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val toLog = fsError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // ==================== PROFILES & PRIVATE SETTINGS ====================

    fun observeOwnProfile(uid: String): Flow<PublicProfile?> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "profiles/$uid"
        emitAll(
            db.collection("profiles").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .logAndRethrow(OperationType.GET, path, uid),
        )
    }

    fun observePublicProfiles(uid: String): Flow<List<PublicProfile>> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        emitAll(
            db.collection("profiles")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.followersCount }
                }
                .logAndRethrow(OperationType.LIST, "profiles", uid),
        )
    }

    fun observePrivateSettings(uid: String): Flow<PrivateUserSettings?> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(PrivateUserSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .logAndRethrow(OperationType.GET, path, uid),
        )
    }

    suspend fun createOrUpdateProfile(
        username: String,
        displayName: String,
        pronouns: String,
        bio: String,
        category: String,
        websiteUrl: String,
        avatarData: String,
        accountType: String,
        privateAccount: Boolean,
        email: String?,
        isNewProfile: Boolean,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanUsername = username.trim().lowercase().replace(Regex("[^a-z0-9_.]"), "").take(30)
        val finalUsername = if (cleanUsername.length >= 2) cleanUsername else "banglatok_${uid.take(6).lowercase()}"
        val finalDisplay = displayName.trim().ifBlank { finalUsername }.take(64)
        val safeAccountType = if (accountType in listOf("PERSONAL", "CREATOR", "BUSINESS")) accountType else "PERSONAL"
        val visibility = if (privateAccount) "PRIVATE" else "PUBLIC"

        return try {
            val profileRef = db.collection("profiles").document(uid)
            val existing = profileRef.get().await()
            if (!existing.exists() || isNewProfile && !existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "username" to finalUsername,
                    "displayName" to finalDisplay,
                    "pronouns" to pronouns.trim().take(32),
                    "bio" to bio.trim().take(220),
                    "category" to category.trim().take(48),
                    "websiteUrl" to websiteUrl.trim().take(200),
                    "avatarData" to avatarData.take(290000),
                    "coverPhotoData" to "",
                    "coverPreset" to "AURORA_GLASS",
                    "coverBlurLevel" to 0L,
                    "coverScrimAlpha" to 35L,
                    "profileTheme" to "Aurora",
                    "avatarFrame" to "AuroraHalo",
                    "musicAnthemTitle" to "",
                    "musicAnthemArtist" to "",
                    "moodEmoji" to "",
                    "moodLabel" to "",
                    "profileViewsCount" to 0L,
                    "accountType" to safeAccountType,
                    "visibility" to visibility,
                    "privateAccount" to privateAccount,
                    "verified" to false,
                    "followersCount" to 0L,
                    "followingCount" to 0L,
                    "postsCount" to 0L,
                    "onlineStatus" to true,
                    "lastActiveAt" to FieldValue.serverTimestamp(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                profileRef.set(payload).await()
            } else {
                profileRef.update(
                    mapOf(
                        "username" to finalUsername,
                        "displayName" to finalDisplay,
                        "pronouns" to pronouns.trim().take(32),
                        "bio" to bio.trim().take(220),
                        "category" to category.trim().take(48),
                        "websiteUrl" to websiteUrl.trim().take(200),
                        "avatarData" to avatarData.take(290000),
                        "accountType" to safeAccountType,
                        "visibility" to visibility,
                        "privateAccount" to privateAccount,
                        "onlineStatus" to true,
                        "lastActiveAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }

            val userRef = db.collection("users").document(uid)
            if (!userRef.get().await().exists()) {
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "email" to (email ?: "").take(160),
                        "activityStatusEnabled" to true,
                        "readReceiptsEnabled" to true,
                        "hideLikeCountsDefault" to false,
                        "dataSaverEnabled" to false,
                        "highQualityUploads" to true,
                        "captionsEnabled" to true,
                        "twoFactorEnabled" to false,
                        "dailyLimitMinutes" to 60L,
                        "languageCode" to "en",
                        "hiddenWords" to emptyList<String>(),
                        "closeFriendIds" to emptyList<String>(),
                        "favoriteIds" to emptyList<String>(),
                        "blockedIds" to emptyList<String>(),
                        "restrictedIds" to emptyList<String>(),
                        "mutedIds" to emptyList<String>(),
                        "recentSearches" to emptyList<String>(),
                        "notifyLikes" to true,
                        "notifyComments" to true,
                        "notifyFollows" to true,
                        "notifyMessages" to true,
                        "notifyLive" to true,
                        "commentControlDefault" to "EVERYONE",
                        "allowDownloadDefault" to true,
                        "loginHistory" to emptyList<String>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "profiles/$uid")
            Result.failure(e)
        }
    }

    suspend fun updatePresence(isOnline: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        return try {
            db.collection("profiles").document(uid).update(
                mapOf(
                    "onlineStatus" to isOnline,
                    "lastActiveAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Presence heartbeat is best-effort
            Result.failure(e)
        }
    }

    suspend fun updateActiveNote(text: String, music: String, audience: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeAudience = if (audience == "CLOSE_FRIENDS") "CLOSE_FRIENDS" else "FOLLOWERS"
        return try {
            db.collection("profiles").document(uid).update(
                mapOf(
                    "activeNoteText" to text.trim().take(60),
                    "activeNoteMusic" to music.trim().take(80),
                    "activeNoteAudience" to safeAudience,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "profiles/$uid")
            Result.failure(e)
        }
    }

    suspend fun updateProfileCoverStudio(
        coverPhotoData: String,
        coverPreset: String,
        coverBlurLevel: Long,
        coverScrimAlpha: Long,
        profileTheme: String,
        avatarFrame: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("profiles").document(uid).update(
                mapOf(
                    "coverPhotoData" to coverPhotoData.take(290000),
                    "coverPreset" to coverPreset.trim().take(40).ifBlank { "AURORA_GLASS" },
                    "coverBlurLevel" to coverBlurLevel.coerceIn(0L, 20L),
                    "coverScrimAlpha" to coverScrimAlpha.coerceIn(0L, 80L),
                    "profileTheme" to profileTheme.trim().take(32).ifBlank { "Aurora" },
                    "avatarFrame" to avatarFrame.trim().take(32).ifBlank { "AuroraHalo" },
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "profiles/$uid")
            Result.failure(e)
        }
    }

    suspend fun updateProfileAnthem(title: String, artist: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("profiles").document(uid).update(
                mapOf(
                    "musicAnthemTitle" to title.trim().take(64),
                    "musicAnthemArtist" to artist.trim().take(64),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "profiles/$uid")
            Result.failure(e)
        }
    }

    suspend fun updateProfileMood(emoji: String, label: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("profiles").document(uid).update(
                mapOf(
                    "moodEmoji" to emoji.trim().take(16),
                    "moodLabel" to label.trim().take(32),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "profiles/$uid")
            Result.failure(e)
        }
    }

    suspend fun updateProfileExtraLinks(links: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val sanitized = links
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .map { raw ->
                val withScheme = if (raw.startsWith("http://", true) || raw.startsWith("https://", true)) raw else "https://$raw"
                withScheme.take(200)
            }
            .distinct()
            .take(5)
        return try {
            db.collection("profiles").document(uid).update(
                mapOf(
                    "extraLinks" to sanitized,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "profiles/$uid")
            Result.failure(e)
        }
    }

    suspend fun incrementProfileViews(targetUserId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (targetUserId.isBlank() || targetUserId == uid) return Result.success(Unit)
        return try {
            db.collection("profiles").document(targetUserId).update(
                mapOf("profileViewsCount" to FieldValue.increment(1L)),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Non-fatal analytics ping; ignore silently for legacy/offline docs
            Result.success(Unit)
        }
    }

    suspend fun updateSettings(fields: Map<String, Any>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val userRef = db.collection("users").document(uid)
            val payload = fields.toMutableMap()
            payload["updatedAt"] = FieldValue.serverTimestamp()
            if (userRef.get().await().exists()) {
                userRef.update(payload).await()
            } else {
                val defaults = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "email" to (auth.currentUser?.email ?: "").take(160),
                    "activityStatusEnabled" to true,
                    "readReceiptsEnabled" to true,
                    "hideLikeCountsDefault" to false,
                    "dataSaverEnabled" to false,
                    "highQualityUploads" to true,
                    "captionsEnabled" to true,
                    "twoFactorEnabled" to false,
                    "dailyLimitMinutes" to 60L,
                    "languageCode" to "en",
                    "hiddenWords" to emptyList<String>(),
                    "closeFriendIds" to emptyList<String>(),
                    "favoriteIds" to emptyList<String>(),
                    "blockedIds" to emptyList<String>(),
                    "restrictedIds" to emptyList<String>(),
                    "mutedIds" to emptyList<String>(),
                    "recentSearches" to emptyList<String>(),
                    "notifyLikes" to true,
                    "notifyComments" to true,
                    "notifyFollows" to true,
                    "notifyMessages" to true,
                    "notifyLive" to true,
                    "commentControlDefault" to "EVERYONE",
                    "allowDownloadDefault" to true,
                    "loginHistory" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                defaults.putAll(payload)
                userRef.set(defaults).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    // ==================== POSTS, REELS, LIKES & COMMENTS ====================

    fun observePublicPosts(uid: String): Flow<List<Post>> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        emitAll(
            db.collection("posts")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Post::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, "posts", uid),
        )
    }

    fun observeOwnPosts(uid: String): Flow<List<Post>> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        emitAll(
            db.collection("posts")
                .whereEqualTo("authorId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Post::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<Post> { it.pinned }
                                .thenByDescending { it.createdAt ?: Timestamp(0, 0) },
                        )
                }
                .logAndRethrow(OperationType.LIST, "posts", uid),
        )
    }

    fun observeAllPostsForAdmin(uid: String): Flow<List<Post>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("posts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Post::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, "posts", uid),
        )
    }

    fun observeAllStoriesForAdmin(uid: String): Flow<List<StoryItem>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("stories")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, "stories", uid),
        )
    }

    suspend fun createPost(
        author: PublicProfile,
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
        pollQuestion: String = "",
        pollOptions: List<String> = emptyList(),
        repostOfPost: Post? = null,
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
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeType = if (postType in listOf("PHOTO", "CAROUSEL", "VIDEO", "REEL", "QUOTE", "POLL", "REPOST")) postType else "VIDEO"
        val safeVis = if (visibility in listOf("PUBLIC", "FOLLOWERS", "CLOSE_FRIENDS", "ARCHIVED", "PRIVATE")) visibility else "PUBLIC"
        val safeCommentCtrl = if (commentControl in listOf("EVERYONE", "FRIENDS", "NO_ONE")) commentControl else "EVERYONE"
        val extractedTags = Regex("#([A-Za-z0-9_]+)").findAll(caption)
            .map { it.groupValues[1].lowercase() }
            .distinct()
            .take(15)
            .toList()
        val cleanPollOptions = pollOptions.map { it.trim().take(80) }.filter { it.isNotBlank() }.take(4)
        return try {
            val docRef = db.collection("posts").document()
            val payload = mutableMapOf<String, Any>(
                "authorId" to uid,
                "authorUsername" to safeUsername(author.username, uid),
                "authorDisplayName" to author.displayName.take(64),
                "authorAvatar" to author.avatarData.take(290000),
                "authorVerified" to author.verified,
                "collaboratorUsername" to collaboratorUsername.trim().take(32),
                "postType" to safeType,
                "mediaUrls" to mediaUrls.take(10),
                "caption" to caption.trim().take(2200),
                "location" to location.trim().take(100),
                "musicTitle" to musicTitle.trim().take(100),
                "musicArtist" to musicArtist.trim().take(100),
                "filterName" to filterName.take(32),
                "aspectRatio" to aspectRatio.take(16),
                "altText" to altText.trim().take(300),
                "taggedUsers" to taggedUsers.take(15),
                "hashtags" to extractedTags,
                "visibility" to safeVis,
                "hideLikeCount" to hideLikeCount,
                "commentsDisabled" to (commentsDisabled || safeCommentCtrl == "NO_ONE"),
                "pinned" to false,
                "paidPartnership" to paidPartnership,
                "repostsCount" to 0L,
                "featuredSpotlight" to false,
                "trendingPinned" to false,
                "category" to category.trim().ifBlank { "Entertainment" }.take(40),
                "videoCoverData" to videoCoverData.take(290000),
                "trimStartMs" to trimStartMs.coerceAtLeast(0L),
                "trimEndMs" to trimEndMs.coerceAtLeast(0L),
                "soundEffectName" to soundEffectName.trim().take(60),
                "videoEffectName" to videoEffectName.trim().ifBlank { "None" }.take(40),
                "greenScreenStyle" to greenScreenStyle.trim().take(40),
                "allowDownload" to allowDownload,
                "allowDuet" to allowDuet,
                "allowStitch" to allowStitch,
                "commentControl" to safeCommentCtrl,
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "sharesCount" to 0L,
                "savesCount" to 0L,
                "viewsCount" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (quotedPost != null) {
                payload["quotedPostId"] = quotedPost.id.take(128)
                payload["quotedAuthorUsername"] = quotedPost.authorUsername.take(32)
                payload["quotedCaption"] = quotedPost.caption.take(400)
            }
            if (repostOfPost != null) {
                payload["repostOfPostId"] = repostOfPost.id.take(128)
                payload["repostAuthorUsername"] = repostOfPost.authorUsername.take(32)
            }
            if (duetOfPost != null) {
                payload["duetOfPostId"] = duetOfPost.id.take(128)
                payload["duetAuthorUsername"] = duetOfPost.authorUsername.take(32)
            }
            if (stitchOfPost != null) {
                payload["stitchOfPostId"] = stitchOfPost.id.take(128)
                payload["stitchAuthorUsername"] = stitchOfPost.authorUsername.take(32)
            }
            if (cleanPollOptions.size >= 2) {
                payload["pollQuestion"] = pollQuestion.trim().ifBlank { caption.trim().take(120) }.take(240)
                payload["pollOptions"] = cleanPollOptions
                payload["pollVoteCounts"] = cleanPollOptions.map { 0L }
                payload["pollVoterIds"] = emptyList<String>()
            }
            docRef.set(payload).await()
            runCatching {
                db.collection("profiles").document(uid).update(
                    mapOf(
                        "postsCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }.onFailure { err ->
                if (err is CancellationException) throw err
                handleFirestoreError(err, OperationType.UPDATE, "profiles/$uid")
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "posts")
            Result.failure(e)
        }
    }

    suspend fun repostPost(
        originalPost: Post,
        actor: PublicProfile,
        quoteNote: String = "",
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val isQuote = quoteNote.isNotBlank()
        val res = createPost(
            author = actor,
            postType = if (isQuote) "QUOTE" else "REPOST",
            mediaUrls = originalPost.mediaUrls,
            caption = if (isQuote) quoteNote.trim() else originalPost.caption,
            location = originalPost.location,
            musicTitle = originalPost.musicTitle,
            musicArtist = originalPost.musicArtist,
            filterName = originalPost.filterName,
            aspectRatio = originalPost.aspectRatio,
            altText = originalPost.altText,
            taggedUsers = emptyList(),
            collaboratorUsername = "",
            visibility = "PUBLIC",
            hideLikeCount = false,
            commentsDisabled = false,
            paidPartnership = false,
            quotedPost = if (isQuote) originalPost else null,
            repostOfPost = originalPost,
        )
        if (res.isSuccess) {
            runCatching {
                db.collection("posts").document(originalPost.id).update(
                    mapOf(
                        "repostsCount" to FieldValue.increment(1L),
                        "sharesCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            runCatching {
                db.collection("profiles").document(uid).update(
                    mapOf(
                        "repostsCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            if (originalPost.authorId != uid) {
                runCatching {
                    sendNotification(
                        recipientId = originalPost.authorId,
                        actor = actor,
                        type = "REPOST",
                        message = if (isQuote) "quote-reposted your video" else "reposted your video",
                        targetPostId = originalPost.id,
                    )
                }
            }
        }
        return res
    }

    suspend fun incrementPostCounter(postId: String, field: String): Result<Unit> {
        if (field !in listOf("viewsCount", "sharesCount", "savesCount")) return Result.success(Unit)
        return try {
            requireUserId()
            db.collection("posts").document(postId).update(
                mapOf(
                    field to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.success(Unit)
        }
    }

    suspend fun voteOnPostPoll(post: Post, optionIndex: Int): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (optionIndex !in post.pollOptions.indices) {
            return Result.failure(IllegalArgumentException("Invalid poll option"))
        }
        if (uid in post.pollVoterIds) {
            return Result.failure(IllegalStateException("You already voted on this poll"))
        }
        return try {
            val postRef = db.collection("posts").document(post.id)
            val snap = postRef.get().await()
            val latest = snap.toObject(Post::class.java) ?: post
            if (uid in latest.pollVoterIds) {
                return Result.failure(IllegalStateException("You already voted on this poll"))
            }
            val counts = MutableList(latest.pollOptions.size) { idx ->
                latest.pollVoteCounts.getOrElse(idx) { 0L }
            }
            counts[optionIndex] = counts[optionIndex] + 1L
            val voters = (latest.pollVoterIds + uid).distinct().take(200)
            postRef.update(
                mapOf(
                    "pollVoteCounts" to counts,
                    "pollVoterIds" to voters,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "posts/${post.id}")
            Result.failure(e)
        }
    }

    suspend fun adminBoostProfile(targetUid: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            requireUserId()
            require(targetUid.isNotBlank())
            val payload = updates.toMutableMap()
            payload["updatedAt"] = FieldValue.serverTimestamp()
            db.collection("profiles").document(targetUid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "profiles/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun adminBoostPost(postId: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            requireUserId()
            require(postId.isNotBlank())
            val payload = updates.toMutableMap()
            payload["updatedAt"] = FieldValue.serverTimestamp()
            db.collection("posts").document(postId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "posts/$postId")
            Result.failure(e)
        }
    }

    suspend fun adminBoostStory(storyId: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            requireUserId()
            require(storyId.isNotBlank())
            val payload = updates.toMutableMap()
            payload["updatedAt"] = FieldValue.serverTimestamp()
            db.collection("stories").document(storyId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "stories/$storyId")
            Result.failure(e)
        }
    }

    suspend fun updatePostOwnerFields(postId: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            requireUserId()
            require(postId.isNotBlank())
            val payload = updates.toMutableMap()
            payload["updatedAt"] = FieldValue.serverTimestamp()
            db.collection("posts").document(postId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "posts/$postId")
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            require(postId.isNotBlank())
            db.collection("posts").document(postId).delete().await()
            runCatching {
                val profileRef = db.collection("profiles").document(uid)
                val snap = profileRef.get().await()
                val currentPosts = (snap.getLong("postsCount") ?: 0L)
                if (snap.exists() && currentPosts > 0L) {
                    profileRef.update(
                        mapOf(
                            "postsCount" to (currentPosts - 1L).coerceAtLeast(0L),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    ).await()
                }
            }.onFailure { err ->
                if (err is CancellationException) throw err
                handleFirestoreError(err, OperationType.UPDATE, "profiles/$uid")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "posts/$postId")
            Result.failure(e)
        }
    }

    suspend fun toggleLikePost(post: Post, actor: PublicProfile, currentlyLiked: Boolean): Result<Boolean> {
        val res = reactToPost(
            post = post,
            actor = actor,
            emoji = "❤️",
            currentEmoji = if (currentlyLiked) "❤️" else null,
        )
        return res.map { it != null }
    }

    suspend fun reactToPost(
        post: Post,
        actor: PublicProfile,
        emoji: String,
        currentEmoji: String?,
    ): Result<String?> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanEmoji = emoji.trim().ifBlank { "❤️" }.take(16)
        val likeRef = db.collection("posts").document(post.id).collection("likes").document(uid)
        val postRef = db.collection("posts").document(post.id)
        return try {
            val existingLike = likeRef.get().await()
            val serverEmoji = existingLike.getString("reactionEmoji")?.ifBlank { "❤️" }
            val removing = (currentEmoji != null && currentEmoji == cleanEmoji) ||
                (currentEmoji == null && existingLike.exists() && serverEmoji == cleanEmoji)

            if (removing) {
                if (existingLike.exists()) {
                    likeRef.delete().await()
                    val nextCount = (post.likesCount - 1L).coerceAtLeast(0L)
                    postRef.update(mapOf("likesCount" to nextCount, "updatedAt" to FieldValue.serverTimestamp())).await()
                }
                Result.success(null)
            } else {
                val alreadyExisted = existingLike.exists()
                likeRef.set(
                    mapOf(
                        "postId" to post.id,
                        "userId" to uid,
                        "username" to safeUsername(actor.username, uid),
                        "displayName" to actor.displayName.take(64),
                        "avatarData" to actor.avatarData.take(290000),
                        "reactionEmoji" to cleanEmoji,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
                if (!alreadyExisted) {
                    postRef.update(
                        mapOf("likesCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp()),
                    ).await()
                    if (post.authorId != uid) {
                        sendNotification(
                            recipientId = post.authorId,
                            actor = actor,
                            type = "LIKE",
                            message = if (cleanEmoji == "❤️") "liked your post" else "reacted $cleanEmoji to your post",
                            targetPostId = post.id,
                        )
                    }
                }
                Result.success(cleanEmoji)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "posts/${post.id}/likes/$uid")
            Result.failure(e)
        }
    }

    fun observePostLikes(postId: String, uid: String): Flow<List<PostLike>> = flow {
        require(postId.isNotBlank() && uid.isNotBlank())
        emitAll(
            db.collection("posts").document(postId).collection("likes")
                .whereEqualTo("postId", postId)
                .snapshots()
                .map { snap -> snap.toObjects(PostLike::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.LIST, "posts/$postId/likes", uid),
        )
    }

    fun observePostComments(postId: String, uid: String): Flow<List<CommentItem>> = flow {
        require(postId.isNotBlank() && uid.isNotBlank())
        emitAll(
            db.collection("posts").document(postId).collection("comments")
                .whereEqualTo("postId", postId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommentItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<CommentItem> { it.pinned }
                                .thenBy { it.createdAt ?: Timestamp(0, 0) },
                        )
                }
                .logAndRethrow(OperationType.LIST, "posts/$postId/comments", uid),
        )
    }

    suspend fun addComment(post: Post, actor: PublicProfile, text: String, parentCommentId: String = ""): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanText = text.trim().take(1000)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Comment cannot be empty"))
        return try {
            val commentRef = db.collection("posts").document(post.id).collection("comments").document()
            val payload = mutableMapOf<String, Any>(
                "postId" to post.id,
                "authorId" to uid,
                "authorUsername" to safeUsername(actor.username, uid),
                "authorAvatar" to actor.avatarData.take(290000),
                "authorVerified" to actor.verified,
                "text" to cleanText,
                "pinned" to false,
                "likesCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (parentCommentId.isNotBlank()) {
                payload["parentCommentId"] = parentCommentId
            }
            commentRef.set(payload).await()
            db.collection("posts").document(post.id).update(
                mapOf("commentsCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
            if (post.authorId != uid) {
                sendNotification(
                    recipientId = post.authorId,
                    actor = actor,
                    type = "COMMENT",
                    message = "commented: ${cleanText.take(60)}",
                    targetPostId = post.id,
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "posts/${post.id}/comments")
            Result.failure(e)
        }
    }

    suspend fun likeComment(postId: String, commentId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("posts").document(postId).collection("comments").document(commentId).update(
                mapOf("likesCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "posts/$postId/comments/$commentId")
            Result.failure(e)
        }
    }

    suspend fun pinComment(postId: String, commentId: String, pinned: Boolean): Result<Unit> {
        return try {
            requireUserId()
            db.collection("posts").document(postId).collection("comments").document(commentId).update(
                mapOf("pinned" to pinned, "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "posts/$postId/comments/$commentId")
            Result.failure(e)
        }
    }

    suspend fun deleteComment(postId: String, commentId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("posts").document(postId).collection("comments").document(commentId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "posts/$postId/comments/$commentId")
            Result.failure(e)
        }
    }

    // ==================== STORIES & HIGHLIGHTS ====================

    fun observePublicStories(uid: String): Flow<List<StoryItem>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("stories")
                .whereEqualTo("audience", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { !it.archived }
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, "stories", uid),
        )
    }

    fun observeOwnStories(uid: String): Flow<List<StoryItem>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("stories")
                .whereEqualTo("authorId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, "stories", uid),
        )
    }

    suspend fun createStory(
        author: PublicProfile,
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
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeMedia = if (mediaType in listOf("PHOTO", "TEXT", "VIDEO", "BOOMERANG", "LIVE")) mediaType else "TEXT"
        val safeAud = if (audience == "CLOSE_FRIENDS") "CLOSE_FRIENDS" else "PUBLIC"
        val safeSticker = if (stickerType in listOf("NONE", "POLL", "QUIZ", "QUESTION", "SLIDER", "COUNTDOWN", "LINK", "MENTION", "LOCATION")) stickerType else "NONE"
        return try {
            val docRef = db.collection("stories").document()
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorUsername" to safeUsername(author.username, uid),
                    "authorAvatar" to author.avatarData.take(290000),
                    "authorVerified" to author.verified,
                    "mediaData" to mediaData.take(640000),
                    "mediaType" to safeMedia,
                    "textOverlay" to textOverlay.trim().take(300),
                    "backgroundStyle" to backgroundStyle.take(40),
                    "musicTitle" to musicTitle.trim().take(100),
                    "audience" to safeAud,
                    "stickerType" to safeSticker,
                    "stickerPrompt" to stickerPrompt.trim().take(160),
                    "stickerOptionA" to stickerOptionA.trim().take(60),
                    "stickerOptionB" to stickerOptionB.trim().take(60),
                    "stickerVotesA" to 0L,
                    "stickerVotesB" to 0L,
                    "stickerSliderAvg" to 75L,
                    "stickerLinkUrl" to stickerLinkUrl.trim().take(200),
                    "archived" to false,
                    "viewsCount" to 1L,
                    "likesCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "stories")
            Result.failure(e)
        }
    }

    suspend fun interactWithStory(storyId: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            requireUserId()
            val payload = updates.toMutableMap()
            payload["updatedAt"] = FieldValue.serverTimestamp()
            db.collection("stories").document(storyId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "stories/$storyId")
            Result.failure(e)
        }
    }

    suspend fun deleteStory(storyId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("stories").document(storyId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "stories/$storyId")
            Result.failure(e)
        }
    }

    fun observePublicHighlights(uid: String): Flow<List<HighlightItem>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("highlights")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap -> snap.toObjects(HighlightItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.LIST, "highlights", uid),
        )
    }

    suspend fun createHighlight(title: String, coverData: String, storyIds: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanTitle = title.trim().ifBlank { "Highlights" }.take(32)
        return try {
            db.collection("highlights").document().set(
                mapOf(
                    "authorId" to uid,
                    "title" to cleanTitle,
                    "coverData" to coverData.take(290000),
                    "storyIds" to storyIds.take(50),
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "highlights")
            Result.failure(e)
        }
    }

    // ==================== FOLLOWS, SAVED COLLECTIONS, DRAFTS & NOTIFICATIONS ====================

    fun observeFollowing(uid: String): Flow<List<FollowRecord>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("follows")
                .whereEqualTo("followerId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(FollowRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.LIST, "follows", uid),
        )
    }

    fun observeFollowers(uid: String): Flow<List<FollowRecord>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("follows")
                .whereEqualTo("targetId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(FollowRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.LIST, "follows", uid),
        )
    }

    suspend fun toggleFollow(actor: PublicProfile, target: PublicProfile, isCurrentlyFollowing: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (uid == target.userId) return Result.success(Unit)
        val followId = "${uid}_${target.userId}"
        val followRef = db.collection("follows").document(followId)
        return try {
            val existingFollow = followRef.get().await()
            if (isCurrentlyFollowing) {
                val wasFollowing = existingFollow.exists() && existingFollow.getString("status") == "FOLLOWING"
                if (existingFollow.exists()) {
                    followRef.delete().await()
                }
                if (wasFollowing) {
                    runCatching {
                        val targetRef = db.collection("profiles").document(target.userId)
                        val targetSnap = targetRef.get().await()
                        val liveTargetFollowers = (targetSnap.getLong("followersCount") ?: target.followersCount)
                        if (targetSnap.exists() && liveTargetFollowers > 0L) {
                            targetRef.update(
                                mapOf(
                                    "followersCount" to (liveTargetFollowers - 1L).coerceAtLeast(0L),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                ),
                            ).await()
                        }
                    }.onFailure { err ->
                        if (err is CancellationException) throw err
                        handleFirestoreError(err, OperationType.UPDATE, "profiles/${target.userId}")
                    }
                    runCatching {
                        val myRef = db.collection("profiles").document(uid)
                        val mySnap = myRef.get().await()
                        val liveMyFollowing = (mySnap.getLong("followingCount") ?: actor.followingCount)
                        if (mySnap.exists() && liveMyFollowing > 0L) {
                            myRef.update(
                                mapOf(
                                    "followingCount" to (liveMyFollowing - 1L).coerceAtLeast(0L),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                ),
                            ).await()
                        }
                    }.onFailure { err ->
                        if (err is CancellationException) throw err
                        handleFirestoreError(err, OperationType.UPDATE, "profiles/$uid")
                    }
                }
            } else if (!existingFollow.exists()) {
                val status = if (target.privateAccount) "REQUESTED" else "FOLLOWING"
                followRef.set(
                    mapOf(
                        "followerId" to uid,
                        "followerUsername" to safeUsername(actor.username, uid),
                        "followerAvatar" to actor.avatarData.take(290000),
                        "targetId" to target.userId,
                        "targetUsername" to safeUsername(target.username, target.userId),
                        "targetAvatar" to target.avatarData.take(290000),
                        "status" to status,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
                if (status == "FOLLOWING") {
                    runCatching {
                        db.collection("profiles").document(target.userId).update(
                            mapOf("followersCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp()),
                        ).await()
                    }.onFailure { err ->
                        if (err is CancellationException) throw err
                        handleFirestoreError(err, OperationType.UPDATE, "profiles/${target.userId}")
                    }
                    runCatching {
                        db.collection("profiles").document(uid).update(
                            mapOf("followingCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp()),
                        ).await()
                    }.onFailure { err ->
                        if (err is CancellationException) throw err
                        handleFirestoreError(err, OperationType.UPDATE, "profiles/$uid")
                    }
                }
                sendNotification(
                    recipientId = target.userId,
                    actor = actor,
                    type = if (status == "REQUESTED") "FOLLOW_REQUEST" else "FOLLOW",
                    message = if (status == "REQUESTED") "requested to follow you" else "started following you",
                    targetPostId = "",
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "follows/$followId")
            Result.failure(e)
        }
    }

    suspend fun respondFollowRequest(followRecord: FollowRecord, accept: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val ref = db.collection("follows").document(followRecord.id)
        return try {
            if (accept) {
                ref.update(mapOf("status" to "FOLLOWING", "updatedAt" to FieldValue.serverTimestamp())).await()
                db.collection("profiles").document(uid).update(
                    mapOf("followersCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp()),
                ).await()
            } else {
                ref.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "follows/${followRecord.id}")
            Result.failure(e)
        }
    }

    fun observeSavedCollections(uid: String): Flow<List<SavedCollection>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("users").document(uid).collection("collections")
                .snapshots()
                .map { snap -> snap.toObjects(SavedCollection::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.LIST, "users/$uid/collections", uid),
        )
    }

    suspend fun createSavedCollection(name: String, initialPostId: String = "", coverData: String = ""): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanName = name.trim().ifBlank { "Saved" }.take(50)
        return try {
            db.collection("users").document(uid).collection("collections").document().set(
                mapOf(
                    "userId" to uid,
                    "name" to cleanName,
                    "postIds" to if (initialPostId.isNotBlank()) listOf(initialPostId) else emptyList(),
                    "coverData" to coverData.take(290000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$uid/collections")
            Result.failure(e)
        }
    }

    suspend fun toggleSavePostInCollection(collection: SavedCollection, postId: String, coverData: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val nextIds = if (collection.postIds.contains(postId)) {
            collection.postIds - postId
        } else {
            (collection.postIds + postId).distinct().take(100)
        }
        return try {
            db.collection("users").document(uid).collection("collections").document(collection.id).update(
                mapOf(
                    "postIds" to nextIds,
                    "coverData" to collection.coverData.ifBlank { coverData }.take(290000),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid/collections/${collection.id}")
            Result.failure(e)
        }
    }

    suspend fun deleteSavedCollection(collectionId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("users").document(uid).collection("collections").document(collectionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid/collections/$collectionId")
            Result.failure(e)
        }
    }

    fun observeDrafts(uid: String): Flow<List<DraftItem>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("users").document(uid).collection("drafts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DraftItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, "users/$uid/drafts", uid),
        )
    }

    suspend fun saveDraft(
        postType: String,
        caption: String,
        location: String,
        musicTitle: String,
        filterName: String,
        visibility: String,
        scheduledLabel: String,
        mediaData: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeType = if (postType in listOf("PHOTO", "CAROUSEL", "VIDEO", "REEL")) postType else "PHOTO"
        return try {
            db.collection("users").document(uid).collection("drafts").document().set(
                mapOf(
                    "userId" to uid,
                    "postType" to safeType,
                    "caption" to caption.trim().take(2200),
                    "location" to location.trim().take(100),
                    "musicTitle" to musicTitle.trim().take(100),
                    "filterName" to filterName.take(32),
                    "visibility" to visibility.take(24),
                    "scheduledLabel" to scheduledLabel.trim().take(64),
                    "mediaData" to mediaData.take(640000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$uid/drafts")
            Result.failure(e)
        }
    }

    suspend fun deleteDraft(draftId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("users").document(uid).collection("drafts").document(draftId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid/drafts/$draftId")
            Result.failure(e)
        }
    }

    fun observeNotifications(uid: String): Flow<List<NotificationItem>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, "users/$uid/notifications", uid),
        )
    }

    suspend fun sendNotification(
        recipientId: String,
        actor: PublicProfile,
        type: String,
        message: String,
        targetPostId: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("users").document(recipientId).collection("notifications").document().set(
                mapOf(
                    "recipientId" to recipientId,
                    "actorId" to uid,
                    "actorUsername" to safeUsername(actor.username, uid),
                    "actorAvatar" to actor.avatarData.take(290000),
                    "type" to type,
                    "message" to message.take(300),
                    "targetPostId" to targetPostId.take(128),
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$recipientId/notifications")
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(notifications: List<NotificationItem>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val batch = db.batch()
            notifications.filter { !it.read && it.id.isNotBlank() }.take(50).forEach { n ->
                batch.update(
                    db.collection("users").document(uid).collection("notifications").document(n.id),
                    "read",
                    true,
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid/notifications")
            Result.failure(e)
        }
    }
}
