# Passo 06 — Tela de Busca e Rádios Personalizadas

## Objetivo
Implementar a tela de busca seguindo estritamente **MVVM** (`SearchRoute` + `SearchScreen` stateless + `SearchViewModel` + `SearchUiState`) com suas duas abas: **Lista padrão** (descoberta e busca no `radio-browser.info`) e **Lista personalizada** (cadastro, edição e remoção de rádios manuais por URL).

---

## 1. Camada ViewModel e Estado (`SearchUiState.kt` + `SearchViewModel.kt`)

### `SearchUiState` (imutável)
```kotlin
enum class SearchTab { DEFAULT, CUSTOM }

data class SearchUiState(
    val activeTab: SearchTab = SearchTab.DEFAULT,
    val nameQuery: String = "",
    val countryQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val results: List<Station> = emptyList(),
    val savedUuids: Set<String> = emptySet(),
    val playingStationUuid: String? = null,
    val isPlaying: Boolean = false,
    val manualNameInput: String = "",
    val manualUrlInput: String = "",
    val manualStations: List<LibraryStation> = emptyList(),
    val editingManualStation: LibraryStation? = null,
)
```

### `SearchViewModel`
- Injeta `RadioBrowserClient`, `LibraryRepository` e `PlayerController`.
- Observa `libraryRepository.observeAll()`, `libraryRepository.observeManualStations()` e `playerController.state` para manter `savedUuids`, `manualStations`, `playingStationUuid` e `isPlaying` sincronizados no `uiState: StateFlow<SearchUiState>`.
- No `init`, dispara automaticamente `loadPopular()`.
- Ações públicas: `selectTab`, `onNameQueryChange`, `onCountryQueryChange`, `search`, `loadPopular`, `clearSearch`, `togglePreview(station)`, `saveStation(station)`, `onManualNameChange`, `onManualUrlChange`, `addManualStation`, `startEditManual(station)`, `dismissEditManual`, `updateManualStation(uuid, name, url)`, `deleteManualStation(uuid)`.

---

## 2. Separação View (`SearchScreen.kt`)

- **`SearchRoute` (stateful):** obtém `SearchViewModel` via `viewModel(factory = AppViewModelProvider.Factory)` e coleta `uiState` com `collectAsStateWithLifecycle()`.
- **`SearchScreen`, `SearchDefaultTab` e `SearchCustomTab` (stateless):** recebem apenas `uiState: SearchUiState` e callbacks lambda, sem contato com repositórios ou `PlayerController`.
- `TabRow` / `PrimaryTabRow` no topo com 2 abas (espelhando `Search.razor`):
  1. **"Lista padrão"**
  2. **"Lista personalizada"**
- Trocar de aba via `SearchViewModel.selectTab()` limpa mensagens de erro transientes da aba anterior.

---

## 3. Aba 1 — Lista Padrão (`SearchDefaultTab`)

### Controles de Busca
- Campo **Nome** (placeholder `"Ex: jazz"`)
- Campo **País** (placeholder `"Ex: Brazil"`)
- Ações:
  - **Buscar:** `viewModel.search()` → consulta `radioBrowserClient.searchStations(name, country, limit = 50, offset = 0)`.
  - **Populares:** `viewModel.loadPopular()` → carrega `topclick` (com opção opcional de alternar entre `topclick` e `topvote`).
  - **Limpar:** `viewModel.clearSearch()` → zera `nameQuery` e `countryQuery`, limpa erro e recarrega populares.

### Lista de Resultados
- Exibe contagem: `"{N} resultados"`.
- Estado de carregamento (`CircularProgressIndicator`) e banner de erro amigável caso a rede falhe.
- Cada item exibe:
  - `StationAvatar(name, favicon)`
  - Nome da estação
  - Metadados: `"{País ou —} · {Codec ou —} · {Bitrate kbps ou —}"`
  - **Botão Play/Pause de pré-escuta:** dispara `onTogglePreview(station)` que delega ao `PlayerController` único via `SearchViewModel` *(evita múltiplos `<audio>` simultâneos como no Blazor)*.
  - **Botão Salvar na biblioteca:** usa `uiState.savedUuids` para mostrar estado visual ("Salvo" vs "Salvar na biblioteca").

---

## 4. Aba 2 — Lista Personalizada (`SearchCustomTab`)

### Formulário de Adição Manual
- Campo **Nome** (label `"Adicionar manualmente (nome)"`, placeholder `"Ex: Rádio Viola Caipira"`)
- Campo **URL de stream** (placeholder `"Ex: https://servidor/stream.mp3"`)
- Botão **"Salvar URL"**

### Regras de Validação (`StreamUrlValidator` chamado pelo `SearchViewModel`)
- Nome em branco → erro `"Informe um nome para a estação manual."`
- URL em branco → erro `"Informe a URL do stream."`
- URL sem esquema `http://` ou `https://` válido → erro `"A URL precisa começar com http:// ou https://."`
- Ao salvar com sucesso: limpa os campos de formulário e a lista reativa (observada do Room) atualiza automaticamente.

### Lista de Rádios Personalizadas
- Contagem correta baseada em `uiState.manualStations.size`: `"{N} rádios personalizadas"` *(corrige o bug de `Search.razor:127-130` que verificava `Results.Count`)*.
- Estado vazio: `"Nenhuma rádio personalizada cadastrada."`.
- Cada item (ordenado alfabeticamente por nome) oferece:
  - Nome e URL visíveis
  - **Botão Play/Pause** via `onTogglePreview(station.metadata)`
  - **Botão Editar** (gerenciado via `uiState.editingManualStation`, validando pelos mesmos critérios antes de persistir via `libraryRepository.updateManualStation`)
  - **Botão Remover** (exclui do Room e o `SearchViewModel` chama `playerController.stopAndClear()` se essa rádio manual estiver tocando no momento)

---

## Critério de Conclusão e Testes
1. Testes unitários do `SearchViewModel`:
   - Carga inicial dispara `topclick`.
   - `search()` filtra e atualiza contagem.
   - `clear()` limpa campos e recarrega populares.
   - `addManualStation()` rejeita nome vazio, URL vazia e URL `ftp://`/`invalid`, e aceita `http://`/`https://` limpando os inputs.
   - `deleteManualStation()` interrompe o player caso a rádio excluída seja a ativa.
2. Fluxo manual validado: buscar estação → pré-ouvir → salvar → voltar para Home → estação aparece na biblioteca.
