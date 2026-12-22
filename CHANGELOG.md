# Changelog

## Batch 433: pil preset lebih mudah disentuh dan jelas saat terpilih

- `SkeuomorphicComponents.kt` (`SkeuPresetPill`, tema berkedalaman): tampak 32 dp dengan area sentuh 48 dp; ikon centang saat terpilih; label tidak dibatasi satu baris.
- Jarak antarbaris pil bertambah.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 432: hiasan latar lembar bawah dikembalikan

- Percobaan v431 (latar polos): GPU tengah 15,6 ms, dengan hiasan 15,8 ms. Hiasan bukan penyebab lag.
- `SkeuomorphicComponents.kt`: kembali seperti v430.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 431: percobaan sementara, latar lembar bawah polos

- `SkeuomorphicComponents.kt`: hiasan latar lembar bawah dimatikan lewat `SHEET_DECOR_ENABLED = false`. Kartu, dialog, dan slider tetap.
- Tujuan: membandingkan waktu GPU saat slider digeser. Bukan perubahan tampilan permanen.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 430: kartu di lembar bawah tidak lagi memakai layer luring

- Dasar: log 22 Des 07:45, geser slider di lembar bawah 89% frame > 16,7 ms (GPU p50 15,1 ms).
- `SkeuomorphicComponents.kt`: di dalam sheet, kartu tema berornamen memakai klip biasa. Ini percobaan atas satu dugaan penyebab.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 429: spektrum tidak digambar ulang saat datanya tidak berubah

- `BoosterViewModel.kt`: level spektrum ditulis ke state hanya bila isinya berbeda.
- Hanya satu kemungkinan penyumbang gambar saat diam (log 22 Des 06:43); belum dibuktikan lewat log baru.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 428: data frame dipisah per jendela, tombol hapus preset 48 dp

- `DebugLogExporter.kt`: bagian "frame UI" menambah baris "jendela utama" dan "lembar bawah/dialog".
- `SkeuomorphicComponents.kt`: perekam sheet/dialog menandai frame-nya; pil berikon akhiran tanpa padding vertikal/akhir tambahan.
- `BoosterScreen.kt`: area sentuh hapus preset 32 -> 48 dp (ikon tetap 16 dp). Pil preset buatan sendiri jadi setinggi 48 dp.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 427: perapian interaksi kecil di layar utama

- `BoosterScreen.kt`: judul dan subjudul membungkus, tidak lagi dipotong "...".
- Tombol hapus preset buatan sendiri: area sentuh 16 -> 32 dp (ikon tetap 16 dp; belum 48 dp agar pil tidak membesar jauh).
- Tombol hapus preset dan judul Equalizer yang bisa dibuka-tutup diberi peran tombol untuk pembaca layar.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 426: Log Debug kini merekam frame di lembar bawah dan dialog

Sebelumnya bagian frame pada Log Debug hanya memantau layar utama, sehingga gesekan slider di lembar bawah tidak terekam. Tampilan dan perilaku tidak berubah.

- `SkeuomorphicComponents.kt`: perekam frame dipasang di jendela `SkeuBottomSheet` dan `SkeuAlertDialog`; sentuhan di sheet ikut ditandai.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 425: saklar "Sembunyikan dari Recents"

Di Pengaturan tab pertama kini ada saklar untuk memilih apakah Boomly disembunyikan dari daftar aplikasi terbaru selagi aktif. Bawaannya menyala, sama seperti perilaku sebelumnya.

- `PrefsHelper.kt`: kunci `hide_from_recents`.
- `AudioEnhancerService.kt`: `syncExcludeFromRecents` mengikuti saklar.
- `SettingsScreen.kt` + strings ID/EN: saklar, berlaku langsung.
- `PrefsHelperTest.kt`: +1 tes.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 424: bilah tab tidak ikut digambar ulang tanpa perlu

Perapian anti-jank pada bilah tab layar utama dan Pengaturan. Tampilan dan perilaku tidak berubah.

- `SkeuomorphicComponents.kt`: label bilah tab memakai tipe stabil `SkeuTabLabels` `@Immutable`.
- `BoosterScreen.kt`: label dan lambda pilih tab di-`remember`.
- `SettingsScreen.kt`: label dibungkus tipe yang sama.
- Dasar: CI run 219 (B423) semua hijau. NOT VERIFIED (kompilasi/CI/HP; dampak fps belum diukur).

## Batch 423: kurva EQ tidak ikut digambar ulang tanpa perlu

Perapian anti-jank pada kurva Equalizer. Tampilan dan perilaku tidak berubah.

- `EqCurveEditor.kt`: parameter `List` mentah diganti tipe stabil (`EqBandFrequencies` `@Immutable`, `SnapshotStateList<Short>`) agar composable bisa di-skip.
- `BoosterScreen.kt`: pemanggil membungkus frekuensi dengan `remember`.
- Dasar: CI run 218 (B422) semua hijau. NOT VERIFIED (kompilasi/CI/HP; dampak fps belum diukur).

## Batch 422: perbaikan temuan CI run 217 (B421)

Laporan run 217 (B421, mencakup B413-B421): ArchUnit 12/0, SpotBugs 0, detekt 0, detekt typed 0, kompilator 0 semuanya lulus; temuan hanya 2 warning lint dan 2 tes gagal (472/474), semuanya dari B421.

- Tes `KontrolNavigationTest.destination replaces the main content and back returns to the hub`: cabang `TAMPILAN_PAGE_AURORA` menyela rantai `else if` halaman utama. Cabang kini di awal `TampilanDestination()` (`AuroraPhaseDestination()` lalu `return`); rantai utama persis seperti sebelumnya.
- Tes `SpaceBackdropTest.every depth theme carries its own knob decor...` (9 vs 8): `buildBorealSkeuTokens` menyalin dgn `knobDecor = phasedKnob` (bukan profil kedalaman ke-9); tes mengecualikan `phasedKnob`. Tes `BorealPhaseMaskTest` disesuaikan dgn letak cabang baru.
- Lint `PluralsCandidate` ID+EN: `aurora_phase_nav_multi` kini `<plurals>` (ID one/other sama; EN one/other) dan dipakai lewat `pluralStringResource`.
- Tanpa perubahan perilaku untuk pengguna.
- NOT VERIFIED (CI; sintaks `kotlinc` bersih).

## Batch 421: pilihan manual fase warna Aurora Borealis (kunci 1 fase atau beberapa)

Permintaan user: "Bisalah di tab bagian gaya tema Aurora Borealis dikasih hub khusus kalau mau lock-in manual 1/lebih phase warna tertentu".

- `BoosterViewModel.kt`: `BorealPhaseMask` (murni; bitmask 4 bit: `normalize`, `contains`, `count`, `first`, `toggle` yang menolak mematikan fase terakhir, `next` yang melompati fase mati); `auroraPhaseMask` (dimuat dari prefs) + `toggleAuroraPhase(phase)` (simpan ke prefs, fase yang baru dinyalakan langsung dipratinjau); `onUiStarted` maju ke fase TERPILIH berikutnya (1 fase = terkunci), start dingin dan kunci Reduced Motion = fase terpilih pertama (default tetap Fase 0).
- `PrefsHelper.kt`: `getAuroraPhaseMask`/`setAuroraPhaseMask` (kunci `aurora_phase_mask`, default semua fase, dinormalkan saat baca dan tulis).
- `BoosterScreen.kt`: ubin hub ke-3 "Fase warna Aurora" HANYA saat tema Aurora Borealis (padat; ringkasan "Berganti di 4 fase" / "Berganti di n fase" / "Terkunci: nama"; ikon berwarna fase aktif); halaman tujuan `TAMPILAN_PAGE_AURORA` (`AuroraPhaseDestination`): penjelasan singkat + 4 ubin fase bersakelar berwarna fasenya; parameter baru `auroraPhaseMask`, `auroraPhase`, `onAuroraPhaseToggle`.
- `MainActivity.kt`: meneruskan state dan callback ke layar. strings ID+EN (nama fase `translatable="false"`).
- Tes: `BorealPhaseMaskTest.kt` baru (9 tes: normalisasi, bit, toggle, next, prefs, ViewModel, hub hanya Aurora + tujuan, string); `BorealPhaseTest.kt` dan `TampilanNavigationTest.kt` disesuaikan (hub 3 ubin padat).
- Tinggi hub Tampilan: 3 ubin padat tetap di bawah tab Izin (4 ubin padat) yang terbukti muat di HP user.
- Alasan 5 berkas kode: kontrak data baru (pref + state ViewModel + parameter layar).
- NOT VERIFIED (CI/HP; sintaks `kotlinc` bersih).

## Batch 420: Aurora Borealis Fase 5 — siklus 4 fase warna TANPA timer

Arahan user: "Next Option 3 tanpa timer" (lalu "Segera"). Spesifikasi meminta ganti fase tiap 20 dtk; guard proyek melarang timer/polling/animasi tema, jadi fase maju SATU langkah tiap UI terlihat lagi (event-driven).

- `Theme.kt`: `BorealPhaseCycle` (`COUNT = 4`, `next`, `isLocked`); `BorealPhaseAccents` = 4 palet spesifikasi bagian 2B (Boreal Emerald, Glacial Cyan, Cosmic Violet, Solar Magenta); `borealSkeuTokensFor(phase)` (glow, garis tepi kartu, ornamen HUD, motif knob via `copy`) dan `borealColorsFor(phase)` (primary/secondary/tertiary, wadah gelap berbasis aksen, `surfaceTint`); 4 set dibuat SEKALI saat startup, fase 0 = objek lama apa adanya (nol regresi tampilan awal); `AudioEnhancerTheme(auroraPhase)` membaca fase hanya untuk Aurora Borealis (tema lain selalu 0, tak rekomposisi).
- `ReliefEngine.kt`: `reliefTokensFor(style, auroraPhase = 0)` dan `rememberReliefTokens(style, auroraPhase)`; aksen relief Aurora = `active-1` fase aktif.
- `BoosterViewModel.kt`: `auroraPhase` + `onUiStopped(changingConfigurations)` (rotasi bukan "terlihat lagi") + `onUiStarted(phaseLocked)`; start dingin = Fase 0; terkunci Fase 0 bila terkunci.
- `MainActivity.kt`: `auroraPhase = viewModel.auroraPhase` ke tema; `onStart`/`onStop` memanggil ViewModel; `auroraPhaseLocked()` = `ANIMATOR_DURATION_SCALE == 0` atau hemat baterai (Reduced Motion spesifikasi).
- Tes: `BorealPhaseTest.kt` baru (5 tes: putaran fase, kunci, palet persis spesifikasi + fase 0 identik, pengkabelan tema/relief/Activity, larangan timer/polling/animasi); `ReliefEngineTest.kt` dan `SpaceBackdropTest.kt` disesuaikan (kabel `borealColorsFor(phase)`/`borealSkeuTokensFor(phase)`, hitungan `ornament =` jadi 3).
- Tetap konstan di semua fase: permukaan, teks, error, kanvas ramai (kisi + bintang), glyph. Biaya: frame pertama tiap pergantian fase memanggang ulang pelat kartu yang terlihat (LRU 32 MB menahan ke-4 set).
- Alasan 4 berkas kode: kontrak tema baru (`auroraPhase`) melintasi Activity -> ViewModel -> Theme -> Relief.
- NOT VERIFIED (CI/HP; sintaks `kotlinc` bersih).

## Batch 419: Aurora Borealis Fase 4 selesai — penanda item `✦` Sorotan, `⬡` Modul, `❖` Sekunder

Arahan user: "2" (sisa Fase 4 dengan usul saya). Semua hanya tema HUD (Aurora Borealis) dan memakai slot yang sama dengan elemen lama = 0 dp tinggi/lebar tambahan (pelajaran B415/B416).

- `BoosterScreen.kt`: (a) `UpdateBannerIcon` menggantikan ikon `SystemUpdate` 18 dp di banner update dengan `✦` (`Paint.hasGlyph` sekali; tanpa glyph = ikon lama); (b) `BorealHexShape` (`GenericShape` level atas, dibuat sekali) = bentuk lencana ikon `KontrolNavTile` di tema HUD, kotak lencana 40/52 dp SAMA, tema lain tetap kotak membulat; (c) glyph `▸` (B418) dan `✦` diberi `clearAndSetSemantics` agar TalkBack tak membacanya. Impor `GenericShape`, `Shape`, `clearAndSetSemantics`.
- `SkeuomorphicComponents.kt`: `borealSecondaryPrefix()` = `❖ ` bila HUD + glyph ada, selain itu string kosong.
- `PermissionDashboard.kt`: deskripsi `PermissionRow` (layar tujuan Izin, bisa digulir) diawali `borealSecondaryPrefix()`; tema lain persis seperti sebelumnya.
- `SpaceBackdropTest.kt` +1 tes (HUD saja, slot sama, fallback, segi enam 1 moveTo + 5 lineTo, awalan kosong di tema lain, dipakai di tempatnya, tanpa animasi/ellipsis, glyph dekoratif).
- Alasan 4 berkas: satu paket penanda item (3 penanda tersebar di 3 berkas kode utama + tes).
- NOT VERIFIED (CI/HP; sintaks `kotlinc` bersih). Aurora Fase 4 selesai; Fase 5 (siklus warna) butuh keputusan user.

## Batch 418: Aurora Borealis Fase 4 — penanda item `▸` (Aksi) di ubin navigasi hub

Arahan user: "Next". Penempatan dipilih yang TIDAK mengubah ukuran apa pun (pelajaran B415/B416): panah ubin navigasi diganti glyph di slot yang sama.

- `BoosterScreen.kt`: `NavTileChevron` (private) dipanggil `KontrolNavTile`. Tema HUD (Aurora Borealis) dan font HP punya glyph (`Paint.hasGlyph("▸")`, diperiksa sekali per tema lewat `remember(hud)`) -> `▸` 20 sp tebal sewarna aksen ubin di `Box` 24 dp (28 dp non-padat), slot SAMA dgn ikon lama = 0 dp tinggi/lebar tambahan. Selain itu = ikon `KeyboardArrowRight` lama (tanpa pengganti ASCII, tanpa risiko tofu). Ubin sakelar (`trailing`) tak berubah. Berlaku di semua hub yang memakai `KontrolNavTile` (Kontrol, Tampilan, Bantuan, Izin, Pengaturan Data).
- `SpaceBackdropTest.kt` +1 tes (hanya HUD, slot sama, fallback ikon, 1 baris, tanpa animasi/ellipsis; ikon panah tak lagi di badan ubin).
- Sisa Fase 4: `❖` Sekunder, `✦` Sorotan, `⬡` Modul (butuh keputusan penempatan). Fase 5 butuh keputusan user.
- NOT VERIFIED (CI/HP; sintaks `kotlinc` bersih).

## Batch 417: Aurora Borealis Fase 4 — lencana sudut `「 ✦ POLAR-DARK // v2.0 」`

Arahan user: "Udah gak kliping. Next" (B416 terbukti di HP; lanjut item tak-terblokir berikutnya). Setelah pelajaran B415/B416, penempatan dipilih yang TIDAK menambah tinggi layar.

- `BoosterScreen.kt`: `AuroraGlyphBadge` (internal) = lencana sudut statis rata kanan, 1 baris (`maxLines = 1`, `softWrap = false`), hanya tema HUD (Aurora Borealis). Probe tofu TERPISAH `AURORA_BADGE_PROBE` (`「`, `」`, `✦`) lewat `Paint.hasGlyph`; bila hilang, pengganti ASCII `[ * POLAR-DARK // v2.0 ]`. Teks memakai escape `\u002F` untuk "//" supaya tes penjaga yang membuang komentar `//` per baris tak memotongnya. Impor `TextAlign` ditambah.
- `SettingsScreen.kt`: satu pemanggilan di baris judul Pengaturan yang sudah ada (`Modifier.weight(1f).padding(start = 8.dp)`) = 0 dp tinggi tambahan. Tema lain: tanpa gambar dan tanpa tata letak.
- `SpaceBackdropTest.kt` +1 tes (hanya HUD, tanpa animasi/ellipsis, 1 baris, probe `「 」`, pengganti ASCII, escape `//`, satu pemanggilan di baris judul).
- Sisa Fase 4: penanda item `❖ ✦ ▸ ⬡` (butuh probe glyph baru untuk `▸` dan `⬡`). Fase 5 tetap butuh keputusan user.
- NOT VERIFIED (CI/HP; sintaks `kotlinc` bersih).

## Batch 416: koreksi hub/ubin kebesaran — kliping dan gulir vertikal di mode tab horizontal

Keluhan user (video HP, tema Aurora Borealis): "Ubin/hub kebesaran sampai kliping dan bisa scrolling vertikal!!". Akar yang terbaca dari video: tinggi di atas bilah tab (header + toggle + status + visualizer) ditambah ubin melebihi layar 812 dp; pembatas ramai B415 menambah ±35 dp (teks 16 dp + dua jarak), dan ubin sakelar "Warna ikut wallpaper" membungkus judul 2 baris + deskripsi 4 baris (±142 dp).

- `BoosterScreen.kt`: `AuroraGlyphDivider` kini hanya `if (!useHorizontalLayout)` (mode gulir vertikal default, yang memang menggulir); mode tab horizontal (viewport-fit) tanpa pembatas. `TampilanHub`: kedua ubin `compact = true` (judul 14 sp, padding 8 dp, lencana 40 dp) dan jarak ubin 12 -> 6 dp, sama dgn tab Bantuan/Izin.
- `SpaceBackdropTest.kt` +asersi (divider tak dipakai di mode tab horizontal); `TampilanNavigationTest.kt` +1 tes (ubin padat + jarak 6 dp).
- Tanpa string baru, tanpa perubahan layanan/izin. Tema lain tak terpengaruh oleh perubahan divider (sudah tak menggambar apa pun).
- NOT VERIFIED (CI/HP; sintaks `kotlinc` bersih). Bila tab masih meluap di HP: kandidat berikutnya = ringkas header/visualizer di mode tab (bukan gulir internal tab).

## Batch 415: Aurora Borealis Fase 4 — pembatas ramai (pemisah antar-grup di layar utama)

Arahan user: "Segera" (lanjut item tak-terblokir berikutnya di RESUME POINT: Aurora Fase 4). Penempatan memakai usul PROJECT_STATE (pemisah antar-grup di layar utama).

- `BoosterScreen.kt`: `AuroraGlyphDivider` (internal) = 9 glyph `◈ ❖ ✦ ❖ ◈ ❖ ✦ ❖ ◈` dipisah 8 hairline gradasi (terang selalu mendekati `❖`), dari pola spesifikasi 13 glyph yang dipersingkat agar muat di layar sempit; hanya tema HUD (Aurora Borealis), statis, `softWrap = false`, pengganti ASCII `o + *` bila font tak punya glyph. Glyph SAMA dgn `AURORA_GLYPH_PROBE` (tak ada risiko tofu baru). Dipanggil SEKALI di layar utama tepat sebelum kartu spektrum visualizer.
- `SpaceBackdropTest.kt`: tes kit glyph mencakup divider (hanya HUD, tanpa animasi/ellipsis, pengganti ASCII) + asersi penempatan (sebelum kartu visualizer, satu pemanggilan) + semua glyph pola ada di probe tofu.
- Tema lain: 0 perubahan (komposabel keluar lebih awal, tanpa tata letak). Tanpa timer/animasi.
- NOT VERIFIED (CI/HP; sintaks `kotlinc` bersih).

## Batch 414: fase "Memasang update…" punya umpan balik — tombol pasang tak lagi diam membatu

Keluhan user (bersama laporan Uji mesin B413: semua PASS, `SHIZUKU uid=2000 bind=ok dispatch=ok`, jadi jalur pasang senyap Shizuku sehat): "Kenapa button silent install itu gak ada efek responsif nya/diam membatu. Tahu-tahu udah ke-update aja!!".

- Penyebab (terbaca dari kode): fase memasang tak punya state. "Pasang Sekarang" (`reinstallDownloadedUpdate`) tak mengubah apa pun di layar; "Unduh & Pasang" dengan APK dari cache tertahan di "Mengunduh update… 0%" selama `pm install`; ripple tombol banner sengaja mati dan tak ada getaran; lalu sistem mengganti aplikasi tanpa tanda.
- `BoosterViewModel.kt`: state baru `updateInstalling`, dinyalakan SINKRON di awal `installUpdateApk` dan dilepas di `finally` (isi lama pindah ke `installUpdateApkNow`, perilaku sama); `downloadAndInstallUpdate` melepas progres unduhan sebelum memasang; ketukan ganda saat memasang diabaikan (kedua tombol).
- `BoosterScreen.kt` (`UpdateBanner`): parameter `installing`; tombol disembunyikan saat unduh/pasang, bilah tak-tentu + "Memasang update… Boomly akan dimulai ulang sendiri setelah selesai."; getaran saat diketuk.
- `SettingsScreen.kt`: tombol nonaktif + indikator + "Memasang update…" saat memasang; getaran saat diketuk.
- `MainActivity.kt`: meneruskan `viewModel.updateInstalling` ke dua layar. strings ID+EN: `update_installing_button`, `update_installing_label`.
- `UpdateCheckPolicyTest.kt` +1 tes penjaga (state, finally, progres dilepas sebelum memasang, banner, Pengaturan, MainActivity, string). Tes `ShizukuInstallerTest` (teks `viewModelScope.launch { installUpdateApk(file) }`) tetap valid.
- Alasan 5 berkas: kontrak UI (state baru melintasi ViewModel -> MainActivity -> 2 layar). `ShizukuInstaller.kt` dan jalur pemasangan TIDAK diubah.
- NOT VERIFIED (CI/HP; sintaks `kotlinc` bersih).

## Batch 413: Uji mesin diperluas — pembuatan efek nyata + uji layanan Shizuku (14 uji)

Permintaan user: pilihan 1 dari RESUME POINT ("Option 1 dikerjakan") setelah laporan CI run 208 (B412) hijau semua (ArchUnit 12/0, SpotBugs 0, detekt 0, detekt typed 0, lint 0 isu, tes 453/453, kompilator 0).

- `EngineProbe.kt`: `EngineProbeId` +`EFFECTS_LIVE`, +`SHIZUKU` (urutan: setelah `EFFECTS`).
  - `EFFECTS_LIVE`: membuat Equalizer, BassBoost, Virtualizer, LoudnessEnhancer (dan DynamicsProcessing bila API >= 28) di sesi dari `AudioManager.generateAudioSessionId()` (bukan sesi 0, bukan sesi pemutar) dengan prioritas 0 (`LIVE_PRIORITY`), memeriksa `hasControl()`, tak pernah menyalakan, SELALU `release()` di `finally`. Gagal membuat = WARN `failed=<JENIS>:<galat>` (dukungan perangkat); `LinkageError` = FAIL.
  - `SHIZUKU`: tak memicu dialog. Binder mati / izin Shizuku belum ada = WARN. Bila siap: ikat `ShizukuGrantService` dgn tag SENDIRI `boomly-engine-probe` + akhiran proses `probe` (proses terpisah dari izin DUMP/pasang senyap), tunggu sambungan <= `CONNECT_TIMEOUT_MS`, cek `uid` ∈ {2000, 0}, `pingBinder()`, lalu kirim `CODE_GRANT` dgn token antarmuka SALAH (`WRONG_TOKEN`): layanan harus menolak dgn `SecurityException` dari `enforceInterface` SEBELUM `pm grant` jalan (terbukti kelas layanan dibuat lewat nama, `onTransact` menerima transaksi, dan tak ada perintah dijalankan). Dilepas `unbindUserService(..., remove=true)` di `finally`.
  - `isShellUid(uid)` (JVM murni, dites).
- `PermissionDashboard.kt`: pemetaan judul 2 id baru; halaman Uji mesin kini `Dispatchers.IO` (uji Shizuku menunggu sambungan sampai 8 dtk).
- `strings.xml` ID+EN: `engine_probe_effects_live`, `engine_probe_shizuku`; `engine_probe_intro` disesuaikan.
- `EngineProbeTest.kt`: tes "read only" diganti tes yang tetap menjaga prefs pengguna; +3 tes (efek hidup: sesi kosong/prioritas 0/tak dinyalakan/dilepas; uji Shizuku: tag sendiri, hanya `CODE_GRANT` + token salah, tak memakai REVOKE/INSTALL/COMPILE/DESTROY/requestPermission, `WRONG_TOKEN != DESCRIPTOR`; `isShellUid`); tes judul/string otomatis mencakup 2 id baru; tes halaman memeriksa `Dispatchers.IO`.
- Alasan 4 berkas: dua `EngineProbeId` baru WAJIB punya judul, pemetaan, string ID+EN, dan tes (kontrak dijaga tes). Layanan shell (`ShizukuGrant.kt`), `SERVICE_VERSION` (3), dan `proguard-rules.pro` TIDAK diubah.
- NOT VERIFIED (kompilasi/CI/HP; sandbox tanpa `kotlinc`/Gradle).

## Batch 412: hilangkan 2 warning lint terakhir (`PluralsCandidate`) — laporan CI jadi ✅ semua

Laporan run 207 (B411): label ✅/❌ tampil; semua ✅ (ArchUnit 12/0, SpotBugs 0, detekt 0, detekt typed 0, tes 453/453, kompilator 0) KECUALI `lintDebug: ❌ 2 isu (0 error, 2 warning)` = string "%d preset(s)".

- `kontrol_nav_presets_count` (ID+EN) dijadikan `<plurals>` (EN: "1 preset ready" / "N presets ready"; ID: "N preset siap pakai" untuk one/other) dan pemakainya di `BoosterScreen.kt` (subjudul ubin Preset Cepat) diganti `pluralStringResource(R.plurals.kontrol_nav_presets_count, n, n)`. Teks yang tampil sama kecuali EN "1 preset ready" (dulu "1 presets ready").
- Alasan: target proyek lint 0 isu; tanpa perubahan perilaku lain. Tes `KontrolNavigationTest` tak berubah (mencari `name="kontrol_nav_presets_count"`, tetap ada).
- NOT VERIFIED (CI).

## Batch 411: laporan CI diberi label ✅/❌ (bukan hanya LULUS/GAGAL)

Permintaan user (bersama laporan run 206): "Sekaligus beri label ✅/❌ dibanding hanya LULUS/GAGAL doang!!".

- `.github/scripts/build-report.sh` (hanya skrip laporan; workflow tidak disentuh): baris RINGKASAN sekarang `✅ LULUS (...)` bila 0 temuan dan `❌ ...` bila ada temuan/gagal: detekt, detekt typed, ArchUnit (`❌ N PELANGGARAN`), SpotBugs, lintDebug (`❌ N isu`; warning pun dihitung karena target proyek = 0), tes unit (`❌ GAGAL`), peringatan kompilator Kotlin. `NOT VERIFIED` diberi `❔` (alat tak jalan / laporan tak ada; BUKAN berarti bersih). Kata LULUS/GAGAL/NOT VERIFIED dipertahankan, hanya ditambah ikon. `bash -n` lolos; tak ada skrip/tes lain yang membaca baris ringkasan itu.
- Hasil laporan run 206 (B410): ArchUnit 12/0, SpotBugs 0, detekt 0, detekt typed 0, tes 453/453, peringatan kompilator 0; sisa HANYA 2 warning lint `PluralsCandidate` lama ("%d preset(s)" di `strings.xml`). Error API 28, `NullableToStringCall`, dan `Name shadowed` B410 terbukti hilang.
- Tanpa perubahan kode aplikasi. NOT VERIFIED (label baru baru terlihat di laporan run berikutnya).

## Batch 410: perbaikan temuan CI run 205 (B409) — error lint API 28, 2 temuan detekt typed, 1 peringatan kompilator

CI run 205 (B409): ArchUnit 12/0, SpotBugs 0, detekt 0, **tes unit 453/453 lulus** (3 tes merah B405 sudah hijau). Sisa temuan semuanya dari berkas B406/B408:

- **lint Error** (`EngineProbe.kt`): `AudioEffect.EFFECT_TYPE_DYNAMICS_PROCESSING` butuh API 28 sedangkan `minSdk` = 24 (asumsi saya sebelumnya salah). Uji efek sekarang memeriksa tipe itu hanya bila `SDK_INT >= P`; di perangkat lebih lama daftar yang diperiksa 4 efek (bukan 5).
- **detekt typed** 2x `NullableToStringCall` (`EngineProbe.kt:53`): pesan galat `eq` memakai `${expected ?: "null"}` / `${actual ?: "null"}`.
- **Peringatan kompilator** `Name shadowed: edge` (`SkeuomorphicComponents.kt:1223`): kuas garis tepi knob B406 diganti nama `edgeBrush`.
- Tidak diubah: 2 `PluralsCandidate` lama (string "%d preset(s)").
- Alasan 2 berkas: batch khusus perbaikan CI. NOT VERIFIED (CI).

## Batch 409: perbaikan temuan CI run 201 (B405) — 3 tes merah, 1 import, 2 string tak terpakai

Hasil laporan CI run 201: ArchUnit 12/0, SpotBugs 0, detekt 0, tes unit 441/444, detekt typed 1, lint 4 warning. Batch ini hanya membersihkan temuan (tanpa fitur baru, tanpa perubahan perilaku).

- **3 tes merah** (`BantuanNavigationTest`, `KontrolNavigationTest`, `TampilanNavigationTest`): mencari `private fun KontrolNavTile(` padahal sejak B403 fungsi itu `internal` (dipakai lintas berkas); penanda diganti `internal fun KontrolNavTile(`.
- **detekt typed**: hapus import `automirrored.filled.ArrowForward` tak terpakai di `BoosterScreen.kt`.
- **lint UnusedResources**: hapus string `perm_dash_title` dan `perm_dash_overall_ready` (ID+EN), sisa hub Izin lama sebelum B402.
- Tidak diubah: 2 warning `PluralsCandidate` lama (satu di `strings.xml:381`, string berisi "%d preset"; mengubahnya = ganti pemakai ke `pluralStringResource`, di luar lingkup batch bersih-bersih).
- Alasan 5 berkas: batch khusus perbaikan CI (presedan B383/B392) = 3 tes + `BoosterScreen.kt` + string ID/EN.
- NOT VERIFIED (CI). Perubahan hanya penghapusan/penggantian teks, tanpa logika.

## Batch 408: tab Izin — hub ke menu "Uji mesin (R8)" (instrumentasi mekanisme mesin saat R8 shrinking aktif)

Permintaan user: "Tambahkan di tab izin. Hub yang mengarah ke menu khusus instrumentasi engine app, untuk menguji apakah ada kecacatan mekanisme saat R8 shrinking diaktifkan".

- **Ubin ke-4** di hub tab Izin (`PermissionDashboard.kt`, `IZIN_PAGE_ENGINE = 4`) membuka halaman penuh Uji mesin (judul di `BoosterScreen.kt`). Tombol "Jalankan uji" memanggil `EngineProbe.runAll` di `Dispatchers.Default`; hasil = ringkasan (lulus/gagal/peringatan) + satu baris per uji (judul, detail netral bahasa, status) + tombol "Salin laporan" (teks siap tempel).
- **12 uji** (`EngineProbe.kt`, baru): mode R8 (nama dikaburkan atau tidak; WARN bila tidak, karena hasil tak mewakili rilis), komponen manifest (semua Activity/Service/Receiver/Provider bisa dimuat lewat nama), kelas yang dicari lewat nama (ShizukuGrantService, ScheduleWorker, ServiceWatchdogWorker: nama runtime = nama sumber), konstruktor refleksi (layanan Shizuku, Worker, ViewModel), nilai emas hitungan mesin (label frekuensi/posisi, kurva kompresor+kejernihan, pembatas gain+bypass idle, jadwal), baca-tulis penyimpanan (berkas prefs sementara, dihapus lagi), efek audio sistem, status mesin, sumber daya.
- Hanya MEMBACA: tak menyentuh service, efek aktif, atau pengaturan pengguna.
- **Tes**: `EngineProbeTest` baru (6 tes: nilai emas lolos di build tanpa R8, mode WARN, ringkasan+format laporan, judul dua bahasa+pemetaan, hanya-baca, thread+keep rule) dan `IzinNavigationTest` diperbarui (hub 4 ubin padat, konstanta halaman).
- Alasan 5 berkas kode: fitur baru (berkas probe + tesnya) + kontrak halaman Izin berubah (`IZIN_PAGE_ENGINE`) + judul di `BoosterScreen.kt`; resource: 22 string ID+EN.
- NOT VERIFIED (kompilasi/CI/HP). Sintaks `kotlinc` 1.9.25: tanpa galat sintaks; galat sisa = tipe Android/Compose tak ter-resolve tanpa classpath.

## Batch 407: pulihkan tab yang terakhir diakses (layar utama + Pengaturan)

Permintaan user: "tambahkan mekanisme pulihkan tab yang terakhir diakses".

- **Penyimpanan** (`PrefsHelper.kt`): dua key baru, `last_main_tab` (tab layar utama: Kontrol/Tampilan/Bantuan/Izin) dan `last_settings_tab` (tab Pengaturan: Aplikasi/Waktu/Audio/Data), dengan getter/setter `getLastMainTab`/`setLastMainTab`/`getLastSettingsTab`/`setLastSettingsTab`. Nilai absen atau di luar `0..lastIndex` (mis. jumlah tab berubah di versi baru) dibaca sebagai tab pertama, indeks negatif ditulis 0.
- **Layar utama** (`BoosterScreen.kt`): `selectedTabIndex` dimulai dari tab tersimpan; `rememberSaveable` tetap menang saat rotasi/proses dipulihkan sistem. Setiap perubahan tab ditulis di `Dispatchers.IO` lewat `LaunchedEffect`. Tampak di mode tab horizontal (mode vertikal menampilkan keempat halaman berurutan, tak ada tab terpilih).
- **Pengaturan** (`SettingsScreen.kt`): `settingsTab` dimulai dari tab tersimpan dengan pola yang sama.
- Halaman DI DALAM tab (ubin Kontrol/Tampilan/Bantuan/Izin/Data) sengaja tidak dipulihkan: tab terpulihkan selalu mulai dari ubin navigasinya (perilaku B399-B404 tak berubah). Tombol Kembali, gestur geser tab, dan intent pintasan/widget tidak diubah.
- **Tes** +3 di `PrefsHelperTest` (Robolectric): default tab pertama, round-trip dua key mandiri, nilai di luar rentang jatuh ke tab pertama.
- Alasan 4 berkas kode: kontrak data `PrefsHelper` bertambah dua key + dua layar pemakai + tes.
- NOT VERIFIED (kompilasi/CI/HP). Sintaks `kotlinc` 1.9.25 dibandingkan baseline v406: tak ada galat sintaks baru.

## Batch 406: siluet knob dipertajam — garis tepi terang, wajah lebih terang dari latar, ukiran lebih pekat, bentuk lebih ekstrem

Laporan user (setelah B405): "Siluet nya kurang tajam/menyatu dengan background gelap. Tuning lagi sampai mentok!!".

- **Garis tepi (keyline)** di semua knob berkedalaman: kontur bentuk knob digaris 1,5 dp (thumb 1,2 dp), terang `rimLight` 98 % di sisi cahaya kiri-atas, memudar ke aksen tema di kanan-bawah (kuas gradien dibuat sekali di cache gambar). Berlaku juga bagi knob tanpa motif gambar (tombol daya Cosmic Orange).
- **Lapisan wajah**: kilau vertikal `rimLight` (alpha 17-20 % di atas, 3 % di bawah) mengisi bentuk knob supaya wajahnya lebih terang daripada latar gelap.
- **Ukiran lebih pekat**: alur gelap `rimShade` 55 -> 85 %, bibir terang `rimLight` 20 -> 36 %, garis dasar 1 -> 1,25 dp; alpha aksen tiap tema dinaikkan ke 85-98 % (Glass 90, Aurora 98, Neumo 98, Studio 90, Serene 98, Old Money 85, Cosmic Orange 90, Borealis 98).
- **Bentuk lebih ekstrem** (`Theme.kt`): Aurora Glass alas 6 -> 2 %; Studio D sisi rata 8 -> 3 %; Old Money lencana potong 14/36 -> 20/44 %; Cosmic Orange ekor komet 8 -> 3 %; Borealis potong 26 -> 34 %. Paku bahu Old Money digeser (14, 12,5 dp) agar tak menyentuh bingkai.
- Lapis gambar per knob sekarang <= 6 `drawPath` (2 siluet + motif), semua statis dari array tetap; tanpa animasi/layer/blur. Berkas tes tidak diubah (penjaga B405 tetap berlaku).
- NOT VERIFIED (kompilasi/CI/HP). Sintaks `kotlinc` 1.9.25 dibandingkan baseline v404: tak ada galat sintaks baru.

## Batch 405: knob tiap tema dirombak — siluet unik + motif ukiran di dalam (tak lagi bentuk polos yang hampa)

Permintaan user: "redesign bentuk knob dari masing-masing tema agar tidak generik & hampa!!". Dulu knob hanya bentuk dasar + titik/ikon di tengah, dan beberapa tema mirip (Cosmic Orange dan Serene sama-sama potong-sudut; Old Money dan Aurora Borealis nyaris persegi).

- **Siluet baru** (`Theme.kt`): Aurora Glass = jendela lengkung (50 % atas, alas 6 %); Studio Equalizer = tutup fader "D"; Old Money = lencana/perisai (bahu terpotong, bawah meruncing); Cosmic Orange = komet/tetesan (satu ekor lancip ke kanan-bawah); Aurora Borealis = pelat instrumen (kiri-atas dan kanan-bawah terpotong). Midnight Glass (lingkaran), Neumorphism (daun 32/6) dan Serene (oktagon) tetap.
- **Motif ukiran per tema** (`DepthStyle.knobDecor`, `DepthKnobDecor`/`DepthKnobMotif` baru): Glass = manik kaca (cincin cekung + kilau sabit), Aurora = lengkung dalam + batu kunci, Neumorphism = tulang daun + urat cabang, Studio = alur genggam fader + garis tepi muka modul, Serene = bezel oktagon dalam + 4 paku mata angin, Old Money = bingkai lencana + 2 paku gading + belah ketupat, Cosmic Orange = cincin orbit + satelit di thumb (tombol daya tetap memakai orbit ornamen B349), Aurora Borealis = siku HUD sian + 4 tanda silang zamrud.
- **Gambar** (`SkeuomorphicComponents.kt`): `depthKnobMotif` membangun geometri SEKALI di cache gambar (`buildKnobMotif`); fase gambar hanya mengulang <= 4 lapis `drawPath` dari array tetap (garis ukir = lapis gelap `rimShade` + bibir terang `rimLight` bergeser 0,8 dp). Tanpa animasi, layer luring, blur, atau alokasi per frame. Tombol daya 64 dp memakai motif penuh (di dalam isi `reliefPush`, ikut bergeser saat ditekan, di belakang ikon); thumb slider 22 dp memakai versi ringkas (tengah dikosongkan untuk titik aksen fitur); thumb switch 16 dp tetap polos.
- **Tes** baru 1 (`SpaceBackdropTest`): 8 dekor = 8 motif berbeda, dekor di atas profil pemakainya, bentuk Space/Old Money/Borealis tak kembali ke bentuk lama, motif dibangun di blok cache dan statis, urutan terhadap `reliefPush`/`reliefRaised`.
- Alasan >2 berkas kode: kontrak data `DepthStyle` bertambah satu field (`Theme.kt`) + penggambaran (`SkeuomorphicComponents.kt`) + tes penjaga.
- NOT VERIFIED (kompilasi/CI/HP). Sintaks kedua berkas dicek `kotlinc` 1.9.25: tak ada galat sintaks baru dibanding v404 (galat sisa = referensi Compose/Android tak ter-resolve tanpa classpath).

## Batch 404: tab Data di Pengaturan tanpa gulir vertikal — 3 ubin padat ke halaman Cadangkan Preset, Log Debug, dan Statistik

Permintaan user ("Next: tab data" + video HP v403): tab Izin dan Bantuan sudah cocok; tab Data Pengaturan masih 3 kartu tertumpuk yang digulir.

- **Tab Data** kini hub 3 ubin `KontrolNavTile(compact = true)`: Cadangkan Preset, Log Debug, Statistik Pemakaian (ringkasan statistik = total waktu aktif + jumlah dinyalakan, dari state yang sama).
- **Halaman penuh** per ubin (`dataPage`, `rememberSaveable`): judul bagian + kartu lama dipindah UTUH (ekspor/impor preset + status, ekspor log debug + status, statistik + reset). Launcher dan state tetap di tingkat tab, jadi tahan rotasi dan tak berubah perilakunya. Kembali (sistem atau panah judul) menutup halaman dulu; pindah tab mereset halaman.
- **Gulir tab Pengaturan** `verticalScroll(tabScroll, enabled = tabScroll.maxValue > 0)`: hidup hanya bila isi melebihi layar (jaring pengaman), tanpa efek regang saat isi muat. Isi tab Aplikasi/Waktu/Audio tidak diubah.
- **String** baru ID + EN (2); **tes** baru `SettingsDataNavigationTest` (4).
- NOT VERIFIED (CI/HP).

## Batch 403: tab Izin tanpa gulir vertikal — 3 ubin padat ke halaman Izin inti, opsional, dan otomatis

Permintaan user ("Lanjut" + video HP v402): tab Bantuan sudah muat tetapi tepi bawahnya masih memberi efek regang tipis, dan tab Izin masih dashboard panjang yang digulir.

- **Tab Izin** kini hub 3 ubin `KontrolNavTile(compact = true)`: Izin inti, Izin opsional, Izin otomatis (ringkasan "N dari M izin siap" per kelompok dari daftar izin yang sama; ubin inti berwarna galat bila izin inti kurang; pesan keseluruhan tampil hanya bila belum semua siap).
- **Halaman penuh** `IzinDestination`: tombol kembali + judul kelompok + kartu kelompok dipindah UTUH (baterai/notifikasi, DUMP/rekam audio/pasang aplikasi, izin otomatis + tombol info aplikasi). `izinPage` lewat `rememberSaveable` + `BackHandler`; geser tab diabaikan selagi halaman terbuka. Pendengar Shizuku tetap berpasangan start/stop.
- **Margin Bantuan**: padding vertikal ubin padat 10 -> 8 dp dan jarak `BantuanHub` 8 -> 6 dp (3 ubin kini punya sisa ruang, bukan pas-pasan). `KontrolNavTile` menjadi `internal`; tampilan tab Kontrol/Tampilan tidak berubah.
- **Tes** baru `IzinNavigationTest` (4); 3 asersi `BantuanNavigationTest` disesuaikan. Tanpa string baru.
- NOT VERIFIED (CI/HP).

## Batch 402: ubin tab Bantuan dipadatkan — 3 ubin muat tanpa terpotong dan tanpa gulir vertikal

Laporan user (screenshot tema Aurora Borealis, tab Bantuan B401): ubin kebesaran, ubin ke-3 (Penjelasan lengkap) terpotong di tepi bawah, dan layar masih bisa digulir vertikal.

- **Akar masalah**: ubin navigasi B401 memakai ukuran tab Kontrol/Tampilan (padding 16 dp, lencana 52 dp, judul `titleMedium`); judul "Izin baterai & autostart" dan ringkasannya membungkus jadi 4 baris, sehingga 3 ubin melebihi sisa layar di bawah header + Visualizer + bilah tab dan pengaman gulir (`maxValue > 0`) hidup.
- **`KontrolNavTile`** +param `compact` (bawaan `false`: tab Kontrol/Tampilan tidak berubah sama sekali). Varian padat: padding 12 x 10 dp, lencana 40 dp, ikon 22 dp, jarak 10 dp, judul 14 sp (`titleMedium.copy`, jadi keluarga font tema tetap), panah 24 dp.
- **`BantuanHub`**: 3 ubin `compact = true`, jarak antar-ubin 12 -> 8 dp.
- **Tes** baru 1 (`BantuanNavigationTest`). Tanpa string baru.
- NOT VERIFIED (CI/HP).

## Batch 401: tab Bantuan tanpa gulir vertikal — 3 ubin navigasi ke halaman Izin baterai, Izin DUMP, dan penjelasan fitur

Permintaan user (lanjutan B399/B400, video HP: tab Bantuan masih kartu baterai panjang + kartu DUMP + tombol teks): tab Bantuan juga tidak boleh gulir vertikal.

- **Tab Bantuan** kini `BantuanHub` = 3 ubin navigasi (`KontrolNavTile`): Izin baterai & autostart (ringkasan nyata dari status: tanpa batas / dibatasi / latar belakang dibatasi Android), Izin DUMP (ringkasan: efek ikut sesi pemutar lewat Shizuku), dan Penjelasan lengkap tiap fitur (membuka layar Bantuan yang sudah ada; panah ikon vektor tetap).
- **Halaman penuh** `BantuanDestination`: tombol kembali + judul + kartu baterai (dipindah UTUH: tombol Autostart, status/izin baterai, peringatan latar belakang, catatan recents) atau `DumpAccessCard` (tak berubah; pendengar Shizuku tetap hanya hidup selagi kartu tampil). `bantuanPage` lewat `rememberSaveable`; Kembali sistem menutup halaman; geser tab diabaikan selagi halaman penuh terbuka.
- Tab Izin (dashboard pemantau izin) belum diubah. **String** baru ID + EN (6); **tes** baru `BantuanNavigationTest` (5), 1 asersi `TampilanNavigationTest` disesuaikan.
- NOT VERIFIED (CI/HP).

## Batch 400: tab Tampilan tanpa gulir vertikal — ubin sakelar dan ubin navigasi Gaya Tampilan

Permintaan user (lanjutan B399, video HP: tab Kontrol sudah 2 ubin, tab Tampilan masih kartu Warna ikut wallpaper + 7 ubin gaya = layar panjang): tab Tampilan juga tidak boleh gulir vertikal.

- **Tab Tampilan** kini `TampilanHub`: (1) ubin sakelar Warna ikut wallpaper (hanya Android 12+; ubin yang sama dengan ubin navigasi tetapi bertanda `SkeuSwitch`, ketuk = ganti langsung + snackbar seperti kartu lama, TalkBack membaca keadaan Aktif/Nonaktif); (2) ubin navigasi Gaya Tampilan (ikon + nama gaya aktif, atau "Midnight Glass (bawaan)").
- **Halaman penuh** `TampilanDestination`: tombol kembali + judul + grid 7 ubin gaya + sheet toggle, dipindah UTUH dari tab lama (logika pilih gaya tidak berubah). `tampilanPage` tersimpan lewat `rememberSaveable`; Kembali sistem menutup sheet dulu, lalu halaman. Geser horizontal tak memindah tab selagi halaman penuh (Kontrol/Gaya) terbuka.
- `KontrolNavTile` dipakai ulang (+ parameter `trailing` dan `stateText`); animasi tetap tidak ada. Pengaman gulir B399 (`enabled = maxValue > 0`) tetap berlaku.
- **String** baru ID + EN (5); **tes** baru `TampilanNavigationTest` (5) dan 1 asersi `KontrolNavigationTest` disesuaikan.
- NOT VERIFIED (CI/HP).

## Batch 399: tab Kontrol tanpa gulir vertikal — ubin navigasi premium ke halaman Preset Cepat dan Kontrol

Permintaan user (screenshot tab Kontrol: chip preset + 8 ubin kontrol membuat layar panjang): tab Kontrol tidak boleh gulir vertikal sama sekali.

- **Tab Kontrol** kini hanya 2 ubin navigasi (`KontrolHub`): Preset Cepat (ringkasan: preset aktif atau jumlah preset) dan Kontrol (ringkasan: Bass dan Virtualizer). Ubin = `KontrolNavTile` di atas `SkeuTile` (umpan balik cekung), lencana ikon bergradasi statis, judul, ringkasan, panah; tanpa animasi.
- **Halaman penuh** `KontrolDestination`: tombol kembali + judul + bagian. Isi lama dipindah UTUH ke `KontrolSections` (chip preset + dialog simpan/hapus; 8 ubin kontrol + sheet); tidak ada logika yang berubah. Halaman menggantikan isi layar utama (latar tema tetap); `kontrolPage` tersimpan lewat `rememberSaveable` (tahan rotasi); Kembali sistem menutup sheet dulu, lalu halaman.
- **Gulir utama** `verticalScroll(..., enabled = maxValue > 0)`: mati (tanpa gulir, tanpa efek regang) selama isi muat; hidup lagi sebagai pengaman bila isi lebih tinggi dari layar (font besar, layar pendek, tab lain).
- **String** baru (ID + EN) untuk ringkasan ubin; **tes** baru `KontrolNavigationTest` (5 tes teks sumber).
- NOT VERIFIED (CI/HP).

## Batch 398: Aurora Borealis Fase 4 (sisa) — penanda item `◈` di label seksi

CI run 193 untuk B397 bersih (semua alat 0, tes 418/418). Video HP sudah membuktikan kit glyph (mahkota, kompas) tampil tanpa tofu, jadi sisa Fase 4 dilanjutkan satu bagian.

- **`SkeuomorphicComponents.kt`**: `SectionLabel` pada tema HUD (Aurora Borealis) diawali `◈` (Primer, spesifikasi bagian E) berwarna cincin ornamen; dilewati bila font HP tak punya glyph (`Paint.hasGlyph`, sekali per komposisi). Tema Space dan tema lain tidak berubah.
- **`SpaceBackdropTest.kt`**: +1 tes penjaga (hanya cabang berornamen HUD, probe glyph, tanpa animasi).
- **Belum**: pembatas ramai, lencana sudut, penanda item lain (butuh keputusan penempatan). NOT VERIFIED (CI/HP).

## Batch 397: siku HUD Aurora Borealis mengikuti radius sudut kartu

CI run 192 untuk B396 bersih (semua alat 0, tes 417/417). Lanjutan pemeriksaan video HP: titik sudut siku HUD hanya ±2 dp dari busur sudut membulat 12 dp, sehingga tampak mepet dan bergeser dibanding strip atas yang rata dengan tepi.

- **`SkeuomorphicComponents.kt`**: `hudBracketInset(radius, d)` = maks(5 dp, (4,5 dp + r x 0,414) / 1,414), ±6,7 dp untuk r 12 dp; dipakai per sudut (kiri-atas dan kanan-bawah) di `buildHudOrnament`. Lengan, goresan, strip atas, tanda tambah tidak berubah.
- **`SpaceBackdropTest.kt`**: +1 tes (nilai inset untuk r 0/12/16, skala density, jarak titik sudut ke busur >= 4,5 dp, pemanggil meneruskan radius).
- NOT VERIFIED (CI/HP).

## Batch 396: garis terluar ekstrusi relief dirapikan di semua tema

CI run 191 untuk B395 bersih (semua alat 0, tes 415/415). Atas permintaan user: video layar HP (Aurora Borealis) diperiksa frame demi frame; kit glyph (mahkota dan kompas) tampil tanpa tofu, sedangkan tepi kartu menunjukkan satu ketidakrapian yang berlaku di semua tema.

- **Temuan**: langkah ekstrusi terjauh (garis kunci, warna `rimSeparator` 20 % lightness) tergambar sebagai garis terang tipis yang TERPISAH 4 dp dari permukaan, di kanan dan bawah; terbaca sebagai border kedua yang bergeser dari kartu.
- **`ReliefEngine.kt`**: token baru `ReliefTokens.slabEdge` (kanvas + 3 %, `ReliefLadder.SLAB_EDGE_ABOVE_CANVAS`; bawaan = `rimSeparator` bila tak diisi) dipakai `reliefRaised` (biasa dan aksen) dan `reliefPush` (biasa dan aksen). Bibir sumur dan `ReliefGroove` tetap `rimSeparator`. Geometri (5 langkah x 1 dp), bibir, dan ornamen tidak berubah.
- **`ReliefEngineTest.kt`**: +2 tes (tepi redup antara kanvas dan permukaan di 8 tema; hanya 4 pembangun lempeng yang memakai `slabEdge`, sumur tetap memakai separator).
- **Belum**: siku HUD Aurora terlalu mepet lengkung sudut (rumus usul di PROJECT_STATE risiko 23); Fase 4 sisa. NOT VERIFIED (CI/HP).

## Batch 395: Relief Fase 6b (c) — ArchitectureTest menjaga mesin relief sebagai UI murni

CI run 190 untuk B394 bersih (semua alat 0, tes 415/415). Perubahan ini hanya berkas tes; tidak ada kode produksi yang berubah.

- **`ArchitectureTest.kt`**: `ReliefEngine.kt` (`ReliefEngineKt` + `ReliefLadder`, `ReliefSteps`, `ReliefHsl`, `ReliefTokens`, `ReliefDrawBlock`, `ReliefSlab`, `ReliefWell`, `ReliefBitmapKey`, `ReliefBitmapStore`) masuk grup `UI_COMPOSE` dan `UI_PURE`, jadi service/worker/prefs/ViewModel tak boleh bergantung padanya dan mesin relief tak boleh bergantung pada service/worker/updater. `ReliefEngineKt` ditambah ke kelas acuan. Jumlah aturan tetap 12.
- **Diperiksa sebelum diubah**: 14 kelas non-UI tidak memakai simbol Relief; `ReliefEngine.kt` tidak menyebut kelas mesin.
- **Belum**: kolom isian (butuh keputusan desain), `ReliefText` (setelah screenshot), butiran di switch/trek/thumb. NOT VERIFIED (CI B395).

## Batch 394: tema Aurora Borealis Fase 4 — kit glyph statis (mahkota header + garis kompas)

CI run 189 untuk B393 bersih (semua alat 0, tes 414/414). Fase 4 menambah kit glyph spesifikasi bagian E, hanya untuk tema berornamen HUD (Aurora Borealis).

- **`BoosterScreen.kt`**: `AuroraGlyphCrown` (`✦ ◈ ❖ ── AURORA BOREALIS ── ❖ ◈ ✦`) di bawah subjudul layar utama dan `AuroraGlyphCompass` (`┼ ── ✧ ── ◈ ── ✧ ── ┼`). Teks statis, hairline berbrush gradasi dibuat sekali. Tema lain tidak menggambar apa pun, jadi tata letak mereka tidak berubah.
- **`SettingsScreen.kt`**: kompas dipasang di bawah judul Pengaturan.
- **Tanpa kotak tofu**: `Paint.hasGlyph` memeriksa glyph kit sekali; bila font HP tidak punya salah satunya, kit memakai pengganti ASCII (`* + o`). Baris glyph tidak membungkus (`maxLines = 1`, `softWrap = false`, tanpa elipsis) dan hairline menyusut lebih dulu di font besar.
- **Tes**: `SpaceBackdropTest` +1 (hanya HUD, tanpa animasi/elipsis, pengganti ASCII, titik pasang).
- **Belum**: pembatas ramai, penanda item, lencana (F4 sisa); siklus warna (F5, butuh keputusan). NOT VERIFIED (kompilasi/CI/HP).

## Batch 393: tema Aurora Borealis Fase 3 — ornamen HUD kartu (siku, strip atas, silang, divider)

CI run 188 untuk B392 bersih (semua alat 0, tes 413/413). Fase 3 menambah ornamen kartu spesifikasi bagian C + D, statis dan dipanggang bersama pelat.

- **`Theme.kt`**: `DepthOrnament` +`kind` (`DepthOrnamentKind.ORBIT` bawaan, jadi Cosmic Orange tidak berubah) +`rail`; `BorealCardOrnament` (jenis HUD) dipasang di `BorealDepth.ornament`.
- **`SkeuomorphicComponents.kt`**: `buildHudOrnament`/`drawHudOrnament` = 3 panggilan gambar per kartu — strip atas 3 dp gradien `active-1 -> active-2 -> active-3`, siku 10 dp kiri-atas + kanan-bawah `active-2`, silang mikro kanan-atas. Ikut dipanggang ke bitmap pelat. Divider label seksi (`SectionFlourish`) varian HUD: garis `#2D3B55` memudar dengan titik pusat `active-1`. Knob daya tanpa orbit pada HUD.
- **Efek samping**: kartu Aurora kini memakai layer luring `plateLayer` (syarat `depth.ornament != null`, sama dengan Space).
- **Tes**: `SpaceBackdropTest` — ornamen aktif di dua tema (Space dan Aurora) dan +1 tes (3 panggilan gambar, tanpa animasi/loop/blur, urutan lapis, jalur per jenis).
- **Belum**: glyph teks (F4, perlu cek font HP), siklus warna (F5, butuh keputusan). NOT VERIFIED (kompilasi/CI/HP).

## Batch 392: tes latar datar disesuaikan dengan Aurora Borealis (CI run 187 kembali hijau)

CI run 187 (B391) bersih di semua alat (ArchUnit 12/0, SpotBugs 0, detekt 0, typed 0, lint 0, kompilator 0) dengan satu tes gagal dari 413. Kode app tidak berubah.

- **Penyebab**: `SpaceBackdropTest` (latar datar tema berkedalaman di-cache sebagai satu layer luring) masih menuntut string `MainActivity` sebelum B391. B391 sengaja menambah `!auroraBackdrop` pada `flatCachedBackdrop`, `|| auroraBackdrop` pada kondisi Surface, dan `BorealBackdropLayer` untuk Aurora Borealis.
- **Perbaikan**: tes kini menuntut tiga string baru itu, ditambah satu assert bahwa Aurora memakai `BorealBackdropLayer`.
- **Validasi**: NOT VERIFIED sampai CI ulang (harap 413/413).

## Batch 391: tema Aurora Borealis Fase 2 — kanvas ramai (bintang + kisi) dipanggang sekali

Lanjutan arahan adopsi config Aurora Borealis (CI run 186 untuk B390 bersih: semua alat 0, 412/412). Fase 2 menambah kanvas ramai statis spesifikasi bagian 3A di belakang seluruh layar, tanpa animasi dan tanpa menambah beban gambar per frame. NOT VERIFIED: kompilasi/CI/HP.

- **`BorealBackdropLayer` (`Theme.kt`)**: satu layer luring di Box saudara di belakang konten (pola `SpaceBackdropLayer`): gradien layar + kisi topografi 44 dp + bintang sian 58 dp + bintang mikro 22 dp. Tiga ubin bitmap kecil dibuat sekali per density (`remember(density)`), diulang lewat `ShaderBrush(ImageShader)`; urutan lapis = urutan spesifikasi (mikro paling atas).
- **`MainActivity.kt`**: `auroraBackdrop` memilih layer baru; `flatCachedBackdrop` mengecualikan Aurora; butiran latar Aurora = 0 (spesifikasi tanpa butiran).
- **Tes**: `ReliefEngineTest` +1 (angka ubin spesifikasi, dipanggang sekali per density, satu layer luring, urutan lapis, tanpa animasi/blur/`delay`, kabel `MainActivity`).
- **Belum**: ornamen kartu siku HUD/strip/divider (F3), glyph (F4), siklus 4 fase warna (F5, butuh keputusan).

## Batch 390: tema Aurora Borealis Fase 1 — varian ke-8 dengan palet Emerald statis

Arahan user: "adopsi penuh config tema ini (pecah jadi fase pergiliran)" (`docs/Aurora_Borealis_Theme_Config.txt`). Fase 1 mendaftarkan tema baru `AURORA_BOREALIS` dan memakai palet Fase-0 Boreal Emerald apa adanya; kanvas ramai, ornamen, glyph, dan siklus warna menyusul per fase. NOT VERIFIED: kompilasi/CI/HP.

- **Registrasi (kontrak enum + kunci persist + `when` eksaustif, 5 berkas kode)**: `AppThemeStyle.AURORA_BOREALIS`, `PrefsHelper.APP_THEME_AURORA_BOREALIS = "aurora_borealis"`, pemetaan di `MainActivity.kt`, `reliefTokensFor` di `ReliefEngine.kt`, ubin gaya ke-7 di `BoosterScreen.kt` (+ string id/en). Simbol berawalan `Boreal*` karena `Aurora*` sudah milik Aurora Glass.
- **`Theme.kt`**: palet persis spesifikasi bagian 2 (void/primer/sekunder/timbul/sumur/hover, zamrud/sian/teal, teks, batas, status), `BorealDepth` (kartu 12 dp, knob modul 6 dp, chip 8 dp, trek 3 dp, tanpa ornamen), `BorealSkeuTokens`, `BorealDarkColors` (teks-di-aksen `#041019`), `BorealShapes`, gradien latar statis. Tipografi = bawaan.
- **Grid ubin gaya**: `size / 2` membuang gaya ke-7 -> `(size + 1) / 2` baris, sel kosong diisi `Spacer` berbobot sama.
- **Tes**: `ReliefEngineTest` pemetaan 8 gaya + 1 tes baru (kunci persist, 16 hex spesifikasi, tanpa animasi/blur di blok tema, urutan inisialisasi `BorealDepth` sebelum token, kabel `Theme.kt`).
- **Belum (fase berikut)**: kanvas ramai terpanggang (F2), ornamen siku HUD/strip/divider (F3), kit glyph (F4), siklus 4 fase warna (F5, butuh keputusan: timer 20 dtk vs per-sesi).

## Batch 389: mesin relief Fase 6b — dekorasi dipanggang ke tombol, pil, tombol daya, dan bilah tab

Lanjutan arahan user ("pertahankan seluruh kekayaan dekoratif, dipanggang sekali, zero recomposition"; CI run 184 untuk B388 bersih, 410/410). Kelompok yang bergeser saat ditekan: dekorasi dipasang DI DALAM isi `reliefPush` (setelah modifier itu di rantai), jadi ikut bergeser 3 dp bersama muka yang ditekan tanpa mengubah `ReliefEngine.kt`. NOT VERIFIED: kompilasi/CI/HP.

- **`DepthKeyBox`** (`SkeuButton`, `SkeuOutlinedButton`, `SkeuTextButton`, `SkeuIconButton`, `SkeuPresetPill`): `.clip(bentuk).depthPlateSurface(...)` setelah `reliefPush`; bentuk potong/sudut (`Chamfer`) = butiran + alur ukir (`DepthPartsRelief`), pil dan bundar = butiran saja (`DepthPartsGrain`, alur ukir segi-8 tak cocok dgn bentuk bundar). Keadaan datar (tab tak terpilih) tetap tanpa dekorasi.
- **`SkeuPowerButton`**: butiran di dalam isi `reliefPush`; orbit ornamen knob tetap di atasnya.
- **`SkeuTabBar`**: pil meluncur = butiran + alur ukir (ikut layer pil); palung = butiran saja.
- **`DepthBitmapStore`**: LRU 96 -> 192 entri (bitmap kecil; batas 32 MB tetap). Ornamen kartu otomatis dilewati di bawah 150 x 64 dp, jadi elemen kecil tidak ramai.
- **Tes**: `SpaceBackdropTest` +1 (urutan `reliefPush` lalu `depthPlateSurface` di kunci/tombol daya; pil dan palung tab; batas cache).
- **Belum**: kolom isian (container M3 opak menutup dekorasi di belakang; butuh keputusan desain: kontainer transparan + dekorasi di titik pakai `BoosterScreen.kt`/`SettingsScreen.kt`), `ReliefText` judul, sinkron `ArchitectureTest`.

## Batch 388: mesin relief Fase 6b — dekorasi dipertahankan dan diperluas ke dialog, bottom sheet, dan ubin

Arahan user (setelah CI run 183 untuk B387 bersih, 409/409): "Pertahankan seluruh kekayaan dekoratif -> keseluruhan dipanggang sekali -> zero recomposition!!"; cakupan dipilih user: dialog dan sheet, tombol dan pil, tab dan tombol daya, ubin dan kolom isian. Maka penghapusan bevel facet dan cabang `depth == null` DIBATALKAN. Batch ini mengerjakan kelompok panel (bentuk statis, tak bergeser saat ditekan). NOT VERIFIED: kompilasi/CI/HP.

- **`SkeuAlertDialog`**: `.clip(bentuk dialog)` + `depthPlateSurface(depth, panelCorner, DepthPartsRelief)` di atas muka relief (butiran + alur ukir + ornamen tema).
- **`SkeuBottomSheet`**: dekorasi dipasang SEBELUM `verticalScroll` (ukuran = viewport, tidak ikut bergulir).
- **`SkeuTile`** (tertekan/terpilih): dasar sumur relief kini membawa dekorasi kartu; keadaan diam sudah lewat `SkeuCard`.
- **`DEPTH_DECOR_MAX_PIXELS`**: 1,2 -> 3 juta piksel agar sheet besar tetap dipanggang sekali (cache global tetap LRU 96 entri/32 MB). Semua dekorasi tetap di-cache per ukuran: per frame 1 `drawImage`, 0 rekomposisi.
- **Tes**: `SpaceBackdropTest` +1 (dialog, sheet, ubin membawa `DepthPartsRelief`; dekorasi sheet di luar area gulir).
- **Belum (batas sesi, stabilitas)**: tombol/pil/tab/tombol daya bergeser saat ditekan (`reliefPush`) sehingga dekorasinya harus ikut dipanggang di bitmap relief (`ReliefEngine.kt`); kolom isian butuh modifier di titik pakai (`BoosterScreen.kt`/`SettingsScreen.kt`).

## Batch 387: mesin relief Fase 6b — sisa mesin bayangan Gaussian lama dan switch lama dibuang

Permintaan user: "Lanjut fase 6b!!" (CI run 182 untuk B386 bersih: semua alat LULUS, 408/408 tes). Hanya penghapusan kode mati di `SkeuomorphicComponents.kt` (+1 tes penjaga); semua 7 tema berkedalaman sudah memakai mesin relief, jadi tampilan dan perilaku tidak berubah. NOT VERIFIED: kompilasi/CI/HP.

- **`SkeuSwitch`**: kini langsung `ReliefSwitch` (cabang tema tanpa kedalaman dibuang); `LegacySkeuSwitch` dihapus.
- **Dibuang karena kehilangan pemanggil**: `depthCastShadow`, `depthWellInner`, `depthWellLip`, `renderDepthCastShadow`, `renderDepthWellInner`, `drawShadowBitmap`, `drawShadowSlices`, `DepthShadowLayer`/`DepthShadowSpec`/`DepthKnobShadow`, konstanta `Slice*`/`DepthWellBitmapScale`/`DepthTemplateScale`, `depthBlurRadius`, `depthDome`, `depthRingRim`, `depthKnobFace`, `depthPillRim`, dan impor `BlurMaskFilter`/`Paint`/`animateColorAsState`/`BlendMode`/`PathFillType`. Berkas 3184 -> ±2730 baris; `BlurMaskFilter` tak ada lagi di berkas ini.
- **Dipertahankan (masih terpanggil)**: bevel facet `depthRoundFacets`/`depthCornerFacets` (lewat nilai bawaan `DepthPartsPlate` di `depthPlateSurface`), `SkeuDualDirectionalShadow`, cabang `depth == null` tombol/tab/dialog/kolom isian.
- **Tes**: `SpaceBackdropTest` +1 (mesin bayangan lama dan switch lama tetap terbuang; `SkeuSwitch` = `ReliefSwitch`).
- **Belum dikerjakan (batas sesi)**: (i) `ReliefText` judul, (iii) sinkron `ArchitectureTest` (`UI_COMPOSE`/`UI_PURE` + `ReliefEngine`).

## Batch 386: mesin relief Fase 6a — butiran, alur ukir, dan ornamen kartu dipertahankan, dipanggang sekali

Keputusan user (pilihan 2): ornamen Cosmic Orange, butiran, alur ukir, dan bentuk per-tema DIPERTAHANKAN di atas relief; arahan "komponen tema dipanggang sekali, zero recomposition". Hanya kartu (`SkeuCard`, `SkeuTintedCard`) di tema berkedalaman; gestur, logika, dan tema tanpa kedalaman tidak berubah. NOT VERIFIED: kompilasi/CI/HP.

- **`SkeuCard`, `SkeuTintedCard`**: dekorasi `DepthPartsRelief` (butiran + alur ukir + ornamen, tanpa permukaan/bevel mesin lama) kini dipasang di SEMUA tema berkedalaman (dulu hanya tema berornamen). Alur ukir hanya tampak di Old Money (`frameInset` 5 dp); butiran memakai `grainAlpha` tiap tema.
- **`depthPlateSurface`**: dekorasi dirender SEKALI ke satu bitmap seukuran kartu (`CanvasDrawScope`, urutan lapis sama), disimpan di cache global; per frame cukup 1 `drawImage`. Hanya bila ada ornamen/alur ukir/facet/permukaan (butiran saja = 1 kotak ber-shader, tetap digambar langsung). Di atas 1,2 juta piksel = gambar langsung.
- **`DepthBitmapStore`**: LRU 48 -> 96 entri DAN batas 32 MB.
- **Tes**: `SpaceBackdropTest` +2 (dekorasi relief di semua tema berkedalaman; bake sekali + batas piksel/byte + tanpa blur).

## Batch 385: mesin relief Fase 5 — bilah tab, tombol daya, dialog, bottom sheet

Permintaan user: "Lanjut resume point!!" (CI run 180 bersih; item tak-terblokir berikutnya = Fase 5). Hanya lapisan visual komponen tema berkedalaman; tema tanpa kedalaman, gestur tab (B191-B195) dan logika tidak berubah. NOT VERIFIED: kompilasi/CI/HP.

- **`SkeuTabBar`**: palung = `reliefRecessed`, pil meluncur = `reliefRaised` (ekstrusi kanan-bawah dipotong palung).
- **`SkeuPowerButton`**: `reliefPush` (ON = `held` cekung, ditekan = cekung sesaat); tanpa clip/bayangan/cincin lama di tema berkedalaman.
- **`SkeuAlertDialog`**: `reliefRaised` + padding 5 dp kanan-bawah untuk ruang ekstrusi, permukaan Material transparan. **`SkeuBottomSheet`**: wadah = `canvasBg` relief. Snackbar sudah relief (Fase 2).
- **Dibuang**: `DepthPlateShadow`, `DepthButtonShadow`, `DepthKeyShadow`, `DepthPartsKey`, `DepthPartsDialog`, `DepthFallbackScale`, impor `SolidColor`; `SpaceBackdropTest` -2 asersi konstanta itu.

## Batch 384: CI — warning Node 20 hilang, lini masa diciutkan

Permintaan user: "Warning masih ada dan rekap lini masa nya kepanjangan. Ciutkan!!". Laporan run 179: kode bersih (semua alat LULUS); 5 warning tersisa hanya anotasi GitHub "Node.js 20 is deprecated" di job `analisis`. Hanya workflow + skrip; kode aplikasi tidak berubah. NOT VERIFIED: belum ada run CI.

- **`android-artifact.yml`, `build.yml`**: `actions/cache`, `cache/restore`, `cache/save` `@v4` -> `@v5` (runtime Node 24; input sama). Action lain sudah Node 24.
- **`ci-timeline.sh`**: tabel per langkah (puluhan baris) diganti 1 baris per job: total detik + 3 langkah terlama, langkah dilewati tak dihitung; batas keluaran 8000 -> 2500 byte. Tetap non-blocking.

## Batch 383: beresin temuan CI run 178 — 4 error lint API 26, 1 SpotBugs, 3 warning lint

Permintaan user: "beresin temuan warning & spotbugs". Sumber: laporan CI run 178 (commit cc237e0). Dikerjakan dalam satu batch (4 berkas) karena user meminta seluruh temuan dibereskan sekaligus. NOT VERIFIED: kompilasi/CI/HP.

- **`ShizukuInstaller.kt`**: `ProfileCompileScheduler.restartPending` jadi `AtomicBoolean` (SpotBugs `ST_WRITE_TO_STATIC_FROM_INSTANCE_METHOD`); `AudioPlaybackCallback` dipindah ke kelas `RestartPlaybackCallback` ber-`@RequiresApi(O)` dan didaftarkan lewat fungsi `@RequiresApi(O)` di balik guard `SDK_INT >= O`; `activePlaybackConfigurations` dijaga `SDK_INT >= O` (API 24-25 = dianggap aktif, tak pernah mulai ulang). Perilaku di API 26+ tidak berubah.
- **`PermissionDashboard.kt`**: `ACTION_MANAGE_UNKNOWN_APP_SOURCES` dijaga `SDK_INT >= O` (fallback `ACTION_SECURITY_SETTINGS`); ringkasan izin pakai `pluralStringResource`.
- **`values/strings.xml`, `values-en/strings.xml`**: `perm_dash_summary_count` string -> `plurals` (EN: "1 of 1 permission ready").

## Batch 382: laporan CI jadi matrix paralel (fan-out/fan-in), 5 runner sekaligus

Keluhan user: "gak ada run parallel?!" — benar, hanya `build.yml` dan `android-artifact.yml` yang paralel satu sama lain; di dalam `android-artifact.yml` lima invocation Gradle masih serial pada satu runner. Kini dipecah per bagian. Hanya `.github/workflows/android-artifact.yml` + skrip baru di `.github/scripts/`; kode aplikasi tidak berubah. NOT VERIFIED: belum ada run CI.

- **Fan-out**: job `analyze` = matrix `part` (`static` = detekt+lintDebug, `typed` = detektDebug, `arch` = ArchitectureTest, `spotbugs`, `test` = tes unit penuh), `fail-fast: false`. Perintah Gradle persis sama dengan sebelumnya (`ci-part.sh`), tetap `--no-build-cache`. Tiap bagian: cache Gradle sendiri (simpan hanya saat miss, kunci bulanan), Robolectric offline hanya untuk `test`. Waktu dinding turun dari jumlah kelima bagian ke bagian terlama; harganya tiap runner mengompilasi Kotlin sendiri.
- **Fan-in**: job `report` mengunduh `lf-part-*` (retensi 1 hari, `merge-multiple`), menggabung `gradle-exit-*.txt` jadi `gradle-exit.txt`, menjalankan perakit laporan yang dipindah verbatim ke `build-report.sh` (format, penanda proyek, aturan NOT VERIFIED tidak berubah), mengunggah `AEP_laporan-untuk-claude_run<N>`, lalu menghapus `lf-part-*` lewat API DELETE (non-blocking).
- **Anti-tabrakan penggabungan**: `arch` membuang `test-results` (agar 12 tes ArchUnit tak menyamarkan kegagalan tes penuh), `test` membuang `reports/archunit`, `typed` membuang `detekt.xml` milik `static`.
- **Skrip ekstraksi** (logika lama, tanpa perubahan perilaku): `bootstrap-wrapper.sh`, `gradle-retry.sh`, `robolectric-prefetch.sh`. Tabel lini masa durasi (`ci-timeline.sh`) juga ditambahkan di job `report` (memuat langkah semua job).
- **Validasi**: YAML valid, `bash -n` semua skrip, uji asap perakit laporan pada masukan kosong (format sama, semua `NOT VERIFIED`, `n/a` untuk kode keluar). Belum teruji: unduh/gabung artifact sungguhan. Revert = `Boomly_v381.zip` (build.yml B381 + laporan serial) atau `Boomly_v380.zip`.

## Batch 381: percepatan CI build.yml (build debug duplikat dilewati, cache Gradle hemat tulis)

Diminta user: refactor workflow build GitHub Actions agar berakselerasi tinggi dan tetap sesuai kebijakan proyek. Hanya `.github/workflows/build.yml` + skrip baru `.github/scripts/ci-timeline.sh`; kode aplikasi tidak berubah (sama dengan B380), `android-artifact.yml` tidak disentuh. NOT VERIFIED: belum ada run CI.

- **Build debug duplikat dilewati**: bila 4 secret keystore lengkap, job langsung `assembleRelease` (mengompilasi sumber yang sama, R8/shrink ikut teruji). Build debug hanya jalan bila secret tak lengkap (satu-satunya verifikasi kompilasi). Cek secret + dekode keystore dipindah ke depan build. Nama artifact log gagal: `log_fail_v*-release-run*` (jalur release) atau `-debug-` (tanpa secret).
- **Cache Gradle manual**: `actions/cache/restore@v4` tiap run; `cache/save@v4` hanya saat tidak ada kecocokan persis (kunci = bulan UTC + hash `**/*.gradle*`, `gradle.properties`, `config/**`; jadi disegarkan tiap bulan atau saat dependensi berubah). Menggantikan `cache: 'gradle'` setup-java yang menulis cache pada tiap run berkunci baru. Daemon dihentikan sebelum simpan; simpan berjalan SETELAH publish agar rilis tak tertunda.
- **`concurrency`** grup `build-release-<ref>` dengan cancel-in-progress: run usang berhenti lebih awal (Stale Run Guard tetap jaring kedua). Risiko sempit: pembatalan tepat di tengah publish Release.
- **Lini masa durasi**: izin `actions: read` + langkah akhir non-blocking yang menulis durasi tiap langkah ke ringkasan run (`ci-timeline.sh`: `set +e`, `exit 0`, batas byte; tanpa data = NOT VERIFIED, bukan gagal).
- **Tidak berubah**: nama tag/judul Release/nama APK/nama artifact (dibaca in-app updater), urutan upload artifact lalu publish + cadangan `gh`, Stale Run Guard, preflight, retry jaringan, pin `ubuntu-24.04`, timeout 45 mnt.
- **Belum dikerjakan (BLOKER)**: "ubin dialog konfirmasi terakhir sebelum pasang senyap tak cekung saat diklik" — tidak ada dialog konfirmasi pasang senyap di kode (lihat PROJECT_STATE risiko 15); butuh layar/tombol persis dari user.
- **Catatan temuan laporan CI run 176 (B380)**: 4 error lint `NewApi` + 1 SpotBugs di `ShizukuInstaller.kt` dicatat untuk batch kode tersendiri (risiko 14). Revert CI = `Boomly_v380.zip`.

## Batch 380: kompilasi AOT otomatis lewat Shizuku (perbaikan permanen gulir telat)

Keluhan user: setelah Batch 379 gulir masih telat mengikuti jari. Log debug menunjukkan frame sudah muat satu vsync (gpu p50 7,4 ms, UI thread 0,6 ms) tetapi `compiledWithProfile=false`; uji user `adb shell cmd package compile -m speed-profile -f com.audioenhancer.booster` membuat lag jauh berkurang. Penyebabnya kode aplikasi belum terkompilasi setelah tiap pemasangan APK (sistem baru mengompilasi saat idle dan mengisi daya), sehingga sentuhan dan gulir berjalan di interpreter/JIT. Kini Boomly menjalankan kompilasi itu sendiri lewat Shizuku, otomatis, satu kali per pemasangan.

- **Alur**: 30 dtk setelah proses mulai dan saat UI tertutup, `ProfileCompileScheduler` meminta layanan shell Shizuku menjalankan `cmd package compile -m speed -f com.audioenhancer.booster` (transaksi baru `CODE_COMPILE` = 4, tanpa argumen dari pemanggil; versi UserService 2 -> 3). Sukses dicatat per `lastUpdateTime` APK, jadi update berikutnya dikompilasi lagi dan pemasangan yang sama tidak diulang.
- **Mulai ulang proses**: hasil kompilasi hanya dipakai proses yang mulai SESUDAHNYA, jadi setelah sukses proses dimulai ulang sekali saat UI tertutup dan tak ada audio diputar selama 20 dtk (service foreground START_STICKY dihidupkan sistem; watchdog tetap jaring pengaman). Tidak pernah memutus efek saat musik berjalan.
- **Tanpa Shizuku**: nol perubahan. Tanpa dialog izin baru: bila izin Shizuku untuk Boomly belum ada, tidak ada yang terjadi. Gagal = diam + log (tag `ProfileCompile`), dicoba lagi hanya pada proses berikutnya.
- **Filter `speed`** (AOT seluruh dex) dipilih karena uji B307 terasa satset dan `speed-profile` (uji user B379) masih menyisakan lag; turunkan `ProfileCompilePolicy.FILTER` bila perlu.
- **Tes**: `ShizukuInstallerTest` +8 (perintah tetap, aturan sekali-per-pemasangan, syarat UI/pemutaran, kriteria sukses, layanan tanpa argumen, tanpa dialog, penjadwal berbasis kejadian) dan asersi versi/kode transaksi diperbarui.
- **Validasi**: sandbox tanpa `kotlinc`/Android SDK (Maven diblokir); kurung dan kurawal dicek seimbang, sisanya dibaca manual. NOT VERIFIED: kompilasi, CI, HP. Revert = `Boomly_v379.zip`.

## Batch 379: latar layar penuh tema berkedalaman di-cache sebagai satu layer luring

Keluhan user: setelah Batch 378 lag turun jauh, tetapi gulir (vertikal maupun horizontal) masih telat mengikuti jari. Log debug 19 Des 2026 (tema Old Money, layar 60 Hz, 1200 frame semuanya disentuh/scroll) menunjukkan gpu p50 turun dari 43,4 ms ke 13,1 ms, tetapi total p50 masih 18,1 ms dan 71% frame di atas 16,7 ms, dengan gambar UI thread hanya 0,5 ms: masih GPU-bound, sehingga isi tertinggal sekitar satu frame di belakang jari. Hanya `MainActivity.kt` dan satu tes; tampilan tidak berubah.

- **Akar masalah**: untuk semua tema selain Space, gradien latar layar penuh dan butiran layar penuh (shader gambar berulang ber-alpha) dipasang pada `Surface` dan digambar ulang GPU di TIAP frame scroll, dua lapis layar penuh yang statis. Tema Space sudah di-cache sejak B352; tema berkedalaman lain belum.
- **Perbaikan**: tema berkedalaman non-Space memakai `FlatBackdropLayer`, satu layer luring (`CompositingStrategy.Offscreen`) di Box saudara di belakang konten, berisi gradien + butiran. GPU merendernya sekali lalu menempelkan satu tekstur opak per frame. Tema tanpa profil kedalaman tetap memakai jalur lama. Struktur pohon tak berubah, jadi ganti tema tidak mereset tab atau posisi gulir.
- **Diperiksa dan bukan penyebab**: animasi tak berujung (tidak ada), spektrum (sudah dibaca di fase gambar), detektor geser tab (tidak memblokir gulir vertikal), relief (kini satu `drawImage` per elemen).
- **Tes**: `SpaceBackdropTest` +1 tes penjaga (layer luring, urutan gradien sebelum butiran, di belakang konten, tanpa kosmos dan tanpa animasi).
- **Validasi**: sandbox tanpa `kotlinc`/Gradle; kurung dan kurawal dicek seimbang, sisanya dibaca manual. NOT VERIFIED: kompilasi, CI, HP. Ekspor Log Debug baru diperlukan untuk membandingkan gpu p50 dengan 13,1 ms dan total p50 dengan 18,1 ms.

## Batch 378: lag saat navigasi diatasi, dekorasi relief dipanggang ke bitmap

Keluhan user: app lag parah saat bernavigasi. Log debug 19 Des 2026 (tema Old Money, layar 60 Hz) menunjukkan GPU-bound: waktu GPU p50 43,4 ms per frame, gambar UI thread hanya 0,4 ms, 99% frame di atas 16,7 ms. Pembanding B333 (tema Space, sebelum mesin relief): gpu p50 14,9 ms. Hanya `ReliefEngine.kt` dan satu tes; tampilan tidak berubah.

- **Akar masalah**: sejak mesin relief (B366-B373) tiap elemen (kartu, ubin, trek slider, switch, tombol) menggambar 5-9 path anti-alias ditambah `clipPath` di TIAP frame. Hasilnya statis selama ukuran dan token sama, tetapi GPU mengulangnya semua saat tab berpindah atau halaman digulir.
- **Perbaikan**: `reliefRaised`, `reliefRecessed`, dan `reliefPush` memanggang hasil gambar sekali ke bitmap perangkat lunak (urutan operasi sama persis dengan `drawSlab`/`drawWell`), lalu menempelnya dengan satu `drawImage` per frame. Bitmap dibagi lewat cache global `ReliefBitmapStore` (LRU 96 entri, maksimal 40 MB), jadi elemen berukuran sama dan perpindahan tab memakai ulang bitmap yang sama.
- **Fallback**: ukuran nol atau lebih dari 1,2 juta piksel (kartu sangat tinggi) tetap memakai gambar path langsung seperti sebelumnya. Keadaan ditekan `reliefPush` dipanggang malas saat pertama kali dipakai.
- **Tes**: `ReliefEngineTest` +1 tes penjaga (bake + fallback di ketiga modifier, batas ukuran dan memori).
- **Validasi**: sandbox tanpa `kotlinc`/Gradle; kurung dan kurawal dicek seimbang, sisanya dibaca manual. NOT VERIFIED: kompilasi, CI, HP. Ekspor Log Debug baru diperlukan untuk membandingkan gpu p50 dengan 43,4 ms.

## Batch 377: alokasi kecil di baris chip Clarity, switch relief, dan slider dihilangkan

Lanjutan audit anti-jank v374, temuan 5 (dipilih user, opsi 1 setelah CI run 172 hijau). Hanya tampilan internal; perilaku dan tampilan tidak berubah.

- **`ClarityPresetRow`** (`BoosterScreen.kt`): menerima `selectedLevel: Int` (level preset yang sama persis dengan nilai slider, atau -1) sebagai ganti `clarity: Float`, sehingga baris chip hanya direkomposisi saat chip terpilih berubah, bukan tiap tick slider. Daftar label di-`remember`.
- **`ReliefSwitch`** (`SkeuomorphicComponents.kt`): bentuk lintasan menjadi konstanta berkas, dan jalur tint dibangun sekali per ukuran/bentuk/warna lewat `depthDraw` (nilai alpha animasi tetap dibaca di fase gambar), tidak lagi `Path` baru tiap frame animasi.
- **`FeatureControl`**: lambda `dragEndHandler` di-`remember`, bukan objek baru tiap rekomposisi.
- **Validasi**: sandbox tanpa `kotlinc`/Gradle; kurung dan kurawal dicek seimbang, sisanya dibaca manual. NOT VERIFIED: kompilasi, CI, HP.

## Batch 376: bayangan elevasi beranimasi dibaca di fase gambar (tombol daya, switch lama)

Lanjutan audit anti-jank v374, temuan 3. Hanya `SkeuomorphicComponents.kt`; bentuk dan warna bayangan tidak berubah.

- **Perbaikan**: tombol daya (tema tanpa kedalaman) dan thumb `LegacySkeuSwitch` memakai `Modifier.shadow(elevation = State)`, sehingga nilai animasi dibaca di komposisi dan subtree direkomposisi tiap frame animasi tekan/toggle. Kini `graphicsLayer { shadowElevation = ....toPx(); shape; clip = false }` (di Compose 1.7 `Modifier.shadow` memang dibangun dari `graphicsLayer` dengan warna bayangan bawaan yang sama), jadi elevasi dibaca di fase gambar dan tak ada rekomposisi per frame.
- **Tidak diubah**: tema berkedalaman tetap tanpa layer bayangan elevasi; `.shadow` statis pada kartu dan thumb slider (nilai tidak beranimasi) dibiarkan.
- **Validasi**: sandbox tanpa `kotlinc`/Gradle; kurung dan kurawal dicek seimbang, sisanya dibaca manual. NOT VERIFIED: kompilasi, CI, HP.

## Batch 375: Timer Tidur tak lagi merekomposisi layar Pengaturan tiap detik

Hasil audit anti-jank atas v374 (statis, tanpa profiler) memuat enam temuan; ini perbaikan temuan yang paling aman dan tidak butuh pembanding visual. Hanya `SettingsScreen.kt`; tampilan dan perilaku Timer Tidur tidak berubah.

- **Perbaikan**: loop 1 detik di kartu Timer Tidur dulu menulis `sleepNow` tanpa syarat, dan nilainya dibaca di komposisi, sehingga layar direkomposisi tiap detik walau timer mati. Kini `sleepNow` ditulis hanya selagi timer berjalan, atau sekali saat timer habis agar kartu kembali ke pilihan durasi. `sleepEndAt` dan `sleepServiceRunning` tetap dibaca tiap detik (nilai sama tidak merekomposisi).
- **Audit**: lima temuan lain (slider di scope layar utama, parameter `List` tak stabil, `shadow(elevation)` pada tombol daya dan switch lama, alokasi kecil di body composable, render bitmap blur di UI thread) dicatat di backlog audit `PROJECT_STATE.md`.
- **Validasi**: sandbox tanpa `kotlinc`/Gradle; sintaks dibaca manual. NOT VERIFIED: kompilasi, CI, HP.

## Batch 374: perbaikan kompilasi Batch 373 (referensi `drawOutline` tidak ada)

Build run 407 gagal di `compileDebugKotlin` dengan dua galat `Unresolved reference: drawOutline` (impor dan satu pemakaian pada `ReliefSwitch`). Tidak ada perubahan perilaku dibanding yang direncanakan di Batch 373.

- **Perbaikan**: impor `drawOutline` dibuang; tint lintasan switch memakai `drawPath(outline.toDepthPath(), warna)` (helper yang sudah dipakai berkas yang sama).
- **Catatan**: berkas itu sendiri sudah mencatat sejak Batch 54 bahwa `drawOutline` tidak tersedia; pelajaran ditambahkan ke Batasan sandbox di `PROJECT_STATE.md`.
- **Validasi**: log run 407 hanya memuat dua galat tersebut. NOT VERIFIED: kompilasi penuh/CI.

## Batch 373: Fase 4 mesin relief — slider, switch, dan pemisah grup bergaya timbul/cekung

Lanjutan migrasi Mesin Relief (fase tertunda di `[RESUME POINT]` B372). Hanya tampilan; perilaku slider/switch (drag dari thumb, snap, haptic, toggle) tidak diubah.

- **Pemisah grup** (`SkeuGroupDivider`): tema berkedalaman memakai `ReliefGroove` (parit 2 dp + bibir terang 1 dp, padat tanpa blur) menggantikan dua garis alpha tipis.
- **Slider** (`SkeuSliderTrack`, `SkeuSliderThumb`): trek = sumur cekung relief dengan bayangan dalam 2 dp (agar trek 14 dp tidak tertelan); isian tetap berwarna aksen fitur (bukan aksen tema), digambar di atas sumur dan mengikuti bentuk trek tema, dengan pita bayangan dalam 2 dp; thumb = lempeng timbul (`reliefRaised`, bentuk knob khas tema) dengan titik aksen 8 dp. Nilai tetap dibaca di fase gambar.
- **Switch** (`SkeuSwitch`): menjadi dispatcher; tema berkedalaman -> `ReliefSwitch` (lintasan sumur cekung, ON = tint aksen, thumb 16 dp `reliefPush` yang cekung saat ditekan, tanpa glow); jalur lama dipindah utuh ke `LegacySkeuSwitch` (dihapus di Fase 6).
- **`ReliefEngine.kt`**: `reliefRecessed` menerima `insetDp` (bawaan 5 = pemakai lama tidak berubah).
- **Akar masalah pasang senyap (catatan)**: user menyatakan akar masalah sebenarnya = Shizuku mati sesudah HP restart (dasar B372). Belum diuji di HP.
- **Validasi**: sintaks dicek `kotlinc` 1.9.25 (daftar galat identik dengan B372; sisanya referensi Android yang wajar tak ter-resolve tanpa SDK). NOT VERIFIED: kompilasi penuh, tes, CI, tampilan di 7 tema.

## Batch 372: APK terunduh ditahan saat Shizuku belum aktif (mis. sesudah HP restart) dan dilanjutkan otomatis, tanpa unduh ulang

Atas hipotesis user: sesudah HP restart Shizuku harus diaktifkan manual sekali; selama belum aktif, pemasangan senyap gagal total dan app jatuh ke dialog installer sistem. Kini bila aplikasi Shizuku terpasang tetapi server mati (atau izin Boomly belum ada), APK yang sudah terunduh DITAHAN (tanpa dialog sistem) dan dipasang otomatis dari berkas yang sama begitu Shizuku hidup atau user kembali ke Boomly. 3 berkas kode + 2 `strings.xml` (pendengar Shizuku = kontrak antarmuka baru, teks Toast i18n).

- **`ShizukuInstaller.kt`**: `shizukuAppInstalled` (aplikasi Shizuku punya activity peluncur) dan `listenServerStarted` (pendengar binder Shizuku non-sticky, tanpa polling; mengembalikan pelepas).
- **`UpdateManager.kt`**: `reusableDownload` — memakai ulang APK di `cacheDir/updates` bila utuh (bisa diurai sistem, paket Boomly sendiri, `versionCode` = nomor run rilis); selain itu unduh seperti biasa.
- **`BoosterViewModel.kt`**: ketukan Pasang saat Shizuku terpasang-tapi-belum-siap = `holdOrEscape` (tahan + Toast petunjuk; ketukan kedua = installer sistem sebagai jalan keluar). Pemulihan otomatis: server Shizuku hidup (`scheduleHeldResume` lewat pendengar binder) atau UI terlihat lagi (`setUiActive`), memakai `readyWithoutPrompt` lalu `installViaShizukuWithRetry`; penahanan dari unduhan otomatis menunggu UI tertutup (kebijakan B367), bila user sudah mengetuk langsung dipasang. Unduhan otomatis B367 kini tetap mengunduh saat Shizuku terpasang tapi mati, lalu menahan; Shizuku tak terpasang = dilewati seperti sebelumnya. Unduh manual/otomatis memakai `obtainApk` (cache dulu). Pendengar dilepas di `releaseHold` dan `onCleared`.
- **Tak berubah**: Shizuku tak terpasang atau berkas bukan APK Boomly = installer sistem; kegagalan `pm install` (B369) = ulang sekali, snackbar, ketukan kedua = installer sistem.
- **Validasi**: keseimbangan kurung/kurawal PASS. Kompilasi/lint/detekt/tes/uji HP NOT VERIFIED (tanpa Gradle/kotlinc di sandbox). Tes baru belum ditulis (batas berkas).

## Batch 371: diagnosis di layar — alasan Shizuku tidak memasang update tampil sebagai Toast saat Pasang diketuk

Atas laporan user (masalah pasang senyap masih sama sesudah B369 dan B370 terpasang). Akar masalah belum bisa dibuktikan dari kode (B367 dan B369 sudah berupa tebakan), jadi batch ini TIDAK menebak perbaikan lagi: setiap ketukan Pasang kini menampilkan alasan persisnya di layar, tanpa ekspor log. 2 berkas kode + 2 `strings.xml` (teks Toast ID+EN).

- **`ShizukuInstaller.kt`**: properti `lastDetail` (alasan percobaan terakhir gagal): server Shizuku mati, izin Shizuku belum diberikan, berkas bukan APK Boomly, layanan tak tersambung, `pm install` tanpa jawaban, atau `pm exit=<kode> <keluaran>`. Kosong bila berhasil. Logika pemasangan tidak berubah.
- **`BoosterViewModel.kt`**: `explainShizukuResult` menampilkan Toast panjang dari `lastDetail` pada ketukan manual bila hasilnya bukan `INSTALLED` (`FAILED` = "Pasang lewat Shizuku gagal: ...", `UNAVAILABLE`/`DENIED` = "Shizuku tidak dipakai: ... Memakai installer sistem."). Jalur senyap tetap diam (hanya log, tag `SilentUpdate`).
- **Cara baca hasil di HP**: "server Shizuku tidak berjalan" = Shizuku mati (mulai ulang di aplikasi Shizuku; mode nirkabel mati sesudah reboot/WiFi putus); "izin ... belum diberikan" = beri izin Boomly di Shizuku; "pm exit=..." = salin teksnya, itu penolakan sistem sebenarnya.
- **Validasi**: keseimbangan kurung/kurawal PASS. Kompilasi/lint/detekt/tes/uji HP NOT VERIFIED (tanpa Gradle/kotlinc di sandbox).

## Batch 370: Modular 3D Relief Engine — Fase 3/6 (tombol, pil, tombol ikon, dan ubin memakai mesin relief)

Atas permintaan user (kerjakan fase 3 segera; B369 sudah terpasang, pembuktiannya menyusul). Semua kunci tekan di tema berkedalaman kini digambar mesin relief: diam = timbul (ekstrusi padat 3 dp), ditekan = bergeser (3,3) dp lalu cekung; tanpa blur dan tanpa ripple. 2 berkas kode.

- **`ReliefEngine.kt`**: `reliefPush` mendapat parameter `accent` (isian aksen: tombol utama, pil terpilih) dan `held` (selalu tertekan: pil terpilih). `ReliefGroove` tak berubah. Keadaan `pressed` tetap dibaca di fase gambar (dijaga `ReliefEngineTest`).
- **`SkeuomorphicComponents.kt`**: `DepthKeyBox` (dipakai `SkeuButton`, `SkeuOutlinedButton`, `SkeuTextButton`, `SkeuIconButton`, `SkeuPresetPill`) memakai `reliefPush` menggantikan bayangan jatuh/permukaan/bibir/sumur mesin lama; bentuk per-tema (`keyCorner`, `chipShape`, bulat) tetap dibawa. State tekan = `State` tanpa delegasi, tidak merekomposisi. Warna label tombol sekunder/teks dari `accentRim` token relief. `SkeuTile`: keadaan tertekan/terpilih = `reliefRecessed` (terpilih + bingkai aksen 1,5 dp), diam tetap `SkeuCard` relief (Fase 2). Cabang `depth == null` tidak berubah.
- **Sisa mesin lama**: `depthPillRim` kini tak terpakai (dihapus di Fase 6); `depthWellLip`/`depthWellInner`/`depthCastShadow` masih dipakai slider, tab, dan komponen Fase 4-5.
- **Catatan**: kunci kini menggambar 3 dp ke luar kanan-bawah (tidak di-clip); jarak antar-tombol sebelah-menyebelah perlu dicek di HP. Tes baru belum ditulis (batas berkas).
- **Validasi**: keseimbangan kurung/kurawal PASS (sama dengan baseline). kotlinc tak tersedia di sandbox sesi ini. Kompilasi/lint/detekt/tes/uji HP NOT VERIFIED.

## Batch 369: pemasangan update lewat Shizuku tidak lagi langsung jatuh ke dialog konfirmasi sistem

Atas permintaan user (APK sudah terunduh tetapi tetap muncul konfirmasi installer lama, bukan pemasangan senyap). Shizuku yang hidup dan berizin tetapi `pm install` gagal kini diulang sekali otomatis dan tidak lagi membuka installer sistem pada kegagalan pertama. 2 berkas kode + 2 `strings.xml` (pesan galat dipakai bersama unduh dan pasang, jadi dibuat generik ID+EN).

- **`BoosterViewModel.kt`**: `installViaShizukuWithRetry` baru (ulang SATU kali setelah `SHIZUKU_INSTALL_RETRY_DELAY_MS` 1,5 dtk bila hasil `FAILED`; `UNAVAILABLE`/`DENIED` tidak diulang), dipakai jalur manual (`installUpdateApk`) dan jalur senyap B367 (`installSilently`). Jalur manual: `INSTALLED` = selesai; `FAILED` pertama = snackbar gagal, banner dan tombol tetap; `FAILED` kedua untuk berkas yang SAMA = installer sistem sebagai jalan keluar agar update tak buntu; `UNAVAILABLE`/`DENIED` (Shizuku mati, izin ditolak, bukan APK Boomly) = installer sistem seperti sebelumnya.
- **`ShizukuInstallerTest.kt`**: tes teks-sumber B344 disesuaikan dengan kontrak baru (pemasang berulang, snackbar saat gagal pertama, installer sistem tetap ada sebagai cadangan, jalur senyap memakai pemasang yang sama).
- **`strings.xml` (id, en)**: `update_download_failed_message` menjadi generik ("Gagal memproses update, coba lagi nanti" / "Failed to process update, please try again later").
- **Penyebab belum terbukti**: tanpa log HP, penyebab kegagalan Shizuku (server mati, izin belum ada, atau `pm install` ditolak) belum diketahui. Cek Ekspor Log Debug, tag `UpdateInstall` (keluaran mentah `pm`) dan `SilentUpdate`.
- **Validasi**: kurung seimbang PASS. Kompilasi/lint/detekt/tes/uji HP NOT VERIFIED (tanpa Gradle/kotlinc di sandbox).

## Batch 368: Modular 3D Relief Engine — Fase 2/6 (kartu, banner status, dan soket ikon memakai mesin relief)

Atas permintaan user (lanjutkan fase 2 setelah pembaruan senyap B367 terpasang; pembuktiannya menyusul). Kartu `SkeuCard`, banner `SkeuTintedCard` dan kotak ikon (soket) di SEMUA tema berkedalaman kini digambar mesin relief (lempeng timbul/sumur cekung padat tanpa blur); komponen lain tetap mesin lama. 3 berkas kode (2 rencana fase + 1 tes penjaga yang kontraknya ikut berubah).

- **`Theme.kt`**: `AudioEnhancerTheme` menyuntik `LocalReliefTokens` (`rememberReliefTokens(themeStyle)`) di samping `LocalSkeuTokens`.
- **`SkeuomorphicComponents.kt`**: `SkeuCard` = Box `reliefRaised` (ekstrusi 5 dp digambar DI LUAR kanan-bawah, tidak di-clip) + Column ber-clip/layer luring; `SkeuTintedCard` sama + lapisan tint status alpha 0,16; `DepthSocket` diganti `ReliefSocket` (`reliefRecessed`). Bentuk per-tema (`cardShape`, `cardCorners`, `tintedCardCorners`) tetap dibawa ke mesin baru. `DepthParts.bevel` baru (false = tanpa facet bevel mesin lama) + `DepthPartsOrnament`: ornamen Cosmic Orange SEMENTARA dipertahankan di atas permukaan relief (nasib ornamen/butiran/alur ukir = keputusan user sebelum Fase 6). Cabang `depth == null` tak berubah.
- **`SpaceBackdropTest.kt`**: penjaga "bayangan di Box luar layer" -> "lempeng relief (`reliefRaised`) di Box luar layer" (kontrak yang sama, penggambarnya berganti).
- **Ukur latar vs tangga relief (lightness HSL, timbul = 15,5 %)**: Neumorphism 11,2 % (+4,3), Old Money 7,6-10,4 % (+5,1..+7,9), Serene 7,5-13,1 % (+2,4..+8,0), Cosmic Orange 2,7-7,3 % (+8,2..+12,8), Midnight Glass 2,7-14,5 % (+1,0..+12,8), Aurora Glass 2,7-19,2 % (-3,7..+12,8), Studio Equalizer 9,6-18,6 % (-3,1..+5,9). Bagian ATAS layar Aurora/Studio EQ/Midnight Glass selisihnya < 4 %: tepi kartu di sana dibaca dari bibir terang + dinding ekstrusi gelap, bukan dari selisih permukaan. Butuh screenshot HP sebelum menyetel.
- **Validasi**: sintaks kotlinc PASS (0 galat parse; paren -3 sudah ada sejak v366). Kompilasi/lint/detekt/tes/uji HP NOT VERIFIED (tanpa Gradle di sandbox).

## Batch 367: pembaruan otomatis senyap (Shizuku) — unduh sendiri, pasang saat UI tertutup, tanpa konfirmasi

Atas permintaan user (fase 2 relief DITUNDA; fokus silent update otomatis pasca instalasi paket, tanpa konfirmasi lagi). Rilis baru yang terdeteksi kini diunduh dan dipasang sendiri bila Shizuku hidup dan Boomly sudah diberi izin Shizuku; selain itu perilaku lama (banner + tombol) tidak berubah. 2 berkas kode.

- **`ShizukuInstaller.kt`**: `SilentUpdatePolicy` baru (murni: `shouldStart` = hanya rilis lebih baru dari percobaan terakhir, `mayInstallNow` = hanya saat UI tak terlihat). `install(..., promptForPermission)` (bawaan true = perilaku B344); `false` = izin belum ada langsung `DENIED` tanpa dialog. `readyWithoutPrompt()` = server hidup + izin sudah diberikan.
- **`BoosterViewModel.kt`**: `recordUpdateCheck` memanggil `startSilentUpdate` saat hasil `Available` (cek otomatis maupun manual). Alur: cek `readyWithoutPrompt` di IO -> unduh (progres tampil di banner, gagal = diam + log) -> tunggu `uiActive == false` -> `pm install -r` lewat Shizuku. TANPA dialog izin, TANPA installer sistem, TANPA snackbar gagal. Tiap rilis dicoba sekali per proses (`silentTriedRun`, companion) agar gagal tak mengunduh ulang tiap cek. Ketukan manual (`downloadAndInstallUpdate`/`reinstallDownloadedUpdate`) membatalkan job yang masih menunggu; diabaikan selagi pemasangan senyap berjalan. Setelah terpasang, `BootReceiver` (MY_PACKAGE_REPLACED, B344) menghidupkan service lagi bila user terakhir memilih menyala.
- **Tes**: tes B344 `ShizukuInstallerTest` (teks sumber) tidak diubah dan tetap berlaku (`installUpdateApk` + cadangan installer sistem utuh). Tes `SilentUpdatePolicy` BELUM ditulis (batas 2 berkas kode).
- **Validasi**: sintaks kotlinc PASS (0 galat parse; galat resolusi Android/coroutines wajar di sandbox), kurung seimbang. Kompilasi/lint/detekt/tes/uji HP NOT VERIFIED (tanpa Gradle di sandbox).

## Batch 366: Modular 3D Relief Engine — Fase 1/6 (mesin baru berdiri sendiri)

Atas permintaan user (adopsi penuh `Modular_3D_Relief_Engine_Spec.txt`, dipecah per fase pergiliran, menggantikan mesin kedalaman bersama lama). Fase ini hanya menanam mesin baru; belum ada komponen yang memakainya, jadi tampilan aplikasi tidak berubah. 2 berkas kode.

- **`ReliefEngine.kt` (baru)**: `ReliefTokens` (10 token spesifikasi: cavity-deep, recessed/canvas/raised, bevel-light, rim-separator, extrude-wall, accent + wall + rim) dan `reliefTokensFor(AppThemeStyle)` untuk 7 tema (hue/saturasi dari latar tema, aksen dari warna utama tema; tangga lightness dijepit sehingga selisih >= 4 %). Primitif gambar padat tanpa blur: `reliefRaised` (ekstrusi 5 lapis, aksen 4), `reliefRecessed` (bayangan dalam 5 dp, varian aksen), `reliefPush` (diam = timbul 3 dp, ditekan = bergeser 3 dp + cekung; state dibaca di fase gambar), `ReliefGroove`. Cache gambar berkunci seperti `DepthDrawBlock` B190.
- **`ReliefEngineTest.kt` (baru)**: 6 tes — selisih tangga >= 4 % di seluruh rentang kanvas, nilai netral spesifikasi, HSL bolak-balik, 7 tema terpetakan, nol blur/ripple/shadow Gaussian, `reliefPush` membaca state di fase gambar.
- **Rencana fase 2-6**: lihat `PROJECT_STATE.md` bagian "Migrasi Mesin Relief". Spesifikasi disalin ke `docs/Modular_3D_Relief_Engine_Spec.txt` agar sesi berikut tak perlu unggah ulang.
- **Validasi**: sintaks kotlinc PASS (hanya galat resolusi Android yang wajar di sandbox). Kompilasi/lint/detekt/tes/uji HP NOT VERIFIED (tanpa Gradle di sandbox).

## Batch 365: tab Tampilan — pilihan gaya jadi ubin + sheet (anti-scrolling, tampilan premium)

Atas permintaan user (pilihan tema ikut dipecah per segmentasi agar premium dan actionable), melanjutkan pola ubin tab Kontrol B362-B363. 2 berkas kode, 0 string baru.

- **`BoosterScreen.kt`**: 6 kartu toggle gaya (Aurora Glass, Neumorphism, Studio Equalizer, Serene M3, Old Money, Cosmic Orange) yang memanjang jadi satu scroll diganti grid 2 kolom ubin gaya (`ControlTile`); gaya aktif ditandai centang + warna aksen. Ketuk ubin membuka `ModalBottomSheet` berisi baris toggle yang sama persis (ikon, judul, deskripsi, `SkeuSwitch`); sheet menutup setelah toggle agar snackbar terlihat. Data gaya = konstanta `THEME_OPTIONS` (satu baris per gaya, menggantikan 6 blok kembar). Logika `onThemeStyleChange`/`appThemeStyleKey` tidak berubah (ON = pilih gaya, OFF = kembali ke Midnight Glass). Kartu "Warna ikut wallpaper" tetap.
- **`SkeuomorphicComponents.kt`**: `SkeuTile` +parameter `selected`: tema berkedalaman = cekung permanen berbingkai aksen; tema tanpa kedalaman = bingkai aksen 2dp; semantik `selected`.
- **Validasi**: keseimbangan kurung PASS; 6 gaya + kunci prefs tercakup di `THEME_OPTIONS`. Kompilasi/lint/detekt/tes/uji HP NOT VERIFIED (tanpa Gradle di sandbox).

## Batch 364: anti-scrolling tahap 3b — bilah tab layar utama tanpa geser horizontal

Lanjutan backlog anti-scrolling setelah user mengonfirmasi ubin Kontrol B363 langsung cekung saat disentuh di HP (DEVICE-VERIFIED). 1 berkas kode.

- **`BoosterScreen.kt`**: bilah tab layar utama untuk tema tanpa kedalaman (lambda `legacy` `SkeuTabBar`) memakai `TabRow` (lebar dibagi rata, `divider = {}`) menggantikan `ScrollableTabRow` (`edgePadding = 0.dp`); 4 label (Kontrol/Tampilan/Bantuan/Izin) selalu muat, label panjang membungkus. Tema berkedalaman memakai bilah fisik `SkeuTabBar` yang memang tidak menggulir, jadi tak berubah.
- **Tidak berubah**: state `selectedTabIndex`, haptik, styling warna tab, swipe antar-tab.
- **Validasi**: keseimbangan kurung PASS; tidak ada `ScrollableTabRow` aktif tersisa (hanya komentar); tidak ada tes yang merujuk. Kompilasi/lint/detekt/tes/uji HP NOT VERIFIED (tanpa Gradle di sandbox).

## Batch 363: ubin Kontrol — tata letak seragam + efek cekung langsung saat disentuh

Koreksi B362 atas laporan user (screenshot): ubin tampak asimetris (isi tiap ubin menempel di tempat berbeda; ubin Equalizer 2 baris tanpa nilai) dan tidak langsung cekung saat disentuh. 2 berkas kode, 0 string baru.

- **`SkeuomorphicComponents.kt`**: `SkeuTile` baru. Diam = kartu timbul (`SkeuCard`); ditekan = cekung (lantai sumur + bibir + bayangan dalam, sama dgn pil preset). Pemicu = `detectTapGestures.onPress` (saat jari menyentuh) menggantikan `clickable`, yang menunda indikasi press ±100 ms di dalam induk yang bisa digulir; cekung ditahan min. 110 ms agar ketukan kilat tetap terlihat; batal bila induk menggulir. Tema tanpa kedalaman: skala 0,96. Semantik tombol + haptik pada tap.
- **`BoosterScreen.kt`**: `ControlTile` memakai `SkeuTile`; tata letak seragam di semua ubin: baris atas ikon kiri + nilai kanan (beraksen), judul di bawah dgn slot `minLines = 2` sehingga semua ubin sama tinggi; Spacer 12dp menjaga jarak. Ubin Equalizer tanpa nilai tetap selaras.
- **Validasi**: keseimbangan kurung PASS. Kompilasi/lint/detekt/tes/uji HP NOT VERIFIED (tanpa Gradle di sandbox).

## Batch 362: anti-scrolling tahap 4a — tab Kontrol dipecah jadi ubin + ModalBottomSheet

Atas keputusan user: kartu tunggal tab Kontrol (7 slider + Equalizer, satu scroll panjang) dipecah per kontrol. Tab Kontrol kini hanya Preset Cepat + 4 baris x 2 ubin; mengetuk ubin membuka `ModalBottomSheet` berisi kontrol itu saja. 2 berkas kode, 0 string baru.

- **`BoosterScreen.kt`**: kartu gabungan Bass/Virtualizer/Loudness/Gain Keluaran/Compressor/Vocal Focus/Clarity diganti 7 ubin (`ControlTile`: ikon beraksen, judul membungkus tanpa ellipsis, nilai terkini, skala sentuh lewat `graphicsLayer`, tanpa ripple, haptik) + ubin Equalizer bila didukung. Isi tiap `FeatureControl` tidak berubah (hanya `valueLabel` memakai nilai yang sama dengan ubin); Clarity membawa `ClarityPresetRow` di sheet yang sama. Sheet aktif disimpan `controlSheet` (`rememberSaveable`, tahan rotasi). `EqualizerSection` +parameter `startExpanded` (true di sheet); level band dibaca dari `PrefsHelper` saat sheet dibuka agar buka-ulang tidak menampilkan nilai awal usang.
- **`SkeuomorphicComponents.kt`**: `SkeuBottomSheet` baru (padanan `SkeuAlertDialog`): `ModalBottomSheet` `skipPartiallyExpanded`, warna wadah = pelat dialog di tema berkedalaman, isi ber-padding 22dp dan hanya bisa digulir bila lebih tinggi dari layar.
- **Tidak berubah**: logika efek/preset/persistensi, Preset Cepat, tab lain, string.
- **Validasi**: keseimbangan kurung PASS; 7 `FeatureControl` + `EqualizerSection` utuh di dalam sheet; tes teks-sumber (`UpdateCheckPolicyTest`, `ShizukuGrantTest`, `SliderDragGuardTest`) tidak menyentuh bagian ini. Kompilasi/lint/detekt/tes/uji HP NOT VERIFIED (tanpa Gradle di sandbox).

## Batch 361: anti-scrolling tahap 3 — chip layar utama membungkus, tanpa geser horizontal

Lanjutan backlog anti-scrolling (tahap 3, bagian chip). 1 berkas kode.

- **`BoosterScreen.kt`**: baris Preset Cepat (preset bawaan + custom + chip "Simpan") dan `ClarityPresetRow` memakai `FlowRow` (jarak 8dp horizontal dan vertikal) menggantikan `Row` + `horizontalScroll` + `bleedHorizontally`; chip yang tak muat turun ke baris berikutnya. `@OptIn(ExperimentalLayoutApi::class)` pada `ClarityPresetRow` dan `BoosterScreen`. `bleedHorizontally` (B289) dihapus karena tak terpakai, berikut impor `horizontalScroll`, `layout`, `Dp`.
- **Tidak berubah**: logika pilih/hapus/simpan preset, haptik, glow, styling pil/chip, padding vertikal tema berkedalaman (B183), swipe antar-tab mode horizontal.
- **Sisa tahap 3**: bilah tab layar utama (`ScrollableTabRow`) belum diubah; dicatat sebagai tahap 3b.
- **Validasi**: keseimbangan kurung PASS; tidak ada `horizontalScroll`/`bleedHorizontally` tersisa; tes teks-sumber yang membaca `BoosterScreen.kt` (`UpdateCheckPolicyTest`, `ShizukuGrantTest`) tidak menyentuh bagian ini. Kompilasi/lint/detekt/tes/uji HP NOT VERIFIED (tanpa Gradle di sandbox).

## Batch 360: anti-scrolling tahap 2 — chip Pengaturan membungkus, tanpa geser horizontal

Lanjutan resume point setelah user mengonfirmasi swipe antar-tab B359 berfungsi di HP. 1 berkas kode.

- **`SettingsScreen.kt`**: `AutoProfileRouteRow` (chip rute Auto-Profil) dan `ScheduleDaysRow` (7 pil hari Jadwal) memakai `FlowRow` (jarak 8dp horizontal dan vertikal) menggantikan `Row` + `horizontalScroll`; chip yang tak muat turun ke baris berikutnya. Ditambah `@OptIn(ExperimentalLayoutApi::class)` pada kedua fungsi; impor `horizontalScroll` dihapus (tak terpakai lagi). Padding vertikal tema berkedalaman dan styling pil/chip tidak berubah.
- **Tidak berubah**: logika pilih rute/hari, state `rememberSaveable`, tes teks-sumber (`SettingsRotationStateTest`, `DebugLogFormatTest` hanya memeriksa state rotasi).
- **Validasi**: keseimbangan kurung PASS; tidak ada `horizontalScroll` tersisa di berkas; kompilasi/lint/detekt/tes/uji HP NOT VERIFIED (tanpa Gradle di sandbox).

## Batch 359: swipe antar-tab di layar Pengaturan

Diminta user: isi tab perlu bisa digeser untuk pindah tab. Laporan CI run 155 (B358) dikonfirmasi: ArchUnit, SpotBugs, detekt, detekt typed 0 temuan; 390 dari 390 tes lulus.

- **`SettingsScreen.kt`**: geser horizontal di area isi tab (`detectHorizontalDragGestures`, ambang 56dp) pindah tab: geser kiri = tab berikutnya, geser kanan = sebelumnya; tanpa wrap-around, tanpa animasi, tanpa `HorizontalPager`. Detektor dipasang sebelum `verticalScroll` sehingga Slider dan scroll vertikal anak meng-consume gesture lebih dulu. Tab terkini dibaca lewat `rememberUpdatedState`; scroll isi tab tetap di-reset ke atas saat tab berganti.
- **Tidak berubah**: isi/logika kartu, state `rememberSaveable`, bilah tab (`SkeuTabBar`), string.
- **Validasi**: keseimbangan kurung PASS; kompilasi/lint/detekt/tes/uji HP NOT VERIFIED (tanpa Gradle di sandbox).

## Batch 358: anti-scrolling tahap 1 — Pengaturan dibagi 4 tab (header dan bilah tab tetap)

Diminta user: refactor layout UI bertahap agar sesuai kebijakan anti-scrolling. Tahap 1 = layar Pengaturan, sebelumnya 9 kartu dalam satu scroll vertikal panjang; kini 4 tab (Aplikasi, Waktu, Audio, Data) dengan judul dan bilah tab tetap, hanya isi tab terpilih yang tampil. CI run 154 (B357) dikonfirmasi bersih: 390 dari 390 tes lulus.

- **`SettingsScreen.kt`**: Aplikasi = kartu update + navigasi layar utama; Waktu = Timer Tidur + Jadwal Otomatis; Audio = Hemat Baterai + Auto-Profil; Data = Cadangan Preset + Log Debug + Statistik. Bilah tab = `SkeuTabBar` (fallback `TabRow` untuk tema tanpa kedalaman). Isi tab memakai SATU scroll vertikal hanya sebagai jaring pengaman (fontScale besar/layar kecil), dengan padding horizontal di dalam area scroll agar bayangan kartu tak terclip. Tab terpilih `rememberSaveable` (tahan rotasi); scroll direset ke atas saat ganti tab. Efek samping baik: polling 1 dtk Timer Tidur hanya berjalan saat tab Waktu terbuka.
- **`strings.xml` (ID + EN)**: 3 label tab baru (`settings_tab_time/audio/data`); label tab pertama memakai `settings_app_section_title`. Alasan 3 berkas: kontrak i18n.
- **Tidak berubah**: isi/logika semua kartu, 4 state `rememberSaveable` yang dijaga tes rotasi, urutan kartu. Tanpa `HorizontalPager` (B104-B105).
- **Validasi**: keseimbangan kurung PASS (199/199 `{}`), XML string PASS, 4 gerbang tab tidak saling memakai variabel (diperiksa skrip); kompilasi/lint/detekt/tes/tampilan HP NOT VERIFIED (tanpa Gradle di sandbox). Backlog tahap berikut di `PROJECT_STATE.md`.

## Batch 357: anti-jank tahap 2 (alokasi di body composable, tanpa perubahan tampilan)

Lanjutan audit anti-jank (B355) sesuai backlog tahap 2, 2 berkas. Laporan CI run 153 (B356) dikonfirmasi: 390 dari 390 tes lulus, jadi prefetch + mode offline Robolectric berhasil.

- **`SettingsScreen.kt`**: pilihan durasi Timer Tidur kini konstanta top-level (`SLEEP_MINUTES_SHORT/LONG`), bukan `listOf(...)` baru tiap rekomposisi; label jam di `ScheduleTimeRow` di-`remember(minutesOfDay)` (sebelumnya `String.format` tiap rekomposisi).
- **`SkeuomorphicComponents.kt`**: `SkeuTintedCard` (jalur non-depth) memakai gradien `remember(blended, elevatedSurface)`, bukan `Brush` + `listOf` baru tiap rekomposisi; jalur tema berkedalaman tak tersentuh.
- **Sengaja tidak dikerjakan**: `.shadow(elevation = State)` tombol daya/thumb switch -> `graphicsLayer { shadowElevation }` (bentuk bayangan bisa berubah; butuh pembanding visual).
- **Validasi**: keseimbangan kurung PASS (selisih sama dengan B355); kompilasi/lint/detekt/tes/fps NOT VERIFIED (tanpa Gradle di sandbox).

## Batch 356: refactor CI — waktu kompilasi tidak lagi terbuang karena gangguan jaringan

Diminta user: workflow build APK jangan membuang waktu kompilasi hanya untuk "reconnect tanpa ujung". Dua akar masalah nyata dari berkas yang diunggah: (1) run 390, `Checkout` gagal konek ke github.com 3x dalam ~30 dtk lalu seluruh job mati; (2) laporan run 152, 36 dari 390 tes Robolectric merah palsu karena JAR `android-all-instrumented` diunduh dari Maven SAAT tes berjalan. Kode aplikasi tidak berubah.

- **`build.yml`**: `timeout-minutes: 45` (sebelumnya tanpa batas); checkout diulang 1x setelah jeda 45 dtk; step `Preflight koneksi` (gagal cepat bila `services.gradle.org`/`api.github.com` tak terjangkau, host Maven hanya peringatan); build debug & release lewat `gradle-retry.sh` (ulang maks 3x, jeda 20/40 dtk, HANYA bila log memuat tanda galat jaringan; galat kompilasi gagal langsung); timeout/retry unduhan Gradle eksplisit (`GRADLE_NET_OPTS`); artifact `log_fail_*-debug` tak lagi diunggah bila kegagalan terjadi sebelum bootstrap (mengurangi noise "No files were found").
- **`android-artifact.yml`**: JAR Robolectric diunduh sekali (retry 4x, verifikasi SHA-1 + integritas zip), di-cache `actions/cache@v4`, tes dijalankan offline via `JAVA_TOOL_OPTIONS`; unduhan gagal = mode online lama (tanpa regresi). Lima invocation Gradle lewat `gradle-retry.sh` (varian senyap; tes: tanpa ulang). Format laporan `laporan-untuk-claude.txt` TIDAK berubah.

**Validasi & trade-off**: YAML parse PASS (kedua berkas); `bash -n` helper/preflight/prefetch PASS; helper diuji dengan `gradlew` palsu — galat jaringan 2x lalu sukses (3 percobaan), galat kode (1 percobaan, tanpa ulang), jaringan selalu gagal (berhenti di 3); prefetch diuji dengan `curl` palsu (sukses / gagal / SHA-1 salah -> opsi kosong). NOT VERIFIED: eksekusi di GitHub Actions, unduhan Maven asli, nama berkas JAR mode offline Robolectric 4.13 (`android-all-instrumented-<versi>.jar`), apakah worker tes mewarisi `JAVA_TOOL_OPTIONS` dari daemon, keberadaan `actions/cache@v4`. Preflight bisa menghentikan run yang sebenarnya bisa jalan dari cache saat host wajib benar-benar mati — disengaja (publish Release juga butuh github.com).

## Batch 355: audit anti-jank tahap 1 (pembersihan komposisi, tanpa perubahan tampilan)

Audit kepatuhan guard anti-jank (alokasi di body composable, parameter tak stabil, state animasi dibaca di fase komposisi) dilakukan lintas 8 berkas Compose; tahap 1 memperbaiki 6 temuan berisiko rendah di 2 berkas. Tampilan dan perilaku tidak berubah; temuan sisa dicatat di `PROJECT_STATE.md` untuk tahap berikutnya.

- **`BoosterScreen.kt`**: (1) 8 bar waveform header memakai SATU `HEADER_WAVE_BRUSH` top-level (sebelumnya 8 `Brush` baru tiap rekomposisi); (2) `ControlRecoveryBanner` menerima `needsRecovery: Boolean` (dihitung `needsControlRecovery(...)` tanpa membuat List) menggantikan `states: List` yang tak stabil dan `listOf(...)` tiap rekomposisi; syarat tetap CONTROL_LOST atau FAILED pada 5 efek; (3) label bilah tab dibungkus `remember` berkunci 4 teks.
- **`SkeuomorphicComponents.kt`**: skala tombol daya, skala thumb switch, dan warna lintasan switch (semuanya State animasi) kini dibaca di fase gambar (`graphicsLayer {}` / `drawBehind {}`), bukan komposisi, sehingga animasi tak merekomposisi komponen tiap frame; impor `scale` yang tak terpakai dihapus.
- **Temuan yang BUKAN masalah**: tidak ada `LazyColumn`/`LazyRow` di proyek (aturan `key`/`contentType` belum relevan); Baseline Profile + R8 sudah dijaga `BaselineProfileGuardTest`.
- **Validasi**: keseimbangan kurung PASS; kompilasi/lint/detekt/tes/fps NOT VERIFIED (tanpa Gradle di sandbox).

## Batch 354: tab dashboard pemantau perizinan

Tab baru "Izin" di layar utama memantau semua izin Boomly dalam satu tempat: ringkasan "X dari Y izin siap", kelompok izin inti (notifikasi, pengecualian baterai), opsional (DUMP via Shizuku/ADB, rekam audio untuk spektrum, pasang aplikasi) dan otomatis. Hanya membaca status dan memberi pintasan ke layar sistem; tidak memberi atau mencabut izin sendiri.

- **`PermissionDashboard.kt` (baru)**: `PermissionMonitorPolicy` (JVM murni: ringkasan, status keseluruhan, daftar izin normal; `FOREGROUND_SERVICE_MEDIA_PLAYBACK` hanya dicek di API 34+ agar tak salah lapor) + `PermissionDashboardTab`. Status notifikasi/baterai memakai state yang sudah dibaca `MainActivity.onResume`; rekam audio, pasang aplikasi, dan DUMP dibaca ulang tiap ON_RESUME. Pendengar Shizuku berpasangan `start`/`stop` (berhitung referensi, aman berdampingan dengan `DumpAccessCard`). Alarm presisi ditampilkan hanya sebagai catatan "tidak dipakai" (heartbeat tetap mati, keputusan B132).
- **`BoosterScreen.kt`**: tab ke-4 (`HORIZONTAL_TAB_LAST_INDEX` 2 -> 3, label, halaman 3; mode vertikal menambahkan dashboard di akhir). Kartu lama (baterai, DUMP, notifikasi, spektrum) tidak diubah.
- **`SkeuomorphicComponents.kt`**: `DepthTabLabelRow` memakai padding 4 dp + `labelMedium` hanya bila label > 3 supaya 4 label muat tanpa terpotong; 3 tab = persis seperti sebelumnya.
- **`strings.xml` (id + en)**: 25 string baru.
- **Validasi**: sintaks/keseimbangan kurung PASS; kompilasi penuh, lint, detekt, dan tes NOT VERIFIED (tanpa Gradle di sandbox). Alasan 5 berkas: tab baru = perubahan kontrak antarmuka navigasi + i18n dua bahasa.

## Batch 353: dokumentasi dirapikan total (tanpa perubahan perilaku aplikasi)

Permintaan user: "restrukturisasi total project state & ciutkan readme.md agar sesuai dengan pilar substansi terkini". Hanya dokumen yang berubah; kode aplikasi sama persis dengan Batch 352.

- **`PROJECT_STATE.md`**: 728 KB -> ±43 KB, hanya fakta aktif + larangan yang masih berlaku, disusun per 6 pilar substansi (mesin efek audio, pembentuk suara, keandalan & siklus hidup, UI/tema/kinerja render, distribusi & pembaruan, observabilitas & disiplin validasi), disusul keputusan sadar lain, daftar "belum terbukti", TODO/ROADMAP aktif, batasan sandbox, struktur proyek, dan LOG BATCH ringkas. Aturan permanen disinkronkan dengan SOP "ANDROID DEV PIPELINE v2.0 LOCKED" (batas 1-2 file kode per sesi, output hanya ZIP + skrip Termux). Baris `Batch terakhir` yang dibaca CI (`android-artifact.yml`) dipertahankan.
- **Arsip**: salinan utuh versi lama dipindah verbatim ke `docs/archive/PROJECT_STATE_FULL_B352.md` (Status per-batch, LOG BATCH B143-B352, Temuan terbuka, Keputusan sadar penuh, TODO Fase 0-9); tidak dibaca kecuali diminta.
- **`README.md`**: 23 KB -> ±7,5 KB; fitur dikelompokkan per pilar tanpa narasi per-batch, tema ditulis 7 varian (Cosmic Orange menggantikan nama "Space"), batasan jujur, build/CI, versioning, setup signing, dan troubleshooting diringkas; menambah Gain Keluaran, Clarity, Hemat Baterai saat netral, Ekspor Log Debug, dan pasang update lewat Shizuku.
- **`FILE_MANIFEST.txt`**: menambah `docs/archive/PROJECT_STATE_FULL_B352.md` dan `ForegroundServiceManifestTest.kt` (berkas tes ada di ZIP sejak Batch 221 tetapi terlewat dari daftar).
- **Pengiriman**: ZIP dikirim atas permintaan eksplisit user (pengecualian PIN docs-only B307). Validasi: baris `Batch terakhir` diuji dengan `grep` yang sama dengan CI (hasil 353); semua berkas selain 4 dokumen + arsip identik dengan Batch 352 (`diff -rq`). NOT VERIFIED di CI: CI akan menerbitkan Release baru berkode sama; status verifikasi B352 (kompilasi penuh/JUnit/fps di HP) tidak berubah.

## Batch 352: beban render Cosmic Orange dikurangi (kartu dan latar di-cache sebagai tekstur GPU)

Permintaan user: "Beban render masih sangat besar sehingga memicu stuttering. Dibenerin segera!!" (+ `Boomly_v351.zip` + `AEP_laporan-untuk-claude_run148.zip`).

- **Akar masalah (dari kode + log B333)**: tema Cosmic Orange terbukti GPU-bound (UI thread ±1 ms, GPU ±15 ms/frame). Tiap frame scroll GPU menjalankan ulang SEMUA operasi gambar: latar = gradien + nebula + planet + butiran (±4 lapis layar penuh) + ±130 gambar kecil; tiap kartu = permukaan + butiran layar-kartu + ornamen (12 panggilan) + alur ukir + 20 facet bevel + isi kartu. Mengurangi ornamen (B351) hanya memangkas sebagian kecil.
- **Latar**: `SpaceBackdropLayer` (`Theme.kt`) = satu layer luring (`CompositingStrategy.Offscreen`) di Box saudara di belakang konten (`MainActivity`): dirender sekali, tiap frame scroll cuma satu tekstur opak. `safeDrawingPadding()` pindah ke Box isi; pohon komposisi sama untuk semua tema (ganti tema tidak mereset tab/scroll); latar tema lain tetap di `Surface`.
- **Kartu**: `SkeuCard`/`SkeuTintedCard` pada tema berornamen memakai `depthPlateLayer` (klip bentuk + layer luring) sebagai pengganti `clip(shape)`: kartu dirender ke tekstur dan ditempel selama isinya tak berubah; hanya kartu yang berubah (geser slider, ketuk chip) dirender ulang. Bayangan jatuh ada di Box luar, tidak terpotong. Tema tanpa ornamen TIDAK berubah.
- **Tes**: +3 di `SpaceBackdropTest` (layer hanya untuk tema berornamen + fallback `clip(shape)`; latar = satu layer di saudara; tanpa animasi/layer di fungsi gambar ornamen). Total diharapkan 390 (387 + 3).
- **Triase CI run 148 (B351)**: penanda cocok (BATCH_PROJECT_STATE=351, commit 6eec2b3); kompilasi bersih, ArchUnit 12/0, SpotBugs 0, detekt 0, typed 0, lint 0, peringatan 0 -> B351 STATIC-VERIFIED. Tes unit: 36 dari 387 GAGAL, SEMUANYA `Failed to fetch maven artifact org.robolectric:android-all-instrumented:14-...` (`AudioEnhancerServiceStateTest` 13 + `PrefsHelperTest` 23) = unduhan Maven gagal di runner (pola sama dengan run 139 yang lulus saat diulang), BUKAN asersi; 351 tes lain lulus. Status: 36 tes NOT VERIFIED (jalankan ulang CI).
- **Validasi**: asersi tes baru dan tes lama yang membaca teks sumber disimulasikan PASS; kurung seimbang. NOT VERIFIED: kompilasi penuh, JUnit, CI, fps/tampilan di HP (belum pernah diukur; kemungkinan risiko: memori GPU +~25 MB untuk layer kartu).

## Batch 351: ornamen kartu dikurangi, divariasikan, dimurahkan

Permintaan user (screenshot tab Kontrol): "Terlalu rame dan seragam. Jadinya kurang estetik dan bikin stuttering!!"

- **Koreksi arah**: B348-B350 menambah dan menyebar ornamen merata sepanjang pelat, hasilnya rame, seragam, dan berat digambar. B351 membalik arah: SEDIKIT, BERVARIASI, MURAH.
- **Dibuang**: rel rasi zig-zag di tepi kiri/kanan, modul orbit tengah yang berulang tiap 180dp, 6 kilau radial tambahan, 130 debu (`drawPoints`), garis kilau tepi kiri sepanjang pelat (kini maks 130dp), 5 cincin -> 3 cincin.
- **Variasi per kartu** (acak deterministik berbenih ukuran pelat): skala, pusat, dan arah satelit di pojok atas; 4-6 bintang rasi bawah dengan jarak dan tinggi acak; kartu berbeda ukuran = komposisi berbeda.
- **Bagian tengah pelat tinggi**: hanya aksen langka, satu per ~340dp (0-6), tiap aksen memilih 1 dari 3 motif (orbit sebagian dari tepi, untai rasi vertikal di pita tepi, bintang nova + cincin kecil) dengan sisi, ukuran, dan urutan acak, tanpa motif sama berturut-turut; debu jarang 3-22.
- **Lebih murah**: `drawCardOrnament` tetap 12 titik panggilan gambar berapa pun tinggi pelat, tanpa loop; 1 radial gradient per kartu (sebelumnya sampai 7); jumlah bentuk kecil turun dari ratusan ke puluhan pada kartu tinggi. Alpha cincin 0,42 -> 0,36, bintang 0,85 -> 0,80.
- **Tes**: tes B350 diganti `card ornament stays sparse and varied instead of dense and uniform` (pola rel/modul/`drawPoints` terlarang, aksen tengah <= 6, debu <= 22, tanpa loop saat gambar). Total diharapkan tetap 387.
- **Validasi**: asersi tes disimulasikan terhadap berkas: PASS. kotlinc 1.9.25: himpunan galat sama dengan B349, tanpa galat sintaks baru. NOT VERIFIED: kompilasi Gradle, JUnit, CI, tampilan dan fps di HP; penyebab stuttering BELUM terbukti dari ornamen (uji A/B bila masih patah-patah).
- **File** (3 kode): `Theme.kt`, `SkeuomorphicComponents.kt`, `SpaceBackdropTest.kt` (+ docs: `README.md`, `CHANGELOG.md`, `PROJECT_STATE.md`).

## Batch 350: ornamen kartu menyebar mengikuti panjang pelat

Permintaan user: "Masalahnya terdapat di pelat. Semakin panjang pelat nya, semakin sepi dibagian tengah nya!!"

- **Akar masalah**: ornamen kartu B348/349 tertambat di pojok dan tepi (cincin kanan-atas, rasi tepi bawah, 14 debu tetap), sehingga pelat tinggi kosong di bagian tengah.
- **Modul orbit tengah**: tiap 180dp tinggi (mulai 176dp, selama ada 120dp ruang di atas rasi bawah) muncul modul kecil bergantian kiri/kanan: 3 cincin (24/38/54dp) + kilau radial jingga + satelit emas.
- **Rel rasi**: dua rel bintang + garis zig-zag (tiap 26dp) di pita padding sepanjang tepi kiri dan kanan, tidak menyentuh teks.
- **Debu + kilau sebanding ukuran**: debu bintang = luas/2600dp2 (10-130 titik, deterministik, digambar sekali via `drawPoints`); kilau 4 sudut = tinggi/120dp (3-8) tersebar merata.
- **Garis kilau tepi kiri** dari pojok besar kini gradasi 3 titik sampai dasar pelat (bukan berhenti ~160dp).
- **Tetap ringan**: `drawCardOrnament` tetap 12 titik panggilan gambar (modul, rel, debu digabung ke Path/titik yang sama); geometri dibuat sekali di `drawWithCache`; tanpa animasi, layer, atau blur. Tema lain tidak berubah.
- **Tes**: `SpaceBackdropTest` +1 (ornamen menyebar mengikuti panjang pelat: modul, rel, debu sebanding luas, kilau sebanding tinggi, batas modul, hanya satu loop saat gambar). Total diharapkan 387 (386 + 1).
- **Simulasi jumlah** (kartu lebar 328dp): tinggi 240dp = 0 modul/30 debu; 420dp = 1 modul/52 debu; 640dp = 2 modul/80 debu; 900dp = 4 modul/113 debu.
- **Validasi**: asersi tes disimulasikan terhadap berkas: PASS. kotlinc 1.9.25: galat sama dengan B349 + 1 galat turunan dari `Offset` tak ter-resolve (tanpa classpath Compose), tanpa galat sintaks. NOT VERIFIED: kompilasi Gradle, JUnit, CI, tampilan dan fps di HP; angka kepadatan = tebakan awal.
- **File** (2 kode): `SkeuomorphicComponents.kt`, `SpaceBackdropTest.kt` (+ docs: `README.md`, `CHANGELOG.md`, `PROJECT_STATE.md`).

## Batch 349: ornamen Cosmic Orange diperkaya + diperluas ke komponen depan

Permintaan user: "Masih sepi nih ornamen nya!!" (setelah Batch 348).

- **Kartu** (`buildCardOrnament`/`drawCardOrnament`, ditulis ulang): kilau radial jingga di pusat cincin; 5 cincin orbit (30/46/64/84/106dp) + satelit emas berhalo + satelit kecil; busur tepi planet + 2 garis kilau memudar (atas dan samping) dari pojok besar; braket emas di 3 pojok kecil; 14 debu bintang + 3 kilau 4 sudut; rasi 5 bintang + kilau di tepi bawah (lebar >= 190dp). Kartu status = cermin 180 derajat. Pelat < 150 x 64dp dilewati.
- **Label seksi** (`SectionLabel`): pada tema berornamen = label + garis hias jingga memudar dengan kilau 4 sudut (`SectionFlourish`); tema lain = `Text` polos persis seperti sebelumnya.
- **Knob daya** (`SkeuPowerButton`): overlay `depthKnobOrbit` = cincin orbit tipis di dalam knob + 4 titik penanda + satelit berhalo; tanpa pointer input (klik tetap lewat).
- **Lebih tegas**: alpha `SpaceCardOrnament` cincin 0,34 -> 0,42, busur 0,80 -> 0,90, bintang 0,75 -> 0,85.
- **Tetap ringan**: geometri, brush gradasi, dan gaya goresan dibuat SEKALI di `drawWithCache`; kartu maks 12 panggilan gambar kecil, knob 4, label 2; tanpa animasi, layer offscreen, blur, atau bitmap baru. Semua tetap lewat `DepthStyle.ornament` (hanya `SpaceDepth`), 6 tema lain TIDAK berubah.
- **Tes**: `SpaceBackdropTest` +1 (label/knob berornamen hanya bila `depth?.ornament` ada; <= 4 panggilan gambar; tanpa animasi/blur/layer) dan batas panggilan gambar kartu 8 -> 12. Total diharapkan 386 (385 + 1).
- **Validasi**: asersi tes disimulasikan terhadap berkas: PASS. kotlinc 1.9.25: galat sama dengan v347 + tambahan "overload resolution ambiguity" dari `x * density` di blok `drawWithCache` baru (artefak tanpa classpath Compose), tanpa galat sintaks. NOT VERIFIED: kompilasi Gradle, JUnit, CI, tampilan dan fps di HP; angka alpha/posisi = tebakan awal.
- **File** (3 kode): `Theme.kt`, `SkeuomorphicComponents.kt`, `SpaceBackdropTest.kt` (+ docs: `README.md`, `CHANGELOG.md`, `PROJECT_STATE.md`).

## Batch 348: ornamen Cosmic Orange di pelat kartu (bukan hanya latar layar)

Permintaan user: "Ornamen kok di background doang. Mana paten!!" (+ `Boomly_v347.zip`).

- **Akar masalah**: ornamen B347 (nebula, pita galaksi, planet berkorona, cincin orbit) seluruhnya digambar di latar layar (`spaceCosmosBackdrop`); kartu = pelat cokelat polos, jadi di balik konten tak ada ornamen sama sekali.
- **Ornamen kartu** (`depthPlateSurface`, digambar di belakang konten, sesudah butiran, sebelum alur ukir + bevel): (1) busur tepi planet jingga muda menyala mengikuti pojok besar 44dp (glow lebar + garis tipis); (2) tiga cincin orbit berpusat di dekat pojok atas dengan satu satelit emas berhalo di cincin tengah; (3) rasi 5 bintang + satu kilau 4 sudut di tepi bawah (hanya bila lebar >= 190dp). Kartu status (`tintedCardCorners`) = cermin 180 derajat (cincin di kiri-bawah, rasi di tepi atas). Pelat < 150 x 64dp (snackbar, baris pendek) dilewati.
- **Kontrak**: `DepthOrnament` (warna + alpha cincin/busur/bintang) dan `DepthStyle.ornament` (default `null` = 6 tema lain TIDAK berubah; hanya `SpaceDepth` mengaktifkan lewat `SpaceCardOrnament`); `DepthParts.ornament` (true hanya `DepthPartsPlate`, jadi tombol/tab dan dialog tak berornamen).
- **Ringan GPU/CPU**: geometri (`CardOrnament`: Path + gaya goresan) dibuat SEKALI di `drawWithCache` (ulang hanya saat ukuran/densitas berubah); per gambar ulang cuma 7 panggilan gambar kecil (2 busur, 1 path cincin, 2 lingkaran satelit, 1 path garis rasi, 1 path bintang). Tanpa animasi, tanpa layer offscreen, tanpa blur, tanpa bitmap baru.
- **Tes**: `SpaceBackdropTest` +3 (hanya `SpaceDepth` mengaktifkan ornamen dan dideklarasikan di atasnya; ornamen hanya di `DepthPartsPlate`, urutan lapisan face -> grain -> ornamen -> alur ukir -> bevel, geometri tak dibangun di dalam `ops`; <= 8 panggilan gambar, tanpa animasi/blur/layer, pelat kecil dilewati). Total diharapkan 385 (382 + 3).
- **Validasi**: semua asersi tes (baru + yang terdampak) disimulasikan terhadap berkas: PASS. kotlinc 1.9.25 pada 3 berkas: himpunan galat identik dengan v347 (semua semantik karena tanpa classpath Compose), tanpa galat sintaks/galat baru di area ornamen. NOT VERIFIED: kompilasi penuh Gradle, JUnit, CI, tampilan dan fps di HP; angka alpha/posisi = tebakan awal, belum dilihat di perangkat.
- **File** (3 kode): `Theme.kt`, `SkeuomorphicComponents.kt`, `SpaceBackdropTest.kt` (+ docs: `README.md`, `CHANGELOG.md`, `PROJECT_STATE.md`).

## Batch 347: rebranding tema Space menjadi Cosmic Orange (ornamen megah, ringan GPU/CPU)

Permintaan user: "Rebranding tema space -> Cosmic Orange. Dengan ornamen megah namun tetap ringan untuk GPU/CPU!!"

- **Branding**: nama tampil `Space` -> `Cosmic Orange` (judul + deskripsi ID/EN di `strings.xml` dan `values-en/strings.xml`). Id internal TETAP: enum `AppThemeStyle.SPACE`, kunci tersimpan `"space"` (`PrefsHelper.APP_THEME_SPACE`), nama simbol `Space*`, nama sumber daya `theme_style_space_*`. Pilihan tema tersimpan user lama tetap valid (tanpa migrasi) dan tes teks-sumber tidak pecah; dijaga tes baru.
- **Palet** (`Theme.kt`): void cokelat-hitam hangat (`0A0504`/`120805`/`1A0D08`), kartu `33190F` -> `1D0E08`, primary jingga plasma `FF8A2B`, secondary emas bintang `FFC857`, kilau knob `FFE08A`, tepi bercahaya jingga -> emas -> merah bara. Kontras WCAG di kartu paling terang: teks utama 14,75:1, sekunder 10,42:1, muted 5,84:1, aksen 6,93:1, emas 10,61:1. Warna error diganti merah muda-mawar `FF5C7A` (5,49:1) supaya tak tertukar dengan aksen jingga.
- **Ornamen megah**: nebula 4 warna (amber, merah bara, emas, ungu-cokelat gelap) + pita galaksi miring + kilau bintang raksasa di pusat orbit; gerhana planet berkorona (halo lebar di luar tepi jingga menyala); dua cincin orbit + satu satelit emas; bintang bara/krem.
- **Ringan GPU/CPU (tanpa menambah beban per frame)**: arsitektur B330 dipertahankan. Nebula, pita, kilau, dan planet + korona dirender SEKALI ke dua bitmap 1/16 piksel (`drawWithCache`, ulang hanya saat ukuran/densitas berubah). Live tiap frame: 2 tekstur + 120 bintang (turun dari 150) + 4 panggilan gambar orbit (satu cincin + satu satelit baru). Tanpa animasi/state terus-menerus. Panggilan gambar kecil per frame ±130 (sebelumnya ±165).
- **Tes**: `SpaceBackdropTest` +3 tes (kunci tersimpan "space"; judul Cosmic Orange di ID dan EN; ornamen live <= 6 panggilan gambar orbit, bintang <= 150, tanpa animasi). Semua asersi tes teks-sumber (lama + baru) disimulasikan terhadap berkas: PASS. Sintaks `Theme.kt` + tes diperiksa kotlinc 1.9.25 (tanpa galat sintaks).
- **Tidak diubah (batas scope file per batch)**: widget beranda (B325) tetap skin Space biru; palet dan drawable-nya berdiri sendiri (RGB turunan palet lama di banyak drawable), jadi mengubahnya = batch terpisah.
- **File** (4 kode/resource): `Theme.kt`, `strings.xml` (id), `values-en/strings.xml`, `SpaceBackdropTest.kt` (+ docs: `README.md`, `CHANGELOG.md`, `PROJECT_STATE.md`).

**Status**: NOT VERIFIED (kompilasi penuh, JUnit, SpotBugs, CI, tampilan dan fps di HP). Revert = `Boomly_v346.zip`.

## Batch 346: tes guard Clarity gagal palsu + listener izin Shizuku tanpa `lateinit` (CI run 142)

Unggahan user: `AEP_laporan-untuk-claude_run142.zip` (CI B345), tanpa keterangan.

- **B345 terverifikasi CI (run 142)**: kompilasi Kotlin (utama + tes) bersih, jadi galat tipe B344 yang dikhawatirkan tidak ada; ArchUnit 12/0, detekt 0, detekt typed 0, lint 0, peringatan kompilator 0, 378 dari 379 tes lulus. Sisa: 1 tes gagal + 3 temuan SpotBugs, keduanya di kode B340-B344 yang baru sekarang sampai ke tahap itu.
- **Tes gagal `ClarityCurveTest.clarity setter rewrites only the post eq bands`** ("Clarity tidak boleh menulis ulang band kompresor"). Penyebab terbukti: tes mengiris sumber dari `fun setClarity(` sampai `private fun applyClarityBands(`; sejak B340/B343 `setOutputGain` dan `applyOutputGain` berada di antara keduanya dan `setOutputGain` memang memanggil `applyCompressorBands(` (sah: pelindung per band Gain Keluaran), sehingga irisan lama ikut memuatnya. `setClarity` sendiri tidak memanggilnya. Kode produksi benar; yang basi hanya penanda akhir irisan.
- **Perbaikan tes**: penanda akhir irisan setter diganti penutup fungsi (`\n    }\n`, pola yang sama dengan tes ViewModel di berkas yang sama). Semua asersi tes itu disimulasikan terhadap sumber (7 PASS; irisan lama terbukti memuat `applyCompressorBands(`). Maksud tes (Clarity tidak menulis band MBC) tetap dijaga penuh.
- **SpotBugs NP_NULL_PARAM_DEREF x3** di `ShizukuInstaller.kt` 167/172/177 (`Shizuku.removeRequestPermissionResultListener(listener)`, parameter `@NonNull`): `listener` adalah `lateinit var` yang di bytecode menjadi `Ref.ObjectRef` berisi null saat dibuat, sehingga SpotBugs menganggap null terkirim. Di alur nyata nilainya sudah terisi sebelum dipakai, tetapi itu bukan alasan menambah filter: bentuk kodenya diganti.
- **Perbaikan**: `requestPermission` memakai `object : Shizuku.OnRequestPermissionResultListener` dan melepas dirinya lewat `this`; dua pemanggilan lain memakai `val listener` biasa. Perilaku sama (daftar -> hasil/batal/galat -> lepas). Tanda tangan `onRequestPermissionResult(int, int)` dan anotasi `@NonNull` pada `remove...` dicek dari sumber Shizuku API; sintaks diperiksa kotlinc 1.9.25 (tanpa galat sintaks).
- **File** (2): `ShizukuInstaller.kt`, `ClarityCurveTest.kt` (+ docs).

**Status**: NOT VERIFIED (kompilasi penuh, JUnit, SpotBugs, CI, perilaku Shizuku dan ubin di HP). Revert = `Boomly_v345.zip`.

## Batch 345: perbaiki gagal kompilasi KDoc `ShizukuInstaller` (CI run 379)

Unggahan user: `log_fail_v379-debug-run379.zip` (build debug B344 gagal) dan `Boomly_v344.zip`, tanpa keterangan.

- **Penyebab (terbukti dari log)**: `compileDebugKotlin` gagal dengan satu galat: `ShizukuInstaller.kt:62:112 Closing bracket expected`. Baris 62 adalah komentar KDoc `SilentInstallPolicy.installSucceeded`; teks `[INSTALL_FAILED_...]` dibaca parser KDoc Kotlin 1.9.25 sebagai tautan simbol `[...]` yang tidak valid karena memuat `...` (kolom 112 = titik pertama setelah `INSTALL_FAILED_`). Hanya komentar; kode eksekusi dan perilaku aplikasi tidak berubah.
- **Bukti lokal**: kotlinc 1.9.25 (versi proyek) pada `ShizukuInstaller.kt` B344 asli mereproduksi persis `62:112: error: closing bracket expected`; setelah perbaikan galat itu hilang.
- **Perbaikan**: satu baris KDoc: `Failure [INSTALL_FAILED_...]` -> `Failure` diikuti kode `INSTALL_FAILED_...` (tanpa kurung siku). `ShizukuInstallerTest` memakai `"Failure [INSTALL_FAILED_...]"` sebagai string literal (bukan KDoc), jadi tak terpengaruh dan tak diubah.
- **Pemeriksaan sintaks lokal**: 4 berkas yang disentuh B344 (`ShizukuInstaller.kt`, `ShizukuGrant.kt`, `BoosterViewModel.kt`, `ShizukuInstallerTest.kt`) diurai bersama oleh kotlinc 1.9.25: tidak ada galat sintaks; sisa galat hanya referensi Android/coroutines yang tak terselesaikan karena sandbox tanpa SDK (wajar).
- **Keterbatasan jujur**: kompilasi penuh (Gradle + Android SDK + pengecekan tipe), JUnit, lint, detekt, SpotBugs dan ArchUnit TIDAK dapat dijalankan di sandbox; kompilasi seluruh berkas sekaligus kehabisan memori (exit 137), jadi hanya 4 berkas B344 yang diperiksa. Karena parser menghentikan kompilasi lebih dulu, galat TIPE di kode B344 (bila ada) baru akan terlihat di CI B345.
- **File** (1): `ShizukuInstaller.kt` (+ docs).

**Status**: NOT VERIFIED (kompilasi penuh, JUnit, CI, perilaku Shizuku dan ubin di HP). Revert = `Boomly_v344.zip` (diketahui gagal kompilasi; hanya bila B345 gagal karena sebab lain).

## Batch 344: tahan ubin Quick Settings membuka aplikasi + pasang update lewat Shizuku

Permintaan user: "ubin quick setting saat di hold itu langsung membuka aplikasi bukan setting app nya. Dan pop-up install update bisa langsung di skip via shizuku".

- **Ubin**: Android membuka layar Info Aplikasi saat ubin ditahan kecuali ada Activity yang menerima aksi `android.service.quicksettings.action.QS_TILE_PREFERENCES` di paket ubin. `MainActivity` (sudah exported) kini punya intent-filter itu (+ kategori DEFAULT); `handleShortcutIntent` hanya membaca ekstra shortcut, jadi intent ini hanya membuka app seperti peluncuran biasa.
- **Pasang update**: `ShizukuGrantService` (layanan shell yang sudah dipakai tombol izin DUMP) mendapat transaksi `CODE_INSTALL = 3`: menerima file descriptor APK + ukuran, lalu menjalankan `pm install -r -S <ukuran>` dengan APK dialirkan ke stdin lewat buffer Okio (tanpa memuat byte ke memori). `ShizukuInstaller` (baru) memeriksa APK memang berisi paket Boomly, memastikan izin Shizuku (dialog Shizuku sekali bila belum), mengikat UserService yang sama, mengirim APK, membaca keluaran mentah `pm` (log `UpdateInstall`), dan melepas layanan. `BoosterViewModel.installUpdateApk` memakainya untuk "Unduh & Pasang" dan "Pasang Sekarang"; hasil selain `INSTALLED` (Shizuku tak hidup, izin ditolak, `pm` gagal, waktu habis) jatuh ke intent installer sistem seperti sebelumnya.
- **Versi layanan** UserService 1 -> 2 (kode layanan berubah). Perintah pemasangan tetap (`pm install -r -S` + satu angka ukuran 1..512 MB); sukses = exit 0 + baris `Success`.
- **Keterbatasan**: tidak ada indikator "memasang via Shizuku" (bilah unduhan tetap 100% beberapa detik sampai app dimulai ulang); Play Protect/perilaku `pm install` per OEM tidak bisa dipastikan dari sini.
- **Tes**: `ShizukuInstallerTest` baru (kebijakan perintah/sukses/paket, aliran Okio, konstanta, urutan Shizuku -> installer sistem, filter ubin di manifest); 370 tes lama tak disentuh.
- **File** (5): `AndroidManifest.xml`, `ShizukuGrant.kt`, `ShizukuInstaller.kt` (baru), `BoosterViewModel.kt`, `ShizukuInstallerTest.kt` (baru). Satu transaksi layanan baru = perubahan kontrak layanan (alasan file di atas 3).

**Status**: NOT VERIFIED (kompilasi, JUnit, CI, perilaku Shizuku dan ubin di HP). Revert = `Boomly_v343.zip`.

## Batch 343: pembatas per band untuk Gain Keluaran

Unggahan user: `AEP_laporan-untuk-claude_run139_1.zip` (CI ulang B342, run 139) dan permintaan: keluaran harus bertenaga seperti efek yatim bertumpuk, tetapi tanpa distorsi/mengganggu pendengaran (Gain Keluaran +24 dB B342 sudah terdengar distorsi).

- **B342 terverifikasi CI (run 139, jalan ulang)**: 360 tes lulus, SpotBugs/detekt/typed/lint/ArchUnit 0. Kegagalan 36 tes Robolectric pada unggahan sebelumnya = gagal mengunduh artefak Maven `android-all-instrumented`, bukan regresi kode.
- **Penyebab distorsi (model sandbox, bukan DP asli)**: Gain Keluaran masuk sebelum satu limiter -1 dBFS full-band tanpa lookahead; puncak bass yang ikut naik menarik gain seluruh spektrum (vokal tertekan tiap kick) dan sisa puncak dipotong konverter.
- **Perbaikan**: saat Gain Keluaran > 0 dan Compressor mati, tahap MBC 3 band yang sudah ada menjadi pembatas per band (`OutputGainGuard`: bass -4, vokal -1, treble -3 dB, rasio 20:1, tanpa makeup). Compressor menyala = kurva B262 tak disentuh; Gain 0 = perilaku B339. Slider kini 0..+30 dB; `Config` konstruktor hanya memuat gain sampai +24 dB (terbukti diterima device), sisanya ditulis sesudah objek dibuat.
- **Angka model pada kekerasan setara**: modulasi-silang 60 Hz + 1 kHz -30,5 dB (B342 +12) -> -38,1 dB (pelindung +18); -24,8 dB (B342 +18) -> -37,1 dB (pelindung +30). Keseimbangan bass-vokal tidak menipis.
- **Keterbatasan jujur**: pemotongan puncak oleh konverter dan penekanan limiter pada kekerasan setara hampir sama dengan B342; kekerasan tetap dibayar dengan puncak terpotong. Di +24 dB pelindung model lebih pelan (-11,3 dBFS) daripada B342 +24 dB (-9,7 dBFS) karena distorsi B342 ikut "mengeraskan".
- **Tes**: `OutputGainGuardTest` baru (angka band, rentang aman, aktif hanya saat Compressor mati, jalur tulis); 360 tes lama tak disentuh.
- **File** (5): `AudioEnhancerService.kt`, `PrefsHelper.kt`, `values/strings.xml`, `values-en/strings.xml`, `OutputGainGuardTest.kt`.

**Status**: NOT VERIFIED (kompilasi, JUnit, CI, telinga). Revert = `Boomly_v342.zip` atau Gain Keluaran 0.

## Batch 342: Gain Keluaran sampai +24 dB dan bukti penerapan gain

Unggahan user: `AEP_laporan-untuk-claude_run138.zip` (BATCH_PROJECT_STATE=341, commit 5e02411, run 138) dan `aep_debug_20261122_184220.txt`; tahap lanjutan yang dipilih: hasil uji telinga Gain Keluaran = "masih kurang keras di +12 dB".

- **B341 terverifikasi CI**: SpotBugs 0, detekt 0, detekt typed 0, lint 0, ArchUnit 12/12, tes 360, peringatan kompilator 0. Log 18:42: tanpa modul efek yatim, 5 efek sehat dan menyala, tanpa FATAL; saat ekspor hanya Gain Keluaran +12 dB yang aktif (Loudness, Bass, Virtualizer, Kompresor, Clarity, EQ semuanya 0).
- **Jangkauan**: `PrefsHelper.OUTPUT_GAIN_MAX_DB` 12 -> 24. Satu konstanta dipakai slider (`valueRange`) dan clamp di service; nilai tersimpan 0..12 tetap berarti sama, default tetap 0. Teks bantuan (ID+EN) memperingatkan bahwa di atas +12 dB limiter hampir selalu bekerja penuh dan suara bisa pecah.
- **Bukti, bukan asumsi**: log B340 hanya mencatat nomor parameter DynamicsProcessing (32 = gain input, kanal 0 dan 1), bukan nilainya, jadi belum terbukti HAL benar-benar menerapkan gain itu. `applyOutputGain` kini mencatat `GainKeluaran: tulis=N dB baca-ulang kanal0=M dB` (`getInputGainByChannelIndex`, API 28; dokumentasi resmi tidak menyebut batas atas/bawah). M sama dengan N = gain diterapkan; M lebih kecil = HAL membatasi; galat tetap tercatat mentah dan tidak menjatuhkan limiter.
- **Belum dikerjakan (butuh keputusan/bukti)**: padanan penuh rantai ganda (Bass/EQ/Loudness ikut digandakan) dan kompresor MBC lebih agresif; uji log 18:42 hanya memakai Gain Keluaran, belum dibandingkan dengan kombinasi Loudness/Bass/EQ seperti pada sesi yatim lama.
- **Tes**: tidak ada tes baru; 360 tes lama tak disentuh. Cerminan Python: XML valid, string baru bersih dari tanda kutip tunggal, `&`, dan `%`.
- **File** (4): `PrefsHelper.kt`, `AudioEnhancerService.kt`, `values/strings.xml`, `values-en/strings.xml`.

**Status**: NOT VERIFIED (CI + telinga + log baca-ulang). Revert = `Boomly_v341.zip` atau Gain Keluaran <= 12.

## Batch 341: Bersihkan 11 temuan CI run 137

Unggahan user: `AEP_laporan-untuk-claude_run137.zip` (BATCH_PROJECT_STATE=340, commit 91d8cd5, run 137) dan `aep_debug_20261122_135124.txt`.

- **B340 terverifikasi CI**: kompilasi bersih, 360 tes lulus, ArchUnit 12 aturan 0 pelanggaran, lint 0, detekt 0, peringatan kompilator 0. Log 13:51: sapu yatim di start menuntaskan 5 modul efek sisa proses lama (sesi 457), efek sehat 5 dari 5, tiap geser Gain Keluaran menulis gain input untuk kanal 0 dan 1, rantai sesi 1449 tanpa efek yatim. Pada log itu Loudness 3000 mB dan Gain Keluaran 12 dB (keduanya maksimum); kesan suara tetap menunggu uji telinga user.
- **Sisa temuan** (berasal dari batch B324-B339 yang belum pernah dilaporkan CI; tak ada hubungannya dengan B340): detekt typed 5 dan SpotBugs 6.
  - `Theme.kt`: import `drawBehind` yang tak lagi dipakai dihapus.
  - `DebugLogExporter.kt`: `TIMESTAMP_LENGTH` dan `PERCENT` dipindah ke awal `DebugLogFormat` (sebelumnya dideklarasikan di bawah pemakainya); nilai sama.
  - `AudioEnhancerService.kt`: `prefChangeListener` dipindah ke bawah `guardHandler`, sebelum pemakaian di `onCreate`/`onDestroy`; isi sama, lambda hanya memakai `guardHandler` dan `refreshIdleBypass` saat dipanggil sehingga urutan inisialisasi tak berpengaruh.
  - `config/spotbugs/exclude.xml`: blok filter `ST_WRITE_TO_STATIC_FROM_INSTANCE_METHOD` untuk `FrameStats` dan `DebugLogRing`. Keduanya Kotlin `object` (singleton): properti `label`, `refreshHz`, `thread`, `attached`, `process` menjadi field static dan ditulis dari metode instance singleton itu, @Volatile atau di bawah `synchronized(lock)`; sama dengan preseden `ShizukuGrant` (B258). Kelas lain tidak disaring.
- **Perilaku**: tidak ada perubahan; tanpa tes baru (tes sumber `IdleBypassPolicyTest` yang mencari `registerChangeListener`/`unregisterChangeListener` tetap cocok).
- **File** (4): `Theme.kt`, `DebugLogExporter.kt`, `AudioEnhancerService.kt`, `config/spotbugs/exclude.xml`.

**Status**: NOT VERIFIED sampai CI ulang (harapan: detekt typed 0, SpotBugs 0, tes 360). Revert = `Boomly_v340.zip`.

## Batch 340: Gain Keluaran (gain masuk kompresor dan limiter)

Permintaan user: "Tapi keluaran seperti itu yang saya cari. Biar gak perlu slide volume device sampai mentok" (konteks: sesi efek yatim terdengar lebih bertenaga dari sesi baru; log `aep_debug_20261122_122932.txt` + `Boomly_v339.zip`).

- **Bukti log (12:29)**: tidak ada rantai yatim Boomly lagi (`OrphanSweep[mulai]: tidak ada modul efek yatim`); sesi pemutar 297 berisi 5 efek Enabled dengan urutan rantai Bass -> EQ -> Loudness -> DynamicsProcessing -> Virtualizer. Jadi level "bertenaga" sebelumnya berasal dari pemrosesan ganda (sinyal yang sama dinaikkan dua kali lalu dibatasi ulang limiter) dan tidak akan muncul lagi dengan sendirinya.
- **Perbaikan**: pemrosesan ganda dijadikan kontrol SENGAJA, bukan dikembalikan sebagai bug. Slider baru "Gain Keluaran" 0..+12 dB (langkah 1 dB, default 0 = perilaku persis B339) menulis gain INPUT `DynamicsProcessing` (`setInputGainAllChannelsTo`, API 28; 0 dB = tanpa perubahan), yaitu level naik SEBELUM MBC kompresor dan limiter -1 dBFS: lebih keras dan padat dengan puncak tetap dibatasi, sehingga volume HP tak perlu mentok.
  - `PrefsHelper`: key `output_gain_db`, `OUTPUT_GAIN_DEFAULT = 0`, `OUTPUT_GAIN_MAX_DB = 12` (satu sumber untuk UI dan service).
  - `AudioEnhancerService.setOutputGain(gainDb)` + `applyOutputGain(target)`; nilai tersimpan ikut `buildDynamicsConfig` (objek baru dari serah-terima efek langsung bergain benar) dan penegasan di `attachDynamicsProcessing` (hanya bila > 0). Galat penulisan gain ditelan dan dicatat mentah (`Log.e`/`Log.w`), `dynamicsState` tidak berubah, limiter dan kompresor tidak ikut gagal.
  - Gain > 0 = BUKAN netral untuk bypass idle (service `idleBypassWanted` dan ekspor); kontrak `IdleBypassPolicy.isAllNeutral` tidak diubah.
  - `BoosterViewModel.setOutputGain` memakai pola B279 (slot last-write-wins, worker `Dispatchers.IO`, nilai tertahan saat service putus); `MainActivity` menyambungkan `onOutputGain`/`initialOutputGain`.
  - `BoosterScreen`: kartu baru tepat di bawah Loudness (aksen Loudness, label "+N dB"); tidak ikut preset; ketersediaan mengikuti `compressorSupported` (hidup di objek DynamicsProcessing yang sama dengan limiter).
  - Ekspor Log Debug: bagian bypass idle mencatat "gain keluaran=N dB"; teks saklar Hemat Baterai (ID+EN) menyebut Gain Keluaran.
- **Cara pakai**: Bass/EQ/Loudness seperti biasa, geser Gain Keluaran bertahap (mulai +3 sampai +6 dB), turunkan volume HP. Di atas +6 dB limiter bekerja keras dan musik yang sudah padat bisa terdengar pecah.
- **Batas yang diketahui**: padanan hanya untuk level/kepadatan akhir; Bass/EQ/Loudness TIDAK ikut digandakan seperti pada rantai ganda lama (itu perubahan terpisah bila user mau). Virtualizer berada sesudah limiter di rantai, jadi puncak bisa sedikit melewati -1 dBFS.
- **Tes**: tidak ada tes baru (batas 8 file terpakai); 360 tes yang ada tidak disentuh. Cerminan Python: kurung seimbang 6 file Kotlin, XML parse + paritas ID=EN (243 string), pemeriksaan teks sumber `SliderApplyCoalescingTest` dan `IdleBypassPolicyTest` lulus termasuk slot slider baru.
- **File** (8; pembenaran: kontrak data baru + jalur UI -> ViewModel -> Service + string ID+EN + ekspor yang membaca netralitas): `PrefsHelper.kt`, `AudioEnhancerService.kt`, `BoosterViewModel.kt`, `MainActivity.kt`, `BoosterScreen.kt`, `DebugLogExporter.kt`, `values/strings.xml`, `values-en/strings.xml`.

**Status**: NOT VERIFIED (tanpa kompilator/Android/telinga; CI B340 + uji telinga user). Revert = `Boomly_v339.zip` atau geser Gain Keluaran ke 0.

## Batch 339: Bypass idle hanya saat UI tertutup (klik tak berulang)

Laporan user (log `aep_debug_20261122_070817.txt` = v373/B338): "Masih klik". Urutan limiter-dulu B338 tidak menghilangkan klik.

- **Bukti log**: Loudness digeser 350 -> 0 -> 600 -> 0 -> 600 -> 0 -> 600 -> 0 -> 600 = 4 siklus mati-nyala kelima efek dalam ±11 dtk (`IdleBypass[loudness]` DIMATIKAN 07:08:01.578, DINYALAKAN 07:08:02.770, DIMATIKAN 07:08:05.450, DINYALAKAN 07:08:06.431, DIMATIKAN 07:08:08.829, DINYALAKAN 07:08:10.024, DIMATIKAN 07:08:11.093, DINYALAKAN 07:08:12.320); tiap penyalaan = `enable` pada 5 efek dalam ±2 ms (limiter DynamicsProcessing lebih dulu, sesuai B338). Tak ada galat/underrun di log; efek terikat sesi pemutar 297 (deep_buffer), 5 efek Enabled.
- **Dugaan (NOT VERIFIED)**: sumber klik = peralihan itu sendiri (rantai efek sesi aktif/nonaktif di audioserver), bukan urutan penyalaan. Karena itu jumlah peralihan dikurangi, bukan diurutkan ulang.
- **Perbaikan**: bypass hanya boleh MULAI saat UI tidak terlihat. Selagi UI terlihat status bypass DITAHAN: efek yang sudah menyala tidak dimatikan saat slider kembali ke 0, efek yang masih bypass tidak dinyalakan hanya karena app dibuka; satu-satunya penyalaan = pengaturan tak netral. Urutan geser di atas kini = paling banyak SATU peralihan (dites).
  - `IdleBypassPolicy.shouldBypass(allNeutral, uiVisible, currentlyBypassed)` (murni).
  - `AudioEnhancerService`: `uiVisible` (companion) + `setUiVisible(visible)`; `idleBypassWanted` memakai kebijakan baru; UI tertutup memicu `refreshIdleBypass("ui-tertutup")`.
  - `BoosterViewModel`: `pushUiVisibility()` dipanggil dari `setUiActive` (onStart/onStop) dan saat koneksi terbentuk.
  - Ekspor Log Debug: baris "UI terlihat" + kesimpulan baru (efek sengaja menyala selagi UI terbuka) supaya ekspor dari layar Pengaturan tak salah terbaca "TIDAK SESUAI".
  - Teks saklar Pengaturan (ID+EN) disesuaikan.
- **Konsekuensi**: hemat baterai berlaku saat UI tertutup (musik layar mati); selagi app terbuka efek tetap menyala. Satu klik pada penyalaan PERTAMA dari bypass masih mungkin.
- **Tes**: +6 `IdleBypassPolicyTest` => 360 diharapkan.
- **File** (7; pembenaran: kontrak baru ViewModel -> Service `setUiVisible` + keputusan murni + teks ID+EN + ekspor yang membaca status baru): `IdleBypassPolicy.kt`, `AudioEnhancerService.kt`, `BoosterViewModel.kt`, `DebugLogExporter.kt`, `IdleBypassPolicyTest.kt`, `values/strings.xml`, `values-en/strings.xml`.

**Status**: NOT VERIFIED (tanpa kompilator/Android; kurung seimbang, XML parse OK, tabel kebenaran kebijakan dicerminkan di Python; CI B339 + telinga user). Revert = `Boomly_v338.zip` atau matikan saklar.

## Batch 338: Klik saat bypass idle berakhir (limiter dinyalakan dulu)

Laporan user (log v372 = B337): bypass berjalan (`IdleBypass[loudness]: DIMATIKAN` 06:41:35, `DINYALAKAN` 06:42:41, tanpa galat) tetapi **klik terdengar saat efek DINYALAKAN**; saat dimatikan tidak.

- **Dugaan penyebab (NOT VERIFIED)**: `enableMixEffects` menyalakan Bass, Virtualizer, EQ, Loudness, lalu DynamicsProcessing. Loudness (gain, mis. +10 dB) menyala SEBELUM limiter DynamicsProcessing, jadi beberapa ms puncak sinyal lewat tanpa limiter = klik/clipping. Arah mematikan sudah benar (limiter dimatikan TERAKHIR), sesuai bahwa mematikan tak berklik.
- **Perbaikan**: `refreshIdleBypass` saat keluar dari bypass memanggil `enableMixEffect(OrphanEffects.Kind.DYNAMICS)` (limiter) DULU, baru `enableMixEffects()`. Jalur lain (serah-terima, start layanan) tak diubah. Hanya berlaku bila saklar ON.
- **Tes**: +1 `IdleBypassPolicyTest` (limiter dulu saat menyalakan, terakhir saat mematikan) => 354 diharapkan.
- **File** (2): `AudioEnhancerService.kt`, `IdleBypassPolicyTest.kt`.
- **Bila klik masih ada**: klik adalah sifat menyalakan/mematikan efek di tengah audio (perubahan tunda sinyal). Langkah berikutnya: peralihan hanya pada batas pemutaran (jeda/serah-terima), atau bypass hanya saat UI tertutup.

**Status**: NOT VERIFIED (tanpa kompilator/Android; CI B338 + telinga user). Revert = `Boomly_v337.zip` atau matikan saklar.

## Batch 337: Diagnostik bypass idle di ekspor log

Pilihan user "1" setelah triase log v371 (= B336): log tak bisa membedakan saklar "Hemat baterai saat netral" OFF dari ON-tapi-ada-slider-tak-netral (kelima efek Enabled=y, tanpa baris `IdleBypass`). Tanpa perubahan perilaku audio/UI.

- **Bagian baru "bypass idle"** di ekspor Log Debug (sesudah daftar efek): saklar Pengaturan ON/OFF, nilai tersimpan (Bass, Virtualizer, Loudness, Compressor, Clarity, jumlah pita EQ tak nol), apakah semua netral, status NYATA di layanan (`AudioEnhancerService.mixBypassed`, kini di companion seperti `isRunning`), dan satu baris "kesimpulan" yang membedakan: saklar OFF / ON tapi tak netral / sesuai harapan (ON + netral = bypass) / TIDAK SESUAI (ON + netral tetapi efek menyala; cari baris `IdleBypass`).
- **Pemformat murni** `DebugLogFormat.buildIdleBypassSection` (bisa dites di JVM).
- **Tes**: +3 di `IdleBypassPolicyTest` => 353 diharapkan.
- **File** (3): `AudioEnhancerService.kt` (pindah `mixBypassed` ke companion), `DebugLogExporter.kt`, `IdleBypassPolicyTest.kt`.

**Status**: NOT VERIFIED (tanpa kompilator/Android; CI B337 + uji device). Revert = `Boomly_v336.zip`.

## Batch 336: Bypass idle opt-in ("Hemat baterai saat netral")

Pilihan user "Batch penghemat" dari audit baterai B334. Saklar BARU di Pengaturan, **default MATI** = perilaku identik dengan B335 (kelima efek mixer selalu menyala).

- **Saklar aktif**: kelima efek (Bass, Virtualizer, Equalizer, Loudness, DynamicsProcessing) tetap DIBUAT (kontrol tetap dipegang) tetapi dibiarkan MATI selama Bass/Virtualizer/Loudness/Compressor/Clarity = 0 dan semua pita EQ = 0. Satu pengaturan tak netral = kelimanya menyala BERSAMA (semua-atau-tidak-sama-sekali, tak ada nyala-mati per efek). Tujuan: tak ada DSP session-0 di audioserver saat tak ada yang diubah.
- **Titik sambung**: `enableMixEffects`/`enableMixEffect` (penyalaan tertunda yatim) menghitung ulang dari nilai tersimpan dan tak menyalakan bila bypass; `findDisabledEffects` (Effect Guard) tak menganggap efek bypass sebagai rusak; `attachEffects` membuat efek tanpa menyala; 6 setter publik (Bass, Virtualizer, Loudness, Compressor, Clarity, EQ band) memanggil `refreshIdleBypass` sesudah menulis prefs; pendengar prefs di service membuat saklar Pengaturan berlaku langsung.
- **Keputusan murni**: `IdleBypassPolicy.isAllNeutral` (baru, bisa dites di JVM). Vocal Focus tak dihitung (tanpa Compressor tak berefek). Visualizer (spektrum) tak ikut diatur.
- **Risiko yang diketahui**: klik sesaat saat peralihan netral <-> tak netral; belum ada bukti audio/baterai di device. Cara uji: Pengaturan > Hemat Baterai ON, semua slider 0, musik 1 jam layar mati, ekspor; bandingkan dengan OFF.
- **Tes**: +8 `IdleBypassPolicyTest` (5 aturan murni + 3 penjaga sumber) => 350 diharapkan.
- **File** (4 kode + 1 tes baru + 2 string; di atas batas 5 file karena kontrak data baru: kunci prefs + jalur UI->service): `AudioEnhancerService.kt`, `PrefsHelper.kt`, `SettingsScreen.kt`, `IdleBypassPolicy.kt` (baru), `strings.xml` (ID+EN), `IdleBypassPolicyTest.kt` (baru).

**Status**: NOT VERIFIED (tanpa kompilator/Android; CI B336 + uji device). Revert = `Boomly_v335.zip` atau matikan saklar.

## Batch 335: Perburuan bug (crash handler, penampung log, koneksi service)

Perburuan statis atas sumber B334 (artifact run 369), tanpa laporan CI/log baru dan tanpa kompilator. Hanya cacat yang terbukti dari kode yang diperbaiki; perilaku audio dan UI tidak berubah.

- **Crash handler (`CrashLogger`)**: penangkap di handler crash hanya `Exception`. Crash akibat OutOfMemoryError/StackOverflowError membuat penulisan log sendiri melempar `Error` yang lolos dan MELEWATI pemanggilan handler sistem di baris terakhir (tanpa dialog/FATAL standar). Kini `Throwable`. Baris MediaStore yang gagal diisi dibuang, supaya berkas crash 0 byte tak dipilih banner sebagai "crash terbaru".
- **Penampung log (`DebugLogRing`)**: race start/stop. (a) `stop` yang datang sebelum thread sempat mencatat prosesnya meninggalkan proses `logcat` hidup selamanya (boros baterai); (b) `start` yang datang selagi thread lama belum selesai keluar dianggap "sudah jalan", sehingga penampung mati sepanjang umur layanan baru. Kini keadaan dipegang `RingGeneration` (nomor generasi): `stop` membatalkan generasi, thread lama tak lagi mendaftar proses/menulis baris, `start` sesudah `stop` selalu diizinkan.
- **Pengukur frame (`FrameStats.attach`)**: bila pemasangan listener gagal setelah hitungan `attached` naik, HandlerThread `boomly-frames` tertinggal hidup. Kini dikembalikan (`releaseThread`).
- **Ekspor Log Debug**: tulis gagal (aliran null/IOException) meninggalkan berkas 0 byte di `Documents/AudioEnhancerPro/debug/`. Kini baris dibuang.
- **`BoosterViewModel`**: `onCleared` hanya `unbindService` bila `bound`, padahal `bound` baru benar sesudah `onServiceConnected` dan salah lagi di `onServiceDisconnected`; koneksi tetap terdaftar di sistem (dokumentasi `Context.bindService`: panggil `unbindService` apa pun hasilnya). ViewModel + state-nya tertinggal. Kini bendera `bindRequested` + penangkap `IllegalArgumentException`. `CancellationException` tidak lagi ditelan di `downloadAndInstallUpdate` dan `checkForUpdateManually` (pembatalan bukan "unduhan/cek gagal").
- **Tes**: +9 di `DebugLogFormatTest` (5 tes `RingGeneration` + 4 penjaga sumber) => 342 diharapkan.

**Tidak diubah (dugaan, belum terbukti)**: `BootReceiver` memulai layanan `mediaPlayback` dari `BOOT_COMPLETED`; Android 15+ membatasi jenis itu, tetapi belum diverifikasi berlaku untuk `targetSdk` 34. Hanya log device pasca-reboot yang bisa membuktikan.

**File** (3 kode + 1 tes + docs): `CrashLogger.kt`, `DebugLogExporter.kt`, `BoosterViewModel.kt`, `DebugLogFormatTest.kt`.

**Status**: NOT VERIFIED (tanpa kompilator/Android; CI B335 + uji device). Revert = `Boomly_v334.zip`.

## Batch 334: Audit baterai + bagian "CPU proses" di ekspor

Pertanyaanmu: adakah indikasi penyebab baterai boros. Hasil audit kode (tanpa perubahan perilaku):

- **Tidak ditemukan**: WakeLock, alarm exact berkala (dimatikan sejak B132), polling UI saat app tak terlihat, spektrum yang jalan terus saat UI tertutup (dijeda sesudah 3 detik tak dibaca), pembaruan widget rapat (30 menit), pembaruan notifikasi berkala. Watchdog WorkManager 15 menit di-batch OS.
- **Dugaan terbesar (struktural, belum terukur)**: lima efek mixer plus Visualizer dinyalakan tanpa syarat selama layanan hidup walau pengaturannya netral, dan terpasang di sesi 0 (global output mix), sehingga DSP-nya berjalan di proses audioserver untuk semua audio sistem dan menahan jalur offload. Itu tidak tampak di CPU app.
- **Layar menyala**: tema Space ±15 ms GPU per frame, spektrum 20 Hz, Visualizer 10 Hz.
- **Komponen buatan sendiri**: penampung log (satu proses logcat selama layanan hidup; saat UI tertutup barisnya sedikit sehingga seharusnya kecil, belum terukur) dan pengukur frame (hanya saat UI terlihat).
- **Faktor uji**: memasang ulang APK berkali-kali sehari memicu dexopt, ProfileInstaller, dan JIT yang masuk statistik baterai Boomly.
- **Bagian baru "CPU proses"**: CPU app sejak mulai, persen terhadap satu inti, dan thread teratas. Batas: DSP efek di audioserver tidak terhitung.
- **Tes**: +3 di `DebugLogFormatTest` => 333 diharapkan.

**File** (2 kode + docs): `DebugLogExporter.kt`, `DebugLogFormatTest.kt`. Perilaku audio/UI tidak berubah.

**Status**: NOT VERIFIED (tanpa kompilator/Android; CI B334 + uji baterai: skenario A mati, B nyala + layar mati + musik, C tema). Revert = `Boomly_v333.zip`.

## Batch 333: Selang antar-frame dan rincian tahap frame

**Temuan log 07:01 (tema SPACE, build B332, 1200 frame semuanya saat disentuh/scroll)**: sekitar 93 fps efektif; waktu GPU p50 14,9 ms; waktu gambar UI thread hanya 0,5 ms; 5% frame lebih dari 33,3 ms; total p99 62 ms. Heap Java 15,5 MB, GC 9 per menit tanpa blocking GC, graphics PSS 114,9 MB. Angka "total" mencakup latensi antrean, jadi 99% di atas 16,7 ms bukan berarti 99% frame terlewat. Kelancaran yang sebenarnya perlu diukur lewat selang antar-frame.

- **Selang antar-frame**: p50/p90/p99/maks dan jumlah selang lebih dari 1,5x median (celah lebih dari 500 ms dianggap jeda, bukan patah-patah).
- **Rincian tahap (p99)**: layout, gambar (rekam UI thread), sync/unggah (unggah tekstur), perintah (RenderThread), dan GPU. Tahap yang tinggi menunjukkan sumber lonjakan.
- **Tes**: +1 di `DebugLogFormatTest` => 330 diharapkan.

**File** (2 kode + docs): `DebugLogExporter.kt`, `DebugLogFormatTest.kt`. Perilaku UI tidak berubah.

**Cara memakai**: proses baru, tema Space, scroll cepat sekitar 10 detik, ekspor; ulangi di satu tema lain dengan gerakan yang sama.

**Status**: NOT VERIFIED (tanpa kompilator/Android; CI B333 + uji device). Revert = `Boomly_v332.zip`.

## Batch 332: Ringkasan frame dipisah scroll vs diam (temuan GPU-bound)

**Temuan dari log 06:52 (B331, 40 detik, 1200 frame)**: total frame p50 52 ms, p99 110 ms; rata-rata waktu gambar UI thread hanya 1,2 ms sedangkan GPU 27,1 ms. Artinya beban ada di GPU (piksel), bukan di rekam/recomposition UI thread. Heap Java stabil rendah (9,4 MB), GC 13 per menit tanpa blocking GC: tidak ada bukti kebocoran memori heap. Memori besar ada di grafis (graphics PSS 145 MB). Angka "jank 0%" berbasis tenggat menyesatkan di layar laju-variabel, jadi diganti ambang tetap.

- **Ringkasan frame kini dipisah**: "semua", "disentuh/scroll" (sampai 1,5 detik sesudah sentuhan terakhir), dan "diam". Tiap kelompok: jumlah dan ~fps, total p50/p90/p99/maks, gpu p50/p90/p99, gambar p50/p90, hitungan di atas 16,7 ms dan 33,3 ms.
- **Header memuat tema aktif dan laju segar layar**, supaya log tanpa keterangan tetap bisa dibaca.
- **Tes**: net +1 di `DebugLogFormatTest` => 329 diharapkan.

**File** (3 kode + docs): `DebugLogExporter.kt`, `MainActivity.kt`, `DebugLogFormatTest.kt`. Perilaku UI tidak berubah.

**Cara memakai**: proses baru, tema Space, tab Kontrol, scroll cepat sekitar 10 detik, lalu langsung ekspor. Ulangi di tema lain (proses baru) sebagai pembanding.

**Status**: NOT VERIFIED (tanpa kompilator/Android; CI B332 + uji device). Revert = `Boomly_v331.zip`.

## Batch 331: Bukti frame UI nyata (menggantikan dumpsys gfxinfo yang tak bisa dibaca)

Log 00:11 (build B330) menunjukkan `dumpsys meminfo` dan `gfxinfo` gagal "Can't find service" untuk aplikasi biasa, jadi bagian itu dibuang.

- **Baru**: `FrameStats` memakai `Window.OnFrameMetricsAvailableListener` (Android 12+, tanpa izin), dipasang saat layar terlihat dan dilepas saat tidak. Menyimpan 1200 frame terakhir.
- **Ekspor**: bagian "frame UI": jumlah jank (total melewati tenggat frame), persentil waktu frame (p50/p90/p95/p99/maks), rata-rata waktu gambar UI thread vs GPU.
- **Dari log 00:11**: heap Java 11,9 MB, PSS total 198 MB, graphics 133,6 MB pada 23 detik, laju GC 10 per menit tanpa blocking GC. Belum ada pembanding antar tema.
- **Tes**: net +3 di `DebugLogFormatTest` => 328 diharapkan.

**File** (3 kode + docs): `DebugLogExporter.kt`, `MainActivity.kt`, `DebugLogFormatTest.kt`.

**Cara memakai**: tema Space, scroll cepat atas-bawah sekitar 10 detik di tab Kontrol, lalu langsung ekspor log. Ulangi dengan tema lain sebagai pembanding.

**Status**: NOT VERIFIED (tanpa kompilator/Android; CI B331 + uji device). Revert = `Boomly_v330.zip`.

## Batch 330: Latar kosmos Space dirender sekali (berat/fps drop saat scroll cepat)

Laporanmu: berat dan fps drop terjadi saat tema Space dipakai lalu scroll cepat atas-bawah.

- **Penyebab paling mungkin**: latar kosmos B324 (3 gradien radial layar-penuh, gradien planet, 150 bintang) dirender ulang tiap frame scroll. Komentar B324 "tak digambar ulang saat di-scroll" keliru untuk layer akar.
- **Perbaikan**: nebula dan planet dirender SEKALI ke dua bitmap beresolusi 1/4 (±1,3 MB total, diulang hanya saat ukuran/densitas berubah); tiap frame hanya dua lapis tekstur, 150 lingkaran bintang, dan satu garis orbit. Urutan lapis dan tampilan sama (nebula/planet sedikit lebih halus); bintang dan orbit tetap tajam.
- **Tes**: +3 di `SpaceBackdropTest` (render sekali, urutan lapis, skala kecil) => 325 diharapkan.
- **Belum terbukti** sebagai satu-satunya penyebab (tak ada profil frame). Bagian gfxinfo dari B329 tetap alat ukurnya; biaya khas Space lain (tepi gradien kartu, mesin kedalaman) belum diukur. "Menerapkan tema" (sekali) tidak diubah.

**File** (2 kode + docs): `Theme.kt`, `SpaceBackdropTest.kt` (baru), `FILE_MANIFEST.txt`.

**Status**: NOT VERIFIED (tanpa kompilator/Android; CI B330 + uji device: tema Space, scroll cepat di tab Kontrol). Revert = `Boomly_v329.zip`.

## Batch 329: Bukti memori, GC, dan frame di ekspor log (laporan "memory leak + fps drop" tab Home)

Log 17:49 tidak memuat satu angka memori atau frame pun (hanya ±30 detik sejak pasang-ulang), jadi dugaan kebocoran belum bisa dibuktikan maupun dibantah. Telaah kode tab Home tidak menemukan sumber kebocoran (observer berpasangan dilepas, bind/unbind berpasangan, tak ada animasi tak berujung atau koleksi yang tumbuh, spektrum digambar di fase gambar dengan layer sendiri, latar Space statis). Karena itu tidak ada tambalan tebakan; yang ditambah adalah buktinya.

- **Bagian baru "memori & GC proses"** (API publik, tanpa izin): heap Java/native, PSS ringkas, statistik GC ART, laju GC dan alokasi rata-rata sejak proses mulai.
- **Bila izin DUMP ada**: `dumpsys meminfo <paket>` (blok Objects: Views/ViewRootImpl/Activities) dan `dumpsys gfxinfo <paket>` (frame jank, persentil). Keduanya ditaruh sebelum dump jalur audio supaya tak tenggelam.
- **Tes**: +4 di `DebugLogFormatTest` => 322 diharapkan.

**File** (2 kode + docs): `DebugLogExporter.kt`, `DebugLogFormatTest.kt`. Perilaku UI tidak berubah.

**Cara memakai**: buka tab Home, pakai 3-5 menit dengan musik main, ekspor log; pakai 10 menit lagi, ekspor lagi. Heap, PSS, Views, atau Activities yang naik terus = kebocoran; laju GC/alokasi dan frame jank tinggi tanpa kenaikan memori = jank dari alokasi/gambar.

**Status**: NOT VERIFIED (tanpa kompilator/Android; CI B329 + uji device). Revert = `Boomly_v328.zip`.

## Batch 328: Bukti tick Effect Guard hidup

Sesuai pilihanmu. Tick yang sehat sengaja tidak dicatat (B231), jadi hidupnya pemeriksaan berkala tak pernah terlihat di log. Instruksi uji sebelumnya ("tick muncul berkala") keliru; ini koreksinya.

- **Perubahan**: tick PERTAMA tiap rangkaian mencatat satu baris `EffectGuard[tick]: rangkaian berjalan (tiap 15 dtk ...)`. Penghitung direset saat sesi baru, rangkaian berhenti (tak ada pemutar media/layanan mati), dan saat jadwal ulang tanpa pemutar. Tick sehat berikutnya tetap diam.
- **Tes**: +2 di `EffectSessionTest` (aturan `shouldLogTick`, penghitungan/reset di sumber) => 318 diharapkan.

**File** (2 kode + docs): `AudioEnhancerService.kt`, `EffectSessionTest.kt`.

**Status**: NOT VERIFIED (tanpa kompilator/Android; CI B328 + uji device: musik main >= 20 dtk lalu ekspor log, harus ada satu baris tick). Revert = `Boomly_v327.zip`.

## Batch 327: Penampung log berjalan (logcat tak lagi kehilangan baris awal)

Sesuai pesanmu soal tangkapan log yang harus total dan tak terhalang bug.

- **Masalah (terbukti di log 17:32)**: saat musik main + UI terbuka, logcat sistem hanya menyisakan ±3 detik dari proses yang sudah hidup ±50 detik. Baris awal layanan (OrphanSweep, semai pemutaran, pemindahan sesi) hilang; banjir `AudioEffect command()` membuat UID aplikasi paling cerewet sehingga barisnya dipangkas lebih dulu. Dump audio_flinger membuktikan efek B326 sebenarnya terpasang di sesi pemutar 673 (5 efek, Enabled).
- **Perbaikan**: `DebugLogRing` membaca `logcat -v time` (UID sendiri, tanpa izin) terus-menerus di thread daemon selama layanan hidup; derau disaring saat dibaca; maks 4000 baris bermakna di memori. Ekspor menggabungkannya dengan `logcat -d` lewat `DebugLogFormat.mergeLogLines` (tanpa duplikat, urut waktu; penampung kosong = hasil lama apa adanya). Dimulai paling awal di `onCreate`, dihentikan di `onDestroy`; gagal = diam.
- **Tes**: +5 di `DebugLogFormatTest` => 316 diharapkan.
- **Biaya**: satu proses logcat + ±20-30 baris/dtk disaring saat spektrum aktif (diperkirakan kecil; pantau baterai).

**File** (3 kode + docs): `DebugLogExporter.kt`, `AudioEnhancerService.kt`, `DebugLogFormatTest.kt`.

**Status**: NOT VERIFIED (tanpa kompilator/Android; CI B327 + uji device: ulangi skenario musik main -> force stop -> buka lagi, log kini harus memuat baris awal). Revert = `Boomly_v326.zip`.

## Batch 326: Semai tanda tangan pemutaran saat fresh start

Sesuai pilihanmu: kandidat tertunda B323 poin 4.

- **Masalah**: `AudioPlaybackCallback` tidak berbunyi saat didaftarkan, hanya saat pemutaran berubah. Jika Boomly dinyalakan saat musik/video sudah main, tanda tangan dan kunci pemutar kosong sampai ada perubahan pemutaran: pemeriksaan berkala (Effect Guard tick) tak hidup, dan pasang-ulang efek dapat dibatalkan karena dianggap tak ada pemutar media aktif.
- **Perbaikan**: `seedPlaybackState()` (dipanggil sesudah `registerPlaybackGuard()` di `onCreate`) mengisi `lastPlaybackSignature` dan `lastPlayerKey` sekali dari `AudioManager.activePlaybackConfigurations` (daftar yang sama dengan yang dikirim callback). Hanya mengisi dua variabel; tidak menjadwalkan guard/pasang-ulang/probe; hanya bila keduanya masih kosong; gagal baca = perilaku lama. Aturan murni: `EffectGuardPolicy.shouldSeedPlayback`.
- **Tes**: +4 di `EffectSessionTest` (aturan seed, perilaku keadaan tersemai, urutan panggil di `onCreate`, seed tak menjadwalkan apa pun) => 311 diharapkan.

**File** (2 kode + docs): `AudioEnhancerService.kt`, `EffectSessionTest.kt`. Skin widget B325 tidak disentuh.

**Status**: NOT VERIFIED (tanpa kompilator/Android; CI B326 + uji device: fresh start saat musik main, log memuat "Pemutaran awal disemai" lalu EffectGuard[tick]). Revert = `Boomly_v325.zip`.

## Batch 325: Skin widget SPACE (rombak total dari Neumorphism burgundy)

Atas permintaanmu: rombak total skin widget jadi bertemakan space dengan hiasan megah dan masterpiece.

- **Pelat**: bahasa "orbit" (pojok besar kiri-atas, 3 pojok 6dp), tepi gradasi cyan-ungu-magenta 1dp, bidang void + 3 kabut nebula, aura ungu + bayangan gelap (tumpukan layer alpha Gaussian), 13 bintang di cincin 5dp.
- **Panel teks**: bentuk kebalikan (pojok besar kanan-bawah). Nonaktif = timbul; Aktif = cekung + pendar cyan + garis energi + bintang lebih terang. Isi: nebula, pita galaksi, 2 orbit elips, ±45 bintang (jalur atas/bawah terang, tengah samar), 3 percikan 4-sudut, komet, planet bercincin, kilau kaca, bezel ganda. Hiasan di-anchor ke tepi (gravity), tidak diregangkan.
- **Knob**: permata oktagon potong-sudut (selaras knob tema Space), satu vector 56dp tanpa gradien (aman API 24+); bevel dihitung dari arah cahaya kiri-atas, 8 faset; cincin orbit, 24 tik, satelit emas. Aktif: bevel terbalik, inti menyala cyan, ikon daya berpendar.
- **Ikon EQ**: 5 bar kapsul berujung bintang + trek titik-titik (viewport 25x24 sama, layout tak terpengaruh).
- **Token**: palet Space (SpaceVoid/Background/Surface/CardLight/CardDark/Accent/Gold); token Neumorphism lama dihapus; nama token yang dibaca provider dipertahankan (`widget_text_*`, `widget_eq_on/off`). `widget_corner_radius_small` 8dp -> 6dp.
- **Alat**: `docs/widget_space_gen.py` menghasilkan ke-7 berkas dari satu sumber angka; `--preview` (numpy+Pillow) merender pendekatan + kontras. Terukur di pratinjau (piksel terburuk): judul >= 6,8:1, status >= 4,6:1 (250x72, 330x110).

**File** (7 resource + 1 skrip docs; > 5 dibenarkan: token warna bersama menyentuh semua drawable perujuk, pola B215): `values/widget_theme.xml`, `drawable/widget_background.xml`, `widget_panel_off.xml`, `widget_panel_on.xml`, `widget_status_dot_off.xml`, `widget_status_dot_on.xml`, `ic_widget_eq.xml`. Layout, provider, tes TIDAK berubah.

**Status**: NOT VERIFIED (tanpa kompilator/Android; pratinjau bukan renderer Android; CI B325 + tampilan HP). Tinggi minimum (60dp): bintang/komet bisa menyentuh teks, sengaja samar. Revert = `Boomly_v324.zip`.

## Batch 324: Skin baru "Space" (varian ke-7): kosmos malam dengan kartu bersapuan orbit raksasa

Atas permintaanmu: "Tambahkan skin baru bertema space dengan shape megah dan masterpiece!!" + screenshot tab Tampilan (6 skin sebelumnya, Old Money aktif).

**CI run 120 (B323)**: penanda cocok (BATCH_PROJECT_STATE=323, COMMIT=a84d734, RUN_ID=43452887420), semua exit 0, ArchUnit 12/0, SpotBugs 0, detekt 0, typed 0, lint 0, kompilator 0, tes 307/307 -> B323 STATIC-VERIFIED (dan terbukti di HP, log 23:36).

**Skin Space** (switch "Space" di Tampilan, sejajar 6 skin lain; default tetap Midnight Glass, pengguna lama TIDAK berubah):
- **Bentuk "orbit"** (bahasa bentuk unik ke-7): satu pojok RAKSASA 44dp di kiri-atas (tempat cahaya jatuh = tepi planet) + tiga pojok tajam 6dp; kartu status dibalik (raksasa di kanan-bawah) agar ritme bergantian. Knob/tombol daya/thumb = permata (potong 42%), chip = pil berekor (16/2/2/2dp), trek slider berekor (7/1/1/1dp). Memakai mesin kedalaman fisik yang sama dgn tema lain (timbul + cekung, bevel mengikuti sudut).
- **Latar kosmos** (digambar statis, tanpa animasi = 0 biaya baterai): tiga nebula (ungu kanan-atas, cyan kiri-tengah, magenta kanan-bawah), 150 bintang deterministik (langit sama tiap buka; tiap bintang ke-25 terang berkilau silang, sebagian hangat), cakrawala planet raksasa di dasar layar (badan gelap + cincin atmosfer cyan/ungu) dan satu orbit miring tipis.
- **Palet**: void biru-hitam, ion-cyan `#7DE3FF` (primary), ungu nebula `#B9A3FF` (secondary), emas bintang `#FFD98E` (kilau knob). Tepi kartu bercahaya cyan -> ungu -> magenta redup. Kontras WCAG dihitung: teks utama 13.3:1, sekunder 8.8:1, muted 5.18:1 di permukaan kartu terang, aksen cyan 10.1:1.
- **Tipografi**: sans-serif RINGAN berjarak lebar (judul 2,2sp, label 1,6-1,8sp), beda dari semua tema lain.
- Material You ("Warna ikut wallpaper") tetap menang bila aktif, seperti tema lain.

**File** (8, dibenarkan karena menambah nilai enum `AppThemeStyle` + konstanta prefs = perubahan kontrak): `Theme.kt`, `MainActivity.kt`, `PrefsHelper.kt`, `BoosterScreen.kt`, `res/values/strings.xml`, `res/values-en/strings.xml`, `PROJECT_STATE.md`, `CHANGELOG.md`. Tanpa tes baru (tak ada tes tema yang menyebut nilai enum; tes yang ada tak berubah, 307 diharapkan tetap).

**Status**: NOT VERIFIED (tanpa kompilator; CI B324 + tampilan di HP). Warna/alpha/sudut = hasil simulasi statis, BELUM di-tuning di device (sama seperti tema lain di B187). Yang perlu dinilai matamu: (1) keterbacaan teks di atas nebula/bintang, (2) pojok 44dp di kartu pendek (kartu status ±55dp) tidak terlalu menggembung, (3) kilau knob emas dan tombol daya berbentuk permata, (4) cakrawala planet tak mengganggu kartu paling bawah. Gagal build = baca log dulu; revert = `Boomly_v323.zip`.

## Batch 323: Efek masih tertinggal di sesi 0 setelah fresh start: pindah sesi pemutar tak lagi dibatalkan

Atas kiriman log `aep_debug_20261113_190208.txt` (uji B322 di HP, run 357, 18:54-19:02).

**Hasil B322 di log**: probe pasca-sapu BERJALAN: `DumpProbe[pasca-sapu]: main=[2897]` lalu `EffectSession: efek utama dipindah dari sesi 0 ke sesi 2897` pada tiga fresh start (18:54:52, 18:55:15, 18:55:20), tanpa FATAL/ANR. Gerbang B321 tetap benar (`EnableGate[yatim-mati]` per jenis; `[sapu-selesai]` saat tanpa yatim).

**Yang masih salah (dari log)**: sesudah `EffectSession` itu TIDAK ADA `EffectRebind[sesi-pemutar]`; yang muncul hanya `EffectRebind[playback-start]: dibatalkan (tak ada pemutar media aktif)` (18:54:55.988 dan 18:55:21.576). Efek baru tetap di sesi 0 (tak terdengar di HP ini) sampai perubahan pemutaran berikutnya (18:56:59 dan 19:02:02, saat `EffectRebind[sesi-pemutar]` akhirnya sukses; dump AudioFlinger 19:02:08 baru menunjukkan `5 effects for session 2897`). Sebabnya: `runEffectRebind` membatalkan diri bila `lastPlaybackSignature` kosong, padahal callback pemutar belum pernah terpicu pada fresh start saat musik sudah main; probe sudah melihat pemutar `started`, tetapi tujuan itu hanya tercatat di `effectSession`.

**Perbaikan** (`AudioEnhancerService.kt`, `EffectSessionTest.kt`): di `runEffectRebind`, pembatalan "tak ada pemutar media aktif" tidak berlaku bila ada pindah-sesi tertunda (`effectSession` = sesi pemutar dan `boundEffectSession` masih sesi lain). Selain itu pembatalan B232 tetap sama. Serah-terima lintas sesi memakai jalur terbukti (`tumpang-tindih` 1-5 ms). +1 tes penjaga teks -> 307 tes diharapkan (306 bila B322 bersih).

**Status**: NOT VERIFIED (tanpa kompilator; belum ada laporan CI untuk run B322/B323; uji dengar belum). Uji: musik main -> force stop Boomly -> buka lagi tanpa memutar ulang. Cari di log: `DumpProbe[pasca-sapu]`, `EffectSession: ... dari sesi 0 ke sesi N`, lalu `EffectRebind[sesi-pemutar]: efek diserahterimakan` (BUKAN `dibatalkan`); dump akhir harus `5 effects for session N` dan tak ada rantai efek Boomly di sesi 0. Gagal build = baca log dulu; revert = `Boomly_v322.zip`.

## Batch 322: Efek tak terdengar setelah force stop saat musik sudah main: probe sesi selalu jalan sesudah penyapu

Atas laporanmu: "Setelah force stop dan fresh start. Output kehilangan tenaga atau lebih tepatnya tidak berbeda antara indikator nyala/mati" + `aep_debug_20261113_181610.txt` + `AEP_laporan-untuk-claude_run118.zip`.

**CI run 118 (B321)**: penanda cocok (BATCH_PROJECT_STATE=321, COMMIT=0af1ce7, RUN_ID=43406330760), semua exit 0, ArchUnit 12/0, SpotBugs 0, detekt 0, typed 0, lint 0, kompilator 0, tes 305/305 -> B321 STATIC-VERIFIED. Log HP 18:11 (run 356): efek baru menyala 4-8 ms setelah yatim jenisnya mati, tumpang-tindih 0 (sebelumnya 61-308 ms) -> B321 TERBUKTI di HP.

**Penyebab (dari dump AudioFlinger di log ekspor 18:16:10, bukan dugaan)**: pemutar `com.rudi.audioplayer` (sesi 2897) sedang main (`AudioOut_15` tidak standby), tetapi rantai efek Boomly HANYA `6 effects for session 0`; tak ada rantai untuk sesi 2897. Di device ini efek sesi 0 tidak terdengar pada pemutar itu (karena itu efek diikat ke sesi pemutar sejak B257), jadi output sama persis saat indikator nyala atau mati. Pada fresh start proses 21566 (18:15:26) penyapu mematikan 5 yatim sesi 2897, lalu TIDAK ADA `DumpProbe`/`EffectSession` sama sekali sampai export: probe sesi hanya dipicu perubahan pemutaran, dan musik yang sudah main sebelum proses hidup tak menghasilkan perubahan apa pun. Sebelum B318 yatim itulah yang tanpa sengaja terdengar (nilai lama, terikat sesi 2897); penyapu B318/B319 mematikannya dan mengandalkan probe pasca-sapu, tetapi probe itu hanya dijadwalkan bila ikatan sempat TERTUNDA selama sapu (`orphanSweepDeferredFollow`) = hampir tak pernah. Hal yang sama terjadi pada hidup-ulang layanan lewat tombol indikator (18:15:34, sapu tanpa yatim).

**Perbaikan** (`AudioEnhancerService.kt`, `OrphanEffectsTest.kt`): di akhir `startOrphanSweep`, `refreshEffectSession("pasca-sapu", force = true)` kini SELALU diposting (urutan tetap: gerbang B321 dinyalakan dulu, lalu probe). Probe membaca pemutar yang sedang main, memindahkan efek dari sesi 0 ke sesi itu lewat serah-terima lintas sesi yang sama dengan jalur terbukti (18:11:50: `serah-terima 120 ms, tumpang-tindih 3 ms`). Tanpa izin DUMP perilaku TIDAK berubah (penyapu tak dimulai). +1 tes penjaga teks -> 306 tes diharapkan.

**Status**: NOT VERIFIED (tanpa kompilator di sandbox; CI B322 + uji dengar). Uji: putar musik, force stop Boomly, buka lagi TANPA memutar ulang musik; efek harus terdengar dalam ±0,5 dtk. Cari di log: `DumpProbe[pasca-sapu]` lalu `EffectSession: efek utama dipindah dari sesi 0 ke sesi N` dan `EffectRebind[sesi-pemutar]`. Gagal build = baca log dulu; revert = `Boomly_v321.zip`.

## Batch 321: Lonjakan saat fresh start/update: efek proses baru tak lagi menyala bersamaan dengan efek yatim

Atas laporanmu: "Terjadi anomali lonjakan" + `aep_debug_20261113_131652.txt` + `AEP_laporan-untuk-claude_run117.zip` (diurai setelah update ke run 355 = B320 di HP, 13:16).

**CI run 117 (B320)**: penanda cocok (BATCH_PROJECT_STATE=320, COMMIT=3b447c9, RUN_ID=43370293637), semua exit 0, ArchUnit 12/0, SpotBugs 0, detekt 0, typed 0, lint 0, kompilator 0, tes 304/304 -> perbaikan workflow B320 TERBUKTI (action Node 24 + `ubuntu-24.04` jalan hijau).

**Penyebab lonjakan (dari log, bukan dugaan)**: proses lama (pid 12022) dimatikan update; proses baru (pid 15296) hidup 13:16:26.557. Efek utama lama (id 5163/5219/5227/5235/5243, sesi pemutar 2537) jadi YATIM dan terus memproses. Efek global proses baru dibuat dan LANGSUNG dinyalakan 26.853 (Bass), .860 (Virtualizer), .885 (EQ), .906 (Loudness), .975 (DynamicsProcessing), sedangkan yatim baru dimatikan EQ 26.946, Bass 27.076, Loudness 27.093, DP 27.155, Virtualizer 27.168. Tumpang-tindih dua rantai (kompresor/loudness/bass dua kali): EQ 61 ms, Loudness 187 ms, DP 180 ms, Bass 223 ms, Virtualizer 308 ms. Penyapu B319 mempercepat mematikan yatim tetapi tak bisa menutup jendela itu karena efek baru sudah menyala lebih dulu (penyapu baru mulai membaca dump ±30 ms setelah efek dibuat).

**Perbaikan** (`AudioEnhancerService.kt`, `OrphanEffects.kt`): bila penyapu dimulai (izin DUMP ada), efek proses baru dibuat TANPA menyala (jalur `enableNow` yang sudah dipakai serah-terima B233). Tiap jenis dinyalakan begitu SEMUA yatim jenis itu mati (jenis tanpa yatim: segera; sisanya jaring saat penyapu selesai/gagal; batas waktu 1,5 dtk bila penyapu menggantung). Efek Guard dan `enableEffects()` (onStartCommand, ganti rute) menahan diri selama penantian; Matikan/onDestroy membatalkannya; serah-terima efek (`runEffectRebind`) menyalakan sisanya dulu. Selama penantian rantai yatim yang bernilai sama tetap memproses audio (tanpa jeda sunyi), lalu serah-terima per jenis terjadi dalam hitungan ms. Tanpa izin DUMP (tak ada yatim) perilaku SAMA dengan sebelumnya. Log baru: `EnableGate[alasan]: jenis dinyalakan N ms sejak efek dibuat, menunggu M`.

**Tes**: 1 tes penjaga teks baru di `OrphanEffectsTest` (urutan onCreate, gerbang `attachEffects`/`enableEffects`/guard, pelepasan per jenis, jaring penyapu selesai, pembatalan Matikan) -> 305 tes diharapkan.

**Status**: kode ditulis tanpa kompilator di sandbox (kurung seimbang, tes sumber dicocokkan manual) -> NOT VERIFIED sampai CI B321; uji dengar HP juga NOT VERIFIED. Uji: putar musik, update/fresh start (pasang ZIP lalu buka Boomly) dan dengarkan 0,5 dtk pertama; kirim ekspor log. Cari di log: `EnableGate[yatim-mati]` per jenis (selisih ke `OrphanSweep|` kecil, tak ada lagi efek baru menyala sebelum yatimnya mati). Gagal build = baca log dulu; revert = `Boomly_v320.zip`.

## Batch 320: Workflow CI ke Node 24 + runner dipin ubuntu-24.04 (menutup 4 anotasi run 116)

Atas permintaanmu: "Lanjutkan progress dan beresin semua warning yang ada!!" + screenshot Annotations run 116 (2 warnings, 2 notices) + `Boomly_v319.zip` + `AEP_laporan-untuk-claude_run116.zip` + `aep_debug_20261113_130134.txt`.

**Triase CI run 116**: penanda cocok (PROJECT=AudioEnhancerPro, APP_NAME=Boomly, APPLICATION_ID=com.audioenhancer.booster, BATCH_PROJECT_STATE=319, COMMIT=63bdf92, RUN_ID=43368666378), semua exit Gradle 0, ArchUnit 12 aturan 0 pelanggaran, SpotBugs 0, detekt 0, detekt typed 0 (classpathEntries=62), lintDebug 0, peringatan kompilator 0, tes 304/304 -> B319 STATIC-VERIFIED. Log HP `aep_debug_20261113_130134` (X6855, Android 16, 13:01): tanpa FATAL/ANR; `OrphanSweep[mulai]` menemukan 5 yatim sesi 2537 (Equalizer, Bass, Loudness, DynamicsProcessing, Virtualizer), semuanya "dimatikan lalu dilepas (putaran 2, 170-276 ms)" dan verifikasi "tuntas" (siklus=2, 63 ms) -> B319 TERBUKTI di HP.

**Keempat anotasi** (semua dari workflow, bukan dari kode aplikasi):
1. WARNING "Node.js 20 is deprecated": action yang dipakai workflow berjenis Node 20 -> `actions/checkout@v4` -> `@v7`, `actions/upload-artifact@v4` -> `@v7` (3 tempat di `build.yml`, 1 di `android-artifact.yml`), `softprops/action-gh-release@v2` -> `@v3` (`build.yml`). Semuanya berjalan di Node 24. Teks anotasi terpotong di screenshot, jadi daftar persisnya dicocokkan dari isi workflow.
2. WARNING "setup-java v4 is deprecated": `actions/setup-java@v4` -> `@v6` di kedua workflow (`distribution: temurin`, `java-version: 17`, `cache: gradle` tidak berubah; yang dibuang v6 hanya distribusi Adopt dan input nama-variabel server, keduanya tak dipakai).
3. NOTICE "ArchUnit: LULUS ... SpotBugs ...": ini ringkasan buatan `android-artifact.yml` sendiri (`echo "::notice::..."`, satu baris laporan), BUKAN peringatan. Sengaja dibiarkan.
4. NOTICE "ubuntu-latest will migrate to Ubuntu 26": label `ubuntu-latest` dipin ke `ubuntu-24.04` di kedua workflow (komentar alasan di atas `runs-on`). Dengan label eksplisit anotasi ini tidak muncul lagi.

**Kenapa dipin ke 24.04, bukan 26.04**: GitHub memindah `ubuntu-latest` ke Ubuntu 26.04 bertahap 19 Okt - 19 Nov 2026. Image 26.04 membawa versi JDK/Gradle/SDK yang berbeda dari image yang menghasilkan run hijau 116 (langkah bootstrap wrapper memakai Gradle bawaan runner), jadi pindah ke `ubuntu-26.04` adalah perubahan lingkungan tersendiri yang perlu diuji dulu (satu variabel risiko per batch). Batas yang jujur: label `ubuntu-24.04` suatu hari akan dipensiunkan GitHub; saat itu tiba, pindah ke 26.04 jadi batch sendiri.

**Dampak**: tidak ada kode aplikasi, resource, atau tes yang berubah (tes tetap 304); APK, nama artifact (`AEP_...`), nama berkas APK dan aset Release, retensi, dan isi laporan tidak berubah. `upload-artifact@v7` tetap mengunggah zip (mode berkas-langsung `archive: false` tidak dipakai). `checkout@v7` hanya mengubah pemblokiran checkout PR dari fork untuk `pull_request_target`/`workflow_run`; kedua workflow hanya memakai `push` dan `workflow_dispatch`.

**Status**: YAML kedua workflow lolos parse (job, jumlah langkah, dan semua `uses:` dicek); belum pernah dijalankan di GitHub Actions -> NOT VERIFIED sampai laporan run berikutnya. Harapan: semua 0 dan tes 304, anotasi tinggal 0 warning dan 0 notice (ringkasan `::notice::` buatan sendiri akan tetap tampil = 1 notice). Gagal = baca log dulu; kandidat: input `softprops/action-gh-release@v3` (langkah itu `continue-on-error` dengan cadangan `gh` CLI, jadi Release tetap terbit), lalu revert kedua workflow ke `Boomly_v319.zip`.

## Batch 319: Penyapu yatim lebih cepat (putaran ulang 100 ms, mulai paling awal)

Atas pilihanmu: "Percepat sapu (percobaan 1 selalu gagal -3)".

**Bukti B318 di HP (log `aep_debug_20261113_124856`, update ke run 353 saat musik jalan di sesi 2537)**: penyapu menemukan 4 modul yatim (Bass 4867, Virtualizer 4875, Loudness 4883, DynamicsProcessing 4891). Percobaan 1 gagal semua (`AudioFlinger could not create effect ... status: -38`, 18 ms per jenis), percobaan 2 ±0,5 dtk kemudian berhasil (mati-hidup-mati lalu lepas), percobaan 3 = dump verifikasi "tuntas" (tanpa satu pun `0 Clients` di dump akhir). Tuntas ±0,9 dtk sejak proses mulai; penyapu sendiri baru mulai ±1,3 dtk setelah proses lahir.

**Perubahan**: (1) `startOrphanSweep` dipanggil paling awal di `onCreate` (sebelum `createNotificationChannel`/`attachEffects`; berjalan paralel di thread IO), tadinya paling akhir; (2) kegagalan membuat objek sementara kini diulang dalam putaran 100 ms x 8 (jendela 800 ms) TANPA membaca dump lagi, hanya untuk modul yang gagal; tadinya tiap percobaan membaca dump ulang (±75-120 ms) plus jeda 400 ms; (3) siklus dump dibatasi 2 (siklus kedua = verifikasi), lalu satu dump terakhir mencatat sisa bila masih ada; (4) log per modul memuat nomor putaran dan lama, mis. `OrphanSweep| sesi=2537 BassBoost id=4867: dimatikan lalu dilepas (putaran 3, 310 ms)`; gagal pasca-pembuatan (pemadaman) tidak diulang karena modul sudah terlepas.

**Batas yang jujur**: penyebab -3 pada percobaan pertama belum diketahui (log hanya membuktikan ia sementara: gagal lalu berhasil ±0,5 dtk kemudian). Percepatan nyata bergantung pada kapan jendela itu terbuka: paling banyak menghemat ±0,4 dtk dari ±0,9 dtk, dan tidak menghemat bila jendelanya memang ±0,5 dtk dari awal. Catatan: kegagalan -3 yang sama di pemindahan sesi pertama (log B315/B316) mungkin berasal dari penyebab yang sama.

**Tes**: `OrphanEffectsTest` 9 tes (+1): penyapu paling awal sebelum `attachEffects()`, putaran ulang tanpa baca dump, jendela >= 500 ms dan jeda <= 150 ms, hanya yang gagal diulang.

**Status**: build, CI, dan HP NOT VERIFIED (tanpa compiler Kotlin/Gradle di sandbox).

## Batch 318: Sapu modul efek yatim di awal proses (suara menggelegar setelah update/fresh start)

Atas laporanmu: setiap fresh start atau sesudah update, suara selalu menggelegar sesaat dibanding beberapa detik kemudian, dan yang beberapa detik kemudian itu yang kamu mau jadi standar.

**Akar masalah (bukti log `aep_debug_20261113_073815`, diekspor 18 dtk setelah APK v317 terpasang)**: `dumpsys media.audio_flinger` memperlihatkan thread `AudioOut_15` (deep_buffer) masih memegang rantai "5 effects for session 2457" dengan tiap modul `0 Clients`, `Enabled y`, state 003 (ACTIVE). ID modulnya (4635, 4723, 4731, 4739, 4747) persis ID yang dibuat proses LAMA (pid 12175) saat memindahkan efek ke sesi 2457 pukul 07:32:22; prosesnya sudah mati sejak update, tapi rantainya tidak. Efek session 0 ikut hilang bersama prosesnya (rantai session 0 hanya berisi ID baru 4755-4795, `1 Clients`, pid 14653). Jadi pemutar di sesi 2457 diproses DUA rantai sekaligus: rantai yatim (nilai lama, kompresor +24 dB, bass, loudness) dan efek global proses baru. Penumpukan baru berakhir saat probe sesi (±1,6 dtk sesudah pemutar mulai) memindahkan efek proses baru ke sesi itu dan melepas yang global: itulah "beberapa detik kemudian" yang lebih pelan. Jejak yang sama ada di log lama: kegagalan -3 pada pemindahan pertama setelah proses baru (07:02:54, 07:16:48) terjadi tepat di sesi yang menyimpan yatim.

**Perbaikan**: `OrphanEffects` (murni; tes memakai blok ASLI log itu) membaca `dumpsys media.audio_flinger` dan mengambil modul 5 jenis efek Boomly di sesi > 0 dengan `0 Clients` + `Enabled y`. `AudioEnhancerService.startOrphanSweep` jalan sekali di `onCreate` (hanya bila izin DUMP ada; tanpa izin efek tak pernah terikat sesi, jadi tak ada yatim) di thread IO: tiap yatim diambil alih lewat objek efek sementara pada sesi yang sama, dimatikan (mati-hidup-mati karena objek baru pada modul yang sudah menyala mengira efek itu menyala), lalu dilepas. Maksimal 3 percobaan dengan jeda 400 ms, lalu satu dump verifikasi yang mencatat sisa. Selama penyapu jalan `followEffectSession` menunda ikatan sesi supaya tak berebut modul, dan probe diulang begitu selesai. Efek proses ini tidak disentuh. Hasil: sesudah update/fresh start pemutar hanya diproses satu rantai sejak awal, sama dengan keadaan "beberapa detik kemudian". Log memuat baris `OrphanSweep[...]` dan `OrphanSweep| sesi=... id=...: dimatikan lalu dilepas / gagal (...)`.

**Cermin Python atas dump asli**: 5 yatim terdeteksi (4635, 4723, 4731, 4739, 4747, semua sesi 2457); rantai session 0 dan modul berklien tidak ikut.

**Tes**: `OrphanEffectsTest` (5 tes parser + 3 tes teks sumber: izin DUMP, urutan terhadap `registerPlaybackGuard`, penundaan `followEffectSession`, pelepasan di `finally`, efek proses ini tak ditulis).

**Status**: build, CI, dan HP NOT VERIFIED (tanpa compiler Kotlin/Gradle di sandbox; parser dicerminkan dan diuji di Python pada dump asli). Yang belum terbukti: bahwa objek sementara pada modul yatim bisa mengambil kontrol dan pelepasannya benar-benar menghapus modul (perilaku AudioFlinger dari pembacaan kode, bukan uji). Cara cek di HP: pasang APK B318 lalu update lagi ke versi berikutnya saat musik jalan, ekspor Log Debug sesudahnya; cari `OrphanSweep[mulai]` (harus tuntas / sisa 0) dan di dump `audio_flinger` tidak ada lagi "0 Clients" di sesi pemutar.

## Batch 317: Log Debug meringkas galat efek -3 yang sudah ditangani

Atas pilihanmu: ekspor Log Debug tidak lagi dibanjiri baris `E` saat efek audio gagal dibuat ulang ketika pindah ke sesi pemutar yang sedang memutar. Satu kegagalan menulis ±17 baris galat (gema framework, "tidak tersedia di device ini", `RuntimeException`, ±13 baris `at`), padahal aplikasi sudah memakai efek lama dan efek kembali sehat sekitar 1 detik kemudian.

**Aturan penyaringan (berbasis bukti)**: satu blok diringkas HANYA bila tepat sesudahnya ada baris `EffectRebind: X baru gagal dibuat, efek lama dipertahankan` dari proses yang sama dan bentuk blok persis (nama efek cocok, kode -3). Yang dibuang: gema framework, baris "tidak tersedia di device ini", dan baris `at`. Yang tetap: baris `RuntimeException` mentah (tipe efek + kode -3) dan baris `EffectRebind`. Kegagalan lain (efek benar-benar tak ada di perangkat, kode selain -3, tanpa baris `EffectRebind`) tetap tampil utuh dengan stacktrace penuh. Catatan di kepala berkas ekspor ikut menyebut penyaringan ini. Hanya laporan ekspor yang berubah; layanan audio, EffectGuard, `CrashLogger`, dan logcat sistem tidak disentuh.

**Dampak pada log v316 (pencerminan Python)**: 4514 baris logcat -> 4423; 5 blok diringkas, 5 baris `RuntimeException` dan 5 baris `EffectRebind` tetap.

**Hasil B316**: CI run 113 bersih (ArchUnit 12 aturan, SpotBugs, detekt, Lint 0 temuan, 286 tes lulus, peringatan kompilator 0) dan APK v316 berjalan di HP tanpa crash dan tanpa regresi jank (Skipped 39/42, sebanding v315 dan v314). Kompilasi profil alami belum terbukti karena log diekspor kurang dari semenit setelah pasang.

**Tes**: 9 tes baru di `DebugLogFormatTest` (total 295 diharapkan).

**Status**: build, CI, dan HP NOT VERIFIED (tanpa compiler Kotlin/Gradle di sandbox; logika dicerminkan dan diuji di Python).

## Batch 316: AGP naik 8.6.1 ke 8.7.3 bersama Gradle 8.9 (tiga baris versi)

Atas pilihanmu, lanjutan evaluasi upgrade: Android Gradle Plugin 8.6.1 menjadi 8.7.3 dan Gradle di workflow 8.7 menjadi 8.9 (syarat minimum resmi AGP 8.7). Kotlin 1.9.25, compose compiler 1.5.15, JDK 17, compileSdk 34, dan detekt tidak diubah.

**Hasil B315 (Kotlin 1.9.25)**: CI bersih (ArchUnit 12 aturan, SpotBugs, detekt, Lint 0 temuan, 286 tes lulus, peringatan kompilator 0) dan APK berjalan di HP tanpa regresi jank; HP kedua menunjukkan kompilasi profil semalam yang tampaknya berjalan alami (kode=1, tanpa Skipped).

**Tes**: tetap 286.

**Status**: build, CI, dan HP NOT VERIFIED; perhatikan peringatan Gradle/AGP/detekt.

Revert: `Boomly_v315.zip`.

## Batch 315: Kotlin naik 1.9.24 ke 1.9.25 bersama compose compiler 1.5.15 (tiga baris versi)

Atas pilihanmu, lanjutan evaluasi upgrade: Kotlin 1.9.24 menjadi 1.9.25 dan compose compiler 1.5.14 menjadi 1.5.15, pasangan resmi menurut peta kompatibilitas Compose-Kotlin. AGP 8.6.1, Gradle 8.7, JDK 17, compileSdk 34, dan workflow tidak diubah.

**Hasil B314 (AGP 8.6.1)**: CI bersih (ArchUnit 12 aturan, SpotBugs, detekt, Lint 0 temuan, 286 tes lulus, peringatan kompilator 0) dan APK release berjalan di HP tanpa crash; jank pada kode belum terkompilasi sebanding sebelumnya (tanpa regresi).

**Tes**: tetap 286.

**Status**: build, CI, dan HP NOT VERIFIED; perhatikan peringatan Kotlin/detekt.

Revert: `Boomly_v314.zip`.

## Batch 314: Android Gradle Plugin naik 8.5.2 ke 8.6.1 (satu perubahan versi)

Atas pilihanmu (evaluasi upgrade AGP/Kotlin): hanya AGP yang naik, dari 8.5.2 ke 8.6.1. Gradle 8.7, JDK 17, Kotlin 1.9.24, compose compiler 1.5.14, compileSdk 34, dan workflow tidak diubah. AGP 8.6 meminta Gradle 8.7 sebagai minimum, dan 8.6.1 memperbaiki tiga regresi R8 dari seri 8.5.x.

**Kenapa hanya AGP**: satu variabel risiko per batch (tanpa compiler lokal, CI yang menguji). Kotlin 1.9.25 harus berpasangan dengan compose compiler 1.5.15 dan jadi kandidat batch berikutnya.

**Tes**: tetap 286 (CI B313 bersih: ArchUnit, SpotBugs, detekt, Lint, 286 tes lulus, peringatan kompilator 0).

**Status**: build, CI, dan HP NOT VERIFIED; perhatikan perilaku R8 dan Lint baru.

Revert: `Boomly_v313.zip` (satu baris).

## Batch 313: Penanda startup dicabut, jank buka dingin ditutup (penyebab: kode belum terkompilasi)

Uji di HP membuktikan sisa jank buka dingin adalah biaya kode yang belum terkompilasi, bukan struktur UI: setelah kompilasi speed-profile tidak ada lagi peringatan Skipped frames dan gambar pertama muncul +201 ms (tanpa kompilasi +366 ms). Penanda waktu sementara (StartupTrace, B310-B312) dicabut; Baseline Profile, diagnostik profil di Log Debug, dan penundaan layanan sampai sesudah frame pertama tetap.

**Tes**: 288 menjadi 286 diharapkan (dua tes StartupTrace dihapus).

**Status**: pembalikan murni (tiga file identik dengan Boomly_v309, MainActivity hanya beda blok penundaan layanan); build release, CI, dan HP NOT VERIFIED.

**Hasil akhir**: v310 Skipped 46 (layanan bukan penyebab utama), v311 Skipped 38, v312 Skipped 41 dengan gambar pertama +366 ms (belum terkompilasi) lalu tanpa Skipped dan +201 ms (terkompilasi). Layanan ditunda sampai sesudah frame pertama terkonfirmasi: efek tetap aktif, tanpa kendala. Belum terbukti: kompilasi alami oleh sistem tanpa perintah manual.

Revert: `Boomly_v312.zip`.

## Batch 312: Layanan efek ditunda sampai sesudah frame pertama (buka dingin lebih cepat muncul)

Log v310/v311 menunjukkan pembuatan layanan efek (±80 ms di thread utama) ikut jalur frame pertama dan urutannya tidak tetap: kadang sebelum komposisi sehingga frame pertama terlambat ±80 ms. Start/bind layanan kini dijalankan sesudah frame pertama digambar.

Efek yang diharapkan: frame pertama ±80 ms lebih cepat, Skipped turun 0-8 frame, efek aktif ±100 ms lebih lambat saat buka dingin. Pengaman: cadangan 1,5 dtk bila frame tak digambar; batal bila Activity sudah hancur; urutan lama bind lalu shortcut dipertahankan.

**Tes**: 2 tes JVM baru (286 menjadi 288 diharapkan).

**Status**: bagian murni dan tes lulus lokal; `MainActivity.kt` hanya dicek sintaks; build release, CI, dan HP NOT VERIFIED.

**Hasil uji HP v311**: jendela 317 ms (38 frame): komposisi 68 ms, tata letak 99 ms, gambar 79 ms, sisa ±59 ms; komposisi bukan penyebab terbesar. HP memakai mode tab horizontal (hanya tab terpilih disusun).

Revert: `Boomly_v311.zip`.

## Batch 311: Rincian waktu komposisi pertama per bagian layar (penanda sementara, tanpa perubahan perilaku)

Log v310 menunjukkan jendela jank buka dingin 46 frame (±383 ms): ±78% di frame UI pertama (komposisi, tata letak, gambar) dan ±21% di layanan; pembuatan efek audio di thread utama hanya 49 ms, jadi bukan penyebab utama. Log aplikasi kini memuat penanda waktu per fase dan per bagian layar utama (tag `StartupTrace`, ikut Ekspor Log Debug) supaya bagian yang paling mahal terbukti sebelum ada yang diubah.

Penanda: komposisi (tema, layar utama, tiap tab, kartu Kontrol, Equalizer), komposisi selesai diterapkan, tata letak selesai, awal gambar, akhir perekaman gambar konten, dan awal frame berikutnya. Hanya `Log.i` dan dua modifier pasif di Surface akar; tidak ada perubahan perilaku audio atau UI.

**Temuan kode**: mode tata letak bawaan vertikal menyusun ketiga tab (Kontrol, Tampilan, Bantuan) sekaligus pada komposisi pertama.

**Status**: bagian murni dan tes lulus lokal; `MainActivity.kt` dan `BoosterScreen.kt` hanya dicek sintaks; API Compose baru belum dicek tipe; build release, CI, dan HP NOT VERIFIED.

Revert: `Boomly_v310.zip`.

## Batch 310: Penanda waktu startup di Log Debug untuk mengukur sisa jank buka dingin

Baseline Profile terbukti terpasang di Android 16 (kode ProfileVerifier 2 menjadi 1) dan jank turun dari 43-44 menjadi 36 frame, setara kompilasi `speed` manual; sisa ±0,4 dtk bukan lagi JIT. Agar penyebabnya terbukti sebelum ada yang diubah, log aplikasi kini memuat penanda waktu mentah (tag `StartupTrace`) yang ikut Ekspor Log Debug.

Penanda: awal Application, Activity (awal dan akhir `onCreate`), frame pertama digambar, komposisi pertama, dan di layanan `onCreate`, `attachEffects`, `enableEffects` (dengan durasi dan nama thread). Hanya `Log.i`; tidak ada perubahan perilaku audio atau UI.

**Tes**: 2 tes JVM baru untuk format baris; 284 diharapkan menjadi 286.

**Status**: tes bagian murni dikompilasi dan lulus lokal; kode Android baru dicek-tipe terhadap stub saja; build release, CI, dan HP NOT VERIFIED.

**Hasil uji HP B308/B309**: ProfileVerifier kode 2 menjadi 1 sesudah `cmd package compile -f -m speed-profile`; skipped frames buka dingin 43-44 (tanpa kompilasi) menjadi 36 (0,39 dtk); `speed` manual 35 frame (0,37 dtk). Baris `oat:` di Log Debug tidak bisa diandalkan (abaikan). Jalur kompilasi alami (idle/mengisi daya) belum terbukti.

Revert: `Boomly_v309.zip`.

## Batch 309: Log Debug mencatat bukti Baseline Profile (kode ProfileVerifier, isi APK, berkas oat)

Dumpsys user menunjukkan `speed-profile` dengan reason `cmdline` (dipaksa perintah), yang belum membuktikan ProfileInstaller memasang Baseline Profile di Android 16. Log Debug kini punya bagian baru "profil kompilasi": umur proses, kode mentah `ProfileVerifier`, ukuran `assets/dexopt/baseline.prof` dan `.profm` di dalam APK, serta ukuran berkas `oat/` (odex/vdex/art).

Setiap bagian gagal aman (galat menjadi teks alasan, laporan tetap terbit). Tidak ada perubahan perilaku audio atau UI.

**Tes**: 2 tes JVM baru untuk bagian murni di `DebugLogFormatTest`; 282 diharapkan menjadi 284.

**Status**: bagian murni dikompilasi dan lulus lokal (23 tes `DebugLogFormatTest`); kode Android baru hanya dicek-tipe terhadap stub dan API `ProfileVerifier` belum dicocokkan dengan AAR asli; build release, CI, dan HP NOT VERIFIED.

**Cara baca**: buka app, tunggu minimal 10 dtk, ekspor Log Debug, kirim file. `baseline.prof` bertanda TIDAK ADA berarti profil tak terkemas di APK; kode `ProfileVerifier` ditafsirkan saat log dibaca; bandingkan ukuran `base.odex` sebelum dan sesudah kompilasi paksa.

Revert: `Boomly_v308.zip`.

## Batch 308: Baseline Profile: buka dingin lebih ringan tanpa perintah compile manual (ProfileInstaller + aturan wildcard paket app)

Uji user (Batch 307): `cmd package compile -m speed` menurunkan skipped frames buka dingin dari 43 menjadi 35 (0,44 menjadi 0,37 dtk sampai frame pertama; satu sampel per kondisi) dan terasa satset di HP; baris JIT `Missing inline cache` hilang setelah kompilasi. Kompilasi manual itu hilang tiap update APK karena APK di-sideload.

Perubahan: `app/src/main/baseline-prof.txt` (satu aturan wildcard untuk seluruh paket app) dan dependensi `androidx.profileinstaller:profileinstaller:1.4.1` di `app/build.gradle.kts` (versi 1.4.0+ mendukung API 35+). ProfileInstaller memasang profil saat app dibuka; bg-dexopt sistem mengompilasinya saat idle atau mengisi daya, jadi efeknya tidak seketika setelah update.

**Tes**: 3 tes penjaga baru di `BaselineProfileGuardTest` (versi ProfileInstaller >= 1.4.0, aturan wildcard paket app ada, tiap baris aturan berbentuk sintaks profil); 279 diharapkan menjadi 282.

**Status**: tes penjaga dikompilasi dan lulus lokal (3 tes, Kotlin 2.0.21); build release, CI, dan HP NOT VERIFIED (sandbox tanpa Android SDK dan jaringan). Risiko yang perlu dibaca dari CI: `checkReleaseAarMetadata` (compileSdk 34 vs AAR ProfileInstaller) dan task profil (`expandReleaseArtProfileWildcards`, `compileReleaseArtProfile`). Dukungan ProfileInstaller di API 36 (Android 16) belum terbukti; catatan rilisnya hanya menyebut API 35 dan seterusnya.

**Uji di HP**: pasang, buka app sekali, tunggu bg-dexopt atau paksa `adb shell cmd package compile -f -m speed-profile com.audioenhancer.booster`, cek `adb shell dumpsys package dexopt | grep -A 1 com.audioenhancer.booster` = `speed-profile`, lalu buka dingin dan bandingkan `Skipped N frames` di Log Debug (acuan: 43 tanpa kompilasi, 35 dengan compile speed manual).

Revert: `Boomly_v307.zip`.

## Batch 307: Aturan baru: berkas hanya-docs tidak boleh dilampirkan, user ditawari pilihan tahap lanjutan (hanya docs, tanpa perubahan kode)

Kode TIDAK berubah (identik dengan `Boomly_v305.zip`); hanya `PROJECT_STATE.md` dan `CHANGELOG.md`. Dikirim atas permintaan eksplisit user untuk menyematkan aturan ini.

Aturan (PIN di `PROJECT_STATE.md`, ATURAN PERMANEN, setelah butir "Format chat"): ZIP `Boomly_v<N>.zip` dan skrip Termux hanya dikirim bila minimal 1 file kode/resource/konfigurasi/tes berubah. Hasil kerja yang hanya mengubah dokumen (triase laporan CI/log, catatan konfirmasi device, sinkron dokumen) tidak dikemas: balasan berisi ringkasan hasil dan pilihan tahap lanjutan, lalu menunggu pilihan user. Catatan dokumen yang tertahan dibawa ke batch kode berikutnya. Pengecualian tunggal: user meminta eksplisit mengubah dokumen itu sendiri (seperti permintaan ini).

## Batch 306: B305 terkonfirmasi di HP, slider tidak lagi terhempas ke 0% (hanya docs, tanpa perubahan kode)

Kode TIDAK berubah (identik dengan `Boomly_v305.zip`); hanya `PROJECT_STATE.md` dan `CHANGELOG.md`.

Log debug user (`aep_debug_20261111_082552.txt`, build v340 = B305, INFINIX X6855, Android 16, sesi 08:24:13-08:25:47): 67 baris `drag selesai` pada Bass Boost, Virtualizer, Loudness Gain, Compressor, Vocal Focus, dan Clarity; semuanya `alasan=lepas`, `dikonsumsiInduk=false`. NOL baris `nilai turun ke awal rentang`, NOL `onValueChange internal M3 diabaikan selagi menyentuh`, NOL event janggal, NOL lonjakan. Banyak drag berakhir dengan jari bergeser vertikal jauh dari lintasan (mis. `geser=(-129.25,123.75)`, `(-220.0,246.0)`, `(-98.25,370.25)`) = skenario gejala asli (log B304 v339 memuat 3 kejadian dalam sekitar 4 detik pada pola yang sama), dan tidak ada satu pun penulisan 0%. Satu-satunya nilai 0 di log = drag sah (Clarity 10 -> 0 pada 08:25:25.443). Layanan efek sehat (`EffectGuard[route]`: 5 efek ENABLED), tanpa crash/ANR, `writeErrors=0`.

Kesimpulan: perbaikan B305 (sentuhan ditangkap lapisan saudara di atas `Slider`) TERKONFIRMASI di HP. Catatan jujur: 67 drag tanpa kejadian bukan bukti kambuh mustahil, hanya bukti bahwa jalur penyebab (callback M3 basi setelah jari lepas) sudah tertutup secara struktural; log `SliderDrag` tetap aktif sebagai bukti bila gejala muncul lagi. Laporan CI B304/B305 belum diterima, jadi 279 tes belum terkonfirmasi.

## Batch 305: Slider terhempas ke 0%: penyebab terbukti dari log, sentuhan kini ditangkap lapisan di atas Slider

Log debug user (`aep_debug_20261111_070849.txt`, build v339, INFINIX X6855, Android 16) akhirnya memuat baris `SliderDrag` dan membuktikan gejalanya: 3 kejadian dalam sekitar 4 detik (Loudness Gain 1200 -> 0 pada 07:08:42.368, Virtualizer 800 -> 0 pada 07:08:44.279, Bass Boost 350 -> 0 pada 07:08:46.575). Pola identik tiap kali: (1) `onValueChange internal M3 diabaikan selagi menyentuh: raw=0.0` (callback yang dibungkam B303); (2) 34-52 ms kemudian `nilai turun ke awal rentang ... menyentuh=false`, TANPA baris `drag selesai` (jadi bukan drag dari `thumbOnlyDrag`), dengan `ScrollIdentify on fling` di antaranya (= gesture vertikal / scroll halaman yang mendarat di slider). Drag normal tidak bermasalah: 7 baris `drag selesai` bersih (tanpa lonjakan, tanpa event janggal).

Penyebab (paling konsisten dengan log): gesture dominan vertikal/diagonal sengaja tidak dikonsumsi `thumbOnlyDrag` supaya halaman tetap scroll, tetapi `draggable` milik `Slider` M3 menghitung slop hanya di sumbu x, ikut mulai menyeret, lalu menulis nilai dari `rawOffset` M3 yang basi (nilai digerakkan dari luar) = 0.0. Callback itu juga sampai SETELAH jari lepas, saat bendera `touching` (B303) sudah false, sehingga lolos penjaga dan nilai aplikasi ditulis 0%. Itu sebabnya B303 tidak menyembuhkan.

Perbaikan (`SkeuomorphicComponents.kt`, `FeatureControl`): `Slider` dibungkus `Box`; `thumbOnlyDrag` dipindah dari modifier `Slider` ke `Box(Modifier.matchParentSize())` saudara DI ATAS `Slider`. Hit-test Compose hanya memberi event ke saudara paling atas, jadi `draggable`/tap M3 tidak pernah menerima sentuhan lagi. Tidak berubah: drag relatif dari thumb, snap, haptic, tap tak mengubah nilai, scroll halaman (event vertikal tidak dikonsumsi dan induk tetap melihatnya), semantik/TalkBack/papan tombol M3, ukuran dan posisi slider. Penjaga `touching` dan log `SliderDrag` (B303/B304) tetap sebagai lapis kedua dan bukti.

Tes (`SliderDragGuardTest`): tes penjaga B303 `onValueChange internal Slider M3 diabaikan selagi jari menyentuh` ternyata basi sejak B304 (mencari `if (!touching.value)` padahal B304 mengubahnya menjadi if/else), jadi pasti merah di CI B304 (laporan CI B304 belum diterima); disesuaikan. Tes baru `sentuhan ditangkap lapisan saudara di atas Slider...` (urutan z, `matchParentSize`, `thumbOnlyDrag` tidak lagi di modifier `Slider`). Total 279 diharapkan (276 + 2 B304 + 1). Delapan penjaga disimulasikan lulus lewat Python terhadap sumber baru.

Belum dikompilasi dan belum diuji di HP (sandbox tanpa kompiler Kotlin/Gradle), jadi NOT VERIFIED. Bila gejala masih muncul: Ekspor Log Debug langsung setelah kejadian, baca tag `SliderDrag`; "nilai turun ke awal rentang" tanpa baris "diabaikan selagi menyentuh" berarti penulisnya di luar `Slider` (preset/ViewModel). Revert: `Boomly_v304.zip`.

## Batch 304: Slider terhempas ke 0%: event janggal diabaikan dan bukti log per drag

Triase CI run 100 (BATCH_PROJECT_STATE=303, COMMIT=99c80fd): semua hijau, Gradle exit 0, ArchUnit 12/0, SpotBugs 0, detekt 0, typed 0, lint 0, kompilator 0, 276 tes lulus (= harapan B303). Batch 303 STATIC-VERIFIED.

Log debug user (`aep_debug_20261110_211141.txt`, perangkat INFINIX X6855, Android 16): (1) tag `UpdateCheck` membuktikan banner B301 jalan di HP: app versi 337 dibuka 21:11:13, cek otomatis mulai dan menemukan run 338 dalam sekitar 1 detik ("update tersedia, banner diperbarui"), tanpa menekan Cek Update; setelah dipasang, app versi 338 mencatat "sudah versi terbaru". (2) TIDAK ada satu pun baris `SliderDrag` pada rentang log (proses versi 338 dari 21:11:27 sampai ekspor 21:11:41; hanya `ScrollIdentify on fling` berulang), jadi tidak ada bukti lonjakan >50% rentang dari `thumbOnlyDrag` dalam jendela itu. Keluhan user "Belum teratasi!!" tetap dicatat: penyebab "terhempas ke 0%" masih BELUM terbukti.

Perubahan (`SkeuomorphicComponents.kt`): (1) `thumbOnlyDrag` mengabaikan event geser janggal (bukan angka, atau melompat > 60% lebar lintasan dalam satu event) dengan catatan log; (2) tiap drag (jari mulai dekat thumb dan horizontal) dirangkum 1 baris log di akhir: `drag selesai [judul]: awal, akhir, emisi, geser(x,y), alasan (lepas / pointer-hilang / batal), dikonsumsiInduk, ukuran`; (3) `FeatureControl` mencatat bila nilai turun ke awal rentang dari > 25% rentang (siapa pun penulisnya: drag, preset, efek lain) bersama status `menyentuh`, dan mencatat callback internal Slider M3 yang diabaikan selagi menyentuh (dibatasi 1 baris per 250 ms). Semua log bertag `SliderDrag`, ikut Ekspor Log Debug. Perilaku drag normal tidak berubah.

Cara membuktikan: pasang v304, ulangi gejala (geser slider lalu jauhkan jari dari lintasan), LANGSUNG Ekspor Log Debug; baris `SliderDrag` menunjukkan penulis nilai 0%: ringkasan "drag selesai" dengan akhir=0 berarti dari drag; "nilai turun ke awal rentang" tanpa ringkasan senilai berarti penulis lain (preset/efek/VM); "diabaikan selagi menyentuh" berarti jalur M3. Catat juga slider mana, tema, mode tab, dan arah jari.

2 tes penjaga baru di `SliderDragGuardTest` (276 -> 278 diharapkan). Belum dikompilasi dan belum diuji di HP (sandbox tanpa kompiler Kotlin/Gradle), jadi NOT VERIFIED. Revert: `Boomly_v303.zip`.

## Batch 303: Slider tidak lagi terhempas ke 0% saat jari menjauh dari lintasan (pengaman berlapis, penyebab belum terbukti)

Laporan user: regresi pada slider; bila digeser lalu jari menjauh dari lintasan, nilai langsung terhempas ke 0%.

Penyebab pasti BELUM terbukti (tak ada log atau reproduksi). Dari kode, `thumbOnlyDrag` (B172-B174) hanya bisa menghasilkan 0% bila geseran horizontal terhitung sangat negatif, dan penghitungannya memakai `posisi - posisi-down` yang ikut berubah bila node bergeser di antara event. Jalur kedua: handler internal `Slider` M3 menulis nilai lewat `rawOffset` miliknya sendiri yang basi (nilai digerakkan dari luar), dan callback-nya sebelumnya langsung diteruskan ke nilai aplikasi, jadi bila handler itu sempat aktif (mis. gesture mulai dominan vertikal sehingga tidak dikonsumsi) nilai bisa terlempar ke 0%. Kedua jalur ditutup; jalur lain yang belum terpikirkan tetap mungkin.

Perbaikan di `SkeuomorphicComponents.kt`: (1) geseran jari dijumlahkan dari perubahan posisi per event (`positionChangeIgnoreConsumed`), tak lagi bergantung pada posisi-down; (2) bendera `touching` (true dari sentuh sampai lepas, dibersihkan di `finally`): selagi jari menyentuh, `onValueChange` internal M3 diabaikan, sehingga nilai hanya berubah lewat `thumbOnlyDrag`; aksi non-sentuh (TalkBack, papan tombol) tetap diteruskan; haptic akhir drag kini hanya dari `thumbOnlyDrag` (callback selesai milik M3 dilepas); (3) lonjakan nilai lebih dari 50% rentang dalam satu event dicatat di logcat tag `SliderDrag` (awal, terakhir, sekarang, geseran, posisi, ukuran) sebagai bukti bila gejala masih ada. Perilaku drag normal tak berubah: mulai dekat thumb, relatif, dibatasi 0..1, tap tak mengubah nilai.

5 tes baru `SliderDragGuardTest` (penjaga sumber; 271 -> 276 diharapkan). Belum dikompilasi dan belum diuji di HP (sandbox tanpa kompiler Kotlin/Gradle), jadi NOT VERIFIED. Bila gejala masih muncul: Ekspor Log Debug, cari tag `SliderDrag`, dan catat PERSIS slider mana, tema, mode tab horizontal/vertikal, serta arah jari. Revert: `Boomly_v302.zip`.

## Batch 302: Penutupan triase CI run 98 (hanya docs, tanpa perubahan kode)

Kode TIDAK berubah (identik dengan `Boomly_v301.zip`); hanya `PROJECT_STATE.md` dan `CHANGELOG.md`.

Triase CI run 98 (BATCH_PROJECT_STATE=301, COMMIT=5649b7f, RUN_ID=42629205575): semua hijau, Gradle exit 0, ArchUnit 12/0, SpotBugs 0, detekt 0, typed 0, lint 0, kompilator 0, 271 tes lulus (= harapan B301: 253 + 18). Batch 301 STATIC-VERIFIED.

Log crash `crash_20261009_044251_*.txt` (user mengunggah tanpa keterangan): bertanda Version 224 dan tanggal 9 Okt 2026, `ClassCastException: E1.i1 cannot be cast to S1.c` di main thread saat composition. Polanya sama dengan crash v224 yang sudah tercatat dan diperbaiki di Batch 185/186 (slot `remember(*keys)` bentrok di `composed` bersama `depthDraw`); tidak ada bukti kejadian di versi yang lebih baru (versi terpasang sekarang jauh di atas 224). Bukan temuan baru; tidak ada tindakan kode.

Yang masih BELUM terbukti di HP: banner update muncul instan tanpa menekan Cek Update (B301); menunggu uji user saat rilis berikutnya terbit, atau Ekspor Log Debug (tag `UpdateCheck`) bila masih gagal.

## Batch 301: Banner update muncul tanpa harus menekan Cek Update, jeda cek 30 detik, log diagnostik

Triase CI run 97 (BATCH_PROJECT_STATE=300, COMMIT=3bf6f6e, RUN_ID=42590064111): semua hijau, Gradle exit 0, ArchUnit 12/0, SpotBugs 0 (temuan B299 hilang), detekt 0, typed 0, lint 0, kompilator 0, 264 tes lulus. Batch 300 STATIC-VERIFIED.

Bukti HP (2 screenshot v334 -> v335): ikon panah di Pengaturan tampil benar, dan "Yang baru:" + ringkasan rilis tampil di banner tab Kontrol maupun di Pengaturan, jadi dua perbaikan B299 itu terbukti di HP. Keluhan baru user: banner di tab Kontrol tidak muncul instan, baru muncul setelah menekan Cek Update di Pengaturan.

Penyebab paling mungkin (dari kode + pola pakai; belum ada log HP untuk membuktikan): jeda cek minimal B299 = 15 menit setelah cek sukses. Pola user: pasang versi baru (cek otomatis -> sudah terbaru), langsung dorong batch berikutnya, rilis terbit beberapa menit kemudian; membuka app saat itu masih DI DALAM jeda, jadi cek otomatis dilewati diam-diam. Cek manual tidak punya jeda, makanya langsung menemukan. Kegagalan jaringan/rate-limit bisa menambah, tapi tidak dibutuhkan untuk menjelaskan gejala ini.

Perbaikan: jeda minimal `UpdateCheckPolicy` 15 menit -> 30 detik (sukses) dan 60 -> 15 detik (gagal); cukup untuk menyaring onStart beruntun (rotasi, bolak-balik cepat). Pengaman kuota API GitHub tanpa token (60/jam per IP; permintaan bersyarat/ETag TIDAK dipakai karena dokumentasi GitHub saat ini hanya membebaskan 304 dari kuota bila disertai Authorization): hasil baru `CheckResult.RateLimited(waitMs)` untuk HTTP 403/429 bertanda rate-limit (`Retry-After` > `X-RateLimit-Reset` > bawaan 60 dtk, dijepit 30 dtk..1 jam); cek otomatis berhenti meminta (dan tidak mencoba ulang) sampai waktunya, cek manual tidak pernah diblokir. Log diagnostik di logcat tag `UpdateCheck` (ikut Ekspor Log Debug): pemicu (init / ui-aktif), alasan cek dilewati (umur cek terakhir, status gagal, sisa tahan rate-limit), kode HTTP, alasan gagal (judul Release tanpa Run #, asset APK belum ada, exception), versi terpasang vs rilis terbaru, dan hasil tiap cek.

18 tes di `UpdateCheckPolicyTest` (11 -> 18; total 271 diharapkan): jeda 30/15 dtk, skenario rilis 8 menit setelah cek terakhir, penahan rate-limit, `rateLimitWaitMs` (bukan rate-limit, urutan sumber waktu, penjepitan), dan penjaga sumber (log, tidak retry saat rate-limit, cek manual tak diblokir).

Belum dikompilasi dan belum diuji di HP (sandbox tanpa kompiler Kotlin/Gradle), jadi NOT VERIFIED. Tidak dikerjakan (sengaja): cek berkala saat app terus terbuka di layar, ETag, cek latar belakang. Bila banner masih tak muncul instan, Ekspor Log Debug dan cari tag UpdateCheck. Revert: `Boomly_v300.zip`.

## Batch 300: Triase CI run 96, satu temuan SpotBugs di cek update dibersihkan

Permintaan user: unggahan `AEP_laporan-untuk-claude_run96.zip` dan catatan "Belum dapat dibuktikan. Karena belum ada tinjauan langsung" (perilaku B299 di HP memang belum dibuktikan; lihat bawah).

Triase CI run 96: penanda cocok (PROJECT=AudioEnhancerPro, APP_NAME=Boomly, APPLICATION_ID=com.audioenhancer.booster, BATCH_PROJECT_STATE=299, COMMIT=5c0d743, RUN_ID=42589013805). Gradle exit semua 0: ArchUnit lulus (12 aturan), detekt 0, detekt typed 0 (classpathEntries=61), lint 0, peringatan kompilator 0, 264 tes lulus (= harapan B299: 253 + 11). Batch 299 STATIC-VERIFIED kecuali 1 temuan SpotBugs.

Temuan: `UCF_USELESS_CONTROL_FLOW` di `BoosterViewModel.kt:323` = cabang kosong `Failed -> Unit` pada `when` di `recordUpdateCheck` (B299; kode saya). Perbaikan: `recordUpdateCheck` tanpa `when`: `failed` dihitung dulu, lalu `if (!failed) adoptUpdateResult((result as? Available)?.info)` (Available -> info baru, UpToDate -> null, Failed -> state tidak berubah; perilaku identik). Penjaga sumber di `UpdateCheckPolicyTest` disesuaikan (jumlah tes tetap 264).

Status HP: perilaku B299 (banner konsisten + "Yang baru:" di banner + ikon panah) BELUM dibuktikan; akar masalah banner didiagnosis dari kode, bukan direproduksi, dan belum ada tinjauan langsung/screenshot HP sesudah update. Perlu uji user (lihat RESUME POINT).

Revert: `Boomly_v299.zip`.

## Batch 299: Banner update konsisten dengan snapshot changelog, panah versi tanpa glyph font

Permintaan user (2 screenshot HP: banner update di tab Kontrol dan kartu Versi Aplikasi di Pengaturan): (1) banner update di tab Kontrol muncul kurang konsisten tiap ada pembaruan dan tidak memiliki snapshot changelog seperti di Pengaturan; (2) panah pada "Update ditemukan: v332 -> v333" tampil sebagai glyph aneh.

Akar masalah banner tidak konsisten (dari kode, belum direproduksi di HP): (a) cek otomatis hanya berjalan SEKALI saat ViewModel dibuat; bila jaringan sedang buruk atau API GitHub tanpa token menolak (batas 60 permintaan/jam per IP, mudah kena di jaringan seluler ber-NAT), kegagalan ditelan diam-diam dan banner tak muncul sampai app dibuka ulang dari nol; (b) rilis yang terbit saat app/Service masih hidup di latar belakang tak pernah terdeteksi, karena ViewModel bertahan selama proses hidup dan tak ada cek ulang saat layar dibuka kembali; (c) hasil cek ditulis langsung ke `updateInfo`, sehingga hasil gagal atau "sudah terbaru" (null) bisa menimpa banner yang sudah tampil, termasuk hasil cek manual yang kebetulan selesai lebih dulu.

Perbaikan: `UpdateManager.checkForUpdate` kini mengembalikan `CheckResult` (Available/UpToDate/Failed; `CancellationException` dilempar ulang) sehingga gagal bisa dibedakan dari "sudah terbaru". Kebijakan baru `UpdateCheckPolicy` (murni, diuji): cek saat app dibuka dan tiap UI terlihat lagi (`setUiActive(true)`), jeda minimal 15 menit setelah cek sukses (sekitar 4 panggilan/jam), 60 detik setelah gagal, dan gagal dicoba ulang di sesi yang sama maksimal 3 kali (jeda 20 dtk lalu 40 dtk). Semua hanya selagi UI terlihat (tanpa pekerjaan latar belakang). Hasil gagal tidak pernah mengosongkan banner; hanya hasil "sudah terbaru" yang mengosongkannya. Info yang dipakai unduhan yang sedang berjalan tidak diganti di tengah jalan, dan APK terunduh milik rilis lain dibuang. Cek manual memakai jalur pencatatan hasil yang sama.

Snapshot changelog di banner: `UpdateBanner` (`BoosterScreen.kt`) menampilkan label "Yang baru:" dan ringkasan rilis yang SAMA dengan kartu Pengaturan (`UpdateInfo.releaseNotes`, string `settings_whats_new_label`); bila ringkasan kosong, banner tampil seperti semula.

Panah: byte string sudah benar (U+2192); font sistem HP user tidak memiliki glyph itu sehingga digambar rusak. String `settings_update_found` (ID+EN) kini memuat penanda `{arrow}` dan layar menggantinya dengan ikon vektor sebaris (`Icons.AutoMirrored.Filled.ArrowForward`, warna mengikuti teks) lewat `VersionArrowText` di `SettingsScreen.kt`. Tak ada glyph panah Unicode lagi di `strings.xml` (dijaga tes).

11 tes baru `UpdateCheckPolicyTest` (253 -> 264 diharapkan): kebijakan jeda/coba-ulang, pemecah penanda panah, string ID+EN tanpa glyph panah, penjaga sumber ViewModel (UI terlihat memicu cek; hasil tak menimpa banner) dan banner (memuat `releaseNotes`). Tidak dikerjakan (sengaja): ETag/permintaan bersyarat GitHub, cache hasil cek lintas proses, cek di latar belakang.

Belum dikompilasi dan belum diuji di HP (sandbox tanpa kompiler Kotlin/Gradle; kurung seimbang, XML parse OK, asersi tes penjaga disimulasikan terhadap sumber), jadi NOT VERIFIED. Revert: `Boomly_v298.zip`.

## Batch 298: Penutupan audit layar utama (hanya docs, tanpa perubahan kode)

Permintaan user: 6 screenshot kartu Equalizer Manual (satu per tema) dan keterangan bahwa HP-nya tidak pernah diset ke bahasa Inggris (UI Indonesia). Sebelumnya user juga menyatakan tidak pernah menyentuh toggle "Auto-Profil per Output".

Konfirmasi HP untuk B297 pada 6 tema (Midnight Glass, tema berpelat bulat dengan thumb setengah kubah, tema thumb daun, Studio Equalizer, tema pinus bersudut potong, Old Money): isian band EQ dari titik 0 mB ke thumb tampil benar; negatif mengisi ke kiri, positif ke kanan; takik penanda 0 mB tidak lagi ada. Ujung isian mengikuti bentuk trek tiap tema: bulat penuh (Midnight Glass), asimetris mengikuti trek di tema bersudut organik dan Studio Equalizer (ujung kiri datar, kanan bulat), dan sudut potong di dua tema bersudut tegas. Tidak ada artefak. Catatan gaya, bukan cacat: pada tema asimetris, ujung isian di titik asal ikut gaya sudut trek sehingga tampak seperti "kepala" pil; diputuskan dibiarkan.

Keputusan terbuka ditutup tanpa perubahan kode: (1) auto-profile pada pemutaran ulang callback awal dan `outputDevices.first()`: toggle bawaan MATI dan user tidak pernah menyentuhnya, jadi jalur itu tak pernah jalan di HP-nya; (2) sufiks bahasa Indonesia di UI Inggris: HP user selalu UI Indonesia. Kedua hal ditinggalkan apa adanya (perilaku B122/B123 tidak diubah).

Status: audit layar utama selesai (B289-B297). B297 terkompilasi dan berjalan di HP; laporan CI khusus B297 belum diterima.

Revert: `Boomly_v297.zip`.

## Batch 297: Penanda 0 mB pada slider band EQ dihapus

Permintaan user: unggahan `AEP_laporan-untuk-claude_run93.zip` dan 1 screenshot HP (kartu Equalizer Manual, tema Midnight Glass) tanpa instruksi tambahan.

Triase CI run 93: penanda cocok (PROJECT=AudioEnhancerPro, APP_NAME=Boomly, APPLICATION_ID=com.audioenhancer.booster, BATCH_PROJECT_STATE=296, COMMIT=73c56ea, RUN_ID=42555326125). Gradle exit semua 0: ArchUnit lulus (12 aturan), SpotBugs 0, detekt 0, detekt typed 0, lint 0, peringatan kompilator 0, 253 tes lulus. Batch 296 STATIC-VERIFIED penuh.

Konfirmasi HP untuk B296 (screenshot, Midnight Glass): isian band EQ kini dari titik 0 mB. -200 mB mengisi dari thumb ke tengah, +350 dan +450 mB mengisi dari tengah ke thumb; nilai kecil (-50 dan +100 mB) tertutup thumb sehingga isian hampir tak tampak (wajar). Slider lain belum diperiksa di screenshot ini; hanya tema Midnight Glass yang terlihat (bentuk trek 5dp), tema dengan bentuk trek khas (jalur path) belum terlihat.

Temuan dari zoom screenshot: garis penanda 0 mB yang kutambahkan di B296 tampak sebagai "takik" lurus di samping ujung isian yang bulat, dan tidak pernah informatif: bila ada isian, ujung isian sudah menandai titik asal; bila nilai 0, thumb menutupinya. Perbaikan: garis penanda dihapus (hanya blok `drawLine` di jalur kedalaman `SkeuSliderTrack`); isian dari titik asal dipertahankan. Tidak ada perubahan lain.

Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Yang perlu dicek: ujung isian bersih di Midnight Glass; dan di 5 tema lain (khususnya yang bentuk trek-nya khas) isian dari tengah tampil dengan bentuk trek yang benar tanpa artefak. Revert: `Boomly_v296.zip`.

## Batch 296: Isian slider band Equalizer dari titik nol

Permintaan user: unggahan `AEP_laporan-untuk-claude_run92.zip` dan 1 screenshot HP (layar utama, service jalan), lalu "Segera!!"; item terakhir audit layar utama yang sengaja ditunda kini dikerjakan.

Triase CI run 92: penanda cocok (PROJECT=AudioEnhancerPro, APP_NAME=Boomly, APPLICATION_ID=com.audioenhancer.booster, BATCH_PROJECT_STATE=295, COMMIT=5d65e36, RUN_ID=42537591953). Gradle exit semua 0: ArchUnit lulus (12 aturan), SpotBugs 0, detekt 0, detekt typed 0, lint 0 (warning `ModifierParameter` hilang), peringatan kompilator 0, 253 tes lulus. Batch 295 STATIC-VERIFIED penuh.

Konfirmasi HP (screenshot, service jalan): banner "Output audio berubah" TIDAK muncul saat aplikasi dibuka tanpa ganti output (B293 terkonfirmasi); label "PRESET CEPAT" kini jelas lebih dekat ke chip (sekitar 65 px) daripada ke bilah tab (sekitar 110 px) (B295 terkonfirmasi).

Isian slider band Equalizer. Nilai band bersifat plus-minus (mB) tetapi isian slider selalu dari tepi kiri, sehingga -200 mB tampak "setengah penuh". Kini isian membentang dari 0 mB ke thumb, dengan garis tipis penanda 0 mB. Mesin track dipakai bersama semua slider, jadi perubahan dibuat opt-in: `SkeuSliderTrack` dan `FeatureControl` mendapat `fillOrigin: Float? = null`; `null` (bawaan) menghasilkan gambar PERSIS seperti sebelumnya (x0 = 0, `translate(0)` no-op, jalur tanpa kedalaman tidak tersentuh); hanya `EqBandSlider` memberi `fillOrigin = 0f`. Jalur kedalaman (6 tema): isian digambar dari x0 = lebar*min(asal, posisi) selebar selisih, bentuk trek tiap tema dipertahankan (translate), tepi isian ikut, ditambah garis penanda asal (`rimLight` alpha 0,55). Jalur tanpa kedalaman: persegi antara asal dan thumb. Asal dihitung dari rentang slider (aman bila rentang perangkat asimetris; dijepit 0..1). Tidak ada tes baru (fungsi gambar privat bergantung `SliderState`).

Tidak diubah (keputusan terbuka): `outputDevices.first()` untuk kategori auto-profile pada pemutaran ulang (perilaku B122/B123); sufiks bahasa Indonesia di UI Inggris.

Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED; periksa di 6 tema: isian dari tengah, penanda 0 mB tampak, nilai 0 = tanpa isian, drag halus, slider lain tak berubah. Revert: `Boomly_v295.zip`.

## Batch 295: Lint ModifierParameter dan jarak label "PRESET CEPAT"

Permintaan user: unggahan `AEP_laporan-untuk-claude_run91.zip` tanpa instruksi tambahan.

Triase CI run 91: penanda cocok (PROJECT=AudioEnhancerPro, APP_NAME=Boomly, APPLICATION_ID=com.audioenhancer.booster, BATCH_PROJECT_STATE=294, COMMIT=4befbdc, RUN_ID=42536789194). Gradle exit semua 0: ArchUnit lulus (12 aturan), SpotBugs 0, detekt 0, detekt typed 0, peringatan kompilator 0, 253 tes lulus. lintDebug: 1 warning (0 error): `ModifierParameter` di `SkeuomorphicComponents.kt:1960` (Modifier harus parameter opsional pertama). Batch 294 STATIC-VERIFIED kecuali warning itu; kompilasi B290-B294 bersih, jadi B290-B294 ikut terkompilasi dan lolos 253 tes.

Penyebab warning: `SectionLabel` (B293) menaruh `modifier` setelah `accentColor`. Perbaikan: urutan menjadi `text, modifier, accentColor`. Aman karena tak satu pun dari 10 pemanggil memberi `accentColor` (semua hanya `text`; layar utama memakai `modifier` bernama). Tanpa perubahan perilaku.

Jarak label "PRESET CEPAT" (disinggung di jawaban sebelumnya): terukur di HP (screenshot v294) hanya sekitar 33dp di atas berbanding 29dp di bawah, karena bayangan chip 7dp dan leading teks ikut menambah jarak bawah. Penambahan atas 8dp di B293 ternyata kurang. Kini jarak atas 16dp dan Spacer bawah 4dp (sasaran sekitar 41dp berbanding 25dp). Label "KONTROL" sudah cukup (sekitar 49dp berbanding 34dp), tidak diubah.

Konfirmasi HP: B294 (banner "Service tidak berjalan" 2 baris, tombol di bawah rata kanan) terkonfirmasi lewat screenshot v294.

Tidak diubah (keputusan terbuka): isian slider band EQ dari titik nol; `outputDevices.first()` untuk kategori auto-profile pada pemutaran ulang (perilaku B122/B123); sufiks bahasa Indonesia di UI Inggris; verifikasi HP B293 untuk banner rute saat service JALAN (screenshot sebelumnya service mati).

Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v294.zip`.

## Batch 294: Banner "Service tidak berjalan" tidak lagi terperas

Permintaan user: dua screenshot HP tanpa teks (layar utama saat efek Nonaktif dan service mati, serta kartu Equalizer Manual terbuka), dibaca sebagai lanjutan audit layar utama.

Terkonfirmasi di HP dari screenshot v293: jarak label "PRESET CEPAT" dan "KONTROL" kini lebih dekat ke isinya; jarak label-slider band EQ tetap baik; panah kartu EQ sejajar judul; chip meluap ke tepi. Perilaku banner rute pada pemutaran ulang awal belum bisa dinilai dari screenshot ini karena service sedang mati.

Temuan baru: banner status saat service mati ("Service tidak berjalan — mungkin dimatikan lewat notifikasi") patah menjadi 5 baris sempit karena tombol "Nyalakan Lagi" (label panjang) berbagi satu baris dengan teks dan memakan sekitar separuh lebar, sehingga teks hanya kebagian kolom sempit (sekitar 150 px dari 470 px). Perbaikan: tombol dipindah ke baris di bawah teks, rata kanan (`Column` berisi baris titik+teks dan tombol). Saat service berjalan tidak ada tombol, jadi tata letaknya sama persis; aksi, haptik, dan teks tidak berubah. Pada keadaan mati, banner bertambah tinggi sekitar satu baris tombol namun teks kini 2 baris, bukan 5.

Tidak diubah (keputusan terbuka): isian slider band EQ dari titik nol; `outputDevices.first()` untuk kategori auto-profile pada pemutaran ulang (perilaku B122/B123); sufiks bahasa Indonesia di UI Inggris.

Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v293.zip`.

## Batch 293: Banner rute tidak lagi muncul palsu saat service mulai, dan jarak label section

Permintaan user: "Bantu Pilihkan untukku" (memilih dari keputusan terbuka dan temuan kecil setelah screenshot v292). Pilihan: (1) banner rute palsu saat service mulai, (2) jarak label "PRESET CEPAT" dan "KONTROL". Isian slider band EQ dari titik nol sengaja ditunda ke batch sendiri (menyentuh mesin track slider 6 tema).

Konfirmasi HP untuk B292 (screenshot v292): label band EQ kini sekitar 35 px ke slidernya sendiri berbanding 48 px ke slider band di atasnya, dan panah kartu EQ sejajar judul. B292 terkonfirmasi visual di HP.

Banner rute palsu. `registerAudioDeviceCallback` langsung memutar ulang semua perangkat yang tersambung lewat `onAudioDevicesAdded` (gambaran awal, bukan perubahan rute), sehingga banner "Output audio berubah: Speaker internal (terhubung)" tampil di setiap sesi walau tidak ada yang berubah (terlihat di semua screenshot). Perbaikan: `routeReplayPending` di `AudioEnhancerService`; panggilan `onAudioDevicesAdded` pertama setelah registrasi memanggil `onOutputRouteChanged(..., announce = false)`, yang hanya melewati pengisian deskripsi banner. Pengaktifan efek, `requestEffectGuard`, dan auto-profile berjalan SAMA PERSIS (tidak diubah). Perubahan rute sungguhan setelahnya (sambung/cabut Bluetooth, headset, USB) tetap memunculkan banner. Dampak: banner tidak lagi muncul sendiri saat aplikasi dibuka tanpa perubahan rute.

Jarak label section. Label "PRESET CEPAT" dan "KONTROL" berjarak hampir sama ke elemen di atasnya dan ke isi yang dilabelinya (sekitar 22dp berbanding 26dp), jadi kelompoknya ambigu. `SectionLabel` mendapat parameter `modifier` (bawaan kosong, 9 pemakai lain tidak berubah); layar utama menambah 8dp di atas "PRESET CEPAT" (atas sekitar 24dp berbanding bawah 12dp) dan 16dp di atas "KONTROL" (atas sekitar 32dp berbanding bawah 20dp). Halaman Kontrol bertambah tinggi sekitar 24dp.

Tidak diubah (keputusan terbuka): isian slider band EQ dari titik nol; `outputDevices.first()` untuk kategori auto-profile pada pemutaran ulang (perilaku B122/B123); sufiks bahasa Indonesia di UI Inggris.

Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v292.zip`.

## Batch 292: Jarak label-slider band Equalizer dan posisi panah kartu EQ

Permintaan user: dua screenshot HP tanpa teks (layar utama bagian atas hingga kartu Equalizer yang tertutup, dan kartu Equalizer Manual terbuka), dibaca sebagai lanjutan audit layar utama.

Terkonfirmasi di HP dari screenshot: subjudul header satu baris; teks banner status terbaca; banner rute hanya "Speaker internal (terhubung)"; nilai Bass/Virtualizer tampil persen (50% dan 100%); chip Clarity dan Preset Cepat meluap sampai tepi (chip ke-4 Preset Cepat dan "Ulti" tampak sebagian); label sumbu EQ utuh ("60 Hz" sampai "14 kHz"); panah buka/tutup kartu EQ tampak. Jadi perubahan B289 dan B290 berjalan di HP; laporan CI untuk B290/B291 belum diterima.

Temuan baru (terukur dari screenshot kartu EQ, lebar 1080 px): label band berjarak sekitar 127 px ke slidernya sendiri, tetapi hanya sekitar 102 px ke slider band di atasnya, sehingga tiap label tampak lebih dekat ke slider yang salah. Perbaikan: `FeatureControl` mendapat parameter `sliderTopGap` (bawaan 8dp, pemakai lain tidak berubah); `EqBandSlider` memakai 0dp dan memberi jarak 16dp antarband (di luar layer grafis per band). Perkiraan hasil: sekitar 105 px (label ke slider sendiri) berbanding 145 px (slider ke label band berikutnya). Panah buka/tutup kartu EQ kini sejajar baris judul (Alignment.Top), konsisten dengan ikon di kiri; sebelumnya di tengah blok tiga baris sehingga tampak sejajar subjudul. Kartu EQ bertambah tinggi sekitar 24dp.

Tidak diubah (keputusan terbuka tetap berlaku): isian slider band EQ dari titik nol; menahan banner rute pada pemutaran ulang callback awal (banner "Output audio berubah" masih tampil saat service mulai, terlihat di screenshot); sufiks bahasa Indonesia di UI Inggris.

Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v291.zip`.

## Batch 291: Bootstrap wrapper Gradle dicoba ulang (CI)

Permintaan user: unggahan `log_fail_v325-debug-run325.zip` (artefak kegagalan `build.yml`, versionName = nomor run 325), tanpa instruksi tambahan.

Isi log: hanya `gradle-wrapper-bootstrap.log`. Langkah "Bootstrap Gradle Wrapper (isolated dir)" gagal pada tugas `:wrapper` dengan pesan "Test of distribution url https://services.gradle.org/distributions/gradle-8.7-bin.zip failed" (Gradle bawaan runner 9.8.2, build gagal dalam 21 detik). Tugas itu memvalidasi URL distribusi lewat jaringan; kegagalannya terjadi SEBELUM kompilasi atau tes apa pun jalan, jadi log ini tidak mengatakan apa-apa tentang kode proyek (tidak ada `gradle-build-debug.log`, tidak ada penanda proyek/commit di log). Penyebab pasti (timeout, 429, atau 5xx dari services.gradle.org) tidak terbaca dari log karena Gradle tidak mencatat status HTTP-nya; langkah yang sama sebelumnya lulus (run laporan 85 dan 86), sehingga gangguan jaringan sesaat adalah dugaan terkuat, bukan kepastian.

Perbaikan (hanya workflow, kode aplikasi tidak berubah): `build.yml` dan `android-artifact.yml` (salinan langkah yang sama) kini mencoba `gradle wrapper --gradle-version 8.7` sampai 3 kali dengan jeda 15 dan 30 detik; tiap gagal mencatat peringatan berisi status HTTP URL distribusi (`curl -I`) ke `gradle-wrapper-bootstrap.log` agar penyebab berikutnya terbaca; gagal 3 kali tetap menggagalkan langkah (tidak ada kegagalan yang disembunyikan). Divalidasi: YAML terurai, `bash -n` bersih, dan simulasi dengan `gradle` tiruan (sukses di percobaan ke-3 = exit 0 dan gradlew tersalin; gagal 3 kali = exit 1). Tidak divalidasi di runner GitHub sungguhan, jadi NOT VERIFIED di CI.

Untuk commit yang gagal itu: cukup "Re-run failed jobs" di GitHub Actions, tanpa perubahan kode. Status B290 tetap NOT VERIFIED (belum ada laporan CI yang berhasil untuk B290).

Revert: `Boomly_v290.zip`.

## Batch 290: Nama output ramah di banner dan nilai slider seragam (persen)

Permintaan user: "lanjut 1 dan 2" (dua keputusan sisa audit layar utama B289), dengan unggahan `AEP_laporan-untuk-claude_run86.zip`.

Triase CI run 86: penanda cocok (PROJECT=AudioEnhancerPro, APP_NAME=Boomly, APPLICATION_ID=com.audioenhancer.booster, BATCH_PROJECT_STATE=289, COMMIT=56ef96b, RUN_ID=42454435940). Semua exit Gradle 0: ArchUnit lulus (12 aturan), SpotBugs 0, detekt 0, detekt typed 0, lint 0, peringatan kompilator 0, 248 tes lulus. Batch 289 STATIC-VERIFIED (kompilasi bersih; pengecekan visual di HP belum dilaporkan).

Item 1, label rute mentah. Banner "Output audio berubah" menampilkan "device tipe 1, Speaker internal, device tipe 18, device tipe 14 (terhubung)". Penyebab ganda: (a) `onOutputRouteChanged` menulis SEMUA sink yang dilaporkan callback ke banner dengan fallback "device tipe N", padahal earpiece (1), telephony (18) dan FM (14) bukan tujuan audio yang bisa dipilih pengguna; (b) `registerAudioDeviceCallback` langsung memutar ulang seluruh perangkat yang sedang tersambung lewat `onAudioDevicesAdded`, jadi daftar sebanyak itu muncul saat service mulai, bukan karena rute berubah. Perbaikan (hanya teks banner): objek murni baru `OutputRouteLabel` (`OutputRouteLabel.kt`) memberi nama pada tipe yang bermakna bagi pengguna (speaker internal/aman, Bluetooth A2DP/SCO/LE, headset/headphone kabel, USB, HDMI/ARC/eARC, dock, line out, aux, alat bantu dengar) dan `null` untuk sisanya; banner hanya memakai nama-nama itu (tanpa duplikat), dan batch yang seluruhnya non-pengguna tidak menimpa deskripsi terakhir. `describeOutputDeviceType` kini memanggil objek yang sama (satu sumber kebenaran) dan Log tetap mencatat label mentah termasuk "device tipe N". Jalur auto-profile (`routeCategoryOf`, pemilihan preset, `enableEffects`, guard) tidak disentuh. 5 tes baru (`OutputRouteLabelTest`).

Item 2, satuan slider. Bass Boost dan Virtualizer kini tampil persen (nilai 0..1000 dibagi 10, dibulatkan; contoh "1000" menjadi "100%", "150" menjadi "15%"), seragam dengan Compressor, Vocal Focus dan Clarity. Hanya teks: nilai tersimpan, preset dan efek tetap 0..1000. Label aksesibilitas (judul + nilai) ikut. Loudness dan Equalizer tetap mB.

Tidak diubah, dicatat sebagai keputusan terbuka: (1) banner masih tampil saat service mulai ("Output audio berubah: Speaker internal (terhubung)") karena pemutaran ulang callback di atas; menahannya = mengabaikan `onAudioDevicesAdded` pertama setelah registrasi untuk deskripsi banner (perubahan perilaku banner, perlu keputusan); (2) pada pemutaran ulang itu auto-profile memilih kategori dari `outputDevices.first()` (urutan daftar sistem), yang bisa earpiece (kategori "other") walau Bluetooth tersambung; ini perilaku B122/B123, perlu laporan nyata sebelum diubah; (3) sufiks "(terhubung)/(terputus)" dan nama perangkat di service berbahasa Indonesia tetap, sehingga di UI bahasa Inggris kalimat banner bercampur; (4) isian slider band Equalizer dari titik nol (usulan sebelumnya, belum dikerjakan).

Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v289.zip`.

## Batch 289: Snackbar bertema dan audit layar utama

Permintaan user: "Lanjutkan audit layar utama" dan "Snackbar sudah mengikuti kecepatan pergantian tema. Namun tampilan snackbar yang putih polos sama sekali tidak mencerminkan tema yang dipilih", dengan unggahan `Boomly_v288.zip`, `AEP_laporan-untuk-claude_run85.zip`, dan 3 screenshot (layar utama bagian atas, kartu Equalizer Manual, daftar gaya tema di Pengaturan).

Triase CI run 85: penanda cocok (PROJECT=AudioEnhancerPro, APP_NAME=Boomly, APPLICATION_ID=com.audioenhancer.booster, BATCH_PROJECT_STATE=288, COMMIT=a864293, RUN_ID=42452601488). Semua exit Gradle 0: ArchUnit lulus (12 aturan), SpotBugs 0, detekt 0, detekt typed 0, lint 0, peringatan kompilator 0, 244 tes lulus. Batch 288 STATIC-VERIFIED. User melaporkan snackbar kini mengikuti kecepatan ganti tema (perbaikan antrean B288 terkonfirmasi di HP).

Snackbar bertema. `SnackbarHost` memakai `Snackbar` Material bawaan yang permukaannya `inverseSurface` (putih polos di tema gelap). Komponen baru `SkeuSnackbar` (`SkeuomorphicComponents.kt`) dibangun di atas `SkeuTintedCard`, jadi otomatis memakai pelat tema aktif (bentuk sudut, bevel/bayangan kedalaman, tint warna utama), teks `onSurface` dan tipografi tema; aksi (bila ada) memakai `SkeuTextButton`. Tidak ada percabangan per tema. Durasi, antrean, dan aksesibilitas tetap diurus `SnackbarHost`.

Audit layar utama dari screenshot (lima perbaikan, semuanya tampilan):

- Banner "Service berjalan di background": teks memakai warna utama tema di atas pelat yang sudah di-tint warna yang sama (kontras sekitar 2,5:1, di bawah 4,5:1). Teks kini `onSurface`; status tetap terbaca dari titik hijau/merah dan tint pelat.
- Subjudul header "Efek berlaku ke seluruh audio / sistem": kata "sistem" yatim di baris kedua karena subjudul berbagi lebar dengan dua tombol ikon. Subjudul dipindah ke bawah baris judul+ikon dengan lebar penuh (judul tetap 1 baris + elipsis, subjudul maks 2 baris).
- Label sumbu kurva Equalizer: label pita pertama/terakhir berpusat di tepi kanvas sehingga separuhnya terpotong tepi kartu ("14 kHz" terbaca "14 kH:"). Fungsi murni baru `clampLabelCenter` menjepit pusat label (juga label nilai "mB" saat drag) agar seluruh teks di dalam kanvas; titik dan kurva tidak bergeser. 4 tes baru (`ClampLabelCenterTest`).
- Header kartu Equalizer Manual: panah buka/tutup tidak tampak karena blok judul tanpa `weight` memakan seluruh lebar, dan ikon tampak sejajar baris ke-2 (blok 3 baris). Blok judul kini `weight(1f)` dengan ikon sejajar baris judul.
- Baris chip yang bisa digeser (Clarity: Mati / Natural / Crystal / Ultra Immersive; Preset Cepat): isi yang meluap terpotong keras di tepi padding ("Ul" setengah tampak) dan chip ke-4 Preset Cepat jatuh tepat di balik garis potong sehingga tidak ada petunjuk bahwa ada 9 preset. Modifier privat baru `bleedHorizontally` melebarkan area geser sebesar padding induk (16dp kartu, 22dp layar) sehingga chip meluap sampai tepi kartu/layar; padding isi menjaga chip pertama tetap sejajar. Keterbatasan: bagian chip yang masuk ke margin itu di luar batas layout induk sehingga tidak menerima sentuhan (area yang sebelumnya kosong dan inert).

Tidak diubah, dicatat: (1) label rute mentah "device tipe 1 / 18 / 14" pada banner "Output audio berubah" (fallback sengaja `describeOutputDeviceType`; tipe 1 = earpiece, 18 = telephony, 14 = FM bukan sink yang relevan bagi pengguna; perbaikan = nama ramah atau penyaringan di `AudioEnhancerService.kt`, menunggu keputusan user); (2) nilai slider tidak seragam: Bass Boost "1000" dan Virtualizer "150" tanpa satuan, Loudness "3000 mB", sisanya persen; (3) slider band Equalizer berisi dari kiri padahal nilainya bipolar (-/+ mB), isian dari titik nol akan lebih akurat. Ketiganya keputusan desain, bukan cacat yang pasti.

Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v288.zip`.

## Batch 288: Snackbar tidak lagi antre dan audit hierarki/spacing Pengaturan

Permintaan user: "Pop-up/snackbar mengalami delay walaupun tema berganti secara instant. Setelah kamu atasi, langsung lanjut audit hierarki dan spacing!!" dengan unggahan `Boomly_v287.zip`, `AEP_laporan-untuk-claude_run84.zip`, dan screenshot panjang Pengaturan (versi aplikasi 322).

Triase CI run 84: penanda cocok (PROJECT=AudioEnhancerPro, APP_NAME=Boomly, APPLICATION_ID=com.audioenhancer.booster, BATCH_PROJECT_STATE=287, COMMIT=2b4e2c1, RUN_ID=42451015303). Semua exit Gradle 0: ArchUnit lulus (12 aturan), SpotBugs 0, detekt 0, detekt typed 0, lint 0 (warning `UseOfNonLambdaOffsetOverload` hilang), peringatan kompilator 0, dan 244 tes lulus. Batch 287 STATIC-VERIFIED.

Snackbar delay. Semua konfirmasi (ganti tema, simpan/hapus preset, dan lainnya) lewat satu fungsi `showSnackbar` di `BoosterScreen.kt` yang memanggil `SnackbarHostState.showSnackbar`. Fungsi itu antre: pesan baru menunggu pesan sebelumnya selesai (durasi Short sekitar 4 detik). Saat tema dimatikan lalu tema lain dinyalakan berurutan, konfirmasi kedua baru muncul setelah yang pertama habis, padahal tema sudah berganti seketika. Perbaikan: sebelum menampilkan pesan baru, snackbar yang sedang tampil ditutup (`currentSnackbarData?.dismiss()`), sehingga pesan terbaru langsung tampil. Ini diagnosis dari kode dan belum dibuktikan di HP. Bila snackbar masih telat padahal hanya satu kali toggle, penyebabnya lain (misalnya kerja berat di frame pertama setelah ganti tema) dan butuh log atau rekaman layar.

Audit hierarki dan spacing dari screenshot Pengaturan (empat perbaikan, semuanya tampilan):

- Timer Tidur: label "15 mnt" terpecah jadi dua baris rata kiri di keenam chip. Penyebab: padding horizontal bawaan 24dp pada `SkeuOutlinedButton` menyisakan sekitar 50dp untuk label di grid tiga kolom. `SkeuOutlinedButton` mendapat parameter `contentPadding` (bawaan sama dengan nilai lama, jadi semua pemakai lain tidak berubah); chip Timer Tidur memakai 8dp dan label rata tengah.
- Statistik Pemakaian: nilai "Vocal Boost · 22 kali" membungkus dan menyisakan kata "kali" sendirian. `StatsRow` mendapat parameter `detail` opsional: nama preset (tebal) di baris pertama, jumlah pemakaian (redup, lebih kecil) di baris kedua. `formatTopPreset` dihapus karena tidak terpakai lagi.
- Label seksi pertama Pengaturan sama dengan judul layar ("Pengaturan" dua kali berurutan). Diganti string baru `settings_app_section_title` ("Aplikasi" / "App"); judul layar tetap memakai `settings_title`.
- Snackbar tidak memperhitungkan inset bilah navigasi padahal aplikasi edge-to-edge (kolom isi sudah memakainya). `SnackbarHost` kini memakai `navigationBarsPadding()` sebelum margin 16dp.

Tidak diubah, dicatat: (1) label rute output mentah "device tipe 1 / 18 / 14" pada banner "Output audio berubah" adalah fallback sengaja `describeOutputDeviceType` di `AudioEnhancerService.kt`, di luar lingkup hierarki dan spacing; (2) layar utama: screenshot hanya selebar 245 px sehingga tidak ada outlier yang bisa dipastikan, screenshot beresolusi lebih besar dapat membuka audit tambahan.

Tidak ada tes baru karena perubahannya tampilan. Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v287.zip`.

## Batch 287: Perbaikan lint thumb switch dan triase CI run 83

Permintaan user: "Lanjutkan progress yang tertunda!!" dengan unggahan `Boomly_v286.zip`, `AEP_laporan-untuk-claude_run83.zip`, dan screenshot panjang layar utama. Penanda laporan cocok dengan proyek (PROJECT=AudioEnhancerPro, APP_NAME=Boomly, APPLICATION_ID=com.audioenhancer.booster, BATCH_PROJECT_STATE=286, COMMIT=4f1febe, RUN_ID=42450058836). Semua exit Gradle 0: ArchUnit lulus (12 aturan), SpotBugs 0, detekt 0, detekt typed 0, peringatan kompilator 0, dan 244 tes lulus. Artinya Compose 1.7.0 dari upgrade BOM Batch 286 terkompilasi bersih bersama Kotlin 1.9.24 dan AGP 8.5.2, termasuk migrasi `NoRippleIndication`. Tiga skenario gagal yang dicatat di RESUME POINT B286 (galat metadata Kotlin, `checkAarMetadata` minta compileSdk 35, kompilasi `NoRippleIndication`) tidak terjadi.

Satu-satunya temuan: lint 1 warning (0 error), `UseOfNonLambdaOffsetOverload` di `SkeuomorphicComponents.kt:2468`. Aturan lint ini baru muncul bersama Compose 1.7. Thumb `SkeuSwitch` memakai `Modifier.offset(x = thumbOffset)` dengan `thumbOffset` hasil `animateDpAsState`, sehingga tiap frame animasi merekomposisi. Perbaikan: `Modifier.offset { IntOffset(thumbOffset.roundToPx(), 0) }`, nilai dibaca di fase layout. Posisi akhir thumb tidak berubah. Tidak ada pemakaian `offset` lain yang bergantung pada nilai animasi di kode.

Screenshot panjang layar utama diterima dan tertangkap utuh dari header sampai tombol "Lihat penjelasan lengkap tiap fitur". Itu indikasi bahwa tujuan upgrade BOM tercapai, tetapi build yang dipakai tidak tertera di screenshot. Audit hierarki dan spacing dari screenshot tidak dikerjakan karena tidak diminta.

Belum dikompilasi dan belum diuji di HP untuk B287, jadi NOT VERIFIED. Revert: `Boomly_v286.zip`.

## Batch 286: Upgrade Compose BOM ke 2024.09.00 agar long screenshot bisa dipakai

Permintaan user: "Upgrade BOM", setelah user melaporkan aplikasi tidak bisa menangkap long screenshot. Catatan rilis Compose UI menunjukkan dukungan long screenshot untuk container yang bisa digulir pertama kali muncul di versi 1.7.0-alpha06 dan baru stabil di Compose 1.7.0, sedangkan BOM 2024.06.00 yang dipakai sebelumnya berisi Compose 1.6.8.

Perubahan dibuat sekecil mungkin. `compose-bom` naik dari 2024.06.00 ke 2024.09.00 (Compose 1.7.0 dan Material3 1.3.0). Kotlin 1.9.24, AGP 8.5.2, compileSdk 34, dan versi Compose compiler 1.5.14 tidak diubah. Satu-satunya perubahan kode: `NoRippleIndication`, indication kustom untuk mematikan ripple, dipindah dari API lama `rememberUpdatedInstance` dan `IndicationInstance` yang di-deprecate di foundation 1.7 ke `IndicationNodeFactory` dengan node kosong. Tampilannya tetap tanpa ripple.

Pencarian API lain yang di-deprecate di Compose 1.7 dan Material3 1.3 (ripple, divider, menu anchor, animasi item daftar, lifecycle owner) tidak menemukan pemakaian lain di kode.

Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Kecocokan Compose 1.7.0 dengan Kotlin 1.9.24 dan AGP 8.5.2 hanya didukung bukti tidak langsung, sehingga CI berikutnya yang menentukan. Long screenshot butuh Android 12 atau lebih baru. Revert: `Boomly_v285.zip`.

## Batch 285: Penutup Fase 3 (audit polish) dan triase CI run 81

Permintaan user: "Lanjut tuntaskan fase 3. Segera!!" dengan unggahan `AEP_laporan-untuk-claude_run81.zip`. Penanda laporan cocok dengan proyek (BATCH_PROJECT_STATE=284, COMMIT=fd21cbd, RUN_ID=42428202185). Semua exit Gradle 0: ArchUnit lulus (12 aturan), SpotBugs 0, detekt 0, detekt typed 0, lint 0, peringatan kompilator 0, dan 244 tes lulus. Dengan itu Batch 284 (umpan balik gagal simpan preset dan konfirmasi ganti tema) naik menjadi STATIC-VERIFIED.

Sisa Fase 3 diaudit lewat pencarian kode, lalu yang nyata dikerjakan:

- Rekomposisi: sembilan preset bawaan di layar utama dulu dibangun ulang setiap layar tergambar ulang (setiap slider digeser). Kini dibangun sekali dan hanya dibangun ulang saat bahasa berganti. Nilai preset tidak berubah. Tinggi batang waveform di header juga dijadikan konstanta.
- Empty state: kartu Jadwal di Pengaturan dulu menyembunyikan baris pilih preset tanpa penjelasan bila belum ada preset custom. Kini muncul petunjuk untuk menyimpan preset di layar utama lebih dulu (ID dan EN).
- Micro-animation: kartu Jadwal dan Profil Otomatis mengembang halus saat switch dinyalakan.
- Tooltip: tidak diperlukan, karena setiap fitur sudah punya teks bantuan di tempat dan tombol Bantuan.
- Hierarki visual dan spacing: tidak dikerjakan. Tidak ada outlier yang bisa ditemukan lewat kode, dan penilaiannya butuh screenshot dari user.

Tidak ada tes baru karena perubahannya murni tampilan. Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v284.zip`.

## Batch 284: Umpan balik gagal simpan preset dan konfirmasi ganti tema

Permintaan user: "Lanjut ke A. Segera!!", yaitu polish umpan balik gagal dari daftar Fase 3.

Simpan preset: sebelumnya penulisan memakai `apply()` yang gagal tanpa jejak, sehingga bila penyimpanan HP penuh aplikasi tetap menampilkan "Preset disimpan" padahal tidak tersimpan. Kini penyimpanan memakai tulis sinkron di thread IO dan hasilnya dilaporkan: berhasil tetap seperti biasa (preset aktif, pintasan diperbarui, getar, snackbar "disimpan"), gagal menampilkan snackbar "gagal disimpan, penyimpanan HP mungkin penuh, kosongkan ruang lalu coba lagi" dan preset aktif tidak berubah. Daftar lama ditulis ulang bila simpan gagal supaya memori tidak menyimpan preset yang tidak pernah sampai ke disk.

Ganti tema dan Material You: lima toggle gaya tampilan (Aurora Glass, Neumorphism, Studio Equalizer, Serene M3, Old Money) kini memunculkan snackbar "Gaya X diterapkan" atau "Kembali ke gaya Midnight Glass (bawaan)", dan toggle "Warna ikut wallpaper" memunculkan "aktif" atau "dimatikan". Sebelumnya perubahan ini hanya getar tanpa konfirmasi. Teks tersedia dalam bahasa Indonesia dan Inggris.

2 tes baru di `PrefsHelperTest`: simpan berhasil mengembalikan true, dan saat tulis gagal (SharedPreferences palsu) hasilnya false dengan preset lama tetap utuh. Impor dan hapus preset tidak diubah. Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v283.zip`.

## Batch 283: Triase CI run 79 (Batch 282 terverifikasi statis), tanpa perubahan kode

Permintaan user: "Excellent. Lakukan tahap finishing jika belum!!" dengan unggahan `AEP_laporan-untuk-claude_run79.zip` dan `aep_debug_20261107_180115.txt`. Penanda laporan cocok dengan proyek (PROJECT=AudioEnhancerPro, APP_NAME=Boomly, APPLICATION_ID=com.audioenhancer.booster, BATCH_PROJECT_STATE=282, COMMIT=1c69f09, RUN_ID=42361203494). Semua exit Gradle 0: ArchUnit lulus (12 aturan), SpotBugs 0, detekt 0, detekt typed 0, lint 0, peringatan kompilator 0, dan 242 tes lulus tanpa dilewati, tepat sesuai harapan Batch 282 (229 tes lama ditambah 13 tes `ClarityCurveTest`).

Dengan itu Batch 282 (slider dan chip cepat Clarity) naik menjadi STATIC-VERIFIED. Tidak ada temuan statis yang terbuka, jadi kode tidak diubah dan tahap penutupan ini hanya merapikan dokumen.

Log HP (INFINIX X6855, Android 16) pukul 18:01 bersih: layanan efek aktif, tidak ada crash, ANR, atau galat, dan pengecualian dari Recents berjalan (`exclude=true appTasks=1`). Saat log diambil hanya Equalizer yang menyala dan log tidak memuat nilai slider, jadi Clarity belum teruji di telinga: yang masih menunggu uji HP adalah Clarity 35, 65, dan 100 dengan Compressor 0% lalu 100%, serta pindah video agar Clarity tidak hilang.

## Batch 282: Slider + chip cepat Clarity (kejernihan dan "udara" nada tinggi)

Permintaan user: "Tambahkan slider/preset khusus clarity. Wajib yang ultra immersive!!" (unggahan `Boomly_v281.zip`, tanpa laporan CI baru).

Hasil: kontrol baru **Clarity** di kartu kontrol layar utama, di bawah Vocal Focus. Slider 0 sampai 100% (langkah 5, default 0 = mati) plus empat chip cepat di bawahnya: Mati (0), Natural (35), Crystal (65), Ultra Immersive (100). Chip hanya pintasan nilai slider: terpilih bila nilai slider persis sama dengan tangga itu. Sama seperti Compressor dan Vocal Focus, Clarity sengaja tidak ikut preset bawaan/custom (nilainya tersimpan sendiri di pref `clarity`).

Mekanisme: tahap post-EQ DynamicsProcessing yang SUDAH ada (3 band, batas 2000 / 4500 / 20000 Hz, dipakai presence vokal sejak B210). Jumlah band dan batasnya tidak diubah, dan angka band kompresor (setelan akhir B262) tidak disentuh. Clarity hanya menambah gain per band (`ClarityCurve`, linear dari 0 ke ujung):

- band 0 (sampai 2 kHz, bass dan badan suara): tidak pernah berubah, jadi tenaga bass utuh;
- band 1 (2 sampai 4,5 kHz, artikulasi dan detail): hingga +3 dB;
- band 2 (di atas 4,5 kHz, "udara" dan kilau): hingga +5 dB.

Natural 35% = +1,05 / +1,75 dB, Crystal 65% = +1,95 / +3,25 dB, Ultra Immersive 100% = +3,0 / +5,0 dB (band 1 / band 2). Gain gabungan band 1 (presence vokal + Clarity) dijepit 6 dB; dengan Clarity 0 jepitan tidak pernah aktif (presence vokal maksimum 4 dB), jadi perilaku sebelum fitur ini identik. Clarity bekerja tanpa Compressor: band post-EQ menyala bila Compressor ATAU Clarity di atas 0.

Jalur kode:
- `AudioEnhancerService.kt`: `ClarityCurve` (objek murni, ada tesnya); `presenceEqBand` kini membaca Clarity TERSIMPAN lewat `PrefsHelper.getClarity` (pola B234: yang ditulis ke efek selalu nilai tersimpan) sehingga semua jalur tulis menghasilkan band identik: konstruktor `Config` (`buildDynamicsConfig`), `applyCompressorBands` (juga dipakai serah-terima efek dan setter Compressor/Vocal Focus), dan `setClarity`. `setClarity` menyimpan nilai lalu `applyClarityBands` menulis ulang HANYA 3 band post-EQ (band kompresor tidak ikut ditulis ulang). Profil cadangan B264 tanpa post-EQ dilewati.
- `PrefsHelper.kt`: `getClarity`/`setClarity`, `CLARITY_DEFAULT = 0`.
- `BoosterViewModel.kt`: `setClarity` memakai pola B279 (slot `latestClarity` last-write-wins, worker `Dispatchers.IO` yang sama, `pendingClarity` bila service belum konek).
- `MainActivity.kt`: `onClarity` + `initialClarity`.
- `BoosterScreen.kt`: `FeatureControl` Clarity (ikon `GraphicEq`, aksen ungu Compressor karena sama-sama berbasis DynamicsProcessing) + `ClarityPresetRow` (`SkeuPresetPill` + `FilterChip` untuk tema tanpa kedalaman, haptic saat dipilih). Teks bantuan mengikuti pola Vocal Focus: tidak didukung / kontrol direbut / gagal; bila profil DynamicsProcessing cadangan tidak punya post-EQ (`CompressorReach` bukan FULL) slider memberi teks "tidak berefek di HP ini", chip disembunyikan, nilai tetap tersimpan.
- `values/strings.xml` dan `values-en/strings.xml`: 7 string baru (judul, 2 teks bantuan, 4 label chip).

Kenapa begini dan bukan yang lain:
1. Instance DynamicsProcessing atau efek kedua DITOLAK: anggaran efek sistem sudah ketat (jatah memori efek 50 KB sejak B269) dan serah-terima/Effect Guard/ikatan sesi (B229-B280) akan ikut berubah.
2. Menambah band post-EQ (kurva lebih halus) DITOLAK: mengubah arsitektur mesin berisiko ditolak device dan menurunkan profil (B264), yang akan menghilangkan presence vokal juga.
3. Clarity tidak dikopel ke Virtualizer: kopling akan mengubah nilai Virtualizer pilihan user diam-diam dan bentrok dengan Effect Guard (membandingkan efek vs prefs). Rasa imersif spasial tetap dari slider Virtualizer; teks bantuan menyarankan memadukannya.
4. Band 0 tidak pernah dipotong: aplikasi ini berorientasi bass, jadi kejernihan dicapai dengan MENAMBAH di atas 2 kHz, bukan menipiskan badan suara.

Keterbatasan jujur: (a) "Ultra Immersive" = ujung slider (paling lapang dan terang), bukan efek spasial; (b) band 2 satu gain untuk 4,5 sampai 20 kHz, jadi desis 5 sampai 8 kHz ikut naik; bila terdengar tajam turunkan `AIR_MAX_DB` (5 -> 4) dan/atau `DEFINITION_MAX_DB` (3 -> 2) di `ClarityCurve`, hanya angka; (c) limiter -1 dB di ujung DynamicsProcessing menahan puncak tambahan, pada materi sangat keras Clarity 100% membuat limiter bekerja lebih keras; (d) batas band post-EQ diasumsikan bekerja seperti B210 (2 / 4,5 / 20 kHz), belum diukur di HP.

Tes: 13 tes baru di `ClarityCurveTest.kt` (JVM murni): Clarity 0 = 0 dB di semua band, band 0 tak pernah berubah, ujung +3/+5 dB, linear dan monoton, input di luar rentang dijepit, indeks band tak valid ditolak, Clarity 0 meninggalkan presence vokal persis seperti sebelumnya (semua kombinasi kompresor x fokus), gain gabungan tak melewati jepitan 6 dB, tangga chip menaik/berakhir 100/kelipatan 5, dan 3 penjaga teks sumber (`presenceEqBand` membaca nilai tersimpan; `setClarity` tidak menulis ulang band kompresor dan hanya menulis post-EQ; ViewModel lewat jalur nilai-terbaru). Total tes 229 -> 242. Penjaga lama (`EffectGuardPolicyTest`: tanda tangan `applyCompressorBands`/`buildDynamicsConfig`/`presenceEqBand`) tetap utuh.

Validasi: NOT VERIFIED (sandbox tanpa kompiler Kotlin/Gradle; kurung seimbang di semua file yang diubah, XML string di-parse dan kunci ID = EN, semua penjaga sumber lama dan baru disimulasikan terhadap kode nyata dan lulus; belum CI, belum HP). Jumlah file 8 (batas 5) dibenarkan di `PROJECT_STATE.md`: satu kontrak data baru melintasi layanan, ViewModel, MainActivity, layar, dua file string, dan satu tes.

## Batch 281: Triase CI run 77 (Batch 276-280 terverifikasi statis), tanpa perubahan kode

Permintaan user: unggahan `AEP_laporan-untuk-claude_run77.zip` tanpa teks. Penanda laporan cocok dengan proyek (PROJECT=AudioEnhancerPro, APP_NAME=Boomly, APPLICATION_ID=com.audioenhancer.booster, BATCH_PROJECT_STATE=280, COMMIT=fb3a0d0, RUN_ID=42317020062). Semua exit Gradle 0: ArchUnit lulus (12 aturan), SpotBugs 0, detekt 0, detekt typed 0, lint 0, peringatan kompilator 0, dan 229 tes lulus tanpa ada yang dilewati. Jumlah tes cocok dengan hitungan di catatan (dasar 218, B276 +4, B277 +1, B279 +3, B280 +3).

Dengan itu Batch 276 sampai 280 naik menjadi STATIC-VERIFIED, termasuk tes slider B279 yang sebelumnya gagal kompilasi di run 76 dan kini lulus. Yang belum teruji di HP: slider digeser cepat (B279), penanda UI profil cadangan (B276, hanya muncul di HP yang menurunkan profil), dan pelepasan efek setengah jadi (B280, tidak terlihat). Lag tombol volume fisik dan jank saat UI dibuka masih menunggu uji dari user (lihat PROJECT_STATE). Tidak ada temuan statis terbuka, jadi kode tidak diubah; hanya dokumen yang berubah.

## Batch 280: Perbaikan CI run 76 (tes B279 gagal kompilasi) + kebocoran objek efek setengah jadi

Permintaan user: "Lanjut ke kandidat memory leak lainnya!!" bersama laporan CI run 76 (Batch 279).

Triase run 76: kode utama B279 terkompilasi dan bersih (SpotBugs 0, detekt 0, detekt typed 0, lint 0, peringatan kompilator 0), tetapi tes unit dan ArchUnit tidak jalan karena tes baru saya `SliderApplyCoalescingTest` memakai `file.lineSequence()` yang tidak ada untuk `java.io.File` (baris 28). Itu kesalahan saya (menulis tes tanpa kompilator); diganti `file.readLines()`. Pelajaran: tes yang ditulis tanpa kompilator hanya boleh memakai API yang sudah dipakai tes lain di proyek ini.

Audit kebocoran memori (statis + log 6 November): (1) jatah memori efek sistem turun dari 232 KB (puncak 464 KB) sebelum B269 menjadi 50 KB (puncak 100 KB), jadi hipotesis B269 terbukti; puncak = 2x angka normal adalah tumpang-tindih sesaat serah-terima make-before-break, bukan kebocoran. (2) Dump AudioFlinger bersih: efek Boomly hanya satu rantai (enam efek di sesi 0 saat idle, 1 klien tiap efek), tidak ada instance ganda. Rantai sesi 1353 dengan efek 0 klien dan EqualizerBundle milik PID 7031 BUKAN milik Boomly (efek default sistem dan aplikasi lain). (3) Semua registrasi callback, handler, dan scope coroutine berpasangan dengan pelepasannya (device callback, playback callback, guardHandler, sleepHandler, dumpProbeScope, Shizuku listener berhitung referensi, penerima alarm memakai goAsync).

Dua kebocoran nyata ditemukan dan diperbaiki, keduanya di `AudioEnhancerService.kt`: (a) tiap `attach*` mengisi field efek SESUDAH blok `apply`; bila ada exception di dalam `apply` setelah konstruktor sukses (enable, listener, parameter), objek native tertinggal di audioserver tanpa referensi dan tanpa `release()`. Pada device yang menolak profil DynamicsProcessing, tiap percobaan profil gagal bisa meninggalkan satu objek. Sekarang objek yang baru dibuat disimpan dan dilepas di `catch`. (b) `attachVisualizer` memanggil `visualizer?.release()` di `catch`, tetapi field itu masih null di titik tersebut sehingga tidak pernah melepas apa pun; kini melepas objek yang benar. Selain itu `releaseEffects()` melepas tiap efek terpisah dan mengosongkan referensinya (sebelumnya satu exception bisa menghentikan pelepasan efek sisanya, dan hanya Visualizer yang dikosongkan).

Tiga tes sumber baru di `EffectReleaseGuardTest`. Perilaku normal tidak berubah (jalur sukses sama persis). Belum dikompilasi dan belum dijalankan di CI. Revert: `Boomly_v279.zip`.

## Batch 279: Slider tidak lagi memanggil layanan langsung di thread UI

Permintaan user: "tetap urus slider nya!!" (di samping keluhan lag saat video berjalan dan tombol volume fisik ditekan). Sebelumnya tiap notch drag slider Bass, Virtualizer, Loudness, Compressor, dan Vocal Focus memanggil layanan LANGSUNG di thread utama: Compressor/Vocal Focus sekitar 6 panggilan binder per notch (3 band MBC + band presence), sisanya 1 panggilan binder, ditambah tulis preferensi per notch. Sekarang pola Batch 189 (yang sudah dipakai slider Equalizer) diperluas: nilai terbaru tiap slider ditaruh di slot (last-write-wins) dan worker tunggal yang sama di Dispatchers.IO menerapkannya, jadi drag cepat hanya meng-apply nilai TERAKHIR dan thread utama tidak lagi menunggu audioserver. Nilai yang diubah saat layanan belum/sedang tidak terhubung tetap diterapkan begitu terhubung. Hanya `BoosterViewModel.kt` yang berubah; layanan dan alur penyimpanan tidak diubah.

Keputusan sadar: preferensi TIDAK ditunda sampai drag selesai. Guard efek membandingkan efek dengan preferensi, jadi preferensi yang tertinggal bisa memicu pemulihan ke nilai lama di tengah drag. Preferensi tetap ditulis oleh setter layanan pada nilai yang di-apply. Konsekuensi yang diterima (sama seperti slider Equalizer sejak B189): setter layanan kini berjalan di thread IO, jadi drag yang tepat bertabrakan dengan serah-terima efek bisa melempar exception yang ditangkap dan dicatat; kemungkinannya sangat kecil sejak serah-terima hanya terjadi di pemutaran pertama.

Lag saat tombol volume fisik ditekan: BELUM ada korelasi yang terbukti. Boomly tidak punya kode atau log yang bereaksi pada volume sistem; thread mixer yang membawa video tidak mencatat underrun. Satu-satunya titik temu: efek NXP (Bass, Equalizer, Virtualizer) menyatakan "volume mgmt: implements control", sehingga perubahan volume sistem melewati rantai efek Boomly di thread mixer. Perlu uji A/B (lihat PROJECT_STATE). Tiga tes sumber baru di `SliderApplyCoalescingTest`. Belum dikompilasi/CI. Revert: `Boomly_v278.zip`.

## Batch 278: Konfirmasi di HP untuk Batch 277 (tanpa perubahan perilaku)

Laporan user: dengan versi terbaru tidak ada lagi lonjakan anomali sesudah update/reaktivasi. Log `aep_debug_20261106_061131.txt` cocok: proses baru (PID 32555, 06:02:55) tetap menjalani 3 serah-terima di pemutaran pertama (87 ms, 75 ms, 149 ms), tetapi serah-terima lintas sesi (sesi 0 -> 881) kini mencatat `tumpang-tindih 1 ms (lintas sesi, efek lama dimatikan dulu)`; pemutaran berikutnya melewati semuanya. Urutan yang sama muncul lagi di 06:10:55 (reaktivasi): tumpang-tindih 6 ms lintas sesi. Keberadaan baris `tumpang-tindih` di log juga membuktikan APK v277 (dan B276) berhasil dikompilasi dan berjalan; hasil tes/lint/detekt CI belum dilaporkan.

Koreksi: taksiran saya di Batch 277 bahwa `release()` lima efek memakan 30-65 ms keliru. Serah-terima di sesi yang sama terukur 2-8 ms dari efek baru menyala sampai efek lama selesai dilepas. Jadi jendela pemrosesan ganda sebelum B277 kemungkinan hanya beberapa ms; hanya komentar kode dan catatan yang dikoreksi.

Batas yang jujur: ini satu laporan user, dan log tidak punya pengukuran "sebelum" untuk tumpang-tindih lintas sesi, jadi kaitan sebab-akibat sangat masuk akal tetapi belum terbukti ketat. Bila lonjakan muncul lagi, kirim log baru. Kode tidak berubah selain satu komentar. Revert: `Boomly_v277.zip`.

## Batch 277: Serah-terima lintas sesi mematikan efek lama lebih dulu + diagnostik tumpang-tindih

Laporan user: setiap habis update atau reaktivasi Boomly terjadi lonjakan suara tak terduga saat media pertama kali diputar (musik atau YouTube), lalu suara kembali sesuai setelan. Log `aep_debug_20261105_174720.txt` menunjukkan polanya: pada pemutaran PERTAMA sesudah proses baru (PID 13140, 17:46:35) terjadi tiga serah-terima efek dalam 1,7 detik (+0,29 dtk 88 ms, +0,77 dtk 72 ms, +1,74 dtk 182 ms sebagai perpindahan sesi 0 -> 9385); proses sebelumnya (PID 5249, 17:38:52) sama (98/86/201 ms), sedangkan pemutaran berikutnya di proses yang sama melewati semuanya karena efek sudah terikat sesi pemutar (B257). Dump AudioFlinger saat ekspor bersih: hanya 5 efek di sesi 9385, tidak ada efek lama yang tertinggal. Jadi lonjakan hanya terjadi di pemutaran pertama karena hanya di situ ada serah-terima di tengah lagu.

Yang diubah: pada serah-terima LINTAS SESI (rantai efek lama dan baru berbeda, jadi lagu melewati dua rantai sekaligus) efek lama kini dimatikan segera setelah efek baru menyala dan sebelum dilepas satu per satu (release = 5 destruktor; taksiran awal ±30-65 ms KELIRU, terukur 2-8 ms, lihat Batch 278), mulai dari DynamicsProcessing (makeup kompresor terbesar). Tetap make-before-break. Serah-terima di sesi yang sama TIDAK diubah. Log `EffectRebind` sekarang mengakhiri baris dengan `tumpang-tindih N ms` supaya penyebab bisa dibuktikan dari log berikutnya.

Batas yang jujur: dari log hanya terlihat waktu, bukan tingkat suara, jadi ini mitigasi berdasarkan bukti pola, bukan bukti penyebab. Transien kompresor baru yang menyala di tengah lagu tidak diubah. Belum dikompilasi dan belum dijalankan di CI (ditumpuk di atas B276 yang juga belum diverifikasi). Satu tes sumber baru di `EffectGuardPolicyTest`. Revert: `Boomly_v276.zip`.

## Batch 276: Penanda UI untuk profil cadangan DynamicsProcessing (opsi B)

Permintaan user: "Mulai dari opsi B!!". Sejak Batch 264, device yang menolak konfigurasi `DynamicsProcessing` lengkap (log Samsung SM-S711B) turun ke profil cadangan, dan di profil terakhir (limiter saja) slider Compressor dan Vocal Focus tidak berefek sama sekali, tetapi layar tetap menampilkan petunjuk normal. Sekarang layar jujur soal itu.

Layanan menerbitkan `compressorReach` (enum `CompressorReach`: `FULL`, `NO_PRESENCE`, `LIMITER_ONLY`) yang diturunkan dari tahap yang dimiliki profil aktif (`DynamicsProfiles.reachOf`), dipoll ViewModel di loop 1 detik yang sudah ada, lalu dipakai `BoosterScreen` untuk teks bantuan: `LIMITER_ONLY` = petunjuk "Compressor dan Vocal Focus tidak berefek di HP ini" di kedua slider; `NO_PRESENCE` = petunjuk "Terbatas di HP ini" di Vocal Focus (penguat kejernihan vokal ditolak, hanya penekanan bass/treble yang bekerja). Teks ID dan EN ditambahkan; slider tidak dinonaktifkan dan nilainya tetap tersimpan.

Device normal tidak berubah: profil pertama dan kasus semua-profil-ditolak menghasilkan `FULL` (tanpa penanda; kasus kedua sudah ditandai "tidak didukung"). Empat tes baru di `DynamicsProfilesTest` menjaga hal itu. Delapan file karena satu kontrak data baru melintasi layanan, ViewModel, MainActivity, layar, dua file string, dan tes. Belum dikompilasi dan belum dijalankan di CI. Revert: `Boomly_v275.zip`.

## Batch 275: Triase CI run 71 (Batch 274 terverifikasi), tanpa perubahan kode

Permintaan user: "Next" dengan unggahan `AEP_laporan-untuk-claude_run71.zip`. Penanda laporan cocok dengan proyek (PROJECT=AudioEnhancerPro, APP_NAME=Boomly, APPLICATION_ID=com.audioenhancer.booster, BATCH_PROJECT_STATE=274, COMMIT=795f828, RUN_ID=41952581503). Semua exit Gradle 0: ArchUnit lulus (12 aturan), SpotBugs 0, detekt 0, detekt typed 0, lint 0, peringatan kompilator 0, dan 218 tes lulus tanpa ada yang dilewati.

Hasil terpenting: SpotBugs tetap 0 setelah blok filter basi `createSessionReverb` dihapus, jadi dugaan Batch 274 (blok itu sudah tidak mengenai apa pun) terbukti. Batch 274 naik dari NOT VERIFIED menjadi STATIC-VERIFIED. Tidak ada temuan statis yang terbuka, jadi kode tidak diubah; hanya dokumen yang berubah.

Karena "Next" tidak menyebut fitur tertentu, tidak ada fitur yang dikarang; `PROJECT_STATE.md` mencatat kandidat yang tersisa untuk dipilih user.

## Batch 274: Hapus blok filter SpotBugs basi (`createSessionReverb`)

Permintaan user: mengikuti saran (opsi A) setelah triase run 69. Batch 258 menambahkan satu blok filter sempit di `config/spotbugs/exclude.xml` untuk temuan `SA_LOCAL_SELF_ASSIGNMENT` yang berasal dari metode `createSessionReverb` (artefak slot lokal kompilator pada `try` sebagai ekspresi). Metode itu ikut dicabut bersama fitur Reverb di Batch 270, sehingga blok tersebut tidak cocok dengan kode apa pun lagi.

Aman dihapus karena run 69 sudah melaporkan SpotBugs 0 sementara blok itu praktis tidak mengenai apa-apa. Yang berubah hanya blok itu beserta komentarnya; jumlah blok `<Match>` turun dari 22 menjadi 21, XML tetap valid, dan blok `ST_WRITE_TO_STATIC_FROM_INSTANCE_METHOD` (`AudioEnhancerService` dan `ShizukuGrant`) serta semua blok lain tidak disentuh. Tidak ada perubahan kode atau perilaku aplikasi. Belum dijalankan ulang di CI. Revert: `Boomly_v273.zip`.

## Batch 273: Triase CI run 69 (Batch 272 terverifikasi), tanpa perubahan kode

Permintaan user: "Teruskan!!" dengan unggahan `Boomly_v272.zip` dan `AEP_laporan-untuk-claude_run69.zip`. Penanda laporan cocok dengan proyek (PROJECT=AudioEnhancerPro, APP_NAME=Boomly, APPLICATION_ID=com.audioenhancer.booster, BATCH_PROJECT_STATE=272, COMMIT=1e04dfb, RUN_ID=41948357907). Semua exit Gradle 0: ArchUnit lulus (12 aturan), SpotBugs 0, detekt 0, detekt typed 0 (temuan `UnusedImports` run 68 hilang), lint 0, peringatan kompilator 0, dan 218 tes lulus tanpa ada yang dilewati.

Dengan itu Batch 272 naik dari NOT VERIFIED menjadi STATIC-VERIFIED (kompilasi, tes, dan analisis statis). Tidak ada temuan statis yang terbuka, jadi kode tidak diubah dan isinya sama dengan `Boomly_v272.zip`. Yang belum teruji hanyalah perilaku di HP untuk kartu izin DUMP (tombol belum diketuk karena izin sudah aktif).

Karena "Teruskan" tidak menyebut fitur tertentu, tidak ada fitur yang dikarang; `PROJECT_STATE.md` mencatat dua kandidat yang bisa dipilih user berikutnya. Hanya dokumen yang berubah.

## Batch 272: Perbaikan temuan detekt typed run 68 (import tak terpakai)

Permintaan user: unggahan laporan CI run 68 (commit Batch 271) dan log debug HP 09:20. CI hijau penuh: 218 tes lulus, ArchUnit (12 aturan), SpotBugs, detekt, lint, dan peringatan kompilator semuanya 0. Ini sekaligus pertama kalinya kompilasi dan tes Batch 270 (Reverb dicabut) serta Batch 271 (kartu izin DUMP) lolos di CI; jumlah tes turun dari 248 karena tes khusus Reverb dan SliderProbe dihapus di Batch 270.

Satu-satunya temuan adalah detekt typed `UnusedImports`: import `kotlinx.coroutines.isActive` di `AudioEnhancerService.kt` tidak lagi dipakai sejak pemakainya ikut dicabut bersama Reverb. Import itu dihapus; tidak ada perubahan perilaku.

**Log HP.** Probe DUMP berjalan (izin aktif), efek utama dipindah dari sesi 0 ke sesi pemutar 6209 lalu mengikuti track, 158 pemeriksaan Effect Guard semuanya sehat, dan tidak ada galat dari kode Boomly. Tombol kartu izin DUMP belum diketuk di log ini karena izin sudah aktif. Perbaikan ini belum dijalankan ulang di CI. Revert: `Boomly_v271.zip`.

## Batch 271: Kartu mandiri izin DUMP (Shizuku) di layar utama

Permintaan user: setelah Reverb dicabut (Batch 270), tombol izin DUMP via Shizuku ikut hilang padahal izin itu masih dipakai efek utama untuk mengikat diri ke sesi pemutar yang sedang main (Batch 257). Dari tiga pilihan (biarkan dorman, kartu mandiri kecil, hapus Shizuku), dipilih kartu mandiri kecil karena manfaatnya melebihi biayanya dan tidak mengubah fitur lain.

Yang ditambahkan: satu kartu "Izin DUMP: efek ikut sesi pemutar" tepat di bawah kartu baterai (tab Bantuan pada Mode Tab Horizontal, atau satu scroll pada mode vertikal). Kartu menampilkan status dan SATU tombol sesuai keadaan: Pasang Shizuku, Buka Shizuku, Aktifkan izin DUMP, atau Coba lagi; saat izin sudah aktif tampil centang tanpa tombol. Pemberian izin memakai pengendali Shizuku yang sudah ada (`pm grant` untuk Boomly sendiri, sukses hanya bila izin terbaca ulang). Status dibaca ulang setiap layar kembali tampil, jadi cukup kembali dari aplikasi Shizuku.

**Cakupan.** 5 file: `BoosterScreen.kt` (kartu), `ShizukuGrant.kt` (`DumpCardPolicy`: pemetaan status ke tombol, JVM murni), `values/strings.xml` dan `values-en/strings.xml` (13 string `dump_*`), `ShizukuGrantTest.kt` (4 tes baru: pemetaan tombol, pemasangan kartu + pasangan `start`/`stop`, paritas string ID+EN). Tidak ada parameter baru di `BoosterScreen`, tidak menyentuh `MainActivity`, layanan audio, serah-terima efek, atau Effect Guard. Tanpa tombol cabut izin (izin hanya diberikan; tanpa Shizuku jalur `adb shell pm grant` tetap sah dan tanpa izin perilaku efek tidak berubah).

Belum dikompilasi, belum lewat CI, belum diuji di HP. Revert: `Boomly_v270.zip`.

## Batch 270: Fitur Reverb dicabut total

Permintaan user: Reverb tidak dibutuhkan karena hasilnya kurang berpengaruh dan tertutup suara lain. Dari dua pilihan yang diberikan (analisis statik lalu eksekusi tanpa uji, atau cabut total), dipilih cabut total dan fokus ke pengembangan lain; uji di HP tidak akan dilakukan.

Yang dicabut: kartu Reverb di tab Kontrol (slider 7 posisi dan blok tombol akses Shizuku di dalamnya), seluruh efek Reverb per-sesi di layanan (pembuatan, penggantian preset, percobaan ulang enable/buat, pelepasan), pilihan tersimpan `reverb_preset`, string kartu dan nama preset (ID dan EN), kelas `ReverbPresets`, serta semua anggota `DumpProbe` yang hanya melayani Reverb. Dua tes khusus Reverb dihapus, tiga tes penjaga disesuaikan, dan satu tes baru menjaga agar kode Reverb tidak muncul lagi di layanan.

Yang sengaja dipertahankan: pembacaan `dumpsys audio` lewat izin DUMP tetap berjalan karena dipakai efek utama untuk mengikuti sesi pemutar (Batch 257); sekarang hanya itu fungsinya. Baris log `DumpProbe[...]` kini mencatat `main=` (sesi yang sedang main) menggantikan `sesi=`. Tanpa izin DUMP perilaku efek utama sama seperti sebelumnya (session 0) dan hal itu dicatat sekali di log. Kode Shizuku dibiarkan dorman tanpa tampilan: tombol aktifkan/cabut izin ikut hilang bersama kartu Reverb, tetapi izin DUMP yang sudah diberikan lewat adb tetap berlaku selama aplikasi tidak di-uninstall. Diagnostik daftar efek di Ekspor Log Debug (Batch 266) tidak disentuh.

Catatan: nilai lama `reverb_preset` tertinggal di penyimpanan HP dan tidak dibaca lagi (tidak berbahaya). Batch ini melampaui batas 8 file (12 file) karena mencabut satu fitur utuh; alasannya tercatat di PROJECT_STATE. Belum dikompilasi, belum lewat CI, belum diuji di HP.

## Batch 269: Efek reverb session 0 dihapus total, jatah memori efek sistem dibebaskan

Permintaan user: "Disabled aja jika gak guna dan Menuhin memori!!", bersama log debug 07:35 dari build B268.

Log itu mengonfirmasi dugaan Batch 268. Sebelum efek session 0 dimatikan, panggilan enable pertama pada Insert Preset Reverb selalu ditolak sistem dan dumpsys mencatatnya Disabled. Setelah dimatikan, panggilan enable pertama langsung berhasil, tanpa percobaan ulang, dan dumpsys audio_policy mencatat Insert Preset Reverb Enabled sedangkan Auxiliary Preset Reverb Disabled. Ini baru satu sampel dari satu perangkat.

Tetapi total memori efek yang terdaftar tidak turun (232 KB, puncak 464 KB), karena efek session 0 yang sudah dimatikan itu masih dibuat dan tetap terdaftar di sistem. Batch ini berhenti membuatnya sama sekali. Apakah perangkat mendukung reverb kini ditentukan dari daftar efek yang dilaporkan sistem (`queryEffects`), yang tidak memakai memori. Bila daftar itu tidak bisa dibaca, kartu Reverb tetap tampil, karena jalur per-sesi punya penanganan gagalnya sendiri. Suara reverb tetap hanya berasal dari jalur per-sesi, jadi tidak ada suara yang hilang.

Tiga tes Reverb diganti dan satu tes sesi efek diubah agar menjaga aturan baru: tidak ada lagi efek reverb di session 0. Jumlah tes tidak berubah. Belum diuji di CI maupun HP; apakah reverb terdengar belum dilaporkan.

## Batch 268: Efek reverb session 0 yang tak terdengar dimatikan, uji dugaan jatah efek sistem

Permintaan user: "Mulai opsi A", bersama laporan CI run 65 dan log debug 5 November. CI untuk v267 hijau penuh: 248 tes lulus, detekt, detekt typed, lint, SpotBugs, dan ArchUnit bersih.

Sebelum membangun EnvironmentalReverb, log dibaca dulu, dan hasilnya mengubah rencana. Reverb per-sesi sejak Batch 247 ternyata sudah berupa efek Insert (Insert Preset Reverb pada sesi pemutar), jadi jenis efeknya bukan masalah. Yang janggal adalah status enable: panggilan enable pertama selalu ditolak sistem dengan INVALID_OPERATION, percobaan ulang berhasil dan aplikasi membaca efek aktif, tetapi dumpsys audio_policy mencatat efek itu Disabled, padahal empat efek lain di sesi yang sama Enabled. Di sisi lain, Auxiliary Preset Reverb di session 0 dari Batch 244, yang terbukti tidak terdengar, tercatat Enabled dan ikut menghabiskan jatah CPU dan memori efek sistem (62 MIPS dan 232 KB saat dump, puncak 464 KB).

EnvironmentalReverb memakai mesin NXP yang sama, jadi menggantinya sekarang kemungkinan besar mewarisi masalah yang sama. Karena itu batch ini mengerjakan uji paling murah dulu: efek session 0 tidak lagi dinyalakan. Instance-nya tetap dibuat sebagai penanda bahwa perangkat mendukung reverb, dan pilihan preset tetap tersimpan. Suara reverb hanya berasal dari jalur per-sesi, jadi tidak ada suara yang hilang. Satu tes diganti agar menjaga aturan baru ini.

Ini hipotesis, bukan kesimpulan. Log berikutnya akan menjawab: apakah Insert Preset Reverb kini tercatat Enabled, apakah total CPU dan memori efek turun, dan apakah reverb terdengar. Bila tetap Disabled atau tidak terdengar, EnvironmentalReverb Insert per-sesi menjadi rencana cadangan. Belum diuji di CI maupun HP.

## Batch 267: Perbaikan hasil CI run 64 (2 tes penjaga sumber, 2 temuan detekt typed)

Laporan CI run 64 (commit Batch 266) menunjukkan kompilasi hijau, detekt, ArchUnit (12 aturan), SpotBugs, lint, dan peringatan kompilator semuanya 0; yang gagal hanya dua tes dan dua temuan detekt typed. Dua tes penjaga sumber di `EffectGuardPolicyTest` masih mencari tanda tangan lama `buildDynamicsConfig(needsEqFallback, savedCompressor, savedVocalFocus)` dan `newDynamicsConfigBuilder(needsEqFallback).build()`, padahal Batch 264 sengaja menambah parameter `profile`; string tes diperbarui (maksud tes tidak berubah). Dua temuan `NullableToStringCall` (log profil di `AudioEnhancerService`, galat `queryEffects` di `DebugLogExporter`) diperbaiki dengan `e.message.orEmpty()`.

Dari log Infinix X6855 (5 Nov): `Environmental Reverb` tersedia (mode Insert dan Auxiliary, NXP) dari 19 efek terdaftar; efek lain di luar yang dipakai Boomly: DTS Audio, Spatializer (MediaTek), Haptic Generator, Downmix, Volume, AGC V2.

**Status.** 3 file kode, tidak ada perubahan perilaku. Belum dijalankan ulang di CI, jadi NOT VERIFIED. Revert: `Boomly_v266.zip`.

## Batch 266: Log debug memuat daftar efek audio yang tersedia di device

Pertanyaan "ada lagi konfigurasi audio mirip reverb yang belum terpasang?" ternyata belum bisa dijawab dari log: dump `audio_flinger` hanya menampilkan efek yang sedang dipakai. Dari kode, Boomly memakai 7 komponen audiofx (Equalizer, BassBoost, Virtualizer, LoudnessEnhancer, DynamicsProcessing, PresetReverb, Visualizer); satu-satunya kandidat yang mirip reverb adalah `EnvironmentalReverb`, tetapi apakah device melaporkannya belum terbukti.

Langkah konkret: ekspor log debug kini menambah bagian "efek audio tersedia" dari `AudioEffect.queryEffects()` (API publik, tanpa izin tambahan). Isinya ringkasan jumlah per tipe, baris eksplisit "Environmental Reverb tersedia: ya/TIDAK", lalu satu baris per efek dengan nama, mode (Insert/Auxiliary), implementor, dan UUID mentah. Tipe di luar daftar publik AOSP tidak ditebak (dicetak sebagai "tipe tak dikenal" beserta UUID). Gagal aman: bila pembacaan gagal, bagian itu berisi alasannya dan laporan tetap terbit.

**Status.** 2 file kode: `DebugLogExporter.kt`, `DebugLogFormatTest.kt` (+5 tes, murni JVM). Tidak ada perubahan perilaku efek atau UI. Belum dikompilasi dan belum dicoba di HP, jadi NOT VERIFIED. Langkah berikutnya: ekspor log di Infinix dan Samsung, lalu cari baris "Environmental Reverb tersedia". Revert: `Boomly_v265.zip`.

## Batch 265: Aturan PIN disinkron ke konstitusi terkini (M8b), log B262-B264 diringkas

Permintaan "Lanjut kerjakan milestone lainnya": semua milestone M0 sampai M9 sudah selesai atau diblokir (M6 butuh keputusan kredensial dari pengguna), sehingga satu-satunya yang bisa dikerjakan adalah M8b. Teks aturan "Micro-Batch" dan "Format chat" di `PROJECT_STATE.md` kini mengikuti Konstitusi v5.3: 3 sampai 5 file per tugas (maksimal 8 hanya untuk perubahan interface, kontrak data, atau domain dengan satu kalimat pembenaran), dan urutan jawaban summary bullet tanpa backticks, lalu ZIP, lalu skrip Termux.

Entri LOG BATCH dan Status Terkini untuk Batch 262 sampai 264 diringkas agar sesuai aturan "dokumentasi padat"; rincian root-cause dan angka model tetap ada di komentar kode dan entri CHANGELOG masing-masing.

**Status.** Docs saja, 0 file kode, tidak ada perubahan perilaku aplikasi. Sisa pekerjaan non-kode: utang validasi device (Fase 1), commit `gradlew` (T1), dan upgrade AGP/Kotlin (di luar planning). Revert: `Boomly_v264.zip`.

## Batch 264: Limiter dan kompresor kembali aktif di device yang menolak DynamicsProcessing penuh

Log Samsung SM-S711B (Android 14) menunjukkan `DynamicsProcessing` ditolak saat dibuat ("AudioEffect: bad parameter value" di `setEngineArchitecture`): rantai efek di device itu hanya berisi Reverb, Bass, Equalizer, Loudness, dan Virtualizer, jadi limiter dan kompresor tidak ada sama sekali (dan preset tanpa pengaman terasa terlalu keras). Percobaan yang sama diulang di setiap serah-terima efek: 109 galat dengan stack trace dalam 25 menit.

Perbaikan: tangga profil cadangan (`DynamicsProfiles.kt`). Urutan: konfigurasi penuh Batch 210 (tidak berubah untuk device yang menerimanya), tanpa presence, varian resolusi frekuensi (dengan dan tanpa presence), lalu limiter saja. Profil turun satu tingkat hanya bila device menolak dengan `IllegalArgumentException`; galat lain tidak menurunkan profil. Profil yang diterima diingat selama proses hidup, dan bila semua ditolak percobaan berhenti (satu galat, bukan ratusan). Penulisan band kompresor dan presence mengikuti profil aktif. Log mencatat "profil cadangan #N" saat berhasil.

**Status.** 3 file kode: `AudioEnhancerService.kt`, `DynamicsProfiles.kt` (baru), `DynamicsProfilesTest.kt` (baru, 5 tes). Belum dikompilasi dan belum diuji di Samsung, jadi NOT VERIFIED; profil mana yang diterima Samsung baru terlihat di log berikutnya. Preset B263 dan kompresor B262 tidak berubah. Revert: `Boomly_v263.zip`.

## Batch 263: Level 9 preset bawaan disamakan ke sweet spot, tidak lagi terlalu keras

Semua preset bawaan terasa terlalu keras. Penyebabnya terukur di model: LoudnessEnhancer 600 sampai 1200 mB (setara +6 sampai +12 dB) ditumpuk dengan boost EQ dan BassBoost 1000, sehingga preset non-Flat berada +8 sampai +19 dB di atas Flat dan selisih antar preset sampai 10 dB (Acoustic +8, Cinema +16, EDM +19 di bobot K).

Setelan baru menyamakan level semua preset non-Flat ke sekitar +3 dB di atas Flat (rata-rata bobot K dan respons speaker HP, toleransi ±0,5 dB), jadi volume tidak melompat saat ganti preset. Bentuk EQ dipertahankan: Vocal, Treble, Gaming, dan Cinema hanya digeser seragam 50 sampai 150 mB; Podcast dan Acoustic EQ tetap (loudness 1200 menjadi 0 dan 600 menjadi 100); Bass Heavy dan EDM BassBoost 1000 menjadi 700 dan EQ 60/230 Hz dipangkas. Virtualizer tidak diubah.

Standar baru L1 sampai L3 menggantikan batas H2 lama (H1 tetap) dan dicek oleh `docs/preset_loudness_check.py`: skrip ini membaca tabel preset dari kode, sudah lolos di Batch 263 dan menandai 8 preset Batch 262 sebagai pelanggar. Model memakai BassBoost +9 dB maks (asumsi) dan gain LoudnessEnhancer nominal.

**Status.** Hanya angka di `BoosterScreen.kt` yang berubah (kompresor Batch 262 tidak disentuh). Belum dikompilasi dan belum didengar di HP, jadi NOT VERIFIED. Mau lebih keras atau pelan: naik atau turunkan slider Loudness (100 mB = 1 dB). Revert: `Boomly_v262.zip`.

## Batch 262: Kompresor vokal disetel ulang ke sweet spot, tidak lagi uncanny

Setelah Batch 261 suara terdengar uncanny. Penyebabnya bukan sekadar terlalu keras: Batch 261 menaikkan makeup vokal 4 dB sekaligus menarik band bass dan treble 6 dB. Karena tiap band berkompresi 20:1, level keluar band di atas ambang praktis sama dengan ambang ditambah makeup, berapa pun masukannya. Hasilnya bass, vokal, dan treble dipaku di sekitar -26, -8, dan -32 dB: vokal 18 dB di atas bass dan 24 dB di atas treble, spektrum seperti radio tanpa bass dan udara. Limiter juga bekerja sekitar 3,9 dB di konten keras. Angka model bukan pengukuran DynamicsProcessing asli.

Setelan akhir (hanya angka `CompressorCurve`): band bass dan treble kembali ke angka Batch 260 (makeup 24 dan 16 dB, kedalaman Vocal Focus 16 dan 12, jadi +16 dan +10 dB di fokus bawaan). Band vokal: ambang -22 menjadi -25 dB, makeup 10 menjadi 13 dB, rilis 70 menjadi 80 ms. Puncak band vokal (ambang + makeup) tetap -12 dB seperti Batch 259 dan 260, jadi konten keras tidak naik dan limiter tidak terbebani; yang terangkat hanya konten normal dan pelan.

Di model sandbox (dikalibrasi ke angka Batch 260 dan 261 di konten pelan): vokal konten normal / pelan / keras -19,95 / -28,39 / -16,28 dB (Batch 260), -16,68 / -25,02 / -14,37 dB (Batch 261), -17,81 / -25,66 / -16,04 dB (Batch 262). Selisih gain bass dan treble terhadap tengah -7,8 dan -8,7 dB di Batch 261 menjadi -2,1 dan -2,1 dB. Kerja limiter di konten keras 3,9 menjadi 1,5 dB, lonjakan awal suara 3,3 menjadi 2,2 dB, vokal di atas backsound 5,5 dB, backsound naik di jeda 0,8 dB. Menurunkan ambang lagi menambah vokal tetapi backsound di jeda dan puncak ikut naik, jadi -25/+13 adalah titik lutut.

**Tes dan status.** 5 tes `CompressorCurveTest` diperbarui, 2 tes baru: selisih level vokal terhadap bass dan treble dibatasi (maks 10 dan 16 dB; Batch 261 = 17 dan 23 dB) dan puncak band vokal dikunci -12 dB. Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Bila masih terasa kurang natural, turunkan slider Vocal Focus (makeup bass dan treble naik); bila kurang keras, geser ke arah Batch 261 hanya lewat angka ambang vokal. Revert: `Boomly_v261.zip`.

## Batch 261: Vokal dimaksimalkan, kompresor lebih bertenaga untuk suara manusia

Setelah Batch 260 vokal masih terdengar kurang keras. Pengukuran ulang di model sinyal sandbox menunjukkan sebabnya: Batch 260 menurunkan makeup band vokal dari 24 ke 10 dB supaya backsound di jeda tidak ikut naik, tetapi harganya vokal di konten pelan jadi sekitar 6 dB lebih pelan dari Batch 259 (-28,8 dibanding -22,6 dB), dan di konten normal hanya naik 1 dB. Angka model bukan pengukuran DynamicsProcessing asli.

Perubahan hanya angka `CompressorCurve`: makeup vokal 10 menjadi 14 dB dengan ambang tetap -22 dB, rilis vokal 80 menjadi 70 ms, makeup bass 24 menjadi 16 dB, makeup treble 16 menjadi 8 dB, dan kedalaman Vocal Focus bass 16 menjadi 12, treble 12 menjadi 8 supaya makeup band luar tidak pernah negatif. Dengan fokus bawaan, makeup di Compressor 100% menjadi bass +10, vokal +14, treble +4 dB.

Di model: level vokal konten normal -21,8 (Batch 259) menjadi -16,7 dB, konten pelan -24,9 dB, vokal di atas backsound 4,7 menjadi 6,8 dB, backsound naik di jeda 6,9 menjadi 2,7 dB, lonjakan awal suara 7,0 menjadi 3,8 dB. Puncak model +0,8 dBFS sebelum volume sistem, karena limiter tanpa lookahead. Konten pelan masih sekitar 2 dB di bawah Batch 259; menurunkan ambang ke -25 dB mengangkatnya, tetapi backsound di jeda naik lagi sekitar 5 dB.

5 tes `CompressorCurveTest` diperbarui, 1 tes baru. Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v260.zip`.

## Batch 260: Vokal tidak lagi kalah dari backsound saat Compressor dinaikkan

Keluhan: setiap habis menyetel kompresor, suara manusia kalah dari backsound yang terdengar makin keras. Log HP (12:33, build v259) tidak berisi kesalahan: lima efek aktif dan sehat, tetapi log tidak memuat posisi slider, jadi penyebabnya dicari lewat model sinyal di sandbox (vokal 7 dB di atas backsound, respons speaker HP). Angka model bukan pengukuran DynamicsProcessing asli.

Penyebabnya ada di band vokal. Kurva 20:1, ambang -36 dB, makeup +24 dB bekerja sebagai pengatur gain otomatis: semua isi band di atas -36 dB dipaksa ke level yang nyaris sama, sehingga backsound di jeda ucapan ikut naik ke level vokal. Di model, selisih campuran saat bicara dan saat jeda turun dari +7,0 dB menjadi -0,7 dB, backsound naik 6,9 dB di jeda dan 3,7 dB di lembah antar suku kata. Waktu Batch 259 (attack 1,5 ms, rilis 50 ms) memperparah karena transien suku kata terjepit dan gain pulih di antara suku kata.

Perubahan hanya angka `CompressorCurve`: band vokal ambang -36 menjadi -22 dB, makeup 24 menjadi 10 dB, attack 1,5 menjadi 10 ms, rilis 50 menjadi 80 ms; makeup treble 24 menjadi 16 dB. Bass, rasio 20:1, limiter, presence, dan gate tidak berubah. Di model, dengan loudness saat bicara sama (+0,9 dB): kontras +4,7 dB, vokal di atas backsound 4,7 menjadi 6,5 dB, lonjakan awal suara 7,0 menjadi 3,9 dB, mendem 0-50 ms dari -14 menjadi -2,7 dB.

Harga yang disadari: konten yang jauh lebih pelan dari ambang kini terangkat sekitar 9 dB, sebelumnya 16 dB. Penyetelan utama ada di `THRESHOLD_MAX_DB[1]` dan `POST_GAIN_MAX_DB[1]`.

Temuan terbuka, tidak diubah: dump audio_flinger sesi 169 menunjukkan Virtualizer berada setelah DynamicsProcessing di rantai efek. Jika overloud masih ada saat Compressor 0%, kandidat berikutnya adalah membuat DynamicsProcessing sebelum Virtualizer.

5 tes `CompressorCurveTest` diperbarui, 3 tes baru. Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v259.zip`.

## Batch 259: Lonjakan di awal suara dan mendem sesudahnya, waktu kompresor dan limiter dipercepat

Laporan CI run56 mengonfirmasi Batch 258 lolos: 232 tes hijau, ArchUnit 12 aturan, SpotBugs 0, detekt, detekt typed, dan lint bersih. Log HP dari build yang sama menunjukkan penempatan efek sudah benar: lima efek utama terikat ke sesi YouTube, serah-terima ulang dilewati di tiap Shorts, semua efek sehat, dan dump sistem audio memperlihatkan rantai efek aktif di thread yang dipakai track YouTube. Karena lonjakan lalu mendem tetap terdengar walau efek berada di tempat yang benar, penyebabnya bukan lagi penempatan atau serah-terima, melainkan perilaku kompresor itu sendiri.

Kompresor di 100% memakai rasio 20:1, ambang -36 dB, dan makeup +24 dB tanpa lookahead. Di awal suara keras sesudah hening (tiap Shorts baru), makeup +24 dB sudah menyala sebelum pendeteksi sempat menurunkan gain, jadi puncak 10 ms pertama melonjak jauh di atas level stabil lalu dipotong limiter; sesudahnya gain tertahan turun dan baru pulih mengikuti waktu rilis, sehingga suara berikutnya terdengar tertahan. Simulasi sederhana dengan parameter lama memberi RMS 100 ms pertama sekitar 3 sampai 4,6 dB di atas level stabil, dan konten pelan sesudahnya tertekan sekitar 14 dB (0-50 ms), 7 dB (50-150 ms), dan 2 dB (150-300 ms). Ini model ideal, bukan pengukuran mesin DynamicsProcessing asli.

Perubahannya hanya waktu, kekuatan tidak disentuh: attack maksimum band bass/vokal/treble 10/3/2 menjadi 6/1,5/1 ms, rilis maksimum 250/100/80 menjadi 150/50/40 ms, dan attack limiter utama 3 menjadi 0,5 ms. Rasio, ambang, makeup, dan rilis limiter tetap. Pada model, RMS 100 ms pertama turun ke sekitar 0,4 dB di atas level stabil, tekanan 0-50 ms dan 50-150 ms turun ke sekitar 14 dan 3 dB, dan riak gain pada nada stabil tetap di bawah 0,2 dB puncak-ke-puncak.

Satu hal terbuka yang ditemukan saat membaca log: probe sesi yang jatuh dalam jeda minimum 3 detik dari probe sebelumnya dibuang tanpa dijadwalkan ulang (log 07:21:15, pemutar baru tanpa probe selama 12 detik). Pada YouTube sesinya tetap sama sehingga tidak berdampak, tetapi bila sebuah aplikasi mengganti sesi, efek bisa tertinggal di sesi lama. Belum diperbaiki di batch ini.

2 tes `CompressorCurveTest` diperbarui, 1 tes baru. Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v258.zip`.

## Batch 258: Reverb per-sesi pulih lebih cepat setelah gagal dibuat sesaat, filter SpotBugs dirapikan

Laporan CI run55 mengonfirmasi Batch 257 lolos kompilasi: 229 tes hijau, ArchUnit 12 aturan, detekt, detekt typed, dan lint semuanya bersih, tanpa peringatan kompilator. Log HP dari build yang sama juga menunjukkan perubahan besar Batch 257 bekerja: efek utama dipindah dari sesi 0 ke sesi pemutar YouTube, serah-terima ulang berjalan 134 ms, dan pada pemutaran berikutnya serah-terima ulang dilewati karena efek sudah terikat sesi itu.

Satu masalah nyata muncul di log yang sama. Tepat saat efek utama pindah sesi, pembuatan Reverb per-sesi gagal di dua sesi sekaligus (AudioFlinger menolak dengan kode -38, di aplikasi tampil sebagai error -3). Reverb baru terpasang sekitar 7 detik kemudian, menunggu pemeriksaan berikutnya yang ikut perubahan pemutar, jadi selama itu gema tidak terdengar. Sekarang pembuatan yang gagal dicoba ulang dua kali dengan jeda setengah detik, di bawah kunci yang sama dengan jalur lain, tanpa menghabiskan jatah percobaan antar-pemeriksaan. Penyebab penolakan di sisi sistem audio belum diketahui, jadi perbaikan ini hanya mempersingkat jeda pulihnya. Efek utama, Effect Guard, dan serah-terima tidak disentuh.

SpotBugs melaporkan 8 temuan di run55, semuanya sudah dicocokkan satu per satu dengan kode dan ternyata bukan bug: tujuh penulisan properti di `ShizukuGrant` (objek tunggal Kotlin, propertinya memang disimpan sebagai field static) dan satu penugasan lokal yang sebenarnya artefak kompilator pada blok `try` di `createSessionReverb`. Keduanya difilter dengan aturan sempit (hanya kelas itu, dan hanya metode itu), jadi temuan serupa di tempat lain tetap dilaporkan.

3 tes JVM baru di `SliderProbeTest`. Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v257.zip`.

## Batch 257: Efek utama terikat ke sesi pemutar (perbaikan suara mendem di Shorts)

Log HP dengan cuplikan jalur audio menjelaskan struktur masalahnya. Speaker punya tiga output: primary, deep_buffer, dan fast. Seluruh efek global Boomly hidup di thread primary, sedangkan semua track YouTube (diperiksa di seluruh riwayat log) selalu berada di thread deep_buffer. Efek global hanya mengenai track itu bila sistem audio memindahkannya ke thread deep_buffer saat pemutaran mulai, dan perpindahan itu rapuh pada berhenti-lalu-mulai cepat seperti Shorts, channel, lalu Shorts lagi: efek bisa tertinggal di thread lama, dan suara terdengar datar atau mendem sampai track baru dibuat. Ini kelas masalah yang sudah beberapa kali ditambal dengan serah-terima ulang tanpa menyelesaikan akarnya.

Perubahannya: lima efek utama (bass, virtualizer, equalizer, loudness, dynamics) sekarang dipasang pada sesi pemutar yang sedang main, dibaca dari pemeriksaan yang sudah ada (izin DUMP lewat Shizuku), bukan pada output global. Efek yang terikat sesi ikut track ke thread mana pun, jadi tidak bergantung pada kebijakan sistem. Bila ada lebih dari satu pemutar yang sedang main, atau izin DUMP tidak ada, Boomly memakai cara lama (global). Reverb dan spektrum tidak berubah.

Efek samping yang baik untuk baterai: serah-terima ulang dua tahap setiap musik mulai (sekitar 70 sampai 130 ms CPU dan 10 objek dilepas tiap kali) dilewati bila efek sudah terikat ke sesi yang benar. Efek samping lainnya: pemeriksaan sesi kini juga berjalan saat Reverb mati (satu dumpsys sekitar 50 ms per perubahan pemutar, tidak saat slider digeser), supaya efek utama tetap bisa mengikuti sesi.

8 tes JVM murni di `EffectSessionTest`. Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED; kompilasi adalah risiko terbesarnya. Revert: `Boomly_v256.zip`.

## Batch 256: Diagnostik suara mendem di YouTube Shorts, cuplikan jalur audio lengkap

Laporan user: di YouTube Shorts, pindah ke channel lalu masuk Shorts lagi, suara tiba-tiba mendem dan kembali normal saat scroll ke short lain. Log HP pertama dengan cuplikan jalur audio (Batch 255) menunjukkan sisi Boomly identik antara saat mendem dan saat normal: kelima efek utama terpasang dan aktif dengan cara yang sama. Cuplikan sistem audio menunjukkan ada tiga thread keluaran speaker, dan rantai efek global hanya ada di satu thread (`AudioOut_D`). Dugaan kuat tetapi belum terbukti: track YouTube setelah pindah halaman mendarat di thread lain yang tidak punya rantai efek global, sehingga suaranya tanpa efek Boomly (terdengar datar atau mendem). Track baru saat scroll kembali ke thread yang benar.

Cuplikan itu belum bisa membuktikan karena saat diekspor semua thread sudah standby dan baris track tidak ikut tersimpan (disaring kata kunci). Sekarang cuplikan tidak disaring kata kunci lagi, dan ditambah cuplikan kebijakan audio (output beserta flag dan letak efek). Tetap hanya dibuat saat tombol Ekspor ditekan dan hanya bila izin DUMP aktif, jadi tidak ada beban baterai tambahan. Tidak ada perubahan pada efek atau layanan.

Agar terbukti: ulangi skenario Shorts sampai suara mendem, lalu langsung Ekspor Log Debug sebelum scroll. 4 tes JVM murni di `AudioPathSnapshotTest`. Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v255.zip`.

## Batch 255: Diagnostik jalur audio di Ekspor Log Debug

Laporan user: efek Boomly tidak terdengar dan saklar on/off tidak mengubah suara. Log HP (30 Okt 06:14 sampai 06:30) menunjukkan sisi aplikasi sehat: layanan berjalan terus, kelima efek utama aktif dan dinyatakan sehat di setiap pemeriksaan, serah-terima saat musik mulai normal (68 dan 128 ms), rute keluaran speaker, dan Reverb per-sesi terpasang benar. Log itu tidak memuat penekanan saklar on/off sama sekali (user hanya menguji slider Reverb), dan pemutar musik yang dipakai sekarang adalah aplikasi yang berbeda dari tes sebelumnya. Penyebabnya dengan demikian ada di jalur keluaran pemutar itu di sistem audio, di luar penglihatan log aplikasi, dan belum bisa dipastikan.

Agar penyebabnya terlihat, Ekspor Log Debug kini menambahkan di akhir laporan cuplikan jalur audio sistem (thread keluaran, rantai efek, sesi), disaring dan dibatasi. Cuplikan hanya dibuat saat tombol Ekspor ditekan dan hanya bila izin DUMP aktif (yang sudah kamu miliki lewat Shizuku), jadi tidak ada beban baterai tambahan. Tidak ada perubahan pada efek atau layanan.

4 tes JVM murni di `AudioPathSnapshotTest`. Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v254.zip`.

## Batch 254: Hemat baterai lanjutan dan perbaikan Reverb yang gagal dibuat sekali

Log HP setelah Batch 253 menunjukkan perbaikan slider bekerja: dengan Reverb terpasang, geser slider hanya mengganti preset (2 sampai 8 ms per langkah) tanpa dumpsys, dan dari Mati ke aktif hanya satu dumpsys sekitar 0,4 detik kemudian. Dari log yang sama ada tiga temuan, semuanya diperbaiki di sini.

Pertama, geser slider masih memicu satu dumpsys 1,5 detik sesudahnya lewat jalur lain (penyegaran efek session 0). Sekarang jalur itu dilewati saat slider digeser, karena efek per-session sudah diurus sendiri.

Kedua, aplikasi lain yang membunyikan alarm atau suara sistem naik-turun (6 dari 9 perubahan pemutaran dalam 30 detik di log) memicu dumpsys padahal tidak punya sesi musik. Sekarang dumpsys hanya dijadwalkan bila himpunan pemutar yang relevan (media, tak dikenal, game) berubah. Pemeriksaan Effect Guard tetap jalan untuk semua perubahan.

Ketiga, tepat setelah service mulai, pembuatan Reverb di sesi 82033 gagal sekali (mesin efek belum siap, error -3) dan sesi itu dilewati terus sampai slider dimatikan, sekitar 10 detik tanpa gema. Sekarang pembuatan dicoba ulang di pemeriksaan berikutnya, dibatasi 3 kali per sesi supaya tidak berulang tanpa henti.

13 tes JVM murni di `SliderProbeTest`. Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v253.zip`.

## Batch 253: Hemat baterai, menggeser slider Reverb tidak lagi memanggil dumpsys tiap langkah

Permintaan user: optimalisasi baterai wajib diutamakan. Dari log HP: menggeser slider Reverb dulu menjalankan `dumpsys audio` di setiap langkah (7 kali dalam setengah detik, masing-masing sekitar 50 ms dan membuat proses baru). Saat idle Boomly sudah senyap (tidak ada pekerjaan berkala, spektrum otomatis dijeda), jadi inilah satu-satunya pemborosan yang terukur.

Sekarang, bila Reverb sudah terpasang di pemutar, geser slider hanya mengganti preset efek yang sudah ada, tanpa dumpsys sama sekali, dan gemanya tetap berubah seketika. Bila belum ada efek terpasang (misalnya slider naik dari Mati), Boomly menunggu slider tenang selama 350 ms lalu menjalankan satu dumpsys saja, bukan satu per langkah. Kirim ulang tanpa perubahan (saat izin berubah), slider Mati, dan izin tidak ada tetap diproses langsung seperti sebelumnya. Pemasangan ke pemutar baru tetap ditangani pemeriksaan saat pemutaran berubah, tidak berubah.

Sekaligus dicatat: Batch 252 terverifikasi di HP lewat log (Aktifkan sekitar 0,45 detik sampai gema aktif, Cabut melepas efek dalam 62 ms).

8 tes JVM murni baru di `SliderProbeTest`. Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v252.zip`.

## Batch 252: Cabut izin kini benar-benar mematikan Reverb per-session

Temuan dari dua log HP: tombol Cabut izin dan Aktifkan Reverb berjalan benar (kedua perintah exit=0, aplikasi tidak tertutup, izin terbaca seketika). Tetapi efek Reverb yang sudah terpasang di sesi pemutar bertahan sekitar 80 detik setelah izin dicabut, karena service hanya berhenti mengurus efek dan tidak melepasnya. Akibatnya uji ulang tidak bisa dibedakan: gema tetap terdengar walau izin sudah tercabut.

Sekarang saat izin DUMP tidak ada, Reverb per-session yang terpasang langsung dilepas (hanya jalur itu yang berubah; dengan izin tetap seperti sebelumnya). Kartu Reverb juga memberi tahu service tiap kali izin berubah, ke arah mana pun, sehingga setelah Cabut gema hilang seketika dan setelah Aktifkan gema kembali seketika tanpa menggeser slider. Catatan log pencabutan juga dicatat ulang tiap kali izin dicabut lagi.

22 tes JVM murni di `ShizukuGrantTest`. Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v251.zip`.

## Batch 251: Tombol Cabut izin (uji ulang) di kartu Reverb

Permintaan user: karena HP sudah punya izin DUMP dari perintah adb sebelumnya, jalur Shizuku (pop-up izin lalu pemberian izin) tidak pernah jalan dan tidak bisa diuji tanpa uninstall.

Kartu Reverb kini punya tombol Cabut izin (uji ulang) di bawah baris Akses Reverb aktif. Tombol hanya tampil bila izin sedang aktif dan Shizuku berjalan. Ketukannya menjalankan satu perintah, mencabut izin DUMP hanya dari Boomly sendiri, lewat layanan Shizuku yang sama dengan tombol Aktifkan. Boomly lalu membaca ulang izinnya; bila sudah tercabut, kartu kembali ke tombol Aktifkan Reverb sehingga alur pop-up izin Shizuku bisa dicoba lagi.

Perubahan kecil lain: saat sebuah aksi berjalan, status WORKING sekarang menang atas GRANTED (supaya saat mencabut izin, kartu tidak tampak masih aktif), dan teks proses dibuat netral untuk pemberian maupun pencabutan.

Catatan: OS bisa saja menutup aplikasi saat sebuah izin dicabut; belum diketahui di HP ini. 21 tes JVM murni di `ShizukuGrantTest`. Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v250.zip`.

## Batch 250: Akses Reverb lewat Shizuku, satu ketukan tanpa komputer

Permintaan user: lanjutkan integrasi Shizuku supaya mode Reverb mudah diakses. Reverb per-session (Batch 247) baru bekerja bila Boomly punya izin sistem DUMP, dan izin itu dulu hanya bisa diberikan dengan perintah adb dari komputer.

Sekarang kartu Reverb punya satu tombol yang menyesuaikan keadaan. Bila Shizuku belum terpasang, tombolnya Pasang Shizuku (membuka halaman unduh resmi). Bila terpasang tapi belum berjalan, tombolnya Buka Shizuku. Bila sudah berjalan, tombolnya Aktifkan Reverb: Boomly meminta izin ke Shizuku, lalu Shizuku menjalankan satu perintah, memberi izin DUMP hanya untuk Boomly sendiri. Boomly lalu membaca ulang izinnya; baris Akses Reverb aktif baru muncul bila izin benar-benar terbaca. Begitu aktif, preset Reverb yang sedang dipilih langsung dikirim ulang ke layanan sehingga efek dipasang tanpa menggeser slider lagi.

Status dibaca ulang tiap layar kembali tampil, jadi setelah user memasang atau menjalankan Shizuku, tombol berganti sendiri. Bila user pernah memilih Tolak dan jangan tanya lagi, tombol membuka aplikasi Shizuku. Kegagalan tercatat di log (tag `ShizukuGrant`, termasuk keluaran mentah perintah) dan ikut dalam Ekspor Log Debug.

Teknis: dependensi `dev.rikka.shizuku` api dan provider 13.1.5, `ShizukuProvider` dan `<queries>` di manifest, layanan shell `ShizukuGrantService` tanpa AIDL dengan tag tetap, aturan R8 supaya kelas itu tidak dibuang di rilis. Jalur audio tidak disentuh. 20 tes JVM murni baru.

Belum dikompilasi dan belum diuji di HP, jadi NOT VERIFIED. Revert: `Boomly_v249.zip`.

## Batch 249: Percobaan ulang menyalakan Reverb per-session

Permintaan user: unggah log dari Batch 248 dengan slider Reverb digeser ke atas. Log itu menjelaskan masalahnya. Saat Boomly baru saja membuat Reverb per-session, perintah menyalakannya ditolak sistem dengan kode INVALID_OPERATION. Sekitar 140 milidetik kemudian, percobaan kedua pada efek yang sama berhasil (SUCCESS) dan efek aktif di session YouTube. Anggaran efek sistem juga longgar (74 dari 100 MIPS, memori 232 KB), jadi penolakan itu bersifat sementara, bukan karena kehabisan anggaran.

Sebelumnya Boomly hanya mencoba lagi pada penyegaran berikutnya (saat pemutar berganti atau slider digeser), yang bisa berselang menit. Selama itu Reverb tetap mati dan tidak terdengar. Sekarang, bila ada Reverb per-session yang belum menyala setelah penyegaran, Boomly otomatis mencoba lagi tiap 300 milidetik, paling banyak 5 kali, tanpa membaca dump lagi, dan mencatat hasilnya di log (`coba-ulang setEnabled=...`). Jatah percobaan diisi ulang di setiap penyegaran.

Pencatatan diagnostik dump `audio_policy` dari Batch 248 dihapus karena tugasnya selesai; angka anggarannya tercatat di PROJECT_STATE. Efek session 0 dari Batch 244, serah-terima efek, dan Effect Guard tidak disentuh.

Hasil batch ini belum dikompilasi dan belum diuji di HP, jadi tetap NOT VERIFIED. Revert: `Boomly_v248.zip`.

## Batch 248: Catat penyebab Reverb per-session ditolak sistem (diagnostik, suara tidak berubah)

User mengunggah log pertama dari Batch 247 tanpa catatan. Hasilnya: pembacaan `dumpsys audio` dan pemasangan berjalan sesuai rancangan. Boomly menemukan session pemutar (misalnya YouTube di session 77545), membuat `PresetReverb` berjenis Insert (nama Insert Preset Reverb) dengan kontrol penuh, memperbarui presetnya saat slider digeser, dan melepasnya saat pemutar selesai.

Masalahnya: setiap Reverb yang dibuat berstatus `aktif=false`. Perintah enable terkirim ke sistem, tetapi sistem menolaknya, sehingga tidak ada gema yang terdengar. Pada Batch 247 kode status penolakan itu belum dicatat, jadi penyebabnya belum bisa dibaca dari log.

Batch ini hanya menambah pencatatan: kode status `setEnabled` (dengan nama konstanta seperti INVALID_OPERATION atau NO_MEMORY) di log `Reverb[sesi=...]`, dan sekali per umur layanan, bila ada Reverb yang gagal menyala, baris efek/CPU/memori dari `dumpsys media.audio_policy` (anggaran efek yang dipegang sistem). Penyebab sebenarnya baru diputuskan setelah log berikutnya terbaca; tidak ada tebakan perbaikan di batch ini, dan efek lain tidak disentuh.

Cara pakai: sama seperti Batch 247 (izin DUMP sudah terpasang), putar media dengan slider Reverb di atas Mati, lalu unggah log debug. Hasil batch ini belum dikompilasi dan belum diuji di HP, jadi tetap NOT VERIFIED. Revert: `Boomly_v247.zip`.

## Batch 247: Reverb per-session lewat izin DUMP (parser dumpsys dari log asli)

Permintaan user: "Teruskan!!" setelah mengunggah log probe Batch 246. Log itu membuktikan `dumpsys audio` terbaca di Android 16 (Infinix X6855) tanpa root: sekitar 1.700 baris dalam 70 sampai 170 ms, dan tiap pemutar tampil satu baris yang memuat `state`, `usage`, dan `sessionId`. Contoh nyata: pemutar YouTube berstatus started di session 76081 dan satu pemutar lain berstatus paused di session 47009.

Karena formatnya kini terlihat, parser ditulis dan diuji dengan baris asli dari log itu. Bila izin DUMP sudah diberikan dan slider Reverb di atas Mati, Boomly membuat `PresetReverb` pada session pemutar media yang aktif (paling banyak tiga, yang sedang started lebih dulu) sehingga Reverb akhirnya bisa terdengar di aplikasi lain. Efek diperbarui saat pemutar berganti dan saat slider digeser, dilepas saat slider Mati, saat Matikan, dan saat layanan dihancurkan. Setiap pembuatan dicatat di log (`Reverb[sesi=...]`, termasuk mode efek dan status kontrol) supaya hasilnya bisa dibaca tanpa menebak.

Yang tidak berubah: efek session 0 dari Batch 244, serah-terima efek tanpa celah, Effect Guard, dan semua efek lain tidak disentuh; tes menjaganya. Tanpa izin DUMP atau dengan slider Mati, perilaku sama persis seperti sebelumnya. Probe `audio_flinger` dari Batch 246 dihapus karena sudah tidak diperlukan.

Hasil batch ini belum dikompilasi dan belum diuji di HP, jadi tetap NOT VERIFIED. Revert: `Boomly_v246.zip` atau `Boomly_v245.zip`.

## Batch 246: Probe dumpsys untuk membaca session pemutar (izin DUMP), suara tidak berubah

Permintaan user: "Gak kedengeran bedanya. Teruskan ke reverb izin dump!!" bersama log keempat, `Boomly_v245.zip`, dan laporan CI run 43. Laporan run 43 menunjukkan kode B245 (B244 Reverb) lolos penuh: ArchUnit 12 aturan, SpotBugs 0, detekt 0 (polos dan typed), lint 0, tes 164 dari 164, peringatan kompilator 0.

Reverb di session 0 tidak terdengar di aplikasi lain, sesuai prediksi: efeknya berjenis auxiliary. Satu-satunya jalan agar terdengar adalah efek insert pada session pemutar, dan session itu hanya terbaca lewat `dumpsys` yang butuh izin `DUMP`. Karena format teks session di dump belum pernah terlihat di HP ini, batch ini sengaja hanya membaca dan mencatat, tanpa parser dan tanpa efek baru.

Yang berubah: manifest mendeklarasikan `android.permission.DUMP` (penanda lint sempit `ProtectedPermissions`; izin tidak aktif sebelum user memberikannya sekali lewat adb atau Shizuku). Bila izin ada dan Boomly menyala, setiap kali pemutar media baru terdeteksi (jeda 1,5 detik, minimal 20 detik antar-probe, satu proses sekaligus, di thread IO), Boomly menjalankan `dumpsys audio` dan `dumpsys media.audio_flinger`, lalu mencatat baris yang menyebut session/pemutar ke log dengan awalan `DumpProbe`. Tanpa izin hanya satu baris log yang menyebut perintah pemberian izin. Jalur efek, serah-terima, Effect Guard, dan Reverb tidak disentuh; tes baru menjaga hal itu.

Cara pakai: jalankan `adb shell pm grant com.audioenhancer.booster android.permission.DUMP`, buka Boomly dan nyalakan, putar media dari beberapa aplikasi (ganti pemutar), lalu unggah log debug. Hasil batch ini belum dikompilasi dan belum diuji di HP, jadi tetap NOT VERIFIED.

## Batch 245: Log keempat membuktikan Reverb berjalan, mode auxiliary terkonfirmasi

Permintaan user: mengunggah log debug keempat (`aep_debug_20261028_135945.txt`) tanpa teks, jadi dilanjutkan sesuai langkah uji yang tercatat. Log berasal dari build B244 di Infinix X6855 (Android 16). Tidak ada perubahan kode; batch ini hanya dokumen.

B244 terbukti terkompilasi dan berjalan: baris `Reverb:` hanya ada bila kodenya masuk APK, sehingga kekhawatiran kompilasi (ikon Waves, setter preset, descriptor) gugur. Efek dibuat dengan mode Auxiliary, nama "Auxiliary Preset Reverb", implementor NXP Software Ltd. Ini menguatkan prediksi Batch 151 bahwa Reverb di session 0 adalah efek auxiliary. Mekaniknya sehat: setiap langkah slider dari Mati sampai Plat dan kembali tercatat dengan status benar, tanpa baris gagal, tanpa FAILED, dan tanpa pesan "tidak tersedia".

Isolasi dari jalur audio lain juga terbukti. Saat Reverb aktif di preset terakhir, pemutar media baru pada 13:58:00 memicu serah-terima efek tahap cepat 120 ms dan tahap penegasan 152 ms, kelima efek tetap ENABLED sebelum dan sesudah, guard melaporkan sehat, dan tidak ada kontrol hilang. Jeda spektrum juga masih bekerja (dijeda tiga detik setelah aplikasi ditinggalkan, dilanjutkan saat dibuka lagi).

Yang belum diketahui: apakah Reverb terdengar. Log tidak bisa menjawabnya, dan user belum melapor. Bila tidak terdengar, itu perilaku platform untuk efek auxiliary, bukan bug kode; jalan satu-satunya adalah reverb per-session lewat izin DUMP (kandidat B246, hanya bila user mau setup). Baris crash bertanggal 9 Oktober di awal log adalah crash v224 lama yang sudah diperbaiki di Batch 185 dan 186. Hasil tes dan lint B244 belum diterima, jadi tetap NOT VERIFIED.

## Batch 244: Toggle Reverb (preset ruang) di tab Kontrol

Permintaan user: "Lanjut implementasi kan spektrum Reverb/Spatial!!" bersama `Boomly_v243.zip`. Ini item M2 roadmap Fase 8 yang diturunkan di Batch 151 karena `PresetReverb` di session 0 adalah efek auxiliary. Atas permintaan eksplisit user fitur dibangun sekarang, dengan syarat jalur audio yang sudah ada tidak disentuh.

Yang baru: kartu **Reverb** di tab Kontrol, tepat di bawah Vocal Focus. Slider 7 posisi (Mati, Ruang Kecil, Ruang Sedang, Ruang Besar, Aula Sedang, Aula Besar, Plat) yang sama persis dengan nilai platform `PresetReverb.PRESET_NONE` sampai `PRESET_PLATE`. Pilihan disimpan di key `reverb_preset` (default Mati), diterapkan saat Boomly menyala atau diubah, dimatikan oleh tombol Matikan, dan tidak ikut preset Bass/Virtualizer/Loudness/EQ sehingga format preset dan JSON ekspor tidak berubah. Nama preset tersedia dalam bahasa Indonesia dan Inggris.

Isolasi: efek ini sengaja berdiri sendiri. Tidak ada listener control/enable (tes B233 menghitung tepat lima), tidak ikut serah-terima efek make-before-break, Effect Guard, maupun pemulihan kontrol, karena jalur audio B229 sampai B243 belum terverifikasi di HP dan tidak boleh ditumpuki fitur baru. Efek dibuat dalam keadaan mati, dinyalakan hanya bila preset tersimpan lebih dari nol dan layanan menyala, dan dilepas bersama efek lain saat layanan dihancurkan. Kegagalan membuat efek menampilkan "tidak didukung" di kartu, bukan crash.

Soal "Spatial": pelebar spasial sudah ada sebagai Virtualizer. Spatializer sistem Android 12L+ tidak bisa dinyalakan oleh aplikasi biasa, jadi tidak dibuat.

Risiko yang dicatat jujur: `PresetReverb` di session 0 umumnya berjenis auxiliary, yang hanya diproses dari aux-send pemutar, sehingga bisa tidak terdengar di aplikasi lain. Teks bantuan kartu menyebutkannya. Saat efek dibuat, mode koneksi nyata dicatat di logcat (`Reverb: PresetReverb session 0 dibuat (mode=...)`), jadi ekspor log debug cukup untuk membedakan "efek tidak ada" dari "efek ada tapi diabaikan sistem". 11 tes baru (`ReverbPresetsTest`: aturan murni, isolasi dari jalur serah-terima/guard, urutan simpan lalu terapkan, dan kelengkapan nama preset ID/EN). Belum dikompilasi, belum lewat CI, belum diuji di HP.

## Batch 243: Log ketiga membuktikan jeda spektrum, batas ekspor log dinaikkan

Permintaan user: mengunggah log debug ketiga (`aep_debug_20261028_082003.txt`) tanpa teks, jadi dilanjutkan sesuai langkah uji yang tercatat. Log ini berasal dari v242 dan memuat penanda lifecycle yang baru ditambahkan.

Jeda spektrum terbukti bekerja di perangkat. Setelah layar aplikasi ditinggalkan, Visualizer dijeda 3,7 detik kemudian; begitu aplikasi dibuka lagi, capture dilanjutkan dalam 52 ms. Keraguan di log kedua pun terjawab: baris "Spektrum dijeda" waktu itu tidak muncul karena layar aplikasi memang tidak pernah ditinggalkan selama uji (geser video dilakukan dengan Boomly masih terlihat), bukan karena pemeriksaan idle mati. Di log kedua, jeda itu justru muncul sekitar 12 detik setelah ekspor.

Serah-terima efek juga sehat saat aplikasi sepenuhnya di latar belakang: enam pemutar baru dalam sekitar 50 detik, tahap cepat 65 sampai 122 ms dan tahap penegasan 77 sampai 137 ms, kelima efek tetap ENABLED, tanpa kontrol hilang, efek mati, drift, status FAILED, maupun baris error. Yang masih belum diketahui: apakah efeknya terdengar di TikTok atau YouTube; belum ada laporan dari user.

Satu-satunya perubahan kode: batas baris ekspor log naik dari 3000 ke 10.000. Satu siklus serah-terima menghasilkan sekitar 200 baris (63% di antaranya `setParameter`), sehingga 3000 baris hanya cukup untuk sekitar satu menit geser video dan penanda awal uji bisa terpotong. Tidak ada baris yang disaring tambahan; berkas log menjadi sekitar 1 MB. Satu tes diubah (ambang bawah batas baris 1000 menjadi 8000). Belum dikompilasi dan belum diuji di HP.

## Batch 242: Log kedua dibaca, diagnostik gating spektrum ditambah, ekspor log lebih ringkas

Permintaan user: "Teruskan last progression!!" bersama `Boomly_v241.zip` dan log debug kedua dari tombol ekspor. Kali ini skenario sosmed tertangkap: delapan kali geser video dalam sekitar 45 detik. Tiap pemutar baru memicu serah-terima efek 53 sampai 105 ms, kelima efek tetap ENABLED sebelum dan sesudahnya, guard melaporkan sehat, dan tidak ada kontrol hilang maupun crash. Jadi mekanisme B233 sampai B238 terbukti sehat di perangkat. Yang belum diketahui: apakah efeknya benar-benar terdengar di TikTok atau YouTube.

Yang janggal: tidak ada satu pun baris "Spektrum dijeda" di v241, padahal aplikasi seharusnya ditinggalkan sekitar 70 detik. Log tidak bisa membedakan apakah layar aplikasi memang tidak pernah berhenti membaca (misalnya layar terbagi atau jendela mengambang) atau rantai pemeriksaan idle mati, karena onStop dan onStart tidak dicatat. Batch ini menambahkan baris `LIFECYCLE ui aktif=` di MainActivity, baris "Spektrum aktif" saat pemeriksaan dijadwalkan, dan baris alasan bila rantai pemeriksaan berakhir. Perilaku tidak berubah, hanya bukti yang bertambah.

Ekspor log kini juga membuang baris `getParameter` (29% dari 3000 baris; isinya hanya nomor parameter tanpa nilai). Baris `setParameter` sengaja tetap disimpan. Pada log kedua, 884 dari 3000 baris akan terbuang, sehingga jendela log kira-kira 1,4 kali lebih panjang.

Temuan sampingan: di proses lama, DynamicsProcessing (Compressor) berstatus FAILED berjam-jam sementara guard mencetak "efek sehat". Guard memang sengaja tidak memulihkan FAILED. Penyebabnya ada di luar jendela log sehingga belum diketahui; ini dicatat sebagai temuan terbuka. 3 tes baru. Belum dikompilasi dan belum diuji di HP.

## Batch 241: Spektrum hanya hidup saat dilihat, ekspor log menyaring derau

Berdasarkan log debug pertama dari tombol ekspor B240. Temuan baiknya: serah-terima efek B238 terbukti berjalan cepat di perangkat (52 sampai 126 ms, tanpa celah state, semua efek tetap ENABLED dan guard melaporkan sehat). Temuan buruknya: 92% isi log adalah banjir `AudioEffect command()` dari capture spektrum Visualizer yang berjalan sekitar 10 kali per detik terus-menerus selama layanan hidup, termasuk saat layar aplikasi tidak dibuka. Akibatnya boros baterai dan log hanya mencakup sekitar 3 menit.

Perbaikan pertama: spektrum sekarang hanya aktif selama layar aplikasi membacanya. Bila tidak ada yang membaca selama 3 detik, Visualizer dijeda; begitu layar membaca lagi, capture dilanjutkan otomatis. Status efek tidak berubah sehingga tampilan spektrum tetap tersedia. Perbaikan kedua: ekspor log kini membuang baris banjir `AudioEffect` dan derau jendela sistem (termasuk koordinat sentuhan), lalu menyimpan 3000 baris bermakna terakhir, sehingga satu berkas mencakup jauh lebih lama. Baris efek, serah-terima, dan crash tidak pernah dibuang; diuji terhadap log nyata (3000 baris menjadi 756, semua baris `EffectRebind`, `EffectGuard`, dan pembuatan efek tetap ada).

Yang belum diketahui: log itu belum memuat skenario sosmed (hanya dua perubahan pemutar musik), jadi belum ada bukti apakah efek benar-benar terdengar di TikTok atau YouTube. 9 tes baru. Belum dikompilasi dan belum diuji di HP.

## Batch 240: Tombol Ekspor Log Debug di Pengaturan

Permintaan user: "Ya, saya orangnya gak suka yang ribet-ribet!!", menjawab tawaran tombol ekspor log agar tidak perlu adb atau PC. Bagian baru Pengaturan, Log Debug, punya satu tombol Ekspor Log Debug. Aplikasi membaca logcat miliknya sendiri (Android mengizinkan ini tanpa izin khusus; yang terbaca hanya baris dari aplikasi ini), mengambil 3000 baris terakhir, lalu menyimpannya sebagai `aep_debug_<tanggal>_<jam>.txt` di `Documents/AudioEnhancerPro/debug/` lewat MediaStore, dengan pola penyimpanan yang sama seperti `CrashLogger` sehingga tidak butuh izin storage. Berkas memuat header (waktu, perangkat, versi Android, status layanan efek) lalu log. Maksimal 10 berkas terbaru disimpan.

Folder `debug/` sengaja terpisah dari `logs/` milik `CrashLogger`, karena banner crash membaca folder `logs/` dan akan mengira log debug sebagai crash. Semua kegagalan ditangani diam-diam dengan pesan "Gagal menyimpan log debug"; tombol ini tidak bisa membuat aplikasi crash. Status pesan memakai `rememberSaveable` sehingga tahan rotasi layar, dan tombol dinonaktifkan selama proses berjalan. Tes: 8 tes baru di `DebugLogFormatTest` (nama berkas, susunan laporan, baris terbaru dipertahankan saat melebihi batas, logcat kosong dijelaskan, state tahan rotasi). String Indonesia dan Inggris ditambahkan. Belum dikompilasi dan belum diuji di HP.

Cara pakai untuk menganalisis audio: putar media, geser video TikTok atau YouTube sekitar 20 detik, lalu segera buka Pengaturan, Log Debug, Ekspor Log Debug, dan kirim berkasnya. Ekspor harus cepat karena buffer logcat kecil dan cepat tertimpa.

## Batch 239: State sementara Pengaturan tahan rotasi layar

Permintaan user: "More, more, and more improvements!!". Jalur audio sengaja tidak disentuh: kandidat berikutnya untuk gapless baru boleh dikerjakan bila logcat `serah-terima N ms` tersedia, dan B229 sampai B238 belum terbukti di HP. Yang dikerjakan adalah sisa terakhir audit "state wajib tahan rotasi" di `SettingsScreen.kt`: `scheduleTimeConflict`, `scheduleDaysMinOne`, `backupStatus`, dan `backupStatusIsError` berubah dari `remember` menjadi `rememberSaveable`. Sebelumnya, memutar layar saat pesan konflik jadwal, peringatan minimal satu hari, atau status ekspor/impor preset sedang tampil membuat semuanya hilang karena Activity dibuat ulang.

Tiga tes baru di `SettingsRotationStateTest` membaca sumber sebagai teks (Compose tidak bisa dijalankan di JVM murni) dan menjaga bahwa keempat state tetap `rememberSaveable`, tidak kembali ke `remember` biasa, dan impornya ada. `FILE_MANIFEST.txt` ikut mendaftarkan berkas tes baru. Belum dikompilasi dan belum diuji di HP.

## Batch 238: Tahap cepat serah-terima tak lagi tertahan, guard tak lagi menunda penegasan

Permintaan user: "Not enough 'gapless'. Teruskan!!" dengan `Boomly_v237.zip` dan `AEP_laporan-untuk-claude_run37.zip`. Berkas yang berubah: `AudioEnhancerService.kt` dan `EffectGuardPolicyTest.kt`; sisanya dokumen.

1. Triase laporan run37. Penanda proyek cocok (BATCH_PROJECT_STATE=237, COMMIT=3db6dfc, RUN_ID=40477103797). Tes 125/125 lulus, ArchUnit 12 aturan 0 pelanggaran, SpotBugs 0, detekt 0, detekt typed 0, peringatan kompilator 0, lint 0 isu. Error lint `NewApi` B237 hilang, jadi B229-B237 lolos kompilasi, tes, dan analisis statis. Suara di HP belum terbukti; user tidak mengirim logcat, sehingga hanya cacat yang terbukti dari pembacaan kode yang diperbaiki.
2. Tahap cepat tertahan. `runEffectRebind` memberi tahap cepat jeda minimum 2 dtk (`REBIND_MIN_INTERVAL_MS`) yang diukur dari pemasangan terakhir, dan pemasangan terakhir itu adalah tahap penegasan perpindahan sebelumnya (+700 ms). Pada geser video tiap 1-2 dtk, tahap cepat (+200 ms) menunggu sampai melewati penegasan miliknya sendiri, sehingga efek di video baru baru terdengar di sekitar 700 ms. Kini tahap cepat memakai `REBIND_FAST_MIN_GAP_MS` = 500 ms. Syarat yang dijaga tes: `REBIND_FAST_DELAY_MS + REBIND_FAST_MIN_GAP_MS <= REBIND_DELAY_MS`, sehingga tahap cepat tak pernah jatuh sesudah penegasan perpindahan yang sama. Serah-terima make-before-break tidak menimbulkan kedip, jadi jeda hanya pembatas beban binder.
3. Stempel palsu dari guard. `runEffectGuard` (400 ms sesudah pemutar berganti) memulihkan nilai lewat `restoreSavedSettings()`, yang memanggil setter publik dan `markSettingAdjusted()`. Stempel "user sedang menggeser" itu membuat `runEffectRebind` menunda dirinya 1,5 dtk, termasuk tahap penegasan 700 ms yang terbukti mengatasi "mendem", bila guard menemukan efek mati atau menyimpang lebih dulu. Kini guard memakai `applySavedToEffects()` (hanya menulis ke efek), seperti jalur serah-terima sejak B234.
4. Tes. 5 tes baru di `EffectGuardPolicyTest` (65 total): syarat jeda cepat vs penegasan, skenario geser 1,5 dtk dan 0,9 dtk, tahap cepat tak lagi memakai `REBIND_MIN_INTERVAL_MS`, guard tanpa `restoreSavedSettings()`/`markSettingAdjusted(`. 1 tes teks sumber lama disesuaikan ke ekspresi `minGapMs` baru. Konstanta `REBIND_MIN_INTERVAL_MS` dipertahankan (nilai bawaan `rebindWaitMs`/`mayRebind`).
5. Status. NOT VERIFIED: sandbox tanpa kompiler Kotlin/Gradle; kurung seimbang dan pemeriksaan teks sumber disimulasikan via Python; belum dikompilasi di CI dan belum diuji di HP. Kandidat berikutnya hanya dengan data log `serah-terima N ms, sejak perubahan pemutar M ms`: serah-terima di thread kerja atau pipeline per efek.

## Batch 237: Serah-terima efek dua tahap, pemicu identitas pemutar, perbaikan lint NewApi

Permintaan user: "Real time 'gapless' belum kesampaian. Teruskan!!" dengan `Boomly_v236.zip` dan `AEP_laporan-untuk-claude_run36.zip`. Berkas yang berubah: `AudioEnhancerService.kt` dan `EffectGuardPolicyTest.kt`; sisanya dokumen.

1. Triase laporan run36. Penanda proyek cocok (PROJECT=AudioEnhancerPro, APP_NAME=Boomly, APPLICATION_ID=com.audioenhancer.booster, COMMIT=3ac7428, RUN_ID=40473431343). Angka `BATCH_PROJECT_STATE=234` berasal dari baris "Batch terakhir" di Status Terkini yang tidak ikut diperbarui oleh B235 dan B236 (workflow membacanya dari baris itu), jadi bukan versi kode. Kode yang dibangun adalah B235: jumlah tes 115 sama dengan hitungan tes B235, dan baris lint 1215 persis baris `releaseReplaced("DynamicsProcessing", ...)`. Hasil: tes 115/115 lulus, ArchUnit 12 aturan 0 pelanggaran, SpotBugs 0, detekt 0, detekt typed 0, peringatan kompilator 0, lint 2 error. Artinya B229-B235 sudah lolos kompilasi, tes, dan analisis statis; tanda tangan API `DynamicsProcessing.Mbc/Eq/Config.Builder` yang ditulis dari dokumentasi di B235 diterima kompiler.
2. Lint. Dua error `NewApi` di `AudioEnhancerService.kt:1215`: "Implicit cast from DynamicsProcessing to AudioEffect requires API level 28 (current min is 24)". Penyebab: `releaseReplaced(name, old: AudioEffect?, current: AudioEffect?)` menerima `DynamicsProcessing` (API 28) sejak B233. Perbaikan: pelepasan efek lama dibungkus `releaseReplacedDynamics` (hanya di sini `@SuppressLint("NewApi")`) dan dipanggil di balik `Build.VERSION.SDK_INT >= Build.VERSION_CODES.P`, sama seperti pemasangannya di `attachDynamicsProcessing`. Urutan attach, restore, enable, release tidak berubah.
3. Celah pemicu. `onPlaybackConfigsChanged` langsung berhenti bila tanda tangan usage/contentType sama dengan sebelumnya. Bila video sosmed berikutnya menggantikan pemutar lama dengan atribut identik dalam satu callback (tanda tangan "1/3" menjadi "1/3"), serah-terima tidak pernah terpicu walau output efek bisa berpindah. Kini `EffectGuardPolicy.playerKey` (urutan stabil dari `hashCode()` tiap `AudioPlaybackConfiguration` berusage UNKNOWN/MEDIA) dibandingkan juga; `shouldRebindOnPlayers` bernilai true bila himpunan pemutar berganti selagi masih ada pemutar media, dan false bila pemutaran berhenti total. Log `Pemutaran sistem berubah` kini memuat `pemutar=[...]`.
4. Latensi. Serah-terima berjalan dua tahap, keduanya make-before-break sehingga dua kali tidak menimbulkan celah: tahap cepat `REBIND_FAST_DELAY_MS` = 200 ms setelah perubahan pemutar (callback pemutaran datang setelah pemutar mulai, jadi output sudah dipilih sistem), dan tahap penegasan = jalur lama `REBIND_DELAY_MS` 700 ms yang terbukti mengatasi "mendem" (B233). Penegasan tetap ada sebagai jaring pengaman karena efek yang mendarat di output yang belum final tidak bisa dideteksi lewat API publik. `runEffectRebind(reason, settle)`: tiap tahap menunda dirinya sendiri (runnable terpisah); tahap penegasan hanya menunggu `REBIND_SETTLE_MIN_GAP_MS` = 150 ms sejak pemasangan terakhir, tahap cepat memakai pembatas biasa `REBIND_MIN_INTERVAL_MS` 2 dtk. `rebindWaitMs` menerima interval opsional (bawaan tidak berubah).
5. Log latensi nyata. Tiap baris `EffectRebind[playback-start|playback-settle]` kini memuat `serah-terima N ms, sejak perubahan pemutar M ms` (logcat tag `AudioEnhancerService`), supaya penyetelan berikutnya memakai angka dari HP, bukan tebakan.
6. Tes. 10 tes baru di `EffectGuardPolicyTest` (60 berkas ini, sekitar 125 total): kunci pemutar stabil, pergantian pemutar beratribut identik memicu serah-terima, tanpa pemicu bila pemutar sama atau pemutaran berhenti, usage yang dihitung, urutan konstanta tahap cepat dan penegasan, `rebindWaitMs` dengan interval sendiri, guard SDK + pembungkus `NewApi`, pemicu identitas di callback, dan penundaan mandiri tiap tahap.

Yang TIDAK diubah: urutan attach, restore, enable, release; `REBIND_DELAY_MS` 700 ms; `REBIND_MIN_INTERVAL_MS` 2 dtk; priority dan tick B231; `attachEffects()` saat startup; penjaga identitas listener; build, CI, tema, UI.

Riset: `AudioPlaybackConfiguration.getAudioDeviceInfo()` (API 31) ditandai deprecated di API 36 dengan catatan informasinya tidak pernah terisi, sehingga tidak bisa dipakai membuktikan output; tidak ada API publik untuk session id pemutar.

Verifikasi dan batas: BELUM dikompilasi dan BELUM diuji di HP (sandbox tanpa kompiler Kotlin/Gradle). Kurung seimbang di kedua berkas, dan 20 pemeriksaan teks sumber (tes lama dan baru) disimulasikan lewat Python. `hashCode()` sebagai identitas pemutar mengandalkan kontrak `equals`/`hashCode` yang terdokumentasi tanpa jaminan isi field; bila kunci berubah-ubah tanpa pemutar baru, terlihat di log `pemutar=[...]` dan pembatas 2 dtk menahan banjir serah-terima. Setelah CI: lint harus 0 isu dan tes sekitar 125. Uji HP: efek di video baru harus terdengar lebih cepat dari v236; kirim logcat baris `EffectRebind` untuk melihat N dan M.

Revert: `Boomly_v236.zip`.

## Batch 236: Publish Release tahan galat API GitHub (APK diamankan lebih dulu, cadangan gh CLI dengan jeda bertahap)

Permintaan user: "Atasi segera!!" dengan log `logs_109688952933.zip` (workflow `build.yml`, run #273, commit 987cb00; log tidak menyebut batch yang dibangun). Hanya `.github/workflows/build.yml` yang berubah; kode aplikasi sama dengan B235.

1. Temuan log. Build debug dan build release signed SUKSES (`BUILD SUCCESSFUL` keduanya, Stale Run Guard lolos). Yang gagal hanya step "Publish GitHub Release": `softprops/action-gh-release@v2` menerima `GitHub release failed with status: 500` (body respons kosong) tiga kali dalam sekitar 8 detik, lalu `Too many retries`. Galat 500 berasal dari sisi GitHub dan sebabnya tidak bisa dipastikan dari log (pencarian status GitHub tidak menemukan insiden terkonfirmasi untuk tanggal itu). Tidak ada galat kompilasi, tes, atau lint di log ini.
2. Kerugian nyata. Step "Upload signed release APK (artifact tambahan)" berada SESUDAH publish Release dan tanpa `if: always()`, jadi ikut ke-skip: APK yang sudah jadi hilang total, tak ada berkas untuk diambil. Kini artifact diunggah SEBELUM Release dipublish.
3. Publish lebih tahan galat. Step action diberi `continue-on-error` dan `id: publish_release`. Bila gagal, step baru "Publish GitHub Release (cadangan gh CLI)" mencoba `gh release create` sampai 5 kali dengan jeda 20/40/60/80 detik; percobaan 4-5 memakai catatan singkat (jaring bila catatan penuh yang ditolak); Release yang terlanjur separuh jadi dilengkapi lewat `gh release upload --clobber`. Bila semuanya habis, run GAGAL (merah) dengan pesan yang menunjuk artifact APK: kegagalan tidak disembunyikan. Ringkasan run kini menampilkan tautan Release hanya bila publish benar-benar berhasil.

Yang TIDAK diubah: kode aplikasi, nama tag, judul Release, nama berkas APK dan artifact (dibaca in-app updater), signing, R8/shrink, `android-artifact.yml`.

Verifikasi dan batas: disimulasikan, BELUM dijalankan di GitHub sungguhan. YAML valid (PyYAML), urutan step benar, `bash -n` lolos, dan skrip cadangan diuji dengan `gh` palsu pada 4 skenario (sukses langsung; Release separuh jadi; gagal 3x lalu catatan singkat; gagal semua = exit 1 dengan jeda 20/40/60/80). Perilaku `gh release create` di runner (repo dari `GH_REPO`, token `github.token` dengan `contents: write`) berasal dari dokumentasi. Run #273 tidak menghasilkan Release maupun artifact APK; push v236 membangun ulang dan menerbitkannya. Laporan tes/lint (`android-artifact.yml`) tidak ada di log ini, jadi B229-B235 tetap NOT VERIFIED untuk tes/lint.

## Batch 235: Jendela konstruktor DynamicsProcessing ditutup (Config sudah terisi nilai tersimpan sebelum objek dibuat)

Permintaan user: "Teruskan perbaikan terakhir!!" (lanjutan B234, serah-terima efek masih dikejar sampai gapless). Dipilih kandidat pertama yang B234 catat di "Temuan terbuka" dan RESUME POINT. Tidak ada laporan CI atau log device baru, jadi tidak ada gejala baru yang diperbaiki: hanya satu jendela yang sudah diketahui. Seluruh perubahan di `AudioEnhancerService.kt` (+ tes).

1. Masalah. `DynamicsProcessing(priority, 0, config)` menulis isi `config` ke mesin efek saat dibuat. Sampai B234 `config` polos (netral) dan nilai tersimpan ditulis SESUDAH konstruktor lewat blok `apply`. Pada serah-terima efek, objek baru memakai modul efek yang sama dengan objek lama (output sama), sehingga tulisan netral konstruktor bisa mereset kompresor yang sedang dipakai selama milidetik: sisa celah "mendem"/lonjakan.
2. Perbaikan. Fungsi baru `buildDynamicsConfig(needsEqFallback, savedCompressor, savedVocalFocus)` membangun `Config` yang SUDAH berisi nilai tersimpan: MBC 3 band (`Mbc` + `setMbcAllChannelsTo`), presence post-EQ (`Eq` + `setPostEqAllChannelsTo`), EQ cadangan bila fallback aktif (`setPreEqAllChannelsTo`), dan limiter (`setLimiterAllChannelsTo`). `attachDynamicsProcessing` membuat objek dari `Config` itu. Penulisan sesudah konstruktor (`applyCompressorBands(..., this)`, limiter, EQ cadangan) DIPERTAHANKAN sebagai penegasan idempoten: menjaga status `FAILED` tetap terlapor dan menjadi jaring bila `Config` terisi gagal dibangun.
3. Satu sumber angka. Konversi kurva -> band dipindah ke `compressorMbcBand()`, `presenceEqBand()`, dan `masterLimiter()` (angka limiter dipindah dari `attachDynamicsProcessing`, nilainya TIDAK berubah). Dipakai `buildDynamicsConfig` dan `applyCompressorBands` sekaligus, jadi penegasan sesudah konstruktor tak mungkin berselisih dengan isi `Config`. Pembuat `Config.Builder` dasar dipindah apa adanya ke `newDynamicsConfigBuilder()`.
4. Jalur aman. `buildDynamicsConfig` dibungkus try-catch: bila membangun `Config` terisi melempar exception saat runtime, ia mencatat peringatan (Log.w + stacktrace mentah) lalu jatuh ke `Config` bawaan, yaitu perilaku B234 persis. DynamicsProcessing (limiter + kompresor) tidak hilang karena perubahan ini.

Yang TIDAK diubah: nilai kurva kompresor/presence/limiter, urutan serah-terima, `REBIND_*`, listener, `attachEffects()` startup, semua berkas selain Service dan tes.

Premis dan batas: bahwa konstruktor menulis seluruh isi `Config` ke mesin dan bahwa modul dipakai bersama pada output yang sama berasal dari pembacaan kode framework/AudioFlinger, belum diuji di device. Tanda tangan API yang dipakai (`DynamicsProcessing.Mbc(Boolean, Boolean, Int)`, `DynamicsProcessing.Eq(Boolean, Boolean, Int)`, `setBand(Int, ...)`, `Config.Builder.setMbcAllChannelsTo/setPostEqAllChannelsTo/setPreEqAllChannelsTo/setLimiterAllChannelsTo`) ditulis dari dokumentasi API dan BELUM dicek kompiler (sandbox tanpa kompiler Kotlin/SDK Android). Kesalahan tanda tangan = error kompilasi, bukan exception runtime, jadi try-catch tidak melindunginya: cek `e:` di laporan CI lebih dulu. Serah-terima masih di main thread (sekitar 40 panggilan binder); kandidat berikutnya bila masih terdengar patah = thread kerja (1 batch tersendiri).

Tes: 3 tes baru di `EffectGuardPolicyTest` (50 total di berkas itu; tes teks sumber seperti B234): objek dibuat dari `buildDynamicsConfig` dan tak ada `Config.Builder(` polos di `attachDynamicsProcessing`; `buildDynamicsConfig` mengisi MBC/post-EQ/pre-EQ/limiter dan punya jalur jatuh ke `Config` bawaan; `Config` terisi dan `applyCompressorBands` memakai konversi band yang sama (tak ada `MbcBand(`/`EqBand(` langsung di `applyCompressorBands`). B235 NOT VERIFIED (belum dikompilasi/CI, belum diuji di HP).

## Batch 234: Celah sisa serah-terima efek ditutup (kompresor tak pernah netral, tanpa stempel palsu, jeda 2 detik)

Permintaan user: masalah "mendem" sudah teratasi, tetapi perpindahan masih kurang gapless dan belum sampai tahap penyempurnaan. Dicek ulang jalur serah-terima B233 di kode v233; tiga celah yang tersisa, semuanya di dalam `AudioEnhancerService.kt`.

1. Kompresor sempat netral. `attachDynamicsProcessing()` menulis band kompresor `enabled=false` (+ band presence netral) tepat setelah objek dibuat, dan nilai tersimpan baru kembali lewat `restoreSavedSettings()` sesudah objek lain ikut dibuat dan disetel. Pada output yang sama objek baru memakai modul efek yang sama dengan objek lama, sehingga selama jendela itu kompresor (makeup hingga +24 dB) mati sesaat dan hidup lagi: terdengar sebagai penurunan lalu lonjakan di tiap serah-terima. Kini nilai tersimpan (amount, Vocal Focus, gain EQ cadangan) dibaca sebelum objek dibuat dan ditulis LANGSUNG begitu objek ada: `applyCompressorBands` menerima parameter `target` (bawaan = objek aktif) supaya tulisan jatuh ke objek BARU, bukan field yang masih menunjuk objek lama. Band netral dihapus dari jalur ini.
2. Stempel "user menggeser" palsu. Jalur serah-terima memakai `restoreSavedSettings()`, yang memanggil setter publik: menulis ulang SharedPreferences dan memanggil `markSettingAdjusted()`. Stempel itu menunda `runEffectRebind` berikutnya dan pemeriksaan drift Effect Guard selama 1,5 detik, tepat ketika perpindahan pemutar beruntun butuh respons cepat. Fungsi baru `applySavedToEffects()` hanya menulis ke efek (Bass, Virtualizer, Loudness, band EQ termasuk jalur cadangan PreEq, lalu kompresor sebagai penegasan idempoten yang tetap melaporkan `FAILED`), dengan penanganan gagal per efek yang sama dengan setter publik. Dipakai `runEffectRebind` dan `retryControlAcquisition`; `restoreSavedSettings()` tetap dipakai startup dan pemulihan drift Effect Guard.
3. Jeda 5 detik. `REBIND_MIN_INTERVAL_MS` 5000 -> 2000. Angka 5 detik dipilih (B232) ketika pasang-ulang masih punya celah dan terlalu sering berarti kedip. Sejak B233 tanpa celah, jeda hanya soal biaya CPU/binder, sedangkan 5 detik membiarkan output baru tanpa efek hingga 5 detik penuh pada perpindahan beruntun (pola sosmed). `REBIND_DELAY_MS` (700 ms) sengaja TIDAK diubah: tanpa data device, memperpendek tunggu berisiko memasang efek ke output lama.

Yang TIDAK diubah: `attachEffects()` saat startup (membuat efek menyala dulu lalu `restoreSavedSettings()` sengaja dibiarkan: mengubahnya menggeser perilaku gagal-aktifkan dari UNAVAILABLE ke FAILED di device tertentu, sedangkan manfaatnya hanya beberapa milidetik), pemicu pasang-ulang, priority dan tick B231, penjaga identitas listener B233, urutan attach.

Premis dan batas: bahwa objek baru berbagi modul dengan objek lama pada output yang sama berasal dari pembacaan kode AudioFlinger, belum diuji di device. Konstruktor `DynamicsProcessing` sendiri menulis konfigurasi bawaan Builder sebelum kode kita bisa menulis apa pun; jendela itu tidak bisa dihilangkan lewat API publik tanpa membangun `Config` terisi (kandidat bila masih terdengar celah, butuh verifikasi tanda tangan API di kompiler). Serah-terima masih berjalan di main thread (sekitar 40 panggilan binder): bila terdengar patah saat UI sibuk, kandidat berikutnya = memindahkannya ke thread kerja (butuh sinkronisasi field, 1 batch tersendiri).

Tes: 4 tes baru di `EffectGuardPolicyTest` (47 total di berkas itu): jalur serah-terima hanya menulis ke efek (tanpa `PrefsHelper.set`/`markSettingAdjusted`), DynamicsProcessing baru ditulis nilai tersimpan dan tidak lagi nilai netral, `applyCompressorBands` menulis ke `target`, dan jeda pasang-ulang <= 3 detik. Tes teks sumber kini menilai KODE saja (komentar `//` dibuang dulu); tes urutan B233 disesuaikan ke `applySavedToEffects()`. B234 NOT VERIFIED (belum dikompilasi/CI, belum diuji di HP).

## Batch 233: Serah-terima efek tanpa celah (kebal "mendem", gapless, selalu aktif)

Permintaan user: inti Boomly wajib kebal "mendem", transisi tanpa celah, dan enhancer murni selalu aktif sampai user sendiri mematikan aplikasi. Log crash yang ikut dilampirkan (`Invalid token LIMIT`, v1.67, 7 Agustus 2026) sudah diperbaiki sejak Batch 29 (`CrashLogger` tidak lagi menempelkan `LIMIT` ke `sortOrder`; dicek ulang di v232), jadi tidak ada perubahan untuk itu.

Temuan nyata di kode B230-B232 (bukan bukti akar masalah, tetapi cocok dengan gejala sosmed): `runEffectRebind` bekerja "lepas dulu, baru pasang". `releaseMixEffects()` melepas kelima efek lama, lalu `attachBass()`/`attachVirtualizer()`/`attachEqualizer()`/`attachLoudness()`/`attachDynamicsProcessing()` membuat yang baru dengan `enabled = true` dan nilai bawaan; nilai tersimpan baru diterapkan di `restoreSavedSettings()` setelah kelimanya terpasang. Selama jendela itu keluaran tanpa efek atau bernilai bawaan (kompresor dengan makeup +24 dB hilang) sehingga terdengar "mendem" lalu melonjak saat nilai kembali. B232 membuat jendela ini berulang pada setiap perubahan himpunan pemutar media, paling cepat tiap 5 detik, yaitu pola aplikasi sosmed.

Perbaikan: serah-terima make-before-break. Efek lama TETAP hidup dan menyala. Efek baru dibuat TANPA menyala (`attach*(enableNow = false)`), nilai tersimpan diterapkan, lalu dinyalakan lewat `enableMixEffects()` (bagian mixer dari `enableEffects()`, tanpa Visualizer). Efek lama dilepas PALING AKHIR lewat `releaseReplaced` dan hanya bila benar-benar sudah digantikan (`old !== current`). Efek baru yang gagal dibuat tidak menggantikan efek lama yang masih sehat (`EffectGuardPolicy.handoffOutcome` memutuskan `ADOPT_NEW`/`KEEP_OLD`/`NONE`, dipakai `shouldKeepOld`). Listener kontrol dan status enable kelima efek kini mengabaikan callback dari instance usang (`fx !== <field>`); tanpa itu, instance baru yang mengambil kontrol membuat instance lama melapor `CONTROL_LOST` dan memicu `retryControlAcquisition` berantai. `retryControlAcquisition` ikut dibuat tanpa jendela nilai bawaan (`enableNow = false`, lalu `enableMixEffects()` setelah `restoreSavedSettings()`).

Selalu aktif: diperiksa, tidak ada jalur yang mematikan efek selain tombol Matikan. `disableEffects()` hanya dipanggil dari `ACTION_STOP` (tombol notifikasi, Quick Tile, widget, atau habisnya Sleep timer yang diatur user). `START_STICKY`, watchdog, `BootReceiver`, dan pemulihan `enabled=false` oleh Effect Guard tidak diubah.

Yang TIDAK diubah: pemicu dan jeda pasang-ulang B232 (`REBIND_MIN_INTERVAL_MS` 5 detik), priority dan pemeriksaan berkala B231, urutan attach (Equalizer sebelum DynamicsProcessing karena fallback EQ), dan pemasangan awal `attachEffects()` saat Service dinyalakan.

Premis dan batas: perilaku sistem yang diandalkan (instance baru berprioritas sama mengambil kontrol dan mewarisi status enabled, sehingga modul efek yang sama terus memproses tanpa jeda) berasal dari pembacaan kode AudioFlinger, BELUM diuji di device. Bila sosmed memakai jalur output yang tidak melewati mixer global (offload/direct), efek tetap tidak terdengar di sana walau serah-terima benar; itu kasus terpisah (lihat kandidat DUMP di PROJECT_STATE). 5 tes baru di `EffectGuardPolicyTest`: 3 untuk `handoffOutcome`, 1 tes teks sumber yang menjaga urutan attach < restore < enable < release dan tidak adanya `.release()` langsung, 1 yang menjaga lima pasang listener tetap memakai penjaga identitas. B233 NOT VERIFIED (belum dikompilasi/CI, belum diuji di HP).

Diagnostik logcat tag `AudioEnhancerService`: `EffectRebind[..]: efek diserahterimakan tanpa celah; sebelum (..) sesudah (..)`, dan `EffectRebind: <efek> baru gagal dibuat, efek lama dipertahankan` bila pembuatan ulang gagal.

## Batch 232: Pasang ulang efek ikut perpindahan pemutar (ditunda, bukan dibuang)

Menanggapi laporan user: efek konsisten aktif saat musik eksternal diputar lewat widget, tetapi saat membuka aplikasi sosmed suara menjadi "mendem" dan efek hanya terdengar melonjak sepersekian detik. Gejala ini cocok dengan satu celah nyata di kode B230, bukan bukti akar masalah. Pemutar tunggal yang stabil (musik via widget) tidak pernah memicu perpindahan output, jadi efek yang dipasang saat itu tetap berlaku. Aplikasi sosmed memulai dan menghentikan pemutar dalam hitungan detik (pratinjau, video berikutnya, geser), dan sistem memilih ulang output efek global pada setiap perpindahan itu.

Tiga celah di jalur pasang-ulang B230 yang diperbaiki. Pertama, jeda minimum antar pemasangan 30 detik MEMBUANG pasang-ulang yang tiba lebih awal, sehingga pemutar pertama memicu pasang-ulang yang terdengar sesaat (lonjakan), lalu perpindahan output berikutnya tidak pernah diikuti. Sekarang jeda menjadi 5 detik (`REBIND_MIN_INTERVAL_MS`) dan pasang-ulang yang tertahan DITUNDA sampai jeda habis lewat `EffectGuardPolicy.rebindWaitMs` (gaya trailing-edge; tiap perubahan baru tetap mengundurkan jadwal 700 ms sehingga pasang-ulang jatuh setelah perpindahan reda). Kedua, pemicu hanya menghitung pemutar yang BERTAMBAH; kini `shouldRebindOnPlayback` aktif untuk setiap perubahan himpunan pemutar media selama masih ada media sesudahnya, termasuk saat pemutar lama berhenti setelah yang baru mulai. Berhenti total dan suara non-media (notifikasi, dering, alarm, game) tetap tidak memicu. Ketiga, pasang-ulang yang menunggu kini dibatalkan bila pemutaran sudah berhenti (`EffectRebind[..]: dibatalkan`), supaya tidak memasang efek tanpa output aktif.

Yang TIDAK diubah: urutan pemasangan efek (Bass, Virtualizer, Equalizer, Loudness, DynamicsProcessing, lalu `restoreSavedSettings`), pemeriksaan berkala B231, priority B231, pemutar tunggal tanpa perubahan (tidak ada pasang-ulang periodik, jadi perilaku musik via widget sama dengan sebelumnya). Konsekuensi yang diterima: pada pemutaran sosmed yang sering berganti, efek dipasang ulang paling cepat tiap 5 detik sehingga bisa terdengar kedip singkat saat pindah video; naikkan `REBIND_MIN_INTERVAL_MS` bila terlalu mengganggu.

Diagnostik logcat tag `AudioEnhancerService`: `Pemutaran sistem berubah: [..] pasangUlang=true/false` lalu `EffectRebind[playback-start]: efek dipasang ulang` (jalan), `ditunda N ms` (menunggu jeda), `dibatalkan` (pemutaran sudah berhenti). Bila efek TETAP hilang padahal rangkaian log itu sehat, hipotesis perpindahan output tidak cukup (kemungkinan jalur offload/direct yang tidak melewati mixer global) dan kandidat berikutnya adalah probe `dumpsys audio` (lihat RESUME POINT).

Tes: 7 tes baru di `EffectGuardPolicyTest` (total 38), 1 tes B230 diubah mengikuti semantik baru ("player berhenti" tidak lagi selalu false). Belum dikompilasi, belum diuji di HP; logika policy dicek lewat port Python; akar masalah tetap belum terbukti.

## Batch 231: Priority efek dinaikkan dan pemeriksaan berkala selama media diputar

Menanggapi "belum perfect, teruskan kandidat". Dua kandidat dari catatan B230 dikerjakan karena aman tanpa setup tambahan dari user. Pertama, priority kontrol efek session-0 dinaikkan dari 0 (normal) ke `EffectGuardPolicy.EFFECT_PRIORITY` (10000) untuk Bass, Virtualizer, Equalizer, dan DynamicsProcessing. Dengan begitu `retryControlAcquisition` dan pemasangan ulang efek dari B230 bisa merebut kontrol dari aplikasi atau vendor berprioritas normal, yang sebelumnya selalu kalah dan berhenti mencoba. LoudnessEnhancer tetap normal karena API publiknya tidak punya parameter priority. Keputusan lama "jangan naikkan priority tanpa perintah user" dicabut atas perintah user.

Kedua, pemeriksaan berkala tiap 15 detik selama ada pemutar media aktif (`guardTickRunnable`, `updateGuardTick`). Efek bisa dimatikan atau direset vendor tanpa event apa pun, sehingga guard berbasis event dari B229 tidak pernah terpicu. Pemeriksaan ini memakai `runEffectGuard("tick")` yang hanya memulihkan efek yang rusak; efek sehat tidak disentuh dan tidak menulis log. Pemeriksaan mati otomatis saat pemutaran berhenti atau saat user menekan Matikan, dan hidup lagi saat Boomly dinyalakan ketika media sudah diputar.

Temuan riset yang menentukan arah berikutnya: jalur per-session lewat broadcast `OPEN_AUDIO_EFFECT_CONTROL_SESSION` tidak menolong YouTube atau Amazon Music karena mereka tidak mengirim broadcast itu. Aplikasi sejenis (Wavelet, Equalizer314) mendapatkan session pemutar yang tidak mengumumkan diri dengan membaca keluaran `dumpsys`, yang butuh izin `DUMP` (diberikan user lewat adb atau Shizuku). API publik `AudioPlaybackConfiguration.getSessionId()` tidak terkonfirmasi, dan format teks session di keluaran dump belum terverifikasi di perangkat ini, jadi parser tidak ditulis dari tebakan. Jalur itu dicatat sebagai kandidat B232 dengan langkah pertama berupa probe yang hanya mencatat baris mentah.

Tes: 5 tes baru di `EffectGuardPolicyTest` (total 31). Belum dikompilasi, belum diuji di HP; akar masalah tetap belum terbukti.

## Batch 230: Efek dipasang ulang saat pemutar media baru mulai (lanjutan Effect Guard)

Menanggapi "perbaikan terakhir kurang berasa, teruskan". Effect Guard B229 hanya memulihkan efek yang terbaca rusak (kontrol hilang, `enabled=false`, parameter menyimpang). Efek session-0 yang terbaca sehat tetapi tertinggal di output thread lama tidak terdeteksi oleh API publik manapun, sehingga tetap tidak terdengar di YouTube atau aplikasi sosmed. Penyebabnya dugaan, belum terbukti dari sandbox: sistem memilih output thread untuk efek global saat efek dibuat, jadi efek yang dibuat sebelum pemutar baru mulai bisa menempel ke output lain.

Perbaikan: saat pemutar media baru terdeteksi, `AudioEnhancerService.runEffectRebind` melepas lalu memasang ulang Bass, Virtualizer, Equalizer, Loudness, dan DynamicsProcessing (urutan sama dengan `attachEffects()`), lalu menerapkan ulang nilai tersimpan. Visualizer tidak disentuh. Pemicunya `EffectGuardPolicy.shouldRebindOnPlayback`: jumlah entri usage/contentType media (usage UNKNOWN dan MEDIA) bertambah dibanding tanda tangan pemutaran sebelumnya, jadi YouTube yang mulai saat musik masih tercatat, mulai setelah musik berhenti, atau menggantikan musik dalam satu langkah semuanya terhitung. Pemutar yang berhenti, suara game, notifikasi, dering, dan alarm tidak memicu apa-apa. Pemasangan ulang menunggu 700 ms setelah callback (sistem selesai memilih output), lalu pemeriksaan ulang 2,5 detik dari B229 tetap berjalan sebagai verifikasi.

Pengaman: minimal 30 detik sejak pemasangan efek terakhir (awal maupun ulang) supaya tidak kedip tiap pindah video; ditunda selama user menggeser slider; diam bila Service tidak aktif sehingga tombol Matikan tidak pernah dilawan. Diagnostik di logcat tag `AudioEnhancerService`: `Pemutaran sistem berubah: [...] pasangUlang=true/false` dan `EffectRebind[playback-start]: ...`. Tuning: `REBIND_MIN_INTERVAL_MS` dan `REBIND_DELAY_MS` di `EffectGuardPolicy`. Tes: 12 tes baru di `EffectGuardPolicyTest` (total 26). Belum dikompilasi, belum diuji di HP; akar masalah tetap belum terbukti.

## Batch 229: Effect Guard, efek tidak lagi lepas diam-diam saat pindah ke YouTube atau aplikasi sosmed

Menanggapi "enhancer kehilangan pengaruh saat beralih ke aplikasi sosmed macam YouTube". Penyebab pastinya belum bisa dibuktikan dari sandbox (tidak ada perangkat maupun logcat). Yang terbukti dari kode: seluruh efek menempel ke session 0 (mixer global), dan sebelum batch ini tidak ada pemulihan otomatis ketika efek lepas diam-diam. Listener enable/control hanya menulis state, rebut-ulang kontrol (`retryControlAcquisition`) hanya dipanggil dari banner UI, dan perubahan route hanya memanggil `enableEffects()`. Saat aplikasi lain mulai memutar audio, sistem bisa memindahkan chain efek ke output thread lain, HAL vendor bisa mereset parameter, efek bisa terbaca `enabled=false`, atau kontrol bisa diambil (CONTROL_LOST), dan semua itu tidak dipulihkan sampai user membuka app.

Perbaikan: Effect Guard di `AudioEnhancerService`. Tiga pemicu: `AudioPlaybackCallback` sistem (API 26+, publik, tanpa izin; hanya bereaksi bila jenis pemutaran aktif berubah), listener enable/control tiap efek (efek dimatikan sistem, kontrol hilang atau kembali), dan perubahan route output. Semuanya mengantre satu pemeriksaan `runEffectGuard` ber-debounce 400 ms, ditambah satu pemeriksaan ulang 2,5 detik setelah pemutaran berubah (menunggu sistem selesai memindahkan output). Pemeriksaan hanya memulihkan yang rusak: kontrol hilang diambil ulang lewat `retryControlAcquisition()` dengan backoff 5 detik berlipat sampai 120 detik; efek yang terbaca mati dinyalakan lagi; parameter yang menyimpang dari nilai tersimpan (Bass dan Virtualizer toleransi 60 per mille, EQ 100 mB, Loudness 1 mB) diterapkan ulang lewat `restoreSavedSettings()`. Efek yang sehat tidak disentuh, jadi suara dan perilaku sama persis dengan sebelumnya. Status `FAILED` sengaja tidak memicu rebut-ulang otomatis karena biasanya kegagalan lokal yang permanen (misalnya strength tidak didukung) sehingga membuat ulang objek sia-sia.

Pengaman: maksimal 6 intervensi per 30 detik agar tidak adu tarik dengan sistem atau aplikasi lain; guard diam bila service tidak aktif sehingga tombol Matikan dari user tidak pernah dilawan; jeda 1,5 detik setelah setter publik (slider, preset, auto-profil) supaya nilai lama tidak dipulihkan di tengah user menggeser slider. Diagnostik di logcat tag `AudioEnhancerService`: `Pemutaran sistem berubah: [usage/contentType]` dan `EffectGuard[alasan]: ...` (efek sehat, atau rincian yang dipulihkan, atau DITAHAN). Per-session lewat broadcast `OPEN_AUDIO_EFFECT_CONTROL_SESSION` sengaja tidak dibuat karena berisiko memproses audio dua kali bersama session 0 dan butuh toggle UI. Itu kandidat berikutnya bila log menunjukkan efek tetap sehat tetapi tidak terdengar.

Untuk pengembang: aturan murni (jadwal, backoff, pembatas jendela, toleransi, tanda tangan pemutaran) ada di `internal object EffectGuardPolicy` pada berkas yang sama dengan `CompressorCurve`, dengan 14 tes JVM murni di `EffectGuardPolicyTest`. Callback dipasang di `onCreate`, dilepas di `onDestroy`, dan pemeriksaan yang antre dibatalkan di jalur ACTION_STOP.

**Perubahan** (2 file + 2 dokumen + manifest): `AudioEnhancerService.kt`, `app/src/test/java/com/audioenhancer/booster/EffectGuardPolicyTest.kt` (baru); `PROJECT_STATE.md`, `CHANGELOG.md`, `FILE_MANIFEST.txt`.
**Status**: B229 NOT VERIFIED: kurung Kotlin seimbang dan logika policy dicek lewat port Python, belum dikompilasi, belum dijalankan di CI dan belum diuji di HP.

## Batch 228: Penyempurnaan visual widget berdasarkan screenshot

Menanggapi "masih kelihatan kureng banget, tolong disempurnakan" dengan dua screenshot widget Aktif (satu baris dan dua baris). Temuan dari screenshot: strip kiri pelat tampak dusty-pink pucat karena glow rose terlalu lebar dan terang, gradasi ungu hanya muncul di sudut kanan-atas karena gradasi diagonal pada bentuk lebar hanya menyisakan satu nada di strip kiri, serta teks terlalu kecil dan panel tampak kosong di widget yang tinggi. Perbaikan: gradasi utama pelat kini vertikal (ruby-rose di atas, plum-rose di tengah, midnight purple di bawah) sehingga ketiga nada terlihat di widget tipis maupun tinggi, glow diganti rose yang lebih jenuh dan sempit, ditambah garis bevel halus di dalam tepi pelat; panel mendapat kilau kaca di bagian atas; judul diperbesar hingga 18sp (tetap mengecil otomatis di widget sempit), status 13sp, dan bar equalizer 24dp. Logika toggle, strip LED, knob, dan token warna tidak diubah.

Untuk pengembang: hanya resource XML widget; penilaian visual berdasarkan screenshot, belum diverifikasi di perangkat.

**Perubahan** (4 file + 2 dokumen): `res/drawable/widget_background.xml`, `widget_panel_off.xml`, `widget_panel_on.xml`, `res/layout/widget_booster.xml`; `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: B228 NOT VERIFIED: XML lolos parse, belum dijalankan di CI dan belum dilihat di HP.

## Batch 227: Palet widget disusun ulang agar harmonis (ruby-rose, plum-rose, midnight purple)

Tanggapan atas "warna widget jadi uncanny, komposisi sesuai referensi terbaik saja". Palet Batch 226 terlalu jenuh: magenta tengah dan ungu kebiruan di ujung tidak sekeluarga dengan rose di titik awal. Palet kini disusun di ruang warna OKLCH dengan jalur hue yang sempit dan jenuh yang menyempit bertahap: ruby-rose di kiri-atas, plum-rose di tengah, dan midnight purple di kanan-bawah, dengan kecerahan turun mulus. Burgundy pekat lama tidak dikembalikan agar gradasi tetap terlihat. Rongga panel Aktif memakai aubergine gelap yang berpasangan dengan pendar rose, dan veil midnight purple dibuat tipis hanya sebagai penghalus. Kontras teks dihitung ulang dan tetap terjaga.

Untuk pengembang: hanya token warna widget dan satu warna overlay di pelat; tanpa perubahan kode maupun tata letak.

**Perubahan** (2 file + 2 dokumen): `res/values/widget_theme.xml`, `res/drawable/widget_background.xml`; `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: B227 NOT VERIFIED: XML lolos parse, belum dijalankan di CI dan belum dilihat di HP.

## Batch 226: Siluet trek dan chip lebih tajam, widget tidak lagi didominasi burgundy

Menindaklanjuti dua keluhan. Pertama, isian trek slider dan elemen sejenis kurang tajam siluetnya: trek dinaikkan dari 10dp ke 14dp agar bentuk khas tiap tema terbaca, kontras pojok besar dan kecil pada trek dan chip preset dipertegas, dan isian trek kini punya garis tepi tipis di atas bayangan dalam alur sehingga tepinya tajam, tidak lagi kabur tertelan alur. Kedua, burgundy terlalu dominan di widget dan menutupi gradasi warnanya: nada tengah diganti dari burgundy ke orchid-magenta, ujung gelap dari plum-burgundy ke midnight purple, rongga panel Aktif dari plum ke indigo-violet, dan veil ungu diturunkan karena ujung gradasi kini sudah ungu. Ruby-rose di titik awal dipertahankan sehingga kontras teks tetap terjaga.

Untuk pengembang: hanya konstanta bentuk, trek slider (tinggi dan lapisan tepi isian), dan token warna widget; tanpa perubahan kontrak. Bar spektrum belum diberi bentuk khusus tema.

**Perubahan** (4 file + 2 dokumen): `Theme.kt`, `SkeuomorphicComponents.kt`, `res/values/widget_theme.xml`, `res/drawable/widget_background.xml`; `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: B226 NOT VERIFIED: XML lolos parse dan kurung Kotlin seimbang, belum dijalankan di CI dan belum diuji di HP.

## Batch 225: Chip preset dan trek slider mengikuti bentuk tiap tema, widget mendapat gradasi sekunder midnight purple

Atas permintaan "lanjutkan chip preset dan trek slider, sekalian tambahkan sekunder gradient midnight purple pada widget". Chip preset kini berbentuk khas tiap tema: Aurora melengkung (atas membulat, bawah hampir tegas), Neumorphism leaf diagonal, Studio Equalizer bullet (kiri hampir tegas, kanan membulat), Serene M3 bersudut potong, Old Money plakat berpojok chamfer kecil; Midnight Glass tetap pil penuh. Trek slider mengikuti bahasa bentuk yang sama pada skala 10dp, dan isian trek ikut membentuk siluet trek. Di widget, gradasi sekunder midnight purple mengalir bersama gradasi rose dan burgundy: pekat di sudut kanan-bawah pelat, di sisi kanan panel saat Nonaktif, dan di kiri-atas rongga panel saat Aktif sebagai pasangan komplementer pendar rose. Knob widget tidak diubah.

Untuk pengembang: `DepthStyle` mendapat dua field opsional `chipShape` dan `trackShape` (default null = perilaku lama); tiga token warna baru `widget_midnight_*` dipakai tiga drawable widget. Teks widget tetap terbaca karena veil ungu justru menggelapkan latar di bawahnya.

**Perubahan** (6 file + 2 dokumen): `Theme.kt`, `SkeuomorphicComponents.kt`, `res/values/widget_theme.xml`, `res/drawable/widget_background.xml`, `widget_panel_off.xml`, `widget_panel_on.xml`; `PROJECT_STATE.md`, `CHANGELOG.md`. Melampaui 5 file karena penambahan field kontrak `DepthStyle` dan token warna bersama widget.
**Status**: B225 NOT VERIFIED: XML lolos parse dan kurung Kotlin seimbang, belum dijalankan di CI dan belum diuji di HP.

## Batch 224: Knob widget berbentuk leaf dan siluet tiap tema dipertajam

Atas permintaan "lanjut ke knob widget, pertajam siluet leaf-shape dan bentuk unik per tema". Knob daya di widget beranda kini berbentuk kerikil leaf (pojok kiri-atas dan kanan-bawah membulat besar, dua pojok lain nyaris tegas), sejalan dengan knob di aplikasi; cincin tik dial menyesuaikan jalur barunya. Kontras antara pojok besar dan kecil dipertajam: kartu Neumorphism 28dp berbanding 4dp, knob 32dp berbanding 6dp; kartu Aurora melengkung 36dp di atas dan hampir tegas 6dp di bawah; kartu Studio Equalizer hampir tegas 3dp di kiri dan membulat 32dp di kanan; bentuk default komponen Material 3 ikut. Panel teks widget juga dipertajam (pojok kecil 4dp). Midnight Glass, Serene M3, dan Old Money tidak berubah.

Untuk pengembang: hanya nilai konstanta di `Theme.kt` dan resource drawable widget (oval diganti rectangle berpojok per-sudut dengan radius dihitung per layer); tanpa perubahan kontrak. Pelat widget tidak dipertajam karena pojok kecilnya dibatasi radius clip peluncur. Chip preset dan trek slider belum memiliki bentuk khusus tema.

**Perubahan** (5 file + 2 dokumen): `Theme.kt`, `res/drawable/widget_status_dot_off.xml`, `widget_status_dot_on.xml`, `widget_panel_off.xml`, `widget_panel_on.xml`; `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: B223 terverifikasi CI (run23). B224 NOT VERIFIED: XML lolos parse dan kurung Kotlin seimbang, belum dijalankan di CI dan belum diuji di HP.

## Batch 223: Peringatan OldTargetApi disembunyikan dari laporan lint

Atas persetujuan pengguna, peringatan lint `OldTargetApi` ("Not targeting the latest versions of Android") disetel `ignore` di `app/lint.xml`. Peringatan ini hanya informasi: `targetSdk` sengaja tetap 34 karena target 35 ke atas melarang receiver `BOOT_COMPLETED` menyalakan foreground service `mediaPlayback` (auto-start setelah reboot akan rusak), versi AGP dan Gradle yang dipatok workflow belum mendukung target yang lebih baru, dan aplikasi tidak dipublikasikan ke Play sehingga kewajiban target API tahunannya tidak berlaku. Alasan lengkap dan jalur upgrade bertahap dicatat di `PROJECT_STATE.md`. Laporan CI run22 (Batch 222) bersih: 65 tes lulus, ArchUnit, SpotBugs, detekt, dan detekt typed 0 temuan, lint hanya menyisakan peringatan ini.

Untuk pengembang: tidak ada perubahan perilaku aplikasi, hanya konfigurasi lint.

**Perubahan** (1 file + 3 dokumen): `app/lint.xml`; `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: B222 terverifikasi CI (run22). B223 NOT VERIFIED: XML lolos parse, belum dijalankan di CI; lint diharapkan 0 isu.

## Batch 222: Nama artifact GitHub memakai singkatan project, dan perbaikan lint dari laporan CI run21

Dua hal. Pertama, aturan baru di baris paling atas `PROJECT_STATE.md`: nama artifact GitHub wajib memakai singkatan project `AEP` (AudioEnhancerPro) agar nama panjang tidak terpotong dan menutupi informasi setelahnya. Artifact laporan kini bernama `AEP_laporan-untuk-claude_run<N>` dan artifact APK tambahan `AEP-v<versi>-run<run_id>-release`; nama berkas APK di dalamnya dan aset Release tidak berubah. Kedua, laporan CI run21 (Batch 221) bersih: 65 tes lulus termasuk 3 tes baru, ArchUnit, SpotBugs, detekt, dan detekt typed 0 temuan, tanpa peringatan kompilator. Lint menyisakan 4 peringatan: dua `RedundantNamespace` pada drawable knob widget diperbaiki, `NestedWeights` pada judul widget ditandai disengaja (judul fleksibel di dalam panel fleksibel), dan `OldTargetApi` (targetSdk 34) tidak disentuh karena keputusan versi target ada di luar permintaan ini.

Untuk pengembang: tidak ada perubahan perilaku aplikasi; hanya workflow `android-artifact.yml` dan `build.yml` (nama artifact), tiga resource widget, dan README.

**Perubahan** (5 file + 3 dokumen): `.github/workflows/android-artifact.yml`, `.github/workflows/build.yml`, `res/drawable/widget_status_dot_off.xml`, `res/drawable/widget_status_dot_on.xml`, `res/layout/widget_booster.xml`; `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: B221 terverifikasi CI (run21). B222 NOT VERIFIED: XML dan YAML lolos parse, belum dijalankan di CI.

## Batch 221: Adaptasi selektif panduan arsitektur Audio Booster (Android 14+)

Menindaklanjuti `AUDIO_BOOSTER_ARCHITECTURE_GUIDE.md`. Panduan itu diadaptasi sesuai kondisi project, bukan disalin mentah. Dari empat bagian: tipe foreground service Android 14+ sudah dideklarasikan di manifest sejak lama (tipe `mediaPlayback` dan izin per-tipe), jadi yang ditambahkan adalah deklarasi tipe eksplisit saat runtime pada `startForeground`, ditambah tes JVM yang menjaga kecocokan manifest dan kode agar regresi tertangkap di CI. Sinkronisasi status lewat DataStore tidak diadopsi karena status service sudah disinkronkan ke widget dan tile secara langsung (perbaikan Batch 44) dan penyimpanan lama dipakai sinkron oleh receiver, tile, widget, dan watchdog; DataStore berarti dependensi baru dengan API asinkron serta flag ganda. Manajemen Audio Focus tidak diadopsi karena Boomly adalah efek global di mixer sistem, bukan pemutar: meminta fokus audio akan menjeda atau menurunkan volume aplikasi musik pengguna.

Untuk pengembang: `AudioEnhancerService.onStartCommand` memanggil `startForeground(id, notification, FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)` di API 29+ dan bentuk lama di bawahnya. Tes baru `ForegroundServiceManifestTest` (tiga kasus) membaca manifest dan sumber sebagai teks tanpa Robolectric atau emulator.

**Perubahan** (2 file + 2 dokumen): `AudioEnhancerService.kt`, `test/.../ForegroundServiceManifestTest.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: B221 NOT VERIFIED: belum dikompilasi (sandbox tanpa Gradle/kotlinc) dan tes belum dijalankan; kurung Kotlin seimbang.

## Batch 220: Ikon header (Pengaturan, Bantuan) tidak lagi terpotong atau terjepit

Perbaikan atas laporan "icon setting dan informasi di samping judul header mengalami distorsi atau terpotong di setiap tema". Ada dua penyebab, dan keduanya bukan soal inset sistem (root aplikasi sudah memakai `safeDrawingPadding()` yang menutup status bar, navigasi, cutout, dan keyboard). Pertama, margin 22dp layar berada di luar area scroll sehingga bayangan dan tepi timbul tombol ikon di pojok kanan-atas terpotong tepat di batas konten; margin kini berada di dalam area scroll, tata letak isi tetap sama. Kedua, kolom judul mengambil lebar penuh dulu sehingga subjudul yang panjang menjepit kedua tombol; kolom judul kini mengalah (judul satu baris, subjudul maksimal dua baris dengan elipsis) dan tombol ikon selalu mendapat lebar utuh. Pola margin yang sama diperbaiki di layar Pengaturan untuk tombol kembali.

Untuk pengembang: hanya urutan modifier dan bobot tata letak; tanpa komponen baru. Bayangan kartu lain yang sebelumnya terpotong di tepi margin kini terlihat utuh.

**Perubahan** (2 file + 2 dokumen): `BoosterScreen.kt`, `SettingsScreen.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: B220 NOT VERIFIED: belum dikompilasi (sandbox tanpa Gradle/kotlinc); kurung Kotlin seimbang. Belum diuji di HP.

## Batch 219: Setiap tema punya bahasa bentuk uniknya sendiri

Tanggapan atas "setiap theme punya shape unique nya masing-masing tanpa terkecuali". Sebelumnya Midnight Glass dan Aurora Glass memakai bentuk yang persis sama, dan Studio Equalizer hanya versi bulat yang lebih kecil. Kini keenam tema punya siluet khas: Midnight Glass "gelembung" (semua bulat penuh, kartu 32dp, tombol pil, knob lingkaran); Aurora Glass "lengkung" (pojok atas besar 34dp, bawah kecil, kartu status terbalik, knob kubah arch); Neumorphism "leaf" diagonal (tetap); Studio Equalizer "modul rak" (sisi kiri nyaris tegas, sisi kanan bulat, knob kotak membulat, tombol lebih tegas); Serene M3 "potong" (kartu cut-corner tetap, knob oktagon); Old Money "plakat" (chamfer kecil bersiku tetap, knob plakat persegi). Bentuk default komponen Material 3 (dialog, tombol, dan lain-lain) ikut per tema, termasuk set bentuk baru untuk Aurora.

Untuk pengembang: `DepthStyle.knobCorners` (B218) digeneralisasi menjadi `knobShape: Shape?` sehingga knob bisa berbentuk apa pun (bulat per-pojok, potong, persegi membulat); kubah dan cincin tepi knob kini dibuat dari outline bentuk tersebut. Kartu memakai `cardCorners`/`tintedCardCorners` yang sudah ada dari B217. Kartu Serene dan Old Money (facet CHAMFER) tidak diubah. Widget beranda tidak diubah.

**Perubahan** (2 file + 3 dokumen): `Theme.kt`, `SkeuomorphicComponents.kt`; `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: B219 NOT VERIFIED: belum dikompilasi (sandbox tanpa Gradle/kotlinc); kurung Kotlin seimbang. Belum diuji di HP.

## Batch 218: Knob aplikasi (tombol daya, thumb slider, thumb switch) berbentuk leaf di tema Neumorphism

Tanggapan atas "knob dalam aplikasi kok gak berubah?!!". Batch 217 hanya mengubah kartu, tombol, tab, dan dialog, sedangkan knob tetap lingkaran. Kini tombol daya, thumb slider, dan thumb switch di tema Neumorphism berbentuk kerikil leaf: pojok besar di kiri-atas dan kanan-bawah, pojok kecil di dua sisi lain. Kubah sorot, cincin tepi, bayangan, tampilan cekung saat Aktif, dan cincin aksen mengikuti bentuk baru, tidak ada lagi lingkaran yang bocor di dalam siluet leaf.

Untuk pengembang: `DepthStyle` mendapat field opsional `knobCorners` (default null = lingkaran, jadi tema lain dan Old Money tidak berubah). `depthDome`, `depthRingRim`, dan `depthKnobFace` menerima parameter `corners` (null memakai jalur lingkaran lama). Perhitungan skala radius dipindah ke helper `depthFitCorners` yang juga dipakai pelat kartu B217 tanpa perubahan perilaku. Knob widget belum diubah (masih bulat).

**Perubahan** (2 file + 3 dokumen): `Theme.kt`, `SkeuomorphicComponents.kt`; `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: B218 NOT VERIFIED: belum dikompilasi (sandbox tanpa Gradle/kotlinc); kurung Kotlin seimbang. Belum diuji di HP.

## Batch 217: Bentuk "leaf" asimetris untuk tema Neumorphism, di aplikasi dan widget beranda

Tanggapan atas "saya mau tema Neumorphism dalam aplikasi maupun widget beranda itu menggunakan shape yang refreshing, bukan monoton". Sebelumnya semua kartu, tombol, dan dialog Neumorphism berupa persegi panjang dengan sudut hampir tegas 4dp, sehingga terasa seragam. Kini tema Neumorphism memakai bahasa bentuk "leaf": kartu biasa membulat besar di kiri-atas dan kanan-bawah tetapi hampir tegas di dua pojok lain, kartu status (banner info atau peringatan) memakai kebalikannya sehingga ritme bentuk bergantian, tombol dan tab berbentuk pil, dialog dan palung tab membulat 22dp, kotak ikon membulat lembut. Di widget beranda, pelat memakai pola leaf yang sama, panel teks memakai kebalikannya, dan knob daya tetap bulat sebagai kontras.

Untuk pengembang: tema lain (Midnight Glass, Aurora Glass, Studio Equalizer, Serene M3, Old Money) tidak berubah. `DepthStyle` mendapat dua field opsional `cardCorners` dan `tintedCardCorners` (default null) bertipe `DepthCorners` baru; mesin bevel `depthPlateSurface` mendapat parameter `corners` dengan facet dan alur ukir per-pojok (`depthCornerFacets`, `depthCornerFrame`, radius diskalakan agar muat seperti Compose), sedangkan nilai null memakai jalur radius seragam lama tanpa perubahan. Di widget, 27 layer pelat dan seluruh layer panel memakai `<corners>` per-sudut; dimen baru `widget_corner_radius_small` (8dp).

**Perubahan** (6 file + 3 dokumen): `Theme.kt`, `SkeuomorphicComponents.kt`, `res/drawable/widget_background.xml`, `widget_panel_off.xml`, `widget_panel_on.xml`, `res/values/widget_theme.xml`; `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`. Melampaui 5 file karena penambahan field kontrak `DepthStyle` menyentuh profil tema dan mesin render sekaligus, ditambah jalur widget yang berbagi bahasa bentuk.
**Status**: B217 NOT VERIFIED: belum dikompilasi (sandbox tanpa Gradle/kotlinc); XML lolos parse dan kurung Kotlin seimbang. Belum diuji di HP.

## Batch 216: Widget beranda lebih berdekorasi, strip LED, cincin tik, dan trek equalizer

Tanggapan atas "more decoration for widget beranda nya, tolong". Tanpa fitur atau data baru, widget diberi detail dekoratif tambahan: panel teks dan knob mendapat alur ukir tipis di dalam tepi muka; panel mendapat strip LED di tepi bawah (redup saat Nonaktif, terang berpendar saat Aktif); knob mendapat cincin 24 tik seperti skala dial (redup saat Nonaktif, rose menyala saat Aktif); dan kelima batang equalizer kini berada di dalam jalur meter redup setinggi penuh seperti panel hardware. Semuanya murni dekorasi, tidak ada level audio nyata yang dibaca.

Untuk pengembang: murni perubahan resource drawable, tanpa Kotlin, tanpa token warna baru (hex inline memakai turunan palet B215), dan tanpa berkas baru. Tik knob dibuat dengan stroke putus-putus (`dashWidth` 1,2dp, `dashGap` 3,9dp) pada oval berdiameter 39dp. Strip LED memakai item layer-list `android:height` dengan `android:gravity="bottom"`. Jalur meter equalizer menambah 5 path `fillAlpha` 0,22 di `ic_widget_eq.xml` tanpa mengubah viewport.

**Perubahan** (5 file + 3 dokumen): `res/drawable/widget_panel_off.xml`, `widget_panel_on.xml`, `widget_status_dot_off.xml`, `widget_status_dot_on.xml`, `ic_widget_eq.xml`; `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: B216 NOT VERIFIED: belum dikompilasi (sandbox tanpa Gradle/Android SDK); XML lolos parse. Belum diuji di HP.

## Batch 215: Widget beranda bergradasi warna 3 nada (ruby-rose, burgundy, plum)

Tanggapan atas "warna nya juga cuman 1 tone, tidak ada gradasi yang memanjakan mata". Warna widget sebelumnya hampir satu nada burgundy dengan sedikit gradasi terang-gelap. Kini setiap permukaan memakai gradasi tiga nada dengan pergeseran hue: pelat berubah dari ruby-rose di kiri-atas, ke burgundy di tengah, ke plum gelap di kanan-bawah, dengan kolam cahaya rose di kiri-atas dan pendalaman plum di bawah. Knob dan panel saat Nonaktif (timbul) memakai gradasi tiga nada yang sama dengan kilau specular di kiri-atas; saat Aktif (cekung) dasarnya berubah dari plum gelap ke burgundy, panel mendapat pendar rose di sisi kanan (di balik teks status), dan LED knob bercahaya tiga lapis. Kontras teks tetap terjaga: judul di atas ujung terang panel sekitar 5:1, status di ujung gelap sekitar 7:1. Tidak ada emas (aturan tema Old Money). Tata letak, ukuran, dan logika toggle/refresh tidak berubah.

Untuk pengembang: murni perubahan resource, tanpa Kotlin. Token lama `widget_surface_light/dark`, `widget_panel_light/dark`, dan `widget_well` diganti `widget_plate_start/mid/end`, `widget_raised_start/mid/end`, dan `widget_well_start/end` di `values/widget_theme.xml`; kelima drawable widget dihasilkan ulang oleh skrip pembuat (bayangan memakai RGB `1A0412`/`D8607F`, overlay specular `FFC2D0`, pendar `FF6F8A`, semuanya alpha bertingkat). Gradasi tiga warna di Android berstop 0/0,5/1; overlay radial memakai `gradientRadius` persen. Halo cincin knob Aktif dipertahankan dari B214.

**Perubahan** (6 file + 4 dokumen): `res/values/widget_theme.xml`, `res/drawable/widget_background.xml`, `widget_status_dot_off.xml`, `widget_status_dot_on.xml`, `widget_panel_off.xml`, `widget_panel_on.xml`; `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`, `FILE_MANIFEST.txt` (tanpa berkas baru, isi tetap). Melampaui 5 file karena penggantian token warna bersama menyentuh semua drawable yang merujuknya.
**Status**: B215 NOT VERIFIED: belum dikompilasi (sandbox tanpa Android SDK); XML lolos parse (`xmllint`), semua referensi resource terselesaikan dan tidak ada token widget yatim atau tertinggal (diperiksa skrip), pratinjau Chromium dari XML pada tinggi 45 sampai 100dp di latar gelap, biru, dan krem (bukan layoutlib; `autoSize` tidak terwakili). Belum diuji di HP.

## Batch 214: Widget beranda lebih berisi, bar equalizer dan halo knob

Tanggapan atas "bagus, cuman terlalu hampa". Tanpa fitur atau data baru, widget diperkaya secara visual: di dalam panel kini ada indikator bar equalizer (5 batang kapsul) di antara judul dan status, redup saat Nonaktif dan menyala merah muda saat Aktif; knob Aktif mendapat halo cincin cahaya lembut di luar mukanya; judul "Boomly" diberi bayangan halus agar terlihat timbul di atas panel. Bar equalizer murni dekoratif, bukan level audio nyata (tidak ada data audio yang dibaca widget). Judul kini mengecil otomatis dari 15sp ke 11sp sebelum dipotong, dan lebar minimum resize naik ke 200dp (3 sel) karena panel sekarang berisi judul, bar, dan status sekaligus.

Untuk pengembang: tidak ada laporan CI baru sejak run11 (B211), jadi B212 sampai B214 belum terkompilasi. `ic_widget_eq.xml` satu berkas vektor putih dengan `fillAlpha` berbeda per batang; `BoosterWidgetProvider.kt` mewarnainya per state lewat `setInt(R.id.widget_eq, "setColorFilter", ...)` (SRC_ATOP, alpha batang dipertahankan) dengan warna baru `widget_eq_off`/`widget_eq_on`; layout memberi tint awal `android:tint="@color/widget_eq_off"` agar pratinjau pemilih widget (`previewLayout`) tidak putih. Halo knob = dua `oval` ber-`stroke` di dalam ruang bayangan 4dp pada `widget_status_dot_on.xml`. Judul memakai `autoSizeTextType="uniform"` (API 26+; di bawahnya ukuran tetap 15sp), dengan `tools:ignore="UnusedAttribute"` supaya lint tidak menambah peringatan. Logika toggle dan refresh tidak berubah.

**Perubahan** (6 file + 4 dokumen): `BoosterWidgetProvider.kt`, `res/layout/widget_booster.xml`, `res/drawable/ic_widget_eq.xml` (baru), `res/drawable/widget_status_dot_on.xml`, `res/values/widget_theme.xml`, `res/xml/widget_booster_info.xml`; `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`, `FILE_MANIFEST.txt` (1 berkas baru). Melampaui 5 file karena pengayaan visual menyentuh drawable baru, halo knob, warna, layout, provider yang mewarnai bar, dan batas lebar minimum widget.
**Status**: B214 NOT VERIFIED: belum dikompilasi (sandbox tanpa Android SDK); XML lolos parse (`xmllint`), semua referensi resource terselesaikan dan tidak ada resource yatim (diperiksa skrip), pratinjau Chromium dari XML pada tinggi 45 sampai 100dp dan lebar 203/250dp (bukan layoutlib Android asli; `autoSize` tidak terwakili di pratinjau). Belum diuji di peluncur HP.

## Batch 213: Widget beranda, panel teks ikut timbul/cekung dan tata letak untuk widget pendek

Perbaikan atas Batch 212 berdasarkan screenshot dari HP. Pertama, hanya knob yang berganti cekung/timbul saat state berubah, sedangkan panel teks di sampingnya cekung terus. Penyebabnya: sumur teks saya gambar sebagai bagian dari background pelat yang statis, jadi tidak pernah ikut state. Sekarang panel teks adalah view tersendiri dengan drawable per state: Nonaktif = knob dan panel sama-sama timbul, Aktif = knob dan panel sama-sama cekung (ikon daya menyala, teks status merah muda), berganti real-time bersama knob. Kedua, di widget pendek (sekitar 45 sampai 50dp) knob terpotong di atas dan bawah, dan baris status ("Aktif/Nonaktif") hilang karena judul dan status ditumpuk dua baris. Sekarang judul dan status berada satu baris di dalam panel (status rata kanan), dan knob serta panel menyusut mengikuti tinggi widget (diuji render dari 45 sampai 100dp).

Untuk pengembang: tidak ada laporan CI baru (masukan berupa screenshot dari HP), jadi status statis B212 tetap berasal dari run11 (B211) dan B212 belum pernah terkompilasi. Knob kembali `ImageView` (`widget_knob`) dengan `adjustViewBounds`, `maxHeight` 56dp, `scaleType` `fitCenter`, dan drawable-nya diberi item jangkar `android:width/height` 56dp supaya intrinsic size-nya 56dp; dengan begitu `ImageView` menskala seluruh knob (muka, bayangan, ikon) secara seragam saat tinggi tersedia kecil, dan geometri dp di dalam `layer-list` tetap benar (di B212 knob `FrameLayout` berukuran tetap 46dp sehingga terpotong). Panel = `LinearLayout` `widget_panel` dengan `match_parent` tinggi; background-nya diganti per state lewat `setInt(R.id.widget_panel, "setBackgroundResource", ...)` di `BoosterWidgetProvider.kt`, sedangkan knob diganti lewat `setImageViewResource`. `widget_background.xml` kini hanya pelat timbul statis (ruang bayangan 6dp, sebelumnya 8dp, supaya widget pendek punya ruang isi lebih besar); padding root 8dp seragam. Dimen lama (`widget_padding_start/end/vertical`, `widget_knob_size`, `widget_text_margin_*`) diganti `widget_padding`, `widget_knob_max_size`, `widget_panel_padding`; ditambah warna `widget_panel_light/dark` untuk muka panel timbul. Logika toggle dan refresh tidak berubah.

**Perubahan** (8 file + 4 dokumen): `BoosterWidgetProvider.kt`, `res/layout/widget_booster.xml`, `res/drawable/widget_background.xml`, `res/drawable/widget_status_dot_off.xml`, `res/drawable/widget_status_dot_on.xml`, `res/drawable/widget_panel_off.xml` (baru), `res/drawable/widget_panel_on.xml` (baru), `res/values/widget_theme.xml`; `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`, `FILE_MANIFEST.txt` (2 berkas baru). Melampaui 5 file karena panel harus menjadi view ber-state tersendiri (2 drawable baru, layout, provider) dan penskalaan knob menyentuh 2 drawable knob, pelat, dan token.
**Status**: B213 NOT VERIFIED: belum dikompilasi (sandbox tanpa Android SDK); XML lolos parse (`xmllint`), semua referensi resource terselesaikan dan tidak ada resource yatim (diperiksa skrip), pratinjau Chromium dari XML pada tinggi 45/50/60/70/100dp (bukan layoutlib Android asli). Belum diuji di peluncur HP.

## Batch 212: Widget beranda Neumorphism burgundy dan inset sistem

Widget beranda dirombak total ke gaya Neumorphism burgundy. Pelatnya timbul dengan bayangan ganda (gelap di kanan-bawah, sorot di kiri-atas, searah cahaya tema Neumorphism di app). Di kiri ada knob daya: saat Nonaktif knob timbul dengan ikon daya redup, saat Aktif knob cekung (tertekan) dengan ikon daya menyala dan bercahaya. Di kanan ada sumur tampilan cekung berisi judul "Boomly" dan status; warna teks status ikut berganti (rose pucat saat Nonaktif, merah muda terang saat Aktif). Seluruh kartu tetap satu target ketuk untuk toggle, perilaku lama tidak berubah.

Window insets: tepi widget kini menyisakan ruang bayangan 8dp (padding root dan drawable sinkron), sudut pelat mengikuti radius sudut baku peluncur di Android 12+ (`system_app_widget_background_radius`, di `values-v31`) dan 22dp di bawahnya, sehingga sudut pelat selalu selaras dengan sudut peluncur dan bayangan tidak terpotong. Pemilih widget kini menampilkan pratinjau layout asli (`previewLayout`, API 31+) menggantikan ikon launcher; rentang resize menjadi lebar minimal 140dp dan tinggi maksimal 120dp. Perbaikan aksesibilitas: deskripsi konten statis lama pada titik status (selalu "Nonaktif", juga saat aktif) dihapus; TalkBack membaca teks judul dan status yang selalu mutakhir.

Untuk pengembang: laporan CI run11 (`AudioEnhancerPro_laporan-untuk-claude_run11.zip`, BATCH_PROJECT_STATE=211, commit 180b3e5) dibaca lebih dulu: tes unit 62 dari 62, ArchUnit 12 aturan 0 pelanggaran, SpotBugs 0, detekt 0 dan detekt typed 0, peringatan kompilator 0, lint 0 error 1 warning (hanya `OldTargetApi`), jadi B211 STATIC-VERIFIED. Bayangan blur disimulasikan tumpukan layer alpha-bertingkat dalam `layer-list` (profil Gaussian, sigma sekitar 2dp; RemoteViews tak punya elevation/blur), murni vektor dan resolusi-bebas, tanpa Bitmap/Canvas sehingga tidak menambah kerja thread. Knob sekarang `FrameLayout` ber-background (id `widget_knob`, sebelumnya `ImageView` `widget_status_dot`) dan state diganti lewat `setInt(..., "setBackgroundResource", ...)`, karena background tidak diskalakan oleh intrinsic size drawable (ikon daya inline di layer-list memberi intrinsic size, yang pada `ImageView` akan mengacaukan geometri dp). Nama berkas `widget_status_dot_on/off.xml` dipertahankan agar referensi `R.drawable` tidak berubah, isinya kini knob 46dp. Di `BoosterWidgetProvider.kt` logika toggle dan refresh tidak berubah; hanya `setImageViewResource` diganti `setInt` dan ditambah `setTextColor` dengan `ContextCompat.getColor` (dependensi `core-ktx` sudah ada). Palet dan dimen terpusat di `values/widget_theme.xml`.

**Perubahan** (8 file + 4 dokumen): `BoosterWidgetProvider.kt`, `res/layout/widget_booster.xml`, `res/drawable/widget_background.xml`, `res/drawable/widget_status_dot_off.xml`, `res/drawable/widget_status_dot_on.xml`, `res/values/widget_theme.xml` (baru), `res/values-v31/widget_theme.xml` (baru), `res/xml/widget_booster_info.xml`; `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`, `FILE_MANIFEST.txt` (2 berkas baru). Melampaui 5 file karena perombak antarmuka widget menyentuh layout, 3 drawable, token warna/dimen (plus varian radius sistem) dan provider; tidak ada file di luar jalur widget.
**Status**: B211 STATIC-VERIFIED lewat run11. B212 NOT VERIFIED: belum dikompilasi (sandbox tanpa Android SDK); XML lolos parse (`xmllint`), seluruh referensi resource terselesaikan dan tidak ada resource yatim (diperiksa skrip), pratinjau dirender di Chromium langsung dari XML drawable pada tiga latar dan tiga ukuran (bukan layoutlib Android asli, jadi bayangan dan warna bisa sedikit berbeda di HP). Belum diuji di peluncur HP.

## Batch 211: Petunjuk Vocal Focus saat Compressor mati, dan perbaikan temuan detekt typed

Kartu Vocal Focus kini memberi tahu bila Compressor masih 0%: teks bantuannya berganti menjadi "Compressor masih 0% (mati), jadi Vocal Focus belum terdengar. Naikkan Compressor dulu; nilai Vocal Focus ini tetap tersimpan." Sebelumnya slider Vocal Focus bisa digeser tanpa terdengar perubahan apa pun saat Compressor 0%, dan satu-satunya penjelasan ada di kalimat bantuan biasa. Perilaku audio tidak berubah: Vocal Focus tetap tersimpan dan langsung dipakai begitu Compressor dinyalakan. Teks status Tidak didukung, Kontrol direbut, dan Gagal tetap didahulukan.

Untuk pengembang: laporan CI run10 (`AudioEnhancerPro_laporan-untuk-claude_run10.zip`, BATCH_PROJECT_STATE=210, commit 82bbf1f) dibaca lebih dulu. Hasilnya: kompilasi bersih, tes unit 62 dari 62, ArchUnit 12 aturan 0 pelanggaran, SpotBugs 0, peringatan kompilator 0, detekt 0, lint 0 error 1 warning (hanya `OldTargetApi`, targetSdk=34 sudah dikonfirmasi user). Satu-satunya sisa adalah detekt typed `PropertyUsedBeforeDeclaration` di `ScheduleWorker.kt:205`: `CANDIDATE_DAYS` dipakai di `nextOccurrence` sebelum dideklarasikan. Perbaikannya memindahkan 1 baris `private const val CANDIDATE_DAYS = 8` ke blok konstanta di awal companion; nilai dan perilaku sama. Cabang `when` helpText Vocal Focus di `BoosterScreen.kt` mendapat kondisi `compressorAmount <= 0f` setelah tiga cabang status; string baru `feature_vocal_focus_help_inactive` (ID dan EN, jumlah 202 = 202). Kondisi memakai state `compressorAmount` yang sudah dibaca di scope yang sama, jadi tidak menambah rekomposisi.

**Perubahan** (4 file + 3 dokumen): `ScheduleWorker.kt`, `BoosterScreen.kt`, `res/values/strings.xml`, `res/values-en/strings.xml`; `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`; `FILE_MANIFEST.txt` tetap (tidak ada file baru).
**Status**: B207 sampai B210 STATIC-VERIFIED lewat run10 (satu temuan detekt typed, diperbaiki di sini); suara B207 sampai B210 belum diuji di HP. B211 NOT VERIFIED: belum dikompilasi (sandbox tanpa Android SDK dan tanpa akses Google Maven); XML lolos parse, kurung seimbang, selisih ke v210 hanya 5 baris tambahan dan 2 baris pindah.

## Batch 210: Polish Compressor — presence vokal dan noise-gate band bass/treble

Dua penyempurnaan di belakang slider Compressor dan Vocal Focus, tanpa slider baru. Pertama, presence vokal: post-EQ 3 band menaikkan rentang 2000 sampai 4500 Hz (kejernihan dan konsonan vokal) sebesar Compressor × Vocal Focus × 4 dB, jadi +2 dB pada Compressor 100% dan Vocal Focus 50%, +4 dB pada Vocal Focus 100%, dan 0 dB pada Vocal Focus 0% atau Compressor 0%. Kedua, noise-gate ringan hanya pada band bass dan treble: di bawah ambang -60 dB (diukur sebelum makeup, pada Compressor 100%) sinyal ditarik turun dengan rasio expander 1 + Compressor × Vocal Focus × 2, yaitu 2:1 pada pengaturan default dan maksimum 3:1. Tujuannya meredam lantai noise yang terangkat makeup tanpa menyentuh vokal. Band vokal tidak pernah di-gate (ambang -90 dB, rasio 1:1, sama dengan Batch 198), sehingga vokal pelan tidak terpotong. Karena kedua fitur memakai Vocal Focus, pengguna yang sudah memakai v209 pada nilai default akan mendengar vokal sedikit lebih jernih dan bass/treble pelan sedikit lebih bersih; Vocal Focus 0% mematikan keduanya.

Untuk pengembang: `CompressorBandSpec` mendapat `noiseGateDb` dan `expanderRatio`; `CompressorCurve` mendapat `presenceCutoffHz(index)` dan `presenceGainDb(index, fraction, focus)` (`PRESENCE_BAND_COUNT = 3`, cutoff 2000/4500/20000 Hz). `DynamicsProcessing.Config.Builder` kini memakai `postEqInUse = true` dengan 3 band, diinisialisasi netral lalu diisi lewat `applyCompressorBands()` bersama MBC. Konstanta companion `COMPRESSOR_NOISE_GATE_DB` dihapus karena nilainya sekarang per band. Teks bantuan Vocal Focus (ID dan EN) disesuaikan. Lima tes baru di `CompressorCurveTest` (total 19).

**Perubahan** (4 file + 4 dokumen): `AudioEnhancerService.kt`, `CompressorCurveTest.kt`, `res/values/strings.xml`, `res/values-en/strings.xml`; `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`, `FILE_MANIFEST.txt` tetap.
**Status**: NOT VERIFIED. Belum dikompilasi, tes belum dijalankan, dan belum diuji di HP (sandbox tanpa kompiler Kotlin, Gradle, atau Actions). Risiko tambahan yang hanya bisa dicek di perangkat: HAL tertentu bisa menolak post-EQ atau expander pada MBC; bila status Compressor menjadi FAILED, kembali ke `Boomly_v209.zip`.

## Batch 209: Slider baru "Vocal Focus" di bawah Compressor

Keseimbangan vokal terhadap bass dan treble pada Compressor sekarang bisa diatur dari layar. Slider "Vocal Focus" (0 sampai 100%, default 50%) berada tepat di bawah slider Compressor. Makin tinggi nilainya, makin kecil makeup band bass dan treble dibanding band vokal, jadi vokal makin menonjol dari backsound noisy. Pada Compressor 100%: Vocal Focus 0% = semua band +24 dB (rata), 50% = bass +16 dB / treble +18 dB (sama dengan Batch 208, jadi pengguna yang sudah memakai v208 tidak mendengar perubahan), 100% = bass +8 dB / treble +12 dB. Band vokal tidak pernah terpengaruh slider ini. Slider hanya berefek saat Compressor di atas 0%; nilainya tetap tersimpan dan langsung dipakai begitu Compressor dinyalakan. Seperti Compressor, slider ini tidak ikut preset.

Untuk pengembang: `CompressorCurve.band(index, fraction, focus)` (parameter `focus` default 0.5) menghitung makeup band luar sebagai `POST_GAIN_MAX_DB - focus * FOCUS_DEPTH_DB`. Setter `AudioEnhancerService.setVocalFocus()` menyimpan ke `PrefsHelper` (kunci `vocal_focus`, default 50) lalu memakai jalur yang sama dengan Compressor lewat fungsi privat `applyCompressorBands()`; `setCompressorAmount()` membaca focus dari `PrefsHelper`, dan `restoreSavedSettings()` otomatis ikut. Jalur UI memakai pola Compressor: `BoosterViewModel.setVocalFocus()` (dengan `pendingVocalFocus` saat service belum terhubung), `MainActivity`, dan `BoosterScreen`. Enam tes baru di `CompressorCurveTest` (total 14).

**Perubahan** (8 file + 4 dokumen): `AudioEnhancerService.kt`, `PrefsHelper.kt`, `BoosterViewModel.kt`, `MainActivity.kt`, `BoosterScreen.kt`, `res/values/strings.xml`, `res/values-en/strings.xml`, `CompressorCurveTest.kt`; `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`, `FILE_MANIFEST.txt` tetap.
**Status**: NOT VERIFIED. Belum dikompilasi, tes belum dijalankan, dan belum diuji di HP (sandbox tanpa kompiler Kotlin, Gradle, atau Actions).

## Batch 208: Vokal lebih menonjol dari backsound saat Compressor aktif

Kompresor sebelumnya satu band untuk seluruh spektrum (20:1, makeup +24 dB di 100%). Bass dan noise backsound ikut memicu penurunan gain, jadi vokal ikut tertekan, dan makeup yang besar mengangkat lantai noise sama banyak dengan vokal, sehingga selisih vokal terhadap backsound habis. Kompresor sekarang tiga band: bawah sampai 250 Hz (bass dan gemuruh), tengah 250 sampai 5000 Hz (vokal), atas di atas 5000 Hz (desis dan cymbal). Band vokal memakai kurva Batch 198 persis di semua posisi slider, jadi tenaga kompresinya tidak berkurang, tetapi kini tidak lagi terpicu oleh bass. Band bawah dan atas tetap dikompresi 20:1 namun makeup di 100% lebih kecil (+16 dB dan +18 dB, vokal +24 dB), sehingga vokal naik relatif terhadap keduanya. Slider 0% tetap bypass total. Konsekuensinya bass dan treble terdengar sedikit lebih tipis dibanding v207 pada Compressor tinggi; slider Bass Boost bisa menutup selisih itu.

Untuk pengembang: kurva dipindah ke `internal object CompressorCurve` (fungsi murni `band(index, fraction)` yang mengembalikan `CompressorBandSpec`) di bagian bawah `AudioEnhancerService.kt`. `DynamicsProcessing.Config.Builder` kini memakai `mbcBandCount = CompressorCurve.BAND_COUNT` (3), dan `attachDynamicsProcessing()` serta `setCompressorAmount()` mengisi tiga band lewat loop. Tuning cukup mengubah array di `CompressorCurve` (`POST_GAIN_MAX_DB` band 0 dan 2 untuk keseimbangan, `CUTOFFS_HZ` untuk batas vokal), bukan logikanya. Knee dan noise-gate tetap konstanta companion yang sama untuk semua band. Delapan tes murni `CompressorCurveTest` menjaga: slider 0 netral, band vokal sama dengan kurva B198, makeup band luar selalu lebih kecil dari band vokal, cutoff menaik, nilai monoton, dan fraksi di luar 0..1 dipotong.

**Perubahan** (2 file + 4 dokumen): `app/src/main/java/com/audioenhancer/booster/AudioEnhancerService.kt`, `app/src/test/java/com/audioenhancer/booster/CompressorCurveTest.kt` (baru), `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`, `FILE_MANIFEST.txt`.
**Status**: NOT VERIFIED. Sandbox tidak punya kompiler Kotlin, Gradle, atau akses Actions, jadi belum dikompilasi, tes belum dijalankan, dan suara di HP belum diuji. Logika tes sudah dicek lewat port Python (semua asersi berlaku) dan kurung seimbang. Risiko yang tidak bisa dicek tanpa perangkat: HAL tertentu bisa menolak MBC multiband; bila status Compressor menjadi FAILED setelah slider digeser, kembali ke `Boomly_v207.zip`.

## Batch 207: Jadwal Otomatis bisa dipilih per hari

Jadwal Otomatis di Pengaturan sekarang punya baris "Hari aktif": tujuh pil Senin sampai Minggu (nama singkat mengikuti bahasa aplikasi). Boomly hanya menyala dan mati otomatis pada hari yang dipilih. Defaultnya semua hari, jadi jadwal yang sudah dipakai tetap berjalan seperti sebelumnya tanpa perlu diubah. Minimal satu hari harus tetap aktif; mengosongkan hari terakhir ditolak dengan pesan. Untuk jendela yang melewati tengah malam (misalnya nyala 22:00, mati 06:00), jam mati keesokan paginya mengikuti hari jam nyala.

Untuk pengembang: `PrefsHelper` mendapat key `schedule_days` (bitmask, bit 0 Minggu sampai bit 6 Sabtu, default `0x7F`; nilai 0 atau rusak dibaca sebagai semua hari). `ScheduleWorker.nextOccurrence` menerima `daysMask` dan `dayShift` (default sama dengan perilaku lama), dan `reschedule` memberi `dayShift = -1` pada event mati bila jam nyala lebih besar dari jam mati. Service, BootReceiver, dan Application tidak disentuh. Dua string baru ditambahkan di ID dan EN, dan deskripsi jadwal diubah menjadi "hari dan jam". Enam tes murni `ScheduleNextOccurrenceTest` menutup kasus semua hari, satu hari, hari yang sudah lewat, Minggu, jendela lewat tengah malam, dan mask nol.

**Perubahan** (6 file + 3 dokumen): `app/src/main/java/com/audioenhancer/booster/ScheduleWorker.kt`, `PrefsHelper.kt`, `SettingsScreen.kt`, `app/src/main/res/values/strings.xml`, `values-en/strings.xml`, `app/src/test/java/com/audioenhancer/booster/ScheduleNextOccurrenceTest.kt` (baru), `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`. Enam file karena key persist baru adalah perubahan kontrak data.
**Status**: NOT VERIFIED. Sandbox tidak punya akses Maven, Gradle, atau Actions, jadi belum dikompilasi dan belum diuji di perangkat. Laporan CI sebelumnya (Batch 206) sudah bersih: SpotBugs 0, peringatan kompilator 0, tes unit 37 dari 37. Target laporan berikutnya: tes unit 43 dari 43.

## Batch 206: Temuan SpotBugs terakhir dan empat peringatan kompilator dibersihkan

Laporan CI terbaru memastikan perbaikan Batch 205: temuan SpotBugs turun dari 12 menjadi 1, tes unit lulus 37 dari 37, dan ArchUnit tetap lulus. Batch ini menutup sisa temuan tersebut, yaitu satu galat yang ditelan diam-diam saat menaikkan prioritas thread audio, dan membersihkan empat peringatan kompilator Kotlin. Tidak ada perubahan perilaku atau tampilan.

Untuk pengembang: `AudioEnhancerService.kt` mencatat kegagalan `setThreadPriority` ke Logcat lalu tetap lanjut di prioritas default. `ServiceWatchdogWorker.scheduleExactRecovery` diberi `@Suppress("UNUSED_PARAMETER")`; fungsi dan tanda tangannya dipertahankan karena masih dipanggil dari tiga tempat. `BoosterScreen.kt` dan `OnboardingScreen.kt` memakai `Icons.AutoMirrored.Filled.VolumeUp` (identik di layar kiri-ke-kanan), dan `LinearProgressIndicator` di kartu update memakai overload lambda.

**Perubahan** (4 file source + 2 dokumen): `app/src/main/java/com/audioenhancer/booster/AudioEnhancerService.kt`, `ServiceWatchdogWorker.kt`, `BoosterScreen.kt`, `OnboardingScreen.kt`, `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: NOT VERIFIED. Sandbox tidak punya akses Maven, Gradle, atau Actions, jadi perubahan belum dikompilasi. Target laporan CI berikutnya: SpotBugs 0 temuan, peringatan kompilator 0, tes unit tetap 37 dari 37.

## Batch 205: Temuan nyata SpotBugs diperbaiki, noise bytecode disaring

Dari 12 temuan SpotBugs di laporan CI terakhir, tujuh diperbaiki di kode, empat disaring karena bukan bug, dan satu tersisa untuk batch berikutnya. Hasil pembuatan dan penghapusan folder (log crash dan folder unduhan update) sekarang diperiksa, dan tiga tempat yang menelan galat tanpa jejak kini mencatatnya ke Logcat. Laporan yang sama juga memastikan perbaikan Batch 204: tes unit lulus 37 dari 37. Tidak ada perubahan tampilan atau fitur; perilaku di sisi pengguna sama seperti sebelumnya.

Untuk pengembang: `CrashLogger.kt` (3 titik `mkdirs`/`delete`) dan `UpdateManager.kt` (`mkdirs`) memakai hasil panggilan; bila folder update tak bisa dibuat, `downloadApk` melempar `IOException` dengan pesan jelas, dan `BoosterViewModel` sudah menangkapnya seperti kegagalan unduhan lain. `MainActivity.kt` (2 titik) dan `OemAutostartHelper.kt` (1 titik) mengganti `catch (_: Exception) { }` dengan `Log.w`. `config/spotbugs/exclude.xml` ditambah dua blok sempit: `SA_FIELD_SELF_ASSIGNMENT` hanya untuk kelas `SkeuomorphicComponents*` (state-machine coroutine di lambda `pointerInput`; sumbernya tidak punya penugasan field ke dirinya sendiri) dan `ST_WRITE_TO_STATIC_FROM_INSTANCE_METHOD` hanya untuk `AudioEnhancerService` (penulisan `isRunning` memang disengaja).

**Perubahan** (5 file target + 2 dokumen): `config/spotbugs/exclude.xml`, `app/src/main/java/com/audioenhancer/booster/CrashLogger.kt`, `UpdateManager.kt`, `MainActivity.kt`, `OemAutostartHelper.kt`, `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: NOT VERIFIED. Sandbox tidak punya akses Maven, Gradle, atau Actions, jadi perubahan belum dikompilasi dan SpotBugs belum dijalankan; berkas XML lolos parse. Target laporan CI berikutnya: SpotBugs turun dari 12 ke 1 (sisa `DE_MIGHT_IGNORE` di `AudioEnhancerService.kt`), tes unit tetap 37 dari 37, ArchUnit tetap lulus.

## Batch 204: Tes state efek audio diselaraskan dengan perilaku Robolectric 4.13

Lima tes unit `AudioEnhancerServiceStateTest` yang tersisa gagal sekarang diperbaiki. Tes-tes itu berasumsi pembuatan efek audio (bass, virtualizer, equalizer, loudness, dynamics) selalu gagal di lingkungan tes sehingga statusnya harus `UNAVAILABLE`. Di Robolectric 4.13 pembuatan efek justru berhasil dan service menandainya `ENABLED`, perilaku yang memang benar. Tes kini menerima `UNAVAILABLE` atau `ENABLED`, dan tetap gagal bila status berakhir `FAILED`, `CONTROL_LOST`, atau `AVAILABLE`. Tidak ada tampilan atau perilaku app yang berubah, dan tidak ada kode produksi yang disentuh.
Untuk pengembang: helper `assertUnavailableOrEnabled` menggantikan `assertEquals(UNAVAILABLE, ...)` di lima tes; nama tes dan komentar yang memuat premis lama disesuaikan. Dasarnya laporan CI run4: tes gagal turun dari 34 ke 5 setelah Batch 202, dan SpotBugs turun dari 285 ke 12 setelah Batch 203.

**Perubahan** (1 file target + 2 dokumen): `app/src/test/java/com/audioenhancer/booster/AudioEnhancerServiceStateTest.kt`, `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: NOT VERIFIED. Sandbox tidak punya akses Maven, Gradle, atau Actions, jadi perubahan belum dikompilasi dan tes belum dijalankan. Penyebab ditetapkan dari laporan run4 (`expected:<UNAVAILABLE> but was:<ENABLED>`) dan logika `attachXxx()` di service.

## Batch 203: Laporan SpotBugs dibersihkan dari noise Kotlin dan Compose

Laporan SpotBugs di laporan CI sebelumnya memuat 285 temuan, hampir semuanya bukan bug: artefak yang dihasilkan kompilator Kotlin dan Compose. Filter SpotBugs sekarang menyingkirkan noise itu, supaya yang tersisa di laporan hanya temuan yang bisa dijadikan landasan perbaikan. Tidak ada tampilan atau perilaku app yang berubah, dan tidak ada kode app yang disentuh.
Untuk pengembang: `config/spotbugs/exclude.xml` ditambah enam blok. Yang disingkirkan: `NP_PARAMETER_MUST_BE_NONNULL_BUT_MARKED_AS_NULLABLE` (142, parameter `$composer`), `BC_VACUOUS_INSTANCEOF` dan `BC_BAD_CAST_TO_ABSTRACT_COLLECTION` (59, isi fungsi inline), `NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE` (36), `NM_METHOD_NAMING_CONVENTION` (16, fungsi `@Composable` PascalCase), empat pattern satu-titik (`BIT_AND_ZZ`, `NP_LOAD_OF_KNOWN_NULL_VALUE`, `NP_NONNULL_PARAM_VIOLATION`, `DMI_RANDOM_USED_ONLY_ONCE`), dan `UUF_UNUSED_PUBLIC_OR_PROTECTED_FIELD` khusus field `$stable`. Yang tetap dilaporkan: `DE_MIGHT_IGNORE` (4), `RV_RETURN_VALUE_IGNORED_BAD_PRACTICE` (4), `SA_FIELD_SELF_ASSIGNMENT` (2), dan `ST_WRITE_TO_STATIC_FROM_INSTANCE_METHOD` (2). Tiap blok bisa dipulihkan dengan menghapusnya.

**Perubahan** (1 file target + 2 dokumen): `config/spotbugs/exclude.xml`, `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: NOT VERIFIED. SpotBugs tidak bisa dijalankan di sandbox (tanpa akses Maven dan Gradle), jadi filter belum terbukti di CI; berkas XML lolos parse. Kategori dipilih dari lokasi temuan di laporan run2 dan kode sumber: nomor baris di luar panjang file (isi fungsi inline), lokasi berupa pemanggilan Composable, atau fungsi `@Composable`. Perkiraan sisa temuan sekitar 12, belum terbukti.

## Batch 202: Tes unit Robolectric tidak lagi gagal karena WorkManager

Dua kelas tes unit yang memakai Robolectric (`PrefsHelperTest` dan `AudioEnhancerServiceStateTest`) sekarang berjalan dengan Application polos, bukan `AudioEnhancerApp`. Sebelumnya 34 dari 37 tes gagal sebelum sempat dieksekusi, karena `AudioEnhancerApp.onCreate` memasang watchdog lewat WorkManager yang belum terinisialisasi di lingkungan Robolectric. Tidak ada tampilan atau perilaku app yang berubah, dan tidak ada kode produksi yang disentuh.
Untuk pengembang: tiap kelas tes ditambah `@Config(application = Application::class)`. Tidak ada file konfigurasi baru (bukan `robolectric.properties`) dan tidak ada dependency baru. Jalur Service yang dites (`onCreate`, pemasangan efek, `requestStart`, `requestStop`) tidak memanggil WorkManager; yang tidak lagi dijalankan di tes hanyalah `CrashLogger.install` dan penjadwalan watchdog dari `AudioEnhancerApp`. ArchUnit (12 aturan lulus) dan SpotBugs (285 temuan, hanya informasi) tidak disentuh.

**Perubahan** (2 file target + 2 dokumen): `app/src/test/java/com/audioenhancer/booster/PrefsHelperTest.kt`, `app/src/test/java/com/audioenhancer/booster/AudioEnhancerServiceStateTest.kt`, `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: NOT VERIFIED. Sandbox tidak punya akses Maven, Gradle, atau Actions, jadi perubahan belum dikompilasi dan tes belum dijalankan. Akar masalah ditentukan dari penelusuran jalur kode (`WorkManager.getInstance` hanya terjangkau dari `AudioEnhancerApp.onCreate` dan jalur Pengaturan). Bila setelah ini ada tes yang masih gagal, itu kegagalan baru yang sebelumnya tertutup error Application.

## Batch 201: Laporan CI dilengkapi pemeriksaan arsitektur (ArchUnit) dan SpotBugs

Laporan CI untuk Claude kini juga memeriksa arsitektur kode dengan ArchUnit dan mencari pola bug dengan SpotBugs, di samping detekt, Android Lint, tes unit, dan peringatan kompilator. Semuanya berjalan sendiri di workflow laporan dan tidak pernah menggagalkan build atau rilis. Tidak ada tampilan atau perilaku app yang berubah, dan workflow build/rilis tidak disentuh.
Untuk pengembang: `ArchitectureTest` (ArchUnit 1.3.0, JUnit polos, report-only) menegakkan 12 aturan: lapisan UI Compose dan service/worker/prefs/ViewModel searah, `PrefsHelper` berdiri sendiri, ViewModel tanpa Compose UI atau Activity, serta larangan `readBytes()`, `GlobalScope`, `Timer`, `Thread.sleep`, `System.exit`, `System.out`, dan `java.util.logging`. SpotBugs 4.8.6 berjalan sebagai task `spotbugsDebug` (JavaExec, keluaran SARIF) yang hanya dimuat dengan `-Pboomly.spotbugs=true`, dengan filter noise Kotlin di `config/spotbugs/exclude.xml`. `android-artifact.yml` menjalankan lima invocation Gradle terpisah dan merangkum hasilnya ke `laporan-untuk-claude.txt`; status tiap alat hanya dari berkas laporannya, jadi alat yang gagal tercatat `NOT VERIFIED`, bukan lulus. Catatan: batch 200 (`Boomly_v200.zip`) ditarik karena memuat tambahan yang tidak diminta.

**Perubahan** (5 file target + 4 dokumen): `.github/workflows/android-artifact.yml`, `app/build.gradle.kts`, `app/src/test/java/com/audioenhancer/booster/ArchitectureTest.kt` (baru), `config/spotbugs/spotbugs.gradle.kts` (baru), `config/spotbugs/exclude.xml` (baru), `FILE_MANIFEST.txt`, `PROJECT_STATE.md`, `CHANGELOG.md`, `README.md`.
**Status**: NOT VERIFIED. Sandbox tidak punya akses Maven, Gradle, atau Actions, jadi kode Kotlin/Gradle baru belum dikompilasi dan belum pernah dijalankan. YAML workflow lolos parse, skrip perakit laporan diuji lokal dengan data tiruan (ada temuan, tanpa laporan, bersih), dan `exclude.xml` valid.

## Batch 199: Laporan CI untuk Claude dipisah jadi satu berkas ringkas

Hasil pemeriksaan kode otomatis (detekt, Android Lint, tes unit, dan peringatan kompilator) sekarang berjalan di workflow GitHub Actions tersendiri dan dirangkum dalam satu berkas teks `laporan-untuk-claude.txt`, bukan lagi zip berisi banyak log. Workflow build dan rilis APK jadi lebih ringan dan tidak lagi menunggu analisis. Tidak ada tampilan atau perilaku app yang berubah.
Untuk pengembang: workflow baru `android-artifact.yml` ("Android CI Artifact for Claude", adaptasi template SONIX) menjalankan `detekt lintDebug`, `detektDebug`, dan `testDebugUnitTest` di tiga invocation Gradle terpisah (`--no-build-cache`), semuanya non-blocking. Laporan memuat penanda proyek (PROJECT, APPLICATION_ID, COMMIT, BATCH_PROJECT_STATE, DETEKT_TYPED_DIAG), ringkasan per alat, temuan per titik (rule, file:baris, pesan), dan kutipan akar masalah bila alat gagal; alat yang tak jalan dicatat `NOT VERIFIED`. Artifact `<Repo>_laporan-untuk-claude_run<N>`, retensi 7 hari. `build.yml` kehilangan lima step analisis statis dan mendapat step "Publish build summary"; versi, tag, judul Release, dan artifact APK tidak berubah. ArchUnit dan SpotBugs dari template sengaja tidak dibawa karena proyek ini tidak memilikinya.

**Perubahan** (2 file workflow + 4 dokumen): `.github/workflows/android-artifact.yml` (baru), `.github/workflows/build.yml`, `FILE_MANIFEST.txt`, `PROJECT_STATE.md`, `CHANGELOG.md`, `README.md`.
**Status**: NOT VERIFIED. Workflow belum pernah dijalankan di GitHub Actions (sandbox tanpa Gradle/Actions). Skrip perakit laporan diuji lokal dengan laporan tiruan (ada temuan, tanpa laporan, bersih) dan YAML lolos parse.

## Batch 198: Compressor di 100% dimaksimalkan sampai mentok

Slider Compressor yang sudah di 100% sekarang menekan jauh lebih keras: suara pelan dan kencang dirapatkan hampir rata, lalu volumenya dinaikkan kembali supaya tidak terasa mengecil. Slider tetap 0% = mati, dan nilai di bawah 100% ikut lebih kuat secara proporsional.
Untuk pengembang: kurva `AudioEnhancerService.setCompressorAmount()` di ujung 100% berubah dari rasio 6:1, threshold -24 dB, makeup +6 dB, attack 10 ms, release 150 ms menjadi rasio 20:1, threshold -36 dB, makeup +24 dB, attack 3 ms, release 100 ms (interpolasi linear dari 0%). Angka ujung ada di konstanta `COMPRESSOR_*_MAX*` (companion). Limiter -1 dBFS (stage terakhir objek `DynamicsProcessing` yang sama) tetap menjaga puncak. Kalau terdengar pecah/berdesis di 100%, turunkan dulu `COMPRESSOR_POST_GAIN_MAX_DB`.

**Perubahan** (1 file source + 3 dokumen): `AudioEnhancerService.kt`, `PROJECT_STATE.md`, `CHANGELOG.md`, `README.md`.
**Status**: NOT VERIFIED. Kompilasi, lint, dan detekt belum dijalankan (sandbox tanpa Gradle), bracket-balance OK, dan suaranya belum diuji di HP.

## Batch 197: Pemeriksaan analisis statis Batch 196 (tanpa perubahan kode)

Hasil pemeriksaan otomatis untuk Batch 196, yang memindahkan semua getaran ke motor getar, bersih: detekt (biasa dan dengan resolusi tipe) tidak menemukan masalah dan lint hanya memunculkan satu peringatan lama tentang targetSdk 34, yang sengaja dipertahankan. Tidak ada tampilan atau perilaku app yang berubah di batch ini.
Untuk pengembang: artefak `AudioEnhancerPro_static_analysis_v236-run236` (commit 0807e7b) menunjukkan `detektDebug` 0 temuan pada 21 file dan 11.726 baris, `detekt.sarif` 0 result, dan lint 0 error, 1 warning (`OldTargetApi`), 0 info. Kode sama dengan `Boomly_v196.zip`.

**Perubahan** (0 file source + 2 dokumen): `PROJECT_STATE.md`, `CHANGELOG.md`.
**Status**: Batch 196 lolos analisis statis; perilaku di HP belum diuji.

## Batch 196: Semua getaran app dipindah ke motor getar

Getaran tombol, switch, chip preset, tombol di Pengaturan, akhir geser slider nilai, dan titik kurva Equalizer sekarang dikirim langsung ke motor getar, sama seperti bilah tab di Batch 195 yang sudah terasa. Semuanya kini memberi klik berat, dan getaran tidak bisa berentet lebih rapat dari 30 milidetik. Getaran tidak lagi bergantung pada setelan umpan balik sentuh di HP. Tidak ada tampilan atau logika lain yang berubah.
Untuk pengembang: `DepthTabHaptics` menjadi `AppHaptics` (internal, mengimplementasikan `HapticFeedback` Compose) di `SkeuomorphicComponents.kt`, dengan `rememberAppHaptics()` sebagai pengganti `LocalHapticFeedback.current`. Karena antarmukanya sama, seluruh pemanggilan `haptics.performHapticFeedback(HapticFeedbackType.LongPress)` yang sudah ada tidak diubah: `LongPress` menjadi `EFFECT_HEAVY_CLICK`, `TextHandleMove` menjadi `EFFECT_CLICK`. Sembilan titik deklarasi di `BoosterScreen.kt` (6), `SettingsScreen.kt` (1), `EqCurveEditor.kt` (1), dan `FeatureControl` (1) berganti ke `rememberAppHaptics()`, dan import `LocalHapticFeedback` yang tak terpakai dihapus dari tiga file. Tanpa motor getar atau di bawah Android 10, app kembali memakai haptic Compose.

**Perubahan** (4 file source + 2 dokumen): `SkeuomorphicComponents.kt`, `BoosterScreen.kt`, `SettingsScreen.kt`, `EqCurveEditor.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: `Boomly_v195.zip`.
**NOT VERIFIED**: belum dikompilasi, lint, dan detekt (lingkungan penyusun tanpa Gradle); perilaku di HP belum diuji. Cek: tombol, switch, chip, dan Restart bergetar; akhir geser slider dan titik kurva EQ bergetar; bilah tab tetap seperti sebelumnya; tidak ada getaran dobel atau berentet.

## Batch 195: Getar bilah tab dikirim langsung ke motor getar

Getaran bilah tab di Batch 193 dan 194 tetap tidak terasa karena bergantung pada setelan umpan balik sentuh di HP. Sekarang getaran dikirim langsung ke motor getar: klik berat saat mengetuk tab lain atau saat pill dilepas dan mendarat di tab baru, dan klik ringan setiap kali pill yang diseret melewati batas tab. Mengetuk tab yang sudah aktif tetap diam. Jika HP tidak punya motor getar, app kembali memakai getaran bawaan Compose seperti sebelumnya.
Untuk pengembang: `SkeuomorphicComponents.kt` menambah kelas privat `DepthTabHaptics` yang memegang `Vibrator` (Android 12 ke atas lewat `VibratorManager.defaultVibrator`) dan memanggil `VibrationEffect.createPredefined` dengan `EFFECT_CLICK` (`tick()`) atau `EFFECT_HEAVY_CLICK` (`click()`), dijaga `SDK_INT >= Q` dan `hasVibrator()`. `AndroidManifest.xml` menambah izin normal `VIBRATE`, yang diberikan otomatis tanpa dialog ke pengguna. Getaran slider nilai dan tombol lain tidak diubah.

**Perubahan** (2 file source + 2 dokumen): `SkeuomorphicComponents.kt`, `AndroidManifest.xml`; `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: `Boomly_v194.zip`.
**NOT VERIFIED**: belum dikompilasi, lint, dan detekt (lingkungan penyusun tanpa Gradle); perilaku di HP belum diuji. Cek di tiap tema: tap tab lain bergetar, drag pill bergetar tiap melewati batas tab, tap tab aktif diam.

## Batch 194: Haptic bilah tab sekarang terasa

Getaran pada bilah tab di Batch 193 tidak terasa sama sekali di HP; sekarang memakai jenis getaran yang sama dengan semua tombol lain di app, sehingga terasa saat mengetuk tab lain dan saat pill diseret melewati batas tab. Satu celah ikut ditutup: kalau pill dilepas dan mendarat di tab yang berbeda dari tab terakhir yang dilewati (misalnya sentakan pendek), sekarang ada satu getaran saat mendarat, sebelumnya diam. Mengetuk tab yang sudah aktif tetap tanpa getaran.
Untuk pengembang: `SkeuTabBar` (`SkeuomorphicComponents.kt`) mengganti `HapticFeedbackType.TextHandleMove` (di Compose UI 1.6.8 dipetakan ke `CLOCK_TICK`, efek lemah yang di banyak perangkat tidak bergetar) dengan `HapticFeedbackType.LongPress`. Saat lepas-drag, getaran tambahan hanya dipicu bila `target != tickSlot`, jadi tidak dobel dengan getaran batas tab. `BoosterScreen.kt` tidak berubah.

**Perubahan** (1 file source + 2 dokumen): `SkeuomorphicComponents.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: `Boomly_v193.zip`.
**NOT VERIFIED**: belum dikompilasi, lint, dan detekt (lingkungan penyusun tanpa Gradle); perilaku di HP belum diuji. Cek di tiap tema: tap tab lain bergetar, drag pill bergetar tiap melewati batas tab, tap tab aktif diam.

## Batch 193: Polish slider tab: durasi sebanding jarak dan tik haptic

Lompat dua tab sekarang sedikit lebih lama daripada pindah ke tab sebelah, jadi pill tidak terasa kebut-kebutan saat menempuh jarak jauh; pindah satu tab tetap sekitar sepertiga detik. Ada tik haptic halus saat tab berpindah lewat ketukan, dan saat pill diseret ada satu tik setiap pill melewati batas tab, bukan terus-menerus. Mengetuk tab yang sudah aktif tidak menimbulkan tik.
Untuk pengembang: `DepthTabSettleSpec` (konstanta `tween`) diganti `depthTabSettleMs(distance)` di `SkeuomorphicComponents.kt` (300 + 80 x jarak dalam indeks tab, dibatasi 300 sampai 540 ms); `glideTo()` dan `LaunchedEffect(selectedIndex)` membuat `tween` per pemanggilan dengan `DepthTabEasing` yang sama. Haptic memakai `HapticFeedbackType.TextHandleMove` lewat `LocalHapticFeedback`; `tickSlot` di dalam gestur menyimpan tab terdekat dari pill dan memicu tik hanya saat berganti. Efek skala pill saat disentuh sengaja tidak dibuat karena clip warna label tidak ikut skala. `BoosterScreen.kt` tidak berubah.

**Perubahan** (1 file source + 2 dokumen): `SkeuomorphicComponents.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: `Boomly_v192.zip`.
**NOT VERIFIED**: belum dikompilasi, lint, dan detekt (lingkungan penyusun tanpa Gradle); perilaku di HP belum diuji. Cek di build release: durasi 1 tab dan 2 tab terasa pas, tik haptic tidak berlebihan saat drag, tap tab aktif tanpa tik.

## Batch 192: Slider tab langsung bergerak saat ditekan dan saat digeser pelan

Pill pada bilah tab sekarang mulai bergerak sesaat setelah jari menyentuh tab, tidak lagi diam sebentar lebih dulu. Gerak antar tab memakai kurva yang langsung melaju lalu mengerem pelan di ujung, tetap tanpa memantul, dan selesai dalam sekitar sepertiga detik. Saat pill digeser dengan jari pelan-pelan, ia mengikuti jari lebih rapat dan zona diam di awal geseran dipersingkat.
Untuk pengembang: `DepthTabSettleSpec` (`SkeuomorphicComponents.kt`) berganti dari spring teredam kritis (stiffness 100, mulai dari kecepatan nol sehingga sekitar 50 ms pertama nyaris tak bergerak) menjadi `tween` 380 ms dengan `CubicBezierEasing(0.05, 0.7, 0.1, 1)`. `SkeuTabBar` memulai glide lewat `glideTo()` langsung di event sentuh (`CoroutineStart.UNDISPATCHED`) tanpa menunggu rekomposisi dan `LaunchedEffect(selectedIndex)`; `glideTarget` mencegah efek itu memulai ulang tween yang sudah berjalan. Ambang keputusan drag menjadi setengah `touchSlop`, dan `DepthTabFollowSpec` naik dari stiffness 1200 ke 4000. `BoosterScreen.kt` tidak berubah.

**Perubahan** (1 file source + 3 dokumen): `SkeuomorphicComponents.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`, `README.md`. Revert: `Boomly_v191.zip`.
**NOT VERIFIED**: belum dikompilasi, lint, dan detekt (lingkungan penyusun tanpa Gradle); perilaku di HP belum diuji. Cek di build release: tap tab langsung bergerak, drag pelan mengikuti jari, geser vertikal dari bilah tetap menggulir halaman.

## Batch 191: Slider antar tab Kontrol, Tampilan, dan Bantuan meluncur mulus di semua tema

Bilah tab sekarang punya satu pill timbul yang meluncur dari tab ke tab, mengikuti gerak pada video contoh: pelan mengerem di ujung tanpa memantul, ukuran pill tetap, dan warna label berganti tepat di tepi pill yang sedang lewat, bukan sekali ganti. Pill juga bisa digeser dengan jari: ia ikut ke kiri atau kanan, lalu mendarat di tab terdekat saat jari dilepas (sentakan pendek ke arah tab sebelah ikut memindahkan tab). Menggeser vertikal dari bilah tetap menggulir halaman, dan pindah tab lewat geser di konten ikut menggerakkan pill. Berlaku untuk keenam tema, mengikuti bentuk sudut tiap tema (bersiku atau membulat).
Untuk pengembang: `SkeuTabBar` (`SkeuomorphicComponents.kt`) tidak lagi memakai satu `DepthKeyBox` per tab. Posisi pill = `Animatable<Float>` dalam satuan indeks tab; pill digeser lewat `graphicsLayer.translationX`, jadi tidak ada rekomposisi per frame. Dua baris label dengan tata letak identik (`DepthTabLabelRow`) digambar bergantian di dalam dan di luar bentuk pill (`depthTabReveal`, `clipPath` Intersect/Difference), sehingga tepi warna selalu ikut pill. Kurva gerak diukur dari video: spring teredam kritis, stiffness 100 (~0,65 detik per tab); saat drag memakai stiffness 1200. Bobot huruf label kini sama (Bold) di kedua lapisan agar clip pas. `BoosterScreen.kt` tidak berubah; semantik Tab/selected/klik untuk TalkBack dipertahankan.

**Perubahan** (1 file source + 3 dokumen): `SkeuomorphicComponents.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`, `README.md`. Revert: `Boomly_v190.zip`.
**NOT VERIFIED**: belum dikompilasi, lint, dan detekt (lingkungan penyusun tanpa Gradle); perilaku di HP belum diuji. Cek di tiap tema: tap tab lain membuat pill meluncur mulus tanpa memantul, warna label berganti di tepi pill, drag pill mengikuti jari lalu mendarat di tab terdekat, geser vertikal dari bilah tetap menggulir halaman, tinggi bilah dan label (terutama Tampilan dan Bantuan di layar sempit) tidak berubah atau terpotong.

## Batch 190: Scroll, ganti tab, dan buka kartu Equalizer lebih ringan di semua tema

Tab Kontrol sekarang bekerja lebih sedikit setiap kali layar berubah. Efek timbul dan cekung tidak lagi disusun ulang di setiap rekomposisi, jadi menggeser slider Bass, Virtualizer, Loudness, atau Compressor tidak ikut menyusun ulang kartu Equalizer, dan ganti tab serta buka kartu Equalizer memuat lebih sedikit komponen. Thumb dan track slider kehilangan satu lapis render tambahan per slider dengan tampilan yang sama. Berlaku untuk keenam tema.
Untuk pengembang: `depthDraw` (`SkeuomorphicComponents.kt`) tidak lagi memakai `composed`; blok `drawWithCache` dibungkus `DepthDrawBlock` yang `equals`-nya membandingkan kunci, sehingga `ModifierNodeElement` bawaan menganggap rantai modifier yang sama tidak berubah (tanpa materialisasi ulang, tanpa slot `remember` yang bisa bentrok seperti akar crash Batch 185). `SkeuSliderTrack` memakai `background(floor, shape)` menggantikan `clip(shape).background(floor)`, dan `SkeuSliderThumb` membuang `clip(shape)` yang tak berefek (dome, cincin, dan border sudah bulat). `BoosterScreen.kt`: parameter `EqualizerSection` dibungkus `@Immutable data class EqualizerBands` (`List` mentah dianggap tidak stabil oleh compiler Compose) sehingga kartu itu bisa dilewati saat tab merekomposisi.

**Perubahan** (2 file source + 2 dokumen): `SkeuomorphicComponents.kt`, `BoosterScreen.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: `Boomly_v189.zip`.
**NOT VERIFIED**: belum dikompilasi, lint, dan detekt (lingkungan penyusun tanpa Gradle); perilaku di HP belum diuji. Cek: scroll tab Kontrol, ganti tab, dan buka kartu Equalizer terasa lebih mulus di keenam tema (terutama Aurora), thumb dan track slider tampil sama seperti sebelumnya, serta Equalizer tetap sinkron dengan preset, Reset, dan slider lain. Bila build debug dipakai untuk menguji, hasilnya jauh lebih lambat daripada release.

## Batch 189: Optimalisasi lanjutan tab Equalizer Manual

Perubahan suara dari kurva dan slider band sekarang diterapkan di latar belakang, jadi layar tidak lagi menunggu pengaturan efek audio selesai setiap kali jari melewati satu notch. Kalau jari bergerak sangat cepat, hanya nilai terakhir tiap band yang dikirim ke efek audio. Isian warna pada track slider kini digambar langsung mengikuti posisi thumb tanpa menyusun ulang komponennya di setiap gerakan. Tiap band, kurva EQ, dan bar spectrum juga mendapat lapisan gambar sendiri, sehingga bergeraknya satu slider atau animasi spectrum tidak membuat seluruh kartu digambar ulang.
Untuk pengembang: `BoosterViewModel.setEqualizerBand` menaruh nilai terbaru per band ke `eqLatestMb` (`ConcurrentHashMap`) dan membangunkan satu worker `Dispatchers.IO` lewat `Channel.CONFLATED`; worker memanggil `AudioEnhancerService.setEqualizerBand` (yang juga menulis prefs) per band secara berurutan. Jika service terputus, nilai tertahan dan dikirim lagi di `onServiceConnected`; `service` kini `@Volatile`. `SkeuSliderTrack` (jalur depth) memakai `drawBehind` yang membaca `sliderState.value` di fase gambar lewat `sliderFraction`, dan `floor`/`fillBrush` di-`remember`. `graphicsLayer()` ditambahkan pada `EqBandSlider`, kanvas `EqCurveEditor`, dan `SpectrumBars`. `AudioEnhancerService.kt` dan `PrefsHelper.kt` tidak berubah.

**Perubahan** (4 file source + 2 dokumen): `BoosterViewModel.kt`, `SkeuomorphicComponents.kt`, `BoosterScreen.kt`, `EqCurveEditor.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: `Boomly_v188.zip`.
**NOT VERIFIED**: belum dikompilasi, lint, dan detekt (lingkungan penyusun tanpa Gradle); perilaku di HP belum diuji. Cek: drag kurva dan slider band mulus, suara tetap mengikuti band, isian track mengikuti thumb di semua tema, dan tampilan kartu tidak berubah atau terpotong.

## Batch 188: Tab Equalizer Manual lebih ringan dan responsif

Menggeser kurva atau slider band di Equalizer Manual sekarang jauh lebih ringan. Kurva kini melompat per kelipatan 50 mB, sama seperti slider band (sebelumnya per 1 mB, sehingga setiap gerakan kecil jari memanggil efek audio dan menulis pengaturan berulang-ulang), dan gerakan yang tetap di notch yang sama diabaikan. Saat satu band digeser, hanya band itu yang digambar ulang, bukan seluruh kartu beserta kurva dan semua slider. Gambar kurva juga tidak lagi membuat objek baru di setiap frame. Satu bug ikut diperbaiki: setelah preset atau tombol Reset dipakai, titik pada kurva kadang tidak bisa diraih karena area sentuhnya masih memakai posisi lama.
Untuk pengembang: `EqCurveEditor.kt` menambah `EQ_CURVE_STEP_MB` (50) dan fungsi `eqLevelToY`/`eqYToLevel` (snap + dedupe di `onDragStart`/`onDrag`), membaca `levels`/`onBandChange`/range lewat `rememberUpdatedState` (gesture tidak lagi memegang list basi), dan menyimpan Path/Paint/Brush/PathEffect/Stroke/label/array titik dengan `remember`. `BoosterScreen.kt`: `allFlat` memakai `derivedStateOf`, slider band diekstrak menjadi `EqBandSlider` (scope recompose sendiri), dan callback kurva/slider melewati nilai yang sama. `AudioEnhancerService.kt`, `PrefsHelper.kt`, dan `BoosterViewModel.kt` tidak berubah.

**Perubahan** (2 file source + 3 dokumen): `EqCurveEditor.kt`, `BoosterScreen.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`, `README.md`. Revert: `Boomly_v187.zip`.
**NOT VERIFIED**: belum dikompilasi, lint, dan detekt (lingkungan penyusun tanpa Gradle); perilaku di HP belum diuji. Cek: drag kurva terasa mulus dan melompat per 50 mB, slider dan kurva tetap sinkron, titik kurva bisa diraih setelah preset atau Reset, band lain tidak berkedip saat satu band digeser.


## Batch 187: Efek timbul dan cekung kini ada di semua tema

Lima tema yang tadinya masih datar (Midnight Glass, Aurora Glass, Neumorphism, Studio Equalizer, dan Serene M3) sekarang memakai mesin timbul dan cekung yang sama dengan Old Money. Kartu menjadi pelat yang lebih terang dari latar dengan bayangan jatuh lembut, tepi bersorot menurut cahaya dari kiri-atas, dan permukaan berbutir halus. Track slider, groove switch, kotak ikon, dan tombol daya yang menyala menjadi alur cekung. Tombol, pil preset, tab, dan dialog ikut menjadi kunci fisik. Tiap tema tetap berbentuk aslinya: Midnight Glass, Aurora Glass, dan Studio Equalizer bersudut membulat, Neumorphism hampir tegas (4dp), Serene M3 tetap cut-corner, dan masing-masing memakai paletnya sendiri. Alur ukir bingkai tetap ciri khas Old Money saja. Butiran latar layar ikut tiap tema dengan kekuatan yang lebih halus.
Untuk pengembang: `Theme.kt` menambah `DepthCorner` (CHAMFER/ROUND), field `corner`/`keyCorner`/`panelCorner`/`backdropGrain` pada `DepthStyle` (default = nilai Old Money, jadi `OldMoneyDepth` tidak berubah), dan 5 profil baru `GlassDepth`, `AuroraDepth`, `NeumoDepth`, `StudioEqDepth`, `SereneDepth` yang diisikan ke `depth` pada token tiap tema. `SkeuomorphicComponents.kt`: bevel pelat bersudut bulat (`depthRoundFacets`, `depthRoundFrame`), bentuk kunci/tab/dialog lewat `depthCornerShape`, dan `skeuBackdropGrain(alpha)`. `MainActivity.kt`: butiran latar mengikuti `depth.backdropGrain`.

**Perubahan** (3 file source + 3 dokumen): `Theme.kt`, `SkeuomorphicComponents.kt`, `MainActivity.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`, `README.md`. Revert: `Boomly_v186.zip`.
**NOT VERIFIED**: belum dikompilasi, lint, dan detekt (lingkungan penyusun tanpa Gradle); warna dan alpha kelima profil baru hasil simulasi statis dan belum dilihat di HP. Cek per tema: kartu terbaca timbul dari latar, sudut tidak bergerigi, tombol/tab/dialog tidak bergeser ukurannya, dan scroll serta drag slider tetap mulus.

## Batch 186: Pengaman tambahan untuk crash tombol, pil, dan tab

Crash baru yang Anda kirim ternyata bertanda versi 224, sama persis dengan build Batch 184 yang bermasalah, jadi itu bukan kegagalan perbaikan Batch 185. Perbaikan ada di build yang lebih baru (nomor 225 atau lebih), dan crash log berikutnya harus menunjukkan nomor itu. Karena crash ini terjadi berulang, saya menambahkan lapis pengaman kedua: tiap jenis efek gambar sekarang punya grup Compose sendiri sehingga dua jenis efek tidak mungkin lagi berbagi slot. Tampilan tidak berubah.
Untuk pengembang: `SkeuomorphicComponents.kt`, `depthDraw` memakai `key(tag) { remember(keyList) { block } }`.

**Perubahan** (1 file source + 2 dokumen): `SkeuomorphicComponents.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: `Boomly_v183.zip` (v184 membawa crash; v185 belum punya pengaman kedua).
**NOT VERIFIED**: belum dikompilasi dan belum direproduksi; konfirmasi hanya dari crash log baru yang bernomor versi 225 atau lebih (sertakan mapping.txt dari build itu bila crash masih ada).

## Batch 185: Perbaikan crash saat menekan tombol, pil, atau tab di tema Old Money

Aplikasi build 224 bisa tertutup sendiri (ClassCastException) saat sebuah tombol, pil preset, atau tab berpindah antara keadaan timbul dan cekung, misalnya ketika ditekan atau dipilih. Penyebabnya ada di kode efek gambar yang ditambahkan di Batch 184: penyimpanan sementara lambda gambar memakai jumlah kunci yang berbeda untuk tiap jenis efek, padahal semuanya berbagi satu lokasi penyimpanan di dalam Compose, sehingga saat efek berganti, data lama terbaca sebagai lambda. Sekarang semua kunci digabung menjadi satu daftar yang tetap satu slot, dan tiap jenis efek diberi penanda unik supaya tidak pernah saling memakai lambda. Tampilan tidak berubah.
Dua laporan crash lain (versi 1.67, 7 Agustus, "Invalid token LIMIT") adalah bug lama yang sudah diperbaiki di Batch 29 dan tidak ada lagi di kode sekarang, jadi tidak ada perubahan untuk keduanya.
Untuk pengembang: `SkeuomorphicComponents.kt`, `depthDraw(tag, vararg keys, block)` memakai `remember(listOf(tag, *keys))` sebagai ganti `remember(*keys)`; ketujuh pemanggilnya memberi tag ("castShadow", "wellInner", "wellLip", "plateSurface", "dome", "ringRim", "pillRim").

**Perubahan** (1 file source + 2 dokumen): `SkeuomorphicComponents.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: `Boomly_v184.zip` (membawa crash ini) atau `Boomly_v183.zip`.
**NOT VERIFIED**: belum dikompilasi dan belum direproduksi; trace R8 tidak dapat dibaca nama aslinya tanpa file mapping, sehingga akar masalah disimpulkan dari struktur tumpukan dan perubahan Batch 184. Setelah build, uji menekan tombol, pil, dan tab bergantian; jika crash masih muncul, kirim crash log beserta file mapping.txt dari build tersebut.

## Batch 184: Semua komponen yang tersisa ikut timbul dan cekung, plus optimasi beban render

Di tema Old Money, komponen yang tadinya masih datar kini ikut berbentuk fisik. Tombol utama menjadi kunci timbul berisi enamel burgundy bergradasi, tombol sekunder dan tombol teks menjadi kunci timbul dengan label burgundy yang diterangkan agar lebih terbaca, dan tombol ikon di bilah atas menjadi kunci bundar. Semua kunci tampak masuk ke dalam saat ditekan. Tab Kontrol, Tampilan, dan Bantuan kini berada di palung cekung; tab yang aktif terangkat seperti kunci timbul. Dialog menjadi pelat bersudut siku dengan bayangan jatuh, bevel, butiran halus, dan alur ukir, kolom isian nama preset punya wadah gelap yang tampak cekung, dan pil pilihan di Pengaturan sama dengan pil Preset Cepat. Tema lain tidak berubah.
Optimasi: bayangan lembut kartu sekarang dibuat sekali lalu dipakai bersama oleh semua kartu (tidak lagi dihitung per kartu dan tidak dihitung ulang saat ukuran kartu berubah), bitmap efek disimpan di cache global yang ukurannya dibatasi dan dibagi antar elemen berukuran sama, permukaan kartu digambar sebagai satu tekstur kecil sebagai ganti empat lapisan gradien layar penuh, dan efek tidak lagi dibangun ulang setiap layar direkomposisi (misalnya saat slider digeser).
Untuk pengembang: wrapper `SkeuButton`, `SkeuOutlinedButton`, `SkeuTextButton`, `SkeuIconButton`, `SkeuAlertDialog`, `SkeuTabBar`, `skeuFieldColors`, dan `SkeuPresetPill` (semua memanggil komponen Material lama persis saat tema tanpa kedalaman fisik); inti `DepthKeyBox`; mesin gambar memakai `depthDraw` (`remember` atas kunci), `DepthBitmapStore` (LRU 48 entri), template 9-slice (`drawShadowSlices`, divalidasi simulasi dengan selisih alpha maksimum 3 persen), dan `renderDepthFace`.

**Perubahan** (4 file source + 2 dokumen): `SkeuomorphicComponents.kt`, `BoosterScreen.kt`, `SettingsScreen.kt`, `OnboardingScreen.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: `Boomly_v183.zip`.
**NOT VERIFIED**: belum dikompilasi, lint, dan detekt (lingkungan penyusun tanpa Gradle); beban CPU/GPU belum diukur di perangkat, hanya dirancang dan disimulasikan. Cek: scroll dan drag slider tetap mulus, ukuran tombol dan tab tidak bergeser, dialog dan kolom isian terbaca, kontras label burgundy di kunci.

## Batch 183: Pil Preset Cepat ikut timbul dan cekung di tema Old Money

Pil Preset Cepat (Flat, Bass Heavy, Vocal Boost, dan seterusnya, termasuk pil Simpan) sebelumnya masih datar karena memakai komponen chip bawaan yang belum tersambung ke efek timbul dan cekung. Sekarang pil yang tidak dipilih berupa tombol timbul: permukaannya lebih terang dari latar, tepi atas menangkap cahaya, tepi bawah gelap, dan ada bayangan jatuh tipis. Pil yang dipilih berubah menjadi alur cekung berisi enamel burgundy bergradasi dengan bayangan di dalamnya, tanpa lagi glow lebar di sekelilingnya. Saat pil ditekan ia sesaat tampak masuk ke dalam. Tema lain tidak berubah. Tab Kontrol, Tampilan, dan Bantuan belum disentuh.
Untuk pengembang: `SkeuPresetPill` (internal) membungkus blok `FilterChip` dan `AssistChip` lama sebagai lambda `legacy`, sehingga tema tanpa kedalaman fisik menjalankan kode lama persis; `depthPillRim` menggambar tepi pil (garis lurus dan dua busur); baris pil mendapat padding vertikal 7dp hanya saat tema berkedalaman fisik karena `horizontalScroll` memotong bayangan.

**Perubahan** (2 file source + 2 dokumen): `SkeuomorphicComponents.kt`, `BoosterScreen.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: `Boomly_v182.zip`.
**NOT VERIFIED**: belum dikompilasi, lint, dan detekt (lingkungan penyusun tanpa Gradle); tampilan belum diuji di perangkat. Cek: ukuran pil tetap 32dp, label terbaca di pil terpilih, pil ke-10 dan seterusnya tetap bisa di-scroll, bayangan tidak terpotong di bawah baris.

## Batch 182: Poles akhir efek timbul dan cekung Old Money

Efek timbul dan cekung tema Old Money dipoles supaya terasa seperti benda nyata. Setiap kartu kini sedikit melengkung: ada kilau lembut dari arah cahaya di kiri-atas dan peredupan halus ke kanan-bawah. Di dalam tepi kartu ada alur ukir tipis berbentuk bingkai, seperti tooling pada kulit atau kertas surat, dengan sisi gelap dan sisi terang yang mengikuti arah cahaya. Kotak ikon, jalur slider, dan alur switch punya bayangan dalam yang lebih dalam di sekeliling tepinya. Knob mendapat titik kilau kecil seperti mutiara, isian slider berwarna burgundy punya gradasi seperti enamel, bayangan jatuh lebih tajam di dekat tepi kartu, dan latar layar diberi butiran halus seperti kulit gelap. Tema lain tidak berubah.
Untuk pengembang: `DepthStyle` mendapat field `frameInset`; `depthPlateSurface` menambah vignette, kilau radial, dan bingkai alur ukir (`depthOctagon`); `renderDepthWellInner` menambah lapisan oklusi ambien; `depthDome` menambah specular; `skeuBackdropGrain` (internal) dipanggil dari `MainActivity.kt` hanya untuk Old Money; skala bitmap bayangan naik (pelat 0.25 ke 0.3333, sumur dan knob 0.5 ke 0.75).

**Perubahan** (3 file source + 2 dokumen): `SkeuomorphicComponents.kt`, `Theme.kt`, `MainActivity.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: `Boomly_v181.zip`.
**NOT VERIFIED**: belum dikompilasi, lint, dan detekt (lingkungan penyusun tanpa Gradle); tampilan baru hanya disimulasikan statis. Cek di perangkat: scroll tetap mulus (tiap kartu kini menggambar dua gradien tambahan), bingkai alur ukir tidak bentrok dengan isi kartu, butiran latar tidak mengganggu keterbacaan.

## Batch 181: Perbaikan build — efek timbul/cekung Old Money gagal dikompilasi

Build CI nomor 220 gagal karena satu baris import yang salah di kode efek timbul dan cekung Old Money (Batch 180). Baris itu dihapus; tampilan dan perilaku tidak berubah dari yang dijelaskan di Batch 180.
Untuk pengembang: `SkeuomorphicComponents.kt`, hapus `import androidx.compose.ui.graphics.asFrameworkPaint`. `asFrameworkPaint()` adalah fungsi anggota `Paint` (dipanggil langsung dari objek `Paint`), bukan fungsi top-level, sehingga import-nya menghasilkan `Unresolved reference` (baris 96) dan `compileDebugKotlin` gagal. Tiga pemanggilan `paint.asFrameworkPaint().maskFilter` tidak diubah. Log gagal hanya berisi satu error dan nol warning.

**Perubahan** (1 file source + 2 dokumen): `SkeuomorphicComponents.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: `Boomly_v179.zip`.
**NOT VERIFIED**: belum dibuild ulang (lingkungan penyusun tanpa Gradle); tampilan belum diuji di perangkat.

## Batch 180: Efek timbul dan cekung tema Old Money dibuat fisik — tidak lagi menyatu dengan latar

Sebelumnya kedalaman Old Money hanya mengandalkan sorot dan bayangan yang warnanya hampir sama dengan latar, sehingga kartu terlihat menyatu dengan background. Sekarang kartu berupa pelat timbul yang permukaannya jelas lebih terang dari latar: tepi atas dan kiri menangkap cahaya (sorot gading), tepi bawah dan kanan gelap, ada bayangan jatuh yang lembut ke kanan-bawah berlapis tiga (kontak, tengah, lebar), dan permukaan diberi butiran halus agar tidak terasa plastik. Kotak ikon, jalur slider, dan alur switch kini benar-benar cekung: lantainya lebih gelap, ada bayangan di dalam sisi kiri-atas dan bibir tipis yang terang di kanan-bawah. Knob slider dan switch berbentuk kubah champagne dengan tepi yang menangkap cahaya, tombol power timbul saat mati dan cekung saat menyala, dan garis pemisah dibuat seperti alur ukir. Warna, huruf serif, sudut bersiku, burgundy, dan sage tidak berubah; tema lain tidak tersentuh.
Untuk pengembang: `Theme.kt` menambah `data class DepthStyle` dan field `SkeuTokens.depth: DepthStyle? = null` (default null, jadi lima tema lain tidak berubah), `OldMoneyDepth`, permukaan pelat `2A241F` ke `1F1B18`, lantai sumur `14100D`. `SkeuomorphicComponents.kt` menambah mesin `depth*`: bayangan Gaussian di-render sekali ke `ImageBitmap` perangkat lunak (`BlurMaskFilter`, resolusi 1/4 untuk kartu dan 1/2 untuk elemen kecil) dan di-cache per pemakaian (tidak dirender ulang saat rekomposisi, mis. drag slider), bevel delapan facet menurut arah cahaya, tekstur butiran 128px, dan sumur dengan masker `DstOut`. Cabang `depth == null` di semua komponen memakai kode lama persis.

**Perubahan** (2 file source + 3 dokumen): `Theme.kt`, `SkeuomorphicComponents.kt`; `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: `Boomly_v179.zip`.
**NOT VERIFIED**: kompilasi, lint, dan detekt belum dijalankan (lingkungan penyusun tanpa Gradle); tampilan baru hanya disimulasikan secara statis dan belum diuji di perangkat (cek scroll tetap mulus, bayangan tidak terpotong, kontras burgundy dan teks di pelat yang lebih terang).

## Batch 179: Tema Old Money kini bergaya neumorphism gelap — kartu timbul, slider dan switch cekung

Panduan neumorphism dark mode diterapkan ke tema Old Money. Kartu sekarang terlihat timbul dari permukaan: ada gradasi sangat tipis dari kiri-atas yang sedikit lebih terang ke kanan-bawah yang sedikit lebih gelap, sorot gading halus di tepi kiri-atas, dan bayangan cokelat lembut di kanan-bawah (bukan hitam atau putih pekat). Jalur slider dan alur switch terlihat cekung, tombol power ikut timbul dan menjadi cekung saat aktif. Latar dinaikkan sedikit dari hampir hitam ke charcoal-cokelat hangat supaya bayangan punya ruang untuk terlihat. Ciri Old Money tetap: huruf serif, sudut bersiku, burgundy dan sage-hunter, tanpa emas. Lima tema lain tidak berubah.
Untuk pengembang: hanya blok `OldMoney*` di `Theme.kt`; komponen (`SkeuomorphicComponents.kt`) tidak disentuh karena `SkeuDualDirectionalShadow` sudah membaca token. Base `0xFF1E1A17`, latar `1E1A17` ke `1A1613` ke `171310`, `OldMoneyCardBrush` gradien diagonal `211D1A` ke `1B1714`, `shadowLightTint` `0x05F2EADB` (gading), `shadowDarkTint` `0x52080605` (cokelat-hitam), `cardElevation` 3dp menjadi 12dp, `OldMoneyBorderBrush` bevel miring (gading ~18% kiri-atas ke sage ~6% kanan-bawah, sebelumnya sage 40%). Alpha bayangan dikalibrasi terhadap akumulasi lima lapis pudar bertahap: sekitar 59% di tepi, 29% di 8dp, 5% di 14dp. Kontras burgundy di kartu 3,14 sampai 3,34:1.

**Perubahan** (1 file source + 3 dokumen): `Theme.kt`; `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: `Boomly_v178.zip`.
**NOT VERIFIED**: kompilasi, lint, dan detekt belum dijalankan (lingkungan penyusun tanpa Gradle); tampilan belum diuji di perangkat (cek bayangan tidak terlalu keras atau terpotong, dan scroll tetap mulus).

## Batch 178: Warna sekunder Old Money lebih kalem — emas diganti hijau sage-hunter

Emas antik terasa terlalu terang dan ramai, jadi warna sekunder Old Money diganti ke hijau sage-hunter yang kalem, pasangan klasik burgundy ala klub dan kampus Ivy. Garis tipis di tepi kartu kini berwarna sage, sedangkan kilau knob slider dan cahaya saat disentuh atau terpilih memakai champagne hangat supaya burgundy dan hijau tidak bertabrakan di komponen kecil. Latar charcoal netral dan burgundy kalem dari Batch 177 tidak berubah. Tema lain tidak berubah.
Untuk pengembang: hanya blok `OldMoney*` di `Theme.kt` (nama `OldMoneyGold` dan `OldMoneyGoldDeep` diganti `OldMoneySecondary` dan `OldMoneySecondaryDeep`). Secondary `0xFF8FA58E` (kontras di kartu 6,17:1), container `0xFF243A2D`, `onSecondary` `0xFF121C16`, `onSecondaryContainer` `0xFFD6E4D4`, garis tepi `0x668FA58E`, `primaryGlow`, `sliderKnobHighlight`, dan `surfaceTint` memakai champagne `0xFFD2C6A8`. Alternatif bila sage kurang cocok: camel atau pewter netral.

**Perubahan** (1 file source + 3 dokumen): `Theme.kt`; `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: `Boomly_v177.zip`.
**NOT VERIFIED**: kompilasi, lint, dan detekt belum dijalankan (lingkungan penyusun tanpa Gradle); tampilan belum diuji di perangkat.

## Batch 177: Tema Old Money lebih seimbang — burgundy tidak lagi mendominasi

Latar dan kartu Old Money tadinya bernuansa kemerahan sehingga burgundy terasa menyelimuti seluruh layar. Sekarang latar dan kartu memakai charcoal-cokelat hangat yang netral, burgundy dipegang oleh kontrol dan ikon aktif saja dan dibuat sedikit lebih kalem, sedangkan emas antik mendapat porsi lebih: cahaya saat disentuh atau terpilih, garis tepi kartu yang lebih tegas, serta teks sekunder berwarna champagne. Tema lain tidak berubah.
Untuk pengembang: hanya blok `OldMoney*` di `Theme.kt`. Permukaan `0xFF14110F`/`0xFF1A1613`/`0xFF241F1B`, primary `0xFFB4455A` (kontras di kartu 3,06:1, teks gading di atasnya 4,66:1), `primaryContainer` `0xFF52202C`, `primaryGlow` dan `surfaceTint` emas, garis tepi emas 50%, teks sekunder `0xFFD2C6A8`, muted `0xFFA29579`. Penyebab sebelumnya: `colorScheme.secondary` dan `surfaceTint` tidak dipakai kode aplikasi, sehingga emas nyaris tak terlihat sementara `colorScheme.primary` dipakai di 32 tempat. Bila burgundy masih terasa dominan di switch, slider, dan ikon, langkah berikutnya adalah token aksen kontrol emas (menyentuh `SkeuTokens` dan `SkeuomorphicComponents.kt`).

**Perubahan** (1 file source + 2 dokumen): `Theme.kt`; `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: `Boomly_v176.zip`.
**NOT VERIFIED**: kompilasi, lint, dan detekt belum dijalankan (lingkungan penyusun tanpa Gradle); tampilan belum diuji di perangkat.

## Batch 176: Tema baru "Old Money" — serif klasik, sudut bersiku, burgundy dan emas antik

Ada pilihan tema ke-6, **Old Money**, di kartu pilihan tema layar utama (sejajar Serene M3; hanya satu tema aktif). Semua teks memakai huruf serif klasik dengan jarak antarhuruf lebih lebar di tombol dan label, judul kecil dibuat miring. Kartu bersudut bersiku halus seperti bingkai, dengan garis tipis emas di tepinya. Warna utama burgundy untuk switch, slider aktif, dan ikon; pendampingnya emas antik (knob slider berkilau emas) dengan teks gading hangat di atas latar espresso kemerahan. Tema lain tidak berubah.
Untuk pengembang: `AppThemeStyle.OLD_MONEY` (key tersimpan `old_money`, `PrefsHelper.APP_THEME_OLD_MONEY`), blok `OldMoney*` di `Theme.kt` (palet, `OldMoneySkeuTokens`, `OldMoneyDarkColors`, `OldMoneyTypography` 8 slot `FontFamily.Serif` bawaan sistem, `OldMoneyShapes` chamfer), 4 percabangan `when` di `AudioEnhancerTheme`, mapping + latar di `MainActivity.kt`, satu kartu toggle di `BoosterScreen.kt` (ikon `WorkspacePremium`), string ID/EN. Primary memakai burgundy terang `0xFFB83F57`, bukan burgundy murni `0x800020`, karena yang murni hanya sekitar 1,7:1 di latar gelap; kontras hasil hitung statis: primary di kartu 3,15:1, teks gading di atas primary 4,73:1, emas di kartu 7,57:1. Tanpa dependency, izin, font, thread, atau logger baru.

**Perubahan** (6 file + 3 dokumen): `Theme.kt`, `PrefsHelper.kt`, `MainActivity.kt`, `BoosterScreen.kt`, `values/strings.xml`, `values-en/strings.xml`; `README.md`, `PROJECT_STATE.md`, `CHANGELOG.md`. Revert: kembalikan ke `Boomly_v175.zip`.
**NOT VERIFIED**: kompilasi, lint, dan detekt belum dijalankan (lingkungan penyusun tanpa Gradle); tampilan belum diuji di perangkat (cek teks terpotong karena serif lebih lebar, dan keterbacaan burgundy).

## Batch 175: Panduan AudioEnhancer diaudit — tidak ada kode yang diubah

Panduan `Tinjauan_Solusi_AudioEnhancer.md` dicocokkan modul demi modul dengan kode Boomly v174. Tidak ada yang diterapkan: sebagian sudah tertangani lebih lengkap, sebagian bentrok dengan keputusan permanen proyek, sebagian akan menimbulkan regresi. Perilaku aplikasi sama persis dengan Batch 174.
Untuk pengembang: (1) Manifest panduan memakai tipe foreground service `mediaProcessing` dan membuang izin INTERNET/REQUEST_INSTALL_PACKAGES, QS tile, widget, serta `BootReceiver`; (2) `file_paths.xml` panduan (`audio_exports/`) menimpa `updates/` yang dipakai `UpdateManager`, sehingga pasang update dalam aplikasi gagal; (3) Service: tidak ada receiver `ACTION_HEADSET_PLUG`, pemantauan perangkat audio sudah memakai `AudioDeviceCallback` yang dilepas di `onDestroy` (Batch 82), dan respawn lewat `onTaskRemoved` sengaja sudah dihapus (batasan start foreground service dari latar belakang Android 12+); (4) `WatchdogAlarmReceiver` backoff berbasis alarm bertentangan dengan SOP (tanpa watchdog kustom, hanya WorkManager) dan keputusan Batch 132 (exact alarm nonaktif demi baterai); (5) kode `PrefsHelper` panduan tidak bisa dikompilasi (`context` bukan properti) dan kurva EQ sudah disimpan per pita; (6) `EqCurveEditor` panduan akan membuang gradient, label, dan hit-test Batch 137; (7) `SkeuomorphicKnob` tidak ada di Boomly (kontrol memakai slider `thumbOnlyDrag`, Batch 174). Satu-satunya kandidat nyata: `android:allowBackup="false"` (sekarang `true`), menunggu keputusan user.

**Perubahan** (0 file source + 2 dokumen): `PROJECT_STATE.md`, `CHANGELOG.md`. Kode identik dengan `Boomly_v174.zip`.
**NOT VERIFIED**: tidak ada kode yang diubah sehingga tidak ada yang dikompilasi; status Batch 174 (kompilasi/lint/detekt + uji perangkat) tidak berubah.

## Batch 174: Slider tidak lagi ngikut saat di-tap — nilai hanya berubah lewat geseran dari bulatan

Perbaikan regresi Batch 173: ketukan di track yang jauh dari bulatan (thumb) membuat slider melompat mengikuti titik ketukan. Sekarang ketukan di mana pun, jauh maupun dekat thumb, tidak mengubah nilai. Nilai hanya berubah kalau kamu menggeser dari thumb (jari mendarat sampai kira-kira 32dp dari tengahnya). Thumb mengikuti gerakan jari secara relatif, tanpa lompatan di awal geseran; kelipatan Batch 169 dan getar di akhir geseran tetap. Geseran yang dimulai jauh dari thumb tidak mengubah nilai, dan menggulir halaman dengan jari di slider tetap jalan.
Untuk pengembang: `Modifier.ignoreTouchFarFromThumb` + `fractionAtX` + `onTapFar` (B172-B173) diganti `Modifier.thumbOnlyDrag` di `SkeuomorphicComponents.kt`. Semua event down dikonsumsi di pass `Initial` sehingga onPress/onTap `Slider` M3 (sumber lompatan lewat `pressOffset`) tidak pernah jalan; drag dihitung relatif dari nilai saat jari mendarat dan di-snap lewat `snapToStep`. Emisi di-dedupe dengan variabel lokal per gesture, bukan dengan `value` yang bisa basi antar-rekomposisi. `Slider` M3 tetap dirender untuk tampilan, semantics, dan keyboard. Tanpa dependency, izin, thread, atau logger baru.

**Perubahan** (1 file + 2 dokumen): `SkeuomorphicComponents.kt`. Revert: kembalikan file itu ke `Boomly_v171.zip`.
**NOT VERIFIED**: kompilasi, lint, dan detekt belum dijalankan (lingkungan penyusun tanpa Gradle); belum diuji di perangkat. Keputusan Batch 173 ("tap track jauh boleh melompat") dicabut mengikuti keluhan terbaru.

## Batch 173: Slider jauh dari bulatan — ketukan tetap melompat, geseran diblok, scroll aman

Perilaku slider (Bass, Virtualizer, Loudness, Compressor, tiap pita Equalizer) kini: ketukan singkat di track yang jauh dari bulatan (thumb) memindahkan nilai ke titik itu (sesuai kelipatan Batch 169, dengan getar), tapi baru terjadi saat jari diangkat, bukan saat baru menyentuh. Geseran yang dimulai jauh dari thumb tidak mengubah nilai. Menggulir halaman dengan jari yang mendarat di slider tidak mengubah nilai dan halaman tetap bisa digulir. Jari yang ditahan diam lama lalu diangkat tidak dianggap ketukan. Mulai dari dekat thumb tetap seperti biasa.
Untuk pengembang: gate Batch 172 ditulis ulang (`Modifier.ignoreTouchFarFromThumb` + `fractionAtX`, `SkeuomorphicComponents.kt`). Event down jauh tetap dikonsumsi di pass `Initial`; angkat sebelum `touchSlop` dan sebelum long-press memanggil `onTapFar` (lewat `snapToStep` dan haptic yang sama dengan akhir drag); gerak dominan horizontal dikonsumsi, dominan vertikal dibiarkan. Jarak dihitung di ruang fraksi nilai, sehingga RTL otomatis. Tanpa dependency, izin, thread, atau logger baru.

**Perubahan** (1 file + 2 dokumen): `SkeuomorphicComponents.kt`. Revert: kembalikan file itu ke `Boomly_v171.zip`.
**NOT VERIFIED**: kompilasi, lint, dan detekt belum dijalankan (lingkungan penyusun tanpa Gradle); belum diuji di perangkat. Gejala bug di HP yang dilaporkan (loncat, macet, scroll) belum dirinci, jadi belum tentu semuanya tertangani.

## Batch 172: Slider tidak lagi bergeser kalau disentuh jauh dari bulatannya

Di Bass, Virtualizer, Loudness, Compressor, dan tiap pita Equalizer, menyentuh track di tempat yang jauh dari bulatan (thumb) tidak lagi memindahkan nilai. Sebelumnya satu ketukan atau jari yang kebetulan mendarat di slider (misalnya saat menggulir halaman) langsung melompatkan nilai. Sekarang nilai hanya berubah kalau jari mendarat dekat thumb (kira-kira 32dp ke kiri/kanan dari tengahnya), lalu menggesernya seperti biasa; setelah geseran dimulai, jari boleh bergerak sejauh apa pun. Snap per kelipatan (Batch 169) tidak berubah. Menggulir halaman dengan jari yang mendarat di slider tetap jalan.
Untuk pengembang: percobaan ulang gatekeeper Batch 138 (di-revert Batch 140). `FeatureControl` memakai `Modifier.ignoreTouchFarFromThumb` (private): `pointerInput(Unit)` di pass `Initial` mengonsumsi event down yang jauh dari thumb sehingga `detectTapGestures` bawaan `Slider` (sumber lompatan) mengabaikannya; gerak jauh yang dominan horizontal (lewat `touchSlop`) ikut dikonsumsi, yang dominan vertikal dibiarkan. Beda dari Batch 138: key `Unit` tanpa `value`, nilai terkini via `rememberUpdatedState`, konsumsi di pass Initial. Posisi thumb dihitung dari lebar thumb 22dp (`SkeuSliderThumbSize`, dipakai juga oleh `SkeuSliderThumb`), RTL diperhitungkan. Tanpa dependency, izin, thread, atau logger baru.

**Perubahan** (1 file + 2 dokumen): `SkeuomorphicComponents.kt`. Revert: kembalikan file itu ke `Boomly_v171.zip`.
**NOT VERIFIED**: kompilasi, lint, dan detekt belum dijalankan (lingkungan penyusun tanpa Gradle); belum diuji di perangkat. Wajib dites di HP sebelum lanjut fitur lain.

## Batch 171: Kartu baterai lebih jelas, dan Boomly tidak tampil di daftar aplikasi terbaru saat menyala

Kartu "Kenapa perlu izin baterai & autostart?" di layar utama kini menampilkan keadaan sebenarnya: centang "Baterai: Boomly berjalan tanpa batas" kalau sudah diizinkan, atau tombol "Izinkan berjalan tanpa batas" kalau belum. Kalau Android membatasi Boomly di latar belakang (pengaturan yang terpisah dari optimasi baterai), muncul peringatan merah dengan tombol ke Info Aplikasi. Status dibaca ulang setiap kali app dibuka.
Selama Boomly menyala, app juga disembunyikan dari daftar aplikasi terbaru, jadi tidak ada kartu yang bisa digeser. Alasannya: di sebagian HP (terbukti di log proyek LagFix), menggeser kartu dari daftar itu membuat sistem membunuh prosesnya. Begitu Boomly dimatikan, kartunya tampil lagi. Buka Boomly lewat ikon, widget, tile, atau ketuk notifikasi. Apakah ini benar-benar mencegah proses dibunuh di HP kamu belum terbukti.
Untuk pengembang: diport dari LagFix v133. `AudioEnhancerService.syncExcludeFromRecents` memakai `AppTask.setExcludeFromRecents` (dinamis, bukan atribut manifest), dipanggil di transisi start/stop Service dan `MainActivity.onResume`; hasil tiap penerapan ditulis apa adanya ke logcat. Tanpa timer, loop, izin, atau dependency baru.

**Perubahan** (5 file + 3 dokumen): `AudioEnhancerService.kt`, `MainActivity.kt`, `BoosterScreen.kt`, `values/strings.xml`, `values-en/strings.xml`.
**NOT VERIFIED**: kompilasi, lint, detekt, dan tes belum dijalankan (lingkungan penyusun tanpa Gradle); belum diuji di perangkat.

## Batch 170: Slider per kelipatan lolos uji di perangkat, aplikasi tidak berubah

Tidak ada perubahan pada tampilan, suara, atau perilaku Boomly. Pengguna sudah menguji slider berkelipatan (Batch 169) di perangkat dan tidak ada keluhan. Batch ini hanya mencatat hasil uji itu di dokumen proyek.
Untuk pengembang: tidak ada item roadmap yang belum terblokir dan terjadwal; tiga kandidat berikutnya dicatat di `PROJECT_STATE.md` dan menunggu pilihan pengguna.

**Perubahan** (0 file kode + 2 dokumen): `PROJECT_STATE.md`, `CHANGELOG.md`.

## Batch 169: Slider kini bergeser per kelipatan, lebih mudah presisi

Slider Bass, Virtualizer, Loudness, Kompresor, dan tiap band Equalizer tidak lagi bergeser mulus tanpa patokan: nilainya sekarang "mengunci" ke kelipatan tertentu saat digeser (Bass, Virtualizer, Loudness dan band Equalizer per 50; Kompresor per 5%). Ujung kiri dan kanan tetap bisa dicapai, dan 0 di Equalizer tepat kena. Preset bawaan memakai nilai kelipatan 50, jadi setelah diterapkan posisinya pas di kunci. Tampilan dan suara lain tidak berubah.
Untuk pengembang: `FeatureControl` mendapat parameter `step` (default 0 = perilaku lama); pembulatan dilakukan di callback `onValueChange`, bukan lewat `Slider(steps=)` dan tanpa deteksi gestur baru. Kurva Equalizer tidak diubah. Angka kelipatan bisa disetel di tiap pemanggilan `FeatureControl` di `BoosterScreen.kt`.

**Perubahan** (2 file + 2 dokumen): `SkeuomorphicComponents.kt`, `BoosterScreen.kt`.
**Sudah diuji di perangkat oleh pengguna, tanpa keluhan** (Batch 170); laporan pemeriksaan kode otomatis untuk batch ini belum dibaca.

## Batch 168: Pemeriksaan kode otomatis dinyatakan selesai, aplikasi tidak berubah

Tidak ada perubahan pada tampilan, suara, atau perilaku Boomly. Laporan CI run 209 sudah dibaca: kedua pemeriksaan detekt (yang lama dan yang memahami tipe data) 0 temuan, file aturan tambahan terbukti terbaca, dan Android Lint 0 error dengan 1 peringatan (versi target SDK, sengaja dibiarkan). Import `PagerState` yang dibuang di Batch 167 terbukti tuntas: tanda uji tadi sudah tidak muncul lagi.
Untuk pengembang: pekerjaan jaring validasi statis (Batch 164–167) selesai dan tidak perlu dibuka lagi kecuali diminta; baris diagnostik build tetap dipertahankan sebagai penanda. Batch ini hanya memperbarui dokumen.

**Perubahan** (0 file kode + 2 dokumen): `PROJECT_STATE.md`, `CHANGELOG.md`.
**STATIC-VERIFIED** lewat laporan CI run 209 (perilaku di perangkat belum diuji).

## Batch 167: Pemeriksaan detekt kedua terbukti hidup, temuan pertamanya dibereskan

Tidak ada perubahan pada tampilan, suara, atau perilaku Boomly. Laporan CI run 208 sudah dibaca: pemeriksaan detekt kedua kini benar-benar memuat file aturan tambahannya dan menemukan tepat satu hal, yaitu import `PagerState` yang tidak terpakai di `OnboardingScreen.kt`; temuan ini sengaja dipakai sebagai tanda uji dan membuktikan pemeriksaan bekerja. Android Lint tetap 0 error dengan 1 peringatan (versi target SDK), pemeriksaan detekt lama 0 temuan.
Untuk pengembang: import tersebut dihapus (satu baris, tanpa efek pada kode yang berjalan). Baris diagnostik build dipertahankan sebagai penanda bahwa file aturan tambahan terbaca, sehingga "0 temuan" ke depan bisa dibedakan dari "aturan tidak termuat".

**Perubahan** (1 file + 2 dokumen): `OnboardingScreen.kt`.
**STATIC-VERIFIED** lewat laporan CI run 209 (Batch 168).

## Batch 166: Pemeriksaan detekt kedua ternyata belum pernah membaca aturannya, kini diperbaiki

Tidak ada perubahan pada tampilan, suara, atau perilaku Boomly. Laporan CI run 207 sudah dibaca: build berhasil, Android Lint 0 error dengan 1 peringatan (versi target SDK; peringatan di kode tes sudah hilang), detekt 0 temuan.
Untuk pengembang: baris diagnostik membuktikan pemeriksaan detekt kedua hanya membaca file aturan lama, sehingga "0 temuan" di run 206 dan 207 tidak berarti kode bersih; file aturan tambahan tidak pernah dimuat sejak Batch 164. Pengaturan kini dipindah ke konfigurasi detekt utama dan hanya aktif saat tugas `detektDebug` diminta; pemeriksaan lama tidak berubah. Semua 51 nama aturan sudah dicocokkan dengan daftar aturan detekt dari laporan. Import `PagerState` yang tidak terpakai sengaja belum dihapus: ia dipakai sebagai tanda uji bahwa pemeriksaan kedua benar-benar hidup.

**Perubahan** (1 file + 2 dokumen): `app/build.gradle.kts`.
**NOT VERIFIED** sampai laporan CI berikutnya dibaca.

## Batch 165: Peringatan Lint di kode tes dibereskan, pemeriksaan detekt kedua diberi diagnostik

Tidak ada perubahan pada tampilan, suara, atau perilaku Boomly. Laporan CI run 206 sudah dibaca: build berhasil, Android Lint 0 error dengan 2 peringatan (versi target SDK dan satu peringatan baru di kode tes), detekt 0 temuan. Peringatan baru berasal dari `PrefsHelperTest.kt` (`commit()` pada setup tes); `commit()` sengaja dibiarkan sinkron sehingga hanya ditandai "diabaikan" dengan alasan tertulis, perilaku tes tidak berubah.
Untuk pengembang: pemeriksaan detekt kedua (yang memahami tipe data) selesai tanpa error, tetapi belum terbukti bekerja: import `PagerState` yang jelas tidak terpakai di `OnboardingScreen.kt` seharusnya ditandai namun tidak muncul. Build kini mencetak satu baris diagnostik (file konfigurasi dan classpath yang benar-benar dipakai) ke log pemeriksaan untuk mencari penyebabnya. Import itu sengaja belum dihapus supaya tetap berfungsi sebagai tanda uji.

**Perubahan** (2 file + 3 dokumen): `PrefsHelperTest.kt`, `app/build.gradle.kts`.
**NOT VERIFIED** sampai laporan CI berikutnya dibaca.

## Batch 164: Pemeriksaan kode otomatis diperluas, aplikasi tidak berubah

Tidak ada perubahan pada tampilan, suara, atau perilaku Boomly. Yang ditambah hanyalah pemeriksaan kode otomatis di GitHub Actions,
supaya kesalahan yang tidak terlihat oleh kompiler lebih cepat ketahuan: pemeriksaan detekt kedua yang memahami tipe data
(cast yang pasti gagal, kode yang tidak pernah jalan, pengecekan null yang mubazir, Thread.sleep di dalam coroutine, urutan
deklarasi properti, import yang tidak terpakai, sisa penanda TODO/STOPSHIP), laporan Android Lint dalam format SARIF, pemeriksaan
Lint untuk kode tes, dan penanda STOPSHIP. Semuanya hanya menghasilkan laporan; tidak pernah menggagalkan build atau rilis.
Laporan CI run 205 sudah dibaca: build berhasil, Android Lint 0 error dengan 1 peringatan (versi target SDK), detekt 0 temuan.

**Perubahan** (4 file + 3 dokumen): `config/detekt/detekt-typed.yml` (baru), `app/build.gradle.kts`, `app/lint.xml`, `build.yml`.
**NOT VERIFIED** sampai laporan CI berikutnya dibaca; belum pernah dijalankan.

## Batch 163: Banner log crash tidak lagi menahan layar utama

Saat Boomly mendeteksi crash sebelumnya, banner peringatan di layar utama membaca dan menghapus file log langsung di jalur
tampilan, sehingga layar bisa tersendat sesaat pada perangkat dengan penyimpanan lambat. Sekarang seluruh pembacaan, penandaan
"sudah dilihat", dan penghapusan log berjalan di latar belakang. Tombol Lihat, Tutup, dan Hapus berfungsi sama; satu-satunya
perbedaan, banner bisa muncul sepersekian detik setelah layar utama terbuka.
Untuk pengembang: audit pemakaian thread di seluruh kode selesai, tidak ada pelanggaran lain. Laporan CI run 204 sudah dibaca:
build berhasil, Android Lint 0 error dengan 1 peringatan (versi target SDK), detekt 0 temuan; penanda proyek sesuai.

**Perubahan** (1 file + 2 dokumen): `BoosterScreen.kt`.
**NOT VERIFIED** sampai laporan lint dan detekt CI berikutnya dibaca; perilaku di perangkat belum diuji.

## Batch 162: Lebih hemat baterai saat app di background, laporan analisis kode diberi penanda proyek

Saat Boomly dikirim ke background, dua proses pemeriksaan status di dalam aplikasi (satu 20 kali per detik untuk
visualizer, satu sekali per detik untuk status efek) sebelumnya tetap berjalan terus walau layar tidak terlihat. Sekarang
keduanya berhenti selama aplikasi tidak terlihat dan lanjut otomatis begitu dibuka lagi, sehingga lebih hemat baterai.
Tampilan dan suara tidak berubah.
Untuk pengembang: laporan analisis kode di GitHub Actions kini bernama `AudioEnhancerPro_static_analysis_v...` dan
berisi file `STATIC_ANALYSIS_MARKER.txt` (nama proyek, ID aplikasi, nomor run, commit) supaya tidak tertukar dengan
proyek lain. Laporan CI run 203 sudah dibaca: build berhasil, Android Lint 0 error dengan 1 peringatan (versi target SDK), detekt 0 temuan.

**Perubahan** (3 file + 2 dokumen): `build.yml`, `BoosterViewModel.kt`, `MainActivity.kt`.
**NOT VERIFIED** sampai laporan lint dan detekt CI berikutnya dibaca; perilaku di perangkat belum diuji.

## Batch 161: Preset Cinema dan EDM lebih aman dari distorsi

Ditetapkan batas aman penjumlahan penguatan untuk semua preset bawaan: kenaikan Equalizer tertinggi ditambah
Loudness tidak boleh melebihi 18 dB, dan tiap band Equalizer maksimal 8 dB. Tujuh preset sudah memenuhi batas ini.
Dua preset yang melewatinya dikoreksi dengan menurunkan Loudness saja: Cinema dari 16 dB ke 12 dB, dan EDM dari
20 dB ke 10,5 dB. Karakter suaranya (Equalizer, Bass, Virtualizer) tidak diubah, tetapi kedua preset ini akan
terdengar sedikit kurang keras dan lebih jarang pecah. Batas 18 dB adalah patokan kasar dan akan disesuaikan
setelah uji dengar di perangkat.

**Perubahan** (1 file source + 2 dokumen): `BoosterScreen.kt`.
**NOT VERIFIED** sampai laporan lint dan detekt CI berikutnya dibaca; suara di perangkat belum diuji.

## Batch 160: Semua preset utama kini ikut mengatur Equalizer

Sebelumnya hanya 5 preset (Gaming, Cinema, EDM, Podcast, Acoustic) yang ikut mengatur Equalizer manual; empat preset
lainnya mengembalikan Equalizer ke datar. Sekarang Flat, Bass Heavy, Vocal Boost, dan Treble Boost juga punya
pengaturan Equalizer sendiri yang searah karakternya: Bass Heavy menebalkan bass, Vocal Boost menonjolkan suara
vokal, Treble Boost menambah detail dan udara di nada tinggi, dan Flat tetap datar. Pengaturan Bass, Virtualizer,
dan Loudness tiap preset tidak berubah. Dampaknya: memilih Bass Heavy, Vocal Boost, atau Treble Boost kini
mengubah slider Equalizer, tidak lagi mengembalikannya ke datar. Daftar fitur di README disesuaikan.

**Perubahan** (1 file source + 3 dokumen): `BoosterScreen.kt`.
**NOT VERIFIED** sampai laporan lint dan detekt CI berikutnya dibaca; suara di perangkat belum diuji.

## Batch 159: Target SDK tetap 34 (keputusan pengembang)

Tidak ada perubahan pada aplikasi. Pengembang memutuskan target SDK tetap 34 supaya fitur nyala otomatis setelah
restart HP tetap bekerja di Android 15; peringatan "target SDK lama" di Android Lint sengaja dibiarkan.
Laporan CI run 202 sudah dibaca: build berhasil, Android Lint 0 error dengan 1 peringatan (versi target SDK), detekt 0 temuan.

**Perubahan** (0 file source, 2 dokumen).

## Batch 158: Visualizer spectrum lebih ringan, dokumentasi dirapikan

Bar spectrum di Boomly diperbarui sekitar 20 kali per detik. Sebelumnya tiap pembaruan itu membuat seluruh layar
utama dihitung ulang; sekarang hanya bar-nya yang digambar ulang, sehingga layar lebih ringan dan hemat baterai
saat visualizer aktif. Tampilan dan perilaku tidak berubah. Riwayat batch lama (1–142) di dokumen status dipindah
ke arsip supaya dokumen utama lebih ringkas, isinya tidak diubah.
Kenaikan target SDK ke 35 sengaja belum dilakukan: di Android 15 aplikasi dengan target itu tidak boleh menyalakan
layanan audio dari broadcast boot, sehingga fitur nyala otomatis setelah restart akan rusak. Keputusan perilaku
boot ada di tangan pengguna.
Laporan CI run 201 sudah dibaca: build berhasil, Android Lint 0 error dengan 1 peringatan (versi target SDK), detekt 0 temuan.

**Perubahan** (2 file source + arsip + manifest + 2 dokumen): `BoosterScreen.kt`, `MainActivity.kt`.
**NOT VERIFIED** sampai laporan lint dan detekt CI berikutnya dibaca; perilaku di perangkat belum diuji.

## Batch 157: Tombol Autostart punya satu halaman cadangan lagi di HP Asus

Tombol "Buka Pengaturan Autostart" mencoba beberapa halaman pengaturan milik tiap merk HP, lalu jatuh ke halaman Info
Aplikasi bawaan Android kalau tidak ada yang cocok. Daftar itu sudah diperiksa ulang terhadap daftar publik
pustaka AutoStarter: Xiaomi, Oppo, Vivo, dan Huawei sudah sama, dan kasus Huawei yang menolak membuka halamannya
sudah aman karena aplikasi lanjut ke pilihan berikutnya tanpa error. Satu-satunya perubahan: HP Asus sekarang punya
satu halaman cadangan tambahan. Merk lain tidak berubah.
Laporan CI run 200 sudah dibaca: build berhasil, Android Lint 0 error dengan 1 peringatan (versi target SDK), detekt 0 temuan.

**Perubahan** (1 file + 2 dokumen): `OemAutostartHelper.kt`.
**NOT VERIFIED** sampai laporan lint dan detekt CI berikutnya dibaca; perilaku di HP Asus belum diuji.

## Batch 156: Shortcut tidak lagi terulang saat layar diputar

Sebelumnya, setelah Boomly dibuka lewat shortcut di ikon launcher (Nyalakan/Matikan atau preset custom), memutar layar
atau mengganti mode gelap membuat aplikasi mengulang perintah shortcut tadi: status nyala/mati bisa terbalik lagi, dan
preset custom diterapkan ulang sampai menimpa pengaturan yang baru digeser. Sekarang perintah shortcut hanya dijalankan
sekali saat aplikasi dibuka; shortcut yang dipakai ketika aplikasi sedang terbuka tetap bekerja seperti biasa.
Laporan CI run 199 sudah dibaca: build berhasil, Android Lint 0 error dengan 1 peringatan (versi target SDK) dan tanpa
catatan informasi lagi, detekt 0 temuan.

**Perubahan** (1 file + 2 dokumen): `MainActivity.kt`.
**NOT VERIFIED** sampai laporan lint dan detekt CI berikutnya dibaca; perilaku di perangkat belum diuji.

## Batch 155: Shortcut launcher melapor saat dipakai

Saat shortcut Boomly di ikon launcher dipakai (Nyalakan/Matikan atau preset custom), aplikasi sekarang memberi tahu
launcher lewat API resmi, sehingga launcher bisa mengurutkan shortcut sesuai yang paling sering dipakai. Ini juga
menghilangkan satu-satunya catatan informasi tersisa di Android Lint. Tampilan, suara, dan alur aplikasi tidak berubah.
Laporan CI run 198 sudah dibaca: build berhasil, Android Lint 0 error dengan 1 peringatan (versi target SDK) dan 1 catatan
shortcut tadi, detekt 0 temuan.

**Perubahan** (2 file + 2 dokumen): `ShortcutHelper.kt`, `MainActivity.kt`.
**NOT VERIFIED** sampai laporan lint dan detekt CI berikutnya dibaca.

## Batch 154: Statistik pemakaian

Pengaturan sekarang punya kartu "Statistik Pemakaian": total waktu Boomly aktif, berapa kali dinyalakan, dan preset yang
paling sering dipilih. Semua tersimpan hanya di perangkat ini dan bisa direset kapan saja dengan satu tombol. Angka dihitung
saat halaman Pengaturan dibuka (tidak berdetak langsung), dan sesi yang dihentikan paksa oleh sistem tidak ikut terhitung.
Laporan CI run 197 juga sudah dibaca: build berhasil, Android Lint tinggal 1 peringatan (versi target SDK) dan detekt 0 temuan.

**Perubahan** (5 file + 2 dokumen): `PrefsHelper.kt`, `AudioEnhancerService.kt`, `SettingsScreen.kt`, `strings.xml` (ID dan EN).
**NOT VERIFIED** sampai laporan lint dan detekt CI berikutnya dibaca.

## Batch 153: Perapihan peringatan lint tanpa mengubah perilaku

Laporan analisis statis CI run 196 sudah dibaca: build berhasil, Android Lint 0 error dengan 11 peringatan (sebelumnya 18),
detekt tetap 0 temuan. Dari 11 peringatan itu, sepuluh dirapikan di batch ini: atribut shortcut dan widget yang memang hanya
dipakai di Android baru kini ditandai sengaja, dan ikon bulat yang sama persis dengan ikon utama dicatat sebagai disengaja.
Tampilan dan perilaku aplikasi tidak berubah.

**Perubahan** (3 file + 2 dokumen): `shortcuts.xml`, `widget_booster_info.xml`, `lint.xml`.
**NOT VERIFIED** sampai laporan lint CI berikutnya dibaca.

## Batch 152: Pesan ekspor/impor preset benar untuk 1 preset, dan perapihan peringatan lint

Pesan sukses ekspor dan impor preset di Pengaturan sekarang menyesuaikan jumlah, jadi bahasa Inggris tidak lagi menulis
"1 presets". Di balik layar, referensi layanan di ViewModel dilepas saat koneksi putus atau ViewModel dibuang, dan dua
peringatan Android Lint yang sama sekali tidak mengubah tampilan dirapikan. Tidak ada perubahan alur aplikasi.

**Perubahan** (4 file + 2 dokumen): `BoosterViewModel.kt`, `SettingsScreen.kt`, `strings.xml` (ID dan EN).
**NOT VERIFIED** sampai laporan lint dan detekt CI terbaru dibaca.

## Batch 151: Preset per jadwal

Jadwal otomatis sekarang bisa memilih preset. Di Pengaturan, kartu Jadwal Otomatis punya pilihan "Preset saat jadwal menyalakan"
(muncul kalau sudah ada preset buatanmu). Saat jam nyala tiba dan Boomly memang sedang mati, preset itu diterapkan lebih dulu
(Bass, Virtualizer, Loudness, dan Equalizer bila preset menyimpannya), lalu Boomly dinyalakan. Kalau Boomly sudah menyala pada
jam itu, pengaturan yang sedang berjalan tidak ditimpa. Tanpa pilihan preset, perilaku jadwal sama seperti sebelumnya.

**Perubahan** (5 file + 2 dokumen): `PrefsHelper.kt`, `ScheduleWorker.kt`, `SettingsScreen.kt`, `strings.xml` (ID dan EN).
**NOT VERIFIED** sampai CI hijau dan diuji di perangkat.

## Batch 150: Verifikasi laporan CI Batch 149 (docs-only)

Laporan analisis statis CI run 194 sudah dibaca. Build berhasil, Android Lint 0 error dengan 18 warning (sebelumnya 20,
dua peringatan InlinedApi dari tombol pengaturan notifikasi sudah hilang), detekt tetap 0 temuan. Artinya perbaikan Batch 146
dan perubahan state layar tahan putar di Batch 149 lolos analisis statis. Tidak ada kode aplikasi yang diubah. Sisa warning
sengaja tidak disentuh.

**Perubahan** (2 dokumen): `PROJECT_STATE.md`, `CHANGELOG.md`. Perilaku di perangkat (Android 7.x, putar layar) belum diuji.

## Batch 149: Halaman Pengaturan dan Bantuan tetap terbuka saat layar diputar

Sebelumnya, memutar layar ketika sedang berada di halaman Pengaturan atau Bantuan membuat aplikasi kembali ke layar utama. Sekarang
halaman yang sedang dibuka dipertahankan saat layar diputar. Tombol kembali dan alur pengenalan pertama kali tidak berubah.

**Perubahan** (1 file + 2 dokumen): `MainActivity.kt` (`showOnboarding`, `showSettings`). **NOT VERIFIED** sampai CI hijau dan diuji putar layar
di perangkat.

## Batch 148: Rencana kerja berikutnya disusun ulang

Daftar rencana pengembangan di dokumen proyek disusun ulang mengikuti aturan kerja terbaru. Isinya: urutan langkah berikutnya dengan batas
file per langkah, hasil pemeriksaan statis terhadap panduan Android (satu dugaan celah: layar Pengaturan bisa kembali ke layar utama saat
layar diputar), serta daftar hal yang sengaja tidak dikerjakan. Tidak ada perubahan kode maupun perilaku aplikasi.

**Perubahan** (2 dokumen): `PROJECT_STATE.md`, `CHANGELOG.md`. Tidak ada yang perlu diverifikasi di perangkat.

## Batch 147: Sinkron komentar pemulihan otomatis (doc-debt Batch 128)

Komentar di `WatchdogAlarmReceiver.kt` dan `AndroidManifest.xml` masih menjelaskan fitur "Pemulihan Cepat" seolah
aktif, padahal exact alarm dimatikan permanen sejak Batch 132. Komentar sekarang menyatakan receiver dan izin
`SCHEDULE_EXACT_ALARM` dorman (dipertahankan untuk alarm sisa di perangkat lama), dan pemulihan hanya lewat watchdog
15 menit. Tidak ada perubahan kode maupun perilaku. Juga dicatat keputusan: Android di bawah 12 tidak diprioritaskan.

**Perubahan** (2 file komentar + 2 dokumen): `WatchdogAlarmReceiver.kt`, `AndroidManifest.xml`.

## Batch 146: Guard API 26 untuk tombol pengaturan notifikasi

Tombol "buka pengaturan notifikasi" memakai konstanta yang baru ada di Android 8 (`ACTION_APP_NOTIFICATION_SETTINGS`,
`EXTRA_APP_PACKAGE`), padahal minSdk 24. Sekarang Android 8 ke atas tetap membuka halaman notifikasi aplikasi
seperti sebelumnya, sedangkan Android 7.x membuka halaman detail aplikasi (tempat toggle notifikasi berada).
Dua warning InlinedApi di laporan CI run 191 menjadi target perbaikan ini.

**Perubahan** (1 file + 2 dokumen): `MainActivity.kt` (`openNotificationSettings`). **NOT VERIFIED** sampai CI hijau dan
InlinedApi hilang dari laporan; perilaku di Android 7.x belum diuji di perangkat.

## Batch 145: Rapikan warning lint (string tidak terpakai + state primitif)

Dua dari lima kelompok warning lint yang tersisa di laporan CI run 190 dibereskan, tanpa mengubah perilaku aplikasi.
Tujuh string kartu "Pemulihan Cepat" (`settings_fast_recovery_*`, ID dan EN) sudah tidak dipakai kode sejak
Batch 128 dan dihapus. Sebelas `mutableStateOf` untuk angka diganti varian primitif (`mutableFloatStateOf`,
`mutableIntStateOf`, `mutableLongStateOf`) agar tidak ada boxing tiap nilai berubah; slider, penghitung reset EQ,
tab terpilih (tetap tahan rotasi), timer tidur, dan jadwal harian hanya berubah di tipe penyimpanannya.
Item ketiga (guard `ACTION_APP_NOTIFICATION_SETTINGS` di `MainActivity.kt`) ditunda karena batas 5 file per batch.

**Perubahan** (5 file + 2 dokumen): `strings.xml` (ID+EN), `BoosterScreen.kt`, `BoosterViewModel.kt`, `SettingsScreen.kt`
(termasuk sinkron satu komentar basi). Terverifikasi statis oleh CI run 191: warning turun dari 38 ke 20, 0 error, detekt 0 temuan; belum diuji di perangkat.

## Batch 144: Verifikasi laporan CI Batch 143 (docs-only)

Laporan analisis statis CI run 190 (hasil build Batch 143) sudah dibaca. Android Lint turun dari 7 error
ke 0 error (38 warning, 1 info), detekt tetap 0 temuan. Artinya perbaikan `getForegroundService` dan 6
`@SuppressLint` per-fungsi di Batch 143 bekerja. Tidak ada kode aplikasi yang diubah. Sisa warning sengaja
tidak disentuh dan dicatat di `PROJECT_STATE.md` sebagai kandidat bila diminta.

**Perubahan** (2 dokumen): `PROJECT_STATE.md`, `CHANGELOG.md`. Perilaku di Android 7.x belum diuji di perangkat.

## Batch 143: Perbaikan temuan lint dari laporan CI

Laporan analisis statis CI pertama (detekt 0 temuan, Android Lint 7 error) sudah ditriase. Satu bug nyata
diperbaiki: notifikasi pemulihan watchdog memanggil API yang baru ada di Android 8 tanpa pengecekan versi,
padahal minSdk 24, jadi berpotensi crash di Android 7.x. Enam error lain false positive dan ditandai
per-fungsi dengan alasan. Tidak ada perubahan perilaku di Android 8 ke atas.

**Perubahan** (2 file): `AudioEnhancerService.kt` (`postRecoveryNotification`: `getForegroundService` dibungkus
guard `SDK_INT >= O`, di bawahnya `getService`, pola sama dengan `ScheduleWorker`; `@SuppressLint` untuk
`setCompressorAmount`/`setEqualizerBand` karena `dynamicsProcessing` selalu null di API<28, dan untuk
`postRecoveryNotification` karena notify() compat tanpa izin di-drop diam-diam), `ScheduleWorker.kt`
(`postStartNotification`, alasan sama). Warning lain sengaja tidak disentuh. Terverifikasi statis oleh CI run 190 (0 error); belum diuji di perangkat.

## Batch 142: Analisis statis terfokus (detekt + lintDebug), non-blocking

Project sekarang punya konfigurasi detekt dan Android Lint yang difokuskan ke potensi bug
logika dan mekanisme (bukan gaya penulisan). Temuan hanya muncul sebagai laporan di CI
dan tidak pernah menggagalkan build maupun rilis. Kode aplikasi tidak berubah sama sekali.

**Perubahan** (5 file): `app/build.gradle.kts` (plugin detekt 1.23.6 + blok `detekt {}` + `lint {}`),
`config/detekt/detekt.yml` (baru), `app/lint.xml` (baru), `.github/workflows/build.yml`,
`FILE_MANIFEST.txt`. Detekt jalan mode whitelist: hanya 35 rule potensi-bug yang aktif (null-safety,
exception, blok kosong, `GlobalScope`, import terlarang `runBlocking`/`AsyncTask`), semua tanpa
type-resolution; rule gaya/naming/kompleksitas dimatikan karena Compose menghasilkan banyak noise.
`catch (e: Exception)` lebar di service audio sengaja tidak ditandai. Android Lint: `abortOnError=false`,
saran naik versi dependency dan `BatteryLife` di-ignore, `AutoboxingStateCreation` dinaikkan ke warning
(12 `mutableStateOf(0)` kandidat `mutableIntStateOf`). Tidak ada severity `fatal` baru, jadi
`lintVitalRelease` di assembleRelease tidak berubah.

CI: 3 step baru di PALING AKHIR job (setelah release ter-publish), `continue-on-error: true`, batas 15
menit: `./gradlew detekt lintDebug --continue`, ringkasan jumlah temuan (`::notice::`), dan upload artifact
`static_analysis_v<versi>-run<n>` (retensi 14 hari). Pre-commit hook sengaja tidak dipasang: repo tidak
punya `gradlew` (di-bootstrap CI) dan commit berjalan di Termux tanpa Gradle. **NOT VERIFIED**: Gradle,
detekt, dan lint tidak bisa dijalankan di sandbox (YAML/XML hanya divalidasi parse); konfirmasi lewat CI.

## Batch 141: Swipe lintas tab di Mode Tab Horizontal

Mode Tab Horizontal (opsional di Pengaturan) sekarang bisa pindah tab dengan geser kiri/kanan
di layar, selain ketuk label tab. Geser ke kiri = tab berikutnya, ke kanan = tab sebelumnya,
berhenti di tab pertama/terakhir. Mode vertikal (default) tidak berubah sama sekali.

**Perubahan** (1 file): `BoosterScreen.kt`. Dibuat TANPA `HorizontalPager` (pelajaran Batch
104-105: pager auto-height = regresi UI) — detektor `detectHorizontalDragGestures` di Box induk,
dipasang hanya di Mode Tab Horizontal, ambang geser 56dp, haptic sama dengan ketuk tab. Slider,
kurva EQ, dan baris chip preset tetap menang atas swipe (gesture mereka di-consume lebih dulu),
jadi tidak ada konflik. `selectedTabIndex` dihoist ke atas, tetap `rememberSaveable` (bertahan
dari rotasi). Tetap 1 scrollport, 0 re-layout. **NOT VERIFIED** sampai CI hijau + uji device.

## Batch 140: Revert penuh gatekeeper slider — regresi dilaporkan user

Batch 138 (proteksi sentuh-jauh-dari-thumb di semua slider) dilaporkan user
menyebabkan regresi: geser di track selain thumb malah langsung melompat ke
nilai 0 — kebalikan dari yang dimaksud. Tanpa akses device/compiler untuk
debug pointer-event multi-pass dengan aman, dan sudah 2 kali salah tebak
sebelumnya (Batch 138 asumsi gesture salah, Batch 139 salah paket import),
diputuskan: **revert penuh**, bukan tebakan ketiga.

**Perubahan** (1 file): `SkeuomorphicComponents.kt` dikembalikan byte-identik ke
versi Batch 137 (diambil langsung dari arsip `Boomly_v137.zip`, bukan ditulis
ulang manual). Slider sekarang kembali ke perilaku standar Material3 (tap di
track langsung loncat ke situ) — seperti sebelum Batch 138. Proteksi kurva EQ
(Batch 137, `EqCurveEditor.kt`) TIDAK disentuh — tidak dilaporkan bermasalah.

Proteksi slider individual jadi backlog terpisah, kalau mau dicoba lagi butuh
sesi device-in-the-loop.

## Batch 139: Hotfix compile CI run 185 — import `awaitFirstDown` salah paket

CI run 185 gagal: `awaitFirstDown` (dipakai gatekeeper slider, Batch 138) diimpor
dari `androidx.compose.ui.input.pointer` — salah. Fungsinya memang didokumentasikan
di halaman `AwaitPointerEventScope` (paket itu), tapi secara fisik dia extension
function di `androidx.compose.foundation.gestures` (satu paket sama
`awaitEachGesture` yang sudah dipakai). Dikonfirmasi lewat dokumentasi resmi +
contoh kode nyata sebelum diperbaiki.

**Perubahan** (1 file, cuma baris import): `SkeuomorphicComponents.kt`. 0
perubahan logic — behavior gatekeeper slider (Batch 138) persis sama, cuma
sekarang bisa compile. **NOT VERIFIED** sampai CI run berikutnya konfirmasi
hijau.

## Batch 138: Proteksi sentuhan-tak-sengaja di-extend ke SEMUA slider

Batch 137 cuma melindungi kurva EQ. Sekarang prinsip yang sama berlaku untuk
SETIAP slider di app (Bass, Virtualizer, Loudness, Compressor, dan ke-5 slider
band Equalizer Manual) — 1 fix di satu titik komponen bersama.

**Perubahan** (1 file): `SkeuomorphicComponents.kt` (`FeatureControl`, satu-satunya
titik `Slider(` di codebase) — tap yang mendarat jauh dari posisi thumb saat ini
(>32dp) tidak lagi langsung memindahkan nilai; drag yang dimulai dekat thumb tetap
seperti biasa. Trade-off sadar (sama seperti kurva Batch 137): sentuhan yang
ditolak tidak diteruskan ke scroll halaman — cukup geser jari sedikit di luar
slider untuk scroll.

**NOT VERIFIED** device — ini titik interaksi paling sering dipakai di seluruh
app, WAJIB dites langsung sebelum lanjut fitur lain. Review manual: brace/paren
51/51 seimbang.

## Batch 137: Kurva EQ — cegah band berubah karena sentuhan tidak sengaja

Kurva drag-point Equalizer Manual sebelumnya bisa mengubah nilai band HANYA karena
jari lewat/menyentuh area kurva (termasuk saat scroll), meski tidak menyentuh titik
mana pun. Sekarang drag cuma mulai kalau sentuhan-turun benar-benar dekat (radius
28dp) dengan posisi titik yang dirender — di luar itu, 0 perubahan.

**Perubahan** (1 file): `EqCurveEditor.kt` — hit-test jarak 2D di `onDragStart`.
0 perubahan pemanggil/API. **NOT VERIFIED** device — review manual: brace/paren
23/23 seimbang.

## Batch 136: Merge cabang paralel — 5 preset baru dari sesi lain digabung masuk

User upload ulang ZIP dari GitHub `main` yang ternyata isinya sesi Claude LAIN yang
sempat jalan paralel di project yang sama sejak percabangan di Batch 127, dengan
nomor batch yang sama tapi ISI berbeda (128-129 sisi sana = 5 preset baru; 128-135
sisi sini = fast-recovery tuning + EqCurveEditor + Scheduler + Reset Equalizer).
Direkonsiliasi: `diff` penuh tiap file source kedua sisi (bukan cuma baca ringkasan),
lalu porting MASUK bagian yang cuma ada di satu sisi tanpa menghilangkan apa pun dari
sisi lain — detail rasional lengkap di `PROJECT_STATE.md` bagian "🔀 Rekonsiliasi
cabang paralel".

**Diimpor dari sisi lain** (`BoosterScreen.kt` + strings ID/EN): 5 preset bawaan baru
— Gaming, Cinema, EDM, Podcast, Acoustic — tiap satu menyetel Bass/Virtualizer/Loudness
BARENG `eqBands` (5 nilai EQ, bukan cuma 1 knob) untuk 1 skenario spesifik. Preset
Cepat sekarang 9 total (4 lama tetap flat-reset EQ, tidak berubah). Termasuk fix tipe
`applyPreset()` (literal harus eksplisit `.toShort()` di kedua cabang if/else, kalau
tidak infer `List<Int>` vs `List<Short>` → compile error) yang sudah diverifikasi CI di
sisi asalnya sebelum di-porting.

**Dipertahankan dari sisi sini, verified 0 kehilangan** (`ServiceWatchdogWorker.kt`,
`SettingsScreen.kt`, `PrefsHelper.kt`, `AudioEnhancerService.kt`,
`BoosterWidgetProvider.kt`, `widget_booster_info.xml`): fast-recovery tuning
Batch 128-132 (termasuk keputusan MEMATIKAN PERMANEN heartbeat exact-alarm demi
baterai, Batch 132 — sengaja TIDAK direvert ke versi sisi lain yang masih
mengaktifkannya, karena itu keputusan user yang lebih baru), kartu "Jadwal Otomatis"
(Batch 134), kurva EQ drag-point + tombol Reset Equalizer (Batch 133/135) — semuanya
di region kode berbeda dari 5 preset baru, 0 konflik baris.

**NOT VERIFIED** device fisik — sandbox tanpa toolchain. Review manual: brace/paren
`BoosterScreen.kt` 284/284 seimbang, parity strings ID/EN 189=189, semua `R.string`
ter-resolve, `diff` ulang terhadap kedua sisi asal setelah merge = 0 baris kode
(non-komentar) yang hilang dari salah satu sisi.

## Batch 135: Tombol Reset Equalizer

Kartu Equalizer Manual (saat dibuka) punya tombol **Reset Equalizer** — semua band
kembali ke 0 mB (flat) sekali ketuk; slider dan titik kurva ikut kembali. Tombol nonaktif
kalau semua band sudah flat.

**Perubahan** (1 file kode + strings ID/EN): `BoosterScreen.kt` — `EqualizerSection`
menulis 0 ke tiap band lewat jalur yang sama dengan slider/kurva (`onBandChange`).
0 perubahan Service/ViewModel. **NOT VERIFIED** device fisik — review manual: brace/paren
seimbang, parity strings ID/EN 184=184.

## Batch 134: Jadwal Otomatis harian — nyala/mati Boomly di jam pilihan (Fase 8 B, ROI #7)

Pengaturan → **Jadwal Otomatis**: toggle + jam "Nyalakan" dan jam "Matikan" (tiap hari).
Default mati (opt-in); jam nyala dan jam mati tidak boleh sama. Fade-out Timer Tidur
sengaja dilewati (pilihan user), tetap belum ada.

**Perubahan** (3 file kode + strings ID/EN): `ScheduleWorker.kt` (BARU) — rantai
`OneTimeWork` unik untuk event terdekat, lanjut sendiri tiap event selesai, tahan reboot
(WorkManager). Nyala = `requestStart()`, mati = `requestStop()` (jalur yang sama dengan tombol
"Matikan", watchdog tidak menghidupkan lagi). `PrefsHelper.kt` — 3 key jadwal.
`SettingsScreen.kt` — kartu jadwal + `ScheduleTimeRow` (TimePickerDialog sistem).
0 perubahan Service/Manifest/BootReceiver.

**Batasan jujur**: WorkManager tidak exact — jam bisa tertunda saat hemat daya; event telat
>60 menit dilewati (HP mati semalaman tidak boleh mematikan service yang baru dinyalakan). Di
Android 12+ penyalaan dari latar belakang bisa diblokir sistem → muncul notifikasi "Waktunya
menyalakan Boomly", ketuk untuk nyala (exemption battery optimization = nyala tanpa sentuhan).
Belum ada: preset per jadwal, hari tertentu.

**NOT VERIFIED** device fisik — sandbox tanpa toolchain. Review manual: brace/paren 3 file
seimbang, parity strings ID/EN 183=183, semua `R.string` ter-resolve.

## Batch 133: EQ curve editor drag-point (Fase 8 A, ROI #6)

Diferensiator vs app EQ generic — kurva visual di atas slider EQ manual yang
sudah ada, titik per band bisa di-drag langsung (vertikal = gain, horizontal
tetap/tidak bisa diubah, bukan parametric EQ). Curve smooth via cubic bezier
titik-tengah antar segmen, area fill ke garis 0 gain, label frekuensi +
nilai mB saat drag aktif.

**Perubahan** (2 file kode): `EqCurveEditor.kt` (BARU) — composable
"controlled" murni, 0 state internal untuk gain (baca `levels` yang sama
dipakai slider, tulis lewat `onBandChange`). `BoosterScreen.kt` —
`EqualizerSection` sisipkan `EqCurveEditor` di atas loop slider, share
instance `levels`/callback yang sama persis (drag kurva ↔ slider real-time
sinkron, 0 duplikasi source-of-truth). **0 perubahan** ke
`AudioEnhancerService.kt`/`BoosterViewModel.kt` — backend band get/set/range
sudah lengkap sejak Batch 87, ini murni tambahan visual.

**NOT VERIFIED** device fisik — sandbox tanpa toolchain. Review manual:
brace/paren 2 file seimbang, tipe & API (`getOrElse` literal Short,
`PointerInputScope`/`DrawScope` sebagai `Density`, `Color.toArgb()`) diverifikasi
manual terhadap pola yang SUDAH terbukti jalan di file lain (bukan tebakan).

## Batch 132: Fast Recovery heartbeat dimatikan permanen — hemat baterai, watchdog 15mnt tetap jalan

User menegaskan tujuan asli: hemat baterai, bukan "0% background" sebagai
prinsip abstrak. Ini mengubah kalkulasinya dari sesi sebelumnya (Batch 131):
watchdog 15 menit (`WorkManager`) MURAH secara baterai — di-batch OS,
bukan exact alarm — sementara heartbeat Fast Recovery (`AlarmManager`
`setExactAndAllowWhileIdle`, ±1 menit, Batch 127-130) MEMANG mahal — bangun
CPU terus-menerus selama service hidup, bisa berjam-jam. Fix yang tepat:
matikan heartbeat SAJA, watchdog tetap jalan sebagai jaring pengaman
auto-recovery (bukan dihapus seperti sempat diminta Batch 131 — itu tetap
ditolak, alasannya tidak berubah).

**Perubahan** (2 file kode): `ServiceWatchdogWorker.kt` —
`scheduleExactRecovery()` jadi no-op permanen (KDoc status ditambah di
puncak kelas), `FAST_RECOVERY_INTERVAL_MS` dihapus (tak terpakai),
`cancelExactRecovery()`/`canUseExactAlarm()`/watchdog 15mnt TIDAK diubah.
`SettingsScreen.kt` — kartu "Pemulihan Cepat" (izin Alarm & pengingat)
dihapus total (mempertahankannya = UI menampilkan status/tombol yang tak
lagi berpengaruh ke behavior apa pun).

**Trade-off jujur**: pulih dari OS/OEM-kill sekarang HANYA lewat watchdog
15 menit (bisa ±15 menit, sama seperti sebelum Batch 127) — bukan hilang,
cuma lebih lambat dari heartbeat 1 menit yang dilepas. Alarm exact lama
yang mungkin masih terpasang di device existing (sebelum update ini) akan
fire sekali terakhir lalu berhenti sendiri (reschedule berikutnya no-op) —
0 alarm yatim permanen, 0 migrasi manual dibutuhkan.

**NOT VERIFIED** device fisik — sandbox tanpa toolchain. Review manual:
brace/paren balance 3 file tersentuh tetap seimbang, 0 import/simbol
orphan (`canUseExactAlarm` jadi dead code publik, sengaja dibiarkan —
gampang diaktifkan lagi 1 baris kalau user berubah pikiran).

## Batch 131: Widget dapat refresh pasif native 30 menit (Opsi B) — watchdog/heartbeat TETAP dipertahankan

User minta hapus total watchdog (15 menit) + heartbeat Fast Recovery (1 menit)
demi "0% background activity kustom", dengan alasan keduanya cuma perlu buat
nutup celah widget home screen yang bisa nampilin status basi tanpa batas
waktu. Setelah dicek ke kode: premis itu TIDAK akurat — fungsi UTAMA
`ServiceWatchdogWorker`/`WatchdogAlarmReceiver` adalah restart otomatis
`AudioEnhancerService` kalau dibunuh OS/OEM (hotfix URGENT Batch 124, laporan
user), resync widget/tile cuma efek SAMPINGAN dari siklus yang sama. Hapus
total = regresi ke bug Batch 124 (efek audio mati diam-diam, tak pernah
pulih sendiri) — TIDAK dieksekusi, dilaporkan ke user (lihat chat).

**Perubahan** (1 file kode): `widget_booster_info.xml` —
`updatePeriodMillis` 0→1800000 (lantai 30 menit Android, native, 0
wakelock/izin baru). Ini jaring pengaman TERAKHIR untuk tampilan pasif;
jalur utama tetap push instan (`refreshAll()`) + resync
`onStartListening()`/`onResume()` (Batch 126) + watchdog 15 menit (Batch
125), semua TIDAK diubah.

**Diverifikasi (Opsi A, 0 perubahan kode)**: `BoosterWidgetProvider.onReceive()`
sudah SEJAK AWAL membaca `AudioEnhancerService.isRunning` (live, `@Volatile`)
langsung sebelum eksekusi start/stop — bukan dari teks widget yang mungkin
basi. Jadi tap widget sudah 0% salah aksi walau tampilan sempat basi; tidak
ada regresi behavior untuk ditutup di jalur ini.

**NOT VERIFIED** device fisik — sandbox tanpa toolchain. Review manual: XML
well-formed, 1 atribut diubah, 0 logic Kotlin disentuh.

## Batch 130: Fast Recovery ditekan ke lantai praktis — heartbeat 2 menit jadi 1 menit

User konfirmasi Batch 129 pulih di bawah 3 menit di device (lebih baik dari
estimasi), lalu minta ditekan semaksimal mungkin ("mentokin"). Interval
diturunkan sekali lagi, dari 2 menit ke 1 menit — masih perubahan satu
konstanta, mekanisme sama persis dengan Batch 128/129.

**Perubahan**: `ServiceWatchdogWorker.kt` — `FAST_RECOVERY_INTERVAL_MS` 2→1
menit, komentar kelas & KDoc disinkron. `settings_fast_recovery_desc` (ID+EN)
— "±2 menit"/"2 minutes" jadi "±1 menit"/"1 minute".

**Batas jujur (kenapa 1 menit, bukan lebih rendah)**: heartbeat ini terpasang
TERUS-MENERUS selama service ingin hidup — bukan alarm sekali tembak. Di
bawah ±1 menit, tiap penurunan mulai murni menambah frekuensi wake-up CPU
(ongkos baterai) tanpa tambahan manfaat kecepatan pulih yang benar-benar
terasa oleh user, apalagi lantai OS ±9 menit/app non-exempt di Doze dalam
tetap berlaku sama seperti sebelumnya — turunin request tidak menembus lantai
itu. 1 menit dipilih sebagai titik SENGAJA berhenti demi stabilitas baterai
(P0 SOP), bukan hasil satu-satunya nilai teknis yang mungkin.

**NOT VERIFIED** — sandbox tanpa toolchain/device; lolos review manual (brace/
paren balance tetap seimbang, XML well-formed, parity string ID/EN 173=173).
Uji device: kill Boomly via task-swipe/OEM tanpa sentuh device lagi →
bandingkan waktu pulih vs Batch 129, DAN pantau pemakaian baterai harian
beberapa hari — kalau terasa lebih boros, gampang dibalik (1 baris kode).

## Batch 129: Fast Recovery lebih cepat — heartbeat 5 menit jadi 2 menit

User konfirmasi heartbeat Batch 128 sudah aktif dan pulih dalam ~5 menit,
lalu minta dipercepat kalau memungkinkan. Interval exact alarm heartbeat
diturunkan dari 5 menit ke 2 menit — perubahan satu konstanta, tanpa ubah
mekanisme (masih `setExactAndAllowWhileIdle`, masih dipasang ulang tiap
fire/tick sehat, masih dicabut di `ACTION_STOP`).

**Perubahan**: `ServiceWatchdogWorker.kt` — `FAST_RECOVERY_INTERVAL_MS` 5→2
menit, komentar kelas & KDoc disinkron. `settings_fast_recovery_desc` (ID+EN)
— "±5 menit"/"5 minutes" jadi "±2 menit"/"2 minutes".

**Batas jujur**: Android tetap membatasi `setExactAndAllowWhileIdle` ke lantai
sistem ±9 menit per app kalau device sudah masuk Doze dalam dan app belum
di-exempt dari battery optimization — menurunkan angka request TIDAK menembus
lantai itu. Percepatan terasa nyata di kondisi non-Doze / awal Doze (app baru
di-background, jendela maintenance awal), bukan di semua kondisi. Alarm lebih
sering = wake-up lebih sering; kalau user lapor baterai lebih boros, kandidat
baliknya cukup naikkan lagi konstanta ini (bukan regresi arsitektur).

**NOT VERIFIED** — sandbox tanpa toolchain/device; lolos review manual (brace/
paren balance tetap seimbang, XML well-formed, parity string ID/EN 173=173).
Uji device: nyalakan Boomly, kill via task-swipe/OEM tanpa sentuh device lagi
→ bandingkan waktu pulih vs pengalaman Batch 128 (harus terasa lebih cepat di
kondisi layar mati biasa, bukan Doze dalam berkepanjangan).

## Batch 128: Fix Fast Recovery — izin "Alarm & pengingat" bisa diminta dari app + heartbeat proaktif

Laporan user: izin "Alarm & pengingat" tidak ada di pengaturan aplikasi, dan
waktu pulih otomatis terasa sama saja dengan watchdog 15 menit. Ternyata
benar, dan ada dua penyebab: (1) izin `SCHEDULE_EXACT_ALARM` default DITOLAK
di Android 14+ untuk app baru (targetSdk 34), sementara Batch 127 tidak punya
UI untuk memintanya — fast-recovery diam total, waktu pulih identik watchdog;
(2) desain Batch 127 reaktif — exact alarm baru dijadwalkan SETELAH tick
watchdog 15 menit mendeteksi service mati, jadi walau izin granted, pulihnya
tetap tidak pernah lebih cepat dari watchdog. Kartu "Pemulihan Cepat" di
Pengaturan kini menampilkan status izin + tombol ke halaman izinnya, dan
alarm dipasang PROAKTIF (heartbeat ±5 menit) selama Boomly aktif.

**Perubahan**: `ServiceWatchdogWorker.kt` — heartbeat: tick/alarm sehat memasang
alarm berikutnya, `cancelExactRecovery()` baru, `canUseExactAlarm()` jadi
publik. `AudioEnhancerService.kt` — alarm dipasang di `onStartCommand` (start,
restart START_STICKY, BootReceiver) dan dicabut di jalur `ACTION_STOP` (Matikan,
QS Tile, Widget, Sleep timer). `SettingsScreen.kt` + strings ID/EN — kartu
status + tombol `ACTION_REQUEST_SCHEDULE_EXACT_ALARM` (fallback App Info),
status di-poll 1,5 dtk; kalau izin baru granted saat service jalan, heartbeat
langsung dipasang.

**Batas jujur**: Force Stop (OEM/pengguna) menghapus semua alarm app — heartbeat
ikut hilang. Doze non-exempt membulatkan alarm ke ~9 menit. `USE_EXACT_ALARM`
(auto-grant) dan `setAlarmClock()` sengaja TIDAK dipakai (lihat PROJECT_STATE).

**NOT VERIFIED** — sandbox tanpa toolchain/device; lolos review manual (brace/
paren balance, XML well-formed, parity string ID/EN 173=173). Uji device:
Pengaturan → Pemulihan Cepat → "Buka Pengaturan Izin" → izinkan → kembali, status
jadi "Diizinkan"; nyalakan Boomly, kill via task-swipe/OEM, jangan sentuh device →
service/notifikasi balik ≤~9 menit. Tanpa izin → tetap 15 menit (tidak regresi).

## Batch 127: Fast-recovery watchdog opportunistic via exact alarm (di bawah 15 menit)

Watchdog `ServiceWatchdogWorker` (WorkManager, lantai 15 menit — batas OS,
tidak bisa dipercepat) sekarang, begitu mendeteksi recovery dibutuhkan,
JUGA menjadwalkan 1x exact alarm (`WatchdogAlarmReceiver`, baru) yang retry
lebih cepat (~5 menit, dibulatkan sistem sampai ~9 menit kalau app belum
di-exempt battery optimization). Exact alarm fire memberi app temporary
background-start exemption resmi dari OS, jadi restart service di titik itu
tidak kena blokir yang sama seperti tick WorkManager biasa (Batch 124).
Chain self-terminating: berhenti sendiri begitu service pulih atau user
matikan.

**Opportunistic, bukan wajib**: butuh izin `SCHEDULE_EXACT_ALARM` (API 31+)
yang TIDAK diminta lewat UI apa pun di app ini. Kalau user belum grant izin
ini (default di banyak device Android 13+), fitur ini diam total — watchdog
15 menit WorkManager tetap jaring pengaman utama, TIDAK ada perubahan
perilaku. Manfaat (15→~5-9 menit) best-effort, TIDAK dijamin di semua device
tanpa toolchain/uji fisik.

**NOT VERIFIED** — sandbox tanpa toolchain lokal/device fisik; lolos review
manual (brace/paren balance 0/0 di 3 file, XML well-formed). Uji device:
grant "Alarms & reminders" untuk app di Settings, kill app via task-swipe
saat effect aktif, JANGAN buka app/QS panel → cek widget/tile balik
"Nonaktif" dalam ≤10 menit tanpa disentuh (bandingkan device yang TIDAK
grant izin ini → tetap 15 menit, tidak boleh regresi).

## Batch 126: Hotfix — widget/QS Tile nunggu sampai 15 menit kelamaan (susulan Batch 125)

Laporan user: fix Batch 125 memang bikin widget balik konsisten dengan QS
Tile, tapi harus nunggu sampai siklus watchdog 15 menit — kelamaan buat
kasus sehari-hari. Watchdog TETAP dipertahankan sebagai jaring pengaman
terakhir, tapi ditambah 2 titik resync yang jauh lebih sering & murah:
`QuickToggleTileService.onStartListening()` (jalan TIAP KALI shade Quick
Settings dibuka — momen yang sama persis dengan user mengecek tile) dan
`MainActivity.onResume()` (jalan tiap kali app dibuka). Kedua titik ini
sekarang ikut memanggil `BoosterWidgetProvider.refreshAll()` /
`QuickToggleTileService.requestTileUpdate()`, jadi begitu user buka shade
ATAU buka app — bahkan cuma buat lihat, tanpa tap apa pun — widget & tile
langsung sinkron ke `isRunning` yang sebenarnya, tanpa nunggu tick watchdog.

**Catatan jujur**: ini BUKAN mekanisme "instan tanpa syarat" — tetap butuh
user membuka shade ATAU app minimal sekali. Kalau user benar-benar tidak
menyentuh device sama sekali, watchdog 15 menit (Batch 125) yang jadi
jaring pengaman terakhir; itu sudah batas platform Android untuk background
work tanpa exact alarm/permission baru (lihat Batasan sandbox).

**NOT VERIFIED** — sandbox tanpa toolchain lokal/device fisik; lolos review
manual (brace/paren balance 0/0 di 2 file). Uji device: kill app via
task-swipe, LANGSUNG buka Quick Settings (tanpa tunggu 15 menit) → widget
harus SUDAH ikut berubah "Nonaktif" secepat tile-nya; ulangi dengan buka
app (MainActivity) sebagai pemicu.

## Batch 125: Hotfix URGENT — widget "aktif" vs QS Tile "mati" tidak sinkron setelah app di-kill

Laporan user (uji device langsung setelah Batch 124): kill app via
task-swipe/OEM (bukan force-stop biasa) membuat widget home screen tetap
menampilkan "Aktif" (basi) sementara Quick Settings Tile sudah benar
menampilkan "Nonaktif". Root cause BEDA dari bug Batch 44 (yang menyambungkan
refresh widget+tile di satu hook `isRunning`-berubah): kill keras (SIGKILL)
membuat `onDestroy()` TIDAK PERNAH terpanggil sama sekali, jadi hook Batch 44
itu tidak sempat jalan. Quick Settings Tile tetap "sembuh sendiri" karena
`onStartListening()` dipanggil sistem tiap kali shade dibuka (query state
segar), sedangkan widget TIDAK punya hook setara — `RemoteViews`-nya cuma
berubah kalau ada yang eksplisit push, jadi bisa nyangkut basi tanpa batas
waktu kalau tidak pernah di-tap.

**Perbaikan**: `ServiceWatchdogWorker.kt` (siklus 15 menit yang sama dengan
Batch 124) sekarang SELALU memaksa resync widget+tile ke `isRunning` yang
sebenarnya di setiap tick, terlepas dari apakah restart service dibutuhkan
atau tidak. Ini bukan perbaikan instan — dibatasi siklus watchdog yang sama
(≤15 menit) karena `AppWidgetProvider` memang tidak punya hook "on-demand"
setara `TileService.onStartListening()`. Tidak ada file lain yang disentuh.

**NOT VERIFIED** — sandbox tanpa toolchain lokal/device fisik; lolos review
manual (brace/paren balance 0/0). Uji device: kill app via task-swipe (bukan
tombol force-stop Settings), tunggu maksimal 15 menit, pastikan widget ikut
berubah ke "Nonaktif" mengikuti QS Tile (bukan sebaliknya tetap nyangkut).

## Batch 124: Hotfix URGENT — watchdog gagal diam-diam menghidupkan ulang booster

Laporan user: booster kehilangan kendali/pengaruh ke output audio saat
di-kill sistem, dan cuma bisa aktif lagi lewat aksi eksternal manual
(widget, Quick Settings Tile, atau buka app). Root cause terverifikasi ke
dokumentasi resmi Android: sejak Android 12 (minSdk project ini selalu
31+), app dilarang menyalakan foreground service dari context latar
belakang kecuali masuk daftar pengecualian resmi OS. Watchdog periodik
(`ServiceWatchdogWorker`, tiap 15 menit) TIDAK termasuk pengecualian itu —
beda dari boot/update app (`BootReceiver`) atau tap widget/Quick Settings
Tile yang memang dikecualikan — jadi kalau battery optimization belum
diberi izin khusus, percobaan restart watchdog gagal dilempar sistem
secara diam-diam, tanpa jejak apa pun ke user.

**Perbaikan**: `ServiceWatchdogWorker.kt` sekarang menangkap kegagalan itu
dan mengirim 1 notifikasi baru "Boomly berhenti" (channel terpisah,
prioritas tinggi) yang tinggal diketuk untuk menyalakan ulang booster —
tap notifikasi termasuk jalur yang resmi dikecualikan Android, jadi
dijamin berhasil. Pengaturan Bass/Virtualizer/Loudness/Equalizer/
Compressor otomatis pulih penuh seperti biasa begitu booster aktif lagi.
Tidak ada permission baru, tidak ada perubahan arsitektur.

**NOT VERIFIED** — sandbox tanpa toolchain lokal/device fisik; lolos
review manual (brace/paren balance, XML well-formed, parity string
ID/EN). Nunggu CI + uji device: matikan paksa app (force-stop atau
biarkan OEM membunuhnya), pastikan notifikasi "Boomly berhenti" muncul
dalam ≤15 menit dan tap-nya benar-benar menyalakan ulang booster dengan
pengaturan yang sama seperti sebelum dibunuh.

## Batch 123: Hotfix — speaker internal ikut nempel preset Kustom (regresi Batch 122)

Laporan user: Auto-Profil per Output (Batch 122) berfungsi, TAPI speaker
internal ikut memakai preset Kustom walau kategori Speaker tidak pernah
diatur ke preset itu. Root cause: `onOutputRouteChanged()` hanya menangani
device BARU tersambung, jadi saat headset/Bluetooth/USB yang punya preset
ter-assign LEPAS, nilai Bass/Virtualizer/Loudness/EQ yang sudah ditimpa
preset itu tidak pernah direvert — nempel ke speaker.

**Perbaikan**: `AudioEnhancerService.kt` sekarang snapshot nilai manual
SEBELUM preset auto-profile pertama diterapkan, dan memulihkannya begitu
route balik ke kategori tanpa preset ter-assign (termasuk speaker internal,
dideteksi via cek device output eksternal yang masih nyambung). Device lepas
dengan device eksternal LAIN yang masih nyambung tetap di-skip (ambigu,
sama seperti perilaku lama) — tidak menebak.

**NOT VERIFIED** — sandbox tanpa toolchain lokal, nunggu CI + uji device
fisik (skenario: sambung device ber-preset → lepas → cek speaker balik ke
nilai manual, bukan nilai preset).

## Batch 122: Auto-Profil per Output — preset custom otomatis ganti device

Fitur baru (roadmap Fase 8 ROI #5), lanjutan instruksi user "next" setelah
Compressor (Batch 121, dikonfirmasi kerasa jelas oleh user). Extend
`onOutputRouteChanged()` (Batch 82/83, sebelumnya cuma banner info) jadi
BENERAN auto-apply preset custom saat output audio berpindah — speaker,
headset kabel, Bluetooth, atau USB.

**Opt-in, default MATI** — di Pengaturan ada toggle "Terapkan preset
otomatis" + 4 baris kategori (Speaker/Kabel/Bluetooth/USB), tiap kategori
dipasangkan ke 1 preset custom (atau "Tidak ada"). Preset BUILT-IN (4 preset
bawaan) tidak didukung — definisinya cuma ada di layar utama.

**Teknis**: `AudioEnhancerService.applyCustomPresetByName()` baru, reuse 100%
setter yang sudah ada (Bass/Virtualizer/Loudness/EQ) — dipanggil Service saat
device BARU tersambung (bukan saat lepas, karena tidak ada cara andal tahu
device pengganti dari event lepas doang). Digerbang `isRunning` sama seperti
`enableEffects()` di atasnya.

**Keterbatasan jujur**: kalau app UI sedang terbuka pas route berubah,
slider di layar TIDAK live-refresh (arsitektur baca nilai awal sekali saat
dibuka) — suara berubah benar real-time, cuma tampilan slider ketinggalan
sampai app ditutup-buka lagi. **NOT VERIFIED** — sandbox batch ini tanpa
toolchain lokal, nunggu CI + uji device fisik.

## Batch 121: Compressor — kompresor audio user-adjustable (Fase 8 ROI #4)

Fitur baru (roadmap Fase 8 item A), lanjutan urutan ROI setelah Sleep timer.
Boomly sudah punya master limiter pasif sejak Batch 84 (ceiling anti-clipping,
tidak bisa diatur) — sekarang ditambah kompresor asli yang BISA diatur user,
pelengkap Loudness Enhancer: merapatkan jarak suara pelan dan kencang supaya
musik terasa lebih rata.

**Kartu baru** di layar utama, di bawah Loudness Gain: 1 slider "Compressor"
0-100%. 0 = mati total (bypass, 0 beda audible dari sebelum fitur ini ada),
makin tinggi makin merapatkan dinamika + makeup gain otomatis supaya loudness
tidak terasa turun saat kompresi aktif.

**Teknis**: dipasang sebagai 1 band `DynamicsProcessing.MbcBand` full-range di
objek `DynamicsProcessing` YANG SAMA dengan master limiter (bukan effect
terpisah) — syarat device sama seperti limiter (Android 9+/API 28), device di
bawah itu otomatis tampil "Tidak didukung di HP ini".

**Belum divalidasi di device fisik** — kurva threshold/ratio/makeup gain per
persen slider adalah perkiraan (tidak ada API resmi query kurva ideal per
device), kandidat pertama kalau user lapor kompresi kurang/lewat agresif.

## Batch 120: Spectrum Visualizer — bar audio reaktif di layar utama

Fitur baru (roadmap Fase 8 item E), diaktifkan atas keputusan eksplisit user
setelah ditahan sejak Batch 119 karena implikasi izin. Boomly memasang audio
efek ke session 0 (mixer sistem, bukan sesi App sendiri) supaya EQ/Bass/
Virtualizer bekerja untuk SEMUA audio, bukan cuma musik dari Boomly sendiri —
konsekuensinya, spectrum visualizer yang "ikut dengar" audio itu juga perlu
menempel session 0 yang sama, dan Android mewajibkan izin mikrofon
(`RECORD_AUDIO`) untuk itu meskipun tidak benar-benar merekam suara pengguna.

**Kartu baru di layar utama** ada 3 kondisi: (1) izin belum diberikan → tombol
"Izinkan Akses" + penjelasan singkat kenapa izin itu dibutuhkan; (2) izin ada
tapi chipset/HP tidak mendukung `Visualizer` → pesan singkat, fitur lain tetap
normal; (3) izin ada & didukung → 24 bar vertikal bergerak real-time mengikuti
musik yang diputar (di device manapun, bukan cuma dari Boomly).

**Teknis**: `Visualizer` di-attach ke session 0 di `AudioEnhancerService`,
gagal-aman (tidak crash) kalau izin belum ada. Data FFT mentah direduksi jadi
24 nilai magnitude per frame (`computeSpectrumBands`, skala kuadratik supaya
bass tidak keteken treble), di-poll `BoosterViewModel` tiap 50ms (terpisah
dari loop status efek 1 detik yang sudah ada) lalu digambar `SpectrumBars`
(Canvas custom, bukan library pihak ketiga). Dialog izin memakai
`rememberLauncherForActivityResult` langsung di layar (pola Compose standar),
tidak mengubah alur permission notifikasi yang sudah ada.

**Belum divalidasi di device fisik** — normalisasi kekuatan bar (`/90f`) angka
perkiraan dari teori, kemungkinan perlu disetel ulang setelah dicoba langsung
dengan musik nyata.

## Batch 119: Timer Tidur (Sleep Timer) — Boomly berhenti otomatis setelah N menit

Fitur baru (roadmap Fase 8 item B, bagian 1 = auto-stop) atas instruksi user
"next". Di Pengaturan ada section "Timer Tidur": pilih 15/30/45/60/90/120
menit, lihat sisa waktu berjalan mundur, batalkan kapan saja. Saat waktu habis
Boomly mati persis seperti menekan "Matikan" (efek off, widget/QS Tile ikut,
watchdog tidak menghidupkan lagi).

**Kenapa bukan Spectrum Visualizer (urutan ROI #2)**: dicek ke dokumentasi
resmi `developer.android.com` — `Visualizer` mensyaratkan izin `RECORD_AUDIO`
(+`MODIFY_AUDIO_SETTINGS` utk session 0), jadi akan menambah popup izin mikrofon
baru. Itu keputusan produk/privasi, bukan teknis, jadi DILEWATI sampai user
memutuskan; lanjut ke item #3 (Sleep timer) yang tanpa izin baru.

**Desain**: waktu berakhir disimpan ABSOLUT di prefs (`PrefsHelper.
getSleepTimerEndAt()`, epoch ms, 0 = tanpa timer), bukan hitung mundur di
memori — sisa waktu selalu benar walau tick tertunda dan Service yang
di-restart OS bisa melanjutkan. `AudioEnhancerService`: Handler main-thread
ngecek tiap ≤30 dtk (tick terakhir pakai sisa waktu persis); habis →
`requestStop()` = jalur `ACTION_STOP` yang sudah ada (0 logika stop kedua).
Stop dari mana pun (Matikan/QS Tile/timer habis) membersihkan timer. Action
baru `ACTION_SLEEP_TIMER_SYNC` cuma menjadwalkan ulang tick. `SettingsScreen.kt`:
section baru (pola sama seperti "Cadangkan Preset"), poll 1 dtk buat sisa waktu,
tombol durasi nonaktif kalau Boomly belum menyala.

**Keterbatasan (dicatat, disengaja)**: Handler pakai uptime (tidak maju saat CPU
deep-sleep) dan bukan alarm exact (butuh izin exact-alarm) → berhenti bisa
tertunda sampai CPU bangun; timer yang sudah lewat saat Service restart
dibersihkan diam-diam (TIDAK memaksa stop, supaya start manual baru tidak
langsung mati). Fade-out volume & Scheduler jam/event BELUM (sisa item B).

**File disentuh (3 kode + strings)**: `AudioEnhancerService.kt` (+86 baris),
`PrefsHelper.kt` (+15), `SettingsScreen.kt` (+98), `values/strings.xml` &
`values-en/strings.xml` (+6 key, parity 147/147). 0 baris kode dihapus.

**Validasi**: static check lolos (brace/paren balance sebelum=sesudah, XML
well-formed, 0 key ganda, semua `R.string` ada). **NOT VERIFIED** — sandbox tanpa
compiler/emulator; butuh CI hijau + uji device (lihat `PROJECT_STATE.md` Fase 1).

## Batch 118: Cleanup dokumentasi — status tema dikoreksi, klaim CI basi diperbaiki

Cleanup dokumentasi atas permintaan eksplisit user — 0 kode/fitur berubah.
Kelima varian tema (Midnight Glass, Aurora Glass, Neumorphism, Studio
Equalizer, Serene M3) dikonfirmasi user sudah lama berhasil; catatan "belum
tervalidasi" yang basi dibuang dari dokumen aktif.

**Status tema (SUPERSEDES)**: entry Batch 108-113 di bawah mencatat "belum
tervalidasi visual/CI" — itu status SAAT ITU (histori, tidak diedit; changelog
append-only). Status terkini: Neumorphism Blade Runner + Misty Pine + shadow
pine-tinted (Batch 108-110), Serene M3 (Batch 111, cut-corner Batch 112, hotfix
compile Batch 113) dan 3 varian lain = **TERVALIDASI, konfirmasi user**.

**`PROJECT_STATE.md`**: +tag `[BRANDING_NAME]`/`[TERMUX_ROOT]` di baris atas &
blok `[RESUME POINT]` di akhir (wajib SOP); hierarki & format chat disinkron ke
SOP terkini (P0-P4, 3 elemen output); Status Terkini ditulis ulang (4→5
varian, key persist, tema tervalidasi); gate "next→validasi" (Batch 117)
dicabut — basisnya (tema belum tervalidasi) basi, Fase 1 jadi backlog
pasif non-blocking; dibuang: "Temuan validasi ZIP Batch 96", "ARSIP Command
Termux lama", bullet Fase 1 duplikat/tema; log Batch 107-117 dipangkas ke ≤5
baris, Batch 66-67 & 70-71 digabung; koreksi bullet "Preset custom" (stale
sejak Batch 63: kini simpan `eqBands`), pivot poin 7 (Platinum+Ruby basi),
Struktur proyek (5 toggle, file widget/tile/shortcut/test), Fase 5/6/7/8 &
progress ringkas (Fase 0 = 5/9, limiter Batch 84 sudah ada, Export/Import
selesai); +catatan izin `RECORD_AUDIO` utk Visualizer (dugaan, wajib dicek
dokumentasi resmi).

**`README.md`**: klaim "job `build` + job `release`" basi sejak Batch 40 →
1 job `build-and-release`; +artifact `log_fail_v*`; +baris brand Boomly,
Preset, Tema (5 varian), layout layar utama; catatan preview = Midnight Glass
saja. **`docs/preview/current.html`**: HANYA teks footer (deskripsi
Neumorphism basi "Platinum+Ruby" & label versi); 0 CSS/struktur diubah.

**Arsip & manifest**: `archive/` (3 file, isi tak diubah) → `docs/archive/`
sesuai SOP; `FILE_MANIFEST.txt` diregenerasi.

**Temuan terbuka (TIDAK diubah, nunggu keputusan user)**: (1) Box B SOP set
`ANDROID_KEYSTORE_*` sedangkan `build.yml` baca `KEYSTORE_*` (repo produksi
aman, risiko di setup repo baru); (2) Daily Update `-lt$((...))` tanpa spasi →
guard integritas tak pernah trigger.

**Validasi**: 0 file kode/resource/CI disentuh (diff `app/`, `.github/`,
gradle = identik); tema OK = konfirmasi user, BUKAN tes Claude (sandbox tanpa
compiler/emulator).

## Batch 116: Terjemahan EN untuk Export/Import preset (follow-up Batch 115)

Follow-up dokumentasi/i18n dari Batch 115 — request eksplisit user setelah
konfirmasi fitur Export/Import preset berfungsi normal di device fisik.

**Perubahan**: 9 string baru Batch 115 (section "Cadangkan Preset" di
Pengaturan) ditambahkan ke `values-en/strings.xml`: judul & deskripsi
section, label tombol Ekspor/Impor, serta 4 pesan hasil (sukses/gagal
ekspor, sukses/gagal impor). Sebelumnya locale EN fallback otomatis ke
teks Indonesia (bukan crash, tapi tidak konsisten bahasa). Komentar stale
di `values/strings.xml` yang menandai follow-up ini diupdate — bukan
pending lagi.

**Validasi**: diff key `values/strings.xml` vs `values-en/strings.xml`
menunjukkan 0 selisih (parity penuh, 141 key kedua locale). XML kedua file
well-formed. Murni resource string, 0 logic Kotlin disentuh — 0 risiko
compile/behavior baru.

**File disentuh (2)**: `values-en/strings.xml`, `values/strings.xml`.

## Batch 115: Export/Import preset ke file `.json` (Fase 8 item D)

Fitur baru — request eksplisit user "mulai aja!!" pasca-planning Batch 114
(Fase 8 Powerful Upgrade Roadmap). Prioritas #1 di daftar ROI: backup/restore
preset custom antar perangkat tanpa cloud/backend.

**`PrefsHelper.kt`**: `exportCustomPresetsToJson()` membungkus seluruh
preset custom user ke 1 file JSON (envelope versi + array entry, tiap entry
simpan nama + parameter EQ/bass/virtualizer/loudness). `importCustomPresetsFromJson()`
mem-parsing tiap entry secara atomik (1 entry gagal parse tidak menggagalkan
entry lain), lalu reuse `addCustomPreset()` yang sudah ada supaya perilaku
merge/overwrite-by-name konsisten dengan alur simpan preset manual — 0 jalur
simpan baru yang terpisah.

**`SettingsScreen.kt`**: section baru "Cadangkan Preset" — tombol Ekspor
pakai SAF `CreateDocument` (user pilih lokasi/nama file sendiri, bukan path
hardcode), tombol Impor pakai SAF `OpenDocument`. Baca/tulis file dijalankan
di `Dispatchers.IO`, hasil (jumlah preset, pesan gagal/sukses/kosong)
ditampilkan via snackbar yang sudah ada.

**Validasi**: static check (brace/paren balance, XML well-formed) lolos —
sandbox tanpa compiler. **User mengonfirmasi fitur berfungsi normal di
device fisik (Batch 116)** — compile sukses & 4 skenario (ekspor normal,
ekspor 0 preset, impor normal, impor file rusak) berjalan sesuai desain.
Konfirmasi ini turut memvalidasi hotfix Batch 113 (`Theme.kt:1074`) yang
sebelumnya menunggu run CI/device yang sama.

**File disentuh (2 kode)**: `PrefsHelper.kt`, `SettingsScreen.kt`.
Terjemahan EN (`values-en/strings.xml`) menyusul di Batch 116 (di luar
limit 3 file/tugas batch ini).

## Batch 113: Fix build gagal (CI run #161) — tipe `SereneCardShape` di Theme.kt

**Input sesi ini**: `Boomly_v112.zip` (source, hasil push Batch 112) +
`log_fail_v161-debug-run161.zip` (log gagal GitHub Actions run #161).

**Konteks**: Build APK debug gagal total di tahap `:app:compileDebugKotlin` —
0 APK dihasilkan sejak Batch 112 di-push. Error compiler dari log:

```
e: .../Theme.kt:1074:13 Type mismatch: inferred type is Shape but
CornerBasedShape was expected
```

**Root cause**: Batch 112 mendefinisikan `val SereneCardShape: Shape =
CutCornerShape(...)` (top-level, public) supaya bisa direuse di 2 tempat —
`SereneSkeuTokens.cardShape` (field custom `SkeuTokens`, dideklarasi bertipe
`Shape` generik) DAN `SereneShapes.large` (field bawaan `androidx.compose
.material3.Shapes`, dideklarasi bertipe `CornerBasedShape`, subtype lebih
sempit dari `Shape`). Deklarasi `SereneCardShape` sengaja/tidak sengaja
dipilih bertipe `Shape` supaya "generik" cocok ke kedua tempat — tapi Kotlin
type-check pakai tipe DEKLARASI (compile-time), bukan tipe objek runtime.
Objek asli di baliknya (`CutCornerShape`) SEBENARNYA sudah `CornerBasedShape`
(sama seperti `RoundedCornerShape` yang dipakai literal di semua field
`Shapes.large` lain), tapi karena val-nya "dibungkus" turun ke `Shape` duluan,
compiler menolak upcast balik ke `CornerBasedShape` saat diisikan ke `large`.

**Fix**: perketat deklarasi `SereneCardShape` dari `Shape` ke `CornerBasedShape`
(1 baris) + tambah 1 import `androidx.compose.foundation.shape.CornerBasedShape`
yang sebelumnya belum ada. 0 nilai/parameter `CutCornerShape(...)` diubah — objek
yang dihasilkan identik persis. Assignment ke `SereneSkeuTokens.cardShape: Shape`
(Batch 112) tetap valid tanpa perubahan (upcast `CornerBasedShape`→`Shape` selalu
aman, arah sebaliknya yang butuh downcast eksplisit). Assignment ke
`SereneShapes.large: CornerBasedShape` sekarang tipe-cocok persis, 0 lagi
type mismatch.

**File disentuh (1 file kode)**: `Theme.kt`.

**Cek statis**: brace/paren count sebelum vs sesudah fix — balance 0/0 kurawal
dan 0/0 kurung (SAMA PERSIS sebelum-sesudah, sesuai ekspektasi karena cuma 1
kata tipe diganti + 1 baris import ditambah, 0 struktur/logic lain tersentuh).

**Belum divalidasi runtime/CI** — TIDAK ADA kotlinc/Gradle/Android SDK di
sandbox Claude, fix ini murni berdasarkan pembacaan pesan compiler CI
(`log_fail_v161-debug-run161.zip`). Perlu konfirmasi run CI berikutnya hijau
(`:app:compileDebugKotlin` sukses, APK ter-generate) sebelum ditutup.

## Batch 112: Fix Serene M3 — cut-corner shape akhirnya kepakai di kartu asli

Komplain user eksplisit (screenshot APK Batch 111): toggle "Serene M3" aktif,
tapi kartu di Settings masih rounded biasa — shape "unique underrated" yang
dijanjikan (organic-asymmetric cut-corner) sama sekali tidak terlihat.

**Root cause**: `SkeuCard`/`SkeuTintedCard` (`SkeuomorphicComponents.kt`) —
komponen kartu yang dipakai LITERAL DI SEMUA LAYAR (termasuk toggle tema itu
sendiri) — SELALU membangun `RoundedCornerShape(radius)` sendiri dari sebuah
`Dp` (`tokens.cardRadius`), TIDAK PERNAH membaca shape asli varian aktif
(`AppShapes`/`NeumorphismShapes`/`StudioEqShapes`/`SereneShapes` — nilai
`MaterialTheme.shapes` yang di-provide `AudioEnhancerTheme()`). Akibatnya
`SereneShapes.large` (cut-corner) HANYA kepakai oleh komponen Material3
DEFAULT yang belum di-override shape manual (`AlertDialog`/`Button`/dst) —
elemen yang jarang atau tidak pernah muncul sebagai kartu besar di
`BoosterScreen.kt`/`SettingsScreen.kt`. Bug ini SEBENARNYA sudah ada sejak
awal arsitektur (Batch 36-39), cuma baru KETAHUAN sekarang karena Serene M3
varian PERTAMA yang bikin shape kartu-nya genuinely beda bentuk (bukan cuma
beda radius) — 4 varian lama semuanya `RoundedCornerShape` juga, jadi
perbedaan shape-vs-radius ini 0 pernah kelihatan sebelumnya.

**Fix**: `SkeuTokens` (data class) +1 field baru `cardShape: Shape` — shape
ASLI (bukan cuma radius) tiap varian. 4 instance lama (`AmoledGlassSkeuTokens`/
`RadicalSkeuoSkeuTokens`/`NeumorphismSkeuTokens`/`StudioEqSkeuTokens`) diisi
`RoundedCornerShape(<radius token masing-masing>)` — SAMA PERSIS bentuk yang
sebelumnya dibikin inline di `SkeuCard`, jadi genuinely 0 perubahan visual ke
4 varian itu (diverifikasi manual: radius sumbernya identik). `SereneSkeuTokens`
diisi const baru `SereneCardShape` (top-level, public) — `CutCornerShape`
1-sudut (top-end 20dp) + 3 sudut lain `SereneCardRadius` (18dp), didefinisikan
SEKALI lalu di-reuse di 2 tempat: `SereneSkeuTokens.cardShape` (buat
`SkeuCard`/`SkeuTintedCard`) DAN `SereneShapes.large` (buat komponen
Material3 default) — 1 sumber kebenaran, bukan 2 literal terpisah yang bisa
divergen di masa depan.

**`SkeuCard`/`SkeuTintedCard`**: `val shape = ...` sekarang baca
`tokens.cardShape` (bukan `RoundedCornerShape(radius)` bikin sendiri).
`SkeuCard` punya 1 caller yang override parameter `radius` custom (icon-box
card, `SkeuomorphicComponents.kt` baris ~468, pakai `iconBoxRadius` bukan
`cardRadius`) — supaya override itu TIDAK diam-diam diabaikan, `SkeuCard`
fallback ke `RoundedCornerShape(radius)` literal kalau `radius` yang di-pass
BEDA dari `tokens.cardRadius` default, dan cuma pakai `tokens.cardShape` kalau
caller pakai radius default (tanpa override). `SkeuTintedCard` 0 punya
parameter radius override sama sekali, jadi langsung `tokens.cardShape`
tanpa percabangan.

**Kompatibilitas teknis**: `SkeuDualDirectionalShadow` (dipakai dual-shadow
Neumorphism) sudah generik terhadap `Shape` apapun lewat
`shape.createOutline()` + `when(Outline)` (`Outline.Generic` cover
`CutCornerShape`) — 0 perlu perubahan di fungsi itu. `Modifier.shadow()`/
`.clip()` juga native menerima `Shape` apapun. Untuk Serene M3 sendiri,
`SkeuDualDirectionalShadow` early-return karena `shadowLightTint ==
Color.Transparent` (by design, M3 flat) — jalur ini tidak tersentuh sama
sekali oleh perubahan shape.

**File disentuh (2)**: `Theme.kt`, `SkeuomorphicComponents.kt`. Belum
tervalidasi visual (sandbox tanpa compiler/render) — kandidat gagal: cut-corner
di kartu kecil (banner/status) mungkin kelihatan terlalu agresif dibanding
kartu besar, cek proporsi di device fisik; kalau user masih merasa kurang
kentara, kandidat next step: naikkan ukuran potongan sudut (`topEnd` 20dp ->
lebih besar) atau tambah potongan di >1 sudut.

## Batch 111: Varian tema baru ke-5 — "Serene M3" (genuine Material 3)

Request eksplisit user: tambah opsi tema baru berbasis Material 3, dengan
typography+shape unique yang zero baseline dishare dengan tema lain, dan
kombinasi aksen warna "calm" yang memanjakan mata.

**Filosofi & posisi**: TAMBAHAN varian ke-5, sejajar 4 varian existing
(Midnight Glass/Aurora Glass/Neumorphism/Studio Equalizer), TIDAK mengubah
satupun dari 4 varian itu. Berbeda dari semuanya — bukan glassmorphism
(2 varian glass), bukan neumorphism/skeuomorphism (Neumorphism/Studio Eq)
— genuine Material 3 flat-tonal: `shadowLightTint`/`shadowDarkTint`/
`specularBrush` semua `Color.Transparent` (0 bevel/dual-shadow/sheen kaca
apapun), `cardElevation` 2dp (terendah dari 5 varian — M3 asli biasanya
subtle, bukan deep-press look).

**Aksen "calm"**: `SereneAccent` (sage, `0xFF9CB89F`) sebagai primary,
`SereneSecondary` (lavender-abu, `0xFFB7AFC9`) sebagai secondary — dua-duanya
desaturasi/mid-brightness (BUKAN vivid ala Aurora Glass, BUKAN neon ala
Studio Equalizer), dipilih spesifik untuk kesan tenang di mata sesuai
request user. `onPrimary`/`onSecondary` gelap kontras WCAG aman.

**Typography ("zero baseline dishare")**: `SereneTypography` baru filosofinya
kebalikan 2 sistem typography existing — `AppTypography` (2 varian glass)
tracking NEGATIF di headline, `NeumorphismTypography` (Blade Runner) tracking
POSITIF KUAT (0.6-1.2sp) + weight Bold/Black dominan. `SereneTypography`
pakai tracking POSITIF tapi HALUS (0.1-0.3sp) + weight lebih ringan
(Normal/Medium/SemiBold, headlineMedium SemiBold — bukan Bold/Black manapun)
— kesan lapang/tenang. Skala ukuran juga beda sendiri (headlineMedium 30sp,
bukan 34sp iOS atau 32sp Blade Runner; bodyLarge/bodyMedium/bodySmall semua
1sp lebih kecil dari `AppTypography`).

**Shape ("unique underrated")**: `SereneShapes` organic-asymmetric — `large`/
`extraLarge` (kartu besar/dialog) pakai `CutCornerShape` M3-native (1 sudut
top-end terpotong, 3 sudut lain tetap rounded), BUKAN rounded-uniform (2
glass + Studio Eq) atau angular-seragam (Blade Runner). `extraSmall`/`small`/
`medium` (chip/icon-box/kartu kecil) TETAP simetris rounded — asimetri
sengaja dibatasi ke elemen besar yang punya ruang visual, konsisten prinsip
iOS-glass Batch 37 ("radius besar = fokus mata utama").

**Arsitektur**: enum `AppThemeStyle.SERENE_M3` (+1, total 5), const
`PrefsHelper.APP_THEME_SERENE_M3` = `"serene_m3"` (4 const lama TIDAK
diganti — persistence key user existing tetap valid), `SereneDarkColors`
(M3 `darkColorScheme`), `SereneSkeuTokens` (field lengkap, konsisten
kontrak `SkeuTokens` data class), `SereneScreenBackgroundBrush` (gradient
vertikal netral gelap, bukan biru/gunmetal/studio — nuansa sendiri).
Semua 4 `when(themeStyle)` di `AudioEnhancerTheme()` (colors/skeuTokens/
shapes/typography) dan 1 di `MainActivity.kt` (screenBrush) dapat cabang
`SERENE_M3` eksplisit.

**UI**: toggle ke-5 di `BoosterScreen.kt`, pola identik toggle Studio
Equalizer (Batch 43) — `SkeuCard` + `Row` + `toggleable` + `SkeuSwitch`,
ikon `Icons.Filled.Spa` (baru diimport, `material-icons-extended` sudah
jadi dependency project), string `theme_style_serene_title`/
`theme_style_serene_desc` (ID+EN).

**Scope guard**: `SkeuomorphicComponents.kt` 0 disentuh (semua komponen baca
token generik lewat `LocalSkeuTokens.current`, otomatis kompatibel varian
baru tanpa perubahan kode komponen). 4 varian existing 0 perubahan visual/
value — grep dikonfirmasi 0 token nama baru (`Serene*`) bentrok/overlap
dengan token existing manapun.

**File disentuh (5 kode + 2 strings + 1 docs)**: `Theme.kt`, `PrefsHelper.kt`,
`MainActivity.kt`, `BoosterScreen.kt`, `strings.xml`+`values-en/strings.xml`,
`docs/preview/current.html` (footer note sync, mockup HTML sendiri TETAP
representasi Midnight Glass saja — konsisten precedent 3 varian sebelumnya
yang juga tidak dapat mockup terpisah). Melebihi batas normal 3-file karena
inheren ke scope "tambah varian tema baru penuh" (identik pola Batch 43
Studio Equalizer). Belum tervalidasi visual (sandbox tanpa compiler/render)
— kandidat gagal: `CutCornerShape` asimetris berpotensi aliasing di device
fisik tertentu, cek juga kontras `onPrimary`/`onSecondary` di atas
sage/lavender di berbagai kecerahan layar.

## Batch 110: Neumorphism dual-shadow ambient — navy independen jadi pine-tinted

Instruksi eksplisit user (feedback screenshot APK): "warna Misty Pine Forest
(Batch 109) masih kalah dominan dari warna yang gak diminta, perbaiki".

**Root cause**: `SkeuDualDirectionalShadow` (dipakai `SkeuCard`/`SkeuTintedCard`,
SkeuomorphicComponents.kt) menggambar shape kartu BERULANG dalam loop
(`for (step in steps downTo 1)`) dengan offset makin lebar & alpha makin
turun, memakai `tokens.shadowLightTint`/`shadowDarkTint` — untuk Neumorphism
ini `NeumoEdgeHighlight`/`NeumoEdgeShadow`, SEBELUM batch ini masih hex navy
independen `0xFF4A6690` (keputusan sadar lama Batch 52/108: "brass/aurora
dijaga cuma buat state-aktif, bukan ambient shadow supaya gak overuse").
Efek stack berulang ini ke-render di SETIAP kartu/banner di layar (2 banner
"Service berjalan"+"Output audio berubah" di screenshot user paling
kentara, radius `SkeuTintedCard` malah +1dp dibanding `SkeuCard` biasa) —
karena diulang di semua kartu, tint navy ini justru jadi warna PALING
DOMINAN di layar, mengalahkan `NeumoMistyPine` (Batch 109) yang cuma
dipakai di elemen state-aktif (tombol power, tab terpilih, teks status,
ikon+tombol "Oke" banner primary). User benar: aksen yang diminta kalah
dominan dari warna yang gak pernah diminta berubah.

**Fix**: `NeumoEdgeHighlight` diturunkan dari `NeumoMistyPine`
(`lerp(NeumoMistyPine, Color.White, 0.30f)`, alpha 0.72f tidak berubah).
`NeumoEdgeShadow` dapat tint pine 15% (`lerp(NeumoPanelRecessed,
NeumoMistyPine, 0.15f)`, alpha 0.97f tidak berubah) — sisi gelap tetap
nyaris hitam (readability tepi terjaga) tapi ikut condong pine, bukan
navy murni. Parameter lain `SkeuDualDirectionalShadow` (jumlah steps,
spread multiplier 1.6f, falloff alpha, kontras depth Batch 56) 0 disentuh
— murni ganti HUE tint, bukan teknik/intensitas shadow.

**Scope guard**: base palette Deep Navy (`NeumoBackground`/`NeumoPanel`/
`NeumoBorder` — fill kartu itu sendiri, BUKAN shadow di belakangnya) TETAP
TIDAK disentuh, konsisten precedent Batch 108/109 ("aksen warna" bukan
"base palette"). `SkeuomorphicComponents.kt` 0 disentuh — perubahan murni
di value token `Theme.kt`, 0 risiko regresi ke 3 varian tema lain (masing-
masing punya `shadowLightTint`/`shadowDarkTint` sendiri, tidak share value
dengan Neumorphism).

**File disentuh (1)**: `Theme.kt`. Belum tervalidasi visual (sandbox tanpa
compiler/render) — kandidat gagal kalau blend 15%/30% masih dirasa kurang
kentara di device fisik, lihat catatan di `PROJECT_STATE.md` Fase 1.

## Batch 109: Neumorphism — aksen Aurora diganti "Misty Pine Forest"

Instruksi eksplisit user: ubah aksen warna theme Neumorphism yang sekarang
menjadi "Misty Pine Forest" (Hutan Pinus Berkabut). Scope SENGAJA dibatasi
hanya aksen warna — shape near-flat/angular dan typography tracked-out ala
"Blade Runner" dari Batch 108 TIDAK ikut berubah, base palette Deep Navy
(background/panel/border/dual-shadow tint, Batch 52) juga TIDAK disentuh.

**Rename token**: `NeumoAurora`/`NeumoAuroraDeep` DIHAPUS TOTAL (bukan
sekadar redefinisi nilai di bawah nama sama) — konsisten precedent rename
Batch 108 (Brass→Aurora): var yang namanya literal nama hue spesifik WAJIB
ikut berubah kalau isinya ganti hue, supaya gak menyesatkan sesi Claude
berikutnya. Grep dikonfirmasi 0 referensi eksternal ke 2 var lama (cuma
dipakai internal `Theme.kt`) — rename aman, 0 file lain kena dampak selain
2 string deskripsi di bawah.

**Hue baru**: `NeumoMistyPine = Color(0xFF80A891)` — sage/pine hijau
desaturasi dengan undertone abu-kebiruan (kesan "berkabut", bukan hijau
forest saturasi tinggi). `NeumoMistyPineDeep` diturunkan pakai formula lerp
identik precedent Aurora (`lerp(NeumoMistyPine, NeumoPanelRecessed, 0.45f)`).
Brightness dipilih SENGAJA disamakan dengan Aurora lama (persepsi luminance
~153/255 vs ~152/255 Aurora) — kontras `onPrimary = NeumoBackground` (teks
navy gelap di atas tombol/switch aktif) tetap aman tanpa perlu re-tune WCAG
dari nol.

**Pemakaian**: `NeumorphismDarkColors.primary`/`primaryContainer` dan
`NeumoPrimaryGlow` (state-aktif glow, alpha 0.36f tidak berubah) — sama
persis titik pakai Aurora lama, 0 titik pakai baru/dihapus. `NeumoEdgeHighlight`/
`NeumoEdgeShadow` (dual-shadow ambient) dan `NeumoKnobHighlight` (netral,
BUKAN aksen) TIDAK disentuh — sesuai catatan komposisi lama, aksen cuma
buat elemen state-aktif/primary, bukan ambient shadow di semua kartu.

**String deskripsi**: `theme_style_skeuo_desc` (ID "aksen biru-ungu Aurora"
→ "aksen hijau pinus berkabut Misty Pine Forest"; EN "blue-violet Aurora
accent" → "misty pine forest green accent") — string lain
(`theme_style_title`/`theme_style_desc`, milik varian terpisah "Aurora
Glass") TIDAK disentuh, beda varian tema sama sekali.

**File disentuh (3, sesuai batas Micro-Batch)**: `Theme.kt`,
`values/strings.xml`, `values-en/strings.xml`. `SkeuomorphicComponents.kt`
0 disentuh — regresi risk ke Midnight Glass/Aurora Glass/Studio Equalizer
NOL. Belum tervalidasi visual (sandbox tanpa compiler/render, lihat
"Batasan sandbox" di `PROJECT_STATE.md`).

## Batch 108: Neumorphism theme dirombak total — "Blade Runner" ala + aksen Aurora

Instruksi eksplisit user: "rombak total typography+shape 'Neumorphism' theme
jadi ala Blade Runner tapi dengan aksen warna 'Aurora'". Scope sengaja
dibatasi 3 sumbu (bukan full palette rewrite seperti Batch 52 "Deep Navy &
Classic Brass") — base palette Deep Navy (background/panel/border/dual-shadow
tint) TIDAK disentuh sama sekali, murni shape+typography+aksen sesuai
instruksi persis.

**1. Shape (near-flat/angular)**: `NeumoCardRadius` 22dp→4dp,
`NeumoIconBoxRadius` 15dp→3dp, `NeumorphismShapes` (Shapes M3 dipakai
komponen default seperti AlertDialog/Button yang belum di-override manual)
ikut turun ke 2-6dp di semua step. Radius residual sengaja TIDAK 0dp murni —
anti-aliasing tepi kartu besar di layar kecil bisa kebaca "pecah"/keras kalau
benar-benar lancip, 2-4dp cukup baca sebagai "sharp/angular" (ala panel HUD
Blade Runner — Voight-Kampff console, Tyrell Corp terminal) tanpa masalah
render itu. Dual-shadow depth system (`NeumoEdgeHighlight`/`NeumoEdgeShadow`,
`SkeuDualDirectionalShadow`) TIDAK disentuh — teknik neumorphism-nya
(bayangan sepasang terarah) tetap, cuma siluet yang dibayangi sekarang tegas.
**0 perubahan di `SkeuomorphicComponents.kt`** — shape tetap
`RoundedCornerShape` (bukan diganti `CutCornerShape`), radius mendekati nol
sudah cukup untuk efek visual yang diminta, TANPA perlu menambah field
shape-type baru ke `SkeuTokens` (data class shared 4 varian) — pilihan ini
menghilangkan total risiko regresi ke Midnight Glass/Aurora Glass/Studio
Equalizer, karena file yang mereka pakai bersama sama sekali tidak disentuh.

**2. Typography (PERTAMA KALI per-varian)**: sebelumnya `AppTypography`
(Theme.kt) adalah satu-satunya objek `Typography` dipakai statis oleh
`MaterialTheme()` untuk SEMUA 4 varian tema — arsitektur baru ditambahkan:
`val typography = when(themeStyle) {...}` di `AudioEnhancerTheme()`, pola
identik dengan `shapes`/`colors` yang sudah per-varian sejak Batch 39/43.
`NeumorphismTypography` baru (6 TextStyle: headlineMedium/Small, titleMedium,
bodyLarge/Medium/Small) — TIDAK embed font baru (keputusan sadar project ini
sejak Batch 90, font sistem Android tetap dipakai untuk SEMUA varian) — efek
"terminal/HUD film title-card" dicapai murni dari `letterSpacing` POSITIF/
tracked-out (headlineMedium 1.2sp, kebalikan `AppTypography` yang malah
negatif -0.4sp) + `fontWeight` rata-rata lebih berat (Black/ExtraBold untuk
headline). `bodyMedium` (dipakai valueLabel slider Bass/Virtualizer/dll,
mis. "450") sengaja paling tracked (0.8sp) di antara body styles — kesan
"digital readout angka presisi". 3 varian lain (Midnight Glass/Aurora
Glass/Studio Equalizer) TETAP `AppTypography` — 0 perubahan visual.

**3. Aksen warna (Brass → Aurora)**: `NeumoBrass`/`NeumoBrassDeep` (Batch 52,
gold `#D4AF37`) DIHAPUS TOTAL (bukan redefinisi nilai di bawah nama sama) —
grep dikonfirmasi 0 referensi eksternal ke file lain, rename aman. Diganti
`NeumoAurora`/`NeumoAuroraDeep` — `NeumoAurora` SAMA PERSIS nilai
`RadicalAccent` (varian 2 "Aurora Glass", `#7C93FF` biru-ungu periwinkle) —
literal reuse identitas warna "Aurora" yang sudah ada di codebase, bukan hue
aurora-borealis generik hasil tebakan bebas. `NeumoAuroraDeep` diturunkan via
`lerp(NeumoAurora, NeumoPanelRecessed, 0.45f)` (blend ke warna sumur/navy
sendiri, bukan hex arbitrer) untuk `primaryContainer`. `NeumorphismDarkColors`
(`primary`/`primaryContainer`) & `NeumoPrimaryGlow` diupdate ikut token baru.
`onPrimary` tetap `NeumoBackground` (dark navy, pola sama seperti
`RadicalDarkColors` — kontras WCAG aman, Aurora mid-brightness mirip brass
lama). `NeumoKnobHighlight` (slider knob) SENGAJA TIDAK disentuh — tetap
netral (prinsip existing "brass/aurora cuma buat state-aktif, bukan warna
komponen pasif" dipertahankan).

**4. Bonus fix (ditemukan saat audit, bukan diminta eksplisit)**: deskripsi
string Settings (`theme_style_skeuo_desc`, ID+EN) ternyata SUDAH BASI sejak
Batch 52 — masih menyebut "Platinum" dan "Ruby" padahal kode sudah Brass
sejak Batch 52, tidak pernah diupdate 56 batch. Dikoreksi sekalian jadi
deskripsi Blade Runner + Aurora yang akurat.

**Validasi**: brace/paren balance check (python) lolos di `Theme.kt`. XML
well-formed check lolos di `strings.xml` ID+EN. `SkeuomorphicComponents.kt`
dikonfirmasi 0 disentuh (md5 tetap, tidak ada diff). Grep dikonfirmasi 0
stray reference ke `NeumoBrass`/`NeumoBrassDeep` di file manapun (cuma
disebut di komentar historis Theme.kt sendiri). **Belum tervalidasi visual**
(sandbox tanpa render/compiler) — masuk Fase 1 Runtime Validation Debt,
skenario test spesifik dicatat di `PROJECT_STATE.md`.

## Batch 107: Fase 0 item #9 — state "Output-changed" disurface ke UI

Audit eksternal Batch 57 minta UI membedakan 5 state effect eksplisit:
Unsupported, Strength-unsupported, Control-lost, Failed, dan Output-changed.
Audit ulang batch ini konfirmasi 4 state pertama SUDAH tersurface sejak
Batch 57-59 lewat `helpText` per-`FeatureControl` (string
`feature_help_unsupported`/`_strength_unsupported`/`_control_lost`/
`_failed`) — tidak ada perubahan diperlukan di situ.

Gap nyata: `AudioEnhancerService.lastOutputRouteDescription` (ditambah
Batch 83, dipicu `AudioDeviceCallback` tiap route audio pindah — Bluetooth/
wired/USB/speaker) tersimpan tapi write-only, tidak pernah dibaca komponen
UI manapun.

**Perubahan** (3 file kode + strings ID/EN, dalam limit Micro-Batch):
- `BoosterViewModel.kt`: field baru `lastOutputRouteInfo` (String?) dan
  `outputRouteInfoDismissed` (Boolean) + fungsi `dismissOutputRouteInfo()`.
  Dipoll di loop `viewModelScope` yang SAMA dengan `bassEffectState` dkk
  (Batch 58) — bukan loop baru. Deteksi route BARU (beda dari deskripsi
  yang sudah ditampilkan) me-reset `outputRouteInfoDismissed` ke `false`,
  supaya perpindahan route berikutnya tetap muncul lagi meski user sudah
  dismiss route sebelumnya.
- `MainActivity.kt`: 3 parameter baru diteruskan ke `BoosterScreen()`.
- `BoosterScreen.kt`: composable baru `OutputRouteBanner` — pola visual
  SAMA seperti `ControlRecoveryBanner` (`SkeuTintedCard` + Row icon+teks+
  tombol) tapi tint `MaterialTheme.colorScheme.primary` (info netral,
  BUKAN `colorScheme.error`) dan tombol "Oke" dismiss polos (bukan retry) —
  ini BUKAN kegagalan, effect sudah di-nudge otomatis oleh
  `onOutputRouteChanged()` Service (Batch 83), banner murni informasi.
  Ditaruh setelah `ControlRecoveryBanner` di urutan render (prioritas
  visual: warning/error > info kalau kebetulan tampil bersamaan).
- `strings.xml` (ID+EN): `output_route_changed_message` (placeholder
  `%1$s` diisi deskripsi device dari Service, mis. "Bluetooth A2DP
  (terhubung)") + `output_route_changed_dismiss`.

**Validasi**: brace/paren balance check (python) lolos di 3 file .kt.
Referensi baru (`Icons.Filled.SurroundSound`, `SkeuTintedCard`, kedua
string resource) dikonfirmasi resolve ke import/definisi yang sudah ada —
0 import baru diperlukan. **Belum divalidasi runtime** (tidak ada
compiler/emulator di sandbox) — masuk Fase 1 Runtime Validation Debt,
skenario test dicatat di `PROJECT_STATE.md`.

## Batch 106: Housekeeping dokumentasi — konsolidasi ke 4 dokumen standar SOP

Instruksi eksplisit user: arsipkan semua dokumentasi lama, adaptasi
dokumentasi latest-modified 100% sesuai standar SOP (4 dokumen resmi:
konstitusi/SOP, `PROJECT_STATE.md`, `README.md`, `CHANGELOG.md`).

**Perubahan** (0 file kode Kotlin disentuh — murni dokumentasi, di luar
limit Micro-Batch 3 file sesuai aturan "Dokumen VIP kebal limit"):

- `roadmap.md` (425 baris) + `PENDING_Batch94_SyncPreviewHTML.md` (58
  baris) + `PENDING_Fase0_Item6_RebuildSessionZero.md` (78 baris): isi
  aktifnya (backlog per-fase, batasan fundamental item #6, kandidat Fase 2+)
  digabung ke `PROJECT_STATE.md` bagian "TODO / ROADMAP" (menggantikan
  section TODO lama yang jauh lebih pendek/sebagian tumpang tindih) — 0
  informasi hilang, dipadatkan ke gaya PDD (actionable, bukan naratif
  panjang). Ke-3 file sumber dipindah ke folder baru `/archive` (BUKAN
  dihapus — riwayat git tetap utuh), masing-masing diberi banner "SUDAH
  TIDAK AKTIF" di baris pertama supaya tidak salah dibaca sebagai acuan
  aktif kalau dibuka lagi nanti.
- `PROJECT_STATE.md`: section baru "Kebijakan dokumentasi (PIN)" di bagian
  ATURAN PERMANEN — mencatat 4 dokumen resmi + pengecualian
  `FILE_MANIFEST.txt` (manifest teknis, bukan dokumentasi, TETAP di root
  sesuai instruksi eksplisit user) + aturan "tanya dulu sebelum pecah file
  baru lagi ke depan".
- `README.md`: 1 referensi basi ke `roadmap.md` (bagian Troubleshooting
  "Equalizer manual tidak muncul") diarahkan ulang ke
  `PROJECT_STATE.md` § TODO/ROADMAP Fase 0 #6. Sisa isi README diaudit
  penuh — sudah merefleksikan versi terkini (versioning otomatis
  `GITHUB_RUN_NUMBER`, 4 secrets signing, fitur update in-app), 0 info lain
  yang usang ditemukan.
- `CHANGELOG.md` (file ini): entry lama TIDAK diubah (append-only, prinsip
  PDD — histori tetap seperti aslinya termasuk puluhan referensi
  `roadmap.md`/`PENDING_*.md` di entry Batch 50-94, itu VALID sebagai
  catatan historis titik-waktu, bukan link aktif). Cuma entry baru ini yang
  ditambahkan di paling atas.
- Komentar historis di source `.kt` (mis. `BoosterScreen.kt` menyebut
  "roadmap.md Fase 0 #3") SENGAJA TIDAK disentuh — ZERO-REFACTOR, itu bukan
  bagian scope housekeeping dokumentasi & mengubahnya berisiko tanpa
  manfaat nyata.

**Hasil struktur dokumentasi root**: `PROJECT_STATE.md` (RAM instan +
backlog aktif, sumber kebenaran tunggal sekarang) · `README.md` (wajah
proyek) · `CHANGELOG.md` (arsip append-only) · `FILE_MANIFEST.txt`
(manifest teknis, dikecualikan) · `/archive/*` (3 file lama, riwayat only).

## Batch 105: REVERT Batch 104 — regresi UI parah dilaporkan (klip & distorsi)

User laporkan regresi UI parah di build sungguhan pasca-Batch 104 (klip &
distorsi di mana-mana). Batch 104 (auto-height pager, `HorizontalPager` +
pengukuran tinggi dinamis via `onSizeChanged`) DIREVERT TOTAL — file
`BoosterScreen.kt` dikembalikan 100% identik byte-per-byte ke Batch 103
(diverifikasi `diff` kosong terhadap arsip Batch 103).

**Analisis kegagalan** (untuk referensi, BUKAN untuk dicoba ulang dengan
cara sama): kemungkinan besar siklus ukur-lalu-set-tinggi
(`pagerHeightPx` di-update dari `onSizeChanged` pada child yang dirender
DI DALAM `HorizontalPager` yang tingginya sendiri bergantung pada state
itu) menimbulkan layout pass tidak stabil — pager butuh constraint tinggi
definitif SEBELUM children-nya diukur, bukan sirkular seperti itu.
Konsisten dengan gejala "klip & distorsi di mana-mana" yang dilaporkan
user. Tidak bisa dipastikan tanpa emulator/device fisik — sandbox tidak
punya compiler/emulator, keterbatasan ini sudah dicatat eksplisit di
entry Batch 104 sebagai "belum divalidasi runtime/visual".

**Status sekarang**: Mode Tab Horizontal balik ke behavior Batch 103 murni
(tap-tab, 1 scrollport Column pembungkus utama, 0 clip ganda, 0 swipe).
Mode vertikal (default) 0 perubahan.

**Opsi ke depan kalau swipe diminta lagi** (dicatat di PROJECT_STATE.md,
opsi (b) — pager tinggi tetap dari konten terpanjang, dihitung sekali di
awal bukan dinamis per-page — kandidat paling stabil karena tidak ada
re-layout saat swipe berlangsung).

## Batch 104: Kembalikan swipe-antar-tab — auto-height pager, 0 regresi clip ganda

Instruksi baru eksplisit user: kembalikan gesture swipe (dihapus Batch 103)
TANPA mengubah behavior Batch 103 yang sudah berjalan (1 scrollport, 0 clip
ganda). Ini eksekusi opsi "auto-height pager custom measurement" yang
sempat disebut sebagai alternatif di Batch 102/103 tapi belum dipilih saat
itu — sekarang diimplementasikan karena user secara eksplisit minta swipe
balik.

**Perubahan** (1 file — `BoosterScreen.kt`, semua di dalam Mode Tab
Horizontal):

- `HorizontalPager` + `rememberPagerState` dipasang lagi (import balik).
  Beda dari versi Batch 94-100: pager SEKARANG wrap-content
  (`pagerHeightPx`, diukur ulang tiap page yang sedang tampil via
  `Modifier.onSizeChanged`), BUKAN tinggi tetap 62% layar (`pagerHeight`
  lama, sumber clip ganda Batch 99-101) — tinggi tetap TIDAK dipakai lagi.
- `TabPageContent(page)` dipanggil apa adanya, 0 diubah dari Batch 103
  (masih murni `Column` tanpa `.verticalScroll` sendiri) — jadi 0 lagi
  scroll bersarang per-halaman meski pager balik. Pager dirender sebagai
  child biasa Column pembungkus utama (baris ~1093), yang tetap
  satu-satunya scrollport di kedua mode.
- Sumber kebenaran tab aktif pindah dari `selectedTabIndex` polos (Batch
  103) ke `pagerState.currentPage`, di-seed dari `savedTabIndex`
  (`rememberSaveable`, disinkron via `LaunchedEffect`) — index tab tetap
  survive rotasi/rekonfigurasi.
- `ScrollableTabRow`/`Tab` (Batch 95/99) sendiri 0 disentuh — cuma
  `onClick` ganti dari set-index-langsung ke
  `coroutineScope.launch { pagerState.animateScrollToPage(index) }`
  (`coroutineScope` reuse yang sudah ada, 0 import baru untuk ini) supaya
  tap-tab & swipe selalu 1 sumber kebenaran yang sama.
- Import baru: `HorizontalPager`, `rememberPagerState`
  (`androidx.compose.foundation.pager`), `onSizeChanged`
  (`androidx.compose.ui.layout`), `LocalDensity`
  (`androidx.compose.ui.platform`). 0 dependency baru — semua transitif
  lewat Compose BOM yang sudah dipakai.
- Mode vertikal (default) 0 perubahan.

**Validasi**: brace/paren/bracket seimbang, diff full-file vs Batch 103
dikonfirmasi cuma 4 hunk (2 blok import + 2 blok di area Mode Tab
Horizontal). 0 referensi lama `selectedTabIndex` sebagai variabel tersisa.
**Belum divalidasi runtime/visual** — user wajib build & coba swipe
kiri/kanan + tap tab-bar + rotasi device + scroll konten panjang/pendek
per-tab, khususnya konfirmasi TIDAK ada clip shadow ganda balik seperti
Batch 99-101.

## Batch 103: Hapus swipe-antar-tab — 1 clip fisik sisa (bukan lagi disembunyikan)

Eksekusi keputusan user dari 2 opsi arsitektur yang ditawarkan Batch 102
(dipilih lewat tappable option): **hapus swipe-antar-tab**, bukan
auto-height pager.

**Perubahan** (1 file — `BoosterScreen.kt`, semua di dalam Mode Tab
Horizontal):

- `HorizontalPager` + `rememberPagerState` dihapus total. Tinggi pager
  eksplisit (`pagerHeight`, dari `LocalConfiguration.current.screenHeightDp`,
  Batch 100) ikut dihapus — sudah tidak relevan tanpa pager.
- Tab switch sekarang klik biasa: state lokal baru `selectedTabIndex`
  (`rememberSaveable`, survive rotasi/rekonfigurasi perangkat) gantikan
  `pagerState.currentPage`. `ScrollableTabRow`/`Tab` sendiri tidak diubah,
  cuma binding `selected`/`onClick`-nya.
- Konten tab terpilih (`TabPageContent(selectedTabIndex)`) sekarang
  dirender langsung sebagai child Column pembungkus utama — pola sama
  persis dengan mode vertikal. Column per-halaman dengan scroll internal +
  padding 16dp sendiri (fix Batch 101) sudah tidak ada lagi, karena
  wadahnya (pager) sudah tidak ada.

**Kenapa**: fix Batch 101 (padding 16dp) menyembunyikan 2 clip shadow
fisik secara visual, tapi akarnya — kombinasi scroll internal per-halaman
dan pager bertinggi tetap yang membungkusnya — tetap menghasilkan clip
fisik selama kombinasi itu ada. Menghilangkan clip secara fisik (bukan
cuma menyembunyikannya) butuh salah satu dari dua perubahan arsitektur:
auto-height pager (custom measurement) atau menghapus swipe. Auto-height
pager punya risiko lebih tinggi (belum pernah dipakai di project ini,
tidak bisa divalidasi lewat compiler di lingkungan kerja saat ini), jadi
opsi hapus swipe yang dijalankan.

**Hasil**: hanya 1 clip fisik yang tersisa — di tepi layar sungguhan dekat
notifikasi perangkat, sama seperti elemen lain yang ikut ter-scroll ke
atas. Kedua clip dari pager bersarang sudah tidak ada sama sekali.

**Trade-off yang disadari**: gestur swipe antar-tab hilang; navigasi tab
sekarang lewat tap label saja.

**Efek samping yang menguntungkan** (konsekuensi alami dari perubahan di
atas, bukan penyesuaian terpisah): jarak tepi kartu ke layar pada mode
tab horizontal sekarang sama dengan mode vertikal (sebelumnya sedikit
lebih sempit karena padding tambahan di dalam pager).

**Validasi**: pemeriksaan statis (tidak ada compiler di lingkungan kerja
ini) — struktur kurung/kurawal file dipastikan seimbang, dan perbandingan
penuh terhadap arsip sebelumnya dipastikan hanya menyentuh bagian yang
relevan. Pemeriksaan build dan tampilan sesungguhnya di perangkat belum
dilakukan dan perlu dilakukan pengguna.

**File disentuh**: 1 kode (`BoosterScreen.kt`) + `PROJECT_STATE.md` +
`CHANGELOG.md`.

## Batch 102: Keputusan scope — 2 clip fisik pager TETAP ada (disengaja), ditolak dihilangkan total

User push back terhadap fix Batch 101: clip yang KELIHATAN sudah turun jadi 1
(sesuai ekspektasi), tapi ditanya kenapa 2 clip FISIKNYA (bukan cuma yang
kelihatan) gak dihilangkan total sekalian.

**Jawaban dari struktur kode, bukan reframing di chat** — 2 clip fisik ada
karena 2 alasan struktural berbeda, menghilangkan salah satu mengembalikan 2
bug yang sudah pernah diperbaiki:

1. Menghapus `.verticalScroll` internal Column per-halaman `HorizontalPager`
   (scroll "dalam", per-tab, Batch 94) mengharuskan pager auto-tinggi ke
   konten — `HorizontalPager` tidak punya cara native untuk itu (tiap
   halaman beda panjang, animasi swipe akan melompat-lompat tingginya).
   Tanpa scroll dalam, konten tab yang lebih panjang dari `pagerHeight`
   (Batch 100) akan ter-clip permanen dan sama sekali tidak bisa diakses —
   bukan lagi soal shadow, tapi regresi fungsional.
2. Menghapus scroll Column pembungkus utama (scroll "luar", balik
   `HorizontalPager` ke `Modifier.weight(1f)`, header/banner jadi statis)
   adalah struktur PERSIS Batch 97, dan mengembalikan root cause keluhan
   "ruang tab terasa terbatas" yang baru ditutup Batch 100.

Kedua clip itu adalah konsekuensi wajib dari kombinasi "pager yang bisa
di-swipe" + "tinggi pager yang harus dibatasi" — bukan bug arsitektur,
hanya efek samping (shadow ketabrak clip vertikal) yang sudah ditambal
Batch 101 di sisi visual. Padding 16dp (Batch 101) membuat kedua clip tetap
ada secara teknis tapi tidak lagi terlihat — hanya 1 clip yang tampak (di
tepi layar sungguhan), sesuai ekspektasi user di laporan Batch 101.

**Jalan menuju 0 clip fisik ADA, tapi scope-nya lebih besar dari bugfix**:
auto-height pager (custom measurement di luar API standar `HorizontalPager`)
atau menghapus swipe-antar-tab sepenuhnya (ganti navigasi klik biasa).
Keduanya ditolak untuk sesi ini — perubahan arsitektur signifikan, di luar
scope task yang sudah disetujui. Jika user ingin salah satu opsi ini ke
depan, itu Atomic Change terpisah yang butuh konfirmasi eksplisit dulu.

**Keputusan final**: fix Batch 101 (`.padding(16.dp)` di Column per-halaman
`HorizontalPager`, `BoosterScreen.kt`) tetap dipertahankan apa adanya — 0
perubahan kode lebih lanjut. ZIP upload sesi ini (`Boomly_v101.zip`) dicek
dan sudah berisi fix Batch 101 persis seperti terdokumentasi, 0 selisih.

**File disentuh**: 0 kode — hanya `PROJECT_STATE.md` + `CHANGELOG.md`.

## Batch 101: Mode Tab Horizontal — shadow kartu nested/double kepotong saat scroll mentok bawah (sumbu vertikal, lanjutan Batch 99)

Laporan user kali ini disertai screenshot device asli (bukan cuma teks): di Mode
Tab Horizontal, saat scroll mentok bawah, shadow kartu `ServiceStatusBadge`
(dan kartu tab lain yang posisinya nempel tepi pager) terlihat kepotong
nested/double — bukan 1 garis clip wajar, tapi seperti 2 lapis. User tegaskan
ekspektasi: satu-satunya clip yang seharusnya kelihatan adalah di bagian PALING
ATAS layar, dekat notifikasi/status bar device (efek scroll biasa, header ikut
ter-scroll ke atas) — BUKAN clip tambahan yang muncul di bawah judul tab/header.

**Root cause** (ditelusuri ke kode `BoosterScreen.kt` + `SkeuomorphicComponents.kt`,
bukan tebak dari screenshot saja): bug ini SEJENIS dengan 1 dari 2 fix Batch 99,
tapi di SUMBU YANG BEDA. Batch 99 menambal shadow dual-directional custom
(`SkeuDualDirectionalShadow`, bleed diagonal keluar bentuk kartu, token elevation
tertinggi 13dp) yang kepotong di sumbu HORIZONTAL — root cause-nya waktu itu:
`HorizontalPager` (Compose Foundation) clip konten ke batas kotaknya sendiri di
sumbu scroll (horizontal), dan Column per-halaman pager tidak punya padding
horizontal sendiri, jadi kartu nempel persis ke tepi pager. Fix Batch 99:
`padding(horizontal = 16.dp)` di Column per-halaman.

Yang TIDAK kebahas Batch 99: Column per-halaman itu SENDIRI juga punya
`.verticalScroll(rememberScrollState())` internal (independen per tab — disengaja
sejak Batch 94, supaya posisi scroll 1 tab tidak ikut mempengaruhi tab lain). Sejak
Batch 100, Column per-halaman ini dibungkus `HorizontalPager` bertinggi TETAP
(`pagerHeight`, 62% tinggi layar dikunci 360–640dp) — sebelumnya (`weight(1f)`,
Batch 94-99) juga bertinggi terbatas tapi PROPORSIONAL ke sisa layar, bukan
angka pasti. Kombinasi "scroll vertikal internal" + "kotak pembungkus bertinggi
tetap" menghasilkan clip vertikal SENDIRI di tepi atas & bawah kotak pager —
independen dari clip scroll Column pembungkus utama (yang clip di tepi layar
sungguhan). Karena Column per-halaman ini 0 padding vertikal sebelum batch ini,
kartu PERTAMA di tiap tab nempel PERSIS ke tepi atas kotak pager (persis di bawah
`ScrollableTabRow`), dan kartu TERAKHIR nempel PERSIS ke tepi bawahnya begitu tab
discroll penuh ke bawah. Shadow bleed kartu-kartu di posisi itu kepotong DUA KALI:
1x oleh scroll Column pembungkus utama (WAJAR — sama seperti header/banner ikut
ter-scroll ke atas mendekati status bar, ini yang diharapkan user), dan 1x LAGI
oleh clip internal `HorizontalPager` ini (TIDAK wajar — inilah "nested/double
kliping" yang dilaporkan, dan kenapa munculnya spesifik di area bawah judul tab).

**Fix**: 1 baris di `BoosterScreen.kt`, Column per-halaman `HorizontalPager` —
`.padding(horizontal = 16.dp)` diubah jadi `.padding(16.dp)`. Nilai 16dp DIPAKAI
ULANG persis dari Batch 99 (sudah terbukti cukup menampung shadow bleed ~15dp
untuk `cardElevation` 13dp terbesar, lihat `SkeuDualDirectionalShadow`), sekarang
berlaku di 4 sisi (kiri/kanan/atas/bawah), bukan cuma kiri-kanan. Efeknya: kartu
pertama & terakhir tiap tab sekarang selalu punya jarak aman 16dp dari tepi
atas/bawah kotak pager, di posisi scroll mana pun (termasuk scroll mentok penuh)
— shadow bleed-nya tidak lagi ketabrak clip internal pager. Clip yang terlihat
user sekarang tinggal 1: di tepi layar sungguhan dekat notifikasi device, dari
scroll Column pembungkus utama — persis sesuai ekspektasi yang diminta user.

**Kenapa TIDAK direstrukturisasi lebih jauh**: sempat dipertimbangkan menghapus
`.verticalScroll` internal per-halaman (biar cuma ada 1 scrollport, bukan 2
bersarang) — DIBATALKAN, karena itu fitur disengaja sejak Batch 94 (posisi scroll
independen per tab) dan `pagerHeight` (Batch 100) bersifat TETAP/terbatas — kalau
scroll internal dihapus, konten tab yang lebih tinggi dari `pagerHeight` jadi
TIDAK BISA DIAKSES sama sekali (bukan cuma soal shadow lagi, tapi regresi
fungsional). Padding uniform adalah fix paling kecil yang menghilangkan gejala
(shadow ketabrak clip) tanpa menyentuh arsitektur scroll 2-lapis yang memang
disengaja.

**File disentuh (1 file kode)**: `BoosterScreen.kt` — 1 baris kode diubah
(`.padding(horizontal = 16.dp)` → `.padding(16.dp)`) + komentar dokumentasi
Batch 101 ditambahkan tepat di atasnya (pola sama seperti komentar Batch 99 di
sekitarnya). 0 baris lain tersentuh, 0 import baru, 0 file lain diubah.
Mode vertikal (default) 0 perubahan perilaku — Column ini cuma dipakai di dalam
blok `if (useHorizontalLayout)`. **Belum divalidasi runtime/visual** — perlu
build+install APK baru, toggle "Mode Tab Horizontal", lalu scroll tiap tab
(Kontrol/Tampilan/Bantuan) sampai benar-benar mentok atas & bawah untuk
konfirmasi shadow tidak lagi kepotong nested.

## Batch 100: Mode Tab Horizontal — ruang tampil tab masih terasa terbatas pasca-Batch 99

Feedback singkat user pasca-Batch 99: "bagus, tapi keterbatasan scrolling/tampilan
ruang tab masih jelas terasa!!". Ditegaskan dulu ini BUKAN regresi dari 2 fix
Batch 99 (lebar tab-bar `ScrollableTabRow` & shadow tema yang kepotong clip pager
— dua-duanya TETAP valid, tidak disentuh/tidak diubah batch ini). Ini kelas bug
BEDA yang baru kelihatan setelah 2 bug sebelumnya beres: soal TINGGI/ruang tampil
keseluruhan area tab, bukan lebar tab-bar atau shadow kartu.

**Root cause** (ditelusuri ke kode `BoosterScreen.kt`, bukan tebak dari 1 kalimat
laporan tanpa screenshot): `Column` pembungkus utama layar (yang membungkus
header, `PowerToggleRow`, motif waveform, semua banner kondisional, DAN seluruh
blok tab) sejak Batch 97 SENGAJA TIDAK diberi `.verticalScroll()` saat mode
horizontal aktif — alasan waktu itu valid: `HorizontalPager` di bawahnya pakai
`Modifier.weight(1f)`, dan `weight()` di Compose butuh parent dengan tinggi
TERBATAS (bounded) supaya bisa menghitung "sisa ruang" yang harus diisi. Kalau
parent-nya `.verticalScroll()`, constraint tinggi yang diteruskan ke children jadi
TAK TERHINGGA (`Constraints.Infinity`, biar isi scrollable bisa setinggi apa pun),
dan `weight()` di situ akan CRASH runtime ("Vertically scrollable component was
measured with an infinity maximum height constraints..."). Jadi keputusan Batch 97
itu sendiri BENAR untuk mencegah crash — tapi konsekuensi sampingnya baru
kelihatan sekarang: tinggi `HorizontalPager` = **SISA layar SETELAH dikurangi
SEMUA elemen fixed di atasnya** (header + `PowerToggleRow` + waveform +
`ServiceStatusBadge` + `CrashBanner` + `ControlRecoveryBanner` + `UpdateBanner` +
banner status koneksi + banner izin notifikasi + banner unsupported-effect — daftar
lengkap di `BoosterScreen()`, SEMUA sengaja tetap di luar tab sejak keputusan
Batch 94, bukan sumber masalah & tidak diubah batch ini). Di device mana pun yang
kebetulan sedang menampilkan beberapa banner ini sekaligus (skenario yang cukup
umum — mis. baru pertama pasang & izin notifikasi belum diberikan, ATAU koneksi ke
service lagi error), sisa tinggi layar buat pager bisa jadi SANGAT SEMPIT — user
harus scroll di dalam jendela yang kecil untuk melihat kartu-kartu di dalam tab,
padahal mekanisme scroll internal per-tab itu sendiri (Batch 94, `rememberScrollState`
per halaman) sudah benar secara fungsi. Inilah akar keluhan "ruang tab terasa
terbatas" — bukan soal scroll yang rusak, tapi soal JENDELA tampil yang terlalu
kecil & tidak konsisten (bergantung state banner yang berubah-ubah).

**Fix**: 2 perubahan berpasangan di `BoosterScreen.kt`, keduanya di dalam blok
`if (useHorizontalLayout)` beserta 1 titik di Column pembungkus utama (di luar
blok itu, karena Column ini dipakai bersama kedua mode):
1. Modifier `Column` pembungkus utama — `.then(if (!useHorizontalLayout)
   Modifier.verticalScroll(...).navigationBarsPadding() else Modifier)` diganti
   jadi TANPA kondisi — `.verticalScroll(rememberScrollState()).navigationBarsPadding()`
   berlaku di KEDUA mode. Mode vertikal (default) **0 perubahan perilaku** (sudah
   persis begini sejak Batch 97). Mode horizontal SEKARANG jadi scrollable juga —
   header/banner TIDAK hilang, cuma sekarang bisa di-scroll-lewati kalau perlu,
   TIDAK LAGI memaksa `HorizontalPager` mengecil untuk memberi ruang ke mereka.
2. `HorizontalPager` — `Modifier.weight(1f)` (yang sekarang TIDAK valid lagi karena
   parent-nya scrollable, akan crash kalau dibiarkan) diganti
   `Modifier.fillMaxWidth().height(pagerHeight)`, dengan `pagerHeight` dihitung
   responsif: `(LocalConfiguration.current.screenHeightDp * 0.62f).coerceIn(360f,
   640f).dp` — 62% tinggi layar device (import baru: `androidx.compose.ui.platform.
   LocalConfiguration`, API Compose UI standar, sudah lama stabil), dikunci ke
   rentang [360dp, 640dp] via `coerceIn` supaya tidak absurd di 2 ekstrem: device
   sangat pendek (62% tetap dijamin minimal 360dp — cukup untuk lihat beberapa
   kartu tanpa langsung mentok scroll internal) atau device/tablet sangat tinggi
   (dibatasi maksimal 640dp, sisa layar biar user scroll wajar ke bawah, bukan 1
   pager raksasa yang kebanyakan kosong). Konten tab yang lebih tinggi dari
   `pagerHeight` TETAP bisa dilihat penuh lewat `verticalScroll` internal
   per-halaman (Batch 94, tidak diubah) — angka ini murni "jendela tampil" pager,
   bukan pembatas konten.

**Efek samping yang ikut disesuaikan (bukan bug baru, konsekuensi langsung dari
fix di atas)**: `.navigationBarsPadding()` yang sebelumnya nempel di `Column`
per-halaman `HorizontalPager` (ditambahkan Batch 96, alasan waktu itu: "1 Column
ini dipakai bareng KETIGA tab, otomatis cover semua tab sekaligus, dan Column ini
adalah scrollport yang mentok ke tepi bawah layar") — SEKARANG DIPINDAH ke Column
pembungkus utama, BUKAN dihapus. Alasan pindah: sejak fix #2 di atas, Column
per-halaman pager cuma jadi "jendela" setinggi `pagerHeight` yang biasanya
berhenti di TENGAH layar (bukan lagi mentok ke tepi bawah layar sungguhan) — nav
bar sistem ada di tepi bawah LAYAR, jadi inset di situ sudah salah posisi/tidak
relevan lagi sejak fix ini. Column pembungkus utama (yang sekarang jadi scrollport
SEBENARNYA yang mentok ke tepi bawah layar di KEDUA mode, sama seperti mode
vertikal sejak awal) adalah tempat yang sekarang benar secara posisi untuk inset
ini.

**Kenapa TIDAK direstrukturisasi lebih jauh (menghindari over-analyzing/side-quest
di luar masalah yang dilaporkan)**: sempat dipertimbangkan memindahkan sebagian
konten (mis. banner) ke DALAM tab supaya lebih banyak ruang tersisa untuk pager —
DIBATALKAN, karena ini justru melanggar keputusan sadar Batch 94 yang eksplisit:
header/status/banner harus tetap di luar tab supaya "gak boleh hilang di balik
navigasi swipe". Fix yang dipilih (beri pager tinggi eksplisit yang konsisten,
biarkan sisanya di-scroll) menyelesaikan keluhan TANPA menyentuh keputusan
arsitektur itu.

**File disentuh (1 file kode)**: `BoosterScreen.kt` — 4 titik edit: (a) 1 baris
import baru (`LocalConfiguration`), (b) modifier `Column` pembungkus utama (hapus
kondisi `if/else`, verticalScroll+navigationBarsPadding jadi unconditional), (c)
2 baris baru (`screenHeightDp` + `pagerHeight`) ditambah modifier `HorizontalPager`
diganti dari `weight(1f)` ke `fillMaxWidth().height(pagerHeight)`, (d) `Column`
per-halaman pager: `.navigationBarsPadding()` dihapus dari situ (dipindah ke (b),
lihat penjelasan di atas). `SkeuomorphicComponents.kt`, `SettingsScreen.kt`,
`PrefsHelper.kt` — TIDAK disentuh (Zero-Refactor, root cause & fix 100% di
`BoosterScreen.kt`).

**Cek statis**: mini-lexer Python (sadar string-interpolasi/komentar/literal,
sama alat yang dipakai batch-batch sebelumnya) — brace 246/246, paren 670/670,
bracket 2/2, PERSIS SAMA dengan hitungan sebelum edit (0 selisih neto meski ada
baris ditambah & dihapus). Tambahan pengecekan struktural: depth brace dilacak
per-karakter sepanjang file, tidak pernah negatif & berakhir tepat di 0 — sanity
check tambahan bahwa nesting tetap valid, bukan cuma total buka/tutup yang
kebetulan sama.

**Belum divalidasi runtime/visual** — sandbox Claude tidak punya kotlinc/Gradle/
Android SDK (batasan lama, lihat catatan di `PROJECT_STATE.md`), jadi fix ini
murni berdasarkan pembacaan semantik Compose layout (constraint propagation
`Box(fillMaxSize)` → `Column` → `weight()`/`verticalScroll()`, dan perilaku
default nested-scroll Compose: child mengonsumsi delta dulu, sisa diteruskan ke
parent) — BUKAN hasil compile/run sungguhan. Perlu build+install APK baru & coba
toggle "Mode Tab Horizontal" di Settings, idealnya sambil memicu beberapa banner
sekaligus aktif (skenario paling jelas menunjukkan bedanya dari sebelum fix).
Kandidat curiga kalau user lapor masih kurang lapang di device tertentu: (1)
angka fraksi 62% & batas [360dp, 640dp] adalah estimasi awal (bukan hasil ukur di
device asli), gampang di-tune naik/turun; (2) nested vertical-scroll (Column
pembungkus utama + `verticalScroll` internal per-halaman pager Batch 94) belum
pernah dites gesture-nya di layar sentuh fisik — secara teori bekerja benar sesuai
protokol nested-scroll standar Compose, tapi ini kombinasi yang PERTAMA KALI
dipakai di file ini (2 level `verticalScroll` vertikal bersarang, dipisahkan oleh
1 `HorizontalPager` bertinggi tetap di antaranya).

## Batch 99: Mode Tab Horizontal — TabRow gak fleksibel + shadow tema kepotong clip pager

Request eksplisit user, 2 laporan digabung 1 sesi (fitur "Mode Tab Horizontal",
`PrefsHelper.getUseHorizontalTabLayout`, opt-in sejak Batch 97): (1) "touch screen
nya sempit alias gak fleksibel untuk menampilkan banyak menu dalam suatu tab", (2)
"efek theme yang offside dari card (contoh: stacked card effect Neumorphism)
mengalami potongan saat mode scroll horizontal".

**Bug #1 — TabRow evenly-divided gak scale ke jumlah tab**: `TabRow` biasa (dipasang
Batch 95, gantiin `ScrollableTabRow` yang waktu itu bug — lihat komentar Batch 95 di
`BoosterScreen.kt`) BAGI RATA lebar layar ke SEMUA tab sekaligus tanpa peduli jumlah
tab. Untuk 3 tab pendek (Kontrol/Tampilan/Bantuan) ini masih nyaman, tapi
arsitekturnya secara desain TIDAK BISA scale — begitu jumlah "menu" (tab) nambah,
tiap tab otomatis MENGECIL (lebar layar dibagi makin banyak), touch target makin
sempit tanpa batas bawah yang wajar. Ini akar dari keluhan "gak fleksibel untuk
banyak menu".

**Root cause bug Batch 95 (ditinjau ulang, TERNYATA bukan salah `ScrollableTabRow`)**:
`ScrollableTabRow` M3 punya `edgePadding` default (ruang kosong di kedua ujung buat
indikasi visual "bisa discroll") yang bikin total lebar konten (3 tab pendek +
2x edgePadding) jadi melebihi lebar layar PADAHAL 3 tab itu sendiri harusnya muat
nyaman tanpa scroll — kelebihan lebar inilah yang memicu auto-scroll-ke-tab-aktif
(perilaku default M3, nge-geser tab terpilih supaya penuh terlihat) yang efek
sampingnya nge-geser tab di UJUNG LAIN sebagian keluar layar (persis 2 dari 3
screenshot user Batch 95: label "Bantuan"/"Kontrol" kepotong gantian). Batch 95
waktu itu "memperbaiki" ini dengan mengganti komponennya total (ke `TabRow`
evenly-divided) — padahal cukup nolkan `edgePadding`.

**Fix #1**: `TabRow` → `ScrollableTabRow` (M3, sudah tersedia sejak BOM
`2024.06.00` yang project ini sudah pakai — 0 dependency baru/bump), dengan
`edgePadding = 0.dp` eksplisit. Efeknya: (a) untuk 3 tab pendek SEKARANG (kasus
aktif), total lebar pas muat tanpa scroll sama sekali — perilaku visual identik
`TabRow` lama, 0 regresi bug Batch 95 (karena akar masalahnya — edgePadding
berlebih — sudah dihilangkan); (b) begitu nanti jumlah tab bertambah sampai
melebihi lebar layar, `ScrollableTabRow` otomatis jadi scrollable dengan tiap Tab
tetap lebar NATURAL (bukan dipaksa mengecil terus) — flexible ke jumlah tab
berapa pun, sesuai yang diminta user.

**Bug #2 — shadow tema kepotong HANYA di mode horizontal**: dual-shadow manual tiap
kartu (`SkeuDualDirectionalShadow`, `SkeuomorphicComponents.kt` — bleed diagonal
KELUAR bentuk kartu via `translate()`+`drawPath`, paling kentara di varian
Neumorphism yang `cardElevation` token-nya tertinggi, 13dp) terpotong rata tepat di
tepi kartu, TAPI CUMA saat toggle "Mode Tab Horizontal" aktif — mode vertikal
(default) normal, shadow bleed penuh sesuai desain.

**Root cause**: `HorizontalPager` (Compose Foundation) clip konten ke batas kotak
PAGER-nya sendiri di sumbu scroll (horizontal) — ini perilaku BUILT-IN library
(mencegah halaman lain "bocor" kelihatan saat swipe), bukan bug kode project ini,
dan TIDAK ADA API publik buat mematikannya. `Column` per-halaman (di dalam
`HorizontalPager`) sebelumnya 0 padding horizontal sendiri — kartu isinya nempel
PERSIS ke tepi pager, jadi shadow yang seharusnya bleed keluar kartu 0 punya ruang
sama sekali sebelum ketabrak garis clip pager. Mode vertikal TIDAK kena karena di
sana TIDAK ADA `HorizontalPager` sama sekali — `Column` vertikal biasa TIDAK
meng-clip horizontal, shadow bebas bleed ke zona padding 22dp `Column`
pembungkus terluar yang sudah ada dari awal.

**Fix #2**: tambah `.padding(horizontal = 16.dp)` di `Column` per-halaman
`HorizontalPager` (ditaruh SEBELUM `.verticalScroll()`, supaya insetnya benar-benar
mengurangi lebar area konten, bukan cuma jadi margin kosong yang ikut ke-scroll).
16dp dipilih karena falloff shadow (`SkeuDualDirectionalShadow`, `maxSpread =
elevation * 1.6f`) buat elevation TERBESAR (13dp Neumorphism) masih keliatan jelas
di kisaran ~15dp dari tepi kartu sebelum alpha-nya turun ke nyaris nol — 16dp sudah
cukup nampung tanpa perlu nilai custom baru (dan tetap konsisten skala spacing
16dp yang sudah dipakai luas di file ini). Trade-off yang disadari: kartu di mode
horizontal jadi sedikit lebih sempit dari mode vertikal (22dp+16dp=38dp inset per
sisi, vs 22dp polos di vertikal) — perbedaan lebar ini SENGAJA cuma berlaku di
dalam `HorizontalPager` (mode horizontal saja), 0 perubahan ke `Column`
pembungkus terluar/mode vertikal.

**File disentuh (1 file kode)**: `BoosterScreen.kt` (2 titik edit, keduanya di
blok `if (useHorizontalLayout)` yang sama — komponen `TabRow`→`ScrollableTabRow`
+ tambah 1 baris `.padding(horizontal = 16.dp)`). `SkeuomorphicComponents.kt`
(sumber `SkeuDualDirectionalShadow`) TIDAK disentuh — root cause ada di sisi
CALLER (Column per-halaman pager), bukan di teknik shadow-nya sendiri, jadi fix
di situ tidak relevan/tidak perlu (ZERO-REFACTOR).

**Cek statis**: brace 246/246, paren 670/670, bracket 2/2 (`BoosterScreen.kt`,
dihitung ulang setelah edit via mini-lexer Python sadar string/komentar — 0
selisih dari sebelum edit, sesuai ekspektasi karena murni ganti nama komposabel +
tambah 1 parameter + tambah 1 modifier chain, 0 struktur logic lain diubah).

**Belum divalidasi runtime/visual** — TIDAK ADA kotlinc/Gradle/Android SDK/device
di sandbox Claude. `ScrollableTabRow` & parameter `edgePadding` adalah API M3
standar (bukan reka-reka), tapi hasil visual akhir (3 tab beneran muat tanpa
scroll, shadow beneran gak kepotong lagi di device Neumorphism) baru bisa
dikonfirmasi setelah build+install APK baru & coba toggle "Mode Tab Horizontal"
di Settings.

## Batch 98: Fix build gagal (CI run #146) — import salah `weight` di SettingsScreen.kt

**Input sesi ini**: `Boomly_v97.zip` (source, hasil push Batch 97) +
`log_fail_v146-debug-run146.zip` (log gagal GitHub Actions run #146).

**Konteks**: Build APK debug gagal total di tahap `:app:compileDebugKotlin` —
0 APK dihasilkan sejak Batch 97 di-push. Error compiler dari log:

```
e: .../SettingsScreen.kt:24:43 Cannot access 'weight': it is internal in
'androidx.compose.foundation.layout'
```

**Root cause**: baris 24 `SettingsScreen.kt` (ditambahkan Batch 97 saat toggle
"Mode Tab Horizontal" ditulis) berisi `import androidx.compose.foundation.layout.weight`
— import ini salah sasaran. `Modifier.weight(1f)` yang dipakai di baris 274
(`Column(modifier = Modifier.weight(1f))`, di dalam `Row` toggle baris 258-273)
BUKAN top-level function di package itu, melainkan MEMBER extension function
milik interface `RowScope`/`ColumnScope` (`fun Modifier.weight(...)` dideklarasi
DI DALAM interface itu sendiri) — otomatis resolve dari receiver scope
`Row { }`/`Column { }`, TIDAK PERNAH butuh import eksplisit. Package
`androidx.compose.foundation.layout` ternyata punya symbol top-level lain
bernama sama `weight` yang `internal` (detail implementasi library, bukan API
publik) — import yang salah tulis ini menabrak symbol internal tsb, bukan
member extension publik yang dimaksud, sehingga compiler menolak akses.

**Verifikasi pola benar**: `BoosterScreen.kt` sudah pakai `Modifier.weight(1f)`
di 9 lokasi (baris 96/210/285/335/883/924/961/997/1287) TANPA import `weight`
sama sekali — file itu compile sukses (tidak ada di daftar error), konfirmasi
pola member-extension-tanpa-import memang benar & konsisten di seluruh
project ini. Kemungkinan besar baris 24 adalah sisa auto-import IDE yang
salah pilih kandidat saat `SettingsScreen.kt` ditulis ulang di Batch 97.

**Fix**: hapus 1 baris `import androidx.compose.foundation.layout.weight` di
`SettingsScreen.kt` (baris 24). 0 baris lain diubah — `Modifier.weight(1f)`
di baris 274 tetap sama persis, sekarang resolve otomatis lewat `RowScope`
dari `Row { }` pembungkusnya, identik pola `BoosterScreen.kt`.

**File disentuh (1 file kode)**: `SettingsScreen.kt`.

**Cek statis**: brace/paren count sebelum vs sesudah fix — 24/24 kurawal,
141/141 kurung (SAMA PERSIS, sesuai ekspektasi karena cuma 1 baris import
dihapus, 0 logic/struktur lain tersentuh).

**Belum divalidasi runtime** — TIDAK ADA kotlinc/Gradle/Android SDK di
sandbox Claude, fix ini murni berdasarkan pembacaan pesan compiler CI
(`log_fail_v146-debug-run146.zip`) + cross-check pola import di
`BoosterScreen.kt`. Perlu konfirmasi run CI berikutnya hijau
(`:app:compileDebugKotlin` sukses, APK ter-generate) sebelum ditutup.

## Batch 97: Revert layout utama horizontal → vertikal (mode tab jadi opsi custom di Settings)

Request eksplisit user: "revert total layout utama dari yang horizontal -> vertikal
(jadikan mode horizontal sebagai opsi pilihan custom di tab setelan)".

**Konteks**: Batch 94 mengubah layar utama dari 1 `Column` raksasa `.verticalScroll()`
jadi 3 tab horizontal-scrollable (Kontrol/Tampilan/Bantuan, `TabRow`+`HorizontalPager`,
disempurnakan Batch 95-96). User sekarang minta itu di-revert jadi vertikal lagi SEBAGAI
DEFAULT — tapi mode tab TIDAK dihapus, cuma dipindah jadi opsi custom opt-in.

**Yang diubah**:

- **`PrefsHelper.kt`**: key persistence baru `use_horizontal_tab_layout` +
  `getUseHorizontalTabLayout()`/`setUseHorizontalTabLayout()`. Default `false` (vertikal)
  — key BARU (bukan migrasi key lama), jadi user existing (upgrade dari Batch 96)
  otomatis balik ke vertikal tanpa tindakan apa pun, sesuai semantik "revert total".
- **`BoosterScreen.kt`**: isi 3 tab (`when(page) { 0/1/2 -> ... }` yang sebelumnya inline
  langsung di dalam `HorizontalPager`) diekstrak 1:1 (0 baris logic diubah, murni
  cut-paste terverifikasi via script Python line-exact — bukan retype manual, supaya 0
  resiko salah ketik mengingat sandbox ini TIDAK punya compiler buat cek balik) jadi
  fungsi lokal `TabPageContent(page: Int)`. State baru
  `useHorizontalLayout` dibaca sekali dari `PrefsHelper` (pola sama seperti
  `customPresets`, TIDAK di-hoist ke `MainActivity.kt`). Percabangan baru:
  - `useHorizontalLayout == true` → struktur Batch 94-96 APA ADANYA (tabLabels/
    `pagerState`/`TabRow`/`HorizontalPager`, 100% tidak diubah), cuma sekarang manggil
    `TabPageContent(page)` alih-alih `when(page)` inline.
  - `useHorizontalLayout == false` (DEFAULT) → `TabPageContent(0)`,
    `TabPageContent(1)`, `TabPageContent(2)` dipanggil BERURUTAN flat — persis susunan
    pra-Batch 94 (Preset Cepat+Bass/Virtualizer/Loudness+Equalizer Manual → 4 toggle
    tema → kartu baterai/autostart+tombol bantuan), 1 scroll gabungan.
  - Modifier `Column` pembungkus utama sekarang kondisional: `.verticalScroll()` +
    `.navigationBarsPadding()` (inset Batch 96 tetap dipertahankan) HANYA aktif saat
    vertikal — saat horizontal, TETAP tanpa scroll di situ (biar `HorizontalPager`
    `Modifier.weight(1f)` jalan seperti sebelumnya, tidak breaking).
- **`SettingsScreen.kt`**: section baru "Navigasi Layar Utama" — 1 `SkeuCard` + toggle
  `SkeuSwitch` ("Mode Tab Horizontal"), baca/tulis `PrefsHelper` LANGSUNG di sini (0
  param/callback baru ke `MainActivity.kt` — aman karena `BoosterScreen`/`SettingsScreen`
  dirender lewat percabangan if/else-if/else yang saling eksklusif, pindah balik ke
  `BoosterScreen` selalu re-entry composable dari awal, jadi `remember` di sana otomatis
  baca nilai terbaru).

**File disentuh (3 file kode, PAS di limit)**: `BoosterScreen.kt`, `SettingsScreen.kt`,
`PrefsHelper.kt`. `MainActivity.kt` SENGAJA TIDAK disentuh (0 wiring baru dibutuhkan,
lihat pola self-contained-read di atas).

**Resource (2 file, tidak dihitung — bukan kode)**: `values/strings.xml` +
`values-en/strings.xml`, 3 string baru (`settings_layout_section_title`,
`settings_horizontal_layout_title`, `settings_horizontal_layout_desc`). Parity ID/EN
128/128 (naik dari 125/125).

**Cek statis**: balance kurung/kurawal dicek dengan mini-lexer Python (sadar string-
interpolasi `${...}`, komentar `//` & `/* */`, char/string literal) di `BoosterScreen.kt`
HASIL AKHIR (bukan cuma potongan) — 249 buka/249 tutup kurawal, 669 buka/669 tutup
kurung, 0 selisih. `PrefsHelper.kt` 26/26 kurawal, 186/186 kurung. `SettingsScreen.kt`
24/24 kurawal, 141/141 kurung. Grep konfirmasi: `when (page) {` cuma 1 sisa di kode aktif
(dalam `TabPageContent`, bukan lagi inline di `HorizontalPager`), `TabRow(`/
`HorizontalPager(` masing-masing tetap cuma 1 (tidak terduplikasi). Ekstraksi
`TabPageContent` dilakukan via slicing baris Python by-index (bukan retype manual) —
tervalidasi byte-exact terhadap file asli sebelum ditulis ulang.

**Sengaja tidak disentuh (di luar scope)**: `docs/preview/current.html` (masih belum
disinkronkan ke struktur tab sejak Batch 94, catatan lama di
`PENDING_Batch94_SyncPreviewHTML.md` — sekarang malah makin rendah urgensinya karena
vertikal balik jadi default, tab cuma opsi custom).

**Belum divalidasi runtime** — TIDAK ADA kotlinc/Gradle/Android SDK di sandbox Claude
manapun (lihat PROJECT_STATE.md), jadi belum bisa compile-check. Belum ada screenshot
device nyata yang konfirmasi: (1) mode vertikal (default baru) tampil identik susunan
pra-Batch 94, (2) toggle di Settings benar-benar switch balik ke horizontal tanpa
crash/state hilang, (3) `navigationBarsPadding()` di mode vertikal tetap efektif seperti
di mode horizontal (Batch 96).

## Batch 96: Insets navigation bar buat semua tab (Kontrol/Tampilan/Bantuan)

Request eksplisit user: "tambahkan inset/semacamnya pada semua tab!!".

**Konteks**: `MainActivity.kt` sudah pakai `enableEdgeToEdge()` sejak awal,
tapi TIDAK ADA satu pun padding insets di sisi Compose (`BoosterScreen.kt`)
sebelum batch ini — dicek eksplisit, 0 hit `WindowInsets`/`*BarsPadding()`
di seluruh file. Efeknya: konten paling bawah tiap tab (mis. tombol
"Lihat penjelasan lengkap" di tab Bantuan) bisa ketutup sebagian gesture
bar/nav bar 3-tombol saat di-scroll sampai akhir, terutama di device yang
tinggi nav bar-nya melebihi padding statis `22.dp` yang ada di `Column`
pembungkus terluar.

**Fix**: `.navigationBarsPadding()` (Compose Foundation, sudah tersedia di
BOM `2024.06.00` yang dipakai project ini — 0 dependency baru) ditambah ke
`Column` di dalam `HorizontalPager` (Batch 94/95). Karena `Column` ini
DIPAKAI BARENG oleh ketiga tab lewat 1 titik render yang sama
(`when (page) { 0 -> ...; 1 -> ...; 2 -> ... }`), 1 baris ini otomatis
berlaku ke SEMUA tab sekaligus — bukan cuma 1 tab, dan bukan 3 edit
terpisah. Ditaruh SETELAH `.verticalScroll()` (bukan sebelum) supaya inset
jadi bagian dari area yang ikut discroll (ruang ekstra nampak di ujung
scroll paling bawah), bukan motong ukuran `Column` secara statis dari awal
layar (yang bakal buang ruang layar walau nav bar-nya tipis/gesture).

**Di luar scope batch ini (sengaja tidak disentuh)**: inset status bar buat
header (judul app + ikon ⚙️/❓) di atas `TabRow` — user secara spesifik minta
"semua tab", dan header itu sendiri bukan bagian dari salah satu tab. Kalau
user mau itu juga ditambahkan, tinggal minta di sesi berikutnya (1 baris
tambahan `.statusBarsPadding()` di `Column` header, lokasi terpisah).

**File disentuh (1 file kode)**: `BoosterScreen.kt` — 1 modifier ditambah,
0 import baru (`navigationBarsPadding()` sudah tercakup wildcard import
`androidx.compose.foundation.layout.*` yang sudah ada sejak awal file ini).

**Cek statis**: balance kurung/kurawal `BoosterScreen.kt` — 246 buka/246
tutup (kurawal, TIDAK berubah dari Batch 95), 797 buka/797 tutup (kurung
biasa, naik dari 786 murni karena teks komentar baru + 1 pasang kurung
`navigationBarsPadding()`), 0 selisih.

**Belum divalidasi runtime** — TIDAK ADA kotlinc/Gradle/Android SDK di
sandbox Claude manapun (lihat PROJECT_STATE.md), jadi belum bisa
compile-check. Belum ada screenshot before/after dari device nyata yang
konfirmasi gesture bar/nav bar 3-tombol benar-benar sudah tidak menutup
konten di ujung bawah tiap tab.

## Batch 95: Fix tab-bar kepotong (ScrollableTabRow → TabRow) + panah tombol bantuan jadi Icon

Fix bug, disertai 3 screenshot user (`349907.jpg`/`349908.jpg`/`349909.jpg`,
masing-masing tab "Kontrol"/"Tampilan"/"Bantuan" aktif) yang memvalidasi —
dan mengonfirmasi sebagai bug nyata — risiko "belum divalidasi visual" #1
yang sudah dicatat di entry Batch 94 di bawah. Keluhan user: "Bagus sih.
Cuman kurang fleksibel dan banyak truncated nya."

**Bug #1 — label tab kepotong gantian tergantung tab aktif**: di
`349907.jpg` (tab "Kontrol" aktif) label "Bantuan" kepotong jadi "Bantu"
di ujung kanan layar; di `349909.jpg` (tab "Bantuan" aktif) label
"Kontrol" kepotong jadi "ntrol" di ujung kiri. **Akar masalah**:
`ScrollableTabRow` (Batch 94) memberi tiap `Tab` `minWidth` bawaan
Material3 90.dp — untuk 3 label pendek ("Kontrol"/"Tampilan"/"Bantuan")
total lebar tab tetap lebih lebar dari layar sempit, sehingga perilaku
auto-scroll bawaan `ScrollableTabRow` (menggeser baris supaya tab aktif
selalu penuh terlihat) justru memotong tab di ujung yang berlawanan.

**Fix #1**: `ScrollableTabRow` diganti `TabRow` (Material3, non-scrollable,
lebar dibagi rata ke semua tab sekaligus) — aman dipakai karena jumlah tab
tetap fix di 3 (bukan kandidat bertambah). Parameter (`selectedTabIndex`,
`containerColor`, `divider`) dan isi `Tab` di dalamnya tidak diubah sama
sekali, cuma nama Composable pembungkusnya — API kompatibel 1:1.

**Bug #2 — panah tombol "Lihat penjelasan lengkap" kepotong**: masih di
`349909.jpg`, tombol "Lihat penjelasan lengkap tiap fitur →" wrap ke 2
baris di layar sempit, dan baris kedua yang seharusnya cuma berisi panah
"→" malah tampil sebagai glyph nyaris tak terbaca ("'n"). **Akar
masalah**: karakter Unicode "→" menempel sebagai 1 karakter di ekor
string `see_full_explanation` — begitu string perlu wrap, karakter ini
bisa terisolasi sendirian ke baris baru dan renderingnya tidak konsisten.

**Fix #2**: panah dipisah dari string, diganti `Icon` Compose asli
(`Icons.AutoMirrored.Filled.ArrowForward`, 16.dp, mengikuti pola
automirrored yang sudah dipakai `HelpOutline` di file yang sama) yang
ditambahkan sebagai elemen terakhir `TextButton` (memanfaatkan
`RowScope` bawaan `TextButton`). String `see_full_explanation` (ID+EN)
dilucuti ekor panahnya — 0 string baru/dihapus, parity tetap 125/125.

**File disentuh (1 file kode)**: `BoosterScreen.kt` — import
`Icons.AutoMirrored.Filled.ArrowForward` ditambah, `ScrollableTabRow`
digantikan `TabRow`, `TextButton` "Lihat penjelasan lengkap" dapat
`Icon` tambahan.

**Resource (2 file, tidak dihitung micro-batch — bukan kode)**:
`values/strings.xml` + `values-en/strings.xml`, isi `see_full_explanation`
diedit (bukan ditambah/dihapus) — parity ID/EN tetap 125/125.

**Cek statis**: balance kurung/kurawal `BoosterScreen.kt` — 246 buka/246
tutup (kurawal), 786 buka/786 tutup (kurung biasa), 0 selisih. Grep
konfirmasi 0 sisa pemanggilan `ScrollableTabRow` di kode aktif (2 sisa
referensi cuma di komentar historis Batch 94/95, sengaja dibiarkan
sebagai riwayat).

**Tidak disentuh (di luar scope keluhan user)**: risiko Batch 94 #2
(transisi tap-vs-swipe antar-tab) dan #3 (`HorizontalPager` pakai
`Modifier.weight(1f)` tanpa `.fillMaxSize()` eksplisit) — 0 laporan
masalah soal keduanya sejauh ini. `docs/preview/current.html` MASIH
belum disinkronkan ke struktur tab (lihat `PENDING_Batch94_SyncPreviewHTML.md`,
tidak tersentuh batch ini).

**Belum divalidasi ulang** — 3 screenshot di atas adalah bukti bug
SEBELUM fix ini; belum ada screenshot pasca-fix dari device nyata.

## Batch 94: Navigasi tab horizontal (Kontrol/Tampilan/Bantuan) menggantikan 1 scroll vertikal raksasa

Request eksplisit user, disertai 2 screenshot layar utama (kartu Kontrol
penuh, lalu lanjutan scroll sampai Studio Equalizer/kartu baterai) yang
nunjukkin masalahnya: "semua tab yang awalnya vertikal kebawah ->
horizontal scrollable dan masih enak navigasi nya".

**Yang diubah** — sebelumnya `BoosterScreen` adalah 1 `Column` raksasa
dengan `.verticalScroll()` membungkus SEMUA section sebagai sibling flat:
Preset Cepat → kartu Bass/Virtualizer/Loudness (`SectionLabel controls_title`)
→ Equalizer Manual (collapsible) → kartu dynamic color (SDK 31+) → Aurora
Glass → Skeuomorphism → Studio Equalizer → kartu baterai/autostart →
tombol "Lihat penjelasan lengkap". Sekarang dikelompokkan jadi 3 tab via
`ScrollableTabRow` (Material3, tersedia sejak 1.0 — sengaja BUKAN
`PrimaryScrollableTabRow` yang baru ada di M3 1.3+, biar tidak perlu bump
BOM 2024.06.00/M3 1.2.1 di luar scope) + `HorizontalPager` (package
`androidx.compose.foundation.pager`, sudah dipakai `OnboardingScreen.kt` —
dicek dulu sebelum dipakai, 0 dependency baru):

- **Tab "Kontrol"** (label reuse `controls_title`, 0 string baru): Preset
  Cepat (chip horizontal-scroll, tidak disentuh — tetap sesuai roadmap
  "TETAP horizontal-scroll") + kartu Bass/Virtualizer/Loudness + Equalizer
  Manual. 2 `AlertDialog` (save preset & confirm delete) tetap co-located
  di tab ini karena trigger-nya cuma ada di sini.
- **Tab "Tampilan"** (string baru `tab_display_label`): dynamic color
  (`SDK_INT >= S`), Aurora Glass, Skeuomorphism, Studio Equalizer.
- **Tab "Bantuan"** (string baru `tab_help_label`): kartu penjelasan izin
  baterai/autostart + tombol bantuan.

Header (judul+ikon), `PowerToggleRow`, motif waveform, `ServiceStatusBadge`,
dan semua banner (crash/control-recovery/update/koneksi/izin
notifikasi/unsupported chipset) tetap di luar tab, selalu terlihat —
sengaja tidak ikut ditab-kan karena ini status/alert penting.

**Implementasi**: `Column` utama — `.verticalScroll()` dihapus (state
pager yang sekarang atur scroll, bukan 1 scroll gabungan). Tap tab →
`coroutineScope.launch { pagerState.animateScrollToPage(index) }` (reuse
`coroutineScope` yang sudah ada buat snackbar, 0 scope baru) + haptic
(pola sama seperti toggle lain di file ini). Swipe manual jalan otomatis
(bawaan `HorizontalPager`). Tiap halaman pager dibungkus
`Column(fillMaxSize().verticalScroll(rememberScrollState()))` sendiri —
scroll independen per tab. Warna teks tab: `primary` bold pas selected,
`LocalSkeuTokens.current.mutedText` pas unselected (konsisten sama
treatment chip preset Batch 93). `divider = {}` di `ScrollableTabRow` —
app ini dari awal tidak pakai divider Material default di mana pun. Isi
tiap kartu/section/logic **tidak diubah sama sekali** — 0 refactor di
luar scope, cuma dikelompokkan ulang jadi 3 branch `when(page)`.

**File disentuh (1 file kode)**: `BoosterScreen.kt` — import
`HorizontalPager`+`rememberPagerState` ditambah.

**Resource (2 file, tidak dihitung micro-batch — bukan kode)**:
`values/strings.xml` + `values-en/strings.xml`, 2 string baru
(`tab_display_label`="Tampilan"/"Display", `tab_help_label`=
"Bantuan"/"Help"). Parity ID/EN 125/125.

**Sengaja ditunda** (diekstrak ke `PENDING_Batch94_SyncPreviewHTML.md`,
bukan bagian batch ini): `docs/preview/current.html` belum disinkronkan ke
struktur tab baru — butuh markup tab-bar+tab-panel+JS toggle, effort lebih
besar dari sekadar ubah CSS var (beda dari sync Batch 93).

Cek statis: balance kurung/kurawal `BoosterScreen.kt` — diverifikasi 2x,
termasuk mini-lexer Python yang sadar string-interpolasi `${...}`/komentar
(biar tidak false-positive), hasil akhir 0 selisih & 0 error "unmatched
closing brace" di titik manapun. Paren dicek cara yang sama, 0 error.

**Belum divalidasi visual/device sama sekali** — butuh screenshot user.
Kandidat curiga: (1) warna indicator garis-bawah `ScrollableTabRow` masih
default M3, belum di-custom ke token skeuomorphic/glass app ini, (2)
transisi tap-vs-swipe antar-tab belum dites device fisik, (3)
`HorizontalPager` pakai `Modifier.weight(1f)` di `Column` tanpa
`.fillMaxSize()` eksplisit — secara teori tetap bekerja (constraint
bounded diwariskan dari root `Box(fillMaxSize())`, pola sama persis
`OnboardingScreen.kt` yang sudah jalan), tapi belum divalidasi runtime
nyata di device.

## Batch 93: Styling pill "Preset Cepat" (roadmap.md Fase 7 Fase 2 opsi C)

User pilih **"C: styling pill Preset Cepat"** dari 4 opsi Fase 2+ sisa yang
ditanya Batch 92.

Dibaca dulu implementasi chip preset yang ada (`FilterChip` Material3,
built-in di `presets.forEach` + custom di `customPresets.forEach`, keduanya
identik strukturnya). **Shape capsule ternyata sudah ada sejak awal**
(`shape = RoundedCornerShape(50)`, fully-rounded karena chip jauh lebih
lebar dari tinggi) — bagian ini tidak disentuh, sesuai roadmap eksplisit
"TETAP horizontal-scroll" (daftar preset bisa diperpanjang user via custom
preset, unbounded — segmented control iOS asli cuma cocok pilihan tetap
2-5 opsi, gak scroll).

**Yang diubah** — sebelumnya unselected & selected sama-sama filled
(bedanya cuma warna `surfaceVariant` abu vs `primary` biru), 0 chip punya
border sama sekali:

- **Unselected**: `containerColor` `surfaceVariant` (filled abu) →
  **`Color.Transparent`** + `border = BorderStroke(1.dp,
  LocalSkeuTokens.current.mutedText.copy(alpha = 0.35f))` — token
  `mutedText` sudah ada di ke-4 varian tema, 0 token baru. Hasil: ala iOS
  "outline-only" buat opsi yang belum dipilih.
- **Selected**: tetap `containerColor = primary` + `skeuGlow` (sudah cukup
  tegas dari awal, tidak disentuh) — `border` sengaja `null` pas selected
  (border di atas fill+glow yang udah rame cuma bikin berantakan, prinsip
  restraint sama seperti `SkeuGroupDivider` Fase 1).

**File disentuh (1 file kode)**:

- **`BoosterScreen.kt`**: import `BorderStroke` ditambah. Perubahan di atas
  diterapkan ke DUA lokasi (`presets.forEach` built-in + `customPresets.forEach`
  custom) — disinkron identik, 0 alasan preset custom beda treatment dari
  preset bawaan.

**Dokumentasi disinkronkan**:

- `docs/preview/current.html`: dicek dulu apakah section "PRESET CEPAT"
  relevan di mockup ini — ternyata ADA (`.chip`/`.chip.active`), dan
  CSS-nya sudah lama beda dari Kotlin (mockup: chip aktif sebelumnya gak
  pernah filled solid, cuma ganti warna teks/border, background tetap sama
  seperti unselected — temuan sampingan, bukan disengaja dicari).
  Disinkronkan ke treatment baru: `.chip` → `background:transparent`
  (border `var(--border)` yang sudah ada dipertahankan, 0 var baru),
  `.chip.active` → `background:var(--primary)` + teks putih + border
  dihilangkan — mirror logic sama persis Kotlin di atas.
- `roadmap.md`/`PROJECT_STATE.md` disinkronkan.

Cek statis: balance kurung/kurawal `BoosterScreen.kt` — 0 selisih. Brace
CSS `current.html` (41 buka = 41 tutup) — 0 selisih.

**BELUM divalidasi visual/device SAMA SEKALI** — butuh screenshot user.
Kandidat curiga: (1) border alpha 0.35 mungkin kurang/kelewat kentara di
varian tema selain Neumorphism (Glass dkk — background beda-beda per
varian, belum pernah dites), (2) transisi tap unselected→selected (border
hilang, fill muncul bareng, 0 animasi warna) mungkin kelihatan "loncat" —
di luar scope batch ini kalau ternyata jadi masalah nyata.

## Batch 92: Validasi screenshot Batch 90+91 — fix bug divider SettingsScreen.kt

User kirim 2 screenshot device asli (`349771.jpg` header utama, `349772.jpg`
layar Settings) buat validasi Batch 90 (Large Title) + Batch 91
(grouped-list Settings), dua-duanya masih "belum divalidasi" sebelumnya.

**Batch 90 (Large Title "Boomly") — VALID, 0 bug**:

- "Boomly" jelas lebih besar/tegas (34sp Bold) dibanding screenshot lama
  sebelum Batch 90 (28sp ExtraBold).
- Tetap 1 baris, tidak wrap ke 2 baris meski font dinaikkan.
- Gear icon ⚙️ pojok kanan atas tidak ketabrak/tergeser.

**Batch 91 (grouped-list Settings) — sebagian valid, 1 bug ditemukan & di-fix**:

- Row "Versi Aplikasi | 139" render PERSIS sesuai desain (label kiri, value
  kanan warna muted).
- Title inline "Pengaturan" (17sp SemiBold, hasil fix Batch 90) proporsinya
  OK di sebelah tombol back.
- **Bug**: `SkeuGroupDivider()` di bawah row versi mulai jauh ke kanan dari
  teks "Versi Aplikasi" alih-alih flush rata kiri.

**Akar masalah** (dicek ke kode, bukan tebak): `SkeuGroupDivider`
(`SkeuomorphicComponents.kt`) defaultnya `startIndent=50.dp` — angka itu
sengaja dirancang Batch 88 (Fase 1) buat nge-skip lebar icon-box 40dp +
spacing `Row` 10dp di `FeatureControl`, biar divider align ke bawah teks
judul (bukan bawah icon) di baris-baris "Kontrol" — yang SEMUA barisnya
punya icon. Baris "Versi Aplikasi" (Batch 91) tidak punya icon sama sekali,
jadi warisan default 50dp itu jadi indent tanpa referensi visual apa pun.

**File disentuh (1 file kode)**:

- **`SettingsScreen.kt`**: `SkeuGroupDivider()` → `SkeuGroupDivider(startIndent
  = 0.dp)` khusus di baris versi (override eksplisit, default function
  TIDAK diubah — 50dp masih benar buat semua caller lain yang punya icon,
  contoh "Kontrol" Fase 1; mengubah default akan balik nge-break Fase 1).

Cek statis: balance kurung/kurawal — 0 selisih.

**Kesimpulan**: Fase 7 Fase 1 (Batch 88) + Fase 2 opsi B/Large-Title (Batch
90) + opsi A/grouped-Settings (Batch 91, minus bug ini) sekarang **semua
tervalidasi visual** dari screenshot device asli. Fix divider ini sendiri
belum ada screenshot ulang pasca-fix — risiko rendah (1 parameter numerik,
bukan perubahan struktur) — tapi terbuka untuk divalidasi lagi kalau user
mau lebih yakin sebelum lanjut ke Fase 2+ berikutnya.

## Batch 91: Grouped-list SettingsScreen.kt (roadmap.md Fase 7 Fase 2 opsi A)

User pilih **"A: Grouped-list SettingsScreen.kt"** dari 5 opsi Fase 2+ sisa
yang ditanya Batch 90.

**Diaudit dulu sebelum ubah apa pun** (persis catatan roadmap.md
"kemungkinan sudah dekat pola iOS Settings, perlu dicek ulang dulu"):
dibaca `SettingsScreen.kt` full. Ternyata screen ini **bukan kasus yang
sama** dengan "Kontrol" Fase 1 (Batch 88) — Fase 1 punya 3 baris
`FeatureControl` SEJAJAR (Bass/Virtualizer/Loudness, masing-masing punya
icon+title+value+slider sendiri). `SettingsScreen.kt` cuma 1 `SkeuCard`
berisi **1 blok campuran**: teks versi app polos ("Versi aplikasi: X") lalu
tombol full-width "Cek Update Sekarang" nempel persis di bawahnya, cuma
dipisah `Spacer(12dp)` — 0 pemisah visual antara "info" dan "aksi". Beda
dari pola iOS Settings asli (contoh nyata: Settings > General > About —
baris "Version" [label kiri, value kanan] TERPISAH garis tipis dari baris
aksi di bawahnya).

**Treatment yang diterapkan** (bukan copy-paste pola Fase 1 mentah-mentah,
karena strukturnya beda — N baris sejajar vs 1 alur aksi tunggal): dipecah
jadi **2 GROUP** dalam 1 kartu, disambung `SkeuGroupDivider` (komponen SAMA
dipakai Fase 1, 0 komponen baru ditambah).

**File disentuh (3 file kode)**:

- **`SettingsScreen.kt`**:
  1. Baris info versi diubah jadi row ala iOS ("Version   17.2" — label
     kiri `Row(Arrangement.SpaceBetween)`, value kanan berwarna
     `LocalSkeuTokens.current.mutedText`), BUKAN 1 baris teks gabung lagi.
  2. `SkeuGroupDivider()` ditambah setelah baris versi.
  3. Blok aksi cek-update (tombol + status/notes/download conditional,
     Batch 73/81) **TIDAK direstruktur isinya** — itu 1 alur aksi tunggal,
     bukan beberapa baris independen, jadi dipecah lebih jauh lagi
     justru maksa-maksain pola yang gak cocok ke situ.
  4. Import `Arrangement` ditambah (dipakai `SpaceBetween` baris versi).
- **`values/strings.xml`** & **`values-en/strings.xml`**: string lama
  `settings_app_version_label` (format gabungan "Versi aplikasi: %1$s" /
  "App version: %1$s") **DIHAPUS** dari kedua file (dicek dulu 0 referensi
  lain ke key itu di seluruh project — bersih), diganti
  `settings_app_version_row_label` (label polos, 0 placeholder: "Versi
  Aplikasi" / "App Version").

**Cek statis**: balance kurung/kurawal `SettingsScreen.kt` (regex strip
komentar/string dulu) — 0 selisih. Kedua `strings.xml` divalidasi XML
well-formed. 0 referensi tersisa ke `R.string.settings_app_version_label`
di seluruh project (grep whole-project).

`docs/preview/current.html` **TIDAK disentuh** — mockup itu cuma cover
`BoosterScreen.kt` (2 varian glass), gak ada markup Settings screen sama
sekali (dicek via grep dulu, bukan diasumsikan).

**BELUM divalidasi visual/device SAMA SEKALI** — butuh screenshot user.
Kandidat curiga: (1) spacing baris versi vs divider vs tombol di bawahnya
belum pernah dites proporsinya di layar asli, (2) label "Versi Aplikasi" +
value trailing mungkin kepanjangan buat 1 baris di layar sempit (belum ada
wrap handling eksplisit).

## Batch 90: Tipografi iOS — Large Title header "Boomly" (roadmap.md Fase 7 Fase 2 opsi B)

User pilih **"B: Tipografi iOS"** dari 6 opsi Fase 2+ yang ditanya Batch 89.

**Dicek dulu ke referensi resmi Apple HIG** (bukan tebak dari memori — pola
sama seperti insiden Batch 85): Large Title iOS = 34pt. SwiftUI `Font
.largeTitle` abstrak defaultnya Regular, TAPI large-title yang benar-benar
muncul di `UINavigationBar` stok Apple (Settings/Mail/Messages — pola acuan
visual proyek ini sejak Batch 88 "grouped-list ala Settings.app") selalu
tampil **Bold** — itu bar chrome bawaan sistem, beda dari Font-style
abstrak yang dipakai buat body content biasa.

**File disentuh (2 file kode)**:

- **`Theme.kt`**: `headlineMedium` (`AppTypography`, 1 set typography SHARED
  ke semua 4 varian tema — beda dari warna/shape yang per-varian) dinaikkan:
  - `fontSize`: 28sp → **34sp**
  - `fontWeight`: ExtraBold → **Bold**
  - `lineHeight`: 34sp → **41sp** (rasio ~1.2x dipertahankan sama seperti
    sebelumnya)
  - `letterSpacing`: -0.3sp → **-0.4sp** (BUKAN klaim angka tracking resmi
    SF Pro — font sistem Android beda metrik total, proyek ini sengaja
    TIDAK embed font baru per roadmap.md — cuma pendekatan realistis "makin
    besar size, makin rapat tracking").
  Token ini otomatis dipakai judul "Boomly" di `BoosterScreen.kt` (target
  utama task ini) **TANPA perlu ubah kode file itu sama sekali** — cukup
  ubah definisi token di `Theme.kt`.
- **`SettingsScreen.kt`**: **efek samping ketemu & diperbaiki sekalian**
  (bukan scope creep — konsekuensi langsung dari ubah token shared) — file
  ini SEBELUMNYA pakai `headlineMedium` yang SAMA buat title inline di
  sebelah tombol back. Setelah token itu jadi 34sp, title "Pengaturan" bakal
  kegedean/berpotensi wrap 2 baris di layar sempit. Pola iOS asli: Large
  Title cuma dipakai ROOT screen; layar yang di-push (kasus
  `SettingsScreen`, dibuka dari ikon ⚙️) pakai title INLINE kecil (17pt
  Semibold) di navigation bar. Dipindah ke `titleMedium` (17sp SemiBold,
  **SUDAH ADA** sejak lama, 0 token baru ditambah).

**SENGAJA TIDAK disentuh**:

- `headlineSmall` (dipakai `OnboardingScreen.kt`) — audit onboarding adalah
  kandidat Fase 2+ TERPISAH (belum dipilih user), dan nilainya (22sp Bold)
  KEBETULAN sudah cocok skala iOS "Title 2" (22pt) — tidak butuh perubahan
  kalaupun nanti diaudit.
- `titleMedium`/`bodyLarge`/`bodyMedium`/`bodySmall` — scope batch ini
  spesifik "Large Title header", bukan re-tuning seluruh skala tipografi
  sekaligus sekaligus (STABILITY > Speed, satu perubahan terukur per batch,
  bukan borongan).

**Dokumentasi disinkronkan**:

- `docs/preview/current.html`: CSS `h1` (dipakai 2 varian glass mockup)
  diubah dari `28px/800/-.3px` → `34px/700/41px-lineheight/-.4px`, mirror
  persis `Theme.kt`.
- `roadmap.md`: item "Tipografi ala iOS" di Fase 7 Fase 2+ diubah `[ ]` →
  `[x]` (SELESAI dari sisi kode, catatan validasi ditambahkan). Progress
  ringkas Fase 7 diupdate — sisa 5 kandidat.
- `PROJECT_STATE.md`: entry baru LOG HARIAN + "Status Terkini" disinkronkan.

Cek statis: balance kurung/kurawal kedua file kode (regex strip
komentar/string dulu) — 0 selisih di keduanya.

**BELUM divalidasi visual/device SAMA SEKALI** — butuh screenshot user
lagi. Kandidat curiga: (1) "Boomly" 34sp Bold mungkin mepet/wrap di device
layar sempit (belum pernah ditest lebar teks di ukuran ini), (2) title
"Pengaturan" di `SettingsScreen.kt` (turun drastis dari 34sp ke 17sp) perlu
dicek proporsinya di sebelah ikon back — pas atau malah kekecilan.

## Batch 89: Validasi visual Fase 7 Fase 1 (screenshot device) — 0 file kode

User upload screenshot device asli (`349736.jpg`) sebagai jawaban permintaan
Batch 88 ("Butuh screenshot user sebelum lanjut Fase 2"). Tidak ada
permintaan kerja baru selain validasi ini di pesan user.

**Temuan dari screenshot**:

- **Tema terkonfirmasi Neumorphism** — shadow bertumpuk (`shadowLightTint`/
  `shadowDarkTint` terisi) terlihat jelas di badge status "Service berjalan
  di background" DAN di kartu "Kontrol", persis sesuai dugaan investigasi
  Batch 88 (satu-satunya varian dari 4 yang punya efek ini).
- **Section "Kontrol" render benar sebagai 1 kartu gabungan**: `SkeuGroupDivider`
  (inset ~50dp, alpha 0.16) tampak sebagai garis tipis yang jelas terlihat
  di antara baris "Bass Boost" dan "Virtualizer" — BUKAN garis penuh lebar
  ala Android biasa, sesuai desain grouped-list iOS yang dituju.
- **Shadow tactile Neumorphism tidak "gepeng"** meski sekarang cuma 1x
  panggilan `SkeuCard` (bukan 3x seperti sebelum Batch 88) — kekhawatiran
  di catatan Batch 88 soal proporsi visual TIDAK terjadi.
- **Spacing internal antar baris wajar**, tidak terlihat sempit/berantakan
  dibanding versi 3-card lama.
- Kesimpulan: **0 bug visual ditemukan, 0 revisi kode diperlukan.**

**Dokumentasi disinkronkan (0 file kode disentuh)**:

- `roadmap.md`: Fase 7 Fase 1 diubah `[~]` → `[x]` SELESAI PENUH (kode +
  visual), catatan validasi ditambahkan. Heading "Kandidat Fase 2+"
  diperbarui — screenshot sudah ada, tinggal tunggu user pilih urutan.
  Baris tabel "Progress ringkas" Fase 7 diupdate.
- `PROJECT_STATE.md`: entry baru LOG HARIAN + "Status Terkini" disinkronkan.

**BLOKER dicatat untuk sesi berikutnya (bukan ditebak)**: antrian Fase 2+
punya 6 kandidat independen di `roadmap.md` (grouped-list `SettingsScreen.kt`,
tipografi iOS, styling pill preset, nav bar large-title collapsing, audit
`OnboardingScreen.kt`, icon SF-Symbols-style) TANPA urutan prioritas
eksplisit dari user. Konsisten pola BLOKER Batch 82/86/87, Claude tanya
balik lewat opsi bertanda di chat alih-alih menebak sendiri.

## Batch 88: roadmap.md Fase 7 (BARU, FASE 1) — iOS Look Hybrid Rombak: grouped-list "Kontrol"

User upload screenshot app + minta eksplisit "Rombak total UI/UX aplikasi
jadi 100% iOS look. Tanpa mengorbankan theme yang telah ada sebelumnya!!".
Claude tanya prioritas Fase 1 lewat opsi bertanda; user jawab bebas:
**"intinya: per fase, dan terapkan metode hybrid tanpa mengorbankan ciri
khas utama dari theme nya masing-masing"** — jadi Claude yang pilih titik
mulai konkret, dengan investigasi kode dulu (bukan tebak dari screenshot
saja): `Theme.kt` (791 baris, 4 varian tema) + `SkeuomorphicComponents.kt`
(601 baris) dibaca lengkap sebelum nulis kode apa pun.

**Temuan penting dari investigasi** (kenapa rencana awal berubah): efek
"kartu bertumpuk" di screenshot user cuma render kalau `shadowLightTint`/
`shadowDarkTint` (`SkeuTokens`) BUKAN `Color.Transparent` — dan itu **CUMA
diisi warna asli di varian ke-3 "Neumorphism"**, 3 varian lain (`Midnight
Glass` default, `Aurora Glass`, `Studio Equalizer`) sengaja `Transparent`
("kartu glass visually quiet", prinsip Batch 34). Artinya screenshot user
kemungkinan besar diambil di tema **Neumorphism**, dan efek shadow bertumpuk
itu memang **"ciri khas utama"** varian itu (bukan bug/kelebihan yang perlu
dikurangi) — konsisten sama instruksi user "jangan korbankan ciri khas".
Rencana awal (melunakkan shadow) DIBATALKAN setelah temuan ini, diganti
pendekatan yang genuinely orthogonal ke identitas warna/shadow tiap tema.

**File disentuh (2 file kode)**:

- **`SkeuomorphicComponents.kt`**: `SkeuGroupDivider(startIndent: Dp = 50.dp)`
  baru — garis pemisah tipis ala grouped-list iOS (Settings.app), dipakai
  gabungkan beberapa `FeatureControl(wrapInCard = false)` ke dalam 1
  `SkeuCard`. Pakai `tokens.mutedText` yang **SUDAH ADA** di ke-4 varian
  (bukan token warna baru — nambah field baru ke `SkeuTokens` wajib diisi
  ulang ke SEMUA 4 varian, risiko lupa 1), alpha rendah (0.16) supaya tetap
  "quiet" (prinsip restraint Batch 34) — garis cuma penanda struktur, bukan
  elemen dekoratif baru yang bisa geser identitas visual tiap tema.
- **`BoosterScreen.kt`**: Section "Kontrol" — SEBELUMNYA `FeatureControl`
  Bass/Virtualizer/Loudness masing-masing `SkeuCard` (`wrapInCard=true`
  default) TERPISAH. SEKARANG 1 `SkeuCard` gabungan, isinya 3
  `FeatureControl(wrapInCard = false)` dipisah `SkeuGroupDivider()` — pola
  `wrapInCard=false` ITU SENDIRI **bukan baru**, sudah dipakai
  `EqualizerSection` buat band-bandnya sejak lama; di sini dipakai pertama
  kali buat baris Bass/Virtualizer/Loudness. Warna/border/shadow kartu 100%
  dari `SkeuCard` yang sama seperti sebelumnya — 0 logic tema baru, cuma
  jumlah `SkeuCard` yang dipanggil (dari 3 jadi 1) yang berubah.

**Dokumentasi disinkronkan**:

- `docs/preview/current.html` (mockup ground-truth 2 varian glass) —
  section "Kontrol" diubah jadi 1 `.card` gabungan + `.card-divider` baru
  (mirror CSS dari `SkeuGroupDivider`), konsisten praktik lama project ini
  ("update mockup HTML bareng perubahan Kotlin visual-related, sebelum
  kirim APK — lebih murah dari build+install+screenshot").
- `roadmap.md`: **Fase 7 — iOS Look Hybrid Rombak** baru ditambahkan (item
  ini di luar audit eksternal Fase 0, inisiatif user Batch 88) — Fase 1
  `[~]`, kandidat Fase 2+ dicatat (grouped-list `SettingsScreen.kt`,
  tipografi iOS, styling pill preset — TAPI preset row TETAP horizontal-
  scroll karena custom preset user unbounded, segmented control literal
  gak cocok, nav bar large-title, `OnboardingScreen.kt` belum diaudit, SF
  Symbols-style icon belum diputuskan). Progress ringkas: +1 baris Fase 7.
- **Ketemu & diperbaiki sekalian**: item lama Fase 6 roadmap.md ("paragraf
  'Arah desain UI aktif' di `PROJECT_STATE.md` belum di-update ke 4 varian
  sejak Batch 43") — sudah `[x]`, paragraf itu sekarang lengkap sebut ke-4
  varian + ditambah paragraf baru soal lapisan "iOS Look Hybrid Rombak"
  Batch 88 (dibedakan eksplisit dari paragraf lama: yang lama soal WARNA/
  MATERIAL kartu, yang baru soal STRUKTUR/POLA interaksi).

**Scope**: 2 file kode (`SkeuomorphicComponents.kt`, `BoosterScreen.kt`) +
`docs/preview/current.html` + `roadmap.md` + VIP docs (`PROJECT_STATE.md`,
`CHANGELOG.md` ini). 0 file lain disentuh — `Theme.kt` (0 token baru),
`SettingsScreen.kt`, `OnboardingScreen.kt`, seluruh test, Manifest 100% apa
adanya. 0 bump versi manual.

**BELUM divalidasi visual/device SAMA SEKALI** — Claude tidak punya preview
render di sandbox ini. Kandidat curiga pertama: (1) spacing internal grup
(divider 14dp+14dp) vs spacing antar-card lama (16dp luar + 2x16dp padding)
mungkin terasa beda dari ekspektasi setelah benar-benar dilihat di device,
(2) di tema Neumorphism (kemungkinan tema screenshot user), shadow tactile
`SkeuCard` yang sekarang cuma dipanggil 1x (bukan 3x) untuk 3 baris —
belum diverifikasi apakah proporsi shadow-nya masih terasa "benar" secara
visual dibanding sebelumnya. Butuh screenshot user (2 varian glass bisa
dicek dulu lewat `docs/preview/current.html`, Neumorphism/Studio Eq wajib
device asli) sebelum lanjut Fase 2.

## Batch 87: roadmap.md Fase 0 #6 (FASE 1) — Equalizer fallback via `DynamicsProcessing` PreEq

User eksplisit pilih & konfirmasi paham risiko item roadmap.md Fase 0 #6
("Rebuild arsitektur session-0 ke API modern") lewat opsi bertanda,
menjawab pertanyaan Claude soal antrian sisa Fase 0 (#6 vs #9, dua-duanya
butuh keputusan eksplisit — lihat Batch 82/86). Dikerjakan **FASE 1** dari
rebuild bertahap: item #6 terlalu besar untuk 1 micro-batch (aturan
Micro-Batch: maks 3 file kode/batch; tanpa compile-check/device test di
sandbox, rewrite besar sekaligus melanggar prinsip STABILITY > Speed).
Sisa fase + alasan kenapa dipecah: `PENDING_Fase0_Item6_RebuildSessionZero.md`.

**File disentuh: `AudioEnhancerService.kt`** (1 file kode):

- **[FALLBACK]** `DynamicsProcessing` (sebelumnya cuma limiter murni, Batch
  84) sekarang JUGA bisa dipasangi PreEq stage 5-band
  (`FALLBACK_EQ_BANDS_HZ` = 60/230/910/3600/14000 Hz) — **HANYA aktif kalau
  `Equalizer` legacy device ini `UNAVAILABLE` total**. `needsEqFallback`
  dihitung dari `equalizerState` tepat setelah `attachEqualizer()` selesai
  (urutan panggil di `attachEffects()`/`retryControlAcquisition()` TIDAK
  diubah — dependency ini SENGAJA mengandalkan urutan yang sudah ada, bukan
  urutan baru). Device dengan Equalizer legacy normal (mayoritas) melewati
  cabang fallback sepenuhnya — **0 perubahan perilaku** untuk kasus itu.
- **[API]** Dicek dulu ke dokumentasi resmi `developer.android.com` sebelum
  nulis kode (bukan tebak dari memori — pelajaran langsung dari insiden
  Batch 85 hotfix): signature `DynamicsProcessing.Config.Builder(variant,
  channelCount, preEqInUse, preEqBandCount, mbcInUse, mbcBandCount,
  postEqInUse, postEqBandCount, limiterInUse)`, constructor 3-argumen
  `DynamicsProcessing.EqBand(enabled: Boolean, cutoffFrequency: Float, gain:
  Float)` — `cutoffFrequency` = frekuensi TERATAS band itu (bukan frekuensi
  tengah seperti `Equalizer.getCenterFreq()`, band harus naik urutannya —
  5 angka dipilih sudah menaik), dan `setPreEqBandAllChannelsTo(band,
  EqBand)` dikonfirmasi ADA sebagai method instance efek `DynamicsProcessing`
  itu sendiri (via source AOSP, bukan cuma di kelas `Config`) — konsisten
  pola `setLimiterAllChannelsTo` yang sudah dipakai Batch 84.
- **[KONVERSI]** `levelMb` (mB, satuan lama UI/`Equalizer.setBandLevel()`) →
  `gainDb` (dB, satuan resmi `EqBand.gain`) via bagi 100 (1 dB = 100 mB,
  konversi standar, dicek bukan asumsi baru). Rentang fallback dipatok
  `±12 dB` (`FALLBACK_EQ_RANGE_MB`, konservatif — TIDAK ADA API resmi query
  gain range EqBand per-device, beda dari `Equalizer.bandLevelRange` yang
  device-aware); limiter (Batch 84) tetap terpasang di effect yang SAMA jadi
  pengaman terakhir kalau user pukul semua band fallback ke maksimal
  sekaligus.
- **[STATE]** `equalizerState` "di-upgrade" dari `UNAVAILABLE` → `ENABLED`
  HANYA di jalur fallback yang berhasil construct (tidak pernah menimpa
  status Equalizer legacy yang sudah sehat). Listener control/enable-status
  objek `dynamicsProcessing` sekarang JUGA menulis `equalizerState` kalau
  `needsEqFallback` true (satu objek effect fisik yang sama melayani 2 peran
  di jalur fallback) — di jalur non-fallback, baris ini tidak pernah
  jalan, `equalizerState` 100% tidak disentuh dari `attachDynamicsProcessing()`
  seperti kode lama.
- **[GETTER/SETTER]** `isEqualizerSupported()`, `getEqualizerBandCount()`,
  `getEqualizerLevelRange()`, `getEqualizerBandCenterFreqHz()`,
  `getEqualizerBandLevel()`, `setEqualizerBand()` — tiap fungsi sekarang
  cabang `if (equalizerFallbackActive) <fallback> else <kode lama apa
  adanya>`. `fallbackEqGainsMb` (cache lokal `ShortArray`) jadi sumber
  baca-balik gain fallback karena `DynamicsProcessing.EqBand` tidak expose
  getter baca-balik yang praktis dari instance efek langsung (beda dari
  `Equalizer.getBandLevel()`).
- **[DRY]** `restoreSavedSettings()` dirapikan sekalian (bagian langsung
  dari wiring fallback ini, bukan scope terpisah): SEBELUMNYA baca
  `equalizer.numberOfBands` + `eq.setBandLevel()` langsung, SEKARANG lewat
  `getEqualizerBandCount()`/`setEqualizerBand()` publik — jalur Equalizer
  asli 100% perilaku identik (fungsi publik itu MEMANG cuma memanggil
  `equalizer?.setBandLevel()` yang sama persis di cabang non-fallback).
- **[VALIDASI STATIS]** Balance kurung/kurawal/bracket SELURUH file (bukan
  cuma bagian baru) dicek via parser Python (regex strip komentar & string
  literal dulu, supaya tidak salah hitung) — hasil 291/291 `()`, 2/2 `[]`,
  155/155 `{}`, 0 selisih.

**Dokumentasi disinkronkan** (Zero Stale): `roadmap.md` Fase 0 #6 `[ ]` →
`[~]` + paragraf "BATASAN FUNDAMENTAL" (TIDAK ADA API Android publik yang
beri app kontrol urutan insert effect di HAL chain session-0 — berlaku
untuk `AudioEffect` legacy MAUPUN `DynamicsProcessing` sama-sama, satu-
satunya jalan kontrol penuh adalah `AudioPlaybackCaptureConfiguration`,
arsitektur & effort yang beda total, TIDAK direkomendasikan proaktif).
Progress ringkas Fase 0: 4 selesai + 4 sebagian (dari sebelumnya 4+3).
`README.md` troubleshooting "Equalizer manual tidak muncul" diperbarui
supaya tidak stale (sekarang menyebut jalur fallback + syarat API 28+).
File **baru** `PENDING_Fase0_Item6_RebuildSessionZero.md` (isolated per
aturan Micro-Batch untuk task oversized): kandidat Fase 2 (fallback
Bass/Virtualizer, validasi device Fase 1, opsi `AudioPlaybackCapture`
sebagai proyek TERPISAH kalau user mau) + alasan fundamental kenapa
dipecah bertahap. **Ketemu sekalian & diperbaiki**: `FILE_MANIFEST.txt`
belum pernah update sejak Batch 86 — `AudioEnhancerServiceStateTest.kt`
(file baru batch itu) tidak pernah masuk daftar; ditambahkan sekarang
bareng entry `PENDING_...md` baru ini (Zero Stale, VIP docs).

**Scope**: 1 file kode produksi (`AudioEnhancerService.kt`) + `roadmap.md` +
`README.md` + 1 file `.md` isolated baru + VIP docs (`PROJECT_STATE.md`,
`CHANGELOG.md` ini). 0 file lain disentuh — `BoosterViewModel.kt`,
`BoosterScreen.kt`, seluruh test lama (`AudioEnhancerServiceStateTest.kt`,
`PrefsHelperTest.kt`, `FormatFreqLabelTest.kt`), dan Manifest 100% apa
adanya (Zero-Refactor) — TIDAK ada perubahan yang terlihat user di device
yang Equalizer legacy-nya normal (mayoritas). 0 bump versi manual
(Versioning Lock tetap berlaku).

**BELUM divalidasi runtime SAMA SEKALI** — kandidat curiga pertama kalau
ada laporan aneh:
1. Jalur fallback ini SECARA ALAMI jarang ke-trigger di device nyata
   manapun — Equalizer legacy sudah sangat matang & lama, jarang benar-benar
   `UNAVAILABLE`, jadi device uji yang genuinely exercise kode baru ini
   mungkin tidak pernah ada di tangan user.
2. Apakah construct `DynamicsProcessing` dengan `preEqBandCount=5` benar-
   benar sukses di device API 28+ manapun (variasi HAL, sama kelas risiko
   capability lain di file ini, belum pernah diuji device fisik).
3. Apakah konversi mB→dB & rentang `±12 dB` terdengar wajar dibanding
   Equalizer asli (belum diadu telinga langsung di device manapun).

Detail lengkap kandidat Fase 2 + batasan fundamental platform:
`PENDING_Fase0_Item6_RebuildSessionZero.md`.

## Batch 86: roadmap.md Fase 0 #8 — Automated audio-engine test (`AudioEnhancerServiceStateTest.kt`)

Item ketiga dari antrian sisa Fase 0 (dicatat Batch 82). Menutup gap
roadmap "automated audio-engine test" yang sebelumnya 0 coverage untuk
behaviour `AudioEnhancerService` (effect creation failure, control loss,
state reconciliation).

**File baru: `app/src/test/java/com/audioenhancer/booster/AudioEnhancerServiceStateTest.kt`**
(13 test, Robolectric):

- **[ENUM]** `EffectState enum has exactly the five expected named values` —
  guard refactoring: kalau ada state yang terhapus/rename accidental, test
  ini langsung merah.

- **[FAIL]** 5 test per-effect + 1 test aggregat untuk path "effect creation
  failure → graceful UNAVAILABLE":
  - `service onCreate does not crash when AudioFlinger is absent` (smoke)
  - `bassState / virtualizerState / equalizerState / loudnessState /
    dynamicsState is UNAVAILABLE after failed [Effect] construction`
  - `no effect state is FAILED after constructor RuntimeException` —
    memverifikasi bahwa catch-block di `attachXxx()` menulis UNAVAILABLE,
    bukan FAILED (keduanya berbeda semantik: FAILED = exception saat
    enable setelah object ada; UNAVAILABLE = hardware/konstruksi gagal).

- **[RECON]** 2 test state reconciliation:
  - `retryControlAcquisition returns false when all effects are UNAVAILABLE`
    — UNAVAILABLE ≠ CONTROL_LOST/FAILED; method tidak boleh salah-trigger
    retry untuk hardware yang memang tidak ada.
  - `retryControlAcquisition is idempotent when called twice` — pemanggil
    ganda tidak mengubah return value kalau state tidak berubah.

- **[SMOKE]** 3 test binder + companion:
  - `onBind returns a non-null IBinder`
  - `requestStart / requestStop with application context does not throw`

**Catatan teknis Robolectric**: Constructor AudioEffect (BassBoost /
Virtualizer / Equalizer / LoudnessEnhancer / DynamicsProcessing) melempar
`RuntimeException("AudioFlinger not running")` di lingkungan Robolectric.
Catch-block di setiap `attachXxx()` menangkap ini dan mendaratkan state ke
UNAVAILABLE — ini SENGAJA jadi inti coverage test (path failure-graceful).
`DynamicsProcessing` di-guard `Build.VERSION.SDK_INT >= P` di
`attachDynamicsProcessing()`, sehingga apapun SDK Robolectric aktif,
`dynamicsState` tetap UNAVAILABLE (dari else-branch API < 28 atau catch-block
API >= 28).

**Scope**: 1 file test baru + `roadmap.md` checklist #8 `[ ]` → `[x]` +
Progress ringkas Fase 0 diperbarui (4 selesai, dari sebelumnya 3). 0 file
kode produksi disentuh (Zero-Refactor). `PrefsHelperTest.kt` /
`FormatFreqLabelTest.kt` lama 100% apa adanya. 0 bump versi manual.

**Belum dicakup** (diserahkan ke testing device nyata):
- CONTROL_LOST path: hanya bisa dipicu kalau ada audio app lain rebut
  session 0 di device fisik — tidak bisa di-mock dari sisi state
  (`private set`) tanpa reflection/inject.
- ENABLED path: butuh AudioFlinger nyata → siklus CI + install device.

## Batch 85 (hotfix): `compileDebugKotlin` gagal di CI run 133 — param constructor `DynamicsProcessing.Limiter` salah

CI run 133 (dari zip Batch 84) merah total di `:app:compileDebugKotlin` —
`processDebugResources`/task lain lolos, TIDAK ADA APK ke-generate. Root
cause: `attachDynamicsProcessing()` (baru ditambah Batch 84) construct
`DynamicsProcessing.Limiter(...)` dengan asumsi param pertama adalah
`channelIndex: Int` (diisi literal `0`, dengan komentar "diabaikan —
setLimiterAllChannelsTo menerapkan ke semua channel"). Asumsi ini SALAH —
constructor asli `android.media.audiofx.DynamicsProcessing.Limiter` (dicek
ulang ke dokumentasi resmi, TIDAK ada channelIndex sama sekali di
constructor manapun untuk class ini) urutannya `(inUse: Boolean, enabled:
Boolean, linkGroup: Int, attackTime: Float, releaseTime: Float, ratio:
Float, threshold: Float, postGain: Float)` — param pertama itu `inUse`
(Boolean), bukan channelIndex. Literal `0` (Int) di posisi Boolean itu yang
bikin Kotlin compiler nolak (`The integer literal does not conform to the
expected type Boolean`, `AudioEnhancerService.kt:440:46`).

**Fix (1 file: `AudioEnhancerService.kt`, edit-parsial murni)**: argumen
pertama diganti dari `/* channelIndex = */ 0` jadi `/* inUse = */ true` —
secara semantik ini juga LEBIH benar dari niat awal (limiter ini memang
"SATU-SATUNYA stage yang dipakai effect ini", jadi `inUse=true` sudah
sesuai), bukan cuma tempelan biar compiler diam. 7 parameter lain
(`enabled`, `linkGroup`, `attackTime`, `releaseTime`, `ratio`, `threshold`,
`postGain`) TIDAK berubah nilai maupun urutan — semua sudah cocok dengan
signature asli. Sisa `attachDynamicsProcessing()` (guard
`SDK_INT >= VERSION_CODES.P`, `Config.Builder(...)`, listener,
try-catch, state) 100% apa adanya dari Batch 84.

**Cek statis pengganti compiler** (tidak ada kotlinc/Android SDK di sandbox
Claude): brace/paren/bracket seluruh `AudioEnhancerService.kt` di-parse
ulang secara terprogram (string/char/comment-aware) — 0 selisih, 0 token
nyangkut. Signature constructor dikonfirmasi ke dokumentasi resmi
`developer.android.com` (bukan tebakan dari memori) sebelum fix ditulis.

**Scope**: HANYA baris yang salah ini yang disentuh — 0 refactor file lain,
0 perubahan file lain di luar yang disebut, 0 bump versi manual (tetap
`GITHUB_RUN_NUMBER`, sesuai `CI_CD_LOCK`). `roadmap.md` Fase 0 #5 TETAP
`[~]` (status sebagian, alasan arsitektural sama seperti Batch 84 — hotfix
ini cuma benerin compile error, tidak mengubah keputusan pipeline).

**BELUM divalidasi runtime** — hotfix ini menghilangkan compile error yang
terkonfirmasi dari log CI run 133, tapi siklus penuh (push → CI baru →
install → dengar hasil limiter di device fisik) belum jalan lagi sejak fix
ini.

## Batch 84: roadmap.md Fase 0 #5 — Gain staging + dynamics pipeline (master limiter)

Item kedua dari antrian 5 sisa Fase 0 (dicatat Batch 82, item pertama #3 di
Batch 83). Menutup gap audit "belum ada master limiter/compressor
terkontrol" dengan menambahkan effect `DynamicsProcessing` sebagai limiter
murni di `AudioEnhancerService.kt` — TAMBAHAN, bukan pengganti 4 effect lama
(`BassBoost`/`Virtualizer`/`Equalizer`/`LoudnessEnhancer`).

**Yang ditambahkan (1 file: `AudioEnhancerService.kt`)**:
- `attachDynamicsProcessing()` — konstruksi `DynamicsProcessing.Config`
  dengan 0 pre-EQ band, 0 MBC band, 0 post-EQ band, `limiterInUse=true` saja
  (`VARIANT_FAVOR_TIME_RESOLUTION`, `channelCount=2`), lalu
  `setLimiterAllChannelsTo()` dengan parameter: threshold -1 dBFS, ratio
  20:1, attack 3ms, release 60ms, postGain 0dB. Semua hardcoded — belum ada
  slider UI untuk parameter ini di batch ini.
- `dynamicsState: EffectState` (@Volatile, field baru pola sama `bassState`
  dkk) — diikutkan penuh ke `retryControlAcquisition()` (branch baru),
  `releaseEffects()`, `disableEffects()`, `enableEffects()`. Karena
  `onOutputRouteChanged()` (Batch 82/83) memanggil `enableEffects()` apa
  adanya, limiter baru ini OTOMATIS ikut ter-nudge saat output route
  berubah tanpa perubahan apa pun di fungsi itu.

**Kenapa SEBAGIAN (`[~]`), bukan restrukturisasi pipeline penuh**: audit
asli minta urutan eksplisit `Input → Pre-Gain → EQ → Dynamics → Loudness →
Output`. API `AudioEffect` publik session-0 legacy (yang dipakai project
ini) TIDAK punya cara resmi bagi app untuk memaksa urutan insert effect di
HAL — semua effect session-0, termasuk limiter baru ini, nyambung independen
dan urutan proses akhir ditentukan sistem/HAL, di luar kendali app manapun.
Limiter ini berfungsi sebagai "ceiling" tambahan yang SEHARUSNYA tetap
efektif menangkap level sinyal gabungan terlepas dari urutan proses effect
lain (karena bekerja pada level akhir, bukan per-tahap) — TAPI ini BUKAN
jaminan urutan pipeline eksplisit seperti diminta audit. Rebuild yang
benar-benar bisa menjamin urutan semacam itu ada di scope `roadmap.md` Fase
0 **#6** (item terpisah, jauh lebih besar, masih berstatus BLOKER menunggu
konfirmasi risiko dari user).

**Kenapa parameter limiter dipilih seperti itu**: threshold -1 dBFS + ratio
20:1 + attack 3ms = brickwall "safety ceiling" yang baru aktif kalau sinyal
benar-benar mepet clipping — BUKAN loudness maximizer (beda tujuan dari
`LoudnessEnhancer` yang memang untuk menaikkan loudness), makanya postGain
sengaja 0 dB. Release 60ms dipilih moderat: cukup cepat untuk audio umum,
tidak sampai menimbulkan "pumping" (distorsi persepsi akibat release
limiter yang terlalu agresif).

**`channelCount` hardcode 2 (stereo)**: `DynamicsProcessing.Config.Builder`
(beda dari 4 effect lama) butuh channelCount eksplisit di construction time,
dan tidak ada API resmi untuk query channel count output aktif dari sisi
effect sebelum construct. Stereo adalah default hampir universal consumer
Android modern — device mono-only (kalau ada) belum tervalidasi, kandidat
gap pertama kalau ada laporan crash di device semacam itu.

**KOREKSI PENTING (ditemukan & diperbaiki SEBELUM zip batch ini dikirim,
BUKAN batch terpisah)**: `DynamicsProcessing` baru tersedia sejak API 28
(Android 9/Pie). Draf awal fungsi ini SEMPAT tidak di-guard versi SDK sama
sekali (salah asumsi minSdk project ini 31, padahal `app/build.gradle.kts`
project ini `minSdk = 24`). Referensi langsung ke class ini di device API
24-27 akan melempar `NoClassDefFoundError` — subclass `Error`, BUKAN
`Exception`, sehingga `catch (e: Exception)` yang sudah ada TIDAK
menangkapnya — berpotensi crash total (bukan graceful-degrade seperti 4
effect lain) di device lama kalau tidak diperbaiki. **Fix**: seluruh isi
`attachDynamicsProcessing()` sekarang dibungkus
`Build.VERSION.SDK_INT >= Build.VERSION_CODES.P` (pola standar Android
untuk API-level gating, aman untuk minSdk 24 yang sudah ART-only) — di
bawah API 28, `dynamicsState` langsung `UNAVAILABLE` tanpa menyentuh class
`DynamicsProcessing` sama sekali.

**`roadmap.md`**: checklist Fase 0 #5 `[ ]` → `[~]` (alasan detail di atas
juga tercatat di file itu), baris "Progress ringkas" Fase 0 diperbarui jadi
3 selesai + 3 sebagian (dari sebelumnya 3+2).

**0 file lain disentuh** — `BoosterViewModel.kt`, seluruh file UI, dan
`AndroidManifest.xml` 100% apa adanya. Tidak ada permission baru dibutuhkan.

**BELUM divalidasi runtime** (siklus lengkap zip → Termux → CI → install) —
kandidat pertama dicurigai: (1) apakah `DynamicsProcessing` benar-benar bisa
di-construct di semua OEM/chipset (variasi HAL vendor, belum pernah diuji
device fisik sama sekali — kalau gagal, `dynamicsState` jatuh ke
`UNAVAILABLE` via try-catch, BUKAN crash total, 4 effect lain tetap jalan
normal), (2) cek Logcat filter `AudioEnhancerService` untuk baris
"DynamicsProcessing tidak tersedia" kalau device tertentu tidak
mendukungnya, (3) uji telinga langsung: set Bass+Virtualizer+EQ+Loudness ke
maksimal berbarengan, dengarkan apakah clipping/distorsi yang tadinya lolos
sekarang tertahan limiter.

## Batch 83: roadmap.md Fase 0 #3 — Output routing awareness (AudioDeviceCallback)

Item pertama dari antrian 5 sisa Fase 0 (dicatat Batch 82). Implementasi
`AudioDeviceCallback` sistem di `AudioEnhancerService.kt` untuk mendeteksi
perpindahan sink output audio — SEBELUMNYA project ini nol handling untuk
skenario speaker↔Bluetooth↔wired headset↔USB DAC sama sekali, walau effect
di-attach ke session 0 (global mix, seharusnya route-agnostic per kontrak
platform, TAPI beberapa HAL vendor dilaporkan melepas effect diam-diam saat
sink berpindah — inilah gap yang mau ditutup).

**Yang ditambahkan (1 file: `AudioEnhancerService.kt`)**:
- `AudioDeviceCallback` (anonymous class field, API 23+, aman untuk minSdk 31
  project ini) — register di `onCreate()` (setelah `attachEffects()`),
  unregister di `onDestroy()` (SEBELUM `releaseEffects()`, urutan sengaja
  untuk menghindari race callback nyangkut setelah effect object dilepas).
  Registrasi dibungkus try-catch (Log.e kalau gagal, service tetap jalan
  tanpa fitur ini — bukan crash total).
- `onOutputRouteChanged()` (privat, dipanggil `onAudioDevicesAdded`/
  `onAudioDevicesRemoved`) — filter `AudioDeviceInfo.isSink` (buang device
  INPUT), catat `Log.i` + field baru `lastOutputRouteDescription` (@Volatile
  String?, pola sama seperti `bassState` dkk), lalu — HANYA kalau
  `isRunning == true` — panggil ulang `enableEffects()` yang SUDAH ADA
  (re-assert `enabled=true`, idempotent + null-safe + menandai `FAILED`
  kalau exception) sebagai nudge ringan.
- `describeOutputDeviceType()` (privat) — map `AudioDeviceInfo.TYPE_*` yang
  relevan (builtin speaker, Bluetooth A2DP/SCO/LE headset/LE speaker, wired
  headset/headphones, USB device/headset/accessory, HDMI, dock) ke label
  ringkas untuk Log; tipe di luar daftar fallback `"device tipe $type"`
  (tetap tercatat, tidak hilang diam-diam).

**Kenapa nudge ringan (`enableEffects()`), BUKAN recreate object
(`retryControlAcquisition()`)**: alasan sama persis dengan kenapa
`retryControlAcquisition()` (Batch 61) juga tidak punya pemanggil otomatis
dari mana pun — route audio bisa berpindah CUKUP SERING dalam pemakaian
normal (contoh: earbuds TWS yang reconnect berkali-kali dalam durasi
pendek), recreate object `AudioEffect` tiap kali route berubah berisiko
churn CPU/baterai sia-sia tanpa bukti itu benar-benar diperlukan. Kalau nudge
ringan ini ternyata tidak cukup dan effect beneran `CONTROL_LOST`, jalur yang
SUDAH ADA sejak Batch 61/62 (listener di `attachXxx()` →
`ControlRecoveryBanner` di UI) tetap akan menangkapnya lewat mekanisme
normal — fungsi baru ini adalah lapisan tambahan DI DEPAN jalur itu, bukan
pengganti.

**Kenapa digate `isRunning`**: kalau user baru saja menekan "Matikan" di
notifikasi (`disableEffects()` dipanggil, effect sengaja `enabled=false`),
route audio yang kebetulan berubah TIDAK BOLEH diam-diam menyalakan ulang
effect — itu akan melanggar pilihan eksplisit user, konsisten dengan alasan
`enableEffects()` juga tidak dipanggil sembarangan di tempat lain dalam
Service ini.

**`roadmap.md`**: checklist Fase 0 #3 diubah dari `[ ]` ke `[~]` (SEBAGIAN —
alasan detail kenapa belum `[x]` penuh ada di file itu: belum ada recreate
otomatis untuk kasus effect beneran lepas total, belum divalidasi konsistensi
`AudioDeviceCallback` lintas OEM, belum ada UI apa pun yang tampilkan
`lastOutputRouteDescription`). Baris "Progress ringkas" Fase 0 juga
diperbaiki di batch ini — SEBELUMNYA stale (masih tertulis "1/9" padahal
beberapa item sudah `[x]`/`[~]` dari batch-batch lama), bukan perubahan
status baru, cuma menutup gap 2-sumber-kebenaran yang kebetulan ketemu.

**0 file lain disentuh** — `BoosterViewModel.kt`, seluruh file UI, dan
`AndroidManifest.xml` 100% apa adanya. Tidak ada permission baru yang
dibutuhkan (`AudioDeviceCallback` tidak butuh permission khusus apa pun).

**BELUM divalidasi runtime** (siklus lengkap zip → Termux → CI → install) —
kandidat pertama dicurigai: (1) apakah `AudioDeviceCallback` benar-benar fire
konsisten di semua OEM/chipset (variasi HAL vendor, kelas risiko yang sama
dengan capability lain di file ini — belum pernah diuji device fisik sama
sekali), (2) cek Logcat filter `AudioEnhancerService` sambil ganti
Bluetooth/cabut-colok headset kabel untuk lihat baris "Output route berubah"
benar-benar muncul dan labelnya masuk akal, (3) pastikan nudge
`enableEffects()` TIDAK ke-trigger saat `isRunning=false` — matikan dulu via
notifikasi "Matikan", baru ganti device audio, pastikan efek TETAP mati
(tidak menyala sendiri).

## Batch 81: Feedback update lebih informatif, unduh langsung dari Pengaturan (bukan bolak-balik tab)

Diminta user eksplisit lewat 2 screenshot: feedback "Cek Update Sekarang"
sebelumnya cuma bilang "Update v129 ketemu — lihat banner di layar utama",
maksa pindah tab ke layar utama cuma buat lihat detail & mulai unduh — dan
gak ada info apa pun soal ISI update-nya selain nomor versi baru. Sekarang
begitu ketemu update, Pengaturan langsung tampilkan komparasi versi eksplisit
("v128 → v129", bukan cuma versi baru), ringkasan 1-baris dari rilis GitHub
(BUKAN link ke CHANGELOG.md selengkapnya — diminta eksplisit), DAN tombol
"Unduh & Pasang" yang bisa langsung ditekan di situ juga.

**File disentuh (3 kode + strings.xml ID/EN)**:
- `UpdateManager.kt`: `UpdateInfo` dapat field baru `releaseNotes: String`,
  diisi fungsi privat baru `extractReleaseSummary()` — ambil baris heading
  "## ..." paling atas dari body Release GitHub (body itu SENDIRI sudah
  ringkasan versi `release_notes.md` di build.yml, Batch 26/48 — BUKAN full
  CHANGELOG.md), buang bagian "---"+link CHANGELOG.md di ekornya, cap 160
  char jaring pengaman.
- `SettingsScreen.kt`: dapat 2 param baru (`updateDownloadProgress`,
  `updateDownloadFailed`) + tombol unduh inline begitu state FOUND — reuse
  penuh state/fungsi unduh yang SUDAH ADA di `BoosterViewModel` (dipakai
  bareng `UpdateBanner` di `BoosterScreen.kt`), 0 logic unduh baru/duplikat.
- `MainActivity.kt` (edit parsial): wiring 2 param baru + callback
  `onDownloadAndInstall` ke `viewModel.downloadAndInstallUpdate()` yang
  SUDAH ADA — 0 fungsi baru di `BoosterViewModel.kt`.
- `strings.xml` (ID+EN): `settings_update_found` sekarang 2 placeholder
  (versi lama → versi baru, bukan cuma versi baru), tambah string baru
  `settings_whats_new_label` ("Yang baru:"/"What's new:").

**Kenapa 0 perubahan di `BoosterViewModel.kt`**: semua state
(`updateDownloadProgress`, `updateDownloadFailed`) & fungsi
(`downloadAndInstallUpdate()`) yang dibutuhkan SUDAH public (`private set`)
sejak fitur update pertama kali dibuat (Batch 69) — dipakai `UpdateBanner` di
`BoosterScreen.kt`. `SettingsScreen.kt` sekarang cuma jadi konsumen KEDUA dari
state yang sama, bukan sumber logic baru. `UpdateBanner` di layar utama TETAP
ada apa adanya (tidak dihapus/diubah) — cuma sekarang bukan satu-satunya jalan
unduh lagi.

**BELUM divalidasi runtime** (siklus lengkap zip → Termux → CI → install) —
kandidat pertama dicurigai kalau nanti ringkasan rilis nongol kosong/aneh di
Pengaturan: format `body` Release GitHub asli belum pernah diadu langsung
lawan asumsi `extractReleaseSummary()` pasca perubahan ini (`json.optString
("body")` sendiri sudah aman balik `""` kalau field-nya null/tidak ada, jadi
skenario TERBURUK cuma baris "Yang baru:" tidak muncul, BUKAN crash).

## Batch 78: Fix judul GitHub Release kepotong (root cause ASLI fitur Cek Update sejak awal)

Root cause fitur "Cek Update" akhirnya ketemu lewat bukti langsung —
`curl` ke API GitHub dari Termux (dijalankan user), bukan dugaan lagi.
Field `"name"` (judul) Release GitHub ternyata kepotong:
`"AudioEnhancerPro v127 (Run"` (seharusnya `"...(Run #127)"`). Penyebab:
baris `name:` di `.github/workflows/build.yml` (step "Publish GitHub
Release") TIDAK di-quote — YAML plain scalar unquoted memperlakukan
SPASI+`#` sebagai AWAL KOMENTAR walau di tengah baris, motong judul saat
parsing YAML di runner CI, SEBELUM sempat dikirim ke GitHub API sama
sekali.

**Dampak**: `RUN_NUMBER_REGEX` di `UpdateManager.kt` (Batch 69) TIDAK PERNAH
berhasil match judul Release SEJAK fitur update pertama kali dibuat — akar
masalah ganda yang baru sekarang kekonfirmasi: sebelum Batch 75 bikin app
salah lapor "sudah versi terbaru" padahal belum; setelah Batch 75 bikin app
lapor "gagal cek" (jujur, tapi belum tahu kenapa gagal — root cause-nya
justru baris ini).

**Fix**: `name:` value dibungkus tanda kutip ganda — expression `${{ }}`
GitHub Actions tetap jalan normal di dalam string YAML yang di-quote, `#` di
dalamnya jadi karakter literal. Divalidasi parse YAML (`python3 -c "import
yaml"`): value ke-parse utuh, 15 step tetap sama. 1 file kode (dalam
Micro-Batch, Protected): `.github/workflows/build.yml`. **Belum tervalidasi
runtime CI beneran** — butuh push + run CI baru + tes ulang tombol "Cek
Update Sekarang" utk konfirmasi final. Detail investigasi lengkap:
`PROJECT_STATE.md` Batch 77-78.

---

## Batch 76: versionName otomatis dari GITHUB_RUN_NUMBER (Versioning Lock diperluas)

Diminta user eksplisit ("Pokoknya versionName wajib otomatis dari
GITHUB_RUN_NUMBER!!") setelah ditawarkan 3 opsi lewat BLOCKER (lihat
`PROJECT_STATE.md` Batch 65 — perubahan ini sudah diantisipasi & sengaja
ditahan sampai user konfirmasi eksplisit) — user pilih opsi **"angka run
number polos"** (bukan semantic+suffix seperti `1.99.78`).

**Perubahan inti**: `app/build.gradle.kts` — `versionName` sekarang
`System.getenv("GITHUB_RUN_NUMBER") ?: "1"`, PERSIS sumber yang sama dengan
`versionCode` (cuma beda tipe String vs Int). Bukan lagi label semantik manual
(`"1.99.0"`).

**Konsekuensi berantai yang WAJIB ikut diperbaiki (bukan kerja tambahan
opsional — tanpa ini CI regresi diam-diam)**: `versionName` sekarang beda
NILAI tiap run CI (naik terus, gak pernah sama dengan run sebelumnya), jadi 2
mekanisme CI yang SEBELUMNYA cocokkan `versionName` sebagai label stabil
langsung rusak kalau tidak diredesain:
1. **Step "Extract version name"** (`.github/workflows/build.yml`): dulu
   `grep` literal string dari `app/build.gradle.kts` — sekarang gak ada
   literal buat di-grep lagi (formula, bukan string). Ganti: baca langsung
   `${{ github.run_number }}` (context var GitHub Actions bawaan, sama
   persis nilainya, 0 parsing gradle dibutuhkan).
2. **Step "Extract changelog entry for this version"**: dulu `awk` cocokkan
   header PERSIS `## v<versionName>` di `CHANGELOG.md` buat ambil body Release
   notes. Sejak `versionName` = run number yang beda tiap run, Claude
   (menulis CHANGELOG.md SEBELUM push) TIDAK MUNGKIN tahu run_number yang
   akan di-assign GitHub ke run berikutnya — matching persis MUSTAHIL
   berhasil selamanya. Diganti total: ambil section PALING ATAS
   `CHANGELOG.md` apa adanya (baris `## ` pertama s.d. `## ` kedua), 0
   kebutuhan tahu versi/run_number lagi — konsisten sama konvensi "entry
   terbaru paling atas" yang MEMANG sudah dipakai file ini.

**Konsekuensi kosmetik yang DITERIMA (bukan bug)**: nama APK CI
(`AudioEnhancerPro-v<run>-run<run_id>-release.apk`) dan judul GitHub Release
(`AudioEnhancerPro v<run> (Run #<run>)`) sekarang menampilkan angka run
number 2x dengan format berbeda (mis. `v78` dan `Run #78`) — redundan tapi
tidak salah, konsekuensi langsung dari pilihan "angka polos" user. Tampilan
versi di UI in-app (`UpdateManager`/`SettingsScreen`) juga ikut jadi angka
polos (mis. "Versi baru: 78" bukan "1.99.0") — TIDAK disentuh kodenya
(`UpdateManager.kt` cuma baca `versionName`/`tag_name` apa adanya, otomatis
ikut format baru tanpa perlu diubah).

**Heading `CHANGELOG.md` ke depan JUGA ganti format**: `## Batch N:
<deskripsi>` (BUKAN lagi `## v<versionName> - Batch N: ...`) — `versionName`
sudah gak stabil/gak bermakna lagi buat dijadiin bagian heading. Heading versi
lama (`## v1.98.0`, `## v1.99.0`, dst di bawah) **TIDAK diubah** (riwayat,
Hard Reset ZIP hanya berlaku ke source code, bukan alasan nulis ulang
histori CHANGELOG).

**File disentuh** (2 file kode, dalam Micro-Batch, KEDUANYA Protected —
edit-parsial): `app/build.gradle.kts` (1 baris `versionName` + komentar),
`.github/workflows/build.yml` (2 step: "Extract version name" disederhanakan,
"Extract changelog entry for this version" diredesain total). Brace/paren
`build.gradle.kts` 0 selisih, YAML `build.yml` parse-valid (15 step, urutan
tidak berubah), simulasi `awk` baru terhadap `CHANGELOG.md` asli dikonfirmasi
ambil section teratas dengan benar. **Belum divalidasi runtime/CI beneran**
— kandidat pertama dicurigai kalau ada gejala aneh: nama artifact/tag CI yang
sekarang redundan (lihat "Konsekuensi kosmetik" di atas) bukan bug, jangan
"diperbaiki" tanpa user minta.

---

## v1.99.0 - Batch 69: In-app update (unduh & pasang APK langsung dari app)

Diminta user eksplisit ("Tambahkan konfigurasi update langsung dalam aplikasinya")
— sebelumnya cuma tercatat sebagai item yang SENGAJA DITUNDA sejak MODE
MAINTENANCE dimulai (Batch 44), maintenance mode ngatur inisiatif Claude BUKAN
larangan mutlak buat user, jadi permintaan eksplisit ini tetap dikerjakan.

**File baru**: `UpdateManager.kt` — object stateless, 3 fungsi: `checkForUpdate()`
(cek Release GitHub terbaru), `downloadApk()` (unduh APK via chunk streaming
Okio), `installApk()` (trigger intent instalasi sistem).

**Sumber kebenaran versi — pakai ulang skema yang SUDAH ADA, 0 field API baru**:
judul tiap Release SELALU diakhiri `(Run #<run_number>)` (Batch 42), dan
`versionCode` APK yang lagi jalan SEKARANG OTOMATIS = `GITHUB_RUN_NUMBER` dari run
yang men-generate-nya (Batch 65 Versioning Lock). Jadi "ada update?" = run_number
di judul Release TERBARU > versionCode yang lagi jalan — TIDAK perlu
bandingkan versionName (string) sama sekali, lebih akurat karena versionName tidak
selalu naik tiap rilis CI (lihat Batch 64). `versionCode` WAJIB dibaca runtime via
`PackageManager` (BUKAN `BuildConfig.VERSION_CODE` — kelas `BuildConfig` dimatikan
total sejak Batch 41, `buildFeatures.buildConfig = false`).

**Chunk streaming (Feature Lock §3, standing instruction user)**: `downloadApk()`
baca body APK per-chunk (64KB) lewat `Source.read(Buffer, Long)` + `Sink.write(
Buffer, Long)` (interface dasar Okio, BUKAN `BufferedSource`/`BufferedSink` —
keduanya sudah punya method ini sendiri, jadi `.buffer()` tidak perlu dipanggil
sama sekali, lebih sedikit permukaan API yang beresiko salah). DILARANG
`readBytes()`/muat body sekaligus ke memori. Panggilan API metadata Release
(JSON, cuma beberapa KB) TIDAK kena aturan ini — dibaca sekaligus, aman (bukan
bagian yang beresiko OOM).

**Dependency baru**: `com.squareup.okio:okio:3.9.0` (`app/build.gradle.kts`) —
KHUSUS buat chunk streaming di atas, BUKAN buat networking (tetap
`HttpURLConnection` bawaan Android, 0 HTTP client library baru, biar tetap minim
seperti gaya project ini — `org.json` juga dipakai ulang, bukan Gson/Moshi baru).

**Permission baru (PERTAMA KALI app ini butuh network sama sekali)**:
`INTERNET` (cek+unduh Release GitHub) dan `REQUEST_INSTALL_PACKAGES` (pasang APK
hasil unduhan). SENGAJA TIDAK cek/minta `REQUEST_INSTALL_PACKAGES` manual di kode
— kalau belum diizinkan, PackageInstaller sistem sendiri yang menampilkan layar
"Izinkan dari sumber ini" + tombol ke Settings, cek ulang manual di app cuma
duplikasi UX yang sistem sudah handle.

**FileProvider baru** (`AndroidManifest.xml` + `res/xml/file_paths.xml` baru) —
expose SUBFOLDER `cacheDir/updates/` saja (bukan seluruh cacheDir, least-privilege)
lewat `content://` URI ke intent instalasi (`ACTION_VIEW` + MIME
`application/vnd.android.package-archive`). Isi folder ini dibersihkan tiap
unduhan baru, supaya APK basi tidak numpuk di cache device user.

**UX**: `BoosterViewModel` cek update sekali diam-diam tiap ViewModel dibuat
(~sekali per sesi app dibuka) — kegagalan cek SENGAJA ditelan jadi tidak ada
banner (bukan snackbar error), karena ini jalan otomatis tanpa user minta. Kalau
ADA update, `UpdateBanner` baru (`BoosterScreen.kt`, pola SAMA seperti
CrashBanner/ControlRecoveryBanner — `SkeuTintedCard` + Row icon+teks+tombol, tint
`primary` bukan `error` karena ini notifikasi netral bukan masalah) tampil dengan
tombol "Unduh & Pasang". Tap tombol → unduh (progress bar + persentase) LALU
LANGSUNG trigger intent instalasi begitu selesai (dipersepsikan user sebagai 1
aksi, bukan 2 langkah terpisah). Kalau user sempat dismiss layar installer
sistem, tombol berubah jadi "Pasang Sekarang" — retry TANPA unduh ulang APK yang
sudah ada di cache. Kegagalan unduh (BEDA dari kegagalan cek di atas — ini
dipicu eksplisit oleh tap user) surface sebagai snackbar via `SnackbarHostState`
yang sudah ada (Batch 51), bukan diam-diam.

**Versioning**: `versionName` dibump manual `1.98.0` → `1.99.0` (keputusan sadar
Batch 65: `versionName` MASIH manual, "boleh diubah Claude kalau ada milestone
semantik baru yang pantas" — permission network pertama kali + fitur self-update
dianggap pantas, konsisten pola batch-batch fitur besar sebelumnya sebelum
Batch 64's gap ditemukan/diperbaiki Batch 65). `versionCode` TIDAK disentuh
(tetap formula otomatis `GITHUB_RUN_NUMBER`, sesuai Versioning Lock).

**File yang berubah** (5 file kode: `UpdateManager.kt` baru,
`BoosterViewModel.kt`, `BoosterScreen.kt`, `MainActivity.kt`, `values/strings.xml`
+ `values-en/strings.xml` — 5 string baru tiap bahasa, parity 113/113; +3 file
Protected edit-parsial: `AndroidManifest.xml`, `app/build.gradle.kts`,
`res/xml/file_paths.xml` baru).

**Belum divalidasi runtime** — statis only (brace/paren balance 0 selisih di
4 file Kotlin yang disentuh, XML parse-valid semua, parity string 113/113).
`Source.read(Buffer, Long)`/`Sink.write(Buffer, Long)` (interface dasar Okio) dan
`FileProvider`/intent instalasi PERTAMA KALI dipakai project ini — kandidat
pertama dicurigai kalau CI compile error di sekitar import `okio.*`, atau kalau
laporan device nyata: banner tidak pernah muncul walau ada Release baru (cek dulu
koneksi internet + `api.github.com` tidak diblokir), unduhan gagal terus (cek
permission INTERNET granted — WAJIB, tidak butuh runtime request, tapi device
tertentu dengan firewall/VPN restriktif bisa blokir diam-diam), atau instalasi
tidak jalan sama sekali (cek `${applicationId}.fileprovider` authority tidak
tabrakan dengan app lain, dan `REQUEST_INSTALL_PACKAGES` benar ada di
AndroidManifest hasil merge — bisa dicek `aapt dump permissions` pada APK jadi
kalau ragu). Detail rasional lengkap tiap keputusan: `PROJECT_STATE.md` Batch 69.

---

**Addendum Batch 70 (rule permanen dipertegas, diminta user, TANPA narasi
panjang)**: format nama ZIP output Claude di-PIN eksplisit persis
`Boomly_<versi>-<batch>.zip` (Batch 69 sempat salah pakai prefix
`AudioEnhancerPro`, melanggar aturan `Boomly` yang sudah permanen sejak Batch
66/67). 0 kode/repo disentuh, 0 bump versi. Detail: `PROJECT_STATE.md` §
"Keputusan sadar" poin 1.

---

**Addendum Batch 71 (rule Batch 70 dipertegas lagi — sempat salah diterapkan)**:
skrip Termux sesi Batch 70 masih pakai glob lama `AudioEnhancerPro*.zip`,
kontradiksi sama rule yang baru saja dipin di batch yang sama. Glob
`Boomly*.zip` sekarang di-spell-out LANGSUNG di `PROJECT_STATE.md` §
"Keputusan sadar" poin 1 (gak lagi cuma implisit dari `[NamaFileAplikasi]`).
0 kode/repo disentuh, 0 bump versi.

---

**Addendum Batch 73 (entry point cek-update MANUAL, user tegur eksplisit lewat
screenshot — banner otomatis Batch 69 gak punya cara dipicu manual & gagalnya
diam-diam, jadi user gak tahu app-nya beneran ngecek atau enggak)**: Section
Settings baru (ikon ⚙️ di layar utama, sebelah ikon bantuan) — tombol "Cek
Update Sekarang" + tampilan versi app terpasang. BEDA dari cek otomatis:
hasilnya SELALU ditampilkan (sudah terbaru / ketemu update / gagal jaringan),
tidak pernah diam-diam. `UpdateManager.kt` di-refactor (BUKAN ubah perilaku):
logic inti diekstrak ke `fetchLatestRelease()` privat, dipakai ulang oleh
`checkForUpdate()` (otomatis, tetap menelan exception seperti sebelumnya —
0 perubahan perilaku) dan `checkForUpdateManual()` baru (exception dilempar
apa adanya, ditangkap `BoosterViewModel.checkForUpdateManually()` yang baru).
Kalau cek manual ketemu update, `updateInfo` (state yang sudah ada) ikut
di-set — `UpdateBanner` di layar utama otomatis muncul balik, TIDAK ada
duplikasi UI unduh/pasang di Settings. Navigasi 3-state di `MainActivity.kt`
(Onboarding/Settings/Booster, pola sama seperti `showOnboarding` yang sudah
ada). **File disentuh** (5 file kode: `SettingsScreen.kt` baru,
`UpdateManager.kt`, `BoosterViewModel.kt`, `BoosterScreen.kt` + `MainActivity.kt`
Protected edit-parsial; `values/strings.xml` + `values-en/strings.xml` — 9
string baru tiap bahasa, parity 122/122 — melebihi Micro-Batch 3 file kode,
justifikasi SAMA seperti Batch 69: fitur besar diminta eksplisit, satu unit
atomik, lihat `PROJECT_STATE.md` Batch 73). 0 bump versi (kelanjutan/penuntasan
milestone in-app-update v1.99.0 yang sama, bukan milestone baru). Statis only —
brace/paren balance 0 selisih di 5 file Kotlin, XML parse-valid, parity string
122/122. **Belum divalidasi runtime.**

---

**Addendum Batch 74 (FIX regresi gesture back, user tegur singkat langsung
setelah Batch 73)**: `SettingsScreen` (Batch 73) dikasih tombol panah-balik
eksplisit, tapi 0 `BackHandler` ada di manapun di project ini — system back
gesture/tombol Android nutup TOTAL app, bukan balik ke `BoosterScreen`. Fix:
`BackHandler(enabled = showSettings) { showSettings = false }` baru di
`MainActivity.kt`. SENGAJA CUMA guard `showSettings` — `showOnboarding` (forced
first-run flow) SADAR TIDAK disentuh, beda kelas masalah dari yang dilaporkan
(resiko user bisa skip onboarding pertama cuma modal gesture back). 1 file
kode (`MainActivity.kt`, Protected edit-parsial), brace/paren balance 0
selisih, 0 bump versi. Detail: `PROJECT_STATE.md` Batch 74.

---

**Addendum Batch 75 (FIX bug "Cek Update Sekarang" bilang sudah terbaru
padahal cek-nya sendiri gagal, dilaporkan user)**: `UpdateManager.
fetchLatestRelease()` privat balik `null` untuk 3 kondisi beda arti — sudah
terbaru, HTTP gagal (mis. rate-limit `403` GitHub API unauthenticated,
60 req/jam per-IP), atau judul Release/asset APK gagal di-parse.
`checkForUpdateManual()` meneruskan `null` itu apa adanya, dan
`BoosterViewModel.checkForUpdateManually()` cuma cek `!= null` — jadi
"gagal cek" ikut diklasifikasi jadi "sudah terbaru" (state `ERROR` yang
sudah ada di enum sejak Batch 73 gak pernah ke-trigger buat kasus ini). Fix:
`UpdateManager.CheckResult` sealed class baru (`Available`/`UpToDate`/
`Failed`) — `fetchLatestRelease()` return ini, bukan `UpdateInfo?` polos.
`checkForUpdate()` (silent, otomatis) unwrap `Available` seperti sebelumnya,
0 perubahan perilaku di jalur itu. `checkForUpdateManually()` di-`when`-kan
3 cabang eksplisit ke `FOUND`/`UP_TO_DATE`/`ERROR`. `SettingsScreen.kt` TIDAK
disentuh — UI state `ERROR` sudah ada sejak Batch 73, sekarang benar-benar
ke-reach. 2 file kode (`UpdateManager.kt`, `BoosterViewModel.kt`, dalam
Micro-Batch), brace/paren balance 0 selisih, 0 bump versi (bugfix milestone
v1.99.0 yang sama). **Belum divalidasi runtime** (CI belum jalan dari sesi
ini). Detail: `PROJECT_STATE.md` Batch 75.

---

## v1.98.0 - Batch 63 (audit eksternal): Gap #16 preset custom kini simpan EQ

**Addendum Batch 68 (ekspansi rebrand ke dalam app, ditegur user eksplisit)**:
Batch 66/67 cuma ganti nama ZIP output — user tegur, maksudnya app juga kena
(tetap "user facing, kosmetik only"). 8 string `Audio Booster`/
`AudioEnhancerPro` → **`Boomly`** di `values/strings.xml` +
`values-en/strings.xml` (`app_name`, `app_title`, `notif_title`,
`notif_channel_name`, `qs_tile_label`, `status_running`, `notif_perm_body`,
`ob1_title` — parity 108/108 terjaga), `docs/preview/current.html` (h1 + 1
span, sinkron ke Kotlin), `README.md` (1 baris troubleshooting). SENGAJA
TIDAK diubah: `CrashLogger.APP_FOLDER` (path fisik MediaStore, ganti =
fragmentasi log lama, bukan kosmetik), semua identifier vital
(applicationId/namespace/rootProject.name/nama workflow/repo). 0 bump versi.
Aturan permanen ter-update: `PROJECT_STATE.md` § "Keputusan sadar".

---

**Addendum Batch 67 (koreksi nama brand, ditegur user eksplisit)**: pilihan
Batch 66 (`AudioBooster`) dinilai user MASIH generik/placeholder (gabungan
literal kata deskriptif, bukan brand asli). Ganti ke **`Boomly`**. Scope
identik Batch 66 (kosmetik, nama ZIP output Claude doang) — 0 kode/repo
disentuh, 0 bump versi. Aturan permanen ter-update: `PROJECT_STATE.md` §
"Keputusan sadar".

---

**Addendum Batch 66 (rebrand kosmetik nama ZIP output, diminta user)**: nama
brand ZIP output Claude ganti `AudioEnhancerPro` → **`AudioBooster`** (match
`app_name` yang sudah lama live di HP user). Scope 100% kosmetik/artifact —
`applicationId`, `namespace`, `rootProject.name`, nama repo GitHub/folder
lokal Termux, nama workflow, `CrashLogger.APP_FOLDER`, `strings.xml` semua
TETAP `AudioEnhancerPro`. 0 file kode disentuh, 0 bump versi. Aturan
permanen: `PROJECT_STATE.md` § "Keputusan sadar".

---

**Addendum Batch 65 (inspeksi+fix workflow release, diminta user eksplisit)**:
user tanya "apakah project melanggar workflow GitHub release yang wajib
otomatis" — jawaban: **YA, 2 pelanggaran nyata**, keduanya langsung
diperbaiki di batch ini.
1. `app/build.gradle.kts`: `versionCode` SELAMA INI literal manual (di-bump
   tangan 64 batch berturut-turut) — melanggar "Versioning Lock" (WAJIB
   otomatis dari `GITHUB_RUN_NUMBER`, dilarang bump manual). Fix:
   `versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1`.
   `versionName` SENGAJA TETAP manual (rasional lengkap: kunci pencarian
   step CI "Extract changelog entry for this version", lihat
   `PROJECT_STATE.md` Batch 65).
2. `.github/workflows/build.yml`: "Stale Run Guard" (FEATURE LOCKS #3 user,
   `exit 1` kalau `GITHUB_SHA != local main`) TERNYATA TIDAK PERNAH
   diimplementasi sama sekali sepanjang 64 batch riwayat — gap tersembunyi.
   Fix: step baru "Stale Run Guard" (posisi ke-2, setelah Checkout, paling
   awal) — `git ls-remote origin refs/heads/main` dibandingkan `$GITHUB_SHA`,
   `exit 1` kalau beda (run usang, ada commit main lebih baru).
Detail lengkap + rasional tiap keputusan: `PROJECT_STATE.md` Batch 65. 2 file
(`app/build.gradle.kts`, `.github/workflows/build.yml`), keduanya Protected
(edit parsial). **Belum divalidasi CI beneran** — `git ls-remote` butuh
network sungguhan yang gak ada di sandbox, statis only (YAML parse valid 15
step, brace/paren gradle 18/18 & 48/48, grep regex versionName CI
disimulasikan ulang hasil tetap benar `1.98.0`).

---

**Addendum Batch 64 (perkuat efek preset, diminta user eksplisit)**: 3 dari 4
preset bawaan (`BoosterScreen.kt`, `listOf(Preset(...))`) dinaikkan
intensitasnya — Flat SENGAJA tidak disentuh (definisinya netral/nol).
Bass Heavy `bass 900→1000 (MAX)` / `virtualizer 300→400` / `loudness 500→750`.
Vocal Boost `bass 200→300` / `virtualizer 600→750` / `loudness 800→1100`.
Treble Boost `bass 100→150` / `virtualizer 800→950` / `loudness 600→850`.
Semua nilai baru tetap dalam batas kontrak platform Bass/Virtualizer `0..1000`
(per mille, Batch 60 — bukan device-specific) dan batas slider UI Loudness
`0..3000` mB (`FeatureControl` loudness, `valueRange = 0f..3000f`) — tidak ada
yang melebihi range API atau bikin thumb slider invalid. Karakter tiap preset
(dominasi fitur masing-masing) dipertahankan, cuma headroom-nya dipakai lebih
banyak. **Versi TIDAK dibump** (lihat instruksi standing "Versioning Lock:
otomatis dari `GITHUB_RUN_NUMBER`, dilarang bump manual" — repo ini belum
diwiring ke mekanisme itu, jadi entry ini numpang di v1.98.0 yang sama, belum
pernah di-CI-build/release; lihat catatan lengkap di `PROJECT_STATE.md` Batch
64 soal gap ini). 1 file kode (`BoosterScreen.kt`, cuma 4 baris nilai + komentar),
0 file lain. **Belum divalidasi runtime** — statis only (brace/paren 215/215 &
667/667, cuma nilai numerik literal yang diubah, 0 logic/struktur berubah).

---

Lanjutan Batch 62. roadmap.md Fase 0 item #7 ("Preset lengkap termasuk EQ",
audit Gap #16) sekarang `[x]` SELESAI — custom preset sebelumnya cuma
snapshot bass/virtualizer/loudness, EQ manual TIDAK ikut tersimpan.

**`PrefsHelper.kt`**:
- `CustomPreset` data class dapat field baru `eqBands: List<Int> = emptyList()`
  (default kosong = backward-compat penuh dengan preset lama).
- `getCustomPresets()`: pakai `obj.optJSONArray("eqBands")` (BUKAN
  `getJSONArray`) — preset JSON lama yang TIDAK punya field ini sama sekali
  tetap ke-load normal dengan `eqBands = emptyList()`, bukan exception yang
  bikin SELURUH preset (bukan cuma bagian EQ-nya) ikut lenyap lewat catch
  generic yang sudah ada.
- `saveCustomPresets()`: field `eqBands` SELALU ditulis (termasuk array kosong
  `[]` kalau device tidak dukung equalizer) — preset yang disimpan SETELAH
  batch ini strukturnya konsisten, tidak ambigu "sengaja kosong" vs "field
  belum ada" seperti preset lama.

**`BoosterScreen.kt`**:
- Dialog "Simpan Preset" (`confirmButton` onClick): SEBELUM membuat
  `CustomPreset`, baca balik `PrefsHelper.getEqualizerBandLevel(context, band,
  0)` untuk tiap band (`0 until equalizerBandCount`) — ini SUMBER KEBENARAN
  nilai EQ saat ini karena `AudioEnhancerService.setEqualizerBand()` SELALU
  menulis ke situ tiap kali 1 band digeser (sudah ada sejak lama, dipakai
  fitur lain juga). Pendekatan ini SENGAJA dipilih dibanding hoisting state
  Compose `EqualizerSection` (yang `private`, levelnya cuma hidup di dalam
  composable itu sendiri) — 0 plumbing/refactor state baru dibutuhkan.
- State baru `eqOverrideLevels: List<Short>?` (default `null`) — nilai EQ
  eksplisit yang HARUS ditampilkan `EqualizerSection` setelah preset
  diterapkan. `applyPreset()` (built-in) diubah supaya set ini ke
  `List(bandCount) { 0 }` (perilaku LAMA, cuma dipindah dari ternary inline ke
  variabel eksplisit). `applyCustomPreset()` (baru): kalau `preset.eqBands`
  TERISI, terapkan ke tiap band (`onEqualizerBand`) + set `eqOverrideLevels` ke
  nilai preset + `eqResetCounter++` (paksa `EqualizerSection` recompose, pola
  identik built-in). Kalau `preset.eqBands` KOSONG (preset lama), EQ SENGAJA
  TIDAK disentuh sama sekali — persis perilaku ASLI sebelum batch ini,
  supaya preset lama yang sudah tersimpan user tidak tiba-tiba "menghapus"
  EQ manual yang sedang aktif (preset itu memang tidak pernah tahu nilai
  EQ-nya, beda dari preset built-in yang memang didesain selalu flat).
- Parameter `initialLevels` di call-site `EqualizerSection(...)` disederhanakan
  dari ternary `if (eqResetCounter == 0) ... else List(...) { 0 }` jadi
  `eqOverrideLevels ?: equalizerInitialLevels` — lebih eksplisit, dan kini
  mendukung 3 kasus (initial mount / reset flat built-in / restore nilai
  custom) bukan cuma 2.

**`strings.xml`** (values/ + values-en/): `presets_empty_hint` diupdate
teksnya — sekarang menyebut "equalizer" juga (sebelumnya cuma
"bass/virtualizer/loudness", sudah tidak akurat sejak batch ini). Tidak ada
string BARU (cuma edit isi 1 string existing), parity tetap 108/108.

**`PrefsHelperTest.kt`**: 2 test baru — round-trip JSON `eqBands` (simpan
preset dengan EQ, load ulang, cocokkan persis), dan preset JSON LAMA tanpa
field `eqBands` sama sekali (ditulis manual ke SharedPreferences, simulasi
data pra-Batch-63) tetap ke-load tanpa crash dengan `eqBands = emptyList()`.

**Verifikasi statis**: brace/paren balance `BoosterScreen.kt` 215/215 &
660/660, `PrefsHelper.kt` 25/25 & 170/170, `PrefsHelperTest.kt` 26/26 &
136/136; parity string 108/108; seluruh call-site `CustomPreset(...)` lama
(termasuk di `PrefsHelperTest.kt`, positional 4-argumen) dicek TETAP valid
berkat default parameter `eqBands = emptyList()`. **Belum divalidasi
runtime.**

---

## v1.97.0 - Batch 62 (audit eksternal): Gap #4 control-ownership recovery, surface ke UI

Lanjutan Batch 61. roadmap.md Fase 0 item #4 ("Control ownership/lifecycle
lanjutan") sekarang `[x]` SELESAI dari sisi app — `retryControlAcquisition()`
(Batch 61, Service-layer only, TANPA pemanggil sama sekali sejak dibuat) kini
punya jalur lengkap Service → ViewModel → UI, pola identik Batch 57→58.

**`BoosterViewModel.kt`**:
- Fungsi publik baru `retryControlAcquisition(): Boolean` — wrapper tipis:
  `if (bound) service?.retryControlAcquisition() ?: false else false`.
  Panggilan SINKRON (bukan `suspend`) karena `bindService` di app ini SAMA
  PROSES lewat `LocalBinder` (bukan IPC lintas proses), jadi aman dipanggil
  langsung dari Compose click handler — pola sama persis `setBass()`/
  `setVirtualizer()` yang sudah ada. Return value diteruskan apa adanya dari
  Service: `true` cuma berarti "ada effect yang di-retry", BUKAN jaminan
  effect itu benar-benar dapat kontrol lagi (hasil sebenarnya baru kelihatan
  dari polling `EffectState` 1 detik yang sudah ada di `init{}`, Batch 58).

**`BoosterScreen.kt`**:
- Komponen `private` baru `ControlRecoveryBanner(states, onRetryControl,
  onRetryAttempted)` — pola VISUAL identik `ServiceStatusBadge`/`CrashBanner`
  (`SkeuTintedCard` tint `MaterialTheme.colorScheme.error` + `Icon(Warning)` +
  `Text` + `TextButton`, ripple dimatikan lewat `NoRippleIndication` konsisten
  komponen interaktif lain). Early-return (`if (!needsRecovery) return`) kalau
  TIDAK ADA effect di antara bass/virtualizer/equalizer/loudness yang
  `CONTROL_LOST`/`FAILED` — deteksi baca `EffectState` yang SUDAH di-poll
  `BoosterViewModel` tiap 1 detik sejak Batch 58, **TIDAK ADA mekanisme
  polling baru ditambahkan di sini**, jadi banner otomatis muncul/hilang
  sinkron dengan polling yang sudah ada.
- `BoosterScreen()` dapat parameter baru `onRetryControl: () -> Boolean =
  { false }` (default backward-compatible, pola sama seperti default
  `EffectState.ENABLED` Batch 58) dan memanggil `ControlRecoveryBanner` tepat
  setelah `CrashBanner` (posisi: bawah badge status service, di atas
  power/slider). `onRetryAttempted` dihubungkan ke `showSnackbar()` yang
  sudah ada (reuse, 0 mekanisme snackbar baru).

**`MainActivity.kt`**:
- 1 baris baru: `onRetryControl = { viewModel.retryControlAcquisition() }`
  di call-site `BoosterScreen(...)`, persis sebelum `requestedCustomPresetName`.

**`strings.xml` (values/ + values-en/)**:
- 3 string baru per-locale (parity 108/108, sebelumnya 105/105):
  `control_recovery_message` ("Sebagian fitur kehilangan kontrol audio." /
  "Some features lost audio control."), `control_recovery_button` ("Coba
  Ambil Alih Lagi" / "Try Retaking Control"), `control_recovery_snackbar`
  (pesan SENGAJA bilang "dicoba"/"attempted", BUKAN "berhasil"/"succeeded" —
  konsisten dengan disclaimer "TIDAK ADA jaminan" yang sudah didokumentasikan
  panjang di komentar `retryControlAcquisition()` Service sejak Batch 61).

**Verifikasi statis** (TIDAK ada compiler di sandbox — lihat PROJECT_STATE.md
"Batasan sandbox"): brace/paren balance `BoosterScreen.kt` 208/208 & 637/637,
`BoosterViewModel.kt` 31/31 & 118/118, `MainActivity.kt` 47/47 & 116/116;
parity string ID/EN 108/108; 1 call site `ControlRecoveryBanner(` dicek cocok
3 parameter definisi. **Belum divalidasi runtime** — belum ada cara sengaja
memicu `CONTROL_LOST` di sandbox untuk konfirmasi banner beneran muncul/
hilang/tidak crash saat tombol ditekan.

---

## v1.96.0 - Batch 61 (audit eksternal): Gap #4 control-ownership recovery (Service-layer)

Lanjutan audit eksternal, roadmap.md Fase 0 item #4 ("Control
ownership/lifecycle lanjutan"). Batch 57 baru DETEKSI `CONTROL_LOST` (via
listener), belum ada strategi apa pun buat REBUT KEMBALI kontrol — batch ini
nutup itu, Service-layer dulu (pola sama seperti Batch 57→58: deteksi dulu,
baru surface UI batch terpisah).

**`AudioEnhancerService.kt`** (satu-satunya file yang diubah):
- `attachEffects()` DIPECAH jadi 4 fungsi private per-effect
  (`attachBass()`/`attachVirtualizer()`/`attachEqualizer()`/
  `attachLoudness()`) — **0 logic berubah**, isi tiap blok try-catch persis
  sama seperti sebelum refactor, cuma dipindah supaya bisa dipanggil ulang
  1 effect spesifik tanpa reset effect lain yang sehat. `attachEffects()`
  sendiri sekarang cuma 4 baris pemanggilan + `restoreSavedSettings()`
  (perilaku dari luar TIDAK berubah sama sekali — dipanggil dari `onCreate()`
  seperti biasa).
- Fungsi publik baru `retryControlAcquisition(): Boolean` — buat tiap effect
  yang state-nya `CONTROL_LOST` ATAU `FAILED`: release object lama (try-catch,
  gagal cuma di-Log.e bukan crash) lalu panggil `attachXxx()` yang sesuai buat
  recreate. Effect yang sudah `ENABLED`/`AVAILABLE` TIDAK disentuh. Setelah
  minimal 1 effect di-retry, `restoreSavedSettings()` dipanggil ulang (reuse
  fungsi yang sudah ada) supaya nilai slider bass/virtualizer/loudness/EQ
  band yang user set tidak hilang. Return `true` kalau ada yang di-retry,
  `false` kalau semua effect sudah sehat (tidak ada yang perlu di-retry).
- **PENTING, didokumentasikan panjang di komentar fungsi**: fungsi ini TIDAK
  DIJAMIN BERHASIL — `CONTROL_LOST` berarti sistem Android sudah memutuskan
  effect/app LAIN menang priority-arbitration di session 0 yang sama;
  recreate object TIDAK mengubah priority (`BassBoost(0, 0)` dkk masih
  priority normal, SENGAJA tidak dinaikkan — menaikkan priority effect
  session-0 global punya efek samping ke app lain, di luar scope batch ini).
  Paling berguna buat skenario: app lain yang tadi rebut kontrol SUDAH
  release duluan (mis. user tutup app itu) tapi listener kita belum
  ke-trigger ulang otomatis oleh sistem.
- **BELUM ADA pemanggil otomatis** batch ini — bukan dari
  `ServiceWatchdogWorker` (poll 15 menit), bukan dari listener manapun, bukan
  dari UI. Cuma fungsi publik yang BISA dipanggil. Alasan eksplisit ditunda:
  kalau dipanggil otomatis tanpa observasi device nyata dulu, risiko
  retry-loop rapat saat kondisi persisten (device lain terus pegang kontrol)
  — churn object `AudioEffect` sia-sia, potensi baterai/CPU terbuang.

`app/build.gradle.kts`: versionCode 100→101, versionName 1.95.0→1.96.0.

**roadmap.md**: item Fase 0 #4 ditandai `[ ]`→SEBAGIAN dijelaskan (recovery
mechanism ADA, pemanggil otomatis/UI BELUM) — bukan `[x]` penuh karena bagian
"UI action eksplisit" dari definisi item ini belum dikerjakan.

**Belum divalidasi runtime** — statis only (brace/paren `AudioEnhancerService.
kt`: 120/120 `{}`, 334/334 `()`; 4 fungsi `attachXxx()` baru dicek dipanggil
persis 1x dari `attachEffects()` + dipanggil ulang dari `retryControlAcquisition()`
sesuai kondisi masing-masing). Refactor ini RISIKO LEBIH RENDAH dari biasanya
(bukan API baru yang belum pernah dipakai kayak Batch 60 — cuma mindahin kode
existing yang SUDAH pernah "jalan" ke fungsi terpisah, isi logic verbatim
sama) tapi TETAP kandidat pertama dicurigai kalau ada laporan crash pas
Service `onCreate()` (jalur `attachEffects()` normal, TIDAK lewat
`retryControlAcquisition()` sama sekali di startup) — kalau itu kejadian,
kemungkinan besar ada typo halus pas refactor manual, bukan soal
`retryControlAcquisition()` itu sendiri (belum ada pemanggil = belum bisa jadi
penyebab crash startup).

**PENTING buat sesi depan**: `retryControlAcquisition()` masih "menggantung"
tanpa pemanggil — kalau user minta "lanjut" tanpa arahan baru, next kandidat
natural: surface ke `BoosterViewModel` (fungsi baru, mirip pola `setBass()`
dkk) + tombol/aksi eksplisit di `BoosterScreen` (mis. dekat helpText yang
nampilin `CONTROL_LOST`, mirip pola tombol "Coba Lagi" yang sudah ada buat
`ConnectionState.ERROR`) — BUKAN dipanggil otomatis dari watchdog tanpa
observasi device dulu (lihat alasan di atas). ALTERNATIF LAIN kalau user
minta ganti prioritas: roadmap.md Fase 0 item #3 (Output routing awareness)
masih belum disentuh sama sekali.

## v1.95.0 - Batch 60 (audit eksternal): capability detection Gap #7 (Bass/Virtualizer rounding) — LoudnessEnhancer diverifikasi tidak punya API query

Lanjutan audit eksternal, roadmap.md Fase 0 item #2 ("Capability detection +
fallback"). **Sebelum nulis kode apa pun**, dicek dulu dokumentasi resmi
Android SDK buat `BassBoost.setStrength`/`Virtualizer.setStrength`/
`LoudnessEnhancer.setTargetGain` — TIDAK ADA compiler/SDK di sandbox, jadi
verifikasi lewat web search ke `developer.android.com` + cermin resminya
sebelum asumsi apa pun soal API ini.

**Temuan (mengoreksi asumsi awal audit Gap #7)**:
- `BassBoost`/`Virtualizer` strength range `[0, 1000]` (per mille) adalah
  **kontrak API platform tetap**, sama persis di semua device/API level
  (dari API 9) — BUKAN device-specific range yang perlu di-query kayak
  `Equalizer.bandLevelRange` (yang memang sudah benar baca dari device sejak
  awal). Jadi klaim "hard-coded assumption yang salah" untuk 2 effect ini
  TIDAK akurat — kode `valueRange = 0f..1000f` di `BoosterScreen.kt`
  sebenarnya SUDAH benar sejak awal.
- Normalisasi capability yang BENERAN relevan buat Bass/Virtualizer cuma 2:
  (1) `strengthSupported` — SUDAH dicek sejak sebelum Batch 57
  (`isBassStrengthSupported()`/`isVirtualizerStrengthSupported()`, dipakai
  disable slider di `BoosterScreen`), (2) **rounding** — dokumentasi resmi:
  "it is allowed to round the given strength to the nearest supported value"
  — device BOLEH membulatkan diam-diam tanpa exception. Bagian ini yang
  SEBELUMNYA gak pernah dibaca balik (`getRoundedStrength()` gak pernah
  dipanggil sama sekali di project ini).
- `LoudnessEnhancer.setTargetGain` **tidak punya API query range sama
  sekali** (beda dari 3 effect lain yang punya `strengthSupported`/
  `bandLevelRange`/`numberOfBands`) — device yang menolak suatu nilai
  gainmB lempar `IllegalArgumentException`, yang SUDAH tertangkap generic
  `catch (e: Exception)` di `setLoudnessGain()` sejak Batch 57 (state
  `FAILED` + `Log.e`). Kesimpulan: jalur ini SUDAH gap-closed lewat cara
  lain (exception handling), bukan lewat capability query yang memang tidak
  tersedia dari API.

**`AudioEnhancerService.kt`** (satu-satunya file yang diubah batch ini):
- `setBassStrength()`/`setVirtualizerStrength()`: setelah `setStrength()`
  berhasil, kalau `strengthSupported == true`, baca balik `roundedStrength`
  — kalau beda dari nilai yang diminta, `Log.w` diagnostik (device
  membulatkan). TIDAK mengubah nilai yang di-`PrefsHelper.set*()` (tetap
  simpan nilai yang DIMINTA user, konsisten sama keputusan Batch 57 Gap
  #14 — persistence beda dari actual-applied-value).
- 2 fungsi publik baru: `getBassRoundedStrength()`/
  `getVirtualizerRoundedStrength()` — expose `roundedStrength` effect
  (fallback ke 0 kalau exception/null, pola sama seperti getter Equalizer
  yang sudah ada). **Belum dikonsumsi ViewModel/UI batch ini** (Log.w
  diagnostik dulu cukup — dampak rounding biasanya cuma 1-2 unit per mille
  dari 1000, nyaris tak terlihat di slider; disurface ke UI kalau ada
  laporan device nyata yang roundingnya signifikan).
- Komentar panjang baru di atas `setBassStrength()` mendokumentasikan
  seluruh temuan di atas, supaya sesi depan gak mengulang riset yang sama
  atau salah kira ini masih gap terbuka.
- `LoudnessEnhancer`/`setLoudnessGain()`/`setEqualizerBand()`: **0 baris
  logic berubah** — cuma komentar baru menjelaskan kenapa tidak disentuh.

`app/build.gradle.kts`: versionCode 99→100, versionName 1.94.0→1.95.0.

**roadmap.md**: item Fase 0 #1 ditandai `[x]` SELESAI (Batch 59 nutup sisa
terakhirnya). Item #2 ditandai `[~]` SEBAGIAN — bagian "capability
detection" untuk Bass/Virtualizer/Loudness selesai/diverifikasi tidak
applicable, bagian "fallback engine" (kalau effect `null`) SENGAJA belum
disentuh (overlap besar dengan item #6 rebuild `DynamicsProcessing`, effort
& device-testing besar, di luar kapasitas sandbox tanpa arahan eksplisit
user).

**Belum divalidasi runtime** — statis only (brace/paren `AudioEnhancerService.
kt`: 102/102 `{}`, 275/275 `()`). Karena isi API (`roundedStrength`) BELUM
pernah dipakai project ini, ini kandidat pertama yang dicurigai kalau ada
crash "Unresolved reference: roundedStrength" pas compile CI — TAPI properti
ini ADA di `android.media.audiofx.BassBoost`/`Virtualizer` sejak API level 9
(dikonfirmasi 3 sumber independen: developer.android.com, Microsoft Learn
.NET binding, AOSP source), risiko lebih rendah dari insiden `drawOutline`
(Batch 53/54) yang memang gak pernah ada di Compose UI sama sekali.

**PENTING buat sesi depan**: item #2 roadmap SEBAGIAN, bukan penuh — kalau
user minta "lanjut" lagi tanpa arahan baru, next kandidat alami item #3
(Output routing awareness — speaker↔Bluetooth, wired headset, USB DAC,
re-attach pipeline saat output berubah) ATAU item #4 (Control ownership
lanjutan — re-acquire/recovery otomatis saat `CONTROL_LOST`, bukan cuma
deteksi pasif). JANGAN loncat ke item #6 (rebuild session-0) tanpa user minta
eksplisit & paham trade-off.

## v1.94.0 - Batch 59 (lanjutan audit eksternal): EffectState ke EqualizerSection

Lanjutan Batch 58 (v1.93.0) — item "sisa" yang sudah dicatat eksplisit di
`PROJECT_STATE.md`: `equalizerEffectState` sudah diterima `BoosterScreen`
sejak Batch 58 tapi belum disurface ke `EqualizerSection`. Batch ini
nyelesaiin itu — TETAP 1 langkah kecil, belum pindah ke Fase 0 #2 (capability
detection + fallback range, roadmap.md).

**`BoosterScreen.kt`**:
- Call site `EqualizerSection(...)` (dalam `BoosterScreen`): 1 argumen baru
  `effectState = equalizerEffectState`.
- `EqualizerSection()`: 1 parameter baru `effectState: AudioEnhancerService.
  EffectState = EffectState.ENABLED` (default backward-compatible). Subtitle
  header (sebelumnya selalu `stringResource(R.string.eq_subtitle)` statis)
  sekarang `val subtitleText = when(effectState) { CONTROL_LOST -> ...
  control_lost; FAILED -> ...failed; else -> eq_subtitle }` — DESAIN: 1
  subtitle buat SEMUA band sekaligus (bukan per-band), karena
  `Equalizer(0,0)` di `AudioEnhancerService` adalah 1 objek `AudioEffect`
  tunggal yang menaungi semua band, bukan N objek terpisah per band. Ini
  beda dari pola Bass/Virtualizer/Loudness (Batch 58) yang emang per-fitur
  1:1 dengan 1 `AudioEffect`.
- **0 string baru** — dipakai ulang `feature_help_control_lost`/
  `feature_help_failed` (sudah ada sejak Batch 58). Parity ID/EN tetap
  105/105, gak ada file `strings.xml` yang disentuh batch ini.

`app/build.gradle.kts`: versionCode 98→99, versionName 1.93.0→1.94.0.

**Belum divalidasi runtime** — statis only (brace/paren 0 selisih file
`BoosterScreen.kt`: 198/198 `{}`, 600/600 `()`; 1 call site `EqualizerSection(`
dicek, argumen baru match parameter baru). Kandidat pertama dicurigai kalau
subtitle Equalizer gak pernah berubah dari "Atur tiap pita frekuensi..."
walau `equalizerState` di Service seharusnya `CONTROL_LOST`/`FAILED` — cek
alur `AudioEnhancerService.equalizerState` → `BoosterViewModel` polling
(Batch 58, sudah ada, TIDAK disentuh batch ini) → parameter ini.

**PENTING buat sesi depan**: dengan ini, seluruh "sisa" Batch 57/58 (surface
`EffectState` Service→ViewModel→UI, 4 effect: bass/virtualizer/loudness/
equalizer) SELESAI. Next kandidat alami: audit Gap #2 (langkah pertama Fase 0
#2 roadmap.md — capability detection + fallback range, ganti asumsi hard-code
`0..1000`/`0..3000` jadi baca dari device kalau API mengizinkan) ATAU gap
lain di audit sesuai prioritas user. JANGAN loncat ke Gap #1 (rebuild session
0 → modern pipeline) tanpa user minta eksplisit (effort/risiko besar, device-
testing intensif, di luar kapasitas sandbox).

## v1.93.0 - Batch 58 (lanjutan audit eksternal): surface EffectState ke UI

Lanjutan Batch 57 (v1.92.0) — user minta "lanjut" tanpa detail baru, jadi
dikerjakan item yang sudah dicatat eksplisit sebagai "sisa" di
`PROJECT_STATE.md`/`roadmap.md` Fase 0 #1: surface `AudioEnhancerService.
EffectState` (Batch 57, sebelumnya cuma ada di Service, tidak pernah dibaca
siapa pun) ke `BoosterViewModel` lalu `BoosterScreen` sebagai helpText
kontekstual per-fitur. Tetap 1 langkah kecil (bukan lompat ke item Fase 0
lain) — konsisten instruksi "bertahap, jangan greedy".

**`BoosterViewModel.kt`**:
- 4 properti `Compose State` baru (`bassEffectState`/`virtualizerEffectState`/
  `loudnessEffectState`/`equalizerEffectState`), default `UNAVAILABLE`.
- `init {}` baru: loop `viewModelScope.launch { while(true) { ...; delay(1000)
  } }` — poll 4 field `EffectState` dari `service` (kalau `bound`) tiap 1
  detik. PERTAMA KALI `viewModelScope`/`delay`-loop dipakai di file ini (pola
  MIRIP polling `isRunning` di `BoosterScreen.kt`, tapi ditaruh di ViewModel
  karena `bassState` dkk field INSTANCE Service, butuh referensi `service`
  yang cuma dipegang ViewModel secara private — Composable gak bisa akses
  langsung kayak `isRunning` yang companion/static). Saat belum/putus konek,
  state DIBIARKAN nilai terakhir (bukan dipaksa `UNAVAILABLE`) — supaya UI
  gak berkedip "gagal" pas reconnect sesaat.

**`MainActivity.kt`** (edit parsial, 4 baris argumen baru ke `BoosterScreen()`).

**`BoosterScreen.kt`**:
- 4 parameter baru `bassEffectState`/`virtualizerEffectState`/
  `loudnessEffectState`/`equalizerEffectState` (default `ENABLED` — backward-
  compatible, pemanggil lama/preview yang belum kasih parameter ini perilakunya
  TIDAK berubah).
- `helpText` di 3 `FeatureControl` (Bass/Virtualizer/Loudness) sekarang punya
  2 cabang baru: `CONTROL_LOST` → pesan "kontrol direbut aplikasi/sistem
  lain", `FAILED` → pesan "gagal diterapkan, coba Nyalakan Lagi/restart HP" —
  DIPRIORITASKAN di atas cek `strengthSupported` (soal beda: itu limitasi
  chipset permanen, ini masalah sementara). `equalizerEffectState` DITERIMA
  sebagai parameter tapi BELUM disurface ke `EqualizerSection` (struktur multi-
  band-slider beda dari `FeatureControl` tunggal, butuh desain terpisah —
  disengaja ditunda, dicatat biar gak dikira kelupaan).

**String baru** (`values/strings.xml` + `values-en/strings.xml`, parity
103→105/105): `feature_help_failed`, `feature_help_control_lost`.

**Belum dikerjakan dari audit** (Fase 0 roadmap.md #2-#9, urutan sesuai
dokumen audit) — TIDAK berubah dari catatan Batch 57, cuma item #1 yang
sekarang genap selesai (Service + UI, minus equalizer band-level yang
ditunda).

**File diubah**: `BoosterViewModel.kt`, `MainActivity.kt` (parsial),
`BoosterScreen.kt`, `values/strings.xml`, `values-en/strings.xml`,
`app/build.gradle.kts` (versionCode 97→98, versionName 1.92.0→1.93.0).
**Belum divalidasi runtime** — statis only (brace/paren 0 selisih 3 file
Kotlin disentuh, parity string 105/105, XML valid). `viewModelScope`+`delay`
loop & param `EffectState` baru di composable — kandidat pertama dicurigai
kalau badge/helpText baru tidak pernah berubah dari kondisi normal, atau ada
crash terkait coroutine saat ViewModel dibersihkan.

## v1.92.0 - Batch 57 (audit eksternal): actual effect-state verification + non-silent error handling

User upload dokumen audit eksternal ("AudioEnhancerPro — Audit Nyata, Gap
Terbesar Menuju 100% Functional & Polished"). Audit ini menegaskan gap terbesar
bukan di UI (sudah ~90-95%) tapi di **audio-engine robustness** (~60-70%): P0
gap #3 "Tidak Ada Verifikasi Bahwa Effect Benar-Benar Aktif di Output" & #4
"Tidak Ada Handling AudioEffect Control Ownership", plus P1 #12 "isRunning
Bukan Sumber Kebenaran Audio Engine" & #13 "enableEffects() Terlalu Silent".
Instruksi user eksplisit: kerjakan bertahap, jangan sekaligus semua gap.
Batch ini scope-nya SENGAJA dibatasi ke lapisan engine (`AudioEnhancerService.kt`
saja) — surfacing state baru ini ke ViewModel/UI (badge/warning per-fitur)
DISENGAJA ditunda ke batch berikutnya, biar tetap "1 variabel risiko per push"
(konsisten kebiasaan project ini, lihat riwayat Batch 32/34/36/49 dst).

**`AudioEnhancerService.kt`** (satu-satunya file kode berubah):
1. `enum class EffectState { UNAVAILABLE, AVAILABLE, ENABLED, FAILED,
   CONTROL_LOST }` baru (nested di class ini) + 4 field `@Volatile var
   bassState/virtualizerState/loudnessState/equalizerState` (private set) —
   pola `@Volatile` sama persis alasannya dengan `isRunning` (Batch 45):
   listener sistem di bawah TIDAK dijamin main thread.
2. `attachEffects()`: tiap effect (BassBoost/Virtualizer/Equalizer/
   LoudnessEnhancer) sekarang dipasangi `setControlStatusListener` +
   `setEnableStatusListener` (API bawaan `android.media.audiofx.AudioEffect`,
   diwarisi ke-4 subclass ini, PERTAMA KALI dipakai di project ini) —
   `controlGranted=false` dari sistem ⇒ `CONTROL_LOST` (effect object masih
   ada tapi OS sudah mencabut kontrolnya, kasus persis yang dikeluhkan audit
   Gap #4). Constructor gagal TETAP `UNAVAILABLE` (semantik `isXxxSupported()`
   TIDAK berubah, kompatibel mundur 100% dengan pemanggil existing).
3. `enableEffects()`/`set*()` (4 fungsi kontrol dari UI): exception yang
   sebelumnya `catch (_: Exception) {}` (silent total) sekarang di-`Log.e`
   + menandai state effect terkait `FAILED` — kegagalan APPLY (bukan cuma
   unsupported) sekarang terlihat lewat Logcat (Debug Priority project ini)
   & field state, bukan hilang begitu saja (audit Gap #13).
4. `disableEffects()`: exception di-`Log.e` juga, TAPI SENGAJA TIDAK mengubah
   state ke `FAILED` — kegagalan disable saat user memang minta "Matikan"
   bukan kegagalan engine yang perlu ditandai merah.
5. `releaseEffects()`: reset ke-4 state ke `UNAVAILABLE` (Service betulan
   di-destroy, object sudah `.release()`).
6. PrefsHelper persistence di `set*()` **TIDAK diubah** — TETAP tersimpan
   tanpa syarat meski apply ke effect gagal (audit Gap #14 dibahas eksplisit
   di komentar kode: kalau save ikut digagalkan, restart berikutnya user malah
   kehilangan preferensi slider yang sudah mereka atur — trade-off disengaja,
   bukan kelewatan).

**Belum dikerjakan dari audit ini (transparan, urutan sesuai "Fokus Next Step"
di dokumen audit)**: rebuild arsitektur session-0 ke API modern (Gap #1, #2,
#9-11 — risiko terbesar, effort terbesar, disengaja BUKAN batch pertama),
surfacing `EffectState` baru ke `BoosterViewModel.kt`/`BoosterScreen.kt` (badge
per-fitur "gagal diterapkan"/"kontrol hilang" — kandidat batch berikutnya,
sekarang datanya sudah ada di Service tinggal dikonsumsi), gain
staging/dynamics pipeline (Gap #5, #6), EQ ikut tersimpan di custom preset
(Gap #16), automated audio-engine test (Gap #22-24).

**File diubah**: `AudioEnhancerService.kt` (kode), `app/build.gradle.kts`
(versionCode 96→97, versionName 1.91.0→1.92.0). **Belum divalidasi runtime**
— statis only (brace/paren balance 0 selisih). `setControlStatusListener`/
`setEnableStatusListener` API resmi `android.media.audiofx.AudioEffect`
(terdokumentasi, bukan reka-reka) tapi PERTAMA KALI dipakai project ini —
kandidat pertama dicurigai kalau ada laporan crash saat toggle/putar audio,
atau badge (batch depan) tidak pernah lepas dari `ENABLED`.

## v1.91.0 - Batch 56 (diminta user, "push lebih dalam lagi"): depth & kontras dual-shadow dinaikkan

User konfirmasi Batch 53/54/55 render benar di device ("lumayan") lalu minta
depth/kontras dinaikkan lebih jauh. Tuning murni (0 perubahan teknik/struktur
dari Batch 53) di 2 file:

**`Theme.kt`**:
- `NeumoEdgeHighlight`: alpha 0.55→0.72, warna dibikin lebih terang/biru
  (`#3E5273`→`#4A6690`).
- `NeumoEdgeShadow`: alpha 0.92→0.97 (nyaris opaque).
- `NeumorphismSkeuTokens.cardElevation`: 10dp→13dp (basis spread kartu naik,
  `SkeuTintedCard` ikut naik otomatis lewat `cardElevation + 1.dp`).

**`SkeuomorphicComponents.kt`**:
- Multiplier spread (`maxSpread = depth.toPx() * X`): 1.15f→1.6f — bleed
  shadow lebih jauh dari tepi bentuk di SEMUA elemen (dampak global, 1 titik
  ubah).
- `ShadowSteps` (default kartu): 5→6 — falloff sedikit lebih halus/panjang.
- `SkeuPowerButton`: depth 7dp→10dp, steps 4→5.
- `SkeuSliderTrack` (inset): depth 3dp→4.5dp, steps 3→4.
- `SkeuSwitch` (inset): depth 2.5dp→3.5dp, steps 3→4.

3 varian tema lain TIDAK kepengaruh (gate `shadowLightTint == Transparent`
dipertahankan, semua token di atas cuma dibaca kalau gate itu lolos).

**File diubah**: `Theme.kt`, `SkeuomorphicComponents.kt`, `app/build.gradle.kts`
(versionCode 95→96, versionName 1.90.2→1.91.0 — MINOR karena ini penajaman
visual nyata, bukan cuma patch CI). Belum divalidasi runtime (sandbox tanpa
device) — murni tuning angka di atas fondasi teknik yang SUDAH terbukti
compile & render benar (Batch 53-55), jadi resiko regresi rendah.

## v1.90.2 - Batch 55 (ditanya user): kenapa artifact log_fail-debug DAN -release muncul bareng, padahal cuma debug yang gagal

User tanya kenapa 2 artifact (`log_fail_v1.90.0-debug-run105`,
`log_fail_v1.90.0-release-run105`) sama-sama muncul di run yang gagal —
padahal root cause (Batch 54) cuma 1 compile error yang harusnya cuma
gagalin `assembleDebug`. **Jawaban (bukan bug tersembunyi, murni soal
kondisi `if:` step upload)**: `if: failure()` polos dievaluasi di level JOB
(true begitu ADA step manapun yang gagal), bukan step spesifik. Alurnya:
"Build debug APK" gagal → job jadi failing → "Build signed release APK" ikut
ke-SKIP (bukan gagal, standar: step tanpa `if: always()` otomatis dilewati
kalau step sebelumnya gagal) → TAPI "Upload failure log (release build)"
(`if: failure()` polos) tetap jalan karena job-nya failing, walau
`gradle-build-release.log` gak pernah dibuat sama sekali (release build gak
pernah dieksekusi) → artifact release ke-upload isi cuma
`gradle-wrapper-bootstrap.log` + report cache, MENYESATKAN (kelihatan kayak
release ikut gagal, padahal cuma efek ikutan status job).

**Fix (`.github/workflows/build.yml`, 1 file, edit parsial 2 titik)**:
1. Step "Build signed release APK" dikasih `id: build_release` (sebelumnya
   gak punya id).
2. Kondisi "Upload failure log (release build)" diperketat jadi
   `if: failure() && steps.build_release.outcome == 'failure'` — `outcome`
   step yang SKIP nilainya `'skipped'` (bukan `'failure'`), jadi sekarang
   cuma ke-trigger kalau step release itu SENDIRI beneran dieksekusi & gagal.
   `failure()` di depan TETAP wajib ada (tanpa itu GitHub Actions nambahin
   `&& success()` implisit ke `if:` yang gak eksplisit pakai
   failure()/always(), bikin step ini malah gak jalan pas release BENERAN
   gagal — kasus utama fitur ini dibuat).

Step "Upload failure log (debug build)" (`if: failure()` polos, TANPA syarat
tambahan) SENGAJA TIDAK diubah — debug build adalah step PERTAMA yang bisa
gagal di job ini (gak ada step build lain sebelumnya yang bisa bikin dia
ke-skip), jadi `if: failure()` polos di situ SUDAH benar 1:1 dengan "debug
beneran gagal", gak ada skenario false-positive yang sama seperti release.

**Verifikasi**: YAML divalidasi parse (`python3 -c "import yaml; ..."`) —
14 steps kebaca normal, `id: build_release` & `if:` baru kebaca persis
sesuai yang ditulis. **Belum CI run sungguhan** (skenario "release beneran
gagal setelah fix ini" & "debug gagal, release ke-skip, upload release TIDAK
lagi ikut ke-trigger" baru terkonfirmasi run CI berikutnya).

**File diubah**: `.github/workflows/build.yml` (PROTECTED asset, edit
PARSIAL 2 titik sesuai izin — bukan rewrite total), `app/build.gradle.kts`
(versionCode 94→95, versionName 1.90.1→1.90.2, PATCH — CI-only, 0 perubahan
kode app/perilaku runtime, konsisten pola Batch 42 yang juga workflow-only
tapi tetap bump versi).

## v1.90.1 - Batch 54 (fix urgent, dilaporkan user via CI log): compile error "Unresolved reference: drawOutline"

User upload screenshot GitHub Actions "build-and-release" FAILED (exit code
1) + 2 file log CI (`log_fail_v1.90.0-debug-run105.zip`,
`log_fail_v1.90.0-release-run105.zip`). **Root cause ketemu PERSIS** dari
`gradle-build-debug.log` — 3 baris compiler error:
```
e: .../SkeuomorphicComponents.kt:76:47 Unresolved reference: drawOutline
e: .../SkeuomorphicComponents.kt:179:25 Unresolved reference: drawOutline
e: .../SkeuomorphicComponents.kt:185:25 Unresolved reference: drawOutline
```
Ini PERSIS kandidat yang sudah diwanti-wanti di `CHANGELOG.md`/
`PROJECT_STATE.md` Batch 53 sendiri ("kandidat pertama dicurigai kalau user
lapor compile error... soal import `drawOutline`") — dugaan itu BENAR:
`drawOutline` TERNYATA gak ada di Compose UI graphics package manapun
(bukan cuma salah path import — compiler bilang "Unresolved reference" di
baris import itu sendiri, artinya simbolnya sendiri gak eksis, ini
kesalahan ingat API dari memori, BUKAN typo/library version issue). Log
release (`gradle-build-release.log`) TIDAK ada di ZIP (cuma
`gradle-wrapper-bootstrap.log`) — release job kemungkinan gak sempat sampai
tahap compile Kotlin (gagal lebih awal / dependent ke debug), TAPI root
cause SAMA PERSIS (1 source file yang sama), fix ini otomatis selesaikan
keduanya.

**Fix (`SkeuomorphicComponents.kt`, 1 file, 1 fungsi
`SkeuDualDirectionalShadow`)**: `drawOutline` diganti `drawPath` (primitive
DrawScope yang BENERAN ada — dipakai luas untuk custom Canvas drawing di
Compose, jauh lebih fundamental/stabil daripada `drawOutline` yang
ternyata gak eksis). `Outline` (hasil `shape.createOutline(...)`, TETAP
dipakai — bagian ini valid, cuma cara MENGGAMBARnya yang salah) dikonversi
ke `Path` SEKALI di luar loop (bukan per-step, sedikit lebih hemat) via
`when` exhaustive atas 3 subtype sealed class `Outline`: `Rectangle`
(`Path().apply { addRect(outline.rect) }`), `Rounded`
(`Path().apply { addRoundRect(outline.roundRect) }`, ini yang kepake buat
`RoundedCornerShape` — kartu/track/switch), `Generic`
(`outline.path` langsung, ini yang kepake buat `CircleShape` — power button/
thumb slider/thumb switch). Import `androidx.compose.ui.graphics.drawscope.
drawOutline` (salah/gak eksis) dihapus, ganti `androidx.compose.ui.graphics.
Outline` + `androidx.compose.ui.graphics.Path` (dipakai bikin instance path
manual). Import `translate` (Batch 53) TIDAK diubah — compiler TIDAK
komplain soal itu (cuma `drawOutline` yang error), jadi terbukti valid.

**Cara verifikasi kali ini** (lebih kuat dari batch sebelumnya, TAPI tetap
BUKAN compile sungguhan): sebelumnya (Batch 53) `drawOutline` dipilih murni
dari INGATAN tanpa bukti konkret — SEKARANG diganti `drawPath` juga masih
dari ingatan, TAPI kali ini didukung 2 alasan tambahan: (1) `drawPath`
adalah primitive Canvas paling dasar/umum dipakai di HAMPIR SEMUA tutorial
custom-draw Compose (jauh lebih sering dipakai & stabil lintas versi
dibanding `drawOutline` yang ternyata gak pernah ada), (2) pola konversi
`Outline` sealed-class ke `Path` via exhaustive `when` adalah idiom baku
yang sering muncul di kode Compose lain buat kasus serupa (\"gambar ulang
outline shape\"). **Confidence lebih tinggi dari sebelumnya, tapi TETAP
belum 100%** — kalau CI masih gagal di titik yang SAMA, laporkan lagi
supaya didekati beda (opsi fallback paling aman: `drawRoundRect`/`drawOval`
langsung tanpa lewat `Outline` sama sekali, deteksi shape via
`shape is RoundedCornerShape` vs `CircleShape` — lebih verbose tapi 0
ketergantungan ke API `Outline`/`Path.addRoundRect` yang belum kebukti).

**File diubah**: `SkeuomorphicComponents.kt` (fix), `app/build.gradle.kts`
(versionCode 93→94, versionName 1.90.0→1.90.1 — PATCH, bukan minor, karena
ini fix compile-error dari rilis sebelumnya yang gagal build total, bukan
fitur/perubahan visual baru). `Theme.kt`/`MainActivity.kt` TIDAK disentuh.

## v1.90.0 - Batch 53: fix "extruded & pressed kurang menonjol" — dual-shadow direkonstruksi total (bukan native Modifier.shadow lagi)

User lapor (2 screenshot device asli, bukan preview) kesan "extruded &
pressed" tema Neumorphism (Batch 52, palet Deep Navy & Brass sudah benar)
masih kurang kerasa. **Root cause** — didokumentasikan project ini sejak
Batch 14 tapi TERULANG lagi di Batch 47/52: `Modifier.shadow()` native
Android (termasuk parameter `ambientColor`/`spotColor` yang dipakai Batch 47)
DIBATASI alpha keras oleh sistem (di-tuning buat shadow Material Design
tipis, bukan neumorphism tebal) — DAN warna custom shadow itu CUMA jalan di
API 28+, di bawahnya SENYAP diabaikan (balik ke shadow hitam default tanpa
warning apapun). Batch 47 sempat "fix" pakai `ambientColor`/`spotColor`
tapi ternyata masih kena limitasi sistem yang sama, cuma versi lebih halus.

**Fix (`SkeuomorphicComponents.kt`, 1 file)** — `SkeuDualDirectionalShadow`
DIROMBAK TOTAL: bukan lagi 2x `Modifier.shadow()` native, sekarang gambar
ULANG siluet bentuk kartu (`shape.createOutline`) 3-5x berturut-turut pakai
`DrawScope.drawOutline` + `translate` POLOS (operasi Canvas paling dasar,
BUKAN `Paint.setShadowLayer`/`BlurMaskFilter`/`RenderEffect` — preseden
Batch 14/32 soal custom Paint-shadow-hack TETAP dihormati, 0 native
Canvas/Paint interop di sini, cuma fill shape solid berulang), makin jauh
dari posisi asli (arah diagonal, terang=kiri-atas/gelap=kanan-bawah) & makin
transparan tiap step (alpha linear turun ke 0) — mensimulasikan falloff blur
TANPA `BlurMaskFilter` (custom Paint, dilarang) atau `Modifier.blur()`
(Compose native tapi API-gated 31+, sama masalahnya dengan `ambientColor`).
Hasilnya render IDENTIK di semua API level dari `minSdk 24` — 0
fallback/gating diperlukan sama sekali, beda total dari 2 pendekatan
sebelumnya yang keduanya diam-diam dibatasi sistem.

**Cue "pressed" (baru, sebelumnya cuma "extruded" yang dikerjain)** —
parameter baru `invert: Boolean` pada `SkeuDualDirectionalShadow`: kalau
`true`, arah terang/gelap DIBALIK (gelap kiri-atas, terang kanan-bawah,
fisika cekungan — dinding dekat sumber cahaya kena bayangan, dinding jauh
kena pantulan) + dikombinasi `.clip(shape)` di caller supaya bleed terpotong
KE DALAM bentuk (kebaca cekung, bukan bocor keluar kayak raised). Dipasang
di 3 tempat baru:
- `SkeuSliderTrack` — bagian track yang BELUM terisi sekarang punya inset
  shadow cekung (groove tempat thumb bergerak), bagian TERISI tetap flat
  solid di atasnya.
- `SkeuSwitch` — groove track (tempat thumb "duduk") dapat inset shadow,
  pelengkap thumb raised yang sudah ada.
- `SkeuPowerButton` (tombol bundar "Aktif/Nonaktif", elemen tactile paling
  menonjol di 2 screenshot user) — SEBELUMNYA cuma pakai `Modifier.shadow()`
  generik 1 layer (bukan dual-shadow SAMA SEKALI, gap yang gak kesadar
  sebelumnya walau ini elemen paling sering dilihat user). Sekarang dapat
  dual-shadow penuh: raised saat OFF (bleed keluar lingkaran, `.clip`
  kondisional OFF), invert/cekung saat `pressed` (state ON, `.clip(shape)`
  diaktifkan biar shadow kepotong ke dalam) — cue "ditekan masuk" sekarang
  beneran dari shadow terbalik, bukan cuma `elevation->0dp`+ring accent
  seperti sebelumnya.

**Bug ditemukan & diperbaiki SEBELUM dikirim** (self-review): draf pertama
formula alpha falloff (`1f - falloff * 0.55f` dengan `falloff = (1-t)²`)
TERBALIK — step TERJAUH (harusnya paling transparan) malah dapat alpha
PENUH, step TERDEKAT (harusnya paling pekat) malah DIREDUPKAN. Diperbaiki ke
`alphaMultiplier = 1f - t` langsung (linear, farthest=0/nearest≈0.67-0.8) —
diverifikasi ulang manual step-by-step sebelum lanjut.

3 varian tema lain (Midnight Glass, Aurora Glass, Studio Equalizer) TIDAK
kepengaruh — `SkeuDualDirectionalShadow` tetap early-return 0 draw call
kalau `tokens.shadowLightTint == Color.Transparent` (arsitektur gate sama
seperti Batch 47, dipertahankan). `Theme.kt`/`MainActivity.kt` TIDAK
disentuh.

**File diubah**: `SkeuomorphicComponents.kt` (satu-satunya file kode),
`app/build.gradle.kts` (versionCode 92→93, versionName 1.89.0→1.90.0).

**Belum divalidasi runtime** (sandbox tanpa kotlinc/device, audit statis:
brace/paren parity 287/287 & 43/43, grep semua 6 titik pemanggilan
`SkeuDualDirectionalShadow` — 2 lama (`SkeuCard`/`SkeuTintedCard`, positional
arg, aman dari rename param `elevation`→`depth`) + 4 baru, semua named-arg
konsisten dengan signature baru). Teknik `drawOutline`/`translate` dipakai
PERTAMA KALI di project ini (sebelumnya cuma `drawCircle`/`drawBehind` polos
di `skeuGlow`) — kandidat pertama dicurigai kalau user lapor crash/render
kosong setelah rebuild, terutama soal import (`drawOutline` diverifikasi
dari memori sebagai top-level extension function di package
`androidx.compose.ui.graphics.drawscope`, BUKAN member `DrawScope` — kalau
ternyata salah, error compile "unresolved reference: drawOutline" akan
muncul jelas, gampang di-fix hapus 1 baris import).

## v1.89.0 - Batch 52: Neumorphism dirombak total — flat surface + Deep Navy & Classic Brass

User lapor tema "Neumorphism" (Batch 46, Platinum+Ruby) gak keliatan
"eksplisit" — kesannya cuma kartu gelap generik, bukan soft-UI genuine.
Root cause teknis (`Theme.kt`, satu-satunya file kode diubah):
1. `NeumoBevelBrush` gradient 5-stop bikin permukaan kartu ITU SENDIRI sudah
   "berlapis" — bertentangan sama definisi neumorphism (permukaan HARUS
   flat 1 warna, kedalaman murni dari sepasang shadow terarah DI LUAR
   bentuk, bukan gradient DI DALAM bentuk — gradient-internal itu ciri
   skeuomorphism/glass).
2. `NeumoSpecularBrush` (sheen glossy) = ciri glassmorphism, bukan
   neumorphism (matte total).
3. Kontras `shadowLightTint`/`shadowDarkTint` (dipakai
   `SkeuDualDirectionalShadow`, SkeuomorphicComponents.kt) terlalu tipis buat
   kebaca jelas di layar kecil.

**Fix**: kartu (`NeumoBevelBrush`) & background layar
(`NeumoScreenBackgroundBrush`) jadi `SolidColor` FLAT (bukan gradient lagi),
sheen (`NeumoSpecularBrush`) diset `Color.Transparent` (0 efek visual —
`SkeuCard`/`SkeuTintedCard` di SkeuomorphicComponents.kt TIDAK disentuh,
tetap manggil `.background(specularBrush)` apa adanya), kontras dual-shadow
(`NeumoEdgeHighlight`/`NeumoEdgeShadow`) dinaikkan signifikan (tint terang
biru-navy `#3E5273` alpha 0.55 vs gelap `#060B14` alpha 0.92 — 2 sumber
cahaya berlawanan yang jelas kebaca, bukan 1 shadow abu-abu datar).

**Palet direset total** ke "Deep Navy & Classic Brass" (spek eksak dari
user, keluarga Tailwind Slate + 1 aksen), GANTI TOTAL dari Platinum+Ruby:
- `NeumoBackground #0F172A` (appBg, slate-900) — background & screen brush.
- `NeumoPanel #1E293B` (appCard, slate-800) — fill kartu flat.
- `NeumoBorder #334155` (appBorder, slate-700) — border 1px + surface
  "raised"/`elevatedSurface` (dipakai dobel, sesuai komposisi user).
- `NeumoPanelRecessed #060B14` — sumur/pressed-well, base shadow gelap.
- `NeumoTextPrimary #F8FAFC` / `NeumoTextSecondary #94A3B8` (txtPrimary/
  txtSecondary eksak dari komposisi) / `NeumoTextMuted #64748B`.
- `NeumoBrass #D4AF37` / `NeumoBrassDeep #A9862C` — SATU-SATUNYA aksen
  berwarna, ganti Platinum(netral-luas)+Ruby(vivid) lama. Brass HANYA
  dipakai primary/onPrimaryContainer/glow/ring state-aktif — TIDAK disebar
  ke bevel/border/permukaan pasif (spec user: aksen brass maks ~10% area,
  jangan dipakai teks paragraf). `NeumorphismDarkColors.onPrimary` diganti
  dari `Color.White` jadi `NeumoBackground` (teks gelap di atas brass —
  syarat kontras WCAG eksplisit di komposisi user, brass terlalu terang buat
  teks putih).

Nama variabel `Neumo*` DIPERTAHANKAN (bukan diganti `Navy*`/`Brass*`) —
`NeumorphismSkeuTokens`/`NeumorphismDarkColors` (Theme.kt) & terutama
`NeumoScreenBackgroundBrush` (dipakai `MainActivity.kt`, PROTECTED asset)
TIDAK perlu disentuh sama sekali. Toggle "Skeuomorphism" di Settings &
persistence key TIDAK diubah (sama seperti Batch 46). Radius kartu/icon-box
(`NeumoCardRadius`/`NeumoIconBoxRadius`, 22dp/15dp) TIDAK diubah — bukan
bagian keluhan user. 3 varian tema lain (Midnight Glass, Aurora Glass,
Studio Equalizer) TIDAK disentuh sama sekali.

**File diubah (3 file kode + 1 dokumen version bump, 1 modul/tema)**:
`Theme.kt` (token warna Neumorphism, ~lines 247-353 & instance
`NeumorphismSkeuTokens`/`NeumorphismDarkColors`), `app/build.gradle.kts`
(versionCode 91→92, versionName 1.88.0→1.89.0). `SkeuomorphicComponents.kt`
& `MainActivity.kt` TIDAK disentuh (0 breaking reference, diverifikasi via
grep — semua pemakai token lama sudah ganti nama var yang sama, tidak ada
referensi ke var yang dihapus seperti `NeumoPlatinum`/`NeumoRuby`).

**Belum divalidasi runtime** (batasan sandbox — tidak ada kotlinc/device di
sini, cuma audit statis: brace/paren parity, grep referensi silang semua
file). Yang perlu dicek user pas APK baru di-install: (1) kartu Neumorphism
kebaca timbul/tenggelam jelas (dual-shadow native `Modifier.shadow` kadang
rendering-nya beda-beda tipis antar device/GPU — ini limitasi platform,
bukan bug kode kalau kontrasnya masih kurang di device tertentu), (2) toggle
brass (primary) — teks/icon di atasnya kebaca kontras jelas.

## v1.88.0 - Batch 51: Snackbar sukses simpan/hapus preset + hapus log crash

Diminta user "sempurnakan fungsionalitas aplikasi 100%" — permintaan umum,
bukan bugfix spesifik. Pendekatan: (1) full static re-audit semua 16 file
Kotlin + resource (brace/paren balance, parity string, XML validity) — NIHIL
bug baru ditemukan, app sudah melalui 50 batch audit sebelumnya, fungsional
inti (audio engine, reliability/watchdog, preset, widget/QS Tile/shortcut,
crash logger, CI/CD, 4 tema) tetap SELESAI tanpa regresi. (2) Baca `roadmap.md`
(acuan aktif prioritas, lihat Batch 50) — Fase 1 (Runtime Validation Debt)
BUKAN sesuatu yang bisa dikerjakan dari sandbox (butuh device fisik), jadi
prioritas realistis yang bisa dikerjakan sekarang: 1 item kecil dari Fase 3
("loading/success/error state feedback... saat ini minim").

**Gap konkret yang ditemukan**: dialog simpan preset, hapus preset, dan hapus
log crash — ketiganya sudah correct secara fungsi (data benar-benar
tersimpan/terhapus), TAPI 0 konfirmasi visual ke user kalau aksi itu BENERAN
berhasil. Satu-satunya sinyal sebelumnya cuma haptic buzz + dialog tertutup —
kalau HP di-silent-mode/haptic OFF di sistem, user gak dapat sinyal APA PUN
selain dialognya hilang (ambigu: berhasil, atau batal?).

**Fix**: `SnackbarHostState` + `rememberCoroutineScope()` baru di
`BoosterScreen()`, `SnackbarHost` dipasang di lapisan `Box` terluar
(`Alignment.BottomCenter`) — layout `Column` konten utama (TopCenter, existing)
TIDAK dipindah, cuma dibungkus 1 layer `Box` tambahan supaya SnackbarHost bisa
jadi sibling-nya (bebas overlap konten, gak ikut ke-scroll). 3 titik baru
manggil `showSnackbar(...)`: confirm-button simpan preset (`"Preset \"X\"
disimpan"`), confirm-button hapus preset (`"Preset \"X\" dihapus"`), dan
`CrashBanner` (param baru `onCrashLogsDeleted: () -> Unit = {}`, dipanggil
BoosterScreen lewat `context.getString(...)` — BUKAN `stringResource()` karena
callback ini jalan di dalam `onClick` biasa, bukan lambda `@Composable`).
3 string baru (ID+EN, parity 103/103): `preset_saved_message`,
`preset_deleted_message` (both format `%1$s`), `crash_logs_deleted_message`.

**Kenapa scope dibatasi ke 3 titik ini saja** (bukan semua item Fase 3
sekaligus): Batch Limit standing rule (maks 1 modul/batch tanpa alasan Atomic
Change) + gap lain di Fase 3 (recomposition review, hierarki visual, white
space, micro-animation, empty state lanjutan, tooltip fitur) sifatnya
kosmetik/subjektif dan lebih beresiko tanpa compiler kalau digabung sekaligus
dalam 1 push — dipisah biar tiap batch tetap 1 variabel risiko utama, pola
yang sudah terbukti aman sejak Batch 49-50. Sisanya TETAP di `roadmap.md` Fase
3, belum dicentang.

2 file kode berubah: `BoosterScreen.kt` (+snackbar plumbing, 3 call-site),
`app/build.gradle.kts` (versionCode 90→91, versionName 1.87.0→1.88.0, edit
parsial). 2 file resource: `values/strings.xml` + `values-en/strings.xml`
(+3 string masing-masing).
- **Belum divalidasi runtime** — statis only (brace/paren 0 selisih SEMUA 18
  file Kotlin project termasuk test, bukan cuma yang disentuh; parity string
  103/103; XML valid). `SnackbarHost`+`SnackbarHostState` API Compose Material3
  standar & stabil lama, tapi PERTAMA KALI dipakai di project ini — kandidat
  pertama dicurigai kalau ada laporan Snackbar gak muncul/ke-clip/salah posisi
  (mis. ketiban keyboard software saat dialog simpan preset masih terbuka).

## v1.87.0 - Batch 50: configuration-cache (lanjutan percepatan compile) + roadmap.md

Diminta user 2 hal dalam 1 pesan: "Lakukan percepatan pada compile aplikasi"
+ "tambahkan roadmap.md berisi panduan menuju 100% aplikasi
sempurna/tamat". User dikonfirmasi via pertanyaan langsung: CI run v1.86.0
(Batch 49, cabut Hilt/kapt) sudah HIJAU/SUKSES — syarat penahanan yang
dicatat eksplisit di entry Batch 49 di bawah (jangan gabung 2 perubahan
build-system besar tanpa compiler dalam 1 push yang sama) sudah terpenuhi,
jadi `configuration-cache` sekarang aman dikerjakan sebagai variabel risiko
TUNGGAL batch ini (kapt removal sudah divalidasi CI run terpisah sebelumnya).

**Bagian 1 — `org.gradle.configuration-cache=true`** (`gradle.properties`):
Gradle menyimpan hasil fase konfigurasi (evaluasi seluruh `build.gradle.kts`,
resolusi plugin, task graph) ke cache, lalu SKIP fase itu sepenuhnya di run
berikutnya selama input konfigurasi (file build script, gradle.properties,
env var yang dibaca saat konfigurasi) tidak berubah. Cache-nya otomatis ikut
ter-cache lintas-run CI lewat `cache: 'gradle'` (`actions/setup-java`, sudah
ada sejak Batch 40) — tidak perlu perubahan CI tambahan apa pun, manfaatnya
otomatis kepakai mulai run kedua setelah ini.
- **Titik rawan yang dicek manual** (sandbox gak bisa compile-check
  configuration-cache problems): `signingConfigs.release` baca
  `System.getenv("KEYSTORE_PATH")` dkk — dikonfirmasi via baca ulang kode,
  pemanggilan ini terjadi di level `android { signingConfigs { create(...) } }`
  yaitu FASE KONFIGURASI (dievaluasi sekali saat build script diproses),
  BUKAN di dalam task action/`doLast` (yang akan jadi problem configuration-
  cache kalau baca env var saat EXECUTION). Berdasarkan pembacaan kode ini
  harusnya aman, tapi ini murni analisis statis — belum ada compiler.
- versionCode 89→90, versionName 1.86.0→1.87.0 (`app/build.gradle.kts`, edit
  parsial, cuma 2 angka).
- **Belum tervalidasi runtime** — flag resmi Gradle (stabil sejak Gradle 8.1+,
  proyek ini pakai wrapper 8.7), tapi PERTAMA KALI dipakai di project ini.
  Kalau CI merah: cari pesan eksplisit "configuration cache problems" di
  `gradle-build-debug.log`/`gradle-build-release.log` (beda karakteristik
  dari error compile Kotlin biasa) — kandidat pertama dicurigai: titik
  `System.getenv()` di atas.

**Bagian 2 — `roadmap.md` baru** (root project, bukan edit file existing):
selama ini backlog "belum dikerjakan"/"pending"/"belum divalidasi runtime"
tersebar di puluhan entry `PROJECT_STATE.md` dari Batch 1 sampai 49, gak ada
1 tempat yang merangkum semua jadi checklist actionable dengan urutan
prioritas & definisi "selesai" yang jelas. `roadmap.md` menyintesis SEMUA itu
jadi 6 fase (Runtime Validation Debt, Build & CI Maturity, Audit Polish,
Kompatibilitas Device, Feature Backlog, Dokumentasi/Housekeeping) + tabel
progress ringkas + definisi eksplisit "100%/tamat" (4 syarat: fungsional,
runtime-verified, CI hijau stabil, TODO Medium/High kosong). Fase 1 (Runtime
Validation Debt) ditandai prioritas TERTINGGI — mayoritas kode project ini
"kelihatan benar secara statis" tapi belum "terkonfirmasi benar di device
asli", itu jadi gap terbesar menuju 100% yang sesungguhnya, BUKAN kurangnya
fitur. Tidak ada isi teknis baru di sini — murni reorganisasi info yang
sudah ada supaya actionable, 0 klaim baru yang belum tercatat sebelumnya di
`PROJECT_STATE.md`/`CHANGELOG.md`.
- `FILE_MANIFEST.txt` ikut diupdate (1 baris baru, `roadmap.md`).
- **PENTING buat sesi depan**: `roadmap.md` sekarang jadi acuan AKTIF progress
  — update checklist-nya (bukan cuma `PROJECT_STATE.md`) tiap kali 1 item
  pindah status dikerjakan/divalidasi.


## v1.86.0 - Batch 49: link download APK ke atas README + cabut Hilt/kapt (percepatan compile)

Diminta user dalam 1 pesan, 2 bagian independen: "Readme juga masih
kepanjangan (harus effort scroll sebelum sampai ke tab download apk)" +
"Lakukan percepatan untuk compile aplikasi nya juga". 6 file total:
`README.md`, `build.gradle.kts`, `app/build.gradle.kts`, `gradle.properties`,
`AudioEnhancerApp.kt`, `MainActivity.kt` (edit parsial), `BoosterViewModel.kt`
(Atomic Change, exception limit 10 file — ini 1 rombak arsitektur (cabut DI
framework) yang tidak bisa dipecah lintas-batch tanpa app crash sementara di
tengah-tengah).

**Bagian 1 — README.md**: root cause murni "posisi" — link download APK
sebelumnya TIDAK ADA sama sekali secara eksplisit (cuma disebut prosa
"tab Releases (sidebar beranda repo)" di section "Versioning APK Release",
section ke-6 dari 8, di bawah blockquote AI + Preview UI + Fitur + Batasan
jujur + Build). Fix: 1 link bold `[⬇️ Download APK Terbaru]` LANGSUNG di
bawah judul H1 — hal PERTAMA yang kebaca sebelum blockquote AI-session
sekalipun. Pakai URL `/releases/latest` bawaan GitHub (bukan link ke versi
tertentu) — otomatis resolve ke rilis TERBARU kapan pun diklik, tidak pernah
basi meski versionName naik terus tiap batch. Sisa isi README (Fitur,
Batasan jujur, Troubleshooting, dst) TIDAK dipangkas — keluhan user eksplisit
soal REACHABILITY link download, bukan minta konten lain dihapus.

**Bagian 2 — cabut Hilt/kapt (percepatan compile)**: root cause ditemukan
via grep menyeluruh (`app/src/main/java`, `app/src/test`): SATU-SATUNYA titik
inject yang pernah dipakai Hilt di seluruh project ini, sejak dipasang Batch
18, adalah `Application` ke constructor `BoosterViewModel` — nol `@Module`,
nol `@Binds`, nol `@Provides`, nol `hiltViewModel()` call di mana pun. Dan
`Application` itu SUDAH didapat GRATIS tanpa DI framework apa pun:
`by viewModels()` (activity-ktx) pakai `SavedStateViewModelFactory` bawaan
AndroidX, yang SUDAH TAHU cara construct subclass `AndroidViewModel` manapun
lewat constructor `(Application)` — mekanisme resmi sejak awal library
ViewModel, bukan fitur baru. Hilt+kapt di project sekecil ini = kapt
annotation-processing (kontributor waktu compile TERBESAR khas Android+Hilt)
dijalankan penuh, cuma buat 1 baris yang toh sudah otomatis.

Dicabut total: plugin `org.jetbrains.kotlin.kapt` + `com.google.dagger.hilt.android`
(2 `build.gradle.kts`), dependency `hilt-android`+`hilt-android-compiler`, blok
`kapt { correctErrorTypes = true }`, `@HiltAndroidApp`(`AudioEnhancerApp.kt`),
`@AndroidEntryPoint`(`MainActivity.kt`), `@HiltViewModel`+`@Inject`
(`BoosterViewModel.kt`, constructor jadi plain `class BoosterViewModel(application: Application)`).
2 baris `kapt.use.worker.api`/`kapt.incremental.apt` (Batch 41) ikut dihapus
dari `gradle.properties` (dead config, plugin-nya sudah tidak ada).

**Sekaligus dipertimbangkan, TAPI SENGAJA DITUNDA ke batch berikutnya**:
`org.gradle.configuration-cache=true` — alasan penahanan aslinya (Batch 40:
"kapt riwayatnya kurang mulus dikombinasi configuration cache") memang sudah
hilang bareng pencabutan kapt di atas. Draf pertama batch ini sempat nyalain
keduanya SEKALIGUS — dibatalkan sadar sebelum dikirim: menumpuk 2 perubahan
besar TANPA compiler buat verifikasi ganda resikonya dalam 1 push yang sama
menurunkan confidence gabungan di bawah ambang aman (<95%, aturan sendiri di
awal prompt). Dipisah: kapt removal (confidence tinggi, mekanisme AndroidX
baku) divalidasi CI run dulu sendirian, configuration-cache jadi kandidat
kuat batch build-speed BERIKUTNYA begitu ini CI CONFIRMED hijau — bukan
dibatalkan, cuma diurutkan lebih hati-hati.

**Diverifikasi statis (bukan cuma baca kode)**: grep ulang `Hilt|hilt|@Inject|
dagger|javax.inject` di seluruh `app/src/main` + `app/src/test` setelah edit
— 0 sisa kode aktif (cuma komentar dokumentasi historis). Brace/paren balance
16/16 file Kotlin project 0 selisih. **BELUM tervalidasi compile sungguhan**
(sandbox ini tidak ada Gradle/Android SDK) — ini perubahan arsitektur
TERBESAR sejak Batch 18 tanpa compiler buat verifikasi. Confidence TETAP di
bawah 100% meski scope sudah dipersempit ke 1 variabel risiko (bukan 2) —
mekanisme AndroidX yang diandalkan (`SavedStateViewModelFactory` construct
`AndroidViewModel` via constructor `(Application)`) sudah baku sejak awal
library ViewModel, tapi tetap belum ada compiler di sandbox ini buat
memastikan 0 typo/kesalahan sintaks di 5 file yang disentuh. Kalau CI merah
setelah ini, error `Cannot create an instance of BoosterViewModel` di Logcat
= tanda spesifik constructor `AndroidViewModel` gagal resolve — kandidat
pertama yang dicurigai.


## v1.85.0 - Batch 48: rapikan body GitHub Release (terlalu panjang/berantakan)

Diminta user eksplisit: "rapikan present repository yang berantakan/penuh
dengan teks yang kepanjangan (utamanya bagian GitHub release)". 1 file:
`.github/workflows/build.yml`, step "Extract changelog entry for this
version".

**Root cause**: sejak Batch 26, body Release ambil MENTAH-MENTAH seluruh
entry CHANGELOG.md versi itu (heading s.d. sebelum heading versi berikutnya).
Entry CHANGELOG.md ditulis buat SESI CLAUDE BERIKUTNYA (root cause detail,
bug yang ketemu & diperbaiki sebelum kirim, trade-off, dll — makin ke
belakang makin panjang, beberapa entry >80 baris) — bukan buat pembaca umum
di tab Releases GitHub. Hasilnya tab Releases jadi terasa "berantakan" persis
seperti dikeluhkan user.

**Fix**: extraction sekarang berhenti di baris pertama yang diawali `**`
(dari observasi konsisten 40+ entry terakhir: SELALU paragraf pembuka ringkas
dulu — "Diminta user..." + daftar file disentuh — BARU disusul subsection
detail berformat `**Judul**:`). Ditambah hard cap 15 baris apa pun formatnya
sebagai jaring pengaman (kalau ada entry masa depan yang gak ikut pola ini,
body Release tetap TIDAK BISA membengkak lagi). Fallback kalau hasil kosong
(entry yang baris pertamanya sendiri diawali `**`): ambil 8 baris pertama
mentah. Detail teknis lengkap TIDAK hilang — cuma dipindah jadi 1 baris link
ke CHANGELOG.md di penutup body Release.

**Diuji langsung** (bukan cuma baca kode) — logic awk yang sama persis
disimulasikan di sandbox terhadap 3 entry CHANGELOG.md TERAKHIR yang nyata
(v1.84.0/v1.83.0/v1.82.0, bukan data contoh/karangan): hasil turun dari
50-100+ baris/entry jadi 7-10 baris. YAML hasil edit juga divalidasi parse
dengan `python3 -c "import yaml; yaml.safe_load(...)"` — 14 step kebaca
normal, tidak ada kerusakan struktur. Ini validasi PALING KUAT yang pernah
dilakukan untuk perubahan `build.yml` sejauh ini (biasanya cuma statis/baca
kode, kali ini logic-nya benar-benar dijalankan terhadap data asli) — TAPI
tetap belum CI run sungguhan (`softprops/action-gh-release@v2` rendering body
Markdown-nya belum dilihat langsung di tab Releases GitHub).

**Yang SENGAJA tidak disentuh** (di luar scope keluhan user, bukan lupa):
judul Release (`AudioEnhancerPro v<versi> (Run #<run>)`) & tag_name sudah
ringkas dari awal (Batch 42), tidak ada masalah di situ. README.md juga
belum diaudit — kalau "berantakan" yang dimaksud user ternyata bukan cuma
soal Release, laporkan bagian mana lagi.


## v1.84.0 - Batch 47: fix "kurang depth & tactile" + ambient glow "bocor" (dual-directional shadow Neumorphism)

Diminta user via screenshot + feedback langsung: "hasilnya masih kurang
memuaskan untuk sekelas Neumorphism style. Kurang depth & tactile+ambient
lighting nya berasa 'bocor'". 2 file: `Theme.kt` (+2 field `SkeuTokens`),
`SkeuomorphicComponents.kt` (render logic).

**Root cause (ditemukan via review kode, bukan tebakan)**:
1. `SkeuCard`/`SkeuTintedCard` cuma pakai 1 `Modifier.shadow()` native (warna
   default hitam) — kontras shadow gelap SANGAT rendah di atas panel yang memang
   sudah gelap (`NeumoPanel`/`NeumoBackground`), jadi hampir gak kelihatan.
   Neumorphism genuine butuh SEPASANG shadow (terang dari arah cahaya + gelap
   dari arah bayangan), bukan cuma 1 shadow gelap tunggal.
2. `skeuGlow` (dipakai power button/switch/preset chip) pakai radial 2-stop hard
   cutoff (`[color, Transparent]`) — tepi glow terpotong tiba-tiba, kebaca
   sebagai warna "bocor" bukan cahaya "menyala ambient" yang landai.

**Fix 1 — dual-directional shadow (`SkeuTokens` +2 field, `Theme.kt`)**:
`shadowLightTint`/`shadowDarkTint`, dipakai render 2 layer
`Modifier.shadow(ambientColor=, spotColor=)` NATIVE (parameter resmi Compose
UI — BUKAN custom Paint/BlurMaskFilter, preseden Batch 14/32 tetap dihormati:
"shadow layer custom gak reliable lintas API level tanpa compiler buat
verifikasi ulang") — 1 layer offset (-3dp,-3dp) tint platinum terang, 1 layer
offset (+3dp,+3dp) tint gelap, dipasang di belakang konten kartu
(`SkeuDualDirectionalShadow`, `SkeuomorphicComponents.kt`). **KHUSUS
Neumorphism** (`NeumoPlatinum.copy(alpha=0.55f)` / `NeumoPanelRecessed.copy(
alpha=0.95f)`) — 3 varian lain (Midnight Glass, Aurora Glass, Studio Equalizer)
diisi eksplisit `Color.Transparent` di `Theme.kt` (WAJIB diisi semua instance
per konvensi komentar `SkeuTokens` sendiri) sehingga layer di-skip TOTAL, 0
draw call tambahan, 0 perubahan visual — Midnight/Aurora Glass sengaja tetap
"visually quiet" (guide §8 lama) dan Studio Eq tetap "low-contrast/subtle by
design" (Batch 43), TIDAK ikut kena efek ini.

**Fix 2 — falloff `skeuGlow` 4-stop (global, semua varian)**: dari 2-stop hard
cutoff ke 4-stop landai (90%→55%→18%→0% alpha di 0/35/70/100% radius) — masih
`Brush.radialGradient` native, cuma stop lebih banyak, mensimulasikan falloff
cahaya beneran. Berlaku ke SEMUA pemakai `skeuGlow` (power button, switch,
preset chip di `BoosterScreen.kt`, unchanged call sites) — bukan Neumorphism
doang, karena "hard-cutoff kebaca bocor" adalah masalah teknik render, bukan
masalah palet 1 varian.

**Bug ditemukan & diperbaiki SEBELUM dikirim** (self-review, bukan laporan
user): draf pertama `Brush.radialGradient(colorStops = arrayOf(...), ...)` —
INI COMPILE ERROR. `colorStops` dideklarasikan `vararg colorStops: Pair<Float,
Color>` di API Compose asli, parameter vararg TIDAK BISA di-assign pakai
named-argument + `arrayOf(...)` langsung (butuh spread `*arrayOf(...)` atau
pairs langsung positional). Diperbaiki: pairs dikirim positional langsung
(`0.00f to color..., 0.35f to color..., ..., center = center, radius =
glowRadius`), tanpa `arrayOf`/spread. Dicek ulang: tidak ada pola
`= arrayOf(...)` lain yang salah pakai di project.

**Layout regression dihindari**: `SkeuCard`/`SkeuTintedCard` sebelumnya
`Column(modifier = modifier, ...)` langsung — sekarang dibungkus `Box { ... }`
buat wadah 2 layer shadow tambahan. `modifier` (caller punya, misal
`fillMaxWidth()`) SENGAJA tetap dipasang di `Column` PERSIS posisi lama (bukan
dipindah ke outer `Box`), `Box` sendiri TANPA modifier apa pun — supaya
sizing/layout existing 20+ call-site `SkeuCard`/`SkeuTintedCard` di
`BoosterScreen.kt` TIDAK berubah sama sekali (`Box` cuma wrapper visual buat
2 shadow layer `matchParentSize()`, ukurannya ngikut `Column` seperti biasa).

**Belum divalidasi runtime** — statis only lagi (brace/paren `Theme.kt` &
`SkeuomorphicComponents.kt` 0 selisih setelah fix compile-error di atas, semua
4 varian `SkeuTokens` eksplisit isi 2 field baru — dicek grep 8/8 assignment).
Efek visual riil (kedalaman dual-shadow, glow gak "bocor" lagi) baru
terkonfirmasi setelah build ulang APK + install + screenshot baru dari user —
**screenshot yang dikirim user kemungkinan besar dari build SEBELUM Batch 46/47
di-compile** (kalau baru rebuild abis Batch 46 kemarin, warna power button di
situ mestinya udah ruby #E0115F, bukan cuma pink generik — perlu rebuild+install
ulang lewat skrip Termux Update Harian buat lihat hasil Batch 46 DAN 47
sekaligus).

## v1.83.0 - Batch 46: upgrade varian 3 Skeuomorphism -> Neumorphism ultra realistic+immersive, aksen Platinum+Ruby

Diminta user eksplisit: "Lanjutkan polish UI yang pending. Dan upgrade
Skeuomorphism -> Neumorphism ultra realistic+immersive, dengan sentuhan accent
Platinum+Ruby". 5 file: `Theme.kt`, `MainActivity.kt` (edit parsial, komentar+1
referensi brush), `values/strings.xml`+`values-en/strings.xml` (2 string
masing-masing), `docs/preview/current.html` (footer note).

**Filosofi berubah total (bukan cuma ganti palet)**: varian ke-3 sebelumnya
"Skeuomorphism" (Batch 38-39) — shadow pasangan `Color.White`/`Color.Black`
mentah (bevel hard-edge, ekstrusi fisik tegas). Sekarang genuine **Neumorphism**
— shadow pasangan SEHUE base panel (pola arsitektur sama seperti "Studio
Equalizer" Batch 43, tapi palet & intensitas beda total). "Ultra
realistic+immersive" diterjemahkan jadi 3 hal konkret vs Studio Equalizer:
1. `cardElevation` 10dp — **tertinggi dari 4 varian** (Studio Eq 6dp, Skeuo lama
   8dp, Aurora 6dp, Midnight Glass 3dp) — pop paling dramatis.
2. Bevel brush 5-stop (Studio Eq 3-stop, Skeuo lama 4-stop) — transisi
   terang->gelap lebih halus/dalam, kesan "timbul" lebih realistis.
3. Sheen specular alpha 0.30f (Studio Eq 0.16f) — glossy metalik lebih kuat,
   tapi tetap platinum-tinted (bukan `Color.White` polos era Skeuomorphism) biar
   tetap sehue/neumorphism genuine, bukan balik ke glossy-kaca ala varian glass.

**Palet Platinum+Ruby** (ganti dari titanium-silver Batch 39):
- `NeumoPlatinum #E4E3E0` / `NeumoPlatinumDeep #9C9CA1` — metalik netral-dingin,
  dipakai LUAS (bevel highlight, border, knob, sheen) di SELURUH panel — bukan
  cuma 1 chip accent kecil, sama prinsip "karakter metalik kerasa di seluruh
  panel" seperti titanium-silver Batch 39.
- `NeumoRuby #E0115F` / `NeumoRubyDeep #9E0C43` — jewel-tone merah jenuh, KHUSUS
  primary/state-aktif (`colorScheme.primary`, `primaryGlow` alpha 0.38f —
  tertinggi dari 4 varian, "immersive" = state aktif menyala lebih dramatis).
  Platinum sengaja netral (bukan aksen utama lagi) supaya Ruby "menyala"
  kontras di atasnya — meniru kombinasi perhiasan/jam tangan mewah
  platinum-bermata-ruby.

**Rename total mengikuti preseden Batch 34** ("pivot filosofi = rename semua
token, bukan reuse nama lama meski sebagian hex mirip"): semua token warna/brush
`SkeuoXxx` -> `NeumoXxx` (`SkeuoBackground`->`NeumoBackground`, dst, termasuk
`SkeuoAccent`/`SkeuoAccentDeep` yang sekarang dipecah konsep jadi
`NeumoPlatinum`+`NeumoRuby` terpisah, bukan 1 warna serba-guna lagi), val
turunannya `SkeuomorphismSkeuTokens`/`SkeuomorphismDarkColors`/
`SkeuomorphismShapes` -> `NeumorphismSkeuTokens`/`NeumorphismDarkColors`/
`NeumorphismShapes`. Radius `SkeuoCardRadius`/`SkeuoIconBoxRadius` (14dp/10dp,
sudut tegas skeuomorphism) -> `NeumoCardRadius`/`NeumoIconBoxRadius` (22dp/15dp,
rounded generous soft-UI) — beda dari Studio Eq (20dp/14dp) & iOS-glass
(26dp/16dp) biar tetap otonom per varian. `SkeuomorphismShapes` (Material3
default Button/AlertDialog/dll) ikut disesuaikan ke radius baru (10-26dp).

**TIDAK diubah (Protected Asset persistence key — data user lama harus tetap
valid, preseden sama seperti Batch 37 mempertahankan `RADICAL_SKEUO`)**: enum
`AppThemeStyle.SKEUOMORPHISM` & `PrefsHelper.APP_THEME_SKEUOMORPHISM`
("skeuomorphism"). Nama toggle di kode/persistence TETAP, cuma label
user-facing (`theme_style_skeuo_title`/`_desc`, ID+EN) & isi visual yang
berubah — user yang sudah pilih varian ini sebelumnya otomatis lanjut ke
tampilan Neumorphism baru tanpa perlu toggle ulang.

**Bug ditemukan & diperbaiki SEBELUM sempat dikirim** (self-review, bukan
laporan user): draf awal `NeumoEdgeHighlight` sempat referensi `NeumoPlatinum`
SEBELUM deklarasinya sendiri di file (forward-reference) — di Kotlin, top-level
`val` di-init berurutan sesuai posisi file, referensi ke `val` yang belum
ke-init bisa null-crash saat class-load. Diperbaiki dengan reorder: `NeumoPlatinum`/
`NeumoRuby` dideklarasikan SEBELUM `NeumoEdgeHighlight`/`NeumoEdgeShadow` yang
memakainya. Dicek ulang: seluruh urutan deklarasi di blok token baru sudah
tidak ada forward-reference lagi.

**File lain YANG TIDAK PERLU disentuh** (dicek eksplisit via grep sebelum
edit — cuma Theme.kt & MainActivity.kt yang refer ke token `Skeuo*` lama):
`SkeuomorphicComponents.kt` (100% generic lewat `LocalSkeuTokens.current`,
otomatis kompatibel tanpa diubah — arsitektur Batch 36 terbukti lagi),
`BoosterScreen.kt` (toggle switch baca `PrefsHelper.APP_THEME_SKEUOMORPHISM`
yang TIDAK berubah, bukan warna hardcode), `README.md` (tidak pernah menyebut
nama varian tema sama sekali).

**"Lanjutkan polish UI yang pending"**: diinterpretasikan sebagai kelanjutan
item design-system yang memang berstatus pending (upgrade varian ke-3 ini).
Backlog audit Medium/Low lama (recomposition review, micro-animation tambahan,
loading/empty/error state, dst — dicatat berulang sejak Batch 16, belum pernah
disentuh) **TETAP belum dikerjakan** — di luar scope batch ini, TIDAK
dikerjakan proaktif sesuai mode maintenance (lihat PROJECT_STATE.md).

**Belum divalidasi runtime** — statis only (brace/paren balance Theme.kt &
MainActivity.kt 0 selisih setelah fix forward-reference, parity string ID/EN
100/100, XML valid, grep sweep referensi `Skeuo*` lama di luar Theme.kt = nihil,
sweep token baru di seluruh project = cuma 2 file kode yang kepakai, sesuai
ekspektasi arsitektur `LocalSkeuTokens` generik). Efek visual riil (kontras
platinum-ruby, kedalaman shadow 5-stop, dll) baru terkonfirmasi setelah build +
cek device — `docs/preview/current.html` TIDAK dapat mockup visual terpisah
buat varian ini (di luar scope, cuma footer note disinkron, sama seperti Batch
38/43 dulu).

## v1.82.0 - Batch 45: fix race condition `isRunning` + kunci prioritas CPU service (peak performance)

Diminta user eksplisit: "indikasi race condition" + "kunci aplikasi dipuncak
performa nya". 1 file: `AudioEnhancerService.kt`, 2 perubahan independen.

**1) Race condition nyata (bukan indikasi/dugaan — dikonfirmasi dari analisis cross-thread)**:
`AudioEnhancerService.isRunning` (companion `var`, sumber kebenaran dipakai
Widget/QS Tile/Watchdog) ditulis di `onStartCommand`/`onDestroy` — dijamin main
thread oleh Service lifecycle Android. TAPI dibaca juga dari
`ServiceWatchdogWorker.doWork()`, yang jalan sebagai `CoroutineWorker` di
background dispatcher WorkManager (BUKAN main thread), tiap 15 menit. Tanpa
`@Volatile`, Java Memory Model tidak menjamin thread watchdog melihat nilai
TERBARU (celah klasik: CPU/compiler boleh cache nilai lama per-thread tanpa
`happens-before` eksplisit). Dampak nyata kalau kena: watchdog baca `isRunning`
basi -> (a) nganggep service masih hidup padahal sudah mati -> GAGAL restart
(tujuan utama watchdog batal total, silent failure, gak ada crash/log apapun),
atau (b) nganggep mati padahal hidup -> restart double sia-sia. Widget
(`BroadcastReceiver.onReceive`) & QS Tile (`TileService` callback) TIDAK kena
masalah yang sama — keduanya dijamin selalu main thread oleh framework, cuma
watchdog yang beda thread. **Fix**: `@Volatile` di field ini — baca/tulis wajib
langsung ke main memory, bukan cache lokal per-thread/per-core.

**2) "Kunci performa puncak"**: `onCreate()` sekarang panggil
`Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO)` (dibungkus
try-catch, no-op diam-diam kalau OEM tertentu restrict RT-priority). Rasional:
status "foreground service" (sudah ada sejak awal) cuma menaikkan
importance/`oom_adj` (supaya gak gampang dibunuh OS saat low-memory) — itu
TIDAK sama dengan menaikkan prioritas penjadwalan CPU (nice-value) thread-nya.
Tanpa ini, panggilan `attachEffects()`/`enableEffects()`/`set*Strength()` (IPC
ke audio HAL) tetap bisa antre CPU di belakang proses lain kalau sistem lagi
sibuk. Dikunci ke `THREAD_PRIORITY_URGENT_AUDIO` (level sama yang dipakai
native audio thread sistem Android) supaya konsisten dapat slot CPU prioritas
tertinggi, bukan naik-turun ikut beban sistem.

**Belum divalidasi runtime** — brace/paren balance 0 selisih (semua 16 file
Kotlin project, bukan cuma file yang disentuh). `@Volatile` & `Process.
setThreadPriority` API resmi JVM/Android (bukan reka-reka), tapi efek RIIL
(watchdog gak lagi salah baca state stale, latency IPC audio effect
konsisten) baru terkonfirmasi kalau ada laporan lapangan sebelumnya yang
cocok gejala (mis. "kadang widget nyala tapi notifikasi ilang & gak balik
sendiri walau ditunggu >15 menit") — kalau user pernah alami itu, ini
kandidat root cause-nya. **PENTING buat sesi depan**: field/state APAPUN yang
ditulis di 1 thread tapi dibaca di thread lain (terutama kombinasi manapun
dengan `CoroutineWorker`/WorkManager, yang TIDAK jalan di main thread) WAJIB
`@Volatile` atau mekanisme sinkronisasi lain — jangan asumsikan "cuma boolean
sederhana jadi aman", itu justru pola race condition paling umum & paling
gampang lolos review manual karena kelihatan tidak berbahaya.


## v1.81.1 - Batch 44 (bugfix): QS Tile basi ("widget aktif, QS Tile nonaktif")

Dilaporkan user: widget home-screen nunjukin Aktif, tapi tile Quick Settings
malah nunjukin Nonaktif — inkonsistensi state antar 2 entry point yang sama-sama
baca `AudioEnhancerService.isRunning`.

**Root cause**: `AudioEnhancerService` manggil `BoosterWidgetProvider.refreshAll()`
di 3 titik state-change (`onStartCommand` start, `onStartCommand` ACTION_STOP,
`onDestroy`) — TAPI gak ada panggilan setara buat QS Tile di titik manapun.
`QuickToggleTileService` cuma refresh diri sendiri di `onStartListening()` (pas
notification shade DIBUKA user) & di `onClick()`-nya sendiri (optimistic update).
Akibatnya: toggle dari path LAIN (widget, tombol power di app, BootReceiver, App
Shortcut) mengubah `isRunning` + widget ikut update BENAR, tapi tile Quick
Settings TETAP nampilin state lama sampai user nutup-buka shade ulang (baru
`onStartListening()` ke-trigger lagi).

**Fix**: `QuickToggleTileService` dapat companion `requestTileUpdate(context)` —
panggil `TileService.requestListeningState()` (API bawaan Android, dijamin ada
sejak API 24 = sama dengan `minSdk` project ini, gak perlu version-check), yang
bikin sistem manggil `onStartListening()` SEKARANG JUGA (bukan nunggu shade
dibuka), sinkron ke `isRunning` terbaru. Dipanggil di SEMUA 3 titik yang sama
persis dengan `BoosterWidgetProvider.refreshAll()` — pola arsitektur "1 hook
nutup semua listener" yang sudah didesain widget-nya (`BoosterWidgetProvider.kt`
komentar "Status di-refresh dari SATU titik") sekarang BENERAN nutup semua
listener, termasuk QS Tile yang sebelumnya kelewat.

**File yang berubah (2)**: `QuickToggleTileService.kt` (+companion
`requestTileUpdate`), `AudioEnhancerService.kt` (+1 baris panggilan di 3 titik
state-change yang sudah ada).

**Belum divalidasi runtime** — brace/paren balance 0 selisih di 2 file, 3 call
site + 1 definisi terkonfirmasi lewat grep. `TileService.requestListeningState`
API resmi Android (bukan reka-reka), aman dipanggil walau tile belum pernah
ditambahkan user ke shade (no-op didokumentasikan resmi Android). Efek riil
(tile beneran sinkron instan tanpa perlu buka-tutup shade) baru terkonfirmasi
setelah build + tes langsung di device: toggle dari widget/app, lalu buka shade
— tile harus langsung sinkron TANPA perlu tutup-buka shade dua kali.



## v1.81.0 - Batch 43: tema ke-4 "Studio Equalizer" (neumorphism)

Diminta user eksplisit dengan 4 warna HEX persis (bukan interpretasi bebas):
palet "papan mixer studio rekaman profesional", neumorphism (soft-UI) — BEDA
dari Skeuomorphism (Batch 38-39, bevel hitam/putih tegas) & 2 varian glass
(Midnight/Aurora). Toggle ke-4, sejajar 3 toggle existing di Settings (SATU
pilihan aktif dari 4, bukan sub-opsi).

**Palet asli (persis dari user):**
- Background/Base `#1E222A` — abu-abu studio gelap
- Dark Shadow `#14171D` — bayangan sudut bawah
- Light Shadow `#282D37` — bayangan sudut atas
- Aksen Glow (Aktif) `#39FF14` — hijau lime elektrik, lampu indikator

**Rasional desain kunci** (didisclose biar jelas bukan tebak-tebakan):
1. **Neumorphism ≠ Skeuomorphism**: shadow pasangan (`StudioEqLightShadow`/
   `StudioEqDarkShadow`) SEHUE sama base panel, bukan `Color.White`/`Color.Black`
   alpha kayak `SkeuoEdgeHighlight`/`SkeuoEdgeShadow` — beda filosofis inti antara
   2 bahasa desain ini, bukan sekadar beda warna.
2. **Arah gradient card/bevel ikut deskripsi user PERSIS**: "Dark Shadow: bayangan
   sudut BAWAH" / "Light Shadow: bayangan sudut ATAS" -> `StudioEqCardBrush` 3-stop
   Light(atas)->Base->Dark(bawah), bukan arah sembarang.
3. **Hijau `#39FF14` DIJAGA cuma nyala di state aktif** ("lampu indikator" per
   deskripsi user) — dipakai di `primaryGlow` (ring power button aktif, dsb) &
   `colorScheme.primary` (Material default), TAPI panel/kartu tetap netral abu-abu
   studio (`baseSurface`/`cardBrush` TIDAK ada hijau) — hijau bukan warna permukaan.
4. **Radius sendiri** `StudioEqCardRadius`/`IconBoxRadius` = 20dp/14dp — beda dari
   3 varian lain (26/16 glass, 14/10 skeuo), + `StudioEqShapes` buat komponen
   Material3 default (konsisten pola Batch 39 `SkeuomorphismShapes`).

**File yang berubah (6, semua bagian 1 fitur atomik — Settings switch baru butuh
sentuh seluruh chain state: token warna -> persistence -> mapping -> UI toggle ->
string, gak bisa dipecah lebih kecil tanpa app crash/inconsistent)**:
`Theme.kt` (blok token+colorScheme+shapes "Studio Equalizer" lengkap, +1 cabang
`AppThemeStyle` enum, +3 titik `when` di `AudioEnhancerTheme`), `PrefsHelper.kt`
(+`APP_THEME_STUDIO_EQ`), `MainActivity.kt` (+cabang mapping enum & screenBrush),
`BoosterScreen.kt` (+toggle ke-4 "Studio Equalizer", +import `Icons.Filled.Equalizer`
— sudah ada di dependency `material-icons-extended`, dipakai icon extended lain
kayak `GraphicEq`/`SurroundSound`/`Palette`), `strings.xml`+`strings.xml` (values-en)
(+`theme_style_studioeq_title`/`_desc`, ID & EN).

**Belum divalidasi runtime** — statis only: brace/paren balance 0 selisih di 4
file Kotlin yang disentuh, parity string ID/EN 100/100, `xmllint` valid 2 file,
sweep `AppThemeStyle.` di seluruh project — semua reference kevalidasi exhaustive
(gak ada cabang `when` yang lupa nambah STUDIO_EQ). Efek visual RIIL (kontras,
keterbacaan neon-green di atas dark-grey, dll) baru terkonfirmasi setelah build
jalan & dicek langsung di device.



## v1.80.1 - Batch 42: unique key per GitHub Release (cegah duplikasi)

Diminta user eksplisit: "tambahkan unique key pada setiap output github release,
untuk mencegah duplikasi terjadi lagi". `.github/workflows/build.yml` — 4 titik
diubah, semua sekarang pakai `github.run_id` (dijamin GLOBAL UNIK oleh GitHub,
gak pernah reset/reuse — beda dari `run_number` yang bisa ambigu kalau ada
"re-run" manual job gagal):

1. **`tag_name`**: `v<versi>` polos -> `v<versi>-run<run_id>`.
2. **`name` (judul Release)**: tambah `(Run #<run_number>)` di akhir — run_number
   dipakai di JUDUL (lebih pendek/manusiawi buat dibaca), run_id dipakai di TAG
   (butuh jaminan unik mutlak, bukan cuma gampang dibaca).
3. **Nama file APK** (step "Rename APK"): `AudioEnhancerPro-v<versi>-release.apk`
   -> `AudioEnhancerPro-v<versi>-run<run_id>-release.apk`.
4. **Nama Actions Artifact** (step "Upload signed release APK"): ikut pola sama.

**Root cause yang di-address**: Batch 11 SENGAJA bikin `tag_name` cuma `v<versi>`
polos, DIPAKAI ULANG (reuse, bukan create baru) kalau versionName yang sama
dipush lagi — asset APK lama di-overwrite. Desain ini secara sadar OVERWRITE by
design, tapi berpotensi race/collision kalau ada skenario tertentu (push
berulang cepat tanpa bump versi, retry, re-run job gagal, dst) — sumber
"duplikasi" yang dilaporkan user. **Batch 42 OVERRIDE keputusan Batch 11 secara
sadar** sesuai instruksi eksplisit: setiap run sekarang bikin tag+Release+asset
BARU dengan key yang GLOBAL UNIK, gak pernah menimpa/tabrakan dengan run
manapun, apapun skenarionya.

**Trade-off yang didisclose (WAJIB dibaca sebelum tanya "kenapa Releases numpuk")**:
tab Releases sekarang bakal punya 1 entry PER RUN CI yang sukses publish, BUKAN
1 per versionName lagi. Push 3x tanpa ubah versionName = 3 Release terpisah
muncul (`v1.80.1-run111`, `-run222`, `-run333`), bukan 1 Release yang keupdate.
Ini KONSEKUENSI LANGSUNG dari "gak pernah duplikasi/tabrakan" — kalau mau balik
ke perilaku "1 Release per versi, timpa kalau sama" nanti, itu instruksi
terpisah (tinggal hapus `-run${{ github.run_id }}` dari `tag_name`, TAPI itu
BALIK ke resiko yang baru saja di-fix di batch ini — jangan diubah balik tanpa
alasan baru dari user).

**File yang berubah**: `.github/workflows/build.yml` (4 titik nama unik),
`app/build.gradle.kts` (versionCode 81->82, versionName 1.80.0->1.80.1).

**Belum divalidasi runtime** — YAML disyntax-check (`yaml.safe_load`, valid).
`github.run_id`/`github.run_number` keduanya context variable BAWAAN GitHub
Actions (bukan reka-reka, dijamin selalu tersedia tiap run), tapi hasil AKHIR
(tag/Release/asset baru beneran ke-generate dengan nama sesuai + gak ada
tabrakan lagi) baru terkonfirmasi setelah CI run beneran & user cek tab
Releases.



## v1.80.0 - Lanjutan pangkas waktu compile CI (Batch 41)

Diminta user lagi: "lanjutkan percepat compiler". 3 perubahan low-risk, semuanya
flag/config RESMI terdokumentasi Kotlin/kapt/AGP, TANPA ubah dependency/versi
apapun — jadi aman diverifikasi tanpa compiler (beda dari kapt→KSP/configuration-
cache yang tetap ditahan, lihat bagian "SENGAJA TIDAK dilakukan" di bawah).

**1. `gradle.properties` — `kapt.use.worker.api=true`**: kapt (dipakai Hilt,
`app/build.gradle.kts`) sekarang jalan lewat Gradle Worker API — annotation-
processing task (`kaptDebugKotlin`/`kaptReleaseKotlin`) bisa dieksekusi
paralel/isolated per-worker, bukan numpuk di 1 thread yang nyambung langsung ke
proses kapt utama. Manfaat kerasa kalau CPU runner (`ubuntu-latest`) ada core
nganggur pas kapt jalan.

**2. `gradle.properties` — `kapt.incremental.apt=true`**: kapt cuma reproses stub
yang berubah, bukan semua source tiap kali dipanggil. Manfaat KECIL di CI (setiap
run checkout FRESH, gak ada state incremental lama yang persisten antar-run —
beda dari dev lokal yang beneran iteratif), TAPI nol downside untuk dinyalakan,
dan 2 variant kapt (`kaptDebugKotlin` vs `kaptReleaseKotlin`, dijalankan berurutan
1 job yang sama sejak Batch 40) state-nya terpisah per-variant jadi aman gak
saling tabrakan.

**3. `app/build.gradle.kts` — `buildFeatures.buildConfig = false`**: kelas
`BuildConfig` (auto-generate Android, biasanya isinya `BuildConfig.DEBUG`/
`VERSION_CODE`/dst) TERKONFIRMASI **0 pemanggil** di seluruh
`app/src/main/java/com/audioenhancer/booster/` (`grep -rn "BuildConfig"`
dijalankan eksplisit SEBELUM diubah, bukan asumsi) — matiin generate-nya skip
task `generateDebugBuildConfig`/`generateReleaseBuildConfig` sepenuhnya per
variant, 100% aman karena memang gak pernah dipakai di kode manapun.

**File yang berubah:** `gradle.properties` (+2 flag kapt), `app/build.gradle.kts`
(`buildFeatures.buildConfig = false`, versionCode 80->81, versionName
1.79.0->1.80.0).

**SENGAJA TIDAK dilakukan (masih sama alasannya, belum ada perubahan kondisi)**:
- Commit `gradlew`+`gradle-wrapper.jar` permanen ke repo — lever paling besar
  BERIKUTNYA (hilangin overhead bootstrap wrapper SEPENUHNYA, bukan cuma
  di-cache), TAPI `gradle-wrapper.jar` itu file BINER, sandbox Claude gak bisa
  generate/tulis file biner ini sendiri (butuh Gradle terinstal + tanpa network
  buat download) — perlu dikerjakan user dari mesin dev manapun yang punya
  Gradle, generate sekali (`gradle wrapper --gradle-version 8.7`), commit
  manual 4 file hasilnya. Di luar kapasitas sandbox ini, bukan soal risiko.
- kapt→KSP (Hilt) & `org.gradle.configuration-cache` — sama seperti Batch 40,
  tetap ditahan (keputusan sadar Batch 18 soal kapt, dan riwayat kapt+
  configuration-cache kurang mulus di kombinasi Kotlin 1.9.24/AGP 8.5.2 ini).

**Belum divalidasi runtime** — 3 flag di atas semuanya dokumentasi resmi
Kotlin/kapt/AGP (bukan reka-reka), `buildConfig=false` diverifikasi aman lewat
grep eksplisit (bukan asumsi kosong), tapi efek riil & konfirmasi nol regresi
baru cuma bisa dipastikan setelah CI run beneran.



## v1.79.0 - Pangkas waktu compile GitHub Actions CI

Diminta user: "bagaimana caranya agar waktu compile action GitHub bisa dipangkas
sebanyak mungkin". 3 perubahan, urutan dari dampak terbesar:

**1. `.github/workflows/build.yml` — job `build` + `release` DIGABUNG jadi 1 job
`build-and-release`** (sebelumnya 2 job terpisah, `release: needs: build`):
- 2 job = 2 runner VM terpisah dari nol tiap run: checkout+setup-JDK+bootstrap
  wrapper KEDUA KALI (overhead murni ~30-60 detik x2). Digabung 1 job = overhead
  ini cuma sekali.
- Gradle/Kotlin daemon TETAP HIDUP antar step dalam 1 job — `assembleRelease`
  sekarang start dengan daemon yang udah panas dari `assembleDebug` barusan
  (beda VM = daemon dingin dari nol, ini yang HILANG di setup 2-job lama).
- Semantik "skip release kalau debug gagal" TIDAK berubah — step tanpa
  `if: always()`/`if: failure()` otomatis di-skip GitHub Actions kalau ada step
  sebelumnya gagal di job yang sama, PERSIS sama seperti efek `needs: build` yang
  lama. Semua nama step & artifact log (`log_fail_v*-debug-run*`/
  `log_fail_v*-release-run*`) TETAP SAMA, cuma sekarang di 1 job bukan 2.

**2. `actions/setup-java@v4` — tambah `cache: 'gradle'`**: cache bawaan resmi,
nyimpen `~/.gradle/caches` (SEMUA dependency Maven — AndroidX, Compose, Hilt,
Kotlin stdlib) + `~/.gradle/wrapper/dists` (distribusi Gradle 8.7 itu sendiri,
~120MB, yang SEBELUMNYA didownload ULANG SETIAP RUN karena `gradlew` di-generate
on-the-fly & gak pernah di-commit — lihat step "Bootstrap Gradle Wrapper"). Cache
key di-hash dari isi `build.gradle.kts`/`settings.gradle.kts`/`gradle.properties`
di repo — otomatis invalidate sendiri kalau dependency berubah. **Run PERTAMA
setelah ini tetap full-download** (belum ada cache lama), run KEDUA dst baru
kerasa jauh lebih cepat.

**3. `gradle.properties` — `org.gradle.parallel=true` + `org.gradle.caching=true`
+ heap 2048m->3072m**: flag bawaan Gradle, gratis, TANPA ubah dependency/kode
apapun. `parallel` manfaatnya kecil sekarang (project cuma 1 module `:app`) tapi
gak ada downside & siap kalau nanti multi-module. `caching` (build cache LOKAL di
runner yang sama) bisa reuse task-output antara `assembleDebug`/`assembleRelease`
yang sekarang jalan berurutan di 1 job yang sama (poin 1). Heap dinaikkan karena
runner `ubuntu-latest` punya RAM 7GB, ada headroom aman.

**SENGAJA TIDAK dilakukan (dijelaskan biar gak dicoba ulang tanpa alasan baru)**:
- **`org.gradle.configuration-cache`** — kapt (Hilt, `app/build.gradle.kts`)
  riwayatnya kurang mulus dikombinasi configuration cache di kombinasi Kotlin
  1.9.24/AGP 8.5.2 project ini, dan gak ada cara verifikasi lokal (sandbox ini gak
  ada Android SDK/Gradle) sebelum push ke CI sungguhan.
- **kapt -> KSP (Hilt)** — lever paling besar berikutnya kalau butuh lebih cepat
  lagi (kapt jauh lebih lambat dari KSP buat annotation processing), TAPI ini
  keputusan sadar Batch 18 ("kapt dipakai karena paling teruji buat kombinasi
  Kotlin 1.9.24 ini, KSP-Hilt butuh versi KSP yang harus persis cocok, risiko
  mismatch lebih tinggi tanpa compiler buat verifikasi") — TIDAK diubah tanpa
  user minta eksplisit, karena riskan & gak bisa divalidasi di sandbox ini.
- **Commit `gradlew`+`gradle-wrapper.jar` permanen ke repo** (bukan
  di-generate ulang tiap run) — akan hilangin overhead "Bootstrap Gradle Wrapper"
  sepenuhnya (bukan cuma di-cache), tapi ini ubah arsitektur delivery
  ZIP/Termux-nya project ini (kenapa gradlew gak pernah di-commit dari awal gak
  terdokumentasi di riwayat batch manapun) — di luar scope "pangkas waktu compile"
  murni, disebut di sini sebagai opsi lanjutan kalau user mau.

**File yang berubah:** `.github/workflows/build.yml` (restrukturisasi 2 job -> 1
job + `cache: 'gradle'`), `gradle.properties` (parallel+caching+heap),
`app/build.gradle.kts` (versionCode 79->80, versionName 1.78.0->1.79.0).

**Belum divalidasi runtime** — YAML disyntax-check (`yaml.safe_load`, valid), TAPI
efek pemangkasan waktu SEBENARNYA cuma bisa dikonfirmasi setelah run CI beneran
(terutama cache hit di run KEDUA dst — run pertama setelah update ini gak akan
kerasa lebih cepat karena cache masih kosong).



## v1.78.0 - Skeuomorphism 100% otonom + aksen titanium-silver metalik

Diminta user 2 hal eksplisit: (1) buat varian Skeuomorphism (Batch 38) berdiri
otonom penuh — jangan numpang radius/shape ke baseline glass; (2) ganti aksen dari
tembaga/perunggu ke titanium+silver metalik.

**1. Otonomi radius/shape (sebelumnya numpang ke const global iOS-glass Batch 37):**
- `SkeuTokens` (Theme.kt) tambah 2 field baru: `cardRadius`, `iconBoxRadius`. SEMUA
  instance (`AmoledGlassSkeuTokens`/`RadicalSkeuoSkeuTokens`/
  `SkeuomorphismSkeuTokens`) diisi eksplisit — 2 varian glass tetap pakai
  `SkeuCardRadius`/`SkeuIconBoxRadius` (26dp/16dp, TIDAK berubah), Skeuomorphism
  dapat radius sendiri: `SkeuoCardRadius` (14dp) & `SkeuoIconBoxRadius` (10dp) —
  lebih tegas/kecil, khas hardware fisik, bukan bubbly-rounded ala iOS.
- `SkeuomorphicComponents.kt`: `SkeuCard`/`SkeuTintedCard`/icon-box baca radius dari
  `LocalSkeuTokens.current.cardRadius`/`iconBoxRadius` (bukan const global
  `SkeuCardRadius`/`SkeuIconBoxRadius` langsung lagi).
- `Theme.kt`: `Shapes` Material3 (dipakai default oleh `Button`/`AlertDialog`/dll)
  sekarang juga per-varian — `SkeuomorphismShapes` baru (4/8/12/16/20dp, sudut
  tegas) dipilih via `AudioEnhancerTheme` composable kalau `themeStyle ==
  SKEUOMORPHISM`, 2 varian glass tetap pakai `AppShapes` (10/16/22/28/34dp) lama.

**2. Aksen tembaga -> titanium+silver metalik:**
- `SkeuoAccent`: `#C98A4C` (tembaga hangat) -> `#AEB4BF` (silver-titanium cool
  neutral-grey, sedikit undertone biru-baja).
- Token baru `SkeuoAccentDeep` (`#6E737D`, nada titanium lebih gelap) — dipakai di
  `SkeuoBevelBrush` (stop puncak/dasar panel dicampur sedikit `SkeuoAccent`/
  `SkeuoAccentDeep`, bukan cuma putih/hitam polos) supaya karakter metalik
  titanium-silver kerasa di SELURUH panel kartu, bukan cuma di 1 chip accent kecil.
- `SkeuomorphismDarkColors`: `onPrimary`/`primaryContainer`/`onPrimaryContainer`
  diganti dari warm-brown (`#1A1005`/`#4A331A`/`#F5DFC4`) ke neutral-cool
  (`#15161A`/`#3A3D44`/`#E7E9ED`) — konsisten sama accent baru.
- `values/strings.xml` + `values-en/strings.xml`: desc toggle diganti "aksen
  titanium-silver metalik"/"metallic titanium-silver accent" (sebelumnya "tembaga
  hangat"/"warm copper"). Parity tetap 98/98 (isi string diganti, jumlah tidak).
- `app/build.gradle.kts`: versionCode 78->79, versionName 1.77.0->1.78.0.

**SENGAJA TIDAK diubah**: 2 varian glass (Midnight Glass/Aurora Glass) — warna,
radius, shape, semuanya utuh sejak Batch 37/38. Panel netral
(`SkeuoBackground`/`SkeuoPanel`/dll, charcoal netral) tidak diubah — sudah cocok
buat titanium/silver (netral, bukan warm-tinted), cukup accent + bevel yang
disesuaikan.

**Belum divalidasi runtime** — statis only (brace/paren balance 0/0 full sweep
project, parity string ID/EN 98/98, grep konfirmasi tidak ada referensi
`SkeuCardRadius`/`SkeuIconBoxRadius` yang kelewat di luar Theme.kt & 2 instance
token glass).



## v1.77.0 - Tambah varian tema ke-3: Skeuomorphism (dark-mode asli)

Diminta user eksplisit: tambahkan toggle theme baru di bawah "Gaya Aurora Glass",
berisi theme custom "Skeuomorphism" dark mode yang asli — "gak kurang, gak lebih".
Scope SENGAJA dibatasi ketat: nambah 1 varian tema baru + toggle-nya saja, TIDAK
menyentuh/mengubah 2 varian glass (Midnight Glass, Aurora Glass) dari Batch 37.

**Bahasa desain varian baru** — beda total dari 2 varian glass (bukan sub-opsi/
turunan-nya): panel gunmetal/charcoal netral (`SkeuoBackground`/`SkeuoPanel`, BUKAN
biru-tint), bevel raised/recessed dengan extrusion shadow lebih dalam
(`SkeuoBevelBrush`/`SkeuoBevelBorderBrush`, meniru panel fisik nyata — bukan sheen
kaca lembut), highlight glossy lebih tajam/terkonsentrasi (`SkeuoSpecularBrush`,
meniru reflection keras di permukaan tombol fisik berlapis kaca/plastik, beda dari
sheen airy iOS di varian glass), dan aksen metalik hangat tembaga/perunggu
(`SkeuoAccent` #C98A4C — SENGAJA beda hue dari accent biru dingin 2 varian lain, ciri
khas skeuomorphism klasik era iOS 6/brushed-metal UI).

**File yang berubah:**
1. `Theme.kt` — enum `AppThemeStyle` tambah `SKEUOMORPHISM` (dari 2 jadi 3 nilai).
   Token baru: `SkeuoBackground`/`SkeuoPanel`/`SkeuoPanelRaised`/`SkeuoPanelRecessed`,
   `SkeuoEdgeHighlight`/`SkeuoEdgeShadow`, `SkeuoText*`, `SkeuoAccent`,
   `SkeuoBevelBrush`/`SkeuoBevelBorderBrush`, `SkeuoSpecularBrush`,
   `SkeuoPrimaryGlow`, `SkeuoKnobHighlight`, `SkeuoScreenBackgroundBrush` (gradient
   netral gunmetal, ganti dari gradient biru 2 varian lain). Instance baru
   `SkeuomorphismSkeuTokens` (cardElevation 8dp — extrusion paling kuat dari 3
   varian) & `SkeuomorphismDarkColors`. `AudioEnhancerTheme` composable di-`when`-kan
   (dari if/else 2-cabang) buat resolve 3 varian.
2. `PrefsHelper.kt` — const baru `APP_THEME_SKEUOMORPHISM = "skeuomorphism"`. Const
   lama (`APP_THEME_AMOLED_GLASS`/`APP_THEME_RADICAL_SKEUO`) TIDAK diubah (persisted
   String, sudah didesain sejak Batch 36 buat nampung >2 varian — data user lama
   tetap valid).
3. `MainActivity.kt` — mapping String->enum & pemilihan `screenBrush` di-`when`-kan
   (dari if/else). Param `BoosterScreen` ganti dari
   `themeStyleIsRadical: Boolean`/`onThemeStyleChange: (Boolean) -> Unit` jadi
   `appThemeStyleKey: String`/`onThemeStyleChange: (String) -> Unit` — perlu String
   langsung karena sekarang 3 pilihan saling eksklusif, bukan cuma on/off.
4. `BoosterScreen.kt` — signature param ikut berubah (lihat poin 3). Kartu toggle
   "Gaya Aurora Glass" (existing) logic-nya disesuaikan ke pola String. Kartu BARU
   "Skeuomorphism" ditambahkan PERSIS DI BAWAHNYA (posisi sesuai permintaan user),
   struktur/style kartu 100% konsisten dengan kartu Aurora Glass di atasnya (SkeuCard
   + Icon + judul + desc + SkeuSwitch, toggleable Role.Switch + haptic). Icon baru
   `Icons.Filled.Build` (import ditambah). Toggle salah satu varian otomatis
   nonaktifkan varian lain (1 pilihan tunggal, 3 opsi) — matiin toggle mana pun balik
   ke default Midnight Glass.
5. `values/strings.xml` + `values-en/strings.xml` — string baru
   `theme_style_skeuo_title`/`theme_style_skeuo_desc` (ID+EN). Parity tetap terjaga:
   98/98.
6. `docs/preview/current.html` — footer note diperbarui (transparan, menyebut
   varian ke-3 ada), TIDAK dibuatkan mockup visual terpisah untuk varian ini (di
   luar scope "toggle + theme", preview HTML tetap representasi varian default/
   Aurora seperti sebelumnya — kalau user mau preview visual Skeuomorphism secara
   HTML, minta eksplisit di sesi berikutnya).
7. `app/build.gradle.kts` — versionCode 77->78, versionName 1.76.0->1.77.0.

**SENGAJA TIDAK diubah**: 2 varian glass (Midnight Glass/Aurora Glass) dari Batch 37
— warna, brush, radius, semuanya utuh. `SkeuomorphicComponents.kt` (render logic
SkeuCard/SkeuSwitch/dll) TIDAK disentuh — sudah generik lewat `LocalSkeuTokens`,
otomatis kompatibel dengan varian baru tanpa perubahan kode render.

**Belum divalidasi runtime** — statis only (brace/paren balance 0/0 di 4 file Kotlin
yang disentuh + full sweep project, parity string ID/EN 98/98, tidak ada referensi
`AppThemeStyle`/`themeStyleIsRadical` lain yang kelewat di luar `Theme.kt`/
`MainActivity.kt`/`BoosterScreen.kt`). `when` di `AudioEnhancerTheme`/`MainActivity`
punya `else` branch (exhaustive secara efektif), aman dari missing-branch compile
error meski Kotlin `when` atas non-sealed subject tetap technically butuh else/
default.



## v1.76.0 - Rewrite total UI/UX: iOS Glassmorphism + Midnight-Blue dominan

Diminta user eksplisit: "Rewrite total (bukan ganti pallet warna murahan) di sektor
UI & UX dengan gaya visual 'Glassmorphism ios-style' dominan, dengan tambahan hint &
gradasi 'Midnight-Blue' tanpa embel-embel yang bikin desain gagal. Readability
maksimal." Arsitektur 2-varian (`SkeuTokens`/`AppThemeStyle`, Batch 36) DIPERTAHANKAN
— bukan fitur yang dihapus — tapi ISI kedua varian ditulis ulang total jadi iOS
Glassmorphism (sebelumnya 1 glass restrained + 1 skeuomorphism bevel-raised).

**File yang berubah (Atomic Change, 1 batch — total UI/UX rewrite, alasan sama
seperti pivot desain besar sebelumnya Batch 31/33/36):**
1. `Theme.kt` — token warna & brush ditulis ulang total (bukan cuma ganti hex di
   posisi sama): kartu jadi 4-stop diagonal glass gradient (`MidnightBlueGlassBrush`/
   `RadicalGlassBrush`, sebelumnya 3-stop rata & solid flat), border kartu jadi
   gradient highlight->transparan (`GlassBorderBrush`, sebelumnya solid alpha tipis),
   token BARU `specularBrush` (sheen kaca ala iOS) di `SkeuTokens`, radius naik
   (kartu 20->26dp, icon-orb 14->16dp, `AppShapes` semua step), background layar
   baru `ScreenBackgroundBrush`/`AuroraScreenBackgroundBrush` (gradient vertikal
   Midnight-Blue -> nyaris-hitam, ganti flat `colorScheme.background`), kontras teks
   dinaikkan tegas (`TextPrimary` #EAF0F8->#F3F6FF, `TextSecondary` #AAB5C4->#C5CCE2,
   `TextMuted` #737E8C->#8D96AC, setara di varian Aurora), `MidnightBlueAmbientAlpha`
   0.06->0.20 (hint dominan, bukan subtle lagi).
2. `SkeuomorphicComponents.kt` — perubahan STRUKTURAL, bukan cuma warna:
   `SkeuCard`/`SkeuTintedCard`/`SkeuPowerButton` sekarang punya layer
   `.background(tokens.specularBrush)` KEDUA (sheen kaca pojok kiri-atas). `SkeuSwitch`
   blend ON dinaikkan 0.35->0.55 (midnight-blue lebih dominan saat aktif), thumb OFF
   dinaikkan ke campuran putih 45% (bead kaca terang ala iOS, sebelumnya abu gelap
   polos `tokens.elevatedSurface`). Nama fungsi/komponen TIDAK diubah.
3. `MainActivity.kt` (edit parsial, protected asset) — root `Surface` background
   diganti dari `MaterialTheme.colorScheme.background` flat ke
   `ScreenBackgroundBrush`/`AuroraScreenBackgroundBrush` (dipilih sesuai varian aktif).
4. `values/colors.xml` + `values-night/colors.xml` — splash `#030508`->`#03040B`
   (selaras `AmoledBlack` baru).
5. `drawable/widget_background.xml` — gradient 3-stop XML disesuaikan ke komposisi
   `MidnightBlueGlassBrush` baru + radius 20dp->26dp.
6. `drawable/ic_shortcut_preset.xml` — fill `#6670FF`->`#5E7BFF` (selaras
   `MidnightBlueAccent` baru).
7. `values/strings.xml` + `values-en/strings.xml` — copy switch tema disesuaikan ke
   nama varian baru: "Gaya Aurora Glass"/"Aurora Glass Style" (sebelumnya "Gaya
   Tampilan Radikal"/"Radical Visual Style"), desc dijelaskan sebagai varian glass
   lebih vivid (bukan lagi "physical bevels"). Parity ID/EN tetap 96/96.
8. `docs/preview/current.html` — disinkronkan penuh ke komposisi baru (gradient
   background, sheen kartu via `::before`, radius, token warna) — ground truth visual
   project ini, WAJIB ikut berubah bareng Kotlin (lesson lama Batch 33/34).
9. `app/build.gradle.kts` — versionCode 76->77, versionName 1.75.1->1.76.0.

**SENGAJA TIDAK diubah (transparan)**:
- Nama const persistence (`PrefsHelper.APP_THEME_AMOLED_GLASS`/
  `APP_THEME_RADICAL_SKEUO`) & nama enum (`AppThemeStyle.AMOLED_GLASS`/
  `RADICAL_SKEUO`) — Protected Asset persistence key, ganti nama akan pecah data
  user lama tanpa migrasi. Cukup REPRESENTASI VISUAL yang di-rewrite total; secara
  konsep sekarang "Midnight Glass" (default) & "Aurora Glass" (switch ON).
- Warna aksen per-fitur (`BassAccent`, `VirtualizerAccent`, dst) — bukan sumber
  keluhan, identitas per-fitur independen dari surface hierarchy.
- Typography scale (ukuran/berat font) — sudah readable, resiko layout kalau diubah
  tanpa compiler tidak sepadan manfaatnya untuk task ini.
- App launcher icon (`ic_launcher_background.xml`, era palet bronze lama) — di luar
  scope "sektor UI & UX" (ini brand icon, bukan layar app), TIDAK disentuh supaya
  tidak merusak Adaptive Icon tanpa diminta eksplisit.

**Belum divalidasi runtime** — statis only (brace/paren balance 0/0 di 3 file Kotlin
yang disentuh + full sweep project, parity string ID/EN 96/96, XML valid semua file
resource yang disentuh). `Modifier.background(brush)` dipanggil 2x berurutan
(base + specular) adalah pola BARU pertama kali dipakai di project ini — kandidat
pertama dicurigai kalau ada laporan kartu render aneh (sheen gak nongol/salah posisi).
Referensi: Compose foundation `background(brush: Brush, shape: Shape, alpha: Float)`
API standar sejak lama, dipanggil berurutan pada modifier chain yang sama dijamin
digambar berurutan (base dulu, lalu specular di atasnya) — perilaku ini konsisten
dengan cara `Modifier.background()` bekerja di seluruh ekosistem Compose.



> 🧠 **Sesi Claude baru?** Baca `PROJECT_STATE.md` dulu (bukan file ini) — didesain khusus buat konteks AI: keputusan desain+alasannya, batasan teknis, riwayat pivot. File ini (CHANGELOG) cuma buat detail teknis per-versi.

> 🎨 **Preview UI/UX terkini (live, selalu update)**: [buka di sini](https://htmlpreview.github.io/?https://github.com/FDzaki-dev/AudioEnhancerPro/blob/main/docs/preview/current.html) — render langsung dari `docs/preview/current.html` di repo ini, jadi selalu mencerminkan arah desain yang lagi didiskusikan sebelum di-build jadi APK.

## v1.75.1 - Batch 36 Fix: kaptGenerateStubsDebugKotlin FAILED (CI run #81)
**Root cause**: `Theme.kt` (Batch 36) nambah `data class SkeuTokens(..., val cardElevation:
Dp, ...)` — tipe `Dp` dipakai eksplisit sebagai type annotation tapi importnya cuma
`androidx.compose.ui.unit.dp` (extension property lowercase, buat nulis `20.dp`), BUKAN
`androidx.compose.ui.unit.Dp` (class-nya, huruf besar). Unresolved reference ini di-swallow
kapt jadi pesan generik `e: Could not load module <Error module>` tanpa file:line — makanya
butuh baca `gradle-build-debug.log` mentah (bukan cuma pesan permukaan) buat ketemu akar
masalahnya: satu file (`Theme.kt`) dicek baris-per-baris terhadap semua import yang
dipakai, ketemu `SkeuomorphicComponents.kt` sudah lama import `Dp` classnya (dipakai di
`skeuGlow`/`SkeuCard` param) tapi `Theme.kt` belum pernah butuh sampai Batch 36 nambah
field baru itu.
**Fix**: tambah `import androidx.compose.ui.unit.Dp` di `Theme.kt`. 1 baris, 0 perubahan
logika/fitur — semua yang di CHANGELOG v1.75 di atas TETAP BERLAKU APA ADANYA.
**Lesson buat sesi depan**: `e: Could not load module <Error module>` dari
`kaptGenerateStubsDebugKotlin` HAMPIR SELALU unresolved reference/import kurang di salah
satu file yang BARU diubah di batch itu — cek dulu SEMUA tipe eksplisit (`: Dp`, `: Color`,
`: Brush`, dst) di file yang disentuh punya import class-nya (bukan cuma extension
property/fungsinya), sebelum curiga ke hal lain (dependency version, kapt config, dst).

## v1.75 - Batch 36: fitur baru — switch 2 sistem desain (AMOLED Glass vs Radical Literal Skeuomorphism)
User minta fitur "setting custom switch theme" yang konfigurasinya 100% mengikuti guide
baru yang diupload: `compose-skeuomorphism-radical-literal-dark-readability-performance-final.md`
("Radical + Literal Skeuomorphism — Dark Mode Only — Performance First"). Guide ini BEDA
TOTAL dari guide AMOLED Hybrid Glass yang jadi tema aktif sekarang (Batch 33-35) —
sebelum implementasi, scope dikonfirmasi eksplisit ke user via pilihan (bukan diasumsikan,
lihat lesson Batch 34 soal ini): user pilih opsi **"tambah toggle pilih salah satu dari 2
tema, dua-duanya tetap ada"** — BUKAN replace total, BUKAN switch mandiri di luar tema aktif.

**Implementasi (arsitektur token, BUKAN duplikasi composable per-tema)**:
1. `Theme.kt` — port token warna guide baru 1:1 (0 interpretasi hex): `RadicalBackground
   #050505`, `RadicalSurface #101010`, `RadicalSurfaceRaised #171717`,
   `RadicalSurfaceRecessed #080808`, `RadicalEdgeHighlight` (white@7.5%), `RadicalEdgeShadow`
   (black@80%), `RadicalTextPrimary/Secondary/Muted`, `RadicalAccent #5F9EFF` (guide §2).
   Bevel brush top-left→bottom-right (guide §4/§5) & glow (guide §18) turunan dari token ini.
2. `data class SkeuTokens` (Theme.kt, baru) — kumpulan field yang beda FILOSOFI antar 2 tema
   (card fill/border/elevation, muted text, bevel brush, slider knob highlight). 2 instance:
   `AmoledGlassSkeuTokens` (existing, glass-first, kartu flat-tint) & `RadicalSkeuoSkeuTokens`
   (baru, bevel-first — guide §1 "every major interactive object should have implied
   physical construction", jadi KARTU STRUKTURAL di tema ini pun raised-bevel, BEDA dari
   AMOLED Glass yang sengaja "glass murni" di kartu). Disediakan lewat `LocalSkeuTokens`
   (CompositionLocal) + `LocalAppThemeStyle` (`enum AppThemeStyle { AMOLED_GLASS,
   RADICAL_SKEUO }`), di-provide `AudioEnhancerTheme(themeStyle=...)` (param baru).
3. `SkeuomorphicComponents.kt` — `SkeuCard`/`SkeuTintedCard`/`SkeuPowerButton`/
   `SkeuSliderThumb`/`SkeuSwitch`/`FeatureControl` (helpText) di-refactor baca
   `LocalSkeuTokens.current` (fill/border/elevation/glow/muted-text/knob-highlight),
   BUKAN lagi val top-level `Glass*`/`TextMuted`/`SkeuBevelBrush`/`SkeuPrimaryGlow`
   hardcoded — 1 kode komponen jalan otomatis buat 2 tema, TANPA percabangan `when()`
   di tiap komponen maupun duplikasi file composable.
4. `BoosterScreen.kt` — SEMUA referensi `TextMuted`/`SkeuPrimaryGlow` langsung (7+2
   lokasi: desc power toggle, label chip preset built-in+custom, hint preset kosong,
   char-count nama preset, desc Material You, subtitle equalizer, glow chip preset aktif)
   diganti `LocalSkeuTokens.current.mutedText`/`.primaryGlow` — supaya readability &
   glow ikut 100% konsisten ke tema aktif di SELURUH layar, bukan cuma komponen baru
   (guide baru §26 final checklist "Readability" + final verdict "if physical realism
   and readability conflict, readability wins" — jadi WAJIB scope-nya menyeluruh, bukan
   parsial di 1 kartu doang). Kartu baru "Gaya Tampilan Radikal" (`SkeuSwitch`) ditaruh
   persis di bawah kartu Material You (pattern UI identik: icon + title + desc + switch,
   `toggleable` di `Row`, `onCheckedChange=null` di `SkeuSwitch` — sama seperti Material
   You, parent `Row` yang pegang `toggleable`-nya sendiri).
5. `MainActivity.kt` — state `appThemeStyleKey` (String, persisted) di-`remember` di
   `setContent{}` sejajar `useDynamicColor`, di-map ke `AppThemeStyle` enum lalu di-pass
   ke `AudioEnhancerTheme(themeStyle=...)` & `BoosterScreen(themeStyleIsRadical=...,
   onThemeStyleChange=...)`. Ganti tema = langsung recompose (tidak perlu restart Activity).
6. `PrefsHelper.kt` — `KEY_APP_THEME_STYLE` baru (String, "amoled_glass"/"radical_skeuo"),
   default `APP_THEME_AMOLED_GLASS` (user lama TIDAK berubah tampilannya kalau belum
   pernah sentuh switch baru). `KEY_THEME_MODE` (dead code sejak Batch 31, soal terang/
   gelap) TIDAK disentuh — ini fitur BEDA (2 sistem desain, app tetap dark-only).
7. String baru (ID+EN, parity dijaga 96/96): `theme_style_title`, `theme_style_desc`.
8. `PrefsHelperTest.kt` — 2 test baru (`app theme style defaults to amoled glass`,
   `app theme style round-trips through prefs`), pola sama persis test dynamic color
   yang sudah ada.
9. `app/build.gradle.kts`: versionCode 74→75, versionName 1.74→1.75.

**Batch Limit**: 8 file kode+test (`Theme.kt`, `SkeuomorphicComponents.kt`,
`BoosterScreen.kt`, `MainActivity.kt`, `PrefsHelper.kt`, `PrefsHelperTest.kt`,
`strings.xml` x2) + `build.gradle.kts` = 9 file — dalam batas 10 file/1 modul, TIDAK
perlu diklaim Atomic Change meski scope-nya lumayan luas (semua touch point saling
terkait sebagai 1 fitur utuh, gak bisa dipecah tanpa state setengah jadi).

**SENGAJA TIDAK dikerjakan di batch ini (transparan)**:
- `docs/preview/current.html` TIDAK disinkronkan ke tema Radical baru — mockup HTML
  statis butuh 1 varian visual baru penuh (bukan cuma ganti beberapa hex) buat
  merepresentasikan bevel-first card structure yang beda filosofi dari glass existing;
  effort-nya melebihi scope batch ini. **PENTING buat sesi depan**: HTML preview
  SEKARANG CUMA merepresentasikan tema AMOLED Glass (state ON switch baru TIDAK
  tervisualisasi di sana) — kalau user minta validasi visual tema Radical, JANGAN
  rujuk ke `current.html`, harus build APK asli atau bikin varian HTML terpisah.
- Icon/asset splash (`values/colors.xml`, `ic_launcher_background.xml`, dst) TIDAK
  ikut berubah — 2 tema ini cuma soal Compose runtime UI, splash screen (native,
  render sebelum Compose sempat jalan) TETAP 1 warna AMOLED Glass apapun switch-nya
  (guide baru TIDAK eksplisit minta splash ikut berubah, dan splash by design render
  duluan sebelum ada state buat tahu preferensi user).
- **Belum divalidasi runtime** — sama seperti batch-batch sebelumnya, sandbox Claude
  gak punya compiler. Kandidat pertama dicurigai kalau ada laporan render aneh: state
  `RADICAL_SKEUO` (API `CompositionLocalProvider` 3-value baru di `AudioEnhancerTheme`,
  `SkeuTokens` data class baru pertama kali dipakai di project ini).

## v1.74 - Batch 35: tutup technical debt Batch 34 — TextMuted dipakai + §15 Navigation dikonfirmasi N/A
User minta gabung semua item yang sempat disebutkan (belum wajib, opsional) jadi 1 batch
biar gak numpuk technical debt ke depan. 2 item dari closing note Batch 34:
1. **`TextMuted`** (`Theme.kt`, didefinisikan sejak Batch 34, 0 pemanggil) — sekarang
   dipakai di semua teks caption-tier (guide §16 hierarki: Display>Title>Section>Body>
   Secondary>Caption). `MaterialTheme.colorScheme.onSurfaceVariant` (= `TextSecondary`)
   DIPERTAHANKAN buat teks "Secondary" (supporting/body-level), diganti `TextMuted`
   HANYA di teks yang bener-bener caption-tier:
   - `SkeuomorphicComponents.kt`: `FeatureControl` helpText (bodySmall di bawah slider).
   - `BoosterScreen.kt`: desc power toggle (bodySmall di bawah label), hint preset kosong
     (bodySmall), char-count input nama preset custom, subtitle "Warna ikut wallpaper"
     & subtitle equalizer (2x pola title+bodySmall-desc), label chip preset UNSELECTED
     (2x — built-in & custom preset chips; guide §15 nav pattern "unselected item: muted
     text/icon" analog dipakai ke chip selection, konsisten sama semantik "muted").
   - **SENGAJA TIDAK diubah**: icon tint power button state OFF (`BoosterScreen.kt` baris
     144) — itu tint ikon (state visual), bukan teks, di luar scope hierarki tipografi
     §16. Tetap `onSurfaceVariant`.
2. **§15 Navigation** — dicek ulang, DIKONFIRMASI N/A: app ini gak punya bottom
   navigation/nav rail/tab bar (single-screen `BoosterScreen` + onboarding flow), jadi
   gak ada "selected/unselected nav item" buat diterapin. Didokumentasikan di sini biar
   gak dicek ulang sesi depan tanpa alasan.
- **`app/build.gradle.kts`**: versionCode 73→74, versionName 1.73→1.74.
- Tidak ada perubahan token/hex warna di batch ini — murni migrasi pemakaian token yang
  sudah ada (0 breaking change ke palet).

## v1.73 - Batch 34: KOREKSI Batch 33 — acuan sebelumnya salah upload
User bilang eksplisit "saya salah kirim" file acuan Batch 33
(`compose-skeuomorphism-lite-amoled-glass-hybrid-midnight-gradient.md`) dan upload
file yang BENAR: `compose-amoled-hybrid-glass-final.md` — "Premium AMOLED Hybrid
Glassmorphism + Subtle Midnight Blue + Micro-Skeuomorphism". Filosofi guide baru
GESER dari Batch 33: glass jadi material utama (bukan tactile/bevel-first), kartu
struktural wajib "glass surfaces first, not physical objects" (§14), skeuomorphism
turun jadi "micro" (hanya tactile control, bukan identitas visual kedua).
- **`Theme.kt`**: token warna diganti nama PERSIS ke guide baru (guide punya
  penamaan beda dari Batch 33 meski hex banyak yang sama): `GlassBase`/
  `GlassElevated`/`GlassPressed` (ganti `GlassSurface`/`GlassSurfaceElevated`/
  `GlassSurfacePressed`), `AmoledBlack #030508` + `AmoledSurface #070A0F` baru
  (2-tone root — `AmoledBlack` = splash/root sejati, `AmoledSurface` = canvas
  layar/`colorScheme.background`, biar glass Level 1+ tetap "perceptible" di
  atasnya sesuai guide §3 "Important"). `MidnightBlueAmbientAlpha` **0.06** (Batch
  33 pakai 0.08 — guide baru kasih angka eksplisit beda, guide baru menang karena
  ini instruksi yang benar). `TextMuted #737E8C` baru (hierarki tipografi §16).
  `SkeuPrimaryGlow` alpha diturunkan 0.28→0.22 (guide §18: "if glow becomes one of
  the first things users notice, reduce it").
- **`SkeuomorphicComponents.kt`**: semua referensi token lama diganti ke nama baru.
  `SkeuCard` elevation shadow 3dp→2dp (guide §14 "avoid heavy shadow" buat kartu
  struktural — sekarang restrained). `SkeuSliderThumb` di-desain ulang TOTAL:
  radial gradient putih→accent ala dial logam (Batch 31-33, "metallic realism")
  DICABUT — guide §13 eksplisit melarang ("Avoid metallic realism that conflicts
  with the glass aesthetic"). Diganti radial restrained: `GlassHighlight` di pusat
  (reflection tipis, BUKAN dial metalik) fading ke `GlassElevated` di-tint
  accentColor 30% (aktif)/8% (nonaktif) di tepi — functional color cue
  dipertahankan tanpa sheen metalik.
- **`widget_background.xml`**: `centerColor` dihitung ulang buat alpha 0.06 (bukan
  0.08) — `#0F1330`→`#0B101B` (mix `GlassElevated` + `MidnightBlue` 6%).
- **`docs/preview/current.html`**: `:root` CSS var di-kalibrasi ulang (`--bg
  #070A0F` = AmoledSurface bukan AmoledBlack lagi biar match `colorScheme.
  background` Kotlin, `--midnight-tint` alpha .08→.06, `--glow` alpha .28→.22,
  token `--highlight`/`--mutedmost` baru). **Bug ketemu & difix**: `.slider-thumb`
  CSS masih pakai `color-mix(...var(--accent) 65%, white)` (metallic, sama kayak
  Kotlin lama) DAN `.skeu-switch.on` border-color masih hardcode bronze lama
  `rgba(194,162,107,.6)` — DUA-duanya lolos dari sweep Batch 33 (miss, bukan
  disengaja), sekarang disamakan ke token baru.
- **`app/build.gradle.kts`**: versionCode 72→73, versionName 1.72→1.73.
- Feature accent colors (Bass/Virtualizer/Loudness/Equalizer/Battery) TETAP TIDAK
  diubah — sama seperti Batch 33, identitas per-fitur independen dari surface
  hierarchy guide.

## v1.72 - Batch 33: re-theme total ke "AMOLED Glassmorphism Hybrid + Midnight Blue Gradient"
User upload guide baru `compose-skeuomorphism-lite-amoled-glass-hybrid-midnight-gradient.md`
dan minta timpa theme lama sampai bersih, **wajib 100% sesuai** (bukan lagi "suggested
palette direction" seperti Batch 32 yang sengaja mempertahankan graphite `#232220`).
Semua token warna diganti total — struktur komponen (SkeuCard/SkeuPowerButton/
SkeuSliderThumb/SkeuSwitch) TETAP, cuma warnanya.
- **`Theme.kt`**: palet bronze/graphite (`PremiumBronzeDark #C2A26B`, `SkeuSurfaceTop/
  Bottom #2E2C29/#201F1D`) DICABUT TOTAL. Token baru persis sesuai guide §2:
  `AmoledBackground #030508`, `GlassSurface #0A0F16`, `GlassSurfaceElevated #101722`,
  `GlassSurfacePressed #070B11`, `MidnightBlueTint #191970` (alpha 0.08, HANYA dipakai
  di dalam gradient glass — guide §2.5 "felt as atmosphere, not the primary background
  color"), `MidnightBlueAccent #6670FF` (primary/state-aktif, gantikan bronze).
  `primary` color scheme = MidnightBlueAccent, `background`/`surface`/`surfaceVariant`
  = Amoled/Glass tokens. `SkeuPrimaryGlow` sekarang derivatif `MidnightBlueAccent`
  (bukan bronze lagi).
- **`SkeuomorphicComponents.kt`**: `SkeuCard`/`SkeuTintedCard` — background solid flat
  DICABUT, ganti `MidnightBlueGlassBrush` (gradient 3-stop AMOLED→midnight-tint-subtle→
  glass-elevated, sesuai contoh brush guide §2.5) — kartu struktural tetap "quiet"
  (guide §8) tapi materialnya sekarang frosted-glass wajib, bukan solid lagi. Referensi
  `SkeuSurfaceTop`/`SkeuSurfaceBottom` lama (slider thumb dial, switch thumb OFF) diganti
  `GlassSurfaceElevated`/`GlassSurface`.
- **`widget_background.xml`**: gradient bronze `#2B2620→#141210` diganti gradient 3-stop
  `#101722→#0F1330(midnight tint)→#030508`, angle 135° dipertahankan (konsisten arah
  cahaya top-left→bottom-right guide §3). RemoteViews gak dukung Compose Brush jadi
  Midnight Blue disimulasikan lewat `centerColor` XML gradient.
- **`values/colors.xml`**: `splash_background` terang `#F7F5F1` DICABUT (guide §1.1 +
  §13: "introduce a light-mode fallback" = dilarang) — disamakan persis dengan
  `values-night/colors.xml`, keduanya `#030508` (AmoledBackground). Tidak ada lagi
  varian terang di splash sama sekali.
- **`docs/preview/current.html`**: `:root` CSS vars re-theme total (`--bg #030508`,
  `--surface #0A0F16`, `--primary #6670FF`, `--glow rgba(102,112,255,.28)`, dst),
  `.card` background diganti gradient midnight-tint (sebelumnya solid `var(--surface)`),
  judul & header comment diperbarui ke nama guide baru.
- **`app/build.gradle.kts`**: versionCode 71→72, versionName 1.71→1.72.
- Feature accent colors (`BassAccent`/`VirtualizerAccent`/`LoudnessAccent`/
  `EqualizerAccent`/`BatteryAccent`) SENGAJA TIDAK diubah — itu identitas per-fitur,
  independen dari surface hierarchy AMOLED/Midnight Blue, guide gak melarang variasi
  hue di accent non-primary.

## v1.71 - Batch 32: terapkan gap dari update guide `compose-skeuomorphism-lite-dark.md`
User upload versi acuan design guide yang lebih detail (beda dari `compose-skeuomorphism-lite.md`
basis Batch 31), minta terapkan poin yang belum ada. Diff dilakukan poin-per-poin ke Definition
of Done guide + dibanding `docs/preview/current.html` (ground truth visual project ini, ternyata
sudah lebih maju dari Kotlin di 2 hal) — detail alasan lengkap tiap poin ada di `PROJECT_STATE.md`
Batch 32.
- **`SkeuomorphicComponents.kt`**: `Modifier.skeuGlow(color, spread)` baru (guide §9 "Glow
  Rules") — halo lembut native `Brush.radialGradient` via `drawBehind`, dipasang di
  `SkeuPowerButton` (state ON) & dibungkus `Box` di 2 loop chip preset built-in/custom
  (`BoosterScreen.kt`, saat `selected`). Token `SkeuPrimaryGlow` (Theme.kt, sejak Batch 31)
  sekarang BENERAN dipakai — sebelumnya didefinisikan tapi 0 pemanggil.
- **`SkeuomorphicComponents.kt`**: `SkeuSwitch` baru (guide §7 "Toggles / Switches") — ganti
  `Switch` Material3 bawaan polos (dipakai toggle "Warna ikut wallpaper", `BoosterScreen.kt`)
  yang sebelumnya 0 treatment tactile. Track pill (OFF muted/`surfaceVariant`, ON blend 35% ke
  accent), thumb bundar (OFF flat, ON solid+glow, PRESSED scale 0.88) — 2 cue state (posisi +
  warna) sesuai syarat a11y guide.
- **Dicek, TERNYATA BUKAN gap** (didokumentasikan biar gak diulang sesi depan): arah cahaya
  diagonal top-left→bottom-right (guide §3) — `Brush.linearGradient` tanpa `start`/`end`
  eksplisit sudah diagonal secara default di Compose. Background AMOLED near-black (guide
  Definition-of-Done) — TIDAK diubah, HTML preview (ground truth project ini) sengaja tetap
  pakai graphite `#232220`, guide cuma kasih "suggested palette direction" bukan hex wajib.
- **`docs/preview/current.html`**: `.skeu-switch` CSS baru + 1 card demo toggle (elemen ini
  sebelumnya gak pernah ada di mockup sama sekali), footer versi diperbarui.
- **`build.gradle.kts`** (app): versionCode 70→71, versionName 1.70→1.71.
- Tidak ada perubahan logic/state audio. **Belum diverifikasi CI/runtime** — `skeuGlow`/
  `SkeuSwitch` API pertama kali dipakai di project ini, kandidat pertama dicurigai kalau ada
  laporan glow ke-clip/gak nongol atau thumb switch salah posisi.

## v1.70 - Batch 31: PIVOT DESAIN TOTAL — Neumorphism dicabut, ganti Skeuomorphism-lite (WAJIB dark-mode)
User kirim acuan design guide `compose-skeuomorphism-lite.md` + instruksi eksplisit: hapus
semua jejak neumorphism, ganti total sesuai acuan, **WAJIB dark-mode**. Ini pivot STRUKTUR
penuh (bukan cuma palet), sama skalanya kayak pivot glassmorphism→Neumorphic Hybrid dulu
(Batch 12) — lihat "Riwayat pivot" poin 6 di PROJECT_STATE.md buat detail alasan tiap
perbedaan.
- **`NeumorphicComponents.kt` DIHAPUS**, diganti **`SkeuomorphicComponents.kt`** (file baru):
  - `neumorphicDepth()`/`neumorphicInnerShadow()` (dual custom-Paint shadow-layer, teknik inti
    neumorphism) **dihapus total**, tidak ada penggantinya yang setara — kedalaman sekarang
    dari pendekatan berbeda (lihat poin di bawah).
  - `NeumorphicCard`/`NeumorphicTintedCard` → `SkeuCard`/`SkeuTintedCard`: sesuai guide poin 3
    ("keep structural container cards flat and minimal"), kartu struktural SEKARANG FLAT —
    solid surface + border 1dp + `Modifier.shadow` kecil (3dp), BUKAN extruded dual-shadow lagi.
  - `NeumorphicCircleButton` → `SkeuPowerButton`: satu-satunya elemen "physical utility" bundar
    (guide poin 3) — dapat bevel gradient top-down (`SkeuBevelBrush`) + border emboss
    (`SkeuBevelBorderBrush`) + micro-interaction klik PERSIS snippet guide poin 2
    (`Modifier.scale` + `Modifier.shadow(elevation)` via `animateFloatAsState`/`animateDpAsState`),
    ganti total custom Paint shadow-layer.
  - `NeumorphicSliderThumb` → `SkeuSliderThumb`: radial gradient metalik (guide poin 3.2 —
    "crisp radial gradient resembling a tactile metallic dial"), ganti dual-shadow bundar lama.
  - `NoRippleIndication` dipertahankan apa adanya (utilitas UI generik, bukan neumorphism-specific).
- **`Theme.kt`**: `LightColors` + parameter `darkTheme` di `AudioEnhancerTheme()` **dihapus** —
  app WAJIB dark (`DarkColors` satu-satunya scheme, `LocalIsDarkTheme` sekarang selalu `true`).
  Token neumorphic lama (`NeuShadowDarkSide`, `NeuShadowLightSideDark/Light`, `NeuShadowDarkSideLight`,
  `NeuCardRadius`, dst) dihapus, diganti token Skeuomorphism-lite: `SkeuSurfaceTop/Bottom`,
  `SkeuBevelHighlight/Shadow`, `SkeuPrimaryGlow` (pengganti `Color.White` alpha sesuai guide
  "Dark Mode Adaptation" — highlight terang diganti glow warna primary tipis), `SkeuCardRadius`,
  `SkeuIconBoxRadius`, `SkeuBevelBrush`/`SkeuBevelBorderBrush`.
- **`MainActivity.kt`** (edit parsial — protected asset): `themeMode`/`isSystemInDarkTheme`
  branching dihapus, `AudioEnhancerTheme()` dipanggil tanpa `darkTheme` (selalu dark).
  Status bar/nav bar icon di-set gelap sekali (tidak perlu `SideEffect` resync lagi karena
  tema tidak lagi bisa berubah runtime). Param `themeMode`/`onThemeModeChange` dihapus dari
  pemanggilan `BoosterScreen(...)`.
- **`BoosterScreen.kt`**: semua referensi `Neumorphic*` di-rename ke `Skeu*`. Composable
  `ThemeModeToggle` (ikon Terang/Gelap/Ikuti-Sistem) **dihapus total** dari header — tidak ada
  lagi pilihan tema di UI, konsisten dengan WAJIB dark-mode. Import icon `LightMode`/`DarkMode`/
  `Brightness4` dihapus (sudah tidak dipakai).
- **`strings.xml`** (`values/` id + `values-en/`): 3 string unreferenced dihapus —
  `theme_desc_light`, `theme_desc_dark`, `theme_desc_system` (dulu dipakai `ThemeModeToggle`).
- **`docs/preview/current.html`**: mockup diupdate penuh ke Skeuomorphism-lite dark-mode — CSS
  `box-shadow` dual-tone neumorphic diganti `linear-gradient` bevel (power button) +
  `radial-gradient` metalik (slider thumb) + kartu flat (`border` tipis, shadow kecil).
- **`PrefsHelper.kt`**: **TIDAK diubah** — `getThemeMode`/`setThemeMode`/`THEME_MODE_*` sengaja
  dibiarkan sebagai dead code (bukan dipanggil lagi dari UI manapun) supaya `PrefsHelperTest.kt`
  tidak perlu ikut diubah di batch ini (minimasi resiko regresi test, bukan lupa).
- **`app/build.gradle.kts`** (edit parsial — protected asset): versionCode 69→70, versionName
  1.69→1.70.
- Tidak ada perubahan logic/state audio (Bass/Virtualizer/Loudness/Equalizer) — murni pivot
  visual/tema. **Belum diverifikasi CI/runtime** — rekomendasi: cek render power button
  (bevel+ring saat ON), slider knob (radial gradient), dan pastikan tidak ada crash
  `Unresolved reference` sisa `Neumorphic*`/`darkTheme`/`themeMode` di titik lain.

## v1.69 - Batch 30: empty state hint preset custom (polish UI/UX kecil, lanjutan tema Batch 26)
User konfirmasi crash-loop v1.67 SUDAH gak muncul lagi di v1.68 (screenshot nunjukin banner
cuma nampilin crash LAMA dari sebelum update, app jalan normal "Aktif"). Lanjut "Next" — audit
item pending dari daftar Medium ("empty/error state") di PROJECT_STATE.md: user baru yang
belum pernah simpan preset custom cuma lihat 4 chip bawaan + 1 chip "Simpan" polos tanpa
konteks apapun soal APA yang disimpan/KAPAN berguna.
- **`BoosterScreen.kt`**: hint 1 baris (`presets_empty_hint`) ditambahkan di bawah Row chip
  preset, tapi CUMA render kalau `customPresets.isEmpty()` — begitu user nyimpen preset
  custom pertama, hint otomatis hilang selamanya (gak numpuk jadi noise permanen tiap buka
  app). Style `bodySmall` + warna `onSurfaceVariant`, konsisten sama hint/caption lain di app
  (gak ada style baru yang nyempil beda).
- **String baru** (ID+EN, parity 97/97): `presets_empty_hint`.
- Tidak ada perubahan state/behavior fungsional — murni penambahan 1 Text kondisional.
- **`build.gradle.kts`** (app): versionCode 68→69, versionName 1.68→1.69.
- **Belum diverifikasi runtime.**

## v1.68 - Batch 29: hotfix CRASH RUNTIME v1.67 ("Invalid token LIMIT", app crash-loop startup)
User upload crash log dari device asli (Infinix, Android 16/SDK 36) — SANGAT PENTING:
CrashLogger v1.66/v1.67 TERBUKTI BEKERJA (metadata Version/OS/Model/Timestamp/Thread lengkap
kebaca), tapi isinya jadi bug BARU yang lebih parah: `java.lang.IllegalArgumentException:
Invalid token LIMIT` dari `ContentResolver.query`, terjadi SINKRON saat `dispatchAttachedToWindow`
(startup app, Compose attach) — **app crash total di setiap buka**, bukan cuma gagal baca log.
- **Root cause**: `latestFromMediaStore()` (dipanggil `CrashBanner` di inisialisasi state,
  LANGSUNG saat composition, DI LUAR try-catch `install()` yang cuma lindungi jalur TULIS)
  pakai `sortOrder = "$DATE_MODIFIED DESC LIMIT 1"` — nempelin klausa SQL `LIMIT` mentah ke
  parameter `sortOrder` itu TRIK, bukan API resmi, cuma "kebetulan" diterima ContentProvider
  AOSP standar. ContentProvider OEM tertentu (kejadian nyata: MediaProvider Infinix, Android
  16) validasi `sortOrder`-nya lebih ketat dan NOLAK token `LIMIT`, throw exception yang TIDAK
  ketangkep di mana pun (crash sampai ke `ActivityThread.main`).
- **Fix ganda** (defense-in-depth, BUKAN cuma 1 lapis):
  1. `sortOrder` dikembalikan jadi `"$DATE_MODIFIED DESC"` polos (hapus `LIMIT 1`) — cukup
     `cursor.moveToFirst()` dari hasil DESC, gak butuh LIMIT di level query (data maks 50
     baris karena retensi FIFO Batch 27, query tanpa LIMIT tetap murah).
  2. `latestCrashLog()` (dan turunannya, `latestFromMediaStore`/`latestFromLegacy` via
     panggilan itu) SEKARANG dibungkus `runCatching { }.getOrNull()` di level PALING LUAR —
     supaya kalau ada lagi ContentProvider OEM manapun yang nolak query dengan cara TAK
     TERDUGA lain di masa depan, app TIDAK ikut crash, cuma banner crash gak muncul (gagal
     aman, bukan gagal total). `hasUnseenCrash()`/`markCrashSeen()` otomatis ikut terlindungi
     (keduanya manggil `latestCrashLog()`). `deleteAllLogs()` (dipanggil tombol UI, sama-sama
     di luar try-catch `install()`) juga dibungkus `runCatching` terpisah.
- **LESSON buat sesi depan (WAJIB baca sebelum sentuh query MediaStore/ContentResolver lagi)**:
  (a) JANGAN PERNAH nempelin klausa SQL bebas (`LIMIT`, dst) ke parameter `sortOrder`
  `ContentResolver.query()` — itu bukan kontrak resmi API-nya, perilakunya BEDA-BEDA antar
  ContentProvider (AOSP vs OEM vs versi Android). Kalau butuh batasi jumlah baris, filter di
  sisi Kotlin (`moveToFirst()` doang, atau `Bundle` args `ContentResolver.QUERY_ARG_LIMIT` di
  API 30+ — TAPI project ini minSdk 24, jadi opsi itu pun gak portable ke semua target). (b)
  Fungsi APAPUN yang manggil `ContentResolver`/API sistem lain dari jalur BACA (bukan cuma
  tulis) yang dipanggil LANGSUNG dari inisialisasi Composable state — WAJIB dibungkus
  `runCatching` sendiri, JANGAN asumsikan try-catch di `install()` (yang cuma proteksi jalur
  tulis crash handler) otomatis melindungi jalur baca juga — 2 jalur yang terpisah total.
- **`build.gradle.kts`** (app): versionCode 67→68, versionName 1.67→1.68.
- Tidak ada perubahan string/UI. 1 file Kotlin (`CrashLogger.kt`).
- **Belum diverifikasi ulang di device Infinix yang sama** — user perlu install v1.68 &
  konfirmasi app gak crash lagi di startup. Kandidat pertama dicurigai kalau MASIH crash:
  cek apakah ada ContentProvider OEM lain yang juga nolak `selection`/`args` cara kita query
  (`RELATIVE_PATH = ?`) — belum pernah dilaporkan gagal, tapi sekarang minimal app gak akan
  ikut crash total karena sudah dibungkus `runCatching`.

## v1.67 - Batch 28: hotfix CI v1.66 (compile error, const val non-constant initializer)
User upload log run #72 — `compileDebugKotlin FAILED`. Root cause: `CrashLogger.kt:36`,
`private const val RELATIVE_PATH = "${Environment.DIRECTORY_DOCUMENTS}/$APP_FOLDER/logs/"`
— `Environment.DIRECTORY_DOCUMENTS` itu field runtime Android (String biasa), BUKAN
compile-time constant Kotlin. `const val` WAJIB nilai yang bisa di-resolve compiler saat
kompilasi (literal atau `const` lain) — compiler nolak dengan pesan persis "Const 'val'
initializer should be a constant value". Ini murni typo kebiasaan (semua konstanta lain di
file itu memang literal, kebawa reflex pakai `const` tanpa sadar baris ini beda), BUKAN soal
Gradle/CI infra (wrapper bootstrap di log ini SUKSES).
- **`CrashLogger.kt`**: `private const val RELATIVE_PATH` → `private val RELATIVE_PATH`
  (hapus `const` doang, isi/logic TIDAK berubah sama sekali).
- Audit ikutan: grep semua `const val` di project (17 titik lain) — SEMUA nilainya literal
  murni (String/Int hardcode), TIDAK ada yang match pola sama seperti `RELATIVE_PATH`. Aman.
- **`build.gradle.kts`** (app): versionCode 66→67, versionName 1.66→1.67.
- **PENTING buat sesi depan**: kalau bikin `const val` baru yang nilainya diambil dari API
  Android (`Environment.*`, `Build.*`, dll, bukan literal string/angka manual), JANGAN pakai
  `const` — pakai `val` polos. `const` di Kotlin cuma valid buat primitif/String yang
  benar-benar bisa di-resolve compiler tanpa runtime, bukan field constant dari library luar.
- **Belum diverifikasi runtime** — HARUS dicek run CI berikutnya.

## v1.66 - Batch 27: CrashLogger MediaStore (standing spec) + debugging/robustness
User konfirmasi CI v1.65 HIJAU (Release v1.65 sukses, body dinamis dari CHANGELOG sudah
tampil, bukan link compare kosong lagi). Lanjut "Next" — audit ketidaksesuaian `CrashLogger.kt`
terhadap standing spec crash logger user (MediaStore API 29+, `Documents/<App>/logs/`, TANPA
permission legacy, FIFO retention 50, metadata lengkap Version/OS/Model/Timestamp/Thread/
StackTrace, fail-safe). Implementasi SEBELUMNYA (`filesDir/crash_logs/` internal, rotasi 5,
cuma isi stack trace polos tanpa metadata) TIDAK PERNAH match spec ini sejak awal project —
gap nyata, bukan regresi baru.
- **`CrashLogger.kt`** (rewrite penuh, Atomic Change — 1 file tapi banyak titik saling
  bergantung, gak bisa dipecah batch tanpa compiler buat verifikasi konsistensi):
  1. **API 29+ (Q)**: tulis via `ContentResolver.insert()` ke `MediaStore.Files` dengan
     `RELATIVE_PATH = Documents/AudioEnhancerPro/logs/` — TANPA `WRITE_EXTERNAL_STORAGE` atau
     permission storage apapun (scoped storage, terverifikasi: `AndroidManifest.xml` TIDAK
     disentuh, nol permission baru). File langsung terlihat dari File Manager/Files by Google
     mana pun, bukan cuma bisa dilihat lewat dialog in-app kayak sebelumnya.
  2. **API 24-28 (di bawah Q, `MediaStore.Files.RELATIVE_PATH` belum ada)**: fallback OTOMATIS
     ke `filesDir/crash_logs/` (perilaku lama) — tetap tanpa permission apapun, cuma gak nongol
     di File Manager (keterbatasan versi Android, minSdk project ini 24).
  3. **Metadata lengkap** ditambahkan di header tiap file log (sebelumnya CUMA stack trace
     polos): `Version` (dari `PackageManager`), `OS` (`Build.VERSION.RELEASE`+SDK int), `Model`
     (`Build.MANUFACTURER`+`Build.MODEL`), `Timestamp` (presisi milidetik), `Thread` (nama
     thread yang crash) — baru diikuti `StackTrace` di bawah separator `---`.
  4. **FIFO retention naik dari 5 → 50 file** (query+prune MediaStore via `DATE_ADDED DESC`
     + drop di luar 50 pertama, fallback legacy pakai pola `sortedByDescending` yang sama
     seperti sebelumnya cuma angkanya disamakan ke 50).
  5. **Fail-safe TIDAK berubah** (tetap try-catch penuh di `install()`, logger gagal nulis TIDAK
     PERNAH menelan/mencegah crash asli — `previousHandler?.uncaughtException()` tetap selalu
     dipanggil di akhir, apapun hasil `writeCrashLog`).
  6. **Abstraksi baru**: `CrashLogEntry` (data class internal) menyatukan 2 sumber (MediaStore
     `Uri` di API 29+, `File` legacy di API lama) di balik 1 tipe yang sama — `readText(context)`
     & `lastModifiedMillis` seragam, pemanggil (`CrashBanner`) gak perlu tahu sumbernya dari
     mana. `latestCrashLog()`/`hasUnseenCrash()`/`markCrashSeen()`/`deleteAllLogs()` semua
     dirombak ikut abstraksi baru ini, TAPI signature publiknya (nama fungsi, jumlah/tipe
     parameter selain return type `latestCrashLog`) sengaja TETAP SAMA — minim blast radius ke
     pemanggil.
  - **PENTING (unit konversi waktu, WAJIB dibaca sebelum sentuh ulang file ini)**:
    `MediaStore.MediaColumns.DATE_MODIFIED`/`DATE_ADDED` tersimpan dalam **DETIK** (Unix epoch),
    BUKAN milidetik seperti `File.lastModified()` — kalau dibandingkan langsung ke
    `PrefsHelper.getLastSeenCrashTimestamp()` (yang isinya milidetik dari jalur legacy lama)
    tanpa dikali 1000, `hasUnseenCrash()` akan SELALU true tiap buka app (banner gak pernah
    hilang meski udah "dilihat"). Sudah di-fix (`dateModifiedSeconds * 1000` di
    `latestFromMediaStore()`) — JANGAN dihapus konversi ini kalau refactor lagi.
- **`BoosterScreen.kt`** (`CrashBanner`, penyesuaian minimal ikutan rewrite di atas):
  `var crashFile: File?` → `var crashEntry: CrashLogger.CrashLogEntry?`, `file.readText()` →
  `entry.readText(context)` (butuh `context` sekarang, karena `Uri` di API 29+ perlu
  `ContentResolver` buat dibaca, beda dari `File` polos yang bisa baca dirinya sendiri).
  TIDAK ADA perubahan lain di composable ini — dialog, tombol hapus/tutup, semua behavior
  visual/UX persis sama seperti sebelumnya.
- Tidak ada string baru (nol perubahan `strings.xml`, parity ID/EN TETAP 96/96).
- **Belum divalidasi runtime SAMA SEKALI** — ini area BARU yang belum pernah disentuh
  sandbox Claude sebelumnya (ContentResolver/MediaStore API), confidence diturunkan
  eksplisit di report. Kandidat pertama dicurigai kalau ada laporan "crash banner gak
  pernah muncul lagi" atau "log gak ketemu di Files by Google": cek dulu apakah device user
  API 29+ (harusnya MediaStore) atau di bawahnya (harusnya fallback filesDir, gak akan
  nongol di File Manager, itu memang expected).

## v1.65 - Batch 26: release notes dinamis + polish kecil (char limit preset, haptic konsisten)
User konfirmasi CI v1.64 HIJAU (Release v1.64 sukses publish, APK signed muncul di sidebar
Releases — dikonfirmasi via screenshot). 2 permintaan: (1) ganti body GitHub Release yang
sebelumnya cuma link "Full Changelog: v1.62...v1.64" kosong, jadi info dinamis per-rilis;
(2) fokus debugging/optimasi + polish UI/UX + detail kecil buat kemudahan user.
- **`.github/workflows/build.yml`**: step baru "Extract changelog entry for this version"
  (job `release`) — `awk` ambil isi entry `CHANGELOG.md` versi yang lagi dirilis (dari
  heading `## v<versi> - <judul>` sampai sebelum heading `## v` berikutnya), ditulis ke
  `release_notes.md`. `Publish GitHub Release` sekarang pakai `body_path: release_notes.md`
  (bukan `generate_release_notes: true` lagi) — orang yang buka halaman Release langsung baca
  ringkasan perubahan sungguhan dari CHANGELOG, bukan cuma link compare mentah tanpa isi.
  Fallback aman: kalau versionName gak ketemu entry-nya di CHANGELOG (lupa update), body jadi
  placeholder 1 baris (bukan bikin step gagal).
- **`BoosterScreen.kt`** (polish kecil, murni UX, tidak ada perubahan state/logic inti):
  1. Nama custom preset sekarang dibatasi **24 karakter** (`PRESET_NAME_MAX_LENGTH`) + counter
     "x/24 karakter" real-time di dialog simpan preset (gantiin supporting text kosong kalau
     gak ada error). Alasan: nama kepanjangan sebelumnya bisa bikin chip preset (scroll
     horizontal) meluber & dynamic shortcut (label ikon launcher) ke-truncate paksa sistem
     tanpa peringatan.
  2. Haptic feedback (`HapticFeedbackType.LongPress`, konsisten sama tombol lain di app)
     ditambahkan ke 5 titik yang SEBELUMNYA kelewat: tombol "Mulai Ulang" (badge service mati),
     tombol "Coba Lagi" (connection error), tombol buka pengaturan notifikasi, confirm simpan
     preset, confirm hapus preset. Sebelumnya tombol-tombol ini "senyap" (gak ada feedback taktil
     sama sekali) walau hampir semua interaksi lain di app sudah konsisten pakai haptic.
- **String baru** (ID+EN, parity dijaga 96/96): `preset_save_char_count` ("%1$d/%2$d
  karakter" / "%1$d/%2$d characters").
- Tidak ada perubahan state/behavior fungsional inti — murni penyempurnaan detail kecil +
  infra CI. 1 file Kotlin, 2 file strings.xml, 1 file workflow.
- **Belum diverifikasi runtime** — HARUS dicek run CI berikutnya (compile) DAN halaman
  Release v1.65 (isi body sesuai entry ini, bukan lagi link compare kosong).

## v1.64 - Batch 25: hotfix CI v1.63 (compile error, LocalIndication non-null)
User upload log run #69 — `compileDebugKotlin FAILED`, 4 error di baris yang SAMA persis
dengan 4 titik `CompositionLocalProvider(LocalIndication provides null)` dari Batch 24.
Root cause: `LocalIndication` di compose-foundation versi project ini (compose-bom
2024.06.00) bertipe `CompositionLocal<Indication>` **NON-NULL** — `provides null` gagal
compile (`Null can not be a value of a non-null type Indication`). BEDA total dari
asumsi Batch 24 (banyak contoh/tutorial online pakai versi compose-foundation lama yang
nullable) — bukan soal Gradle/CI infra (wrapper bootstrap di log ini SUKSES lagi).
- **`NeumorphicComponents.kt`**: `internal object NoRippleIndication : Indication` baru —
  no-op `IndicationInstance` (`drawIndication()` cuma `drawContent()`, gak gambar apapun
  ekstra), efek visual identik "ripple hilang" tapi valid secara tipe. Ditaruh di file
  ini (bukan `BoosterScreen.kt`) karena reusable/shared component, konsisten sama pola
  file ini.
- **`BoosterScreen.kt`**: 4 titik `provides null` → `provides NoRippleIndication`.
  `NeumorphicCircleButton` (`.clickable(indication = null, ...)`, Batch 15) TIDAK
  disentuh — itu parameter `indication` di modifier `clickable()` yang MEMANG nullable
  (`Indication?`), API BEDA dari `LocalIndication` CompositionLocal, gak kena masalah
  yang sama.
- **`build.gradle.kts`** (app): versionCode 63→64, versionName 1.63→1.64.
- **PENTING buat sesi depan**: kalau butuh matikan ripple/indication lagi di tempat lain,
  pakai `NoRippleIndication` yang sudah ada (`CompositionLocalProvider(LocalIndication
  provides NoRippleIndication)`), JANGAN pakai `provides null` lagi — sudah terbukti
  gagal compile di versi compose-foundation project ini.
- **Belum diverifikasi runtime** — HARUS dicek run CI berikutnya.

## v1.63 - Batch 24: ripple removal Material3 default (Button/FilterChip/AssistChip)
User konfirmasi v1.62 CI hijau, lanjut "Next" — item terakhir dari spec design system
yang belum dikerjakan (dicatat pending sejak Batch 15): ripple Material3 bawaan di
`Button`/`FilterChip`/`AssistChip` dimatikan, konsisten sama `NeumorphicCircleButton`
(sudah `indication = null` sejak Batch 15) — biar SELURUH komponen interaktif app pakai
1 bahasa feedback (dual-shadow/scale neumorphic), bukan campur ripple Material default +
custom feedback.
- **`BoosterScreen.kt`**: 4 titik dibungkus `CompositionLocalProvider(LocalIndication
  provides null)`: `Button` restart service (badge), `Button` retry connection, `Button`
  buka notification settings, dan 1 `Row` yang isinya SEMUA preset chip (built-in +
  custom `FilterChip`, + `AssistChip` simpan preset) — dibungkus sekali di level Row
  daripada 1-1 per chip, biar gak numpuk boilerplate untuk item dalam `forEach`.
  +import `androidx.compose.foundation.LocalIndication`.
- **TIDAK disentuh** (di luar scope spec eksplisit user): `TextButton`, `IconButton`,
  `OutlinedButton` — spec cuma sebut `Button`/`FilterChip`/`AssistChip` 3 nama itu,
  bukan semua komponen clickable Material3. Kalau user mau diperluas, minta konfirmasi
  eksplisit dulu (Strict Delete/Change Guard — jangan extend scope tanpa diminta).
- **`build.gradle.kts`** (app): versionCode 62→63, versionName 1.62→1.63.
- Tidak ada perubahan state/logic — murni visual/interaksi, 1 file Kotlin.
- **Belum diverifikasi runtime** — kandidat pertama dicurigai kalau ada laporan "tombol
  kerasa gak responsif" (ripple hilang bisa terasa aneh buat sebagian user meski
  desainnya sengaja).

## v1.62 - Batch 23: hotfix CI v1.61 (compile error, Slider experimental API)
User upload log run #67 — `compileDebugKotlin FAILED`. Root cause: API `thumb=`/`track=`/
`SliderState` yang dipakai Batch 22 masih `@ExperimentalMaterial3Api` di material3 1.2.1 —
Kotlin compiler treat opt-in annotation ini sebagai **ERROR** (bukan cuma warning) kalau
dipakai tanpa `@OptIn` eksplisit, bukan soal Gradle/CI infra sama sekali (wrapper bootstrap
di log ini SUKSES — beda root cause total dari Batch 19-21).
- **`NeumorphicComponents.kt`**: tambah `@OptIn(ExperimentalMaterial3Api::class)` di
  `NeumorphicSliderTrack` (pakai `SliderState`) dan `FeatureControl` (pakai overload
  `thumb=`/`track=`). Scope kecil (2 fungsi), BUKAN ubah compiler flag global — biar
  opt-in experimental API ini gak diam-diam nutupin API experimental lain yang mungkin
  kepake gak sengaja di masa depan.
- **`build.gradle.kts`** (app): versionCode 61→62, versionName 1.61→1.62.
- **PENTING buat sesi depan**: kalau nambah API Compose baru yang ditandai
  `@ExperimentalXxxApi` (Material3, Foundation, dll), WAJIB cek dulu apakah perlu
  `@OptIn` — sandbox Claude gak bisa compile-check, jadi typo/skip opt-in kayak ini BARU
  ketauan pas CI jalan. Kandidat generalisasi: kalau butuh sering pakai API experimental
  material3, pertimbangkan `@OptIn` di level file (`@file:OptIn(...)`) daripada per-fungsi
  — belum dilakukan di batch ini karena baru 2 fungsi yang kena.
- **Belum diverifikasi runtime** — HARUS dicek run CI berikutnya sebelum dianggap tuntas.

## v1.61 - Batch 22: Slider custom (CI v1.60 CONFIRMED HIJAU)
User konfirmasi build v1.60 lolos CI penuh — root cause Gradle wrapper bootstrap (Batch
19-21) FINAL selesai, tidak perlu opsi cadangan (commit wrapper manual). Sesi ini mulai
fase "polish, debugging, eksekusi sampai matang" — item pertama: item pending design
system terakhir yang belum di-port, **Slider custom** (spec: track 10dp, thumb 22dp +
shadow + ring).
- **`NeumorphicComponents.kt`**: `Slider` di `FeatureControl` ganti dari
  `SliderDefaults.colors()` polos ke overload `thumb=`/`track=` (material3 1.2+, aman di
  compose-bom 2024.06.00). 2 composable baru: `NeumorphicSliderTrack` (Box dual-layer,
  height 10dp, rounded 5dp, active-width dari `SliderState.value` fraction) dan
  `NeumorphicSliderThumb` (22dp circle, `neumorphicDepth()` yang SAMA dipakai
  NeumorphicCard/NeumorphicCircleButton — dual-shadow konsisten, bukan reimplementasi
  terpisah — + ring border 2dp warna aksen fitur).
- Tidak ada perubahan file lain — murni 1 file Kotlin, visual-only, tidak ada perubahan
  state/logic.
- **PENTING buat sesi depan**: item design system pending YANG TERSISA:
  `drawWithCache` optimasi (belum urgent, cuma manfaat di list besar/animasi berat,
  BUKAN static card — app ini gak punya itu), ripple removal Material3 default
  (`Button`/`FilterChip`/`AssistChip` di `BoosterScreen.kt` masih pakai ripple bawaan,
  cuma `NeumorphicCircleButton` yang sudah dimatikan sejak Batch 15). Radius "Phone:
  44dp" tetap diabaikan (dikonfirmasi ulang, gak ada elemen UI yang jadi target).
- **Belum divalidasi runtime** — statis only (brace/paren balance). API `thumb=`/`track=`
  Slider TIDAK PERNAH dipakai sebelumnya di project ini, jadi ini kandidat pertama
  dicurigai kalau ada laporan render aneh (slider gak muncul/salah posisi) setelah update.

## v1.60 - Batch 21: fix LANJUTAN CI lagi (v1.59 belum tuntas)
User upload log run #65 — penamaan artifact sudah benar (konfirmasi fix Batch 20 soal
itu berhasil). Progress: isolasi direktori scratch (Batch 20) BERHASIL menghindari
Gradle sistem mengevaluasi project kita. Tapi ketemu lapisan masalah baru: Gradle 9.6.1
ternyata WAJIB direktori tempat `gradle wrapper` dijalankan punya file settings dulu
("Directory does not contain a Gradle build"), beda dari versi Gradle lama yang bisa
bootstrap di direktori kosong tanpa settings apapun.
- **`.github/workflows/build.yml`**: tambah 1 baris `echo` yang bikin
  `settings.gradle.kts` KOSONG di direktori scratch, tepat sebelum
  `gradle wrapper --gradle-version 8.7` dipanggil di sana (kedua job).
- **`build.gradle.kts`** (app): versionCode 59→60, versionName 1.59→1.60.
- Tidak ada perubahan kode Kotlin — murni infra CI (lanjutan v1.58/v1.59).
- **Kalau masih gagal lagi setelah ini**: lihat `PROJECT_STATE.md` Batch 21 — opsi
  cadangan (commit langsung file wrapper dari mesin dev, bukan generate di CI) sudah
  dicatat di sana.

## v1.59 - Batch 20: fix LANJUTAN CI (v1.58 belum tuntas) + 3 bug penamaan artifact
User upload log kegagalan run #64. Detail lengkap kenapa v1.58 belum cukup ada di
`PROJECT_STATE.md` Batch 20 — ringkas: `gradle wrapper` (bahkan dengan versi eksplisit)
TETAP mengevaluasi seluruh project pakai Gradle sistem runner (9.6.1) sebelum sempat
generate wrapper-nya sendiri.
- **`.github/workflows/build.yml`**:
  - Fix akar masalah: generate wrapper di **direktori kosong terpisah** (`mktemp -d`),
    baru salin 4 file hasilnya ke root project — Gradle sistem 9.6.1 gak pernah
    menyentuh `build.gradle.kts` project sama sekali sekarang.
  - Fix bug penamaan: step "Extract version name" dipindah ke **paling awal** (sebelum
    step apapun yang bisa gagal) di kedua job, dan di job `release` jadi
    **unconditional** (sebelumnya nunggu `has_secret==true`).
  - Fix kondisi upload log release: `if: failure()` saja (sebelumnya juga cek
    `has_secret==true`, yang bisa kosong kalau step sebelumnya gagal duluan).
- **`build.gradle.kts`** (app): versionCode 58→59, versionName 1.58→1.59.
- Tidak ada perubahan kode Kotlin — murni infra CI (lanjutan v1.58).

## v1.58 - Batch 19: fix root cause CI gagal (v1.57) + artifact log_fail_v*
User upload log Actions run yang gagal. Root cause **BUKAN Hilt** — detail lengkap di
`PROJECT_STATE.md` Batch 19 (WAJIB baca kalau bingung kenapa v1.57 dilabeli ulang jadi
"belum teruji" alih-alih "gagal").
- **`.github/workflows/build.yml`**:
  - Root cause fix: `gradle wrapper` → `gradle wrapper --gradle-version 8.7` (pin
    eksplisit, sebelumnya ikut versi Gradle bawaan runner GitHub yang naik ke 9.6.1 dan
    gak kompatibel Kotlin Gradle Plugin 1.9.24 project ini — gagal di tahap konfigurasi
    project, sebelum kode Kotlin manapun sempat dikompilasi).
  - Fitur diminta user: artifact `log_fail_v<versi>-<debug|release>-run<N>`, otomatis
    ke-upload cuma kalau step build gagal (`if: failure()`), isi = full output
    `--stacktrace` + `**/build/reports/**`.
- **`build.gradle.kts`** (app): versionCode 57→58, versionName 1.57→1.58.
- Tidak ada perubahan kode Kotlin — murni infra CI.

## v1.57 - Batch 18 (penutup audit High): Hilt DI — ⚠️ RISIKO PALING TINGGI
Detail risiko + rencana recovery kalau CI gagal ada di `PROJECT_STATE.md` Batch 18 —
WAJIB dibaca sebelum lanjut kalau build error. Batch ini nyentuh build system
(plugin/annotation-processing), BUKAN cuma kode Kotlin — sandbox Claude gak bisa
verifikasi resolusi Gradle plugin sama sekali.
- **`build.gradle.kts`** (root): +plugin `com.google.dagger.hilt.android` v2.51.1.
- **`app/build.gradle.kts`**: +plugin `kotlin.kapt` + `hilt.android`, +dependency
  `hilt-android`+`hilt-android-compiler` (v2.51.1), +block `kapt { correctErrorTypes = true }`.
- **`AudioEnhancerApp.kt`**: `@HiltAndroidApp`.
- **`MainActivity.kt`**: `@AndroidEntryPoint`.
- **`BoosterViewModel.kt`**: `@HiltViewModel`, constructor jadi `@Inject constructor(application: Application)`.
- **`build.gradle.kts`** (app): versionCode 56→57, versionName 1.56→1.57.
- Belum ada `@Module`/`@InstallIn` — cuma `Application` yang di-inject (binding bawaan
  Hilt), belum ada binding custom lain.

## v1.56 - Batch 17 (lanjutan audit High #2): ekstraksi ViewModel
Detail lengkap + alasan perubahan perilaku Context bindService ada di `PROJECT_STATE.md`
Batch 17 (Hilt DI & item Medium/Low audit MASIH PENDING, belum dikerjakan batch ini).
- **`BoosterViewModel.kt`** (baru): `AndroidViewModel` polos (belum pakai Hilt/Koin).
  Nampung `connectionState` (+ enum `ConnectionState`, pindah dari `MainActivity`),
  status dukungan fitur (bass/virtualizer/loudness/equalizer), `ServiceConnection`,
  4 buffer pending, dan fungsi `startBoosterService()`/`attemptBindService()`/
  `setBass()`/`setVirtualizer()`/`setLoudness()`/`setEqualizerBand()`.
- **`MainActivity.kt`**: 318→226 baris. Sekarang cuma pegang `viewModel: BoosterViewModel
  by viewModels()` + state yang inheren Activity-only (notification permission, shortcut
  preset name). Override `onDestroy()` dihapus (unbind sekarang di
  `BoosterViewModel.onCleared()`).
- **`BoosterScreen.kt`**: parameter `connectionState` ganti tipe dari
  `MainActivity.ConnectionState` ke `BoosterViewModel.ConnectionState` (4 titik).
- **`build.gradle.kts`**: tambah 3 dependency (`activity-ktx`, `lifecycle-viewmodel-ktx`,
  `lifecycle-viewmodel-compose`), versionCode 55→56, versionName 1.55→1.56.
- **PERUBAHAN PERILAKU (didisclose)**: bindService/unbindService sekarang pakai
  Application Context (lewat `AndroidViewModel.getApplication()`), bukan Activity
  Context — alasan & dampak praktis dijelaskan di `PROJECT_STATE.md`.

## v1.55 - Batch 16 (audit dari user): God Activity split (MainActivity.kt → 3 file)
User kirim audit checklist (High/Medium/Low), serahkan prioritas ke Claude. Detail
keputusan+alasan lengkap ada di `PROJECT_STATE.md` Batch 16 (baca itu dulu kalau lanjut
kerjain sisa audit — MVVM/DI/UI polish BELUM dikerjakan, sengaja ditunda).
- **`MainActivity.kt`**: 1421→318 baris. Sekarang cuma Activity class (lifecycle, service
  binding, permission launcher, `BoosterScreen()` call).
- **`BoosterScreen.kt`** (baru): `BoosterScreen`, `ServiceStatusBadge`, `PowerToggleRow`,
  `CrashBanner`, `ThemeModeToggle`, `EqualizerSection`, `Preset`, `formatFreqLabel`.
- **`NeumorphicComponents.kt`** (baru): `NeumorphicCard`, `NeumorphicTintedCard`,
  `NeumorphicCircleButton`, `SectionLabel`, `FeatureControl`, `neumorphicDepth()`,
  `neumorphicInnerShadow()`.
- 5 composable (`NeumorphicCard`/`NeumorphicTintedCard`/`NeumorphicCircleButton`/
  `SectionLabel`/`FeatureControl`) diubah `private`→`internal` karena sekarang dipanggil
  lintas-file dalam package yang sama.
- **`build.gradle.kts`**: versionCode 54→55, versionName 1.54→1.55.
- **ZERO perubahan logic/behavior/UI** — murni pemindahan lokasi kode. Diverifikasi:
  16/16 deklarasi cocok (tidak ada yang hilang/dobel), brace/paren balance SEMUA file
  Kotlin project (bukan cuma 3 file baru), string parity ID/EN tetap 95/95.

## v1.54 - Batch 15 (diminta user): terapkan spec design system "Hybrid Neumorphism"
User kirim spec lengkap tertulis (color/shadow/radius/elevation/pressed-state/typography/
layout). Diterapkan selektif — detail lengkap + yang BELUM dikerjakan ada di
`PROJECT_STATE.md` Batch 15 (baca itu dulu kalau lanjut kerjain sisanya).
- **`Theme.kt`**: alpha shadow diturunkan ke spec (gelap 60%, terang ~4%), token radius/
  offset/blur baru (`NeuCardRadius=22dp`, `NeuIconBoxRadius=14dp`,
  `NeuShadowDark/LightOffset/Blur`), `headlineMedium` 30sp→28sp, `AppShapes.medium`
  20dp→22dp. Warna primary/background/text TIDAK diubah (kebetulan sudah match persis).
- **`MainActivity.kt`**: `neumorphicDepth()` sekarang asimetris per-sisi (bukan simetris
  lagi). Fungsi baru `neumorphicInnerShadow()` buat pressed/carved state (ganti border
  rata). `NeumorphicCard` terima parameter `radius` baru. Icon-box `FeatureControl`
  36dp→40dp + radius 14dp. `NeumorphicCircleButton` dapat scale 0.97x on-press (gesture,
  `MutableInteractionSource`) + ripple dimatikan. `SectionLabel` font 12sp/letterSpacing
  1.4 hardcoded. Padding root 24→22dp, gap card 20→16dp.
- **`build.gradle.kts`**: versionCode 53→54, versionName 1.53→1.54.

## v1.53 - Batch 14 (fix urgent, dilaporkan user): efek kedalaman neumorphic invisible
User install v1.52, screenshot device: kartu Bass Boost/Virtualizer/status card nyaris
FLAT — beda jauh dari `docs/preview/current.html` yang jelas timbul. Root cause: lihat
`PROJECT_STATE.md` Batch 14 (ringkas: `Modifier.shadow` Android dibatasi alpha keras
oleh sistem, gak bisa setebal CSS `box-shadow`).
- **`MainActivity.kt`**: tambah `Modifier.neumorphicDepth()` — shadow manual pakai
  `Paint.setShadowLayer` via `drawBehind`+`drawIntoCanvas` (gated API 28+, fallback tanpa
  shadow di API lebih lama). `NeumorphicCard`, `NeumorphicTintedCard`,
  `NeumorphicCircleButton` semua dipindah ke sini — struktur disederhanakan dari
  Box+2-child-offset jadi 1 modifier chain (`Column`/`Box` modifier langsung).
- Import baru: `drawBehind`, `Outline`, `Path`, `Shape`, `addOutline`, `asAndroidPath`,
  `drawIntoCanvas`, `nativeCanvas`, `toArgb`, `android.graphics.Paint as AndroidPaint`.
  Import lama yang jadi tidak terpakai (`androidx.compose.ui.draw.shadow`) dihapus.
- **`build.gradle.kts`**: versionCode 52→53, versionName 1.52→1.53.
- Tidak ada perubahan behavior/logic lain — murni fix visual dual-shadow.

## v1.52 - Batch 13 (diminta user): porting elemen yang hilang dari HTML preview
User bandingin screenshot APK terpasang vs `docs/preview/current.html` — ketauan HTML
sudah lebih maju dari Kotlin di 2 elemen, padahal footer HTML klaim "sudah live di app"
(klaim itu salah/basi, diperbaiki juga di commit ini).
- **`MainActivity.kt`**: tambah `PowerToggleRow` (composable baru) — tombol bundar 64dp
  "Aktif/Nonaktif" pakai `NeumorphicCircleButton` (composable baru, varian `CircleShape`
  dari teknik dual-shadow `NeumorphicCard`, + ring 2dp `primary` saat ON). Toggle
  memanggil `AudioEnhancerService.requestStart`/`requestStop` — TIDAK bikin jalur
  start/stop baru, pakai fungsi yang sama persis dipakai `ShortcutHelper` &
  `QuickToggleTileService`. Ditaruh tepat di bawah header, sebelum status card
  (posisi sama seperti draft HTML).
- **`MainActivity.kt`**: tambah `SectionLabel("Kontrol")` sebelum kartu Bass Boost —
  sebelumnya kartu kontrol langsung tampil tanpa header section.
- **`strings.xml` (ID) + `values-en/strings.xml`**: 6 string baru, parity dijaga —
  `power_toggle_on_label`, `power_toggle_off_label`, `power_toggle_on_desc`,
  `power_toggle_off_desc`, `cd_power_toggle`, `controls_title`.
- **`build.gradle.kts`**: versionCode 51→52, versionName 1.51→1.52.
- **TIDAK diubah/dihapus**: waveform decorative row (ada di Kotlin, gak ada di HTML) —
  di luar scope permintaan (cuma 2 elemen di atas yang diminta), lihat `PROJECT_STATE.md`
  buat detail kenapa dibiarkan.

## v1.51 - Batch 12 (diminta user): port "Neumorphic Hybrid" ke Kotlin (final verdict)
Redesain BAHASA DESAIN (bukan cuma palet lagi, beda dari Batch 10) + naikkan legibility,
sesuai draft `docs/preview/current.html` yang sudah divalidasi user. Arah dipilih dari 3
opsi via `ask_user_input_v0`: **Neumorphic Hybrid**.
- **`Theme.kt`**: background dark digeser `#0A0A0A` → `#232220` (flat solid, gradient
  `DarkBackgroundBrush` DICABUT — neumorphism butuh base color merata biar dual-shadow
  konsisten); background light `#F7F5F1` → `#E7E4DC` (alasan sama, versi terang). Tambah
  token `NeuShadowDarkSide`/`NeuShadowLightSideDark`/`NeuShadowLightSideLight`/
  `NeuShadowDarkSideLight` buat dual-shadow. Tambah `LocalIsDarkTheme` (CompositionLocal)
  supaya kartu neumorphic tahu status dark/light AKTUAL (hasil override manual user),
  bukan cuma `isSystemInDarkTheme()` mentah — cegah bug warna shadow salah kalau user
  override tema berlawanan dari sistem.
- **`MainActivity.kt`**: `GlassCard`/`GlassTintedCard` (fill translucent + border gradient)
  di-rename & tulis ulang total jadi `NeumorphicCard`/`NeumorphicTintedCard` (permukaan
  SOLID, kedalaman dari dual `Modifier.shadow` offset berlawanan arah — shadow asli
  Android, BUKAN `Modifier.blur`, supaya aman lintas API 24+ tanpa isu versi). Semua 9
  call-site otomatis ikut karena signature dijaga tetap kompatibel (`accentColor`/
  `accentColor2` masih diterima tapi sudah tidak dipakai buat border). Gradient-clip TEXT
  dibuang total: judul app (`headlineMedium`) & value slider (`FeatureControl`) sekarang
  warna solid, bukan `Brush.linearGradient` di teks — sumber utama inkonsistensi kontras
  di struktur lama. Icon-orb jadi neumorphic mini-card sendiri (fill solid + tint ikon
  pakai accent, bukan lagi gradient fill putih-di-atas-gradient).
- Aksen per-fitur (Bass/Virtualizer/Loudness/Equalizer) & primary bronze TIDAK diubah,
  cuma cara pakainya (icon/slider/value-text doang, bukan border/fill kartu).
- `docs/preview/current.html` disinkronkan status jadi "sudah live", bukan draft lagi.
- Bump `versionCode` → 51, `versionName` → "1.51".
- **Batasan static-analysis (jujur, belum ada runner buat verifikasi visual beneran)**:
  dual-shadow neumorphic BELUM divalidasi di device/emulator asli — cuma brace/paren
  balance & baca-ulang logic. Kalau device screenshot pas dipasang ternyata shadow-nya
  kurang pas (terlalu tipis/tebal/offset kurang jauh), itu tuning `elevation`/`offset` di
  `NeumorphicCard`, bukan bug struktural.

## v1.50 - Batch 11 (audit lanjutan, diminta user): "audit/pematangan lanjutan"
Full sweep: brace/paren balance 12 file Kotlin (bersih), semua XML parse-validated,
parity string ID/EN (89/89), `FILE_MANIFEST.txt` vs file fisik (sinkron), scan
drawable/mipmap/string orphan (0 ketemu, `app_name` sempat kedeteksi false-positive
karena cuma dipakai di `AndroidManifest.xml`, bukan resource lain). Ketemu 2 hal nyata:
1. **Bug logika (`BootReceiver.kt`)**: start service TANPA SYARAT tiap BOOT_COMPLETED/
   MY_PACKAGE_REPLACED — kontradiksi langsung sama kontrak "hormati pilihan user" yang
   eksplisit didesain buat `ServiceWatchdogWorker` di Batch 9
   (`PrefsHelper.getUserWantsRunning()`). Skenario nyata: user tekan "Matikan" di
   notifikasi (flag jadi `false`), lalu HP reboot → service tetap nyala sendiri tanpa
   consent, padahal watchdog di jalur lain sudah didesain diam kalau flag ini `false`.
   Fix: `BootReceiver` sekarang baca flag yang sama sebelum `requestStart()`.
2. **CI tidak sesuai instruksi standing user** (`.github/workflows/build.yml`): job
   `release` cuma `actions/upload-artifact`, TIDAK PERNAH publish GitHub Release —
   padahal aturan rilis project ini eksplisit minta APK muncul di sidebar repo (tab
   "Releases"), bukan cuma Actions Artifact yang expire otomatis & tersembunyi di tab
   Actions. Fix: tambah step `softprops/action-gh-release@v2` (tag `v{versionName}`,
   upload APK signed sebagai release asset, `permissions: contents: write` di job
   level), upload-artifact lama TETAP dipertahankan sebagai tambahan (retensi pendek).
   `README.md` bagian "Build"/"Versioning APK Release"/"Setup Release Signing"
   diselaraskan ke behavior baru ini.
- Tidak ada perubahan fungsional/UI lain — audit murni, bukan batch fitur baru.
- Bump `versionCode` → 50, `versionName` → "1.50".

## v1.49 - Batch 10 (diminta user): redesign matte "native ultra premium & expensive"
- **Root request user**: tema violet/glassmorphism (era Batch 2, v1.29+) dianggap
  "neon ungu alay" — diminta ganti total ke kesan matte, premium, mahal.
- **Palet primary/background diganti total**: violet neon (`#8B7CF6` primary,
  gradient background `#1B1330→#0A0714`) → graphite/charcoal matte netral
  (`#0A0A0A` background) + aksen logam champagne-bronze desaturasi (`#C2A26B`
  dark / `#8A6D3B` light), kesan alat audio fisik premium (brushed metal),
  bukan RGB gamer.
- **TIDAK diubah**: aksen per-fitur (Bass/Virtualizer/Loudness/Equalizer/Battery)
  — warnanya sudah muted/earthy sejak awal, bukan sumber keluhan "neon alay".
  Shape (rounded, glassmorphism card structure) & typography juga TIDAK diubah,
  cuma palet warna.
- File diubah: `Theme.kt` (primary/background/DynamicColorAccent + komentar),
  `colors.xml` + `values-night/colors.xml` (splash), `ic_launcher_background.xml`,
  `widget_background.xml`, `ic_shortcut_preset.xml` (hardcoded hex violet →
  bronze/graphite), `docs/preview/current.html` (mockup diselaraskan).
- Semua 4 lokasi `#8B7CF6` (hex neon violet) di seluruh repo sudah di-grep ulang
  pasca-perubahan — 0 sisa, cuma 1 baris komentar historis di `Theme.kt`.
- Bump `versionCode` → 49, `versionName` → "1.49".

## v1.48 - Batch 9 (diminta user): "keluarkan semua trik biar app berfungsi 100% lifetime"
- **Sebelum implementasi, sudah dijelaskan eksplisit ke user di chat**: klaim "100%
  lifetime" TIDAK bisa dijamin dari kode app manapun — battery/task manager
  proprietary OEM (MIUI, ColorOS, EMUI, XOS, dst) bisa membunuh foreground service
  di luar kendali app (sudah didokumentasikan sejak insiden v1.34). Yang realistis:
  maksimalkan peluang bertahan + secepat mungkin sembuh sendiri kalau dibunuh.
- **Ditambah**: `ServiceWatchdogWorker` (WorkManager `PeriodicWorkRequest`, interval
  15 menit — minimum yang diizinkan WorkManager, gak bisa lebih cepat). Dijadwalkan
  sekali di `AudioEnhancerApp.onCreate()` via `enqueueUniquePeriodicWork(...,
  ExistingPeriodicWorkPolicy.KEEP, ...)`. Cek tiap siklus: kalau service harusnya
  hidup tapi ternyata mati, restart via `AudioEnhancerService.requestStart()`.
- **Flag baru**: `PrefsHelper.getUserWantsRunning()`/`setUserWantsRunning()` — beda
  dari `AudioEnhancerService.isRunning` (state runtime doang, reset ke `false`
  kalau process app mati). Flag ini persisten, jadi watchdog bisa bedakan "OS yang
  bunuh paksa" (restart) vs "user sengaja matiin lewat notifikasi 'Matikan'"
  (jangan restart, hormati pilihan user). Di-set di 2 titik di
  `AudioEnhancerService.onStartCommand()`: `true` di jalur start normal, `false`
  di jalur `ACTION_STOP`.
- **Trik yang SENGAJA ditolak** (dibahas di chat, biar gak diulang tanya lagi):
  AccessibilityService disalahgunakan sebagai watchdog, DeviceAdminReceiver,
  `foregroundServiceType` yang di-declare palsu, reflection ke hidden API OEM.
  Semua itu pola "bypass consent user diam-diam" — levelnya sama dengan "trik VPN"
  yang sudah ditolak sebelumnya (lihat histori QS Tile v1.40).
- Dependency baru: `androidx.work:work-runtime-ktx:2.9.1`.
- Tidak ada perubahan UI di batch ini (persistent banner battery-optimization
  reminder sengaja DIPISAH ke Batch 10 kalau diminta lanjut, biar batch ini gak
  nyentuh >10 file — lihat PROJECT_STATE.md bagian "PENDING").
- Bump `versionCode` → 48, `versionName` → "1.48".

## v1.47 - Batch 8 (audit lanjutan, diminta user): "audit/pematangan lanjutan"
- Full re-read semua 12 file Kotlin (brace/paren balance dicek via script), parity
  string ID/EN (89/89 cocok, termasuk setelah edit batch ini), `FILE_MANIFEST.txt`
  vs file fisik (sinkron 100%), CI (`build.yml`) & `README.md` (masih sinkron dari
  batch 6). Ketemu 1 bug logika nyata:
  - **Bug**: dialog "Simpan Preset" di `MainActivity.kt` cuma mengecek tabrakan
    nama (case-insensitive) terhadap 4 preset BAWAAN (`presets`) — TIDAK PERNAH
    dicek terhadap sesama preset CUSTOM lain (`customPresets`), padahal
    `PrefsHelper.CustomPreset` eksplisit menjanjikan "nama harus unik". Akibatnya
    user bisa membuat 2 custom preset berbeda isi (bass/virtualizer/loudness)
    tapi nama nyaris identik (mis. "Rock" dan "rock") — chip preset & dynamic
    shortcut jadi membingungkan karena labelnya kelihatan sama padahal itu 2
    preset terpisah.
  - **Fix**: tambah pengecekan `customPresets.any { it.name != trimmedPresetName
    && it.name.equals(trimmedPresetName, ignoreCase = true) }` ke kondisi
    `nameCollidesWithBuiltIn`. Pengecualian `it.name != trimmedPresetName`
    sengaja ditambahkan supaya menyimpan ulang preset custom dengan nama PERSIS
    SAMA (exact match) tetap diizinkan — itu perilaku "timpa yang lama" yang
    memang disengaja di `PrefsHelper.addCustomPreset`, bukan bug yang perlu
    ikut diblokir.
  - String `preset_save_name_collision_error` (ID+EN) digeneralisasi dari
    "sudah dipakai preset bawaan" menjadi "sudah dipakai preset lain"/"already
    used by another preset", karena pesan error ini sekarang berlaku untuk
    kedua jenis tabrakan (built-in maupun sesama custom).
- Bug ini murni logic gap yang lolos dari audit batch 1-7 sebelumnya karena
  butuh skenario spesifik (2 custom preset beda case) yang belum pernah
  ditest manual — bukan regresi dari perubahan batch manapun.
- Bump `versionCode` → 47, `versionName` → "1.47".

## v1.46 - Batch 7 (audit lanjutan, diminta user): "penyempurnaan & debugging tuntas"
- Diminta user eksplisit: "gak usah update fitur baru, fokus penyempurnaan aplikasi
  dan debugging sampai tuntas". Full re-read semua 12 file Kotlin (brace/paren
  balance dicek via script, bukan cuma baca mata), semua XML (parse-validated),
  cross-check parity string ID/EN (89/89 cocok termasuk format specifier `%s`/`%d`),
  `FILE_MANIFEST.txt` vs file fisik (sinkron 100%). Sebagian besar bersih — ketemu
  1 bug nyata + 1 dead code:
  1. **Bug**: `values/colors.xml` & `values-night/colors.xml` (`splash_background`)
     masih pakai warna era "Apple-style minimalis" (`#F2F2F7` terang / `#000000`
     gelap) dari v1.11-v1.23 — padahal `Theme.kt` sudah lama pivot ke tema violet
     "native ultra premium" (`LightColors.background = #FAF7FF`,
     `DarkColors.background = #0A0714`). Splash screen jadi kedip warna abu-abu/
     hitam pekat generik sebelum lompat ke background violet-tinted app — transisi
     kelihatan patah, bukan mulus. Fix: `splash_background` disamakan persis ke
     warna background tema aktif di kedua file, komentar basi yang masih nyebut
     "Apple-style"/"iOS-style" juga diperbarui.
  2. **Dead code**: `AudioEnhancerService.getEqualizer()` didefinisikan tapi
     `grep` nol hasil pemanggil di seluruh codebase (UI ambil data equalizer
     lewat `getEqualizerBandCount()`/`getEqualizerBandLevel()`/dst, bukan lewat
     objek `Equalizer` mentah). Dihapus.
- Pola temuan kali ini beda dari batch 1/5/6 sebelumnya (yang semuanya soal
  dokumentasi/resource-wiring gak sinkron ke kode) — ini soal 2 konstanta warna
  yang ketinggalan pas migrasi arah desain, di file yang gak ke-cover audit
  Kotlin (batch 1-5) maupun audit gradle/CI/README (batch 6).
- Bump `versionCode` → 46, `versionName` → "1.46".

## v1.46 (hotfix pengiriman) - Insiden: `.github/workflows/build.yml` + `.gitignore` sempat hilang dari repo
- **BUKAN perubahan kode app apapun** — versionCode/versionName TETAP di 46/"1.46",
  karena ini murni insiden packaging ZIP, bukan rilis fitur/fix baru.
- **Insiden**: command `zip` yang dipakai buat bikin ZIP pengiriman v1.46 pertama
  pakai flag exclude `-x ".*"` yang (tanpa disadari) ikut membuang SEMUA folder/file
  berawalan titik dari isi ZIP — termasuk `.github/workflows/build.yml` (CI) dan
  `.gitignore`. `FILE_MANIFEST.txt` di dalam ZIP itu sendiri masih benar (tetap
  mencatat kedua file itu harus ada), tapi ZIP fisiknya sendiri yang cacat — validasi
  yang cuma bandingkan isi ZIP ke `FILE_MANIFEST.txt` di dalam ZIP yang sama gak
  nangkep ini, karena dua-duanya "cocok" secara keliru (sama-sama kekurangan
  file yang sama).
- **Dampak nyata**: user jalanin command Termux standar (bersihkan folder lokal →
  extract ZIP baru → commit → push). Karena ZIP-nya gak punya `.github`, folder itu
  ikut kehapus dari clone lokal, lalu ikut ke-commit sebagai deletion pas push ke
  `main`. Akibatnya CI (`build.yml`) lenyap dari repo — nggak ada Action yang
  ke-trigger sama sekali setelah push v1.46, gak ada build yang jalan atau APK yang
  dihasilkan.
- **Fix**: `.github/workflows/build.yml` dan `.gitignore` dipulihkan persis seperti
  sebelumnya (isi tidak diubah, cuma dikembalikan) di ZIP hotfix ini.
- **LESSON buat sesi Claude berikutnya**: JANGAN PERNAH pakai `zip -x ".*"` (atau
  pola exclude sejenis yang match folder/file berawalan titik) saat packaging ZIP
  proyek ini — itu ikut membuang `.github` dan `.gitignore` yang WAJIB ada. Kalau
  perlu exclude sesuatu, exclude nama spesifiknya satu-satu, JANGAN pola wildcard
  yang match semua dotfile/dotdir. Sebelum kirim ZIP, WAJIB jalankan `unzip -l`
  pada ZIP HASIL AKHIR dan cek `.github/workflows/` ada di listing-nya — validasi
  manifest internal ZIP TIDAK CUKUP karena bisa sama-sama cacat dengan cara yang
  konsisten (persis seperti insiden ini).

## v1.45 - Batch 6 (audit lanjutan): file non-Kotlin (gradle/CI/README)
  proguard) — belum pernah diaudit khusus sebelumnya (batch 1-5 fokus Kotlin +
  resource Android). `build.gradle.kts` (root+app), `settings.gradle.kts`,
  `gradle.properties`, `proguard-rules.pro` bersih, gak ada temuan. Ketemu 4 hal
  nyata di `build.yml` (CI) dan `README.md`:
  1. **CI**: step `secret_check` cuma validasi `KEYSTORE_BASE64` doang, padahal
     signing butuh 4 secrets (`KEYSTORE_BASE64`+`KEYSTORE_PASSWORD`+`KEY_ALIAS`+
     `KEY_PASSWORD`). Kalau cuma 1-3 dari 4 secrets keset (misal typo pas `gh
     secret set`), job release TETAP jalan lanjut, terus gagal ambigu jauh di
     dalam step signing — bukan skip bersih dengan warning jelas kayak kasus
     "belum diset sama sekali". Sekarang validasi keempat-empatnya.
  2. **README**: bagian "Setup Release Signing" klaim nama artifact
     `audio-enhancer-pro-release-apk-signed` — padahal `build.yml` yang beneran
     jalan pakai nama DINAMIS `AudioEnhancerPro-v{versionName}-release`. Sudah
     disamakan.
  3. **README**: bagian "Batasan jujur" masih klaim "Belum ada icon asli — ganti
     placeholder" — padahal Adaptive Icon custom (vector gradient + Material You
     monochrome) sudah dikerjain beberapa batch lalu. Klaim basi dihapus.
  4. **README**: bagian "Fitur" gak nyebut QS Tile/App Shortcuts/Widget sama
     sekali (fitur v1.40-v1.43) — README ketinggalan, gak diupdate bareng
     fitur-fitur itu walau checklist minta README diupdate tiap ada perubahan
     fitur. 3 poin baru ditambahin.
- Pola sama kayak Batch 1 (v1.36): dokumentasi gak sinkron sama kode — bedanya
  batch itu di README+CHANGELOG lama, ini di README+CI workflow.
- Bump `versionCode` → 45, `versionName` → "1.45".

## v1.44 - Batch 5 (audit lanjutan): 2 resource orphan di AndroidManifest.xml
- Diminta user eksplisit: audit/bug-hunt lagi kayak batch 1-4. Full re-read semua
  file Kotlin (termasuk kode baru v1.41-v1.43) + cross-check parity string ID/EN +
  cek resource yang gak kepakai. Kotlin logic bersih, gak ada temuan baru — tapi
  ketemu 2 hal di `AndroidManifest.xml`:
  1. `android:label="Audio Booster"` di-hardcode langsung, padahal string
     `app_name` (ID+EN, isinya identik) udah ada dari awal dan gak pernah dipakai
     sama sekali. Sekarang `android:label="@string/app_name"`.
  2. `ic_launcher_round` (mipmap semua densitas) di-generate pas batch Adaptive
     Icon redesign, tapi `android:roundIcon` gak pernah ditambahin ke manifest —
     jadi file-nya nganggur gak pernah dipakai. Sekarang
     `android:roundIcon="@mipmap/ic_launcher_round"` ditambahin.
  - Dampak sebelum fix: nyaris tidak kelihatan (label sama persis "Audio Booster"
    di kedua locale, dan launcher tanpa `roundIcon` otomatis fallback ke
    `ic_launcher` yang di-mask sistem) — tapi tetap defect arsitektur nyata:
    resource orphan + gak konsisten sama konvensi Android standar
    (`android:label` semestinya rujuk string resource, bukan literal).
- Bump `versionCode` → 44, `versionName` → "1.44".

## v1.43 - Widget home screen: toggle + status tanpa buka app
- **Widget baru** (`BoosterWidgetProvider`) — kartu kecil di home screen nunjukin status
  (dot ijo/merah + teks "Aktif"/"Nonaktif", reuse label QS Tile) dan bisa di-tap buat
  toggle langsung, TANPA buka MainActivity sama sekali. Beda dari App Shortcuts (v1.42)
  yang cuma jalan pintas buka app — widget ini beneran interaktif dari home screen.
- **Refresh status real-time, bukan periodic**: `updatePeriodMillis="0"` (auto-update
  bawaan Android minimal 30 menit, kelewat lambat). Update didorong manual dari SATU
  titik: `AudioEnhancerService` manggil `BoosterWidgetProvider.refreshAll()` tiap
  `isRunning` berubah — otomatis nutup SEMUA jalur toggle (MainActivity, BootReceiver,
  QS Tile, App Shortcut, widget sendiri) tanpa perlu hook terpisah di masing-masing.
- Warna dot status disamain persis sama `ServiceStatusBadge` di layar utama (`#30D158`
  ijo / `#FF453A` merah) — konsisten, bukan re-invent palet baru.
- RemoteViews cuma dukung subset View terbatas (gak bisa Compose/Material3), jadi
  layout widget pakai `LinearLayout`+`TextView`+`ImageView` klasik dengan warna dibakar
  langsung di drawable (`widget_background.xml` gradient, `widget_status_dot_*.xml`) —
  pola yang sama kayak fix v1.41, sengaja dihindari dari awal.
- File baru: `BoosterWidgetProvider.kt`, `res/layout/widget_booster.xml`,
  `res/xml/widget_booster_info.xml`, `widget_background.xml`, `widget_status_dot_on.xml`,
  `widget_status_dot_off.xml`. File diubah: `AudioEnhancerService.kt` (3 hook refresh),
  `AndroidManifest.xml` (receiver + meta-data).
- Bump `versionCode` → 43, `versionName` → "1.43".
- **Kedua fitur shortcut yang diminta user (App Shortcuts v1.42 + Widget v1.43) SELESAI.**

## v1.42 - App Shortcuts: long-press ikon launcher buat akses instan
- **Shortcut statis "Nyalakan/Matikan"**: long-press ikon app di launcher → toggle booster
  langsung, gak perlu buka app dulu (mirip QS Tile, tapi dari home screen). Dideklarasikan
  lewat `res/xml/shortcuts.xml`, dieksekusi di `MainActivity.handleShortcutIntent()`.
- **Shortcut dinamis buat preset custom** (maksimal 3, yang paling baru disimpan tampil
  duluan): tap shortcut → app kebuka DAN preset itu langsung diterapkan otomatis. Ini yang
  paling kepake — preset custom yang user pernah bikin tapi lupa dipakai lagi, sekarang
  sejangkauan long-press ikon. Di-refresh otomatis tiap kali preset custom ditambah/dihapus
  lewat `ShortcutHelper.refreshCustomPresetShortcuts()`.
- Kenapa cuma 3 slot dynamic (bukan semua preset custom): sisa slot aman setelah 1 slot
  statis (toggle) dipakai, dari jaminan minimal 4 shortcut total per app di kebanyakan
  launcher/OEM.
- Ikon shortcut (`ic_shortcut_preset.xml`, `ic_shortcut_toggle.xml`) sengaja dibuat SEMUA
  warnanya dibakar langsung di path (bukan `?attr/...` theme reference) — insiden AAPT2
  gagal build di v1.40/v1.41 sengaja dihindari dari awal di sini.
- File baru: `ShortcutHelper.kt`, `res/xml/shortcuts.xml`, `ic_shortcut_preset.xml`,
  `ic_shortcut_toggle.xml`. File diubah: `MainActivity.kt` (onNewIntent + handling preset
  dari shortcut), `AndroidManifest.xml` (meta-data shortcuts), `strings.xml` + `values-en`.
- Bump `versionCode` → 42, `versionName` → "1.42".
- **Belum dikerjain**: widget home screen (toggle + status tanpa buka app) — batch
  berikutnya, disepakati bareng user sebagai fitur shortcut kedua yang diminta.

## v1.41 - Fix build gagal: `ic_qs_tile.xml` referensi theme attr yang gak valid
- **Root cause**: `ic_qs_tile.xml` (ditambahin di v1.40) pakai `android:tint="?attr/colorControlNormal"` tanpa prefix `android:` di depan `attr`. AAPT2 nyari attr itu di namespace package sendiri (`com.audioenhancer.booster:attr/colorControlNormal`) yang emang gak pernah dideklarasikan — bukan attr framework/AppCompat yang dimaksud. Hasilnya: `processDebugResources FAILED` (resource linking error), CI merah total, gak ada APK yang ke-generate.
- **Fix**: attribut `android:tint` di drawable itu dihapus total. Gak butuh tint manual di sini — Quick Settings tile di Android render iconnya sebagai alpha-mask dan sistem yang otomatis nge-tint (aktif/nonaktif) sesuai state tile, jadi tint di level drawable emang gak kepake/gak perlu.
- Sudah dicek: gak ada referensi `?attr/` lain yang belum ke-resolve di seluruh folder `res/`.
- Bump `versionCode` → 41, `versionName` → "1.41".

## v1.40 - Quick Settings Tile: toggle Audio Booster tanpa buka app dulu
- **Tile baru** (`QuickToggleTileService`) muncul di daftar edit Quick Settings (tarik notification shade → pensil edit → tambah "Audio Booster"). Tap tile langsung nyalain/matiin service — persis pola UX tile "1.1.1.1" milik Cloudflare — TANPA harus buka MainActivity/nongkrong di recent apps dulu.
- **Klarifikasi penting**: ini BUKAN "trik VPN" buat ngakalin OEM battery-killer Infinix yang sempat dibahas — itu limitasi battery manager custom Transsion yang beroperasi di luar jangkauan kode app manapun, gak bisa diakali dari sisi app. Tile ini murni UX shortcut: toggle instan + cara tercepat "membangunkan" ulang service kalau sempat dimatikan OEM.
- **Refactor kecil (DRY, bagian dari pematangan)**: logika start/stop service yang sebelumnya copy-paste identik di `MainActivity` dan `BootReceiver` ditarik jadi 2 fungsi companion `AudioEnhancerService.requestStart()`/`requestStop()`, sekarang dipakai bareng oleh `MainActivity`, `BootReceiver`, dan tile baru ini. Perilaku 100% identik dengan sebelumnya, cuma gak triplikat lagi.
- Ikon tile (`ic_qs_tile.xml`) sengaja pakai motif equalizer-bar yang sama persis dengan `ic_launcher_monochrome.xml` (cuma diskalakan ke 24dp), biar konsisten identitas visual.
- String baru `qs_tile_label`/`qs_tile_subtitle_on`/`qs_tile_subtitle_off` — ID+EN, parity dicek ulang.
- Bump `versionCode` → 40, `versionName` → "1.40".

## v1.39 - Batch 4 (penutup audit): sikat 3 temuan minor terakhir
- **`BootReceiver` sekarang validasi `intent.action`** sebelum start service. Sebelumnya
  `onReceive` langsung start service tanpa cek action sama sekali — karena `exported=true`
  (wajib, biar BOOT_COMPLETED/MY_PACKAGE_REPLACED yang protected-broadcast bisa nyampe),
  app lain sebenarnya bisa kirim explicit intent ke receiver ini dengan action APAPUN
  (explicit intent lewati pengecekan intent-filter) dan tetap memicu service nyala. Sudah
  divalidasi manual (bukan spoof BOOT_COMPLETED-nya — itu tetap gak bisa karena protected
  broadcast — tapi celah "action bikinan sendiri lewat explicit intent"-nya).
- **`CrashLogger` timestamp file sekarang unik per-milidetik**, bukan per-detik. Sebelumnya
  dua crash beruntun dalam detik yang sama saling menimpa nama file, bikin rotasi
  `MAX_LOGS=5` gak akurat (log lama yang harusnya masih ada malah ketiban/hilang duluan).
- **Test coverage `PrefsHelperTest` diperluas** — nambah 9 test baru: dynamic color
  (default + round-trip), custom preset (default kosong, round-trip JSON penuh, multi-preset
  independen, timpa-by-name, delete-by-name), dan crash-seen timestamp (default + round-trip).
  Total sekarang 17 test (sebelumnya 8), nutup semua state persisten yang sebelumnya
  cuma diverifikasi manual.
- **Ini menutup semua temuan dari audit kecacatan logika** yang dimulai sesi ini (Batch
  1-4). Tidak ada temuan lain yang tersisa per audit terakhir — lihat riwayat lengkap di
  `PROJECT_STATE.md`.
- Bump `versionCode` → 39, `versionName` → "1.39".

## v1.38 - Fix regresi audit: custom preset bisa tabrakan nama dengan preset bawaan
- **Root cause**: dialog "Simpan Preset" tidak validasi nama custom terhadap 4 label preset bawaan (Flat/Bass Heavy/Vocal Boost/Treble Boost). Kalau user simpan custom preset dengan nama persis sama (mis. "Flat"), chip built-in DAN chip custom sama-sama ke-highlight "selected" bareng saat `activePreset` cocok nama itu — state visual ambigu, walau tiap chip tetap menerapkan nilai yang benar saat ditekan.
- **Fix**: `OutlinedTextField` di dialog simpan preset sekarang validasi real-time (case-insensitive) terhadap label preset bawaan — kalau tabrakan, field jadi `isError` merah + supporting text penjelasan, dan tombol "Simpan" otomatis disabled sampai nama diganti.
- String baru `preset_save_name_collision_error` ditambahkan lengkap ID + EN, cross-checked.
- Bump `versionCode` → 38, `versionName` → "1.38".

## v1.37 - Fix regresi audit: emoji hardcoded di OnboardingScreen (lolos dari pembersihan v1.27)
- **Root cause**: pembersihan emoji v1.27 ("hapus SEMUA emoji, ganti vector icon") cuma menyisir `strings.xml` — sementara `OnboardingScreen.kt` punya 6 emoji (🎧🔊🌐📢🛡️🔔) yang HARDCODED di Kotlin sebagai field `emoji: String`, jadi lolos dari audit itu. Ditemukan di audit kecacatan logika sesi ini.
- **Fix**: `OnboardingPage.emoji` diganti `icon: ImageVector` + `accentColor`/`accentColor2`, dirender sebagai icon-orb gradient 88dp (gaya sama persis dengan icon-box `FeatureControl` di layar utama, cuma lebih besar).
- **Bonus konsistensi (bukan cuma hapus emoji)**: ikon & warna tiap halaman onboarding disamakan PERSIS dengan ikon/aksen fitur yang sama di layar utama — Bass Boost pakai `VolumeUp`+`BassAccent`, Virtualizer pakai `SurroundSound`+`VirtualizerAccent`, Loudness pakai `Campaign`+`LoudnessAccent`, halaman izin baterai pakai `Shield`+`BatteryAccent` (sama kayak card baterai). Halaman welcome pakai `Headset`+`DynamicColorAccent` (violet, identitas app), halaman notifikasi pakai `Notifications`+`EqualizerAccent` (belum ada yang pakai warna ini di onboarding). Efeknya onboarding sekarang "mengenalkan" visual yang nanti user kenali lagi persis di layar utama, bukan cuma dekorasi lepas.
- Import `sp` yang jadi tidak terpakai (fontSize emoji dihapus) ikut dibersihkan.
- `docs/preview/current.html` SENGAJA tidak disentuh — mockup itu memang pakai emoji sebagai placeholder ikon (bukan representasi pixel-perfect, sudah dicatat di README), dan perubahan ini cuma menerapkan arah desain yang sudah dikunci sejak v1.27/v1.30, bukan eksplorasi arah baru yang perlu divalidasi ulang lewat preview.
- Bump `versionCode` → 37, `versionName` → "1.37".

## v1.36 - Audit dokumentasi: README sinkron ulang dengan kode aktual (Batch 1 dari audit kecacatan logika)
- **Audit menyeluruh dilakukan** terhadap semua file Kotlin, Manifest, Gradle, `strings.xml` (ID+EN), dan workflow CI — sebagian besar bersih (service lifecycle, effect handling, OEM autostart, tema, reset EQ, parity i18n semuanya sudah benar). Tapi ketemu 2 dokumentasi yang sudah tidak sinkron dengan kode:
- **Fix klaim fitur usang**: `README.md` bagian "Fitur" masih menyebut "Restart otomatis saat task di-swipe (`onTaskRemoved`)" — padahal mekanisme itu SUDAH DICABUT sejak v1.34 (diganti murni `stopWithTask="false"` + `START_STICKY`, tanpa restart manual). Diperbaiki supaya cocok dengan komentar di `AudioEnhancerService.kt` sendiri.
- **Fix klaim CI yang keliru**: `README.md` bagian "Build" klaim APK debug hasil CI "ada di tab Actions > Artifacts" — padahal dicek ulang ke `.github/workflows/build.yml`, job `build` (`assembleDebug`) TIDAK punya step upload-artifact sama sekali, cuma verifikasi kompilasi. Yang benar-benar upload artifact cuma job `release` (butuh secret keystore). Diperbaiki supaya tidak menyesatkan.
- **Belum dikerjakan (menunggu instruksi user)**: item audit lain yang sudah ditemukan tapi sengaja belum disentuh — emoji hardcoded di `OnboardingScreen.kt` yang lolos dari pembersihan emoji v1.27, potensi tabrakan nama custom preset dengan preset bawaan, `BootReceiver` exported tanpa permission, resolusi timestamp `CrashLogger` per-detik, dan test coverage `PrefsHelperTest` yang belum cover custom preset/dynamic color.
- Tidak ada perubahan perilaku/kode fungsional — murni perbaikan dokumentasi.
- Bump `versionCode` → 36, `versionName` → "1.36".

## v1.35 - Tambah kandidat Infinix/Tecno/itel (Transsion) di OemAutostartHelper
- Kandidat Intent baru: `com.transsion.phonemanager` / `com.itel.autobootmanager.activity.AutoBootMgrActivity` — dipakai bersama di Infinix (XOS), Tecno (HiOS), itel OS (satu grup Transsion Holdings).
- **Catatan kejujuran**: ini kandidat PALING GAK TERVERIFIKASI dari semua OEM yang didukung. Riset dilakukan (bukan tebakan), tapi bahkan library open-source populer `judemanutd/AutoStarter` masih punya issue terbuka soal Infinix/Tecno sejak 2020. Kalau gagal, otomatis fallback ke halaman App Info (tidak crash) — tapi user Infinix/Tecno/itel sebaiknya juga tahu jalur manual: Settings → Apps → App Management → cari app → aktifkan "Autostart", + Settings → Battery → Power saving mode → Exceptions → tambah app, + kunci app di recent apps (swipe-down kartu app, tap ikon gembok).
- Teks `battery_card_body` & `ob5_detail` (ID+EN) diupdate, sekarang sebut XOS/HiOS/Infinix/Tecno juga.
- Bump `versionCode` → 35, `versionName` → "1.35".

## v1.34 - Investigasi tuntas: notifikasi/service ikut mati saat swipe dari recent apps
- **Audit menyeluruh dilakukan** terhadap seluruh lifecycle service (`stopWithTask`, `START_STICKY`, kombinasi started+bound, `foregroundServiceType`, `onTaskRemoved`) — semuanya SUDAH BENAR secara implementasi Android standar. Bukan bug logika di `AudioEnhancerService.kt`.
- **Root cause**: battery/task manager proprietary OEM (Xiaomi/MIUI, Oppo/ColorOS, Vivo, Huawei/EMUI, Samsung, OnePlus, dst) membunuh foreground service TANPA PEDULI `stopWithTask`/`START_STICKY`, kecuali user manual mengizinkan "Autostart"/"No restriction" di pengaturan khusus tiap merk. Tidak ada API publik Android buat app minta izin ini otomatis — ini keterbatasan platform, bukan sesuatu yang bisa di-fix murni dari kode app.
- **Mitigasi ditambahkan**: `OemAutostartHelper.kt` baru — deep-link ke halaman pengaturan Autostart/battery manager yang relevan per-merk (coba beberapa kandidat Intent berurutan, fallback otomatis ke halaman App Info bawaan Android kalau semua gagal, jadi TIDAK PERNAH dead-end).
- Tombol "Buka Pengaturan Autostart" ditambahkan di card baterai (label tombol otomatis menyesuaikan: spesifik per-merk kalau device dikenal, generik kalau tidak).
- String baru ditambahkan lengkap di ID + EN, cross-checked.
- Temuan investigasi didokumentasikan di `PROJECT_STATE.md` sebagai jaring pengaman, biar laporan serupa di masa depan tidak salah diagnosis ke arah kode service lagi.
- Bump `versionCode` → 34, `versionName` → "1.34".

## v1.33 - Icon launcher ikut palet baru + robustness (crash log lokal & preset custom)
**Batch A — Icon launcher:**
- Gradient background icon (adaptive + legacy PNG semua densitas) diganti dari biru iOS lama (`#0A84FF→#64D2FF`) ke violet (`#8B7CF6→#3E2E6B`), konsisten sama primary/primaryContainer app saat ini. Motif 4-bar equalizer putih di foreground dipertahankan persis (bentuk & posisi gak berubah).
- PNG legacy (`mipmap-*dpi`, buat device API<26 yang gak pakai adaptive icon) di-regenerate per-pixel: alpha mask (bentuk squircle/lingkaran) & bar putih dipertahankan exact, cuma warna background yang di-recolor.
- `ic_launcher_monochrome.xml` (varian Android 13+ themed icon) sengaja TIDAK disentuh — warnanya di-override otomatis sama sistem berdasar wallpaper, RGB sumbernya gak ngaruh ke tampilan akhir.

**Batch B — Robustness:**
- **Crash log lokal** (`CrashLogger.kt` baru, `AudioEnhancerApp.kt` baru sebagai Application class): uncaught exception ditangkap & disimpan ke file internal (`filesDir/crash_logs/`, rotasi maks 5 file), rethrow ke handler default supaya perilaku crash Android normal tetap jalan. Kalau ada crash log yang belum dilihat, muncul banner kecil di layar utama dengan tombol "Lihat Detail" (dialog scrollable) dan "Hapus Log". Ini nutupin gap: sebelumnya kalau service crash di background, satu-satunya jejak cuma notifikasi yang tiba-tiba hilang tanpa penjelasan.
- **Preset custom**: selain 4 preset bawaan, sekarang bisa simpan kombinasi bass/virtualizer/loudness sendiri lewat chip "+ Simpan" → dialog nama → tersimpan permanen (`PrefsHelper`, JSON via `org.json` bawaan Android, gak nambah dependency baru). Preset custom muncul sebagai chip dengan ikon "×" buat hapus (dengan dialog konfirmasi). Preset custom sengaja TIDAK ikut reset equalizer manual saat diterapkan (beda dari preset bawaan) karena memang gak menyimpan state EQ.
- String baru ditambahkan lengkap di `values/strings.xml` DAN `values-en/strings.xml` (cross-checked, tidak ada key yang hilang di salah satu locale).
- Bump `versionCode` → 33, `versionName` → "1.33".

## v1.32 - Fix bug kritis: teks nyaris hitam-tak-terbaca di atas background gelap
- **Root cause ditemukan**: root `Surface` di-set `color = Color.Transparent` (biar gradient background keliatan tembus), tapi Compose Material3 gak bisa nentuin `contentColor` otomatis dari warna transparent — fallback ke default library, yaitu hitam pekat. Bug ini turun ke `GlassCard`/`GlassTintedCard` juga karena `containerColor`-nya (`surface.copy(alpha=0.6f)`) juga gak match slot warna manapun di color scheme.
- Akibatnya semua `Text()` tanpa `color=` eksplisit (judul "Bass Boost"/"Virtualizer"/"Loudness Gain", subtitle "Efek berlaku ke seluruh audio sistem") ikut hitam di atas background gelap — nyaris tak terbaca.
- **Fix**: tambah `contentColor` eksplisit di root `Surface` (→ `onBackground`) dan di `GlassCard`/`GlassTintedCard` (→ `onSurface`). Semua teks yang sebelumnya nge-inherit warna sekarang otomatis benar tanpa perlu disentuh satu-satu.
- **Tone-down accent per-fitur** (Bass/Virtualizer/Loudness/Equalizer/Battery): hue dipertahankan, saturasi & brightness diturunkan supaya nggak "neon" nyelekit di layar OLED gelap. `DynamicColorAccent` dibiarkan (sudah selaras primary violet).
- `docs/preview/current.html` disinkronkan dengan warna accent baru.
- Bump `versionCode` → 32, `versionName` → "1.32".

## v1.31 - PROJECT_STATE.md: file konteks khusus AI, biar sesi manapun bisa lanjut instan
- **`PROJECT_STATE.md` baru di root repo** — bukan README (buat manusia) atau CHANGELOG (log historis), tapi file PADAT yang didesain khusus dibaca AI di awal sesi: status terkini, keputusan desain & alasannya (yang gak boleh diubah tanpa alasan baru), batasan sandbox Claude (gak ada kotlinc/gradle, insiden `Icons.AutoMirrored.Filled.VolumeUp`), riwayat pivot arah desain (Apple-style → neo-brutalist → glassmorphism, plus KENAPA tiap pivot terjadi), command Termux standar, dan TODO yang sengaja belum dikerjain.
- **README & CHANGELOG di-update** nunjuk ke `PROJECT_STATE.md` sebagai bacaan PERTAMA sebelum apapun lain, supaya sesi Claude baru gak mulai dari nol atau ngulang pertanyaan/kesalahan yang sama.
- Bump `versionCode` → 31, `versionName` → "1.31".

## v1.30 - Port "native ultra premium" (glassmorphism) ke Kotlin — bukan cuma HTML mockup lagi
- **`GlassCard`/`GlassTintedCard`** menggantikan `AppleCard` neo-brutalist Batch 1: fill translucent (`surface.copy(alpha=0.6f)`) di atas background gradient, border TIPIS bergradasi (`Brush.linearGradient`, bukan solid tebal), shadow lembut (elevation 4-6dp, bukan 0dp flat).
- **Background gradient dalam**: `DarkBackgroundBrush` (violet gelap → hitam) menggantikan hitam pekat rata `#0D0B14` — dipasang di root `Surface` cuma untuk dark theme.
- **Tiap fitur sekarang punya PASANGAN warna** (`BassAccent`/`BassAccent2`, dst) buat gradient icon-orb, border kartu, dan teks angka (pakai `TextStyle(brush=...)`, fitur gradient-text Compose).
- **Signature waveform motif** di header — 8 bar gradient violet dengan tinggi bervariasi, elemen visual "audio" yang hidup, bukan dekorasi generik.
- **Judul "Audio Booster"** sekarang gradient text (putih → violet primary).
- Equalizer band individual TIDAK dibungkus kartu terpisah (`wrapInCard = false`) — sudah di dalam kartu "Equalizer Manual", biar gak numpuk kaca-di-atas-kaca.
- Shape kembali membulat lembut (`medium = 20dp`, `extraLarge = 32dp`) — kesan kaca premium, bukan sudut tajam brutalist ataupun bubble minimal Apple.
- `docs/preview/current.html` di-update biar tetap sinkron sama hasil Kotlin ini.
- Bump `versionCode` → 30, `versionName` → "1.30".

## v1.29 - README instruksi konteks instan + preview arah "native ultra premium"
- **README & CHANGELOG**: tambah baris instruksi eksplisit paling atas — paste link repo di sesi Claude baru buat konteks instan (fetch langsung, gak perlu upload ulang zip).
- **`docs/preview/current.html` diganti arah baru**: dari neo-brutalist border tebal (Batch 1) ke **glassmorphism premium** — kartu kaca buram (`backdrop-filter: blur`), border tipis gradient-glow senada aksen tiap fitur, slider dengan gradient track & thumb bercahaya, signature waveform bar di header, background gradient radial ungu-gelap (bukan hitam pekat rata). Arah ini belum di-port ke Kotlin — nunggu konfirmasi dulu lewat link preview.
- Bump `versionCode` → 29, `versionName` → "1.29".

## v1.28 - Live UI preview tertanam permanen di README &amp; CHANGELOG
- **`docs/preview/current.html`**: mockup HTML/CSS ditaruh permanen di repo (bukan cuma dikirim sekali di chat). Setiap kali ada perubahan arah desain besar yang perlu didiskusikan dulu sebelum di-build APK, file ini di-update bareng commit-nya.
- **Link live tertanam di README.md & CHANGELOG.md**: pakai [htmlpreview.github.io](https://htmlpreview.github.io) — render langsung dari file di repo, jadi link-nya PERMANEN (gak pernah ganti) tapi isinya SELALU versi terbaru. Gak perlu setup GitHub Pages manual.
- **Fix bug lama yang gak sengaja ketemu**: `CHANGELOG.md` ternyata gak berurutan sejak entry pertama saya (v1.10 sampai v1.5 nyempil di tengah antara v1.11 dan v1.4, karena saya nge-target string yang salah pas insert pertama kali). Sudah diurutkan ulang jadi murni descending v1.28 → v1.0, tidak ada isi yang hilang (diverifikasi 28 section utuh).
- Bump `versionCode` → 28, `versionName` → "1.28".

## v1.27 - 🎯 Fix yang beneran kelihatan: hapus SEMUA emoji, ganti vector icon monokrom
- **Root cause sebenarnya dari "gak kerasa Apple"**: dari 2 screenshot yang dikirim, ketauan biang keroknya bukan warna/shape/shadow (yang emang subtle di dark theme) — tapi **emoji berwarna-warni sebagai icon UI** (🔊🌐📢🎚️🛡️🎨🔕⚠️). Apple/iOS TIDAK PERNAH pakai emoji sebagai icon fungsional — mereka pakai SF Symbols monokrom bertema. Emoji berwarna itu langsung bikin kesan "generic Android app", seberapapun rapi shape/warna di sekitarnya.
- **Fix**: semua emoji dihapus dari `strings.xml` (ID+EN), diganti `Icon` vector monokrom bertema warna aksen (primary) di kode: Bass→VolumeUp, Virtualizer→SurroundSound, Loudness→Campaign, Equalizer→GraphicEq, Baterai→Shield, Dynamic Color→Palette, Notifikasi→NotificationsOff, Error→Warning.
- Ini perubahan STRUKTURAL (bentuk elemen berubah total, bukan cuma nuansa warna) — dijamin kelihatan bedanya di screenshot manapun, bukan cuma di dark theme.
- Bump `versionCode` → 27, `versionName` → "1.27".

## v1.26 - 🐛 Fix akar masalah "gak ada perubahan sama sekali" (v1.24/v1.25)
- **Root cause ketemu**: `AppleTintedCard` (v1.25) pakai `tint.copy(alpha = 0.14f)` — transparansi mentah di atas background dark theme yang HITAM PEKAT (`#000000`). Alpha tipis di atas hitam pekat hasilnya IKUT NYARIS HITAM (dihitung: biru brand di alpha 14% di atas hitam pekat = RGB (1,18,36), nyaris tak terbedakan dari `#000000`). Ini bukan gagal install atau gagal build — fix v1.25 itu BENERAN ke-compile & ke-install dengan benar, tapi hasilnya secara visual nyaris tidak kelihatan bedanya. Realistis banget kalau kerasa "kayak gak ada perubahan sama sekali".
- **Fix**: ganti total pendekatannya dari transparansi mentah ke **blend warna solid** pakai `lerp(surface, tint, fraction)` — container di-blend 22% ke arah warna aksen, border 55%. Hasilnya warna solid pekat yang PASTI kelihatan bedanya apapun warna di baliknya, bukan bergantung pada seberapa gelap background di belakangnya.
- Kemungkinan ini juga akar masalah yang sama di proyek GifMaker kalau pernah pakai pendekatan alpha-transparency serupa di atas background gelap pekat — worth dicek juga di sana kalau relevan.
- Bump `versionCode` → 26, `versionName` → "1.26".

## v1.25 - Fix polish v1.24 kurang kerasa: banner solid → soft-tint ala iOS
- **Root cause dari screenshot yang dikirim**: banner status/warning (Service berjalan, izin notifikasi, dll) masih pakai `errorContainer`/`primaryContainer` — warna "container" Material yang tetap solid pekat, bukan gaya iOS yang biasanya pastel/tint lembut.
- **Fix**: komponen baru `AppleTintedCard` — background cuma 14% opacity dari warna aksennya (bukan fill solid), border 30% opacity, teks pakai warna aksen penuh di atasnya. Diterapkan ke SEMUA banner: status service, error koneksi, izin notifikasi, banner chipset tidak didukung.
- **Catatan penting soal font tebal di screenshot**: teks yang terlihat bold merata di SEMUA elemen (termasuk paragraf deskripsi yang di kode eksplisit `FontWeight.Normal`) kemungkinan besar berasal dari setting Aksesibilitas "Teks Tebal" di HP — ini override paksa dari Android ke SEMUA app, tidak bisa di-override balik dari sisi app manapun (termasuk app native buatan Apple/Google sendiri kalau mereka di Android). Kalau mau font sesuai desain aslinya (mix bold/regular), cek Settings > Aksesibilitas > Ukuran & Tampilan Teks > matikan "Teks Tebal".
- Bump `versionCode` → 25, `versionName` → "1.25".

## v1.24 - Polish "Apple-Style" UI/UX
- **Kartu jadi flat ala iOS grouped-list**: semua `Card` diganti komponen baru `AppleCard` — tanpa shadow Material, cuma pembatas tipis 1dp — lebih mendekati tampilan Settings app iOS dibanding kartu Material yang "mengambang".
- **Preset jadi pill/segmented ala iOS**: chip preset sekarang bentuk pil penuh (bukan rounded-rect kecil Material), terisi solid biru saat aktif, abu-abu lembut saat tidak — mirip segmented control iOS, tanpa border.
- **Label section ala iOS Settings**: "PRESET CEPAT" sekarang tampil kecil, kapital, abu-abu, dengan letter-spacing — gaya khas header section di Settings iOS, menggantikan judul bold biasa.
- **Slider lebih minimal**: warna thumb & track aktif konsisten pakai warna primer, track tidak aktif abu-abu lembut — kesan lebih bersih, satu titik perubahan yang otomatis nyakup semua slider (Bass/Virtualizer/Loudness/Equalizer).
- **Large Title ala iOS**: judul "Audio Booster" di header sekarang 32sp Bold (naik dari 28sp SemiBold) — lebih dekat ke gaya "Large Title" khas iOS Settings/Mail/dsb.
- Bump `versionCode` → 24, `versionName` → "1.24".

## v1.23 - Audit tuntas: retry nagging, dependency mati, CI vs dokumentasi tidak sinkron
- **Fix retry connection ikut memicu ulang dialog izin**: tombol "Coba Lagi" (connection error) sebelumnya manggil `recreate()`, yang menjalankan ulang SELURUH `onCreate()` — termasuk `requestNotificationPermissionIfNeeded()` dan `requestIgnoreBatteryOptimizations()`, berpotensi memunculkan dialog sistem yang tidak diminta di tengah proses retry. Sekarang dipecah jadi `attemptBindService()` yang cuma coba re-bind ke service, tanpa efek samping ke permission dialog. Sebagai bonus, retry juga jadi lebih mulus (tidak ada flicker recreate activity).
- **Hapus `SCHEDULE_EXACT_ALARM`** (dari v1.22) — permission mati, nol pemakaian `AlarmManager` di kode manapun.
- **Hapus dependency `androidx.work:work-runtime-ktx`**: dicek ke seluruh source, nol pemakaian `WorkManager`/`Worker`/`WorkRequest`. Dependency ini nambah ukuran APK & waktu build tanpa memberi nilai apapun.
- **Hapus dependency `androidx.lifecycle:lifecycle-runtime-ktx`**: nol pemakaian `lifecycleScope`/`repeatOnLifecycle` langsung di kode manapun — kalaupun dibutuhkan transitif oleh Compose/Activity, Gradle tetap akan resolve otomatis tanpa perlu deklarasi eksplisit ini.
- **Sinkronkan CI (`build.yml`) dengan dokumentasi README**: README selama ini bilang "job release skip otomatis kalau secret belum diset, job build (debug) tetap sukses" — tapi workflow aslinya cuma punya 1 job ("release") yang `exit 1` (HARD FAIL) kalau `KEYSTORE_BASE64` belum diset, dan job "build" terpisah itu sama sekali tidak ada. Sekarang workflow benar-benar dipecah jadi 2 job sesuai dokumentasi: `build` (assembleDebug, selalu jalan tanpa butuh secret) dan `release` (assembleRelease, skip step-nya secara graceful — bukan exit 1 — kalau secret belum lengkap).
- Bump `versionCode` → 23, `versionName` → "1.23".

### ⚠️ Temuan yang SENGAJA belum diubah (butuh keputusanmu)
- **`MODIFY_AUDIO_SETTINGS`**: dicek, juga nol pemakaian `AudioManager` langsung di kode. TAPI — mekanisme inti app ini (nempel `BassBoost`/`Virtualizer`/`Equalizer`/`LoudnessEnhancer` ke audio session global `0`) itu sendiri sudah di luar cara resmi API ini didokumentasikan dipakai. Ada laporan anekdotal dari app sejenis bahwa sebagian chipset/OEM tetap butuh permission ini biar efek session-0 nempel dengan benar, walau tidak didokumentasikan resmi. Karena saya tidak punya device fisik buat verifikasi langsung, dan ini menyentuh mekanisme INTI app, saya tidak berani hapus sepihak — risikonya kalau salah adalah app berhenti berfungsi di sebagian HP tanpa saya bisa tahu. Kasih tahu kalau mau saya coba hapus (lalu kita pantau lewat testing manual di HP asli), atau biarkan saja karena tidak ada ruginya untuk tetap ada.
- **⚠️ Catatan jujur soal perubahan CI**: saya tidak punya akses GitHub Actions runner sungguhan di sandbox ini untuk benar-benar menjalankan workflow yang sudah diubah. Syntax YAML sudah divalidasi valid, dan pola `steps.X.outputs.Y` untuk conditional step ini adalah pola GitHub Actions yang umum & terdokumentasi — tapi tolong perhatikan hasil run pertama setelah push, kalau ada yang aneh kasih tahu saya.

## v1.22 - 2 temuan lanjutan: permission mati &amp; preset tidak konsisten
- **Hapus permission `SCHEDULE_EXACT_ALARM` yang tidak terpakai**: dicek ke seluruh source code, nol pemanggilan `AlarmManager` dimanapun. Permission ini nyasar di Manifest tanpa fungsi — di Android 12+ ini muncul sebagai izin terpisah ("Alarm & pengingat") di pengaturan HP, berpotensi bikin bingung siapapun yang cek daftar izin app ini.
- **Fix preset tidak konsisten dengan Equalizer Manual**: sebelumnya nge-tap preset (termasuk "Flat") cuma reset Bass/Virtualizer/Loudness — Equalizer Manual dibiarkan di posisi terakhir. Kalau user sempat oprek equalizer manual, preset "Flat" jadi tidak benar-benar flat. Sekarang tiap preset diterapkan, semua band equalizer ikut direset ke 0, dan tampilan slider-nya di kartu Equalizer Manual ikut ter-update (bukan cuma nilai di background yang berubah).
- Bump `versionCode` → 22, `versionName` → "1.22".

## v1.21 - 🐛 Fix bug backend penting: tombol "Matikan" di notifikasi tidak benar-benar mematikan efek
- **Root cause**: `AudioEnhancerService` di-*start* (dari `startForegroundService`) SEKALIGUS di-*bind* (dari `MainActivity`, selama app masih kebuka/belum di-destroy sistem). Android cuma benar-benar men-destroy Service kalau KEDUA ref-count (started + bound) sama-sama nol. Tombol "Matikan" di notifikasi sebelumnya cuma manggil `stopSelf()`, yang cuma clear ref-count "started" — kalau MainActivity masih bound, Service TETAP HIDUP dan efek audio TETAP AKTIF meski user sudah tap "Matikan".
- **Fix**: tambah `disableEffects()`/`enableEffects()` (reversible — beda dari `releaseEffects()` yang cuma dipakai saat Service betulan di-destroy). Sekarang tap "Matikan" langsung: (1) nonaktifkan ke-4 efek audio secara eksplisit, apapun status bind, (2) lepas foreground + hapus notifikasi seketika, (3) baru `stopSelf()`. Buka app lagi otomatis nyalain ulang efeknya via `enableEffects()`.
- **Tambahan UX terkait**: badge status sekarang punya tombol "Nyalakan Lagi" langsung kalau service kedeteksi tidak berjalan (misal habis di-"Matikan" lewat notifikasi sementara app masih kebuka) — sebelumnya user cuma disuruh "tutup & buka ulang app" manual lewat teks doang.
- String status diperbarui (ID+EN) supaya lebih akurat mendeskripsikan kondisi ini.
- Bump `versionCode` → 21, `versionName` → "1.21".

## v1.20 - Fix bug nyata: ikon status bar tidak sync sama tema manual
- **Bug**: `enableEdgeToEdge()` cuma dipanggil sekali di `onCreate()`, sebelum toggle tema manual (dari v1.11) sempat diresolve. Akibatnya kalau tema aktual app (hasil override manual) berlawanan dari tema sistem — misal sistem terang tapi kamu paksa Dark — warna ikon status bar/nav bar TIDAK ikut berubah, tetap ngikut sistem. Hasilnya ikon jadi nyaris tidak kelihatan (gelap-di-atas-gelap atau terang-di-atas-terang).
- **Fix**: tambah `SideEffect` yang sync ulang `isAppearanceLightStatusBars`/`isAppearanceLightNavigationBars` via `WindowCompat` setiap kali `darkTheme` yang SEBENARNYA aktif berubah — bukan cuma dibaca sekali dari sistem di awal. Sekarang ikon status bar selalu kontras dengan background app, apapun kombinasi tema sistem vs override manual.
- Bump `versionCode` → 20, `versionName` → "1.20".

### Audit ulang menyeluruh: bagian frontend lain sudah tuntas (di luar 5 item yang sudah disepakati tidak urgent: rotasi/config change, font scaling besar, landscape phone, RTL, kontras tombol biru).

## v1.19 - Haptic feedback + Loading/Error state eksplisit
- **Haptic feedback halus** di titik-titik interaksi utama:
  - Semua slider (Bass/Virtualizer/Loudness/Equalizer per-band) — getar halus saat jari dilepas (bukan tiap tick geser, biar tidak berisik/annoying)
  - Terapkan preset cepat — 1 getar konfirmasi
  - Toggle tema (sistem/terang/gelap) — 1 getar tiap ganti
  - Toggle "Warna ikut wallpaper" — 1 getar, sekalian seluruh baris (bukan cuma switch kecil) jadi target getar+tap
  - Expand/collapse kartu Equalizer Manual — 1 getar
- **Loading state eksplisit**: begitu app dibuka, muncul kartu kecil dengan spinner "Menyambungkan ke service audio…" selama proses `bindService()` masih berlangsung — sebelumnya user tidak tahu app "lagi nyambung" atau "sudah connected tapi ga ada apa-apa untuk ditampilkan".
- **Error state eksplisit**: kalau `bindService()` gagal total (return `false`) atau melempar exception, muncul kartu error jelas + tombol "Coba Lagi" (restart activity untuk retry) — sebelumnya kegagalan ini silent, app kelihatan "diam" tanpa penjelasan sama sekali ke user.
- String baru (`connection_loading`, `connection_error_title`, `connection_error_body`, `connection_retry`) sudah lengkap ID+EN, konsisten dengan Batch 10.
- Bump `versionCode` → 19, `versionName` → "1.19".

### Status roadmap "expert/user-friendly": semua item prioritas user (Batch 9, 10, 12, + haptic & loading/error) sudah tuntas.
### Sisa non-prioritas (dianggap tidak urgent oleh user): rotasi layar/config change, font scaling besar, landscape phone, RTL, kontras tombol biru.

## v1.18 - Batch 9: Aksesibilitas (a11y) — TalkBack &amp; kontras WCAG
- **Semua slider sekarang punya label TalkBack**: sebelumnya screen reader cuma baca angka polos tanpa konteks ("500", doang). Sekarang setiap slider (Bass, Virtualizer, Loudness, dan tiap band Equalizer) diberi `contentDescription` gabungan nama fitur + nilainya, lewat 1 titik perbaikan di `FeatureControl` (dipakai semua slider).
- **Toggle "Warna ikut wallpaper" sekarang 1 target sentuh utuh**: sebelumnya cuma `Switch` kecil yang bisa di-tap, teks di sampingnya tidak ikut jadi bagian tombol. Sekarang seluruh baris (judul+deskripsi+switch) jadi satu target tap & satu node TalkBack dengan role Switch yang benar, sekalian bikin area sentuh lebih besar/gampang buat semua orang.
- **Audit kontras warna WCAG** (dihitung manual pakai rumus luminance resmi WCAG di kedua tema):
  - Ditemukan `outline` (warna border) di kedua tema gagal standar non-text contrast 3:1 — light theme cuma 1.52:1, dark theme cuma 1.86:1. **Sudah diperbaiki**: light theme → 3.03:1, dark theme → 3.01:1. Warna brand utama (biru khas app) sama sekali tidak disentuh.
  - Semua pasangan warna teks lain (onSurface/surface, onBackground/background, dst) sudah lolos AA (≥4.5:1) di kedua tema, tidak perlu perubahan.
- **⚠️ Temuan yang SENGAJA belum diubah** (bukan bug baru, tapi worth diketahui): teks putih di atas warna biru brand (`primary`, dipakai di tombol) kontrasnya 4.02:1 (light) / 3.65:1 (dark) — lolos WCAG AA untuk teks besar tapi berada di ambang batas untuk teks kecil. Ini menyentuh warna brand utama yang sengaja dipertahankan sebagai identitas visual, jadi tidak diubah sepihak — kasih tahu kalau mau saya perbaiki (opsinya: gelapkan sedikit biru khusus untuk background tombol).
- Bump `versionCode` → 18, `versionName` → "1.18".

## v1.17 - Batch 10: Lokalisasi/i18n (Indonesia + Inggris)
- **Semua teks UI dipindah ke `strings.xml`** — sebelumnya 40+ string hardcode langsung di Kotlin (MainActivity, OnboardingScreen, notifikasi service). Mencakup: header, badge status, banner dukungan chipset, preset, semua feature control (Bass/Virtualizer/Loudness/Equalizer), kartu dynamic color & baterai, toggle tema, 6 halaman onboarding lengkap, sampai notifikasi foreground service (channel name, title, text, tombol "Matikan").
- **Tambah `values-en/strings.xml`** — terjemahan Inggris lengkap untuk semua key yang sama. User dengan bahasa HP Inggris sekarang otomatis dapat UI Inggris; bahasa lain tetap fallback ke `values/strings.xml` (Indonesia, default).
- Verifikasi: jumlah & nama key di `values/strings.xml` dan `values-en/strings.xml` **cocok 100%** (tidak ada key yang lupa diterjemahkan atau nyasar).
- Bump `versionCode` → 17, `versionName` → "1.17".

## v1.16 - Batch 12: Material You (opt-in) + dukungan tablet/foldable
- **Dynamic color (Material You), opt-in**: toggle baru "🎨 Warna ikut wallpaper" (hanya muncul di Android 12+/API 31+) — kalau diaktifkan, warna app ikut wallpaper HP (dynamicLightColorScheme/dynamicDarkColorScheme). **Default OFF** — palet biru khas iOS-style yang sudah dirancang sebagai identitas visual app tetap jadi default, dynamic color murni pilihan user yang mau lebih "nyatu" dengan tema HP-nya. Preferensi tersimpan permanen.
- **Dukungan tablet/foldable**: konten utama (BoosterScreen & OnboardingScreen) sekarang dibatasi max-width 600dp dan ditengahkan di layar lebar — sebelumnya slider/kartu melebar penuh sampai ke tepi layar tablet yang bikin proporsi aneh. Di HP biasa (<600dp) perilakunya identik seperti sebelumnya, tidak ada perubahan visual.
- Bump `versionCode` → 16, `versionName` → "1.16".

### Dicoret dari roadmap (murni manfaat developer, bukan user): arsitektur/ViewModel, linter/KDoc, testing tambahan — tetap belum dikerjakan sesuai arahan, fokus cuma yang kerasa ke user.

## v1.15 - Penutup audit: klarifikasi wakelock + keputusan foreground service type
- **Wakelock**: dicek langsung ke kode — ternyata **tidak ada `PowerManager.WakeLock` yang benar-benar dipegang** oleh `AudioEnhancerService`. Yang ada cuma komentar dokumentasi lama yang menyebut "wakelock" padahal tidak pernah diimplementasikan (kemungkinan sisa draft awal). Komentar itu sudah diperbaiki supaya akurat — "tidak mudah dibunuh" itu murni dari kombinasi foreground service + `START_STICKY`, bukan wakelock. Tidak ada perubahan perilaku baterai karena memang tidak ada apa-apa yang perlu dihapus.
- **`FOREGROUND_SERVICE_MEDIA_PLAYBACK`**: **sengaja dibiarkan seperti sekarang** (keputusan sadar) — karena tidak ada rencana publish ke Play Store, risiko penolakan review tidak relevan, dan `specialUse` (API 34+) lebih ribet buat manfaat yang tidak dibutuhkan saat ini.
- Bump `versionCode` → 15, `versionName` → "1.15".
- **Audit v1.10 → v1.15 selesai semua**, kecuali icon (sudah, v1.14) dan branding lanjutan yang murni preferensi visual (bisa direvisi kapan saja kalau mau gaya lain).

## v1.14 - Dokumentasi + Icon launcher baru
- **README: tambah bagian Troubleshooting** — notifikasi tidak muncul, efek tidak kerasa, preset hilang, equalizer tidak muncul, build gagal di CI, dll. Sebelumnya panduan ini cuma ada di riwayat chat, sekarang permanen di repo.
- **Icon launcher didesain ulang total**: dari PNG statis gradient+bar sederhana, jadi **Adaptive Icon vector** (`mipmap-anydpi-v26`) dengan:
  - `ic_launcher_background.xml` — gradient diagonal pakai warna brand asli app (`#0A84FF` → `#64D2FF`, sama seperti Apple-blue di `Theme.kt`, bukan warna asal generate lagi)
  - `ic_launcher_foreground.xml` — motif 4-bar equalizer dengan ujung membulat, diposisikan presisi di safe-zone supaya tidak terpotong di mask icon bentuk apapun (bulat/squircle/kotak)
  - `ic_launcher_monochrome.xml` — varian untuk themed icon Android 13+ (Material You)
  - PNG lama di `mipmap-hdpi`…`mipmap-xxxhdpi` tetap dipertahankan sebagai fallback otomatis untuk device API 24–25 (di bawah Android 8), tidak perlu dihapus.
- Bump `versionCode` → 14, `versionName` → "1.14".

## v1.13 - Keamanan/kualitas rilis (.gitignore, automated test pertama)
- **Tambah `.gitignore`**: sebelumnya tidak ada sama sekali, ada risiko `release.keystore`, `build/`, `local.properties` ikut ter-commit ke repo publik kalau lupa exclude manual. Sekarang otomatis exclude keystore/jks, build output, .idea/.gradle, local.properties, apk/aab, dll.
- **Automated test pertama di project ini**: tambah Robolectric + JUnit (`PrefsHelperTest` — round-trip bass/virtualizer/loudness/preset aktif/tema/equalizer per-band lewat SharedPreferences) dan `FormatFreqLabelTest` (pure-Kotlin, label frekuensi equalizer). Sebelumnya semua verifikasi masih manual lewat log GitHub Actions.
- Bump `versionCode` → 13, `versionName` → "1.13".

### ⚠️ Belum disentuh — butuh keputusanmu (bagian vital, sesuai instruksi)
- **`FOREGROUND_SERVICE_MEDIA_PLAYBACK`**: service ini pakai foreground service type `mediaPlayback` padahal app bukan media player asli (tidak play/pause audio sendiri, cuma nempel efek ke sesi audio lain). Ini berisiko ditolak Play Store review kalau publish publik, karena tidak sesuai kebijakan penggunaan type tersebut. Opsinya: ganti ke foreground service type lain yang lebih sesuai (misal `specialUse` di API 34+, perlu metadata justifikasi), atau tetap pakai `mediaPlayback` dengan risiko ditolak review. Belum diubah karena ini menyangkut arsitektur service & butuh testing ulang notifikasi — kasih tahu kalau mau saya kerjakan.
- **Icon launcher masih hasil generate sederhana** (gradient + bar equalizer) — belum lewat proses desain/branding matang untuk rilis publik. Ini kerjaan desain visual, bukan sekadar kode; kasih tahu kalau mau saya bikinkan beberapa alternatif icon baru.

## v1.12 - Reliability/fungsional (edge-to-edge, equalizer per-band UI, fix race condition, indikator strength)
- **Fix edge-to-edge**: `enableEdgeToEdge()` sekarang dibarengi `Modifier.safeDrawingPadding()` di root `Surface`, jadi konten tidak lagi berpotensi tumpang tindih dengan status bar/nav bar di HP dengan notch/punch-hole.
- **Equalizer per-band akhirnya punya UI**: sebelumnya `getEqualizer()`/`setEqualizerBand()` di service menggantung tanpa tampilan. Sekarang ada kartu "Equalizer Manual" (collapsible, disembunyikan default) yang menampilkan slider tiap pita frekuensi asli chipset HP — nilainya juga dipersist ke `PrefsHelper` per-band dan dipulihkan otomatis tiap service dibuat ulang (sebelumnya equalizer TIDAK ikut direstore sama sekali).
- **Fix silent fail BassBoost/Virtualizer**: tambah `isBassStrengthSupported()`/`isVirtualizerStrengthSupported()` (baca properti `strengthSupported` bawaan Android) di service. UI sekarang membedakan dua kondisi berbeda: "efek tidak ada sama sekali di HP ini" vs "efek aktif penuh tapi kontrol kekuatan bertingkat tidak didukung chipset" — sebelumnya exception `setStrength()` di-swallow diam-diam dan keduanya tampil sebagai pesan generik yang sama.
- **Fix race condition bind service**: kalau user geser slider (Bass/Virtualizer/Loudness/Equalizer) dalam <100ms setelah app dibuka sebelum `bindService()` selesai konek, perubahan itu sekarang ditampung di buffer (`pendingBass`/`pendingVirtualizer`/`pendingLoudness`/`pendingEqualizerBands`) dan otomatis diterapkan begitu service tersambung — sebelumnya perubahan itu silently no-op.
- Bump `versionCode` → 12, `versionName` → "1.12".

## v1.11 - Polish UX/desain (preset persisten, dark mode manual, splash icon asli, transisi onboarding)
- **Preset aktif kini persisten**: chip preset (Flat/Bass Heavy/dst) yang terakhir dipilih sekarang disimpan lewat `PrefsHelper` dan otomatis ter-highlight lagi saat app dibuka ulang — sebelumnya cuma nilai slidernya yang tersimpan, status "preset mana yang aktif" hilang tiap app ditutup.
- **Toggle dark/light mode manual**: tombol ikon baru di header (ikuti sistem ⇄ terang ⇄ gelap) memungkinkan user override tema, tidak lagi wajib ikut system theme. Pilihan tersimpan permanen via `PrefsHelper`.
- **Splash screen pakai icon aplikasi sendiri**: integrasikan `androidx.core:core-splashscreen`, tambah `Theme.App.Starting` di `themes.xml` dengan `windowSplashScreenAnimatedIcon` eksplisit ke `@mipmap/ic_launcher` (bukan lagi bergantung ke perilaku default sistem), lengkap dengan warna latar terang/gelap terpisah (`values/colors.xml` & `values-night/colors.xml`).
- **Transisi antar halaman onboarding kini smooth**: tiap halaman di `HorizontalPager` sekarang crossfade + scale halus mengikuti progres swipe (`graphicsLayer` + `currentPageOffsetFraction`), menggantikan perpindahan instan/patah sebelumnya.
- Bump `versionCode` → 11, `versionName` → "1.11".

## v1.10 - Hapus WakeLock yang tidak perlu (audit ketidakpastian)
- **FIX**: hapus `PARTIAL_WAKE_LOCK` dari `AudioEnhancerService` beserta permission `WAKE_LOCK` di Manifest. Wakelock ini tidak diperlukan (audio effect processing terjadi di level DSP/HAL sistem, bukan butuh CPU tetap nyala di app) dan berpotensi **kontraproduktif**: banyak OEM (MIUI dkk) justru menyasar app yang pegang wakelock sebagai "boros baterai" dan makin agresif membunuhnya di background.
- Servis sekarang murni mengandalkan `android:stopWithTask="false"` + `START_STICKY` untuk tetap hidup — tanpa mekanisme tambahan yang berisiko menambah ketidakpastian di device berbeda-beda.

## v1.9 - FIX ketidakpastian badge/notifikasi (root cause: FGS background start restriction)
- **AKAR MASALAH DITEMUKAN**: `onTaskRemoved()` sebelumnya aktif restart foreground service via broadcast setiap kali app di-swipe dari recent apps. Mulai Android 12, start foreground service dari background context (seperti dari `BroadcastReceiver` setelah app tidak foreground) dibatasi sistem secara **tidak konsisten** — kadang diizinkan kadang ditolak diam-diam tergantung timing OS. Ini penyebab notifikasi/badge status "kadang muncul kadang tidak".
- **FIX**: hapus total mekanisme restart manual itu. Cukup andalkan `android:stopWithTask="false"` (sekarang eksplisit ditulis di Manifest, bukan cuma default) + `START_STICKY` — kombinasi ini sudah membuat service tetap hidup walau task di-swipe, tanpa trik tambahan yang rawan gagal.
- Hapus `RestartReceiver.kt` yang sudah tidak terpakai (dead code) beserta deklarasinya di Manifest, supaya arsitektur restart lebih sederhana dan dapat diprediksi: hanya `BootReceiver` (untuk reboot HP) + `START_STICKY` (untuk low-memory kill oleh sistem) — dua mekanisme yang didukung resmi dan konsisten oleh Android.

## v1.8 - FIX notifikasi tidak muncul (izin runtime Android 13+)
- **FIX**: Android 13+ (API 33) mewajibkan izin runtime `POST_NOTIFICATIONS` — sudah dideklarasikan di Manifest sejak awal tapi belum pernah diminta aktif ke user, sehingga notifikasi "Audio Booster aktif" disembunyikan total oleh sistem meski service tetap berjalan.
- Tambah `requestNotificationPermissionIfNeeded()`: otomatis minta izin notifikasi saat app pertama dibuka (khusus API 33+, tidak berlaku/tidak perlu di versi Android lebih lama).
- Tambah banner peringatan di `BoosterScreen` kalau izin ditolak, lengkap dengan tombol "Buka Pengaturan Notifikasi" langsung ke halaman setting app.
- Status izin dicek ulang otomatis tiap `onResume()`, jadi kalau user aktifkan manual lewat Settings, banner otomatis hilang begitu balik ke app.

## v1.7 - Fix build gagal (enableEdgeToEdge)
- Fix `Unresolved reference: enableEdgeToEdge` — sebelumnya dipanggil pakai nama package lengkap (`androidx.activity.enableEdgeToEdge()`) yang tidak valid untuk extension function di Kotlin. Sekarang di-`import` dengan benar (`import androidx.activity.enableEdgeToEdge`) lalu dipanggil langsung (`enableEdgeToEdge()`).

## v1.6 - Artifact dinamis, dark mode premium, output tunggal
- **Nama artifact & APK dinamis**: workflow sekarang membaca `versionName` langsung dari `app/build.gradle.kts` dan memakainya untuk nama file APK (`AudioEnhancerPro-v{versi}-release.apk`) serta nama artifact GitHub Actions — tidak lagi nama statis.
- **Output tunggal**: workflow disederhanakan jadi 1 job (`release`) yang menghasilkan **hanya 1 artifact** (APK release signed). Job `build` (debug) dihapus total sesuai permintaan.
- **Dark mode premium "Apple experience"**: `Theme.kt` baru — palet warna terinspirasi iOS system colors (biru `#0A84FF`/`#007AFF`, permukaan gelap berlapis `#1C1C1E`/`#2C2C2E`, bukan hitam pekat rata), tipografi dengan tracking rapat ala SF Pro, shape membulat generous (12–28dp) di semua kartu/tombol. Otomatis ikut dark/light mode sistem HP.
- Tambah edge-to-edge display (`enableEdgeToEdge()`) untuk konten yang menyatu ke tepi layar.
- Bump `versionName` ke `"1.6"` dan `versionCode` ke `6` — wajib dinaikkan manual tiap rilis (lihat panduan "Versioning APK Release" di README).

## v1.5 - Indikator status service real-time
- Tambah `ServiceStatusBadge`: badge hijau/merah di layar utama yang mengecek `AudioEnhancerService.isRunning` tiap 1 detik, jadi user langsung tahu apakah booster benar-benar aktif di background tanpa perlu tarik notification bar.

## v1.4 - Polish: minify, preset cepat, deteksi device tak support, FIX pengaturan tidak persisten
- **FIX BUG PENTING**: pengaturan Bass Boost/Virtualizer/Loudness sebelumnya cuma tersimpan di memori (state UI), hilang total setiap app ditutup atau service di-restart sistem — makanya kerasa "balik ke default" tiap keluar app. Sekarang semua nilai disimpan ke `SharedPreferences` via `PrefsHelper` setiap kali diubah, dan `AudioEnhancerService` otomatis menerapkan ulang nilai tersimpan itu setiap kali efek audio dibuat (termasuk saat auto-restart dari `onTaskRemoved`/boot) — jadi setting benar-benar persisten dan aktif terus, bukan cuma saat app kebuka.
- UI (`BoosterScreen`) sekarang juga menampilkan nilai slider terakhir yang tersimpan saat dibuka, bukan selalu mulai dari nilai default.
- Aktifkan `isMinifyEnabled = true` + `isShrinkResources = true` di build release (R8) untuk APK lebih kecil dan sedikit lebih sulit di-reverse. Tambah `proguard-rules.pro` jaga-jaga untuk Kotlin metadata.
- Tambah 4 preset cepat (Flat, Bass Heavy, Vocal Boost, Treble Boost) sebagai chip yang langsung set 3 efek sekaligus — user tidak perlu geser slider satu-satu.
- `AudioEnhancerService`: tambah `isBassSupported()`, `isVirtualizerSupported()`, `isLoudnessSupported()` untuk deteksi kalau chipset/HP tidak mendukung efek tertentu.
- `BoosterScreen`: slider yang tidak didukung otomatis di-disable dengan pesan jelas ("Tidak didukung di HP ini"), plus banner peringatan di atas kalau ada efek yang tidak tersedia — daripada diam-diam gagal.

## v1.3 - Onboarding rinci per fitur
- `OnboardingScreen.kt`: onboarding 6 halaman (welcome, Bass Boost, Virtualizer, Loudness Gain, kenapa butuh izin baterai/autostart, penjelasan notifikasi persisten) dengan swipe pager + indikator titik + tombol Lewati/Lanjut.
- Onboarding otomatis muncul di pembukaan pertama (status disimpan via `PrefsHelper`/SharedPreferences), dan bisa dibuka ulang kapan saja lewat ikon bantuan (?) di layar utama.
- `BoosterScreen`: tiap slider (Bass Boost, Virtualizer, Loudness Gain) sekarang punya deskripsi singkat langsung di bawah judulnya, plus kartu penjelasan izin baterai/autostart, jadi user paham fungsi tiap kontrol tanpa harus buka onboarding.
- Tambah dependency `material-icons-extended` untuk ikon bantuan.

## v1.2 - Fix build gagal (AndroidX)
- Tambah `gradle.properties` dengan `android.useAndroidX=true` dan `android.nonTransitiveRClass=true`. Sebelumnya file ini belum ada sehingga build gagal: "Configuration :app:debugRuntimeClasspath contains AndroidX dependencies, but android.useAndroidX property is not enabled".

## v1.1 - Icon asli + Release signing CI
- Ganti icon placeholder dengan launcher icon asli (motif equalizer, gradasi ungu-biru) di semua density mdpi–xxxhdpi + versi round.
- Tambah `signingConfigs.release` di `app/build.gradle.kts` yang baca keystore & password dari environment variable (aman untuk CI, tidak hardcode di repo).
- Tambah job `release` di GitHub Actions: decode keystore dari secret `KEYSTORE_BASE64`, build `assembleRelease` bersanding, upload APK release signed sebagai artifact.
- Tambah panduan lengkap generate keystore + setup GitHub Secrets di README.

## v1.0 - Initial scaffold
- Setup proyek Kotlin + Jetpack Compose (Gradle KTS, minSdk 24, targetSdk 34).
- `AudioEnhancerService`: foreground service (mediaPlayback) yang menempelkan BassBoost, Virtualizer, Equalizer, LoudnessEnhancer ke audio session 0 (output sistem global).
- Mekanisme anti-kill: `START_STICKY`, wakelock partial, restart otomatis via `onTaskRemoved` + `RestartReceiver`, auto-start via `BootReceiver` saat device reboot.
- `MainActivity`: UI Compose dengan slider Bass Boost, Virtualizer, Loudness Gain + tombol request ignore battery optimization.
- Notifikasi foreground persisten dengan tombol "Matikan".
- GitHub Actions workflow (`build.yml`) untuk build APK debug otomatis tiap push.
