<p align="center">
  <img src="assets/banner.svg" alt="PadLauncher Banner" width="100%" />
</p>

<p align="center">
  <img src="assets/logo.svg" alt="PadLauncher Logo" width="96" />
</p>

<h1 align="center">PadLauncher v1.2.2</h1>

<p align="center">
  <strong>Native iPadOS 18 / iOS 18 style Android Launcher built with Kotlin, Jetpack Compose &amp; CameraX</strong><br/>
  <em>Launcher nativo para Android estilo iPadOS 18 / iOS 18 creado con Kotlin, Jetpack Compose y CameraX</em>
</p>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="License: MIT" /></a>
  <img src="https://img.shields.io/badge/Version-v1.2.2-0A84FF.svg" alt="Version v1.2.2" />
  <img src="https://img.shields.io/badge/Platform-Android%207.0%2B-3DDC84.svg" alt="Android 7.0+" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Ads%20%26%20Trackers-Zero-success.svg" alt="Zero Ads" />
</p>

---

## English

**PadLauncher** is an open-source, ad-free, landscape-first Android home screen replacement inspired by **iPadOS 18 / iOS 18**. Designed for Android tablets, foldables, and desktop emulators, it combines fluid Compose animations, an integrated CameraX camera, SVG wallpapers, dynamic Apple-style icon camouflage, and verified GitHub Release update checks.

### Key Features (v1.2.2)

- **Real Android Launcher (`HOME` + `DEFAULT`)**: Fullscreen immersive desktop hiding the classic Android navigation bar, with predictive back gesture support (`enableOnBackInvokedCallback="true"`).
- **Integrated iPhone-style Camera (`Cámara`)**: Built with **CameraX**, featuring a clean viewfinder, mode selector (**FOTO**, **RETRATO**, **VÍVIDO**), circular Apple shutter button, front/back lens switching, flash toggle, and **ProRAW / Estilo iPhone** color/contrast enhancement saved directly to your MediaStore gallery.
- **Dynamic Apple Icons & Names (`Safari` & `App Store`)**: Automatically presents installed Android browsers (Chrome, Firefox, Brave, Opera, Edge, etc.) as **Safari** and installed app stores (Google Play Store, Aurora Store, etc.) as **App Store** using crisp vector icons. Configure target default apps or toggle camouflage under **Pad Settings > Apps Predeterminadas de iOS**.
- **Integrated iOS 18 SVG Wallpaper Gallery**: 5 crisp vector wallpapers rendered asynchronously via `Dispatchers.IO` and cached in memory, alongside 8 dynamic light/dark gradients.
- **Official GitHub Update Checker (Anti-Tamper Security)**: Checks `https://api.github.com/repos/anyelo888ra-ux/PadLauncher/releases/latest` in the background. When a newer official release exists, displays a dismissible security alert, a discreet corner watermark, and a one-tap download link in **Pad Settings > Actualización de Software**.
- **Smooth Async Icon Cache & Control Center**: Loads apps off the main thread (`Dispatchers.IO` + `LruCache`) and includes a frosted top-right **Control Center** for Wi-Fi, media volume, screen brightness, and Android Settings.
- **Trainable Local Siri**: 100% offline assistant with built-in commands and an **"Entrenar Siri"** tab persisted locally in `SharedPreferences`.

### Integrated SVG Wallpapers (`assets/wallpaper/`)

| iOS 18 Liquid Blue | iPadOS Sunset Mesh | Midnight Aurora |
| :---: | :---: | :---: |
| <img src="assets/wallpaper/ios18_liquid_blue.svg" alt="iOS 18 Liquid Blue" width="240" /> | <img src="assets/wallpaper/ipados_sunset_mesh.svg" alt="iPadOS Sunset Mesh" width="240" /> | <img src="assets/wallpaper/midnight_aurora_dark.svg" alt="Midnight Aurora" width="240" /> |

| Titanium Abstract | Emerald Glass Wave |
| :---: | :---: |
| <img src="assets/wallpaper/titanium_abstract.svg" alt="Titanium Abstract" width="240" /> | <img src="assets/wallpaper/emerald_glass_wave.svg" alt="Emerald Glass Wave" width="240" /> |

### Installation & Build

1. **Download the official APK** (`PadLauncher-v1.2.2.apk`) from the [GitHub Releases](https://github.com/anyelo888ra-ux/PadLauncher/releases/latest) page, or build locally:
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

### Novedades y Funciones (v1.2.2)

- **Launcher Real de Android (`HOME` + `DEFAULT`)**: Pantalla completa inmersiva que oculta la barra clásica de Android, con soporte predictivo atrás (`enableOnBackInvokedCallback="true"`).
- **Cámara Integrada Estilo iPhone (`Cámara`)**: Construida con **CameraX** y permiso real `CAMERA`. Incluye visor limpio, selector de modos (**FOTO**, **RETRATO**, **VÍVIDO**), disparador circular blanco estilo Apple, cambio de cámara frontal/trasera, flash y mejora **ProRAW / Estilo iPhone** aplicada al guardar en la galería.
- **Iconos y Nombres Dinámicos (`Safari` y `App Store`)**: Muestra navegadores instalados (Chrome, Firefox, Brave, Opera, Edge, etc.) como **Safari** y tiendas (Google Play Store, Aurora Store, etc.) como **App Store**. Desde **Pad Settings > Apps Predeterminadas de iOS** puedes elegir el navegador/tienda real o desactivar el camuflaje.
- **Galería Integrada de Fondos SVG**: 5 wallpapers vectoriales nítidos estilo iOS 18 / iPadOS 18 con vista previa en **Pad Settings > Fondo de pantalla**, además de 8 degradados dinámicos.
- **Verificación Oficial de Actualizaciones en GitHub**: Comprueba en segundo plano `releases/latest` del repositorio oficial para proteger contra archivos alterados o virus. Si hay una versión superior, muestra una alerta segura, una marca de agua discreta en la esquina y un botón directo en **Pad Settings > Actualización de Software**.
- **Centro de Control, Caché en `Dispatchers.IO` y Siri Local Entrenable**: Rendimiento fluido sin saltos de frames, sliders reales de brillo/volumen y asistente Siri 100% offline guardado en `SharedPreferences`.

### Documentación del Proyecto

- [Registro de cambios (CHANGELOG)](CHANGELOG.md)
- [Guía de contribución (CONTRIBUTING)](CONTRIBUTING.md)
- [Política de seguridad (SECURITY)](SECURITY.md)

### Licencia

Licenciado bajo la [Licencia MIT](LICENSE) © 2026 **anyelo888ra-ux**.
