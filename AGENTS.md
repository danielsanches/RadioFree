# Convenções do Projeto — RadioFree

## Build e Exportação de APK Release
- Sempre que gerar o APK **release** otimizado (`.\gradlew.bat assembleRelease`), o arquivo assinado `app/build/outputs/apk/release/app-release.apk` deve ser copiado automaticamente para `D:\GIt\AppServer\data\repo\` com o nome `RadioFreeWave-<versionName>.apk`.
- Essa automação está configurada na task `:app:copyReleaseApkToRepo` em `app/build.gradle.kts` (finalizadora de `assembleRelease`).

## Ambiente Local
- **JDK/JBR:** `C:\Program Files\Android\Android Studio\jbr`
- **Android SDK:** `D:\Android\Sdk`
- **Keystore:** `keystore/radiofree-release.jks` e `keystore.properties` (não versionados no Git).
