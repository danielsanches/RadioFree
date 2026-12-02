# Passo 03 — Persistência Local (Room + DataStore)

## Objetivo
Implementar a persistência local offline da biblioteca de estações (favoritos e rádios manuais) com **Room** e a preferência de tema claro/escuro com **Preferences DataStore**.

---

## 1. Banco de Dados Room (`data/local/`)

### Entidade `LibraryStationEntity` (`@Entity(tableName = "library_stations")`)
- `@PrimaryKey val uuid: String`
- `val isLocal: Boolean`
- `val isOrphaned: Boolean`
- `val name: String`
- `val url: String?`
- `val urlResolved: String?`
- `val homepage: String?`
- `val favicon: String?`
- `val tags: String?`
- `val country: String?`
- `val countryCode: String?`
- `val state: String?`
- `val language: String?`
- `val languageCodes: String?`
- `val votes: Int?`
- `val codec: String?`
- `val bitrate: Int?`
- `val hls: Int?`
- `val clickCount: Int?`
- `val clickTrend: Int?`
- `val createdAtEpochMs: Long`
- `val updatedAtEpochMs: Long`

### DAO `LibraryStationDao`
- `observeAll(): Flow<List<LibraryStationEntity>>` — ordenado por `updatedAtEpochMs DESC` (espelhando `LibraryService.ListAsync`).
- `observeManualStations(): Flow<List<LibraryStationEntity>>` — `WHERE isLocal = 1 ORDER BY name COLLATE NOCASE ASC`.
- `getNonLocalStations(): List<LibraryStationEntity>` — `WHERE isLocal = 0`.
- `getByUuid(uuid: String): LibraryStationEntity?`
- `upsert(entity: LibraryStationEntity)` (`@Upsert`)
- `upsertAll(entities: List<LibraryStationEntity>)` (`@Upsert`)
- `deleteByUuid(uuid: String)`

### Database (`ShortwaveDatabase`)
- Versão `1`, contendo `LibraryStationDao`.
- `exportSchema = true` (salvando schemas em `app/schemas/` para futuras migrações seguras).

---

## 2. Repositório (`LibraryRepository`)

### Operações Principais
1. **Salvar estação do RadioBrowser:** `saveRemoteStation(station: Station)`
   - Mantém `createdAtEpochMs` original se já existir; atualiza `updatedAtEpochMs = now`, `isLocal = false`, `isOrphaned = false`.
2. **Criar estação manual:** `createManualStation(name: String, url: String): Result<String>`
   - Valida nome e URL (`http://` ou `https://`).
   - Gera `uuid = "local-${UUID.randomUUID().toString().replace("-", "")}"`.
   - Define `isLocal = true`, `url = trimmedUrl`, `urlResolved = trimmedUrl`, `homepage = trimmedUrl`.
3. **Atualizar estação manual:** `updateManualStation(uuid: String, name: String, url: String): Result<Unit>`
   - Preserva `uuid` e `createdAtEpochMs`, atualiza metadados e `updatedAtEpochMs`.
4. **Remover estação:** `deleteStation(uuid: String)`
5. **Sincronizar com RadioBrowser:** `suspend fun syncFromRadioBrowser(): Result<SyncSummary>`
   - Busca somente estações com `isLocal == false` *(corrige bug do `BrowserStorageLibraryRepository` no Blazor, que enviava estações locais para a API)*.
   - Se a lista for vazia, retorna imediatamente sem chamada de rede.
   - Chama `radioBrowserClient.getStationsByUuid(uuids)`.
   - Para cada estação não-local:
     - Se encontrada na resposta: atualiza metadados, define `isOrphaned = false` e `updatedAtEpochMs = now`.
     - Se ausente na resposta: marca `isOrphaned = true` e `updatedAtEpochMs = now`.
   - Persiste atualizações em lote no Room.

---

## 3. Preferências de Tema (`ThemePreferences`)

- Implementado com `Preferences DataStore` (`"shortwave_prefs"`).
- Enum `AppTheme { DARK, LIGHT }`.
- **Valor padrão:** `AppTheme.DARK` *(fiel ao comportamento do `ThemeToggle.razor` e `theme.js`)*.
- Expõe `themeFlow: Flow<AppTheme>` e `suspend fun setTheme(theme: AppTheme)` / `toggleTheme()`.

---

## Critério de Conclusão e Testes
Criar testes unitários/instrumentados cobrindo:
1. Inserção, atualização (preservando `createdAtEpochMs`), listagem ordenada por `updatedAtEpochMs DESC` e exclusão.
2. CRUD de estação manual (UUID `local-*`, ordenação alfabética case-insensitive).
3. `syncFromRadioBrowser()`:
   - Garante que UUIDs com `isLocal = true` **não** são enviados ao `byuuid`.
   - Garante atualização de metadados para estações retornadas (`isOrphaned = false`).
   - Garante marcação `isOrphaned = true` quando a estação não retorna na API.
4. `ThemePreferences`: valor padrão `DARK` e alternância persistida.
