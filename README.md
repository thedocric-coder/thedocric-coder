# NexusWhatsAppAgent

- **Package Android**: `com.platform.app425`
- **Módulos**: 4
- **Arquivos Mapeados**: 12

## Módulos Compartimentalizados
- **core**: Project root configurations, settings, and base build files.
- **data**: Local storage with Room DB and Retrofit Meta Graph API bridge.
- **domain**: Background sync with WorkManager and business logic for chat queues.
- **ui**: Jetpack Compose dashboards for conversation lists and interactive chat.

## Build Automático
Este repositório inclui `.github/workflows/android-build.yml` para compilar `app-debug.apk` automaticamente no GitHub Actions.
