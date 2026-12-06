package com.example.util

import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.PublicProfile
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class MessageDeliveryState {
    SENT,
    DELIVERED,
    SEEN,
}

object PresenceUtils {

    private const val ONLINE_FRESHNESS_MS = 150_000L // 2.5 minutes freshness window

    fun isProfileOnline(profile: PublicProfile?, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (profile == null || !profile.onlineStatus) return false
        val lastMs = profile.lastActiveAt?.toDate()?.time ?: return profile.onlineStatus
        return (nowMs - lastMs) <= ONLINE_FRESHNESS_MS
    }

    fun formatPresenceLabel(profile: PublicProfile?, nowMs: Long = System.currentTimeMillis()): String {
        if (profile == null) return "Offline"
        if (isProfileOnline(profile, nowMs)) return "Active now"

        val lastDate = profile.lastActiveAt?.toDate() ?: profile.updatedAt?.toDate()
            ?: return "Offline"
        val diffMs = (nowMs - lastDate.time).coerceAtLeast(0L)
        val mins = diffMs / 60_000L
        val hours = diffMs / 3_600_000L
        val clock = SimpleDateFormat("h:mm a", Locale.getDefault()).format(lastDate)

        return when {
            mins < 1L -> "Active just now"
            mins < 60L -> "Active ${mins}m ago · $clock"
            hours < 24L && isSameDay(lastDate, Date(nowMs)) -> "Offline · Active ${hours}h ago ($clock)"
            isYesterday(lastDate, Date(nowMs)) -> "Offline · Yesterday $clock"
            else -> {
                val dateFmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(lastDate)
                "Offline · $dateFmt"
            }
        }
    }

    fun formatCompactOfflineBadge(profile: PublicProfile?, nowMs: Long = System.currentTimeMillis()): String {
        if (profile == null) return ""
        if (isProfileOnline(profile, nowMs)) return "Online"
        val lastDate = profile.lastActiveAt?.toDate() ?: profile.updatedAt?.toDate() ?: return "Offline"
        val diffMs = (nowMs - lastDate.time).coerceAtLeast(0L)
        val mins = diffMs / 60_000L
        val hours = diffMs / 3_600_000L
        val days = diffMs / 86_400_000L
        return when {
            mins < 1L -> "1m"
            mins < 60L -> "${mins}m"
            hours < 24L -> "${hours}h"
            days < 7L -> "${days}d"
            else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(lastDate)
        }
    }

    fun formatMessageClock(ts: Timestamp?): String {
        val date = ts?.toDate() ?: return "Just now"
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(date)
    }

    fun resolveMessageDeliveryState(
        message: ChatMessage,
        chat: ChatThread?,
        currentUserId: String,
    ): MessageDeliveryState {
        val otherSeenOnMsg = message.seenByUids.any { it != currentUserId }
        val otherSeenOnChat = chat != null &&
            chat.lastMessageId == message.id &&
            chat.seenByUids.any { it != currentUserId }
        if (otherSeenOnMsg || otherSeenOnChat) return MessageDeliveryState.SEEN

        val otherDeliveredOnMsg = message.deliveredToUids.any { it != currentUserId }
        val otherDeliveredOnChat = chat != null &&
            chat.lastMessageId == message.id &&
            chat.deliveredToUids.any { it != currentUserId }
        if (otherDeliveredOnMsg || otherDeliveredOnChat) return MessageDeliveryState.DELIVERED

        return MessageDeliveryState.SENT
    }

    private fun isSameDay(a: Date, b: Date): Boolean {
        val ca = Calendar.getInstance().apply { time = a }
        val cb = Calendar.getInstance().apply { time = b }
        return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) &&
            ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR)
    }

    private fun isYesterday(date: Date, now: Date): Boolean {
        val yesterday = Calendar.getInstance().apply {
            time = now
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val target = Calendar.getInstance().apply { time = date }
        return target.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
            target.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR)
    }
}
