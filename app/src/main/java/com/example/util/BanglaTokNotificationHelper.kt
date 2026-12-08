package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.NotificationItem
import com.example.data.model.PrivateUserSettings

/**
 * Multi-channel Android phone notification engine for BanglaTok.
 * Delivers real heads-up & status-bar system notifications for ALL social events:
 * Messages, Likes, Comments, Replies, Follows, Mentions, Reposts, Calls, and Live streams.
 */
object BanglaTokNotificationHelper {

    const val CHANNEL_MESSAGES = "banglatok_messages"
    const val CHANNEL_ACTIVITY = "banglatok_activity"
    const val CHANNEL_CALLS = "banglatok_calls_live"
    private const val PREFS_NAME = "banglatok_notif_seen_v23"
    private const val KEY_SEEN_IDS = "seen_ids"
    private const val KEY_LAST_SYNC_MS = "last_sync_ms"

    fun hasBeenNotified(context: Context, key: String): Boolean {
        if (key.isBlank()) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val set = prefs.getStringSet(KEY_SEEN_IDS, emptySet()) ?: emptySet()
        return key in set
    }

    fun markNotified(context: Context, key: String) {
        if (key.isBlank()) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = (prefs.getStringSet(KEY_SEEN_IDS, emptySet()) ?: emptySet()).toMutableSet()
        if (current.size > 180) {
            val trimmed = current.toList().takeLast(120).toMutableSet()
            trimmed.add(key)
            prefs.edit().putStringSet(KEY_SEEN_IDS, trimmed).apply()
        } else if (current.add(key)) {
            prefs.edit().putStringSet(KEY_SEEN_IDS, current).apply()
        }
    }

    fun markLastBackgroundSync(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_SYNC_MS, System.currentTimeMillis())
            .apply()
    }

    fun getLastBackgroundSyncMs(context: Context): Long {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_LAST_SYNC_MS, 0L)
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val messagesChannel = NotificationChannel(
            CHANNEL_MESSAGES,
            "Direct Messages",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Incoming BanglaTok direct messages and shared videos"
            enableVibration(true)
            setShowBadge(true)
        }

        val activityChannel = NotificationChannel(
            CHANNEL_ACTIVITY,
            "Likes, Comments & Follows",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Video likes, comments, replies, new followers, mentions, and reposts"
            enableVibration(true)
            setShowBadge(true)
        }

        val callsChannel = NotificationChannel(
            CHANNEL_CALLS,
            "Calls & Live Alerts",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Incoming audio/video calls and live creator broadcasts"
            enableVibration(true)
            setShowBadge(true)
        }

        manager.createNotificationChannels(listOf(messagesChannel, activityChannel, callsChannel))
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun shouldNotifyForType(type: String, settings: PrivateUserSettings?): Boolean {
        if (settings == null) return true
        return when (type.uppercase()) {
            "LIKE", "REPOST" -> settings.notifyLikes
            "COMMENT", "REPLY", "MENTION", "TAG", "STORY_REPLY" -> settings.notifyComments
            "FOLLOW", "FOLLOW_REQUEST" -> settings.notifyFollows
            "MESSAGE" -> settings.notifyMessages
            "LIVE", "CALL" -> settings.notifyLive
            else -> true
        }
    }

    fun showActivityNotification(
        context: Context,
        notif: NotificationItem,
        settings: PrivateUserSettings? = null,
    ) {
        if (!hasNotificationPermission(context)) return
        if (!shouldNotifyForType(notif.type, settings)) return
        ensureChannels(context)

        val channelId = when (notif.type.uppercase()) {
            "MESSAGE" -> CHANNEL_MESSAGES
            "CALL", "LIVE" -> CHANNEL_CALLS
            else -> CHANNEL_ACTIVITY
        }

        val actor = notif.actorUsername.ifBlank { "Someone" }
        val title = when (notif.type.uppercase()) {
            "LIKE" -> "New Like on BanglaTok"
            "COMMENT" -> "New Comment from @$actor"
            "REPLY" -> "@$actor replied to you"
            "FOLLOW" -> "New Follower"
            "FOLLOW_REQUEST" -> "Follow Request"
            "MENTION", "TAG" -> "@$actor mentioned you"
            "REPOST" -> "@$actor reposted your video"
            "STORY_REPLY" -> "Story Reply from @$actor"
            "MESSAGE" -> "Message from @$actor"
            "LIVE" -> "@$actor is LIVE now"
            "CALL" -> "Incoming Call from @$actor"
            else -> "BanglaTok Activity"
        }
        val body = "@$actor ${notif.message.trim()}".trim()

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_tab", if (notif.type.uppercase() == "MESSAGE") "inbox" else "notifications")
            putExtra("target_id", notif.targetPostId)
        }
        val reqCode = (notif.id.ifBlank { "$actor-${notif.type}" }).hashCode()
        val pendingIntent = PendingIntent.getActivity(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_banglatok)
            .setColor(0xFF0B0B0D.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        runCatching {
            NotificationManagerCompat.from(context).notify(reqCode, builder.build())
            if (notif.id.isNotBlank()) markNotified(context, "notif_${notif.id}")
        }.onFailure { err ->
            Log.w("BanglaTokNotif", "Unable to dispatch phone notification: ${err.message}")
        }
    }

    fun showDirectMessageNotification(
        context: Context,
        chatId: String,
        senderName: String,
        preview: String,
        settings: PrivateUserSettings? = null,
    ) {
        if (!hasNotificationPermission(context)) return
        if (settings != null && !settings.notifyMessages) return
        ensureChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_tab", "inbox")
            putExtra("chat_id", chatId)
        }
        val notifId = ("dm_$chatId").hashCode()
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val cleanSender = senderName.ifBlank { "BanglaTok Friend" }
        val cleanPreview = preview.ifBlank { "Sent you a new message" }

        val builder = NotificationCompat.Builder(context, CHANNEL_MESSAGES)
            .setSmallIcon(R.drawable.ic_stat_banglatok)
            .setColor(0xFF0B0B0D.toInt())
            .setContentTitle(cleanSender)
            .setContentText(cleanPreview)
            .setStyle(NotificationCompat.BigTextStyle().bigText(cleanPreview))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, builder.build())
        }.onFailure { err ->
            Log.w("BanglaTokNotif", "Unable to dispatch DM notification: ${err.message}")
        }
    }

    fun showIncomingCallNotification(
        context: Context,
        chatId: String,
        callerName: String,
        isVideo: Boolean,
        settings: PrivateUserSettings? = null,
    ) {
        if (!hasNotificationPermission(context)) return
        if (settings != null && !settings.notifyLive) return
        ensureChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_tab", "inbox")
            putExtra("chat_id", chatId)
        }
        val notifId = ("call_$chatId").hashCode()
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val title = if (isVideo) "Incoming Video Call" else "Incoming Audio Call"
        val body = "${callerName.ifBlank { "Someone" }} is calling you on BanglaTok"

        val builder = NotificationCompat.Builder(context, CHANNEL_CALLS)
            .setSmallIcon(R.drawable.ic_stat_banglatok)
            .setColor(0xFF0B0B0D.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, builder.build())
        }.onFailure { err ->
            Log.w("BanglaTokNotif", "Unable to dispatch call notification: ${err.message}")
        }
    }
}
