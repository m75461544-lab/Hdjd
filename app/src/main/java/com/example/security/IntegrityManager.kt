package com.example.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.annotation.VisibleForTesting
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class IntegrityManager @VisibleForTesting internal constructor(
    private val testKeyBytes: ByteArray?
) {
    constructor() : this(testKeyBytes = null)

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "parsiban_report_hmac_v1"
        private const val HMAC_ALGO = "HmacSHA256"
        private const val PBKDF2_ALGO = "PBKDF2WithHmacSHA256"
        private const val PBKDF2_ITERATIONS = 100_000
        private const val PBKDF2_KEY_BITS = 256
        private const val MAX_LOCKOUT_MS = 15 * 60 * 1000L
        private const val BASE_LOCKOUT_MS = 30_000L
        private const val FREE_ATTEMPTS_BEFORE_LOCKOUT = 3
    }

    private val secureRandom = SecureRandom()

    private fun getOrCreateHmacKey(): SecretKey {
        if (testKeyBytes != null) {
            return SecretKeySpec(testKeyBytes, HMAC_ALGO)
        }
        return try {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
            if (existing != null) {
                existing
            } else {
                val keyGenerator = KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_HMAC_SHA256,
                    ANDROID_KEYSTORE
                )
                val spec = KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
                ).build()
                keyGenerator.init(spec)
                keyGenerator.generateKey()
            }
        } catch (e: Exception) {
            throw SecurityException("AndroidKeyStore HMAC initialization failed; cannot sign safely.", e)
        }
    }

    /**
     * Escapes backslashes and pipe delimiters so untrusted input fields (like report titles or
     * installation IDs) cannot alter field boundaries in the signed canonical string.
     */
    fun escapeField(raw: String): String {
        val sb = StringBuilder(raw.length + 8)
        for (ch in raw) {
            when (ch) {
                '\\' -> sb.append("\\\\")
                '|' -> sb.append("\\|")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun canonicalReportPayload(
        reportId: String,
        installId: String,
        modeId: String,
        title: String,
        timestampMillis: Long,
        totalQuestions: Int,
        correctCount: Int,
        wrongCount: Int,
        unansweredCount: Int,
        weightedScore20: Double,
        lessonBreakdownDigest: String
    ): String {
        return listOf(
            "v2",
            escapeField(reportId),
            escapeField(installId),
            escapeField(modeId),
            escapeField(title),
            timestampMillis.toString(),
            totalQuestions.toString(),
            correctCount.toString(),
            wrongCount.toString(),
            unansweredCount.toString(),
            String.format(java.util.Locale.US, "%.4f", weightedScore20),
            escapeField(lessonBreakdownDigest)
        ).joinToString("|")
    }

    private fun encodeB64(bytes: ByteArray): String {
        return if (testKeyBytes != null) {
            java.util.Base64.getEncoder().encodeToString(bytes)
        } else {
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        }
    }

    private fun decodeB64(encoded: String): ByteArray {
        return if (testKeyBytes != null) {
            java.util.Base64.getDecoder().decode(encoded)
        } else {
            Base64.decode(encoded, Base64.NO_WRAP)
        }
    }

    fun signPayload(payload: String): String {
        val key = getOrCreateHmacKey()
        val mac = Mac.getInstance(HMAC_ALGO)
        mac.init(key)
        val digest = mac.doFinal(payload.toByteArray(Charsets.UTF_8))
        return encodeB64(digest)
    }

    fun verifyPayload(payload: String, expectedSignatureBase64: String): Boolean {
        if (expectedSignatureBase64.isBlank()) return false
        return try {
            val recomputed = signPayload(payload).toByteArray(Charsets.UTF_8)
            val provided = expectedSignatureBase64.toByteArray(Charsets.UTF_8)
            MessageDigest.isEqual(recomputed, provided)
        } catch (_: SecurityException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    fun hashPin(pin: String): String {
        require(pin.length in 4..8 && pin.all { it.isDigit() }) {
            "رمز عبور باید ۴ تا ۸ رقم باشد."
        }
        val salt = ByteArray(16)
        secureRandom.nextBytes(salt)
        val derived = derivePinBytes(pin, salt)
        val saltB64 = encodeB64(salt)
        val hashB64 = encodeB64(derived)
        return "$saltB64:$hashB64"
    }

    fun verifyPin(candidatePin: String, storedRecord: String): Boolean {
        val parts = storedRecord.split(':')
        if (parts.size != 2) return false
        return try {
            val salt = decodeB64(parts[0])
            val expectedHash = decodeB64(parts[1])
            val candidateHash = derivePinBytes(candidatePin, salt)
            MessageDigest.isEqual(candidateHash, expectedHash)
        } catch (_: Exception) {
            false
        }
    }

    private fun derivePinBytes(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS)
        return try {
            SecretKeyFactory.getInstance(PBKDF2_ALGO).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    fun computeLockoutDurationMs(consecutiveFailedAttempts: Int): Long {
        if (consecutiveFailedAttempts < FREE_ATTEMPTS_BEFORE_LOCKOUT) return 0L
        val exponent = (consecutiveFailedAttempts - FREE_ATTEMPTS_BEFORE_LOCKOUT).coerceAtMost(8)
        val duration = BASE_LOCKOUT_MS * (1L shl exponent)
        return duration.coerceAtMost(MAX_LOCKOUT_MS)
    }
}
