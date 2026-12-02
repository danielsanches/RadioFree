package com.radiofree.wave.di

import android.content.Context
import com.radiofree.wave.data.local.ShortwaveDatabase
import com.radiofree.wave.data.local.ThemePreferences
import com.radiofree.wave.data.remote.RadioBrowserClient
import com.radiofree.wave.data.repository.LibraryRepository
import com.radiofree.wave.playback.Media3PlayerController
import com.radiofree.wave.playback.PlayerController

/**
 * Contrato do grafo de dependências da camada Model para injeção nos ViewModels.
 */
interface AppContainer {
    val radioBrowserClient: RadioBrowserClient
    val libraryRepository: LibraryRepository
    val themePreferences: ThemePreferences
    val playerController: PlayerController
}

/**
 * Implementação padrão do container manual mantida no ciclo de vida da Application.
 */
class DefaultAppContainer(
    private val appContext: Context,
) : AppContainer {
    private val database: ShortwaveDatabase by lazy {
        ShortwaveDatabase.create(appContext)
    }

    override val radioBrowserClient: RadioBrowserClient by lazy {
        RadioBrowserClient.create()
    }

    override val libraryRepository: LibraryRepository by lazy {
        LibraryRepository(
            dao = database.libraryStationDao(),
            radioBrowserClient = radioBrowserClient,
        )
    }

    override val themePreferences: ThemePreferences by lazy {
        ThemePreferences.create(appContext)
    }

    override val playerController: PlayerController by lazy {
        Media3PlayerController(appContext)
    }
}
