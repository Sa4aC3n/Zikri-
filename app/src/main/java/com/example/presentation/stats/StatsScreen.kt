package com.example.presentation.stats

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.presentation.home.HomeViewModel
import com.example.ui.designsystem.LocalZikriColors
import com.example.ui.designsystem.ZikriAdaptiveContainer
import com.example.ui.designsystem.ZikriRadius
import com.example.ui.designsystem.ZikriSectionHeader
import com.example.ui.designsystem.ZikriSpacing
import com.example.ui.designsystem.ZikriTopBar
import com.example.ui.designsystem.rememberZikriLayoutMetrics
import com.example.ui.designsystem.zikriPressScale
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.IslamicArabesqueWatermark
import com.example.ui.theme.ZikriReadingFontFamily

@Composable
fun StatsScreen(
    viewModel: HomeViewModel,
    onOpenWorshipStatsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val userStats by viewModel.userStats.collectAsStateWithLifecycle()
    val layoutMetrics = rememberZikriLayoutMetrics()
    val hPad = layoutMetrics.horizontalPadding
    val zikriColors = LocalZikriColors.current

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                ZikriTopBar(
                    title = "إنجازاتي في الذكر",
                    subtitle = "ملخص مواظبتك اليومية ومحطات المداومة"
                )
            },
            modifier = modifier.testTag("stats_screen")
        ) { paddingValues ->
            ZikriAdaptiveContainer(
                metrics = layoutMetrics,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    contentPadding = PaddingValues(horizontal = hPad, vertical = ZikriSpacing.sm)
                ) {
                    // Editorial Streak Hero Banner
                    item {
                        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
                        val heroStart = if (isDark) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary
                        val heroEnd = if (isDark) Color(0xFF0C2B23) else MaterialTheme.colorScheme.secondary
                        val heroContent = if (isDark) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary
                        Card(
                            shape = RoundedCornerShape(ZikriRadius.xl),
                            colors = CardDefaults.cardColors(containerColor = heroStart),
                            border = if (isDark) BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)) else null,
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(heroStart, heroEnd)
                                        )
                                    )
                                    .padding(ZikriSpacing.xxl),
                                contentAlignment = Alignment.Center
                            ) {
                                IslamicArabesqueWatermark(
                                    modifier = Modifier
                                        .size(130.dp)
                                        .align(Alignment.TopEnd),
                                    color = heroContent,
                                    alpha = 0.08f
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Surface(
                                        shape = CircleShape,
                                        color = heroContent.copy(alpha = 0.16f),
                                        modifier = Modifier.size(64.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.LocalFireDepartment,
                                                contentDescription = null,
                                                tint = zikriColors.accent,
                                                modifier = Modifier.size(34.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(ZikriSpacing.md))
                                    Text(
                                        text = "${userStats.streakDays} يومًا متتاليًا",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = heroContent
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "«أحب الأعمال إلى الله أدومها وإن قل»",
                                        fontFamily = ZikriReadingFontFamily,
                                        fontSize = 18.sp,
                                        lineHeight = 30.sp,
                                        color = heroContent.copy(alpha = 0.9f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(ZikriSpacing.lg)) }

                    // Link Card to Annual & Monthly Worship Tracker Reports
                    item {
                        Card(
                            shape = RoundedCornerShape(ZikriRadius.lg),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .zikriPressScale()
                                .clickable { onOpenWorshipStatsClick() }
                                .testTag("open_worship_stats_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(ZikriSpacing.lg),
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
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.BarChart,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(21.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(ZikriSpacing.md))
                                    Column {
                                        Text(
                                            text = "تقارير «محاسبتي اليومية» الشهرية والسنوية",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "مقارنة الأشهر الاثني عشر ونسب الصلاة والقرآن والأذكار",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(ZikriSpacing.lg)) }

                    // 2x2 Flexible Stats Grid (no fixed height clipping under large fonts)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(ZikriSpacing.md)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(ZikriSpacing.md)
                            ) {
                                StatCard(
                                    title = "إجمالي التسبيحات",
                                    value = "${userStats.totalRecitations}",
                                    icon = Icons.Default.CheckCircle,
                                    iconTint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )

                                StatCard(
                                    title = "الأذكار المفضلة",
                                    value = "${userStats.favoritesCount}",
                                    icon = Icons.Default.Favorite,
                                    iconTint = AccentCoral,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(ZikriSpacing.md)
                            ) {
                                StatCard(
                                    title = "أيام النشاط",
                                    value = "${userStats.activeDaysCount} يوم",
                                    icon = Icons.Default.Star,
                                    iconTint = zikriColors.accent,
                                    modifier = Modifier.weight(1f)
                                )

                                StatCard(
                                    title = "الرتبة الإيمانية",
                                    value = getIslamicRank(userStats.totalRecitations),
                                    icon = Icons.Default.WorkspacePremium,
                                    iconTint = zikriColors.success,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(ZikriSpacing.xl)) }

                    item {
                        ZikriSectionHeader(
                            title = "محطات المداومة على الذكر",
                            subtitle = "تدرّجك في المحافظة على الورد اليومي"
                        )
                    }

                    item { Spacer(modifier = Modifier.height(ZikriSpacing.sm)) }

                    item {
                        MilestoneItem(
                            title = "بذرة الخير",
                            description = "البدء في قراءة الأذكار اليومية",
                            isReached = true
                        )
                    }

                    item {
                        MilestoneItem(
                            title = "الذاكر المداوم",
                            description = "إتمام 100 تسبيحة وذكر موثق",
                            isReached = userStats.totalRecitations >= 100
                        )
                    }

                    item {
                        MilestoneItem(
                            title = "المحافظ على الورد",
                            description = "المداومة على أذكار الصباح والمساء لمدة أسبوع",
                            isReached = userStats.streakDays >= 7
                        )
                    }

                    item {
                        MilestoneItem(
                            title = "السابقون بالخيرات",
                            description = "تجاوز 1000 تسبيحة وملازمة الاستغفار",
                            isReached = userStats.totalRecitations >= 1000
                        )
                    }

                    item { Spacer(modifier = Modifier.height(84.dp)) }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(ZikriRadius.lg),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.defaultMinSize(minHeight = 112.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ZikriSpacing.lg),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = iconTint.copy(alpha = 0.12f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(ZikriSpacing.md))

            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun MilestoneItem(
    title: String,
    description: String,
    isReached: Boolean,
    modifier: Modifier = Modifier
) {
    val zikriColors = LocalZikriColors.current
    Surface(
        shape = RoundedCornerShape(ZikriRadius.lg),
        color = if (isReached) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(0.8.dp, if (isReached) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ZikriSpacing.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (isReached) zikriColors.successContainer else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isReached) Icons.Default.CheckCircle else Icons.Default.Star,
                        contentDescription = null,
                        tint = if (isReached) zikriColors.success else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isReached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

fun getIslamicRank(total: Int): String {
    return when {
        total >= 1000 -> "المقرّبون"
        total >= 500 -> "المداوم"
        total >= 100 -> "الذاكر"
        else -> "المبتدئ"
    }
}
