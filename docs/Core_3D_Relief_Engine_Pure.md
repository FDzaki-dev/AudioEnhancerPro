# Core Specification: Agnostic 3D Relief Engine (`+Z` / `-Z` — Orthographic Vertical)

**Layer:** Core Depth & Lighting Physics Only  
**Lighting Axis:** Top-Down Overhead Orthographic (`X = 0px`, `Y = +offset`) — Zero Diagonal Shift  
**Theme Coupling:** None (Zero theme references, zero preset colors, zero accent overrides)  
**Geometry & Corner Coupling:** None (Fully compatible with zero-corner/sharp `0px` planes, curved surfaces, or arbitrary polygons)  

---

## 1. Core Principles

1. **Pure Z-Axis Physics Only**  
   Engine ini hanya mendefinisikan perilaku spasial sumbu Z (`+Z` timbul/extruded dan `-Z` cekung/recessed), pencahayaan tegak lurus dari atas, serta pemisahan kontras tepi. Seluruh keputusan warna, tipografi, dan tata letak diserahkan sepenuhnya kepada variabel lingkungan pemanggil (*host tokens*).
2. **Orthographic Top-Down Lighting (Straight Vertical Extrusion)**  
   Cahaya dikunci jatuh lurus dari atas (`0°` overhead) sehingga sumbu horizontal selalu `0px`. Dinding ekstrusi timbul tumbuh tegak lurus ke bawah (`0px 1px`, `0px 2px`, `0px 3px`) dan rongga cekung menjorok tegak lurus dari bibir atas (`inset 0px 3px`), tanpa kemiringan diagonal 45 derajat.
3. **Zero-Corner & Universal Geometry Compatibility**  
   Tidak ada aturan pembulatan sudut (`border-radius`) maupun pemotongan bidang (`clip-path`) di dalam engine ini. Secara bawaan bekerja presisi pada **bidang nol sudut (`0px` sharp orthogonal planes)**, dan secara otomatis mewarisi (`inherit`) kontur lengkung atau poligon jika induknya memiliki bentuk tertentu.
4. **Anti-Camouflage Dark-Surface Contrast**  
   Pada permukaan gelap, bayangan jatuh (*drop shadow*) tradisional menyatu dengan latar belakang. Engine ini menggunakan **Tangga Luminansi 3 Tingkat** dan **Dual-Edge Rim Locks** (garis batas terang 1px di ujung bawah dinding ekstrusi serta bibir pantulan dalam di sisi bawah cekungan) agar siluet 3D tetap terpisah tegas dari bidang dasar.

---

## 2. Required Host Luminance Contract (Anti-Camouflage Rules)

Agar efek `+Z` dan `-Z` tidak tersamarkan di atas latar gelap, sistem induk wajib menyediakan 8 variabel permukaan netral dengan jarak luminansi terukur:

| Host Token | Luminance Offset vs. Canvas | Structural Role |
| :--- | :--- | :--- |
| `--z-surface-elevated` | `+6%` hingga `+10%` lebih terang | Permukaan bidang timbul (`+Z`) |
| `--z-canvas-bg` | `0%` (Titik referensi dasar) | Bidang datar utama (`0Z`) |
| `--z-surface-recessed` | `-6%` hingga `-10%` lebih gelap | Dasar rongga/bidang cekung (`-Z`) |
| `--z-rim-light` | `+16%` hingga `+24%` lebih terang | Pengunci tepi bawah dinding timbul & pantulan bibir bawah cekungan |
| `--z-rim-dark` | `-10%` hingga `-14%` lebih gelap | Bayangan dinding atas dalam cekungan & garis pemisah alur pahat |
| `--z-extrude-1` | `-2%` dari `--z-surface-elevated` | Dinding ketebalan vertikal lapis ke-1 |
| `--z-extrude-2` | `-5%` dari `--z-surface-elevated` | Dinding ketebalan vertikal lapis ke-2 |
| `--z-extrude-3` | `-8%` dari `--z-surface-elevated` | Dinding ketebalan vertikal lapis ke-3 |

---

## 3. Core CSS Primitives (Straight Vertical & Zero-Corner)

```css
/* ==========================================================================
   AGNOSTIC 3D RELIEF ENGINE — CORE PRIMITIVES (STRAIGHT ORTHOGRAPHIC)
   - Zero diagonal 45-degree skew (strictly X = 0px)
   - Zero theme presets & zero forced border-radius (0px compatible)
   - Anti-camouflage vertical extrusion & dual-edge rim locking
   ========================================================================== */

/* 1. BIDANG TIMBUL (+Z VERTICAL EXTRUDED PLANE)
   Menonjol tegak lurus dari bidang 0Z dengan dinding ketebalan bawah & rim lock */
.z-raised {
  background-color: var(--z-surface-elevated);
  border: 1px solid var(--z-rim-light);
  border-radius: inherit;
  box-shadow:
    0px 1px 0 var(--z-extrude-1),
    0px 2px 0 var(--z-extrude-2),
    0px 3px 0 var(--z-extrude-3),
    0px 4px 0 var(--z-extrude-3),
    0px 5px 0 var(--z-rim-light);
}

/* 2. BIDANG TIMBUL TINGGI (+Z DEEP VERTICAL MONOLITH)
   Untuk elemen utama yang membutuhkan ketebalan vertikal lebih tinggi */
.z-raised-deep {
  background-color: var(--z-surface-elevated);
  border: 1px solid var(--z-rim-light);
  border-radius: inherit;
  box-shadow:
    0px 1px 0 var(--z-extrude-1),
    0px 2px 0 var(--z-extrude-1),
    0px 3px 0 var(--z-extrude-2),
    0px 4px 0 var(--z-extrude-2),
    0px 5px 0 var(--z-extrude-3),
    0px 6px 0 var(--z-extrude-3),
    0px 7px 0 var(--z-rim-light);
}

/* 3. BIDANG CEKUNG (-Z VERTICAL RECESSED CAVITY)
   Terpahat lurus ke dalam dengan bayangan dinding atas (inset 0px +Y)
   dan pantulan bibir terang 1px di sisi bawah (inset 0px -1px) */
.z-recessed {
  background-color: var(--z-surface-recessed);
  border: 1px solid var(--z-rim-light);
  border-radius: inherit;
  box-shadow:
    inset 0px 3px 0 var(--z-rim-dark),
    inset 0px 4px 0 var(--z-extrude-3),
    inset 0px -1px 0 var(--z-rim-light);
}

/* 4. BIDANG CEKUNG DALAM (-Z DEEP VERTICAL CAVITY)
   Untuk wadah/slot dengan kedalaman pahatan lurus maksimal */
.z-recessed-deep {
  background-color: var(--z-surface-recessed);
  border: 1px solid var(--z-rim-light);
  border-radius: inherit;
  box-shadow:
    inset 0px 5px 0 var(--z-rim-dark),
    inset 0px 6px 0 var(--z-extrude-3),
    inset 0px -1px 0 var(--z-rim-light);
}

/* 5. PERMUKAAN TAKTIL INTERAKTIF (+Z -> -Z VERTICAL PRESS)
   Timbul saat diam, turun tegak lurus ke bawah (translateY(2px)) saat ditekan */
.z-tactile {
  background-color: var(--z-surface-elevated);
  border: 1px solid var(--z-rim-light);
  border-radius: inherit;
  transition: transform 0.08s ease, box-shadow 0.08s ease, background-color 0.12s ease;
  box-shadow:
    0px 1px 0 var(--z-extrude-1),
    0px 2px 0 var(--z-extrude-2),
    0px 3px 0 var(--z-rim-light);
}

.z-tactile:active,
.z-tactile.is-active,
.z-tactile[aria-pressed="true"],
.z-tactile[aria-selected="true"] {
  background-color: var(--z-surface-recessed);
  transform: translateY(2px);
  box-shadow:
    inset 0px 3px 0 var(--z-rim-dark),
    inset 0px -1px 0 var(--z-rim-light);
}

/* 6. ALUR SAYATAN PAHAT (-Z ENGRAVED GROOVES)
   Garis pemisah struktur horizontal dan vertikal */
.z-groove-x {
  height: 2px;
  width: 100%;
  background-color: var(--z-rim-dark);
  border-bottom: 1px solid var(--z-rim-light);
}

.z-groove-y {
  width: 2px;
  height: 100%;
  background-color: var(--z-rim-dark);
  border-right: 1px solid var(--z-rim-light);
}

/* 7. RELIEF TIPOGRAFI (+Z VERTICAL EXTRUDED & -Z ETCHED) */
.z-text-raised {
  text-shadow:
    0px 1px 0 var(--z-extrude-2),
    0px 2px 0 var(--z-rim-dark);
}

.z-text-recessed {
  text-shadow:
    0px -1px 0 var(--z-rim-dark),
    0px  1px 0 var(--z-rim-light);
}
```

---

## 4. Zero-Corner & Orthographic Alignment Rules

* **Kesejajaran Sumbu Horizontal (`X = 0px`):**  
  Karena tidak ada pergeseran horizontal pada `box-shadow` maupun `transform` tombol tekan (`translateY(2px)`), tata letak grid tidak akan pernah bergeser ke samping saat elemen ditekan atau ditumpuk rapat.
* **Perilaku pada Bidang Nol Sudut (`0px`):**  
  Dinding ketebalan muncul sebagai pelat datar tegak lurus di sisi bawah elemen tanpa garis potong miring di sudut 90 derajat, serta tetap mewarisi kontur lengkung jika diterapkan pada komponen membulat.
* **Hierarki Penumpukan Sumbu Z:**
  * `.z-raised` → `.z-recessed` (Rongga cekung dipahat di atas permukaan timbul).
  * `.z-recessed` → `.z-raised` (Blok timbul berdiri tegak di dalam rongga cekung).
  * Pisahkan dua bidang `.z-raised` yang berdampingan menggunakan `.z-groove-x` atau `.z-groove-y` agar batas bidang tidak menyatu.
