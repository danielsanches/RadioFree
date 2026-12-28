# RadioFree

## Emulador Android (desenvolvimento)

Ambiente já configurado nesta máquina para testar o app no Android Emulator (AVD), sem depender do LDPlayer:

- **Android Emulator 37.3.10:** `D:\Android\Sdk\emulator` (`emulator` no PATH)
- **Imagem:** Android 16 / API 36 (Google APIs, x86_64) em `D:\Android\Sdk\system-images\android-36\google_apis\x86_64`
- **AVD `dev36`:** Pixel 7 (1080x2400), 2 GB de RAM, 10 GB de dados, em `%USERPROFILE%\.android\avd\dev36.avd`
- **Aceleração:** WHPX (Hyper-V) ativo
- **Ferramentas no PATH:** `emulator`, `adb`, `sdkmanager`, `avdmanager`

### Como usar

```powershell
# 1. Abrir o emulador (ou usar o Device Manager do Android Studio)
emulator -avd dev36

# 2. Conferir que o aparelho virtual subiu (deve listar emulator-5554)
adb devices

# 3. Compilar, instalar e abrir o app (com o emulador rodando)
.\gradlew.bat installDebug

# Alternativa: instalar o APK de debug já compilado
adb install -r app\build\outputs\apk\debug\app-debug.apk

# 4. Ver os logs
adb logcat
```

Para recriar o AVD, se necessário:

```powershell
avdmanager create avd -n dev36 -k "system-images;android-36;google_apis;x86_64" -d pixel_7
```

> O `avdmanager` cria o AVD com GPU e teclado do host desligados; no `dev36` estão ativados `hw.gpu.enabled=yes` e `hw.keyboard=yes` no `config.ini`.
