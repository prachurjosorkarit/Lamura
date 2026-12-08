package com.example.util

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.R
import com.example.data.model.ChatThread
import com.example.data.model.NotificationItem
import com.example.data.model.PrivateUserSettings
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

/**
 * Battery-friendly 15-minute Jetpack WorkManager worker that checks Firestore
 * for unread social activity & incoming direct messages while BanglaTok is closed
 * in the background and dispatches native Android status-bar/heads-up notifications.
 */
class BanglaTokBackgroundSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        val uid = Firebase.auth.currentUser?.uid ?: return Result.success()
        if (!BanglaTokNotificationHelper.hasNotificationPermission(context)) {
            return Result.success()
        }

        return runCatching {
            val db = FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))

            val settings = runCatching {
                db.collection("users").document(uid).get().await()
                    .toObject(PrivateUserSettings::class.java)
            }.getOrNull()

            // 1. Check unread social notifications (likes, comments, follows, mentions, reposts)
            val notifSnap = db.collection("users")
                .document(uid)
                .collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(12)
                .get()
                .await()

            var dispatchedCount = 0
            for (doc in notifSnap.documents) {
                val item = doc.toObject(NotificationItem::class.java)?.copy(id = doc.id) ?: continue
                if (item.read || item.actorId == uid) continue
                val key = "notif_${item.id}"
                if (BanglaTokNotificationHelper.hasBeenNotified(context, key)) continue
                BanglaTokNotificationHelper.showActivityNotification(
                    context = context,
                    notif = item,
                    settings = settings,
                )
                BanglaTokNotificationHelper.markNotified(context, key)
                dispatchedCount++
                if (dispatchedCount >= 4) break
            }

            // 2. Check unread incoming direct messages across user's chats
            val chatSnap = db.collection("chats")
                .whereArrayContains("memberUids", uid)
                .limit(20)
                .get()
                .await()

            var dmDispatched = 0
            for (doc in chatSnap.documents) {
                val chat = doc.toObject(ChatThread::class.java)?.copy(id = doc.id) ?: continue
                if (chat.lastMessageId.isBlank()) continue
                if (chat.lastMessageSenderId.isBlank() || chat.lastMessageSenderId == uid) continue
                if (uid in chat.mutedByUids) continue
                if (uid in chat.seenByUids) continue

                val key = "dm_${chat.id}_${chat.lastMessageId}"
                if (BanglaTokNotificationHelper.hasBeenNotified(context, key)) continue

                val senderName = runCatching {
                    val p = db.collection("profiles").document(chat.lastMessageSenderId).get().await()
                    val dn = p.getString("displayName").orEmpty()
                    val un = p.getString("username").orEmpty()
                    dn.ifBlank { if (un.isNotBlank()) "@$un" else chat.title }
                }.getOrDefault(chat.title.ifBlank { "BanglaTok Friend" })

                BanglaTokNotificationHelper.showDirectMessageNotification(
                    context = context,
                    chatId = chat.id,
                    senderName = senderName,
                    preview = chat.lastMessageText,
                    settings = settings,
                )
                BanglaTokNotificationHelper.markNotified(context, key)
                dmDispatched++
                if (dmDispatched >= 3) break
            }

            BanglaTokNotificationHelper.markLastBackgroundSync(context)
            Result.success()
        }.getOrElse { err ->
            Log.w("BanglaTokBgSync", "Background notification sync skipped: ${err.message}")
            Result.retry()
        }
    }

    companion object {
        private const val UNIQUE_PERIODIC_WORK = "banglatok_periodic_notif_sync_15m"
        private const val UNIQUE_IMMEDIATE_WORK = "banglatok_immediate_notif_sync"

        fun schedulePeriodicSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val periodicRequest = PeriodicWorkRequestBuilder<BanglaTokBackgroundSyncWorker>(
                15L,
                TimeUnit.MINUTES,
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                UNIQUE_PERIODIC_WORK,
                ExistingPeriodicWorkPolicy.KEEP,
                periodicRequest,
            )
        }

        fun cancelPeriodicSync(context: Context) {
            WorkManager.getInstance(context.applicationContext).cancelUniqueWork(UNIQUE_PERIODIC_WORK)
        }

        fun triggerImmediateSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val oneTime = OneTimeWorkRequestBuilder<BanglaTokBackgroundSyncWorker>()
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                UNIQUE_IMMEDIATE_WORK,
                ExistingWorkPolicy.REPLACE,
                oneTime,
            )
        }
    }
}
