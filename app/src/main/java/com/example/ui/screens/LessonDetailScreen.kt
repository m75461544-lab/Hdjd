package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiAnalysisStreamState
import com.example.data.LessonUnit
import com.example.data.VerseOrPassageAnalysis
import com.example.ui.components.LessonMotifEmblem
import com.example.util.CramPrintHelper
import com.example.viewmodel.OnlinePoemUiState
import com.example.viewmodel.TtsUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    lesson: LessonUnit,
    aiAnalysisState: AiAnalysisStreamState?,
    aiLastTopicLabel: String,
    ttsState: TtsUiState,
    onlinePoemState: OnlinePoemUiState,
    onBack: () -> Unit,
    onRunAiAnalysis: (String, String, Boolean) -> Unit,
    onClearAiAnalysis: () -> Unit,
    onSpeakText: (String, String) -> Unit,
    onStopRecitation: () -> Unit,
    onFetchOnlinePoem: (String) -> Unit,
    onStartQuickLessonExam: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember(lesson.id) { mutableIntStateOf(0) }
    val selectedPracticeOptions = remember(lesson.id) { mutableStateMapOf<String, Int>() }
    var onlineHemistichQuery by remember(lesson.id) {
        mutableStateOf(
            lesson.versesAndPassages.firstOrNull()?.text?.lineSequence()?.firstOrNull()?.take(36).orEmpty()
        )
    }
    val context = LocalContext.current

    val tabTitles = listOf(
        "معانی لغات و عبارات درس",
        "متن، تحلیل ابیات و دستور",
        "جزوه شب آزمون",
        "تمرین درس"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("${lesson.numberLabel}: ${lesson.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(lesson.authorOrPoet, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("lesson_detail_back")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                tabTitles.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title) },
                        modifier = Modifier.testTag("lesson_tab_$idx")
                    )
                }
            }

            // TTS & AI Stream Floating Bar when active
            if (ttsState !is TtsUiState.Idle) {
                TtsStatusCard(ttsState = ttsState, onStop = onStopRecitation)
            }
            if (aiAnalysisState != null) {
                AiAnalysisInlineCard(
                    topicLabel = aiLastTopicLabel,
                    state = aiAnalysisState,
                    onClose = onClearAiAnalysis
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Lesson Header Artwork Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LessonMotifEmblem(motif = lesson.motif, size = 62.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(lesson.subtitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "منبع: ${lesson.sourceBook} (${lesson.bookletPages})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (lesson.missingLessonNote != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = lesson.missingLessonNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                        }
                    }
                }

                when (selectedTab) {
                    // Tab 0: Pre-Lesson Vocabulary ("معانی لغات و عبارات درس")
                    0 -> {
                        item {
                            Text(
                                text = "معانی لغات و عبارات درس (پیش‌نیاز تسلط بر متن)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        items(lesson.preLessonVocabulary) { vocab ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = vocab.word,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(text = vocab.meaning, style = MaterialTheme.typography.bodyMedium)
                                    if (vocab.note.isNotBlank()) {
                                        Text(
                                            text = "نکته: ${vocab.note}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Tab 1: Text, Verse Location, Syntax, Qalamro, TTS & Online Poem Lookup
                    1 -> {
                        items(lesson.versesAndPassages, key = { it.id }) { vp ->
                            VerseAnalysisCard(
                                vp = vp,
                                onSpeak = { onSpeakText(vp.sourceLocation, vp.text) },
                                onDeepAiAnalyze = {
                                    val prompt = "این بخش از ${vp.sourceLocation} را با تحلیل عمیق دستوری (نهاد، مفعول، متمم، مسند، قید، مضاف‌الیه، نقش‌های را/ضمیر، زمان افعال و حذف) و قلمرو ادبی و فکری بشکاف:\n${vp.text}"
                                    onRunAiAnalysis(vp.sourceLocation, prompt, true)
                                }
                            )
                        }

                        if (lesson.companionTitle != null && lesson.companionContent != null) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = lesson.companionTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                        Text(
                                            text = lesson.companionSource.orEmpty(),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                        Text(
                                            text = lesson.companionContent,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                            }
                        }

                        // Online Poem Lookup / Hemistich Completion via Ganjoor API
                        item {
                            OnlinePoemLookupCard(
                                query = onlineHemistichQuery,
                                onQueryChange = { onlineHemistichQuery = it.take(80) },
                                state = onlinePoemState,
                                onSearch = { onFetchOnlinePoem(onlineHemistichQuery) },
                                onSpeak = { title, text -> onSpeakText(title, text) }
                            )
                        }
                    }

                    // Tab 2: Night-Before-Exam Cram Sheet ("جزوه شب آزمون") + Secure Print
                    2 -> {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "جزوه شب آزمون ${lesson.numberLabel}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Button(
                                    onClick = {
                                        CramPrintHelper.printCramSheet(
                                            context = context,
                                            jobTitle = "${lesson.numberLabel}: ${lesson.title}",
                                            lessonSubtitle = "${lesson.authorOrPoet} — ${lesson.sourceBook} (${lesson.bookletPages})",
                                            sections = listOf(
                                                "نکات مفهومی و پیام‌های کلیدی" to lesson.cramSheet.keyConcepts,
                                                "قلمرو زبانی و دستوری" to lesson.cramSheet.zabaniHighlights,
                                                "قلمرو ادبی و آرایه‌ها" to lesson.cramSheet.adabiHighlights,
                                                "قلمرو فکری" to lesson.cramSheet.fekriHighlights,
                                                "واژگان مهم املایی" to lesson.cramSheet.importantSpellings,
                                                "دام‌های تستی و امتحانی" to lesson.cramSheet.examTraps
                                            )
                                        )
                                    },
                                    modifier = Modifier.testTag("print_cram_sheet_button")
                                ) {
                                    Icon(Icons.Rounded.Print, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("چاپ / PDF")
                                }
                            }
                        }

                        item { CramSectionCard("نکات کلیدی و مفهومی", lesson.cramSheet.keyConcepts) }
                        item { CramSectionCard("قلمرو زبانی و دستور درس", lesson.cramSheet.zabaniHighlights) }
                        item { CramSectionCard("قلمرو ادبی و آرایه‌ها", lesson.cramSheet.adabiHighlights) }
                        item { CramSectionCard("قلمرو فکری", lesson.cramSheet.fekriHighlights) }
                        item { CramSectionCard("واژگان مهم املایی برای مرور", lesson.cramSheet.importantSpellings) }
                        item { CramSectionCard("دام‌های پرتکرار شب امتحان", lesson.cramSheet.examTraps) }
                    }

                    // Tab 3: Lesson Practice Questions (locked after selection!)
                    3 -> {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "آزمون جامع این درس (۱۵ سوال از بانک ۵۰+ سوالی)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "شبیه‌سازی زمان‌دار بدون تغییر تنظیمات آزمون‌ساز اصلی",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = { onStartQuickLessonExam(lesson.id) },
                                        modifier = Modifier.testTag("start_quick_lesson_exam")
                                    ) {
                                        Icon(Icons.Rounded.Quiz, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("شروع")
                                    }
                                }
                            }
                        }

                        items(lesson.practiceItems, key = { it.id }) { item ->
                            val selectedOption = selectedPracticeOptions[item.id]
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = item.prompt,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    item.options.forEachIndexed { optIdx, optText ->
                                        val isSelected = selectedOption == optIdx
                                        val isCorrect = optIdx == item.correctIndex
                                        val containerColor = when {
                                            selectedOption == null -> MaterialTheme.colorScheme.surfaceVariant
                                            isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                                            isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                        }
                                        Surface(
                                            onClick = {
                                                if (selectedOption == null) {
                                                    selectedPracticeOptions[item.id] = optIdx
                                                }
                                            },
                                            enabled = selectedOption == null,
                                            color = containerColor,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("practice_${item.id}_opt_$optIdx")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${optIdx + 1}) $optText",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (selectedOption != null && isCorrect) {
                                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "پاسخ صحیح", tint = MaterialTheme.colorScheme.tertiary)
                                                }
                                            }
                                        }
                                    }
                                    if (selectedOption != null) {
                                        HorizontalDivider()
                                        Text(
                                            text = "پاسخنامه تشریحی: ${item.explanation}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerseAnalysisCard(
    vp: VerseOrPassageAnalysis,
    onSpeak: () -> Unit,
    onDeepAiAnalyze: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = vp.sourceLocation,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Text(
                text = vp.text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider()
            Text("معنای روان: ${vp.literalMeaning}", style = MaterialTheme.typography.bodyMedium)
            Text("نقش‌ها و دستور کامل: ${vp.grammaticalBreakdown}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            Text("قلمرو زبانی: ${vp.qalamroZabani}", style = MaterialTheme.typography.bodySmall)
            Text("قلمرو ادبی: ${vp.qalamroAdabi}", style = MaterialTheme.typography.bodySmall)
            Text("قلمرو فکری: ${vp.qalamroFekri}", style = MaterialTheme.typography.bodySmall)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onSpeak,
                    modifier = Modifier.weight(1f).testTag("tts_verse_${vp.id}")
                ) {
                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("خوانش صوتی")
                }
                Button(
                    onClick = onDeepAiAnalyze,
                    modifier = Modifier.weight(1f).testTag("ai_deep_verse_${vp.id}")
                ) {
                    Icon(Icons.Rounded.Psychology, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تحلیل ژرف AI")
                }
            }
        }
    }
}

@Composable
private fun CramSectionCard(title: String, bullets: List<String>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            bullets.forEach { bullet ->
                Text("• $bullet", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun OnlinePoemLookupCard(
    query: String,
    onQueryChange: (String) -> Unit,
    state: OnlinePoemUiState,
    onSearch: () -> Unit,
    onSpeak: (String, String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "تکمیل ابیات و جستجوی آنلاین شعر (شبکه گنجور)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "هر مصرع یا عبارت ناقص را وارد کنید تا ادامه ابیات و منبع کامل آن از اینترنت دریافت شود.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text("مصرع یا کلیدواژه شعر") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("online_poem_query_input")
            )
            Button(
                onClick = onSearch,
                enabled = query.isNotBlank() && state !is OnlinePoemUiState.Loading,
                modifier = Modifier.fillMaxWidth().testTag("online_poem_search_button")
            ) {
                Text(if (state is OnlinePoemUiState.Loading) "در حال جستجو..." else "دریافت ابیات تکمیلی از اینترنت")
            }
            when (state) {
                is OnlinePoemUiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                is OnlinePoemUiState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                is OnlinePoemUiState.Success -> {
                    state.results.take(2).forEach { res ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(res.fullTitle.ifBlank { res.title }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                val previewCouplets = res.couplets.take(6)
                                if (previewCouplets.isNotEmpty()) {
                                    previewCouplets.forEach { (m1, m2) ->
                                        Text("$m1 / $m2", style = MaterialTheme.typography.bodySmall)
                                    }
                                } else {
                                    Text(res.plainText.take(400), style = MaterialTheme.typography.bodySmall)
                                }
                                OutlinedButton(onClick = { onSpeak(res.title, res.plainText.take(600)) }) {
                                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("شنیدن ابیات یافته شده")
                                }
                            }
                        }
                    }
                }
                OnlinePoemUiState.Idle -> Unit
            }
        }
    }
}

@Composable
fun TtsStatusCard(ttsState: TtsUiState, onStop: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = when (ttsState) {
                    is TtsUiState.Synthesizing -> "در حال تولید صوت با مدل Gemini TTS..."
                    is TtsUiState.Playing -> "در حال پخش: ${ttsState.label}"
                    is TtsUiState.Error -> ttsState.message
                    TtsUiState.Idle -> ""
                },
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onStop) {
                Icon(Icons.Rounded.StopCircle, contentDescription = "توقف پخش صوت")
            }
        }
    }
}

@Composable
fun AiAnalysisInlineCard(
    topicLabel: String,
    state: AiAnalysisStreamState,
    onClose: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تحلیل هوشمند: $topicLabel", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "بستن تحلیل")
                }
            }
            when (state) {
                AiAnalysisStreamState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.height(20.dp).width(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("در حال تفکر و تحلیل ادبی/دستوری...", style = MaterialTheme.typography.bodySmall)
                }
                is AiAnalysisStreamState.Streaming -> Text(state.partialText, style = MaterialTheme.typography.bodySmall)
                is AiAnalysisStreamState.Success -> Text(state.fullText, style = MaterialTheme.typography.bodySmall)
                is AiAnalysisStreamState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
