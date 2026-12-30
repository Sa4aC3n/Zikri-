package com.example.ui.designsystem

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Motion & Micro-Interaction tokens inspired by Emil Kowalski's motion engineering principles:
 * - Fast, crisp ease-out entrances (never sluggish or distracting).
 * - Subtle tactile spring press feedback (0.975f) on primary interactive surfaces.
 * - Full respect for Android Reduce Motion and low-RAM devices.
 */
object ZikriMotion {
    val EaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    val EaseInOut = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

    const val DURATION_FAST = 150
    const val DURATION_STANDARD = 220
    const val DURATION_EMPHASIS = 300

    val SpringTactile = spring<Float>(
        dampingRatio = 0.74f,
        stiffness = 440f
    )

    fun screenEnter(reducedMotion: Boolean): EnterTransition {
        if (reducedMotion) return fadeIn(tween(80))
        return fadeIn(tween(DURATION_STANDARD, easing = EaseOut)) +
            slideInHorizontally(tween(DURATION_STANDARD, easing = EaseOut)) { -it / 14 }
    }

    fun screenExit(reducedMotion: Boolean): ExitTransition {
        if (reducedMotion) return fadeOut(tween(80))
        return fadeOut(tween(DURATION_FAST, easing = EaseOut))
    }

    fun screenPopEnter(reducedMotion: Boolean): EnterTransition {
        if (reducedMotion) return fadeIn(tween(80))
        return fadeIn(tween(DURATION_STANDARD, easing = EaseOut)) +
            slideInHorizontally(tween(DURATION_STANDARD, easing = EaseOut)) { it / 14 }
    }

    fun screenPopExit(reducedMotion: Boolean): ExitTransition {
        if (reducedMotion) return fadeOut(tween(80))
        return fadeOut(tween(DURATION_FAST, easing = EaseOut)) +
            slideOutHorizontally(tween(DURATION_FAST, easing = EaseOut)) { -it / 16 }
    }
}

/**
 * Subtle tactile scale feedback on press (does not delay or swallow clicks).
 * Automatically becomes a no-op when [LocalReducedMotion] is enabled.
 */
fun Modifier.zikriPressScale(
    enabled: Boolean = true,
    pressedScale: Float = 0.975f
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    if (!enabled || reducedMotion) return@composed this

    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = ZikriMotion.SpringTactile,
        label = "zikri_press_scale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(enabled) {
            awaitPointerEventScope {
                while (true) {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    waitForUpOrCancellation()
                    isPressed = false
                }
            }
        }
}
