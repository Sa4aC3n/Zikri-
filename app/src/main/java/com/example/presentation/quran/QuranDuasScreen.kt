package com.example.presentation.quran

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.presentation.components.DhikrCard
import com.example.ui.designsystem.LocalZikriColors
import com.example.ui.designsystem.ZikriAdaptiveContainer
import com.example.ui.designsystem.ZikriLoadingState
import com.example.ui.designsystem.ZikriRadius
import com.example.ui.designsystem.ZikriSpacing
import com.example.ui.designsystem.ZikriTopBar
import com.example.ui.designsystem.rememberZikriLayoutMetrics
import com.example.ui.theme.ZikriReadingFontFamily

@Composable
fun QuranDuasScreen(
    viewModel: QuranDuasViewModel,
    onDhikrClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val fontScale by viewModel.fontScale.collectAsStateWithLifecycle()
    val layoutMetrics = rememberZikriLayoutMetrics()
    val hPad = layoutMetrics.horizontalPadding
    val zikriColors = LocalZikriColors.current

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                ZikriTopBar(
                    title = "أدعية القرآن الكريم",
                    subtitle = "جوامع الدعاء من كتاب الله تعالى بالسورة والآية"
                )
            },
            modifier = modifier.testTag("quran_duas_screen")
        ) { paddingValues ->
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center
                ) {
                    ZikriLoadingState(label = "جارٍ تحميل الأدعية القرآنية...")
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
                        contentPadding = PaddingValues(top = ZikriSpacing.sm, bottom = 92.dp)
                    ) {
                        // Editorial Quranic Banner (Amiri calligraphy + Muted Gold divider)
                        item {
                            Surface(
                                shape = RoundedCornerShape(ZikriRadius.lg),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = hPad, vertical = 6.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = ZikriSpacing.xl, vertical = ZikriSpacing.lg)
                                ) {
                                    Text(
                                        text = "﴿وَقَالَ رَبُّكُمُ ادْعُونِي أَسْتَجِبْ لَكُمْ﴾",
                                        fontFamily = ZikriReadingFontFamily,
                                        fontSize = 21.sp,
                                        lineHeight = 36.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(ZikriSpacing.sm))
                                    Box(
                                        modifier = Modifier
                                            .width(36.dp)
                                            .height(2.5.dp)
                                            .clip(RoundedCornerShape(ZikriRadius.pill))
                                            .background(zikriColors.accent.copy(alpha = 0.7f))
                                    )
                                    Spacer(modifier = Modifier.height(ZikriSpacing.sm))
                                    Text(
                                        text = "أدعية مباركة من القرآن العظيم تشمل طلب المغفرة والهداية والبر والذرية الصالحة.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        items(uiState.duas, key = { it.id }) { item ->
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
