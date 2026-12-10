# Contributing to PadLauncher / Cómo contribuir a PadLauncher

¡Gracias por tu interés en **PadLauncher**! Este proyecto es software libre bajo licencia MIT, sin anuncios ni rastreadores.

## Guidelines / Reglas Generales

1. **Zero Ads & Zero Trackers**: Never add ad SDKs, telemetry, analytics, or external AI tracking dependencies.
2. **Offline-First & Privacy**: Launcher preferences and local Siri rules must remain local in `SharedPreferences` without requiring external user accounts.
3. **Architecture & UI**:
   - Use **Kotlin** and **Jetpack Compose (Material 3)** with a centralized theme (`ui/theme/`).
   - Keep `PackageManager`, SVG rasterization, and network update checks off the main thread (`Dispatchers.IO`).
   - Add `Modifier.testTag(...)` on new interactive UI controls and keep user-facing strings in `app/src/main/res/values/strings.xml`.
4. **Permissions**: Only declare and request permissions strictly needed by an interactive feature (e.g., `CAMERA` for the integrated iPhone Camera).

## Local Setup / Entorno Local

```bash
git clone https://github.com/anyelo888ra-ux/PadLauncher.git
cd PadLauncher
./gradlew :app:testDebugUnitTest
./gradlew assembleDebug
```

## Pull Request Checklist / Lista de Verificación

- [ ] Code compiles cleanly with `./gradlew assembleDebug`.
- [ ] Unit/Robolectric tests pass with `./gradlew :app:testDebugUnitTest`.
- [ ] No hardcoded secrets, API keys, or third-party tracking libraries.
- [ ] Updated `CHANGELOG.md` when introducing user-facing features or fixes.
