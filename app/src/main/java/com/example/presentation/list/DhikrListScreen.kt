package com.example.presentation.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.presentation.components.DhikrCard
import com.example.ui.designsystem.ZikriAdaptiveContainer
import com.example.ui.designsystem.ZikriEmptyState
import com.example.ui.designsystem.ZikriLoadingState
import com.example.ui.designsystem.ZikriRadius
import com.example.ui.designsystem.ZikriSpacing
import com.example.ui.designsystem.rememberZikriLayoutMetrics
import com.example.ui.designsystem.zikriPressScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DhikrListScreen(
    viewModel: DhikrListViewModel,
    onBackClick: () -> Unit,
    onDhikrClick: (Long) -> Unit,
    onStartFullWird: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val fontScale by viewModel.fontScale.collectAsStateWithLifecycle()
    val layoutMetrics = rememberZikriLayoutMetrics()
    val hPad = layoutMetrics.horizontalPadding

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = uiState.categoryTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${uiState.items.size} نصوص موثقة",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("back_button")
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
            modifier = modifier.testTag("dhikr_list_screen")
        ) { paddingValues ->
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center
                ) {
                    ZikriLoadingState(label = "جارٍ تحميل الأذكار...")
                }
            } else {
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
                        contentPadding = PaddingValues(bottom = 32.dp)
                    ) {
                        // Start Full Wird Focal Card
                        item {
                            Surface(
                                shape = RoundedCornerShape(ZikriRadius.lg),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = hPad, vertical = ZikriSpacing.sm)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(ZikriSpacing.lg),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "قراءة الورد كاملًا مع العداد",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "التنقل بين الأذكار بسلاسة ومتابعة الإنجاز",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(ZikriSpacing.md))

                                    Button(
                                        onClick = onStartFullWird,
                                        shape = RoundedCornerShape(ZikriRadius.md),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 42.dp)
                                            .zikriPressScale()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "ابدأ الورد",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Filter Chips Row
                        item {
                            val chipColors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = hPad, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(ZikriSpacing.sm)
                            ) {
                                item {
                                    FilterChip(
                                        selected = uiState.selectedFilter == "ALL",
                                        onClick = { viewModel.setFilter("ALL") },
                                        label = { Text("الكل (${uiState.items.size})") },
                                        colors = chipColors,
                                        shape = RoundedCornerShape(ZikriRadius.pill)
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = uiState.selectedFilter == "SAHIH",
                                        onClick = { viewModel.setFilter("SAHIH") },
                                        label = { Text("حديث صحيح") },
                                        colors = chipColors,
                                        shape = RoundedCornerShape(ZikriRadius.pill)
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = uiState.selectedFilter == "QURAN",
                                        onClick = { viewModel.setFilter("QURAN") },
                                        label = { Text("من القرآن الكريم") },
                                        colors = chipColors,
                                        shape = RoundedCornerShape(ZikriRadius.pill)
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = uiState.selectedFilter == "GENERAL",
                                        onClick = { viewModel.setFilter("GENERAL") },
                                        label = { Text("مأثور وعام") },
                                        colors = chipColors,
                                        shape = RoundedCornerShape(ZikriRadius.pill)
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = uiState.selectedFilter == "FAVORITES",
                                        onClick = { viewModel.setFilter("FAVORITES") },
                                        label = { Text("المفضلة") },
                                        colors = chipColors,
                                        shape = RoundedCornerShape(ZikriRadius.pill)
                                    )
                                }
                            }
                        }

                        if (uiState.filteredItems.isEmpty()) {
                            item {
                                ZikriEmptyState(
                                    icon = Icons.Default.FilterList,
                                    title = "لا توجد نصوص ضمن هذا التصنيف",
                                    subtitle = "اختر «الكل» لعرض جميع أذكار هذا القسم."
                                )
                            }
                        } else {
                            items(uiState.filteredItems, key = { it.id }) { item ->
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
                    }
                }
            }
        }
    }
}
