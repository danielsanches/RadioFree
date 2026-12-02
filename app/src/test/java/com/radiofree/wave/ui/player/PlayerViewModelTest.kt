package com.radiofree.wave.ui.player

import com.radiofree.wave.domain.model.PlaybackState
import com.radiofree.wave.domain.model.PlaybackStatus
import com.radiofree.wave.domain.model.Station
import com.radiofree.wave.testutil.FakePlayerController
import com.radiofree.wave.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `openSheet is ignored without station and works when station is active`() = runTest {
        val controller = FakePlayerController()
        val vm = PlayerViewModel(controller)
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }

        vm.openSheet()
        assertFalse(vm.uiState.value.isSheetOpen)

        controller.play(Station(stationUuid = "s1", name = "Jazz FM", url = "https://j.test/s"))
        vm.openSheet()
        assertTrue(vm.uiState.value.isSheetOpen)

        vm.closeSheet()
        assertFalse(vm.uiState.value.isSheetOpen)

        job.cancel()
    }

    @Test
    fun `isTrackHistoryExpanded toggles and resets automatically when station changes`() = runTest {
        val controller = FakePlayerController()
        val vm = PlayerViewModel(controller)
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }

        val station1 = Station(stationUuid = "s1", name = "One", url = "https://1.test/s")
        controller.emitState(
            PlaybackState(
                currentStation = station1,
                status = PlaybackStatus.PLAYING,
                trackHistory = listOf("Track 2", "Track 1"),
            ),
        )

        vm.openSheet()
        vm.toggleTrackHistoryExpanded()
        assertTrue(vm.uiState.value.isTrackHistoryExpanded)

        // Trocar estação deve recolher automaticamente o histórico, mantendo sheet aberto se desejado
        val station2 = Station(stationUuid = "s2", name = "Two", url = "https://2.test/s")
        controller.play(station2)
        assertFalse(vm.uiState.value.isTrackHistoryExpanded)
        assertTrue(vm.uiState.value.isSheetOpen)

        job.cancel()
    }

    @Test
    fun `stopAndClear closes sheet and delegates togglePlayPause and retry`() = runTest {
        val controller = FakePlayerController()
        val vm = PlayerViewModel(controller)
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }

        controller.play(Station(stationUuid = "s1", name = "One", url = "https://1.test/s"))
        vm.openSheet()

        vm.togglePlayPause()
        assertEquals(1, controller.toggleCalls)

        vm.retry()
        assertEquals(1, controller.retryCalls)

        vm.stopAndClear()
        assertEquals(1, controller.stopAndClearCalls)
        assertFalse(vm.uiState.value.isSheetOpen)
        assertNull(vm.uiState.value.currentStation)

        job.cancel()
    }
}
