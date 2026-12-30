package com.example.presentation.sebha

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.util.FeedbackHelper
import com.example.ui.designsystem.LocalReducedMotion
import com.example.ui.designsystem.LocalZikriColors
import com.example.ui.designsystem.ZikriAdaptiveContainer
import com.example.ui.designsystem.ZikriRadius
import com.example.ui.designsystem.ZikriSpacing
import com.example.ui.designsystem.zikriPressScale
import com.example.ui.theme.IslamicArabesqueWatermark
import com.example.ui.theme.LocalGlowColor
import com.example.ui.theme.LocalGlowingEnabled
import com.example.ui.theme.ZikriReadingFontFamily
import com.example.ui.theme.spiritualGlowBorder
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalSebhaScreen(
    viewModel: DigitalSebhaViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isVibrationEnabled by viewModel.isVibrationEnabled.collectAsStateWithLifecycle()
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current
    val reducedMotion = LocalReducedMotion.current
    val zikriColors = LocalZikriColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showResetDialog by remember { mutableStateOf(false) }

    val pulseAlpha = if (isGlowing && !reducedMotion) {
        val infiniteTransition = rememberInfiniteTransition(label = "sebha_glow")
        val animated by infiniteTransition.animateFloat(
            initialValue = 0.22f,
            targetValue = 0.55f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_alpha"
        )
        animated
    } else {
        0.38f
    }

    val scaleAnim = remember { Animatable(1f) }

    fun handleBeadTap() {
        if (!reducedMotion) {
            scope.launch {
                scaleAnim.animateTo(0.94f, spring(dampingRatio = 0.55f, stiffness = 560f))
                scaleAnim.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 420f))
            }
        }
        val willReachTarget = uiState.targetCount > 0 && (uiState.sessionCount + 1 >= uiState.targetCount)
        if (isVibrationEnabled) {
            FeedbackHelper.triggerVibration(context, isStrong = willReachTarget)
        }
        viewModel.onBeadTap(onTargetReached = {})
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "السبحة الإلكترونية",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "عدّاد تسبيح هادئ متزامن مع إنجازاتك اليومية",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick, modifier = Modifier.testTag("sebha_back_button")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع"
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { showResetDialog = true }, modifier = Modifier.testTag("sebha_reset_button")) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "إعادة ضبط",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            modifier = modifier.testTag("digital_sebha_screen")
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
                    alpha = 0.035f
                )

                ZikriAdaptiveContainer(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = ZikriSpacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.height(6.dp))

                            // Preset Dhikr Chips
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(ZikriSpacing.sm),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(uiState.presets) { preset ->
                                    val isSelected = uiState.currentDhikrText == preset
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { viewModel.selectPreset(preset) },
                                        label = {
                                            Text(
                                                text = preset,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        shape = RoundedCornerShape(ZikriRadius.pill),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Target Selector Segmented Pill (33, 100, 1000, حر)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val targets = listOf(
                                    33 to "٣٣",
                                    100 to "١٠٠",
                                    1000 to "١٠٠٠",
                                    0 to "حر ∞"
                                )
                                Surface(
                                    shape = RoundedCornerShape(ZikriRadius.pill),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Row(modifier = Modifier.padding(3.dp)) {
                                        targets.forEach { (targetVal, label) ->
                                            val isSelected = uiState.targetCount == targetVal
                                            Surface(
                                                onClick = { viewModel.setTarget(targetVal) },
                                                shape = RoundedCornerShape(ZikriRadius.pill),
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                modifier = Modifier.height(34.dp)
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(horizontal = 14.dp)
                                                ) {
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(ZikriSpacing.md))

                            // Current Dhikr Display in Amiri Reading Font
                            val cardShape = RoundedCornerShape(ZikriRadius.lg)
                            Card(
                                shape = cardShape,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .spiritualGlowBorder(
                                        isGlowing = isGlowing,
                                        glowColor = glowColor,
                                        baseOutline = MaterialTheme.colorScheme.outline,
                                        shape = cardShape
                                    )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = ZikriSpacing.lg, vertical = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "«${uiState.currentDhikrText}»",
                                        fontFamily = ZikriReadingFontFamily,
                                        fontSize = 21.sp,
                                        lineHeight = 36.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        // Central Tactile Sanctuary Dial
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(258.dp)
                                .scale(scaleAnim.value)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { handleBeadTap() }
                                )
                                .testTag("sebha_tap_circle")
                        ) {
                            val primaryColor = MaterialTheme.colorScheme.primary
                            val accentGold = zikriColors.accent
                            val outlineColor = MaterialTheme.colorScheme.outline
                            val target = uiState.targetCount
                            val count = uiState.sessionCount

                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val radius = size.width / 2f - 16.dp.toPx()

                                drawCircle(
                                    color = outlineColor.copy(alpha = 0.45f),
                                    radius = radius,
                                    center = center,
                                    style = Stroke(width = 5.dp.toPx())
                                )

                                if (target > 0) {
                                    val sweepAngle = (count.toFloat() / target.toFloat()).coerceIn(0f, 1f) * 360f
                                    drawArc(
                                        brush = Brush.sweepGradient(
                                            listOf(primaryColor, accentGold, primaryColor)
                                        ),
                                        startAngle = -90f,
                                        sweepAngle = sweepAngle,
                                        useCenter = false,
                                        topLeft = Offset(center.x - radius, center.y - radius),
                                        size = Size(radius * 2, radius * 2),
                                        style = Stroke(width = 6.5.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }

                                val totalBeads = 33
                                for (i in 0 until totalBeads) {
                                    val angleDeg = (i * (360f / totalBeads)) - 90f
                                    val angleRad = Math.toRadians(angleDeg.toDouble())
                                    val beadCenter = Offset(
                                        (center.x + radius * cos(angleRad)).toFloat(),
                                        (center.y + radius * sin(angleRad)).toFloat()
                                    )

                                    val isPassed = if (target > 0) {
                                        val progressFraction = count.toFloat() / target.toFloat()
                                        val beadFraction = i.toFloat() / totalBeads.toFloat()
                                        progressFraction >= beadFraction
                                    } else {
                                        (count % totalBeads) >= i
                                    }

                                    drawCircle(
                                        color = if (isPassed) {
                                            if (i % 11 == 0) accentGold else primaryColor
                                        } else {
                                            outlineColor.copy(alpha = 0.5f)
                                        },
                                        radius = if (isPassed) 4.2.dp.toPx() else 2.8.dp.toPx(),
                                        center = beadCenter
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isGlowing) 1.5.dp else 1.dp,
                                    color = if (isGlowing) glowColor.copy(alpha = pulseAlpha) else MaterialTheme.colorScheme.outline
                                ),
                                shadowElevation = 3.dp,
                                modifier = Modifier.size(198.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(ZikriSpacing.lg),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(ZikriRadius.pill),
                                        color = zikriColors.accent.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "الدورة: ${uiState.lapCount}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = zikriColors.accent,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "${uiState.sessionCount}",
                                        fontSize = 52.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center
                                    )

                                    Text(
                                        text = if (uiState.targetCount > 0) "الهدف: ${uiState.targetCount}" else "تسبيح مفتوح",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "المس الدائرة للتسبيح",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                                    )
                                }
                            }
                        }

                        // Bottom Session Summary Bar
                        Surface(
                            shape = RoundedCornerShape(ZikriRadius.lg),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = ZikriSpacing.lg)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = ZikriSpacing.lg, vertical = ZikriSpacing.md),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "إجمالي تسبيحات الجلسة",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${uiState.totalSessionCount} تسبيحة",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "محفوظ محليًا في إحصائياتك",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = uiState.showCelebration,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Card(
                        shape = RoundedCornerShape(ZikriRadius.xl),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, zikriColors.accent.copy(alpha = 0.45f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        modifier = Modifier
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
                                text = "مبارك! أتممت الدورة ${uiState.lapCount}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "أكملت ${uiState.targetCount} تسبيحة بحمد الله وفضله، وسُجّلت في وردك اليومي.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(ZikriSpacing.xl))
                            Surface(
                                onClick = { viewModel.dismissCelebration() },
                                shape = RoundedCornerShape(ZikriRadius.md),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .zikriPressScale()
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "متابعة التسبيح",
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

        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                shape = RoundedCornerShape(ZikriRadius.xl),
                title = { Text("إعادة ضبط السبحة", fontWeight = FontWeight.Bold) },
                text = { Text("هل ترغب في إعادة ضبط العداد الحالي للدورة الحالية فقط، أم تصفير الجلسة بالكامل؟") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.resetAll()
                        showResetDialog = false
                    }) {
                        Text("تصفير الكل", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        viewModel.resetSession()
                        showResetDialog = false
                    }) {
                        Text("تصفير العداد الحالي فقط")
                    }
                }
            )
        }
    }
}
