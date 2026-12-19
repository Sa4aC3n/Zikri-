package com.example.tracker.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tracker.domain.DefaultTrackerCatalog
import com.example.tracker.domain.EntryStatus
import com.example.tracker.domain.PrayerAttendanceChoice
import com.example.tracker.domain.TrackerInputType
import com.example.tracker.domain.TrackerTask
import com.example.ui.theme.AccentGold
import com.example.ui.theme.BadgeSahihBg
import com.example.ui.theme.BadgeSahihGreen

fun trackerIconForName(iconName: String): ImageVector {
    return when (iconName) {
        "mosque" -> Icons.Default.Mosque
        "auto_awesome" -> Icons.Default.AutoAwesome
        "menu_book" -> Icons.AutoMirrored.Filled.MenuBook
        "spa" -> Icons.Default.Spa
        "nights_stay" -> Icons.Default.NightsStay
        "volunteer_activism" -> Icons.Default.VolunteerActivism
        "favorite" -> Icons.Default.Favorite
        "wb_sunny" -> Icons.Default.WbSunny
        "check_circle" -> Icons.Default.CheckCircle
        "edit_note" -> Icons.Default.EditNote
        else -> Icons.Default.Star
    }
}

fun trackerCategoryIcon(categoryId: String, iconName: String): ImageVector {
    return when (categoryId) {
        DefaultTrackerCatalog.CAT_PRAYER -> Icons.Default.Mosque
        DefaultTrackerCatalog.CAT_NAWAFIL -> Icons.Default.AutoAwesome
        DefaultTrackerCatalog.CAT_ADHKAR -> Icons.Default.Spa
        DefaultTrackerCatalog.CAT_QURAN -> Icons.AutoMirrored.Filled.MenuBook
        DefaultTrackerCatalog.CAT_FASTING -> Icons.Default.NightsStay
        DefaultTrackerCatalog.CAT_GOOD_DEEDS -> Icons.Default.VolunteerActivism
        else -> trackerIconForName(iconName)
    }
}

fun parseSectionAccentColor(hex: String, fallback: Color): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}

@Composable
fun PrayerChoiceTaskRow(
    item: TrackerTaskWithEntry,
    onSelectChoice: (PrayerAttendanceChoice?) -> Unit,
    onOpenNote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedChoice = PrayerAttendanceChoice.fromName(item.primaryEntry?.selectedChoice)
    val isCompleted = item.status == EntryStatus.COMPLETED
    val isIncomplete = item.status == EntryStatus.INCOMPLETE

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .testTag("tracker_prayer_${item.task.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = when {
                        isCompleted -> BadgeSahihBg
                        isIncomplete -> MaterialTheme.colorScheme.surfaceVariant
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when {
                                isCompleted -> Icons.Default.Check
                                isIncomplete -> Icons.Default.Close
                                else -> Icons.Default.RadioButtonUnchecked
                            },
                            contentDescription = item.status.titleAr,
                            tint = when {
                                isCompleted -> BadgeSahihGreen
                                isIncomplete -> MaterialTheme.colorScheme.onSurfaceVariant
                                else -> MaterialTheme.colorScheme.outline
                            },
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = item.task.titleAr,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = selectedChoice?.titleAr ?: EntryStatus.UNRECORDED.titleAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCompleted) BadgeSahihGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(
                onClick = onOpenNote,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EditNote,
                    contentDescription = "ملاحظة",
                    tint = if (!item.primaryEntry?.noteText.isNullOrBlank()) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    },
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PrayerAttendanceChoice.entries.forEach { choice ->
                val isSelected = selectedChoice == choice
                val chipBg = when {
                    isSelected && choice.marksCompleted -> MaterialTheme.colorScheme.primary
                    isSelected && !choice.marksCompleted -> MaterialTheme.colorScheme.surfaceVariant
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                }
                val chipTextColor = when {
                    isSelected && choice.marksCompleted -> MaterialTheme.colorScheme.onPrimary
                    isSelected && !choice.marksCompleted -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                val chipBorder = when {
                    isSelected && choice.marksCompleted -> MaterialTheme.colorScheme.primary
                    isSelected -> MaterialTheme.colorScheme.outline
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = chipBg,
                    border = BorderStroke(1.dp, chipBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            // Tapping selected choice again cleanly resets to UNRECORDED
                            onSelectChoice(if (isSelected) null else choice)
                        }
                        .testTag("choice_${item.task.id}_${choice.name}")
                ) {
                    Text(
                        text = choice.shortTitleAr,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = chipTextColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                    )
                }
            }
        }
    }
}

/**
 * Flexible multi-choice row for custom user-created CHOICE tasks.
 * Tapping an active choice toggles it back to UNRECORDED; saves immediately.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomChoiceTaskRow(
    item: TrackerTaskWithEntry,
    onSelectChoice: (String?) -> Unit,
    onOpenNote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedOption = item.primaryEntry?.selectedChoice
    val options = item.task.choiceOptions.ifEmpty { listOf("مكتمل", "جزئي", "لم يتم") }
    val isCompleted = item.status == EntryStatus.COMPLETED
    val isIncomplete = item.status == EntryStatus.INCOMPLETE

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .testTag("tracker_custom_choice_${item.task.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = when {
                        isCompleted -> Icons.Default.CheckCircle
                        isIncomplete -> Icons.Default.Close
                        else -> Icons.Default.RadioButtonUnchecked
                    },
                    contentDescription = item.status.titleAr,
                    tint = when {
                        isCompleted -> BadgeSahihGreen
                        isIncomplete -> MaterialTheme.colorScheme.onSurfaceVariant
                        else -> MaterialTheme.colorScheme.outline
                    },
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = item.task.titleAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            IconButton(
                onClick = onOpenNote,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EditNote,
                    contentDescription = "ملاحظة",
                    tint = if (!item.primaryEntry?.noteText.isNullOrBlank()) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    },
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            options.forEach { option ->
                val isSelected = selectedOption == option
                val isNegative = option.contains("لم يتم") || option.contains("غير مكتمل")
                val bgColor = when {
                    isSelected && !isNegative -> BadgeSahihBg
                    isSelected && isNegative -> MaterialTheme.colorScheme.surfaceVariant
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                }
                val contentColor = when {
                    isSelected && !isNegative -> BadgeSahihGreen
                    isSelected && isNegative -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = bgColor,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected && !isNegative) BadgeSahihGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.clickable {
                        onSelectChoice(if (isSelected) null else option)
                    }
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = contentColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StandardTrackerTaskRow(
    item: TrackerTaskWithEntry,
    currencySymbolAr: String,
    onToggleComplete: () -> Unit,
    onIncrementCounter: (Int) -> Unit,
    onOpenCounterSheet: () -> Unit,
    onOpenQuantitySheet: () -> Unit,
    onOpenNoteSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val task = item.task
    val entry = item.primaryEntry
    val isCompleted = item.status == EntryStatus.COMPLETED
    val count = entry?.countValue ?: 0
    val quantity = entry?.quantityValue
    val unit = entry?.quantityUnit ?: if (task.isPrivateAmount) currencySymbolAr else task.defaultUnitAr

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .testTag("tracker_task_${task.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    when (task.inputType) {
                        TrackerInputType.NOTE -> onOpenNoteSheet()
                        else -> onToggleComplete()
                    }
                },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = item.status.titleAr,
                    tint = if (isCompleted) BadgeSahihGreen else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.titleAr,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val helperText = buildTaskSubtitle(task, entry, isCompleted)
                    if (helperText != null) {
                        Text(
                            text = helperText,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Quantity pill (Quran pages/ayahs/juz OR private charity amount)
                if (task.inputType == TrackerInputType.QUANTITY) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCompleted) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        modifier = Modifier
                            .clickable { onOpenQuantitySheet() }
                            .testTag("quantity_btn_${task.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            if (task.isPrivateAmount) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "مبلغ خاص",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (quantity != null && quantity > 0.0) "مبلغ محفوظ" else "مبلغ اختياري",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            } else {
                                val qtyText = if (quantity != null && quantity > 0.0) {
                                    "${formatQuantityNumber(quantity)} ${unit.orEmpty()}"
                                } else {
                                    "+ مقدار"
                                }
                                Text(
                                    text = qtyText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                // Counter compact stepper / quick open
                if (task.inputType == TrackerInputType.COUNTER) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        ) {
                            IconButton(
                                onClick = { if (count > 0) onIncrementCounter(-1) },
                                enabled = count > 0,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "إنقاص",
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (count > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .clickable { onOpenCounterSheet() }
                                .testTag("counter_value_${task.id}")
                        ) {
                            Text(
                                text = if (count > 0) "$count" else "0",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (count > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        ) {
                            IconButton(
                                onClick = { onIncrementCounter(1) },
                                modifier = Modifier
                                    .size(30.dp)
                                    .testTag("counter_plus_${task.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "زيادة",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                }

                // Note icon button
                IconButton(
                    onClick = onOpenNoteSheet,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = "ملاحظة",
                        tint = if (!entry?.noteText.isNullOrBlank()) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        },
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Quick increment chips for Adhkar counters (e.g. +10, +33, +100)
        if (task.inputType == TrackerInputType.COUNTER && task.categoryId == DefaultTrackerCatalog.CAT_ADHKAR) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.padding(start = 36.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(10, 33, 100).forEach { step ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.clickable { onIncrementCounter(step) }
                    ) {
                        Text(
                            text = "+$step",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun buildTaskSubtitle(
    task: TrackerTask,
    entry: com.example.tracker.domain.DailyTrackerEntry?,
    isCompleted: Boolean
): String? {
    if (!entry?.noteText.isNullOrBlank()) {
        return "📝 ${entry!!.noteText}"
    }
    if (task.inputType == TrackerInputType.COUNTER && (entry?.countValue ?: 0) > 0) {
        val unit = task.defaultUnitAr ?: "مرة"
        val targetSuffix = task.defaultTargetCount?.let { " / $it" }.orEmpty()
        return "${entry!!.countValue}$targetSuffix $unit"
    }
    if (task.isPrivateAmount && isCompleted) {
        return "تم التسجيل • التفاصيل محفوظة بخصوصية 🔒"
    }
    return task.subtitleAr
}

fun formatQuantityNumber(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toInt().toString()
    } else {
        "%.1f".format(java.util.Locale.US, value)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuantityInputBottomSheet(
    task: TrackerTask,
    initialValue: Double?,
    initialUnit: String?,
    defaultCurrencySymbolAr: String,
    onDismiss: () -> Unit,
    onSave: (value: Double?, unit: String, markCompleted: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val units = remember(task, defaultCurrencySymbolAr) {
        when {
            task.isPrivateAmount -> (listOf(defaultCurrencySymbolAr) + task.allowedUnits).distinct()
            task.allowedUnits.isNotEmpty() -> task.allowedUnits
            else -> listOf(task.defaultUnitAr ?: "مخصص")
        }
    }
    var amountText by remember {
        mutableStateOf(initialValue?.let { formatQuantityNumber(it) } ?: "")
    }
    var selectedUnit by remember {
        mutableStateOf(initialUnit ?: units.first())
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = task.titleAr,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (task.isPrivateAmount) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "🔒 يُحفظ المبلغ محليًا بخصوصية تامة ولا يظهر في الشاشات العامة أو الإحصائيات إلا إذا اخترت ذلك.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "تسجيل المقدار اختياري لتشجيعك ومتابعة وردك الشخصي.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    if (input.all { it.isDigit() || it == '.' }) {
                        amountText = input
                    }
                },
                label = {
                    Text(if (task.isPrivateAmount) "المبلغ (اختياري)" else "المقدار (اختياري)")
                },
                suffix = { Text(selectedUnit, fontWeight = FontWeight.Bold) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                units.forEach { unit ->
                    FilterChip(
                        selected = selectedUnit == unit,
                        onClick = { selectedUnit = unit },
                        label = { Text(unit) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("إلغاء")
                }
                Button(
                    onClick = {
                        val parsed = amountText.toDoubleOrNull()
                        onSave(parsed, selectedUnit, true)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("حفظ الإنجاز", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounterInputBottomSheet(
    task: TrackerTask,
    initialCount: Int,
    onDismiss: () -> Unit,
    onSave: (Int?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var countText by remember { mutableStateOf(if (initialCount > 0) initialCount.toString() else "") }
    val unit = task.defaultUnitAr ?: "مرة"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = task.titleAr,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            task.subtitleAr?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = countText,
                onValueChange = { if (it.all { ch -> ch.isDigit() }) countText = it },
                label = { Text("العدد ($unit)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onSave(0)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("تصفير")
                }
                Button(
                    onClick = {
                        val parsed = countText.toIntOrNull() ?: 0
                        onSave(parsed)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("حفظ", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteInputBottomSheet(
    task: TrackerTask,
    initialNote: String?,
    onDismiss: () -> Unit,
    onSave: (String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var noteText by remember { mutableStateOf(initialNote.orEmpty()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = "ملاحظة خاصة — ${task.titleAr}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "ملاحظاتك محفوظة محليًا على جهازك فقط.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                placeholder = { Text("اكتب ملاحظتك أو ما أنجزته اليوم...") },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextButton(
                    onClick = {
                        onSave(null)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("مسح الملاحظة")
                }
                Button(
                    onClick = {
                        onSave(noteText)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("حفظ", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
