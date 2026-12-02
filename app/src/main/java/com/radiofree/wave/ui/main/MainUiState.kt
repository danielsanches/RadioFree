package com.radiofree.wave.ui.main

import com.radiofree.wave.domain.model.AppTheme

data class MainUiState(
    val theme: AppTheme = AppTheme.DARK,
)
