package com.yamato3010.vrchattools

import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yamato3010.vrchattools.data.OrbitViewModel
import com.yamato3010.vrchattools.ui.LocalOrbitImageLoader
import com.yamato3010.vrchattools.ui.OrbitApp
import com.yamato3010.vrchattools.ui.rememberOrbitAppState
import com.yamato3010.vrchattools.ui.theme.VrchattoolsTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HapticFeedbackTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val events = mutableListOf<HapticFeedbackType>()
    private val feedback = object : HapticFeedback {
        override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
            events += hapticFeedbackType
        }
    }

    @Before fun provideRecordingFeedback() {
        compose.completeProvisioningIfNeeded()
        val model = ViewModelProvider(compose.activity)[OrbitViewModel::class.java]
        compose.runOnUiThread {
            compose.activity.setContent {
                CompositionLocalProvider(LocalHapticFeedback provides feedback,
                    LocalOrbitImageLoader provides model.imageLoader) {
                    VrchattoolsTheme { OrbitApp(model, rememberOrbitAppState()) }
                }
            }
        }
    }

    @Test fun navigationAndFiltersOnlyPulseWhenSelectionChanges() {
        val tab = hasText("フレンド") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
        compose.runOnIdle { assertEquals(emptyList<HapticFeedbackType>(), events) }
        compose.onNode(tab).performClick()
        compose.onNode(tab).performClick()
        compose.onNodeWithText("オンライン").performClick()
        compose.onNodeWithText("オンライン").performClick()
        compose.onNodeWithText("インスタンス別").performClick()
        compose.onNodeWithText("インスタンス別").performClick()
        compose.runOnIdle {
            assertEquals(List(3) { HapticFeedbackType.SegmentTick }, events)
        }
    }

    @Test fun switchesPulseOnUserInputAndStaySilentOnProgrammaticChanges() {
        val model = ViewModelProvider(compose.activity)[OrbitViewModel::class.java]
        val initialDynamic = model.dynamicColor
        try {
            compose.onNodeWithContentDescription("設定").performClick()
            compose.runOnIdle { model.setDynamic(false) }
            compose.runOnIdle { assertEquals(emptyList<HapticFeedbackType>(), events) }
            compose.onNodeWithTag("dynamic_color_switch").performScrollTo().performClick()
            compose.onNodeWithTag("dynamic_color_switch").assertIsOn().performClick()
            compose.onNodeWithTag("dynamic_color_switch").assertIsOff()
            compose.runOnIdle {
                assertEquals(listOf(HapticFeedbackType.ToggleOn, HapticFeedbackType.ToggleOff), events)
            }
        } finally {
            compose.runOnIdle { model.setDynamic(initialDynamic) }
        }
    }
}
