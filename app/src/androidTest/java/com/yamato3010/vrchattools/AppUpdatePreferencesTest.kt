package com.yamato3010.vrchattools

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yamato3010.vrchattools.data.AppUpdatePreferences
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppUpdatePreferencesTest {
    // Use the test APK's preferences so the user's update settings are untouched.
    private val context = InstrumentationRegistry.getInstrumentation().context

    @Before
    @After
    fun clearPreferences() {
        context.getSharedPreferences("app_updates", 0).edit().clear().commit()
    }

    @Test fun automaticChecksDefaultToEnabledAndPersistWhenDisabled() {
        val preferences = AppUpdatePreferences(context)
        assertTrue(preferences.automaticChecks)
        preferences.updateAutomaticChecks(false)

        val restored = AppUpdatePreferences(context)
        assertFalse(restored.automaticChecks)
        assertFalse(restored.shouldNotify(2))
        restored.updateAutomaticChecks(true)
        assertTrue(AppUpdatePreferences(context).shouldNotify(2))
    }

    @Test fun skippedVersionPersistsAndOnlySuppressesThatVersion() {
        AppUpdatePreferences(context).skipVersion(2)

        val restored = AppUpdatePreferences(context)
        assertFalse(restored.shouldNotify(2))
        assertTrue(restored.shouldNotify(3))
    }

    @Test fun reenablingAutomaticChecksPreservesSkippedVersion() {
        val preferences = AppUpdatePreferences(context)
        preferences.skipVersion(2)
        preferences.updateAutomaticChecks(false)
        preferences.updateAutomaticChecks(true)

        val restored = AppUpdatePreferences(context)
        assertFalse(restored.shouldNotify(2))
        assertTrue(restored.shouldNotify(3))
    }
}
