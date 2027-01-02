> ATURAN ARTIFACT GITHUB (WAJIB, baris 1): nama artifact GitHub (`upload-artifact`) memakai SINGKATAN nama project — `AEP` (= AudioEnhancerPro), BUKAN nama repo/proyek penuh — supaya UI GitHub tidak memotong nama panjang dan menutupi informasi setelahnya (jenis berkas, versi, nomor run). Contoh: `AEP_report_batch-<B>_run-<N>`, `AEP-v<versi>-run<run_id>-release`. Berlaku untuk SEMUA artifact baru; nama berkas APK di dalam artifact & aset GitHub Release TIDAK diubah (dibaca in-app updater).
[BRANDING_NAME: Boomly]
[TERMUX_ROOT: AudioEnhancerPro]

# 🧠 PROJECT_STATE.md — baca PALING PERTAMA

Untuk Claude, bukan manusia. Hanya fakta AKTIF yang terverifikasi + larangan yang masih berlaku. Histori: `CHANGELOG.md` + riwayat Git; `docs/archive/` JANGAN dibaca kecuali diminta. Disusun ulang TOTAL di Batch 353 (728 KB -> ringkas).

Urutan sesi baru: 2 tag di atas -> 🔒 Aturan Permanen -> 🧭 Status Terkini -> 🏛️ Pilar Substansi -> ⚠️ Belum Terbukti -> 📋 TODO / ROADMAP -> `[RESUME POINT]` (akhir file) -> kerja. Jangan ulang pertanyaan yang jawabannya sudah ada di sini.

Prioritas sumber: ZIP/sumber terbaru dari user > file ini > README > CHANGELOG. Konteks usang diabaikan.
`[BRANDING_NAME]` = awalan ZIP output (`Boomly_v<Batch>.zip`). `[TERMUX_ROOT]` = nama folder repo/Termux (`~/projects/AudioEnhancerPro`), BUKAN sama dengan brand.

---

## 🔒 ATURAN PERMANEN (PIN — hanya berubah lewat instruksi baru eksplisit user)

**Hierarki**: STABILITY + ZERO-REGRESSION > DIRECT EXECUTION > USER INTENT + ZIP/SOURCE > file ini > GUARDS > OUTPUT. SOP = instruksi custom user "ANDROID DEV PIPELINE — FAST EXECUTION v2.0 LOCKED" (menggantikan Konstitusi v5.3). ZIP terbaru user = sumber kebenaran tunggal; GitHub hanya mirror/continuity.

- **Action First**: langsung baca file target -> analisis -> edit -> validasi -> kemas. Tanpa basa-basi/izin. Info kurang = STOP + tandai BLOKER, jangan menebak.
- **Batas sesi**: maks 1-2 file KODE (+ `PROJECT_STATE.md` + `CHANGELOG.md`) per sesi; 4-5 file hanya untuk perubahan kontrak data/interface wajib, dengan 1 kalimat alasan di LOG BATCH. Debug lintas berkas = 1 berkas per sesi unggahan. File tak relevan DILARANG disentuh (zero-refactor). Selesai + tervalidasi -> berhenti, tulis `[RESUME POINT]`, kemas ZIP + skrip Termux.
- **Auto-Halt**: akar masalah sama berulang 3x tanpa kemajuan, atau ancaman OOM -> simpan state + langkah berikut.
- **Output chat**: HANYA ZIP `Boomly_v<Batch>.zip` + satu blok `bash` DAILY UPDATE utuh (placeholder terisi, tanpa singkatan, tanpa summary/penjelasan).
- **PIN docs-only (B307, kata user: "dilarang keras melampirkan file yang berisi docs-only")**: ZIP + skrip Termux HANYA boleh dikirim bila minimal 1 file KODE/resource/konfigurasi/tes berubah (di luar `PROJECT_STATE.md`, `CHANGELOG.md`, `README.md`, `FILE_MANIFEST.txt`, `docs/**`). Cek: `diff -rq` ZIP baru vs sebelumnya. Kasus HANYA-DOCS (triase laporan CI/log tanpa temuan berkode, catat konfirmasi, tutup keputusan): JANGAN kemas ZIP/skrip; balas (1) summary bullet hasil, (2) 2-4 PILIHAN tahap lanjutan bernomor (opsi 1 = rekomendasi; pakai `AskUserQuestion` bila ada), lalu BERHENTI. Opsi diambil dari `[RESUME POINT]` + backlog tak terblokir, jangan mengarang. Catatan yang tertahan dibawa ke batch KODE berikutnya. SATU-SATUNYA pengecualian: user MEMINTA eksplisit mengubah dokumen itu sendiri (B353 = kasus ini) -> kirim 1 ZIP + skrip dan tulis "dikirim atas permintaan eksplisit user" di LOG BATCH. "next"/"lanjut"/triase BUKAN permintaan ubah dokumen.
- **Skrip Termux immutable**: isi placeholder saja, jangan ubah logika Bash. `PROJ_DIR` HARD LOCK = folder `AudioEnhancerPro` (pelanggaran pernah terjadi B97); glob ZIP = `Boomly*.zip`. `release.keystore` wajib ada di `.gitignore` sebelum `git add -A`; validasi `unzip -t` sebelum hapus apa pun; tanpa force push. Commit: `Batch <N>: <deskripsi>`.
- **Versioning Lock**: `versionCode` DAN `versionName` otomatis dari `GITHUB_RUN_NUMBER`; DILARANG bump manual. Nomor Batch = bilangan bulat naik 1 per deliverable = nomor ZIP = nomor commit (kode B352 = run CI 387; offset +35).
- **Dokumentasi**: 4 dokumen resmi — SOP (di luar repo), `PROJECT_STATE.md` (padat, live-only), `README.md` (wajah proyek, ringkas), `CHANGELOG.md` (append-only). Entri CHANGELOG baru WAJIB paling atas: heading `## Batch N: ...` + paragraf pembuka ringkas (heading+paragraf <= 15 baris SEBELUM baris pertama berawalan `**`) — CI mengambilnya jadi body GitHub Release dan ringkasan "Yang baru" in-app. `FILE_MANIFEST.txt` bukan dokumentasi (tetap di root; daftar berkas ZIP). Dokumen usang -> `docs/archive/`. Kebutuhan dokumen backlog terpisah baru: TANYA user dulu.
- **Disiplin file ini**: entri LOG BATCH maks 3-5 baris; root-cause/diff/rasional panjang -> `CHANGELOG.md` atau komentar kode. Restrukturisasi berkala wajib (timpa entri usang, hapus duplikat/asumsi, arsipkan histori ke `docs/archive/`); target <= ±60 KB. Baris `Batch terakhir` di Status Terkini DIBACA CI (`android-artifact.yml`: `grep 'Batch terakhir\*\*: [0-9]*'`) — pertahankan bentuk persisnya dan JANGAN menulis pola itu di tempat lain sebelum baris tersebut.
- **Kemas ZIP**: dari DALAM folder proyek (tanpa folder induk), Info-ZIP `zip -r`, kecualikan `build/`, `.gradle/`, `.git/`, `*.keystore`, berkas obsolete. DILARANG pola `-x ".*"` (pernah membuang `.github/` dan `.gitignore`). DILARANG Python `zipfile` polos untuk entri folder (izin 000 -> Daily Update ROLLBACK, B258). Wajib `unzip -l` pada ZIP AKHIR cocok dengan `FILE_MANIFEST.txt` + cek atribut folder sebelum menyerahkan.
- **Vokabuler validasi**: `PASS`/`FAIL`/`NOT VERIFIED`. `STATIC-VERIFIED` = CI hijau (kompilasi + analisis + tes); `DEVICE-VERIFIED` = user konfirmasi di HP. Sandbox tanpa Gradle/Android SDK -> perubahan baru default NOT VERIFIED; jangan klaim lebih. Urutan cek: Syntax -> Build -> Affected behavior -> Static -> Regression -> Package -> Docs.
- **Guard kode (ringkas, rinci di SOP)**: Android 12+/API 31 fokus; immutable state, structured concurrency; I/O di `Dispatchers.IO`; tanpa polling/loop liar; tanpa secret hardcode; Compose: tanpa alokasi berat di body composable, `remember`/`derivedStateOf`, lambda stabil, state animasi dibaca di fase layout/draw; tanpa `TextOverflow.Ellipsis` pada label penting, tanpa ripple default (`indication = null`), ikut DPI/fontScale; UI fixed/tab/sheet kecuali feed riwayat.
- **Cabang paralel (B136)**: bila ZIP yang diunggah tak cocok dengan `[RESUME POINT]` terakhir, curigai sesi paralel SEBELUM menganggapnya lanjutan linear: `diff` struktur + baca `Batch terakhir` dulu. Jangan renumber histori; keputusan user yang LEBIH BARU menang (contoh: heartbeat exact alarm tetap mati meski cabang lain menyalakannya).

---

## 🧭 Status Terkini (state akhir — BUKAN histori)

- **Batch terakhir**: 530 — rapikan EQ Hi-Fi 78; NOT VERIFIED. Sebelumnya 529 — grafik EQ Hi-Fi 78; NOT VERIFIED. Sebelumnya 528 — Hi-Fi 78 gelap bidang dua; NOT VERIFIED. Sebelumnya 527 — permukaan Hi-Fi 78 terang; NOT VERIFIED. Sebelumnya 526 — Hi-Fi 78 (rename, palet, latar); NOT VERIFIED. Sebelumnya 525 — sumur tab sesuai rev20 (ACC); NOT VERIFIED. 524 — 82 PNG -> WebP q85; NOT VERIFIED. 523 — rel dipoles sesuai mockup rev7 (ACC); NOT VERIFIED. 522 — rel navigasi kapsul 3D (mockup A, ACC); NOT VERIFIED. 521 — wajah lembar bawah dipanggang sekali (`bakedSheetFace`) + bibir kartu; temuan CI run 307 dibereskan; NOT VERIFIED. 520 — overdraw lembar bawah: isi & scrim di balik lembar tak digambar, kartu dalam lembar tanpa lempeng; NOT VERIFIED. 519 — kurangi overdraw: latar window null, latar bergambar 1 lapis (peredup dipanggang), butiran kartu mati di tema bergambar; NOT VERIFIED. 518 — teks sekunder/redup semua tema dicerahkan (kontras >= 8.5 / 6.5 atas #24304A), latar bergambar diredupkan 34%; NOT VERIFIED. 517 — Misty Pine diterapkan (`pine_*`, render 3D, 17 benda hutan, latar berkunang-kunang); NOT VERIFIED. 516 — latar tambang diganti render 3D (`obs_bg.webp`) + peredup 18%; NOT VERIFIED. 515 — latar tambang dilukis ulang (satu titik lenyap); Aurora Glass diterapkan (`ag_*`, peta `AURORA_ART`, komposisi beda tiap slot); NOT VERIFIED. 514 — latar Obsidian = tambang vulkanik (`obs_bg.webp`); NOT VERIFIED. Antrean: mockup Aurora Glass (kaca patri) menunggu ACC. 513 — Obsidian: tombol/tab/sakelar/trek slider berbentuk pahatan + lava sesuai rev6; NOT VERIFIED. 512 — Obsidian: 17 formasi ubin berbeda, semua gambar di slot sendiri (tak menimpa teks), latar/garis ombak dibuang; NOT VERIFIED. 511 — tema Obsidian (bawaan) sesuai mockup rev6 ACC: palet, panel pahatan, aset `drawable-nodpi/obs_art_*` (`ObsidianArt.kt`); NOT VERIFIED. Sebelumnya 510 — 4 skin terakhir versi ACC (total 11; NOT VERIFIED). Sebelumnya 509 — skin Cathedral/Pine/Studio versi ACC; 4 skin belum ACC dicabut (total 7; NOT VERIFIED). Sebelumnya 508 — skin widget satu per tema (11; 7 baru di `WidgetSkinArtThemes.kt`; NOT VERIFIED). Sebelumnya 507 — jarak aman sudut skin widget bergambar (`safeInsetDp`; NOT VERIFIED). Sebelumnya 506 — skin widget non-klasik digambar `WidgetSkinArt` (emblem dari `docs/widget_emblem_gen.py`; NOT VERIFIED). Sebelumnya 505 — pratinjau skin widget via `BoosterWidgetProvider.render` (NOT VERIFIED). Sebelumnya 504 — hub Skin Widget terpisah dari tema app (`WidgetSkin.kt`, drawable dari `docs/widget_skin_gen.py`; NOT VERIFIED). Sebelumnya 503 — Old Money palet + ornamen baru (NOT VERIFIED). Sebelumnya 502 — elevasi `SkeuOutlinedButton` bersama, soket B501 dicabut (NOT VERIFIED). Sebelumnya 501 — elevasi tombol Cek Update + komet diturunkan (NOT VERIFIED). Sebelumnya 500 — label Cosmic Dusk + ornamen planet/komet (NOT VERIFIED). Sebelumnya 499 — palet Cosmic Orange multi-warna (NOT VERIFIED). Sebelumnya 498 — sapuan Borealis dihaluskan + teks sekunder #C3D0E3 (NOT VERIFIED). Sebelumnya 497 — sapuan kuas kartu/ubin Borealis (NOT VERIFIED). Sebelumnya 496 — latar Aurora Borealis + label tanpa "Gaya" (NOT VERIFIED). Sebelumnya 495 — identitas Obsidian Tide (NOT VERIFIED). Sebelumnya 494 — Tape Deck 1978 + ubin tema bawaan + rename (NOT VERIFIED). Sebelumnya 493 — Serene M3 diperkaya (NOT VERIFIED). Sebelumnya 492 — Serene M3 + rename label (NOT VERIFIED). Sebelumnya 491 — refactor identitas Old Money (NOT VERIFIED). B490 lolos CI run-281 (480 tes, lint/detekt/SpotBugs bersih). Sebelumnya 490 — refactor identitas Studio Equalizer (NOT VERIFIED). Sebelumnya 489 — refactor identitas Neumorphism (NOT VERIFIED). Sebelumnya 488 — refactor identitas Aurora Glass (NOT VERIFIED). Sebelumnya 487 — ZIP dirampingkan (2 arsip raksasa dibuang, file ini diringkas) + perbaikan SpotBugs `MS_EXPOSE_REP`; NOT VERIFIED. B486 (palet Subzero): laporan CI run 277 = tes 480/480, lint/detekt/ArchUnit hijau, SpotBugs 1 temuan; tampilan HP belum dinilai.
- **Proyek**: aplikasi Android Kotlin + Jetpack Compose, tampil "Boomly"; repo/`applicationId` `com.audioenhancer.booster`/`rootProject.name`/folder Termux tetap `AudioEnhancerPro`.
- **Toolchain (terverifikasi dari berkas)**: AGP 8.7.3, Gradle 8.9 (di-bootstrap workflow, retry 3x), Kotlin 1.9.25 + compose compiler 1.5.15, Compose BOM 2024.09.00 (Compose 1.7.0/M3 1.3.0), compileSdk 34, targetSdk 34, minSdk 24, JDK 17, detekt 1.23.6, `profileinstaller` 1.4.1, Shizuku API/provider 13.1.5. CI: `ubuntu-24.04`, action versi Node 24 (checkout@v7, setup-java@v6, upload-artifact@v7).
- **Isi repo**: 29 berkas Kotlin utama, 33 berkas tes (±477 tes diharapkan), 11 tema, 9 preset bawaan.
- **Validasi terakhir**: CI laporan run 277 (B486): tes 480/480, lint 0, detekt 0, typed 0, ArchUnit 12/0, kompilator 0 warning, SpotBugs 1 (diperbaiki B487, belum dibuktikan CI).
- **HP uji**: INFINIX X6855, Android 16 (API 36). Kegagalan tampilan/crash pasca-B352 = revert `Boomly_v351.zip`.

---

## 🏛️ PILAR SUBSTANSI (acuan utama; tiap pilar = isi + kontrak yang JANGAN dilanggar)

### P1 — Mesin efek audio (global + terikat sesi)
Isi: BassBoost, Virtualizer, Equalizer, LoudnessEnhancer, DynamicsProcessing (limiter master -1 dBFS + MBC 3 band + post-EQ 3 band, profil cadangan `DynamicsProfiles`) di `AudioEnhancerService`, plus Visualizer (spektrum 24 bar). Tiap efek punya `EffectState` (UNAVAILABLE/AVAILABLE/ENABLED/FAILED/CONTROL_LOST).
- **Terikat sesi pemutar (B257)**: `effectSession` 0 = global; >0 = sesi pemutar `started` dari probe `dumpsys audio` (izin DUMP). Tepat satu sesi started -> sesi itu; >1 -> global; kosong -> biarkan. `boundEffectSession` = sesi tempat objek efek benar-benar terikat. JANGAN kembalikan konstruktor ke session 0 tetap; JANGAN menulis `effectSession` di luar `followEffectSession`/serah-terima gagal-pindah/`releaseEffects`; serah-terima playback-start dilewati saat `boundEffectSession == effectSession` (DISENGAJA). Probe read-only (`DumpProbe`); pemutaran memicu probe HANYA bila himpunan pemutar relevan (`PLAYER_USAGES`: UNKNOWN/MEDIA/GAME) berubah. Tanpa izin DUMP = perilaku global lama (nol perubahan).
- **Serah-terima make-before-break (B233-B238)**: efek lama TETAP menyala sampai efek baru dibuat TANPA menyala, diberi nilai tersimpan lewat `applySavedToEffects()` (BUKAN `restoreSavedSettings()`: stempel "user menggeser" palsu menunda penegasan), lalu dinyalakan; efek lama dilepas PALING AKHIR; pembuatan gagal tak boleh menggantikan efek lama yang sehat. Dua tahap: cepat `REBIND_FAST_DELAY_MS` 200 ms + penegasan `REBIND_DELAY_MS` 700 ms (JANGAN dihapus/dipendekkan: terbukti mengatasi "mendem"), `REBIND_FAST_MIN_GAP_MS` 500, `REBIND_SETTLE_MIN_GAP_MS` 150, `REBIND_MIN_INTERVAL_MS` 2 dtk (syarat tes: FAST_DELAY + FAST_MIN_GAP <= DELAY). Kunci identitas pemutar `lastPlayerKey` (JANGAN kembali ke "tanda tangan sama = return"). `DynamicsProcessing` dibangun dengan `Config` TERISI (`buildDynamicsConfig`); angka band HANYA lewat `compressorMbcBand`/`presenceEqBand`/`masterLimiter` (satu sumber); pelepasan lewat `releaseReplacedDynamics` di balik `SDK_INT >= P`. Lintas sesi (`boundEffectSession != effectSession`): urutan efek baru nyala -> lama dimatikan (`silenceReplaced`) -> lama dilepas (B277; JANGAN diperluas ke sesi sama tanpa bukti). Dijaga `EffectGuardPolicyTest`.
- **Effect Guard**: `EffectGuardPolicy` — priority efek 10000 (Bass/Virtualizer/EQ/DP; Loudness tetap normal), pemicu = callback pemutaran/enable-off/control-lost/rute, debounce 400 ms, tick 15 dtk selama ada pemutar media (sehat = diam), pemulihan CONTROL_LOST/disabled/drift, maks 6 intervensi per 30 dtk, jeda 1,5 dtk setelah setter publik. Efek aktif terus sampai user menekan Matikan: `disableEffects()` HANYA dari `ACTION_STOP`. Objek efek yang gagal setelah konstruktor WAJIB dilepas (`attach*` simpan `created`, `releaseQuietly*`; B280, `EffectReleaseGuardTest`).
- **Penyapu efek yatim (B318-B322, `OrphanEffects.kt`)**: di awal proses (hanya dengan izin DUMP) memantau modul efek sisa proses lama; efek proses baru dibuat tanpa menyala dan dinyalakan per jenis begitu yatim jenis itu hilang (tumpang-tindih di log turun dari 60-310 ms ke 0 pada B322); probe sesi SELALU jalan sesudah penyapu; pindah sesi pemutar tak lagi dibatalkan karena tanda tangan kosong (B323/B326). Terbukti di HP (log B321-B322).
- **Izin DUMP via Shizuku (B250-B271)**: SATU perintah `pm grant <paket sendiri> android.permission.DUMP` (tanpa argumen dari pemanggil, dijaga `ShizukuGrantTest`); `UserServiceArgs.tag` HARUS tetap, `ShizukuGrantService` di-keep R8, JANGAN `Shizuku.newProcess`; sukses = izin terbaca ulang. UI = kartu mandiri `DumpAccessCard` (tanpa tombol cabut). Jalur `adb shell pm grant` tetap sah.
- **Reverb DICABUT TOTAL (B270)**: JANGAN membangun ulang `PresetReverb`/`EnvironmentalReverb`/akses Reverb tanpa permintaan eksplisit user. `MODIFY_AUDIO_SETTINGS` dan `FOREGROUND_SERVICE_MEDIA_PLAYBACK` dipertahankan (OEM butuh; tak publish Play Store).
- **Profil cadangan DP (B264/B276)**: `DynamicsProfiles` (tangga profil untuk HP yang menolak konfigurasi lengkap, mis. Samsung SM-S711B); `CompressorReach` FULL/NO_PRESENCE/LIMITER_ONLY menandai slider Compressor/Vocal Focus yang tak berefek di UI (slider tidak dinonaktifkan).

### P2 — Pembentuk suara (kontrol pengguna)
Isi: slider Bass, Virtualizer, Loudness; Equalizer manual (kurva drag + slider per band, state sama); Compressor 3 band + Vocal Focus; Clarity; Gain Keluaran; 9 preset bawaan + preset custom; Auto-Profil per Output.
- **Slider diterapkan lewat slot + worker `Dispatchers.IO`** (EQ B189; Bass/Virtualizer/Loudness/Compressor/Vocal Focus/Clarity B279/B282): setter `BoosterViewModel` hanya menaruh nilai terbaru (`AtomicReference`, last-write-wins) dan membangunkan worker; JANGAN kembali memanggil service langsung di Main. Prefs SENGAJA tidak ditunda sampai drag selesai. Dijaga `SliderApplyCoalescingTest`.
- **Sentuhan slider**: `FeatureControl` = `Box { Slider; Box(matchParentSize).thumbOnlyDrag }` (B305): `Slider` M3 TIDAK boleh menerima sentuh (rawOffset basi -> nilai terhempas ke 0). Tap TIDAK mengubah nilai; nilai berubah hanya lewat drag horizontal yang mulai <= 32 dp dari thumb; JANGAN mengembalikan tap-melompat/`draggable` M3. Snap kelipatan di callback (Bass/Virtualizer 50, Loudness 50 mB, Compressor 5 %, EQ 50 mB; B169), BUKAN `steps=`. Dijaga `SliderDragGuardTest`.
- **Kompresor 3 band (B208-B262)**: band 0 <= 250 Hz / band 1 VOKAL 250-5000 Hz / band 2 > 5000 Hz; rasio 20:1. SWEET SPOT FINAL (Compressor 100% + Vocal Focus 50): bass ambang -36 dB + makeup +16, vokal ambang -25 + makeup +13 (attack 10 ms, rilis 80 ms), treble -36 + 10. Aturan: ambang + makeup band vokal = -12 dB (JANGAN naikkan puncak; selisih vokal-vs-bass <= 10 dB, vokal-vs-treble <= 16 dB, dijaga `CompressorCurveTest`); band vokal TIDAK pernah di-gate; band luar boleh expander ringan; presence vokal post-EQ 2000-4500 Hz; tambah vokal HANYA lewat ambang band vokal; preferensi nada = slider Vocal Focus; jangan menyetel angka band lagi tanpa gejala dari HP. 0% = bypass. DEVICE-VERIFIED (Compressor B121).
- **Clarity (B282)**: pref `clarity` 0-100 (default 0), 4 chip (Mati/Natural 35/Crystal 65/Ultra Immersive 100); band 0 (<= 2 kHz) tak berubah, band 1 +3 dB, band 2 +5 dB di 100%, gabungan dengan presence vokal dijepit 6 dB (`TOTAL_CAP_DB`); `presenceEqBand` membaca Clarity tersimpan sehingga semua jalur tulis (Config, serah-terima, setter) memuatnya; tidak ikut preset. `ClarityCurveTest`.
- **Gain Keluaran (B340-B343)**: pref `output_gain_db` 0..`OUTPUT_GAIN_MAX_DB` 30 (default 0 = mati) = gain INPUT DynamicsProcessing sebelum MBC dan limiter -1 dBFS (konstruktor `Config` dibatasi `CONFIG_OUTPUT_GAIN_PROVEN_DB` 24; sisanya `applyOutputGain`). Saat Compressor mati + gain > 0, `OutputGainGuard` memakai band MBC sebagai pembatas (bass -4 / vokal -1 / treble -3 dB, 20:1, tanpa makeup). Tidak ikut preset; gain > 0 bukan "netral" untuk bypass idle. Log `GainKeluaran: tulis=N dB baca-ulang kanal0=M dB`. NOT VERIFIED di telinga.
- **Preset**: 9 bawaan SEMUA punya `eqBands`. Tabel `presets` (`BoosterScreen.kt`) WAJIB lolos `python3 docs/preset_loudness_check.py` tiap batch yang menyentuhnya: L1 rata-rata kenaikan K-weighted & speaker vs Flat = 3,0 +-0,5 dB; L2 K <= 5,5 dB dan speaker >= 0,5 dB; L3 loudness <= 500 mB, bass <= 700, EQ 60 Hz <= +500 mB; H1 |band EQ| <= 800 mB; koreksi lewat geser EQ seragam/pangkas loudness/BassBoost, BUKAN bentuk EQ. Model sandbox, bukan pengukuran. Custom: simpan Bass/Virtualizer/Loudness (+ `eqBands` opsional; tanpa `eqBands` TIDAK reset EQ manual); export/import JSON atomik per-entry. Auto-Profil per Output opt-in (default mati). Compressor/Clarity/Gain Keluaran/Vocal Focus TIDAK ikut preset.
- **Uji tanpa kompilator**: tes baru hanya memakai API yang sudah dipakai tes lain (B279 gagal karena `File.lineSequence()`); tes teks-sumber: salin pola `readServiceSource()` + `bodyBetween`; penanda akhir irisan = penutup fungsi, bukan nama fungsi sesudahnya (B346).

### P3 — Keandalan & siklus hidup (always-on, hemat baterai)
Isi: foreground service `mediaPlayback` + `START_STICKY` (tipe eksplisit saat runtime, API 29+), `BootReceiver`, watchdog WorkManager 15 mnt, Timer Tidur, Jadwal Otomatis, Hemat Baterai saat netral, Recents exclusion, widget + QS Tile + App Shortcuts, OEM autostart helper, `CrashLogger`.
- **Watchdog 15 mnt DIPERTAHANKAN** (B131 menolak hapus total: fungsi utamanya restart service yang dibunuh OS/OEM). Heartbeat exact alarm ±1 mnt (B127-130) DIMATIKAN PERMANEN (B132, alasan baterai; `canUseExactAlarm()` dead code). JANGAN hapus/kurangi watchdog atau hidupkan heartbeat tanpa permintaan baru user.
- **Android 12+ FGS background-start**: `requestStart()` dari konteks non-UI/non-exempt WAJIB try-catch + fallback `postRecoveryNotification()` (tap-to-restart). Service mati sendiri = cek Autostart/battery OEM dulu sebelum menyalahkan kode.
- **targetSdk TETAP 34** (USER-CONFIRMED B159): target >= 35 melarang `BOOT_COMPLETED` meluncurkan FGS `mediaPlayback` (autostart boot rusak). Warning lint `OldTargetApi` DITERIMA (di-ignore di `lint.xml`). `minSdk` 24 dipertahankan, tetapi Android < 12 TIDAK diprioritaskan (user: B147) — JANGAN buka batch untuk guard/kompat API < 31.
- **Hemat Baterai saat netral (B336-B339)**: saklar Pengaturan, DEFAULT MATI. Aktif: 5 efek mixer dimatikan selama semua pengaturan netral (Bass/Virtualizer/Loudness/Compressor/Clarity/Gain Keluaran = 0, semua band EQ = 0) DAN UI tidak terlihat; keputusan murni `IdleBypassPolicy.shouldBypass(allNeutral, uiVisible, currentlyBypassed)` (UI terlihat = status ditahan); saat berakhir limiter DP dinyalakan dulu; Visualizer tak ikut. `AudioEnhancerService.setUiVisible` dari ViewModel. NOT VERIFIED di HP (risiko: klik saat peralihan).
- **Recents exclusion dinamis (B171)**: selama `isRunning`, task disembunyikan lewat `AppTask.setExcludeFromRecents` (`syncExcludeFromRecents`; sejak B425 hanya bila saklar `hide_from_recents` nyala), BUKAN atribut manifest permanen; JANGAN tambah timer/loop. Efektivitas belum terbukti di HP.
- **Timer Tidur** (timer dalam service, bukan alarm exact; fade-out BLOCKED/di-skip user) dan **Jadwal Otomatis** (`ScheduleWorker`, rantai `OneTimeWork`, bitmask hari `schedule_days`, event telat > 60 mnt dilewati, preset per jadwal lewat prefs, fallback notifikasi id 1003). Keduanya belum DEVICE-VERIFIED.
- **Widget/Tile**: `updatePeriodMillis` 30 mnt; resync paksa tiap tick watchdog, `onStartListening()` tile, dan `MainActivity.onResume`; aksi toggle widget membaca `isRunning` live. Tahan ubin QS membuka app (`QS_TILE_PREFERENCES`, B344).
- **Hemat tenaga UI**: loop polling ViewModel berhenti saat UI tak terlihat (`uiActive`/`awaitUiActive`); spektrum dijeda bila tak dibaca > `SPECTRUM_IDLE_MS` 3 dtk; I/O crash log di `Dispatchers.IO`. Sisa 3 loop 1 Hz di composable sengaja dibiarkan.

### P4 — UI, tema, dan kinerja render
Isi: 7 tema dark-only, mesin kedalaman, layout, haptic, bilah tab.
- **Tema** (`AppThemeStyle`: AMOLED_GLASS, RADICAL_SKEUO, SKEUOMORPHISM, STUDIO_EQ, SERENE_M3, OLD_MONEY, SPACE; nama tampil Midnight Glass default, Aurora Glass, Neumorphism, Hi-Fi 78, Serene M3, Old Money, Cosmic Orange). Key persist & id internal = Protected Asset (`amoled_glass`, `radical_skeuo`, `skeuomorphism`, `studio_eq`, `serene_m3`, `old_money`, `space`): JANGAN rename (Cosmic Orange tetap `SPACE`/"space"). Semua toggle mati = Midnight Glass. Material You (dynamic color) opt-in, default mati. Aksen per-fitur independen dari tema. Tiap tema punya bahasa bentuk unik (B219): gelembung / arch / leaf / modul rak / potong / plakat chamfer (Old Money & Serene facet CHAMFER tak diubah).
- **SEDANG DIGANTI (B366+, instruksi user 19 Des 2026: adopsi penuh `docs/Modular_3D_Relief_Engine_Spec.txt`, menggantikan mesin kedalaman bersama di bawah)**: rencana fase di bagian "Migrasi Mesin Relief". Selama fase 2-5 belum menyentuh sebuah komponen, komponen itu TETAP memakai `DepthStyle` lama; JANGAN mencampur dua mesin di SATU komponen.
- **Uji mesin R8 (B408)**: hub tab Izin = 4 ubin padat (inti/opsional/otomatis + Uji mesin); halaman `IZIN_PAGE_ENGINE` menjalankan `EngineProbe.runAll` (`Dispatchers.IO` sejak B413) dan menampilkan 14 baris + salin laporan. Hasil bermakna di APK RILIS (uji `R8_MODE` = WARN bila nama tak dikaburkan). Berkas prefs sementara `engine_probe_tmp` dihapus lagi. B413: `EFFECTS_LIVE` membuat Equalizer/BassBoost/Virtualizer/LoudnessEnhancer/(DynamicsProcessing API 28+) di sesi hasil `generateAudioSessionId()` (prioritas 0, tak pernah dinyalakan, dilepas di `finally`; gagal = WARN); `SHIZUKU` TIDAK memicu dialog (binder mati/izin Shizuku belum ada = WARN), mengikat `ShizukuGrantService` dengan tag SENDIRI `boomly-engine-probe` (proses terpisah dari izin DUMP/pasang senyap) lalu mengirim `CODE_GRANT` dengan token antarmuka SALAH (`EngineProbe.WRONG_TOKEN`, wajib beda dari `ShizukuGrantService.DESCRIPTOR`) yang ditolak `enforceInterface` SEBELUM `pm grant` jalan; layanan dilepas `remove=true`. JANGAN pakai `CODE_REVOKE/INSTALL/COMPILE/DESTROY` di probe (dijaga tes). Tambah kelas yang dicari lewat nama/refleksi -> tambah ke `namedClassesResult`/`constructorsResult`; tambah nilai emas mesin -> `mathCurves`/`mathGuards` (samakan dgn tes unit). Tiap `EngineProbeId` WAJIB punya string `engine_probe_<id>` ID+EN + pemetaan di `engineProbeTitle` (dijaga tes).
- **Tab terakhir (B407)**: tab layar utama (`last_main_tab`, 0..3) dan tab Pengaturan (`last_settings_tab`, 0..3) disimpan di `PrefsHelper` tiap berubah (IO) dan dipakai sebagai nilai AWAL `rememberSaveable` (peluncuran dingin); rotasi/pemulihan proses tetap lewat `rememberSaveable`. Nilai di luar rentang = tab 0. Halaman dalam tab (`kontrolPage`/`tampilanPage`/`bantuanPage`/`izinPage`/`dataPage`) SENGAJA tidak dipulihkan (selalu mulai dari ubin). Jumlah tab berubah -> perbarui `HORIZONTAL_TAB_LAST_INDEX`/`SETTINGS_TAB_LAST_INDEX` (batas baca sudah mengikuti). Tak ada saklar di Pengaturan (selalu aktif).
- **Knob per tema (B405, `DepthStyle.knobShape` + `knobDecor`)**: tiap tema punya siluet UNIK + motif ukiran statis di dalam knob: Midnight Glass lingkaran + manik kaca (BEAD); Aurora Glass jendela lengkung 50/50/6/6 % + lengkung dalam & batu kunci (ARCH); Neumorphism daun 32/6 dp + tulang daun (VEIN); Studio Equalizer tutup fader "D" + alur genggam (GRIP); Serene oktagon + bezel dalam & 4 paku (BEZEL); Old Money lencana (potong 14/14/36/36 %) + bingkai, paku, belah ketupat (PLAQUE); Cosmic Orange komet (ekor lancip kanan-bawah) + orbit/satelit di thumb (ORBIT; tombol daya tetap orbit ornamen B349); Aurora Borealis pelat instrumen (potong kiri-atas/kanan-bawah) + siku HUD & tanda silang (RETICLE). Motif dibangun SEKALI di cache gambar (`buildKnobMotif`), <= 4 `drawPath`, tanpa animasi/layer/blur; thumb switch 16 dp TETAP polos; JANGAN menambah motif per-frame atau menggandakan satu motif ke dua tema (dijaga tes). Dekor WAJIB di atas profil pemakainya (inisialisasi berurutan). B406: SETIAP knob berkedalaman juga digambari 2 lapis siluet (wajah kilau `rimLight` + garis tepi gradien `rimLight` -> aksen) SEBELUM motif; lapis gambar maks 6; bentuk ekstrem (Aurora alas 2 %, Studio D 3/50 %, lencana 20/44 %, komet ekor 3 %, Borealis potong 34 %) — JANGAN dilunakkan kembali tanpa keluhan baru.
- **Mesin kedalaman (`DepthStyle`, `Theme.kt` + `SkeuomorphicComponents.kt`)**: aktif di SEMUA tema (pelat timbul, sumur cekung, bevel facet menurut cahaya kiri-atas, bayangan jatuh, butiran). Profil tema didefinisikan DI ATAS `*SkeuTokens` di `Theme.kt` (inisialisasi top-level berurutan; di bawah = `null` diam-diam). Tuning = angka profil, BUKAN menyentuh mesin; komponen baru WAJIB membaca `LocalSkeuTokens`. Cabang `depth == null` = fallback lama, dibiarkan.
- **Old Money**: burgundy terang `0xFFB4455A` + sage-hunter `0xFF8FA58E` + gading, permukaan charcoal-cokelat netral; JANGAN kembali ke emas antik, JANGAN latar kemerahan, JANGAN hitam/putih murni; font `FontFamily.Serif` sistem.
- **Cosmic Orange (B324-B352)**: latar kosmos dirender SEKALI ke bitmap kecil (`SPACE_BACKDROP_SCALE` 0,25) dan sejak B352 seluruh latar = `SpaceBackdropLayer` (layer luring di Box saudara belakang konten; `safeDrawingPadding()` di Box isi; pohon komposisi sama untuk semua tema); kartu tema berornamen = `depthPlateLayer` (klip + layer luring) di `SkeuCard`/`SkeuTintedCard`, tema lain tetap `clip(shape)`. Ornamen HANYA lewat `DepthStyle.ornament`/`DepthParts.ornament`: SEDIKIT, BERVARIASI per kartu, MURAH (maks 12 panggilan gambar per kartu, tanpa animasi/blur/loop; menyebar merata = rame + berat, pelajaran B348-B351). JANGAN menaruh konten layar di `SpaceBackdropLayer`; JANGAN memasang `graphicsLayer(Offscreen)` di lambda gambar ornamen; dijaga `SpaceBackdropTest`. Widget beranda MASIH skin Space biru (B325), belum ikut Cosmic Orange.
- **Aurora Borealis (B390+, `AURORA_BOREALIS`, id/kunci "aurora_borealis", tampil "Aurora Borealis")**: dark-only biru-malam + aksen zamrud/sian; simbol HARUS berawalan `Boreal*` (`Aurora*` = milik "Aurora Glass"/`RADICAL_SKEUO`, JANGAN dicampur). Fase 1 = palet Fase-0 statis; sisanya bertahap lihat bagian "Adopsi Tema Aurora Borealis". JANGAN menambah timer/animasi tema tanpa keputusan user (Fase 5).
- **Layout**: **Pengaturan (B358) = 4 tab `SkeuTabBar` (Aplikasi: update+navigasi layar utama; Waktu: Timer Tidur+Jadwal; Audio: Hemat Baterai+Auto-Profil; Data: Cadangan+Log Debug+Statistik), isi tab tetap punya 1 scroll vertikal HANYA sebagai jaring pengaman (fontScale/layar kecil); state tab `rememberSaveable`.** Layar utama: default = 1 scroll vertikal; Mode Tab Horizontal (Kontrol/Tampilan/Bantuan/Izin; tab Izin B354 = `PermissionDashboardTab`, baca-saja, jangan memberi/mencabut izin sendiri; bilah tab >3 label memakai padding 4 dp + labelMedium) opt-in di Pengaturan, tap-tab + swipe lintas tab lewat `detectHorizontalDragGestures` di Box induk (B141). JANGAN `HorizontalPager`/auto-height (regresi UI parah, B104-B105).
- **Bilah tab = 1 pill timbul meluncur** (B191-B195): JANGAN kembali ke 3 kunci per-tab atau bobot font beda antar lapisan label; glide `tween` ease-out `depthTabSettleMs`; drag = spring `DepthTabFollowSpec`.
- **Haptic**: SEMUA lewat `rememberAppHaptics()` (`AppHaptics` -> `Vibrator`, izin `VIBRATE`); JANGAN `LocalHapticFeedback.current` (nol getar di HP user).
- **Snackbar** = `SkeuSnackbar` bertema; antrean dibuang dulu (`currentSnackbarData?.dismiss()`).
- **Kinerja**: Baseline Profile = SATU baris wildcard `HSPLcom/audioenhancer/booster/**->**(**)**` + `profileinstaller` >= 1.4.0 (JANGAN dicabut/diturunkan; tanpa komentar `#`; dijaga `BaselineProfileGuardTest`); jank buka dingin = biaya kode belum terkompilasi (terbukti B313; B380: gulir telat pasca-B379 juga = kode belum terkompilasi, uji `cmd package compile` oleh user; kompilasi otomatis `-m speed` via Shizuku sekali per pemasangan + restart proses saat hening, `ProfileCompilePolicy`; tanpa Shizuku = perilaku lama; JANGAN diubah ke polling/restart saat audio diputar); `FirstDrawGate` menunda bind/start service sampai sesudah frame pertama (B312); `StartupTrace` DICABUT. Tema Space terbukti GPU-bound (UI thread ±1 ms, GPU ±15 ms) -> kandidat optimasi selalu di sisi GPU/draw.

### P5 — Distribusi, rilis, dan pembaruan
- **CI rilis (`build.yml`)**: satu job: keystore lengkap (4 secret) = langsung release signed (build debug yang duplikat DILEWATI sejak B381; kegagalan kompilasi tetap tertangkap lewat `assembleRelease`, log = `AEP_log-fail-release_batch-<B>_run-<N>`); secret tak lengkap = build debug saja (verifikasi kompilasi, `AEP_log-fail-debug_batch-<B>_run-<N>`) dan release di-skip -> artifact APK `AEP-v<versi>-run<run_id>-release` -> GitHub Release tag `v<N>-run<run_id>`, judul memuat `(Run #<N>)`. JANGAN ubah nama tag/judul/nama berkas APK (dibaca `UpdateManager`). Artifact APK diunggah SEBELUM publish; `softprops/action-gh-release` `continue-on-error` + cadangan `gh release create` dengan jeda bertahap (step cadangan sengaja tanpa `continue-on-error`). Body Release = entri CHANGELOG teratas. Gagal build = artifact `AEP_log-fail-*`. Bootstrap Gradle wrapper retry 3x. **B356**: `timeout-minutes: 45`; checkout diulang 1x setelah jeda 45 dtk; step `Preflight koneksi` (fail-fast: `services.gradle.org` + `api.github.com` wajib, host Maven hanya peringatan); build debug/release lewat `$RUNNER_TEMP/gradle-retry.sh` (ulang maks 3x HANYA bila log memuat tanda galat jaringan; galat kode = gagal langsung); timeout/retry unduhan Gradle via `GRADLE_NET_OPTS`. **B381**: cache Gradle manual (`actions/cache/restore@v4` tiap run; `cache/save@v4` HANYA saat miss; kunci = bulan UTC + hash `**/*.gradle*`/`gradle.properties`/`config/**`; menggantikan `cache: 'gradle'` setup-java), `concurrency` grup `build-release-<ref>` cancel-in-progress (risiko sempit: pembatalan tepat di tengah publish Release; Stale Run Guard tetap), izin `actions: read`, langkah akhir non-blocking `ci-timeline.sh` menulis durasi tiap langkah ke ringkasan run. Analisis/laporan di `android-artifact.yml` (B382: matrix paralel).
- **Pembaruan dalam app (`UpdateManager`)**: cek saat UI terlihat (jeda 30 dtk sukses / 15 dtk gagal, coba ulang maks 3x, hanya selagi UI terlihat), `CheckResult` (Available/UpToDate/Failed/RateLimited; 403/429 bertanda rate-limit menahan cek otomatis, cek manual tak diblokir), gagal TIDAK mengosongkan banner, ETag tidak dipakai; banner memuat "Yang baru". Unduh = Okio chunk-streaming (DILARANG `readBytes()`). Pasang: Shizuku `pm install -r -S` bila hidup + diberi izin (B344, `ShizukuInstaller`), selain itu atau bila gagal = installer sistem. **B367 pembaruan senyap otomatis**: rilis `Available` (cek otomatis/manual) + Shizuku hidup DAN sudah diberi izin (`ShizukuInstaller.readyWithoutPrompt`, tanpa dialog) -> `startSilentUpdate` mengunduh sendiri, menunggu `uiActive == false`, lalu `pm install -r` (`install(..., promptForPermission = false)`); TIDAK pernah memakai installer sistem/dialog/snackbar gagal di jalur ini; sekali per rilis per proses (`silentTriedRun`); ketukan manual membatalkan job yang menunggu. JANGAN menambah fallback installer sistem atau dialog izin ke jalur otomatis. **B372 penahanan**: Shizuku terpasang tapi mati/izin belum ada -> APK terunduh ditahan (`heldApk`), TANPA dialog sistem; dilanjutkan oleh pendengar binder (`ShizukuInstaller.listenServerStarted`) atau `setUiActive(true)`; ketukan Pasang kedua = installer sistem (jalan keluar); JANGAN menambah polling/loop untuk menunggu Shizuku; unduhan lama dipakai ulang (`UpdateManager.reusableDownload`). Belum DEVICE-VERIFIED: banner instan tanpa Cek Update (B301), pasang diam via Shizuku (B344), pembaruan senyap otomatis (B367).
- **Versi**: lihat Versioning Lock. `app/build.gradle.kts` JANGAN diubah untuk versi.

### P6 — Observabilitas & disiplin validasi
- **Laporan CI non-blocking (`android-artifact.yml`, "Android CI Artifact for Claude")**: detekt (whitelist 35 rule), `detektDebug` typed, Android Lint, ArchUnit (`ArchitectureTest`, 12 aturan lapisan UI <-> service searah + guard Feature Lock), SpotBugs (`-Pboomly.spotbugs=true`, SARIF, filter `config/spotbugs/exclude.xml`), tes unit, peringatan kompilator -> 1 berkas `laporan-untuk-claude.txt` di artifact `AEP_report_batch-<B>_run-<N>` (retensi 7 hari). **B382 fan-out/fan-in**: job `analyze` = matrix `part` (5 runner paralel; tiap bagian kompilasi sendiri, cache Gradle per bagian simpan-hanya-saat-miss, Robolectric offline HANYA bagian `test`) mengunggah `lf-part-<part>` (retensi 1 hari: log + `gradle-exit-<part>.txt` + `app/build/reports|test-results`); job `report` (`needs: analyze`, `always() && !cancelled()`) `download-artifact@v7` (`merge-multiple`) -> `gradle-exit.txt` gabungan -> `build-report.sh` -> unggah laporan -> hapus `lf-part-*` (DELETE API, `actions: write` hanya di job itu). Anti-tabrakan merge: bagian `arch` membuang `test-results`, `test` membuang `reports/archunit`, `typed` membuang `detekt.xml`. Bagian hilang = `n/a`/NOT VERIFIED (tak pernah "bersih"). Format laporan/penanda proyek/nama artifact TIDAK berubah Gerbang validasi proyek = lintDebug + detekt; sisanya INFORMASI. DILARANG dijadikan blocking atau menambah severity `fatal`. `NOT VERIFIED` != bersih. Rule baru hanya bila ada bukti temuan; `TooGenericExceptionCaught`/`SwallowedException` sengaja mati. False positive lint = `@SuppressLint` PER-FUNGSI + komentar alasan, bukan ignore global. Untuk tugas konfigurasi pipeline kerjakan HANYA yang diminta. **B356**: JAR Robolectric `android-all-instrumented` (`ROBO_ANDROID_ALL`, harus ikut versi Robolectric 4.13) diunduh SEKALI (retry 4x + SHA-1) ke `~/.robolectric-android-all` + `actions/cache@v4`, tes jalan offline via `JAVA_TOOL_OPTIONS` (`robolectric.offline`/`robolectric.dependency.dir`); gagal unduh = mode online lama (tanpa regresi). Semua invocation Gradle via `gradle-retry.sh` (tes: 1x, tanpa ulang).
- **Triase laporan**: mulai dari blok `PENANDA PROYEK`: wajib `PROJECT=AudioEnhancerPro`, `APPLICATION_ID=com.audioenhancer.booster`, `GRADLE_ROOT_PROJECT=AudioEnhancerPro`; beda = laporan proyek lain, STOP. `BATCH_PROJECT_STATE` = angka `Batch terakhir` di file ini; `RUN_NUMBER` laporan != versionCode APK. `DETEKT_TYPED_DIAG` harus memuat `config=detekt.yml,detekt-typed.yml`. Nama artifact memakai singkatan `AEP` (aturan baris 1).
- **Ekspor Log Debug (Pengaturan, `DebugLogExporter.kt`)**: membaca logcat app sendiri (tanpa izin `READ_LOGS`), `DebugLogRing` (penampung berjalan, generasi `RingGeneration`), `FrameStats` (FrameMetrics, API 31+), memori/GC, CPU proses, cuplikan jalur audio + `dumpsys` flinger/policy bila izin DUMP ada, bagian bypass idle; hasil di `Documents/AudioEnhancerPro/debug/aep_debug_<tgl>.txt` via MediaStore (maks 10 berkas, `MAX_LINES` 10.000, derau disaring tanpa membuang baris efek/serah-terima/crash). Folder `debug/` SENGAJA terpisah dari `logs/` (milik `CrashLogger`; banner crash membaca `logs/`). Baris `getParameter:` dan banjir `AudioEffect command()` dibuang.
- **`CrashLogger`**: uncaught exception -> MediaStore API 29+ (rotasi maks 50), menangkap `Throwable`; `sortOrder` TANPA `LIMIT` (insiden "Invalid token LIMIT"). Dilarang menambah logger di luar scope.

---

## 📌 Keputusan sadar lain (JANGAN diubah tanpa alasan baru dari user)
- **Brand kosmetik = "Boomly"** (string `app_name`, `app_title`, notifikasi, tile, onboarding); tetap TIDAK ikut rebrand: `applicationId`/`namespace`, `rootProject.name`, nama workflow, nama APK/artifact CI, `CrashLogger.APP_FOLDER`, repo, folder Termux. String baru yang menyebut app WAJIB "Boomly".
- **Panduan `Tinjauan_Solusi_AudioEnhancer.md` (B175) dan `AUDIO_BOOSTER_ARCHITECTURE_GUIDE.md` (B221) = diaudit, TIDAK diterapkan** (DataStore, Audio Focus, dll. bentrok keputusan permanen/regresi; Audio Focus akan menjeda app musik user). Satu-satunya hasil: tipe FGS eksplisit saat runtime + `ForegroundServiceManifestTest`. Kandidat belum diputuskan: `android:allowBackup="false"` (sekarang `true`) — tawarkan HANYA bila user minta.
- **Upgrade toolchain lanjutan di luar planning**: AGP/Kotlin/BOM sudah naik hingga AGP 8.7.3/Kotlin 1.9.25/BOM 2024.09.00 (B286, B314-B316, terbukti CI run 113); naik lagi (Kotlin 2.x butuh migrasi plugin compose + cek detekt 1.23.6; compileSdk/targetSdk 35 = perubahan perilaku) hanya bila user minta, satu variabel risiko per batch.
- **Preset = kontrak data**: data `Preset`/JSON preset JANGAN diperluas dengan efek/parameter baru tanpa keputusan user (Clarity, Compressor, Gain Keluaran SENGAJA tidak ikut preset).
- **Slider EQ individual** `wrapInCard=false` (sudah di kartu "Equalizer Manual", hindari kaca-di-atas-kaca).
- **OEM Autostart (`OemAutostartHelper.kt`)**: jangan menambah nama Activity dari ingatan (kandidat Infinix/Tecno/itel paling tak terverifikasi); DB sudah mencakup Xiaomi/Oppo/Vivo/Huawei/Samsung/Transsion/OnePlus/Asus dengan try/catch + fallback App Info.
- **Preview**: `docs/preview/current.html` = mockup HANYA Midnight Glass; sinkronkan bila perubahan visual besar menyentuh varian itu. Guide desain baru yang mirip tapi beda detail: cek dulu apakah koreksi/ganti total sebelum dianggap iterasi (pernah B33 -> B34).
- **Pipeline widget**: skin Space B325 dibangkitkan `docs/widget_space_gen.py` (>5 file; pecah per batch bila diubah); token warna bersama `values/widget_theme.xml`.

---

## ⚠️ Belum terbukti / risiko terbuka
- Daftar uji HP rinci B352-B421: `docs/archive/PENDING_UjiHP_dan_fase_B352-B421.md` (buka hanya bila ada gejala terkait).
- Belum DEVICE-VERIFIED (inti): Gain Keluaran + `OutputGainGuard`, Clarity, Hemat Baterai saat netral, pasang senyap, Timer Tidur, Jadwal Otomatis, Auto-Profil per Output, fallback EQ 5-band.
- Spektrum di Infinix: kartu diduga disembunyikan di Pengaturan; tunggu log berisi `Spektrum: kartu tampil=`.

## 📋 TODO / ROADMAP (aktif)
- **SELESAI (jangan dibuka lagi tanpa diminta)**: Fase 0 (robustness audio), Fase 3 (audit polish; B285), M0-M9 (CI gate, rotasi state, preset per jadwal, DB OEM, statistik lokal, audit recomposition, bersih warning lint), EQ curve editor, Scheduler, Export/Import preset, Sleep timer, 7 tema + mesin kedalaman, Compressor/Vocal Focus/Clarity/Gain Keluaran, penyapu yatim, update dalam app, jaring analisis statis.
- **Langkah berikut**: (1) CI B451; (2) uji HP visual B451; (3) atas permintaan user: widget beranda ikut Cosmic Orange (>5 berkas = pecah) atau audit anti-jank temuan 1 (ukur dulu).
- **Track manual user**: T1 commit `gradlew` + `gradle-wrapper.jar` permanen (`gradle wrapper --gradle-version 8.9`, 4 berkas; membuka pre-commit hook; repo kini di-bootstrap CI); T2 uji device swipe lintas tab + Jadwal Otomatis.
- **BLOCKED / tidak direkomendasikan**: M6 cloud backup preset (butuh OAuth Google, bentrok guard secret, user tak publish Play Store); fade-out Timer Tidur (user skip).
- **DI LUAR PLANNING (jangan dikerjakan proaktif)**: guard/test Android < 12; hapus/kurangi watchdog atau hidupkan heartbeat; `HorizontalPager`/auto-height; retry gatekeeper slider selain `thumbOnlyDrag`; Fase 4 (kompat device), Fase 5 (feature backlog maintenance mode) dan kandidat iOS-look Fase 7 D/E/F (nav bar large-title collapsing, audit `OnboardingScreen`, ikon ala SF Symbols) tanpa arahan user; per-app profile, Android Auto/Wear; upgrade AGP/Kotlin/BOM; membangun ulang Reverb.
- **Definisi "tamat"** (4 kondisi bareng): fungsional lengkap; runtime-verified di HP (bukan cuma statis); CI hijau stabil berkali-turut; 0 TODO Medium/High. Gap tersisa = poin 4 "Belum terbukti". "next"/"lanjut" tanpa nama fitur = item tak-terblokir berikutnya di atas, BUKAN menahan untuk validasi.

---

## 🧪 Audit anti-jank — backlog bertahap (B355; kerjakan 1 tahap per sesi, 1-2 berkas)
- **Tahap 2 (B357, SELESAI sebagian)**: sudah — `SLEEP_MINUTES_SHORT/LONG` top-level, `remember(minutesOfDay)` label `ScheduleTimeRow`, `remember` gradien `SkeuTintedCard`. SISA `.shadow(elevation = State)` tombol daya/thumb switch = SELESAI B376 (Compose 1.7 `Modifier.shadow` memang `graphicsLayer { shadowElevation }`, jadi bentuk identik). `formatSleepRemaining` (fungsi biasa, bukan composable) dibiarkan.
- **Tahap 3 (butuh data)**: `TabPageContent` adalah composable lokal yang menangkap semua state `BoosterScreen` -> kemungkinan seluruh tab direkomposisi tiap geser slider; ukur dulu (laporan Compose compiler / frame stats di Ekspor Log Debug). Strong skipping TIDAK aktif (compose compiler 1.5.15, tanpa flag); mengaktifkannya = perubahan konfigurasi build, verifikasi nama flag di developer.android.com sebelum menyentuh `app/build.gradle.kts`, satu variabel risiko per batch.
- **Audit v374 (B375, statis, NOT VERIFIED; kerjakan 1 temuan/sesi)**: (1) slider = `mutableFloatStateOf` di scope `BoosterScreen` (±baris 907-913) dibaca di komposisi + `TabPageContent` lokal tak bisa di-skip -> ukur dulu (= Tahap 3); (2) param `List` tak stabil: `EqCurveEditor` SELESAI B423, bilah tab SELESAI B424; rincian lama: `SkeuTabBar.labels` (perlu juga `remember` lambda `onSelect` di `BoosterScreen.kt`/`SettingsScreen.kt`, karena `haptics` tak stabil), `DepthTabLabelRow.labels`; asal temuan: `SkeuTabBar.labels`, satu composable tab lain (`SkeuomorphicComponents.kt` ±1807), `EqCurveEditor.centerFreqsHz/levels`; (3) SELESAI B376 (`.shadow(elevation = State)` tombol daya + thumb `LegacySkeuSwitch` -> `graphicsLayer { shadowElevation }`; tak ada lagi `animate*AsState` yang dibaca di komposisi — ReliefSwitch, SkeuTabBar, spektrum, slider-thumb sudah di fase gambar/layout); (4) SELESAI B375 (`sleepNow` Timer Tidur); (5) SELESAI B377 (`ClarityPresetRow(selectedLevel)` + label di-`remember`; `ReliefSwitch` bentuk konstanta + `depthDraw` cache jalur tint; `dragEndHandler` di-`remember`; sisa kecil yang sengaja dibiarkan: lambda `pick` per chip); (6) `DepthBitmapStore.build()` (3x `BlurMaskFilter`, kunci memuat w x h) jalan sinkron di UI thread dalam `drawWithCache` -> hilang bersama mesin lama di Fase 6. Di luar Anti-Jank: polling `while+delay` spektrum 50 ms/status 1 s di `BoosterViewModel` dan 1 s di `BoosterScreen`/`SettingsScreen`. Risiko GPU belum terukur: `drawSlab` ±9 operasi gambar + `clipPath` per elemen relief.
- **Sudah patuh**: tidak ada `LazyColumn`/`LazyRow`; Baseline Profile wildcard + R8 dijaga tes; `EqualizerBands` `@Immutable` (B190); slider lewat worker IO (B279/B282); switch thumb memakai `offset {}` (B287).

## 📐 Kebijakan anti-scrolling (instruksi user 18 Des 2026) — ringkas; rincian tahap B358-B365 = `docs/archive/PROJECT_STATE_ANTISCROLL_B358-B365.md`

Prinsip: layar fixed/viewport-fit; kelompokkan lewat tab/sheet; scroll hanya jaring pengaman, KECUALI feed riwayat/log. DILARANG `HorizontalPager`/auto-height (B104-B105) — pakai tab bersyarat (`if (tab == k)`). SELESAI (NOT VERIFIED di HP): Pengaturan 4 tab (B358), `FlowRow` pil/chip (B360-B361), `TabRow` layar utama (B364), tab Kontrol = ubin -> `ModalBottomSheet` (B362), tab Tampilan = grid ubin gaya (B365; B390: menangani jumlah ganjil). **Tahap 4b (sisa, BUTUH KEPUTUSAN USER)**: layar utama default = 1 scroll vertikal (permintaan user B97) vs Mode Tab Horizontal default.

## 🧱 Mesin Relief (B366-B397) — kontrak aktif
- Tanpa blur/RenderEffect/shader/ripple (dijaga `ReliefEngineTest`). Ekstrusi padat lurus ke bawah (X = 0).
- Keputusan user: ornamen, butiran, alur ukir, dan bentuk per tema DIPERTAHANKAN, dipanggang sekali (zero recomposition). Jangan usulkan menghapusnya.
- Rincian fase: berkas arsip di atas.

## 🌌 Aurora Borealis (B390-B421) — kontrak aktif
- Fase 1-5 selesai. Siklus fase warna TANPA timer (timer 20 dtk hanya bila user meminta eksplisit). Rincian: berkas arsip di atas.

## 🚧 Batasan sandbox Claude (lesson permanen)
- TIDAK ada Gradle/Android SDK/emulator: kompilasi penuh mustahil. `kotlinc` 1.9.25 (unduh dari `github.com/JetBrains/kotlin/releases`) hanya untuk memeriksa SINTAKS berkas yang diubah (saring galat sintaks; referensi Android tak ter-resolve = wajar); kompilasi semua berkas sekaligus kehabisan RAM (exit 137). Bukan pengganti CI.
- detekt/Lint/SpotBugs tak bisa dijalankan; baca `laporan-untuk-claude.txt` sebelum menyimpulkan temuan. Nama rule detekt dari ingatan bisa salah.
- **Jangan import API dari ingatan** (B374: `drawOutline` = salah lagi, padahal komentar B54 di `SkeuomorphicComponents.kt` sudah mencatatnya; SEBELUM memakai fungsi gambar/impor baru, `grep` berkas dan tes proyek untuk preseden, pakai `drawPath(outline.toDepthPath(), ...)`; `kotlinc` tanpa classpath TIDAK menangkap referensi hilang): `Paint.asFrameworkPaint()` adalah MEMBER (B180 gagal CI); `awaitFirstDown` ada di `androidx.compose.foundation.gestures` (B139). Pakai simbol yang SUDAH terbukti compile di berkas lain proyek. Constructor/parameter API jarang (`DynamicsProcessing.*`) cek `developer.android.com` dulu (insiden `inUse`, B85). API Compose pertama kali dipakai = turunkan confidence.
- **KDoc**: jangan menulis `[ ... ]` kecuali tautan simbol valid (`[INSTALL_FAILED_...]` menggagalkan kompilasi, B345); pakai kurung biasa.
- `?attr/...` di drawable XML framework WAJIB `?android:attr/...` (AAPT2 FAILED, v1.41). `const val` hanya literal yang bisa di-resolve compiler (`Environment.*`/`Build.*` bukan). `Surface`/`Card` warna custom butuh `contentColor` eksplisit (auto `contentColorFor` jatuh ke hitam). Value YAML berisi `#<...>` WAJIB di-quote (B78).
- ZIP project TIDAK dibungkus folder induk: `unzip -d` HARUS ke folder proyek itu sendiri. Artifact CI berbungkus folder `AudioEnhancerPro-<run>-run<id>/` -> kemas ulang dari DALAM folder itu.
- Siklus tanpa compiler: perubahan VISUAL murni -> `docs/preview/current.html` dulu; perubahan LOGIC -> siklus penuh zip -> Termux -> CI -> install (~5-10 menit/putaran; repo publik = menit Actions gratis).
- Insiden lama yang masih relevan: laporan "service/notifikasi mati sendiri" = battery/task manager OEM, bukan bug kode; `readBytes()`/`GlobalScope`/`Timer`/`Thread.sleep`/`System.exit`/`System.out` dilarang (ArchUnit Feature Lock).

---

## 🗂️ Struktur proyek (state saat ini)
`app/src/main/java/com/audioenhancer/booster/`:
- **Mesin & layanan**: `AudioEnhancerService.kt` (FGS, 5 efek + DP + Visualizer, `EffectGuardPolicy`, `CompressorCurve`/`ClarityCurve`, serah-terima, sleep timer, recents exclusion, idle bypass), `OrphanEffects.kt` (penyapu yatim + `DumpProbe` murni), `DynamicsProfiles.kt` (tangga profil DP + `CompressorReach`), `IdleBypassPolicy.kt`, `OutputRouteLabel.kt` (nama ramah rute keluaran), `ServiceWatchdogWorker.kt`, `ScheduleWorker.kt`, `BootReceiver.kt`, `WatchdogAlarmReceiver.kt` (dorman sejak B132).
- **Izin/pasang via Shizuku**: `ShizukuGrant.kt` (`ShizukuGrantService`, `DumpCardPolicy`), `ShizukuInstaller.kt` (pasang diam `pm install`).
- **UI**: `MainActivity.kt` (lifecycle, launcher izin, shortcut, `FirstDrawGate`), `BoosterScreen.kt` (layar utama, 9 preset, kartu-kartu, banner), `SettingsScreen.kt`, `OnboardingScreen.kt` (6 halaman, belum diaudit gaya iOS), `SkeuomorphicComponents.kt` (atom UI + mesin kedalaman + `FeatureControl`/`thumbOnlyDrag`/`SkeuTabBar`/`AppHaptics`), `Theme.kt` (8 tema, token, profil kedalaman, `SpaceBackdropLayer`), `EqCurveEditor.kt`, `FirstDrawGate.kt`, `BoosterViewModel.kt`, `PermissionDashboard.kt` (policy murni `PermissionMonitorPolicy` + tab Izin).
- **Data & util**: `PrefsHelper.kt` (semua persistence), `UpdateManager.kt`, `DebugLogExporter.kt` (+ `DebugLogFormat`, `DebugLogRing`, `FrameStats`), `CrashLogger.kt`, `OemAutostartHelper.kt`, `ShortcutHelper.kt`, `BoosterWidgetProvider.kt`, `QuickToggleTileService.kt`, `AudioEnhancerApp.kt`.
- **Tes** (`app/src/test`): 29 berkas — penjaga teks-sumber (EffectGuardPolicy, EffectRelease, EffectSession, SliderApplyCoalescing, SliderDragGuard, SpaceBackdrop, BaselineProfileGuard, ForegroundServiceManifest, SettingsRotationState, IdleBypassPolicy), kurva (CompressorCurve, ClarityCurve, OutputGainGuard), murni (DumpProbe, DynamicsProfiles, OrphanEffects, FirstDrawGate, OutputRouteLabel, ClampLabelCenter, FormatFreqLabel, ScheduleNextOccurrence, UpdateCheckPolicy, ShizukuGrant/Installer, DebugLogFormat, AudioPathSnapshot), Robolectric (`AudioEnhancerServiceStateTest`, `PrefsHelperTest`), arsitektur (`ArchitectureTest`).
- **Konfigurasi**: `config/detekt/{detekt,detekt-typed}.yml`, `config/spotbugs/{spotbugs.gradle.kts,exclude.xml}`, `app/lint.xml`, `app/proguard-rules.pro`, `app/src/main/baseline-prof.txt`, `.github/workflows/{build,android-artifact}.yml`.
- **Docs**: `docs/preview/current.html`, `docs/preset_loudness_check.py`, `docs/widget_space_gen.py`, `docs/archive/` (arsip; JANGAN jadi acuan).

---

## 🎨 Riwayat pivot desain (ringkas — biar tak mengulang yang gagal)
1. Apple-style minimalis (v1.11-1.23) gagal: HP user memaksa teks tebal, tint alpha tipis di atas hitam pekat nyaris invisible (pakai solid blend `lerp()`), emoji sebagai ikon UI. 2. Neo-brutalist: kurang premium. 3. Glass palet violet: disukai strukturnya, palet "alay" -> 4. matte graphite/bronze (LESSON: komplain "norak" bisa hanya soal palet; cek sebelum redesign struktur). 5. Neumorphic hybrid (dicabut B31) dan 6. skeuomorphism-lite (dicabut B37). 7. **iOS Glassmorphism + Midnight-Blue** (B37, arah dasar sampai sekarang) dengan varian tema berdampingan (`SkeuTokens`/`AppThemeStyle`). 8. iOS Look Hybrid (grouped-list, Large Title; lapisan struktur di atas warna). 9-11. Neumorphism "Blade Runner" + aksen Misty Pine Forest + shadow pine-tinted. 12. Serene M3 (Material 3 flat-tonal, cut-corner). 13. Old Money (B176-B182, mesin kedalaman fisik) -> mesin kedalaman di SEMUA tema (B187) -> bahasa bentuk unik per tema (B217-B225) -> Space/Cosmic Orange (B324-B352). Semua varian USER-CONFIRMED (B118 untuk 5 varian awal); status "menunggu validasi" lama = basi, jangan dimunculkan kecuali user lapor bug baru.

---

## 📅 Riwayat batch
- Detail B401+ = `CHANGELOG.md`; yang lebih lama = riwayat Git.

## [RESUME POINT] Batch 481
Audit baterai & memori (statis, tanpa profiler/HP). DIPERBAIKI: cache `DepthBitmapStore` (32 MB) + `ReliefBitmapStore` (40 MB) tak pernah dilepas selama proses service hidup -> dibersihkan di `MainActivity.onStop` (bukan rotasi). NOT VERIFIED -> CI, lalu HP: `dumpsys meminfo com.audioenhancer.booster` sebelum/sesudah ke layar utama; buka lagi, cek tampilan + kelancaran pindah tab.
4 temuan sisa -> diperbaiki di Batch 482.
Diperiksa, tak ada kebocoran (baca kode): listener/callback service berpasangan; scope probe dibatalkan; tanpa WakeLock; tanpa animasi tak berujung; loop UI berhenti saat tak terlihat; koneksi unduhan ditutup; bind/unbind ViewModel berpasangan. Watchdog 15 mnt + widget 30 mnt = disengaja.

## [RESUME POINT] Batch 482
4 temuan B481 diperbaiki (>2 berkas kode atas permintaan user), NOT VERIFIED -> CI, lalu HP: (a) spektrum bergerak di tab Kontrol, diam/dijeda di tab lain (log `Spektrum dijeda`); (b) beri izin mikrofon saat Enhancer mati lalu nyalakan; (c) ekspor log sesudah lama di latar belakang; (d) kelancaran UI & perpindahan efek tanpa prioritas URGENT_AUDIO.
Trade-off sadar: kejadian di latar belakang > 2 menit hanya terekam bila masih ada di buffer logcat sistem saat UI dibuka lagi/diekspor.

## [RESUME POINT] Batch 483
`THREAD_PRIORITY_URGENT_AUDIO` DIPERTAHANKAN (keputusan user 26 Des 2026): logika pindah/pulih efek berjalan di thread utama; jangan dicabut lagi tanpa bukti dari HP. Butir (d) uji B482 gugur. Uji (a)-(c) B482 masih terbuka, NOT VERIFIED.

## [RESUME POINT] Batch 484
Saklar `log_ring_background` di halaman Log Debug (bawaan MATI = perilaku B482; NYALA = perekam hidup sepanjang layanan seperti sebelum B482). NOT VERIFIED -> CI, lalu HP: nyalakan, tutup app > 5 menit, ekspor log, cek baris dari masa latar belakang.

## [RESUME POINT] Batch 485
BUKTI HP (4 log ekspor 26 Des 2026, build run 513): X6850 PSS 240 MB (umur 72 dtk) -> 244,5 MB (umur 4 j 45 m), CPU proses 5,1 dtk; efek milik Boomly tetap 6 (tak ganda/yatim) di X6850, X6855, SM-S711B; 0 crash/OOM; henti perekam tepat 30 dtk (UI ditutup) & 2 mnt (tanpa UI) = B482 bekerja; jeda->lanjut spektrum bekerja di SM-S711B.
TERBUKA (1): di X6850 & X6855 spektrum dijeda saat UI terbuka dan tak lanjut. Dugaan (BELUM terbukti): kartu dimatikan di Pengaturan. Cek log berikutnya: tanpa baris `Spektrum: kartu tampil=1` = kartu tak tampil; ada tetapi tetap dijeda = bug, kejar di loop 50 ms `BoosterViewModel`.
Belum diuji di HP: saklar rekam log latar belakang (B484); tren RAM di X6855/SM-S711B (baru 1 potret).

### [RESUME POINT] Batch 486
- FEAT palet multi-nada Subzero -> SELESAI di kode, NOT VERIFIED (belum dikompilasi/dilihat di HP). Sumber nada: `SubzeroTones`/`subzeroFeatureTone` (Theme.kt), ikon ubin: `subzeroTileTone` (BoosterScreen.kt). 3 file kode: nada dipakai tema, layar, dan komponen slider.
- NEXT: nilai tampilan di HP; minta screenshot bila ada nada yang terlalu kuat/lemah.

## [RESUME POINT] Batch 487
- CHORE ramping ZIP -> SELESAI. JANGAN buat lagi arsip raksasa: ringkas file ini tiap melewati 60 KB, histori cukup di `CHANGELOG.md`/Git.
- FIX SpotBugs `MS_EXPOSE_REP` (`SubzeroTones` -> private + `subzeroTone()`): NOT VERIFIED, cek laporan CI berikutnya.

## [RESUME POINT] Batch 488
- FEAT Aurora Glass "jendela katedral" -> SELESAI di kode, NOT VERIFIED (belum dikompilasi/dilihat di HP). `AuroraGlassBackdropLayer` + `AuroraCardOrnament` (Theme.kt), `DepthOrnamentKind.LANCET` (SkeuomorphicComponents.kt). 4 file kode: jenis ornamen baru = kontrak renderer + penjaga tes; MainActivity memilih latar.
- NEXT: CI, lalu screenshot HP (tab Kontrol + Pengaturan): cek garis prisma vs teks kartu dan kekuatan tirai latar.

## [RESUME POINT] Batch 489
- FEAT Neumorphism "daun pinus berembun" -> SELESAI di kode, NOT VERIFIED. `NeumoGroveBackdropLayer` + `NeumoCardOrnament` (Theme.kt), `DepthOrnamentKind.SPRIG` (SkeuomorphicComponents.kt). 4 file kode: jenis ornamen baru + penjaga tes + pemilih latar.
- Status push/CI B488 belum dikonfirmasi user (gagal DNS di Termux); ZIP ini sudah memuat B488.
- NEXT: CI, lalu screenshot HP Neumorphism dan Aurora Glass.

## [RESUME POINT] Batch 490
- FEAT Studio Equalizer "rak konsol" -> SELESAI di kode, NOT VERIFIED. `StudioRackBackdropLayer` + `StudioEqCardOrnament` (Theme.kt), `DepthOrnamentKind.RACK` (SkeuomorphicComponents.kt). 4 file kode: jenis ornamen baru + penjaga tes + pemilih latar.
- NEXT: jalankan CI (B488-490 belum terkompilasi) SEBELUM tema berikutnya; screenshot HP tiga tema, cek LED/baut tidak menabrak isi kartu.

## [RESUME POINT] Batch 491
- CI run-281 (B490): lulus; 2 warning `quadraticBezierTo` diperbaiki di B491.
- FEAT Old Money "ruang klub" -> SELESAI di kode, NOT VERIFIED. `OldMoneyClubBackdropLayer` + `OldMoneyCardOrnament` (Theme.kt), `DepthOrnamentKind.CREST`. 4 file kode: jenis ornamen baru + penjaga tes + pemilih latar.
- NEXT: CI; screenshot HP (B488-491 belum dilihat). Tema tersisa tanpa ornamen: Midnight Glass, Serene M3.

## [RESUME POINT] Batch 492
- FEAT Serene M3 "taman zen" (`SereneGardenBackdropLayer`, `DepthOrnamentKind.ZEN`) -> SELESAI di kode, NOT VERIFIED.
- Label: Aurora Glass -> Aurora Cathedral, Neumorphism -> Misty Pine (hanya strings.xml; kunci prefs/enum tetap). Midnight Glass (bawaan) tidak diubah.
- Log debug 27-12 08:23: tidak ditemukan FATAL/exception pada pemindaian kata kunci.
- NEXT: CI; screenshot HP (B488-492). Tema tersisa tanpa ornamen: Midnight Glass.

## [RESUME POINT] Batch 493
- FEAT Serene M3 "taman zen malam" diperkaya (latar + ornamen kartu + label seksi) -> SELESAI di kode, NOT VERIFIED.
- NEXT: CI, lalu screenshot HP: cek daun/riak pojok kanan atas vs switch, dan kekuatan latar.

## [RESUME POINT] Batch 494
- FEAT Retro "Tape Deck 1978" (`DepthOrnamentKind.DECK`, sasis di RetroChassisShell) + ubin tema bawaan "Obsidian Tide" -> SELESAI di kode, NOT VERIFIED. >2 file kode: kontrak ornamen + pemilih tema.
- Kunci prefs/enum tetap; hanya label tampil yang berubah.
- NEXT: CI (B491-494), screenshot HP: pipi kayu vs tepi kartu, garis balap vs judul kartu.

## [RESUME POINT] Batch 495
- FEAT Obsidian Tide (`ObsidianTideBackdropLayer`, `DepthOrnamentKind.TIDE`) -> SELESAI di kode, NOT VERIFIED. Semua tema kini punya identitas sendiri.
- NEXT: CI (B491-495 belum terkompilasi), lalu screenshot HP per tema; jangan tambah fitur sebelum itu.

## [RESUME POINT] Batch 496
- FEAT tirai aurora + pegunungan di `BorealBackdropLayer`; label ubin Aurora Cathedral -> SELESAI di kode, NOT VERIFIED.
- BUG TERBUKA (screenshot B495, tema bawaan, halaman Gaya Tampilan): area di dalam safeDrawing hitam pekat (0,0,0), latar hanya tampak di status/nav bar. Penyebab BELUM ditemukan. NEXT: minta screenshot layar utama + Borealis untuk mengisolasi (semua halaman/tema atau tidak).

## [RESUME POINT] Batch 497
- Area hitam di screenshot B495 = artefak long screenshot (dikonfirmasi user), BUG DITUTUP.
- FEAT `AuroraSwash` pada pelat kartu/ubin tema Aurora Borealis -> SELESAI di kode, NOT VERIFIED. Ubin dulu polos karena tinggi < 64 dp.
- NEXT: CI, lalu screenshot: keterbacaan teks di atas sapuan; bar tab (pelat butiran) belum disapu.

## [RESUME POINT] Batch 498
- BUG teks tersamar sapuan/latar (Borealis) -> DIPERBAIKI di kode, NOT VERIFIED. >2 file kode: tes mengunci hex teks sekunder yang diubah.
- WHY: `BorealTextSecondary` sengaja menyimpang dari spesifikasi (#94A3B8 -> #C3D0E3) atas permintaan user.
- NEXT: CI (B491-498), screenshot HP: keterbacaan judul/deskripsi di kartu dan ubin.

## [RESUME POINT] Batch 499
- FEAT Cosmic Orange: indigo + teal (primary) + lavender + aprikot (aksen kecil) -> SELESAI di kode, NOT VERIFIED.
- WHY: permintaan user, jingga tidak boleh dominan. Nama tema dan kunci "space" tetap.
- >2 file kode: deskripsi tema ID/EN wajib cocok dengan palet baru.
- NEXT: CI (B491-499), screenshot HP: keseimbangan warna dan keterbacaan.

## [RESUME POINT] Batch 500
- FEAT label "Cosmic Dusk" + ornamen kartu planet bercincin/komet -> SELESAI di kode, NOT VERIFIED.
- >2 file kode: label ID/EN dan tes penjaga label wajib ikut. Kunci "space" dan simbol `Space*` tetap.
- NEXT: CI (B491-500), screenshot HP: planet vs ikon/centang, komet vs teks baris kedua.

## [RESUME POINT] Batch 501
- BUG tombol Cek Update tersamar, komet menimpa teks -> DIPERBAIKI di kode, NOT VERIFIED.
- NEXT: CI (B491-501), screenshot HP: tombol dalam soket, komet vs teks.

## [RESUME POINT] Batch 502
- BUG tombol B501 abnormal (soket tebal, label 2 baris) -> diganti elevasi di `SkeuOutlinedButton` (`liftTint`), NOT VERIFIED.
- GOTCHA: jangan bungkus tombol dengan `reliefRecessed`.
- NEXT: CI (B491-502), screenshot HP beberapa tema, termasuk tema datar (Subzero).

## [RESUME POINT] Batch 503
- FEAT Old Money -> SELESAI di kode, NOT VERIFIED.
- WHY: permintaan user; aturan lama "tanpa emas" (B178) tidak berlaku lagi. `Accent` = emas, `Secondary` = claret.
- NEXT: CI (B491-503), screenshot HP: keterbacaan, medali vs teks ubin.

- B504 NEXT: CI; uji HP 4 skin widget (Aktif/Nonaktif, ganti saat widget terpasang).
- B505 NEXT: CI; uji HP pratinjau (4 skin, font besar, layar pendek).
- B506 NEXT: CI; uji HP 3 skin (ukuran widget sempit/lebar/tinggi, landscape).

## [RESUME POINT] Batch 507
- BUG sudut skin widget terpangkas launcher -> pelat diberi inset dari radius sistem (lantai 28dp), NOT VERIFIED.
- NEXT: CI; uji HP 3 skin. Bila masih terpotong: minta screenshot (radius XOS mungkin > 28dp).

## [RESUME POINT] Batch 508
- FEAT skin widget per tema (11) -> SELESAI di kode, NOT VERIFIED.
- Pasangan lama: Cosmic Violet=Aurora Borealis, Obsidian Tide, Racing Green=Old Money, Amber Deck=Tape Deck 1978.
- GOTCHA: desain 7 skin baru belum disetujui lewat mockup. KEY_FILE: `WidgetSkinArtThemes.kt`.
- NEXT: CI; uji HP 7 skin (Aktif/Nonaktif, sempit/lebar/tinggi, sudut).

## [RESUME POINT] Batch 509
- FEAT 3 skin versi ACC (mockup rev4) -> SELESAI di kode, NOT VERIFIED.
- ATURAN (user): desain skin WAJIB lewat mockup + ACC sebelum masuk kode. Tiap tema tata letak sendiri, elemen kecil berlapis, emblem asimetris; bukan satu gambar raksasa, bukan jiplakan Amber Deck.
- NEXT: mockup Serene M3, Cosmic Dusk, Synthwave Noir, Subzero; CI; uji HP 3 skin (sempit/lebar, sudut).

## [RESUME POINT] Batch 510
- FEAT 11 skin widget (semua lewat ACC) -> SELESAI di kode, NOT VERIFIED.
- KEY_FILE: `WidgetSkinArtThemes.kt` (+helper), `WidgetSkinArtScenes.kt`.
- NEXT: CI; uji HP 7 skin baru (Aktif/Nonaktif, sempit/lebar/tinggi, sudut launcher).

## [RESUME POINT] Batch 511
- FEAT tema Obsidian (mockup rev6, ACC user: identik 1:1, boleh improvisasi) -> SELESAI di kode, NOT VERIFIED. >2 berkas: aset + token + call site.
- NEXT: CI; screenshot HP (utama, Kontrol, sheet Bass, Pengaturan) lalu bandingkan dengan pratinjau.

## [RESUME POINT] Batch 512
- BUG (video HP v538): motif berulang + menimpa teks -> diperbaiki, NOT VERIFIED -> CI lalu screenshot tiap tab.
- GOTCHA: gambar Obsidian wajib di slot tata letak (`ObsidianSlot`/`ObsidianArtBand`), jangan digambar di belakang teks.

## [RESUME POINT] Batch 513
- FEAT sisa bentuk mockup rev6 -> diterapkan, NOT VERIFIED -> CI (kompilasi + tes) lalu video HP.

## [RESUME POINT] Batch 514
- FEAT latar tambang -> NOT VERIFIED -> CI + video.
- NEXT: Aurora Glass mockup rev1 -> inspeksi user -> ACC -> kode.

## [RESUME POINT] Batch 515
- FEAT latar tambang v2 + Aurora Glass -> NOT VERIFIED -> CI + video.
- GOTCHA user: tak boleh ada pola identik berulang; gambar harus menyatu, bukan tempelan.
- NEXT: mockup tema giliran berikutnya (SKEUOMORPHISM/Neumorphism) setelah dua ini disetujui.

## [RESUME POINT] Batch 516
- FEAT latar tambang render 3D -> NOT VERIFIED -> CI + video (cek keterbacaan teks di atas lava).

## [RESUME POINT] Batch 517
- FEAT Misty Pine (render rev4, ACC) -> NOT VERIFIED -> CI + video.
- ATURAN user: pratinjau wajib dirender 3D, tajam (bukan butek), tanpa pola identik.
- NEXT: tema giliran STUDIO_EQ (Studio Equalizer).

## [RESUME POINT] Batch 518
- BUG teks abu-abu tersamar -> diperbaiki, NOT VERIFIED -> CI (tes kontras) + screenshot.

## [RESUME POINT] Batch 519
- BUG overdraw (video: merah tua seluruh layar) -> diperbaiki, NOT VERIFIED -> video "Debug GPU overdraw" ulang.
- GOTCHA: latar bergambar wajib 1 lapis; jangan tambah background/scrim/grain di bawah/atasnya.

## [RESUME POINT] Batch 520
- Video B519: latar sudah 1x; sisa merah di lembar bawah -> diperbaiki, NOT VERIFIED -> video overdraw ulang (EQ, Vocal Focus, geser/tutup lembar).
- Snackbar merah: sementara (di atas kartu), dibiarkan.

## [RESUME POINT] Batch 521
- BUG lembar flat + 10 temuan run 307 -> diperbaiki, NOT VERIFIED -> CI + video overdraw lembar.

## [RESUME POINT] Batch 522
- FEAT rel navigasi (mockup A "sumur cekung", ACC) -> NOT VERIFIED -> CI + screenshot tiap tema (Obsidian, Pine, Subzero) + video geser tab.
- GOTCHA: `reliefConvex`/`reliefConcave` kini khusus bilah tab; tanpa blur, jangan tambah `depthPlateSurface` di atasnya. Bentuk chamfer bilah Obsidian dicabut atas ACC kapsul.

## [RESUME POINT] Batch 523
- BUG rel B522 (garis berlapis, bayangan kaku/terpotong) -> diperbaiki sesuai rev7 ACC, NOT VERIFIED -> CI + screenshot + video geser tab.
- GOTCHA selera user: tanpa garis tepi berlapis, kilap satin (bukan titik putih), dinding 10 dp melebur, pendar redup.

## [RESUME POINT] Batch 524
- FEAT gambar -> WebP q85 -> NOT VERIFIED -> CI + cek ornamen tiap tema + ikon peluncur.
- ATURAN user: aset baru disimpan dalam format seringan mungkin (WebP).


## [RESUME POINT] Batch 525
- FEAT sumur tab rev20 -> NOT VERIFIED -> CI + screenshot tiap tema + video geser tab.
- KUNCI user: gaya bibir sumur (mulut kecil, bibir mengepung, satu lubang) jangan diubah tanpa diminta.

## [RESUME POINT] Batch 526
- FEAT Hi-Fi 78 -> rename+palet+latar selesai, NOT VERIFIED -> NEXT: kenop/fader/layar gain, lalu 5 preset (Silverface, Blackface, Sunburst, Reel Champagne, Dial Pijar; mockup `hifi_78_*` ACC).
- (B526 skema terang dibatalkan di B528.) 5 file kode karena rename + ganti skema terang.

## [RESUME POINT] Batch 527
- BUG teks tak terbaca (B526) -> diperbaiki, NOT VERIFIED -> NEXT: cek rekaman HP (lembar EQ, rel, chip, warna ubin), lalu layar gain/kenop/fader dan 5 preset.
- (`ReliefHifi` dibuang di B528.)

## [RESUME POINT] Batch 528
- FEAT Hi-Fi 78 gelap (ACC `hifi_78_gelap`) -> warna+latar selesai, NOT VERIFIED -> NEXT: cek rekaman HP, layar gain/kenop/fader, 5 preset.
- GOTCHA: user menolak bidang putih/krem luas.

## [RESUME POINT] Batch 529
- FEAT grafik EQ Hi-Fi 78 -> selesai, NOT VERIFIED -> NEXT: layar gain + fader, lalu 5 preset (mockup ACC).

## [RESUME POINT] Batch 530
- BUG grafik/slider EQ -> diperbaiki, NOT VERIFIED -> NEXT: lembar bawah EQ (badan hitam, kepala abu), tombol Reset, layar gain+fader, 5 preset.

## [RESUME POINT] Batch 531
- FEAT lembar EQ + Reset Hi-Fi 78 (mockup v2, ACC bersyarat: hasil HP harus lebih bagus dari screenshot B530) -> NOT VERIFIED -> NEXT: screenshot HP dibandingkan mockup; lalu layar gain+fader, 5 preset.
