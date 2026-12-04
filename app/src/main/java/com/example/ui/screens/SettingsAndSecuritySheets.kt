package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.theme.ParsibanFontId
import com.example.ui.theme.ParsibanThemeId
import com.example.ui.theme.colorSchemeForTheme
import com.example.viewmodel.ParsibanUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsAndSecuritySheet(
    uiState: ParsibanUiState,
    onDismiss: () -> Unit,
    onSelectTheme: (ParsibanThemeId) -> Unit,
    onSelectFont: (ParsibanFontId) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onSetPin: (String) -> Boolean,
    onDisablePin: (String) -> Boolean,
    onLockNow: () -> Unit,
    onSimulateTamper: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pinInput by remember { mutableStateOf("") }
    var disablePinInput by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "تنظیمات ظاهر، فونت و امنیت",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_settings_sheet")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "بستن تنظیمات")
                }
            }

            // 1. Themes (8 themes, Dark Brown default)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("انتخاب تم رنگی (۸ تم اختصاصی)", style = MaterialTheme.typography.titleMedium)
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ParsibanThemeId.entries.forEach { theme ->
                    val scheme = colorSchemeForTheme(theme)
                    val selected = uiState.themeId == theme
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(scheme.surfaceVariant)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else scheme.outline.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectTheme(theme) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("theme_option_${theme.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(scheme.background)
                                .border(2.dp, scheme.primary, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = theme.titleFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurface,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                        if (selected) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "انتخاب شده",
                                tint = scheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            // 2. Persian Font Family & Scale
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.FormatSize, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("انتخاب قلم فارسی و اندازه متن", style = MaterialTheme.typography.titleMedium)
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ParsibanFontId.entries.forEach { font ->
                    FilterChip(
                        selected = uiState.fontId == font,
                        onClick = { onSelectFont(font) },
                        label = { Text(font.titleFa, fontFamily = font.fontFamily) },
                        modifier = Modifier.testTag("font_option_${font.name.lowercase()}")
                    )
                }
            }

            val percent = (uiState.fontScale * 100f).roundToInt()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("مقیاس اندازه متن: $percent٪", style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { onFontScaleChange(uiState.fontScale - 0.1f) },
                        modifier = Modifier.testTag("font_scale_decrease")
                    ) { Text("کوچک‌تر -") }
                    OutlinedButton(
                        onClick = { onFontScaleChange(1.0f) },
                        modifier = Modifier.testTag("font_scale_reset")
                    ) { Text("پیش‌فرض") }
                    OutlinedButton(
                        onClick = { onFontScaleChange(uiState.fontScale + 0.1f) },
                        modifier = Modifier.testTag("font_scale_increase")
                    ) { Text("بزرگ‌تر +") }
                }
            }
            Slider(
                value = uiState.fontScale,
                onValueChange = onFontScaleChange,
                valueRange = 0.85f..1.45f,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("font_scale_slider")
            )

            HorizontalDivider()

            // 3. Security & PIN Lock + Score Integrity
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("امنیت قفل برنامه و اصالت کارنامه‌ها", style = MaterialTheme.typography.titleMedium)
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (uiState.hasPinConfigured) {
                            "قفل امنیتی فعال است. هنگام رفتن به پس‌زمینه یا قفل دستی، ورود رمز الزامی است."
                        } else {
                            "می‌توانید یک رمز عددی ۴ تا ۸ رقمی برای محافظت از کارنامه‌ها و یادداشت‌ها تنظیم کنید."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )

                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { raw ->
                            if (raw.length <= 8 && raw.all { it.isDigit() }) {
                                pinInput = raw
                                localError = null
                            }
                        },
                        label = { Text(if (uiState.hasPinConfigured) "تغییر رمز عبور (۴ تا ۸ رقم)" else "تنظیم رمز جدید (۴ تا ۸ رقم)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_new_pin_input")
                    )

                    Button(
                        onClick = {
                            if (onSetPin(pinInput)) {
                                pinInput = ""
                                localError = null
                            } else {
                                localError = "رمز باید ۴ تا ۸ رقم عددی باشد."
                            }
                        },
                        enabled = pinInput.length in 4..8,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_save_pin_button")
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (uiState.hasPinConfigured) "ذخیره رمز جدید" else "فعال‌سازی قفل امنیتی")
                    }

                    if (uiState.hasPinConfigured) {
                        OutlinedTextField(
                            value = disablePinInput,
                            onValueChange = { raw ->
                                if (raw.length <= 8 && raw.all { it.isDigit() }) {
                                    disablePinInput = raw
                                    localError = null
                                }
                            },
                            label = { Text("برای غیرفعال‌سازی، رمز فعلی را وارد کنید") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_disable_pin_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val ok = onDisablePin(disablePinInput)
                                    if (ok) {
                                        disablePinInput = ""
                                        localError = null
                                    } else {
                                        localError = uiState.pinError ?: "رمز فعلی نادرست است."
                                    }
                                },
                                enabled = disablePinInput.length >= 4 && uiState.lockoutRemainingSeconds == 0L,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_disable_pin_button")
                            ) {
                                Icon(Icons.Rounded.LockOpen, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("حذف قفل")
                            }

                            Button(
                                onClick = {
                                    onLockNow()
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_lock_now_button")
                            ) {
                                Text("قفل فوری")
                            }
                        }
                    }

                    val err = localError ?: uiState.pinError
                    if (!err.isNullOrBlank()) {
                        Text(
                            text = err,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (BuildConfig.DEBUG) {
                        HorizontalDivider()
                        TextButton(
                            onClick = onSimulateTamper,
                            enabled = uiState.scoreReports.isNotEmpty(),
                            modifier = Modifier.testTag("simulate_tamper_button")
                        ) {
                            Icon(Icons.Rounded.BugReport, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("آزمایش تشخیص دستکاری آخرین کارنامه (فقط Debug)")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
