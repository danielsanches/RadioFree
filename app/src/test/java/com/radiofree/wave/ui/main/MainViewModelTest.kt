package com.radiofree.wave.ui.main

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.radiofree.wave.data.local.ThemePreferences
import com.radiofree.wave.domain.model.AppTheme
import com.radiofree.wave.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val tmpFolder = TemporaryFolder()

    @Test
    fun `starts in DARK theme and toggles to LIGHT`() = runTest {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { File(tmpFolder.newFolder(), "main_vm_prefs.preferences_pb") },
        )
        val prefs = ThemePreferences(dataStore)
        val vm = MainViewModel(prefs)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect()
        }

        assertEquals(AppTheme.DARK, vm.uiState.value.theme)

        vm.toggleTheme()
        val lightState = vm.uiState.first { it.theme == AppTheme.LIGHT }
        assertEquals(AppTheme.LIGHT, lightState.theme)

        vm.toggleTheme()
        val darkState = vm.uiState.first { it.theme == AppTheme.DARK }
        assertEquals(AppTheme.DARK, darkState.theme)

        collectJob.cancel()
    }
}
