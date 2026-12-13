package com.example.data

import android.content.Context
import com.example.R
import com.example.data.model.MessengerCall
import com.example.data.model.MessengerChat
import com.example.data.model.MessengerMessage
import com.example.data.model.MessengerStory
import com.example.data.model.MessengerUser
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

class MessengerRepository(context: Context) {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.getString(R.string.firestore_database_id),
    )

    private fun requireUid(): String {
        val uid = Firebase.auth.currentUser?.uid
        require(!uid.isNullOrBlank()) { "Sign-in required." }
        return uid
    }

    private fun newId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(16)}"

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    private fun nextStreak(currentDays: Long, lastDayKey: String): Pair<Long, String> {
        val today = todayKey()
        if (lastDayKey == today) return maxOf(currentDays, 1L) to today
        val next = if (lastDayKey == yesterdayKey()) maxOf(currentDays, 0L) + 1L else 1L
        return next to today
    }

    // --- USERS & ACTIVE PRESENCE ---

    suspend fun ensureUserProfile(user: FirebaseUser, activeStatus: Boolean): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val ref = db.collection("users").document(user.uid)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val cleanName = (user.displayName?.takeIf { it.isNotBlank() } ?: "Messenger User").take(80)
                val baseUser = cleanName.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "").ifBlank { "user" }.take(22)
                ref.set(
                    mapOf(
                        "uid" to user.uid,
                        "displayName" to cleanName,
                        "username" to "${baseUser}_${user.uid.take(4)}",
                        "bio" to "Available on PS Messenger",
                        "avatarData" to "",
                        "activeStatus" to activeStatus,
                        "noteText" to "",
                        "noteEmoji" to "✨",
                        "lastSeenAt" to FieldValue.serverTimestamp(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "activeStatus" to activeStatus,
                        "lastSeenAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUsers(currentUid: String): Flow<List<MessengerUser>> {
        require(currentUid.isNotBlank())
        return db.collection("users")
            .limit(100)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(MessengerUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                }
            }
    }

    suspend fun updateMyProfile(
        displayName: String,
        bio: String,
        noteText: String,
        noteEmoji: String,
        activeStatus: Boolean,
        avatarData: String? = null,
    ): Result<Unit> {
        val uid = requireUid()
        val path = "users/$uid"
        return try {
            val map = mutableMapOf<String, Any>(
                "displayName" to displayName.trim().ifBlank { "Messenger User" }.take(80),
                "bio" to bio.trim().take(240),
                "noteText" to noteText.trim().take(100),
                "noteEmoji" to noteEmoji.trim().ifBlank { "✨" }.take(16),
                "activeStatus" to activeStatus,
                "lastSeenAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (avatarData != null) {
                map["avatarData"] = avatarData.take(320_000)
            }
            db.collection("users").document(uid).update(map).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMyNote(noteText: String, noteEmoji: String): Result<Unit> {
        val uid = requireUid()
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "noteText" to noteText.trim().take(100),
                    "noteEmoji" to noteEmoji.trim().ifBlank { "✨" }.take(16),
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

    suspend fun setActiveStatus(active: Boolean): Result<Unit> {
        val uid = requireUid()
        return runCatching {
            db.collection("users").document(uid).update(
                mapOf(
                    "activeStatus" to active,
                    "lastSeenAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
        }
    }

    // --- CHATS (1-ON-1 & GROUPS) ---

    fun observeChats(currentUid: String): Flow<List<MessengerChat>> {
        require(currentUid.isNotBlank())
        return db.collection("chats")
            .whereArrayContains("memberUids", currentUid)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(MessengerChat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                }.sortedWith(
                    compareByDescending<MessengerChat> { currentUid in it.pinnedByUids }
                        .thenByDescending { it.updatedAt?.seconds ?: 0L },
                )
            }
    }

    fun observeMessages(chatId: String, currentUid: String): Flow<List<MessengerMessage>> {
        require(currentUid.isNotBlank())
        return db.collection("chats").document(chatId).collection("messages")
            .whereArrayContains("memberUids", currentUid)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(MessengerMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                }.sortedBy { it.createdAt?.toDate()?.time ?: 0L }
            }
    }

    suspend fun openOrCreateDirectChat(me: MessengerUser, peer: MessengerUser): Result<String> {
        val myUid = requireUid()
        val peerUid = peer.uid.ifBlank { peer.id }
        val sorted = listOf(myUid, peerUid).distinct().sorted()
        val chatId = if (sorted.size == 1) "dm_self_${myUid.take(24)}" else "dm_${sorted[0].take(16)}_${sorted[1].take(16)}"
        val path = "chats/$chatId"
        return try {
            val ref = db.collection("chats").document(chatId)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val names = mutableMapOf(myUid to me.displayName)
                val avatars = mutableMapOf(myUid to me.avatarData)
                if (peerUid != myUid) {
                    names[peerUid] = peer.displayName
                    avatars[peerUid] = peer.avatarData
                }
                ref.set(
                    mapOf(
                        "isGroup" to false,
                        "groupName" to "",
                        "groupEmoji" to "💬",
                        "memberUids" to sorted,
                        "memberNames" to names,
                        "memberAvatars" to avatars,
                        "lastMessage" to "Wave to start chatting 👋",
                        "lastSenderUid" to myUid,
                        "lastReadBy" to mapOf(myUid to System.currentTimeMillis()),
                        "typingUids" to emptyList<String>(),
                        "mutedByUids" to emptyList<String>(),
                        "archivedByUids" to emptyList<String>(),
                        "pinnedByUids" to emptyList<String>(),
                        "themeName" to "Messenger Blue",
                        "quickReactionEmoji" to "👍",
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

    suspend fun createGroupChat(
        me: MessengerUser,
        peers: List<MessengerUser>,
        groupName: String,
        groupEmoji: String,
    ): Result<String> {
        val myUid = requireUid()
        val chatId = newId("grp")
        val path = "chats/$chatId"
        val memberList = (listOf(myUid) + peers.map { it.uid.ifBlank { it.id } }).distinct().take(50)
        val names = mutableMapOf(myUid to me.displayName)
        val avatars = mutableMapOf(myUid to me.avatarData)
        peers.forEach { p ->
            val pUid = p.uid.ifBlank { p.id }
            names[pUid] = p.displayName
            avatars[pUid] = p.avatarData
        }
        return try {
            db.collection("chats").document(chatId).set(
                mapOf(
                    "isGroup" to true,
                    "groupName" to groupName.trim().ifBlank { "Group Chat" }.take(80),
                    "groupEmoji" to groupEmoji.trim().ifBlank { "👥" }.take(12),
                    "memberUids" to memberList,
                    "memberNames" to names,
                    "memberAvatars" to avatars,
                    "lastMessage" to "${me.displayName} created the group",
                    "lastSenderUid" to myUid,
                    "lastReadBy" to mapOf(myUid to System.currentTimeMillis()),
                    "typingUids" to emptyList<String>(),
                    "mutedByUids" to emptyList<String>(),
                    "archivedByUids" to emptyList<String>(),
                    "pinnedByUids" to emptyList<String>(),
                    "themeName" to "Messenger Blue",
                    "quickReactionEmoji" to "👍",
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
            Result.success(chatId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        chat: MessengerChat,
        senderName: String,
        text: String,
        mediaData: String = "",
        mediaType: String = "TEXT",
        voiceDurationSec: Int = 0,
        replyToPreview: String = "",
    ): Result<Unit> {
        val uid = requireUid()
        val msgId = newId("msg")
        val path = "chats/${chat.id}/messages/$msgId"
        return try {
            val (nextStreakDays, dayKey) = nextStreak(chat.streakDays, chat.lastStreakDayKey)
            val batch = db.batch()
            val msgRef = db.collection("chats").document(chat.id).collection("messages").document(msgId)
            batch.set(
                msgRef,
                mapOf(
                    "memberUids" to chat.memberUids,
                    "senderUid" to uid,
                    "senderName" to senderName.take(80),
                    "text" to text.trim().take(2400),
                    "mediaData" to mediaData.take(700_000),
                    "mediaType" to mediaType,
                    "voiceDurationSec" to voiceDurationSec.coerceIn(0, 60),
                    "replyToPreview" to replyToPreview.trim().take(200),
                    "reactions" to emptyMap<String, String>(),
                    "starredByUids" to emptyList<String>(),
                    "pollQuestion" to "",
                    "pollOptions" to emptyList<String>(),
                    "pollVotes" to emptyMap<String, Int>(),
                    "vanish" to chat.vanishMode,
                    "unsent" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            val preview = when {
                chat.vanishMode -> "👻 Vanish message"
                mediaType == "PHOTO" -> "📷 Sent a photo"
                mediaType == "VOICE" -> "🎙️ Voice note (${voiceDurationSec}s)"
                mediaType == "CALL" -> text.trim().take(120)
                else -> text.trim().take(120)
            }
            val nextRead = chat.lastReadBy.toMutableMap().apply { put(uid, System.currentTimeMillis()) }
            val nextTyping = chat.typingUids - uid
            batch.update(
                db.collection("chats").document(chat.id),
                mapOf(
                    "lastMessage" to preview,
                    "lastSenderUid" to uid,
                    "lastReadBy" to nextRead,
                    "typingUids" to nextTyping,
                    "streakDays" to nextStreakDays,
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
        chat: MessengerChat,
        senderName: String,
        question: String,
        options: List<String>,
    ): Result<Unit> {
        val uid = requireUid()
        val msgId = newId("poll")
        val path = "chats/${chat.id}/messages/$msgId"
        val cleanOpts = options.map { it.trim().take(60) }.filter { it.isNotBlank() }.take(4)
        if (question.isBlank() || cleanOpts.size < 2) {
            return Result.failure(IllegalArgumentException("Poll needs a question and at least 2 options."))
        }
        return try {
            val (nextStreakDays, dayKey) = nextStreak(chat.streakDays, chat.lastStreakDayKey)
            val batch = db.batch()
            val msgRef = db.collection("chats").document(chat.id).collection("messages").document(msgId)
            batch.set(
                msgRef,
                mapOf(
                    "memberUids" to chat.memberUids,
                    "senderUid" to uid,
                    "senderName" to senderName.take(80),
                    "text" to "📊 ${question.trim().take(160)}",
                    "mediaData" to "",
                    "mediaType" to "POLL",
                    "voiceDurationSec" to 0,
                    "replyToPreview" to "",
                    "reactions" to emptyMap<String, String>(),
                    "starredByUids" to emptyList<String>(),
                    "pollQuestion" to question.trim().take(160),
                    "pollOptions" to cleanOpts,
                    "pollVotes" to emptyMap<String, Int>(),
                    "vanish" to chat.vanishMode,
                    "unsent" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.update(
                db.collection("chats").document(chat.id),
                mapOf(
                    "lastMessage" to "📊 Poll: ${question.trim().take(80)}",
                    "lastSenderUid" to uid,
                    "streakDays" to nextStreakDays,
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

    suspend fun setTyping(chat: MessengerChat, isTyping: Boolean) {
        val uid = runCatching { requireUid() }.getOrNull() ?: return
        val currentTyping = chat.typingUids
        val alreadyTyping = uid in currentTyping
        if (isTyping == alreadyTyping) return
        val next = if (isTyping) (currentTyping + uid).distinct() else currentTyping - uid
        runCatching {
            db.collection("chats").document(chat.id).update(
                mapOf(
                    "typingUids" to next,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
        }
    }

    suspend fun markChatRead(chat: MessengerChat) {
        val uid = runCatching { requireUid() }.getOrNull() ?: return
        val nextRead = chat.lastReadBy.toMutableMap().apply { put(uid, System.currentTimeMillis()) }
        runCatching {
            db.collection("chats").document(chat.id).update(
                mapOf(
                    "lastReadBy" to nextRead,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
        }
    }

    suspend fun toggleReaction(chatId: String, msg: MessengerMessage, emoji: String): Result<Unit> {
        val uid = requireUid()
        val path = "chats/$chatId/messages/${msg.id}"
        return try {
            val next = msg.reactions.toMutableMap()
            if (next[uid] == emoji) next.remove(uid) else next[uid] = emoji
            db.collection("chats").document(chatId).collection("messages").document(msg.id).update(
                mapOf("reactions" to next, "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleStarMessage(chatId: String, msg: MessengerMessage): Result<Unit> {
        val uid = requireUid()
        val path = "chats/$chatId/messages/${msg.id}"
        return try {
            val next = if (uid in msg.starredByUids) msg.starredByUids - uid else (msg.starredByUids + uid).distinct()
            db.collection("chats").document(chatId).collection("messages").document(msg.id).update(
                mapOf("starredByUids" to next, "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun votePoll(chatId: String, msg: MessengerMessage, optionIndex: Int): Result<Unit> {
        val uid = requireUid()
        val path = "chats/$chatId/messages/${msg.id}"
        return try {
            val next = msg.pollVotes.toMutableMap().apply { put(uid, optionIndex) }
            db.collection("chats").document(chatId).collection("messages").document(msg.id).update(
                mapOf("pollVotes" to next, "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun unsendMessage(chatId: String, messageId: String): Result<Unit> {
        requireUid()
        val path = "chats/$chatId/messages/$messageId"
        return try {
            db.collection("chats").document(chatId).collection("messages").document(messageId).update(
                mapOf(
                    "unsent" to true,
                    "text" to "",
                    "mediaData" to "",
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

    suspend fun pinMessage(chatId: String, messageId: String, preview: String): Result<Unit> {
        requireUid()
        return runCatching {
            db.collection("chats").document(chatId).update(
                mapOf(
                    "pinnedMessageId" to messageId,
                    "pinnedMessagePreview" to preview.take(120),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
        }
    }

    suspend fun toggleChatListFlag(chat: MessengerChat, field: String): Result<Unit> {
        val uid = requireUid()
        val current = when (field) {
            "mutedByUids" -> chat.mutedByUids
            "archivedByUids" -> chat.archivedByUids
            "pinnedByUids" -> chat.pinnedByUids
            else -> emptyList()
        }
        val next = if (uid in current) current - uid else (current + uid).distinct()
        return runCatching {
            db.collection("chats").document(chat.id).update(
                mapOf(field to next, "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
        }
    }

    suspend fun updateChatCustomization(
        chatId: String,
        themeName: String,
        quickReactionEmoji: String,
        customWallpaperData: String,
        wallpaperBlur: Int,
        wallpaperDim: Int,
        bubbleStyle: String,
        customBubbleStartHex: String,
        customBubbleEndHex: String,
    ): Result<Unit> {
        requireUid()
        val path = "chats/$chatId"
        return try {
            db.collection("chats").document(chatId).update(
                mapOf(
                    "themeName" to themeName.take(40),
                    "quickReactionEmoji" to quickReactionEmoji.ifBlank { "👍" }.take(12),
                    "customWallpaperData" to customWallpaperData.take(650_000),
                    "wallpaperBlur" to wallpaperBlur.coerceIn(0, 30),
                    "wallpaperDim" to wallpaperDim.coerceIn(0, 90),
                    "bubbleStyle" to bubbleStyle.take(24),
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
        requireUid()
        return runCatching {
            db.collection("chats").document(chatId).update(
                mapOf("vanishMode" to enabled, "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
        }
    }

    // --- LIVE AUDIO & VIDEO CALLING ---

    fun observeCalls(currentUid: String): Flow<List<MessengerCall>> {
        require(currentUid.isNotBlank())
        return db.collection("calls")
            .whereArrayContains("participantUids", currentUid)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(MessengerCall::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                }.sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
    }

    suspend fun startCall(
        caller: MessengerUser,
        callee: MessengerUser,
        chatId: String,
        callType: String,
    ): Result<MessengerCall> {
        val callerUid = requireUid()
        val calleeUid = callee.uid.ifBlank { callee.id }
        val callId = newId("call")
        val path = "calls/$callId"
        return try {
            val payload = mapOf(
                "callerUid" to callerUid,
                "callerName" to caller.displayName.take(80),
                "callerAvatar" to caller.avatarData.take(250_000),
                "calleeUid" to calleeUid,
                "calleeName" to callee.displayName.take(80),
                "calleeAvatar" to callee.avatarData.take(250_000),
                "participantUids" to listOf(callerUid, calleeUid),
                "chatId" to chatId,
                "callType" to if (callType == "VIDEO") "VIDEO" else "AUDIO",
                "status" to "RINGING",
                "durationSec" to 0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("calls").document(callId).set(payload).await()
            Result.success(
                MessengerCall(
                    id = callId,
                    callerUid = callerUid,
                    callerName = caller.displayName,
                    callerAvatar = caller.avatarData,
                    calleeUid = calleeUid,
                    calleeName = callee.displayName,
                    calleeAvatar = callee.avatarData,
                    participantUids = listOf(callerUid, calleeUid),
                    chatId = chatId,
                    callType = if (callType == "VIDEO") "VIDEO" else "AUDIO",
                    status = "RINGING",
                    durationSec = 0,
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCallStatus(callId: String, status: String, durationSec: Int = 0): Result<Unit> {
        requireUid()
        val path = "calls/$callId"
        return try {
            db.collection("calls").document(callId).update(
                mapOf(
                    "status" to status,
                    "durationSec" to durationSec.coerceAtLeast(0),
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

    // --- STORIES ---

    fun observeStories(currentUid: String): Flow<List<MessengerStory>> {
        require(currentUid.isNotBlank())
        return db.collection("stories")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(40)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(MessengerStory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                }
            }
    }

    suspend fun createStory(
        author: MessengerUser,
        caption: String,
        mediaData: String,
        pollQuestion: String,
        pollOptionA: String,
        pollOptionB: String,
        sliderEmoji: String,
        accentHex: String,
    ): Result<Unit> {
        val uid = requireUid()
        val id = newId("story")
        val path = "stories/$id"
        return try {
            db.collection("stories").document(id).set(
                mapOf(
                    "authorUid" to uid,
                    "authorName" to author.displayName.take(80),
                    "authorAvatar" to author.avatarData.take(250_000),
                    "caption" to caption.trim().ifBlank { "New Story ✨" }.take(300),
                    "mediaData" to mediaData.take(650_000),
                    "pollQuestion" to pollQuestion.trim().take(120),
                    "pollOptionA" to pollOptionA.trim().take(50),
                    "pollOptionB" to pollOptionB.trim().take(50),
                    "pollVotes" to emptyMap<String, String>(),
                    "sliderEmoji" to sliderEmoji.ifBlank { "❤️" }.take(12),
                    "sliderScores" to emptyMap<String, Long>(),
                    "accentHex" to accentHex.take(16),
                    "viewedByUids" to listOf(uid),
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

    suspend fun markStoryViewed(story: MessengerStory) {
        val uid = runCatching { requireUid() }.getOrNull() ?: return
        if (uid in story.viewedByUids) return
        runCatching {
            db.collection("stories").document(story.id).update(
                mapOf(
                    "viewedByUids" to (story.viewedByUids + uid).distinct(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
        }
    }

    suspend fun voteStoryPoll(story: MessengerStory, option: String): Result<Unit> {
        val uid = requireUid()
        val next = story.pollVotes.toMutableMap().apply { put(uid, option) }
        return runCatching {
            db.collection("stories").document(story.id).update(
                mapOf("pollVotes" to next, "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
        }
    }

    suspend fun submitStorySlider(story: MessengerStory, scorePercent: Int): Result<Unit> {
        val uid = requireUid()
        val next = story.sliderScores.toMutableMap().apply { put(uid, scorePercent.coerceIn(0, 100).toLong()) }
        return runCatching {
            db.collection("stories").document(story.id).update(
                mapOf("sliderScores" to next, "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
        }
    }
}
