# Passo 07 — Painel "Now Playing" (Mini-Player + Sheet Expansível)

## Objetivo
Implementar a experiência contínua de reprodução em todo o aplicativo por meio de um **Mini-Player fixo no rodapé** e um **ModalBottomSheet expansível** com controles completos e histórico de faixas ICY, mantendo 100% de sincronia com a notificação de mídia do sistema.

---

## 1. Mini-Player Fixo (`ui/player/MiniPlayerBar.kt`)

Exibido no `bottomBar` do `Scaffold` principal **sempre que `playbackState.currentStation != null`**:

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
  - Botão **Play / Pause** (`48dp` de área de toque).
- Tocar no corpo da barra abre o `NowPlayingSheet`.

---

## 2. Sheet Expandido (`ui/player/NowPlayingSheet.kt`)

`ModalBottomSheet` exibido ao tocar no `MiniPlayerBar`:

### Conteúdo
1. **Arte da Estação:**
   - `StationAvatar` ampliado (`96dp`–`120dp`) ou placeholder de rádio vetorial quando sem estação/imagem.
2. **Identificação:**
   - Nome da estação (`headlineSmall`, centralizado).
   - Subtítulo técnico: concatenação com `" · "` dos campos não-vazios (`Country`, `Codec`, `"{Bitrate} kbps"`), ou `"—"` se todos ausentes (idêntico ao `NowPlayingPanel.razor:85-96`).
3. **Estado de Erro (quando `status == ERROR`):**
   - Card/banner discreto com `errorMessage` e botão **"Tentar novamente"** (`playerController.retry()`).
4. **Controles Principais:**
   - Botão central grande **Play / Pause** (ou indicador de buffering durante conexão inicial).
   - Botão secundário **Parar** (`playerController.stopAndClear()`), fechando o sheet.
5. **Seção "Tocando Agora / Histórico ICY":**
   - **Quando `trackHistory.isEmpty()`:**
     Exibir texto explicativo:
     `"Músicas identificadas pelos metadados do stream (ICY/Shoutcast) aparecem aqui. Streams HLS ou sem metadados podem ficar vazios."`
   - **Quando `trackHistory.isNotEmpty()`:**
     - Por padrão (`expanded = false`), exibe apenas a faixa mais recente (`trackHistory.take(1)`).
     - Se `trackHistory.size > 1`, exibe botão **"Exibir mais"** / **"Exibir menos"** alternando para toda a lista (até 25 faixas), replicando `NowPlayingPanel.razor:55-68`.
     - Resetar `expanded = false` automaticamente quando `currentStation.stationUuid` mudar.

---

## Critério de Conclusão e Validação
1. Mini-player aparece imediatamente ao iniciar reprodução tanto na `Home` quanto em qualquer aba da `Search` (e desaparece ao chamar `stopAndClear()`).
2. Alterar Play/Pause pela notificação do Android ou fone Bluetooth reflete instantaneamente no Mini-Player e no Sheet expandido.
3. Botão "Exibir mais / Exibir menos" exibe até 25 faixas em ordem decrescente de chegada.
4. Streams sem URL ou offline exibem erro claro e permitem "Tentar novamente" sem travar a UI.
