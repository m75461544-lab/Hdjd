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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LessonCategory
import com.example.data.LessonUnit
import com.example.data.ParsibanCurriculum
import com.example.data.PersianTextNormalizer
import com.example.data.QuestionBankRepository
import com.example.ui.components.LessonMotifEmblem
import com.example.ui.components.SectionBannerType
import com.example.ui.components.SectionHeroBanner

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonsHubScreen(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onNavigateToGrammar: () -> Unit,
    onNavigateToExam: () -> Unit,
    onNavigateToDictionary: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<LessonCategory?>(null) }

    val lessons = remember(searchQuery, selectedCategory) {
        val norm = PersianTextNormalizer.normalizeForSearch(searchQuery)
        ParsibanCurriculum.allLessons.filter { lesson ->
            val catOk = selectedCategory == null || lesson.category == selectedCategory
            val qOk = norm.isBlank() ||
                PersianTextNormalizer.normalizeForSearch(lesson.title).contains(norm) ||
                PersianTextNormalizer.normalizeForSearch(lesson.numberLabel).contains(norm) ||
                PersianTextNormalizer.normalizeForSearch(lesson.authorOrPoet).contains(norm) ||
                PersianTextNormalizer.normalizeForSearch(lesson.sourceBook).contains(norm)
            catOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("lessons_hub_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeroBanner(
                bannerType = SectionBannerType.HERO_LITERATURE,
                title = "پارسی‌بان — فارسی ۱ پایه دهم",
                subtitle = "جزوه کامل استاد مجتبی زاهدی • ۱۷ درس و بخش، دستور جامع و ${QuestionBankRepository.allQuestions.size} تست تحلیلی"
            )
        }

        // Three main structural pillars + quick tools requested by user
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "بخش‌های اصلی و ابزارهای مطالعاتی",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickPillarCard(
                        title = "آموزش دستور زبان",
                        subtitle = "نقش‌ها، را، ضمیر، سجع و آرایه‌ها",
                        icon = Icons.Rounded.MenuBook,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pillar_grammar_card"),
                        onClick = onNavigateToGrammar
                    )
                    QuickPillarCard(
                        title = "آزمون‌ساز پیشرفته",
                        subtitle = "مستمر، نوبت اول/دوم و کارنامه",
                        icon = Icons.Rounded.Quiz,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pillar_exam_card"),
                        onClick = onNavigateToExam
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickPillarCard(
                        title = "کلمات قابل جستجو",
                        subtitle = "حداقل ۳ معنی + هم‌خانواده",
                        icon = Icons.Rounded.Translate,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pillar_dictionary_card"),
                        onClick = onNavigateToDictionary
                    )
                    QuickPillarCard(
                        title = "تاریخ ادبیات",
                        subtitle = "شناسنامه، لقب و ۳ اثر شاعران",
                        icon = Icons.Rounded.HistoryEdu,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pillar_history_card"),
                        onClick = onNavigateToHistory
                    )
                }
            }
        }

        // Booklet scope notice
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "توضیح ساختار جزوه",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "تمامی دروس، معانی، ابیات و نکات دستوری دقیقاً منطبق با جزوه ۱۶۹ صفحه‌ای فارسی دهم است (دروس ۴ و ۱۵ در جزوه چاپ‌شده وجود ندارند و تمامی دروس موجود به‌طور کامل آورده شده‌اند).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // Search and category chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    label = { Text("جستجو در عنوان درس، شاعر یا کتاب منبع") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "پاک کردن جستجو")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lessons_search_input")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("همه (${ParsibanCurriculum.allLessons.size})") }
                    )
                    LessonCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                selectedCategory = if (selectedCategory == cat) null else cat
                            },
                            label = { Text(cat.titleFa) }
                        )
                    }
                }
            }
        }

        items(lessons, key = { it.id }) { lesson ->
            LessonHubRowCard(
                lesson = lesson,
                onClick = { onOpenLesson(lesson.id) }
            )
        }
    }
}

@Composable
private fun QuickPillarCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LessonHubRowCard(
    lesson: LessonUnit,
    onClick: () -> Unit
) {
    val questionCount = remember(lesson.id) {
        QuestionBankRepository.questionsForLesson(lesson.id).size
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("lesson_card_${lesson.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LessonMotifEmblem(motif = lesson.motif, size = 56.dp)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = lesson.numberLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = lesson.bookletPages,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${lesson.authorOrPoet} • ${lesson.sourceBook}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (lesson.companionTitle != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    AssistChip(
                        onClick = onClick,
                        label = {
                            Text(
                                text = lesson.companionTitle,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.AutoStories,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$questionCount تست",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
