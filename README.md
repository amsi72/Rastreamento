# Rastreamento

Aplicativo Android em Kotlin e Jetpack Compose para rastreio de encomendas, integração com Mercado Livre e backup/restauração em JSON.

## Build local

```bash
# Windows
.\gradlew.bat assembleDebug

# Linux / macOS
chmod +x gradlew
./gradlew assembleDebug
```

## GitHub Actions

O workflow `.github/workflows/build.yml` instala `platforms;android-36`, `build-tools;36.0.0` e `platform-tools` via `sdkmanager`, dá permissão de execução ao `gradlew` e gera o APK de debug em `app/build/outputs/apk/debug/app-debug.apk`.

## Credenciais do Mercado Livre

Nunca versione tokens no repositório. Configure de uma das formas abaixo:

1. **BuildConfig (via `local.properties` ou variável de ambiente):**
   ```properties
   ML_ACCESS_TOKEN=seu_token_aqui
   ML_CLIENT_ID=seu_client_id_aqui
   ```
2. **Em tempo de execução:** via `SharedPreferences` (salvas localmente no dispositivo).

## Privacidade

- 100% local, sem anúncios, sem telemetria e sem serviços de nuvem de terceiros.
- `android:allowBackup="false"` para impedir backup automático de credenciais na nuvem.

## Licença

Definida pelo proprietário do repositório.
