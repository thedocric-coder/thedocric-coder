# MedSyncPro

- **Package Android**: `com.platform.app973`
- **Módulos**: 4
- **Arquivos Mapeados**: 11

## Módulos Compartimentalizados
- **Core & Build Configuration**: Provides global Gradle configurations, settings, manifest, and base application setup.
- **Data & Local Storage**: Encapsulates Room Database, entities, DAOs, and repository implementations for offline-first architecture.
- **UI Dashboards & Compose**: Implements Jetpack Compose dashboards for Omnichannel CRM, Financial/TISS, and Teleconsultation hub.
- **App Entry & Navigation**: Initializes the application, sets up MainActivity, and manages navigation between dashboards and AI integrations.

## Build Automático
Este repositório inclui `.github/workflows/android-build.yml` para compilar `app-debug.apk` automaticamente no GitHub Actions.
