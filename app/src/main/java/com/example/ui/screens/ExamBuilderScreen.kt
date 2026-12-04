package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ExamBudgetConfig
import com.example.data.ExamMode
import com.example.data.ParsibanCurriculum
import com.example.data.QuestionBankRepository
import com.example.data.QuestionCategory
import com.example.data.SignedScoreReport
import com.example.ui.components.SectionBannerType
import com.example.ui.components.SectionHeroBanner
import com.example.viewmodel.ActiveExamSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExamBuilderScreen(
    budgetConfig: ExamBudgetConfig,
    activeExam: ActiveExamSession?,
    scoreReports: List<SignedScoreReport>,
    validAverage20: Double?,
    onUpdateConfig: ((ExamBudgetConfig) -> ExamBudgetConfig) -> Unit,
    onStartExam: () -> Unit,
    onSelectAnswer: (String, Int) -> Unit,
    onMoveQuestion: (Int) -> Unit,
    onFinishExam: () -> Unit,
    onExitExam: () -> Unit,
    onClearHistory: () -> Unit
) {
    if (activeExam != null) {
        ActiveExamRunner(
            session = activeExam,
            onSelectAnswer = onSelectAnswer,
            onMoveQuestion = onMoveQuestion,
            onFinishExam = onFinishExam,
            onExitExam = onExitExam
        )
        return
    }

    var showClearDialog by remember { mutableStateOf(false) }
    val categoryCounts = remember { QuestionBankRepository.countByCategory() }
    val allLessons = ParsibanCurriculum.allLessons
    val weightOptions = listOf(0.25, 0.5, 1.0, 1.5, 2.0)

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("پاک‌سازی تاریخچه کارنامه‌ها") },
            text = { Text("آیا مطمئن هستید که می‌خواهید تمامی کارنامه‌های ذخیره‌شده و آمار آزمون‌ها را به‌طور کامل حذف کنید؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearDialog = false
                    },
                    modifier = Modifier.testTag("confirm_clear_history_button")
                ) {
                    Text("بله، حذف شود", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("exam_builder_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeroBanner(
                bannerType = SectionBannerType.EXAM_DESK,
                title = "آزمون‌ساز پیشرفته و کارنامه امن",
                subtitle = "بانک ${QuestionBankRepository.allQuestions.size} سوالی (+۵۰ تست برای هر درس) با بودجه‌بندی امتحانی"
            )
        }

        // Question Bank Overview by Category
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("تنوع موضوعی بانک سوالات (انتخاب فیلتر آزمون):", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuestionCategory.entries.forEach { cat ->
                            val count = categoryCounts[cat] ?: 0
                            val selected = cat in budgetConfig.selectedCategories
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onUpdateConfig { cfg ->
                                        val next = cfg.selectedCategories.toMutableSet()
                                        if (cat in next && next.size > 1) next.remove(cat) else next.add(cat)
                                        cfg.copy(selectedCategories = next)
                                    }
                                },
                                label = { Text("${cat.titleFa} ($count)") }
                            )
                        }
                    }
                }
            }
        }

        // Mode selector
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("۱. انتخاب نوع آزمون و محدوده دروس:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    ExamMode.entries.forEach { mode ->
                        val selected = budgetConfig.mode == mode
                        Surface(
                            onClick = { onUpdateConfig { it.copy(mode = mode) } },
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("exam_mode_${mode.id}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(mode.titleFa, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(mode.descriptionFa, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    if (budgetConfig.mode == ExamMode.CUSTOM_SELECT) {
                        HorizontalDivider()
                        Text("انتخاب درس‌ها و ضریب بودجه‌بندی (۰٫۲۵ تا ۲):", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        allLessons.forEach { lesson ->
                            val checked = lesson.id in budgetConfig.selectedLessonIds
                            val weight = budgetConfig.lessonWeights[lesson.id] ?: 1.0
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onUpdateConfig { cfg ->
                                                val next = cfg.selectedLessonIds.toMutableSet()
                                                if (checked) next.remove(lesson.id) else next.add(lesson.id)
                                                cfg.copy(selectedLessonIds = next)
                                            }
                                        }
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { isChecked ->
                                            onUpdateConfig { cfg ->
                                                val next = cfg.selectedLessonIds.toMutableSet()
                                                if (isChecked) next.add(lesson.id) else next.remove(lesson.id)
                                                cfg.copy(selectedLessonIds = next)
                                            }
                                        }
                                    )
                                    Text("${lesson.numberLabel}: ${lesson.title}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                }
                                if (checked) {
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(start = 36.dp, bottom = 6.dp)
                                    ) {
                                        items(weightOptions) { w ->
                                            FilterChip(
                                                selected = weight == w,
                                                onClick = {
                                                    onUpdateConfig { cfg ->
                                                        val map = cfg.lessonWeights.toMutableMap()
                                                        map[lesson.id] = w
                                                        cfg.copy(lessonWeights = map)
                                                    }
                                                },
                                                label = { Text("${w}x") }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider()
                    Text("تعداد سوالات آزمون: ${budgetConfig.totalQuestionCount} سوال", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = budgetConfig.totalQuestionCount.toFloat(),
                        onValueChange = { v -> onUpdateConfig { it.copy(totalQuestionCount = v.roundToInt()) } },
                        valueRange = 10f..60f,
                        steps = 9
                    )
                    Text("مدت زمان آزمون: ${budgetConfig.durationMinutes} دقیقه", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = budgetConfig.durationMinutes.toFloat(),
                        onValueChange = { v -> onUpdateConfig { it.copy(durationMinutes = v.roundToInt()) } },
                        valueRange = 10f..90f,
                        steps = 7
                    )

                    Button(
                        onClick = onStartExam,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("start_configured_exam_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("شروع شبیه‌سازی آزمون استاندارد")
                    }
                }
            }
        }

        // Signed Score Reports & Integrity Analytics
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("کارنامه‌های امضاشده (Keystore HMAC)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        if (scoreReports.isNotEmpty()) {
                            OutlinedButton(
                                onClick = { showClearDialog = true },
                                modifier = Modifier.testTag("clear_history_button")
                            ) {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("پاک کردن")
                            }
                        }
                    }

                    val avgText = validAverage20?.let {
                        String.format(Locale.US, "%.2f از ۲۰", it)
                    } ?: "هنوز کارنامه معتبری ثبت نشده است"
                    Text(
                        text = "میانگین نمرات معتبر (بدون احتساب موارد دستکاری‌شده): $avgText",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (scoreReports.isEmpty()) {
                        Text(
                            text = "پس از پایان هر آزمون، کارنامه با امضای رمزنگاری‌شده AndroidKeyStore و شناسه نصب اختصاصی در اینجا ذخیره می‌شود.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(scoreReports, key = { it.reportId }) { report ->
            ScoreReportCard(report = report)
        }
    }
}

@Composable
private fun ScoreReportCard(report: SignedScoreReport) {
    val dateStr = remember(report.timestampMillis) {
        SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(report.timestampMillis))
    }
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (report.isTampered) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("score_report_${report.reportId}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(report.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Surface(
                    color = if (report.isTampered) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (report.isTampered) Icons.Rounded.WarningAmber else Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (report.isTampered) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (report.isTampered) "دستکاری‌شده (غیرمعتبر)" else "امضای معتبر",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (report.isTampered) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
            Text("تاریخ: $dateStr", style = MaterialTheme.typography.bodySmall)
            Text(
                text = "نمره: ${String.format(Locale.US, "%.2f", report.weightedScore20)} از ۲۰ | درست: ${report.correctCount} | غلط: ${report.wrongCount} | نزده: ${report.unansweredCount}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            if (report.lessonBreakdown.isNotEmpty()) {
                val summary = report.lessonBreakdown.entries.joinToString(" • ") { (lid, valStr) ->
                    val lbl = ParsibanCurriculum.getLessonById(lid)?.numberLabel ?: lid
                    "$lbl: $valStr"
                }
                Text("تحلیل درس‌به‌درس: $summary", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun ActiveExamRunner(
    session: ActiveExamSession,
    onSelectAnswer: (String, Int) -> Unit,
    onMoveQuestion: (Int) -> Unit,
    onFinishExam: () -> Unit,
    onExitExam: () -> Unit
) {
    val isUrgent = !session.isFinished && session.remainingSeconds <= 60
    val minutes = session.remainingSeconds / 60
    val seconds = session.remainingSeconds % 60
    val timeFormatted = String.format(Locale.US, "%02d:%02d", minutes, seconds)

    if (session.isFinished) {
        val correctCount = session.questions.count { q -> session.selectedAnswers[q.id] == q.correctIndex }
        val score20 = (correctCount.toDouble() / session.questions.size.coerceAtLeast(1)) * 20.0
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("exam_review_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("نتیجه نهایی: ${session.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "نمره تراز‌شده: ${String.format(Locale.US, "%.2f", score20)} از ۲۰ ($correctCount از ${session.questions.size} سوال صحیح)",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Button(onClick = onExitExam, modifier = Modifier.fillMaxWidth()) {
                            Text("بازگشت به پنل آزمون‌ساز و مشاهده کارنامه‌ها")
                        }
                    }
                }
            }

            itemsIndexed(session.questions, key = { _, q -> q.id }) { idx, q ->
                val chosen = session.selectedAnswers[q.id]
                val isCorrect = chosen == q.correctIndex
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "سوال ${idx + 1} (${q.category.titleFa} — ${q.bookletReference})",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                        )
                        Text(q.prompt, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("پاسخ صحیح: ${q.options[q.correctIndex]}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.tertiary)
                        if (chosen != null && !isCorrect) {
                            Text("پاسخ شما: ${q.options[chosen]}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        } else if (chosen == null) {
                            Text("پاسخ شما: نزده", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HorizontalDivider()
                        Text("تحلیل: ${q.explanation}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        return
    }

    val currentQ = session.questions[session.currentIndex]
    val selectedOpt = session.selectedAnswers[currentQ.id]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Timer & Urgency Header
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isUrgent) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isUrgent) Icons.Rounded.WarningAmber else Icons.Rounded.Timer,
                            contentDescription = "زمان باقی‌مانده",
                            tint = if (isUrgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isUrgent) "فوری! $timeFormatted" else timeFormatted,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isUrgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { (session.currentIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "سوال ${session.currentIndex + 1} از ${session.questions.size} • پاسخ‌داده‌شده: ${session.selectedAnswers.size}",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        // Question Navigator Pills
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(session.questions) { idx, q ->
                val answered = q.id in session.selectedAnswers
                val isCurrent = idx == session.currentIndex
                Surface(
                    onClick = { onMoveQuestion(idx) },
                    color = when {
                        isCurrent -> MaterialTheme.colorScheme.primary
                        answered -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "${idx + 1}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Active Question Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = currentQ.category.titleFa,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = currentQ.difficulty.titleFa,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = currentQ.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "مرجع: ${currentQ.bookletReference}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                itemsIndexed(currentQ.options) { optIdx, optText ->
                    val chosen = selectedOpt == optIdx
                    Surface(
                        onClick = { onSelectAnswer(currentQ.id, optIdx) },
                        color = if (chosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exam_option_$optIdx")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${optIdx + 1}) $optText",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            if (chosen) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "انتخاب شده", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        // Bottom Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onMoveQuestion(session.currentIndex - 1) },
                enabled = session.currentIndex > 0,
                modifier = Modifier.weight(1f)
            ) {
                Text("قبلی")
            }
            if (session.currentIndex < session.questions.size - 1) {
                Button(
                    onClick = { onMoveQuestion(session.currentIndex + 1) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("بعدی")
                }
            } else {
                Button(
                    onClick = onFinishExam,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                    modifier = Modifier.weight(1f).testTag("finish_exam_button")
                ) {
                    Text("ثبت نهایی و کارنامه")
                }
            }
            OutlinedButton(onClick = onFinishExam) {
                Text("پایان")
            }
        }
    }
}
