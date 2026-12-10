# Changelog

All notable changes to **PadLauncher** are documented in this file.

## [1.2.2] - 2026-12-10
### Added
- **Integrated iPhone-style Camera (`Cámara`)**: Native CameraX screen with `CAMERA` permission handling, `FOTO` / `RETRATO` / `VÍVIDO` capture modes, front/back camera switching, flash toggle, circular white Apple shutter button, and `ProRAW / Estilo iPhone` color/contrast enhancement saved to the device gallery (`MediaStore`).
- **Dynamic iOS Icons & Names (`Safari` & `App Store`)**: Crisp vector icons (`ic_ios_safari.xml`, `ic_ios_app_store.xml`, `ic_ios_camera.xml`) that automatically camouflage installed browsers as **Safari** and app stores as **App Store**.
- **iOS Defaults Settings (`Apps Predeterminadas de iOS`)**: New Pad Settings section to toggle Safari/App Store camouflage and choose which installed browser or store opens by default.
- **Official GitHub Update Checker**: Background SemVer check against `https://api.github.com/repos/anyelo888ra-ux/PadLauncher/releases/latest` with a dismissible anti-tamper alert, persistent discreet corner watermark when outdated, and **Actualización de Software** pane in Pad Settings.
- **SVG Wallpaper Gallery**: Added 5 bundled iOS 18 / iPadOS 18 SVG wallpapers (`ios18_liquid_blue.svg`, `ipados_sunset_mesh.svg`, `midnight_aurora_dark.svg`, `titanium_abstract.svg`, `emerald_glass_wave.svg`) rendered asynchronously with `LruCache` previews in Pad Settings.
- **Repository Documentation**: Updated `README.md` with wallpaper previews and added `CONTRIBUTING.md`, `CHANGELOG.md`, and `SECURITY.md`.

## [1.1.2] - 2026-12-09
### Fixed
- Replaced `softprops/action-gh-release@v2` in `.github/workflows/build.yml` with GitHub CLI (`gh release create` / `gh release upload`) authenticated via `GH_TOKEN` to resolve HTTP 500 errors on `main` branch releases.

## [1.1.1] - 2026-12-09
### Fixed
- Removed unprovisioned Google Services plugin dependency in Gradle so open-source builds and CI succeed cleanly without `google-services.json`.
- Auto-generated ephemeral debug keystore in CI workflow for `assembleDebug`.

## [1.1.0] - 2026-12-08
### Added
- **Performance Optimization**: Moved `PackageManager` queries and icon decoding to `Dispatchers.IO` with in-memory `LruCache` to eliminate startup frame drops.
- **Predictive Back Support**: Enabled `android:enableOnBackInvokedCallback="true"` in `AndroidManifest.xml`.
- **Pad Settings Shortcut & Default Launcher Banner**: Added dedicated Apple-style Settings icon on desktop & dock and prominent **"Establecer como Launcher Predeterminado"** top banner (`Settings.ACTION_HOME_SETTINGS`).
- **Control Center**: Top-right status bar trigger opening frosted controls for Wi-Fi, media volume, screen brightness, and Android System Settings.
- **Trainable Local Siri**: Added **"Entrenar Siri"** tab persisted in `SharedPreferences`.

## [1.0.0] - 2026-12-07
### Added
- Initial release of PadLauncher with `HOME` + `DEFAULT` Android launcher integration, immersive landscape desktop grid, floating frosted Dock, custom iOS 18 status bar, App Library drawer, and Pad Settings split-view.
