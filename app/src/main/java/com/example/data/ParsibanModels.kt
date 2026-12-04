package com.example.data

enum class LessonCategory(val titleFa: String) {
    SETAYESH("ستایش آغازین"),
    MOSTAMAR_1("مستمر اول (فصل ۱ و ۲)"),
    NOBAT_1("نوبت اول (تا پایان درس ۱۰)"),
    NOBAT_2("نوبت دوم (درس ۱۱ تا ۱۸)"),
    NIYAYESH("نیایش پایانی")
}

enum class LessonVisualMotif {
    COSMOS_CREATOR,
    MOUNTAIN_SPRING,
    ROYAL_ADVISOR,
    TRUTH_LANTERN,
    JUSTICE_SCALES,
    MERCY_WING,
    HEART_COMPASS,
    YUSUF_MIRROR,
    CARAVAN_BATH,
    BLUE_HORSE_EASEL,
    ARVAND_WAVES,
    AZADEGAN_ROSE,
    ROSTAM_BOW,
    GORD_AFARID_FORTRESS,
    PARROT_MIRROR,
    STORY_LANTERN,
    SOUTH_DAWN,
    VAST_GAZE,
    DIVINE_PRAYER
}

data class LessonVocabularyItem(
    val word: String,
    val meaning: String,
    val note: String = ""
)

data class VerseOrPassageAnalysis(
    val id: String,
    val sourceLocation: String,
    val text: String,
    val literalMeaning: String,
    val grammaticalBreakdown: String,
    val qalamroZabani: String,
    val qalamroAdabi: String,
    val qalamroFekri: String
)

data class CramSheet(
    val keyConcepts: List<String>,
    val zabaniHighlights: List<String>,
    val adabiHighlights: List<String>,
    val fekriHighlights: List<String>,
    val importantSpellings: List<String>,
    val examTraps: List<String>
)

data class LessonPracticeItem(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class LessonUnit(
    val id: String,
    val sortOrder: Int,
    val numberLabel: String,
    val title: String,
    val subtitle: String,
    val category: LessonCategory,
    val authorOrPoet: String,
    val sourceBook: String,
    val bookletPages: String,
    val motif: LessonVisualMotif,
    val missingLessonNote: String? = null,
    val preLessonVocabulary: List<LessonVocabularyItem>,
    val versesAndPassages: List<VerseOrPassageAnalysis>,
    val companionTitle: String? = null,
    val companionSource: String? = null,
    val companionContent: String? = null,
    val cramSheet: CramSheet,
    val practiceItems: List<LessonPracticeItem>
)

data class DictionaryEntry(
    val id: String,
    val word: String,
    val lessonOrigin: String,
    val meanings: List<String>,
    val wordFamily: List<String>,
    val wordFamilyRootNote: String,
    val usageAndSpellingNote: String
)

data class LiteraryWorkSummary(
    val title: String,
    val description: String
)

data class LiteraryFigure(
    val id: String,
    val name: String,
    val epithetInParens: String,
    val eraAndDates: String,
    val literaryStyle: String,
    val bioSummary: String,
    val notableWorks: List<LiteraryWorkSummary>,
    val lessonConnections: List<String>
) {
    val displayTitle: String
        get() = if (epithetInParens.isBlank()) name else "$name ($epithetInParens)"
}

data class GrammarExample(
    val text: String,
    val analysis: String
)

data class GrammarTopic(
    val id: String,
    val title: String,
    val category: String,
    val bookletPages: String,
    val summaryRule: String,
    val detailedPoints: List<String>,
    val examples: List<GrammarExample>,
    val commonTraps: List<String>
)

enum class QuestionCategory(val titleFa: String) {
    TRUE_FALSE("صحیح و غلط مفهومی و قلمروی"),
    WORD_MEANING("معنی واژگان و ترکیبات"),
    VERSE_MEANING("مفهوم و قرابت معنایی ابیات"),
    LITERARY_DEVICE("آرایه‌های ادبی و قلمرو ادبی"),
    GRAMMAR_SYNTAX("دستور زبان و نقش‌های دستوری"),
    SPELLING_ORTHOGRAPHY("املا و نکته‌های نگارشی"),
    HISTORY_CONCEPT("تاریخ ادبیات و نکات کلیدی")
}

enum class DifficultyLevel(val titleFa: String) {
    STANDARD("استاندارد"),
    ADVANCED("پیشرفته و ترکیبی"),
    CONCEPTUAL_TRAP("دام کنکوری و تستی")
}

data class ExamQuestion(
    val id: String,
    val lessonId: String,
    val category: QuestionCategory,
    val difficulty: DifficultyLevel,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val bookletReference: String
)

enum class ExamMode(val id: String, val titleFa: String, val descriptionFa: String) {
    MOSTAMAR_1(
        "mostamar_1",
        "آزمون مستمر اول",
        "شامل ستایش و درس‌های ۱، ۲ و ۳ (فصل ادبیات تعلیمی)"
    ),
    NOBAT_1(
        "nobat_1",
        "آزمون نوبت اول (دی‌ماه)",
        "شامل ستایش تا پایان درس ۱۰ همراه با گنج حکمت، شعرخوانی و روان‌خوانی"
    ),
    NOBAT_2(
        "nobat_2",
        "آزمون نوبت دوم (خرداد / جامع)",
        "شامل درس ۱۱ تا پایان درس ۱۸ و نیایش (یا کل کتاب با انتخاب کاربر)"
    ),
    CUSTOM_SELECT(
        "custom_select",
        "انتخاب آزاد و بودجه‌بندی دلخواه",
        "انتخاب درس‌ها، ضریب بارم‌بندی و دسته‌بندی موضوعی سوالات"
    )
}

data class ExamBudgetConfig(
    val mode: ExamMode = ExamMode.NOBAT_1,
    val selectedLessonIds: Set<String> = emptySet(),
    val selectedCategories: Set<QuestionCategory> = QuestionCategory.entries.toSet(),
    val totalQuestionCount: Int = 20,
    val durationMinutes: Int = 30,
    val lessonWeights: Map<String, Double> = emptyMap()
)

data class SignedScoreReport(
    val reportId: String,
    val installId: String,
    val modeId: String,
    val title: String,
    val timestampMillis: Long,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val unansweredCount: Int,
    val weightedScore20: Double,
    val lessonBreakdown: Map<String, String>,
    val signatureBase64: String,
    val isTampered: Boolean = false
)

object PersianTextNormalizer {
    private val diacriticsRegex = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val whitespaceRegex = Regex("\\s+")

    fun normalizeForSearch(input: String): String {
        return input
            .replace('\u200c', ' ') // ZWNJ (نیم‌فاصله) -> space for flexible lookup
            .replace('\u200f', ' ')
            .replace('ي', 'ی')
            .replace('ى', 'ی')
            .replace('ك', 'ک')
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ة', 'ه')
            .replace(diacriticsRegex, "")
            .replace(whitespaceRegex, " ")
            .trim()
            .lowercase()
    }

    fun normalizeCompact(input: String): String {
        return normalizeForSearch(input).replace(" ", "")
    }
}
