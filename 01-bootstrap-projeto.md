# Passo 01 — Bootstrap do Projeto Android Nativo

## Objetivo
Criar a estrutura inicial compilável do projeto Android nativo em `D:\GIt\RadioFree` usando Gradle Kotlin DSL, Version Catalog e Jetpack Compose, já configurado com permissões, segurança de rede para streams HTTP e identidade visual do app.

---

## Pré-requisitos e Ambiente Local
Conforme verificado no ambiente:
- **Android SDK:** `D:\Android\Sdk` (com `platforms;android-36` e `build-tools;36.0.0` instalados; configurado em `local.properties`).
- **JDK / JBR:** `C:\Program Files\Android\Android Studio\jbr` (OpenJDK 25.0.4; caso `java` não esteja no `PATH`, definir `JAVA_HOME` apontando para o JBR ao rodar `./gradlew`).

---

## Configurações do Projeto

### 1. SDK e Identidade (`app/build.gradle.kts`)
- `compileSdk = 36`
- `targetSdk = 36`
- `minSdk = 26` *(observação: reduzir para `24` apenas se houver exigência explícita de Android 7.x; `minSdk = 26` simplifica `NotificationChannel` e cobertura de Media3).*
- `applicationId`: `com.radiofree.wave` (AGP `9.0.1` + Gradle `9.3.1` + Kotlin `2.3.0` via Built-in Kotlin + KSP `2.3.6`).
- `versionCode = 1`, `versionName = "1.0.0"`
- Java / Kotlin JVM target: `17`
- `buildFeatures { compose = true }`

### 2. Version Catalog (`gradle/libs.versions.toml`)
Centralizar versões e bibliotecas principais:
- **Kotlin & Compose / MVVM:** Kotlin 2.0+, Compose BOM, `material3`, `material-icons-extended`, `navigation-compose`, `lifecycle-runtime-compose`, `lifecycle-viewmodel-ktx`, `lifecycle-viewmodel-compose`, `coroutines-android`
- **Mídia (Media3):** `media3-exoplayer`, `media3-exoplayer-hls`, `media3-session`, `media3-ui`
- **Rede & Serialização:** `okhttp`, `okhttp-logging`, `retrofit`, `kotlinx-serialization-json`, `retrofit-kotlinx-serialization`
- **Persistência:** `room-runtime`, `room-ktx`, `room-compiler` (via KSP), `datastore-preferences`
- **Imagens:** `coil-compose`
- **Testes:** `junit`, `kotlinx-coroutines-test`, `okhttp-mockwebserver`, `room-testing`, `androidx-test-ext-junit`

### 3. `AndroidManifest.xml` e Segurança de Rede
Declarar permissões necessárias:
- `android.permission.INTERNET`
- `android.permission.ACCESS_NETWORK_STATE`
- `android.permission.WAKE_LOCK`
- `android.permission.FOREGROUND_SERVICE`
- `android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK`
- `android.permission.POST_NOTIFICATIONS` *(Android 13+)*

Configurar `<application>`:
- `android:name=".RadioFreeApplication"`
- `android:label="@string/app_name"` (`Radio Free Wave`)
- `android:usesCleartextTraffic="true"`
- `android:networkSecurityConfig="@xml/network_security_config"`

Criar `app/src/main/res/xml/network_security_config.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config cleartextTrafficPermitted="true" />
</network-security-config>
```
*(Obrigatório porque diversas estações de rádio ainda transmitem streams em `http://` puro).*

### 4. Recursos Iniciais e Base MVVM
- Reaproveitar os ícones de launcher e `app-icon.png` existentes em `D:\GIt\RadioNet\ShortwaveNet\ShortwaveNet.Client\wwwroot\app-icon.png` e `D:\GIt\RadioNet\mobile\android\app\src\main\res\mipmap-*`.
- Criar `strings.xml` em pt-BR (`app_name = "Radio Free Wave"`).
- Criar `RadioFreeApplication` inicializando o `AppContainer` e a base de `di/AppViewModelProvider.kt` com `viewModelFactory` (DSL oficial do `androidx.lifecycle.viewmodel.dsl`) para injetar dependências nos `ViewModel`s sem Hilt.
- Criar `MainActivity` mínima exibindo um `Text("Radio Free Wave")` dentro do tema base para validar o pipeline de build.

---

## Critério de Conclusão e Validação
1. Executar `./gradlew assembleDebug` sem erros.
2. Instalar/abrir o APK no emulador ou aparelho físico exibindo a tela inicial mínima com o nome e ícone corretos do aplicativo.
