# Passo 05 — Design System, Navegação e Tela Inicial (Biblioteca)

## Objetivo
Implementar o tema claro/escuro fiel à identidade do Radio Free Wave, a infraestrutura MVVM (`AppViewModelProvider` + `MainViewModel`), os componentes compartilhados (`TopBar`, `StationAvatar`), a navegação principal e a tela inicial (`HomeRoute` + `HomeScreen` + `HomeViewModel`) com a biblioteca de estações favoritas.

---

## 1. Infraestrutura MVVM Global (`di/` e `ui/main/`)

### `AppViewModelProvider.kt`
Factory centralizada usando `viewModelFactory { ... }` (sem Hilt) para instanciar:
- `MainViewModel(appContainer.themePreferences)`
- `HomeViewModel(appContainer.libraryRepository, appContainer.playerController)`
- `SearchViewModel(appContainer.radioBrowserClient, appContainer.libraryRepository, appContainer.playerController)`
- `PlayerViewModel(appContainer.playerController)`

### `MainViewModel` + `MainUiState`
- `data class MainUiState(val theme: AppTheme = AppTheme.DARK)`
- Observa `themePreferences.themeFlow` via `stateIn(...)` e expõe `toggleTheme()`.
- `MainActivity` / App root coleta `MainViewModel.uiState` via `collectAsStateWithLifecycle()` e repassa apenas `theme` e `onToggleTheme` para `RadioFreeTheme` e `TopBar`.

---

## 2. Design System (`ui/theme/`)

Configurar `RadioFreeTheme(darkTheme: Boolean)` usando as cores mapeadas no `00-plano-geral.md`:
- `DarkColorScheme` (padrão): fundo `#242424`, topbar `#2A2A2A`, cards/inputs `#353535`, bordas `#404040`, texto `#FFFFFF`, texto secundário `#B0B0B0`, destaque `#1A5FB4` / `#62A0EA`.
- `LightColorScheme`: fundo `#F8F9FA`, topbar/cards `#FFFFFF`, sidebar `#ECEFF1`, bordas `#DEE2E6`, texto `#212529`, texto secundário `#6C757D`, destaque `#3584E4` / `#1C5BBF`.
- Atualizar cores das barras do sistema (`enableEdgeToEdge` / status bar) de acordo com o tema selecionado.

---

## 3. Componentes Compartilhados (`ui/components/`)

### `TopBar` (`TopBar.kt` — View Stateless)
Espelha `MainLayout.razor` + `TopBarNavButtons.razor` + `ThemeToggle.razor`:
- Recebe apenas parâmetros puros (`isSearchRoute: Boolean`, `currentTheme: AppTheme`, `onNavigateToSearch: () -> Unit`, `onNavigateBack: () -> Unit`, `onToggleTheme: () -> Unit`) — sem acesso direto a `ThemePreferences`.
- **Esquerda (contextual):**
  - Na `Home`: botão `+` ("Adicionar estações") → `onNavigateToSearch()`.
  - Na `Search`: botão `<-` ("Voltar") → `onNavigateBack()`.
- **Centro:** ícone `app_icon` (28dp) + título `"Radio Free Wave"`.
- **Direita:** botão alternador de tema (ícone Sol quando escuro → `"Tema claro"`; ícone Lua quando claro → `"Tema escuro"`), disparando `onToggleTheme()`.

### `StationAvatar` (`StationAvatar.kt`)
Espelha `StationIcon.razor`:
- Caixa quadrada arredondada (`44dp` ou configurável) com fundo `stationIconBg`.
- Tenta carregar `imageUrl` via **Coil** (`AsyncImage`).
- Enquanto carrega ou em caso de erro/URL nula, exibe fallback centralizado com **iniciais**:
  - Função pura `computeStationInitials(name: String?)`:
    1. `trim()`. Se vazio → `"?"`.
    2. Quebrar por espaços (ignorando vazios).
    3. Se `>= 2` palavras → primeiro caractere alfanumérico (`isLetterOrDigit`) da 1ª e da 2ª palavra, em maiúsculo.
    4. Se `1` palavra → 2 primeiros caracteres alfanuméricos em maiúsculo (ou 1 se só houver 1, ou `"?"` se nenhum).

---

## 4. Navegação (`NavHost`)

Rotas simples com `Navigation Compose`:
- `home` → `HomeRoute`
- `search` → `SearchRoute`

O `Scaffold` principal hospeda a `TopBar` no topo, o `NavHost` no conteúdo e a `MiniPlayerRoute` / `MiniPlayerBar` (Passo 07) fixa na barra inferior quando houver estação ativa.

---

## 5. Tela Inicial MVVM (`ui/home/`)

### `HomeUiState` (`HomeUiState.kt`)
```kotlin
data class HomeUiState(
    val isLoading: Boolean = true,
    val isSyncing: Boolean = false,
    val stations: List<LibraryStation> = emptyList(),
    val playingStationUuid: String? = null,
    val errorMessage: String? = null,
)
```

### `HomeViewModel` (`HomeViewModel.kt`)
- Combina `libraryRepository.observeAll()` e `playerController.state` em `uiState: StateFlow<HomeUiState>`.
- Métodos públicos: `playStation(station: LibraryStation)`, `removeStation(uuid: String)`, `syncLibrary()`, `dismissError()`.
- Ao remover uma estação, se `uuid == playerController.state.value.currentStation?.stationUuid`, chama `playerController.stopAndClear()` (espelhando `Home.razor:177-181`).

### `HomeRoute` + `HomeScreen` (`HomeScreen.kt`)
- **`HomeRoute` (stateful):** obtém `HomeViewModel` via `viewModel(factory = AppViewModelProvider.Factory)`, coleta `uiState` com `collectAsStateWithLifecycle()` e repassa para `HomeScreen`.
- **`HomeScreen` (stateless View):** recebe `uiState: HomeUiState` e callbacks (`onPlayStation`, `onRemoveStation`, `onSync`, `onNavigateToSearch`, `onDismissError`), sem acesso direto a `LibraryRepository` ou `PlayerController`.

### Comportamento Visual
1. **Estado vazio (`stations.isEmpty() && !isLoading`):**
   - Ícone `app_icon` centralizado (`140dp`–`160dp`).
   - Título: `"Bem-vindo ao Radio Free Wave"`.
   - Subtítulo: `"Estações favoritas aparecerão aqui."`.
   - Botão pill destacado: `"Buscar estação"` → `onNavigateToSearch()`.
2. **Lista de estações (`stations.isNotEmpty()`):**
   - `PullToRefreshBox` disparando `onSync()`.
   - Cada linha exibe:
     - `StationAvatar(name, favicon)`
     - Nome da estação (`maxLines = 1`, ellipsis)
     - Subtítulo: `"{País ou —} · {Codec ou —}"`
     - Indicador sutil se `isOrphaned == true` (ex.: tag `"Indisponível no diretório"` ou ícone discreto, sem impedir tentativa de toque caso a URL ainda funcione).
     - Destaque visual (borda/cor de destaque ou ícone de som) quando `station.uuid == playingStationUuid`.
     - Botão de remover (`Delete` / lixeira, `"Remover da biblioteca"`).

---

## Critério de Conclusão e Testes
1. Testes unitários para `computeStationInitials` (vazio, 1 palavra, 2+ palavras, símbolos especiais).
2. Testes unitários para `MainViewModel`:
   - Inicia com tema padrão `DARK` e alterna/persiste ao chamar `toggleTheme()`.
3. Testes unitários para `HomeViewModel`:
   - Exibe estado vazio quando lista vem vazia.
   - Remover estação atualmente em reprodução aciona `stopAndClear()`.
   - Remover outra estação mantém reprodução atual intacta.
4. Navegação Home ↔ Busca funcional e alternância de tema escuro/claro preservada após fechar e reabrir o app.
