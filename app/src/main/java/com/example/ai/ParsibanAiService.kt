@file:OptIn(com.google.firebase.ai.type.PublicPreviewAPI::class)

package com.example.ai

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.SpeechMetadata
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.nio.ByteBuffer
import java.nio.ByteOrder

sealed interface AiAnalysisStreamState {
    data object Loading : AiAnalysisStreamState
    data class Streaming(val partialText: String) : AiAnalysisStreamState
    data class Success(val fullText: String) : AiAnalysisStreamState
    data class Error(val message: String) : AiAnalysisStreamState
}

class ParsibanAiService {

    companion object {
        private const val TAG = "ParsibanAiService"
        private const val STANDARD_PRIMARY_TIMEOUT_MS = 25_000L
        private const val STANDARD_FALLBACK_TIMEOUT_MS = 35_000L
        private const val DEEP_PRIMARY_TIMEOUT_MS = 40_000L
        private const val DEEP_FALLBACK_TIMEOUT_MS = 25_000L
        private const val TTS_TIMEOUT_MS = 30_000L
        private const val PCM_SAMPLE_RATE_HZ = 24_000

        private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
    }

    private val systemPrompt = content {
        text(
            "تو استاد و پژوهشگر برجسته زبان و ادبیات فارسی پایه دهم هستی. " +
                "تحلیل‌هایت را دقیق، ساختاربندی‌شده، به زبان فارسی روان و مطابق با چارچوب قلمرو زبانی، قلمرو ادبی و قلمرو فکری ارائه بده. " +
                "در تحلیل ابیات، نقش‌های دستوری (نهاد، مفعول، متمم، مسند، قید، مضاف‌الیه، منادا)، زمان و ساخت افعال، حذف و آرایه‌ها را دقیق بشکاف. " +
                "از گمانه‌زنی و نقل‌قول نادرست پرهیز کن."
        )
    }

    private val standardPrimaryModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = systemPrompt
        )
    }

    private val deepThinkingModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.HIGH
                }
            },
            systemInstruction = systemPrompt
        )
    }

    private val fallbackLiteModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = systemPrompt
        )
    }

    private val primaryTtsModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.8-flash-tts",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = SpeechConfig(voice = Voice("Kore"))
            }
        )
    }

    private val fallbackTtsModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.8-flash-lite-tts",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = SpeechConfig(voice = Voice("Kore"))
            }
        )
    }

    @Volatile
    private var activeAudioTrack: AudioTrack? = null

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFailover(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        primaryTimeoutMs: Long,
        fallbackTimeoutMs: Long,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(primaryTimeoutMs) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary AI model timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary AI model hit transient error; failing over", e)
        }
        return withTimeout(fallbackTimeoutMs) { block(fallback) }
    }

    fun streamLiteraryAnalysis(
        promptText: String,
        useDeepThinking: Boolean
    ): Flow<AiAnalysisStreamState> = flow {
        emit(AiAnalysisStreamState.Loading)
        val primary = if (useDeepThinking) deepThinkingModel else standardPrimaryModel
        val primaryTimeout = if (useDeepThinking) DEEP_PRIMARY_TIMEOUT_MS else STANDARD_PRIMARY_TIMEOUT_MS
        val fallbackTimeout = if (useDeepThinking) DEEP_FALLBACK_TIMEOUT_MS else STANDARD_FALLBACK_TIMEOUT_MS

        try {
            val fullBuilder = StringBuilder()
            val result = runWithFailover(
                primary = primary,
                fallback = fallbackLiteModel,
                primaryTimeoutMs = primaryTimeout,
                fallbackTimeoutMs = fallbackTimeout
            ) { model ->
                fullBuilder.clear()
                model.generateContentStream(promptText).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        fullBuilder.append(delta)
                        emit(AiAnalysisStreamState.Streaming(fullBuilder.toString()))
                    }
                }
                fullBuilder.toString()
            }
            if (result.isBlank()) {
                emit(AiAnalysisStreamState.Error("پاسخی از مدل هوشمند دریافت نشد."))
            } else {
                emit(AiAnalysisStreamState.Success(result))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI analysis timed out", e)
            emit(AiAnalysisStreamState.Error("زمان پاسخ‌گویی هوش مصنوعی به پایان رسید. دوباره تلاش کنید."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI analysis failed", e)
            emit(
                AiAnalysisStreamState.Error(
                    e.localizedMessage ?: "خطا در ارتباط با سرویس هوش مصنوعی Firebase."
                )
            )
        }
    }

    suspend fun synthesizeAndPlayRecitation(
        persianText: String,
        styleDirection: String = "clear, measured, expressive classical Persian poetry recitation"
    ) {
        stopRecitation()
        val sanitized = persianText.trim().take(1200)
        if (sanitized.isEmpty()) return

        val wavBytes = runWithFailover(
            primary = primaryTtsModel,
            fallback = fallbackTtsModel,
            primaryTimeoutMs = TTS_TIMEOUT_MS,
            fallbackTimeoutMs = TTS_TIMEOUT_MS
        ) { model ->
            val prompt = content {
                text(
                    text = sanitized,
                    speechMetadata = SpeechMetadata(style = styleDirection)
                )
            }
            val response = model.generateContent(prompt)
            val part = response.candidates
                .firstOrNull()
                ?.content
                ?.parts
                ?.filterIsInstance<InlineDataPart>()
                ?.firstOrNull()
                ?: throw IllegalStateException("خروجی صوتی از مدل دریافت نشد.")
            part.inlineData
        }

        playWavBytes(wavBytes)
    }

    private suspend fun playWavBytes(wavBytes: ByteArray) = withContext(Dispatchers.IO) {
        val pcmOffset = extractPcmStartOffset(wavBytes)
        val pcmLength = (wavBytes.size - pcmOffset).coerceAtLeast(0)
        if (pcmLength <= 0) {
            throw IllegalStateException("داده صوتی معتبر نیست.")
        }

        val sampleRate = readWavSampleRate(wavBytes) ?: PCM_SAMPLE_RATE_HZ
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        activeAudioTrack = track
        try {
            track.play()
            var offset = pcmOffset
            val end = pcmOffset + pcmLength
            while (offset < end) {
                currentCoroutineContext().ensureActive()
                val chunkSize = minOf(minBuf, end - offset)
                val written = track.write(wavBytes, offset, chunkSize)
                if (written <= 0) break
                offset += written
            }
        } finally {
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
            }
            runCatching { track.release() }
            if (activeAudioTrack === track) {
                activeAudioTrack = null
            }
        }
    }

    fun stopRecitation() {
        val track = activeAudioTrack ?: return
        activeAudioTrack = null
        runCatching {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.stop()
            }
        }
        runCatching { track.release() }
    }

    private fun extractPcmStartOffset(bytes: ByteArray): Int {
        if (bytes.size >= 44 &&
            bytes[0] == 'R'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() &&
            bytes[3] == 'F'.code.toByte()
        ) {
            return 44
        }
        return 0
    }

    private fun readWavSampleRate(bytes: ByteArray): Int? {
        if (bytes.size < 28) return null
        if (bytes[0] != 'R'.code.toByte() || bytes[1] != 'I'.code.toByte()) return null
        val rate = ByteBuffer.wrap(bytes, 24, 4).order(ByteOrder.LITTLE_ENDIAN).int
        return rate.takeIf { it in 8_000..96_000 }
    }
}
