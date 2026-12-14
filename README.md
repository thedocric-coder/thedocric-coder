# NexusWhatsAppAgent

- **Package Android**: `com.platform.app425`
- **Módulos**: 4
- **Arquivos Mapeados**: 11

## Módulos Compartimentalizados
- **Core Build & Navigation**: Project root configurations, Gradle builds, AndroidManifest, and main entry activity.
- **Data and Room Persistence**: Room database entities, DAOs, and local data synchronization via WorkManager.
- **Meta WhatsApp API Bridge**: Retrofit API interface and client configuration for Meta Cloud API integration.
- **UI Chat Dashboard Compose**: Jetpack Compose screens and widgets for conversation list and interactive chat.

## Build Automático
Este repositório inclui `.github/workflows/android-build.yml` para compilar `app-debug.apk` automaticamente no GitHub Actions.
