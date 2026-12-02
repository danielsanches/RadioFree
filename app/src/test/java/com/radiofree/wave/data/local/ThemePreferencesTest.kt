package com.radiofree.wave.data.local

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.radiofree.wave.domain.model.AppTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ThemePreferencesTest {
    @get:Rule
    val tmpFolder = TemporaryFolder()

    @Test
    fun `defaults to DARK and persists theme toggles`() = runTest {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { File(tmpFolder.newFolder(), "prefs.preferences_pb") },
        )
        val prefs = ThemePreferences(dataStore)

        assertEquals(AppTheme.DARK, prefs.themeFlow.first())

        prefs.toggleTheme()
        assertEquals(AppTheme.LIGHT, prefs.themeFlow.first())

        prefs.toggleTheme()
        assertEquals(AppTheme.DARK, prefs.themeFlow.first())

        prefs.setTheme(AppTheme.LIGHT)
        assertEquals(AppTheme.LIGHT, prefs.themeFlow.first())
    }
}
