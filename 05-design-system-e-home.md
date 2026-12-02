# Passo 05 — Design System, Navegação e Tela Inicial (Biblioteca)

## Objetivo
Implementar o tema claro/escuro fiel à identidade do Radio Free Wave, os componentes compartilhados (`TopBar`, `StationAvatar`), a navegação principal e a tela inicial (`HomeScreen`) com a biblioteca de estações favoritas.

---

## 1. Design System (`ui/theme/`)

Configurar `RadioFreeTheme(darkTheme: Boolean)` usando as cores mapeadas no `00-plano-geral.md`:
- `DarkColorScheme` (padrão): fundo `#242424`, topbar `#2A2A2A`, cards/inputs `#353535`, bordas `#404040`, texto `#FFFFFF`, texto secundário `#B0B0B0`, destaque `#1A5FB4` / `#62A0EA`.
- `LightColorScheme`: fundo `#F8F9FA`, topbar/cards `#FFFFFF`, sidebar `#ECEFF1`, bordas `#DEE2E6`, texto `#212529`, texto secundário `#6C757D`, destaque `#3584E4` / `#1C5BBF`.
- Atualizar cores das barras do sistema (`enableEdgeToEdge` / status bar) de acordo com o tema selecionado.

---

## 2. Componentes Compartilhados (`ui/components/`)

### `TopBar` (`TopBar.kt`)
Espelha `MainLayout.razor` + `TopBarNavButtons.razor` + `ThemeToggle.razor`:
- **Esquerda (contextual):**
  - Na `Home`: botão `+` ("Adicionar estações") → navega para `Search`.
  - Na `Search`: botão `<-` ("Voltar") → retorna para `Home`.
- **Centro:** ícone `app_icon` (28dp) + título `"Radio Free Wave"`.
- **Direita:** botão alternador de tema (ícone Sol quando escuro → `"Tema claro"`; ícone Lua quando claro → `"Tema escuro"`), conectado ao `ThemePreferences`.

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

## 3. Navegação (`NavHost`)

Rotas simples com `Navigation Compose`:
- `home` (tela inicial)
- `search` (busca e rádios personalizadas)

O `Scaffold` principal hospeda a `TopBar` no topo, o `NavHost` no conteúdo e o `MiniPlayerBar` (Passo 07) fixo na barra inferior quando houver estação ativa.

---

## 4. Tela Inicial (`ui/home/HomeScreen.kt` + `HomeViewModel.kt`)

### Estados da UI (`HomeUiState`)
- `isLoading: Boolean` (inicialmente `true` enquanto o primeiro snapshot do Room carrega)
- `isSyncing: Boolean` (para pull-to-refresh)
- `stations: List<LibraryStation>`
- `playingStationUuid: String?`
- `errorMessage: String?`

### Comportamento
1. **Estado vazio (`stations.isEmpty() && !isLoading`):**
   - Ícone `app_icon` centralizado (`140dp`–`160dp`).
   - Título: `"Bem-vindo ao Radio Free Wave"`.
   - Subtítulo: `"Estações favoritas aparecerão aqui."`.
   - Botão pill destacado: `"Buscar estação"` → navega para `search`.
2. **Lista de estações (`stations.isNotEmpty()`):**
   - `PullToRefreshBox` permitindo atualizar metadados via `libraryRepository.syncFromRadioBrowser()`.
   - Cada linha exibe:
     - `StationAvatar(name, favicon)`
     - Nome da estação (`maxLines = 1`, ellipsis)
     - Subtítulo: `"{País ou —} · {Codec ou —}"`
     - Indicador sutil se `isOrphaned == true` (ex.: tag `"Indisponível no diretório"` ou ícone discreto, sem impedir tentativa de toque caso a URL ainda funcione).
     - Destaque visual (borda/cor de destaque ou ícone de som) quando `station.uuid == playingStationUuid`.
     - Botão de remover (`Delete` / lixeira, `"Remover da biblioteca"`).
3. **Interações:**
   - **Tocar na linha:** chama `playerController.play(station.metadata)`.
   - **Tocar em remover:** remove no `LibraryRepository` e, se `station.uuid == playingStationUuid`, chama `playerController.stopAndClear()` (espelhando `Home.razor:177-181`).

---

## Critério de Conclusão e Testes
1. Testes unitários para `computeStationInitials` (vazio, 1 palavra, 2+ palavras, símbolos especiais).
2. Testes unitários para `HomeViewModel`:
   - Exibe estado vazio quando lista vem vazia.
   - Remover estação atualmente em reprodução aciona `stopAndClear()`.
   - Remover outra estação mantém reprodução atual intacta.
3. Navegação Home ↔ Busca funcional e alternância de tema escuro/claro preservada após fechar e reabrir o app.
