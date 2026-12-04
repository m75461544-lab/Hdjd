package com.example.data

object ParsibanCurriculum {
    val allLessons: List<LessonUnit> by lazy {
        (LessonsPart1Data.lessons + LessonsPart2Data.lessons + LessonsPart3Data.lessons)
            .sortedBy { it.sortOrder }
    }

    fun getLessonById(id: String): LessonUnit? = allLessons.find { it.id == id }

    fun lessonsForExamMode(mode: ExamMode, customSelectedIds: Set<String>): List<LessonUnit> {
        return when (mode) {
            ExamMode.MOSTAMAR_1 -> allLessons.filter {
                it.id in setOf("setayesh", "lesson_1", "lesson_2", "lesson_3")
            }
            ExamMode.NOBAT_1 -> allLessons.filter {
                it.sortOrder in 0..10
            }
            ExamMode.NOBAT_2 -> allLessons.filter {
                it.sortOrder >= 11
            }
            ExamMode.CUSTOM_SELECT -> {
                if (customSelectedIds.isEmpty()) allLessons
                else allLessons.filter { it.id in customSelectedIds }
            }
        }
    }
}
