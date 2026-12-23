package com.semyqofu.exschool.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView

/**
 * Centralized tactile feedback helper respecting the user's haptics toggle.
 * Uses Android's built-in View haptic engine (no VIBRATE permission required).
 */
class AppHaptics(
    private val view: View?,
    val enabled: Boolean,
) {
    /** Crisp subtle tick for tabs, chips, toggles, and day pager settle. */
    fun tick() {
        if (!enabled) return
        view?.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    /** Immediate preview tick (used when turning haptics ON in Settings). */
    fun previewTick() {
        view?.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    /** Standard tactile click for buttons, cards, and actions. */
    fun click() {
        if (!enabled) return
        view?.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
    }

    /** Expressive confirmation feedback for switches and homework completion. */
    fun toggle(checked: Boolean) {
        if (!enabled) return
        val constant = if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        view?.performHapticFeedback(constant)
    }
}

val LocalAppHaptics = staticCompositionLocalOf { AppHaptics(view = null, enabled = false) }

@Composable
fun rememberAppHaptics(enabled: Boolean): AppHaptics {
    val view = LocalView.current
    return remember(view, enabled) { AppHaptics(view = view, enabled = enabled) }
}
