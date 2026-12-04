package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.DictionaryData
import com.example.data.LiteraryHistoryData
import com.example.data.ParsibanCurriculum
import com.example.data.QuestionBankRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app_name matches Parsiban Persian title`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("پارسی‌بان", appName)
    }

    @Test
    fun `every booklet lesson has at least 50 analytical questions`() {
        val lessons = ParsibanCurriculum.allLessons
        assertEquals(17, lessons.size)
        lessons.forEach { lesson ->
            val count = QuestionBankRepository.questionsForLesson(lesson.id).size
            assertTrue("Expected >= 50 questions for ${lesson.id}, got $count", count >= 50)
        }
    }

    @Test
    fun `dictionary ignores half space and diacritics`() {
        val bySpace = DictionaryData.search("نیم رخ")
        val byZwnj = DictionaryData.search("نیم‌رخ")
        val noDiacritics = DictionaryData.search("قوت")
        assertTrue(bySpace.any { it.word.contains("نیم") })
        assertTrue(byZwnj.any { it.word.contains("نیم") })
        assertTrue(noDiacritics.size >= 2)
    }

    @Test
    fun `literary figures include epithets in parens and 3 plus works`() {
        LiteraryHistoryData.figures.forEach { fig ->
            assertTrue("Missing epithet for ${fig.name}", fig.epithetInParens.isNotBlank())
            assertTrue("Need >=3 works for ${fig.name}", fig.notableWorks.size >= 3)
            assertTrue("Need lesson links for ${fig.name}", fig.lessonConnections.isNotEmpty())
        }
    }
}
