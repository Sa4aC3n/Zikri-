package com.example.presentation.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.designsystem.ZikriAdaptiveContainer
import com.example.ui.designsystem.computeDynamicReadingMetrics
import com.example.ui.theme.BadgeSahihBg
import com.example.ui.theme.BadgeSahihGreen
import com.example.ui.theme.IslamicArabesqueWatermark
import com.example.ui.theme.LocalGlowColor
import com.example.ui.theme.LocalGlowingEnabled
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

        // If Khushu' Mode is active, render full-immersion view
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
                                maxLines = 1
                            )
                            Text(
                                text = "${uiState.currentIndex + 1} من ${uiState.items.size}",
                                style = MaterialTheme.typography.bodySmall,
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
                        // Khushu' Immersion Mode Toggle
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

                        // Font size toggle (Cycle 1.0 -> 1.2 -> 1.35 -> 1.0)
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

                        // Verification Details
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
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                                shape = RoundedCornerShape(14.dp),
                                color = if (activePage > 0) {
                                    MaterialTheme.colorScheme.surfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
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
                                shape = RoundedCornerShape(14.dp),
                                color = if (activePage < uiState.items.lastIndex) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("dhikr_next_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "التالي",
                                        fontWeight = FontWeight.Bold,
                                        color = if (activePage < uiState.items.lastIndex) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "التالي",
                                        tint = if (activePage < uiState.items.lastIndex) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                        modifier = Modifier.size(18.dp)
                                    )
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
                // Procedural Arabesque Watermark in background
                IslamicArabesqueWatermark(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.primary,
                    alpha = 0.035f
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

                // Celebration Overlay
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
    val dynamicReading = remember(item.arabicText, fontScale) {
        computeDynamicReadingMetrics(item.arabicText, fontScale, isImmersionMode = true)
    }

    // Breathing glow aura animation (respects system Reduce Motion & low-RAM devices)
    val pulseAlpha = if (isGlowing && !reducedMotion) {
        val infiniteTransition = rememberInfiniteTransition(label = "khushu_breathing")
        val animated by infiniteTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.85f,
            animationSpec = infiniteRepeatable(
                animation = tween(2400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "khushu_pulse"
        )
        animated
    } else {
        0.5f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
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
        // Subtle Islamic Arabesque Watermark
        IslamicArabesqueWatermark(
            modifier = Modifier.fillMaxSize(),
            color = if (isGlowing) glowColor else MaterialTheme.colorScheme.primary,
            alpha = 0.06f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Top Minimal Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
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
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Spa,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "وضع الخشوع (${currentIndex + 1} / $totalItems)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                AuthenticityBadge(authenticity = item.authenticity)
            }

            // 2. Center: Prominent Vocalized Arabic Text (scrollable inside weight(1f) so bottom controls never clip!)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .spiritualGlowBorder(
                            isGlowing = isGlowing,
                            glowColor = glowColor.copy(alpha = pulseAlpha),
                            baseOutline = MaterialTheme.colorScheme.outline
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = item.arabicText,
                            fontSize = dynamicReading.fontSizeSp.sp,
                            lineHeight = dynamicReading.lineHeightSp.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = dynamicReading.textAlign,
                            modifier = Modifier.fillMaxWidth()
                        )

                        item.benefit?.let { benefit ->
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "✨ $benefit",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // 3. Bottom Counter & Navigation Chevrons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
            ) {
                // Large Glowing Counter
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(116.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isCompleted) BadgeSahihBg else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isGlowing) 2.5.dp else 1.5.dp,
                            color = if (isCompleted) BadgeSahihGreen else if (isGlowing) glowColor.copy(alpha = pulseAlpha) else MaterialTheme.colorScheme.primary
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
                                    tint = BadgeSahihGreen,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = "مكتمل",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BadgeSahihGreen
                                )
                            } else {
                                Text(
                                    text = "${item.completedTodayCount}",
                                    fontSize = 38.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "من ${item.repeatCount}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (isCompleted) "أحسنت وتقبل الله منك 🌿" else "المس أي مكان في الشاشة للتسجيل 🤲",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Previous / Next Nav Chevrons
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
                        fontSize = 13.sp,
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
    val dynamicReading = remember(item.arabicText, fontScale) {
        computeDynamicReadingMetrics(item.arabicText, fontScale, isImmersionMode = false)
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 280),
        label = "progress"
    )

    ZikriAdaptiveContainer(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                // Authenticity & Source Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AuthenticityBadge(
                        authenticity = item.authenticity,
                        onClick = onShowVerification
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = item.sourceName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }

            Spacer(modifier = Modifier.height(18.dp))

            // Main Dhikr Arabic Text Card with Glowing Border & Arabesque touch
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .spiritualGlowBorder(
                        isGlowing = isGlowing,
                        glowColor = glowColor,
                        baseOutline = MaterialTheme.colorScheme.outline
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp)
                ) {
                    Text(
                        text = item.arabicText,
                        fontSize = dynamicReading.fontSizeSp.sp,
                        lineHeight = dynamicReading.lineHeightSp.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = dynamicReading.textAlign,
                        modifier = Modifier.fillMaxWidth()
                    )

                    item.benefit?.let { benefit ->
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "✨ $benefit",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Right
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Actions bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { ShareHelper.copyToClipboard(context, item) }) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "نسخ",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = { ShareHelper.shareText(context, item) }) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "مشاركة",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "المفضلة",
                        tint = if (item.isFavorite) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onReset) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "إعادة ضبط العداد",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Large Interactive Circular Counter Button
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onIncrement
                    )
                    .testTag("dhikr_counter_button_${item.id}")
            ) {
                // Background Circle with subtle gradient
                Surface(
                    shape = CircleShape,
                    color = if (isCompleted) BadgeSahihBg else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxSize()
                ) {}

                // Circular Progress Ring
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.size(150.dp),
                    color = if (isCompleted) BadgeSahihGreen else MaterialTheme.colorScheme.primary,
                    strokeWidth = 8.dp,
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                )

                // Counter Content
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "تم",
                            tint = BadgeSahihGreen,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "مكتمل",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = BadgeSahihGreen
                        )
                        Text(
                            text = "${item.completedTodayCount} / $targetRepeat",
                            fontSize = 12.sp,
                            color = BadgeSahihGreen
                        )
                    } else {
                        Text(
                            text = "${item.completedTodayCount}",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "من $targetRepeat",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (isCompleted) "أحسنت، تم إكمال الورد بنجاح 🌿" else "المس الدائرة لتسجيل القراءة",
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
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = modifier
            .fillMaxWidth(0.85f)
            .padding(16.dp)
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.primary
            )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "🎉", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "تقبل الله منك!",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "أكملت قراءة هذا الذكر بالعدد المأثور 🌿",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("celebration_dismiss_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("تم", fontWeight = FontWeight.Bold)
                    }
                }

                if (hasNext) {
                    Surface(
                        onClick = onNext,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("celebration_next_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("التالي ⬅️", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
