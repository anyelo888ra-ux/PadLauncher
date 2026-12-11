<p align="center">
  <img src="assets/banner.svg" alt="PadLauncher Banner" width="100%" />
</p>

<p align="center">
  <img src="assets/logo.svg" alt="PadLauncher Logo" width="96" />
</p>

<h1 align="center">PadLauncher v1.3.0</h1>

<p align="center">
  <strong>Native iPadOS 18 / iOS 18 style Android Launcher built with Kotlin, Jetpack Compose, CameraX &amp; PadAI Core</strong><br/>
  <em>Launcher nativo para Android estilo iPadOS 18 / iOS 18 creado con Kotlin, Jetpack Compose, CameraX y PadAI Core</em>
</p>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="License: MIT" /></a>
  <img src="https://img.shields.io/badge/Version-v1.3.0-0A84FF.svg" alt="Version v1.3.0" />
  <img src="https://img.shields.io/badge/Platform-Android%207.0%2B-3DDC84.svg" alt="Android 7.0+" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Ads%20%26%20Trackers-Zero-success.svg" alt="Zero Ads" />
</p>

---

## English

**PadLauncher** is an open-source, ad-free, landscape-first Android home screen replacement inspired by **iPadOS 18 / iOS 18**. Designed for Android tablets, foldables, and desktop emulators, it pairs fluid Jetpack Compose glassmorphism with interactive desktop widgets, an integrated Weather app, a pure-Kotlin CPU-only AI engine (**PadAI Core < 5 MB**), CameraX photography, and verified GitHub Release updates.

### Key Features (v1.3.0)

- **Unique Apple-Camouflaged Icons (Zero Duplicates)**: Automatically shows a single **"Safari"** icon and a single **"App Store"** icon on the desktop pointing to your preferred browser and store selected in **Pad Settings > Apps Predeterminadas de iOS**, hiding secondary browsers/stores from the main grid.
- **Interactive iPadOS 18 Desktop Widgets**: Glassmorphic widget rail (toggleable in **Pad Settings > Pantalla de Inicio y Widgets**) featuring:
  - **Weather Widget**: Live temperature, condition, and city; tapping opens the integrated **Clima** app.
  - **Clock & Calendar Widget**: Live Apple-style clock, weekday, and date.
  - **System Status Widget**: Real-time battery %, RAM usage, and free internal storage.
- **Integrated Weather App (`Clima`)**: Powered by the free, keyless **Open-Meteo** API with city search, current metrics (temperature, feels like, humidity, wind speed), hourly forecast, and weather-reactive gradients.
- **Siri powered by PadAI Core (`< 5 MB`, CPU-only)**: Pure-Kotlin offline NLP engine using semantic keyword/synonym matching, Levenshtein fuzzy search, arithmetic evaluation (`"cuánto es 25 * 4"`), weather/system/app commands (`"abre YouTube"`), and an **"Entrenar IA"** tab with local `.json` training export/import.
- **Interactive Dynamic Island & Swipe App Library**: Top-bar Dynamic Island animates for charger events, volume changes, and Siri activation; swiping to the last desktop page opens the categorized **App Library** (*Internet, Tools, Games, System*).
- **AI-Art SVG Wallpapers, Gallery Importer & Parallax Blur**: Includes 13 bundled vector wallpapers (featuring 4 AI digital-art 3D wave & landscape SVGs), a local **Gallery PNG/JPG importer** (`Pad Settings > Fondo de pantalla`), smooth horizontal wallpaper **Parallax**, and dynamic **Frosted Blur** behind App Library and Control Center (`Pad Settings > Pantalla de Inicio y Widgets`).
- **Integrated iPhone-style Camera (`Cámara`)**: CameraX viewfinder with **FOTO**, **RETRATO**, **VÍVIDO** modes, front/back switch, flash, and **ProRAW / Estilo iPhone** gallery capture.
- **Official GitHub Update Checker**: Anti-tamper release verification against `anyelo888ra-ux/PadLauncher` with corner watermark and one-tap official download.

### Integrated SVG Wallpapers (`assets/wallpaper/`)

| iOS 18 Liquid Blue | iPadOS Sunset Mesh | Midnight Aurora |
| :---: | :---: | :---: |
| <img src="assets/wallpaper/ios18_liquid_blue.svg" alt="iOS 18 Liquid Blue" width="240" /> | <img src="assets/wallpaper/ipados_sunset_mesh.svg" alt="iPadOS Sunset Mesh" width="240" /> | <img src="assets/wallpaper/midnight_aurora_dark.svg" alt="Midnight Aurora" width="240" /> |

| Titanium Abstract | Emerald Glass Wave | iOS 18 Solar Glow |
| :---: | :---: | :---: |
| <img src="assets/wallpaper/titanium_abstract.svg" alt="Titanium Abstract" width="240" /> | <img src="assets/wallpaper/emerald_glass_wave.svg" alt="Emerald Glass Wave" width="240" /> | <img src="assets/wallpaper/ios18_solar_glow.svg" alt="iOS 18 Solar Glow" width="240" /> |

| iPadOS Deep Ocean | Cyber Grid Dark | Pastel Lavender Mesh |
| :---: | :---: | :---: |
| <img src="assets/wallpaper/ipados_deep_ocean.svg" alt="iPadOS Deep Ocean" width="240" /> | <img src="assets/wallpaper/cyber_grid_dark.svg" alt="Cyber Grid Dark" width="240" /> | <img src="assets/wallpaper/pastel_lavender_mesh.svg" alt="Pastel Lavender Mesh" width="240" /> |

| Nebula Horizon AI | Liquid Titanium AI | Aurora Mountains AI | Prism Waves AI |
| :---: | :---: | :---: | :---: |
| <img src="assets/wallpaper/ai_nebula_horizon.svg" alt="Nebula Horizon AI" width="180" /> | <img src="assets/wallpaper/ai_liquid_titanium.svg" alt="Liquid Titanium AI" width="180" /> | <img src="assets/wallpaper/ai_aurora_mountains.svg" alt="Aurora Mountains AI" width="180" /> | <img src="assets/wallpaper/ai_prism_waves.svg" alt="Prism Waves AI" width="180" /> |

### Installation & Build

1. **Download the official APK** (`PadLauncher-v1.3.0.apk`) from the [GitHub Releases](https://github.com/anyelo888ra-ux/PadLauncher/releases/latest) page, or build locally:
   ```bash
   git clone https://github.com/anyelo888ra-ux/PadLauncher.git
   cd PadLauncher
   ./gradlew assembleDebug
   ```
2. Install the APK on your Android device or tablet emulator.
3. Open **Pad Settings** and tap **"Establecer como Launcher Predeterminado"** to activate it system-wide.

---

## Español

**PadLauncher** es un launcher nativo de código abierto para Android, libre de publicidad y optimizado para pantallas horizontales con estética **iPadOS 18 / iOS 18**.

### Novedades y Funciones (v1.3.0)

- **Iconos Únicos de Safari y App Store (Sin Duplicados)**: Si tienes varios navegadores o varias tiendas (Google Play, Aurora Store, LDStore), el escritorio muestra un **único "Safari"** y un **único "App Store"** apuntando a las apps elegidas en **Pad Settings > Apps Predeterminadas de iOS**.
- **Widgets Interactivos Estilo iPadOS 18**: Panel lateral/superior con bordes redondeados y vidrio translúcido (**Clima**, **Reloj y Calendario** y **Estado del Sistema** con batería, RAM y espacio libre real), activable desde **Pad Settings > Pantalla de Inicio y Widgets**.
- **App Integrada "Clima" (Open-Meteo)**: Pronóstico gratuito sin API Key con buscador de ciudades, sensación térmica, humedad, viento, pronóstico por horas y degradados dinámicos según el tiempo.
- **Siri con Motor PadAI Core (`< 5 MB`, 100% CPU)**: Motor NLP local en Kotlin puro con coincidencia semántica por sinónimos, cálculos matemáticos (`"cuánto es 25 * 4"`), apertura de apps (`"abre YouTube"`), consulta de clima y pestaña **"Entrenar IA"** con exportación/importación `.json`.
- **Isla Dinámica y Biblioteca de Apps al Deslizar**: Cápsula interactiva superior para cargador, volumen y Siri, más una última página en el escritorio con categorías automáticas (*Internet, Herramientas, Juegos, Sistema*).
- **13 Fondos SVG (Arte Digital IA), Importador de Galería y Efecto Parallax/Desenfoque**: 4 nuevos fondos estilo arte digital IA (`ai_nebula_horizon`, `ai_liquid_titanium`, `ai_aurora_mountains`, `ai_prism_waves`), botón **"Importar imagen desde Galería"** para PNG/JPG locales y efecto Parallax + Desenfoque Dinámico activable en **Pad Settings > Pantalla de Inicio y Widgets**.
- **Cámara Estilo iPhone y Verificador Oficial en GitHub**.

### Documentación del Proyecto

- [Registro de cambios (CHANGELOG)](CHANGELOG.md)
- [Guía de contribución (CONTRIBUTING)](CONTRIBUTING.md)
- [Política de seguridad (SECURITY)](SECURITY.md)

### Licencia

Licenciado bajo la [Licencia MIT](LICENSE) © 2026 **anyelo888ra-ux**.
