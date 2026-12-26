# Android Doctor v1.5

Lightweight native Android diagnostics & repair app (`minSdk 21` / Android 5.1 → `targetSdk 34` / Android 14–17+, ~61 KB, zero external libraries, zero ads) + multi-language download website.

- **Live Website:** https://androiddoctor-gamma.vercel.app
- **Direct APK:** https://androiddoctor-gamma.vercel.app/downloads/AndroidDoctor.apk

## App Features
- **Health Score (0–100):** RAM, internal/system storage, battery health/voltage/temp/tech, uptime lag, silent mode, USB debugging, root (`su`), `test-keys`, and security patch checks.
- **Deep Junk Scanner:** Temp/log/backup files, `DCIM/.thumbnails`, empty folders, and leftover APKs (safe — never touches photos, WhatsApp, or documents).
- **165Hz Speaker Dust/Water Cleaner:** Acoustic pulse wave via `AudioTrack` + volume check.
- **APK Doctor:** Scans APKs, flags corrupt files and ColorOS `LayerDrawable` icon crashes, smart install launcher, and delete option.
- **Hardware & Software Tools:** Dead-pixel color test, Touch & Ghost-Touch grid test, Flashlight toggle (API 23+), Vibration & Speaker tone tests, Network Doctor (Wi-Fi signal, IP, DNS latency), Large & Duplicate files finder, Privacy Auditor, Power Mode (ADB commands), In-app language switcher (`Hinglish`, `English`, `हिन्दी`), Copy & Share diagnostic report.

## Website (`site/`)
- Pure HTML5, CSS3, ES6 JS (zero build step, zero shadow clutter, curvy green footer).
- Interactive phone simulator with live 165Hz Web Audio tone preview.
- 16 languages (8 Indian + 8 Global, with automatic RTL for Arabic).

## Build APK Locally
```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1
```
Output: `build\AndroidDoctor.apk` (copy to `site\downloads\AndroidDoctor.apk` before pushing to auto-deploy via Vercel).
