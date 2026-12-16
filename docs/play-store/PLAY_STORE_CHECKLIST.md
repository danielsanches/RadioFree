# Checklist de Publicação na Google Play Store — Radio Free Wave

## 1. Pacote de Release (`.aab`)
- **Arquivo gerado:** `app/build/outputs/bundle/release/app-release.aab`
- **Package Name (`applicationId`):** `com.radiofree.wave`
- **Versão atual:** `versionCode = 1` / `versionName = "1.0.0"`
- **SDKs:** `minSdk = 26` (Android 8.0+) / `compileSdk = 36` / `targetSdk = 36`
- **Otimização:** R8 (`isMinifyEnabled = true`) e `isShrinkResources = true` ativos.
- **Símbolos de desofuscação (opcional, recomendado):** `app/build/outputs/mapping/release/mapping.txt` — faça upload no Play Console (em **App Bundle Explorer** ou ao enviar a versão) para desofuscar stacktraces de crash.
- **Compatibilidade 16 KB page size:** verificada no `.aab` — as bibliotecas nativas 64-bit empacotadas pelas dependências AndroidX (`libandroidx.graphics.path.so` e `libdatastore_shared_counter.so` em `arm64-v8a` e `x86_64`) possuem todos os segmentos `PT_LOAD` alinhados em `0x4000` (16384 bytes / 16 KB).
- **Assinatura:** upload keystore PKCS12 gerada localmente em `keystore/radiofree-release.jks` (`alias = radiofree`) configurada via `keystore.properties` (ambos protegidos fora do Git via `.gitignore`).
- **Comando para regerar no futuro** (sempre incrementando `versionCode` em `app/build.gradle.kts` antes de novo upload):
  ```powershell
  .\gradlew.bat testDebugUnitTest lintRelease bundleRelease
  ```

> **Backup obrigatório:** guarde cópias seguras de `keystore/radiofree-release.jks` e `keystore.properties` fora do projeto (nuvem privada / cofre de senhas). Se você perder essa chave, terá que solicitar reset de upload key no Play Console.

---

## 2. Política de Privacidade (URL obrigatória)
- Política HTML pronta em: `docs/play-store/privacy-policy.html` (e-mail de contato: `dss.fre.apps@gmail.com`).
- Página inicial para GitHub Pages pronta em: `docs/index.html`.
- **Como publicar gratuitamente no GitHub Pages:**
  1. Faça push da branch `main` (contendo a pasta `docs/`).
  2. No repositório GitHub, acesse **Settings → Pages**.
  3. Em **Build and deployment**, selecione **Deploy from a branch**, branch `main` e pasta `/docs`, depois clique em **Save**.
  4. Aguarde o deploy e confirme que a URL `https://danielsanches.github.io/RadioFree/play-store/privacy-policy.html` abre corretamente em HTTPS.
  5. Cole essa URL no Play Console em **Conteúdo do app → Política de privacidade**.

---

## 3. Textos prontos para a Ficha da Loja (PT-BR)

- **Nome do app:** `Radio Free Wave`
- **Descrição curta (máx. 80 caracteres):**
  `Ouça rádios online do mundo todo, salve favoritas e adicione seus streams.`
  *(75 caracteres)*

- **Descrição completa (sugestão):**
  > O **Radio Free Wave** é um player leve, rápido e sem anúncios para ouvir estações de rádio online do mundo todo.
  >
  > **Principais recursos:**
  > - **Busca global:** encontre milhares de emissoras por nome ou país usando o diretório aberto Radio Browser.
  > - **Favoritas e biblioteca pessoal:** salve suas estações preferidas para acesso rápido na tela inicial.
  > - **Estações personalizadas:** adicione, edite e reproduza seus próprios links de streaming (`http://` e `https://`).
  > - **Reprodução em segundo plano:** continue ouvindo com a tela bloqueada e controle pela notificação do Android.
  > - **Faixa atual (ICY) e histórico:** veja o nome da música tocando quando a emissora enviar metadados.
  > - **Tema claro e escuro:** alterne o visual conforme sua preferência.
  > - **Foco em privacidade:** sem cadastro, sem rastreadores e sem anúncios.

- **Categoria sugerida:** `Música e áudio`

---

## 4. Assets Visuais
- [x] **Ícone do app:** `docs/play-store/assets/play-store-icon-512.png` (`512 x 512 px`, PNG 32-bit, <= 1 MB) — e ícones adaptativos/monocromáticos/mipmaps do app atualizados em `app/src/main/res/`.
- [x] **Imagem de destaque (Feature Graphic):** `docs/play-store/assets/feature-graphic-1024x500.png` (`1024 x 500 px`, PNG, <= 15 MB).
- [ ] **Capturas de tela (Smartphone):** mínimo de 2 (recomendado 4 a 6) geradas em dispositivo real ou emulador — ex.: Home, Busca, Player expandido (Now Playing) e Estações personalizadas.

---

## 5. Respostas para os Formulários do Play Console

### Segurança de dados (Data Safety)
- **Seu app coleta ou compartilha algum dos tipos de dados do usuário obrigatórios?** → **Não**
  - *(Justificativa: o app não tem login, analytics, anúncios nem servidor próprio; favoritos e tema ficam só no dispositivo.)*

### Anúncios
- **Seu app contém anúncios?** → **Não**

### Permissões / Serviço em Primeiro Plano (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`)
- Quando o Play Console solicitar a declaração de serviço em primeiro plano:
  - **Tipo:** `Reprodução de mídia (mediaPlayback)`
  - **Justificativa:** Reprodução contínua de streaming de rádio online em segundo plano e com a tela bloqueada, com controles na notificação via `MediaSessionService`.
  - **Vídeo demonstrativo (se solicitado):** grave um vídeo curto (15–30s) no celular mostrando: abrir o app → dar play em uma rádio → minimizar o app / bloquear a tela → controlar play/pause pela notificação.

### Acesso ao app
- **Todas as funcionalidades ficam disponíveis sem acesso especial?** → **Sim** (não exige login).

### Público-alvo e Classificação de conteúdo
- **Público-alvo:** `13 anos ou mais` (ou `18+` para simplificar conformidade com política de famílias, já que estações de rádio externas têm conteúdo variado).
- **Classificação indicativa (IARC):** preencher o questionário (sem violência, sem compras no app, com acesso a conteúdo de áudio de terceiros via internet).

---

## 6. Fluxo de Publicação (Conta Pessoal)
1. Aguardar aprovação da identidade e confirmar o telefone no Play Console.
2. Clicar em **Criar app** e preencher os itens acima em **Conteúdo do app** e **Ficha da loja**.
3. Ir em **Testes → Teste fechado**, criar uma versão e fazer upload do `app-release.aab`.
4. Adicionar **pelo menos 12 testadores** (e-mails de contas Google) e enviar o link de participação para eles instalarem e manterem o app por **14 dias consecutivos**.
5. Após os 14 dias, clicar em **Solicitar acesso à produção** e enviar a versão para revisão final da Play Store.
