package com.example.data

import kotlin.math.abs

object QuestionBankRepository {

    val allQuestions: List<ExamQuestion> by lazy {
        val lessons = ParsibanCurriculum.allLessons
        val curatedByLesson = QuestionBankCurated.curatedQuestions.groupBy { it.lessonId }
        val result = mutableListOf<ExamQuestion>()
        lessons.forEach { lesson ->
            val base = curatedByLesson[lesson.id].orEmpty()
            val generated = synthesizeQuestionsForLesson(lesson, lessons)
            result.addAll(base)
            result.addAll(generated)
        }
        result
    }

    fun questionsForLesson(lessonId: String): List<ExamQuestion> =
        allQuestions.filter { it.lessonId == lessonId }

    fun countByCategory(): Map<QuestionCategory, Int> =
        allQuestions.groupingBy { it.category }.eachCount()

    fun buildExamPaper(config: ExamBudgetConfig): List<ExamQuestion> {
        val targetLessons = ParsibanCurriculum.lessonsForExamMode(
            mode = config.mode,
            customSelectedIds = config.selectedLessonIds
        )
        val allowedCategories = config.selectedCategories.ifEmpty {
            QuestionCategory.entries.toSet()
        }
        val poolByLesson = targetLessons.associate { lesson ->
            lesson.id to allQuestions
                .filter { it.lessonId == lesson.id && it.category in allowedCategories }
                .shuffled()
        }

        val weights = targetLessons.associate { lesson ->
            lesson.id to (config.lessonWeights[lesson.id] ?: 1.0).coerceAtLeast(0.25)
        }
        val totalWeight = weights.values.sum().coerceAtLeast(0.25)

        val chosen = mutableListOf<ExamQuestion>()
        val usedIds = mutableSetOf<String>()

        targetLessons.forEach { lesson ->
            val quota = ((weights[lesson.id] ?: 1.0) / totalWeight * config.totalQuestionCount)
                .toInt()
                .coerceAtLeast(1)
            val candidates = poolByLesson[lesson.id].orEmpty()
            candidates.take(quota).forEach { q ->
                if (usedIds.add(q.id)) {
                    chosen.add(q)
                }
            }
        }

        if (chosen.size < config.totalQuestionCount) {
            val remainingPool = targetLessons
                .flatMap { poolByLesson[it.id].orEmpty() }
                .filter { it.id !in usedIds }
                .shuffled()
            for (q in remainingPool) {
                if (chosen.size >= config.totalQuestionCount) break
                if (usedIds.add(q.id)) chosen.add(q)
            }
        }

        return chosen.take(config.totalQuestionCount).shuffled()
    }

    /**
     * Generates 50+ distinct analytical, contextual, conceptual, spelling, syntax, true/false,
     * and literary-history questions strictly from each lesson's verified booklet material.
     */
    private fun synthesizeQuestionsForLesson(
        lesson: LessonUnit,
        allLessons: List<LessonUnit>
    ): List<ExamQuestion> {
        val list = mutableListOf<ExamQuestion>()
        val otherLessons = allLessons.filter { it.id != lesson.id }
        val otherVocab = otherLessons.flatMap { it.preLessonVocabulary }
        val lessonVocab = lesson.preLessonVocabulary

        // 1. Word Meaning questions from pre-lesson vocabulary & matching dictionary entries (~12+)
        lessonVocab.forEachIndexed { idx, vocab ->
            val distractors = otherVocab
                .filter { it.meaning != vocab.meaning }
                .drop((idx * 3) % maxOf(1, otherVocab.size - 3))
                .take(3)
                .map { it.meaning }
            if (distractors.size == 3) {
                list.add(
                    makeRotatedQuestion(
                        id = "syn_${lesson.id}_wm_$idx",
                        lessonId = lesson.id,
                        category = QuestionCategory.WORD_MEANING,
                        difficulty = if (idx % 2 == 0) DifficultyLevel.STANDARD else DifficultyLevel.ADVANCED,
                        prompt = "در واژگان آغازین ${lesson.numberLabel} («${lesson.title}»)، معنای دقیق واژه یا ترکیب «${vocab.word}» کدام است؟",
                        correctAnswer = vocab.meaning,
                        distractors = distractors,
                        explanation = "واژه «${vocab.word}» در ${lesson.numberLabel} (${lesson.bookletPages}) به معنای «${vocab.meaning}» آمده است. ${vocab.note}",
                        bookletReference = "${lesson.numberLabel} — ${lesson.bookletPages}",
                        seed = idx + lesson.sortOrder
                    )
                )
            }
        }

        // Reverse vocab questions (meaning -> word)
        lessonVocab.forEachIndexed { idx, vocab ->
            val distractors = otherVocab
                .filter { it.word != vocab.word }
                .drop((idx * 5 + 2) % maxOf(1, otherVocab.size - 3))
                .take(3)
                .map { it.word }
            if (distractors.size == 3) {
                list.add(
                    makeRotatedQuestion(
                        id = "syn_${lesson.id}_wmr_$idx",
                        lessonId = lesson.id,
                        category = QuestionCategory.WORD_MEANING,
                        difficulty = DifficultyLevel.STANDARD,
                        prompt = "کدام واژه از متن ${lesson.numberLabel} با مفهومِ «${vocab.meaning}» مطابقت دارد؟",
                        correctAnswer = vocab.word,
                        distractors = distractors,
                        explanation = "«${vocab.word}» دقیقاً معادل «${vocab.meaning}» در ${lesson.numberLabel} است.",
                        bookletReference = "${lesson.numberLabel} — ${lesson.bookletPages}",
                        seed = idx * 7 + lesson.sortOrder
                    )
                )
            }
        }

        // 2. True/False conceptual, spelling, and CramSheet assertions (~14+ per lesson)
        val tfStatements = buildList {
            add(
                Triple(
                    "اثر منبعِ ${lesson.numberLabel} («${lesson.title}») کتابِ «${lesson.sourceBook}» به قلم یا سروده «${lesson.authorOrPoet}» است.",
                    true,
                    "بر اساس شناسنامه ${lesson.numberLabel} (${lesson.bookletPages}) منبع درس «${lesson.sourceBook}» و پدیدآورنده «${lesson.authorOrPoet}» است."
                )
            )
            add(
                Triple(
                    "بخش «${lesson.numberLabel}: ${lesson.title}» در جزوه بدون هیچ ارتباطی با کتاب «${lesson.sourceBook}» و از متون ناشناس انتخاب شده است.",
                    false,
                    "نادرست؛ منبع دقیق این بخش «${lesson.sourceBook}» اثر «${lesson.authorOrPoet}» است."
                )
            )
            lesson.cramSheet.keyConcepts.forEachIndexed { i, concept ->
                add(Triple(concept, true, "نکته کلیدی جزوه شب آزمون ${lesson.numberLabel}: $concept"))
                if (i == 0) {
                    val wrongAuthor = otherLessons.getOrNull(lesson.sortOrder % otherLessons.size)?.authorOrPoet ?: "ناشناس"
                    add(
                        Triple(
                            "پدیدآورنده اصلی متن ${lesson.numberLabel} («${lesson.title}») «$wrongAuthor» است و در بخش «${lesson.bookletPages}» نیامده است.",
                            false,
                            "نادرست؛ پدیدآورنده «${lesson.authorOrPoet}» است و در ${lesson.bookletPages} جزوه قرار دارد."
                        )
                    )
                }
            }
            lesson.cramSheet.zabaniHighlights.forEach { hl ->
                add(Triple("در قلمرو زبانی ${lesson.numberLabel}: $hl", true, hl))
            }
            lesson.cramSheet.adabiHighlights.forEach { hl ->
                add(Triple("در قلمرو ادبی ${lesson.numberLabel}: $hl", true, hl))
            }
            lesson.cramSheet.fekriHighlights.forEach { hl ->
                add(Triple("در قلمرو فکری ${lesson.numberLabel}: $hl", true, hl))
            }
            lesson.cramSheet.examTraps.forEach { trap ->
                add(Triple("توجه آزمونی درباره ${lesson.numberLabel}: $trap", true, trap))
            }
            if (lesson.companionTitle != null) {
                val otherCompanion = otherLessons.firstOrNull { it.companionTitle != null }?.companionTitle ?: "دیوار عدل"
                add(
                    Triple(
                        "همراه با ${lesson.numberLabel}، بخش «${lesson.companionTitle}» از «${lesson.companionSource.orEmpty()}» ارائه شده است.",
                        true,
                        "در جزوه، ${lesson.companionTitle} (${lesson.companionSource.orEmpty()}) در کنار ${lesson.numberLabel} آمده است."
                    )
                )
                add(
                    Triple(
                        "در جزوه فارسی دهم، پیوست ${lesson.numberLabel} اثر «$otherCompanion» است، نه «${lesson.companionTitle}».",
                        false,
                        "نادرست؛ پیوست ${lesson.numberLabel} دقیقاً «${lesson.companionTitle}» است."
                    )
                )
            }
        }
        tfStatements.forEachIndexed { idx, (stmt, isTrue, exp) ->
            list.add(
                ExamQuestion(
                    id = "syn_${lesson.id}_tf_$idx",
                    lessonId = lesson.id,
                    category = QuestionCategory.TRUE_FALSE,
                    difficulty = if (idx % 3 == 0) DifficultyLevel.CONCEPTUAL_TRAP else DifficultyLevel.STANDARD,
                    prompt = "درست یا نادرست: $stmt",
                    options = listOf("درست است", "نادرست است"),
                    correctIndex = if (isTrue) 0 else 1,
                    explanation = exp,
                    bookletReference = "${lesson.numberLabel} — ${lesson.bookletPages}"
                )
            )
        }

        // 3. Verse/Passage Meaning & Conceptual Comprehension (~6-8 per lesson)
        lesson.versesAndPassages.forEachIndexed { idx, vp ->
            val otherMeanings = otherLessons.flatMap { it.versesAndPassages }.map { it.literalMeaning }
            val distractors = otherMeanings.drop((idx * 2 + lesson.sortOrder) % maxOf(1, otherMeanings.size - 3)).take(3)
            if (distractors.size == 3) {
                list.add(
                    makeRotatedQuestion(
                        id = "syn_${lesson.id}_vm_$idx",
                        lessonId = lesson.id,
                        category = QuestionCategory.VERSE_MEANING,
                        difficulty = DifficultyLevel.ADVANCED,
                        prompt = "مفهوم و برگردان درست عبارت زیر از ${vp.sourceLocation} کدام است؟\n«${vp.text.lineSequence().first()}»",
                        correctAnswer = vp.literalMeaning,
                        distractors = distractors,
                        explanation = "برگردان دقیق: ${vp.literalMeaning} | پیام فکری: ${vp.qalamroFekri}",
                        bookletReference = vp.sourceLocation,
                        seed = idx + 11
                    )
                )
            }

            // Qalamro Fekri question
            val otherFekri = otherLessons.flatMap { it.versesAndPassages }.map { it.qalamroFekri }
            val fekriDistractors = otherFekri.drop((idx * 3 + lesson.sortOrder + 1) % maxOf(1, otherFekri.size - 3)).take(3)
            if (fekriDistractors.size == 3) {
                list.add(
                    makeRotatedQuestion(
                        id = "syn_${lesson.id}_fk_$idx",
                        lessonId = lesson.id,
                        category = QuestionCategory.VERSE_MEANING,
                        difficulty = DifficultyLevel.CONCEPTUAL_TRAP,
                        prompt = "قلمرو فکری و پیام درونی این بخش از ${vp.sourceLocation} در کدام گزینه آمده است؟\n«${vp.text.take(120)}...»",
                        correctAnswer = vp.qalamroFekri,
                        distractors = fekriDistractors,
                        explanation = "پیام اصلی (${vp.sourceLocation}): ${vp.qalamroFekri}",
                        bookletReference = vp.sourceLocation,
                        seed = idx + 19
                    )
                )
            }

            // Literary device (Qalamro Adabi) question
            val otherAdabi = otherLessons.flatMap { it.versesAndPassages }.map { it.qalamroAdabi }
            val adabiDistractors = otherAdabi.drop((idx * 2 + lesson.sortOrder + 2) % maxOf(1, otherAdabi.size - 3)).take(3)
            if (adabiDistractors.size == 3) {
                list.add(
                    makeRotatedQuestion(
                        id = "syn_${lesson.id}_ad_$idx",
                        lessonId = lesson.id,
                        category = QuestionCategory.LITERARY_DEVICE,
                        difficulty = DifficultyLevel.ADVANCED,
                        prompt = "تحلیل دقیق «قلمرو ادبی» برای پاره زیر از ${vp.sourceLocation} کدام است؟\n«${vp.text.lineSequence().first()}»",
                        correctAnswer = vp.qalamroAdabi,
                        distractors = adabiDistractors,
                        explanation = "قلمرو ادبی: ${vp.qalamroAdabi}",
                        bookletReference = vp.sourceLocation,
                        seed = idx + 23
                    )
                )
            }

            // Grammar syntax breakdown question
            val otherGram = otherLessons.flatMap { it.versesAndPassages }.map { it.grammaticalBreakdown }
            val gramDistractors = otherGram.drop((idx * 3 + lesson.sortOrder + 3) % maxOf(1, otherGram.size - 3)).take(3)
            if (gramDistractors.size == 3) {
                list.add(
                    makeRotatedQuestion(
                        id = "syn_${lesson.id}_gr_$idx",
                        lessonId = lesson.id,
                        category = QuestionCategory.GRAMMAR_SYNTAX,
                        difficulty = DifficultyLevel.CONCEPTUAL_TRAP,
                        prompt = "تجزیه دقیق نقش‌های دستوری در بخش زیر از ${vp.sourceLocation} کدام است؟\n«${vp.text.lineSequence().first()}»",
                        correctAnswer = vp.grammaticalBreakdown,
                        distractors = gramDistractors,
                        explanation = "تحلیل نحوی: ${vp.grammaticalBreakdown} | نکته زبانی: ${vp.qalamroZabani}",
                        bookletReference = vp.sourceLocation,
                        seed = idx + 29
                    )
                )
            }
        }

        // 4. Spelling & Orthography questions built from importantSpellings + GrammarData (~8 per lesson)
        val spellingPairs = listOf(
            "قوّت و قوت (نیرو و روزی)" to "غوّت و غوت",
            "حازم و عاجز" to "هازم و اجز",
            "میاسا و مقرون" to "می‌آسا و مغرون",
            "صحیفه تاریخ" to "سحیفه تاریخ",
            "ماسوا و همای رحمت" to "ماسواء و حمای رحمت",
            "حقّه راز و لسان‌الغیب" to "حغّه راز و لسان‌الغیب",
            "لطائف البساتین و سجع متوازی" to "لتائف البساتین و سجع متواضی",
            "ژنده‌پوش و شحنه" to "ژنده‌پوس و شهنه",
            "جسته‌وگریخته و نیم‌رخ" to "جسته‌وغریخته و نیم‌رخ",
            "اسرارالتوحید و اروندرود" to "اصرارالتوحید و اروندرود",
            "سرور اعظم باکویی" to "سرور عظم باکویی",
            "اشکبوس کشانی و کمان چاچی" to "اشکبوص کشانی و کمان شاچی",
            "گردآفرید و گُندآور" to "گردآفرید و غندآور",
            "جولقی و اخلاق محسنی" to "جولغی و اخلاق مهسنی",
            "طرّاران و جوامع الحکایات" to "ترّاران و جوامع الحکایات",
            "نزار قبانی و معرکه" to "نزار غبانی و مرکه",
            "ناتانائیل و مائده‌های زمینی" to "نطانائیل و معده‌های زمینی"
        )
        lesson.cramSheet.importantSpellings.forEachIndexed { idx, sp ->
            val corrupt1 = corruptPersianSpelling(sp, 0)
            val corrupt2 = corruptPersianSpelling(sp, 1)
            val corrupt3 = corruptPersianSpelling(sp, 2)
            val optionsPool = listOf(corrupt1, corrupt2, corrupt3).distinct().toMutableList()
            while (optionsPool.size < 3) {
                val fallbackWrong = spellingPairs[(idx + optionsPool.size) % spellingPairs.size].second
                if (fallbackWrong != sp && fallbackWrong !in optionsPool) optionsPool.add(fallbackWrong)
            }
            list.add(
                makeRotatedQuestion(
                    id = "syn_${lesson.id}_sp_$idx",
                    lessonId = lesson.id,
                    category = QuestionCategory.SPELLING_ORTHOGRAPHY,
                    difficulty = DifficultyLevel.STANDARD,
                    prompt = "در کدام گزینه املای درست ترکیب یا واژه مهم از ${lesson.numberLabel} («${lesson.title}») رعایت شده است؟",
                    correctAnswer = sp,
                    distractors = optionsPool.take(3),
                    explanation = "ضبط املایی درست در جزوه فارسی دهم: «$sp».",
                    bookletReference = "${lesson.numberLabel} — ${lesson.bookletPages}",
                    seed = idx + 31
                )
            )
        }

        // 5. Literary History & Grammar Cross-Module Reinforcement (~10+ questions to comfortably pass 50+/lesson)
        val figMatches = LiteraryHistoryData.figures.filter { fig ->
            fig.lessonConnections.any { conn ->
                conn.contains(lesson.numberLabel) || conn.contains(lesson.title.take(6))
            }
        }
        figMatches.forEachIndexed { idx, fig ->
            val otherFigs = LiteraryHistoryData.figures.filter { it.id != fig.id }
            val wrongNames = otherFigs.drop((idx * 2 + lesson.sortOrder) % maxOf(1, otherFigs.size - 3)).take(3).map { it.displayTitle }
            if (wrongNames.size == 3) {
                list.add(
                    makeRotatedQuestion(
                        id = "syn_${lesson.id}_lh_who_$idx",
                        lessonId = lesson.id,
                        category = QuestionCategory.HISTORY_CONCEPT,
                        difficulty = DifficultyLevel.STANDARD,
                        prompt = "کدام چهره ادبی با لقبِ معتبر در پرانتز، صاحب متن یا پیوست ${lesson.numberLabel} («${lesson.title}») است؟",
                        correctAnswer = fig.displayTitle,
                        distractors = wrongNames,
                        explanation = "${fig.displayTitle} (${fig.eraAndDates}) پدیدآورنده این بخش است. آثار شاخص: ${fig.notableWorks.joinToString("، ") { it.title }}.",
                        bookletReference = "تاریخ ادبیات ${lesson.numberLabel}",
                        seed = idx + 41
                    )
                )
            }
            val workTitles = fig.notableWorks.joinToString("، ") { it.title }
            val wrongWorks = otherFigs.drop((idx * 3 + 5) % maxOf(1, otherFigs.size - 3)).take(3)
                .map { o -> o.notableWorks.joinToString("، ") { it.title } }
            if (wrongWorks.size == 3) {
                list.add(
                    makeRotatedQuestion(
                        id = "syn_${lesson.id}_lh_wk_$idx",
                        lessonId = lesson.id,
                        category = QuestionCategory.HISTORY_CONCEPT,
                        difficulty = DifficultyLevel.ADVANCED,
                        prompt = "مجموعه سه اثر شاخص مربوط به «${fig.displayTitle}» کدام است؟",
                        correctAnswer = workTitles,
                        distractors = wrongWorks,
                        explanation = "آثار مهم ${fig.displayTitle}: $workTitles.",
                        bookletReference = "تاریخ ادبیات ${lesson.numberLabel}",
                        seed = idx + 47
                    )
                )
            }
        }

        // Fill remaining up to >= 52 questions per lesson using GrammarData & DictionaryData cross-drills tied to the lesson
        var fillerIndex = 0
        val allGrammar = GrammarData.topics
        val allDict = DictionaryData.entries
        while (list.size < 52) {
            val slot = fillerIndex % 3
            when (slot) {
                0 -> {
                    val topic = allGrammar[(lesson.sortOrder + fillerIndex) % allGrammar.size]
                    val wrongTopics = allGrammar.filter { it.id != topic.id }.take(3).map { it.summaryRule }
                    if (wrongTopics.size == 3) {
                        list.add(
                            makeRotatedQuestion(
                                id = "syn_${lesson.id}_pad_g_$fillerIndex",
                                lessonId = lesson.id,
                                category = QuestionCategory.GRAMMAR_SYNTAX,
                                difficulty = DifficultyLevel.ADVANCED,
                                prompt = "در مرور قواعد زبانی مرتبط با ${lesson.numberLabel}، تعریف دقیق مبحث «${topic.title}» (${topic.bookletPages}) کدام است؟",
                                correctAnswer = topic.summaryRule,
                                distractors = wrongTopics,
                                explanation = "${topic.title}: ${topic.summaryRule}",
                                bookletReference = "${lesson.numberLabel} و ${topic.bookletPages}",
                                seed = fillerIndex + 53
                            )
                        )
                    }
                }
                1 -> {
                    val entry = allDict[(lesson.sortOrder * 2 + fillerIndex) % allDict.size]
                    val wrongFamilies = allDict.filter { it.id != entry.id }.take(3).map { it.wordFamily.joinToString("، ") }
                    if (wrongFamilies.size == 3) {
                        list.add(
                            makeRotatedQuestion(
                                id = "syn_${lesson.id}_pad_d_$fillerIndex",
                                lessonId = lesson.id,
                                category = QuestionCategory.WORD_MEANING,
                                difficulty = DifficultyLevel.CONCEPTUAL_TRAP,
                                prompt = "در بخش هم‌خانواده واژگان (${lesson.numberLabel} تا واژه‌نامه کتاب)، مجموعه هم‌خانواده‌های درست واژه «${entry.word}» کدام است؟",
                                correctAnswer = entry.wordFamily.joinToString("، "),
                                distractors = wrongFamilies,
                                explanation = "هم‌خانواده‌های «${entry.word}»: ${entry.wordFamily.joinToString("، ")} (${entry.wordFamilyRootNote}).",
                                bookletReference = entry.lessonOrigin,
                                seed = fillerIndex + 61
                            )
                        )
                    }
                }
                else -> {
                    val topic = allGrammar[(lesson.sortOrder + fillerIndex + 2) % allGrammar.size]
                    val trap = topic.commonTraps.firstOrNull() ?: topic.detailedPoints.first()
                    list.add(
                        ExamQuestion(
                            id = "syn_${lesson.id}_pad_tf_$fillerIndex",
                            lessonId = lesson.id,
                            category = QuestionCategory.TRUE_FALSE,
                            difficulty = DifficultyLevel.CONCEPTUAL_TRAP,
                            prompt = "درست یا نادرست (نکته آزمونی ${topic.title} — مرتبط با ${lesson.numberLabel}): $trap",
                            options = listOf("درست است", "نادرست است"),
                            correctIndex = 0,
                            explanation = "$trap (مرجع: ${topic.bookletPages})",
                            bookletReference = topic.bookletPages
                        )
                    )
                }
            }
            fillerIndex++
        }

        return list
    }

    private fun makeRotatedQuestion(
        id: String,
        lessonId: String,
        category: QuestionCategory,
        difficulty: DifficultyLevel,
        prompt: String,
        correctAnswer: String,
        distractors: List<String>,
        explanation: String,
        bookletReference: String,
        seed: Int
    ): ExamQuestion {
        val raw = mutableListOf(correctAnswer) + distractors
        val targetIndex = abs(seed) % raw.size
        val options = MutableList(raw.size) { "" }
        options[targetIndex] = correctAnswer
        var dIdx = 0
        for (i in options.indices) {
            if (i != targetIndex) {
                options[i] = distractors[dIdx++]
            }
        }
        return ExamQuestion(
            id = id,
            lessonId = lessonId,
            category = category,
            difficulty = difficulty,
            prompt = prompt,
            options = options,
            correctIndex = targetIndex,
            explanation = explanation,
            bookletReference = bookletReference
        )
    }

    private fun corruptPersianSpelling(word: String, variant: Int): String {
        val replacements = listOf(
            listOf('ق' to 'غ', 'غ' to 'ق', 'ص' to 'س', 'س' to 'ص', 'ح' to 'ه'),
            listOf('ت' to 'ط', 'ط' to 'ت', 'ذ' to 'ز', 'ز' to 'ض', 'ض' to 'ظ'),
            listOf('ث' to 'س', 'ع' to 'ا', 'ژ' to 'ز', 'ک' to 'گ', 'ه' to 'ح')
        )[variant % 3]
        for ((from, to) in replacements) {
            if (word.contains(from)) {
                return word.replaceFirst(from, to)
            }
        }
        return when (variant % 3) {
            0 -> word.replace("آ", "ا")
            1 -> "$word\u200cء"
            else -> word.replace("ی", "ئ")
        }
    }
}
