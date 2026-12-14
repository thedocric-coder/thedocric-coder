# NexusWhatsAppAgent

- **Package Android**: `com.platform.app425`
- **Módulos**: 4
- **Arquivos Mapeados**: 11

## Módulos Compartimentalizados
- **Core Build and Configuration**: Provides Gradle setup, project settings, manifests, and main application entry point.
- **Data and Local Services**: Handles Room database persistence, Retrofit integration with Meta Cloud API, and WorkManager sync.
- **WebRTC Video Service**: Manages WebRTC P2P video and audio streaming for telemedicine consultations.
- **UI Dashboards Compose**: Implements Jetpack Compose screens for WhatsApp conversation lists, interactive chat, and video consultations.

## Build Automático
Este repositório inclui `.github/workflows/android-build.yml` para compilar `app-debug.apk` automaticamente no GitHub Actions.
