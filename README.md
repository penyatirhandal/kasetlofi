# KasetLofi.fm

Pemutar MP3 retro lofi bergaya kaset & CRT dalam satu file HTML, dibungkus menjadi aplikasi Android dengan [Capacitor](https://capacitorjs.com/).

## Fitur

- Pemutar audio lokal (MP3, WAV, OGG, M4A, FLAC, AAC, WebM) lewat input file / folder
- Tampilan kaset retro dengan layar LCD, efek CRT, dan 4 palet tema
- Playlist tersimpan di `localStorage`
- UI responsif (Tailwind CSS + Phosphor Icons via CDN)
- Aplikasi Android native (WebView) dengan ID `com.kasetlofi.app`

## Struktur

- `kasetlofi.html` — sumber utama aplikasi web
- `www/index.html` — salinan yang dipakai Capacitor (harus sama dengan `kasetlofi.html`)
- `android/` — proyek Android native hasil `npx cap add android`
- `.github/workflows/android-debug.yml` — CI yang membangun APK debug dan mengunggahnya sebagai artifact

## Pengembangan

Prasyarat: Node.js 24+, JDK 21, Android SDK (platform 37, build-tools 37.0.0).

```bash
npm install
npx cap sync android
cd android && ./gradlew assembleDebug
```

APK debug dihasilkan di `android/app/build/outputs/apk/debug/app-debug.apk`.

Jika mengubah `kasetlofi.html`, salin dulu ke `www/index.html`:

```bash
cp kasetlofi.html www/index.html
npm run build:apk
```
