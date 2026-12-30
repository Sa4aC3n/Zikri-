package com.example.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.designsystem.LocalReducedMotion
import com.example.ui.designsystem.LocalZikriColors
import com.example.ui.designsystem.ZikriSemanticColors
import com.example.ui.designsystem.rememberSystemReducedMotion
import kotlin.math.cos
import kotlin.math.sin

val LocalGlowingEnabled = compositionLocalOf { true }
val LocalGlowColor = compositionLocalOf { EmeraldGlowLight }
val LocalPaletteName = compositionLocalOf { "EMERALD" }
val LocalIsLowRamDevice = compositionLocalOf { false }

fun getPaletteColorSchemes(palette: String, darkTheme: Boolean): Pair<ColorScheme, Color> {
    return when (palette.uppercase()) {
        "GOLD" -> {
            val glow = if (darkTheme) GoldGlowDark else GoldGlowLight
            val cs = if (darkTheme) {
                darkColorScheme(
                    primary = GoldPrimaryDark,
                    onPrimary = GoldOnPrimaryDark,
                    primaryContainer = GoldContainerDark,
                    onPrimaryContainer = GoldOnContainerDark,
                    secondary = GoldSecondaryDark,
                    onSecondary = GoldOnPrimaryDark,
                    secondaryContainer = GoldContainerDark,
                    onSecondaryContainer = GoldOnContainerDark,
                    tertiary = AccentGold,
                    background = BackgroundDark,
                    onBackground = OnBackgroundDark,
                    surface = SurfaceDark,
                    onSurface = OnSurfaceDark,
                    surfaceVariant = SurfaceVariantDark,
                    onSurfaceVariant = OnSurfaceVariantDark,
                    outline = OutlineDark,
                    outlineVariant = OutlineVariantDark
                )
            } else {
                lightColorScheme(
                    primary = GoldPrimaryLight,
                    onPrimary = GoldOnPrimaryLight,
                    primaryContainer = GoldContainerLight,
                    onPrimaryContainer = GoldOnContainerLight,
                    secondary = GoldSecondaryLight,
                    onSecondary = GoldOnPrimaryLight,
                    secondaryContainer = GoldContainerLight,
                    onSecondaryContainer = GoldOnContainerLight,
                    tertiary = AccentGold,
                    background = BackgroundLight,
                    onBackground = OnBackgroundLight,
                    surface = SurfaceLight,
                    onSurface = OnSurfaceLight,
                    surfaceVariant = SurfaceVariantLight,
                    onSurfaceVariant = OnSurfaceVariantLight,
                    outline = OutlineLight,
                    outlineVariant = OutlineVariantLight
                )
            }
            Pair(cs, glow)
        }
        "SAPPHIRE" -> {
            val glow = if (darkTheme) SapphireGlowDark else SapphireGlowLight
            val cs = if (darkTheme) {
                darkColorScheme(
                    primary = SapphirePrimaryDark,
                    onPrimary = SapphireOnPrimaryDark,
                    primaryContainer = SapphireContainerDark,
                    onPrimaryContainer = SapphireOnContainerDark,
                    secondary = SapphireSecondaryDark,
                    onSecondary = SapphireOnPrimaryDark,
                    secondaryContainer = SapphireContainerDark,
                    onSecondaryContainer = SapphireOnContainerDark,
                    tertiary = AccentIndigo,
                    background = BackgroundDark,
                    onBackground = OnBackgroundDark,
                    surface = SurfaceDark,
                    onSurface = OnSurfaceDark,
                    surfaceVariant = SurfaceVariantDark,
                    onSurfaceVariant = OnSurfaceVariantDark,
                    outline = OutlineDark,
                    outlineVariant = OutlineVariantDark
                )
            } else {
                lightColorScheme(
                    primary = SapphirePrimaryLight,
                    onPrimary = SapphireOnPrimaryLight,
                    primaryContainer = SapphireContainerLight,
                    onPrimaryContainer = SapphireOnContainerLight,
                    secondary = SapphireSecondaryLight,
                    onSecondary = SapphireOnPrimaryLight,
                    secondaryContainer = SapphireContainerLight,
                    onSecondaryContainer = SapphireOnContainerLight,
                    tertiary = AccentIndigo,
                    background = BackgroundLight,
                    onBackground = OnBackgroundLight,
                    surface = SurfaceLight,
                    onSurface = OnSurfaceLight,
                    surfaceVariant = SurfaceVariantLight,
                    onSurfaceVariant = OnSurfaceVariantLight,
                    outline = OutlineLight,
                    outlineVariant = OutlineVariantLight
                )
            }
            Pair(cs, glow)
        }
        "ROSE" -> {
            val glow = if (darkTheme) RoseGlowDark else RoseGlowLight
            val cs = if (darkTheme) {
                darkColorScheme(
                    primary = RosePrimaryDark,
                    onPrimary = RoseOnPrimaryDark,
                    primaryContainer = RoseContainerDark,
                    onPrimaryContainer = RoseOnContainerDark,
                    secondary = RoseSecondaryDark,
                    onSecondary = RoseOnPrimaryDark,
                    secondaryContainer = RoseContainerDark,
                    onSecondaryContainer = RoseOnContainerDark,
                    tertiary = AccentCoral,
                    background = BackgroundDark,
                    onBackground = OnBackgroundDark,
                    surface = SurfaceDark,
                    onSurface = OnSurfaceDark,
                    surfaceVariant = SurfaceVariantDark,
                    onSurfaceVariant = OnSurfaceVariantDark,
                    outline = OutlineDark,
                    outlineVariant = OutlineVariantDark
                )
            } else {
                lightColorScheme(
                    primary = RosePrimaryLight,
                    onPrimary = RoseOnPrimaryLight,
                    primaryContainer = RoseContainerLight,
                    onPrimaryContainer = RoseOnContainerLight,
                    secondary = RoseSecondaryLight,
                    onSecondary = RoseOnPrimaryLight,
                    secondaryContainer = RoseContainerLight,
                    onSecondaryContainer = RoseOnContainerLight,
                    tertiary = AccentCoral,
                    background = BackgroundLight,
                    onBackground = OnBackgroundLight,
                    surface = SurfaceLight,
                    onSurface = OnSurfaceLight,
                    surfaceVariant = SurfaceVariantLight,
                    onSurfaceVariant = OnSurfaceVariantLight,
                    outline = OutlineLight,
                    outlineVariant = OutlineVariantLight
                )
            }
            Pair(cs, glow)
        }
        "TURQUOISE" -> {
            val glow = if (darkTheme) TurquoiseGlowDark else TurquoiseGlowLight
            val cs = if (darkTheme) {
                darkColorScheme(
                    primary = TurquoisePrimaryDark,
                    onPrimary = TurquoiseOnPrimaryDark,
                    primaryContainer = TurquoiseContainerDark,
                    onPrimaryContainer = TurquoiseOnContainerDark,
                    secondary = TurquoiseSecondaryDark,
                    onSecondary = TurquoiseOnPrimaryDark,
                    secondaryContainer = TurquoiseContainerDark,
                    onSecondaryContainer = TurquoiseOnContainerDark,
                    tertiary = TurquoiseSecondaryDark,
                    background = BackgroundDark,
                    onBackground = OnBackgroundDark,
                    surface = SurfaceDark,
                    onSurface = OnSurfaceDark,
                    surfaceVariant = SurfaceVariantDark,
                    onSurfaceVariant = OnSurfaceVariantDark,
                    outline = OutlineDark,
                    outlineVariant = OutlineVariantDark
                )
            } else {
                lightColorScheme(
                    primary = TurquoisePrimaryLight,
                    onPrimary = TurquoiseOnPrimaryLight,
                    primaryContainer = TurquoiseContainerLight,
                    onPrimaryContainer = TurquoiseOnContainerLight,
                    secondary = TurquoiseSecondaryLight,
                    onSecondary = TurquoiseOnPrimaryLight,
                    secondaryContainer = TurquoiseContainerLight,
                    onSecondaryContainer = TurquoiseOnContainerLight,
                    tertiary = TurquoiseSecondaryLight,
                    background = BackgroundLight,
                    onBackground = OnBackgroundLight,
                    surface = SurfaceLight,
                    onSurface = OnSurfaceLight,
                    surfaceVariant = SurfaceVariantLight,
                    onSurfaceVariant = OnSurfaceVariantLight,
                    outline = OutlineLight,
                    outlineVariant = OutlineVariantLight
                )
            }
            Pair(cs, glow)
        }
        else -> { // EMERALD default
            val glow = if (darkTheme) EmeraldGlowDark else EmeraldGlowLight
            val cs = if (darkTheme) {
                darkColorScheme(
                    primary = EmeraldPrimaryDark,
                    onPrimary = EmeraldOnPrimaryDark,
                    primaryContainer = EmeraldContainerDark,
                    onPrimaryContainer = EmeraldOnContainerDark,
                    secondary = EmeraldSecondaryDark,
                    onSecondary = EmeraldOnPrimaryDark,
                    secondaryContainer = EmeraldContainerDark,
                    onSecondaryContainer = EmeraldOnContainerDark,
                    tertiary = AccentEmerald,
                    background = BackgroundDark,
                    onBackground = OnBackgroundDark,
                    surface = SurfaceDark,
                    onSurface = OnSurfaceDark,
                    surfaceVariant = SurfaceVariantDark,
                    onSurfaceVariant = OnSurfaceVariantDark,
                    outline = OutlineDark,
                    outlineVariant = OutlineVariantDark
                )
            } else {
                lightColorScheme(
                    primary = EmeraldPrimaryLight,
                    onPrimary = EmeraldOnPrimaryLight,
                    primaryContainer = EmeraldContainerLight,
                    onPrimaryContainer = EmeraldOnContainerLight,
                    secondary = EmeraldSecondaryLight,
                    onSecondary = EmeraldOnPrimaryLight,
                    secondaryContainer = EmeraldContainerLight,
                    onSecondaryContainer = EmeraldOnContainerLight,
                    tertiary = AccentEmerald,
                    background = BackgroundLight,
                    onBackground = OnBackgroundLight,
                    surface = SurfaceLight,
                    onSurface = OnSurfaceLight,
                    surfaceVariant = SurfaceVariantLight,
                    onSurfaceVariant = OnSurfaceVariantLight,
                    outline = OutlineLight,
                    outlineVariant = OutlineVariantLight
                )
            }
            Pair(cs, glow)
        }
    }
}

@Composable
fun ZikriTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    palette: String = "EMERALD",
    isGlowing: Boolean = true,
    isLowRamDevice: Boolean = false,
    content: @Composable () -> Unit
) {
    val (colorScheme, glowColor) = getPaletteColorSchemes(palette, darkTheme)
    val reducedMotion = rememberSystemReducedMotion(isLowRamDevice)
    val semanticColors = ZikriSemanticColors(
        primary = colorScheme.primary,
        secondary = colorScheme.secondary,
        accent = if (darkTheme) AccentGoldDark else AccentGold,
        background = colorScheme.background,
        surface = colorScheme.surface,
        cardBackground = colorScheme.surface,
        cardGlassTint = colorScheme.primary.copy(alpha = if (darkTheme) 0.09f else 0.045f),
        primaryText = colorScheme.onSurface,
        secondaryText = colorScheme.onSurfaceVariant,
        border = colorScheme.outline,
        success = if (darkTheme) Color(0xFF34D399) else BadgeSahihGreen,
        successContainer = if (darkTheme) Color(0xFF0D3B2E) else BadgeSahihBg,
        warning = if (darkTheme) Color(0xFFFBBF24) else BadgeHasanYellow,
        warningContainer = if (darkTheme) Color(0xFF3E2A0B) else BadgeHasanBg,
        error = if (darkTheme) Color(0xFFF87171) else Color(0xFFB91C1C),
        errorContainer = if (darkTheme) Color(0xFF421417) else Color(0xFFFDECEC)
    )

    CompositionLocalProvider(
        LocalGlowingEnabled provides (isGlowing && !reducedMotion),
        LocalGlowColor provides glowColor,
        LocalPaletteName provides palette,
        LocalIsLowRamDevice provides isLowRamDevice,
        LocalReducedMotion provides reducedMotion,
        LocalZikriColors provides semanticColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

/**
 * Mathematical 8-point Islamic Star (Rub el Hizb) procedural canvas.
 * Extremely lightweight and scalable without raster blur or memory overhead.
 */
@Composable
fun IslamicArabesqueWatermark(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    alpha: Float = 0.05f
) {
    Canvas(modifier = modifier) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val radius = minOf(size.width, size.height) / 2.2f

        val path = Path()
        val numPoints = 16
        val innerRadius = radius * 0.54f

        for (i in 0 until numPoints) {
            val angle = i * (Math.PI / 8.0) - (Math.PI / 2.0)
            val r = if (i % 2 == 0) radius else innerRadius
            val x = (centerX + r * cos(angle)).toFloat()
            val y = (centerY + r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()

        drawPath(
            path = path,
            color = color.copy(alpha = alpha),
            style = Stroke(width = 1.5.dp.toPx())
        )

        // Inner circular ornament
        drawCircle(
            color = color.copy(alpha = alpha * 0.8f),
            radius = innerRadius * 0.7f,
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/**
 * Refined quiet-luxury card border:
 * Avoids loud neon wireframes in Light Mode while preserving a calm subtle sheen when glowing is on.
 */
fun Modifier.spiritualGlowBorder(
    isGlowing: Boolean,
    glowColor: Color,
    baseOutline: Color,
    shape: Shape = RoundedCornerShape(20.dp),
    strokeWidth: Dp = 0.9.dp
): Modifier = if (isGlowing) {
    this.border(
        width = strokeWidth,
        brush = Brush.linearGradient(
            colors = listOf(
                glowColor.copy(alpha = 0.28f),
                baseOutline.copy(alpha = 0.85f),
                glowColor.copy(alpha = 0.20f)
            )
        ),
        shape = shape
    )
} else {
    this.border(
        width = 0.8.dp,
        color = baseOutline.copy(alpha = 0.9f),
        shape = shape
    )
}
