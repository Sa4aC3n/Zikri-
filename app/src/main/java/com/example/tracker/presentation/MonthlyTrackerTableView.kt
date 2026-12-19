package com.example.tracker.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tracker.domain.DailyTrackerEntry
import com.example.tracker.domain.DayCalendarInfo
import com.example.tracker.domain.EntryStatus
import com.example.tracker.domain.PrayerAttendanceChoice
import com.example.tracker.domain.TrackerCalendarHelper
import com.example.tracker.domain.TrackerCategory
import com.example.tracker.domain.TrackerInputType
import com.example.tracker.domain.TrackerTask
import com.example.ui.theme.AccentGold
import com.example.ui.theme.BadgeSahihBg
import com.example.ui.theme.BadgeSahihGreen
import java.time.LocalDate

private val DAY_COLUMN_WIDTH = 78.dp
private val CELL_WIDTH = 56.dp
private val ROW_HEIGHT = 44.dp

/**
 * Responsive Monthly Matrix Table inspired by "جدول يومي في رمضان":
 * - Sticky RTL day column on the right with actual month days (28/29/30/31) & calm Friday tint.
 * - Horizontally scrollable color-banded category headers & task columns.
 * - Category filter chips above the matrix for crystal-clear mobile readability.
 * - Instant checkbox toggle in place; tapping prayer/quantity/counter cells opens that day's detail.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MonthlyTrackerTableView(
    monthDays: List<DayCalendarInfo>,
    selectedDateString: String,
    todayDateString: String,
    activeCategories: List<TrackerCategory>,
    selectedFilterCategoryId: String?,
    matrixGroups: List<MatrixCategoryGroup>,
    monthEntriesByDateAndTask: Map<String, Map<String, DailyTrackerEntry>>,
    onSelectFilterCategory: (String?) -> Unit,
    onOpenDayDetail: (LocalDate) -> Unit,
    onCellClick: (LocalDate, TrackerTask, DailyTrackerEntry?) -> Unit,
    modifier: Modifier = Modifier,
    topHeaderContent: @Composable () -> Unit = {}
) {
    val horizontalScrollState = rememberScrollState()
    val allColumns = matrixGroups.flatMap { group ->
        group.tasks.map { task -> group.category to task }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("monthly_matrix_view")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("monthly_matrix_rows"),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item(key = "matrix_top_header") {
                topHeaderContent()
            }

            item(key = "matrix_filter_and_hint") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Section filter chips so mobile users never struggle with wide tables
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedFilterCategoryId == null,
                                onClick = { onSelectFilterCategory(null) },
                                label = { Text("الكل", fontSize = 12.sp) },
                                modifier = Modifier.testTag("matrix_filter_all")
                            )
                        }
                        items(activeCategories, key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedFilterCategoryId == cat.id,
                                onClick = {
                                    onSelectFilterCategory(if (selectedFilterCategoryId == cat.id) null else cat.id)
                                },
                                label = { Text(cat.nameAr, fontSize = 12.sp) },
                                modifier = Modifier.testTag("matrix_filter_${cat.id}")
                            )
                        }
                    }

                    // Helper hint
                    Text(
                        text = "مرّر أفقيًا لاستعراض جميع الأقسام • اضغط على اليوم لفتح بطاقة التفاصيل",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }

            // ===== Sticky Table Header (Stays pinned on every screen size while scrolling days!) =====
            stickyHeader(key = "matrix_sticky_header") {
                Surface(
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        ) {
                            // Sticky RTL corner cell ("اليوم")
                            Box(
                                modifier = Modifier
                                    .width(DAY_COLUMN_WIDTH)
                                    .height(68.dp)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                    .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "اليوم",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "(${monthDays.size} يوم)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Scrollable dual-row headers synchronized with every day row
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .horizontalScroll(horizontalScrollState)
                            ) {
                                // Row 1: Color-banded category group headers
                                Row {
                                    matrixGroups.forEach { group ->
                                        val bandColor = parseSectionAccentColor(
                                            group.category.colorHex,
                                            MaterialTheme.colorScheme.primary
                                        )
                                        Box(
                                            modifier = Modifier
                                                .width(CELL_WIDTH * group.tasks.size)
                                                .height(26.dp)
                                                .background(bandColor.copy(alpha = 0.85f))
                                                .border(0.5.dp, Color.White.copy(alpha = 0.35f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = group.category.nameAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            )
                                        }
                                    }
                                }

                                // Row 2: Individual task column labels
                                Row {
                                    allColumns.forEach { (cat, task) ->
                                        val bandColor = parseSectionAccentColor(
                                            cat.colorHex,
                                            MaterialTheme.colorScheme.primary
                                        )
                                        Box(
                                            modifier = Modifier
                                                .width(CELL_WIDTH)
                                                .height(42.dp)
                                                .background(bandColor.copy(alpha = 0.10f))
                                                .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                                .padding(horizontal = 2.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = shortTaskHeaderLabel(task),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 10.sp,
                                                lineHeight = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    }
                }
            }

            // ===== Scrollable Day Rows (Actual 28/29/30/31 Days) =====
            itemsIndexed(monthDays, key = { _, it -> it.dateString }) { idx, dayInfo ->
                val isSelected = dayInfo.dateString == selectedDateString
                val isToday = dayInfo.dateString == todayDateString
                val isLast = idx == monthDays.lastIndex
                val dayEntries = monthEntriesByDateAndTask[dayInfo.dateString].orEmpty()

                val rowBg = when {
                    isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f)
                    dayInfo.isFriday -> AccentGold.copy(alpha = 0.08f)
                    dayInfo.date.dayOfMonth % 2 == 0 -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.surface
                }

                val rowShape = if (isLast) {
                    RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                } else {
                    RoundedCornerShape(0.dp)
                }

                Surface(
                    shape = rowShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .testTag("matrix_row_${dayInfo.dateString}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(ROW_HEIGHT)
                            .background(rowBg)
                    ) {
                        // Sticky right day label cell
                        Box(
                            modifier = Modifier
                                .width(DAY_COLUMN_WIDTH)
                                .height(ROW_HEIGHT)
                                .background(
                                    if (isToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                    else Color.Transparent
                                )
                                .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                .clickable { onOpenDayDetail(dayInfo.date) }
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${dayInfo.date.dayOfMonth} ${dayInfo.dayOfWeekAr.take(6)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected || isToday || dayInfo.isFriday) FontWeight.Bold else FontWeight.Medium,
                                    color = when {
                                        isToday -> MaterialTheme.colorScheme.primary
                                        dayInfo.isFriday -> AccentGold
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 1
                                )
                                Text(
                                    text = "${dayInfo.hijriDay} هـ",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Synchronized horizontal scrollable task status cells
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(horizontalScrollState)
                        ) {
                            allColumns.forEach { (_, task) ->
                                val entry = dayEntries[task.id]
                                val applicable = TrackerCalendarHelper.isTaskApplicableOnDate(task, dayInfo)
                                MatrixTaskCell(
                                    dayInfo = dayInfo,
                                    task = task,
                                    entry = entry,
                                    applicable = applicable,
                                    onClick = { onCellClick(dayInfo.date, task, entry) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatrixTaskCell(
    dayInfo: DayCalendarInfo,
    task: TrackerTask,
    entry: DailyTrackerEntry?,
    applicable: Boolean,
    onClick: () -> Unit
) {
    val status = entry?.status ?: EntryStatus.UNRECORDED
    val cellTag = "matrix_cell_${dayInfo.dateString}_${task.id}"

    Box(
        modifier = Modifier
            .width(CELL_WIDTH)
            .height(ROW_HEIGHT)
            .border(0.4.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
            .then(if (applicable || entry != null) Modifier.clickable { onClick() } else Modifier)
            .testTag(cellTag),
        contentAlignment = Alignment.Center
    ) {
        if (!applicable && entry == null) {
            Text(
                text = "—",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            )
            return@Box
        }

        when (status) {
            EntryStatus.COMPLETED -> {
                when {
                    // Quran or non-private quantity with value -> compact pill (inspired by PDF)
                    task.inputType == TrackerInputType.QUANTITY && !task.isPrivateAmount && (entry?.quantityValue ?: 0.0) > 0.0 -> {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BadgeSahihBg
                        ) {
                            Text(
                                text = formatQuantityNumber(entry!!.quantityValue!!),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BadgeSahihGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                    // Private charity -> check + lock icon (NEVER exposes amount!)
                    task.isPrivateAmount -> {
                        Surface(
                            shape = CircleShape,
                            color = BadgeSahihBg,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "صدقة محفوظة بخصوصية",
                                    tint = BadgeSahihGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                    // Counter with explicit count
                    task.inputType == TrackerInputType.COUNTER && (entry?.countValue ?: 0) > 0 -> {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BadgeSahihBg
                        ) {
                            Text(
                                text = "${entry!!.countValue}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BadgeSahihGreen,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp)
                            )
                        }
                    }
                    // Prayer choice badge
                    task.inputType == TrackerInputType.CHOICE -> {
                        val choice = PrayerAttendanceChoice.fromName(entry?.selectedChoice)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BadgeSahihBg
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = choice?.titleAr ?: "مكتمل",
                                    tint = BadgeSahihGreen,
                                    modifier = Modifier.size(12.dp)
                                )
                                val badge = when (choice) {
                                    PrayerAttendanceChoice.MOSQUE_JAMAAT -> "مسجد"
                                    PrayerAttendanceChoice.HOME_JAMAAT -> "منزل"
                                    PrayerAttendanceChoice.INDIVIDUAL -> "فرد"
                                    else -> ""
                                }
                                if (badge.isNotEmpty()) {
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = badge,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BadgeSahihGreen
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        Surface(
                            shape = CircleShape,
                            color = BadgeSahihBg,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "مكتمل",
                                    tint = BadgeSahihGreen,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            EntryStatus.INCOMPLETE -> {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(22.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "غير مكتمل",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            EntryStatus.UNRECORDED -> {
                Box(
                    modifier = Modifier
                        .size(if (task.inputType == TrackerInputType.QUANTITY) 28.dp else 20.dp)
                        .clip(if (task.inputType == TrackerInputType.QUANTITY) RoundedCornerShape(6.dp) else CircleShape)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            shape = if (task.inputType == TrackerInputType.QUANTITY) RoundedCornerShape(6.dp) else CircleShape
                        )
                )
            }
        }
    }
}

private fun shortTaskHeaderLabel(task: TrackerTask): String {
    return task.titleAr
        .replace("صلاة ", "")
        .replace("أذكار ", "")
        .replace("ورد ", "")
        .replace("صيام ", "")
        .replace("إدخال السرور على مسلم", "إدخال سرور")
        .replace("الاستماع إلى القرآن", "استماع")
        .replace("حفظ آيات جديدة", "حفظ")
        .replace("مراجعة الحفظ", "مراجعة")
        .replace("الصدقة بالمال", "صدقة")
        .replace("الصلاة على النبي ﷺ", "صلاة ع النبي")
}
