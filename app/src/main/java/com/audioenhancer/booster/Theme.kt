package com.audioenhancer.booster

import androidx.compose.ui.graphics.StrokeCap
import kotlin.math.sin
import kotlin.math.cos
import android.os.Build
import android.graphics.Bitmap
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.em
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// ============================================================================
// BATCH 38 — tambahan (BUKAN rewrite ulang Batch 37): varian tema ke-3, awalnya
// "Skeuomorphism" ("theme custom Skeuomorphism dark mode yang asli") — toggle baru
// di Settings, SEJAJAR toggle Aurora Glass (bukan sub-opsinya), TIDAK mengubah/
// menghapus 2 varian glass Batch 37.
//
// BATCH 46 — UPGRADE FILOSOFI (diminta user eksplisit "Skeuomorphism -> Neumorphism
// ultra realistic+immersive, aksen Platinum+Ruby"): bahasa desain varian ke-3
// diganti dari skeuomorphism (bevel hard-edge, shadow Color.White/Black mentah)
// menjadi NEUMORPHISM genuine (soft-UI, shadow pasangan SEHUE base panel — pola
// yang sama seperti "Studio Equalizer" Batch 43, tapi palet & karakter beda total:
// platinum metalik netral-dingin + glow ruby jewel-tone, elevation/shadow LEBIH
// DALAM & sheen LEBIH KUAT dari Studio Equalizer untuk kesan "ultra realistic +
// immersive"). Semua token warna/brush di-RENAME `SkeuoXxx` -> `NeumoXxx` (ikut
// preseden Batch 34: pivot filosofi = rename total, bukan reuse nama lama) —
// `SkeuomorphismSkeuTokens`/`SkeuomorphismDarkColors`/`SkeuomorphismShapes` jadi
// `NeumorphismSkeuTokens`/`NeumorphismDarkColors`/`NeumorphismShapes`. TIDAK
// diubah (Protected Asset persistence key — data user lama harus tetap valid):
// enum `AppThemeStyle.SKEUOMORPHISM` & `PrefsHelper.APP_THEME_SKEUOMORPHISM`.
// Detail lengkap: `CHANGELOG.md` v1.83.0.
//
// BATCH 47 — user kirim screenshot + feedback: "kurang depth & tactile, ambient
// lighting-nya berasa bocor". Root cause: (1) `SkeuCard` cuma pakai 1 native
// `Modifier.shadow()` (default hitam, kontras rendah di atas panel gelap) + brush
// linear-gradient tunggal — gak ada shadow TERANG buat sisi "kena cahaya", padahal
// itu inti soft-UI neumorphism; (2) `skeuGlow` (SkeuomorphicComponents.kt) pakai
// radial 2-stop hard cutoff (`[color, Transparent]`) — falloff-nya kasar, kebaca
// sebagai "bocor" bukan "menyala ambient". Fix: `SkeuTokens` +2 field
// `shadowLightTint`/`shadowDarkTint` (NATIVE `Modifier.shadow(ambientColor=,
// spotColor=)`, BUKAN custom Paint/BlurMaskFilter — preseden Batch 14/32 larang
// hack blur custom krn gak reliable lintas API level), dipakai render 2 layer
// shadow terarah (terang kiri-atas + gelap kanan-bawah) KHUSUS Neumorphism (3
// varian lain tetap `Color.Transparent` = 0 perubahan). `skeuGlow` di-multi-stop
// (4-stop, falloff halus) — berlaku global ke SEMUA pemakainya (power button,
// switch, preset chip, semua varian), bukan cuma Neumorphism.
// ============================================================================

// ============================================================================
// BATCH 37 — REWRITE TOTAL sektor UI/UX (diminta user eksplisit): "iOS-style
// Glassmorphism" jadi bahasa desain DOMINAN di seluruh app, dengan Midnight-Blue
// SEKARANG sebagai gradasi/hint yang kelihatan jelas (bukan lagi "subtle 6%" era
// Batch 34) — TAPI readability tetap prioritas #1 (kontras teks dinaikkan
// signifikan, bukan dikorbankan demi estetika). Ini BUKAN ganti palet warna doang:
// 1. `MidnightBlueGlassBrush`/`RadicalGlassBrush` (kartu) sekarang multi-stop
//    diagonal genuine frosted-glass composition (4 stop, bukan 3 stop lama).
// 2. Token BARU `specularBrush` (SkeuTokens) — sheen/kilau kaca ala iOS di
//    pojok kiri-atas kartu & tombol power, digambar sebagai layer background
//    KEDUA (lihat SkeuomorphicComponents.kt `SkeuCard`/`SkeuTintedCard`/
//    `SkeuPowerButton` — bukan cuma warna, tapi layer render baru).
// 3. Border kartu (`cardBorderBrush`) sekarang gradient highlight->transparent
//    (`GlassBorderBrush`), bukan solid alpha tipis — emulasi tepi kaca miring
//    kena cahaya, ciri khas iOS glass (Control Center/Notification Shade).
// 4. Radius dinaikkan (`SkeuCardRadius` 20->26dp, `SkeuIconBoxRadius` 14->16dp,
//    `AppShapes` semua step) — iOS-style rounded, bukan Android-standar.
// 5. Root screen background (dipakai `MainActivity.kt`) sekarang
//    `ScreenBackgroundBrush` — vertical gradient Midnight-Blue -> nyaris-hitam,
//    supaya kartu glass punya backdrop ber-variasi buat "dibaca" sebagai kaca
//    (glassmorphism butuh backdrop yang gak flat monoton di baliknya).
// 6. 2 sistem desain (switch Settings, arsitektur `SkeuTokens`/`AppThemeStyle`
//    dari Batch 36 DIPERTAHANKAN — bukan fitur yang dihapus) SEKARANG DUA-DUANYA
//    varian iOS Glassmorphism (dominan), bukan lagi 1 glass + 1 skeuomorphism
//    bevel-raised: default "Midnight Glass" (restrained, tenang), varian kedua
//    "Aurora Glass" (lebih vivid/saturated, sheen & glow lebih kuat) — beda
//    intensitas, BUKAN beda bahasa desain lagi. Nama const persistence
//    (`APP_THEME_AMOLED_GLASS`/`APP_THEME_RADICAL_SKEUO`, `PrefsHelper.kt`) & nama
//    enum (`AppThemeStyle.AMOLED_GLASS`/`RADICAL_SKEUO`) SENGAJA TIDAK diubah —
//    itu Protected Asset persistence key, ganti nama const akan pecah data user
//    lama tanpa migrasi; cukup REPRESENTASI VISUAL-nya yang di-rewrite total.
// 7. Kontras teks dinaikkan tegas (`TextPrimary`/`TextSecondary`/`TextMuted`,
//    `RadicalText*`) — permintaan eksplisit user "readability maksimal", bukan
//    dikorbankan demi efek kaca.
// ============================================================================

// Tiap fitur punya PASANGAN warna (gelap->terang) buat gradient icon — identitas per
// fitur, independen dari surface hierarchy glass di atas. Dipertahankan dari batch
// sebelumnya (bukan sumber keluhan desain).
val BassAccent = Color(0xFFE0865B); val BassAccent2 = Color(0xFFF0B48F)
val VirtualizerAccent = Color(0xFF4FB8C9); val VirtualizerAccent2 = Color(0xFF8DD3DE)
val LoudnessAccent = Color(0xFF4CB88A); val LoudnessAccent2 = Color(0xFF94D4B4)
// Batch 121 (Fase 8 ROI #4 "Compressor"): ungu-lembut, sengaja beda hue dari 3 accent
// di atas (oranye/teal/hijau) supaya kartu baru ini gampang dibedakan sekilas.
val CompressorAccent = Color(0xFF8B6FD9); val CompressorAccent2 = Color(0xFFC2AEEF)
val EqualizerAccent = Color(0xFFD97AA6); val EqualizerAccent2 = Color(0xFFE8A8C6)
val BatteryAccent = Color(0xFFD9A54A); val BatteryAccent2 = Color(0xFFE8C687)

// Aksen netral buat swatch toggle Material You — tetap netral, gak rebutan sama
// AccentBlue sebagai satu-satunya sinyal "state aktif/functional accent".
val DynamicColorAccent = Color(0xFF9C9890); val DynamicColorAccent2 = Color(0xFFC9C4BC)

// ---- Root — 2-tone dasar (splash + di balik gradient layar). Midnight-blue-black,
// BUKAN abu-netral/graphite lama — root sekarang eksplisit condong biru gelap supaya
// hint Midnight-Blue kerasa dari detik pertama (splash), bukan cuma di dalam kartu. ----
val AmoledBlack = Color(0xFF03040B)
val AmoledSurface = Color(0xFF080B1A)

// ---- Glass surface hierarchy — base kartu jadi lebih pekat biru-navy (bukan
// nyaris-netral lama) supaya "midnight" beneran kebaca sebagai warna, bukan cuma
// tint 6% yang nyaris gak kelihatan. ----
val GlassBase = Color(0xFF121A33)
val GlassElevated = Color(0xFF1C2748)
val GlassPressed = Color(0xFF0A0E20)

val GlassWhite = Color.White.copy(alpha = 0.08f)
val GlassHighlight = Color.White.copy(alpha = 0.22f)
val GlassBorder = Color.White.copy(alpha = 0.16f)
val GlassShadow = Color.Black.copy(alpha = 0.55f)

// ---- Midnight Blue — sekarang HINT DOMINAN (bukan atmospheric 6% lama), tapi tetap
// dikomposisi lewat brush multi-stop (poin 1 catatan batch di atas), bukan solid
// dominan penuh 1 warna (biar gak jadi "blue interface with black elements" versi
// ekstrem lain — tetap glass, cuma birunya sekarang kentara). ----
val MidnightBlue = Color(0xFF24359E)
val MidnightBlueAccent = Color(0xFF5E7BFF)
val MidnightBlueAmbientAlpha = 0.20f

/** Kartu struktural — 4-stop diagonal (top-left cerah/biru -> bottom-right gelap),
 *  komposisi genuine frosted-glass, bukan 3-stop rata lama. `lerp()` dipakai biar
 *  tiap stop punya campuran biru midnight yang konsisten satu sama lain, bukan
 *  hex hardcode independen per-stop. */
val MidnightBlueGlassBrush: Brush = Brush.linearGradient(
    listOf(
        lerp(GlassElevated, MidnightBlue, MidnightBlueAmbientAlpha + 0.12f),
        GlassElevated,
        GlassBase,
        lerp(GlassBase, MidnightBlue, MidnightBlueAmbientAlpha * 0.55f)
    )
)

/** Border kartu — gradient highlight->transparent (bukan solid alpha tipis lama),
 *  emulasi tepi kaca miring kena cahaya dari sudut kiri-atas (§ konsisten arah
 *  cahaya tunggal top-left->bottom-right yang sudah dipakai project ini sejak
 *  Batch 32). */
val GlassBorderBrush: Brush = Brush.linearGradient(listOf(GlassHighlight, GlassBorder, Color.Transparent))

/** Sheen/kilau kaca ala iOS — layer BACKGROUND KEDUA (bukan cuma warna dipakai di
 *  1 tempat), dipasang di atas `cardBrush`/`bevelBrush` tapi di bawah `border()` &
 *  konten (lihat `SkeuomorphicComponents.kt`). Diagonal default (tanpa start/end
 *  eksplisit) otomatis resolve pojok-ke-pojok bounding box (perilaku Compose yang
 *  sudah dikonfirmasi dipakai sejak Batch 32) — 3 stop supaya sheen-nya
 *  terkonsentrasi di ~30% pojok kiri-atas, sisanya transparan penuh (TIDAK menutupi
 *  teks di tengah/bawah kartu, readability tetap aman). */
val GlassSpecularBrush: Brush = Brush.linearGradient(
    listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.03f), Color.Transparent)
)

// ---- Typography colors — kontras dinaikkan tegas dari batch sebelumnya (permintaan
// eksplisit user "readability maksimal"). TextMuted khususnya naik cukup jauh
// (#737E8C -> #8D96AC) karena sebelumnya ini dipakai buat caption/hint yang justru
// paling gampang gak kebaca di atas kartu kaca gelap. ----
val TextPrimary = Color(0xFFF3F6FF)
val TextSecondary = Color(0xFFC5CCE2)
val TextMuted = Color(0xFF8D96AC)

// ---- Accent System — restrained cool-blue, sama nilainya dengan MidnightBlueAccent
// (satu accent fungsional). ----
val AccentBlue = MidnightBlueAccent

// ---- Glow — dinaikkan sedikit dari 0.22 lama biar sepadan sama sheen kaca yang
// sekarang lebih hidup, tapi tetap direstrain (bukan neon). ----
val SkeuPrimaryGlow = MidnightBlueAccent.copy(alpha = 0.30f)

// ---- Lighting model komponen fisik (power button/knob) — arah cahaya tunggal
// top-left -> bottom-right, sekarang stop pertama dicampur sedikit putih biar ada
// highlight nyata di puncak tombol (bukan cuma 2-stop rata lama). ----
val SkeuBevelBrush: Brush = Brush.linearGradient(
    listOf(lerp(GlassElevated, Color.White, 0.07f), GlassElevated, GlassBase)
)
val SkeuBevelBorderBrush: Brush = Brush.linearGradient(listOf(GlassHighlight, Color.Transparent, GlassShadow))

// ---- Spacing & Shape Language — radius dinaikkan (iOS-style lebih membulat,
// bukan radius standar Android lama). ----
val SkeuCardRadius = 26.dp
val SkeuIconBoxRadius = 16.dp

// ============================================================================
// Varian kedua ("Aurora Glass", Settings switch existing dari Batch 36 — nama
// const/enum TETAP `RADICAL_SKEUO` di kode, lihat catatan poin 6 di atas) — SAMA
// bahasa desain iOS Glassmorphism + Midnight Blue, cuma lebih vivid/saturated:
// sheen lebih terang, elevation lebih terasa, accent lebih cerah. Dipilih via
// switch "Gaya Tampilan" di Settings, dipersist `PrefsHelper.getAppThemeStyle`.
// ============================================================================

val RadicalBackground = Color(0xFF04060F)
val RadicalSurface = Color(0xFF131A36)
val RadicalSurfaceRaised = Color(0xFF1F2A52)
val RadicalSurfaceRecessed = Color(0xFF080B19)

val RadicalEdgeHighlight = Color.White.copy(alpha = 0.26f)
val RadicalEdgeShadow = Color.Black.copy(alpha = 0.62f)

val RadicalTextPrimary = Color(0xFFF6F8FF)
val RadicalTextSecondary = Color(0xFFCCD3EA)
val RadicalTextMuted = Color(0xFF9AA2C0)

val RadicalAccent = Color(0xFFA9B8FF)

val RadicalBevelBrush: Brush = Brush.linearGradient(
    listOf(lerp(RadicalSurfaceRaised, Color.White, 0.09f), RadicalSurfaceRaised, RadicalSurface)
)
val RadicalBevelBorderBrush: Brush = Brush.linearGradient(
    listOf(RadicalEdgeHighlight, Color.Transparent, RadicalEdgeShadow)
)

/** Kartu struktural varian Aurora — SEKARANG juga genuine glass (bukan lagi
 *  `SolidColor` flat bevel-raised era Batch 36) supaya "iOS Glassmorphism dominan"
 *  berlaku di KEDUA varian tema, bukan cuma default. */
val RadicalGlassBrush: Brush = Brush.linearGradient(
    listOf(
        lerp(RadicalSurfaceRaised, Color.White, 0.08f),
        RadicalSurfaceRaised,
        RadicalSurface,
        RadicalSurfaceRecessed
    )
)

val RadicalGlassSpecularBrush: Brush = Brush.linearGradient(
    listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.05f), Color.Transparent)
)

val RadicalPrimaryGlow = RadicalAccent.copy(alpha = 0.34f)

/** Highlight solid buat radial gradient knob slider — dinaikkan ke nyaris putih
 *  penuh, meniru bead/thumb kaca-terang khas iOS Slider (accent tetap dibawa lewat
 *  ring border 2dp di komponennya, bukan lewat warna isi thumb). */
val RadicalKnobHighlight: Color = lerp(RadicalSurfaceRaised, Color.White, 0.32f)

// ============================================================================
// Varian ke-3 — "Skeuomorphism" (Batch 38-39) -> "Neumorphism" Platinum+Ruby
// (Batch 46) -> Batch 52: DIROMBAK TOTAL, user lapor versi Batch 46 "gak
// eksplisit ala kadarnya". Root cause: (1) `NeumoBevelBrush` 5-stop gradient
// bikin permukaan kartu SENDIRI sudah keliatan "berlapis" — bertentangan sama
// definisi neumorphism genuine (permukaan HARUS flat/1 warna, kedalaman
// murni dari sepasang shadow terarah di LUAR bentuk, bukan gradient DI DALAM
// bentuknya — gradient-di-dalam itu ciri skeuomorphism/glass, bukan neumorphism).
// (2) `NeumoSpecularBrush` (sheen glossy) = ciri glassmorphism, neumorphism
// matte total, 0 sheen. (3) kontras dual-shadow (`shadowLightTint`/
// `shadowDarkTint`, dipakai `SkeuDualDirectionalShadow`) sebelumnya terlalu
// tipis buat kebaca di layar kecil. Fix Batch 52: kartu jadi flat solid,
// sheen dihapus (Transparent), kontras shadow pair dinaikkan signifikan — ini
// yang bikin "eksplisit". Palet direset total ke "Deep Navy & Classic Brass"
// (spek eksak dari user, keluarga warna Tailwind Slate + 1 aksen brass),
// GANTI TOTAL dari Platinum+Ruby lama. Brass HANYA dipakai di elemen
// interaktif/state-aktif (glow, primary, ring aktif) — TIDAK disebar ke bevel/
// border seperti Platinum dulu (spec user: aksen brass maks ~10% area visual).
// Nama var `Neumo*` DIPERTAHANKAN (bukan `Navy*`/`Brass*`) supaya referensi
// existing di `NeumorphismSkeuTokens`/`NeumorphismDarkColors`/
// `NeumoScreenBackgroundBrush` (dipakai `MainActivity.kt`, PROTECTED asset)
// TIDAK perlu disentuh. Toggle "Skeuomorphism" di Settings & persistence key
// TIDAK diubah (sama kayak Batch 46), TIDAK mengubah 3 varian existing lain.
// ============================================================================

/** appBg — latar utama layar (60% area), Tailwind slate-900. */
val NeumoBackground = Color(0xFF0F172A)

/** appCard — base surface DAN fill kartu (FLAT, lihat `NeumoBevelBrush` di
 *  bawah — beda dari era Batch 46 yang gradient 5-stop). Tailwind slate-800. */
val NeumoPanel = Color(0xFF1E293B)

/** appBorder dipakai dobel: (a) garis 1px pembatas kartu, (b) surface "raised"
 *  netral (icon-box hover, `elevatedSurface`) — 1 langkah lebih terang dari
 *  `NeumoPanel`, konsisten sama panduan komposisi (appBorder = pembatas
 *  ANTAR komponen). Tailwind slate-700. */
val NeumoBorder = Color(0xFF334155)
val NeumoPanelRaised = NeumoBorder

/** Sumur/pressed-well — lebih gelap dari `NeumoBackground`, dipakai base
 *  dual-shadow gelap & elemen "tertekan masuk" (track slider/switch OFF). */
val NeumoPanelRecessed = Color(0xFF060B14)

val NeumoTextPrimary = Color(0xFFF8FAFC)   // txtPrimary, slate-50
val NeumoTextSecondary = Color(0xFF94A3B8) // txtSecondary, slate-400
val NeumoTextMuted = Color(0xFF64748B)     // slate-500, 1 step lebih redup dari secondary

// ============================================================================
// Batch 108 — user minta eksplisit "rombak total typography+shape 'Neumorphism'
// theme jadi ala Blade Runner tapi dengan aksen warna 'Aurora'". Scope SENGAJA
// dibatasi 3 sumbu (BUKAN full palette rewrite ala Batch 52): (1) shape — radius
// kartu/icon-box + `NeumorphismShapes` (M3 default shapes) turun ke near-flat/
// angular (lihat komentar `NeumoCardRadius` di bawah); (2) typography — sebelumnya
// GLOBAL 1 `Typography` (`AppTypography`) dipakai SEMUA 4 varian, sekarang
// per-varian (arsitektur baru, `NeumorphismTypography`, WAJIB diisi di
// `AudioEnhancerTheme()` seperti `shapes`/`colors` sudah per-varian sejak Batch 39)
// — TIDAK embed font baru (keputusan sadar project ini, font sistem Android tetap
// dipakai), efek "terminal/HUD Blade Runner" dicapai murni dari letterSpacing/
// fontWeight (tracked-out ala title card film, bukan monospace asli); (3) aksen
// warna — Brass (Batch 52) diganti Aurora (`NeumoAurora`, SAMA PERSIS
// `RadicalAccent` varian 2 "Aurora Glass" — literal reuse, bukan hue baru hasil
// tebakan) — **SUPERSEDED Batch 109**: aksen Aurora diganti lagi jadi "Misty Pine
// Forest" (`NeumoMistyPine`/`NeumoMistyPineDeep`, instruksi eksplisit user),
// lihat blok komentar Batch 109 di dekat deklarasi var untuk detail lengkap; shape
// & typography Blade Runner di poin (1)+(2) TIDAK ikut disentuh Batch 109 (scope
// eksplisit hanya "aksen warna"). TIDAK disentuh: base palette Deep Navy (`NeumoBackground`/`NeumoPanel`/
// `NeumoBorder`/dual-shadow tint) — scope user eksplisit "typography+shape"+aksen,
// BUKAN "background"/"base palette", identitas neumorphism Deep Navy dipertahankan
// utuh. `SkeuomorphicComponents.kt` (dipakai 3 varian lain) 0 disentuh — regresi
// risk ke Midnight Glass/Aurora Glass/Studio Eq = NOL. Nama var `Neumo*` sengaja
// TETAP prefix generik (bukan `Blade*`/`Aurora*` literal) — persistence key +
// referensi internal file ini tidak berubah/pecah, konsisten precedent Batch 52.
// ============================================================================

/** Aurora — DIGANTI TOTAL Batch 109 (instruksi eksplisit user: aksen ->
 *  "Misty Pine Forest"/Hutan Pinus Berkabut) → `NeumoMistyPine`/
 *  `NeumoMistyPineDeep`. Var Aurora lama DIHAPUS (bukan sekadar redefinisi
 *  nilai di bawah nama sama) — konsisten precedent rename Batch 108
 *  (Brass->Aurora): nama var yang secara harfiah nama HUE spesifik WAJIB
 *  ikut berubah kalau isinya berubah hue, supaya gak menyesatkan sesi
 *  berikutnya (baca nama var = asumsi warna). Grep dikonfirmasi 0 referensi
 *  eksternal (`NeumoAurora`/`NeumoAuroraDeep` cuma dipakai internal file
 *  ini) — rename AMAN, 0 file lain kena dampak selain 2 string desc
 *  (`theme_style_skeuo_desc` ID+EN, diupdate terpisah). Hue baru: sage/pine
 *  hijau desaturasi dengan undertone abu-kebiruan (kesan "berkabut", bukan
 *  hijau forest saturasi tinggi) — brightness level SENGAJA disamakan
 *  dengan Aurora lama (persepsi luminance ~153/255 vs ~152/255) supaya
 *  kontras `onPrimary`=`NeumoBackground` (teks gelap di atas tombol/switch
 *  aktif) TETAP aman tanpa perlu re-tune WCAG dari nol. */
val NeumoMistyPine = Color(0xFF80A891)
/** Turunan gelap — formula lerp SAMA PERSIS precedent Aurora (0.45f ke
 *  `NeumoPanelRecessed`), cuma base hue yang beda. */
val NeumoMistyPineDeep: Color = lerp(NeumoMistyPine, NeumoPanelRecessed, 0.45f)

/** Tint dual-shadow terarah (`SkeuDualDirectionalShadow`, SkeuomorphicComponents.kt)
 *  — Batch 110 (instruksi eksplisit user, "Misty Pine Forest kalah dominan dari
 *  warna yang gak diminta"): SEBELUMNYA sehue navy independen (`0xFF4A6690`,
 *  keputusan Batch 52/108 "brass/aurora dijaga cuma buat state-aktif, bukan
 *  ambient shadow"). Root cause komplain user: `SkeuDualDirectionalShadow` re-draw
 *  outline shape ini BERULANG (loop `steps downTo 1`, `SkeuTintedCard` steps+1dp
 *  dibanding `SkeuCard`) di SETIAP kartu/banner dengan spread makin lebar — visual
 *  effect "stack kartu berlapis" yang KELIHATAN di 2 banner (Service berjalan/
 *  Output audio berubah) MAYORITAS warnanya justru dari tint SEHUE NAVY ini
 *  (bukan `NeumoMistyPine`), jadi kebaca "masih biru" walau accent asli (tombol
 *  power, tab, teks status) sudah pine — literally warna paling dominan di layar
 *  karena diulang di SETIAP kartu. Fix: tint highlight sekarang DITURUNKAN dari
 *  `NeumoMistyPine` (bukan hex navy independen), shadow gelap dapat tint pine
 *  tipis juga (15% campur) — base Deep Navy (`NeumoBackground`/`NeumoPanel`/
 *  `NeumoBorder`, dipakai base surface/border kartu ITU SENDIRI, BUKAN shadow-nya)
 *  TETAP TIDAK disentuh (scope user "aksen warna", bukan base palette). Alpha
 *  0.72f/0.97f TIDAK diubah (kontras depth Batch 56 dipertahankan, cuma hue yang
 *  ganti) — behavior/parameter lain `SkeuDualDirectionalShadow` (steps, spread
 *  multiplier 1.6f, falloff) 0 disentuh. */
val NeumoEdgeHighlight: Color = lerp(NeumoMistyPine, Color.White, 0.30f).copy(alpha = 0.72f)
val NeumoEdgeShadow: Color = lerp(NeumoPanelRecessed, NeumoMistyPine, 0.15f).copy(alpha = 0.97f)

/** FLAT — inti fix "eksplisit" Batch 52. Neumorphism genuine: permukaan 1
 *  warna solid, kedalaman 100% dari `SkeuDualDirectionalShadow` (native
 *  `Modifier.shadow` ambientColor/spotColor, bukan gradient internal). Tetap
 *  bertipe `Brush` (`SolidColor`) biar `SkeuTokens.cardBrush`/`bevelBrush`
 *  (tipe `Brush`) tidak perlu diubah. */
val NeumoBevelBrush: Brush = SolidColor(NeumoPanel)

/** Border tipis 1px SEHUE `appBorder`, flat (bukan gradient highlight->shadow
 *  ala Batch 46) — neumorphism genuine idealnya minim/tanpa border sama
 *  sekali (kedalaman dari shadow, bukan outline), tapi border sangat tipis
 *  tetap dipertahankan buat definisi tepi di layar kecil (readability). */
val NeumoBevelBorderBrush: Brush = SolidColor(NeumoBorder.copy(alpha = 0.45f))

/** DIHAPUS TOTAL (Transparent) — sheen glossy adalah ciri glassmorphism/
 *  skeuomorphism, BUKAN neumorphism (neumorphism = matte total, 0 kilap).
 *  `SkeuCard`/`SkeuTintedCard` tetap manggil `.background(specularBrush)` apa
 *  adanya (SkeuomorphicComponents.kt tidak disentuh) — Transparent = layer itu
 *  0 efek visual, cara paling aman hapus sheen tanpa ubah komponen bersama. */
val NeumoSpecularBrush: Brush = SolidColor(Color.Transparent)

/** Glow aurora — dipakai state-aktif/primary saja (aturan komposisi SAMA seperti
 *  brass dulu: maks ~10% area, JANGAN teks paragraf panjang — cek semua pemakaian
 *  tetap di primary/onPrimaryContainer/glow/ring). */
val NeumoPrimaryGlow = NeumoMistyPine.copy(alpha = 0.36f)

/** Knob slider — highlight netral navy-terang (BUKAN brass — brass cuma buat
 *  ring accent aktif di style komponennya, dibawa terpisah lewat
 *  `accentColor`/`primary`, bukan warna isi bead). */
val NeumoKnobHighlight: Color = lerp(NeumoPanelRaised, Color.White, 0.14f)

/** Radius kartu/icon-box — Batch 217 (request user "shape yang refreshing, bukan monoton"): near-flat 4dp/3dp
 *  B108 diganti bahasa bentuk "leaf" — sudut besar 28dp di kiri-atas/kanan-bawah + sudut kecil 4dp (B224, dipertajam dari 26/6) di sisi
 *  lain (lihat `NeumoLeafCorners` di bawah); `NeumoCardRadius` = radius BESAR (dipakai pembanding
 *  `radius == cardRadius` di `SkeuCard`), `NeumoIconBoxRadius` = kotak ikon membulat lembut.
 *  Riwayat: Batch 108: DIROMBAK TOTAL dari soft-UI rounded (22dp/
 *  15dp, Batch 46) ke near-flat/angular ala panel HUD Blade Runner (Deckard's
 *  Voight-Kampff console, Tyrell Corp terminal — sudut nyaris tegas, BUKAN sudut
 *  100% lancip: tetap 2-3dp residual biar anti-aliasing tepi gak keras/pecah di
 *  layar kecil, prinsip yang sama dengan kenapa `NeumoBevelBorderBrush` tetap ada
 *  1px border tipis di neumorphism "genuine" — bukan murni estetika, itu
 *  readability tepi). Dual-shadow depth system (`NeumoEdgeHighlight`/
 *  `NeumoEdgeShadow`, `SkeuDualDirectionalShadow`) TIDAK disentuh — technique
 *  neumorphism-nya (bayangan sepasang terarah) TETAP, cuma bentuk siluet yang
 *  dibayangi sekarang tegas bukan bulat. 0 perubahan di `SkeuomorphicComponents.kt`
 *  — shape masih `RoundedCornerShape` (bukan diganti `CutCornerShape`), radius
 *  yang mendekati nol sudah cukup baca sebagai "sharp" tanpa perlu shape-type baru
 *  di `SkeuTokens` (lebih rendah risiko regresi ke 3 varian lain yang share
 *  komponen sama). */
val NeumoCardRadius = 28.dp
val NeumoIconBoxRadius = 14.dp

/** Background layar — FLAT solid `appBg` (bukan gradient vertical era Batch
 *  46). Alasan sama dengan `NeumoBevelBrush`: backdrop bergradasi bikin tint
 *  dual-shadow di atasnya jadi ketebak salah warna di sebagian area (shadow
 *  di-tune buat 1 warna dasar flat, `NeumoBackground`) — flatten backdrop =
 *  bagian dari fix "eksplisit", bukan sekadar preferensi gaya. */
val NeumoScreenBackgroundBrush: Brush = SolidColor(NeumoBackground)

// ============================================================================
// Batch 43: Varian 4 "Studio Equalizer" — NEUMORPHISM (soft-UI), sama filosofi
// dengan varian 3 "Neumorphism" (Batch 46, blok di atas) tapi palet & karakter
// beda total: netral abu-abu studio + glow lime, low-contrast/subtle by design
// (BUKAN "ultra realistic+immersive" — bevel/elevation Studio Eq sengaja lebih
// halus dari varian 3). Beda kunci neumorphism vs glass (AmoledGlass/Radical)
// atau skeuomorphism hard-edge (era lama varian 3, sebelum Batch 46): shadow
// pasangan (terang+gelap) yang dipakai buat kesan timbul/cekung TETAP SEHUE sama
// base panel (bukan pure black/white alpha) — makanya seluruh token di bawah
// nurunin dari 4 warna EKSAK yang diminta user (bukan hasil rekaan), TIDAK ada
// Color.White/Color.Black dipakai buat shadow (beda dari NeumoEdgeHighlight/
// NeumoEdgeShadow di atas — beda PALET, sama-sama sehue).
// Palet asli diminta user, tema "papan mixer studio rekaman profesional":
//  - Background/Base   #1E222A (abu-abu studio gelap)
//  - Dark Shadow       #14171D (bayangan sudut BAWAH)
//  - Light Shadow      #282D37 (bayangan sudut ATAS)
//  - Aksen Glow (Aktif) #39FF14 (hijau lime elektrik, lampu indikator)
// ============================================================================

val StudioEqBackground = Color(0xFF1E222A)
val StudioEqDarkShadow = Color(0xFF14171D)
val StudioEqLightShadow = Color(0xFF282D37)

/** Hijau lime elektrik — dipakai KHUSUS buat elemen "menyala/aktif" (ring glow
 *  power button ditekan, primaryGlow, indikator level) — meniru lampu LED VU-meter
 *  papan mixer studio, BUKAN warna permukaan panel (panel tetap netral abu-abu
 *  studio gelap, hijau cuma nyala pas ada state aktif — sesuai deskripsi user
 *  "hijau neon ... kesan frekuensi audio presisi & aman"). */
val StudioEqAccent = Color(0xFF39FF14)

val StudioEqTextPrimary = Color(0xFFF0F2F5)
val StudioEqTextSecondary = Color(0xFFC2C7D1)
val StudioEqTextMuted = Color(0xFF9AA1AC)

/** Fill panel/kartu — gradient 3-stop TERANG(atas)->base->GELAP(bawah), persis
 *  arah yang dideskripsikan user ("Dark Shadow: bayangan sudut bawah" / "Light
 *  Shadow: bayangan sudut atas") — bukan bevel tegas ala skeuomorphism, transisi
 *  jauh lebih halus/subtle (khas neumorphism soft-UI, low-contrast by design). */
val StudioEqCardBrush: Brush = Brush.linearGradient(
    listOf(StudioEqLightShadow, StudioEqBackground, StudioEqDarkShadow)
)

/** Dipakai buat elemen "raised" lain (SkeuPowerButton) — arah sama dengan
 *  StudioEqCardBrush, satu bahasa visual konsisten di seluruh varian ini. */
val StudioEqBevelBrush: Brush = StudioEqCardBrush

/** Border SEHUE shadow (bukan Color.White/Black) — palet beda dari
 *  `NeumoEdgeHighlight`/`NeumoEdgeShadow` (varian 3) tapi sama-sama neumorphism
 *  genuine, sama-sama BUKAN skeuomorphism hard-edge era lama. */
val StudioEqBevelBorderBrush: Brush = Brush.linearGradient(
    listOf(StudioEqLightShadow.copy(alpha = 0.55f), Color.Transparent, StudioEqDarkShadow.copy(alpha = 0.65f))
)

/** Sheen atas SANGAT halus — neumorphism matte-subtle (Studio Eq low-contrast by
 *  design), bukan glossy kaca (GlassSpecularBrush) atau sheen platinum lebih kuat
 *  (NeumoSpecularBrush, varian 3, Batch 46 "immersive"). */
val StudioEqSpecularBrush: Brush = Brush.linearGradient(
    listOf(StudioEqLightShadow.copy(alpha = 0.16f), Color.Transparent, Color.Transparent)
)

val StudioEqPrimaryGlow = StudioEqAccent.copy(alpha = 0.30f)

/** Knob slider tetap netral terang (bukan hijau) — hijau accent DIJAGA cuma
 *  buncul di state aktif/glow (primaryGlow, ring power button), sesuai deskripsi
 *  user "lampu indikator", bukan warna komponen pasif. */
val StudioEqKnobHighlight: Color = lerp(StudioEqLightShadow, Color.White, 0.45f)

/** Radius sendiri — soft-UI neumorphism klasik pakai rounded generous (gak
 *  se-tegas Skeuomorphism 14dp/10dp, gak se-bubbly iOS-glass 26dp/16dp). */
val StudioEqCardRadius = 20.dp
val StudioEqIconBoxRadius = 14.dp

/** Background layar — gradient netral gelap konsisten sama base panel (bukan
 *  biru midnight ala glass, bukan gunmetal netral ala skeuo) — nuansa "studio
 *  rack gelap" sendiri. */
val StudioEqScreenBackgroundBrush: Brush = Brush.verticalGradient(
    listOf(StudioEqLightShadow, StudioEqBackground, StudioEqDarkShadow)
)

/** Varian 5: "Serene M3" — Batch 111, genuine Material 3 (BUKAN keluarga
 *  glass/skeuo/neumorphism 4 varian di atas). Base surface FLAT M3 tonal
 *  (bukan gradient/bevel/dual-shadow siapapun), zero baseline dishare —
 *  warna/shape/tipografi 100% independen dari 4 varian lain. Aksen "calm":
 *  sage hijau-abu desaturasi + lavender-abu sebagai secondary, brightness
 *  medium (bukan neon/vivid ala Aurora/Studio Eq), dipilih spesifik biar
 *  "memanjakan mata" sesuai request user — bukan sekadar palet M3 default. */
val SereneBackground = Color(0xFF1B1F1C)
val SereneSurface = Color(0xFF20241F)
val SereneSurfaceRaised = Color(0xFF272C26)
val SereneAccent = Color(0xFF9CB89F) // sage, primary
val SereneAccentDeep = Color(0xFF3C4A3D) // container gelap sage
val SereneSecondary = Color(0xFFB7AFC9) // lavender-abu, secondary
val SereneSecondaryDeep = Color(0xFF3E3A4A)
val SereneTextPrimary = Color(0xFFE7ECE6)
val SereneTextSecondary = Color(0xFFAEB6AC)
val SereneTextMuted = Color(0xFF838C81)
val SereneOutline = Color(0xFF3A3F38)
val SereneBorderBrush: Brush = SolidColor(Color(0xFF3A3F38))

/** Card brush flat-tonal (BUKAN glass frosted, BUKAN bevel neumorphism) — 1 warna
 *  solid `SereneSurfaceRaised` dibungkus `Brush` cuma buat kompatibel tipe field
 *  `SkeuTokens.cardBrush` (Brush), 0 gradient/multi-stop seperti 4 varian lain. */
val SereneCardBrush: Brush = SolidColor(SereneSurfaceRaised)
val SereneSpecularBrush: Brush = SolidColor(Color.Transparent) // M3 flat: 0 sheen/kilau kaca

/** Radius unik — organic-asymmetric (bukan rounded-uniform iOS-glass, bukan
 *  angular Blade Runner, bukan generous-soft neumorphism). Nilai sengaja
 *  di antara 2 ekstrem itu, dikombinasi shape M3 `CutCornerShape` sebagian
 *  biar beneran "unique" — 1 sudut terpotong di beberapa komponen besar
 *  (lihat `SereneShapes`), bukan cuma rounded-corner biasa berulang. */
val SereneCardRadius = 18.dp
val SereneIconBoxRadius = 12.dp

/** Batch 112: shape ASLI kartu Serene M3 (cut-corner asimetris), didefinisikan
 *  di sini (top-level, public) supaya bisa dipakai DI 2 TEMPAT — `SereneShapes.large`
 *  (buat komponen Material3 default) DAN `SereneSkeuTokens.cardShape` (buat
 *  `SkeuCard`/`SkeuTintedCard`, SkeuomorphicComponents.kt) — root cause kartu toggle
 *  screenshot user masih "rounded biasa" adalah `SkeuCard` SEBELUMNYA 0 pernah baca
 *  shape asli varian manapun (selalu bikin `RoundedCornerShape` sendiri dari radius
 *  Dp), jadi cut-corner ini 0% ke-render di kartu manapun. 1 sumber kebenaran shape,
 *  bukan didefinisikan dobel beda tempat. */
val SereneCardShape: CornerBasedShape = CutCornerShape(
    topEnd = 20.dp,
    topStart = SereneCardRadius,
    bottomStart = SereneCardRadius,
    bottomEnd = SereneCardRadius
)

val SereneScreenBackgroundBrush: Brush = Brush.verticalGradient(
    listOf(SereneSurface, SereneBackground, Color(0xFF14170F))
)

/** Varian 6: "Old Money" — Batch 176, request user "tema baru old money, typography
 *  & shape bernuansa old money, primary burgundy + secondary matching". Flat
 *  tonal (0 bevel/glass/dual-shadow; B179 mengubah ini jadi kartu timbul neumorphism,
 *  lihat paragraf B179 di bawah), zero baseline dishare dari 5 varian lain.
 *  Batch 177 (keluhan "primary terlalu mendominasi"): permukaan diubah dari
 *  espresso-BURGUNDY (kemerahan) jadi charcoal-cokelat hangat NETRAL; burgundy
 *  dipegang HANYA kontrol/ikon aktif.
 *  Batch 178 (keluhan "kurang", minta sekunder lebih calm tapi tetap old money):
 *  emas antik (`0xC8A96A`, kuning terang, ramai) diganti HIJAU sage-hunter kalem
 *  (`OldMoneySecondary`, 6.17:1 di kartu) — pasangan klasik burgundy ala klub/kampus
 *  Ivy. Garis tepi kartu = hairline sage 40%; kilau knob & glow aktif/tekan pakai
 *  champagne (`OldMoneyTextSecondary`) biar burgundy-sage tak bentrok jadi kesan Natal
 *  di komponen kecil; `surfaceTint` champagne.
 *  `OldMoneyAccent` = burgundy TERANG kalem (murni 0x800020 hanya ~1.7:1 di latar
 *  gelap); 0xB4455A = 3.06:1 di kartu, teks gading di atasnya 4.66:1.
 *  `OldMoneyAccentDeep` = burgundy tua buat container; `OldMoneySecondaryDeep` = hunter
 *  gelap buat container sekunder. Kontras dihitung statis (rumus WCAG), BELUM dicek
 *  di device.
 *  Batch 179 (request user "adaptasi panduan neumorphism dark mode ke tema old money"):
 *  kartu jadi TIMBUL (extruded) ala panduan — permukaan kartu = gradien diagonal tipis
 *  kiri-atas terang -> kanan-bawah gelap (`OldMoneyCardLight`/`OldMoneyCardDark`, +-3 level
 *  dari base, micro-contrast), cahaya dari kiri-atas, dual-shadow lembut sehue
 *  (`OldMoneyEdgeHighlight` gading 2% / `OldMoneyEdgeShadow` cokelat-hitam 32%; BUKAN
 *  hitam/putih pekat), garis tepi bevel miring (sorot gading kiri-atas -> sage meredup
 *  kanan-bawah, jauh lebih tipis dari 40% B178). Track slider & groove switch otomatis
 *  CEKUNG (komponen yang sama membalik arah bayangan). Latar dinaikkan ke rentang panduan
 *  (stop terendah `0xFF171310`, bukan `0xFF0C0A09` yang nyaris hitam sehingga bayangan
 *  tak punya ruang). Identitas Old Money TETAP: serif, chamfer 8dp, burgundy + sage, hue
 *  netral hangat (B177), TANPA emas (B178). Hitungan alpha = simulasi statis, BELUM dicek
 *  di device.
 *  Batch 180 (request user: efek cekung & timbul "ultra hyper realistic", TANPA lighting murahan
 *  yang nyaru dengan warna latar): neumorphism B179 (sorot gading 2% + bayangan 32% sehue latar =
 *  keluhan "nyaru") DIGANTI mesin kedalaman fisik `DepthStyle` (`OldMoneyDepth`): kartu = pelat
 *  timbul dgn permukaan LEBIH TERANG dari latar (`OldMoneyCardLight`/`Dark`), bevel FACET
 *  per-sisi (sisi menghadap cahaya kiri-atas = sorot gading, sisi membelakangi = hitam hangat),
 *  bayangan jatuh blur Gaussian 3 lapis (kontak/tengah/ambient) + grain halus; track slider,
 *  groove switch, soket ikon & power button saat ON = sumur CEKUNG (lantai lebih gelap,
 *  bayangan dalam sisi kiri-atas, bibir terang sisi kanan-bawah). Palet/identitas (serif,
 *  chamfer 8dp, burgundy + sage, TANPA emas) TIDAK berubah. */
// B503: palet "klub Inggris" atas permintaan user: hijau racing + emas kuningan (primary) + claret (secondary/segel).
val OldMoneyBackground = Color(0xFF0D1511)
val OldMoneySurface = Color(0xFF111C16) // base neumorphism (analog `#1e222b` panduan)
val OldMoneySurfaceRaised = Color(0xFF17241D)
val OldMoneyCardLight = Color(0xFF264033) // B180: ujung kiri-atas permukaan pelat (jelas > latar 1A1613)
val OldMoneyCardDark = Color(0xFF14251C) // B180: ujung kanan-bawah permukaan pelat
// Sorot tepi kiri-atas: gading (sehue base, bukan putih pekat) alpha ~2%; akumulasi
// concentric-fade `SkeuDualDirectionalShadow` di tepi ~5% (+~10 level di atas base).
val OldMoneyEdgeHighlight = Color(0x05F2EADB)
// Bayangan kanan-bawah: cokelat-hitam hangat alpha 32%; akumulasi di tepi ~59%,
// 29% di jarak 8dp, ~5% di 14dp (kurva sama dengan blur lembut panduan).
val OldMoneyEdgeShadow = Color(0x52080605)
val OldMoneyAccent = Color(0xFFD9B877) // burgundy terang kalem, primary
val OldMoneyAccentDeep = Color(0xFF4A3A17) // burgundy tua, container
val OldMoneySecondary = Color(0xFFE5899A) // claret, secondary/segel
val OldMoneySecondaryDeep = Color(0xFF4E1D28) // claret gelap, container sekunder
val OldMoneyTextPrimary = Color(0xFFF7F0DE) // gading
val OldMoneyTextSecondary = Color(0xFFE2D6B6) // champagne
val OldMoneyTextMuted = Color(0xFFC3BC9F)
val OldMoneyOutline = Color(0xFF4F6657)
// B179: bevel miring (bukan solid 40% lagi) — sorot gading kiri-atas ~18%, sage ~13% di
// tengah, meredup ~6% di kanan-bawah; menggantikan hairline sage 40% (B178).
val OldMoneyBorderBrush: Brush = Brush.linearGradient(
    0.0f to Color(0x80E9CF93),
    0.5f to Color(0x33D9B877),
    1.0f to Color(0x55D9B877)
)
// B179: gradien diagonal kartu timbul (kiri-atas terang -> kanan-bawah gelap), ~145deg panduan.
val OldMoneyCardBrush: Brush = Brush.linearGradient(
    colors = listOf(OldMoneyCardLight, OldMoneyCardDark)
)
val OldMoneySpecularBrush: Brush = SolidColor(Color.Transparent) // flat: 0 kilau kaca

/** Sudut bersiku (chamfer) simetris — gaya bingkai/plakat klasik, BUKAN rounded
 *  (glass/Studio Eq), BUKAN cut-corner asimetris besar (Serene), BUKAN near-flat
 *  rounded 4dp (Neumorphism). */
private fun oldMoneyChamfer(size: Dp): CornerBasedShape = CutCornerShape(
    topStart = size,
    topEnd = size,
    bottomEnd = size,
    bottomStart = size
)

// ===== Batch 219: bahasa bentuk UNIK per tema (tanpa kecuali). Dibaca profil `*Depth` + token + `*Shapes` di bawah;
// WAJIB DI ATAS semua `val *Depth`/`*SkeuTokens` (inisialisasi top-level berurutan, kalau di bawah = null saat startup).
//   Midnight Glass  = "gelembung": semua bulat penuh (kartu 32dp, tombol/tab pil, knob LINGKARAN)
//   Aurora Glass    = "lengkung / arch": pojok ATAS besar 36dp, bawah nyaris tegas 6dp (kartu status kebalikannya), knob = kubah arch (B224 dipertajam)
//   Neumorphism     = "leaf": diagonal 28dp/4dp (rasio 7:1, B224 dipertajam dari 26/6), knob = kerikil leaf 32/6
//   Studio Equalizer= "modul rak": kiri nyaris tegas 3dp, kanan bulat 32dp (bullet/D, B224 dipertajam), knob = kotak membulat
//   Serene M3       = "potong / octagon": pojok terpotong (cut-corner, kartu B111 + facet CHAMFER), knob = oktagon
//   (B405: knob tiap tema = siluet UNIK + motif ukiran `knobDecor`: Glass manik, Aurora jendela lengkung, Neumo daun, Studio tutup fader D, Serene bezel, Old Money lencana, Cosmic komet, Borealis pelat HUD)
//   Old Money       = "plakat": chamfer simetris kecil bersiku, knob = plakat persegi berpojok terpotong tipis
val GlassCardRadius = 32.dp
val GlassIconBoxRadius = 20.dp
val AuroraArchCorners = DepthCorners(36.dp, 36.dp, 6.dp, 6.dp)
val AuroraArchMirrorCorners = DepthCorners(6.dp, 6.dp, 36.dp, 36.dp)
// Batch 405: knob Aurora Glass = jendela lengkung (setengah lingkaran di atas, alas nyaris tegas) — dulu 32/8 dp menyusut jadi hampir bulat di thumb 22 dp.
val AuroraKnobShape: Shape = AbsoluteRoundedCornerShape(topLeftPercent = 50, topRightPercent = 50, bottomRightPercent = 2, bottomLeftPercent = 2)
val StudioBulletCorners = DepthCorners(3.dp, 32.dp, 32.dp, 3.dp)
val StudioBulletMirrorCorners = DepthCorners(32.dp, 3.dp, 3.dp, 32.dp)
// Batch 405: knob Studio Equalizer = tutup fader bentuk "D" (sisi kiri rata seperti muka modul rak, kanan setengah bulat), sama dgn bahasa kartu bullet.
val StudioKnobShape: Shape = AbsoluteRoundedCornerShape(topLeftPercent = 3, topRightPercent = 50, bottomRightPercent = 50, bottomLeftPercent = 3)
val SereneKnobShape: Shape = CutCornerShape(percent = 30)
// Batch 405: knob Old Money = perisai/lencana (bahu atas terpotong tipis, bawah meruncing) — dulu persegi chamfer 12% yang nyaris tak berciri.
val OldMoneyKnobShape: Shape = CutCornerShape(topStartPercent = 20, topEndPercent = 20, bottomEndPercent = 44, bottomStartPercent = 44)
// Batch 225/226: chip preset (tinggi 32dp) & trek slider (tinggi 14dp, naik dari 10dp di B226) ikut bahasa bentuk tiap tema; B226 mempertajam kontras
// pojok besar-kecil (pojok kecil 1-2dp, trek 7dp) agar siluet terbaca. Midnight Glass = pil/trek bulat (null).
val AuroraChipShape: Shape = AbsoluteRoundedCornerShape(16.dp, 16.dp, 2.dp, 2.dp)
val AuroraTrackShape: Shape = AbsoluteRoundedCornerShape(7.dp, 7.dp, 2.dp, 2.dp)
val NeumoChipShape: Shape = AbsoluteRoundedCornerShape(16.dp, 2.dp, 16.dp, 2.dp)
val NeumoTrackShape: Shape = AbsoluteRoundedCornerShape(7.dp, 1.dp, 7.dp, 1.dp)
val StudioChipShape: Shape = AbsoluteRoundedCornerShape(2.dp, 16.dp, 16.dp, 2.dp)
val StudioTrackShape: Shape = AbsoluteRoundedCornerShape(1.dp, 7.dp, 7.dp, 1.dp)
val SereneChipShape: Shape = CutCornerShape(percent = 38)
val SereneTrackShape: Shape = CutCornerShape(4.dp)
val OldMoneyChipShape: Shape = CutCornerShape(6.dp)
val OldMoneyTrackShape: Shape = CutCornerShape(3.dp)

val OldMoneyCardRadius = 8.dp
val OldMoneyIconBoxRadius = 5.dp

/** 1 sumber kebenaran shape kartu Old Money — dipakai `OldMoneyShapes.large` DAN
 *  `OldMoneySkeuTokens.cardShape` (pola sama dgn `SereneCardShape`, Batch 112). */
val OldMoneyCardShape: CornerBasedShape = oldMoneyChamfer(OldMoneyCardRadius)

val OldMoneyScreenBackgroundBrush: Brush = Brush.verticalGradient(
    listOf(OldMoneySurface, OldMoneyBackground, Color(0xFF09100C))
)

// Batch 180: lantai sumur cekung (track/groove/soket) — SENGAJA jauh lebih gelap dari permukaan
// pelat supaya cekungan terbaca dari LUMINANSI, bukan dari alpha tipis sehue latar.
val OldMoneyWellFloor = Color(0xFF08100C)
val OldMoneyKnobShade = Color(0xFF3C5A4A) // sisi gelap kubah knob: taupe hangat NETRAL (bukan emas, B178)

/** Batch 405: knob Old Money = lencana — bingkai ukir dalam, dua paku gading di bahu, belah ketupat di ujung bawah. */
val OldMoneyKnobDecor = DepthKnobDecor(DepthKnobMotif.PLAQUE, tint = OldMoneyTextPrimary, tintAlpha = 0.85f)

/** Batch 180: profil kedalaman fisik Old Money — lihat [DepthStyle]. Cahaya dari kiri-atas
 *  (vektor ke arah sumber, ternormalisasi). Sorot = gading `F2EADB` (satu hue dgn teks utama),
 *  bayangan = hitam hangat `050302` (BUKAN hitam/putih pekat murni). */
val OldMoneyCardOrnament = DepthOrnament(
    ring = Color(0xFFD9B877),
    ringAlpha = 0.92f,
    limb = Color(0xFFD9B877),
    limbAlpha = 0.45f,
    star = OldMoneySecondary,
    starAlpha = 0.95f,
    kind = DepthOrnamentKind.CREST
)

val OldMoneyDepth = DepthStyle(
    lightX = -0.5522f,
    lightY = -0.8337f,
    faceTop = OldMoneyCardLight,
    faceBottom = OldMoneyCardDark,
    rimLight = Color(0xFFF3DFAE),
    rimLightAlpha = 0.65f,
    rimShade = Color(0xFF020604),
    rimShadeAlpha = 0.70f,
    bevelWidth = 2.2.dp,
    castShadow = Color(0xFF020604),
    wellFloor = OldMoneyWellFloor,
    knobShade = OldMoneyKnobShade,
    grainAlpha = 0.07f,
    frameInset = 5.dp,
    knobShape = OldMoneyKnobShape,
    knobDecor = OldMoneyKnobDecor,
    chipShape = OldMoneyChipShape,
    trackShape = OldMoneyTrackShape,
    ornament = OldMoneyCardOrnament
)

/** Batch 180: profil kedalaman FISIK (timbul + cekung) — dibaca mesin di SkeuomorphicComponents.kt
 *  (`depthCastShadow`, `depthPlateSurface`, `depthWellInner`, dst). `SkeuTokens.depth == null` =
 *  perilaku lama persis (5 varian lain 0 perubahan); hanya Old Money yang mengisi. Beda dari
 *  `shadowLightTint`/`shadowDarkTint` (alpha tipis sehue latar → "nyaru"): kedalaman di sini
 *  datang dari 3 sumber yang terbaca: (1) selisih LUMINANSI permukaan vs latar vs lantai sumur,
 *  (2) bevel facet per-sisi menurut arah cahaya, (3) bayangan Gaussian berlapis.
 *  [lightX]/[lightY] = vektor satuan ke arah sumber cahaya (kiri-atas = negatif/negatif).
 *  [rimLightAlpha]/[rimShadeAlpha] = alpha facet paling terang/paling gelap (facet lain
 *  berskala cos sudut). [bevelWidth] = lebar facet. [grainAlpha] = kekuatan tekstur butiran.
 *  [frameInset] = jarak alur ukir (bingkai cekung tipis) dari tepi pelat; 0.dp = tanpa bingkai.
 *  [corner]/[keyCorner]/[panelCorner] (B187) = gaya & ukuran sudut kunci (tombol/tab) dan panel
 *  (dialog, palung tab); pelat kartu memakai `SkeuTokens.cardRadius`. [backdropGrain] = alpha butiran latar layar. */
data class DepthStyle(
    val lightX: Float,
    val lightY: Float,
    val faceTop: Color,
    val faceBottom: Color,
    val rimLight: Color,
    val rimLightAlpha: Float,
    val rimShade: Color,
    val rimShadeAlpha: Float,
    val bevelWidth: Dp,
    val castShadow: Color,
    val wellFloor: Color,
    val knobShade: Color,
    val grainAlpha: Float,
    val frameInset: Dp,
    // Batch 187: bentuk sudut pelat/kunci/dialog. Default = nilai Old Money (chamfer 6dp/8dp) →
    // `OldMoneyDepth` TIDAK perlu diubah & render-nya identik dgn B186.
    val corner: DepthCorner = DepthCorner.CHAMFER,
    val keyCorner: Dp = 6.dp,
    val panelCorner: Dp = 8.dp,
    // B187: kekuatan butiran latar layar (`skeuBackdropGrain`); default 0.05 = nilai Old Money B182.
    val backdropGrain: Float = 0.05f,
    // Batch 217: sudut per-pojok pelat kartu ("leaf" asimetris). null = kartu memakai radius seragam
    // (`SkeuTokens.cardShape`/`cardRadius`) seperti sebelumnya -> 4 tema lain & Old Money TIDAK berubah.
    // [cardCorners] = `SkeuCard`; [tintedCardCorners] = `SkeuTintedCard` (dibuat KEBALIKAN supaya kartu
    // biasa & kartu status bergantian ritme bentuknya, bukan satu rupa).
    val cardCorners: DepthCorners? = null,
    val tintedCardCorners: DepthCorners? = null,
    // Batch 218/219: bentuk KNOB (tombol daya, thumb slider, thumb switch). null = lingkaran seperti sebelumnya.
    // Bentuk apa pun (bulat per-pojok, potong/chamfer, persegi membulat) — mesin kubah/cincin membaca outline-nya.
    // Pakai radius persen atau pojok Dp yang menyusut proporsional supaya tetap rapi di thumb kecil 20-22dp.
    val knobShape: Shape? = null,
    // Batch 225: bentuk CHIP preset (DepthKeyBox kind Pill) & TREK slider per tema. null = pil penuh / trek bulat 5dp (Midnight Glass).
    val chipShape: Shape? = null,
    val trackShape: Shape? = null,
    // Batch 348: ornamen di PELAT KARTU (bukan hanya latar layar). null = tanpa ornamen (semua tema lain TIDAK berubah).
    val ornament: DepthOrnament? = null,
    // Batch 405: motif ukiran DI DALAM knob (tombol daya + thumb slider), statis, dipanggang di cache gambar. null = knob polos seperti sebelumnya.
    val knobDecor: DepthKnobDecor? = null,
    // Batch 478: siluet kontainer jangkar (`SkeuTintedCard(anchor = true)`). null = sama seperti kartu status lain.
    val anchorShape: Shape? = null,
    // Batch 480: siluet tombol ikon (roda gigi, bantuan, kembali). null = lingkaran.
    val iconShape: Shape? = null
)

/** Batch 187: gaya sudut mesin kedalaman. [CHAMFER] = potongan 45 derajat (Old Money, Serene M3 —
 *  bevel segi-8); [ROUND] = sudut membulat (Midnight/Aurora Glass, Neumorphism, Studio Equalizer —
 *  bevel mengikuti busur). Dipakai `depthPlateSurface`/kunci/tab/dialog di SkeuomorphicComponents.kt
 *  supaya tiap tema TETAP berbentuk aslinya (bukan dipaksa chamfer Old Money). */
enum class DepthCorner { CHAMFER, ROUND }

/** Batch 217: radius sudut per-pojok ABSOLUT (kiri-atas, kanan-atas, kanan-bawah, kiri-bawah) untuk pelat
 *  kartu yang tidak seragam. [shape] = bentuk klip/bayangan/border (`AbsoluteRoundedCornerShape`, tidak
 *  terbalik di RTL karena cahaya tetap dari kiri-atas); mesin facet `depthPlateSurface` membaca angka yang
 *  sama lewat parameter `corners`, jadi bevel & alur ukir SELALU mengikuti siluet klip. */
data class DepthCorners(
    val topLeft: Dp,
    val topRight: Dp,
    val bottomRight: Dp,
    val bottomLeft: Dp
) {
    val shape: CornerBasedShape = AbsoluteRoundedCornerShape(topLeft, topRight, bottomRight, bottomLeft)
}

/** Batch 348: warna + kekuatan ornamen pelat kartu (cincin orbit + satelit + busur tepi planet + rasi bintang di tepi bawah).
 *  [ring] = cincin orbit, [limb] = busur terang di pojok besar (tepi planet), [star] = satelit dan rasi; tiap `*Alpha` = alpha dasar 0..1.
 *  Digambar `depthPlateSurface` di belakang konten, hanya pada bagian pelat (kartu), bukan kunci/dialog. */
data class DepthOrnament(
    val ring: Color,
    val ringAlpha: Float,
    val limb: Color,
    val limbAlpha: Float,
    val star: Color,
    val starAlpha: Float,
    // Batch 393 (Aurora Borealis Fase 3): jenis ornamen. ORBIT (default) = Cosmic Orange B348-B351, TIDAK berubah. HUD = siku instrumen +
    // strip atas + tanda silang + divider titik pusat; pada HUD `ring` = active-1 (strip kiri, silang, titik divider), `limb` = active-2
    // (strip tengah, siku sudut), `star` = active-3 (strip kanan), `ringAlpha` = alpha strip/titik, `limbAlpha` = alpha siku; `rail` = warna garis divider.
    val kind: DepthOrnamentKind = DepthOrnamentKind.ORBIT,
    val rail: Color = Color.Transparent
)

/** Batch 393: jenis ornamen pelat kartu. ORBIT = cincin orbit + satelit + rasi (Cosmic Orange); HUD = siku instrumen + strip atas (Aurora Borealis). */
enum class DepthOrnamentKind { ORBIT, HUD, SUNSET, VERNIER, LANCET, SPRIG, RACK, CREST, ZEN, DECK, TIDE }

/** Batch 405: motif ukiran knob per tema (tombol daya 64 dp penuh; thumb slider 22 dp versi ringkas; thumb switch 16 dp polos).
 *  BEAD = manik kaca (cincin cekung + kilau sabit), ARCH = lengkung dalam + batu kunci, VEIN = tulang daun, GRIP = alur genggam tutup fader,
 *  BEZEL = bingkai oktagon dalam + 4 paku mata angin, PLAQUE = bingkai lencana + paku + belah ketupat, ORBIT = cincin + satelit (hanya thumb;
 *  tombol daya sudah punya orbit ornamen), RETICLE = siku HUD + tanda silang. Semua digambar sekali di cache gambar: maks 4 panggilan gambar, tanpa animasi. */
enum class DepthKnobMotif { BEAD, ARCH, VEIN, GRIP, BEZEL, PLAQUE, ORBIT, RETICLE, SUNSET, SONAR }

/** Batch 405: [tint]/[tint2] = warna aksen motif (kilau, paku, siku) dgn kekuatan [tintAlpha]; garis ukir memakai `rimShade`/`rimLight` profil tema. */
data class DepthKnobDecor(
    val motif: DepthKnobMotif,
    val tint: Color,
    val tintAlpha: Float = 0.7f,
    val tint2: Color = tint
)

// Batch 187 (request user "terapkan konfigurasi ini ke semua theme yang masih flat"): profil
// kedalaman fisik untuk 5 tema lain. Mesin & aturan SAMA dgn Old Money (permukaan pelat LEBIH
// TERANG dari latar, lantai sumur jauh lebih gelap, bevel per-sisi menurut cahaya kiri-atas,
// bayangan jatuh Gaussian), hanya palet/kekuatan/sudut yang mengikuti identitas tiap tema.
// WAJIB didefinisikan DI ATAS `*SkeuTokens` (inisialisasi top-level berurutan; di bawah = null).
// Alpha/warna = hasil simulasi statis, BELUM di-tuning di device. `frameInset` 0.dp = tanpa alur
// ukir bingkai (ciri khas Old Money, tidak dibawa ke tema lain).

/** Batch 405: knob Midnight Glass = manik kaca — cincin cekung di dalam lingkaran + kilau sabit di sisi cahaya. */
val GlassKnobDecor = DepthKnobDecor(DepthKnobMotif.BEAD, tint = Color(0xFFD7E2FF), tintAlpha = 0.90f)

/** Midnight Glass: pelat navy tegas di atas latar biru-hitam, sudut membulat 32dp (B219). */
private val ObsidianFoam = Color(0xFF7FD3E0)
private val ObsidianPearl = Color(0xFFE4ECFF)

val GlassCardOrnament = DepthOrnament(
    ring = ObsidianFoam,
    ringAlpha = 0f,
    limb = Color(0xFF5E7BFF),
    limbAlpha = 0f,
    star = ObsidianPearl,
    starAlpha = 0f,
    kind = DepthOrnamentKind.TIDE
)

val GlassDepth = DepthStyle(
    lightX = -0.5522f,
    lightY = -0.8337f,
    faceTop = Color(0xFF231E3C),
    faceBottom = Color(0xFF0B0914),
    rimLight = Color(0xFFB9B0F0),
    rimLightAlpha = 0.70f,
    rimShade = Color(0xFF020104),
    rimShadeAlpha = 0.60f,
    bevelWidth = 1.7.dp,
    castShadow = Color(0xFF000000),
    wellFloor = Color(0xFF08060F),
    knobShade = Color(0xFF4A4280),
    grainAlpha = 0.045f,
    frameInset = 0.dp,
    corner = DepthCorner.ROUND,
    keyCorner = 28.dp,
    panelCorner = 30.dp,
    backdropGrain = 0.03f,
    knobDecor = GlassKnobDecor,
    ornament = GlassCardOrnament
)

/** Batch 405: knob Aurora Glass = jendela lengkung — lengkung dalam + batu kunci beraksen. */
val AuroraKnobDecor = DepthKnobDecor(DepthKnobMotif.ARCH, tint = RadicalAccent, tintAlpha = 0.98f)

/** Nada opal Aurora Glass: mint -> periwinkle (aksen) -> mawar mutiara, dipakai tepi prisma kartu dan tirai latar. */
internal val AuroraGlassMint = Color(0xFF8FE6D2)
internal val AuroraGlassRose = Color(0xFFF2B5CB)

/** Ornamen "kaca patri": garis lengkung prisma mengikuti pojok besar kartu + batu kunci di puncak. Wajib di atas [AuroraDepth]. */
val AuroraCardOrnament = DepthOrnament(
    ring = AuroraGlassMint,
    ringAlpha = 0.80f,
    limb = RadicalAccent,
    limbAlpha = 0.90f,
    star = AuroraGlassRose,
    starAlpha = 0.85f,
    kind = DepthOrnamentKind.LANCET
)

/** Aurora Glass: sama dgn Midnight tapi lebih vivid & sorot sedikit lebih kuat. */
val AuroraDepth = DepthStyle(
    lightX = -0.5522f,
    lightY = -0.8337f,
    faceTop = Color(0xFF26346B),
    faceBottom = Color(0xFF161E45),
    rimLight = Color(0xFFF6F8FF),
    rimLightAlpha = 0.46f,
    rimShade = Color(0xFF03040C),
    rimShadeAlpha = 0.62f,
    bevelWidth = 1.7.dp,
    castShadow = Color(0xFF01020A),
    wellFloor = Color(0xFF070A1A),
    knobShade = Color(0xFF46528A),
    grainAlpha = 0.045f,
    frameInset = 0.dp,
    corner = DepthCorner.ROUND,
    keyCorner = 14.dp,
    panelCorner = 26.dp,
    backdropGrain = 0.03f,
    cardCorners = AuroraArchCorners,
    tintedCardCorners = AuroraArchMirrorCorners,
    knobShape = AuroraKnobShape,
    knobDecor = AuroraKnobDecor,
    chipShape = AuroraChipShape,
    trackShape = AuroraTrackShape,
    ornament = AuroraCardOrnament
)

/** Batch 217: pojok "leaf" Neumorphism — kartu biasa besar di kiri-atas & kanan-bawah, kecil di dua pojok lain;
 *  kartu status (tinted) KEBALIKANNYA. DI ATAS `NeumoDepth`/`NeumorphismSkeuTokens` (inisialisasi top-level berurutan). */
val NeumoLeafCorners = DepthCorners(28.dp, 4.dp, 28.dp, 4.dp)
val NeumoLeafMirrorCorners = DepthCorners(4.dp, 28.dp, 4.dp, 28.dp)
/** Batch 218: knob Neumorphism = "kerikil" leaf (pojok besar kiri-atas/kanan-bawah) — bukan lingkaran lagi. */
val NeumoKnobCorners = DepthCorners(32.dp, 6.dp, 32.dp, 6.dp)

/** Batch 405: knob Neumorphism = daun — tulang daun diagonal (ujung kiri-bawah ke kanan-atas) dengan urat cabang. */
val NeumoKnobDecor = DepthKnobDecor(DepthKnobMotif.VEIN, tint = NeumoMistyPine, tintAlpha = 0.98f)

/** Ornamen "daun pinus berembun": tepi daun mengikuti dua pojok besar, ranting pinus, dan titik embun. Wajib di atas [NeumoDepth]. */
val NeumoCardOrnament = DepthOrnament(
    ring = NeumoMistyPine,
    ringAlpha = 0.75f,
    limb = NeumoMistyPine,
    limbAlpha = 0.50f,
    star = Color(0xFFD8EDE4),
    starAlpha = 0.80f,
    kind = DepthOrnamentKind.SPRIG
)

/** Neumorphism (Blade Runner): slate gelap, bentuk "leaf" asimetris (B217), tombol/tab pil, bevel tipis. */
val NeumoDepth = DepthStyle(
    lightX = -0.5522f,
    lightY = -0.8337f,
    faceTop = Color(0xFF283C49),
    faceBottom = Color(0xFF1A2A33),
    rimLight = Color(0xFFF8FAFC),
    rimLightAlpha = 0.38f,
    rimShade = Color(0xFF03060C),
    rimShadeAlpha = 0.60f,
    bevelWidth = 1.4.dp,
    castShadow = Color(0xFF02050B),
    wellFloor = Color(0xFF080D18),
    knobShade = Color(0xFF475569),
    grainAlpha = 0.04f,
    frameInset = 0.dp,
    corner = DepthCorner.ROUND,
    keyCorner = 18.dp,
    panelCorner = 22.dp,
    backdropGrain = 0.03f,
    cardCorners = NeumoLeafCorners,
    tintedCardCorners = NeumoLeafMirrorCorners,
    knobShape = NeumoKnobCorners.shape,
    knobDecor = NeumoKnobDecor,
    chipShape = NeumoChipShape,
    trackShape = NeumoTrackShape,
    ornament = NeumoCardOrnament
)

/** Batch 405: knob Studio Equalizer = tutup fader — alur genggam tegak + garis tepi muka modul beraksen hijau neon. */
val StudioKnobDecor = DepthKnobDecor(DepthKnobMotif.GRIP, tint = StudioEqAccent, tintAlpha = 0.90f)

/** Studio Equalizer: abu-abu studio, sudut membulat 20dp, sorot netral. */
val StudioEqCardOrnament = DepthOrnament(
    ring = Color(0xFF9AA1AC),
    ringAlpha = 0.70f,
    limb = StudioEqAccent,
    limbAlpha = 0.90f,
    star = Color(0xFFFFB020),
    starAlpha = 0.90f,
    kind = DepthOrnamentKind.RACK
)

val StudioEqDepth = DepthStyle(
    lightX = -0.5522f,
    lightY = -0.8337f,
    faceTop = Color(0xFF3A4150),
    faceBottom = Color(0xFF2C323E),
    rimLight = Color(0xFFF0F2F5),
    rimLightAlpha = 0.34f,
    rimShade = Color(0xFF0C0E12),
    rimShadeAlpha = 0.55f,
    bevelWidth = 1.6.dp,
    castShadow = Color(0xFF07080B),
    wellFloor = Color(0xFF12151A),
    knobShade = Color(0xFF565E6D),
    grainAlpha = 0.04f,
    frameInset = 0.dp,
    corner = DepthCorner.ROUND,
    keyCorner = 8.dp,
    panelCorner = 14.dp,
    backdropGrain = 0.03f,
    cardCorners = StudioBulletCorners,
    tintedCardCorners = StudioBulletMirrorCorners,
    knobShape = StudioKnobShape,
    knobDecor = StudioKnobDecor,
    chipShape = StudioChipShape,
    trackShape = StudioTrackShape,
    ornament = StudioEqCardOrnament
)

/** Batch 405: knob Serene M3 = bezel oktagon — oktagon dalam + empat paku mata angin sage. */
val SereneKnobDecor = DepthKnobDecor(DepthKnobMotif.BEZEL, tint = SereneAccent, tintAlpha = 0.98f)

/** Serene M3: hijau-abu sage, sudut cut-corner (chamfer) seperti bentuk aslinya, efek paling halus. */
val SereneCardOrnament = DepthOrnament(
    ring = SereneAccent,
    ringAlpha = 0.45f,
    limb = SereneSecondary,
    limbAlpha = 0.45f,
    star = SereneAccent,
    starAlpha = 0.70f,
    kind = DepthOrnamentKind.ZEN
)

val SereneDepth = DepthStyle(
    lightX = -0.5522f,
    lightY = -0.8337f,
    faceTop = Color(0xFF303A30),
    faceBottom = Color(0xFF232A24),
    rimLight = Color(0xFFE7ECE6),
    rimLightAlpha = 0.30f,
    rimShade = Color(0xFF070905),
    rimShadeAlpha = 0.50f,
    bevelWidth = 1.5.dp,
    castShadow = Color(0xFF040603),
    wellFloor = Color(0xFF121510),
    knobShade = Color(0xFF4B5448),
    grainAlpha = 0.03f,
    frameInset = 0.dp,
    corner = DepthCorner.CHAMFER,
    keyCorner = 8.dp,
    panelCorner = 12.dp,
    backdropGrain = 0.025f,
    knobShape = SereneKnobShape,
    knobDecor = SereneKnobDecor,
    chipShape = SereneChipShape,
    trackShape = SereneTrackShape,
    ornament = SereneCardOrnament
)

// ===== Batch 324: varian ke-7 "Space" (request user: skin bertema luar angkasa, shape megah). Bahasa bentuk = "orbit":
// SATU pojok raksasa 44dp di kiri-atas (tempat cahaya jatuh = tepi planet) + tiga pojok tajam 6dp; kartu status kebalikannya (kanan-bawah).
// Knob = komet (B405; dulu permata potong 42%), kunci = permata, chip & trek = pil berekor.
// Batch 347 (request user: "Rebranding tema space -> Cosmic Orange, ornamen megah namun tetap ringan untuk GPU/CPU"): tampil sebagai "Cosmic Orange".
// Id internal TETAP `SPACE` / "space" (PrefsHelper.APP_THEME_SPACE) dan nama simbol `Space*` tidak diganti: pilihan tema tersimpan user lama tetap valid
// dan tes teks-sumber tidak pecah. Palet: void cokelat-hitam hangat, jingga plasma (primary), emas bintang (secondary), merah bara (tepi).
// Kontras dihitung (WCAG) di permukaan kartu paling terang: teks utama 14.75:1, sekunder 10.42:1, muted 5.84:1, aksen jingga 6.93:1, emas 10.61:1.
// WAJIB DI ATAS `SpaceDepth`/`SpaceSkeuTokens` (inisialisasi top-level berurutan; di bawah = null saat startup).
val SpaceVoid = Color(0xFF070914)
val SpaceBackground = Color(0xFF0D1020)
val SpaceSurface = Color(0xFF141829)
val SpaceSurfaceRaised = Color(0xFF1D2238)
val SpaceCardLight = Color(0xFF252B45)
val SpaceCardDark = Color(0xFF151929)
val SpaceAccent = Color(0xFF7FD1C1) // B499: teal mint kalem, primary
val SpaceAccentDeep = Color(0xFF14403D)
val SpaceSecondary = Color(0xFFB8ACEB) // B499: lavender, secondary
val SpaceSecondaryDeep = Color(0xFF352E63)
val SpaceGold = Color(0xFFFFE3C2) // champagne: kilau knob slider
val SpaceApricot = Color(0xFFF2A972) // B499: jingga lembut, HANYA aksen kecil
val SpaceTextPrimary = Color(0xFFF1F2FA)
val SpaceTextSecondary = Color(0xFFC9CDE3)
val SpaceTextMuted = Color(0xFFA6ABC8)
val SpaceOutline = Color(0xFF4C547A)
// Tepi bercahaya: teal -> lavender -> aprikot redup (kiri-atas ke kanan-bawah).
val SpaceBorderBrush: Brush = Brush.linearGradient(
    0.0f to Color(0x667FD1C1),
    0.5f to Color(0x44B8ACEB),
    1.0f to Color(0x2AF2A972)
)
val SpaceCardBrush: Brush = Brush.linearGradient(colors = listOf(SpaceCardLight, SpaceCardDark))
val SpaceSpecularBrush: Brush = SolidColor(Color.Transparent) // pelat tanpa kilau kaca; kilau datang dari bevel + tepi
val SpaceScreenBackgroundBrush: Brush = Brush.verticalGradient(
    listOf(Color(0xFF181B36), SpaceBackground, SpaceVoid)
)
val SpaceOrbitCorners = DepthCorners(44.dp, 6.dp, 6.dp, 6.dp)
val SpaceOrbitMirrorCorners = DepthCorners(6.dp, 6.dp, 44.dp, 6.dp)
// Batch 405: knob Cosmic Orange = tetesan/komet (tiga sisi bulat, satu ekor lancip ke kanan-bawah, menjauhi sumber cahaya kiri-atas) — dulu potong 42% yang mirip Serene.
val SpaceKnobShape: Shape = AbsoluteRoundedCornerShape(topLeftPercent = 50, topRightPercent = 50, bottomRightPercent = 3, bottomLeftPercent = 50)
val SpaceChipShape: Shape = AbsoluteRoundedCornerShape(16.dp, 2.dp, 2.dp, 2.dp)
val SpaceTrackShape: Shape = AbsoluteRoundedCornerShape(7.dp, 1.dp, 1.dp, 1.dp)

/** Batch 348/349: ornamen Cosmic Orange (kartu, label seksi, knob daya) — cincin teal, busur + garis kilau tepi planet lavender, satelit + rasi + debu bintang aprikot.
 *  WAJIB di atas `SpaceDepth` (inisialisasi top-level berurutan). */
val SpaceCardOrnament = DepthOrnament(
    ring = SpaceAccent,
    ringAlpha = 0.36f,
    limb = SpaceSecondary,
    limbAlpha = 0.90f,
    star = SpaceApricot,
    starAlpha = 0.80f
)

/** Batch 405: knob Cosmic Orange = komet — thumb: cincin orbit tipis + satelit aprikot (tombol daya sudah punya orbit ornamen B349). */
val SpaceKnobDecor = DepthKnobDecor(DepthKnobMotif.ORBIT, tint = SpaceAccent, tintAlpha = 0.90f, tint2 = SpaceApricot)

/** Batch 324: profil kedalaman fisik Space — mesin SAMA dgn tema lain (lihat [DepthStyle]). Batch 347: sorot = putih kebiruan (B499),
 *  bayangan = biru-hitam, lantai sumur nyaris void supaya cekungan terbaca dari luminansi. Sudut ROUND dgn pojok "orbit" per-pojok. */
val SpaceDepth = DepthStyle(
    lightX = -0.5522f,
    lightY = -0.8337f,
    faceTop = SpaceCardLight,
    faceBottom = SpaceCardDark,
    rimLight = Color(0xFFDCE3FF),
    rimLightAlpha = 0.44f,
    rimShade = Color(0xFF03040A),
    rimShadeAlpha = 0.66f,
    bevelWidth = 1.7.dp,
    castShadow = Color(0xFF03040A),
    wellFloor = Color(0xFF060810),
    knobShade = Color(0xFF3D6B72),
    grainAlpha = 0.03f,
    frameInset = 0.dp,
    corner = DepthCorner.ROUND,
    keyCorner = 18.dp,
    panelCorner = 28.dp,
    backdropGrain = 0.02f,
    cardCorners = SpaceOrbitCorners,
    tintedCardCorners = SpaceOrbitMirrorCorners,
    knobShape = SpaceKnobShape,
    knobDecor = SpaceKnobDecor,
    chipShape = SpaceChipShape,
    trackShape = SpaceTrackShape,
    ornament = SpaceCardOrnament
)

// ===== Batch 390: varian ke-8 "Aurora Borealis" (request user 19 Des 2026: adopsi penuh `docs/Aurora_Borealis_Theme_Config.txt`, dipecah fase pergiliran).
// Id internal `AURORA_BOREALIS` / "aurora_borealis" (PrefsHelper.APP_THEME_AURORA_BOREALIS); simbol berawalan `Boreal*` karena `Aurora*` sudah milik
// "Aurora Glass" (`RADICAL_SKEUO`). FASE 1 = palet statis Fase-0 "Boreal Emerald" (nilai hex PERSIS spesifikasi bagian 2) + permukaan + bentuk instrumen;
// kanvas ramai (Fase 2), ornamen siku HUD/pita 3 dp/divider (Fase 3), glyph (Fase 4), siklus 4 fase warna (Fase 5) BELUM ada. Dark-only.
// Kontras (WCAG, dihitung): teks utama #E6F1FF di #16213A 12,9:1; sekunder #C3D0E3 (B498); zamrud #00F5A0 di #0F172A 11,4:1; teks-di-aksen #041019 di #00F5A0 12,7:1.
// WAJIB DI ATAS `BorealDepth`/`BorealSkeuTokens` (inisialisasi top-level berurutan; di bawah = null saat startup).
val BorealVoid = Color(0xFF050811)
val BorealBackground = Color(0xFF090E1A)
val BorealSurface = Color(0xFF0F172A)
val BorealSurfaceRaised = Color(0xFF16213A)
val BorealWell = Color(0xFF060A14)
val BorealHover = Color(0xFF1E2C4D)
val BorealAccent = Color(0xFF00F5A0) // zamrud neon, active-1 Fase 0
val BorealSecondary = Color(0xFF00D9F5) // sian kutub, active-2 Fase 0
val BorealTertiary = Color(0xFF0ABFBC) // teal arktik, active-3 Fase 0
val BorealAccentDeep = Color(0xFF053D2E)
val BorealSecondaryDeep = Color(0xFF05384A)
val BorealOnAccent = Color(0xFF041019)
val BorealTextPrimary = Color(0xFFE6F1FF)
val BorealTextSecondary = Color(0xFFC3D0E3) // B498: dinaikkan dari #94A3B8 supaya tidak tersamar di atas sapuan/latar
val BorealTextMuted = Color(0xFF64748B)
val BorealBorderSubtle = Color(0xFF1E293B)
val BorealBorderDefault = Color(0xFF2D3B55)
val BorealDanger = Color(0xFFF43F5E)
// Tepi kartu: zamrud -> sian -> batas redup (kiri-atas ke kanan-bawah); statis, dibaca `SkeuCard` sebagai border.
val BorealBorderBrush: Brush = Brush.linearGradient(
    0.0f to Color(0x6600F5A0),
    0.5f to Color(0x4D2D3B55),
    1.0f to Color(0x3300D9F5)
)
val BorealCardBrush: Brush = Brush.linearGradient(colors = listOf(BorealSurfaceRaised, BorealSurface))
val BorealSpecularBrush: Brush = SolidColor(Color.Transparent) // tanpa kilau kaca; kilau datang dari bevel + tepi
// Latar layar: permukaan sekunder -> primer -> void (hanya warna spesifikasi; pola bintang/kisi = Fase 2).
val BorealScreenBackgroundBrush: Brush = Brush.verticalGradient(
    listOf(BorealSurface, BorealBackground, BorealVoid)
)
// Bahasa bentuk "instrumen kutub": kartu 12 dp seragam (spesifikasi `.aurora-ornate-card` radius 12), knob = modul persegi membulat, chip/trek rapat.
val BorealCardCorners = DepthCorners(12.dp, 12.dp, 12.dp, 12.dp)
// Batch 405: knob Aurora Borealis = pelat instrumen (pojok kiri-atas dan kanan-bawah terpotong, dua siku lain tegas untuk siku HUD) — dulu persegi membulat 6 dp.
val BorealKnobShape: Shape = CutCornerShape(topStartPercent = 34, topEndPercent = 0, bottomEndPercent = 34, bottomStartPercent = 0)
val BorealChipShape: Shape = RoundedCornerShape(8.dp)
val BorealTrackShape: Shape = RoundedCornerShape(3.dp)

/** Batch 393 (Aurora Borealis Fase 3, spesifikasi bagian C + D): ornamen HUD kartu — siku sudut 10 dp kiri-atas + kanan-bawah `active-2` (sian),
 *  strip atas gradien `active-1 -> active-2 -> active-3`, tanda silang mikro di header, divider `#2D3B55` dgn titik pusat `active-1`.
 *  Statis, dipanggang sekali bersama pelat. WAJIB di atas `BorealDepth` (inisialisasi top-level berurutan). */
val BorealCardOrnament = DepthOrnament(
    ring = BorealAccent,
    ringAlpha = 0.90f,
    limb = BorealSecondary,
    limbAlpha = 0.85f,
    star = BorealTertiary,
    starAlpha = 0.90f,
    kind = DepthOrnamentKind.HUD,
    rail = BorealBorderDefault
)

/** Batch 405: knob Aurora Borealis = pelat instrumen — siku HUD sian di dua pojok tegas + empat tanda silang zamrud. */
val BorealKnobDecor = DepthKnobDecor(DepthKnobMotif.RETICLE, tint = BorealSecondary, tintAlpha = 0.98f, tint2 = BorealAccent)

/** Batch 390: profil kedalaman Aurora Borealis — mesin SAMA dgn tema lain (lihat [DepthStyle]). Sorot = putih kebiruan (`text-primary` alpha rendah),
 *  bayangan = biru-hitam spesifikasi (rgba 4,7,15), lantai sumur = `bg-well`. Tanpa ornamen/alur ukir di Fase 1. */
val BorealDepth = DepthStyle(
    lightX = -0.5522f,
    lightY = -0.8337f,
    faceTop = BorealSurfaceRaised,
    faceBottom = BorealSurface,
    rimLight = BorealTextPrimary,
    rimLightAlpha = 0.30f,
    rimShade = Color(0xFF04070F),
    rimShadeAlpha = 0.70f,
    bevelWidth = 1.5.dp,
    castShadow = Color(0xFF03060E),
    wellFloor = BorealWell,
    knobShade = BorealBorderDefault,
    grainAlpha = 0.03f,
    frameInset = 0.dp,
    corner = DepthCorner.ROUND,
    keyCorner = 10.dp,
    panelCorner = 16.dp,
    backdropGrain = 0f, // Batch 391: kanvas ramai (`BorealBackdropLayer`) menggantikan butiran; spesifikasi tidak memakai butiran
    cardCorners = BorealCardCorners,
    tintedCardCorners = BorealCardCorners,
    knobShape = BorealKnobShape,
    knobDecor = BorealKnobDecor,
    chipShape = BorealChipShape,
    trackShape = BorealTrackShape,
    ornament = BorealCardOrnament // Batch 393: ornamen HUD (siku + strip + silang + divider); bukan orbit Space
)

/** Batch 324: satu bintang latar Space (posisi 0..1 relatif layar, radius dp, alpha, bara/krem, berkilau silang). */
private class SpaceStar(val x: Float, val y: Float, val radiusDp: Float, val alpha: Float, val warm: Boolean, val sparkle: Boolean)

/** 120 bintang deterministik (seed tetap = langit yang SAMA tiap buka app); dibuat SEKALI. Tiap bintang ke-20 = bintang terang berkilau silang.
 *  Batch 347: 150 -> 120 (lebih sedikit panggilan gambar per frame; tampilan tetap rapat karena nebula/korona kini lebih kaya). */
private val SpaceStars: List<SpaceStar> = run {
    val rnd = kotlin.random.Random(0x5BACE)
    List(120) { i ->
        val bright = i % 20 == 0
        SpaceStar(
            x = rnd.nextFloat(),
            y = rnd.nextFloat(),
            radiusDp = if (bright) 1.5f + rnd.nextFloat() * 0.6f else 0.4f + rnd.nextFloat() * 0.9f,
            alpha = if (bright) 0.95f else 0.2f + rnd.nextFloat() * 0.6f,
            warm = rnd.nextInt(5) < 2,
            sparkle = bright
        )
    }
}

/** Batch 347: warna bintang — lavender (bintang "warm", 40%) dan putih kebiruan (sisanya). */
private val SpaceStarEmber = Color(0xFFC7BFF5)
private val SpaceStarCream = Color(0xFFEEF1FF)

/** Nebula Cosmic Orange (B499): aprikot kecil kanan-atas, teal kiri-tengah, lavender kanan-bawah, biru nila kiri-atas (kedalaman), pita galaksi
 *  miring di tengah, dan kilau bintang raksasa di pusat orbit. Seluruhnya dirender SEKALI ke bitmap kecil (lihat [renderLowRes]) = nol biaya per frame. */
private fun DrawScope.drawSpaceNebulae() {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x3DF2A972), Color(0x00F2A972)),
            center = Offset(w * 0.86f, h * 0.12f),
            radius = w * 0.6f
        )
    )
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x333FA79B), Color(0x003FA79B)),
            center = Offset(w * 0.08f, h * 0.46f),
            radius = w * 0.8f
        )
    )
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x338F7FE0), Color(0x008F7FE0)),
            center = Offset(w * 0.7f, h * 0.78f),
            radius = w * 0.7f
        )
    )
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x3D3B4A9C), Color(0x003B4A9C)),
            center = Offset(w * 0.1f, h * 0.05f),
            radius = w * 0.6f
        )
    )
    rotate(degrees = -24f, pivot = Offset(w * 0.5f, h * 0.5f)) {
        drawRect(
            brush = Brush.linearGradient(
                0.0f to Color(0x00B8ACEB),
                0.5f to Color(0x22B8ACEB),
                1.0f to Color(0x00B8ACEB),
                start = Offset(0f, h * 0.40f),
                end = Offset(0f, h * 0.60f)
            ),
            topLeft = Offset(-w * 0.5f, h * 0.40f),
            size = Size(w * 2f, h * 0.20f)
        )
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x55FFE3C2), Color(0x00FFE3C2)),
            center = Offset(w * 0.86f, h * 0.12f),
            radius = w * 0.14f
        ),
        radius = w * 0.14f,
        center = Offset(w * 0.86f, h * 0.12f)
    )
}

/** Medan bintang statis (tanpa animasi/state = 0 biaya baterai); bintang terang diberi kilau silang tipis. */
private fun DrawScope.drawSpaceStars() {
    val w = size.width
    val h = size.height
    for (star in SpaceStars) {
        val center = Offset(star.x * w, star.y * h)
        val tint = if (star.warm) SpaceStarEmber else SpaceStarCream
        val radius = star.radiusDp * density
        drawCircle(color = tint.copy(alpha = star.alpha), radius = radius, center = center)
        if (star.sparkle) {
            val arm = radius * 6f
            val line = tint.copy(alpha = star.alpha * 0.55f)
            drawLine(color = line, start = Offset(center.x - arm, center.y), end = Offset(center.x + arm, center.y), strokeWidth = density)
            drawLine(color = line, start = Offset(center.x, center.y - arm), end = Offset(center.x, center.y + arm), strokeWidth = density)
        }
    }
}

/** Gerhana planet raksasa di dasar layar: badan gelap dengan tepi lavender dengan semburat aprikot + korona (halo lebar) di luar tepinya. Batch 330: dipisah dari orbit
 *  supaya planet bisa dirender ke bitmap (frekuensi rendah). Batch 347: korona ditambahkan di bitmap yang SAMA (tanpa tekstur/panggilan gambar baru per frame). */
private fun DrawScope.drawSpacePlanet() {
    val w = size.width
    val h = size.height
    val planetRadius = w * 1.25f
    val planetCenter = Offset(w * 0.5f, h + planetRadius * 0.82f)
    val coronaRadius = planetRadius * 1.34f
    drawCircle(
        brush = Brush.radialGradient(
            0.0f to Color(0x007FD1C1),
            0.76f to Color(0x007FD1C1),
            0.80f to Color(0x557FD1C1),
            0.88f to Color(0x2E8F7FE0),
            1.0f to Color(0x008F7FE0),
            center = planetCenter,
            radius = coronaRadius
        ),
        radius = coronaRadius,
        center = planetCenter
    )
    drawCircle(
        brush = Brush.radialGradient(
            0.0f to Color(0xFF03040A),
            0.9f to Color(0xFF03040A),
            0.955f to Color(0x66F2A972),
            0.975f to Color(0x668F7FE0),
            1.0f to Color(0x008F7FE0),
            center = planetCenter,
            radius = planetRadius * 1.06f
        ),
        radius = planetRadius * 1.06f,
        center = planetCenter
    )
}

/** Dua cincin orbit miring tipis di atas nebula + satu satelit aprikot di cincin dalam. Batch 330: SELALU digambar langsung (garis 1dp tipis akan
 *  kabur bila dirender ke bitmap beresolusi rendah). Batch 347: cincin kedua + satelit = empat panggilan gambar (batas dijaga `SpaceBackdropTest`). */
private fun DrawScope.drawSpaceOrbit() {
    val w = size.width
    val h = size.height
    val orbitCenter = Offset(w * 0.86f, h * 0.12f)
    rotate(degrees = -24f, pivot = orbitCenter) {
        drawOval(
            color = Color(0x2E7FD1C1),
            topLeft = Offset(orbitCenter.x - w * 0.62f, orbitCenter.y - h * 0.045f),
            size = Size(w * 1.24f, h * 0.09f),
            style = Stroke(width = 1.dp.toPx())
        )
        drawOval(
            color = Color(0x22B8ACEB),
            topLeft = Offset(orbitCenter.x - w * 0.46f, orbitCenter.y - h * 0.032f),
            size = Size(w * 0.92f, h * 0.064f),
            style = Stroke(width = 1.dp.toPx())
        )
        // Satelit di sudut 200 derajat cincin dalam (cos = -0,9397; sin = -0,3420), tampak di sisi kiri pusat orbit.
        val satellite = Offset(orbitCenter.x - w * 0.46f * 0.9397f, orbitCenter.y - h * 0.032f * 0.3420f)
        drawCircle(color = Color(0x33F2A972), radius = 5.dp.toPx(), center = satellite)
        drawCircle(color = Color(0xFFF2A972), radius = 1.8.dp.toPx(), center = satellite)
    }
}

/** Batch 330: skala bitmap latar Space terhadap layar (0,25 = 1/16 piksel; nebula dan planet frekuensi rendah, tak butuh resolusi penuh). */
internal const val SPACE_BACKDROP_SCALE = 0.25f

/** Batch 330: render [block] sekali ke bitmap beresolusi [SPACE_BACKDROP_SCALE] (ukuran = layar x skala; `size` di dalam [block] = ukuran bitmap, jadi
 *  semua koordinat pecahan tetap sama). Dipanggil hanya di dalam `drawWithCache` (diulang HANYA saat ukuran/densitas berubah). */
private fun CacheDrawScope.renderLowRes(block: DrawScope.() -> Unit): ImageBitmap {
    val w = (size.width * SPACE_BACKDROP_SCALE).roundToInt().coerceAtLeast(1)
    val h = (size.height * SPACE_BACKDROP_SCALE).roundToInt().coerceAtLeast(1)
    val bitmap = ImageBitmap(w, h)
    CanvasDrawScope().draw(this, layoutDirection, androidx.compose.ui.graphics.Canvas(bitmap), Size(w.toFloat(), h.toFloat()), block)
    return bitmap
}

/** Batch 324: latar kosmos Space/Cosmic Orange (nebula -> bintang -> planet -> orbit), dipasang di Surface root `MainActivity` HANYA untuk tema ini.
 *  Batch 330 (laporan user: berat/fps drop saat tema Space + scroll cepat): sebelumnya SEMUA ini direkam ulang dan digambar ulang tiap frame scroll, karena
 *  konten yang bergeser membuat layer akar digambar ulang. Kini nebula dan planet (frekuensi rendah) dirender SEKALI ke dua bitmap kecil (1/16 piksel
 *  layar, ±1,3 MB total) di `drawWithCache` (ulang hanya saat ukuran/densitas berubah), lalu tiap frame hanya dua lapis tekstur + bintang + garis orbit.
 *  URUTAN lapis TETAP seperti B324 (bintang di BAWAH planet). Bintang dan orbit sengaja tetap digambar langsung supaya tajam.
 *  Batch 347 (Cosmic Orange): ornamen lebih megah TANPA menambah beban per frame — pita galaksi, nebula 4 warna, kilau raksasa dan korona planet masuk ke bitmap
 *  yang sama; bintang 150 -> 120; tambahan live hanya satu cincin + satu satelit (4 panggilan gambar orbit, total ±130 panggilan gambar kecil per frame). Tanpa
 *  animasi/state terus-menerus. NOT VERIFIED di device. */
internal fun Modifier.spaceCosmosBackdrop(): Modifier = this.drawWithCache {
    val nebula = renderLowRes { drawSpaceNebulae() }
    val planet = renderLowRes { drawSpacePlanet() }
    val target = IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1))
    onDrawBehind {
        drawImage(nebula, dstSize = target, filterQuality = FilterQuality.Low)
        drawSpaceStars()
        drawImage(planet, dstSize = target, filterQuality = FilterQuality.Low)
        drawSpaceOrbit()
    }
}

/** Batch 352 (keluhan user: "Beban render masih sangat besar sehingga memicu stuttering"; log B333 = GPU-bound, thread UI nyaris menganggur):
 *  latar kosmos dulu digambar ulang TIAP frame scroll sebagai ±4 lapis layar penuh (gradien, nebula, planet, butiran) + ±130 gambar kecil.
 *  Kini seluruh latar (gradien + kosmos + butiran) ada di SATU layer luring (`CompositingStrategy.Offscreen`) pada Box SAUDARA di belakang konten:
 *  GPU merender layer itu sekali, lalu tiap frame scroll cuma menempelkan satu tekstur opak. Layer tidak berisi konten layar, jadi geseran
 *  slider/scroll tidak pernah membuatnya dirender ulang; ia hanya dirender ulang saat ukuran layar berubah (rotasi). Butiran dilewati bila alpha 0.
 *  Tanpa animasi apa pun. NOT VERIFIED di device (fps). */
@Composable
internal fun SpaceBackdropLayer(screenBrush: Brush, grainAlpha: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .background(screenBrush)
            .spaceCosmosBackdrop()
            .then(if (grainAlpha > 0f) Modifier.skeuBackdropGrain(grainAlpha) else Modifier)
    )
}

/** Batch 391 (Aurora Borealis Fase 2, spesifikasi bagian 3A): satu ubin titik (bintang) ber-alpha, di-bake SEKALI ke bitmap kecil.
 *  Ukuran/radius/pusat dalam dp (px CSS spesifikasi = dp), dikali [density]; tepi titik di-antialias per piksel (tanpa `Paint`). */
private fun borealDotTile(sizeDp: Float, radiusDp: Float, cxDp: Float, cyDp: Float, rgb: Int, alpha: Float, density: Float): ImageBitmap {
    val n = (sizeDp * density).roundToInt().coerceAtLeast(2)
    val r = radiusDp * density
    val cx = cxDp * density
    val cy = cyDp * density
    val px = IntArray(n * n)
    for (y in 0 until n) {
        for (x in 0 until n) {
            val dist = kotlin.math.hypot(x + 0.5f - cx, y + 0.5f - cy)
            val cover = (r + 0.5f - dist).coerceIn(0f, 1f)
            val a = (alpha * cover * 255f).roundToInt().coerceIn(0, 255)
            px[y * n + x] = if (a > 0) (a shl 24) or rgb else 0
        }
    }
    return Bitmap.createBitmap(px, n, n, Bitmap.Config.ARGB_8888).asImageBitmap()
}

/** Batch 391: ubin kisi topografi (garis 1 dp di tepi kiri + atas ubin; dua lapis spesifikasi = persimpangan alpha ganda). */
private fun borealGridTile(sizeDp: Float, lineDp: Float, rgb: Int, alpha: Float, density: Float): ImageBitmap {
    val n = (sizeDp * density).roundToInt().coerceAtLeast(2)
    val line = (lineDp * density).roundToInt().coerceAtLeast(1)
    val single = (alpha * 255f).roundToInt().coerceIn(0, 255)
    val both = ((1f - (1f - alpha) * (1f - alpha)) * 255f).roundToInt().coerceIn(0, 255)
    val px = IntArray(n * n)
    for (y in 0 until n) {
        for (x in 0 until n) {
            val a = if (x < line && y < line) both else if (x < line || y < line) single else 0
            px[y * n + x] = if (a > 0) (a shl 24) or rgb else 0
        }
    }
    return Bitmap.createBitmap(px, n, n, Bitmap.Config.ARGB_8888).asImageBitmap()
}

/** Batch 391: tiga kuas ubin kanvas ramai (nilai persis `.aurora-rich-canvas`): bintang mikro 22 dp (putih kebiruan, alpha 0,11, r 1 dp, di tengah ubin),
 *  bintang sian 58 dp (alpha 0,15, r 1,2 dp, pusat digeser (11, 17) dp = `background-position`), kisi 44 dp (`#1E293B`, alpha 0,36, garis 1 dp). */
private class BorealCanvasTiles(density: Float) {
    val grid = ShaderBrush(ImageShader(borealGridTile(44f, 1f, 0x1E293B, 0.36f, density), TileMode.Repeated, TileMode.Repeated))
    val cyan = ShaderBrush(ImageShader(borealDotTile(58f, 1.2f, 29f + 11f, 29f + 17f, 0x00D9F5, 0.15f, density), TileMode.Repeated, TileMode.Repeated))
    val micro = ShaderBrush(ImageShader(borealDotTile(22f, 1f, 11f, 11f, 0xE6F1FF, 0.11f, density), TileMode.Repeated, TileMode.Repeated))
}

/** Batch 391 (Aurora Borealis Fase 2): kanvas ramai statis = gradien layar + kisi topografi + bintang sian + bintang mikro (urutan spesifikasi: mikro paling atas),
 *  semuanya di SATU layer luring pada Box SAUDARA di belakang konten (pola `SpaceBackdropLayer`): ubin dipanggang sekali per density (3 bitmap kecil),
 *  GPU merender layer sekali lalu tiap frame scroll hanya menempelkan satu tekstur. Tanpa animasi/blur/alokasi di fase gambar. NOT VERIFIED di device (fps, alpha). */
@Composable
internal fun BorealBackdropLayer(screenBrush: Brush, grainAlpha: Float, modifier: Modifier = Modifier) {
    val density = LocalDensity.current.density
    val tiles = remember(density) { BorealCanvasTiles(density) }
    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .background(screenBrush)
            .drawWithCache {
                val dp = 1.dp.toPx()
                val w = size.width
                val h = size.height
                // Tirai aurora: berkas-berkas tegak yang kakinya mengikuti gelombang, satu path dan satu kuas per pita.
                val curtains = listOf(
                    Triple(Color(0xFF00F5A0), 0.34f, 0f),
                    Triple(Color(0xFF00D9F5), 0.46f, 2.1f),
                    Triple(Color(0xFF7B61FF), 0.25f, 4.0f)
                ).map { (tone, level, shift) ->
                    val rays = Path()
                    val hem = Path()
                    val step = 5f * dp
                    var x = 0f
                    var i = 0
                    while (x <= w) {
                        val foot = h * level + sin(x / w * 7f + shift) * h * 0.05f + sin(x / w * 17f + shift) * h * 0.012f
                        val tall = h * (0.11f + 0.07f * (0.5f + 0.5f * sin(i * 0.9f + shift)))
                        rays.addRect(Rect(x, foot - tall, x + step * 0.7f, foot))
                        if (i == 0) hem.moveTo(x, foot) else hem.lineTo(x, foot)
                        x += step
                        i++
                    }
                    val fill = Brush.verticalGradient(
                        listOf(Color.Transparent, tone.copy(alpha = 0.06f), tone.copy(alpha = 0.17f)),
                        startY = h * (level - 0.22f),
                        endY = h * (level + 0.06f)
                    )
                    Triple(rays, fill, hem to tone.copy(alpha = 0.30f))
                }
                val ranges = listOf(0.86f to Color(0xFF0B1B2E), 0.92f to Color(0xFF061020)).mapIndexed { layer, (level, fillColor) ->
                    val crest = Path().apply {
                        moveTo(0f, h * level)
                        for (i in 1..10) {
                            val peak = if ((i + layer) % 2 == 0) 0f else h * (0.035f + 0.012f * (i % 3))
                            lineTo(w * i / 10f, h * level - peak)
                        }
                    }
                    val body = Path().apply {
                        addPath(crest)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    Triple(body, fillColor, crest)
                }
                val hair = Stroke(width = 1f * dp)
                onDrawBehind {
                    drawRect(brush = tiles.grid)
                    drawRect(brush = tiles.cyan)
                    drawRect(brush = tiles.micro)
                    curtains.forEach { (rays, fill, hem) ->
                        drawPath(rays, fill)
                        drawPath(hem.first, hem.second, style = hair)
                    }
                    ranges.forEach { (body, fillColor, crest) ->
                        drawPath(body, fillColor)
                        drawPath(crest, Color(0xFF00D9F5).copy(alpha = 0.28f), style = hair)
                    }
                }
            }
            .then(if (grainAlpha > 0f) Modifier.skeuBackdropGrain(grainAlpha) else Modifier)
    )
}

// Batch 473: tema ke-9 "Synthwave Noir" (spesifikasi `docs/04_Theme_Synthwave_Noir.md`). WAJIB di atas `SynthwaveSkeuTokens` (inisialisasi berurutan).
val SynthCanvas = Color(0xFF0F1119)
val SynthRaised = Color(0xFF181C2A)
val SynthWell = Color(0xFF08090E)
val SynthRimLight = Color(0xFF353D59)
val SynthRimDark = Color(0xFF05060A)
val SynthExtrude1 = Color(0xFF131622)
val SynthExtrude2 = Color(0xFF0C0E16)
val SynthExtrude3 = Color(0xFF06070B)
val SynthAccent = Color(0xFF9E2A6B)
val SynthAccentHi = Color(0xFFC84B91)
val SynthAccentLo = Color(0xFF5C143D)
val SynthText = Color(0xFFD5D9E8)
val SynthTextMuted = Color(0xFF7E87A6)

val SynthwaveScreenBackgroundBrush: Brush = SolidColor(SynthCanvas)
private val SynthCardBrush: Brush = SolidColor(SynthRaised)
private val SynthBorderBrush: Brush = Brush.verticalGradient(listOf(SynthRimLight, SynthExtrude1))
val SynthwaveCardCorners = DepthCorners(2.dp, 2.dp, 2.dp, 2.dp)
private val SynthControlShape: Shape = RoundedCornerShape(2.dp)
val SynthwaveKnobDecor = DepthKnobDecor(DepthKnobMotif.SUNSET, tint = SynthAccentHi, tintAlpha = 0.95f, tint2 = SynthAccent)

/** Batch 475: tanda khas kartu = garis senja di tepi atas + tiga irisan matahari di pojok kanan-bawah. */
val SynthwaveCardOrnament = DepthOrnament(
    ring = SynthAccentHi,
    ringAlpha = 0.95f,
    limb = SynthAccent,
    limbAlpha = 0.95f,
    star = SynthAccentHi,
    starAlpha = 0.90f,
    kind = DepthOrnamentKind.SUNSET
)

val SynthwaveDepth = DepthStyle(
    lightX = -0.5522f,
    lightY = -0.8337f,
    faceTop = SynthRaised,
    faceBottom = SynthRaised,
    rimLight = SynthRimLight,
    rimLightAlpha = 0.90f,
    rimShade = SynthRimDark,
    rimShadeAlpha = 0.85f,
    bevelWidth = 1.dp,
    castShadow = SynthExtrude3,
    wellFloor = SynthWell,
    knobShade = SynthExtrude1,
    grainAlpha = 0.02f,
    frameInset = 0.dp,
    corner = DepthCorner.CHAMFER,
    keyCorner = 2.dp,
    panelCorner = 2.dp,
    backdropGrain = 0f,
    cardCorners = SynthwaveCardCorners,
    tintedCardCorners = SynthwaveCardCorners,
    knobShape = CircleShape,
    knobDecor = SynthwaveKnobDecor,
    chipShape = SynthControlShape,
    trackShape = SynthControlShape,
    ornament = SynthwaveCardOrnament
)

val SynthwaveSkeuTokens = SkeuTokens(
    mutedText = SynthTextMuted,
    bevelBrush = SynthCardBrush,
    bevelBorderBrush = SynthBorderBrush,
    primaryGlow = SynthAccentHi,
    baseSurface = SynthCanvas,
    elevatedSurface = SynthRaised,
    cardBrush = SynthCardBrush,
    cardBorderBrush = SynthBorderBrush,
    cardElevation = 8.dp,
    sliderKnobHighlight = SynthText,
    specularBrush = SolidColor(Color.Transparent),
    cardRadius = 2.dp,
    iconBoxRadius = 2.dp,
    shadowLightTint = Color.Transparent,
    shadowDarkTint = Color.Transparent,
    cardShape = SynthwaveCardCorners.shape,
    depth = SynthwaveDepth
)

/** `primary` = Orchid Rim (terbaca sebagai teks di permukaan gelap); blok magenta = `primaryContainer`. */
private val SynthwaveDarkColors = darkColorScheme(
    primary = SynthAccentHi,
    onPrimary = SynthRimDark,
    primaryContainer = SynthAccent,
    onPrimaryContainer = Color.White,
    secondary = SynthAccentHi,
    onSecondary = SynthRimDark,
    secondaryContainer = SynthAccentLo,
    onSecondaryContainer = SynthText,
    tertiary = SynthTextMuted,
    onTertiary = SynthRimDark,
    background = SynthCanvas,
    onBackground = SynthText,
    surface = SynthRaised,
    onSurface = SynthText,
    surfaceVariant = SynthRaised,
    onSurfaceVariant = SynthTextMuted,
    surfaceTint = SynthAccent,
    error = Color(0xFFF2708A),
    onError = SynthRimDark,
    errorContainer = Color(0xFF4A1426),
    onErrorContainer = Color(0xFFFFD9E0),
    outline = SynthRimLight
)

private val SynthwaveShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(2.dp),
    large = RoundedCornerShape(2.dp),
    extraLarge = RoundedCornerShape(2.dp)
)

/** Batch 475: adegan senja di HEADER (area tanpa kartu): matahari terbelah terbenam di cakrawala setinggi tepi atas kartu pertama,
 *  kisi neon di bawahnya tampak di sela kartu. Cakrawala dalam dp (bukan persen) agar tidak tenggelam di balik kartu. Statis, satu layer luring. */
@Composable
internal fun SynthwaveBackdropLayer(screenBrush: Brush, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .background(screenBrush)
            .drawWithCache {
                val dp = 1.dp.toPx()
                // Ditangkap di luar `buildList` (di dalamnya `size` = ukuran daftar).
                val canvasW = size.width
                val canvasH = size.height
                val horizon = 168.dp.toPx()
                val depthPx = canvasH - horizon
                val center = canvasW / 2f
                val radius = minOf(canvasW * 0.18f, 72.dp.toPx())
                val sunCenter = Offset(canvasW * 0.79f, horizon - radius * 0.35f)
                val disc = Path().apply { addOval(Rect(sunCenter, radius)) }
                val visible = Path().apply { addRect(Rect(0f, 0f, canvasW, horizon)) }
                for (i in 0 until 5) {
                    val top = sunCenter.y - radius * 0.20f + i * radius * 0.13f
                    val gap = Path().apply { addRect(Rect(0f, top, canvasW, top + (1.5f + i) * dp)) }
                    visible.op(visible, gap, PathOperation.Difference)
                }
                val sun = Path().apply { op(disc, visible, PathOperation.Intersect) }
                val sunBrush = Brush.verticalGradient(
                    listOf(SynthAccentHi, SynthAccent),
                    startY = sunCenter.y - radius,
                    endY = horizon
                )
                val sky = Brush.verticalGradient(
                    0f to Color.Transparent,
                    1f to SynthAccentLo.copy(alpha = 0.55f),
                    startY = 0f,
                    endY = horizon
                )
                val lines = buildList {
                    for (i in 1..12) {
                        val f = i / 12f
                        val y = horizon + depthPx * f * f
                        add(Offset(0f, y) to Offset(canvasW, y))
                    }
                    for (i in -7..7) {
                        add(Offset(center + i * canvasW * 0.08f, horizon) to Offset(center + i * canvasW * 0.34f, canvasH))
                    }
                }
                val cut = SynthRimDark
                val lip = SynthAccentHi.copy(alpha = 0.38f)
                onDrawBehind {
                    drawRect(sky, size = Size(canvasW, horizon))
                    drawPath(sun, sunBrush, alpha = 0.90f)
                    for ((a, b) in lines) {
                        drawLine(cut, a, b, strokeWidth = dp * 2f)
                        drawLine(lip, a.copy(y = a.y + dp), b.copy(y = b.y + dp), strokeWidth = dp)
                    }
                    drawLine(SynthAccentHi, Offset(0f, horizon), Offset(canvasW, horizon), strokeWidth = dp * 1.5f)
                }
            }
    )
}

// Batch 478: tema ke-10 "Subzero Cartography" (spesifikasi `docs/05_Theme_Subzero_Cartography.md`). Hex = spesifikasi apa adanya.
// Urutan deklarasi WAJIB (inisialisasi top-level berurutan): warna -> knob/ornamen -> Depth -> SkeuTokens.
val SubzeroCanvas = Color(0xFF10161D)
val SubzeroRaised = Color(0xFF19212B)
val SubzeroWell = Color(0xFF090D12)
val SubzeroRimLight = Color(0xFF354457)
val SubzeroRimDark = Color(0xFF05080B)
val SubzeroExtrude1 = Color(0xFF141B24)
val SubzeroExtrude2 = Color(0xFF0F141B)
val SubzeroExtrude3 = Color(0xFF0A0E13)
val SubzeroAccent = Color(0xFF1F6E7A)
val SubzeroAccentHi = Color(0xFF4A9CA8)
val SubzeroAccentLo = Color(0xFF103D45)
val SubzeroBrass = Color(0xFF7A5C38)
val SubzeroBrassRim = Color(0xFFC9A574)
val SubzeroText = Color(0xFFCFD9E3)
val SubzeroTextMuted = Color(0xFF75879B)

// Batch 486: nada "peta laut" (permukaan tetap biru-hitam; warna hanya di ikon, garis kontur, penanda, dan bar). Terang-redupnya sengaja
// setara supaya tidak ada satu warna yang berteriak.
val SubzeroPeriwinkle = Color(0xFF8E9FD6)
val SubzeroLavender = Color(0xFFB09AC9)
val SubzeroSage = Color(0xFF8FBA9B)
val SubzeroSand = Color(0xFFD2B07C)
val SubzeroCoral = Color(0xFFD69585)

/** Urutan nada kiri-ke-kanan untuk bar header dan spektrum. */
private val SubzeroTones = listOf(SubzeroAccentHi, SubzeroPeriwinkle, SubzeroLavender, SubzeroCoral, SubzeroSand, SubzeroSage)
internal const val SUBZERO_TONE_COUNT = 6
internal fun subzeroTone(index: Int): Color = SubzeroTones[index.mod(SubzeroTones.size)]

/** Aksen fitur yang terang -> nada kalem Subzero. Hanya berlaku saat [flat] (tema Subzero); warna lain dan tema lain tidak diubah. */
internal fun subzeroFeatureTone(accent: Color, flat: Boolean): Color = if (!flat) {
    accent
} else {
    when (accent) {
        BassAccent, BassAccent2 -> SubzeroCoral
        VirtualizerAccent, VirtualizerAccent2 -> SubzeroPeriwinkle
        LoudnessAccent, LoudnessAccent2 -> SubzeroSage
        CompressorAccent, CompressorAccent2 -> SubzeroLavender
        EqualizerAccent, EqualizerAccent2 -> SubzeroSand
        else -> accent
    }
}

val SubzeroScreenBackgroundBrush: Brush = SolidColor(SubzeroCanvas)
private val SubzeroCardBrush: Brush = SolidColor(SubzeroRaised)
private val SubzeroBorderBrush: Brush = SolidColor(SubzeroRimLight)

/** Takik peta tunggal 18 dp kanan-atas: HANYA kontainer jangkar (kartu status layanan). */
val SubzeroAnchorShape: Shape = CutCornerShape(topStart = 0.dp, topEnd = 18.dp, bottomEnd = 0.dp, bottomStart = 0.dp)
/** Takik kecil 10 dp: tombol ikon dan lencana ubin memakai bahasa yang sama dengan kartu jangkar. */
val SubzeroBadgeShape: Shape = CutCornerShape(topStart = 0.dp, topEnd = 10.dp, bottomEnd = 0.dp, bottomStart = 0.dp)
val SubzeroKnobDecor = DepthKnobDecor(DepthKnobMotif.SONAR, tint = SubzeroAccentHi, tintAlpha = 0.95f, tint2 = SubzeroBrassRim)

/** Kartu: pin datum kuningan (kiri-atas) + skala vernier di tepi bawah. `ring` = pin, `limb` = tik kecil, `star` = tik besar. */
val SubzeroCardOrnament = DepthOrnament(
    ring = SubzeroBrassRim,
    ringAlpha = 1f,
    limb = SubzeroRimLight,
    limbAlpha = 1f,
    star = SubzeroAccentHi,
    starAlpha = 0.80f,
    kind = DepthOrnamentKind.VERNIER
)

val SubzeroDepth = DepthStyle(
    lightX = 0f,
    lightY = -1f,
    faceTop = SubzeroRaised,
    faceBottom = SubzeroRaised,
    rimLight = SubzeroRimLight,
    rimLightAlpha = 0.95f,
    rimShade = SubzeroRimDark,
    rimShadeAlpha = 0.90f,
    bevelWidth = 1.dp,
    castShadow = SubzeroExtrude3,
    wellFloor = SubzeroWell,
    knobShade = SubzeroExtrude1,
    grainAlpha = 0f,
    frameInset = 0.dp,
    corner = DepthCorner.CHAMFER,
    keyCorner = 0.dp,
    panelCorner = 0.dp,
    backdropGrain = 0f,
    knobShape = RectangleShape,
    knobDecor = SubzeroKnobDecor,
    chipShape = RectangleShape,
    trackShape = RectangleShape,
    ornament = SubzeroCardOrnament,
    anchorShape = SubzeroAnchorShape,
    iconShape = SubzeroBadgeShape
)

val SubzeroSkeuTokens = SkeuTokens(
    mutedText = SubzeroTextMuted,
    bevelBrush = SubzeroCardBrush,
    bevelBorderBrush = SubzeroBorderBrush,
    primaryGlow = SubzeroAccentHi,
    baseSurface = SubzeroCanvas,
    elevatedSurface = SubzeroRaised,
    cardBrush = SubzeroCardBrush,
    cardBorderBrush = SubzeroBorderBrush,
    cardElevation = 4.dp,
    sliderKnobHighlight = SubzeroText,
    specularBrush = SolidColor(Color.Transparent),
    cardRadius = 0.dp,
    iconBoxRadius = 0.dp,
    shadowLightTint = Color.Transparent,
    shadowDarkTint = Color.Transparent,
    cardShape = RectangleShape,
    depth = SubzeroDepth
)

/** `primary` = Glacial Ice Rim (terbaca sebagai teks/ikon di permukaan gelap); blok Boreal Teal = `primaryContainer`.
 *  `error` diterangkan dari Signal Rust (#8C3B3B terlalu gelap untuk teks); Signal Rust dipakai sebagai `errorContainer`. */
private val SubzeroDarkColors = darkColorScheme(
    primary = SubzeroAccentHi,
    onPrimary = SubzeroRimDark,
    primaryContainer = SubzeroAccent,
    onPrimaryContainer = Color(0xFFEAF2F8),
    secondary = SubzeroBrassRim,
    onSecondary = SubzeroRimDark,
    secondaryContainer = SubzeroBrass,
    onSecondaryContainer = Color(0xFFF4EBDD),
    tertiary = SubzeroPeriwinkle,
    onTertiary = SubzeroRimDark,
    background = SubzeroCanvas,
    onBackground = SubzeroText,
    surface = SubzeroRaised,
    onSurface = SubzeroText,
    surfaceVariant = SubzeroRaised,
    onSurfaceVariant = SubzeroTextMuted,
    surfaceTint = SubzeroAccent,
    error = Color(0xFFD08080),
    onError = SubzeroRimDark,
    errorContainer = Color(0xFF8C3B3B),
    onErrorContainer = Color(0xFFFBE4E4),
    outline = SubzeroRimLight
)

private val SubzeroShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp)
)

/** Latar "lembar peta laut": kontur kedalaman dari tiga puncak (tiap garis ke-4 = kontur indeks), kisi 48 dp samar, skala kedalaman di tepi
 *  kiri (di luar area teks), penanda sounding kuningan, penanda bidik sudut. Kontur di kanvas = penyimpangan sengaja dari spesifikasi
 *  (permintaan user: identitas lebih kuat). Tanpa garis melintang. Statis, satu layer luring. */
@Composable
internal fun SubzeroBackdropLayer(screenBrush: Brush, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .background(screenBrush)
            .drawWithCache {
                val dp = 1.dp.toPx()
                val canvasW = size.width
                val canvasH = size.height
                val summits = listOf(
                    Offset(canvasW * 0.86f, canvasH * 0.13f),
                    Offset(canvasW * 0.06f, canvasH * 0.58f),
                    Offset(canvasW * 0.80f, canvasH * 0.90f)
                )
                // Batch 486: tiap puncak punya nada sendiri (kontur + penanda); path dibangun sekali di cache gambar.
                val lineTones = listOf(SubzeroAccentHi, SubzeroPeriwinkle, SubzeroSage)
                val pinTones = listOf(SubzeroSand, SubzeroCoral, SubzeroLavender)
                val minor = summits.map { bathymetryContours(it, 11, 19f * dp) }
                val index = summits.map { bathymetryContours(it, 11, 19f * dp, firstLoop = 4, every = 4) }
                val cell = 48f * dp
                val grid = Path().apply {
                    var x = cell
                    while (x < canvasW) {
                        moveTo(x, 0f)
                        lineTo(x, canvasH)
                        x += cell
                    }
                    var y = cell
                    while (y < canvasH) {
                        moveTo(0f, y)
                        lineTo(canvasW, y)
                        y += cell
                    }
                }
                val ticks = Path()
                val bigTicks = Path()
                var y = 36f * dp
                var i = 0
                while (y < canvasH - 36f * dp) {
                    val tall = i % 5 == 0
                    val target = if (tall) bigTicks else ticks
                    target.moveTo(0f, y)
                    target.lineTo((if (tall) 12f else 6f) * dp, y)
                    y += 10f * dp
                    i++
                }
                val arm = 5f * dp
                val inset = 14f * dp
                val marks = Path().apply {
                    for (mx in listOf(inset, canvasW - inset)) {
                        for (my in listOf(inset, canvasH - inset)) {
                            moveTo(mx - arm, my)
                            lineTo(mx + arm, my)
                            moveTo(mx, my - arm)
                            lineTo(mx, my + arm)
                        }
                    }
                }
                val hair = Stroke(width = dp)
                val bold = Stroke(width = 1.5f * dp)
                onDrawBehind {
                    drawPath(grid, SubzeroRimLight.copy(alpha = 0.10f), style = hair)
                    summits.indices.forEach { i ->
                        drawPath(minor[i], lineTones[i].copy(alpha = 0.16f), style = hair)
                        drawPath(index[i], lineTones[i].copy(alpha = 0.30f), style = bold)
                    }
                    drawPath(ticks, SubzeroRimLight, style = hair)
                    drawPath(bigTicks, SubzeroAccentHi.copy(alpha = 0.60f), style = bold)
                    drawPath(marks, SubzeroSand.copy(alpha = 0.60f), style = hair)
                    summits.forEachIndexed { i, summit ->
                        drawRect(pinTones[i], topLeft = Offset(summit.x - 3f * dp, summit.y - 3f * dp), size = Size(6f * dp, 6f * dp))
                    }
                }
            }
    )
}

/** Token yang beda antar 5 varian desain (Batch 111: +1, sebelumnya 4), dibaca
 *  lewat `LocalSkeuTokens.current` (SkeuomorphicComponents.kt) — 1 kode komponen,
 *  5 varian, TANPA duplikasi. Field baru WAJIB diisi di SEMUA instance di bawah
 *  kalau ditambah lagi.
 *  Batch 39: `cardRadius`/`iconBoxRadius` ditambah — sebelumnya radius kartu/icon-box
 *  hardcode ke const global `SkeuCardRadius`/`SkeuIconBoxRadius` (dipakai SEMUA
 *  varian tanpa beda), sekarang per-varian supaya Skeuomorphism (radius lebih
 *  tegas/kecil, khas hardware fisik) beneran otonom — gak numpang radius iOS-glass
 *  Batch 37 punya 2 varian glass.
 *  Batch 47: `shadowLightTint`/`shadowDarkTint` ditambah — dipakai `SkeuCard`/
 *  `SkeuTintedCard` (SkeuomorphicComponents.kt) buat render 2 layer
 *  `Modifier.shadow(ambientColor=, spotColor=)` NATIVE terarah (terang
 *  offset kiri-atas + gelap offset kanan-bawah) di ATAS shadow tunggal lama —
 *  BUKAN custom BlurMaskFilter/Paint (preseden Batch 14/32 larang, gak reliable
 *  lintas API level). Default `Color.Transparent` di 3 varian lain = layer ini
 *  DI-SKIP total (0 perubahan visual/perf dari sebelum Batch 47) — cuma varian 3
 *  Neumorphism yang diisi warna asli, sesuai keluhan user soal "kurang depth &
 *  tactile" (screenshot Batch 46). */
data class SkeuTokens(
    val mutedText: Color,
    val bevelBrush: Brush,
    val bevelBorderBrush: Brush,
    val primaryGlow: Color,
    val baseSurface: Color,
    val elevatedSurface: Color,
    val cardBrush: Brush,
    val cardBorderBrush: Brush,
    val cardElevation: Dp,
    val sliderKnobHighlight: Color,
    val specularBrush: Brush,
    val cardRadius: Dp,
    val iconBoxRadius: Dp,
    val shadowLightTint: Color,
    val shadowDarkTint: Color,
    // Batch 112: `SkeuCard`/`SkeuTintedCard` (SkeuomorphicComponents.kt) SEBELUMNYA
    // selalu bikin `RoundedCornerShape(cardRadius)` sendiri, TIDAK PERNAH baca shape
    // asli per-varian (`AppShapes`/`NeumorphismShapes`/`StudioEqShapes`/
    // `SereneShapes` di bawah) — akibatnya shape "unique" Serene M3 (cut-corner)
    // 0% kepakai di kartu manapun, cuma dipakai komponen Material3 DEFAULT yang
    // jarang muncul di layar ini (root cause komplain user screenshot Batch 111:
    // "kartu Serene M3 masih rounded biasa"). Field baru INI = shape ASLI tiap
    // varian (bukan cuma radius Dp), dibaca `SkeuCard`/`SkeuTintedCard` LANGSUNG
    // — 4 varian lama diisi `RoundedCornerShape(cardRadius)` SAMA PERSIS dgn
    // behavior lama (0 perubahan visual), Serene M3 diisi `SereneShapes.large`
    // (cut-corner asli) supaya AKHIRNYA kebaca di kartu.
    val cardShape: Shape,
    // Batch 180: default null = 5 varian lama TIDAK disentuh (instance mereka tak perlu diubah);
    // non-null = SkeuCard/SkeuTintedCard/track/switch/power button/knob pakai mesin kedalaman fisik.
    val depth: DepthStyle? = null
)

/** Varian 1 (default): "Midnight Glass" — iOS glassmorphism restrained/tenang. */
val AmoledGlassSkeuTokens = SkeuTokens(
    mutedText = TextMuted,
    bevelBrush = SkeuBevelBrush,
    bevelBorderBrush = SkeuBevelBorderBrush,
    primaryGlow = SkeuPrimaryGlow,
    baseSurface = Color(0xFF17132B),
    elevatedSurface = Color(0xFF231E3C),
    cardBrush = MidnightBlueGlassBrush,
    cardBorderBrush = GlassBorderBrush,
    cardElevation = 3.dp,
    sliderKnobHighlight = Color.White.copy(alpha = 0.92f),
    specularBrush = GlassSpecularBrush,
    cardRadius = GlassCardRadius,
    iconBoxRadius = GlassIconBoxRadius,
    // Batch 47: TETAP Transparent — kartu glass sengaja "visually quiet" (guide
    // §8 lama, Batch 32), dual-shadow terarah CUMA buat Neumorphism.
    shadowLightTint = Color.Transparent,
    shadowDarkTint = Color.Transparent,
    // Batch 112: `RoundedCornerShape(SkeuCardRadius)` — SAMA PERSIS shape yang
    // sebelumnya dibikin inline di `SkeuCard`, 0 perubahan visual.
    cardShape = ObsidianPanelShape,
    // B187: mesin kedalaman fisik (timbul/cekung) sama dgn Old Money, sudut membulat.
    depth = GlassDepth
)

/** Varian 2: "Aurora Glass" — iOS glassmorphism lebih vivid/saturated, sheen &
 *  elevation lebih terasa, accent lebih cerah. Tetap glass murni, BUKAN
 *  skeuomorphism bevel-raised lagi (beda dari era Batch 36). */
val RadicalSkeuoSkeuTokens = SkeuTokens(
    mutedText = RadicalTextMuted,
    bevelBrush = RadicalBevelBrush,
    bevelBorderBrush = RadicalBevelBorderBrush,
    primaryGlow = RadicalPrimaryGlow,
    baseSurface = RadicalSurface,
    elevatedSurface = RadicalSurfaceRaised,
    cardBrush = RadicalGlassBrush,
    cardBorderBrush = RadicalBevelBorderBrush,
    cardElevation = 6.dp,
    sliderKnobHighlight = RadicalKnobHighlight,
    specularBrush = RadicalGlassSpecularBrush,
    cardRadius = SkeuCardRadius,
    iconBoxRadius = SkeuIconBoxRadius,
    shadowLightTint = Color.Transparent,
    shadowDarkTint = Color.Transparent,
    cardShape = AuroraArchCorners.shape,
    // B187: mesin kedalaman fisik (timbul/cekung) sama dgn Old Money, sudut membulat.
    depth = AuroraDepth
)

/** Varian 3: "Neumorphism" — Batch 52: palet Deep Navy & Classic Brass, kartu
 *  FLAT + dual-shadow kontras tinggi (lihat blok komentar token di atas untuk
 *  rationale lengkap fix "eksplisit"). `cardElevation` 13dp (Batch 56: naik
 *  dari 10dp — "push lebih dalam lagi", tertinggi dari 4 varian — depth dari
 *  shadow, bukan dari gradient permukaan lagi). `shadowLightTint`/
 *  `shadowDarkTint` sekarang `NeumoEdgeHighlight`/`NeumoEdgeShadow` (bukan
 *  hardcode `NeumoPlatinum`/`NeumoPanelRecessed` inline lagi) — 1 sumber
 *  kebenaran token warna, dipakai juga oleh `NeumoBevelBorderBrush`/border. */
val NeumorphismSkeuTokens = SkeuTokens(
    mutedText = NeumoTextMuted,
    bevelBrush = NeumoBevelBrush,
    bevelBorderBrush = NeumoBevelBorderBrush,
    primaryGlow = NeumoPrimaryGlow,
    baseSurface = NeumoPanel,
    elevatedSurface = NeumoPanelRaised,
    cardBrush = NeumoBevelBrush,
    cardBorderBrush = NeumoBevelBorderBrush,
    cardElevation = 13.dp,
    sliderKnobHighlight = NeumoKnobHighlight,
    specularBrush = NeumoSpecularBrush,
    cardRadius = NeumoCardRadius,
    iconBoxRadius = NeumoIconBoxRadius,
    shadowLightTint = NeumoEdgeHighlight,
    shadowDarkTint = NeumoEdgeShadow,
    cardShape = NeumoLeafCorners.shape,
    // B187: mesin kedalaman fisik menggantikan dual-shadow B47-B56 (tint di atas = fallback saja).
    depth = NeumoDepth
)

/** Varian 4: "Studio Equalizer" — neumorphism soft-UI (Batch 43), palet abu-abu
 *  studio gelap + shadow pasangan sehue + aksen neon-lime khusus state aktif.
 *  Lihat blok komentar panjang di atas buat detail palet & rasional tiap token. */
val StudioEqSkeuTokens = SkeuTokens(
    mutedText = StudioEqTextMuted,
    bevelBrush = StudioEqBevelBrush,
    bevelBorderBrush = StudioEqBevelBorderBrush,
    primaryGlow = StudioEqPrimaryGlow,
    baseSurface = StudioEqBackground,
    elevatedSurface = StudioEqLightShadow,
    cardBrush = StudioEqCardBrush,
    cardBorderBrush = StudioEqBevelBorderBrush,
    cardElevation = 6.dp,
    sliderKnobHighlight = StudioEqKnobHighlight,
    specularBrush = StudioEqSpecularBrush,
    cardRadius = StudioEqCardRadius,
    iconBoxRadius = StudioEqIconBoxRadius,
    // Batch 47: TETAP Transparent — Studio Eq "low-contrast/subtle by design"
    // (lihat komentar Batch 43), bukan target "ultra realistic" kayak varian 3.
    shadowLightTint = Color.Transparent,
    shadowDarkTint = Color.Transparent,
    cardShape = StudioBulletCorners.shape,
    // B187: mesin kedalaman fisik (timbul/cekung), sudut membulat.
    depth = StudioEqDepth
)

/** Varian 5: "Serene M3" (Batch 111) — flat tonal Material 3, 0 bevel/dual-shadow/
 *  glass sheen (`shadowLightTint`/`shadowDarkTint`/`specularBrush` semua Transparent
 *  — genuine M3 rely ke elevation tonal, bukan custom shadow layer manapun).
 *  `cardElevation` rendah (2dp, terendah dari 5 varian) — M3 real biasanya subtle,
 *  bukan deep-press look. */
val SereneSkeuTokens = SkeuTokens(
    mutedText = SereneTextMuted,
    bevelBrush = SereneCardBrush,
    bevelBorderBrush = SereneBorderBrush,
    primaryGlow = SereneAccent,
    baseSurface = SereneSurface,
    elevatedSurface = SereneSurfaceRaised,
    cardBrush = SereneCardBrush,
    cardBorderBrush = SereneBorderBrush,
    cardElevation = 2.dp,
    sliderKnobHighlight = SereneAccent,
    specularBrush = SereneSpecularBrush,
    cardRadius = SereneCardRadius,
    iconBoxRadius = SereneIconBoxRadius,
    shadowLightTint = Color.Transparent,
    shadowDarkTint = Color.Transparent,
    cardShape = SereneCardShape,
    // B187: mesin kedalaman fisik, sudut cut-corner tetap; bevel segi-8 chamfer `cardRadius` 18dp.
    depth = SereneDepth
)

/** Varian 6: "Old Money" (Batch 176) — kartu timbul neumorphism dark (B179): gradien
 *  diagonal `OldMoneyCardBrush` + bevel tipis + sudut bersiku; `sliderKnobHighlight` &
 *  `primaryGlow` = champagne (B178) = kilau knob ala mutiara + glow aktif/tekan hangat.
 *  B179: `shadowLightTint`/`shadowDarkTint` DIISI (dual-shadow lembut kiri-atas/kanan-bawah,
 *  sama mesin dgn varian Neumorphism, alpha jauh lebih rendah) — track slider, groove switch
 *  & power button ikut tenggelam/timbul otomatis. `cardElevation` 12dp = jarak bleed
 *  bayangan (rasio blur ~2x offset panduan) + shadow native tipis. Specular tetap
 *  Transparent (0 kilau kaca). */
val OldMoneySkeuTokens = SkeuTokens(
    mutedText = OldMoneyTextMuted,
    bevelBrush = OldMoneyCardBrush,
    bevelBorderBrush = OldMoneyBorderBrush,
    primaryGlow = OldMoneyTextSecondary,
    baseSurface = OldMoneySurface,
    elevatedSurface = OldMoneySurfaceRaised,
    cardBrush = OldMoneyCardBrush,
    cardBorderBrush = OldMoneyBorderBrush,
    cardElevation = 12.dp,
    sliderKnobHighlight = OldMoneyTextSecondary,
    specularBrush = OldMoneySpecularBrush,
    cardRadius = OldMoneyCardRadius,
    iconBoxRadius = OldMoneyIconBoxRadius,
    shadowLightTint = OldMoneyEdgeHighlight,
    shadowDarkTint = OldMoneyEdgeShadow,
    cardShape = OldMoneyCardShape,
    // B180: mesin kedalaman fisik menggantikan dual-shadow alpha-tipis B179 (tint di atas tetap
    // terisi hanya sebagai fallback; cabang `depth != null` melewati `SkeuDualDirectionalShadow`).
    depth = OldMoneyDepth
)

/** Varian 7: "Space" (Batch 324), tampil sebagai "Cosmic Orange" sejak Batch 347 — pelat timbul gradien cokelat-bara dgn tepi bercahaya jingga/emas/merah
 *  (`SpaceBorderBrush`), pojok orbit raksasa (`SpaceOrbitCorners`), kilau knob = emas bintang, glow aktif/tekan = jingga plasma. Dual-shadow lama
 *  Transparent (mesin `depth` menggantikannya). */
val SpaceSkeuTokens = SkeuTokens(
    mutedText = SpaceTextMuted,
    bevelBrush = SpaceCardBrush,
    bevelBorderBrush = SpaceBorderBrush,
    primaryGlow = SpaceAccent,
    baseSurface = SpaceSurface,
    elevatedSurface = SpaceSurfaceRaised,
    cardBrush = SpaceCardBrush,
    cardBorderBrush = SpaceBorderBrush,
    cardElevation = 12.dp,
    sliderKnobHighlight = SpaceGold,
    specularBrush = SpaceSpecularBrush,
    cardRadius = SkeuCardRadius,
    iconBoxRadius = SkeuIconBoxRadius,
    shadowLightTint = Color.Transparent,
    shadowDarkTint = Color.Transparent,
    cardShape = SpaceOrbitCorners.shape,
    depth = SpaceDepth
)

/** Varian 8: "Aurora Borealis" (Batch 390) — pelat biru-malam timbul dgn tepi zamrud/sian statis (`BorealBorderBrush`), kartu 12 dp seragam, kilau knob =
 *  teks utama, glow aktif/tekan = zamrud. Dual-shadow lama Transparent (mesin `depth` menggantikannya). */
val BorealSkeuTokens = SkeuTokens(
    // Batch 470: teks deskripsi memakai slate-400 palet (dulu slate-500, sulit dibaca di atas kartu).
    mutedText = BorealTextSecondary,
    bevelBrush = BorealCardBrush,
    bevelBorderBrush = BorealBorderBrush,
    primaryGlow = BorealAccent,
    baseSurface = BorealSurface,
    elevatedSurface = BorealSurfaceRaised,
    cardBrush = BorealCardBrush,
    cardBorderBrush = BorealBorderBrush,
    cardElevation = 8.dp,
    sliderKnobHighlight = BorealTextPrimary,
    specularBrush = BorealSpecularBrush,
    cardRadius = 12.dp,
    iconBoxRadius = 10.dp,
    shadowLightTint = Color.Transparent,
    shadowDarkTint = Color.Transparent,
    cardShape = BorealCardCorners.shape,
    depth = BorealDepth
)

/** Batch 420 (Aurora Borealis Fase 5, siklus 4 fase warna TANPA timer; keputusan user: "Option 3 tanpa timer"): logika murni. Fase maju SATU langkah tiap UI menjadi
 *  terlihat lagi (bukan tiap 20 dtk): `BoosterViewModel.onUiStarted`/`onUiStopped` dipanggil dari `MainActivity.onStart`/`onStop`. Tidak ada timer, polling, atau animasi tema. */
internal object BorealPhaseCycle {
    const val COUNT = 4

    /** Fase berikutnya, melingkar 0 -> 1 -> 2 -> 3 -> 0 (nilai di luar 0..3 dinormalkan lebih dulu). */
    fun next(current: Int): Int = (current.mod(COUNT) + 1) % COUNT

    /** Terkunci Fase 0 (Boreal Emerald) bila animasi sistem mati (`ANIMATOR_DURATION_SCALE == 0`) atau mode hemat baterai (spesifikasi bagian 1 poin 4: Reduced Motion). */
    fun isLocked(animatorDurationScale: Float, powerSave: Boolean): Boolean = animatorDurationScale == 0f || powerSave
}

/** Batch 420: `active-1/2/3` keempat fase (spesifikasi bagian 2B): 0 Boreal Emerald, 1 Glacial Cyan, 2 Cosmic Violet, 3 Solar Magenta. Fase 0 = konstanta `Boreal*` di atas. */
private val BorealPhaseAccents: List<Triple<Color, Color, Color>> = listOf(
    Triple(BorealAccent, BorealSecondary, BorealTertiary),
    Triple(Color(0xFF00D9F5), Color(0xFF38BDF8), Color(0xFF818CF8)),
    Triple(Color(0xFFA855F7), Color(0xFF00D9F5), Color(0xFFEC4899)),
    Triple(Color(0xFFF472B6), Color(0xFF00F5A0), Color(0xFF8B5CF6))
)

/** Batch 420: aksen utama (`active-1`) fase [phase] (dinormalkan); dipakai token relief. */
internal fun borealPhaseAccent(phase: Int): Color = BorealPhaseAccents[phase.mod(BorealPhaseCycle.COUNT)].first

/** Batch 420: salinan token Skeu per fase. Hanya yang bergantung aksen berubah: glow, garis tepi kartu (`active-1` -> `rail` -> `active-2`), ornamen HUD (siku `active-2`, strip
 *  `active-1..3`) dan motif knob. Warna permukaan/teks konstan di semua fase (spesifikasi bagian 2A/2C). Bitmap pelat otomatis terpisah per fase (kunci cache memuat `DepthStyle`). */
private fun buildBorealSkeuTokens(phase: Int): SkeuTokens {
    val (a1, a2, a3) = BorealPhaseAccents[phase]
    val border = Brush.linearGradient(
        0.0f to a1.copy(alpha = 0.40f),
        0.5f to Color(0x4D2D3B55),
        1.0f to a2.copy(alpha = 0.20f)
    )
    val phasedOrnament = BorealCardOrnament.copy(ring = a1, limb = a2, star = a3)
    val phasedKnob = BorealKnobDecor.copy(tint = a2, tint2 = a1)
    return BorealSkeuTokens.copy(
        primaryGlow = a1,
        bevelBorderBrush = border,
        cardBorderBrush = border,
        depth = BorealDepth.copy(ornament = phasedOrnament, knobDecor = phasedKnob)
    )
}

/** Batch 420: 4 set token, dibuat SEKALI saat startup (fase 0 = `BorealSkeuTokens` itu sendiri, identik). */
private val BorealPhaseTokens: List<SkeuTokens> = List(BorealPhaseCycle.COUNT) { if (it == 0) BorealSkeuTokens else buildBorealSkeuTokens(it) }

internal fun borealSkeuTokensFor(phase: Int): SkeuTokens = BorealPhaseTokens[phase.mod(BorealPhaseCycle.COUNT)]

/** Pilihan varian aktif — persisted lewat `PrefsHelper.getAppThemeStyle` (String
 *  constants `APP_THEME_AMOLED_GLASS`/`APP_THEME_RADICAL_SKEUO`, nama TIDAK diubah
 *  biar data user lama valid), di-map ke enum ini di `MainActivity.kt`. Default
 *  `AMOLED_GLASS` ("Midnight Glass"). Batch 43: +`STUDIO_EQ` (varian ke-4).
 *  Batch 111: +`SERENE_M3` (varian ke-5, genuine Material 3).
 *  Batch 176: +`OLD_MONEY` (varian ke-6, serif klasik + burgundy/sage-hunter).
 *  Batch 324: +`SPACE` (varian ke-7, kosmos malam + kartu bersapuan orbit). Batch 347: tampil sebagai "Cosmic Orange" (palet jingga); id `SPACE` dan
 *  kunci tersimpan "space" TIDAK diubah supaya pilihan user lama tetap valid.
 *  Batch 390: +`AURORA_BOREALIS` (varian ke-8, biru-malam + aksen zamrud/sian; kunci tersimpan "aurora_borealis"). */
enum class AppThemeStyle { AMOLED_GLASS, RADICAL_SKEUO, SKEUOMORPHISM, STUDIO_EQ, SERENE_M3, OLD_MONEY, SPACE, AURORA_BOREALIS, RETRO_HARDWARE, SYNTHWAVE_NOIR, SUBZERO_CARTOGRAPHY }

val LocalAppThemeStyle = compositionLocalOf { AppThemeStyle.AMOLED_GLASS }
val LocalSkeuTokens = compositionLocalOf { AmoledGlassSkeuTokens }

/** Background layar root (`MainActivity.kt` Surface) — vertical gradient
 *  Midnight-Blue -> nyaris-hitam. Glassmorphism butuh backdrop yang gak flat
 *  monoton di baliknya supaya translucency kartu di atasnya "kebaca" sebagai kaca
 *  (bukan cuma kartu solid dengan border) — sekaligus ini tempat hint Midnight-Blue
 *  paling kentara di seluruh app (splash + kanvas layar, dua-duanya). */
val ScreenBackgroundBrush: Brush = Brush.verticalGradient(
    listOf(Color(0xFF10173A), AmoledSurface, AmoledBlack)
)

/** Varian Aurora Glass — background sedikit lebih vivid, konsisten sama sheen &
 *  elevation yang lebih kuat di varian ini. */
val AuroraScreenBackgroundBrush: Brush = Brush.verticalGradient(
    listOf(Color(0xFF101A3C), RadicalBackground, AmoledBlack)
)

/** Latar "jendela katedral": kipas kaca (lengkung bertingkat + jari-jari timah) di puncak layar, dari sana tirai aurora opal jatuh.
 *  Statis, path dan kuas dibangun sekali di cache gambar, satu layer luring. Alpha rendah supaya teks tetap terbaca. */
@Composable
internal fun AuroraGlassBackdropLayer(screenBrush: Brush, grainAlpha: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .background(screenBrush)
            .drawWithCache {
                val dp = 1.dp.toPx()
                val w = size.width
                val h = size.height
                val tones = listOf(AuroraGlassMint, RadicalAccent, AuroraGlassRose, RadicalAccent, AuroraGlassMint)
                val curtains = tones.mapIndexed { i, tone ->
                    val left = w * (0.02f + i * 0.20f)
                    val width = w * 0.15f
                    val top = h * (0.04f + (i % 3) * 0.035f)
                    val bottom = h * (0.46f + (i % 2) * 0.12f)
                    val sway = w * (if (i % 2 == 0) 0.09f else -0.07f)
                    val path = Path().apply {
                        moveTo(left, top)
                        cubicTo(left, top - 18f * dp, left + width, top - 18f * dp, left + width, top)
                        cubicTo(left + width + sway, h * 0.22f, left + width - sway, h * 0.36f, left + width, bottom)
                        lineTo(left, bottom)
                        cubicTo(left - sway, h * 0.36f, left + sway, h * 0.22f, left, top)
                        close()
                    }
                    path to Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.22f to tone.copy(alpha = 0.13f),
                        1f to Color.Transparent,
                        startY = top - 18f * dp,
                        endY = bottom
                    )
                }
                val hub = Offset(w / 2f, h * 0.17f)
                val outer = w * 0.47f
                val tracery = Path().apply {
                    listOf(1f, 0.93f, 0.62f, 0.30f).forEach { k ->
                        val r = outer * k
                        addArc(Rect(hub.x - r, hub.y - r, hub.x + r, hub.y + r), 180f, 180f)
                    }
                    for (i in 0..6) {
                        val a = Math.PI * (1.0 + i / 6.0)
                        val cosA = cos(a).toFloat()
                        val sinA = sin(a).toFloat()
                        moveTo(hub.x + cosA * outer * 0.30f, hub.y + sinA * outer * 0.30f)
                        lineTo(hub.x + cosA * outer * 0.93f, hub.y + sinA * outer * 0.93f)
                    }
                }
                val lead = Brush.horizontalGradient(
                    listOf(
                        AuroraGlassMint.copy(alpha = 0.24f),
                        RadicalAccent.copy(alpha = 0.30f),
                        AuroraGlassRose.copy(alpha = 0.24f)
                    ),
                    startX = hub.x - outer,
                    endX = hub.x + outer
                )
                val stroke = Stroke(width = 1.2f * dp)
                onDrawBehind {
                    curtains.forEach { drawPath(it.first, it.second) }
                    drawPath(tracery, lead, style = stroke)
                }
            }
            .then(if (grainAlpha > 0f) Modifier.skeuBackdropGrain(grainAlpha) else Modifier)
    )
}

/** Latar "hutan pinus berkabut": bulan bercincin di kanan atas, tiga lapis punggung pinus di dasar layar, dipisah pita kabut.
 *  Statis, path dan kuas dibangun sekali di cache gambar, satu layer luring. */
@Composable
internal fun NeumoGroveBackdropLayer(screenBrush: Brush, grainAlpha: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .background(screenBrush)
            .drawWithCache {
                val dp = 1.dp.toPx()
                val w = size.width
                val h = size.height
                val ridges = (0..2).map { layer ->
                    val base = h * (0.80f + layer * 0.07f)
                    val step = (22f + layer * 9f) * dp
                    val path = Path().apply {
                        moveTo(0f, h)
                        lineTo(0f, base)
                        var x = 0f
                        var i = layer
                        while (x < w) {
                            val dune = sin(x / w * 5f + layer * 2f) * 18f * dp
                            val tall = step * (1.3f + (i % 3) * 0.45f)
                            lineTo(x + step / 2f, base + dune - tall)
                            lineTo(x + step, base + dune)
                            x += step
                            i++
                        }
                        lineTo(x, h)
                        close()
                    }
                    path to NeumoMistyPine.copy(alpha = 0.07f + layer * 0.03f)
                }
                val fog = Brush.verticalGradient(
                    listOf(Color.Transparent, NeumoMistyPine.copy(alpha = 0.10f), Color.Transparent),
                    startY = h * 0.68f,
                    endY = h * 0.92f
                )
                val moon = Offset(w * 0.82f, h * 0.11f)
                val halo = Stroke(width = 1f * dp)
                onDrawBehind {
                    drawCircle(NeumoMistyPine.copy(alpha = 0.12f), radius = 26f * dp, center = moon)
                    drawCircle(NeumoMistyPine.copy(alpha = 0.14f), radius = 40f * dp, center = moon, style = halo)
                    ridges.forEach { drawPath(it.first, it.second) }
                    drawRect(brush = fog)
                }
            }
            .then(if (grainAlpha > 0f) Modifier.skeuBackdropGrain(grainAlpha) else Modifier)
    )
}

/** Latar "rak konsol": garis skala dB dan penganalisis spektrum 31 pita di dasar layar. Statis, satu layer luring. */
@Composable
internal fun StudioRackBackdropLayer(screenBrush: Brush, grainAlpha: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .background(screenBrush)
            .drawWithCache {
                val dp = 1.dp.toPx()
                val w = size.width
                val h = size.height
                val slot = w / 31f
                val segment = 6f * dp
                val bars = Path()
                val peaks = Path()
                for (band in 0 until 31) {
                    val level = 5 + ((sin(band * 0.55f) * 4f + sin(band * 1.7f) * 2f + 6f).toInt())
                    val left = band * slot + slot * 0.2f
                    val right = band * slot + slot * 0.8f
                    for (step in 0 until level) {
                        val bottom = h - step * segment
                        bars.addRect(Rect(left, bottom - segment * 0.6f, right, bottom))
                    }
                    val top = h - (level + 1) * segment
                    peaks.addRect(Rect(left, top - 2f * dp, right, top))
                }
                val grid = Path().apply {
                    for (line in 1..7) {
                        val y = h * line / 8f
                        moveTo(0f, y)
                        lineTo(w, y)
                    }
                }
                val hair = Stroke(width = 1f * dp)
                onDrawBehind {
                    drawPath(grid, Color.White.copy(alpha = 0.025f), style = hair)
                    drawPath(bars, StudioEqAccent.copy(alpha = 0.07f))
                    drawPath(peaks, StudioEqAccent.copy(alpha = 0.22f))
                }
            }
            .then(if (grainAlpha > 0f) Modifier.skeuBackdropGrain(grainAlpha) else Modifier)
    )
}

/** Latar "ruang klub": kain garis kapur (pinstripe) dan medali lambang bercincin ganda di puncak layar. Statis, satu layer luring. */
@Composable
internal fun OldMoneyClubBackdropLayer(screenBrush: Brush, grainAlpha: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .background(screenBrush)
            .drawWithCache {
                val dp = 1.dp.toPx()
                val w = size.width
                val h = size.height
                val stripes = Path().apply {
                    var x = 14f * dp
                    while (x < w) {
                        moveTo(x, 0f)
                        lineTo(x, h)
                        x += 28f * dp
                    }
                }
                val hub = Offset(w / 2f, h * 0.13f)
                val radius = w * 0.30f
                val ticks = Path().apply {
                    for (i in 0 until 48) {
                        val a = i * Math.PI / 24.0
                        val cosA = cos(a).toFloat()
                        val sinA = sin(a).toFloat()
                        moveTo(hub.x + cosA * radius * 0.86f, hub.y + sinA * radius * 0.86f)
                        lineTo(hub.x + cosA * radius * 0.94f, hub.y + sinA * radius * 0.94f)
                    }
                }
                val brass = Color(0xFFC8A96A)
                val hair = Stroke(width = 1f * dp)
                onDrawBehind {
                    drawPath(stripes, brass.copy(alpha = 0.04f), style = hair)
                    drawCircle(brass.copy(alpha = 0.16f), radius = radius, center = hub, style = hair)
                    drawCircle(brass.copy(alpha = 0.10f), radius = radius * 0.80f, center = hub, style = hair)
                    drawPath(ticks, brass.copy(alpha = 0.12f), style = hair)
                }
            }
            .then(if (grainAlpha > 0f) Modifier.skeuBackdropGrain(grainAlpha) else Modifier)
    )
}

/** Daun meruncing dari pangkal (x, y) sepanjang [length] ke arah [angle] (radian). */
private fun Path.addSereneLeaf(x: Float, y: Float, length: Float, angle: Float) {
    val tx = x + cos(angle) * length
    val ty = y + sin(angle) * length
    val nx = -sin(angle) * length * 0.18f
    val ny = cos(angle) * length * 0.18f
    moveTo(x, y)
    quadraticTo((x + tx) / 2f + nx, (y + ty) / 2f + ny, tx, ty)
    quadraticTo((x + tx) / 2f - nx, (y + ty) / 2f - ny, x, y)
    close()
}

/** Latar "taman zen malam": bulan ensō sapuan kuas, tiga lapis gunung tinta, bambu di tepi kiri, pasir tersisir
 *  bergelombang, batu berlumut, dan daun gugur. Statis: semua path dibangun sekali di cache gambar, satu layer luring. */
@Composable
internal fun SereneGardenBackdropLayer(screenBrush: Brush, grainAlpha: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .background(screenBrush)
            .drawWithCache {
                val dp = 1.dp.toPx()
                val w = size.width
                val h = size.height
                val moon = Offset(w * 0.72f, h * 0.14f)
                val radius = w * 0.20f
                // Ensō: busur pendek berurutan, tebalnya menipis seperti kuas kehabisan tinta.
                val enso = (0 until 30).map { i ->
                    val arc = Path().apply {
                        addArc(Rect(moon, radius), -60f + i * 10.5f, 11f)
                    }
                    arc to Stroke(width = (11f - i * 0.32f) * dp, cap = StrokeCap.Round)
                }
                val mountains = (0..2).map { layer ->
                    val base = h * (0.56f + layer * 0.08f)
                    Path().apply {
                        moveTo(0f, h)
                        lineTo(0f, base)
                        cubicTo(w * 0.18f, base - h * (0.13f - layer * 0.03f), w * 0.30f, base - h * 0.02f, w * 0.46f, base)
                        cubicTo(w * 0.62f, base - h * (0.04f + layer * 0.02f), w * 0.78f, base - h * (0.11f - layer * 0.02f), w, base - h * 0.01f)
                        lineTo(w, h)
                        close()
                    } to Brush.verticalGradient(
                        listOf(SereneSecondary.copy(alpha = 0.09f - layer * 0.02f), Color.Transparent),
                        startY = base - h * 0.12f,
                        endY = base + h * 0.14f
                    )
                }
                val stalks = Path()
                val joints = Path()
                val leaves = Path()
                listOf(10f * dp to h * 0.30f, 26f * dp to h * 0.46f).forEach { (x, top) ->
                    stalks.moveTo(x, h)
                    stalks.quadraticTo(x - 6f * dp, (h + top) / 2f, x + 4f * dp, top)
                    var y = top + 40f * dp
                    while (y < h) {
                        joints.moveTo(x - 6f * dp, y)
                        joints.lineTo(x + 6f * dp, y)
                        y += 64f * dp
                    }
                    listOf(-0.5f, 0.15f, 0.7f).forEach { leaves.addSereneLeaf(x + 4f * dp, top, 44f * dp, it) }
                }
                listOf(Offset(w * 0.34f, h * 0.22f), Offset(w * 0.55f, h * 0.38f), Offset(w * 0.82f, h * 0.50f))
                    .forEachIndexed { i, at -> leaves.addSereneLeaf(at.x, at.y, (14f + i * 3f) * dp, 0.6f + i * 0.9f) }
                val sand = Path().apply {
                    for (row in 0..11) {
                        val y = h * 0.80f + row * 13f * dp
                        moveTo(0f, y)
                        var x = 0f
                        while (x < w) {
                            quadraticTo(x + 30f * dp, y - 7f * dp, x + 60f * dp, y)
                            quadraticTo(x + 90f * dp, y + 7f * dp, x + 120f * dp, y)
                            x += 120f * dp
                        }
                    }
                }
                val stones = listOf(
                    Rect(Offset(w * 0.70f, h * 0.88f), 30f * dp),
                    Rect(Offset(w * 0.84f, h * 0.91f), 17f * dp),
                    Rect(Offset(w * 0.56f, h * 0.93f), 11f * dp)
                )
                val hair = Stroke(width = 1f * dp)
                val cane = Stroke(width = 5f * dp, cap = StrokeCap.Round)
                onDrawBehind {
                    drawCircle(SereneTextPrimary.copy(alpha = 0.035f), radius = radius * 0.86f, center = moon)
                    enso.forEach { drawPath(it.first, SereneAccent.copy(alpha = 0.17f), style = it.second) }
                    mountains.forEach { drawPath(it.first, it.second) }
                    drawPath(sand, SereneAccent.copy(alpha = 0.08f), style = hair)
                    drawPath(stalks, SereneAccent.copy(alpha = 0.11f), style = cane)
                    drawPath(joints, SereneAccent.copy(alpha = 0.22f), style = hair)
                    drawPath(leaves, SereneAccent.copy(alpha = 0.15f))
                    stones.forEach { r ->
                        val top = r.center.y - r.height * 0.32f
                        val body = Size(r.width, r.height * 0.64f)
                        drawOval(Color.Black.copy(alpha = 0.22f), topLeft = Offset(r.left + 3f * dp, top + 4f * dp), size = body)
                        drawOval(SereneSurfaceRaised, topLeft = Offset(r.left, top), size = body)
                        drawArc(SereneAccent.copy(alpha = 0.35f), 200f, 110f, false, topLeft = Offset(r.left, top), size = body, style = hair)
                    }
                }
            }
            .then(if (grainAlpha > 0f) Modifier.skeuBackdropGrain(grainAlpha) else Modifier)
    )
}

/** Latar "pasang obsidian": bulan dan jalur pantulannya, pecahan kaca vulkanik di tepi atas, lima lapis ombak berbuih di dasar.
 *  Statis: semua path dibangun sekali di cache gambar, satu layer luring. */
@Composable
internal fun ObsidianTideBackdropLayer(screenBrush: Brush, grainAlpha: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .background(screenBrush)
            .drawWithCache {
                val dp = 1.dp.toPx()
                val w = size.width
                val h = size.height
                val moon = Offset(w * 0.74f, h * 0.13f)
                val halo = Brush.radialGradient(
                    listOf(ObsidianPearl.copy(alpha = 0.16f), Color.Transparent),
                    center = moon,
                    radius = w * 0.34f
                )
                val reflection = Path().apply {
                    for (i in 0 until 16) {
                        val y = h * 0.62f + i * 13f * dp
                        val half = (6f + i * 2.4f + (i % 3) * 5f) * dp
                        val drift = sin(i * 1.3f) * 9f * dp
                        moveTo(moon.x + drift - half, y)
                        lineTo(moon.x + drift + half, y)
                    }
                }
                fun shard(vararg p: Float) = Path().apply {
                    moveTo(w * p[0], h * p[1])
                    var i = 2
                    while (i < p.size) {
                        lineTo(w * p[i], h * p[i + 1])
                        i += 2
                    }
                    close()
                }
                val shards = listOf(
                    shard(0f, 0f, 0.30f, 0f, 0.09f, 0.17f),
                    shard(0f, 0.02f, 0.09f, 0.17f, 0f, 0.31f),
                    shard(1f, 0.24f, 0.88f, 0.36f, 1f, 0.50f)
                )
                val edge = Brush.linearGradient(
                    listOf(ObsidianFoam.copy(alpha = 0.30f), Color(0xFF5E7BFF).copy(alpha = 0.06f)),
                    start = Offset.Zero,
                    end = Offset(w, h * 0.5f)
                )
                val waves = (0 until 5).map { layer ->
                    val base = h * (0.74f + layer * 0.055f)
                    val amp = (9f + layer * 2f) * dp
                    val length = (150f + layer * 26f) * dp
                    val crest = Path().apply {
                        moveTo(-length + layer * 37f * dp, base)
                        var x = -length + layer * 37f * dp
                        while (x < w) {
                            cubicTo(x + length * 0.30f, base - amp, x + length * 0.45f, base - amp, x + length * 0.60f, base)
                            cubicTo(x + length * 0.72f, base + amp * 0.7f, x + length * 0.88f, base + amp * 0.7f, x + length, base)
                            x += length
                        }
                    }
                    val body = Path().apply {
                        addPath(crest)
                        lineTo(w + length, h)
                        lineTo(-length, h)
                        close()
                    }
                    crest to body
                }
                val hair = Stroke(width = 1f * dp)
                val glint = Stroke(width = 1.6f * dp, cap = StrokeCap.Round)
                onDrawBehind {
                    drawRect(halo)
                    drawCircle(ObsidianPearl.copy(alpha = 0.20f), radius = 24f * dp, center = moon)
                    drawCircle(ObsidianPearl.copy(alpha = 0.10f), radius = 34f * dp, center = moon, style = hair)
                    shards.forEach {
                        drawPath(it, Color.Black.copy(alpha = 0.35f))
                        drawPath(it, edge, style = hair)
                    }
                    waves.forEachIndexed { i, wave ->
                        drawPath(wave.second, Color(0xFF24359E).copy(alpha = 0.07f + i * 0.015f))
                        drawPath(wave.first, ObsidianFoam.copy(alpha = 0.10f + i * 0.035f), style = hair)
                    }
                    drawPath(reflection, ObsidianPearl.copy(alpha = 0.13f), style = glint)
                }
            }
            .then(if (grainAlpha > 0f) Modifier.skeuBackdropGrain(grainAlpha) else Modifier)
    )
}

private val RadicalDarkColors = darkColorScheme(
    primary = RadicalAccent,
    onPrimary = Color(0xFF04070C),
    primaryContainer = Color(0xFF1E2C63),
    onPrimaryContainer = Color(0xFFDCE3FF),
    secondary = RadicalTextSecondary,
    onSecondary = Color(0xFF04070C),
    background = RadicalBackground,
    onBackground = RadicalTextPrimary,
    surface = RadicalSurface,
    onSurface = RadicalTextPrimary,
    surfaceVariant = RadicalSurfaceRaised,
    onSurfaceVariant = RadicalTextSecondary,
    error = Color(0xFFFF6B6B),
    onError = Color.White,
    errorContainer = Color(0xFF4A1616),
    onErrorContainer = Color(0xFFFFD8D8),
    outline = RadicalEdgeHighlight
)

/** Batch 43: colorScheme M3 buat "Studio Equalizer" — `primary` = hijau neon lime
 *  asli user (`StudioEqAccent`), `onPrimary` gelap kehijauan (kontras cukup di atas
 *  hijau terang), `primaryContainer` olive-dark desaturated (bukan hijau terang
 *  penuh — container tetap "quiet", nyala penuh cuma dipegang `primaryGlow`/ring
 *  aktif di SkeuTokens, konsisten sama deskripsi user "lampu indikator"). */
private val StudioEqDarkColors = darkColorScheme(
    primary = StudioEqAccent,
    onPrimary = Color(0xFF0A1408),
    primaryContainer = Color(0xFF223A18),
    onPrimaryContainer = Color(0xFFDFFFDA),
    secondary = StudioEqTextSecondary,
    onSecondary = Color(0xFF0A1408),
    background = StudioEqBackground,
    onBackground = StudioEqTextPrimary,
    surface = StudioEqBackground,
    onSurface = StudioEqTextPrimary,
    surfaceVariant = StudioEqLightShadow,
    onSurfaceVariant = StudioEqTextSecondary,
    error = Color(0xFFFF6B6B),
    onError = Color.White,
    errorContainer = Color(0xFF4A1616),
    onErrorContainer = Color(0xFFFFD8D8),
    outline = StudioEqLightShadow
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF7A3D),
    onPrimary = Color(0xFF1A0802),
    primaryContainer = Color(0xFF3B1E14),
    onPrimaryContainer = Color(0xFFFFD08A),
    secondary = Color(0xFFB9B0F0),
    onSecondary = Color(0xFF04050C),
    background = Color(0xFF0B0914),
    onBackground = Color(0xFFEDEBFA),
    surface = Color(0xFF17132B),
    onSurface = Color(0xFFEDEBFA),
    surfaceVariant = Color(0xFF231E3C),
    onSurfaceVariant = TextSecondary,
    error = Color(0xFFFF6B6B),
    onError = Color.White,
    errorContainer = Color(0xFF4A1616),
    onErrorContainer = Color(0xFFFFD8D8),
    outline = GlassBorder
)

private val NeumorphismDarkColors = darkColorScheme(
    // Batch 109: primary sekarang Misty Pine (ganti Aurora Batch 108). onPrimary
    // TETAP `NeumoBackground` (dark navy) — kontras WCAG masih aman, Misty Pine
    // (0x80A891) mid-brightness mirip Aurora lama (lihat komentar `NeumoMistyPine`
    // di atas), pola sama seperti `RadicalDarkColors` (`onPrimary` dark di atas
    // `RadicalAccent`, hue keluarga sama).
    primary = NeumoMistyPine,
    onPrimary = NeumoBackground,
    primaryContainer = NeumoMistyPineDeep,
    onPrimaryContainer = NeumoTextPrimary,
    secondary = NeumoTextSecondary,
    onSecondary = NeumoBackground,
    background = NeumoBackground,
    onBackground = NeumoTextPrimary,
    surface = NeumoPanel,
    onSurface = NeumoTextPrimary,
    surfaceVariant = NeumoPanelRaised,
    onSurfaceVariant = NeumoTextSecondary,
    error = Color(0xFFFF6B6B),
    onError = Color.White,
    errorContainer = Color(0xFF4A1616),
    onErrorContainer = Color(0xFFFFD8D8),
    outline = NeumoBorder
)

/** Batch 111: colorScheme M3 buat "Serene M3" (varian ke-5) — `primary` sage
 *  (`SereneAccent`), `secondary` lavender-abu (`SereneSecondary`), keduanya calm/
 *  desaturasi (bukan vivid ala Aurora/neon Studio Eq) sesuai request eksplisit
 *  user "aksen warna calm yang memanjakan mata". `onPrimary`/`onSecondary` gelap
 *  (kontras WCAG aman di atas sage/lavender mid-brightness), 0 warna dipinjam
 *  dari 4 `darkColorScheme` lain di atas. */
private val SereneDarkColors = darkColorScheme(
    primary = SereneAccent,
    onPrimary = Color(0xFF12190F),
    primaryContainer = SereneAccentDeep,
    onPrimaryContainer = Color(0xFFDCEEDC),
    secondary = SereneSecondary,
    onSecondary = Color(0xFF19141F),
    secondaryContainer = SereneSecondaryDeep,
    onSecondaryContainer = Color(0xFFE9E3F2),
    background = SereneBackground,
    onBackground = SereneTextPrimary,
    surface = SereneSurface,
    onSurface = SereneTextPrimary,
    surfaceVariant = SereneSurfaceRaised,
    onSurfaceVariant = SereneTextSecondary,
    error = Color(0xFFFF6B6B),
    onError = Color.White,
    errorContainer = Color(0xFF4A1616),
    onErrorContainer = Color(0xFFFFD8D8),
    outline = SereneOutline
)

/** Batch 176: colorScheme M3 buat "Old Money" (varian ke-6) — `primary` burgundy
 *  terang (`OldMoneyAccent`), `onPrimary` gading (4.66:1), `secondary` sage-hunter
 *  (`OldMoneySecondary`, B178; sebelumnya emas) dgn `onSecondary` hijau-hitam. Container:
 *  burgundy tua & hunter gelap. 0 warna dipinjam dari `darkColorScheme` lain.
 *  `error` TETAP merah standar proyek (mirip burgundy — bedakan lewat ikon/teks,
 *  bukan warna saja). */
private val OldMoneyDarkColors = darkColorScheme(
    primary = OldMoneyAccent,
    onPrimary = Color(0xFF241A06),
    primaryContainer = OldMoneyAccentDeep,
    onPrimaryContainer = Color(0xFFF8E8BF),
    secondary = OldMoneySecondary,
    onSecondary = Color(0xFF23060B),
    secondaryContainer = OldMoneySecondaryDeep,
    onSecondaryContainer = Color(0xFFFFD9DE),
    background = OldMoneyBackground,
    onBackground = OldMoneyTextPrimary,
    surface = OldMoneySurface,
    onSurface = OldMoneyTextPrimary,
    surfaceVariant = OldMoneySurfaceRaised,
    onSurfaceVariant = OldMoneyTextSecondary,
    surfaceTint = OldMoneyTextSecondary,
    error = Color(0xFFFF6B6B),
    onError = Color.White,
    errorContainer = Color(0xFF4A1616),
    onErrorContainer = Color(0xFFFFD8D8),
    outline = OldMoneyOutline
)

/** Batch 324: skema warna Space; Batch 347 (Cosmic Orange): primary jingga plasma, secondary emas bintang, permukaan cokelat-void hangat (kontras teks/aksen
 *  dihitung WCAG di blok palet; error dibuat merah muda-mawar supaya tak tertukar dengan aksen jingga). */
private val SpaceDarkColors = darkColorScheme(
    primary = SpaceAccent,
    onPrimary = Color(0xFF04201C),
    primaryContainer = SpaceAccentDeep,
    onPrimaryContainer = Color(0xFFD3F5EE),
    secondary = SpaceSecondary,
    onSecondary = Color(0xFF1B1540),
    secondaryContainer = SpaceSecondaryDeep,
    onSecondaryContainer = Color(0xFFE7E2FF),
    tertiary = SpaceApricot,
    onTertiary = Color(0xFF2E1505),
    tertiaryContainer = Color(0xFF5A3418),
    onTertiaryContainer = Color(0xFFFFDFC6),
    background = SpaceBackground,
    onBackground = SpaceTextPrimary,
    surface = SpaceSurface,
    onSurface = SpaceTextPrimary,
    surfaceVariant = SpaceSurfaceRaised,
    onSurfaceVariant = SpaceTextSecondary,
    surfaceTint = SpaceAccent,
    error = Color(0xFFFF5C7A),
    onError = Color.White,
    errorContainer = Color(0xFF4A1620),
    onErrorContainer = Color(0xFFFFD8DE),
    outline = SpaceOutline
)

/** Batch 390: skema warna Aurora Borealis (Fase 0 Emerald): primary zamrud neon, secondary sian kutub, permukaan biru-malam; teks-di-aksen gelap `#041019`
 *  (spesifikasi `text-on-accent`). Error = `status-danger` spesifikasi. */
private val BorealDarkColors = darkColorScheme(
    primary = BorealAccent,
    onPrimary = BorealOnAccent,
    primaryContainer = BorealAccentDeep,
    onPrimaryContainer = Color(0xFFC9FFEA),
    secondary = BorealSecondary,
    onSecondary = BorealOnAccent,
    secondaryContainer = BorealSecondaryDeep,
    onSecondaryContainer = Color(0xFFC7F6FF),
    tertiary = BorealTertiary,
    onTertiary = BorealOnAccent,
    background = BorealBackground,
    onBackground = BorealTextPrimary,
    surface = BorealSurface,
    onSurface = BorealTextPrimary,
    surfaceVariant = BorealSurfaceRaised,
    onSurfaceVariant = BorealTextSecondary,
    surfaceTint = BorealAccent,
    error = BorealDanger,
    onError = Color.White,
    errorContainer = Color(0xFF4A1020),
    onErrorContainer = Color(0xFFFFD9E0),
    outline = BorealBorderDefault
)

/** Batch 420: skema warna per fase (aksen + wadah gelap berbasis aksen + `surfaceTint`); permukaan, teks, dan error konstan. Fase 0 = `BorealDarkColors` apa adanya. */
private fun buildBorealColors(phase: Int): ColorScheme {
    val (a1, a2, a3) = BorealPhaseAccents[phase]
    return BorealDarkColors.copy(
        primary = a1,
        primaryContainer = lerp(BorealBackground, a1, 0.22f),
        onPrimaryContainer = lerp(Color.White, a1, 0.20f),
        secondary = a2,
        secondaryContainer = lerp(BorealBackground, a2, 0.22f),
        onSecondaryContainer = lerp(Color.White, a2, 0.20f),
        tertiary = a3,
        surfaceTint = a1
    )
}

private val BorealPhaseColors: List<ColorScheme> = List(BorealPhaseCycle.COUNT) { if (it == 0) BorealDarkColors else buildBorealColors(it) }

internal fun borealColorsFor(phase: Int): ColorScheme = BorealPhaseColors[phase.mod(BorealPhaseCycle.COUNT)]

private val AppTypography = Typography(
    // Batch 90 (roadmap.md Fase 7 Fase 2 opsi B, "Tipografi iOS"): dicek dulu
    // ke spek resmi Apple HIG (bukan tebak dari memori) — Large Title asli
    // iOS = 34pt, line-height ~41pt (rasio ~1.2x, sama seperti dipakai proyek
    // ini sebelumnya di token ini). Weight SwiftUI default Font `.largeTitle`
    // itu sendiri sebenarnya Regular, TAPI large-title yang benar-benar
    // terlihat di UINavigationBar stok Apple (Settings/Mail/Messages — pola
    // yang jadi acuan visual proyek ini, lihat "SkeuGroupDivider" ala
    // Settings.app di Batch 88) SELALU tampil Bold — itu bar chrome bawaan,
    // beda dari Font style abstrak. Dipilih Bold (bukan lagi ExtraBold 28sp
    // lama, ad-hoc belum pernah dicocokkan ke spek manapun) — masih cukup
    // tegas buat identitas brand "Boomly", tapi sekarang berbasis rasio iOS
    // asli, bukan angka sembarang. `letterSpacing` DINAIKKAN (diketatkan
    // dikit dari -0.3 ke -0.4) mengikuti prinsip umum "makin besar ukuran,
    // makin rapat tracking" — TIDAK diklaim sebagai angka tracking SF Pro
    // resmi (font sistem Android beda metrik total dari SF Pro, proyek ini
    // sengaja TIDAK embed font baru, lihat roadmap.md), cuma pendekatan
    // realistis sesuai instruksi awal user. Dipakai 2 tempat:
    // `BoosterScreen.kt` (header "Boomly", target utama task ini) DAN
    // `SettingsScreen.kt` (sebelum batch ini SAMA token, sekarang DIPISAH ke
    // `titleMedium` di file itu — 34pt kegedean buat inline title di sebelah
    // tombol back, lihat komentar di `SettingsScreen.kt`).
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 41.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    )
)

/** Batch 108: typography KHUSUS varian Neumorphism ("Blade Runner" ala, lihat blok
 *  komentar Batch 108 di section Neumorphism). PERTAMA KALI typography jadi
 *  per-varian — sebelumnya `AppTypography` di atas dipakai statis SEMUA 4 varian
 *  (`MaterialTheme(typography = ...)` di `AudioEnhancerTheme()` cuma 1 pilihan).
 *  0 font baru di-embed (keputusan sadar project, font sistem Android tetap
 *  dipakai) — efek "terminal/HUD film title-card" dicapai murni dari
 *  `letterSpacing` POSITIF/tracked-out (kebalikan `AppTypography` yang malah
 *  NEGATIF/rapat di headline) + weight lebih berat rata-rata. `bodyMedium`
 *  (dipakai valueLabel slider Bass/Virtualizer/dll, mis. "450") sengaja paling
 *  tracked di antara body styles — kesan "digital readout angka presisi", bukan
 *  teks paragraf biasa. */
private val NeumorphismTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Black,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = 1.2.sp
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 27.sp,
        letterSpacing = 0.8.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.6.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.4.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.8.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.6.sp
    )
)

/** Batch 111: typography KHUSUS varian Serene M3 — zero baseline dishare dengan
 *  `AppTypography` (2 varian glass) ATAU `NeumorphismTypography` (Blade Runner).
 *  Filosofi kebalikan keduanya: `AppTypography` tracking NEGATIF di headline,
 *  `NeumorphismTypography` tracking POSITIF kuat rata-rata weight Bold/Black —
 *  Serene M3 pakai tracking POSITIF tapi HALUS (0.1-0.3sp, bukan 0.6-1.2sp) +
 *  weight lebih ringan (Medium/SemiBold dominan, headlineMedium SEMIBOLD bukan
 *  Bold/Black manapun) — kesan tenang/lapang cocok "calm", skala ukuran juga beda
 *  sendiri (headlineMedium 30sp, bukan 34sp iOS ATAU 32sp Blade Runner). */
private val SereneTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 37.sp,
        letterSpacing = 0.1.sp
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        letterSpacing = 0.15.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.2.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.25.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.3.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.2.sp
    )
)

/** Batch 176: typography KHUSUS Old Money — SEMUA style 8 slot yang dipakai app
 *  pakai `FontFamily.Serif` (font sistem, 0 file font/dependency baru). Weight
 *  ringan-sedang (display Normal, bukan Bold/Black), `headlineSmall` ITALIC
 *  (kesan surat/monogram), label (tombol/chip) tracking lebar 1.0-1.2sp ala
 *  small-caps berkelas, body tracking halus 0.3sp. Beda dari glass (sans,
 *  tracking negatif), Neumorphism (tracked-out Bold) & Serene (sans lapang). */
private val OldMoneyTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 31.sp,
        lineHeight = 39.sp,
        letterSpacing = 0.3.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontStyle = FontStyle.Italic,
        fontSize = 22.sp,
        lineHeight = 29.sp,
        letterSpacing = 0.3.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.6.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.3.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.3.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.3.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 1.0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 1.2.sp
    )
)

/** Batch 324: tipografi Space — sans-serif RINGAN berjarak lebar (tracking 1,2-2,2sp di judul/label) = kesan luas & megah ala antarmuka
 *  observatorium; beda dari Neumorphism (Black, 1,2sp), Serene (halus 0,1-0,3sp) dan Old Money (serif). */
private val SpaceTypography = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.Light, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = 2.2.sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.Light, fontSize = 22.sp, lineHeight = 29.sp, letterSpacing = 1.6.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = 1.2.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp, letterSpacing = 0.5.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 0.5.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 1.6.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 1.8.sp)
)

/** Synthwave Noir: judul renggang (+0,14em; judul kartu 0,06em supaya tak membungkus berlebihan), label data monospace. */
private val SynthwaveTypography = AppTypography.copy(
    headlineMedium = AppTypography.headlineMedium.copy(letterSpacing = 0.14.em),
    headlineSmall = AppTypography.headlineSmall.copy(letterSpacing = 0.14.em),
    titleMedium = AppTypography.titleMedium.copy(letterSpacing = 0.06.em),
    labelMedium = AppTypography.labelMedium.copy(fontFamily = FontFamily.Monospace),
    labelSmall = AppTypography.labelSmall.copy(fontFamily = FontFamily.Monospace)
)

/** Judul rapat (-0,01em) seperti cetakan instrumen; label data monospace berjarak lebar; angka tabular. */
private val SubzeroTypography = AppTypography.copy(
    headlineMedium = AppTypography.headlineMedium.copy(letterSpacing = (-0.01).em),
    headlineSmall = AppTypography.headlineSmall.copy(letterSpacing = (-0.01).em),
    titleMedium = AppTypography.titleMedium.copy(letterSpacing = (-0.01).em),
    bodyLarge = AppTypography.bodyLarge.copy(fontFeatureSettings = "tnum"),
    bodyMedium = AppTypography.bodyMedium.copy(fontFeatureSettings = "tnum"),
    bodySmall = AppTypography.bodySmall.copy(fontFeatureSettings = "tnum"),
    labelLarge = AppTypography.labelLarge.copy(fontFeatureSettings = "tnum", letterSpacing = 0.02.em),
    labelMedium = AppTypography.labelMedium.copy(letterSpacing = 0.02.em),
    labelSmall = AppTypography.labelSmall.copy(fontFamily = FontFamily.Monospace, letterSpacing = 0.14.em)
)

// iOS-style rounded — radius dinaikkan di semua step (dipakai otomatis oleh
// komponen Material3 default: AlertDialog, Button, OutlinedButton, TextButton, dst
// yang belum di-override shape manual di BoosterScreen.kt/OnboardingScreen.kt).
// Dipakai 2 varian glass (Midnight Glass, Aurora Glass).
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(14.dp),
    small = RoundedCornerShape(20.dp),
    medium = RoundedCornerShape(26.dp),
    large = RoundedCornerShape(GlassCardRadius),
    extraLarge = RoundedCornerShape(40.dp)
)

/** Batch 219: Aurora Glass = bentuk "lengkung / arch" (pojok atas besar, bawah kecil), konsisten `AuroraArchCorners`.
 *  `extraSmall`/`small` simetris supaya komponen mungil tak ribut. Midnight Glass tetap `AppShapes` (bulat penuh). */
private val AuroraShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = AbsoluteRoundedCornerShape(24.dp, 24.dp, 6.dp, 6.dp),
    large = AuroraArchCorners.shape,
    extraLarge = AbsoluteRoundedCornerShape(42.dp, 42.dp, 6.dp, 6.dp)
)

/** Batch 46: shape khusus varian Neumorphism (ganti dari Skeuomorphism sudut
 *  tegas Batch 39) — generous/rounded soft-UI, konsisten sama
 *  `NeumoCardRadius`/`NeumoIconBoxRadius` (22dp/15dp) di atas, supaya komponen
 *  Material3 default (AlertDialog/Button/dll) yang belum pakai shape manual JUGA
 *  otonom, gak ikut radius varian lain.
 *  Batch 108: DIROMBAK TOTAL lagi — ganti dari rounded generous ke near-flat/
 *  angular (konsisten `NeumoCardRadius`/`NeumoIconBoxRadius` yang sekarang 4dp/
 *  3dp, lihat komentar lengkap di sana), bagian dari rombak "Blade Runner".
 *  Batch 217: near-flat DIGANTI bahasa bentuk "leaf" (pojok besar/kecil bergantian, `NeumoLeafCorners`) —
 *  `extraSmall`/`small` tetap simetris supaya komponen mungil tak ribut. */
private val NeumorphismShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = AbsoluteRoundedCornerShape(18.dp, 4.dp, 18.dp, 4.dp),
    large = NeumoLeafCorners.shape,
    extraLarge = AbsoluteRoundedCornerShape(32.dp, 4.dp, 32.dp, 4.dp)
)

/** Batch 43: shape khusus Studio Equalizer — rounded generous konsisten sama
 *  `StudioEqCardRadius`/`StudioEqIconBoxRadius` (20dp/14dp) di atas, biar komponen
 *  Material3 default yang belum pakai shape manual JUGA otonom (gak numpang
 *  radius varian lain — sama alasan `SkeuomorphismShapes` Batch 39). */
private val StudioEqShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = AbsoluteRoundedCornerShape(3.dp, 20.dp, 20.dp, 3.dp),
    large = StudioBulletCorners.shape,
    extraLarge = AbsoluteRoundedCornerShape(4.dp, 40.dp, 40.dp, 4.dp)
)

/** Batch 111: shape khusus Serene M3 (varian ke-5) — "unique underrated" sesuai
 *  request user, BUKAN rounded-uniform (2 glass + Studio Eq) ATAU angular seragam
 *  (Blade Runner). `large`/`extraLarge` (dipakai kartu besar/dialog) pakai
 *  `CutCornerShape` 1-sudut-terpotong (top-end saja) DIKOMBINASI radius di 3 sudut
 *  lain — organic-asymmetric genuinely beda dari 4 shape lain di file ini, tapi
 *  tetap "M3-safe" (Material3 native `CornerBasedShape`, bukan custom Path/hack).
 *  `extraSmall`/`small`/`medium` (chip/icon-box/kartu kecil) TETAP simetris rounded
 *  biar komponen kecil gak "ribut" — asimetri cuma di elemen besar yang punya
 *  ruang visual buat itu, konsisten prinsip iOS-glass Batch 37 (radius besar =
 *  fokus mata utama). Konsisten `SereneCardRadius`/`SereneIconBoxRadius` (18dp/12dp)
 *  di atas. Batch 112: `large` sekarang REUSE `SereneCardShape` (bukan literal
 *  terpisah lagi) — 1 sumber kebenaran shape, dipakai bareng `SereneSkeuTokens.
 *  cardShape` (`SkeuCard`/`SkeuTintedCard`) supaya kartu di layar BENERAN kebaca
 *  cut-corner, bukan cuma komponen Material3 default yang jarang tampil. */
private val SereneShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(SereneIconBoxRadius),
    large = SereneCardShape,
    extraLarge = CutCornerShape(topEnd = 26.dp, topStart = 24.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
)

/** Batch 176: shape khusus Old Money — chamfer simetris kecil (bingkai/plakat),
 *  `extraSmall` rounded 2dp biar komponen mungil tak "ribut". `large` REUSE
 *  `OldMoneyCardShape` (1 sumber kebenaran, sama pola `SereneShapes`). */
private val OldMoneyShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = oldMoneyChamfer(4.dp),
    medium = oldMoneyChamfer(6.dp),
    large = OldMoneyCardShape,
    extraLarge = oldMoneyChamfer(10.dp)
)

/** Batch 324: shape Space — bahasa "orbit": satu pojok besar kiri-atas, pojok lain tajam. `large` REUSE `SpaceOrbitCorners.shape`
 *  (1 sumber kebenaran, sama pola `OldMoneyShapes`). */
private val SpaceShapes = Shapes(
    extraSmall = RoundedCornerShape(3.dp),
    small = AbsoluteRoundedCornerShape(10.dp, 2.dp, 2.dp, 2.dp),
    medium = AbsoluteRoundedCornerShape(16.dp, 3.dp, 3.dp, 3.dp),
    large = SpaceOrbitCorners.shape,
    extraLarge = AbsoluteRoundedCornerShape(56.dp, 8.dp, 8.dp, 8.dp)
)

/** Batch 390: shape Aurora Borealis — modul instrumen rapat; `large` REUSE `BorealCardCorners.shape` (1 sumber kebenaran, sama pola `SpaceShapes`). */
private val BorealShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = BorealCardCorners.shape,
    extraLarge = RoundedCornerShape(20.dp)
)

/** WAJIB dark-mode -> CompositionLocal ini dipertahankan (dipakai
 *  SkeuomorphicComponents.kt) tapi NILAINYA SELALU `true`, tidak ada resolusi/override
 *  light. */
val LocalIsDarkTheme = compositionLocalOf { true }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioEnhancerTheme(
    useDynamicColor: Boolean = false,
    themeStyle: AppThemeStyle = AppThemeStyle.AMOLED_GLASS,
    // Batch 420 (Aurora Borealis Fase 5): fase warna 0..3, HANYA dibaca bila tema = Aurora Borealis (tema lain selalu 0 supaya pergantian fase tak memicu rekomposisi mereka).
    auroraPhase: Int = 0,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val phase = if (themeStyle == AppThemeStyle.AURORA_BOREALIS) auroraPhase else 0
    // Material You (wallpaper) MENANG kalau opt-in aktif — independen dari pilihan
    // Midnight/Aurora Glass/Neumorphism/Studio Equalizer/Serene M3.
    val colors = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> dynamicDarkColorScheme(context)
        themeStyle == AppThemeStyle.RADICAL_SKEUO -> RadicalDarkColors
        themeStyle == AppThemeStyle.SKEUOMORPHISM -> NeumorphismDarkColors
        themeStyle == AppThemeStyle.STUDIO_EQ -> StudioEqDarkColors
        themeStyle == AppThemeStyle.SERENE_M3 -> SereneDarkColors
        themeStyle == AppThemeStyle.OLD_MONEY -> OldMoneyDarkColors
        themeStyle == AppThemeStyle.SPACE -> SpaceDarkColors
        themeStyle == AppThemeStyle.AURORA_BOREALIS -> borealColorsFor(phase)
        themeStyle == AppThemeStyle.RETRO_HARDWARE -> RetroScreen.preset.colors
        themeStyle == AppThemeStyle.SYNTHWAVE_NOIR -> SynthwaveDarkColors
        themeStyle == AppThemeStyle.SUBZERO_CARTOGRAPHY -> SubzeroDarkColors
        else -> DarkColors
    }
    val skeuTokens = when (themeStyle) {
        AppThemeStyle.RADICAL_SKEUO -> RadicalSkeuoSkeuTokens
        AppThemeStyle.SKEUOMORPHISM -> NeumorphismSkeuTokens
        AppThemeStyle.STUDIO_EQ -> StudioEqSkeuTokens
        AppThemeStyle.SERENE_M3 -> SereneSkeuTokens
        AppThemeStyle.OLD_MONEY -> OldMoneySkeuTokens
        AppThemeStyle.SPACE -> SpaceSkeuTokens
        AppThemeStyle.AURORA_BOREALIS -> borealSkeuTokensFor(phase)
        AppThemeStyle.RETRO_HARDWARE -> RetroSkeuTokens
        AppThemeStyle.SYNTHWAVE_NOIR -> SynthwaveSkeuTokens
        AppThemeStyle.SUBZERO_CARTOGRAPHY -> SubzeroSkeuTokens
        else -> AmoledGlassSkeuTokens
    }
    // Batch 39: shapes juga di-pilih per-varian (sebelumnya `AppShapes` statis buat
    // semua). Batch 46: varian ke-3 pakai `NeumorphismShapes` (rounded soft-UI,
    // ganti dari `SkeuomorphismShapes` sudut tegas). Batch 43: +Studio Equalizer
    // pakai `StudioEqShapes` (rounded generous neumorphism). Batch 108: varian
    // ke-3 sekarang `NeumorphismShapes` near-flat/angular (Blade Runner). Batch 111:
    // +Serene M3 pakai `SereneShapes` (organic-asymmetric, cut-corner di elemen besar).
    val shapes = when (themeStyle) {
        AppThemeStyle.SKEUOMORPHISM -> NeumorphismShapes
        AppThemeStyle.RADICAL_SKEUO -> AuroraShapes
        AppThemeStyle.STUDIO_EQ -> StudioEqShapes
        AppThemeStyle.SERENE_M3 -> SereneShapes
        AppThemeStyle.OLD_MONEY -> OldMoneyShapes
        AppThemeStyle.SPACE -> SpaceShapes
        AppThemeStyle.AURORA_BOREALIS -> BorealShapes
        AppThemeStyle.RETRO_HARDWARE -> RetroShapes
        AppThemeStyle.SYNTHWAVE_NOIR -> SynthwaveShapes
        AppThemeStyle.SUBZERO_CARTOGRAPHY -> SubzeroShapes
        else -> AppShapes
    }
    // Batch 108: typography PERTAMA KALI jadi per-varian (sebelumnya `AppTypography`
    // statis buat semua 4, sama seperti `shapes` sebelum Batch 39/43) — cuma varian
    // ke-3 (Neumorphism/"Blade Runner") yang beda, 3 varian lain TETAP `AppTypography`
    // (0 perubahan visual buat Midnight Glass/Aurora Glass/Studio Equalizer). Batch
    // 111: +Serene M3 pakai `SereneTypography` (0 baseline dishare dgn keduanya).
    val typography = when (themeStyle) {
        AppThemeStyle.SKEUOMORPHISM -> NeumorphismTypography
        AppThemeStyle.SERENE_M3 -> SereneTypography
        AppThemeStyle.OLD_MONEY -> OldMoneyTypography
        AppThemeStyle.SPACE -> SpaceTypography
        AppThemeStyle.SYNTHWAVE_NOIR -> SynthwaveTypography
        AppThemeStyle.SUBZERO_CARTOGRAPHY -> SubzeroTypography
        else -> AppTypography
    }
    // Batch 368 (Fase 2 relief): token mesin relief per tema disuntik di samping `LocalSkeuTokens` (kartu/soket sudah memakainya).
    val reliefTokens = rememberReliefTokens(themeStyle, phase)
    CompositionLocalProvider(
        LocalIsDarkTheme provides true,
        LocalAppThemeStyle provides themeStyle,
        LocalSkeuTokens provides skeuTokens,
        LocalReliefTokens provides reliefTokens
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = typography,
            shapes = shapes
        ) {
            // Batch 476 (permintaan user): pendar sentuh (ripple + kilau Android 12+) MATI di seluruh app, termasuk baris kartu
            // `clickable`/`toggleable` dan komponen Material3. `null` = tanpa ripple; umpan balik tekan tetap dari bentuk cekung/skala.
            CompositionLocalProvider(LocalRippleConfiguration provides null, content = content)
        }
    }
}
