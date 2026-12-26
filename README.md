# AudioEnhancerPro (Boomly)

[![Build](https://github.com/FDzaki-dev/AudioEnhancerPro/actions/workflows/build.yml/badge.svg)](https://github.com/FDzaki-dev/AudioEnhancerPro/actions/workflows/build.yml)
[![Analisis](https://github.com/FDzaki-dev/AudioEnhancerPro/actions/workflows/android-artifact.yml/badge.svg)](https://github.com/FDzaki-dev/AudioEnhancerPro/actions/workflows/android-artifact.yml)

Penjernih dan penguat audio sistem untuk Android (Kotlin + Jetpack Compose).

| Pintasan | |
|---|---|
| Unduh | [APK terbaru](https://github.com/FDzaki-dev/AudioEnhancerPro/releases/latest) · [Semua rilis](https://github.com/FDzaki-dev/AudioEnhancerPro/releases) |
| CI | [Actions](https://github.com/FDzaki-dev/AudioEnhancerPro/actions) · [Build](https://github.com/FDzaki-dev/AudioEnhancerPro/actions/workflows/build.yml) · [Analisis](https://github.com/FDzaki-dev/AudioEnhancerPro/actions/workflows/android-artifact.yml) |
| Dokumen | [Changelog](CHANGELOG.md) · [Status proyek](PROJECT_STATE.md) · [Arsip](docs/archive/) |
| Kode | [Sumber](app/src/main/java/com/audioenhancer/booster/) · [Tes](app/src/test/java/com/audioenhancer/booster/) · [Konfigurasi analisis](config/) |
| Lainnya | [Preview UI](https://htmlpreview.github.io/?https://github.com/FDzaki-dev/AudioEnhancerPro/blob/main/docs/preview/current.html) · [Issues](https://github.com/FDzaki-dev/AudioEnhancerPro/issues) |

<details>
<summary><b>Tentang proyek</b></summary>

> 🧠 **Lanjut development di sesi Claude baru?** Paste link repo ini, lalu suruh Claude baca **`PROJECT_STATE.md`** dulu (bukan hanya README ini): isinya keputusan desain, batasan teknis, dan status terkini yang disusun khusus untuk AI.

Aplikasi Android penjernih/penguat audio sistem (Kotlin + Jetpack Compose). Nama tampilan di HP: **Boomly**. Repo, `applicationId` (`com.audioenhancer.booster`), dan nama APK CI tetap `AudioEnhancerPro`. Fokus dan uji: Android 12+ (HP uji Android 16); `minSdk` 24 dipertahankan tanpa jaminan di bawah Android 12.

</details>

<details>
<summary><b>Fitur</b></summary>

**Efek audio**
- Bass Boost, Virtualizer, Equalizer, Loudness Enhancer, dan DynamicsProcessing (limiter master -1 dBFS) dipasang ke audio global, atau ke sesi pemutar yang sedang main bila izin `DUMP` diberikan lewat Shizuku (kartu satu ketukan, tanpa komputer). Efek aktif terus sampai kamu menekan Matikan; pindah pemutar (mis. geser video) ditangani tanpa jeda dan tanpa suara "mendem".
- Equalizer manual: kurva drag-point + slider per band (sinkron, kelipatan 50 mB) dan tombol Reset.
- Compressor 3 band (bass / vokal / treble, 0-100%) + **Vocal Focus** agar vokal menonjol dari backsound noisy; **Clarity** (kejernihan nada tinggi, chip Mati/Natural/Crystal/Ultra Immersive); **Gain Keluaran** 0 sampai +30 dB sebelum limiter supaya lebih keras tanpa volume HP mentok.
- 9 preset bawaan (level disamakan ±3 dB di atas Flat) + preset custom, ekspor/impor `.json`, dan Auto-Profil per Output (speaker/headset/Bluetooth/USB, opsional).
- Spectrum Visualizer 24 bar (butuh izin mikrofon hanya untuk membaca sinyal, bukan merekam).

**Tampilan**
- 11 tema gelap: **Midnight Glass** (default), **Aurora Glass**, **Neumorphism**, **Studio Equalizer**, **Serene M3**, **Old Money**, **Cosmic Orange**, **Aurora Borealis**, **Retro Hardware**, **Synthwave Noir**, **Subzero Cartography**. Semuanya berpelat timbul dan alur cekung fisik dengan bentuk khas masing-masing. Material You opsional (default mati).
- Layar utama 1 scroll vertikal, atau Mode Tab Horizontal opsional (Kontrol/Tampilan/Bantuan) dengan pill geser.
- Widget home screen (tema luar angkasa biru-ungu), Quick Settings Tile (tahan = buka app), dan App Shortcuts.

**Keandalan & hemat baterai**
- Foreground service `mediaPlayback` + `START_STICKY`, jalan lagi setelah boot, watchdog 15 menit (notifikasi satu ketukan bila Android 12+ memblokir restart otomatis), kartu baterai/Autostart OEM.
- Saklar "Sembunyikan dari Recents" (bawaan menyala) agar kartu app tak tergeser.
- Timer Tidur, Jadwal Otomatis (hari + jam + preset), Statistik Pemakaian (lokal).
- **Hemat Baterai saat netral** (opsional): efek dimatikan saat app ditutup dan semua pengaturan netral.

**Pembaruan & diagnostik**
- Cek update otomatis + banner "Yang baru"; pasang diam-diam lewat Shizuku bila tersedia, selain itu lewat installer sistem. Cek manual di Pengaturan.
- **Ekspor Log Debug** (Pengaturan): menyimpan log aplikasi, statistik frame, memori/CPU, dan jalur audio ke `Documents/AudioEnhancerPro/debug/` untuk dilaporkan. Crash otomatis tersimpan ke `Documents/AudioEnhancerPro/logs/`.

**Belum divalidasi di HP fisik**: Gain Keluaran, Clarity, Hemat Baterai saat netral, pasang diam via Shizuku, Timer Tidur, Jadwal Otomatis, dan render cache tema Cosmic Orange. Daftar lengkap di `PROJECT_STATE.md`.

</details>

<details>
<summary><b>Batasan jujur</b></summary>

- Efek audio tidak dijamin bekerja di semua HP/OEM (tergantung HAL vendor); slider abu-abu = efek tak didukung chipset, bukan bug.
- HP dengan manajemen baterai agresif (MIUI, ColorOS, EMUI, dll) tetap butuh izin Autostart manual; Android 12+ melarang restart service dari latar belakang tanpa exemption battery optimization.
- Timer Tidur dan Jadwal Otomatis memakai timer/WorkManager (bukan alarm exact): bisa tertunda saat HP hemat daya; jadwal yang telat > 60 menit dilewati; belum ada fade-out volume.
- Watchdog mempercepat pulih tetapi bukan jaminan service selalu hidup; heartbeat alarm exact sengaja dimatikan demi baterai.
- Widget bisa basi sesaat setelah app dibunuh keras (maks ~30 menit; biasanya sinkron begitu shade/app dibuka); aksi tap-nya tetap membaca status live.
- Compressor/Vocal Focus/Clarity tidak berefek di HP yang menolak konfigurasi DynamicsProcessing lengkap (layar menandainya).

</details>

<details>
<summary><b>Build</b></summary>

```
./gradlew assembleDebug
./gradlew detekt lintDebug   # opsional, non-blocking
```
CI (`.github/workflows/build.yml`) jalan di tiap push ke `main`/`master`: build debug (hanya verifikasi kompilasi), lalu APK release signed (butuh 4 secret keystore; tanpa secret langkah rilis dilewati) yang terbit di **Releases** sebagai `v{run_number}` dan diunggah juga sebagai artifact `AEP-v{run_number}-run{run_id}-release`. Build gagal mengunggah artifact `AEP_log-fail-<debug|release>_batch-<B>_run-<N>` (14 hari).

Workflow terpisah `android-artifact.yml` (paralel, non-blocking) menjalankan detekt, detekt typed, Android Lint, ArchUnit, SpotBugs, tes unit, dan peringatan kompilator; hasilnya satu berkas `laporan-untuk-claude.txt` di artifact `AEP_report_batch-<B>_run-<N>` (7 hari). Aturan ada di `config/` dan `app/lint.xml`.

</details>

<details>
<summary><b>Versioning & rilis</b></summary>

`versionCode` dan `versionName` **keduanya otomatis dari `GITHUB_RUN_NUMBER`** (mis. `"78"`) — **jangan** diubah manual di `app/build.gradle.kts`. Cukup push ke `main`; APK muncul di Releases sebagai `v{run_number}` (`AudioEnhancerPro-v{run_number}-run{run_id}-release.apk`, tanpa dibungkus zip). Body rilis diambil dari entri teratas `CHANGELOG.md`.

### Setup signing (sekali saja)
1. Buat keystore dan simpan baik-baik:
   ```
   keytool -genkeypair -v -keystore release.keystore -alias audioenhancerpro \
     -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Encode ke base64: `base64 -w0 release.keystore > release.keystore.b64`
3. Tambahkan 4 secret di GitHub (Settings > Secrets and variables > Actions): `KEYSTORE_BASE64` (isi file `.b64`), `KEYSTORE_PASSWORD`, `KEY_ALIAS` (`audioenhancerpro` atau aliasmu), `KEY_PASSWORD`.
4. Push ke `main`. `release.keystore` jangan pernah di-commit (sudah di `.gitignore`).

</details>

<details>
<summary><b>Troubleshooting</b></summary>

- **Notifikasi/service hilang sendiri**: izinkan notifikasi, matikan battery optimization untuk Boomly (Settings > Battery > Tidak dibatasi), aktifkan Autostart di HP OEM agresif, dan buka app minimal sekali setelah install ulang.
- **Efek tidak terasa**: pastikan slider tidak abu-abu (tidak didukung chipset) dan app musik sedang memutar audio. Beberapa custom ROM memblokir `AudioEffect` pihak ketiga. Jangan "force stop" app: itu menghapus state dan mematikan service.
- **Equalizer manual tidak muncul**: kartu muncul bila chipset punya `Equalizer` dengan band > 0, atau lewat cadangan 5 band `DynamicsProcessing` (Android 9+, belum diuji di HP fisik). Bila keduanya gagal, ini batasan hardware; laporkan model HP + versi Android.
- **Banner update tidak muncul**: buka Pengaturan > Cek Update Sekarang (hasilnya selalu ditampilkan, termasuk galat jaringan). Pastikan izin "Install unknown apps" untuk Boomly aktif (APK terunduh dipakai ulang). Cek otomatis butuh akses ke `api.github.com` dan ditahan sementara bila kena batas API GitHub.
- **Build GitHub Actions gagal**: unduh artifact `AEP_log-fail-*` untuk galat kompilasi. Kegagalan unduhan Maven Robolectric di tes unit = masalah jaringan runner, jalankan ulang.

</details>
