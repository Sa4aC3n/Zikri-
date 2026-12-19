package com.example.fasting.presentation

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fasting.domain.FastingCalendarDay
import com.example.fasting.domain.FastingSettings
import com.example.fasting.domain.HijriMonthYear
import com.example.prayer.domain.ArabicPrayerFormatter
import com.example.prayer.domain.PrayerSoundMode
import com.example.tracker.reminders.TrackerReminderScheduler
import com.example.ui.theme.AccentGold
import com.example.ui.theme.BadgeSahihBg
import com.example.ui.theme.BadgeSahihGreen
import java.time.DayOfWeek

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FastingCalendarScreen(
    viewModel: FastingCalendarViewModel,
    onBackClick: () -> Unit,
    onPreviewHadithClick: (contentId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showEveningTimeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.statusMessageAr) {
        uiState.statusMessageAr?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "الصيام والسنن والتقويم الهجري 🌙",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "الاثنين والخميس والأيام البيض • يعمل دون إنترنت",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("fasting_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = viewModel::goToCurrentHijriMonth,
                            modifier = Modifier.testTag("fasting_today_button")
                        ) {
                            Icon(Icons.Default.Today, contentDescription = "الشهر الحالي", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            modifier = modifier.testTag("fasting_calendar_screen")
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
                    .testTag("fasting_calendar_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Interactive Hijri Calendar Card
                item {
                    HijriFastingCalendarCard(
                        displayedMonth = uiState.displayedMonth,
                        days = uiState.monthDays,
                        onPrevMonth = viewModel::goToPreviousHijriMonth,
                        onNextMonth = viewModel::goToNextHijriMonth
                    )
                }

                // 1.5. Compact Hijri Sight Offset Card (-2 .. +2)
                item {
                    HijriOffsetCard(
                        hijriDayOffset = uiState.settings.hijriDayOffset,
                        onChangeOffset = viewModel::setHijriDayOffset
                    )
                }

                // 2. Upcoming Recommended Fasting Days
                item {
                    UpcomingFastingDaysCard(upcomingDays = uiState.upcomingDays)
                }

                // 3. Fasting Reminders Customization Card
                item {
                    FastingRemindersConfigCard(
                        settings = uiState.settings,
                        onToggleMonThu = viewModel::setMondayThursdayEnabled,
                        onToggleMonday = viewModel::setMondayEveningEnabled,
                        onToggleThursday = viewModel::setThursdayEveningEnabled,
                        onToggleWhiteDays = viewModel::setWhiteDaysEnabled,
                        onToggleDay12 = viewModel::setWhiteDaysDay12EveningEnabled,
                        onToggleEachWhiteEve = viewModel::setWhiteDaysEachEveEnabled,
                        onToggleFajrReminder = viewModel::setFajrDayReminderEnabled,
                        onPickEveningTime = { showEveningTimeDialog = true },
                        onSelectSoundMode = viewModel::setSoundMode,
                        onToggleVibrate = viewModel::setVibrate
                    )
                }

                // 4. Verified Fasting Hadiths Quick Preview
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fasting_hadiths_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "أحاديث صحيحة في فضل الصيام",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = { onPreviewHadithClick("fasting_monday_muslim_1162") }) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("فضل صيام يوم الاثنين — صحيح مسلم (1162)", fontSize = 12.sp)
                            }
                            TextButton(onClick = { onPreviewHadithClick("fasting_white_days_bukhari_1979") }) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("صيام ثلاثة أيام من كل شهر — متفق عليه", fontSize = 12.sp)
                            }
                            TextButton(onClick = { onPreviewHadithClick("fasting_virtue_bukhari_2840") }) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("فضل صيام يوم في سبيل الله — متفق عليه", fontSize = 12.sp)
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }

        if (showEveningTimeDialog) {
            val parsed = TrackerReminderScheduler.parseTimeHHmm(uiState.settings.eveningReminderTimeHHmm)
            FastingEveningTimeDialog(
                initialHour = parsed.hour,
                initialMinute = parsed.minute,
                onDismiss = { showEveningTimeDialog = false },
                onConfirm = { h, m ->
                    viewModel.setEveningReminderTime(h, m)
                    showEveningTimeDialog = false
                }
            )
        }
    }
}

@Composable
private fun HijriFastingCalendarCard(
    displayedMonth: HijriMonthYear,
    days: List<FastingCalendarDay>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val weekHeaders = listOf("أحد", "اثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة", "سبت")
    val leadingBlanks = days.firstOrNull()?.let { first ->
        when (first.gregorianDate.dayOfWeek) {
            DayOfWeek.SUNDAY -> 0
            DayOfWeek.MONDAY -> 1
            DayOfWeek.TUESDAY -> 2
            DayOfWeek.WEDNESDAY -> 3
            DayOfWeek.THURSDAY -> 4
            DayOfWeek.FRIDAY -> 5
            DayOfWeek.SATURDAY -> 6
        }
    } ?: 0

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fasting_hijri_calendar_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Month Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrevMonth,
                    modifier = Modifier.testTag("fasting_prev_month")
                ) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "الشهر الهجري السابق")
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${displayedMonth.monthNameAr} ${displayedMonth.hijriYear} هـ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("fasting_month_title")
                    )
                    Text(
                        text = "${days.size} يومًا هجريًا",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onNextMonth,
                    modifier = Modifier.testTag("fasting_next_month")
                ) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "الشهر الهجري التالي")
                }
            }

            // Weekday Header Row
            Row(modifier = Modifier.fillMaxWidth()) {
                weekHeaders.forEach { header ->
                    Text(
                        text = header,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Calendar Cells (6 rows max, 7 columns)
            val totalCells = leadingBlanks + days.size
            val rowsCount = (totalCells + 6) / 7
            for (r in 0 until rowsCount) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    for (c in 0 until 7) {
                        val cellIdx = r * 7 + c
                        val dayIdx = cellIdx - leadingBlanks
                        if (dayIdx !in days.indices) {
                            Spacer(modifier = Modifier.weight(1f).height(44.dp))
                        } else {
                            val day = days[dayIdx]
                            val bg = when {
                                day.hasOverlapMondayOrThursdayWithWhiteDay -> AccentGold.copy(alpha = 0.28f)
                                day.isWhiteDay -> AccentGold.copy(alpha = 0.16f)
                                day.isRecommendedVoluntaryFastingDay -> BadgeSahihBg
                                day.isRamadan -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                day.isForbiddenFastingDay -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                                else -> Color.Transparent
                            }
                            val borderColor = when {
                                day.isToday -> MaterialTheme.colorScheme.primary
                                day.hasOverlapMondayOrThursdayWithWhiteDay -> AccentGold
                                else -> Color.Transparent
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = bg,
                                border = if (borderColor != Color.Transparent) BorderStroke(1.5.dp, borderColor) else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("hijri_day_${day.hijriDay}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(2.dp)
                                ) {
                                    Text(
                                        text = "${day.hijriDay}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (day.isToday || day.isWhiteDay) FontWeight.Bold else FontWeight.Medium,
                                        color = when {
                                            day.isToday -> MaterialTheme.colorScheme.primary
                                            day.isWhiteDay -> AccentGold
                                            day.isRecommendedVoluntaryFastingDay -> BadgeSahihGreen
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    Text(
                                        text = "${day.gregorianDate.dayOfMonth}/${day.gregorianDate.monthValue}",
                                        fontSize = 8.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Compact Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(color = AccentGold, label = "الأيام البيض (13-15)")
                LegendDot(color = BadgeSahihGreen, label = "الاثنين والخميس")
                LegendDot(color = MaterialTheme.colorScheme.primary, label = "اليوم")
            }
        }
    }
}

@Composable
private fun HijriOffsetCard(
    hijriDayOffset: Int,
    onChangeOffset: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fasting_hijri_offset_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "تصحيح التاريخ الهجري (الرؤية)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(-2, -1, 0, 1, 2).forEach { off ->
                    val selected = hijriDayOffset == off
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clickable { onChangeOffset(off) }
                            .testTag("fasting_hijri_offset_$off")
                    ) {
                        Text(
                            text = if (off > 0) "+$off" else "$off",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
    }
}

@Composable
private fun UpcomingFastingDaysCard(upcomingDays: List<FastingCalendarDay>) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fasting_upcoming_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.NightsStay, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("الأيام القادمة المناسبة لصيام النافلة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }

            upcomingDays.forEachIndexed { idx, day ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${day.dayOfWeekAr} • ${day.hijriDay} ${day.hijriMonthNameAr} ${day.hijriYear} هـ",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = ArabicPrayerFormatter.formatGregorianDateAr(day.gregorianDate),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (day.hasOverlapMondayOrThursdayWithWhiteDay) AccentGold.copy(alpha = 0.2f) else BadgeSahihBg
                    ) {
                        Text(
                            text = day.occasionSummaryAr,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (day.hasOverlapMondayOrThursdayWithWhiteDay) AccentGold else BadgeSahihGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                if (idx < upcomingDays.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FastingRemindersConfigCard(
    settings: FastingSettings,
    onToggleMonThu: (Boolean) -> Unit,
    onToggleMonday: (Boolean) -> Unit,
    onToggleThursday: (Boolean) -> Unit,
    onToggleWhiteDays: (Boolean) -> Unit,
    onToggleDay12: (Boolean) -> Unit,
    onToggleEachWhiteEve: (Boolean) -> Unit,
    onToggleFajrReminder: (Boolean) -> Unit,
    onPickEveningTime: () -> Unit,
    onSelectSoundMode: (PrayerSoundMode) -> Unit,
    onToggleVibrate: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fasting_reminders_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "تذكيرات صيام النوافل (اختيارية)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "صياغة تذكيرية لطيفة غير إلزامية (النية محلها القلب). عند تزامن الاثنين أو الخميس مع الأيام البيض يُرسل إشعار واحد مدمج دون تكرار.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }

            // Monday & Thursday
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("صيام الاثنين والخميس", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Text("تذكير مساء الأحد والأربعاء", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = settings.mondayThursdayEnabled,
                    onCheckedChange = onToggleMonThu,
                    modifier = Modifier.testTag("fasting_mon_thu_switch")
                )
            }

            if (settings.mondayThursdayEnabled) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = settings.mondayEveningEnabled, onCheckedChange = onToggleMonday)
                    Text("مساء الأحد لصيام الاثنين", style = MaterialTheme.typography.bodySmall)
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = settings.thursdayEveningEnabled, onCheckedChange = onToggleThursday)
                    Text("مساء الأربعاء لصيام الخميس", style = MaterialTheme.typography.bodySmall)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

            // White Days
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("الأيام البيض (13 و14 و15 هجري)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Text("إشعار مساء اليوم 12 أو قبل كل يوم منها", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = settings.whiteDaysEnabled,
                    onCheckedChange = onToggleWhiteDays,
                    modifier = Modifier.testTag("fasting_white_days_switch")
                )
            }

            if (settings.whiteDaysEnabled) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = settings.whiteDaysDay12EveningEnabled, onCheckedChange = onToggleDay12)
                    Text("تذكير مساء اليوم 12 لبداية الأيام البيض", style = MaterialTheme.typography.bodySmall)
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = settings.whiteDaysEachEveEnabled, onCheckedChange = onToggleEachWhiteEve)
                    Text("تذكير اختياري مساء قبل كل يوم من الأيام البيض", style = MaterialTheme.typography.bodySmall)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

            // Optional Fajr Reminder
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("تذكير فجر يوم الصيام (السحور)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Text("قبل الفجر بـ 30 دقيقة وفق مواقيت مدينتك", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = settings.fajrDayReminderEnabled,
                    onCheckedChange = onToggleFajrReminder,
                    modifier = Modifier.testTag("fasting_fajr_switch")
                )
            }

            // Evening Time Picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("وقت التذكير المسائي", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BadgeSahihBg,
                    modifier = Modifier.clickable { onPickEveningTime() }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = BadgeSahihGreen, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = TrackerReminderScheduler.formatTimeArabic12h(settings.eveningReminderTimeHHmm),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = BadgeSahihGreen
                        )
                    }
                }
            }

            // Sound & Vibrate
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PrayerSoundMode.entries.forEach { mode ->
                    FilterChip(
                        selected = settings.soundMode == mode,
                        onClick = { onSelectSoundMode(mode) },
                        label = { Text(mode.titleAr, fontSize = 11.sp) }
                    )
                }
            }
            if (settings.soundMode != PrayerSoundMode.SILENT) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("الاهتزاز", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = settings.vibrate, onCheckedChange = onToggleVibrate)
                }
            }
        }
    }
}

@Composable
private fun FastingEveningTimeDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    var hour by remember { mutableIntStateOf(initialHour) }
    var minute by remember { mutableIntStateOf(initialMinute) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("وقت التذكير المسائي للصيام", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = TrackerReminderScheduler.formatTimeArabic12h(
                        TrackerReminderScheduler.formatTimeHHmm(hour, minute)
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("الساعة", style = MaterialTheme.typography.labelSmall)
                        IconButton(onClick = { hour = (hour + 1) % 24 }) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "زيادة الساعة")
                        }
                        Text(String.format(java.util.Locale.US, "%02d", hour), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { hour = (hour + 23) % 24 }) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "إنقاص الساعة")
                        }
                    }
                    Text(":", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("الدقيقة", style = MaterialTheme.typography.labelSmall)
                        IconButton(onClick = { minute = (minute + 5) % 60 }) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "زيادة الدقائق")
                        }
                        Text(String.format(java.util.Locale.US, "%02d", minute), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { minute = (minute + 55) % 60 }) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "إنقاص الدقائق")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(hour, minute) }) { Text("حفظ") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
