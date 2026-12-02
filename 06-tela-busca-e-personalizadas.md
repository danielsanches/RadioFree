# Passo 06 — Tela de Busca e Rádios Personalizadas

## Objetivo
Implementar a tela de busca (`SearchScreen` + `SearchViewModel`) com suas duas abas: **Lista padrão** (descoberta e busca no `radio-browser.info`) e **Lista personalizada** (cadastro, edição e remoção de rádios manuais por URL).

---

## 1. Estrutura da Tela (`SearchScreen.kt`)

- `TabRow` / `PrimaryTabRow` no topo com 2 abas (espelhando `Search.razor`):
  1. **"Lista padrão"**
  2. **"Lista personalizada"**
- Trocar de aba limpa mensagens de erro transientes da aba anterior.

---

## 2. Aba 1 — Lista Padrão (`SearchDefaultTab`)

### Controles de Busca
- Campo **Nome** (placeholder `"Ex: jazz"`)
- Campo **País** (placeholder `"Ex: Brazil"`)
- Ações:
  - **Buscar:** consulta `radioBrowserClient.searchStations(name, country, limit = 50, offset = 0)`.
  - **Populares:** carrega `topclick` (com opção opcional de alternar entre mais clicadas `topclick` e mais votadas `topvote`).
  - **Limpar:** zera `name` e `country`, limpa erro e recarrega populares.
- **Carga inicial:** ao abrir a tela pela primeira vez, carrega automaticamente as 50 estações mais populares (`topclick`).

### Lista de Resultados
- Exibe contagem: `"{N} resultados"`.
- Estado de carregamento (`CircularProgressIndicator`) e banner de erro amigável caso a rede falhe.
- Cada item exibe:
  - `StationAvatar(name, favicon)`
  - Nome da estação
  - Metadados: `"{País ou —} · {Codec ou —} · {Bitrate kbps ou —}"`
  - **Botão Play/Pause de pré-escuta:** usa o **mesmo `PlayerController`** global do app *(melhoria importante sobre os múltiplos `<audio>` HTML do Blazor, evitando dois streams tocando ao mesmo tempo)*.
  - **Botão Salvar na biblioteca:**
    - Observa os UUIDs já salvos na `LibraryRepository` para mostrar estado visual ("Salvo" vs "Salvar na biblioteca") e evitar cliques redundantes ou permitir feedback claro.

---

## 3. Aba 2 — Lista Personalizada (`SearchCustomTab`)

### Formulário de Adição Manual
- Campo **Nome** (label `"Adicionar manualmente (nome)"`, placeholder `"Ex: Rádio Viola Caipira"`)
- Campo **URL de stream** (placeholder `"Ex: https://servidor/stream.mp3"`)
- Botão **"Salvar URL"**

### Regras de Validação (`StreamUrlValidator`)
- Nome em branco → erro `"Informe um nome para a estação manual."`
- URL em branco → erro `"Informe a URL do stream."`
- URL sem esquema `http://` ou `https://` válido → erro `"A URL precisa começar com http:// ou https://."`
- Ao salvar com sucesso: limpa os campos de formulário e a lista reativa (observada do Room) atualiza automaticamente.

### Lista de Rádios Personalizadas
- Contagem correta baseada em `manualStations.size`: `"{N} rádios personalizadas"` *(corrige o bug de `Search.razor:127-130` que verificava `Results.Count`)*.
- Estado vazio: `"Nenhuma rádio personalizada cadastrada."`.
- Cada item (ordenado alfabeticamente por nome) oferece:
  - Nome e URL visíveis
  - **Botão Play/Pause** via `PlayerController`
  - **Botão Editar** (abre diálogo/inline editor com Nome + URL, validando pelos mesmos critérios antes de persistir via `libraryRepository.updateManualStation`)
  - **Botão Remover** (exclui do Room e chama `playerController.stopAndClear()` se essa rádio manual estiver tocando no momento)

---

## Critério de Conclusão e Testes
1. Testes unitários do `SearchViewModel`:
   - Carga inicial dispara `topclick`.
   - `search()` filtra e atualiza contagem.
   - `clear()` limpa campos e recarrega populares.
   - `addManualStation()` rejeita nome vazio, URL vazia e URL `ftp://`/`invalid`, e aceita `http://`/`https://` limpando os inputs.
   - `deleteManualStation()` interrompe o player caso a rádio excluída seja a ativa.
2. Fluxo manual validado: buscar estação → pré-ouvir → salvar → voltar para Home → estação aparece na biblioteca.
