# NexusWhatsAppAgent

- **Package Android**: `com.platform.app425`
- **Módulos**: 4
- **Arquivos Mapeados**: 13

## Módulos Compartimentalizados
- **Core Build and Configuration**: Gerenciar configurações globais, build scripts e manifest do projeto Android.
- **Local Storage and Domain**: Persistência local utilizando Room Database para mensagens, consultas, cirurgias e prompts.
- **Services and Integrations**: Serviços em background, WebRTC, Retrofit para Meta API e inference TFLite local.
- **UI Dashboards Compose**: Interfaces em Jetpack Compose para chat WhatsApp, videoconsulta, finanças e IA.

## Build Automático
Este repositório inclui `.github/workflows/android-build.yml` para compilar `app-debug.apk` automaticamente no GitHub Actions.
