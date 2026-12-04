package com.yamato3010.vrchattools.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/** Feedback belongs to the user's action, so restoring or loading state stays silent. */
@Composable
internal fun <T> withSelectionHaptics(selected: T, onSelect: (T) -> Unit): (T) -> Unit {
    val feedback = LocalHapticFeedback.current
    return { value ->
        if (value != selected) feedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
        onSelect(value)
    }
}

@Composable
internal fun withToggleHaptics(checked: Boolean, onCheckedChange: (Boolean) -> Unit): (Boolean) -> Unit {
    val feedback = LocalHapticFeedback.current
    return { value ->
        if (value != checked) {
            feedback.performHapticFeedback(if (value) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
        }
        onCheckedChange(value)
    }
}
