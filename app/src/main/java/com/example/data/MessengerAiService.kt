package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val AI_TAG = "PSMessengerAi"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded",
)

class MessengerAiService {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
                maxOutputTokens = 768
            },
            systemInstruction = content {
                text(
                    "You are PS Messenger AI, a fast, helpful messaging assistant. " +
                        "Respond cleanly without markdown asterisks or clutter. Keep replies concise, warm, and natural.",
                )
            },
        )

    private val primaryModel by lazy { createModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackModel by lazy { createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(AI_TAG, "Primary model transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun streamReplySuggestions(
        lastIncomingMessage: String,
        preferBangla: Boolean,
        onDelta: (String) -> Unit,
    ): String {
        val lang = if (preferBangla) "natural Bangla (বাংলা)" else "natural concise English"
        val prompt = buildString {
            appendLine("Suggest 3 short, natural one-line Messenger replies in $lang for this incoming message:")
            appendLine("\"${lastIncomingMessage.ifBlank { "Hey! How are you doing?" }}\"")
            appendLine("Output one reply per line with no numbers, bullets, or quotes.")
        }
        return streamText(prompt, onDelta)
    }

    suspend fun streamTranslation(
        sourceText: String,
        toBangla: Boolean,
        onDelta: (String) -> Unit,
    ): String {
        val target = if (toBangla) "natural conversational Bengali (বাংলা)" else "natural concise English"
        val prompt = "Translate this chat message into $target. Return only the translation:\n\n$sourceText"
        return streamText(prompt, onDelta)
    }

    private suspend fun streamText(
        prompt: String,
        onDelta: (String) -> Unit,
    ): String = runWithFallback { model ->
        val sb = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val piece = chunk.text
            if (!piece.isNullOrEmpty()) {
                sb.append(piece)
                onDelta(sb.toString())
            }
        }
        sb.toString().trim()
    }
}
