package com.radiofree.wave.di

import android.content.Context
import com.radiofree.wave.data.remote.RadioBrowserClient

/**
 * Contrato do grafo de dependências da camada Model para injeção nos ViewModels.
 */
interface AppContainer {
    val radioBrowserClient: RadioBrowserClient
}

/**
 * Implementação padrão do container manual mantida no ciclo de vida da Application.
 */
class DefaultAppContainer(
    @Suppress("unused") private val appContext: Context,
) : AppContainer {
    override val radioBrowserClient: RadioBrowserClient by lazy {
        RadioBrowserClient.create()
    }
}
