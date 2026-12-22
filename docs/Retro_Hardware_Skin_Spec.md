# Agnostic Retro Hardware Skin System (Android Compose)

Dokumen spesifikasi arsitektur dan token desain untuk antarmuka **Retro Hardware Maximalist** pada **Android Jetpack Compose**. Dirancang **100% Agnostik** (tidak terikat domain musik, keuangan, catatan, atau IoT) serta mematuhi aturan **Zero-Recomposition (Bake-Once)** agar performa rendering tetap ringan dan mata tetap nyaman dalam mode gelap.

---

## 1. Filosofi Distribusi Warna (Aturan 70 / 20 / 10)
Untuk menghindari kelelahan mata akibat layar monokrom fosfor penuh, gunakan rasio distribusi berikut:
* **70% Bodi Sasis Logam Netral:** Abu-abu arang hangat (*Warm Charcoal/Slate*) untuk permukaan utama, bezel, dan panel tombol.
* **20% Layar Display (Multi-Preset):** Kaca tampilan dengan 5 profil pilihan (3 non-phosphor yang sangat kalem + 2 phosphor redup).
* **10% Multi-Aksen Studio:** Indikator lampu LED, jarum analog, dan label teknis bernuansa studio analog.

### A. Token Sasis & Aksen (`AgnosticChassisPalette`)
| Token | Kode Hex ARGB | Fungsi Visual |
| :--- | :--- | :--- |
| `canvasBg` | `0xFF101111` | Latar belakang paling dasar layar |
| `chassisBody` | `0xFF191B1A` | Permukaan sasis logam utama |
| `panelSurface` | `0xFF202322` | Permukaan tombol dan modul timbul |
| `recessedSlot` | `0xFF111312` | Cekungan slot instrumen dan layar |
| `bevelLight` | `0x14FFFFFF` | Garis pantulan tepi atas (highlight) |
| `bevelDark` | `0xB8000000` | Bayangan tepi bawah (inset shadow) |
| `inkPrimary` | `0xFFD8D5CD` | Teks utama putih tulang pudar |
| `inkSecondary` | `0xFF90948E` | Label sekunder abu-abu hangat |
| `inkEngraved` | `0xFF626661` | Teks ukiran logam/port konektor |
| `ledAmber` | `0xFFE09F5A` | Indikator aktif utama & jarum skala |
| `ledTerracotta` | `0xFFCC6B5A` | Zona batas atas / peringatan / puncak |
| `ledSage` | `0xFF85B59B` | Status siap / aktif normal |
| `ledCyan` | `0xFF76B5C5` | Telemetri sekunder / sinkronisasi |
| `stickerOchre` | `0xFFC98D55` | Stempel QC / label serial pabrik |

### B. 5 Profil Layar (`RetroScreenPreset`)
| Preset | Kategori | `screenBg` | `primaryInk` | `secondaryInk` | `scanlineAlpha` |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Walnut Hi-Fi** | Non-Phosphor | `0xFF1C1613` | `0xFFE6D5C3` | `0xFFD98A54` | `0.04f` |
| **E-Ink Paper** | Non-Phosphor | `0xFF1D1D1B` | `0xFFD2CEC2` | `0xFFB8705C` | `0.03f` |
| **Smoked OLED** | Non-Phosphor | `0xFF0C0E10` | `0xFFCFD8DC` | `0xFF76B5C5` | `0.03f` |
| **P31 Sage** | Phosphor Kalem | `0xFF0F1512` | `0xFF8FB89E` | `0xFFE09F5A` | `0.20f` |
| **P3 Amber** | Phosphor Kalem | `0xFF16110C` | `0xFFDCA268` | `0xFF85B59B` | `0.20f` |

---

## 2. Arsitektur Zero-Recomposition (Bake-Once)
Saat mengimplementasikan skin ini di Jetpack Compose, wajib terapkan dua mekanisme berikut:

1. **Baking Dekorasi Statis (`Modifier.drawWithCache`):**
   * Seluruh elemen dekoratif padat (**8 sekrup Phillips**, **kisi ventilasi samping**, **garis sikat logam horizontal**, **grid kalibrasi**, **scanlines**, dan **vignette**) harus digambar di dalam blok `drawWithCache`.
   * Geometri hanya dihitung dan dipanggang **satu kali** saat ukuran komponen ditetapkan, sehingga tidak pernah mengeksekusi ulang alokasi objek saat state UI berubah.
   * Dilarang keras membuat sekrup atau kisi ventilasi menggunakan tumpukan `Box` atau `Spacer` Composable.
2. **Animasi Fase Draw (`State Provider Lambda`):**
   * Komponen yang bergerak cepat (jarum meteran, gelombang sinyal, sudut rotasi roda) wajib menerima lambda seperti `normalizedProvider: () -> Float` dan dibaca langsung di dalam `Canvas { ... }`.
   * Pendekatan ini melewati fase *Composition* dan *Layout*, langsung mengeksekusi fase *Draw* di GPU.

---

## 3. Katalog 8 Primitif UI Agnostik
Gunakan blok penyusun berikut untuk merakit antarmuka aplikasi Android jenis apa pun:

1. **`RetroChassisShell(unitCode, stampLabel, activePreset, onPresetChange, content)`**
   * Kontainer utama dengan plat nomor seri di kiri atas, stempel QC di kanan atas, bilah pengalih 5 preset layar, dan bingkai sasis ber-sekrup.
2. **`RetroDisplayViewport(tokens, headerLeft, headerRight, body)`**
   * Bingkai layar kaca cekung bertekstur grid halus dan vignette. Slot `body` bebas diisi teks telemetri, daftar tugas, ringkasan saldo, atau kontrol media.
3. **`AnalogNeedleGauge(gaugeLabel, normalizedProvider)`**
   * Meteran jarum analog berlatar pendar hangat dengan busur skala normal & zona merah. Menerima nilai `0.0f..1.0f` untuk metrik numerik apa pun (CPU, progres target, intensitas, volume).
4. **`DualWaveMonitor(tokens, isActive, amplitudeProvider)`**
   * Visualisasi dua gelombang harmonik (`primaryInk` & `secondaryInk`) untuk menampilkan aktivitas proses, detak fokus, atau sinyal secara *real-time*.
5. **`MechanicalRotorModule(moduleTitle, specBadge, centerBadge, isRunning)`**
   * Modul dua roda bergigi yang berputar mulus via rotasi GPU saat `isRunning = true` sebagai indikator proses aktif (timer berjalan, sinkronisasi, pemutaran).
6. **`HardwareRotaryDial(label, value, onValueChange)`**
   * Kenop putar bertekstur radial dengan deteksi gestur seret (*drag gesture*) untuk mengatur nilai kontinu `0.0f..1.0f`.
7. **`HardwareToggleSwitch(label, checked, onCheckedChange)`**
   * Sakelar tuas logam 2-posisi dengan lampu indikator LED hijau sage di bagian atas untuk pengaturan boolean.
8. **`HardwareTactileButton(label, isActive, onClick)` & `HardwarePortBadge(label)`**
   * Tombol mekanis dengan lampu status LED dan elemen dekoratif port soket TRS industrial untuk memperkuat estetika perangkat keras.
