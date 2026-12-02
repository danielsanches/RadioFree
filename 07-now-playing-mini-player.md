# Passo 07 — Painel "Now Playing" (Mini-Player + Sheet Expansível)

## Objetivo
Implementar a experiência contínua de reprodução em todo o aplicativo seguindo **MVVM** (`PlayerViewModel` + `PlayerUiState` + Views stateless `MiniPlayerBar` e `NowPlayingSheet`), mantendo 100% de sincronia com a notificação de mídia do sistema.

---

## 1. Camada ViewModel (`ui/player/PlayerUiState.kt` + `PlayerViewModel.kt`)

### `PlayerUiState`
```kotlin
data class PlayerUiState(
    val currentStation: Station? = null,
    val status: PlaybackStatus = PlaybackStatus.IDLE,
    val errorMessage: String? = null,
    val trackHistory: List<String> = emptyList(),
    val isSheetOpen: Boolean = false,
    val isTrackHistoryExpanded: Boolean = false,
)
```

### `PlayerViewModel`
- Observa `playerController.state` (Model) e combina com estado visual local (`isSheetOpen`, `isTrackHistoryExpanded`).
- **Regra automática:** sempre que `currentStation?.stationUuid` mudar (ou virar `null`), reseta `isTrackHistoryExpanded = false` (e fecha o sheet caso `currentStation == null`).
- Ações expostas para as Views:
  - `openSheet()` / `closeSheet()`
  - `toggleTrackHistoryExpanded()`
  - `togglePlayPause()` → delega a `playerController.togglePlayPause()`
  - `stopAndClear()` → fecha sheet e delega a `playerController.stopAndClear()`
  - `retry()` → delega a `playerController.retry()`

> **Isolamento MVVM:** `MiniPlayerBar` e `NowPlayingSheet` recebem exclusivamente `PlayerUiState` + callbacks e **nunca** acessam `PlayerController` diretamente.

---

## 2. Mini-Player Fixo (`ui/player/MiniPlayerBar.kt` — View Stateless)

Renderizado via `PlayerRoute` (que coleta `PlayerViewModel.uiState` com `collectAsStateWithLifecycle()`) no `bottomBar` do `Scaffold` principal **sempre que `uiState.currentStation != null`**:

### Elementos
- `StationAvatar(station.name, station.favicon)` (`40dp`)
- Coluna central (`weight(1f)`):
  - **Linha 1:** `station.name` (negrito, 1 linha, ellipsis).
  - **Linha 2:**
    - Se `status == ERROR`: mensagem resumida de erro em cor de destaque/alerta.
    - Se `trackHistory.isNotEmpty()`: faixa ICY mais recente (`trackHistory.first()`), em 1 linha com ellipsis.
    - Caso contrário: subtítulo técnico (`"{País} · {Codec} · {Bitrate} kbps"`).
- Controles à direita:
  - Se `status == BUFFERING`: `CircularProgressIndicator` pequeno (`24dp`).
  - Botão **Play / Pause** (`48dp` de área de toque → `onTogglePlayPause()`).
- Tocar no corpo da barra chama `onOpenSheet()`.

---

## 3. Sheet Expandido (`ui/player/NowPlayingSheet.kt` — View Stateless)

`ModalBottomSheet` exibido quando `uiState.isSheetOpen == true`:

### Conteúdo
1. **Arte da Estação:**
   - `StationAvatar` ampliado (`96dp`–`120dp`) ou placeholder de rádio vetorial quando sem estação/imagem.
2. **Identificação:**
   - Nome da estação (`headlineSmall`, centralizado).
   - Subtítulo técnico: concatenação com `" · "` dos campos não-vazios (`Country`, `Codec`, `"{Bitrate} kbps"`), ou `"—"` se todos ausentes (idêntico ao `NowPlayingPanel.razor:85-96`).
3. **Estado de Erro (quando `status == ERROR`):**
   - Card/banner discreto com `errorMessage` e botão **"Tentar novamente"** (`onRetry()`).
4. **Controles Principais:**
   - Botão central grande **Play / Pause** (`onTogglePlayPause()`, ou indicador de buffering durante conexão inicial).
   - Botão secundário **Parar** (`onStopAndClear()`), que encerra a reprodução e fecha o sheet via `PlayerViewModel`.
5. **Seção "Tocando Agora / Histórico ICY":**
   - **Quando `trackHistory.isEmpty()`:**
     Exibir texto explicativo:
     `"Músicas identificadas pelos metadados do stream (ICY/Shoutcast) aparecem aqui. Streams HLS ou sem metadados podem ficar vazios."`
   - **Quando `trackHistory.isNotEmpty()`:**
     - Quando `uiState.isTrackHistoryExpanded == false`, exibe apenas a faixa mais recente (`trackHistory.take(1)`).
     - Se `trackHistory.size > 1`, exibe botão **"Exibir mais"** / **"Exibir menos"** (`onToggleTrackHistoryExpanded()`) alternando para toda a lista (até 25 faixas), replicando `NowPlayingPanel.razor:55-68`.

---

## Critério de Conclusão e Validação
1. **Testes unitários (`PlayerViewModelTest`):**
   - Abre e fecha o sheet corretamente (`openSheet` / `closeSheet`).
   - Alterna `isTrackHistoryExpanded` e reseta automaticamente para `false` ao trocar de estação.
   - `stopAndClear()` fecha o sheet e limpa o estado via `PlayerController`.
   - Delega `togglePlayPause()` e `retry()`.
2. Mini-player aparece imediatamente ao iniciar reprodução tanto na `Home` quanto em qualquer aba da `Search` (e desaparece ao chamar `stopAndClear()`).
3. Alterar Play/Pause pela notificação do Android ou fone Bluetooth reflete instantaneamente no Mini-Player e no Sheet expandido.
4. Botão "Exibir mais / Exibir menos" exibe até 25 faixas em ordem decrescente de chegada.
5. Streams sem URL ou offline exibem erro claro e permitem "Tentar novamente" sem travar a UI.
