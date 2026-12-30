package com.example.ui.designsystem

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Strict 4dp-grid spacing scale shared across all Zikri screens and components.
 */
object ZikriSpacing {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp
    val xxxl: Dp = 32.dp
    val huge: Dp = 40.dp
}

/**
 * Consistent corner-radius tokens for cards, dialogs, pills, and buttons.
 */
object ZikriRadius {
    val sm: Dp = 10.dp
    val md: Dp = 14.dp
    val lg: Dp = 20.dp
    val xl: Dp = 26.dp
    val xxl: Dp = 26.dp
    val pill: Dp = 999.dp
}

/**
 * Controlled elevation tokens favoring hairline borders over heavy shadows.
 */
object ZikriElevation {
    val none: Dp = 0.dp
    val subtle: Dp = 1.dp
    val raised: Dp = 3.dp
    val modal: Dp = 8.dp
}

/**
 * Semantic Color Tokens for Zikri Design System (Light & Dark aware).
 */
@Immutable
data class ZikriSemanticColors(
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val background: Color,
    val surface: Color,
    val cardBackground: Color,
    val cardGlassTint: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val border: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val error: Color,
    val errorContainer: Color
)

val LocalZikriColors = compositionLocalOf {
    ZikriSemanticColors(
        primary = Color(0xFF0F766E),
        secondary = Color(0xFF059669),
        accent = Color(0xFF0284C7),
        background = Color(0xFFF7FAF9),
        surface = Color(0xFFFFFFFF),
        cardBackground = Color(0xFFFFFFFF),
        cardGlassTint = Color(0x140F766E),
        primaryText = Color(0xFF0F172A),
        secondaryText = Color(0xFF475569),
        border = Color(0xFFE2E8F0),
        success = Color(0xFF059669),
        successContainer = Color(0xFFD1FAE5),
        warning = Color(0xFFD97706),
        warningContainer = Color(0xFFFEF3C7),
        error = Color(0xFFDC2626),
        errorContainer = Color(0xFFFEE2E2)
    )
}

/**
 * True when either the device is a low-RAM device or the user enabled
 * "Remove animations" in Android Accessibility settings.
 */
val LocalReducedMotion = compositionLocalOf { false }

enum class ZikriWindowSizeClass {
    COMPACT,
    MEDIUM,
    EXPANDED
}

@Immutable
data class ZikriLayoutMetrics(
    val windowSizeClass: ZikriWindowSizeClass,
    val screenWidthDp: Int,
    val horizontalPadding: Dp,
    val contentMaxWidth: Dp,
    val categoryColumns: Int,
    val quickAccessColumns: Int,
    val useNavigationRail: Boolean
) {
    val isTabletOrWide: Boolean
        get() = windowSizeClass != ZikriWindowSizeClass.COMPACT
}

@Composable
fun rememberZikriLayoutMetrics(): ZikriLayoutMetrics {
    val widthDp = LocalConfiguration.current.screenWidthDp
    return remember(widthDp) {
        when {
            widthDp >= 840 -> ZikriLayoutMetrics(
                windowSizeClass = ZikriWindowSizeClass.EXPANDED,
                screenWidthDp = widthDp,
                horizontalPadding = ZikriSpacing.xxxl,
                contentMaxWidth = 980.dp,
                categoryColumns = 4,
                quickAccessColumns = 4,
                useNavigationRail = true
            )
            widthDp >= 600 -> ZikriLayoutMetrics(
                windowSizeClass = ZikriWindowSizeClass.MEDIUM,
                screenWidthDp = widthDp,
                horizontalPadding = ZikriSpacing.xxl,
                contentMaxWidth = 760.dp,
                categoryColumns = 3,
                quickAccessColumns = 4,
                useNavigationRail = true
            )
            else -> ZikriLayoutMetrics(
                windowSizeClass = ZikriWindowSizeClass.COMPACT,
                screenWidthDp = widthDp,
                horizontalPadding = ZikriSpacing.lg,
                contentMaxWidth = Dp.Unspecified,
                categoryColumns = 2,
                quickAccessColumns = 2,
                useNavigationRail = false
            )
        }
    }
}

@Composable
fun rememberSystemReducedMotion(isLowRamDevice: Boolean): Boolean {
    val context = LocalContext.current
    return remember(context, isLowRamDevice) {
        if (isLowRamDevice) return@remember true
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        }.getOrDefault(1f)
        scale == 0f
    }
}
