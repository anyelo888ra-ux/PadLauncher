# Security Policy / Política de Seguridad

## Official Downloads / Descargas Oficiales

To protect yourself against tampered APKs, adware, or malware, **always download PadLauncher exclusively from the official GitHub Releases page**:

- Official Repository: `https://github.com/anyelo888ra-ux/PadLauncher`
- Official Releases: `https://github.com/anyelo888ra-ux/PadLauncher/releases/latest`

PadLauncher includes an integrated **Software Update Checker** inside **Pad Settings > Actualización de Software** that verifies the latest version directly against the official GitHub API (`api.github.com/repos/anyelo888ra-ux/PadLauncher/releases/latest`). Never install APKs distributed by unknown third-party mirrors.

## Privacy & Local Data / Privacidad y Datos Locales

- **No Ads & No Telemetry**: PadLauncher does not embed analytics SDKs, ad networks, or crash trackers.
- **Local-Only Siri & Preferences**: All launcher settings, hidden apps, preferred iOS defaults, and custom **Entrenar Siri** rules are stored strictly offline in Android `SharedPreferences` on your device.
- **Minimal Permissions**:
  - `CAMERA`: Requested at runtime only when you open the integrated **Cámara** app.
  - `INTERNET`: Used solely to query the official GitHub Releases API for version verification.

## Reporting a Vulnerability / Reportar una Vulnerabilidad

If you discover a security issue in PadLauncher, please avoid disclosing exploit details publicly and open a private security advisory or contact the maintainer through the official GitHub repository:
`https://github.com/anyelo888ra-ux/PadLauncher/security/advisories`
