# Theme Specification: 04. Synthwave Noir (Neon Malam Kalem)

**Architecture Role:** Modular Skin Layer (`data-theme="synthwave"`)  
**Engine Dependency:** Agnostic 3D Relief Engine (`+Z` Extruded / `-Z` Recessed)  
**App Binding:** None (100% Application-Agnostic — suitable for Web, Dashboard, Creative Tools, Media, or Editorial)

---

## 1. Visual Concept & Inspiration
Terinspirasi dari sinematografi malam *Drive (2011)*, *Tron: Legacy*, dan estetika *Outrun* dewasa yang membuang silau neon berlebihan. Warna magenta-violet diredam di atas aspal tengah malam (*Midnight Asphalt*) dengan garis kisi perspektif yang dipahat cekung ke dalam permukaan.

---

## 2. Calm Dark Color Palette & Anti-Camouflage Luminance Steps

| Token Variable | Hex Code | Role & Visual Function |
| :--- | :--- | :--- |
| `--z-canvas-bg` | `#0F1119` | **Midnight Asphalt** — Kanvas dasar aplikasi |
| `--z-surface-elevated` | `#181C2A` | **Deep Indigo Glass** — Permukaan komponen timbul (`+Z`) |
| `--z-surface-recessed` | `#08090E` | **Abyssal Night Well** — Dasar wadah/slot cekung (`-Z`) |
| `--z-rim-light` | `#353D59` | **Twilight Steel Rim** — Garis pemisah tepi atas-kiri & batas dinding luar |
| `--z-rim-dark` | `#05060A` | **Noir Cavity Shadow** — Bayangan dalam sudut cekung tanpa *blur* |
| `--z-extrude-1` | `#131622` | **Extrusion Layer 1** — Dinding kedalaman timbul tingkat pertama |
| `--z-extrude-2` | `#0C0E16` | **Extrusion Layer 2** — Dinding kedalaman timbul tingkat kedua |
| `--z-extrude-3` | `#06070B` | **Extrusion Layer 3** — Dinding kedalaman timbul tingkat ketiga |
| `--theme-accent` | `#9E2A6B` | **Muted Neon Magenta-Violet** — Blok warna dominan & fokus interaktif |
| `--theme-accent-hi` | `#C84B91` | **Noir Orchid Rim** — Garis kunci tepi pada blok aksen |
| `--theme-accent-lo` | `#5C143D` | **Deep Plum Extrude** — Dinding ekstrusi gelap khusus blok aksen |
| `--z-text-main` | `#D5D9E8` | **Cool Chrome Mist** — Tipografi utama kontras nyaman |
| `--z-text-muted` | `#7E87A6` | **Dusk Indigo Grey** — Label teknis, metadata, dan teks sekunder |

---

## 3. Shape Language & Architectural Ornaments
* **Corner & Contour Geometry:** Sudut tajam modern berbevel tipis (`2px`) pada kontainer dan kontrol, dipadukan dengan siluet lingkaran terbelah garis horizontal pada elemen fokus.
* **Primary Feature Container:** Wadah persegi cekung (`-Z`) berlatar kisi-kisi perspektif (*Horizon Grid*) yang menaungi cakram matahari malam terbelah garis.
* **Signature Ornaments:**
  * **Engraved Horizon Grid:** Pola garis kotak perspektif tipis yang dipahat di dasar cekungan maupun kanvas.
  * **Sliced Solar Disc:** Elemen lingkaran aksen yang terpotong celah horizontal sejajar di bagian bawahnya.
* **Typography Pairing:**
  * **Display / Heading:** Wide-Tracked Geometric Sans (`Inter`, `Montserrat` dengan *letter-spacing* `+0.14em` uppercase).
  * **Data / Controls:** Technical Monospace (`JetBrains Mono`).

---

## 4. Agnostic CSS Theme Tokens

```css
[data-theme="synthwave"] {
  /* Surface & Luminance Steps */
  --z-canvas-bg: #0F1119;
  --z-surface-elevated: #181C2A;
  --z-surface-recessed: #08090E;

  /* Anti-Camouflage Rim & Extrusion */
  --z-rim-light: #353D59;
  --z-rim-dark: #05060A;
  --z-extrude-1: #131622;
  --z-extrude-2: #0C0E16;
  --z-extrude-3: #06070B;

  /* Primary Accent */
  --theme-accent: #9E2A6B;
  --theme-accent-hi: #C84B91;
  --theme-accent-lo: #5C143D;

  /* Typography */
  --z-text-main: #D5D9E8;
  --z-text-muted: #7E87A6;
  --font-display: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif;
  --font-tech: 'JetBrains Mono', monospace;

  /* Shape Primitives */
  --shape-container-radius: 2px;
  --shape-control-radius: 2px;
  --shape-well-radius: 2px;
}
```
