package com.radiofree.wave.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.radiofree.wave.RadioFreeApplication
import com.radiofree.wave.ui.home.HomeViewModel
import com.radiofree.wave.ui.main.MainViewModel
import com.radiofree.wave.ui.player.PlayerViewModel
import com.radiofree.wave.ui.search.SearchViewModel

/**
 * Factory centralizada para instanciar os ViewModels consumindo o AppContainer.
 */
object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            val container = radioFreeApplication().container
            MainViewModel(
                themePreferences = container.themePreferences,
            )
        }
        initializer {
            val container = radioFreeApplication().container
            HomeViewModel(
                libraryRepository = container.libraryRepository,
                playerController = container.playerController,
            )
        }
        initializer {
            val container = radioFreeApplication().container
            SearchViewModel(
                radioBrowserClient = container.radioBrowserClient,
                libraryRepository = container.libraryRepository,
                playerController = container.playerController,
            )
        }
        initializer {
            val container = radioFreeApplication().container
            PlayerViewModel(
                playerController = container.playerController,
            )
        }
    }
}

fun CreationExtras.radioFreeApplication(): RadioFreeApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as RadioFreeApplication
