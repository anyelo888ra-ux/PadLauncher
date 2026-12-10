package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.launcher.data.preferences.LauncherPreferencesRepository
import com.example.launcher.data.siri.LocalSiriProcessor
import com.example.launcher.data.siri.SiriAction
import com.example.launcher.domain.model.SystemStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExampleRobolectricTest {

    @Test
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("PadLauncher", appName)
    }

    @Test
    fun `preferences repository persists wallpaper dark mode hidden apps and siri rules`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = LauncherPreferencesRepository(context)

        repo.setWallpaper("aurora_boreal")
        repo.setDarkMode(true)
        repo.setBrightnessFraction(0.55f)
        repo.setPackageHidden("com.android.ldstore", true)
        repo.addSiriRule("¿Quién creó este launcher?", "Fue creado en PadLauncher Open Source.")

        val freshRepo = LauncherPreferencesRepository(context)
        val loaded = freshRepo.preferences.value

        assertEquals("aurora_boreal", loaded.wallpaperId)
        assertTrue(loaded.isDarkMode)
        assertEquals(0.55f, loaded.brightnessFraction, 0.01f)
        assertTrue("com.android.ldstore" in loaded.hiddenPackages)
        assertEquals(1, loaded.siriRules.size)
        assertEquals("Fue creado en PadLauncher Open Source.", loaded.siriRules.first().answer)

        val ruleId = loaded.siriRules.first().id
        freshRepo.removeSiriRule(ruleId)
        assertTrue(freshRepo.preferences.value.siriRules.isEmpty())

        freshRepo.setPackageHidden("com.android.ldstore", false)
        assertFalse("com.android.ldstore" in freshRepo.preferences.value.hiddenPackages)
    }

    @Test
    fun `local siri processor executes built-in and trained commands`() {
        val status = SystemStatus(timeText = "09:41", dateText = "Jue, 10 dic")
        val timeReply = LocalSiriProcessor.processQuery(
            rawQuery = "¿Qué hora es?",
            trainedRules = emptyList(),
            systemStatus = status,
            installedApps = emptyList(),
        )
        assertTrue(timeReply.replyText.contains("09:41"))

        val settingsReply = LocalSiriProcessor.processQuery(
            rawQuery = "abrir ajustes",
            trainedRules = emptyList(),
            systemStatus = status,
            installedApps = emptyList(),
        )
        assertEquals(SiriAction.OpenPadSettings, settingsReply.action)
    }
}
