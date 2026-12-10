<p align="center">
  <img src="assets/banner.svg" alt="PadLauncher Banner" width="100%" />
</p>

<p align="center">
  <img src="assets/logo.svg" alt="PadLauncher Logo" width="96" />
</p>

<h1 align="center">PadLauncher v1.1</h1>

<p align="center">
  <strong>Native iPadOS 18 / iOS 18 style Android Launcher built with Kotlin &amp; Jetpack Compose</strong><br/>
  <em>Launcher nativo para Android estilo iPadOS 18 / iOS 18 creado con Kotlin y Jetpack Compose</em>
</p>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="License: MIT" /></a>
  <img src="https://img.shields.io/badge/Platform-Android%207.0%2B-3DDC84.svg" alt="Android 7.0+" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Ads%20%26%20Trackers-Zero-success.svg" alt="Zero Ads" />
</p>

---

## English

**PadLauncher** is an open-source, ad-free, landscape-first Android home screen replacement inspired by **iPadOS 18 / iOS 18**. Designed for Android tablets, foldables, and desktop emulators, it delivers fluid animations, zero trackers, and complete offline customization.

### Key Features (v1.1)

- **Real Android Launcher (`HOME` + `DEFAULT`)**: Fullscreen immersive desktop hiding the classic Android navigation bar, with predictive back support (`enableOnBackInvokedCallback="true"`).
- **Smooth Async Icon Cache**: Installed applications and icons are loaded off the main thread using `Dispatchers.IO` coroutines and cached in an in-memory `LruCache` to eliminate startup frame drops.
- **iPadOS 18 Status Bar & Control Center**: Real-time clock, date, Wi-Fi status, and live battery percentage. Tapping the top-right status cluster opens a frosted **Control Center** with quick Wi-Fi panel access, media volume slider, screen brightness slider, and direct Android System Settings shortcut.
- **Pad Settings (Desktop + Dock)**: Dedicated Apple-style gear icon on both the desktop and floating Dock. Features a prominent **"Establecer como Launcher Predeterminado"** button at the top, dynamic iOS 18 gradient wallpapers, Light/Dark mode toggle, and per-app desktop hiding (stored in `SharedPreferences`).
- **Trainable Local Siri**: Functional offline assistant with glowing orb animations, built-in launcher commands (*"abrir ajustes"*, *"qué hora es"*, *"cambiar fondo"*, *"modo oscuro"*), and an **"Entrenar Siri"** tab to teach custom Q&A pairs persisted locally in `SharedPreferences`.
- **Zero Ads, Zero Trackers, 100% Open Source (MIT)**.

### Installation & Build

1. **Download prebuilt APK** from GitHub Actions artifacts (`.github/workflows/build.yml` builds `app-debug.apk` on every push), or build locally:
   ```bash
   git clone https://github.com/anyelo888ra-ux/PadLauncher.git
   cd PadLauncher
   ./gradlew assembleDebug
   ```
2. Install `app/build/outputs/apk/debug/app-debug.apk` on your Android device or tablet emulator.
3. Open **Pad Settings** and tap **"Establecer como Launcher Predeterminado"** to set PadLauncher as your system home screen.

---

## Español

**PadLauncher** es un launcher nativo de código abierto para Android, libre de publicidad y optimizado para pantallas horizontales con estética **iPadOS 18 / iOS 18**.

### Novedades y Funciones (v1.1)

- **Launcher Real de Android (`HOME` + `DEFAULT`)**: Modo pantalla completa inmersivo que oculta la barra de navegación clásica de Android y añade soporte predictivo para el gesto atrás (`enableOnBackInvokedCallback="true"`).
- **Rendimiento Fluido con Caché en `Dispatchers.IO`**: La lectura de aplicaciones instaladas (`PackageManager`) y decodificación de iconos se ejecuta en segundo plano con caché en memoria (`LruCache`), evitando bloqueos o saltos de frames en el inicio.
- **Barra de Estado y Centro de Control**: Hora, fecha, Wi-Fi y batería real en tiempo real. Al tocar la esquina superior derecha se despliega el **Centro de Control** con controles de Wi-Fi, volumen multimedia, brillo de pantalla y acceso directo a los Ajustes reales de Android.
- **Pad Settings en Escritorio y Dock**: Icono propio con engranaje estilo Apple tanto en el escritorio como en el Dock. Incluye el acceso destacado **"Establecer como Launcher Predeterminado"** arriba, degradados dinámicos estilo iOS 18, Modo Claro/Oscuro y ocultación de aplicaciones (ej. tiendas de fábrica) persistido en `SharedPreferences`.
- **Siri Local Entrenable**: Panel inferior funcional 100% offline con comandos locales (*"abrir ajustes"*, *"qué hora es"*, *"cambiar fondo"*, *"modo oscuro"*) y pestaña **"Entrenar Siri"** para enseñarle preguntas y respuestas personalizadas guardadas localmente en `SharedPreferences`.
- **Cero Publicidad, Cero Rastreadores**: 100% privado y bajo Licencia MIT.

### Instalación y Compilación

1. Descarga el APK desde los artefactos de **GitHub Actions** o compila el proyecto con Gradle:
   ```bash
   git clone https://github.com/anyelo888ra-ux/PadLauncher.git
   cd PadLauncher
   ./gradlew assembleDebug
   ```
2. Instala el APK generado en `app/build/outputs/apk/debug/app-debug.apk`.
3. Abre **Pad Settings** y pulsa **"Establecer como Launcher Predeterminado"** para activarlo en todo tu dispositivo.

---

## License

Licensed under the [MIT License](LICENSE) © 2026 **anyelo888ra-ux**.
