package com.example

import com.example.data.DictionaryData
import com.example.data.GrammarData
import com.example.data.LiteraryHistoryData
import com.example.data.ParsibanCurriculum
import com.example.data.QuestionBankRepository
import com.example.data.QuestionCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `all 17 booklet units exist and each has at least 50 questions`() {
        val lessons = ParsibanCurriculum.allLessons
        assertEquals(17, lessons.size)
        lessons.forEach { lesson ->
            assertTrue("Missing pre-lesson vocabulary in ${lesson.id}", lesson.preLessonVocabulary.isNotEmpty())
            val count = QuestionBankRepository.questionsForLesson(lesson.id).size
            assertTrue("Expected >= 50 questions for ${lesson.id}, got $count", count >= 50)
        }
    }

    @Test
    fun `question bank meets category coverage including 30 plus true false and word meanings`() {
        val byCat = QuestionBankRepository.countByCategory()
        assertTrue((byCat[QuestionCategory.TRUE_FALSE] ?: 0) >= 30)
        assertTrue((byCat[QuestionCategory.WORD_MEANING] ?: 0) >= 30)
        assertTrue((byCat[QuestionCategory.LITERARY_DEVICE] ?: 0) >= 30)
        assertTrue((byCat[QuestionCategory.GRAMMAR_SYNTAX] ?: 0) >= 30)
        assertTrue((byCat[QuestionCategory.SPELLING_ORTHOGRAPHY] ?: 0) >= 30)
    }

    @Test
    fun `dictionary supports half space and diacritic insensitive search and 3 plus meanings`() {
        val bySpace = DictionaryData.search("نیم رخ")
        val byZwnj = DictionaryData.search("نیم‌رخ")
        val noDiacritics = DictionaryData.search("قوت")
        assertTrue(bySpace.any { it.word.contains("نیم") })
        assertTrue(byZwnj.any { it.word.contains("نیم") })
        assertTrue(noDiacritics.size >= 2)
        DictionaryData.entries.forEach { entry ->
            assertTrue("Need >= 3 meanings for ${entry.word}", entry.meanings.size >= 3)
            assertTrue("Need word family for ${entry.word}", entry.wordFamily.isNotEmpty())
        }
    }

    @Test
    fun `literary figures and grammar topics are complete`() {
        assertTrue(LiteraryHistoryData.figures.size >= 25)
        LiteraryHistoryData.figures.forEach { fig ->
            assertTrue("Missing epithet for ${fig.name}", fig.epithetInParens.isNotBlank())
            assertTrue("Need >=3 works for ${fig.name}", fig.notableWorks.size >= 3)
            assertTrue("Need lesson links for ${fig.name}", fig.lessonConnections.isNotEmpty())
        }
        assertTrue(GrammarData.topics.size >= 11)
    }
}
