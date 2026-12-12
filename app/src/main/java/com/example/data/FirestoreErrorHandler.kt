package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE,
}

object FirestoreErrorHandler {
    private const val TAG = "FirestoreError"

    fun handleFirestoreError(
        error: Throwable,
        operationType: OperationType,
        path: String?,
    ): String {
        val currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
        val payload = JSONObject().apply {
            put("error", error.message ?: error.toString())
            put("operationType", operationType.name.lowercase())
            put("path", path ?: "")
            put(
                "authInfo",
                JSONObject().apply {
                    put("userId", currentUser?.uid ?: "")
                    put("emailVerified", currentUser?.isEmailVerified ?: false)
                },
            )
            if (error is FirebaseFirestoreException) {
                put("code", error.code.name)
            }
        }
        Log.e(TAG, "Firestore Error: $payload", error)
        return when (error) {
            is FirebaseFirestoreException -> when (error.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    "Permission denied for $path. Please make sure you are signed in."
                FirebaseFirestoreException.Code.UNAVAILABLE ->
                    "Network unavailable. Changes will sync when back online."
                else -> error.localizedMessage ?: "Cloud sync error occurred."
            }
            else -> error.localizedMessage ?: "An unexpected error occurred."
        }
    }
}
