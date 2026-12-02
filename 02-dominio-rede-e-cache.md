# Passo 02 — Camada de Domínio, Rede (`radio-browser.info`) e Cache

## Objetivo
Implementar os modelos de domínio, o cliente HTTP para a API pública do `radio-browser.info`, a lógica de cache em memória com TTL e os validadores de URL.

---

## 1. Modelos de Domínio (`domain/model/`)

### `Station` (equivalente a `StationMetadataDto`)
- `stationUuid: String`
- `name: String`
- `url: String?`
- `urlResolved: String?`
- `homepage: String?`
- `favicon: String?`
- `tags: String?`
- `country: String?`
- `countryCode: String?`
- `state: String?`
- `language: String?`
- `languageCodes: String?`
- `votes: Int?`
- `codec: String?`
- `bitrate: Int?`
- `hls: Int?`
- `clickCount: Int?`
- `clickTrend: Int?`

Propriedade computada / helper:
- `preferredStreamUrl`: retorna `urlResolved` se não for nulo/branco; caso contrário retorna `url` (se não nulo/branco); senão `null`.
- `isHlsStream`: `hls == 1` ou URL terminando em `.m3u8`.

### `LibraryStation`
- `uuid: String`
- `isLocal: Boolean`
- `isOrphaned: Boolean`
- `metadata: Station`
- `updatedAtEpochMs: Long`

---

## 2. Contrato Completo da API (`data/remote/`)

### Configuração HTTP (`OkHttpClient` + `Retrofit`)
- **Base URL padrão:** `https://de1.api.radio-browser.info/`
- **Mirrors de fallback recomendados:** `https://at1.api.radio-browser.info/`, `https://nl1.api.radio-browser.info/` (caso o servidor principal falhe por timeout/5xx).
- **Header obrigatório em todas as requisições:** `User-Agent: RadioFreeWave/1.0`
- **Timeouts:** `connectTimeout = 15s`, `readTimeout = 30s`, `writeTimeout = 15s`
- **Kotlinx Serialization:** `Json { ignoreUnknownKeys = true; isLenient = true }`

### Endpoints (`RadioBrowserApi`)
1. **Buscar estações:**
   `GET json/stations/search`
   Query params: `name` (opcional), `country` (opcional), `limit` (padrão `50`), `offset` (padrão `0`).
2. **Estações populares por cliques:**
   `GET json/stations/topclick`
   Query params: `limit` (`50`), `offset` (`0`).
3. **Estações populares por votos:**
   `GET json/stations/topvote`
   Query params: `limit` (`50`), `offset` (`0`).
4. **Buscar por lista de UUIDs (Sync da biblioteca):**
   `POST json/stations/byuuid`
   Body JSON: `{ "uuids": ["...", "..."] }`

### DTO Completo (`RadioBrowserStationDto`) — 18 campos JSON
Mapear exatamente os campos retornados pelo `radio-browser.info`:
- `stationuuid`, `name`, `url`, `url_resolved`, `homepage`, `favicon`, `tags`, `country`, `countrycode`, `state`, `language`, `languagecodes`, `votes`, `codec`, `bitrate`, `hls`, `clickcount`, `clicktrend`.

---

## 3. Regras de Negócio e Cache (`RadioBrowserClient` + `ResponseCache`)

- **Filtro de URLs reproduzíveis:** ao retornar resultados de `search` e `topclick`/`topvote`, descartar estações cujo `preferredStreamUrl` seja nulo ou em branco.
- **Cache em memória (`ResponseCache`):**
  - Thread-safe (`ConcurrentHashMap` ou `Mutex`).
  - **TTL padrão:** `5 minutos`.
  - **Chaves determinísticas:**
    - Top: `top:{kind}:{limit}:{offset}`
    - Search: `search:{parametros_ordenados_alfabeticamente}` (ex.: `search:country=Brazil&limit=50&name=jazz&offset=0`)
- **Validador de URL Manual (`StreamUrlValidator`):**
  - Aceita apenas esquemas `http` ou `https` com host não vazio.
  - Mensagens de erro claras em pt-BR:
    - Nome vazio → `"Informe um nome para a estação manual."`
    - URL vazia → `"Informe a URL do stream."`
    - Esquema inválido → `"A URL precisa começar com http:// ou https://."`

---

## Critério de Conclusão e Testes
Criar testes unitários em `app/src/test/`:
1. **Parsing JSON (`MockWebServer`):** deserialização dos 18 campos e mapeamento para `Station`.
2. **Header `User-Agent` e rotas:** confirmar envio de `RadioFreeWave/1.0` e payload do `POST byuuid`.
3. **Cache TTL:** verificar hit dentro de 5 min (não chama rede novamente) e miss após expiração (usando relógio injetável).
4. **Filtro e validação:** verificar exclusão de estações sem URL válida e casos válidos/inválidos de `StreamUrlValidator`.
5. Executar `./gradlew testDebugUnitTest` com 100% de sucesso.
