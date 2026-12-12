package com.example.data

import android.content.Context
import com.example.R
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.CreatorDraft
import com.example.data.model.PostComment
import com.example.data.model.SavedCollection
import com.example.data.model.StoryItem
import com.example.data.model.UserProfile
import com.example.data.model.VideoPost
import com.example.data.model.WatchHistoryEntry
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class LumoraCommunityRepository(context: Context) {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.getString(R.string.firestore_database_id),
    )

    private fun requireUserId(): String {
        val uid = Firebase.auth.currentUser?.uid
        require(!uid.isNullOrBlank()) { "Authentication required." }
        return uid
    }

    private fun newSafeId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(16)}"

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun computeNextChatStreak(currentDays: Long, lastDayKey: String): Pair<Long, String> {
        val today = todayKey()
        if (lastDayKey == today) return maxOf(currentDays, 1L) to today
        val next = if (lastDayKey == yesterdayKey()) maxOf(currentDays, 0L) + 1L else 1L
        return next to today
    }

    // --- USER PROFILES ---

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val cleanName = (user.displayName?.takeIf { it.isNotBlank() } ?: "BanglaTok Creator").take(80)
                val baseHandle = cleanName.lowercase(Locale.US)
                    .replace(Regex("[^a-z0-9]"), "")
                    .ifBlank { "creator" }
                    .take(24)
                val payload = mapOf(
                    "uid" to user.uid,
                    "displayName" to cleanName,
                    "handle" to "${baseHandle}_${user.uid.take(4)}",
                    "bio" to "Creating short videos & neon stories on BanglaTok.",
                    "avatarData" to "",
                    "coverPreset" to "aurora",
                    "moodNote" to "Vibing on BanglaTok v4.0",
                    "moodEmoji" to "✨",
                    "voiceBioText" to "",
                    "voiceBioDurationSec" to 0,
                    "highlights" to listOf("Dhaka Nights", "Reels", "Music"),
                    "followersCount" to 0,
                    "followingCount" to 0,
                    "totalLikes" to 0,
                    "verified" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
                ensureDefaultCollections(user.uid)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun ensureDefaultCollections(uid: String) {
        val existing = db.collection("users").document(uid).collection("collections").limit(1).get().await()
        if (!existing.isEmpty) return
        val defaults = listOf(
            Triple("col_favorites", "Favorites", "⭐"),
            Triple("col_comedy", "Comedy", "😂"),
            Triple("col_music", "Music", "🎵"),
        )
        defaults.forEach { (id, name, emoji) ->
            db.collection("users").document(uid).collection("collections").document(id).set(
                mapOf(
                    "name" to name,
                    "emoji" to emoji,
                    "postIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
        }
    }

    fun observeUsers(currentUid: String): Flow<List<UserProfile>> {
        require(currentUid.isNotBlank())
        return db.collection("users")
            .limit(80)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                }
            }
    }

    suspend fun updateMyProfile(
        displayName: String,
        bio: String,
        coverPreset: String,
        moodNote: String,
        moodEmoji: String,
        voiceBioText: String,
        voiceBioDurationSec: Int,
        highlights: List<String>,
        avatarData: String? = null,
    ): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid"
        return try {
            val updates = mutableMapOf<String, Any>(
                "displayName" to displayName.trim().ifBlank { "BanglaTok Creator" }.take(80),
                "bio" to bio.trim().take(300),
                "coverPreset" to coverPreset.take(60),
                "moodNote" to moodNote.trim().take(100),
                "moodEmoji" to moodEmoji.trim().ifBlank { "✨" }.take(16),
                "voiceBioText" to voiceBioText.trim().take(160),
                "voiceBioDurationSec" to voiceBioDurationSec.coerceIn(0, 60),
                "highlights" to highlights.map { it.trim().take(24) }.filter { it.isNotBlank() }.take(12),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (avatarData != null) {
                updates["avatarData"] = avatarData.take(250_000)
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- POSTS / REELS ---

    fun observePosts(currentUid: String): Flow<List<VideoPost>> {
        require(currentUid.isNotBlank())
        return db.collection("posts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(60)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(VideoPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                }
            }
    }

    suspend fun createPost(
        author: UserProfile,
        caption: String,
        mediaData: String,
        mediaType: String,
        filterPreset: String,
        stickerText: String,
        soundId: String,
        soundTitle: String,
        challengeTag: String,
        accentHex: String,
    ): Result<String> {
        val uid = requireUserId()
        val postId = newSafeId("post")
        val path = "posts/$postId"
        return try {
            val cleanCaption = caption.trim().ifBlank { "BanglaTok moment ✨" }.take(1200)
            val tags = Regex("#[\\p{L}0-9_]+").findAll(cleanCaption).map { it.value }.distinct().take(15).toList()
            val payload = mapOf(
                "authorUid" to uid,
                "authorName" to author.displayName.take(80),
                "authorHandle" to author.handle.take(40),
                "authorAvatar" to author.avatarData.take(250_000),
                "caption" to cleanCaption,
                "hashtags" to tags,
                "mediaData" to mediaData.take(700_000),
                "mediaType" to mediaType.takeIf { it in listOf("PHOTO", "VIDEO", "CARD") }.orEmpty().ifBlank { "CARD" },
                "filterPreset" to filterPreset.take(40),
                "stickerText" to stickerText.trim().take(120),
                "soundId" to soundId.take(80),
                "soundTitle" to soundTitle.take(120),
                "challengeTag" to challengeTag.trim().take(60),
                "accentHex" to accentHex.take(16),
                "likesCount" to 0,
                "commentsCount" to 0,
                "savesCount" to 0,
                "viewsCount" to 1,
                "likedByUids" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("posts").document(postId).set(payload).await()
            Result.success(postId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLikePost(post: VideoPost): Result<Unit> {
        val uid = requireUserId()
        val path = "posts/${post.id}"
        return try {
            val alreadyLiked = uid in post.likedByUids
            val nextLiked = if (alreadyLiked) post.likedByUids - uid else (post.likedByUids + uid).distinct().take(200)
            val nextCount = maxOf(0, post.likesCount + if (alreadyLiked) -1 else 1)
            db.collection("posts").document(post.id).update(
                mapOf(
                    "likedByUids" to nextLiked,
                    "likesCount" to nextCount,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        requireUserId()
        val path = "posts/$postId"
        return try {
            db.collection("posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeComments(postId: String): Flow<List<PostComment>> {
        requireUserId()
        return db.collection("posts").document(postId).collection("comments")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .limit(100)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(PostComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                }
            }
    }

    suspend fun addComment(postId: String, authorName: String, text: String): Result<Unit> {
        val uid = requireUserId()
        val commentId = newSafeId("cmt")
        val path = "posts/$postId/comments/$commentId"
        val clean = text.trim().take(600)
        if (clean.isEmpty()) return Result.failure(IllegalArgumentException("Comment cannot be empty"))
        return try {
            val batch = db.batch()
            val commentRef = db.collection("posts").document(postId).collection("comments").document(commentId)
            batch.set(
                commentRef,
                mapOf(
                    "authorUid" to uid,
                    "authorName" to authorName.take(80),
                    "text" to clean,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.update(
                db.collection("posts").document(postId),
                mapOf(
                    "commentsCount" to FieldValue.increment(1),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- INTERACTIVE STORIES ---

    fun observeStories(currentUid: String): Flow<List<StoryItem>> {
        require(currentUid.isNotBlank())
        return db.collection("stories")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(40)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(StoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                }
            }
    }

    suspend fun createStory(
        author: UserProfile,
        caption: String,
        mediaData: String,
        musicTitle: String,
        pollQuestion: String,
        pollOptionA: String,
        pollOptionB: String,
        sliderEmoji: String,
        accentHex: String,
    ): Result<String> {
        val uid = requireUserId()
        val storyId = newSafeId("story")
        val path = "stories/$storyId"
        return try {
            val payload = mapOf(
                "authorUid" to uid,
                "authorName" to author.displayName.take(80),
                "authorAvatar" to author.avatarData.take(250_000),
                "caption" to caption.trim().ifBlank { "My BanglaTok Story ✨" }.take(300),
                "mediaData" to mediaData.take(650_000),
                "musicTitle" to musicTitle.trim().take(100),
                "pollQuestion" to pollQuestion.trim().take(140),
                "pollOptionA" to pollOptionA.trim().take(60),
                "pollOptionB" to pollOptionB.trim().take(60),
                "pollVotes" to emptyMap<String, String>(),
                "sliderEmoji" to sliderEmoji.trim().ifBlank { "🔥" }.take(16),
                "sliderScores" to emptyMap<String, Long>(),
                "accentHex" to accentHex.take(16),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("stories").document(storyId).set(payload).await()
            Result.success(storyId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun voteStoryPoll(story: StoryItem, option: String): Result<Unit> {
        val uid = requireUserId()
        val path = "stories/${story.id}"
        return try {
            val updatedVotes = story.pollVotes.toMutableMap().apply { put(uid, option) }
            db.collection("stories").document(story.id).update(
                mapOf(
                    "pollVotes" to updatedVotes,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitStorySlider(story: StoryItem, scorePercent: Int): Result<Unit> {
        val uid = requireUserId()
        val path = "stories/${story.id}"
        return try {
            val updatedScores = story.sliderScores.toMutableMap().apply {
                put(uid, scorePercent.coerceIn(0, 100).toLong())
            }
            db.collection("stories").document(story.id).update(
                mapOf(
                    "sliderScores" to updatedScores,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- SAVED COLLECTIONS, WATCH HISTORY & DRAFTS (USER-OWNED SUBCOLLECTIONS) ---

    fun observeCollections(uid: String): Flow<List<SavedCollection>> {
        require(uid.isNotBlank())
        return db.collection("users").document(uid).collection("collections")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(SavedCollection::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                }
            }
    }

    suspend fun createCollection(name: String, emoji: String): Result<Unit> {
        val uid = requireUserId()
        val id = newSafeId("col")
        val path = "users/$uid/collections/$id"
        return try {
            db.collection("users").document(uid).collection("collections").document(id).set(
                mapOf(
                    "name" to name.trim().ifBlank { "My Playlist" }.take(60),
                    "emoji" to emoji.trim().ifBlank { "🎬" }.take(12),
                    "postIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePostInCollection(collection: SavedCollection, postId: String): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid/collections/${collection.id}"
        return try {
            val alreadySaved = postId in collection.postIds
            val nextIds = if (alreadySaved) collection.postIds - postId else (collection.postIds + postId).distinct().take(100)
            db.collection("users").document(uid).collection("collections").document(collection.id).update(
                mapOf(
                    "postIds" to nextIds,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            runCatching {
                db.collection("posts").document(postId).update(
                    mapOf(
                        "savesCount" to FieldValue.increment(if (alreadySaved) -1 else 1),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeWatchHistory(uid: String): Flow<List<WatchHistoryEntry>> {
        require(uid.isNotBlank())
        return db.collection("users").document(uid).collection("watchHistory")
            .orderBy("watchedAt", Query.Direction.DESCENDING)
            .limit(40)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(WatchHistoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                }
            }
    }

    suspend fun recordWatchHistory(post: VideoPost): Result<Unit> {
        val uid = requireUserId()
        val safeDocId = "hist_${post.id}".take(128).replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val path = "users/$uid/watchHistory/$safeDocId"
        return try {
            db.collection("users").document(uid).collection("watchHistory").document(safeDocId).set(
                mapOf(
                    "postId" to post.id,
                    "caption" to post.caption.take(300),
                    "authorName" to post.authorName.take(80),
                    "soundTitle" to post.soundTitle.take(120),
                    "accentHex" to post.accentHex.take(16),
                    "watchedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeDrafts(uid: String): Flow<List<CreatorDraft>> {
        require(uid.isNotBlank())
        return db.collection("users").document(uid).collection("drafts")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(30)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(CreatorDraft::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                }
            }
    }

    suspend fun saveDraft(
        caption: String,
        mediaData: String,
        filterPreset: String,
        stickerText: String,
        soundId: String,
        soundTitle: String,
        challengeTag: String,
    ): Result<Unit> {
        val uid = requireUserId()
        val draftId = newSafeId("draft")
        val path = "users/$uid/drafts/$draftId"
        return try {
            db.collection("users").document(uid).collection("drafts").document(draftId).set(
                mapOf(
                    "caption" to caption.trim().take(1200),
                    "mediaData" to mediaData.take(650_000),
                    "filterPreset" to filterPreset.take(40),
                    "stickerText" to stickerText.trim().take(120),
                    "soundId" to soundId.take(80),
                    "soundTitle" to soundTitle.take(120),
                    "challengeTag" to challengeTag.trim().take(60),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDraft(draftId: String): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid/drafts/$draftId"
        return try {
            db.collection("users").document(uid).collection("drafts").document(draftId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- CHAT STUDIO (DIRECT MESSAGES + SYNCED GALLERY WALLPAPER + POLLS + PINS + STARS + STREAKS + VANISH MODE) ---

    fun observeChats(currentUid: String): Flow<List<ChatThread>> {
        require(currentUid.isNotBlank())
        return db.collection("chats")
            .whereArrayContains("memberUids", currentUid)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(ChatThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }
    }

    fun observeMessages(chatId: String, currentUid: String): Flow<List<ChatMessage>> {
        require(currentUid.isNotBlank())
        return db.collection("chats").document(chatId).collection("messages")
            .whereArrayContains("memberUids", currentUid)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                }.sortedBy { it.createdAt?.toDate()?.time ?: 0L }
            }
    }

    suspend fun openOrCreateDirectChat(
        me: UserProfile,
        peer: UserProfile,
    ): Result<String> {
        val myUid = requireUserId()
        val peerUid = peer.uid.ifBlank { peer.id }
        val sorted = listOf(myUid, peerUid).distinct().sorted()
        val chatId = if (sorted.size == 1) "chat_self_${myUid.take(24)}" else "chat_${sorted[0].take(16)}_${sorted[1].take(16)}"
        val path = "chats/$chatId"
        return try {
            val docRef = db.collection("chats").document(chatId)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val names = mutableMapOf(myUid to me.displayName)
                val avatars = mutableMapOf(myUid to me.avatarData)
                if (peerUid != myUid) {
                    names[peerUid] = peer.displayName
                    avatars[peerUid] = peer.avatarData
                }
                docRef.set(
                    mapOf(
                        "memberUids" to sorted,
                        "memberNames" to names,
                        "memberAvatars" to avatars,
                        "lastMessage" to "Say Salaam on BanglaTok Chat Studio ✨",
                        "lastSenderUid" to myUid,
                        "themeName" to "BanglaTok Neon",
                        "customWallpaperData" to "",
                        "wallpaperBlur" to 6,
                        "wallpaperDim" to 36,
                        "bubbleStyle" to "ROUNDED",
                        "customBubbleStartHex" to "",
                        "customBubbleEndHex" to "",
                        "pinnedMessageId" to "",
                        "pinnedMessagePreview" to "",
                        "streakDays" to 1,
                        "lastStreakDayKey" to todayKey(),
                        "vanishMode" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(chatId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        chat: ChatThread,
        senderName: String,
        text: String,
        mediaData: String = "",
        mediaType: String = "TEXT",
        replyToPreview: String = "",
    ): Result<Unit> {
        val uid = requireUserId()
        val msgId = newSafeId("msg")
        val path = "chats/${chat.id}/messages/$msgId"
        return try {
            val (nextStreak, dayKey) = computeNextChatStreak(chat.streakDays, chat.lastStreakDayKey)
            val batch = db.batch()
            val msgRef = db.collection("chats").document(chat.id).collection("messages").document(msgId)
            batch.set(
                msgRef,
                mapOf(
                    "memberUids" to chat.memberUids,
                    "senderUid" to uid,
                    "senderName" to senderName.take(80),
                    "text" to text.trim().take(2000),
                    "mediaData" to mediaData.take(650_000),
                    "mediaType" to mediaType,
                    "replyToPreview" to replyToPreview.trim().take(200),
                    "reactions" to emptyMap<String, String>(),
                    "starredByUids" to emptyList<String>(),
                    "pollQuestion" to "",
                    "pollOptions" to emptyList<String>(),
                    "pollVotes" to emptyMap<String, Long>(),
                    "vanish" to chat.vanishMode,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            val preview = when {
                chat.vanishMode -> "👻 Vanish message"
                mediaType == "PHOTO" -> "📷 Photo"
                mediaType == "VOICE" -> "🎙️ Voice note"
                else -> text.trim().take(120)
            }
            batch.update(
                db.collection("chats").document(chat.id),
                mapOf(
                    "lastMessage" to preview,
                    "lastSenderUid" to uid,
                    "streakDays" to nextStreak,
                    "lastStreakDayKey" to dayKey,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendPollMessage(
        chat: ChatThread,
        senderName: String,
        question: String,
        options: List<String>,
    ): Result<Unit> {
        val uid = requireUserId()
        val msgId = newSafeId("poll")
        val path = "chats/${chat.id}/messages/$msgId"
        val cleanOptions = options.map { it.trim().take(60) }.filter { it.isNotBlank() }.take(4)
        if (question.isBlank() || cleanOptions.size < 2) {
            return Result.failure(IllegalArgumentException("Poll needs a question and at least 2 options."))
        }
        return try {
            val (nextStreak, dayKey) = computeNextChatStreak(chat.streakDays, chat.lastStreakDayKey)
            val batch = db.batch()
            val msgRef = db.collection("chats").document(chat.id).collection("messages").document(msgId)
            batch.set(
                msgRef,
                mapOf(
                    "memberUids" to chat.memberUids,
                    "senderUid" to uid,
                    "senderName" to senderName.take(80),
                    "text" to "📊 ${question.trim().take(180)}",
                    "mediaData" to "",
                    "mediaType" to "POLL",
                    "replyToPreview" to "",
                    "reactions" to emptyMap<String, String>(),
                    "starredByUids" to emptyList<String>(),
                    "pollQuestion" to question.trim().take(200),
                    "pollOptions" to cleanOptions,
                    "pollVotes" to emptyMap<String, Long>(),
                    "vanish" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.update(
                db.collection("chats").document(chat.id),
                mapOf(
                    "lastMessage" to "📊 Poll: ${question.trim().take(90)}",
                    "lastSenderUid" to uid,
                    "streakDays" to nextStreak,
                    "lastStreakDayKey" to dayKey,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun voteInChatPoll(chatId: String, message: ChatMessage, optionIndex: Int): Result<Unit> {
        val uid = requireUserId()
        val path = "chats/$chatId/messages/${message.id}"
        return try {
            val votes = message.pollVotes.toMutableMap()
            votes[uid] = optionIndex
            db.collection("chats").document(chatId).collection("messages").document(message.id).update(
                mapOf(
                    "pollVotes" to votes,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleMessageReaction(chatId: String, message: ChatMessage, emoji: String): Result<Unit> {
        val uid = requireUserId()
        val path = "chats/$chatId/messages/${message.id}"
        return try {
            val map = message.reactions.toMutableMap()
            if (map[uid] == emoji) map.remove(uid) else map[uid] = emoji
            db.collection("chats").document(chatId).collection("messages").document(message.id).update(
                mapOf(
                    "reactions" to map,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleStarMessage(chatId: String, message: ChatMessage): Result<Unit> {
        val uid = requireUserId()
        val path = "chats/$chatId/messages/${message.id}"
        return try {
            val next = if (uid in message.starredByUids) {
                message.starredByUids - uid
            } else {
                (message.starredByUids + uid).distinct().take(20)
            }
            db.collection("chats").document(chatId).collection("messages").document(message.id).update(
                mapOf(
                    "starredByUids" to next,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setPinnedMessage(chatId: String, messageId: String, preview: String): Result<Unit> {
        requireUserId()
        val path = "chats/$chatId"
        return try {
            db.collection("chats").document(chatId).update(
                mapOf(
                    "pinnedMessageId" to messageId.take(128),
                    "pinnedMessagePreview" to preview.take(200),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateChatStudioTheme(
        chatId: String,
        themeName: String,
        customWallpaperData: String,
        wallpaperBlur: Int,
        wallpaperDim: Int,
        bubbleStyle: String,
        customBubbleStartHex: String,
        customBubbleEndHex: String,
    ): Result<Unit> {
        requireUserId()
        val path = "chats/$chatId"
        return try {
            db.collection("chats").document(chatId).update(
                mapOf(
                    "themeName" to themeName.take(60),
                    "customWallpaperData" to customWallpaperData.take(650_000),
                    "wallpaperBlur" to wallpaperBlur.coerceIn(0, 24),
                    "wallpaperDim" to wallpaperDim.coerceIn(0, 85),
                    "bubbleStyle" to bubbleStyle.takeIf { it in listOf("", "ROUNDED", "GLASS", "NEON_OUTLINE", "PILL") }.orEmpty(),
                    "customBubbleStartHex" to customBubbleStartHex.take(16),
                    "customBubbleEndHex" to customBubbleEndHex.take(16),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleVanishMode(chatId: String, enabled: Boolean): Result<Unit> {
        requireUserId()
        val path = "chats/$chatId"
        return try {
            db.collection("chats").document(chatId).update(
                mapOf(
                    "vanishMode" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearVanishMessages(chatId: String, vanishMessages: List<ChatMessage>): Result<Unit> {
        requireUserId()
        return try {
            val batch = db.batch()
            vanishMessages.filter { it.vanish }.take(40).forEach { msg ->
                batch.delete(db.collection("chats").document(chatId).collection("messages").document(msg.id))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, "chats/$chatId/messages")
            Result.failure(e)
        }
    }
}
