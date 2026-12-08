package com.example.data

import com.example.data.model.AdminRecord
import com.example.data.model.BroadcastChannel
import com.example.data.model.ChannelUpdate
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.CommunityEvent
import com.example.data.model.ModerationReport
import com.example.data.model.PlatformAnnouncement
import com.example.data.model.PlatformConfig
import com.example.data.model.PublicProfile
import java.util.UUID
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

class LumoraCommunityRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("User must be signed in.")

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

    // ==================== DIRECT MESSAGES & CALLING ====================

    fun observeChats(uid: String): Flow<List<ChatThread>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("chats")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, "chats", uid),
        )
    }

    fun observeMessages(chatId: String, uid: String): Flow<List<ChatMessage>> = flow {
        require(chatId.isNotBlank() && uid.isNotBlank())
        emitAll(
            db.collection("chats").document(chatId).collection("messages")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, "chats/$chatId/messages", uid),
        )
    }

    suspend fun createOrOpenChat(
        me: PublicProfile,
        otherMembers: List<PublicProfile>,
        groupTitle: String = "",
        folder: String = "PRIMARY",
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val allUids = (listOf(uid) + otherMembers.map { it.userId }).distinct().take(20)
        val allNames = (listOf(me.username) + otherMembers.map { it.username }).distinct().take(20)
        val isGroup = allUids.size > 2
        val title = when {
            groupTitle.isNotBlank() -> groupTitle.trim().take(80)
            otherMembers.size == 1 -> otherMembers.first().username.ifBlank { "BanglaTok Friend" }
            else -> allNames.joinToString(", ").take(80)
        }
        return try {
            val isDeterministicDirect = !isGroup && otherMembers.size == 1
            val chatRef = if (isDeterministicDirect) {
                val deterministicId = allUids.sorted().joinToString("_")
                db.collection("chats").document(deterministicId)
            } else {
                db.collection("chats").document()
            }
            val alreadyExists = if (isDeterministicDirect) {
                chatRef.get().await().exists()
            } else {
                false
            }
            if (!alreadyExists) {
                chatRef.set(
                    mapOf(
                        "memberUids" to allUids,
                        "memberNames" to allNames,
                        "title" to title,
                        "groupChat" to isGroup,
                        "folder" to folder,
                        "themeName" to "Messenger",
                        "quickEmoji" to "👍",
                        "nicknames" to emptyMap<String, String>(),
                        "deliveredToUids" to listOf(uid),
                        "seenByUids" to listOf(uid),
                        "lastMessageId" to "",
                        "vanishMode" to false,
                        "pinnedByUids" to emptyList<String>(),
                        "mutedByUids" to emptyList<String>(),
                        "lastMessageText" to "Started a BanglaTok chat",
                        "lastMessageSenderId" to uid,
                        "typingUids" to emptyList<String>(),
                        "activeCallType" to "NONE",
                        "activeCallHostId" to "",
                        "activeCallStatus" to "IDLE",
                        "activeCallId" to "",
                        "activeCallStartedAt" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(chatRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "chats")
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        chat: ChatThread,
        sender: PublicProfile,
        text: String,
        messageType: String = "TEXT",
        mediaData: String = "",
        voiceDurationSec: Long = 0L,
        sharedPostId: String = "",
        replyToPreview: String = "",
        forwarded: Boolean = false,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeType = if (messageType in listOf("TEXT", "IMAGE", "VIDEO", "VOICE", "POST_SHARE", "POLL", "VIEW_ONCE", "CALL_EVENT")) messageType else "TEXT"
        val cleanText = text.trim().take(2000)
        return try {
            val msgRef = db.collection("chats").document(chat.id).collection("messages").document()
            msgRef.set(
                mapOf(
                    "chatId" to chat.id,
                    "memberUids" to chat.memberUids,
                    "senderId" to uid,
                    "senderUsername" to safeUsername(sender.username, uid),
                    "text" to cleanText,
                    "messageType" to safeType,
                    "mediaData" to mediaData.take(640000),
                    "voiceDurationSec" to voiceDurationSec.coerceIn(0L, 300L),
                    "sharedPostId" to sharedPostId.take(128),
                    "replyToPreview" to replyToPreview.take(200),
                    "reactionEmoji" to "",
                    "edited" to false,
                    "unsent" to false,
                    "forwarded" to forwarded,
                    "vanish" to chat.vanishMode,
                    "deliveredToUids" to listOf(uid),
                    "seenByUids" to listOf(uid),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            val preview = when (safeType) {
                "IMAGE" -> if (forwarded) "Forwarded a photo" else "Sent a photo"
                "VIDEO" -> if (forwarded) "Forwarded a video" else "Sent a video"
                "VOICE" -> "Voice message (${voiceDurationSec.coerceAtLeast(1L)}s)"
                "POST_SHARE" -> "Shared a video"
                "VIEW_ONCE" -> "View-once photo"
                "CALL_EVENT" -> cleanText
                else -> cleanText.ifBlank { chat.quickEmoji.ifBlank { "👍" } }
            }
            db.collection("chats").document(chat.id).update(
                mapOf(
                    "lastMessageText" to preview.take(400),
                    "lastMessageSenderId" to uid,
                    "lastMessageId" to msgRef.id,
                    "deliveredToUids" to listOf(uid),
                    "seenByUids" to listOf(uid),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "chats/${chat.id}/messages")
            Result.failure(e)
        }
    }

    suspend fun markChatDelivered(chatId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (chatId.isBlank()) return Result.success(Unit)
        return try {
            db.collection("chats").document(chatId).update(
                mapOf("deliveredToUids" to FieldValue.arrayUnion(uid)),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markChatSeen(chatId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (chatId.isBlank()) return Result.success(Unit)
        return try {
            db.collection("chats").document(chatId).update(
                mapOf(
                    "deliveredToUids" to FieldValue.arrayUnion(uid),
                    "seenByUids" to FieldValue.arrayUnion(uid),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId")
            Result.failure(e)
        }
    }

    suspend fun markMessagesDelivered(chatId: String, messageIds: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        if (chatId.isBlank() || messageIds.isEmpty()) return Result.success(Unit)
        return try {
            val batch = db.batch()
            messageIds.take(25).forEach { msgId ->
                val ref = db.collection("chats").document(chatId).collection("messages").document(msgId)
                batch.update(
                    ref,
                    mapOf(
                        "deliveredToUids" to FieldValue.arrayUnion(uid),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markMessagesSeen(chatId: String, messageIds: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        if (chatId.isBlank() || messageIds.isEmpty()) return Result.success(Unit)
        return try {
            val batch = db.batch()
            messageIds.take(25).forEach { msgId ->
                val ref = db.collection("chats").document(chatId).collection("messages").document(msgId)
                batch.update(
                    ref,
                    mapOf(
                        "deliveredToUids" to FieldValue.arrayUnion(uid),
                        "seenByUids" to FieldValue.arrayUnion(uid),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateChatQuickEmoji(chatId: String, emoji: String): Result<Unit> {
        val clean = emoji.trim().ifBlank { "👍" }.take(16)
        return try {
            requireUserId()
            db.collection("chats").document(chatId).update(
                mapOf("quickEmoji" to clean),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId")
            Result.failure(e)
        }
    }

    suspend fun updateChatNickname(
        chatId: String,
        targetUid: String,
        nickname: String,
        currentNicknames: Map<String, String>,
    ): Result<Unit> {
        return try {
            requireUserId()
            val updated = currentNicknames.toMutableMap()
            val clean = nickname.trim().take(40)
            if (clean.isBlank()) {
                updated.remove(targetUid)
            } else {
                updated[targetUid] = clean
            }
            val bounded = updated.entries.take(20).associate { it.key to it.value }
            db.collection("chats").document(chatId).update(
                mapOf("nicknames" to bounded),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId")
            Result.failure(e)
        }
    }

    suspend fun updateChatMetadata(chatId: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            requireUserId()
            val payload = updates.toMutableMap()
            payload["updatedAt"] = FieldValue.serverTimestamp()
            db.collection("chats").document(chatId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId")
            Result.failure(e)
        }
    }

    suspend fun setTypingState(chatId: String, isTyping: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (chatId.isBlank()) return Result.success(Unit)
        return try {
            val op = if (isTyping) FieldValue.arrayUnion(uid) else FieldValue.arrayRemove(uid)
            db.collection("chats").document(chatId).update(
                mapOf("typingUids" to op),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId")
            Result.failure(e)
        }
    }

    suspend fun togglePinChat(chatId: String, currentlyPinned: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val op = if (currentlyPinned) FieldValue.arrayRemove(uid) else FieldValue.arrayUnion(uid)
            db.collection("chats").document(chatId).update(
                mapOf("pinnedByUids" to op),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId")
            Result.failure(e)
        }
    }

    suspend fun toggleMuteChat(chatId: String, currentlyMuted: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val op = if (currentlyMuted) FieldValue.arrayRemove(uid) else FieldValue.arrayUnion(uid)
            db.collection("chats").document(chatId).update(
                mapOf("mutedByUids" to op),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId")
            Result.failure(e)
        }
    }

    suspend fun moveChatFolder(chatId: String, folder: String): Result<Unit> {
        val safeFolder = if (folder in listOf("PRIMARY", "GENERAL", "REQUESTS")) folder else "PRIMARY"
        return updateChatMetadata(chatId, mapOf("folder" to safeFolder))
    }

    suspend fun reactToMessage(chatId: String, messageId: String, emoji: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("chats").document(chatId).collection("messages").document(messageId).update(
                mapOf("reactionEmoji" to emoji.take(16), "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId/messages/$messageId")
            Result.failure(e)
        }
    }

    suspend fun unsendMessage(chatId: String, messageId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("chats").document(chatId).collection("messages").document(messageId).update(
                mapOf("text" to "", "unsent" to true, "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId/messages/$messageId")
            Result.failure(e)
        }
    }

    suspend fun editMessage(chatId: String, messageId: String, newText: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("chats").document(chatId).collection("messages").document(messageId).update(
                mapOf("text" to newText.trim().take(2000), "edited" to true, "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId/messages/$messageId")
            Result.failure(e)
        }
    }

    suspend fun startCallSession(chatId: String, callType: String): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeType = if (callType == "VIDEO") "VIDEO" else "AUDIO"
        val callId = "call_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        return try {
            db.collection("chats").document(chatId).update(
                mapOf(
                    "activeCallType" to safeType,
                    "activeCallHostId" to uid,
                    "activeCallStatus" to "RINGING",
                    "activeCallId" to callId,
                    "activeCallStartedAt" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(callId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId")
            Result.failure(e)
        }
    }

    suspend fun acceptCallSession(chatId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("chats").document(chatId).update(
                mapOf(
                    "activeCallStatus" to "CONNECTED",
                    "activeCallStartedAt" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId")
            Result.failure(e)
        }
    }

    suspend fun upgradeCallType(chatId: String, callType: String): Result<Unit> {
        val safeType = if (callType == "VIDEO") "VIDEO" else "AUDIO"
        return updateChatMetadata(chatId, mapOf("activeCallType" to safeType))
    }

    suspend fun endCallSession(
        chat: ChatThread,
        sender: PublicProfile,
        callType: String,
        durationSec: Long,
        missed: Boolean = false,
        logEvent: Boolean = true,
    ): Result<Unit> {
        return try {
            requireUserId()
            db.collection("chats").document(chat.id).update(
                mapOf(
                    "activeCallType" to "NONE",
                    "activeCallHostId" to "",
                    "activeCallStatus" to "IDLE",
                    "activeCallId" to "",
                    "activeCallStartedAt" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            if (logEvent) {
                val label = if (callType == "VIDEO") "Video call" else "Audio call"
                val eventText = when {
                    missed -> "Missed ${label.lowercase()}"
                    durationSec > 0L -> {
                        val mins = durationSec / 60L
                        val secs = durationSec % 60L
                        "$label · %02d:%02d".format(mins, secs)
                    }
                    else -> "$label ended"
                }
                sendMessage(
                    chat = chat,
                    sender = sender,
                    text = eventText,
                    messageType = "CALL_EVENT",
                    voiceDurationSec = durationSec.coerceIn(0L, 300L),
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/${chat.id}")
            Result.failure(e)
        }
    }

    // ==================== BROADCAST CHANNELS ====================

    fun observeChannels(uid: String): Flow<List<BroadcastChannel>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("channels")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(BroadcastChannel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, "channels", uid),
        )
    }

    fun observeChannelUpdates(channelId: String, uid: String): Flow<List<ChannelUpdate>> = flow {
        require(channelId.isNotBlank() && uid.isNotBlank())
        emitAll(
            db.collection("channels").document(channelId).collection("updates")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChannelUpdate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, "channels/$channelId/updates", uid),
        )
    }

    suspend fun createChannel(creator: PublicProfile, name: String, description: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanName = name.trim().take(64)
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Channel name too short"))
        return try {
            db.collection("channels").document().set(
                mapOf(
                    "creatorId" to uid,
                    "creatorUsername" to safeUsername(creator.username, uid),
                    "creatorAvatar" to creator.avatarData.take(290000),
                    "creatorVerified" to creator.verified,
                    "name" to cleanName,
                    "description" to description.trim().take(300),
                    "membersCount" to 1L,
                    "visibility" to "PUBLIC",
                    "lastUpdateText" to "Channel created",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "channels")
            Result.failure(e)
        }
    }

    suspend fun joinChannel(channelId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("channels").document(channelId).update(
                mapOf("membersCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "channels/$channelId")
            Result.failure(e)
        }
    }

    suspend fun postChannelUpdate(
        channelId: String,
        text: String,
        pollQuestion: String = "",
        pollOptionA: String = "",
        pollOptionB: String = "",
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanText = text.trim().take(1000)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Update text required"))
        return try {
            db.collection("channels").document(channelId).collection("updates").document().set(
                mapOf(
                    "channelId" to channelId,
                    "creatorId" to uid,
                    "text" to cleanText,
                    "pollQuestion" to pollQuestion.trim().take(160),
                    "pollOptionA" to pollOptionA.trim().take(60),
                    "pollOptionB" to pollOptionB.trim().take(60),
                    "votesA" to 0L,
                    "votesB" to 0L,
                    "reactionsCount" to 0L,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            db.collection("channels").document(channelId).update(
                mapOf("lastUpdateText" to cleanText.take(300), "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "channels/$channelId/updates")
            Result.failure(e)
        }
    }

    suspend fun voteOrReactChannelUpdate(channelId: String, updateId: String, field: String): Result<Unit> {
        return try {
            requireUserId()
            if (field !in listOf("votesA", "votesB", "reactionsCount")) return Result.failure(IllegalArgumentException("Invalid field"))
            db.collection("channels").document(channelId).collection("updates").document(updateId).update(
                mapOf(field to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "channels/$channelId/updates/$updateId")
            Result.failure(e)
        }
    }

    // ==================== COMMUNITIES & EVENTS ====================

    fun observeCommunities(uid: String): Flow<List<CommunityEvent>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("communities")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommunityEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, "communities", uid),
        )
    }

    suspend fun createCommunityOrEvent(
        creator: PublicProfile,
        name: String,
        description: String,
        category: String,
        itemType: String,
        eventDateLabel: String,
        eventLocation: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanName = name.trim().take(80)
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Name too short"))
        val safeType = if (itemType == "EVENT") "EVENT" else "COMMUNITY"
        return try {
            db.collection("communities").document().set(
                mapOf(
                    "creatorId" to uid,
                    "creatorUsername" to safeUsername(creator.username, uid),
                    "name" to cleanName,
                    "description" to description.trim().take(400),
                    "category" to category.trim().ifBlank { "General" }.take(40),
                    "itemType" to safeType,
                    "eventDateLabel" to eventDateLabel.trim().take(64),
                    "eventLocation" to eventLocation.trim().take(120),
                    "membersCount" to 1L,
                    "goingCount" to if (safeType == "EVENT") 1L else 0L,
                    "interestedCount" to 0L,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "communities")
            Result.failure(e)
        }
    }

    suspend fun rsvpOrJoinCommunity(communityId: String, field: String): Result<Unit> {
        return try {
            requireUserId()
            if (field !in listOf("membersCount", "goingCount", "interestedCount")) {
                return Result.failure(IllegalArgumentException("Invalid counter"))
            }
            db.collection("communities").document(communityId).update(
                mapOf(field to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "communities/$communityId")
            Result.failure(e)
        }
    }

    // ==================== MODERATION REPORTS & ADMIN CENTER ====================

    fun observeAnnouncements(uid: String): Flow<List<PlatformAnnouncement>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("announcements")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PlatformAnnouncement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, "announcements", uid),
        )
    }

    fun observeReports(uid: String, isAdmin: Boolean): Flow<List<ModerationReport>> = flow {
        require(uid.isNotBlank())
        val query = if (isAdmin) {
            db.collection("reports")
        } else {
            db.collection("reports").whereEqualTo("reporterId", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(ModerationReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, "reports", uid),
        )
    }

    suspend fun submitReport(targetType: String, targetId: String, reason: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeType = if (targetType in listOf("POST", "COMMENT", "USER", "STORY", "CHANNEL")) targetType else "POST"
        return try {
            db.collection("reports").document().set(
                mapOf(
                    "reporterId" to uid,
                    "targetType" to safeType,
                    "targetId" to targetId.take(128),
                    "reason" to reason.trim().ifBlank { "Community guideline concern" }.take(400),
                    "status" to "OPEN",
                    "adminNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "reports")
            Result.failure(e)
        }
    }

    suspend fun adminUpdateReport(reportId: String, status: String, note: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("reports").document(reportId).update(
                mapOf(
                    "status" to status,
                    "adminNote" to note.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "reports/$reportId")
            Result.failure(e)
        }
    }

    suspend fun adminToggleUserVerified(targetUid: String, verified: Boolean): Result<Unit> {
        return try {
            requireUserId()
            db.collection("profiles").document(targetUid).update(
                mapOf("verified" to verified, "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "profiles/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun adminPublishAnnouncement(title: String, body: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("announcements").document().set(
                mapOf(
                    "authorId" to uid,
                    "title" to title.trim().take(100),
                    "body" to body.trim().take(1000),
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "announcements")
            Result.failure(e)
        }
    }

    fun observeDynamicAdminByEmail(email: String, uid: String): Flow<Boolean> = flow {
        val clean = email.trim().lowercase()
        if (clean.isBlank() || uid.isBlank()) {
            emit(false)
            return@flow
        }
        emitAll(
            db.collection("adminsByEmail").document(clean)
                .snapshots()
                .map { it.exists() }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emit(false)
                },
        )
    }

    fun observeDynamicAdminByUid(uid: String): Flow<Boolean> = flow {
        if (uid.isBlank()) {
            emit(false)
            return@flow
        }
        emitAll(
            db.collection("admins").document(uid)
                .snapshots()
                .map { it.exists() }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emit(false)
                },
        )
    }

    fun observeAdminRoster(uid: String): Flow<List<AdminRecord>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("adminsByEmail")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, "adminsByEmail", uid),
        )
    }

    suspend fun adminAddByEmail(email: String, targetUid: String = "", note: String = ""): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanEmail = email.trim().lowercase().take(160)
        if (!cleanEmail.contains("@") || cleanEmail.length < 5) {
            return Result.failure(IllegalArgumentException("Enter a valid admin email"))
        }
        return try {
            val payload = mapOf(
                "targetUid" to targetUid.trim().take(128),
                "email" to cleanEmail,
                "addedByUid" to uid,
                "note" to note.trim().take(160),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            val emailDocRef = db.collection("adminsByEmail").document(cleanEmail)
            if (emailDocRef.get().await().exists()) {
                emailDocRef.update(
                    mapOf(
                        "targetUid" to targetUid.trim().take(128),
                        "note" to note.trim().take(160),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                emailDocRef.set(payload).await()
            }
            if (targetUid.isNotBlank()) {
                val uidDocRef = db.collection("admins").document(targetUid.trim())
                if (uidDocRef.get().await().exists()) {
                    uidDocRef.update(
                        mapOf(
                            "email" to cleanEmail,
                            "note" to note.trim().take(160),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    ).await()
                } else {
                    uidDocRef.set(payload).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "adminsByEmail/$cleanEmail")
            Result.failure(e)
        }
    }

    suspend fun adminRemoveByEmail(email: String, targetUid: String = ""): Result<Unit> {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail == "prachurjosorkarporosh@gmail.com" || cleanEmail == "sorkarporosh6@gmail.com") {
            return Result.failure(IllegalArgumentException("Primary super-admin cannot be removed"))
        }
        return try {
            requireUserId()
            db.collection("adminsByEmail").document(cleanEmail).delete().await()
            if (targetUid.isNotBlank()) {
                db.collection("admins").document(targetUid).delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "adminsByEmail/$cleanEmail")
            Result.failure(e)
        }
    }

    // ==================== GLOBAL PLATFORM CONFIG ====================

    fun observePlatformConfig(uid: String): Flow<PlatformConfig> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("platform_config").document("global")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(PlatformConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: PlatformConfig()
                    } else {
                        PlatformConfig()
                    }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emit(PlatformConfig())
                },
        )
    }

    suspend fun updatePlatformConfig(
        broadcastBannerEnabled: Boolean,
        broadcastBannerText: String,
        broadcastBannerLevel: String,
        postingEnabled: Boolean,
        signupsEnabled: Boolean,
        maintenanceMessage: String,
        bannerImageUrl: String = "",
        bannerActionTag: String = "",
        managedCategories: List<String> = listOf(
            "Comedy", "Music", "Dance", "Vlog", "Tech", "Gaming", "Food", "Sports", "Education", "Travel",
        ),
        defaultVideoQuality: String = "Auto",
        latestVersionCode: Int = 0,
        latestVersionName: String = "",
        updateNotes: String = "",
        updateDownloadUrl: String = "",
        forceUpdate: Boolean = false,
    ): Result<Unit> {
        val safeLevel = if (broadcastBannerLevel in listOf("INFO", "PROMO", "ALERT")) broadcastBannerLevel else "INFO"
        val cleanCategories = managedCategories.map { it.trim().take(32) }.filter { it.isNotBlank() }.distinct().take(24)
        return try {
            requireUserId()
            db.collection("platform_config").document("global").set(
                mapOf(
                    "broadcastBannerEnabled" to broadcastBannerEnabled,
                    "broadcastBannerText" to broadcastBannerText.trim().take(240),
                    "broadcastBannerLevel" to safeLevel,
                    "bannerImageUrl" to bannerImageUrl.trim().take(290000),
                    "bannerActionTag" to bannerActionTag.trim().take(64),
                    "managedCategories" to cleanCategories,
                    "defaultVideoQuality" to defaultVideoQuality.trim().ifBlank { "Auto" }.take(24),
                    "postingEnabled" to postingEnabled,
                    "signupsEnabled" to signupsEnabled,
                    "maintenanceMessage" to maintenanceMessage.trim().take(240),
                    "latestVersionCode" to latestVersionCode.coerceIn(0, 100000),
                    "latestVersionName" to latestVersionName.trim().take(32),
                    "updateNotes" to updateNotes.trim().take(500),
                    "updateDownloadUrl" to updateDownloadUrl.trim().take(320),
                    "forceUpdate" to forceUpdate,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "platform_config/global")
            Result.failure(e)
        }
    }
}
