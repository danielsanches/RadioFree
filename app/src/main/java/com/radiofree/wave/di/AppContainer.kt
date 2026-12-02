package com.radiofree.wave.di

import android.content.Context

/**
 * Contrato do grafo de dependências da camada Model para injeção nos ViewModels.
 */
interface AppContainer

/**
 * Implementação padrão do container manual mantida no ciclo de vida da Application.
 */
class DefaultAppContainer(
    @Suppress("unused") private val appContext: Context,
) : AppContainer
