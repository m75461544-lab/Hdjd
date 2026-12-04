package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.dp
import com.example.ai.AiAnalysisStreamState
import com.example.data.GrammarTopic

@Composable
fun GrammarScreen(
    query: String,
    topics: List<GrammarTopic>,
    aiAnalysisState: AiAnalysisStreamState?,
    aiLastTopicLabel: String,
    onQueryChange: (String) -> Unit,
    onRunDeepAiGrammar: (String, String) -> Unit,
    onClearAiAnalysis: () -> Unit
) {
    var expandedId by remember { mutableStateOf<String?>(topics.firstOrNull()?.id) }

    Column(modifier = Modifier.fillMaxSize()) {
        if (aiAnalysisState != null) {
            AiAnalysisInlineCard(
                topicLabel = aiLastTopicLabel,
                state = aiAnalysisState,
                onClose = onClearAiAnalysis
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("grammar_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "آموزش جامع دستور زبان و قلمرو ادبی",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "شامل تمامی قواعد دستوری، نقش‌های اصلی، ۳ کاربرد «را»، نقش‌های ضمیر، افعال دهگانه، حذف، مجاز، کنایه، سجع، جناس، تشبیه، استعاره، ایهام و شیوه بلاغی مطابق جزوه.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            label = { Text("جستجوی مبحث دستوری یا آرایه (مثلاً: مسند، ایهام، مجاز، واو)") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (query.isNotEmpty()) {
                                    IconButton(onClick = { onQueryChange("") }) {
                                        Icon(Icons.Rounded.Clear, contentDescription = "پاک کردن")
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("grammar_search_input")
                        )
                    }
                }
            }

            items(topics, key = { it.id }) { topic ->
                val isExpanded = expandedId == topic.id
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            expandedId = if (isExpanded) null else topic.id
                        }
                        .testTag("grammar_card_${topic.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${topic.category} • ${topic.bookletPages}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = topic.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (isExpanded) "بستن" else "گشودن"
                            )
                        }

                        Text(
                            text = topic.summaryRule,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        AnimatedVisibility(visible = isExpanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                HorizontalDivider()
                                Text("نکات و قواعد تفصیلی:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                topic.detailedPoints.forEach { pt ->
                                    Text("• $pt", style = MaterialTheme.typography.bodyMedium)
                                }

                                HorizontalDivider()
                                Text("نمونه‌های کاربردی از جزوه:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                topic.examples.forEach { ex ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(ex.text, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                            Text(ex.analysis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }

                                HorizontalDivider()
                                Text("دام‌های امتحانی:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                topic.commonTraps.forEach { trap ->
                                    Text("⚠ $trap", style = MaterialTheme.typography.bodySmall)
                                }

                                Button(
                                    onClick = {
                                        val prompt = "مبحث «${topic.title}» از فارسی دهم (${topic.bookletPages}) را با ۳ مثال سطح پیشرفته و تحلیل دام‌های تستی توضیح بده."
                                        onRunDeepAiGrammar(topic.title, prompt)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Psychology, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("تمرین و تحلیل پیشرفته بیشتر با AI")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
