# Theme Blueprint: SUBZERO CARTOGRAPHY (Cryo-Bathymetric Precision)

**Architecture Compatibility:** `Core_3D_Relief_Engine_Pure-v2.md` (Straight Orthographic Vertical `+Z` / `-Z`, `X = 0px`)  
**Application Binding:** 100% Application-Agnostic (Web Apps, Dashboards, Creative Tools, Media, Editorial, & Portals)  
**Design Posture:** Calm Dark, Anti-Mainstream, Zero Plastic Gloss, High-Craft Tactile Relief  

---

## 1. Filosofi & Identitas Tema (Why It Is Iconic)

**Subzero Cartography** terinspirasi dari **instrumen pemetaan dasar laut dalam (*bathymetry*)** dan **stasiun riset glasial Arktik era Analog-Digital**. Alih-alih memakai tema *cyberpunk* atau *minimalis hitam-putih* yang sudah terlalu umum, tema ini menghadirkan estetika **ruang kendali oseanografi**: tenang, presisi matematis, dingin, dan berwibawa.

* **Karakter Visual:** Permukaan logam *anodized* biru-abu-abu gelap yang diredam, dipadukan dengan ukiran garis kontur kedalaman (*bathymetric contour lines*), tanda bidik silang (*fiducial crosshairs*), serta aksen warna **Glacial Teal-Cyan yang telah diredam (*Desaturated Boreal Teal*)** agar mata tidak lelah.
* **Keseimbangan Emosi:** Memberikan rasa fokus mendalam (*deep focus*), ketenangan klinis, dan keandalan instrumen ilmiah tanpa terlihat kaku seperti spreadsheet.

---

## 2. Sistem Warna & Kontrak Luminansi Anti-Camouflage

Seluruh warna dikalibrasi dengan saturasi rendah-menengah agar tetap kalem di ruangan gelap, sekaligus menjaga jarak luminansi tegas antar-sumbu Z (`+Z`, `0Z`, `-Z`) untuk kompatibilitas penuh dengan mesin relief vertikal lurus (`X = 0px`).

### A. Tabel Token Permukaan & Struktur (Host Contract)

| Token Variable | Hex | RGB | Luminance Role | Deskripsi Material |
| :--- | :--- | :--- | :--- | :--- |
| `--z-surface-elevated` | `#19212B` | `25, 33, 43` | **`+Z` Elevated** | **Anodized Hull Slate** — Permukaan bidang timbul |
| `--z-canvas-bg` | `#10161D` | `16, 22, 29` | **`0Z` Canvas** | **Abyssal Trench Navy** — Kanvas dasar ruang kerja |
| `--z-surface-recessed` | `#090D12` | `9, 13, 18` | **`-Z` Recessed** | **Bathymetric Cavity** — Dasar rongga & slot cekung |
| `--z-rim-light` | `#354457` | `53, 68, 87` | **Rim Light Lock** | **Frost Steel Edge** — Garis kunci tepi bawah ekstrusi & bibir cekungan |
| `--z-rim-dark` | `#05080B` | `5, 8, 11` | **Rim Dark Lock** | **Trench Shadow** — Bayangan dinding atas cekungan & alur pahat |
| `--z-extrude-1` | `#141B24` | `20, 27, 36` | **Extrusion L1** | Dinding ketebalan vertikal lapis ke-1 |
| `--z-extrude-2` | `#0F141B` | `15, 20, 27` | **Extrusion L2** | Dinding ketebalan vertikal lapis ke-2 |
| `--z-extrude-3` | `#0A0E13` | `10, 14, 19` | **Extrusion L3** | Dinding ketebalan vertikal lapis ke-3 |

### B. Tabel Token Aksen, Semantik & Tipografi

| Token Variable | Hex | RGB | Peran Visual |
| :--- | :--- | :--- | :--- |
| `--theme-accent` | `#1F6E7A` | `31, 110, 122` | **Boreal Trench Teal** — Blok aksen utama (kalem, tidak neon) |
| `--theme-accent-hi` | `#4A9CA8` | `74, 156, 168` | **Glacial Ice Rim** — Garis kunci tepi terang khusus blok aksen |
| `--theme-accent-lo` | `#103D45` | `16, 61, 69` | **Deep Fjord Extrude** — Dinding ekstrusi vertikal bawah blok aksen |
| `--theme-secondary` | `#7A5C38` | `122, 92, 56` | **Oxidized Brass Marker** — Penanda koordinat sekunder (sangat hemat) |
| `--z-text-main` | `#CFD9E3` | `207, 217, 227` | **Polar Mist** — Teks utama kontras tinggi namun lembut di mata |
| `--z-text-muted` | `#75879B` | `117, 135, 155` | **Sonar Slate** — Label koordinat, metadata, dan teks sekunder |
| `--state-ok` | `#2E6F5E` | `46, 111, 94` | **Kelp Emerald** — Status aktif/normal kalem |
| `--state-warn` | `#8F652E` | `143, 101, 46` | **Amber Beacon** — Peringatan terukur |
| `--state-alert` | `#8C3B3B` | `140, 59, 59` | **Signal Rust** — Bahaya/kesalahan tanpa silau merah murni |

### B2. Nada Peta Multi-Warna (Batch 486)

Permukaan, rim, dan ekstrusi tetap. Warna tambahan hanya untuk ikon/lencana ubin, slider fitur, garis kontur latar, penanda, bar header, dan spektrum.

| Nada | Hex | Dipakai untuk |
| :--- | :--- | :--- |
| Teal Gletser | `#4A9CA8` | `primary`, kontrol, puncak kontur 1 |
| Periwinkle Arus Dalam | `#8E9FD6` | Virtualizer, backup, dump audio, puncak kontur 2, `tertiary` |
| Lavender Kabut | `#B09AC9` | Kompresor/vokal/kejernihan, tampilan |
| Sage Kelp | `#8FBA9B` | Loudness, izin, baterai, puncak kontur 3 |
| Pasir Beting | `#D2B07C` | Preset, EQ, penanda bidik |
| Koral Suar | `#D69585` | Bass, bantuan, laporan bug |

`--theme-secondary` rim (pin kuningan) diterangkan `#A88456` -> `#C9A574`.

### C. Rasio Proporsi Penggunaan Warna (65 / 25 / 8 / 2)
* **65% Kanvas & Rongga Gelap (`#10161D` & `#090D12`):** Mendominasi ruang kerja untuk meredam kelelahan mata.
* **25% Permukaan Instrumen Timbul (`#19212B`):** Membentuk struktur panel dan kartu yang terangkat rapi.
* **8% Aksen Boreal Teal (`#1F6E7A`):** Hanya dipakai pada elemen fokus utama, indikator aktif, atau satu blok jangkar (*anchor block*).
* **2% Penanda Kuningan Redup (`#7A5C38`):** Khusus untuk titik koordinat mikro (*fiducial marks*) dan jarum penunjuk skala.

---

## 3. Bahasa Bentuk (Anti-Mainstream Shape Language)

Tema ini menghindari kotak membulat generik (`border-radius: 12px`) maupun sudut terpotong klise di keempat sisi. Sebagai gantinya, Subzero Cartography menggunakan **Geometri Instrumen Batimetri**:

1. **Bidang Nol Sudut (`0px`) sebagai Standar Utama:**  
   Seluruh kartu, tombol, dan slot menggunakan sudut siku `0px` agar menyatu sempurna dengan dinding ekstrusi vertikal lurus (`X = 0px`).
2. **Asymmetric Corner Notch (Takik Sudut Tunggal):**  
   Hanya pada kontainer jangkar utama (*Primary Anchor Container*), **satu sudut kanan-atas** dipotong miring `18px` (`clip-path: polygon(0 0, calc(100% - 18px) 0, 100% 18px, 100% 100%, 0 100%)`), menyerupai kartu indeks peta topografi fisik.
3. **Bathymetric Step-Well (Sumur Bertingkat Konsentris):**  
   Wadah visual atau area fokus utama dibuat bertingkat dua lapis ke dalam (`-Z` luar → `-Z` dalam) dengan perbandingan proporsi **16 : 9** atau **1 : 1**, menciptakan efek seperti jendela sonar yang menjorok ke dalam panel baja.
4. **Hairline Calibration Scales (Bilah Skala Kalibrasi):**  
   Bilah progres atau pemisah bagian menggunakan garis skala penggaris (*vernier scale*) alih-alih garis polos biasa.

---

## 4. Sistem Ornamen Khas & Tekstur Relief (Non-Tacky)

Setiap ornamen berfungsi sebagai penanda struktur (bukan sekadar hiasan tempelan) dan memanfaatkan pahatan cekung (`-Z`) maupun timbul (`+Z`):

* **1. Fiducial Crosshairs (`+` Penanda Bidik Sudut):**  
  Tanda silang mikro berukuran `9px x 9px` dengan ketebalan `1px` di sudut dalam wadah cekung, meniru tanda kalibrasi lensa optik pemetaan.
* **2. Bathymetric Topographic Contour (Pola Garis Kontur Kedalaman):**  
  Pola garis gelombang topografi tipis dengan opasitas rendah (`6%–8%`) yang hanya muncul di dasar rongga cekung (`.z-recessed`) untuk memberi tekstur kedalaman laut tanpa mengganggu keterbacaan teks di atasnya.
* **3. Vernier Ruler Ticks (Garis Skala Penggaris Terukir):**  
  Deretan garis vertikal pendek (`4px` dan `8px`) di sepanjang tepi bawah pemisah horizontal (`.z-groove-x`), memberikan nuansa alat ukur presisi.
* **4. Brass Datum Pin (Pin Referensi Kuningan):**  
  Satu titik bulat mikro (`5px`) berwarna `--theme-secondary` (`#7A5C38`) yang ditanam timbul di samping judul modul utama sebagai titik nol koordinat.

---

## 5. Aturan Tipografi & Hierarki Teknis

* **Font Utama (UI & Heading):** Geometric Grotesque bersih (`Inter`, `IBM Plex Sans`, atau `Plus Jakarta Sans`) dengan *letter-spacing* sedikit rapat (`-0.01em`) pada judul besar agar terasa padat seperti cetakan instrumen.
* **Font Sekunder (Data, Angka, Kode):** Technical Monospace (`JetBrains Mono`, `IBM Plex Mono`, atau `Space Mono`) dengan fitur `font-variant-numeric: tabular-nums` wajib aktif agar deretan angka sejajar vertikal.
* **Aturan Penulisan Label:** Gunakan format kode koordinat atau singkatan teknis ringkas berhuruf kapital dengan *tracking* lebar (`letter-spacing: 0.14em`), misalnya `SEC // 04-N` atau `DEPTH : -420M`.

---

## 6. Implementasi CSS Lengkap (Siap Tempel)

Kode berikut sudah selaras penuh dengan `Core_3D_Relief_Engine_Pure-v2.md` (ekstrusi vertikal lurus `0px +Y` dan nol sudut `0px`).

```css
/* ==========================================================================
   THEME: SUBZERO CARTOGRAPHY (CRYO-BATHYMETRIC PRECISION)
   - 100% Compatible with Straight Orthographic 3D Relief Engine (X = 0px)
   - Zero-corner (0px) default with single-corner cartographic notch option
   - Application-agnostic
   ========================================================================== */

[data-theme="subzero-cartography"] {
  /* 1. Host Luminance Contract (+Z / 0Z / -Z) */
  --z-surface-elevated: #19212B;
  --z-canvas-bg: #10161D;
  --z-surface-recessed: #090D12;

  /* 2. Dual-Edge Rim Locks & Vertical Extrusion Layers */
  --z-rim-light: #354457;
  --z-rim-dark: #05080B;
  --z-extrude-1: #141B24;
  --z-extrude-2: #0F141B;
  --z-extrude-3: #0A0E13;

  /* 3. Muted Boreal Palette & Semantic Tokens */
  --theme-accent: #1F6E7A;
  --theme-accent-hi: #4A9CA8;
  --theme-accent-lo: #103D45;
  --theme-secondary: #7A5C38;

  --z-text-main: #CFD9E3;
  --z-text-muted: #75879B;

  --state-ok: #2E6F5E;
  --state-warn: #8F652E;
  --state-alert: #8C3B3B;

  /* 4. Zero-Corner Geometry & Typography */
  --shape-radius: 0px;
  --font-ui: 'IBM Plex Sans', 'Inter', -apple-system, sans-serif;
  --font-mono: 'JetBrains Mono', 'IBM Plex Mono', monospace;
}

/* ==========================================================================
   THEME-SPECIFIC ACCENTS & ORNAMENT UTILITIES
   ========================================================================== */

/* Blok Aksen Timbul Vertikal Lurus (+Z Boreal Teal) */
[data-theme="subzero-cartography"] .sc-accent-raised {
  background-color: var(--theme-accent);
  color: var(--z-text-main);
  border: 1px solid var(--theme-accent-hi);
  border-radius: 0px;
  box-shadow:
    0px 1px 0 var(--theme-accent-lo),
    0px 2px 0 var(--theme-accent-lo),
    0px 3px 0 var(--theme-accent-lo),
    0px 4px 0 var(--theme-accent-hi);
}

/* Kontainer Jangkar dengan Takik Peta Tunggal (Single Top-Right 18px Notch) */
[data-theme="subzero-cartography"] .sc-map-notch {
  clip-path: polygon(
    0 0,
    calc(100% - 18px) 0,
    100% 18px,
    100% 100%,
    0 100%
  );
}

/* Tekstur Latar Cekung: Kisi Koordinat Batimetri Halus */
[data-theme="subzero-cartography"] .sc-bathymetry-grid {
  background-color: var(--z-surface-recessed);
  background-image:
    linear-gradient(to right, rgba(53, 68, 87, 0.16) 1px, transparent 1px),
    linear-gradient(to bottom, rgba(53, 68, 87, 0.16) 1px, transparent 1px);
  background-size: 24px 24px;
}

/* Ornamen 1: Skala Penggaris Terukir (Vernier Scale Divider) */
[data-theme="subzero-cartography"] .sc-vernier-scale {
  height: 8px;
  width: 100%;
  border-top: 1px solid var(--z-rim-dark);
  box-shadow: inset 0px 1px 0 var(--z-rim-light);
  background-image:
    repeating-linear-gradient(
      to right,
      var(--z-rim-light) 0px,
      var(--z-rim-light) 1px,
      transparent 1px,
      transparent 8px
    ),
    repeating-linear-gradient(
      to right,
      var(--theme-accent-hi) 0px,
      var(--theme-accent-hi) 1px,
      transparent 1px,
      transparent 40px
    );
  background-size: 100% 4px, 100% 8px;
  background-repeat: no-repeat;
  background-position: top left;
}

/* Ornamen 2: Pin Koordinat Kuningan Redup (+Z Brass Datum Pin) */
[data-theme="subzero-cartography"] .sc-datum-pin {
  display: inline-block;
  width: 6px;
  height: 6px;
  background-color: var(--theme-secondary);
  border: 1px solid #A88456;
  box-shadow: 0px 1px 0 var(--z-rim-dark);
  vertical-align: middle;
}

/* Ornamen 3: Penanda Bidik Sudut (Fiducial Crosshair) */
[data-theme="subzero-cartography"] .sc-fiducial {
  position: relative;
}
[data-theme="subzero-cartography"] .sc-fiducial::before,
[data-theme="subzero-cartography"] .sc-fiducial::after {
  content: "+";
  position: absolute;
  font-family: var(--font-mono);
  font-size: 11px;
  line-height: 1;
  color: var(--z-rim-light);
  pointer-events: none;
}
[data-theme="subzero-cartography"] .sc-fiducial::before {
  top: 6px;
  left: 8px;
}
[data-theme="subzero-cartography"] .sc-fiducial::after {
  bottom: 6px;
  right: 8px;
}
```

---

## 7. Panduan Penerapan Komponen Agnostik

Berikut cara memadukan kelas dari `Core_3D_Relief_Engine_Pure-v2.md` dengan tema **Subzero Cartography** pada elemen antarmuka umum apa pun:

* **Panel / Kartu Utama:** `<div class="z-raised sc-map-notch">...</div>`
* **Area Konten Cekung / Viewport / Input:** `<div class="z-recessed sc-bathymetry-grid sc-fiducial">...</div>`
* **Tombol Standar (Timbul ke Cekung Lurus):** `<button class="z-tactile">...</button>`
* **Tombol Aksi Utama / Item Terpilih:** `<button class="sc-accent-raised">...</button>`
* **Pemisah Bagian Presisi:** `<div class="sc-vernier-scale"></div>`
