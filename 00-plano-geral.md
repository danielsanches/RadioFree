# Plano Geral — Radio Free Wave (Android Nativo)

## 1. Visão Geral e Origem

Este conjunto de documentos define o plano técnico completo para criar a versão **Android nativa** do aplicativo **Radio Free Wave** (`RadioFreeWave`), migrando e evoluindo a aplicação originalmente implementada em `D:\GIt\RadioNet` (.NET 8 + Blazor WebAssembly + wrapper Capacitor/WebView).

O aplicativo nativo será **100% standalone** no dispositivo Android, comunicando-se diretamente com a API pública do `radio-browser.info`, persistindo a biblioteca local em SQLite (Room) e reproduzindo áudio em segundo plano com infraestrutura oficial de mídia do Android.

---

## 2. Decisões Arquiteturais (`/pragmatic-programmer`)

- **Nível de risco:** **Alto** — criação de uma nova base de código nativa (decisão arquitetural, persistência local, serviço de reprodução em segundo plano e integração de mídia do sistema).
- **Princípio orientador:** Solução simples, reversível, testável e sem *over-engineering* (sem multi-módulo prematuro nem DI complexa antes de haver necessidade real).

### 2.1 Stack Tecnológica Recomendada

| Camada | Escolha | Justificativa |
|---|---|---|
| Arquitetura & Estado | **MVVM + Fluxo Unidirecional de Dados (UDF)** | Separação estrita entre **Model**, **ViewModel** (`StateFlow<*UiState>`) e **View** Compose (`collectAsStateWithLifecycle()`), garantindo testabilidade sem depender de UI. |
| Linguagem & UI | **Kotlin + Jetpack Compose + Material 3** | Padrão oficial moderno do Android, componentes stateless orientados a estado e suporte direto à paleta claro/escuro. |
| Áudio & Background | **AndroidX Media3 (`ExoPlayer` + `MediaSessionService` + `media3-exoplayer-hls`)** | Substitui o `<audio>` em WebView e elimina o polling HTTP de 25s para metadados ICY. |
| Rede | **OkHttp + Retrofit + Kotlinx Serialization** | Consumo direto da API `radio-browser.info` com tipagem forte, timeouts e fallback de mirrors. |
| Persistência | **Room (SQLite)** + **Preferences DataStore** | Room armazena estações salvas/manuais; DataStore armazena tema (`DARK`/`LIGHT`) e preferências simples. |
| Imagens | **Coil (`coil-compose`)** | Carregamento assíncrono de favicons com cache em disco/memória e fallback para iniciais. |
| Injeção de Dependência | **Container manual (`AppContainer` + `AppViewModelProvider`)** | Módulo único (`:app`) com `viewModelFactory`, zero boilerplate de Hilt/Kapt, 100% testável via construtor. |

### 2.2 Arquitetura MVVM + Fluxo Unidirecional de Dados (UDF)

O projeto segue o padrão **MVVM (Model–View–ViewModel)** recomendado pelo Android Jetpack, com fronteiras rígidas:

1. **Model (`domain/` + `data/` + `playback/`):**
   - Contém modelos de domínio (`Station`, `LibraryStation`, `PlaybackState`, `AppTheme`), regras puras (`StreamUrlValidator`), fontes de dados (`RadioBrowserClient`, `LibraryStationDao`, `ThemePreferences`), repositórios (`LibraryRepository`) e motor de áudio (`RadioPlaybackService`, `PlayerController`, `TrackHistoryTracker`).
   - Não possui dependência de Compose ou `ViewModel`.
2. **ViewModel (`ui/*/*ViewModel.kt` + `*UiState.kt`):**
   - `MainViewModel`: observa `ThemePreferences`, expõe `StateFlow<MainUiState>` e trata `toggleTheme()`.
   - `HomeViewModel`: combina `LibraryRepository` + `PlayerController`, expõe `StateFlow<HomeUiState>` e trata reprodução, remoção e sincronização.
   - `SearchViewModel`: combina `RadioBrowserClient` + `LibraryRepository` + `PlayerController`, expõe `StateFlow<SearchUiState>` para ambas as abas e trata busca, pré-escuta, favoritos e CRUD manual.
   - `PlayerViewModel`: observa `PlayerController.state`, gerencia estado visual do player (`isSheetOpen`, `isTrackHistoryExpanded` com reset automático ao trocar estação), expõe `StateFlow<PlayerUiState>` e delega ações (`togglePlayPause()`, `stopAndClear()`, `retry()`).
   - Instanciados via `AppViewModelProvider.Factory` (`viewModelFactory { initializer { ... } }`) consumindo dependências do `AppContainer`.
3. **View (`ui/*/*Route` + `*Screen` / Componentes Compose):**
   - **Regra de isolamento:** Composables **nunca** acessam `LibraryRepository`, `RadioBrowserClient`, `ThemePreferences` ou `PlayerController` diretamente.
   - Padrão **`*Route` + `*Screen` stateless**:
     - `*Route` (stateful): obtém o `ViewModel` via `AppViewModelProvider.Factory` e coleta o estado com `collectAsStateWithLifecycle()`.
     - `*Screen` / componentes (stateless): recebem apenas `*UiState` imutável e callbacks lambda (`() -> Unit`), facilitando Previews e testes de UI.

### 2.3 Por que Media3 Resolve as Limitações do Wrapper Capacitor

No app legado (`mobile/android/.../MainActivity.java` e `AudioPlaybackService.java`):
1. O áudio tocava dentro do `<audio>` do WebView, exigindo gerenciamento manual de `WakeLock` e `WifiLock` e um `Service` sem `MediaSession`.
2. Para obter a música atual (`StreamTitle`), era necessário abrir uma segunda conexão HTTP por polling a cada 25 segundos.

Com **Media3 (`ExoPlayer` + `MediaSessionService`)**:
- Metadados **ICY/Shoutcast** chegam em tempo real no próprio stream via `Player.Listener` (`onMediaMetadataChanged` / `onMetadata`), sem segunda conexão nem polling.
- Suporte nativo a **MP3, AAC, OGG, Icecast/Shoutcast e HLS**.
- **Foreground Service, Notificação de mídia, tela de bloqueio, botões Bluetooth/fone, Audio Focus, pausa ao desconectar fone (`handleAudioBecomingNoisy`) e `WAKE_MODE_NETWORK`** são gerenciados nativamente.

---

## 3. Identidade Visual e Paleta de Cores

Extraída diretamente de `ShortwaveNet.Client/wwwroot/app.css` (tema padrão **Escuro**, com alternância manual persistida para **Claro**):

### Tema Claro
- `background`: `#F8F9FA`
- `surface` / `topbar` / `card`: `#FFFFFF`
- `surfaceVariant` (sidebar/cards secundários): `#ECEFF1`
- `border`: `#DEE2E6`
- `borderSubtle`: `#E9ECEF`
- `textPrimary`: `#212529`
- `textMuted`: `#6C757D`
- `primary` (`accent`): `#3584E4`
- `primaryHover`: `#1C5BBF`
- `primaryContainer`: `#E7F1FF`
- `stationIconBg`: `#F1F3F5`
- `stationFallbackText`: `#495057`

### Tema Escuro (Padrão)
- `background`: `#242424`
- `topbar`: `#2A2A2A`
- `surfaceVariant`: `#2E2E2E`
- `card` / `input`: `#353535`
- `cardHover`: `#3D3D3D`
- `border`: `#404040`
- `borderSubtle`: `#383838`
- `textPrimary`: `#FFFFFF`
- `textMuted`: `#B0B0B0`
- `primary`: `#1A5FB4`
- `primaryLight` / `topbarIcon`: `#62A0EA`
- `stationIconBg`: `#2E2E2E`
- `stationFallbackText`: `#B0B0B0`

---

## 4. Estrutura de Pacotes Sugerida

Base package configurável no Passo 1 (`com.radionet.shortwavenet` para manter compatibilidade com o ID atual ou `com.radiofree.wave` para nova identidade):

```text
app/src/main/java/<base_package>/
├── RadioFreeApplication.kt
├── MainActivity.kt
├── di/
│   ├── AppContainer.kt
│   └── AppViewModelProvider.kt
├── domain/
│   └── model/
│       ├── Station.kt
│       ├── LibraryStation.kt
│       └── PlaybackState.kt
├── data/
│   ├── remote/
│   │   ├── RadioBrowserApi.kt
│   │   ├── RadioBrowserStationDto.kt
│   │   ├── RadioBrowserClient.kt
│   │   └── ResponseCache.kt
│   ├── local/
│   │   ├── ShortwaveDatabase.kt
│   │   ├── LibraryStationEntity.kt
│   │   ├── LibraryStationDao.kt
│   │   └── ThemePreferences.kt
│   └── repository/
│       └── LibraryRepository.kt
├── playback/
│   ├── RadioPlaybackService.kt
│   ├── PlayerController.kt
│   └── TrackHistoryTracker.kt
└── ui/
    ├── theme/
    │   ├── Color.kt
    │   ├── Theme.kt
    │   └── Type.kt
    ├── components/
    │   ├── TopBar.kt
    │   └── StationAvatar.kt
    ├── main/
    │   ├── MainUiState.kt
    │   └── MainViewModel.kt
    ├── home/
    │   ├── HomeUiState.kt
    │   ├── HomeScreen.kt
    │   └── HomeViewModel.kt
    ├── search/
    │   ├── SearchUiState.kt
    │   ├── SearchScreen.kt
    │   └── SearchViewModel.kt
    └── player/
        ├── PlayerUiState.kt
        ├── PlayerViewModel.kt
        ├── MiniPlayerBar.kt
        └── NowPlayingSheet.kt
```

---

## 5. Decisões Pendentes de Confirmação (Antes de Codificar o Passo 1)

1. **`applicationId` final:** manter `com.radionet.shortwavenet` ou adotar um novo (ex.: `com.radiofree.wave`)?
2. **`minSdk`:** `26` (Android 8.0+, recomendado) ou `24` (Android 7.0+)?
3. **Android Auto:** permanece fora do MVP inicial (usando `MediaSessionService` simples) ou estruturar `MediaLibraryService` já no Passo 4?

---

## 6. Índice de Execução (Checklist)

- [x] [01-bootstrap-projeto.md](./01-bootstrap-projeto.md) — Estrutura Gradle, dependências, manifesto, rede cleartext e ícones.
- [x] [02-dominio-rede-e-cache.md](./02-dominio-rede-e-cache.md) — Modelos, cliente `radio-browser.info`, cache TTL e validação de URLs.
- [ ] [03-persistencia-local.md](./03-persistencia-local.md) — Banco Room, `LibraryRepository`, sync e `ThemePreferences` (DataStore).
- [ ] [04-motor-audio-media3.md](./04-motor-audio-media3.md) — `ExoPlayer`, `MediaSessionService`, histórico ICY e `PlayerController`.
- [ ] [05-design-system-e-home.md](./05-design-system-e-home.md) — Tema claro/escuro, `StationAvatar`, navegação e `HomeScreen`.
- [ ] [06-tela-busca-e-personalizadas.md](./06-tela-busca-e-personalizadas.md) — Abas "Lista padrão" e "Lista personalizada" (CRUD manual).
- [ ] [07-now-playing-mini-player.md](./07-now-playing-mini-player.md) — Mini-player fixo e `ModalBottomSheet` expansível com histórico ICY.
- [ ] [08-polimento-e-validacao.md](./08-polimento-e-validacao.md) — Permissão `POST_NOTIFICATIONS`, R8/ProGuard, testes e validação em device.

---

## 7. Fora de Escopo no MVP e Bugs do Legado a Evitar

### Fora de Escopo no MVP
- Android Auto (`MediaLibraryService`), Chromecast/Cast, Sleep Timer, gravação de streams e backend ASP.NET próprio.

### Bugs Conhecidos no Legado (Não Replicar)
1. **Contagem na aba personalizada (`Search.razor:127-130`):** o código Blazor verifica `Results.Count > 0` para exibir a contagem de `ManualStations`. No app nativo, a contagem da aba personalizada deve usar exclusivamente `manualStations.size`.
2. **Sync enviando estações locais (`BrowserStorageLibraryRepository.cs:56`):** o repositório web/Capacitor envia UUIDs `local-*` para o endpoint `byuuid`. No app nativo, seguir a regra correta do `LibraryService.cs`: filtrar apenas estações com `isLocal == false` antes de chamar `stations/byuuid`.
