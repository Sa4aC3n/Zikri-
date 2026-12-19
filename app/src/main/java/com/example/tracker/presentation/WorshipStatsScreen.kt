package com.example.tracker.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tracker.domain.AnnualSummaryStats
import com.example.tracker.domain.DailySummaryStats
import com.example.tracker.domain.MonthComparisonPoint
import com.example.tracker.domain.MonthlySummaryStats
import com.example.tracker.domain.TrackerCalendarHelper
import com.example.ui.theme.AccentGold
import com.example.ui.theme.BadgeSahihBg
import com.example.ui.theme.BadgeSahihGreen
import com.example.ui.theme.LocalGlowColor
import com.example.ui.theme.LocalGlowingEnabled
import com.example.ui.theme.spiritualGlowBorder
import kotlin.math.roundToInt

/**
 * Personal, encouraging, non-judgmental statistics dashboard for "محاسبتي اليومية":
 * - Daily tab: completion %, completed / incomplete / unrecorded counts, section breakdown.
 * - Monthly tab: logged days, average daily completion, best day, per-section ratios.
 * - Annual tab: 12-month visual Canvas chart, year selector across recorded years, top category.
 * - Strict privacy for charity monetary totals (hidden by default unless explicitly opted in).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorshipStatsScreen(
    viewModel: DailyTrackerViewModel,
    onBackClick: () -> Unit,
    onOpenMonthInTracker: (year: Int, month: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(1) } // 0: يومي, 1: شهري, 2: سنوي

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "إحصائيات محاسبتي 📊",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "مراجعة شخصية مشجّعة • محلية 100%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("worship_stats_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            modifier = modifier.testTag("worship_stats_screen")
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Tab selector: يومي / شهري / سنوي
                item {
                    val tabs = listOf("يومي", "شهري", "سنوي")
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stats_period_tabs")
                    ) {
                        tabs.forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = selectedTabIndex == idx,
                                onClick = { selectedTabIndex = idx },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                                modifier = Modifier.testTag("stats_tab_$idx")
                            ) {
                                Text(label, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                when (selectedTabIndex) {
                    0 -> {
                        uiState.dailyStats?.let { stats ->
                            item {
                                DailyStatsTabContent(
                                    dayHeaderAr = "${uiState.dayInfo.gregorianDateAr} • ${uiState.dayInfo.hijriDateAr}",
                                    stats = stats,
                                    currencySymbolAr = uiState.settings.currencySymbolAr,
                                    isGlowing = isGlowing,
                                    glowColor = glowColor
                                )
                            }
                        }
                    }

                    1 -> {
                        uiState.monthlyStats?.let { stats ->
                            item {
                                MonthlyStatsTabContent(
                                    stats = stats,
                                    currencySymbolAr = uiState.settings.currencySymbolAr,
                                    isGlowing = isGlowing,
                                    glowColor = glowColor,
                                    onPrevMonth = viewModel::goToPreviousMonth,
                                    onNextMonth = viewModel::goToNextMonth
                                )
                            }
                        }
                    }

                    2 -> {
                        uiState.annualStats?.let { stats ->
                            item {
                                AnnualStatsTabContent(
                                    stats = stats,
                                    availableYears = uiState.availableYears,
                                    isGlowing = isGlowing,
                                    glowColor = glowColor,
                                    onSelectYear = viewModel::selectYear,
                                    onOpenMonth = { month -> onOpenMonthInTracker(stats.year, month) }
                                )
                            }
                        }
                    }
                }

                // Privacy control for charity amounts (strictly hidden by default)
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("charity_privacy_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "إظهار إجمالي الصدقة في إحصائياتي الشخصية",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "مخفي افتراضيًا حفاظًا على خصوصية أعمال الخير ولا يظهر في أي إشعار.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.settings.showCharityAmountInStats,
                                onCheckedChange = viewModel::setShowCharityAmountInStats,
                                modifier = Modifier.testTag("charity_privacy_switch")
                            )
                        }
                    }
                }

                // Encouraging non-judgmental note
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🌿 هذه الإحصائيات وسيلة هادئة للمتابعة والتشجيع الشخصي فقط؛ فالمهام غير المسجلة وصيام النوافل لا تُحتسب نقصًا أبدًا.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(28.dp)) }
            }
        }
    }
}

@Composable
private fun DailyStatsTabContent(
    dayHeaderAr: String,
    stats: DailySummaryStats,
    currencySymbolAr: String,
    isGlowing: Boolean,
    glowColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .spiritualGlowBorder(isGlowing, glowColor, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = dayHeaderAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "نسبة إنجاز اليوم",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${stats.completionPercent.roundToInt()}%",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniStatBox("مكتمل", "${stats.completedCount}", BadgeSahihBg, BadgeSahihGreen, Modifier.weight(1f))
                    MiniStatBox("غير مكتمل", "${stats.incompleteCount}", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                    MiniStatBox("غير مسجل", "${stats.unrecordedCount}", MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
                }

                stats.visibleCharityAmount?.let { amount ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "إجمالي الصدقة المسجلة اليوم: ${formatQuantityNumber(amount)} $currencySymbolAr",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "الإنجاز حسب الأقسام",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                stats.categoryStats.forEach { cs ->
                    SectionProgressBarRow(
                        title = cs.categoryNameAr,
                        detail = if (cs.eligibleDenominatorCount > 0) {
                            "${cs.completedCount} من ${cs.eligibleDenominatorCount}"
                        } else {
                            "${cs.completedCount} اختياري"
                        },
                        percent = cs.completionPercent
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlyStatsTabContent(
    stats: MonthlySummaryStats,
    currencySymbolAr: String,
    isGlowing: Boolean,
    glowColor: Color,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.testTag("monthly_stats_content")
    ) {
        // Month switcher header
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevMonth) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "الشهر السابق")
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${stats.monthNameAr} ${stats.year}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${stats.totalDaysInMonth} يومًا في هذا الشهر",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onNextMonth) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "الشهر التالي")
                }
            }
        }

        // Monthly KPI Grid
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .spiritualGlowBorder(isGlowing, glowColor, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniStatBox(
                        label = "متوسط الإنجاز اليومي",
                        value = "${stats.averageDailyCompletionPercent.roundToInt()}%",
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatBox(
                        label = "إجمالي المهام المكتملة",
                        value = "${stats.totalCompletedTasks}",
                        containerColor = BadgeSahihBg,
                        contentColor = BadgeSahihGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniStatBox(
                        label = "أيام التسجيل",
                        value = "${stats.loggedDaysCount} / ${stats.totalDaysInMonth}",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatBox(
                        label = "أفضل يوم إنجازًا",
                        value = stats.bestDay?.let {
                            "${it.dayOfMonth} ${stats.monthNameAr} (${stats.bestDayCompletionPercent.roundToInt()}%)"
                        } ?: "—",
                        containerColor = AccentGold.copy(alpha = 0.14f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }

                stats.visibleCharityTotalAmount?.let { total ->
                    Text(
                        text = "إجمالي الصدقة المسجلة في ${stats.monthNameAr}: ${formatQuantityNumber(total)} $currencySymbolAr",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Section ratios for the month
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "نسب الإنجاز حسب الأقسام خلال ${stats.monthNameAr}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                stats.categoryStats.forEach { cs ->
                    SectionProgressBarRow(
                        title = cs.categoryNameAr,
                        detail = "${cs.completedCount} إنجاز (${cs.completionPercent.roundToInt()}%)",
                        percent = cs.completionPercent
                    )
                }
            }
        }
    }
}

@Composable
private fun AnnualStatsTabContent(
    stats: AnnualSummaryStats,
    availableYears: List<Int>,
    isGlowing: Boolean,
    glowColor: Color,
    onSelectYear: (Int) -> Unit,
    onOpenMonth: (Int) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.testTag("annual_stats_content")
    ) {
        // Year selector (supports inspecting all recorded previous years)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(availableYears, key = { it }) { yr ->
                FilterChip(
                    selected = yr == stats.year,
                    onClick = { onSelectYear(yr) },
                    label = { Text("$yr", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("annual_year_chip_$yr")
                )
            }
        }

        // Annual Hero Summary
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .spiritualGlowBorder(isGlowing, glowColor, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ملخص عام ${stats.year} الكامل",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniStatBox(
                        label = "إجمالي إنجازات السنة",
                        value = "${stats.totalCompletedTasks}",
                        containerColor = BadgeSahihBg,
                        contentColor = BadgeSahihGreen,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatBox(
                        label = "متوسط الإنجاز الشهري",
                        value = "${stats.averageMonthlyCompletionPercent.roundToInt()}%",
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniStatBox(
                        label = "أيام التسجيل بالسنة",
                        value = "${stats.totalLoggedDays} يوم",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatBox(
                        label = "الأشهر النشطة",
                        value = "${stats.activeMonthsCount} / 12",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }

                stats.topCategory?.let { top ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AccentGold.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = AccentGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "القسم الأكثر تسجيلًا للإنجاز: ${top.categoryNameAr} (${top.completedCount} إنجاز)",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Procedural 12-Month Bar Chart (Compose Canvas)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("annual_bar_chart_card")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "تطور الإنجاز خلال أشهر ${stats.year}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(14.dp))
                AnnualBarChart(
                    points = stats.monthlyBreakdown,
                    barColor = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }

        // Month-by-Month Comparison List
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "مقارنة الأشهر (اضغط على أي شهر لعرض جدوله)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                stats.monthlyBreakdown.forEach { m ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (m.loggedDaysCount > 0) {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        } else {
                            Color.Transparent
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenMonth(m.month) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = m.monthNameAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (m.loggedDaysCount > 0) {
                                        "${m.loggedDaysCount} يوم مسجّل • ${m.totalCompletedTasks} إنجاز"
                                    } else {
                                        "لا توجد سجلات بعد"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${m.averageDailyCompletionPercent.roundToInt()}%",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (m.loggedDaysCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnnualBarChart(
    points: List<MonthComparisonPoint>,
    barColor: Color,
    trackColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val count = points.size.coerceAtLeast(1)
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.52f).coerceAtLeast(8f)
            val maxHeight = size.height - 8f

            points.forEachIndexed { idx, point ->
                val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                // Background track bar
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 4f),
                    size = Size(barWidth, maxHeight),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Filled progress bar
                val ratio = (point.averageDailyCompletionPercent / 100f).coerceIn(0f, 1f)
                val fillH = (maxHeight * ratio).coerceAtLeast(if (point.loggedDaysCount > 0) 8f else 0f)
                if (fillH > 0f) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, 4f + (maxHeight - fillH)),
                        size = Size(barWidth, fillH),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { point ->
                Text(
                    text = "${point.month}",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SectionProgressBarRow(
    title: String,
    detail: String,
    percent: Float
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (percent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun MiniStatBox(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
