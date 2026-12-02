# Passo 04 — Motor de Áudio Nativo e Metadados ICY (Media3)

## Objetivo
Substituir o player WebView + polling HTTP de 25s por um motor de reprodução nativo robusto usando **AndroidX Media3 (`ExoPlayer` + `MediaSessionService`)**, com suporte a áudio em segundo plano, controles de mídia do sistema e captura em tempo real de metadados ICY.

---

## 1. Serviço de Reprodução (`playback/RadioPlaybackService.kt`)

Herda de `MediaSessionService` (Media3):

### Configuração do `ExoPlayer`
- **`AudioAttributes`:**
  - `usage = C.USAGE_MEDIA`
  - `contentType = C.AUDIO_CONTENT_TYPE_MUSIC`
- **Foco e Fones:** `setHandleAudioFocus(true)`, `setHandleAudioBecomingNoisy(true)` *(pausa automaticamente ao desconectar fone/Bluetooth)*.
- **Wake/Wi-Fi Lock nativo:** `setWakeMode(C.WAKE_MODE_NETWORK)` *(elimina gerenciamento manual de `PowerManager.WakeLock` e `WifiManager.WifiLock` do legado)*.
- **Formatos suportados:**
  - Streams progressivos (MP3, AAC, OGG, FLAC, Icecast/Shoutcast) via `DefaultMediaSourceFactory`.
  - Streams **HLS** (`.m3u8`) via dependência `media3-exoplayer-hls`.

### `MediaSession` e Notificação
- Criar `MediaSession.Builder(this, player).build()`.
- O `MediaSessionService` cria e gerencia automaticamente o `ForegroundService` e a notificação de mídia (Play/Pause, metadados, capa/ícone da estação, controles na tela de bloqueio e Bluetooth).
- Registrar no `AndroidManifest.xml`:
  ```xml
  <service
      android:name=".playback.RadioPlaybackService"
      android:exported="true"
      android:foregroundServiceType="mediaPlayback">
      <intent-filter>
          <action android:name="androidx.media3.session.MediaSessionService" />
      </intent-filter>
  </service>
  ```

---

## 2. Captura de Metadados ICY e Histórico (`TrackHistoryTracker.kt`)

No legado (`NowPlayingPanel.razor`), havia um polling a cada 25s abrindo uma nova conexão HTTP. Com ExoPlayer, o próprio stream entrega os frames ICY durante a reprodução:

### Regras do `TrackHistoryTracker`
1. Escutar `Player.Listener`:
   - `onMediaMetadataChanged(mediaMetadata)`: ler `mediaMetadata.title?.toString()`.
   - `onMetadata(metadata)`: inspecionar entradas `IcyInfo` para capturar `entry.title` caso ainda não tenha refletido em `mediaMetadata`.
2. **Normalização:** aplicar `.trim()`; ignorar se vazio/nulo.
3. **Deduplicação consecutiva:** se o título for igual ao primeiro item da lista (`tracks.firstOrNull()`), ignorar.
4. **Inserção e limite:** inserir no índice `0` (mais recente no topo) e manter no máximo **25 faixas** por estação (descartando as mais antigas), replicando exatamente `NowPlayingPanel.razor:182-191`.
5. **Reset ao trocar estação:** limpar a lista sempre que iniciar uma nova `Station` ou quando a reprodução for parada/limpa (`stopAndClear`).
6. **Sincronia com `MediaSession`:** atualizar o `MediaMetadata` do item atual (`artist` = nome da estação, `title` = faixa ICY atual ou nome da estação) para que a notificação e a tela de bloqueio exibam a música tocando.

---

## 3. Controlador de Reprodução — Camada Model (`PlayerController.kt`)

Singleton na camada de serviço/Model (gerenciado pelo `AppContainer`) que conecta via `MediaController.Builder` ao `SessionToken(context, ComponentName(context, RadioPlaybackService::class.java))`.

> **Fronteira MVVM:** `PlayerController` pertence à camada **Model** e é consumido exclusivamente pelos `ViewModel`s (`PlayerViewModel`, `HomeViewModel`, `SearchViewModel`), nunca diretamente pelas Views Compose.

### Estado de Domínio Exposto (`StateFlow<PlaybackState>`)
```kotlin
enum class PlaybackStatus { IDLE, BUFFERING, PLAYING, PAUSED, ERROR }

data class PlaybackState(
    val currentStation: Station? = null,
    val status: PlaybackStatus = PlaybackStatus.IDLE,
    val errorMessage: String? = null,
    val trackHistory: List<String> = emptyList(),
)
```

### Ações Públicas
- `play(station: Station)`:
  - Resolve `streamUrl = station.preferredStreamUrl`. Se nulo, define `ERROR` amigável ("URL de áudio indisponível.").
  - Reinicia `TrackHistoryTracker` para a nova estação.
  - Constrói `MediaItem` com `mediaId = station.stationUuid`, `uri = streamUrl` e `MediaMetadata` inicial (`title = station.name`, `subtitle = station.country`, `artworkUri = station.favicon?.toUri()`).
  - Chama `controller.setMediaItem(item)`, `controller.prepare()`, `controller.play()`.
- `togglePlayPause()`:
  - Se tocando → `pause()`.
  - Se pausado em stream ao vivo → `seekToDefaultPosition()` + `prepare()`/`play()` para retomar no tempo ao vivo sem atraso acumulado.
- `stopAndClear()`:
  - Chama `controller.stop()`, `controller.clearMediaItems()`, limpa `currentStation` e `trackHistory` (usado ao clicar em Stop ou ao remover da biblioteca a estação atualmente tocando).
- `retry()`:
  - Reexecuta `play(currentStation)` quando houver `currentStation`.

### Tratamento de Erros (`onPlayerError`)
Mapear exceções `PlaybackException` para mensagens legíveis em pt-BR (ex.: falha de rede/timeout, formato não suportado, stream indisponível) mantendo `currentStation` para permitir "Tentar novamente".

---

## Critério de Conclusão e Validação
1. **Testes unitários (`TrackHistoryTrackerTest`):**
   - Inserção na ordem mais recente primeiro.
   - Deduplicação de títulos repetidos consecutivos (com espaços extras).
   - Cap máximo de 25 itens.
   - Reset ao trocar de estação.
2. **Validação manual em emulador/dispositivo:**
   - Stream MP3/AAC toca com tela bloqueada e app em background.
   - Notificação de mídia aparece com controles Play/Pause funcionando.
   - Desconectar fone pausa a reprodução.
   - Stream com ICY atualiza a lista de faixas automaticamente sem segunda conexão HTTP; stream HLS reproduz normalmente.
