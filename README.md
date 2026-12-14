# NexusWhatsAppAgent

- **Package Android**: `com.platform.app425`
- **Módulos**: 4
- **Arquivos Mapeados**: 10

## Módulos Compartimentalizados
- **Core & Build Gradle**: Provides global Gradle configurations, settings, manifest and entry point for the application.
- **Local Storage & Domain**: Handles local Room database, entities, and data synchronizations.
- **UI Dashboards Compose**: Renders Jetpack Compose screens for chat, video call, financial surgery, and monthly schedules.
- **App Entry & Navigation**: Wires up navigation and starts the application activity.

## Build Automático
Este repositório inclui `.github/workflows/android-build.yml` para compilar `app-debug.apk` automaticamente no GitHub Actions.
