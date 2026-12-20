# KasetLofi.fm

Pemutar MP3 retro lofi bergaya kaset & CRT, dibungkus menjadi aplikasi Android dengan [Capacitor](https://capacitorjs.com/). Berjalan **sepenuhnya offline** — seluruh aset web dibundel di dalam aplikasi.

## Fitur

- **Scan musik di HP**: memindai koleksi audio di perangkat Android lewat MediaStore (izin `READ_MEDIA_AUDIO` / `READ_EXTERNAL_STORAGE`) tanpa upload atau pemilih file
- Tampilan kaset retro dengan layar LCD, efek CRT, dan 4 palet tema
- Playlist tersimpan di `localStorage`
- UI responsif
- **Offline total**: Tailwind CSS, font (Space Mono & VT323), dan ikon Phosphor sudah di-vendor di `www/vendor/`

## Struktur

- `www/index.html` — halaman aplikasi web yang dipakai Capacitor
- `www/vendor/` — aset lokal (Tailwind, font, ikon Phosphor)
- `kasetlofi.html` — salinan HTML yang sama untuk dibuka langsung dari root proyek (aset merujuk ke `www/vendor/`)
- `android/` — proyek Android native hasil `npx cap add android`
  - `android/app/src/main/java/com/kasetlofi/app/MusicScannerPlugin.java` — plugin Capacitor native untuk memindai audio MediaStore
- `.github/workflows/android-debug.yml` — CI yang membangun APK debug (artifact) dan membuat GitHub Release + melampirkan APK saat tag `v*` di-push

## Cara Kerja Scan Musik

1. Tombol **Pengaturan → Scan Musik di HP** memanggil plugin native `MusicScanner.scan()`.
2. Aplikasi meminta izin `READ_MEDIA_AUDIO` (Android 13+) atau `READ_EXTERNAL_STORAGE` (Android 8–12).
3. Plugin meng-query `MediaStore.Audio.Media` dan mengembalikan daftar lagu (judul, artis, album, folder, durasi, `content://` URI).
4. URI diputar lewat proxy lokal Capacitor (`Capacitor.convertFileSrc`), jadi audio tetap bisa diputar tanpa akses internet dan tanpa upload file.

## Rilis APK Debug

APK debug tersedia di [GitHub Releases](https://github.com/penyatirhandal/kasetlofi/releases). Untuk membuat rilis baru:

```bash
git tag v1.0.1
git push origin v1.0.1
```

Workflow akan membangun APK dan melampirkannya sebagai `kasetlofi-debug.apk` pada rilis tersebut.

## Pengembangan

Prasyarat: Node.js 24+, JDK 21, Android SDK (platform 37.0, build-tools 37.0.0).

```bash
npm install
npm run build:apk
```

APK debug dihasilkan di `android/app/build/outputs/apk/debug/app-debug.apk`.

`npm run build:apk` juga menyinkronkan `kasetlofi.html` dari `www/index.html` dan menjalankan `cap sync android`. Jika ada aset eksternal baru, unduh dan simpan ke `www/vendor/` agar aplikasi tetap berjalan offline.
