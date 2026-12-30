package com.example.tracker.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tracker.domain.DailySummaryStats
import com.example.tracker.domain.DayCalendarInfo
import com.example.tracker.domain.DefaultTrackerCatalog
import com.example.tracker.domain.TrackerCalendarHelper
import com.example.tracker.domain.TrackerInputType
import com.example.ui.designsystem.LocalZikriColors
import com.example.ui.designsystem.ZikriAdaptiveContainer
import com.example.ui.designsystem.ZikriProgressIndicator
import com.example.ui.designsystem.ZikriRadius
import com.example.ui.designsystem.ZikriSpacing
import com.example.ui.designsystem.zikriPressScale
import com.example.ui.theme.AccentGold
import com.example.ui.theme.BadgeSahihBg
import com.example.ui.theme.BadgeSahihGreen
import com.example.ui.theme.IslamicArabesqueWatermark
import com.example.ui.theme.LocalGlowColor
import com.example.ui.theme.LocalGlowingEnabled
import com.example.ui.theme.spiritualGlowBorder
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyWorshipTrackerScreen(
    viewModel: DailyTrackerViewModel,
    onBackClick: () -> Unit,
    onOpenStatsClick: () -> Unit = {},
    onOpenManageClick: () -> Unit = {},
    showBackButton: Boolean = true,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current

    var activeQuantityTask by remember { mutableStateOf<TrackerTaskWithEntry?>(null) }
    var activeCounterTask by remember { mutableStateOf<TrackerTaskWithEntry?>(null) }
    var activeNoteTask by remember { mutableStateOf<TrackerTaskWithEntry?>(null) }
    var showMonthYearPicker by remember { mutableStateOf(false) }
    val expandedSections = remember { mutableStateMapOf<String, Boolean>() }

    val dayStripState = rememberLazyListState()
    LaunchedEffect(uiState.selectedDate, uiState.isLoading, uiState.viewMode) {
        if (!uiState.isLoading && uiState.viewMode == TrackerViewMode.DAILY_CARDS) {
            val targetIdx = (uiState.selectedDate.dayOfMonth - 1).coerceAtLeast(0)
            if (targetIdx < uiState.monthDays.size) {
                dayStripState.scrollToItem((targetIdx - 2).coerceAtLeast(0))
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "محاسبتي اليومية",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${uiState.currentMonthNameAr} ${uiState.selectedDate.year} • حفظ تلقائي محلي",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        if (showBackButton) {
                            IconButton(
                                onClick = onBackClick,
                                modifier = Modifier.testTag("tracker_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "رجوع"
                                )
                            }
                        }
                    },
                    actions = {
                        if (uiState.selectedDate != uiState.today) {
                            IconButton(
                                onClick = viewModel::goToToday,
                                modifier = Modifier.testTag("tracker_today_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Today,
                                    contentDescription = "اليوم",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenStatsClick,
                            modifier = Modifier.testTag("tracker_open_stats_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = "الإحصائيات والتقارير",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = onOpenManageClick,
                            modifier = Modifier.testTag("tracker_open_manage_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "تخصيص المهام والتذكيرات",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            modifier = modifier.testTag("daily_worship_tracker_screen")
        ) { paddingValues ->
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (uiState.viewMode == TrackerViewMode.MONTHLY_TABLE) {
                // Single unified LazyColumn with stickyHeader so the table works cleanly on ALL screen sizes
                // (compact phones, landscape, split-screen) with zero nested scrolling friction.
                MonthlyTrackerTableView(
                    monthDays = uiState.monthDays,
                    selectedDateString = uiState.dayInfo.dateString,
                    todayDateString = uiState.today.toString(),
                    activeCategories = uiState.activeCategories,
                    selectedFilterCategoryId = uiState.matrixFilterCategoryId,
                    matrixGroups = uiState.matrixGroups,
                    monthEntriesByDateAndTask = uiState.monthEntriesByDateAndTask,
                    onSelectFilterCategory = viewModel::setMatrixCategoryFilter,
                    onOpenDayDetail = viewModel::openDayDetail,
                    onCellClick = { date, task, entry ->
                        when (task.inputType) {
                            TrackerInputType.CHECKBOX -> {
                                viewModel.toggleCheckbox(task.id, date)
                            }
                            TrackerInputType.QUANTITY -> {
                                viewModel.selectDate(date)
                                activeQuantityTask = TrackerTaskWithEntry(task, entry)
                            }
                            TrackerInputType.COUNTER -> {
                                viewModel.selectDate(date)
                                activeCounterTask = TrackerTaskWithEntry(task, entry)
                            }
                            TrackerInputType.NOTE -> {
                                viewModel.selectDate(date)
                                activeNoteTask = TrackerTaskWithEntry(task, entry)
                            }
                            TrackerInputType.CHOICE -> {
                                viewModel.openDayDetail(date)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(MaterialTheme.colorScheme.background),
                    topHeaderContent = {
                        Column(
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MonthAndDaySelectorCard(
                                monthNameAr = uiState.currentMonthNameAr,
                                year = uiState.selectedDate.year,
                                dayInfo = uiState.dayInfo,
                                monthDays = uiState.monthDays,
                                showDayStrip = false,
                                selectedDateString = uiState.dayInfo.dateString,
                                todayDateString = uiState.today.toString(),
                                loggedDates = uiState.loggedDatesInMonth,
                                listState = dayStripState,
                                onPrevMonth = viewModel::goToPreviousMonth,
                                onNextMonth = viewModel::goToNextMonth,
                                onOpenMonthYearPicker = { showMonthYearPicker = true },
                                onSelectDay = { viewModel.selectDate(it.date) }
                            )

                            SingleChoiceSegmentedButtonRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("tracker_view_mode_switcher")
                            ) {
                                SegmentedButton(
                                    selected = false,
                                    onClick = { viewModel.setViewMode(TrackerViewMode.DAILY_CARDS) },
                                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.ViewAgenda,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("view_mode_daily")
                                ) {
                                    Text("تفاصيل اليوم", fontWeight = FontWeight.Bold)
                                }
                                SegmentedButton(
                                    selected = true,
                                    onClick = { viewModel.setViewMode(TrackerViewMode.MONTHLY_TABLE) },
                                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.GridView,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("view_mode_monthly")
                                ) {
                                    Text("الجدول الشهري", fontWeight = FontWeight.Bold)
                                }
                            }

                            uiState.monthlyStats?.let { mStats ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 7.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "أيام التسجيل: ${mStats.loggedDaysCount}/${mStats.totalDaysInMonth} • الإنجازات: ${mStats.totalCompletedTasks}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "المتوسط ${mStats.averageDailyCompletionPercent.roundToInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(MaterialTheme.colorScheme.background)
                        .testTag("tracker_sections_list"),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Month/Year Bar + View Mode Switcher (Daily Cards vs Monthly Table)
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MonthAndDaySelectorCard(
                                monthNameAr = uiState.currentMonthNameAr,
                                year = uiState.selectedDate.year,
                                dayInfo = uiState.dayInfo,
                                monthDays = uiState.monthDays,
                                showDayStrip = true,
                                selectedDateString = uiState.dayInfo.dateString,
                                todayDateString = uiState.today.toString(),
                                loggedDates = uiState.loggedDatesInMonth,
                                listState = dayStripState,
                                onPrevMonth = viewModel::goToPreviousMonth,
                                onNextMonth = viewModel::goToNextMonth,
                                onOpenMonthYearPicker = { showMonthYearPicker = true },
                                onSelectDay = { viewModel.selectDate(it.date) }
                            )

                            SingleChoiceSegmentedButtonRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("tracker_view_mode_switcher")
                            ) {
                                SegmentedButton(
                                    selected = true,
                                    onClick = { viewModel.setViewMode(TrackerViewMode.DAILY_CARDS) },
                                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.ViewAgenda,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("view_mode_daily")
                                ) {
                                    Text("تفاصيل اليوم", fontWeight = FontWeight.Bold)
                                }
                                SegmentedButton(
                                    selected = false,
                                    onClick = { viewModel.setViewMode(TrackerViewMode.MONTHLY_TABLE) },
                                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.GridView,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("view_mode_monthly")
                                ) {
                                    Text("الجدول الشهري", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // 2. Daily Progress & 3-State Summary Card
                    uiState.dailyStats?.let { stats ->
                        item {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                DailySummaryHeroCard(
                                    stats = stats,
                                    isGlowing = isGlowing,
                                    glowColor = glowColor
                                )
                            }
                        }
                    }

                    // 3. Worship Category Section Cards
                    items(uiState.sections, key = { it.category.id }) { section ->
                        val isExpanded = expandedSections[section.category.id] ?: true
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            WorshipSectionCard(
                                section = section,
                                isExpanded = isExpanded,
                                currencySymbolAr = uiState.settings.currencySymbolAr,
                                isGlowing = isGlowing,
                                glowColor = glowColor,
                                onToggleExpand = {
                                    expandedSections[section.category.id] = !isExpanded
                                },
                                onSelectPrayerChoice = { taskId, choice ->
                                    viewModel.recordPrayerChoice(taskId, choice)
                                },
                                onSelectCustomChoice = { taskId, label ->
                                    viewModel.recordCustomChoice(taskId, label)
                                },
                                onToggleCheckbox = { taskId -> viewModel.toggleCheckbox(taskId) },
                                onIncrementCounter = { taskId, delta ->
                                    viewModel.incrementCounter(taskId, delta)
                                },
                                onOpenCounterSheet = { activeCounterTask = it },
                                onOpenQuantitySheet = { activeQuantityTask = it },
                                onOpenNoteSheet = { activeNoteTask = it }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(28.dp)) }
                }
            }
        }

        // Dialog: Month & Year Picker (supports all 12 months + any previous/future year)
        if (showMonthYearPicker) {
            MonthYearPickerDialog(
                currentYear = uiState.selectedDate.year,
                currentMonth = uiState.selectedDate.monthValue,
                recordedYears = uiState.availableYears,
                onDismiss = { showMonthYearPicker = false },
                onSelect = { yr, mo ->
                    viewModel.selectMonthAndYear(yr, mo)
                    showMonthYearPicker = false
                }
            )
        }

        // Bottom Sheet: Quantity Input (Quran / Charity)
        activeQuantityTask?.let { target ->
            QuantityInputBottomSheet(
                task = target.task,
                initialValue = target.primaryEntry?.quantityValue,
                initialUnit = target.primaryEntry?.quantityUnit,
                defaultCurrencySymbolAr = uiState.settings.currencySymbolAr,
                onDismiss = { activeQuantityTask = null },
                onSave = { value, unit, markCompleted ->
                    viewModel.recordQuantity(
                        taskId = target.task.id,
                        quantityValue = value,
                        quantityUnit = unit,
                        markCompleted = markCompleted
                    )
                }
            )
        }

        // Bottom Sheet: Exact Counter Input
        activeCounterTask?.let { target ->
            CounterInputBottomSheet(
                task = target.task,
                initialCount = target.primaryEntry?.countValue ?: 0,
                onDismiss = { activeCounterTask = null },
                onSave = { count ->
                    viewModel.recordCounter(target.task.id, count)
                }
            )
        }

        // Bottom Sheet: Private Note Input
        activeNoteTask?.let { target ->
            NoteInputBottomSheet(
                task = target.task,
                initialNote = target.primaryEntry?.noteText,
                onDismiss = { activeNoteTask = null },
                onSave = { note ->
                    viewModel.recordNote(
                        taskId = target.task.id,
                        noteText = note,
                        markCompletedIfNonBlank = target.task.inputType == TrackerInputType.NOTE
                    )
                }
            )
        }
    }
}

@Composable
private fun MonthYearPickerDialog(
    currentYear: Int,
    currentMonth: Int,
    recordedYears: List<Int>,
    onDismiss: () -> Unit,
    onSelect: (year: Int, month: Int) -> Unit
) {
    var pickedYear by remember { mutableIntStateOf(currentYear) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { pickedYear -= 1 }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "السنة السابقة")
                }
                Text(
                    text = "عام $pickedYear",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = { pickedYear += 1 }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "السنة التالية")
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (recordedYears.size > 1) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(recordedYears) { yr ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (yr == pickedYear) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.clickable { pickedYear = yr }
                            ) {
                                Text(
                                    text = "$yr",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (yr == pickedYear) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // 4x3 Grid of all 12 Gregorian months
                val months = (1..12).chunked(3)
                months.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { month ->
                            val isSelected = pickedYear == currentYear && month == currentMonth
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSelect(pickedYear, month) }
                            ) {
                                Text(
                                    text = TrackerCalendarHelper.gregorianMonthNameAr(month),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}

@Composable
private fun MonthAndDaySelectorCard(
    monthNameAr: String,
    year: Int,
    dayInfo: DayCalendarInfo,
    monthDays: List<DayCalendarInfo>,
    showDayStrip: Boolean,
    selectedDateString: String,
    todayDateString: String,
    loggedDates: Set<String>,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenMonthYearPicker: () -> Unit,
    onSelectDay: (DayCalendarInfo) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = if (showDayStrip) 14.dp else 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrevMonth,
                    modifier = Modifier.testTag("tracker_prev_month")
                ) {
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "الشهر السابق")
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenMonthYearPicker() }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("month_year_picker_trigger")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$monthNameAr $year ▾",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "${dayInfo.gregorianDateAr} • ${dayInfo.hijriDateAr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }

                IconButton(
                    onClick = onNextMonth,
                    modifier = Modifier.testTag("tracker_next_month")
                ) {
                    Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "الشهر التالي")
                }
            }

            if (showDayStrip) {
                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    state = listState,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(monthDays, key = { it.dateString }) { day ->
                        val isSelected = day.dateString == selectedDateString
                        val isToday = day.dateString == todayDateString
                        val hasLogs = day.dateString in loggedDates

                        val bgColor = when {
                            isSelected -> MaterialTheme.colorScheme.primary
                            day.isFriday -> AccentGold.copy(alpha = 0.12f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        }
                        val borderColor = when {
                            isSelected -> MaterialTheme.colorScheme.primary
                            isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                            day.isFriday -> AccentGold.copy(alpha = 0.45f)
                            else -> Color.Transparent
                        }

                        Surface(
                            shape = RoundedCornerShape(ZikriRadius.md),
                            color = bgColor,
                            border = if (borderColor != Color.Transparent) BorderStroke(1.2.dp, borderColor) else null,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 64.dp)
                                .zikriPressScale(pressedScale = 0.95f)
                                .clickable { onSelectDay(day) }
                                .testTag("day_chip_${day.dateString}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = day.dayOfWeekAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.5.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f)
                                    } else if (day.isFriday) {
                                        AccentGold
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "${day.date.dayOfMonth}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                hasLogs && isSelected -> MaterialTheme.colorScheme.onPrimary
                                                hasLogs -> BadgeSahihGreen
                                                else -> Color.Transparent
                                            }
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DailySummaryHeroCard(
    stats: DailySummaryStats,
    isGlowing: Boolean,
    glowColor: Color
) {
    val percentInt = stats.completionPercent.roundToInt()
    val zikriColors = LocalZikriColors.current
    val shape = RoundedCornerShape(ZikriRadius.lg)

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.outline,
                shape = shape
            )
            .testTag("tracker_daily_summary_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(ZikriSpacing.lg)
        ) {
            IslamicArabesqueWatermark(
                modifier = Modifier
                    .size(100.dp)
                    .align(Alignment.CenterEnd),
                color = MaterialTheme.colorScheme.primary,
                alpha = 0.045f
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ملخص إنجاز اليوم",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "سجلّ شخصي للمتابعة والتشجيع دون أحكام",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(ZikriRadius.md),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = "$percentInt%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                ZikriProgressIndicator(
                    progress = (stats.completionPercent / 100f).coerceIn(0f, 1f),
                    height = 7.dp
                )

                Spacer(modifier = Modifier.height(ZikriSpacing.md))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ZikriSpacing.sm)
                ) {
                    SummaryMetricPill(
                        label = "مكتمل",
                        value = "${stats.completedCount}",
                        containerColor = zikriColors.successContainer,
                        contentColor = zikriColors.success,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricPill(
                        label = "غير مكتمل",
                        value = "${stats.incompleteCount}",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricPill(
                        label = "غير مسجل",
                        value = "${stats.unrecordedCount}",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (stats.categoryStats.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        stats.categoryStats.forEach { catStat ->
                            Surface(
                                shape = RoundedCornerShape(ZikriRadius.sm),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Text(
                                    text = "${catStat.categoryNameAr}: ${catStat.completedCount}/${if (catStat.eligibleDenominatorCount > 0) catStat.eligibleDenominatorCount else catStat.completedCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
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
private fun SummaryMetricPill(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun WorshipSectionCard(
    section: TrackerSectionUiModel,
    isExpanded: Boolean,
    currencySymbolAr: String,
    isGlowing: Boolean,
    glowColor: Color,
    onToggleExpand: () -> Unit,
    onSelectPrayerChoice: (String, com.example.tracker.domain.PrayerAttendanceChoice?) -> Unit,
    onSelectCustomChoice: (String, String?) -> Unit,
    onToggleCheckbox: (String) -> Unit,
    onIncrementCounter: (String, Int) -> Unit,
    onOpenCounterSheet: (TrackerTaskWithEntry) -> Unit,
    onOpenQuantitySheet: (TrackerTaskWithEntry) -> Unit,
    onOpenNoteSheet: (TrackerTaskWithEntry) -> Unit
) {
    val accent = parseSectionAccentColor(section.category.colorHex, MaterialTheme.colorScheme.primary)
    val isFastingSection = section.category.id == DefaultTrackerCatalog.CAT_FASTING

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .spiritualGlowBorder(
                isGlowing = isGlowing && section.completedCount > 0,
                glowColor = accent,
                baseOutline = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(20.dp)
            )
            .testTag("tracker_section_${section.category.id}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accent.copy(alpha = 0.14f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = trackerCategoryIcon(section.category.id, section.category.iconName),
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = section.category.nameAr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isFastingSection) {
                                "اختياري حسب المناسبة • لا يُنقص التقييم"
                            } else {
                                "أُنجز ${section.completedCount} من ${section.totalApplicableCount}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "طي" else "توسيع",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))

                    section.tasks.forEachIndexed { idx, taskItem ->
                        if (taskItem.task.inputType == TrackerInputType.CHOICE) {
                            if (taskItem.task.categoryId == DefaultTrackerCatalog.CAT_PRAYER && taskItem.task.isDefault) {
                                PrayerChoiceTaskRow(
                                    item = taskItem,
                                    onSelectChoice = { choice ->
                                        onSelectPrayerChoice(taskItem.task.id, choice)
                                    },
                                    onOpenNote = { onOpenNoteSheet(taskItem) }
                                )
                            } else {
                                CustomChoiceTaskRow(
                                    item = taskItem,
                                    onSelectChoice = { label ->
                                        onSelectCustomChoice(taskItem.task.id, label)
                                    },
                                    onOpenNote = { onOpenNoteSheet(taskItem) }
                                )
                            }
                        } else {
                            StandardTrackerTaskRow(
                                item = taskItem,
                                currencySymbolAr = currencySymbolAr,
                                onToggleComplete = { onToggleCheckbox(taskItem.task.id) },
                                onIncrementCounter = { delta -> onIncrementCounter(taskItem.task.id, delta) },
                                onOpenCounterSheet = { onOpenCounterSheet(taskItem) },
                                onOpenQuantitySheet = { onOpenQuantitySheet(taskItem) },
                                onOpenNoteSheet = { onOpenNoteSheet(taskItem) }
                            )
                        }

                        if (idx < section.tasks.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                        }
                    }
                }
            }
        }
    }
}
