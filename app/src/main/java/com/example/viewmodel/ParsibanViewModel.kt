package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.ai.AiAnalysisStreamState
import com.example.ai.ParsibanAiService
import com.example.data.DictionaryData
import com.example.data.DictionaryEntry
import com.example.data.ExamBudgetConfig
import com.example.data.ExamMode
import com.example.data.ExamQuestion
import com.example.data.GrammarData
import com.example.data.GrammarTopic
import com.example.data.LiteraryFigure
import com.example.data.LiteraryHistoryData
import com.example.data.ParsibanCurriculum
import com.example.data.QuestionBankRepository
import com.example.data.QuestionCategory
import com.example.data.SignedScoreReport
import com.example.network.OnlinePoemResult
import com.example.network.PoemLookupRepository
import com.example.security.IntegrityManager
import com.example.ui.theme.ParsibanFontId
import com.example.ui.theme.ParsibanThemeId
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private val Context.parsibanDataStore by preferencesDataStore(name = "parsiban_prefs")

data class ActiveExamSession(
    val title: String,
    val mode: ExamMode,
    val questions: List<ExamQuestion>,
    val currentIndex: Int = 0,
    val selectedAnswers: Map<String, Int> = emptyMap(),
    val remainingSeconds: Int = 1800,
    val totalSeconds: Int = 1800,
    val isFinished: Boolean = false
)

sealed interface OnlinePoemUiState {
    data object Idle : OnlinePoemUiState
    data object Loading : OnlinePoemUiState
    data class Success(val results: List<OnlinePoemResult>) : OnlinePoemUiState
    data class Error(val message: String) : OnlinePoemUiState
}

sealed interface TtsUiState {
    data object Idle : TtsUiState
    data object Synthesizing : TtsUiState
    data class Playing(val label: String) : TtsUiState
    data class Error(val message: String) : TtsUiState
}

data class ParsibanUiState(
    val themeId: ParsibanThemeId = ParsibanThemeId.DARK_BROWN,
    val fontId: ParsibanFontId = ParsibanFontId.VAZIRMATN,
    val fontScale: Float = 1.0f,
    val hasPinConfigured: Boolean = false,
    val isAppLocked: Boolean = false,
    val pinError: String? = null,
    val lockoutRemainingSeconds: Long = 0L,
    val failedPinAttempts: Int = 0,
    val installId: String = "",
    val lessonSearchQuery: String = "",
    val dictionaryQuery: String = "",
    val filteredDictionary: List<DictionaryEntry> = DictionaryData.entries,
    val literarySearchQuery: String = "",
    val filteredFigures: List<LiteraryFigure> = LiteraryHistoryData.figures,
    val grammarSearchQuery: String = "",
    val filteredGrammar: List<GrammarTopic> = GrammarData.topics,
    val budgetConfig: ExamBudgetConfig = ExamBudgetConfig(),
    val activeExam: ActiveExamSession? = null,
    val scoreReports: List<SignedScoreReport> = emptyList(),
    val aiAnalysisState: AiAnalysisStreamState? = null,
    val aiLastTopicLabel: String = "",
    val ttsState: TtsUiState = TtsUiState.Idle,
    val onlinePoemState: OnlinePoemUiState = OnlinePoemUiState.Idle,
    val statusBannerMessage: String? = null
)

class ParsibanViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "ParsibanViewModel"
        private const val MAX_SEARCH_LENGTH = 80
        private val KEY_THEME = stringPreferencesKey("theme_id")
        private val KEY_FONT = stringPreferencesKey("font_id")
        private val KEY_FONT_SCALE = floatPreferencesKey("font_scale")
        private val KEY_PIN_HASH = stringPreferencesKey("pin_hash")
        private val KEY_FAILED_PIN = intPreferencesKey("failed_pin_attempts")
        private val KEY_LOCKOUT_UNTIL = longPreferencesKey("lockout_until_ms")
        private val KEY_INSTALL_ID = stringPreferencesKey("install_uuid")
        private val KEY_REPORTS = stringPreferencesKey("signed_reports_json")
    }

    private val dataStore = application.parsibanDataStore
    private val integrityManager = IntegrityManager()
    private val aiService = ParsibanAiService()
    private val poemRepo = PoemLookupRepository()

    private val moshi: Moshi by lazy {
        Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    }
    private val reportListAdapter: JsonAdapter<List<SignedScoreReport>> by lazy {
        val type = Types.newParameterizedType(List::class.java, SignedScoreReport::class.java)
        moshi.adapter(type)
    }

    private val _uiState = MutableStateFlow(ParsibanUiState())
    val uiState: StateFlow<ParsibanUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var aiJob: Job? = null
    private var ttsJob: Job? = null
    private var onlinePoemJob: Job? = null
    private var lockoutTickerJob: Job? = null

    private var storedPinHash: String = ""
    private var lockoutUntilMs: Long = 0L

    init {
        loadPersistedSettings()
    }

    private fun loadPersistedSettings() {
        viewModelScope.launch {
            val prefs = dataStore.data.first()
            var installId = prefs[KEY_INSTALL_ID].orEmpty()
            if (installId.isBlank()) {
                installId = UUID.randomUUID().toString()
                dataStore.edit { it[KEY_INSTALL_ID] = installId }
            }

            val themeId = prefs[KEY_THEME]?.let { name ->
                ParsibanThemeId.entries.find { it.name == name }
            } ?: ParsibanThemeId.DARK_BROWN

            val fontId = prefs[KEY_FONT]?.let { name ->
                ParsibanFontId.entries.find { it.name == name }
            } ?: ParsibanFontId.VAZIRMATN

            val scale = (prefs[KEY_FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.45f)
            storedPinHash = prefs[KEY_PIN_HASH].orEmpty()
            val failedAttempts = prefs[KEY_FAILED_PIN] ?: 0
            lockoutUntilMs = prefs[KEY_LOCKOUT_UNTIL] ?: 0L

            val rawReports = prefs[KEY_REPORTS].orEmpty()
            val parsedReports = if (rawReports.isBlank()) {
                emptyList()
            } else {
                runCatching { reportListAdapter.fromJson(rawReports).orEmpty() }
                    .getOrElse { emptyList() }
            }
            val verifiedReports = parsedReports.map { verifyReportIntegrity(it, installId) }

            val now = System.currentTimeMillis()
            val remSec = ((lockoutUntilMs - now).coerceAtLeast(0L) + 999L) / 1000L

            _uiState.update {
                it.copy(
                    themeId = themeId,
                    fontId = fontId,
                    fontScale = scale,
                    hasPinConfigured = storedPinHash.isNotBlank(),
                    isAppLocked = storedPinHash.isNotBlank(),
                    failedPinAttempts = failedAttempts,
                    lockoutRemainingSeconds = remSec,
                    installId = installId,
                    scoreReports = verifiedReports
                )
            }
            if (remSec > 0L) {
                startLockoutCountdown()
            }
        }
    }

    private fun verifyReportIntegrity(report: SignedScoreReport, expectedInstallId: String): SignedScoreReport {
        if (report.installId != expectedInstallId) {
            return report.copy(isTampered = true)
        }
        val payload = integrityManager.canonicalReportPayload(
            reportId = report.reportId,
            installId = report.installId,
            modeId = report.modeId,
            title = report.title,
            timestampMillis = report.timestampMillis,
            totalQuestions = report.totalQuestions,
            correctCount = report.correctCount,
            wrongCount = report.wrongCount,
            unansweredCount = report.unansweredCount,
            weightedScore20 = report.weightedScore20,
            lessonBreakdownDigest = digestBreakdown(report.lessonBreakdown)
        )
        val valid = integrityManager.verifyPayload(payload, report.signatureBase64)
        return report.copy(isTampered = !valid)
    }

    private fun digestBreakdown(map: Map<String, String>): String {
        return map.entries
            .sortedBy { it.key }
            .joinToString(";") { (k, v) ->
                "${integrityManager.escapeField(k)}=${integrityManager.escapeField(v)}"
            }
    }

    fun setTheme(themeId: ParsibanThemeId) {
        _uiState.update { it.copy(themeId = themeId) }
        viewModelScope.launch {
            dataStore.edit { it[KEY_THEME] = themeId.name }
        }
    }

    fun setFont(fontId: ParsibanFontId) {
        _uiState.update { it.copy(fontId = fontId) }
        viewModelScope.launch {
            dataStore.edit { it[KEY_FONT] = fontId.name }
        }
    }

    fun setFontScale(newScale: Float) {
        val clamped = newScale.coerceIn(0.85f, 1.45f)
        _uiState.update { it.copy(fontScale = clamped) }
        viewModelScope.launch {
            dataStore.edit { it[KEY_FONT_SCALE] = clamped }
        }
    }

    fun onAppBackgrounded() {
        if (storedPinHash.isNotBlank()) {
            _uiState.update { it.copy(isAppLocked = true, pinError = null) }
        }
        stopRecitation()
    }

    fun lockNow() {
        if (storedPinHash.isNotBlank()) {
            _uiState.update { it.copy(isAppLocked = true, pinError = null) }
        }
    }

    fun configurePin(newPin: String): Boolean {
        if (newPin.length !in 4..8 || !newPin.all { it.isDigit() }) {
            _uiState.update { it.copy(pinError = "رمز باید ۴ تا ۸ رقم عددی باشد.") }
            return false
        }
        val hashed = integrityManager.hashPin(newPin)
        storedPinHash = hashed
        lockoutUntilMs = 0L
        _uiState.update {
            it.copy(
                hasPinConfigured = true,
                isAppLocked = false,
                pinError = null,
                failedPinAttempts = 0,
                lockoutRemainingSeconds = 0L,
                statusBannerMessage = "قفل امنیتی با موفقیت فعال شد."
            )
        }
        viewModelScope.launch {
            dataStore.edit {
                it[KEY_PIN_HASH] = hashed
                it[KEY_FAILED_PIN] = 0
                it[KEY_LOCKOUT_UNTIL] = 0L
            }
        }
        return true
    }

    fun disablePin(currentPin: String): Boolean {
        if (storedPinHash.isBlank()) return true
        val now = System.currentTimeMillis()
        if (now < lockoutUntilMs) {
            val rem = ((lockoutUntilMs - now) + 999L) / 1000L
            _uiState.update { it.copy(pinError = "به دلیل تلاش‌های ناموفق، $rem ثانیه صبر کنید.") }
            return false
        }
        if (!integrityManager.verifyPin(currentPin, storedPinHash)) {
            recordFailedPinAttempt(now)
            return false
        }
        storedPinHash = ""
        lockoutUntilMs = 0L
        _uiState.update {
            it.copy(
                hasPinConfigured = false,
                isAppLocked = false,
                pinError = null,
                failedPinAttempts = 0,
                lockoutRemainingSeconds = 0L,
                statusBannerMessage = "قفل امنیتی غیرفعال شد."
            )
        }
        viewModelScope.launch {
            dataStore.edit {
                it.remove(KEY_PIN_HASH)
                it[KEY_FAILED_PIN] = 0
                it[KEY_LOCKOUT_UNTIL] = 0L
            }
        }
        return true
    }

    fun verifyUnlockPin(candidatePin: String) {
        if (storedPinHash.isBlank()) {
            _uiState.update { it.copy(isAppLocked = false, pinError = null) }
            return
        }
        val now = System.currentTimeMillis()
        if (now < lockoutUntilMs) {
            val rem = ((lockoutUntilMs - now) + 999L) / 1000L
            _uiState.update {
                it.copy(
                    lockoutRemainingSeconds = rem,
                    pinError = "قفل موقت امنیتی فعال است؛ $rem ثانیه صبر کنید."
                )
            }
            return
        }
        if (integrityManager.verifyPin(candidatePin, storedPinHash)) {
            lockoutUntilMs = 0L
            _uiState.update {
                it.copy(
                    isAppLocked = false,
                    pinError = null,
                    failedPinAttempts = 0,
                    lockoutRemainingSeconds = 0L
                )
            }
            viewModelScope.launch {
                dataStore.edit {
                    it[KEY_FAILED_PIN] = 0
                    it[KEY_LOCKOUT_UNTIL] = 0L
                }
            }
        } else {
            recordFailedPinAttempt(now)
        }
    }

    private fun recordFailedPinAttempt(now: Long) {
        val nextCount = _uiState.value.failedPinAttempts + 1
        val lockMs = integrityManager.computeLockoutDurationMs(nextCount)
        lockoutUntilMs = if (lockMs > 0L) now + lockMs else 0L
        val remSec = if (lockMs > 0L) (lockMs + 999L) / 1000L else 0L
        val msg = if (remSec > 0L) {
            "رمز نادرست است. محدودیت امنیتی به مدت $remSec ثانیه اعمال شد."
        } else {
            "رمز عبور نادرست است (تلاش $nextCount از ۳)."
        }
        _uiState.update {
            it.copy(
                failedPinAttempts = nextCount,
                lockoutRemainingSeconds = remSec,
                pinError = msg
            )
        }
        if (remSec > 0L) startLockoutCountdown()
        viewModelScope.launch {
            dataStore.edit {
                it[KEY_FAILED_PIN] = nextCount
                it[KEY_LOCKOUT_UNTIL] = lockoutUntilMs
            }
        }
    }

    private fun startLockoutCountdown() {
        lockoutTickerJob?.cancel()
        lockoutTickerJob = viewModelScope.launch {
            while (true) {
                val remMs = lockoutUntilMs - System.currentTimeMillis()
                if (remMs <= 0L) {
                    _uiState.update { it.copy(lockoutRemainingSeconds = 0L) }
                    break
                }
                _uiState.update { it.copy(lockoutRemainingSeconds = (remMs + 999L) / 1000L) }
                delay(1000L)
            }
        }
    }

    // Search updates capped at 80 characters
    fun updateLessonSearch(query: String) {
        val capped = query.take(MAX_SEARCH_LENGTH)
        _uiState.update { it.copy(lessonSearchQuery = capped) }
    }

    fun updateDictionarySearch(query: String) {
        val capped = query.take(MAX_SEARCH_LENGTH)
        _uiState.update {
            it.copy(
                dictionaryQuery = capped,
                filteredDictionary = DictionaryData.search(capped)
            )
        }
    }

    fun updateLiterarySearch(query: String) {
        val capped = query.take(MAX_SEARCH_LENGTH)
        _uiState.update {
            it.copy(
                literarySearchQuery = capped,
                filteredFigures = LiteraryHistoryData.search(capped)
            )
        }
    }

    fun updateGrammarSearch(query: String) {
        val capped = query.take(MAX_SEARCH_LENGTH)
        _uiState.update {
            it.copy(
                grammarSearchQuery = capped,
                filteredGrammar = GrammarData.search(capped)
            )
        }
    }

    // Exam Builder configuration & non-mutating quick lesson exam
    fun updateExamBudgetConfig(transform: (ExamBudgetConfig) -> ExamBudgetConfig) {
        _uiState.update { it.copy(budgetConfig = transform(it.budgetConfig)) }
    }

    fun startConfiguredExam() {
        val cfg = _uiState.value.budgetConfig
        launchExamSession(
            title = cfg.mode.titleFa,
            config = cfg
        )
    }

    fun startQuickLessonExam(lessonId: String) {
        val lesson = ParsibanCurriculum.getLessonById(lessonId) ?: return
        // Temporary configuration: never mutates user's saved _uiState.value.budgetConfig
        val tempConfig = ExamBudgetConfig(
            mode = ExamMode.CUSTOM_SELECT,
            selectedLessonIds = setOf(lessonId),
            selectedCategories = QuestionCategory.entries.toSet(),
            totalQuestionCount = 15,
            durationMinutes = 20,
            lessonWeights = mapOf(lessonId to 1.0)
        )
        launchExamSession(
            title = "آزمون تمرینی ${lesson.numberLabel}: ${lesson.title}",
            config = tempConfig
        )
    }

    private fun launchExamSession(title: String, config: ExamBudgetConfig) {
        val questions = QuestionBankRepository.buildExamPaper(config)
        if (questions.isEmpty()) {
            _uiState.update { it.copy(statusBannerMessage = "سوالی با فیلتر فعلی یافت نشد.") }
            return
        }
        val totalSec = (config.durationMinutes.coerceIn(5, 120)) * 60
        _uiState.update {
            it.copy(
                activeExam = ActiveExamSession(
                    title = title,
                    mode = config.mode,
                    questions = questions,
                    currentIndex = 0,
                    selectedAnswers = emptyMap(),
                    remainingSeconds = totalSec,
                    totalSeconds = totalSec,
                    isFinished = false
                )
            )
        }
        startExamTimer()
    }

    private fun startExamTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val session = _uiState.value.activeExam
                if (session == null || session.isFinished) break
                val nextSec = session.remainingSeconds - 1
                if (nextSec <= 0) {
                    finishActiveExam()
                    break
                } else {
                    _uiState.update { state ->
                        state.activeExam?.let { active ->
                            state.copy(activeExam = active.copy(remainingSeconds = nextSec))
                        } ?: state
                    }
                }
            }
        }
    }

    fun selectExamAnswer(questionId: String, optionIndex: Int) {
        _uiState.update { state ->
            val session = state.activeExam ?: return@update state
            if (session.isFinished) return@update state
            val updatedMap = session.selectedAnswers.toMutableMap().apply {
                put(questionId, optionIndex)
            }
            state.copy(activeExam = session.copy(selectedAnswers = updatedMap))
        }
    }

    fun moveExamQuestion(targetIndex: Int) {
        _uiState.update { state ->
            val session = state.activeExam ?: return@update state
            val bounded = targetIndex.coerceIn(0, (session.questions.size - 1).coerceAtLeast(0))
            state.copy(activeExam = session.copy(currentIndex = bounded))
        }
    }

    fun finishActiveExam() {
        timerJob?.cancel()
        val session = _uiState.value.activeExam ?: return
        if (session.isFinished) return

        var correct = 0
        var wrong = 0
        var unanswered = 0
        val byLessonStats = mutableMapOf<String, Pair<Int, Int>>()

        session.questions.forEach { q ->
            val chosen = session.selectedAnswers[q.id]
            val prev = byLessonStats[q.lessonId] ?: (0 to 0)
            if (chosen == null) {
                unanswered++
                byLessonStats[q.lessonId] = prev.first to (prev.second + 1)
            } else if (chosen == q.correctIndex) {
                correct++
                byLessonStats[q.lessonId] = (prev.first + 1) to (prev.second + 1)
            } else {
                wrong++
                byLessonStats[q.lessonId] = prev.first to (prev.second + 1)
            }
        }

        val total = session.questions.size.coerceAtLeast(1)
        val rawScore20 = (correct.toDouble() / total.toDouble()) * 20.0
        val breakdownMap = byLessonStats.mapValues { (_, pair) -> "${pair.first}/${pair.second}" }

        val installId = _uiState.value.installId.ifBlank { UUID.randomUUID().toString() }
        val reportId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val payload = integrityManager.canonicalReportPayload(
            reportId = reportId,
            installId = installId,
            modeId = session.mode.id,
            title = session.title,
            timestampMillis = now,
            totalQuestions = session.questions.size,
            correctCount = correct,
            wrongCount = wrong,
            unansweredCount = unanswered,
            weightedScore20 = rawScore20,
            lessonBreakdownDigest = digestBreakdown(breakdownMap)
        )
        val signature = try {
            integrityManager.signPayload(payload)
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to sign exam report", e)
            ""
        }

        val report = SignedScoreReport(
            reportId = reportId,
            installId = installId,
            modeId = session.mode.id,
            title = session.title,
            timestampMillis = now,
            totalQuestions = session.questions.size,
            correctCount = correct,
            wrongCount = wrong,
            unansweredCount = unanswered,
            weightedScore20 = rawScore20,
            lessonBreakdown = breakdownMap,
            signatureBase64 = signature,
            isTampered = signature.isBlank()
        )

        val updatedReports = listOf(report) + _uiState.value.scoreReports
        _uiState.update {
            it.copy(
                activeExam = session.copy(isFinished = true),
                scoreReports = updatedReports
            )
        }
        persistReports(updatedReports)
    }

    fun exitExamSession() {
        timerJob?.cancel()
        _uiState.update { it.copy(activeExam = null) }
    }

    fun clearScoreHistory() {
        _uiState.update { it.copy(scoreReports = emptyList()) }
        viewModelScope.launch {
            dataStore.edit { it.remove(KEY_REPORTS) }
        }
    }

    fun simulateTamperForDebug() {
        if (!BuildConfig.DEBUG) return
        val current = _uiState.value.scoreReports
        if (current.isEmpty()) return
        val first = current.first()
        val altered = first.copy(
            weightedScore20 = 20.0,
            correctCount = first.totalQuestions
        )
        val verified = verifyReportIntegrity(altered, _uiState.value.installId)
        val updated = listOf(verified) + current.drop(1)
        _uiState.update {
            it.copy(
                scoreReports = updated,
                statusBannerMessage = "شبیه‌ساز دستکاری کارنامه فعال شد: سیستم اصالت، تغییر غیرمجاز را شناسایی کرد."
            )
        }
        persistReports(updated)
    }

    private fun persistReports(reports: List<SignedScoreReport>) {
        viewModelScope.launch {
            val json = runCatching { reportListAdapter.toJson(reports.take(50)) }.getOrNull()
            if (json != null) {
                dataStore.edit { it[KEY_REPORTS] = json }
            }
        }
    }

    // Valid (un-tampered) reports only for analytics & average computation
    fun computeValidAverageScore20(): Double? {
        val valid = _uiState.value.scoreReports.filter { !it.isTampered }
        if (valid.isEmpty()) return null
        return valid.map { it.weightedScore20 }.average()
    }

    // AI Literary Analysis (Standard + High Thinking)
    fun runAiAnalysis(topicLabel: String, promptText: String, useDeepThinking: Boolean) {
        aiJob?.cancel()
        _uiState.update { it.copy(aiLastTopicLabel = topicLabel) }
        aiJob = viewModelScope.launch {
            aiService.streamLiteraryAnalysis(promptText, useDeepThinking).collect { state ->
                _uiState.update { it.copy(aiAnalysisState = state) }
            }
        }
    }

    fun clearAiAnalysis() {
        aiJob?.cancel()
        _uiState.update { it.copy(aiAnalysisState = null, aiLastTopicLabel = "") }
    }

    // Gemini TTS Audio Recitation
    fun speakPersianText(label: String, text: String) {
        ttsJob?.cancel()
        ttsJob = viewModelScope.launch {
            _uiState.update { it.copy(ttsState = TtsUiState.Synthesizing) }
            try {
                _uiState.update { it.copy(ttsState = TtsUiState.Playing(label)) }
                aiService.synthesizeAndPlayRecitation(text)
                _uiState.update { it.copy(ttsState = TtsUiState.Idle) }
            } catch (e: CancellationException) {
                _uiState.update { it.copy(ttsState = TtsUiState.Idle) }
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini TTS failed", e)
                _uiState.update {
                    it.copy(
                        ttsState = TtsUiState.Error(
                            e.localizedMessage ?: "پخش صوتی هوش مصنوعی با خطا مواجه شد."
                        )
                    )
                }
            }
        }
    }

    fun stopRecitation() {
        ttsJob?.cancel()
        aiService.stopRecitation()
        _uiState.update { it.copy(ttsState = TtsUiState.Idle) }
    }

    // Online Poem Search & Completion (Ganjoor API)
    fun fetchOnlinePoem(query: String) {
        onlinePoemJob?.cancel()
        val trimmed = query.trim().take(MAX_SEARCH_LENGTH)
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(onlinePoemState = OnlinePoemUiState.Idle) }
            return
        }
        onlinePoemJob = viewModelScope.launch {
            _uiState.update { it.copy(onlinePoemState = OnlinePoemUiState.Loading) }
            try {
                val results = poemRepo.searchAndFetchPoem(trimmed)
                if (results.isEmpty()) {
                    _uiState.update {
                        it.copy(onlinePoemState = OnlinePoemUiState.Error("مصرع یا شعری با این عبارت در گنجور یافت نشد."))
                    }
                } else {
                    _uiState.update { it.copy(onlinePoemState = OnlinePoemUiState.Success(results)) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Online poem lookup failed", e)
                _uiState.update {
                    it.copy(
                        onlinePoemState = OnlinePoemUiState.Error(
                            e.localizedMessage ?: "خطا در اتصال به شبکه گنجور."
                        )
                    )
                }
            }
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        aiService.stopRecitation()
        timerJob?.cancel()
        aiJob?.cancel()
        ttsJob?.cancel()
        onlinePoemJob?.cancel()
        lockoutTickerJob?.cancel()
    }
}
