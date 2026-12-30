package com.example.presentation.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.DhikrCategory
import com.example.domain.model.DhikrItem
import com.example.prayer.domain.ArabicPrayerFormatter
import com.example.prayer.presentation.PrayerTimesUiState
import com.example.presentation.components.AuthenticityBadge
import com.example.presentation.components.DhikrCard
import com.example.tracker.presentation.DailyTrackerUiState
import com.example.ui.designsystem.LocalZikriColors
import com.example.ui.designsystem.ZikriAdaptiveContainer
import com.example.ui.designsystem.ZikriEmptyState
import com.example.ui.designsystem.ZikriProgressIndicator
import com.example.ui.designsystem.ZikriRadius
import com.example.ui.designsystem.ZikriSectionHeader
import com.example.ui.designsystem.ZikriSpacing
import com.example.ui.designsystem.rememberZikriLayoutMetrics
import com.example.ui.designsystem.zikriPressScale
import com.example.ui.theme.IslamicArabesqueWatermark
import com.example.ui.theme.LocalGlowColor
import com.example.ui.theme.LocalGlowingEnabled
import com.example.ui.theme.ZikriReadingFontFamily
import com.example.ui.theme.spiritualGlowBorder
import java.time.LocalDate
import java.util.Calendar

data class ContextualWirdInfo(
    val title: String,
    val subtitle: String,
    val categoryId: String,
    val categoryTitle: String,
    val iconEmoji: String,
    val timeBadge: String
)

fun getCurrentContextualWird(): ContextualWirdInfo {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 4..11 -> ContextualWirdInfo(
            title = "ورد الصباح المبارك",
            subtitle = "«أصبحنا وأصبح الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له»",
            categoryId = "morning",
            categoryTitle = "أذكار الصباح",
            iconEmoji = "🌅",
            timeBadge = "الوقت الأنسب الآن"
        )
        in 12..15 -> ContextualWirdInfo(
            title = "أذكار ما بعد الصلوات",
            subtitle = "«أستغفر الله، أستغفر الله، أستغفر الله، اللهم أنت السلام ومنك السلام»",
            categoryId = "after_prayer",
            categoryTitle = "أذكار بعد الصلاة",
            iconEmoji = "🕌",
            timeBadge = "الوقت الأنسب الآن"
        )
        in 16..21 -> ContextualWirdInfo(
            title = "ورد المساء المبارك",
            subtitle = "«أمسينا وأمسى الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له»",
            categoryId = "evening",
            categoryTitle = "أذكار المساء",
            iconEmoji = "🌇",
            timeBadge = "الوقت الأنسب الآن"
        )
        else -> ContextualWirdInfo(
            title = "أذكار النوم والسكينة",
            subtitle = "«باسمك ربي وضعت جنبي وبك أرفعه، إن أمسكت نفسي فارحمها»",
            categoryId = "sleep",
            categoryTitle = "أذكار النوم",
            iconEmoji = "🌙",
            timeBadge = "الوقت الأنسب الآن"
        )
    }
}

private fun contextualWirdVector(categoryId: String): ImageVector = when (categoryId) {
    "morning" -> Icons.Default.WbSunny
    "after_prayer" -> Icons.Default.AccessTime
    "evening" -> Icons.Default.WbTwilight
    else -> Icons.Default.NightsStay
}

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onCategoryClick: (String, String) -> Unit,
    onDhikrClick: (Long) -> Unit,
    onOpenSebhaClick: () -> Unit = {},
    prayerUiState: PrayerTimesUiState? = null,
    onOpenPrayerClick: () -> Unit = {},
    trackerUiState: DailyTrackerUiState? = null,
    onOpenTrackerClick: () -> Unit = {},
    onOpenFastingClick: () -> Unit = {},
    onOpenLibraryClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userStats by viewModel.userStats.collectAsStateWithLifecycle()
    val fontScale by viewModel.fontSizeScale.collectAsStateWithLifecycle()
    val layoutMetrics = rememberZikriLayoutMetrics()
    val hPad = layoutMetrics.horizontalPadding

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ZikriAdaptiveContainer(
            metrics = layoutMetrics,
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .testTag("home_screen"),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                // 1. Editorial Sanctuary Header (Brand + Hijri/Gregorian Date + Muted Gold Streak + Quick Access)
                item {
                    HomeHeaderSection(
                        streakDays = userStats.streakDays,
                        totalRecitations = userStats.totalRecitations,
                        horizontalPadding = hPad,
                        onOpenPrayerClick = onOpenPrayerClick,
                        onOpenTrackerClick = onOpenTrackerClick,
                        onOpenSebhaClick = onOpenSebhaClick,
                        onOpenFastingClick = onOpenFastingClick,
                        onOpenLibraryClick = onOpenLibraryClick
                    )
                }

                // 2. Clean Search Field
                item {
                    HomeSearchBar(
                        query = uiState.searchQuery,
                        onQueryChanged = viewModel::onSearchQueryChanged,
                        modifier = Modifier.padding(horizontal = hPad, vertical = ZikriSpacing.sm)
                    )
                }

                if (uiState.isSearching) {
                    if (uiState.searchResults.isEmpty()) {
                        item {
                            ZikriEmptyState(
                                icon = Icons.Default.Search,
                                title = "لم يتم العثور على أذكار تطابق البحث",
                                subtitle = "تأكد من كتابة الكلمة بشكل صحيح مثل: السفر، النوم، الصلاة، أو تصفح أقسام الأذكار والأدعية الموثقة"
                            )
                        }
                    } else {
                        item {
                            ZikriSectionHeader(
                                title = "نتائج البحث الموثقة",
                                subtitle = "${uiState.searchResults.size} نتيجة مطابقة",
                                modifier = Modifier.padding(horizontal = hPad, vertical = ZikriSpacing.sm)
                            )
                        }
                        items(uiState.searchResults, key = { it.id }) { item ->
                            Box(modifier = Modifier.padding(horizontal = hPad, vertical = 6.dp)) {
                                DhikrCard(
                                    item = item,
                                    fontSizeMultiplier = fontScale,
                                    onCardClick = { onDhikrClick(item.id) },
                                    onToggleFavorite = { viewModel.toggleFavorite(item) },
                                    onIncrementCounter = { viewModel.incrementCounter(item) }
                                )
                            }
                        }
                    }
                } else {
                    // 3. Signature Asymmetric 2-Up Bento Row (Rich Deep Emerald Prayer Focal Tile + Warm Alabaster Tracker Tile)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = hPad, vertical = ZikriSpacing.sm)
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(ZikriSpacing.md)
                        ) {
                            PrayerTimesHomeCard(
                                prayerUiState = prayerUiState,
                                onClick = onOpenPrayerClick,
                                modifier = Modifier
                                    .weight(1.22f)
                                    .fillMaxHeight()
                            )
                            DailyWorshipTrackerHomeCard(
                                trackerUiState = trackerUiState,
                                onClick = onOpenTrackerClick,
                                modifier = Modifier
                                    .weight(0.78f)
                                    .fillMaxHeight()
                            )
                        }
                    }

                    // 4. Contextual Wird Editorial Card (Amiri reading typography, zero duplicate emojis)
                    item {
                        TimeContextualWirdCard(
                            onStartWird = { catId, catTitle -> onCategoryClick(catId, catTitle) },
                            modifier = Modifier.padding(horizontal = hPad, vertical = 6.dp)
                        )
                    }

                    // 5. Compact Digital Sebha Strip (slim editorial utility bar, no cramped subtitle)
                    item {
                        DigitalSebhaPromoCard(
                            onClick = onOpenSebhaClick,
                            modifier = Modifier.padding(horizontal = hPad, vertical = 6.dp)
                        )
                    }

                    // 6. Manuscript-Style Daily Dhikr Highlight Card (Amiri + vertical Muted Gold bar)
                    uiState.dailyDhikr?.let { dhikr ->
                        item {
                            DailyDhikrHighlightCard(
                                dhikr = dhikr,
                                onStartClick = { onDhikrClick(dhikr.id) },
                                modifier = Modifier.padding(horizontal = hPad, vertical = 6.dp)
                            )
                        }
                    }

                    // 7. Slim Daily Wird Goal Bar
                    item {
                        DailyWirdProgressCard(
                            progress = uiState.dailyGoalProgress,
                            modifier = Modifier.padding(horizontal = hPad, vertical = 6.dp)
                        )
                    }

                    // 8. Categories Section Header
                    item {
                        ZikriSectionHeader(
                            title = "أقسام الأذكار والأدعية",
                            subtitle = "${uiState.categories.size} تصنيفًا موثقًا ومفهرسًا",
                            modifier = Modifier.padding(
                                start = hPad,
                                end = hPad,
                                top = ZikriSpacing.lg,
                                bottom = ZikriSpacing.sm
                            )
                        )
                    }

                    // 9. Adaptive Categories Grid (2 cols compact, 3 medium, 4 expanded)
                    item {
                        val cols = layoutMetrics.categoryColumns
                        Column(modifier = Modifier.padding(horizontal = hPad)) {
                            val chunked = uiState.categories.chunked(cols)
                            chunked.forEach { rowCategories ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp),
                                    horizontalArrangement = Arrangement.spacedBy(ZikriSpacing.md)
                                ) {
                                    rowCategories.forEach { category ->
                                        CategoryCard(
                                            category = category,
                                            onClick = { onCategoryClick(category.id, category.title) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(cols - rowCategories.size) {
                                        Spacer(modifier = Modifier.weight(1f))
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

private data class QuickAccessShortcut(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun HomeHeaderSection(
    streakDays: Int,
    totalRecitations: Int,
    horizontalPadding: androidx.compose.ui.unit.Dp = ZikriSpacing.lg,
    onOpenPrayerClick: () -> Unit = {},
    onOpenTrackerClick: () -> Unit = {},
    onOpenSebhaClick: () -> Unit = {},
    onOpenFastingClick: () -> Unit = {},
    onOpenLibraryClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val hijriDateAr = ArabicPrayerFormatter.formatHijriDateAr(today)
    val gregorianDateAr = ArabicPrayerFormatter.formatGregorianDateAr(today)
    val greetingAr = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 4..11 -> "صباح النور والذكر"
        in 12..16 -> "طاب يومك بذكر الله"
        else -> "مساء السكينة والذكر"
    }
    val zikriColors = LocalZikriColors.current
    val shortcuts = listOf(
        QuickAccessShortcut("prayer", "مواقيت الصلاة", Icons.Default.AccessTime, onOpenPrayerClick),
        QuickAccessShortcut("tracker", "محاسبتي", Icons.Default.CheckCircle, onOpenTrackerClick),
        QuickAccessShortcut("sebha", "السبحة", Icons.Default.AutoAwesome, onOpenSebhaClick),
        QuickAccessShortcut("fasting", "الصيام", Icons.Default.NightsStay, onOpenFastingClick),
        QuickAccessShortcut("library", "المكتبة", Icons.AutoMirrored.Filled.MenuBook, onOpenLibraryClick)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.065f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .padding(
                start = horizontalPadding,
                end = horizontalPadding,
                top = ZikriSpacing.md,
                bottom = ZikriSpacing.sm
            )
    ) {
        IslamicArabesqueWatermark(
            modifier = Modifier
                .size(120.dp)
                .align(Alignment.TopEnd),
            color = MaterialTheme.colorScheme.primary,
            alpha = 0.045f
        )

        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "شعار تطبيق ذِكري",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(ZikriRadius.md))
                            .border(
                                width = 0.8.dp,
                                color = MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(ZikriRadius.md)
                            )
                    )
                    Spacer(modifier = Modifier.width(ZikriSpacing.md))
                    Column {
                        Text(
                            text = greetingAr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "ذِكري • واحة السكينة والأذكار الموثقة",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(ZikriSpacing.sm))

                // Muted Gold Streak Pill
                Surface(
                    color = zikriColors.accent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(ZikriRadius.pill),
                    border = BorderStroke(0.8.dp, zikriColors.accent.copy(alpha = 0.35f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "سلسلة الذكر",
                            tint = zikriColors.accent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$streakDays يومًا",
                            color = zikriColors.accent,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(ZikriSpacing.md))

            // Hijri & Gregorian Editorial Date Strip
            Surface(
                shape = RoundedCornerShape(ZikriRadius.md),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_date_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ZikriSpacing.md, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$hijriDateAr  •  $gregorianDateAr",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (totalRecitations > 0) {
                        Spacer(modifier = Modifier.width(ZikriSpacing.sm))
                        Surface(
                            shape = RoundedCornerShape(ZikriRadius.pill),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = "$totalRecitations ذكر",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Access Pill Strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(ZikriSpacing.sm),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_quick_access_row")
            ) {
                items(shortcuts, key = { it.id }) { shortcut ->
                    Surface(
                        shape = RoundedCornerShape(ZikriRadius.pill),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 38.dp)
                            .zikriPressScale(pressedScale = 0.96f)
                            .clickable(onClick = shortcut.onClick)
                            .testTag("quick_access_${shortcut.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Icon(
                                imageVector = shortcut.icon,
                                contentDescription = shortcut.label,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = shortcut.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeSearchBar(
    query: String,
    onQueryChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChanged,
        placeholder = {
            Text(
                text = "ابحث في الأذكار، الأدعية، السور أو المصادر...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "بحث",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChanged("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "مسح",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(ZikriRadius.md),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_search_bar")
    )
}

/**
 * Signature Deep Emerald Focal Card for Prayer & Fasting inside the 2-up Asymmetric Bento Row.
 */
@Composable
fun PrayerTimesHomeCard(
    prayerUiState: PrayerTimesUiState?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = prayerUiState?.settings
    val schedule = prayerUiState?.schedule
    val zikriColors = LocalZikriColors.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val heroStart = if (isDark) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary
    val heroEnd = if (isDark) Color(0xFF0C2B23) else MaterialTheme.colorScheme.secondary
    val heroContent = if (isDark) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary
    val shape = RoundedCornerShape(ZikriRadius.lg)

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = heroStart,
            contentColor = heroContent
        ),
        border = if (isDark) BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 136.dp)
            .zikriPressScale()
            .clickable { onClick() }
            .testTag("home_prayer_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(heroStart, heroEnd)
                    )
                )
                .padding(ZikriSpacing.lg)
        ) {
            IslamicArabesqueWatermark(
                modifier = Modifier
                    .size(96.dp)
                    .align(Alignment.BottomEnd),
                color = heroContent,
                alpha = 0.08f
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "الصلاة والصيام",
                            tint = heroContent.copy(alpha = 0.92f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "الصلاة والصيام",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = heroContent,
                            maxLines = 1
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(ZikriRadius.pill),
                        color = heroContent.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = if (settings?.isCitySelected == true && schedule != null) {
                                prayerUiState.countdownText
                            } else {
                                "إعداد"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = heroContent,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(ZikriSpacing.sm))

                if (settings != null && settings.isCitySelected && schedule != null) {
                    val next = schedule.nextPrayerStatus
                    Column {
                        Text(
                            text = "${next.nextPrayer.titleAr} • ${ArabicPrayerFormatter.formatTime12HourAr(next.nextPrayerTime)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = heroContent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = zikriColors.accent,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = settings.cityNameAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = heroContent.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    Column {
                        Text(
                            text = "اختر محافظتك",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = heroContent,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "مواقيت دقيقة دون إنترنت",
                            style = MaterialTheme.typography.labelSmall,
                            color = heroContent.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Companion Warm Alabaster Tile for Daily Worship Tracker inside the 2-up Asymmetric Bento Row.
 */
@Composable
fun DailyWorshipTrackerHomeCard(
    trackerUiState: DailyTrackerUiState?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current
    val stats = trackerUiState?.dailyStats
    val percent = stats?.completionPercent?.toInt() ?: 0
    val completed = stats?.completedCount ?: 0
    val shape = RoundedCornerShape(ZikriRadius.lg)

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 136.dp)
            .zikriPressScale()
            .clickable { onClick() }
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.outline,
                shape = shape
            )
            .testTag("home_tracker_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(ZikriSpacing.md),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "محاسبتي اليومية",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column {
                Text(
                    text = "محاسبتي",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (completed > 0) "$completed عمل اليوم" else "سجّل وردك",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                ZikriProgressIndicator(
                    progress = (percent / 100f).coerceIn(0f, 1f),
                    height = 5.dp
                )
            }
        }
    }
}

/**
 * Smart Time-Contextual Wird Card with Amiri typography and vector iconography.
 */
@Composable
fun TimeContextualWirdCard(
    onStartWird: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val wird = getCurrentContextualWird()
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current
    val zikriColors = LocalZikriColors.current
    val shape = RoundedCornerShape(ZikriRadius.lg)

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.outline,
                shape = shape
            )
            .testTag("contextual_wird_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(ZikriSpacing.lg)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = contextualWirdVector(wird.categoryId),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = wird.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(ZikriSpacing.sm))

                    Surface(
                        shape = RoundedCornerShape(ZikriRadius.pill),
                        color = zikriColors.accent.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = wird.timeBadge,
                            color = zikriColors.accent,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = wird.subtitle,
                    fontFamily = ZikriReadingFontFamily,
                    fontSize = 18.sp,
                    lineHeight = 31.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Right
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = { onStartWird(wird.categoryId, wird.categoryTitle) },
                        shape = RoundedCornerShape(ZikriRadius.md),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 42.dp)
                            .zikriPressScale()
                            .testTag("start_contextual_wird_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ابدأ الورد الآن",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact Editorial Strip for the Digital Sebha (replaces heavy oversized banner).
 */
@Composable
fun DigitalSebhaPromoCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current
    val shape = RoundedCornerShape(ZikriRadius.lg)

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .zikriPressScale()
            .clickable { onClick() }
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.outline,
                shape = shape
            )
            .testTag("digital_sebha_promo_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ZikriSpacing.lg, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Spa,
                        contentDescription = "السبحة الإلكترونية",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(ZikriSpacing.md))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "السبحة الإلكترونية الذكية",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "عدّاد تسبيح هادئ مع اهتزاز ومزامنة يومية",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(ZikriSpacing.sm))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Manuscript-style Daily Dhikr Highlight Card featuring Amiri typography
 * and a refined vertical Muted Gold editorial accent bar.
 */
@Composable
fun DailyDhikrHighlightCard(
    dhikr: DhikrItem,
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current
    val zikriColors = LocalZikriColors.current
    val shape = RoundedCornerShape(ZikriRadius.lg)

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.outline,
                shape = shape
            )
            .testTag("daily_dhikr_card")
    ) {
        Column(modifier = Modifier.padding(ZikriSpacing.lg)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(width = 3.dp, height = 16.dp)
                            .clip(RoundedCornerShape(ZikriRadius.pill))
                            .background(zikriColors.accent)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ذكر اليوم المختار",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                AuthenticityBadge(authenticity = dhikr.authenticity)
            }

            Spacer(modifier = Modifier.height(ZikriSpacing.md))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(ZikriRadius.pill))
                        .background(zikriColors.accent.copy(alpha = 0.55f))
                )
                Spacer(modifier = Modifier.width(ZikriSpacing.md))
                Text(
                    text = "«${dhikr.arabicText}»",
                    fontFamily = ZikriReadingFontFamily,
                    fontSize = 20.sp,
                    lineHeight = 35.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.weight(1f)
                )
            }

            dhikr.benefit?.let {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = zikriColors.accent,
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(ZikriRadius.sm),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "التكرار: ${dhikr.repeatCount} مرة",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Button(
                    onClick = onStartClick,
                    shape = RoundedCornerShape(ZikriRadius.md),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 42.dp)
                        .zikriPressScale()
                        .testTag("start_daily_dhikr_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ابدأ الذكر",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun DailyWirdProgressCard(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current
    val shape = RoundedCornerShape(ZikriRadius.lg)

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.outline,
                shape = shape
            )
    ) {
        Column(modifier = Modifier.padding(horizontal = ZikriSpacing.lg, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تقدّم الأذكار اليومية",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(ZikriRadius.pill),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${(progress * 100).toInt()}% مكتمل",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            ZikriProgressIndicator(progress = progress, height = 7.dp)
        }
    }
}

@Composable
fun CategoryCard(
    category: DhikrCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current
    val zikriColors = LocalZikriColors.current
    val shape = RoundedCornerShape(ZikriRadius.lg)

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 112.dp)
            .zikriPressScale()
            .clickable { onClick() }
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.outline,
                shape = shape
            )
            .testTag("category_card_${category.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = getCategoryEmoji(category.id),
                            fontSize = 18.sp
                        )
                    }
                }
                if (category.isPrimaryWird) {
                    Surface(
                        color = zikriColors.accent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(ZikriRadius.pill)
                    ) {
                        Text(
                            text = "أساسي",
                            color = zikriColors.accent,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = category.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

fun getCategoryEmoji(id: String): String {
    return when (id) {
        "morning" -> "🌅"
        "evening" -> "🌇"
        "sleep" -> "🌙"
        "wake_up" -> "☀️"
        "food" -> "🍽️"
        "sneezing" -> "🤲"
        "after_prayer" -> "🕌"
        "ablution" -> "💧"
        "home" -> "🏠"
        "restroom" -> "🚪"
        "mosque" -> "🏛️"
        "travel" -> "🚗"
        "quran_duas" -> "📖"
        "prophets_duas" -> "✨"
        "distress" -> "❤️"
        "forgiveness" -> "🤲"
        "provision" -> "💰"
        "family" -> "👨‍👩‍👧"
        "protection" -> "🛡️"
        "illness" -> "🩺"
        "rain" -> "🌧️"
        "gratitude" -> "🌟"
        "istikhara" -> "🧭"
        "hajj" -> "🕋"
        "friday" -> "🕌"
        "jawami_duas" -> "💎"
        "praise_salawat" -> "🌸"
        "guidance_heart" -> "💡"
        "knowledge_goodness" -> "🎓"
        "arafah" -> "⛰️"
        "laylat_alqadr" -> "🌌"
        "deceased" -> "🤍"
        "salaf_munajat" -> "🪔"
        else -> "🌿"
    }
}
