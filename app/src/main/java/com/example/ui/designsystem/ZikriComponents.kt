package com.example.ui.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalGlowColor
import com.example.ui.theme.LocalGlowingEnabled
import com.example.ui.theme.spiritualGlowBorder

/**
 * Centers content and constrains readable width on tablets / wide foldables
 * while taking full width on compact phones.
 */
@Composable
fun ZikriAdaptiveContainer(
    modifier: Modifier = Modifier,
    metrics: ZikriLayoutMetrics = rememberZikriLayoutMetrics(),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        val innerModifier = if (metrics.contentMaxWidth != Dp.Unspecified) {
            Modifier
                .fillMaxWidth()
                .widthIn(max = metrics.contentMaxWidth)
        } else {
            Modifier.fillMaxWidth()
        }
        Box(modifier = innerModifier, content = content)
    }
}

/**
 * Unified Design System Card with consistent corner radius, refined border/glow,
 * soft elevation, and optional subtle glass gradient accent.
 */
@Composable
fun ZikriCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = ZikriRadius.lg,
    contentPadding: PaddingValues = PaddingValues(ZikriSpacing.lg),
    useGlassAccent: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current
    val colors = LocalZikriColors.current
    val shape = RoundedCornerShape(cornerRadius)

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = colors.border,
                shape = shape
            )
    ) {
        val columnModifier = if (useGlassAccent) {
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.cardGlassTint,
                            colors.cardBackground
                        )
                    )
                )
                .padding(contentPadding)
        } else {
            Modifier
                .fillMaxWidth()
                .padding(contentPadding)
        }
        Column(modifier = columnModifier, content = content)
    }
}

/**
 * Consistent Section Header with accessibility heading semantics and optional trailing action.
 */
@Composable
fun ZikriSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val colors = LocalZikriColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics { heading() },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Spacer(modifier = Modifier.width(ZikriSpacing.sm))
            Surface(
                shape = RoundedCornerShape(ZikriRadius.sm),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                modifier = Modifier
                    .defaultMinSize(minHeight = 36.dp)
                    .clickable(onClick = onActionClick)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = ZikriSpacing.md, vertical = 6.dp)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

/**
 * Accessible Primary Button enforcing 48dp minimum touch target height.
 */
@Composable
fun ZikriPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(ZikriRadius.md),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(ZikriSpacing.sm))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Accessible Secondary Outlined Button enforcing 48dp minimum touch target height.
 */
@Composable
fun ZikriSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(ZikriRadius.md),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        modifier = modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(ZikriSpacing.sm))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Accessible Status Pill pairing icon + text + semantic tint (never color-only).
 */
@Composable
fun ZikriStatusBadge(
    label: String,
    icon: ImageVector,
    tint: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(ZikriRadius.sm),
        color = containerColor,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Unified Empty State with clear icon, title, and guidance.
 */
@Composable
fun ZikriEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalZikriColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(ZikriSpacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            modifier = Modifier.size(68.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(ZikriSpacing.lg))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.primaryText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(ZikriSpacing.sm))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.secondaryText,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Unified Loading Indicator state.
 */
@Composable
fun ZikriLoadingState(
    label: String = "جارٍ التحميل...",
    modifier: Modifier = Modifier
) {
    val colors = LocalZikriColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(ZikriSpacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            strokeWidth = 3.dp
        )
        Spacer(modifier = Modifier.height(ZikriSpacing.md))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.secondaryText
        )
    }
}

/**
 * Dynamic Reading Experience text style calculator:
 * Automatically adapts Arabic typography size & line height to the supplication length
 * while respecting user font scale, ensuring zero clipping and effortless vocalized reading.
 */
data class DynamicReadingMetrics(
    val fontSizeSp: Float,
    val lineHeightSp: Float,
    val textAlign: TextAlign
)

fun computeDynamicReadingMetrics(
    arabicText: String,
    fontScale: Float,
    isImmersionMode: Boolean = false
): DynamicReadingMetrics {
    val len = arabicText.length
    val baseSize = when {
        isImmersionMode && len <= 90 -> 26f
        isImmersionMode && len <= 220 -> 22f
        isImmersionMode -> 19f
        len <= 90 -> 23.5f
        len <= 240 -> 21f
        len <= 520 -> 19f
        else -> 17.5f
    }
    val scaledSize = (baseSize * fontScale).coerceIn(15f, 36f)
    val lineHeightRatio = if (len > 300) 1.85f else 1.78f
    val align = if (isImmersionMode || len <= 120) TextAlign.Center else TextAlign.Right
    return DynamicReadingMetrics(
        fontSizeSp = scaledSize,
        lineHeightSp = scaledSize * lineHeightRatio,
        textAlign = align
    )
}
