package com.radiofree.wave

import android.app.Application
import com.radiofree.wave.di.AppContainer
import com.radiofree.wave.di.DefaultAppContainer

/**
 * Ponto de entrada do processo do aplicativo; mantém o container de dependências compartilhadas.
 */
class RadioFreeApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(applicationContext)
    }
}
