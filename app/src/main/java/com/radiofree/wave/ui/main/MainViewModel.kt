package com.radiofree.wave.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.radiofree.wave.data.local.ThemePreferences
import com.radiofree.wave.domain.model.AppTheme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val themePreferences: ThemePreferences,
) : ViewModel() {
    val uiState: StateFlow<MainUiState> = themePreferences.themeFlow
        .map { MainUiState(theme = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = MainUiState(theme = AppTheme.DARK),
        )

    fun toggleTheme() {
        viewModelScope.launch {
            themePreferences.toggleTheme()
        }
    }
}
