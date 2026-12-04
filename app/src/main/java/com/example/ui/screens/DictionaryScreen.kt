package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiAnalysisStreamState
import com.example.data.DictionaryData
import com.example.data.DictionaryEntry
import com.example.viewmodel.TtsUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DictionaryScreen(
    query: String,
    entries: List<DictionaryEntry>,
    aiAnalysisState: AiAnalysisStreamState?,
    aiLastTopicLabel: String,
    ttsState: TtsUiState,
    onQueryChange: (String) -> Unit,
    onSpeakWord: (String, String) -> Unit,
    onStopRecitation: () -> Unit,
    onAskAiWordFamily: (String) -> Unit,
    onClearAiAnalysis: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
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
            modifier = Modifier
                .fillMaxSize()
                .testTag("dictionary_list"),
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
                            Icon(Icons.Rounded.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "کلمات قابل جستجو (واژه‌نامه تحلیلی کتاب)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "جستجوی هوشمند با پشتیبانی کامل از حذف اعراب و نیم‌فاصله؛ برای هر واژه جایگاه درس، حداقل ۳ معنی دقیق و خانواده هم‌ریشه نمایش داده می‌شود.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            label = { Text("جستجوی کلمه، معنی یا هم‌خانواده (مثلاً: نیم رخ، قوت، حازم)") },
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
                                .testTag("dictionary_search_input")
                        )

                        Text("دسترسی سریع از واژگان پایان و متن کتاب:", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(DictionaryData.entries.take(12), key = { "chip_${it.id}" }) { quick ->
                                AssistChip(
                                    onClick = { onQueryChange(quick.word) },
                                    label = { Text(quick.word) }
                                )
                            }
                        }
                    }
                }
            }

            if (entries.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("این واژه در لیست آفلاین جزوه یافت نشد.", style = MaterialTheme.typography.titleSmall)
                            OutlinedButton(
                                onClick = { onAskAiWordFamily(query) },
                                enabled = query.isNotBlank()
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("واکاوی ریشه و ۳ معنی با هوش مصنوعی")
                            }
                        }
                    }
                }
            } else {
                items(entries, key = { it.id }) { entry ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = entry.word,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(
                                    onClick = {
                                        onSpeakWord(entry.word, "${entry.word}. ${entry.meanings.joinToString(" ")}")
                                    }
                                ) {
                                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = "تلفظ و خوانش ${entry.word}")
                                }
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "جایگاه در جزوه: ${entry.lessonOrigin}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Text("معانی کاربردی و ادبی:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            entry.meanings.forEach { m ->
                                Text(m, style = MaterialTheme.typography.bodyMedium)
                            }

                            HorizontalDivider()
                            Text("هم‌خانواده‌ها (${entry.wordFamilyRootNote}):", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                entry.wordFamily.forEach { fam ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = fam,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "نکته املایی و کاربردی: ${entry.usageAndSpellingNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
