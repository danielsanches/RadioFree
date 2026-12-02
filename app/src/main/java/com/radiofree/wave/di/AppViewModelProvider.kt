package com.radiofree.wave.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.viewModelFactory
import com.radiofree.wave.RadioFreeApplication

/**
 * Factory centralizada para instanciar os ViewModels consumindo o AppContainer.
 */
object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        // Os ViewModels das telas serão registrados aqui a partir do Passo 05.
    }
}

fun CreationExtras.radioFreeApplication(): RadioFreeApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as RadioFreeApplication
