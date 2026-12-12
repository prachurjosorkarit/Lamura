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

private const val AI_TAG = "BanglaTokAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class BanglaTokAiService {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
                maxOutputTokens = 1024
            },
            systemInstruction = content {
                text(
                    "You are BanglaTok AI Studio, a vibrant, concise creative assistant for Bangladeshi and global short-video creators. " +
                        "Respond cleanly without markdown asterisks or clutter. Keep outputs crisp, punchy, and authentic.",
                )
            },
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(AI_TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun streamViralCaption(
        topic: String,
        preferBangla: Boolean,
        filterLabel: String,
        soundTitle: String,
        onDelta: (String) -> Unit,
    ): String {
        val langRule = if (preferBangla) {
            "Write a catchy Bangla caption (1-2 short lines) followed by 5 viral Bangla & English hashtags."
        } else {
            "Write a catchy bilingual English + Bangla caption (1-2 short lines) followed by 5 viral hashtags."
        }
        val prompt = buildString {
            appendLine("Create a viral short-video caption for BanglaTok.")
            appendLine("Topic/Idea: ${topic.ifBlank { "Evening city aesthetic vibes in Dhaka" }}")
            appendLine("Visual filter: $filterLabel")
            appendLine("Background sound: $soundTitle")
            appendLine(langRule)
        }
        return streamText(prompt, onDelta)
    }

    suspend fun streamTranslation(
        sourceText: String,
        toBangla: Boolean,
        onDelta: (String) -> Unit,
    ): String {
        val targetLang = if (toBangla) "natural conversational Bengali (বাংলা)" else "natural concise English"
        val prompt = "Translate the following social message/comment into $targetLang. Return only the translation:\n\n$sourceText"
        return streamText(prompt, onDelta)
    }

    suspend fun streamChatReplyIdeas(
        lastIncomingMessage: String,
        preferBangla: Boolean,
        onDelta: (String) -> Unit,
    ): String {
        val lang = if (preferBangla) "Bangla (বাংলা)" else "Bangla & English mix"
        val prompt = buildString {
            appendLine("Suggest 3 short, friendly, natural one-line chat replies in $lang for this incoming message:")
            appendLine("\"${lastIncomingMessage.ifBlank { "Hey! Ki obostha?" }}\"")
            appendLine("Format each reply on its own line without numbering or quotes.")
        }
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
