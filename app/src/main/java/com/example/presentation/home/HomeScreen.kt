package com.example.presentation.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.ui.designsystem.ZikriAdaptiveContainer
import com.example.ui.designsystem.ZikriRadius
import com.example.ui.designsystem.ZikriSectionHeader
import com.example.ui.designsystem.ZikriSpacing
import com.example.ui.designsystem.rememberZikriLayoutMetrics
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentGold
import com.example.ui.theme.IslamicArabesqueWatermark
import com.example.ui.theme.LocalGlowColor
import com.example.ui.theme.LocalGlowingEnabled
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
            title = "ورد الصباح المبارك 🌅",
            subtitle = "«أصبحنا وأصبح الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له»",
            categoryId = "morning",
            categoryTitle = "أذكار الصباح",
            iconEmoji = "🌅",
            timeBadge = "الوقت الأنسب الآن"
        )
        in 12..15 -> ContextualWirdInfo(
            title = "أذكار ما بعد الصلوات 🕌",
            subtitle = "«أستغفر الله، أستغفر الله، أستغفر الله، اللهم أنت السلام ومنك السلام»",
            categoryId = "after_prayer",
            categoryTitle = "أذكار بعد الصلاة",
            iconEmoji = "🕌",
            timeBadge = "الوقت الأنسب الآن"
        )
        in 16..21 -> ContextualWirdInfo(
            title = "ورد المساء المبارك 🌇",
            subtitle = "«أمسينا وأمسى الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له»",
            categoryId = "evening",
            categoryTitle = "أذكار المساء",
            iconEmoji = "🌇",
            timeBadge = "الوقت الأنسب الآن"
        )
        else -> ContextualWirdInfo(
            title = "أذكار النوم والسكينة 🌙",
            subtitle = "«باسمك ربي وضعت جنبي وبك أرفعه، إن أمسكت نفسي فارحمها»",
            categoryId = "sleep",
            categoryTitle = "أذكار النوم",
            iconEmoji = "🌙",
            timeBadge = "الوقت الأنسب الآن"
        )
    }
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
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current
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
                // 1. World-Class Hero Section (Branding + Hijri/Gregorian Date + Streak + Quick Access)
                item {
                    HomeHeaderSection(
                        streakDays = userStats.streakDays,
                        totalRecitations = userStats.totalRecitations,
                        onOpenPrayerClick = onOpenPrayerClick,
                        onOpenTrackerClick = onOpenTrackerClick,
                        onOpenSebhaClick = onOpenSebhaClick,
                        onOpenFastingClick = onOpenFastingClick,
                        onOpenLibraryClick = onOpenLibraryClick
                    )
                }

                // 2. Search Bar
                item {
                    HomeSearchBar(
                        query = uiState.searchQuery,
                        onQueryChanged = viewModel::onSearchQueryChanged,
                        modifier = Modifier.padding(horizontal = hPad, vertical = ZikriSpacing.sm)
                    )
                }

            // If Searching, show search results
            if (uiState.isSearching) {
                if (uiState.searchResults.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "لم يتم العثور على أذكار تطابق البحث",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "تأكد من كتابة الكلمة بشكل صحيح مثل: السفر، النوم، الصلاة، أو تصفح أقسام الأذكار والأدعية الموثقة",
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    item {
                        Text(
                            text = "نتائج البحث الموثقة (${uiState.searchResults.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    items(uiState.searchResults, key = { it.id }) { item ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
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
                // 2.5. Prayer & Fasting Hub Summary Card (Option A integration)
                item {
                    PrayerTimesHomeCard(
                        prayerUiState = prayerUiState,
                        onClick = onOpenPrayerClick,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                // 2.6. Daily Worship Tracker Summary Card
                item {
                    DailyWorshipTrackerHomeCard(
                        trackerUiState = trackerUiState,
                        onClick = onOpenTrackerClick,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                // 3. Futuristic Feature 1: Smart Time-Contextual Wird Engine
                item {
                    TimeContextualWirdCard(
                        onStartWird = { catId, catTitle -> onCategoryClick(catId, catTitle) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                // 4. Futuristic Feature 2: Digital Sebha Promo Card
                item {
                    DigitalSebhaPromoCard(
                        onClick = onOpenSebhaClick,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                // 5. Highlight Card: ذكر اليوم المختار
                uiState.dailyDhikr?.let { dhikr ->
                    item {
                        DailyDhikrHighlightCard(
                            dhikr = dhikr,
                            onStartClick = { onDhikrClick(dhikr.id) },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }

                // 6. Daily Wird Progress Card
                item {
                    DailyWirdProgressCard(
                        progress = uiState.dailyGoalProgress,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                // 8. Primary Categories Header (Unified Design System)
                item {
                    ZikriSectionHeader(
                        title = "أقسام الأذكار والأدعية",
                        subtitle = "${uiState.categories.size} تصنيفًا موثقًا ومفهرسًا",
                        modifier = Modifier.padding(horizontal = hPad, vertical = ZikriSpacing.md)
                    )
                }

                // 9. Adaptive Categories Grid (2 cols phone, 3 medium/foldable, 4 tablet)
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
        in 4..11 -> "صباح النور والذكر 🌿"
        in 12..16 -> "طاب يومك بذكر الله 🌿"
        else -> "مساء السكينة والذكر 🌙"
    }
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
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .padding(start = ZikriSpacing.lg, end = ZikriSpacing.lg, top = ZikriSpacing.lg, bottom = ZikriSpacing.md)
    ) {
        // Decorative Arabesque Watermark in Header
        IslamicArabesqueWatermark(
            modifier = Modifier
                .size(128.dp)
                .align(Alignment.TopEnd),
            color = MaterialTheme.colorScheme.primary,
            alpha = 0.05f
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
                            .size(48.dp)
                            .clip(RoundedCornerShape(ZikriRadius.sm))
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
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "ذِكري • اجعل لسانك رطبًا بذكر الله",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(ZikriSpacing.sm))

                // Streak pill
                Surface(
                    color = AccentCoral.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(ZikriRadius.md)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "سلسلة الذكر",
                            tint = AccentCoral,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$streakDays يومًا",
                            color = AccentCoral,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(ZikriSpacing.md))

            // Hijri & Gregorian Date Strip
            Surface(
                shape = RoundedCornerShape(ZikriRadius.sm),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_date_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ZikriSpacing.md, vertical = ZikriSpacing.sm),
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
                            modifier = Modifier.size(16.dp)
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
                        Text(
                            text = "$totalRecitations ذكر",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(ZikriSpacing.md))

            // Smart Quick Access Pills
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(ZikriSpacing.sm),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_quick_access_row")
            ) {
                items(shortcuts, key = { it.id }) { shortcut ->
                    Surface(
                        shape = RoundedCornerShape(ZikriRadius.md),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        shadowElevation = 0.5.dp,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clickable(onClick = shortcut.onClick)
                            .testTag("quick_access_${shortcut.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = shortcut.icon,
                                contentDescription = shortcut.label,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = shortcut.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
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
                fontSize = 14.sp
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "بحث",
                tint = MaterialTheme.colorScheme.primary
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
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_search_bar")
    )
}

/**
 * Smart Time-Contextual Wird Engine Card.
 * Dynamically suggests the appropriate wird based on the user's current device hour.
 */
@Composable
fun TimeContextualWirdCard(
    onStartWird: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val wird = getCurrentContextualWird()
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.primary
            )
            .testTag("contextual_wird_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(18.dp)
        ) {
            IslamicArabesqueWatermark(
                modifier = Modifier
                    .size(90.dp)
                    .align(Alignment.CenterEnd),
                color = MaterialTheme.colorScheme.primary,
                alpha = 0.05f
            )

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = wird.iconEmoji, fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = wird.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = wird.timeBadge,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = wird.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = { onStartWird(wird.categoryId, wird.categoryTitle) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("start_contextual_wird_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "ابدأ الورد الآن", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Dedicated Banner for the Futuristic Digital Sebha.
 */
@Composable
fun DigitalSebhaPromoCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.outline
            )
            .testTag("digital_sebha_promo_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Spa,
                        contentDescription = "السبحة الذكية",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "السبحة الإلكترونية الذكية ✨",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "عدّاد تسبيح تفاعلي بهالات مضيئة واهتزاز ذكي ومزامنة لإحصائياتك",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun DailyDhikrHighlightCard(
    dhikr: DhikrItem,
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.outline
            )
            .testTag("daily_dhikr_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.04f)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(8.dp)
                        ) {}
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

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "«${dhikr.arabicText}»",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 28.sp,
                    textAlign = TextAlign.Right
                )

                dhikr.benefit?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "✨ $it",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "التكرار المستحب: ${dhikr.repeatCount} مرة",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )

                    Button(
                        onClick = onStartClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("start_daily_dhikr_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ابدأ الذكر", fontWeight = FontWeight.Bold)
                    }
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

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.outline
            )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ورد اليوم والأذكار اليومية",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${(progress * 100).toInt()}% مكتمل",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            )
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

    Card(
        shape = RoundedCornerShape(ZikriRadius.md),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 106.dp)
            .clickable { onClick() }
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(ZikriRadius.md)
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
                Text(
                    text = getCategoryEmoji(category.id),
                    fontSize = 24.sp
                )
                if (category.isPrimaryWird) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "أساسي",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(ZikriSpacing.sm))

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

@Composable
fun PrayerTimesHomeCard(
    prayerUiState: PrayerTimesUiState?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current
    val settings = prayerUiState?.settings
    val schedule = prayerUiState?.schedule

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("home_prayer_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.13f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(16.dp)
        ) {
            IslamicArabesqueWatermark(
                modifier = Modifier
                    .size(88.dp)
                    .align(Alignment.CenterEnd),
                color = glowColor,
                alpha = 0.07f
            )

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
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = "الصلاة والصيام",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "الصلاة والصيام 🕌",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (settings != null && settings.isCitySelected && schedule != null) {
                            val next = schedule.nextPrayerStatus
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${settings.cityNameAr} • القادم: ${next.nextPrayer.titleAr} (${ArabicPrayerFormatter.formatTime12HourAr(next.nextPrayerTime)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        } else {
                            Text(
                                text = "اختر محافظتك في مصر لعرض مواقيت الصلاة دون إنترنت",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                ) {
                    Text(
                        text = if (settings?.isCitySelected == true && schedule != null) {
                            prayerUiState.countdownText
                        } else {
                            "إعداد ←"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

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

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("home_tracker_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.13f),
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.04f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(16.dp)
        ) {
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
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "محاسبتي اليومية",
                                tint = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "محاسبتي اليومية 📝",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (completed > 0) {
                                "تم تسجيل $completed عملًا صالحًا اليوم • حفظ تلقائي محلي"
                            } else {
                                "تابع صلاتك وأذكارك وورد القرآن وأعمالك الصالحة يوميًا"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
                ) {
                    Text(
                        text = if (completed > 0) "$percent%" else "سجّل ←",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
