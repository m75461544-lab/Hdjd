package com.example

import com.example.security.IntegrityManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IntegrityManagerTest {

    private val testKey = "parsiban-unit-test-hmac-key-32bytes".toByteArray(Charsets.UTF_8)

    @Test
    fun `canonical payload escapes pipe delimiters against injection`() {
        val manager = IntegrityManager(testKeyBytes = testKey)
        val normalPayload = manager.canonicalReportPayload(
            reportId = "r1",
            installId = "inst-A",
            modeId = "nobat_1",
            title = "آزمون|جعلی",
            timestampMillis = 1000L,
            totalQuestions = 20,
            correctCount = 15,
            wrongCount = 5,
            unansweredCount = 0,
            weightedScore20 = 15.0,
            lessonBreakdownDigest = "lesson_1=3/4"
        )
        val forgedPayload = manager.canonicalReportPayload(
            reportId = "r1",
            installId = "inst-A",
            modeId = "nobat_1",
            title = "آزمون",
            timestampMillis = 1000L,
            totalQuestions = 20,
            correctCount = 15,
            wrongCount = 5,
            unansweredCount = 0,
            weightedScore20 = 15.0,
            lessonBreakdownDigest = "lesson_1=3/4"
        )
        assertNotEquals(normalPayload, forgedPayload)
        val sig = manager.signPayload(normalPayload)
        assertTrue(manager.verifyPayload(normalPayload, sig))
        assertFalse(manager.verifyPayload(forgedPayload, sig))
    }

    @Test
    fun `tampered score fails HMAC verification`() {
        val manager = IntegrityManager(testKeyBytes = testKey)
        val p1 = manager.canonicalReportPayload(
            reportId = "id1",
            installId = "uuid-1",
            modeId = "nobat_1",
            title = "نوبت اول",
            timestampMillis = 5000L,
            totalQuestions = 20,
            correctCount = 12,
            wrongCount = 8,
            unansweredCount = 0,
            weightedScore20 = 12.0,
            lessonBreakdownDigest = "setayesh=2/2"
        )
        val sig = manager.signPayload(p1)
        val tampered = manager.canonicalReportPayload(
            reportId = "id1",
            installId = "uuid-1",
            modeId = "nobat_1",
            title = "نوبت اول",
            timestampMillis = 5000L,
            totalQuestions = 20,
            correctCount = 20,
            wrongCount = 0,
            unansweredCount = 0,
            weightedScore20 = 20.0,
            lessonBreakdownDigest = "setayesh=2/2"
        )
        assertFalse(manager.verifyPayload(tampered, sig))
    }

    @Test
    fun `pin hashing verifies valid pin and computes exponential lockout`() {
        val manager = IntegrityManager(testKeyBytes = testKey)
        val hash = manager.hashPin("2580")
        assertTrue(manager.verifyPin("2580", hash))
        assertFalse(manager.verifyPin("1234", hash))
        assertTrue(manager.computeLockoutDurationMs(1) == 0L)
        assertTrue(manager.computeLockoutDurationMs(2) == 0L)
        assertTrue(manager.computeLockoutDurationMs(3) == 30_000L)
        assertTrue(manager.computeLockoutDurationMs(4) == 60_000L)
    }

    @Test(expected = SecurityException::class)
    fun `production manager throws SecurityException instead of falling back silently when keystore missing`() {
        val prodManager = IntegrityManager()
        prodManager.signPayload("test-payload")
    }
}
