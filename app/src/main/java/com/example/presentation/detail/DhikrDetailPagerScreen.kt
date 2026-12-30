package com.example.presentation.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.util.FeedbackHelper
import com.example.core.util.ShareHelper
import com.example.domain.model.DhikrItem
import com.example.presentation.components.AuthenticityBadge
import com.example.presentation.components.VerificationBottomSheet
import com.example.ui.designsystem.LocalReducedMotion
import com.example.ui.designsystem.LocalZikriColors
import com.example.ui.designsystem.ZikriAdaptiveContainer
import com.example.ui.designsystem.ZikriFavoriteButton
import com.example.ui.designsystem.ZikriIconButton
import com.example.ui.designsystem.ZikriRadius
import com.example.ui.designsystem.ZikriSpacing
import com.example.ui.designsystem.computeDynamicReadingMetrics
import com.example.ui.designsystem.zikriPressScale
import com.example.ui.theme.IslamicArabesqueWatermark
import com.example.ui.theme.LocalGlowColor
import com.example.ui.theme.LocalGlowingEnabled
import com.example.ui.theme.ZikriReadingFontFamily
import com.example.ui.theme.spiritualGlowBorder
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DhikrDetailPagerScreen(
    viewModel: DhikrDetailViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val fontScale by viewModel.fontScale.collectAsStateWithLifecycle()
    val isVibrationEnabled by viewModel.isVibrationEnabled.collectAsStateWithLifecycle()
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showVerificationSheet by remember { mutableStateOf(false) }
    var isKhushuMode by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        if (uiState.isLoading || uiState.items.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@CompositionLocalProvider
        }

        val pagerState = rememberPagerState(
            initialPage = uiState.currentIndex.coerceIn(0, uiState.items.size - 1),
            pageCount = { uiState.items.size }
        )

        LaunchedEffect(pagerState, isKhushuMode) {
            if (!isKhushuMode) {
                val desiredPage = uiState.currentIndex.coerceIn(0, uiState.items.lastIndex)
                if (pagerState.currentPage != desiredPage) {
                    pagerState.scrollToPage(desiredPage)
                }
                snapshotFlow { pagerState.currentPage }.collect { page ->
                    viewModel.onIndexChanged(page)
                }
            }
        }

        val currentItem = uiState.items.getOrNull(uiState.currentIndex) ?: uiState.items.first()

        if (isKhushuMode) {
            KhushuImmersionView(
                item = currentItem,
                currentIndex = uiState.currentIndex,
                totalItems = uiState.items.size,
                fontScale = fontScale,
                isVibrationEnabled = isVibrationEnabled,
                isGlowing = isGlowing,
                glowColor = glowColor,
                onIncrement = {
                    val targetRepeat = currentItem.repeatCount.coerceAtLeast(1)
                    if (isVibrationEnabled) {
                        FeedbackHelper.triggerVibration(
                            context,
                            isStrong = (currentItem.completedTodayCount + 1 >= targetRepeat)
                        )
                    }
                    viewModel.incrementCounterFor(currentItem.id)
                },
                onNext = {
                    val nextIdx = uiState.currentIndex + 1
                    if (nextIdx < uiState.items.size) {
                        viewModel.onIndexChanged(nextIdx)
                    }
                },
                onPrevious = {
                    val prevIdx = uiState.currentIndex - 1
                    if (prevIdx >= 0) {
                        viewModel.onIndexChanged(prevIdx)
                    }
                },
                onClose = { isKhushuMode = false }
            )
            return@CompositionLocalProvider
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = currentItem.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${uiState.currentIndex + 1} من ${uiState.items.size}",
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
                    actions = {
                        IconButton(
                            onClick = { isKhushuMode = true },
                            modifier = Modifier.testTag("khushu_mode_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Spa,
                                contentDescription = "وضع الخشوع",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        IconButton(onClick = {
                            val nextScale = when {
                                fontScale < 1.15f -> 1.2f
                                fontScale < 1.3f -> 1.35f
                                else -> 1.0f
                            }
                            viewModel.setFontSizeScale(nextScale)
                        }) {
                            Icon(
                                imageVector = Icons.Default.FormatSize,
                                contentDescription = "تغيير حجم الخط"
                            )
                        }

                        IconButton(onClick = { showVerificationSheet = true }) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "توثيق النص",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (uiState.items.size > 1) {
                    val activePage = uiState.currentIndex.coerceIn(0, uiState.items.lastIndex)
                    Column {
                        HorizontalDivider(
                            thickness = 0.8.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(horizontal = ZikriSpacing.lg, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(ZikriSpacing.md),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = {
                                        if (activePage > 0) {
                                            val targetPage = activePage - 1
                                            viewModel.onIndexChanged(targetPage)
                                            scope.launch { pagerState.animateScrollToPage(targetPage) }
                                        }
                                    },
                                    enabled = activePage > 0,
                                    shape = RoundedCornerShape(ZikriRadius.md),
                                    color = if (activePage > 0) {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .zikriPressScale(enabled = activePage > 0)
                                        .testTag("dhikr_prev_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "السابق",
                                            tint = if (activePage > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "السابق",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (activePage > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                        )
                                    }
                                }

                                Text(
                                    text = "${activePage + 1} / ${uiState.items.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Surface(
                                    onClick = {
                                        if (activePage < uiState.items.lastIndex) {
                                            val targetPage = activePage + 1
                                            viewModel.onIndexChanged(targetPage)
                                            scope.launch { pagerState.animateScrollToPage(targetPage) }
                                        }
                                    },
                                    enabled = activePage < uiState.items.lastIndex,
                                    shape = RoundedCornerShape(ZikriRadius.md),
                                    color = if (activePage < uiState.items.lastIndex) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .zikriPressScale(enabled = activePage < uiState.items.lastIndex)
                                        .testTag("dhikr_next_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "التالي",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (activePage < uiState.items.lastIndex) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "التالي",
                                            tint = if (activePage < uiState.items.lastIndex) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            modifier = modifier.testTag("dhikr_detail_screen")
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                IslamicArabesqueWatermark(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.primary,
                    alpha = 0.03f
                )

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { pageIndex ->
                    val item = uiState.items[pageIndex]
                    val targetRepeat = item.repeatCount.coerceAtLeast(1)
                    DhikrItemPageContent(
                        item = item,
                        fontScale = fontScale,
                        isGlowing = isGlowing,
                        glowColor = glowColor,
                        onIncrement = {
                            if (isVibrationEnabled) {
                                FeedbackHelper.triggerVibration(
                                    context,
                                    isStrong = (item.completedTodayCount + 1 >= targetRepeat)
                                )
                            }
                            viewModel.incrementCounterFor(item.id)
                        },
                        onReset = { viewModel.resetCounterFor(item.id) },
                        onToggleFavorite = { viewModel.toggleFavoriteFor(item.id) },
                        onShowVerification = { showVerificationSheet = true }
                    )
                }

                AnimatedVisibility(
                    visible = uiState.showCelebration,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    val activePage = pagerState.currentPage.coerceIn(0, uiState.items.lastIndex)
                    CelebrationCard(
                        onDismiss = viewModel::dismissCelebration,
                        onNext = {
                            viewModel.dismissCelebration()
                            if (activePage < uiState.items.lastIndex) {
                                val targetPage = activePage + 1
                                viewModel.onIndexChanged(targetPage)
                                scope.launch {
                                    pagerState.animateScrollToPage(targetPage)
                                }
                            }
                        },
                        hasNext = activePage < uiState.items.lastIndex
                    )
                }
            }
        }

        if (showVerificationSheet) {
            VerificationBottomSheet(
                item = currentItem,
                onDismiss = { showVerificationSheet = false }
            )
        }
    }
}

@Composable
fun KhushuImmersionView(
    item: DhikrItem,
    currentIndex: Int,
    totalItems: Int,
    fontScale: Float,
    isVibrationEnabled: Boolean,
    isGlowing: Boolean,
    glowColor: Color,
    onIncrement: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompleted = item.completedTodayCount >= item.repeatCount && item.repeatCount > 0
    val reducedMotion = LocalReducedMotion.current
    val zikriColors = LocalZikriColors.current
    val dynamicReading = remember(item.arabicText, fontScale) {
        computeDynamicReadingMetrics(item.arabicText, fontScale, isImmersionMode = true)
    }

    val pulseAlpha = if (isGlowing && !reducedMotion) {
        val infiniteTransition = rememberInfiniteTransition(label = "khushu_breathing")
        val animated by infiniteTransition.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.65f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "khushu_pulse"
        )
        animated
    } else {
        0.4f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onIncrement
            )
    ) {
        IslamicArabesqueWatermark(
            modifier = Modifier.fillMaxSize(),
            color = if (isGlowing) glowColor else MaterialTheme.colorScheme.primary,
            alpha = 0.045f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(ZikriSpacing.xl),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Minimal Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = ZikriSpacing.sm),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "إغلاق وضع الخشوع",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(ZikriRadius.pill),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Spa,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "وضع الخشوع (${currentIndex + 1} / $totalItems)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                AuthenticityBadge(authenticity = item.authenticity)
            }

            // Center: Classical Amiri Manuscript Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center
            ) {
                val shape = RoundedCornerShape(ZikriRadius.xl)
                Card(
                    shape = shape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = ZikriSpacing.sm)
                        .spiritualGlowBorder(
                            isGlowing = isGlowing,
                            glowColor = glowColor.copy(alpha = pulseAlpha),
                            baseOutline = MaterialTheme.colorScheme.outline,
                            shape = shape
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(ZikriSpacing.xl),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = item.arabicText,
                            fontFamily = ZikriReadingFontFamily,
                            fontSize = (dynamicReading.fontSizeSp + 2f).sp,
                            lineHeight = ((dynamicReading.fontSizeSp + 2f) * 1.9f).sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = dynamicReading.textAlign,
                            modifier = Modifier.fillMaxWidth()
                        )

                        item.benefit?.let { benefit ->
                            Spacer(modifier = Modifier.height(ZikriSpacing.md))
                            Text(
                                text = benefit,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Bottom Tactile Counter & Navigation
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = ZikriSpacing.sm, bottom = ZikriSpacing.md)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(116.dp)
                        .zikriPressScale(pressedScale = 0.94f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isCompleted) zikriColors.successContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = 2.dp,
                            color = if (isCompleted) zikriColors.success else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (isCompleted) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "مكتمل",
                                    tint = zikriColors.success,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = "مكتمل",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = zikriColors.success
                                )
                            } else {
                                Text(
                                    text = "${item.completedTodayCount}",
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "من ${item.repeatCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(ZikriSpacing.md))
                Text(
                    text = if (isCompleted) "أحسنت، تقبّل الله منك" else "المس أي مكان في الشاشة للتسجيل",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(ZikriSpacing.md))

                Row(
                    modifier = Modifier.fillMaxWidth(0.6f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onPrevious,
                        enabled = currentIndex > 0,
                        modifier = Modifier.testTag("khushu_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "السابق",
                            tint = if (currentIndex > 0) MaterialTheme.colorScheme.primary else Color.Transparent
                        )
                    }

                    Text(
                        text = "${currentIndex + 1} / $totalItems",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    IconButton(
                        onClick = onNext,
                        enabled = currentIndex < totalItems - 1,
                        modifier = Modifier.testTag("khushu_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "التالي",
                            tint = if (currentIndex < totalItems - 1) MaterialTheme.colorScheme.primary else Color.Transparent
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DhikrItemPageContent(
    item: DhikrItem,
    fontScale: Float,
    isGlowing: Boolean,
    glowColor: Color,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShowVerification: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val targetRepeat = item.repeatCount.coerceAtLeast(1)
    val isCompleted = item.completedTodayCount >= targetRepeat
    val progress = (item.completedTodayCount.toFloat() / targetRepeat.toFloat()).coerceIn(0f, 1f)
    val reducedMotion = LocalReducedMotion.current
    val zikriColors = LocalZikriColors.current
    val dynamicReading = remember(item.arabicText, fontScale) {
        computeDynamicReadingMetrics(item.arabicText, fontScale, isImmersionMode = false)
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 260),
        label = "progress"
    )

    ZikriAdaptiveContainer(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = ZikriSpacing.xl)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(ZikriSpacing.sm))

                // Authenticity & Source Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AuthenticityBadge(
                        authenticity = item.authenticity,
                        onClick = onShowVerification
                    )

                    Spacer(modifier = Modifier.width(ZikriSpacing.sm))

                    Text(
                        text = item.sourceName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }

                Spacer(modifier = Modifier.height(ZikriSpacing.lg))

                // Editorial Reading Sanctuary Card (Amiri Typography + Muted Gold Accent)
                val shape = RoundedCornerShape(ZikriRadius.xl)
                Card(
                    shape = shape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .spiritualGlowBorder(
                            isGlowing = isGlowing,
                            glowColor = glowColor,
                            baseOutline = MaterialTheme.colorScheme.outline,
                            shape = shape
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ZikriSpacing.xl, vertical = ZikriSpacing.xxl),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Subtle Muted Gold editorial ornament bar
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(ZikriRadius.pill))
                                .background(zikriColors.accent.copy(alpha = 0.6f))
                        )

                        Spacer(modifier = Modifier.height(ZikriSpacing.lg))

                        Text(
                            text = item.arabicText,
                            fontFamily = ZikriReadingFontFamily,
                            fontSize = (dynamicReading.fontSizeSp + 2f).sp,
                            lineHeight = ((dynamicReading.fontSizeSp + 2f) * 1.9f).sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = dynamicReading.textAlign,
                            modifier = Modifier.fillMaxWidth()
                        )

                        item.benefit?.let { benefit ->
                            Spacer(modifier = Modifier.height(ZikriSpacing.lg))
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                thickness = 0.8.dp
                            )
                            Spacer(modifier = Modifier.height(ZikriSpacing.md))
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = zikriColors.accent,
                                    modifier = Modifier
                                        .padding(top = 3.dp)
                                        .size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = benefit,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Right
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(ZikriSpacing.md))

                // Clean Pill Actions Bar
                Surface(
                    shape = RoundedCornerShape(ZikriRadius.pill),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(ZikriSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = ZikriSpacing.md, vertical = 4.dp)
                    ) {
                        ZikriIconButton(
                            icon = Icons.Default.ContentCopy,
                            contentDescription = "نسخ",
                            onClick = { ShareHelper.copyToClipboard(context, item) }
                        )
                        ZikriIconButton(
                            icon = Icons.Default.Share,
                            contentDescription = "مشاركة",
                            onClick = { ShareHelper.shareText(context, item) }
                        )
                        ZikriFavoriteButton(
                            isFavorite = item.isFavorite,
                            onClick = onToggleFavorite
                        )
                        ZikriIconButton(
                            icon = Icons.Default.Refresh,
                            contentDescription = "إعادة ضبط العداد",
                            onClick = onReset
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(ZikriSpacing.xl))

            // High-Contrast Tactile Circular Counter Ring
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = ZikriSpacing.xxl)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(164.dp)
                        .zikriPressScale(pressedScale = 0.94f)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onIncrement
                        )
                        .testTag("dhikr_counter_button_${item.id}")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isCompleted) zikriColors.successContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxSize()
                    ) {}

                    CircularProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.size(152.dp),
                        color = if (isCompleted) zikriColors.success else MaterialTheme.colorScheme.primary,
                        strokeWidth = 7.dp,
                        strokeCap = StrokeCap.Round,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "تم",
                                tint = zikriColors.success,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "مكتمل",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = zikriColors.success
                            )
                            Text(
                                text = "${item.completedTodayCount} / $targetRepeat",
                                style = MaterialTheme.typography.labelMedium,
                                color = zikriColors.success
                            )
                        } else {
                            Text(
                                text = "${item.completedTodayCount}",
                                fontSize = 38.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "من $targetRepeat",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(ZikriSpacing.md))
                Text(
                    text = if (isCompleted) "أحسنت، تم إكمال الذكر بنجاح" else "المس الدائرة لتسجيل القراءة",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CelebrationCard(
    onDismiss: () -> Unit,
    onNext: () -> Unit,
    hasNext: Boolean,
    modifier: Modifier = Modifier
) {
    val zikriColors = LocalZikriColors.current
    val shape = RoundedCornerShape(ZikriRadius.xl)

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, zikriColors.accent.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = modifier
            .fillMaxWidth(0.86f)
            .padding(ZikriSpacing.lg)
    ) {
        Column(
            modifier = Modifier.padding(ZikriSpacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = zikriColors.accent.copy(alpha = 0.16f),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = zikriColors.accent,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(ZikriSpacing.md))
            Text(
                text = "تقبّل الله منك",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "أكملت قراءة هذا الذكر بالعدد المأثور",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(ZikriSpacing.xl))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ZikriSpacing.md)
            ) {
                Surface(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(ZikriRadius.md),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .zikriPressScale()
                        .testTag("celebration_dismiss_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "تم",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (hasNext) {
                    Surface(
                        onClick = onNext,
                        shape = RoundedCornerShape(ZikriRadius.md),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .zikriPressScale()
                            .testTag("celebration_next_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "التالي",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
