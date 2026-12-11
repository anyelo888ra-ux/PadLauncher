# Changelog

All notable changes to **PadLauncher** are documented in this file.

## [1.3.0] - 2026-12-10
### Added
- **Redesigned Visual Identity (`assets/logo.svg` & `assets/banner.svg`)**: Official iPadOS 18 glassmorphic squircle icon and keynote-style dark liquid-light presentation banner.
- **4 AI Digital-Art SVG Wallpapers & Gallery Importer**: Added `ai_nebula_horizon.svg`, `ai_liquid_titanium.svg`, `ai_aurora_mountains.svg`, and `ai_prism_waves.svg` (13 SVG wallpapers total) using SVG `feGaussianBlur` filters and layered radial lighting, plus **"Importar imagen desde Galería"** (`ActivityResultContracts.GetContent`) to save local PNG/JPG images as wallpapers.
- **Dynamic Parallax & Frosted Blur**: Smooth horizontal wallpaper parallax synced to desktop paging and frosted backdrop blur when opening **App Library** or **Control Center**, toggleable under **Pad Settings > Pantalla de Inicio y Widgets**.
- **Interactive iPadOS 18 Desktop Widgets**: Glassmorphic widgets for **Clima** (opens the Weather app), **Reloj y Calendario**, and **Estado del Sistema** (real-time battery, RAM usage via `ActivityManager`, and free internal storage via `StatFs`), toggleable under **Pad Settings > Pantalla de Inicio y Widgets**.
- **Integrated Weather App (`Clima`)**: New Apple-style vector icon (`ic_ios_weather.xml`) and Weather screen powered by the free, keyless **Open-Meteo** Forecast and Geocoding APIs with dynamic weather gradients and hourly forecast.
- **PadAI Core Local AI Engine (`< 5 MB`, CPU-only)**: Upgraded Siri with a pure-Kotlin semantic NLP engine supporting synonym expansion, Levenshtein/Jaccard fuzzy matching, arithmetic expression evaluation, app/weather/system commands, and an **"Entrenar IA"** tab with SAF `.json` training export and import.
- **Dynamic Island (`Isla Dinámica`)**: Interactive top-bar pill animating on charger connection/disconnection, volume updates, and Siri activation.
- **Swipeable Categorized App Library**: Swiping to the final desktop page opens an Apple-style **Biblioteca de Apps** grouped into *Internet*, *Herramientas*, *Juegos*, and *Sistema*.
- **Expanded SVG Wallpaper Collection**: Added `ios18_solar_glow.svg`, `ipados_deep_ocean.svg`, `cyber_grid_dark.svg`, and `pastel_lavender_mesh.svg` alongside the 4 AI digital-art wallpapers.

### Fixed
- **Duplicate Safari & App Store Icons**: Fixed duplicate camouflaged icons when multiple browsers or app stores (e.g. Google Play, Aurora Store, LDStore) are installed; now renders a single **Safari** and single **App Store** icon linked to the user's preferred targets in **Pad Settings > Apps Predeterminadas de iOS**.

## [1.2.2] - 2026-12-10
### Added
- **Integrated iPhone-style Camera (`Cámara`)**: Native CameraX screen with `CAMERA` permission handling, `FOTO` / `RETRATO` / `VÍVIDO` capture modes, front/back camera switching, flash toggle, circular white Apple shutter button, and `ProRAW / Estilo iPhone` color/contrast enhancement saved to the device gallery (`MediaStore`).
- **Dynamic iOS Icons & Names (`Safari` & `App Store`)**: Crisp vector icons (`ic_ios_safari.xml`, `ic_ios_app_store.xml`, `ic_ios_camera.xml`) and **Apps Predeterminadas de iOS** settings pane.
- **Official GitHub Update Checker**: Background SemVer check against `https://api.github.com/repos/anyelo888ra-ux/PadLauncher/releases/latest` with dismissible anti-tamper alert and persistent corner watermark when outdated.
- **SVG Wallpaper Gallery**: Added 5 initial bundled SVG wallpapers (`ios18_liquid_blue.svg`, `ipados_sunset_mesh.svg`, `midnight_aurora_dark.svg`, `titanium_abstract.svg`, `emerald_glass_wave.svg`).

## [1.1.2] - 2026-12-09
### Fixed
- Replaced `softprops/action-gh-release@v2` in `.github/workflows/build.yml` with GitHub CLI (`gh release create` / `gh release upload`) authenticated via `GH_TOKEN`.

## [1.1.1] - 2026-12-09
### Fixed
- Removed unprovisioned Google Services plugin dependency in Gradle so open-source builds and CI succeed cleanly without `google-services.json`.

## [1.1.0] - 2026-12-08
### Added
- Background `Dispatchers.IO` icon cache, predictive back (`enableOnBackInvokedCallback="true"`), Pad Settings desktop/dock shortcut, Control Center, and trainable local Siri.

## [1.0.0] - 2026-12-07
### Added
- Initial release of PadLauncher with `HOME` + `DEFAULT` Android launcher integration, landscape desktop grid, floating frosted Dock, custom status bar, App Library drawer, and Pad Settings split-view.
