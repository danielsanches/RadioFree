# Passo 08 — Polimento, Permissões Android 13+ e Validação Final

## Objetivo
Finalizar requisitos de qualidade para uso real e release no Android, cobrindo permissões em runtime, resiliência de rede, configuração de R8/ProGuard e roteiro completo de verificação.

---

## 1. Permissão `POST_NOTIFICATIONS` (Android 13+ / API 33+)
- No Android 13+, a notificação do `MediaSessionService` só fica visível na bandeja se `POST_NOTIFICATIONS` for concedida.
- **Fluxo não-bloqueante:**
  - Na primeira vez que o usuário iniciar a reprodução de uma rádio (ou via prompt único educado na primeira sessão), verificar `ContextCompat.checkSelfPermission(..., POST_NOTIFICATIONS)`.
  - Se não concedida, disparar `rememberLauncherForActivityResult(RequestPermission())`.
  - **Nunca bloquear a reprodução** caso o usuário recuse: o áudio continua tocando normalmente, e o usuário pode ativar depois nas configurações se desejar a notificação visível.

---

## 2. Resiliência, Ciclo de Vida e Build Release

### Ciclo de Vida e Conectividade
- Rotação de tela / mudança de tema do sistema preservam o estado da UI via `ViewModel` + `StateFlow` (`SavedStateHandle` opcional caso seja necessário sobreviver a *process death* no futuro), sem reiniciar o `PlayerController` nem interromper o `RadioPlaybackService` (porque o `AppContainer` vive na `Application` e o serviço é `MediaSessionService`).
- Verificar comportamento ao perder internet durante reprodução: `ExoPlayer` dispara erro → UI exibe mensagem clara + botão **"Tentar novamente"** no Sheet/Mini-Player.
- Garantir estado visual consistente ao abrir o app enquanto o serviço já estiver rodando em segundo plano (`MediaController` reconecta e restaura `currentStation` e estado de Play/Pause).

### ProGuard / R8 (`proguard-rules.pro`)
Para `isMinifyEnabled = true` no build `release`:
- Manter classes `@Serializable` do `data/remote/` (Kotlinx Serialization).
- Manter interfaces `Retrofit` e anotações.
- Manter regras padrão do Room e Media3 (já incluídas via AAR consumer rules, mas validar no APK release).

---

## 3. Legado em `D:\GIt\RadioNet` (Referência)
- O projeto `mobile/` (Capacitor) em `D:\GIt\RadioNet` não precisa ser alterado durante o desenvolvimento do app nativo em `D:\GIt\RadioFree`.
- Só considerar arquivamento ou remoção do wrapper Capacitor depois que todos os testes do checklist abaixo estiverem aprovados no app nativo.

---

## 4. Checklist de Validação Final

### Verificações Automatizadas
- [x] `./gradlew testDebugUnitTest` — 100% dos testes unitários passando:
  - Parsing e filtro `RadioBrowserClient` + cache TTL (`MockWebServer`)
  - Validação de URLs manuais (`StreamUrlValidator`)
  - DAO / `LibraryRepository` (CRUD + `syncFromRadioBrowser` ignorando `isLocal`)
  - `TrackHistoryTracker` (deduplicação + cap 25 + reset)
  - `computeStationInitials`
  - `MainViewModelTest`, `HomeViewModelTest`, `SearchViewModelTest` e `PlayerViewModelTest`
- [x] `./gradlew assembleDebug` — APK debug gerado sem warnings críticos.
- [x] `./gradlew assembleRelease` — build release (com R8 se habilitado) compilando sem erros.

### Roteiro Manual em Emulador / Dispositivo Físico
1. **Primeira abertura (vazio):** app abre no tema escuro, exibe tela de boas-vindas e botão "Buscar estação".
2. **Busca e populares:** abrir Busca carrega top 50 populares; pesquisar por nome (ex.: `"jazz"`) e país (ex.: `"Brazil"`) retorna resultados; "Limpar" restaura populares.
3. **Pré-escuta e duplicidade:** dar play em uma estação na Busca inicia o áudio; dar play em outra substitui corretamente sem tocar duas juntas.
4. **Favoritar e Home:** salvar estação na Busca → voltar → aparece na Home com avatar (ou iniciais).
5. **Rádio personalizada:** abrir aba "Lista personalizada" → validar erros para campos inválidos → cadastrar URL `http://` e `https://` → editar → reproduzir → aparecer na Home → excluir.
6. **Background e Lockscreen:** bloquear a tela e sair do app → rádio continua tocando sem engasgos; notificação permite Pausar e Retomar.
7. **Becoming Noisy:** desconectar fone de ouvido/Bluetooth → reprodução pausa automaticamente.
8. **Metadados ICY:** sintonizar rádio com Shoutcast/ICY → faixa aparece no Mini-Player, no Sheet expandido e na notificação; botão "Exibir mais / Exibir menos" funciona quando há > 1 faixa.
9. **Sync da biblioteca:** pull-to-refresh na Home atualiza metadados sem apagar estações locais (`isLocal`).
10. **Tema Claro/Escuro:** alternar tema na barra superior, fechar completamente o app e reabrir → tema escolhido permanece ativo.
