# KasetLofi.fm

Pemutar MP3 retro lofi bergaya kaset & CRT, dibungkus menjadi aplikasi Android dengan [Capacitor](https://capacitorjs.com/). Berjalan **sepenuhnya offline** — seluruh aset web dibundel di dalam aplikasi.

## Fitur

- Pemutar audio lokal (MP3, WAV, OGG, M4A, FLAC, AAC, WebM) lewat input file / folder
- Tampilan kaset retro dengan layar LCD, efek CRT, dan 4 palet tema
- Playlist tersimpan di `localStorage`
- UI responsif
- **Offline total**: Tailwind CSS, font (Space Mono & VT323), dan ikon Phosphor sudah di-vendor di `www/vendor/`

## Struktur

- `www/index.html` — halaman aplikasi web yang dipakai Capacitor
- `www/vendor/` — aset lokal (Tailwind, font, ikon Phosphor)
- `kasetlofi.html` — salinan HTML yang sama untuk dibuka langsung dari root proyek (aset merujuk ke `www/vendor/`)
- `android/` — proyek Android native hasil `npx cap add android`
- `.github/workflows/android-debug.yml` — CI yang membangun APK debug (artifact) dan membuat GitHub Release + melampirkan APK saat tag `v*` di-push

## Rilis APK Debug

APK debug tersedia di [GitHub Releases](https://github.com/penyatirhandal/kasetlofi/releases). Untuk membuat rilis baru:

```bash
git tag v1.0.0
git push origin v1.0.0
```

Workflow akan membangun APK dan melampirkannya sebagai `kasetlofi-debug.apk` pada rilis tersebut.

## Pengembangan

Prasyarat: Node.js 24+, JDK 21, Android SDK (platform 37.0, build-tools 37.0.0).

```bash
npm install
npx cap sync android
cd android && ./gradlew assembleDebug
```

APK debug dihasilkan di `android/app/build/outputs/apk/debug/app-debug.apk`.

Jika mengubah `www/index.html`, samakan salinan root (ganti prefiks `vendor/` menjadi `www/vendor/`) lalu jalankan:

```bash
npm run build:apk
```

Jika ada aset eksternal baru, unduh dan simpan ke `www/vendor/` agar aplikasi tetap berjalan offline.
